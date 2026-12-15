package dev.maxmod;

import dev.maxmod.client.MagicClient;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class MatrixStorage {
    public static final int PAGE = 18;
    public static final int INVENTORY = 36;
    private static final int DATA_VERSION = 1;
    private static final Set<String> RELICS = Set.of("garganta_seal", "namek_capsule", "lost_badge", "black_flame_totem",
            "replay_crystal", "ritual_journal", "quincy_cross", "cursed_finger", "vampire_mask", "starfinder", "delvers_compass",
            "uchiha_eye", "space_gateway");
    static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MaxMod.ID);
    private static final java.util.function.Supplier<AttachmentType<Store>> STORAGE = TYPES.register("matrix_storage",
            () -> AttachmentType.serializable(ignored -> new Store()).copyOnDeath().build());
    private record OpenView(State state, List<ItemStack> inventory) {}
    private static final WeakHashMap<ServerPlayer, OpenView> VIEWS = new WeakHashMap<>();
    private static long revision;

    public enum Vault { ACCESSORIES, RELICS, REWARDS }
    public enum Action { OPEN, DEPOSIT, WITHDRAW, EQUIP, STOW_WORN, UNEQUIP, QUICK_EQUIP, CLAIM_ALL, REFUND_WISH, SUPER_SUMMON, MASTERY_CREDITS, REOPEN_WISH }

    private MatrixStorage() {}

    public static boolean accepts(Vault vault, ItemStack stack) {
        if (stack.isEmpty() || vault == Vault.REWARDS) return false;
        if (vault == Vault.ACCESSORIES) return Accessories.accepts(stack);
        if (AmonWeaponEquip.proxy(stack)) return false;
        if (DjinnVessels.isMetalVessel(stack)) return true;
        if (stack.getItem() instanceof BankaiMedallionItem || stack.getItem() instanceof AsauchiItem) return true;
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals(MaxMod.ID) && RELICS.contains(id.getPath());
    }

    public record Request(Vault vault, Action action, int index, long revision) implements CustomPacketPayload {
        static final Type<Request> TYPE = new Type<>(MaxMod.id("matrix_storage_action"));
        static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC = StreamCodec.of(
                (b, r) -> b.writeEnum(r.vault).writeEnum(r.action).writeVarInt(r.index).writeLong(r.revision),
                b -> new Request(b.readEnum(Vault.class), b.readEnum(Action.class), b.readVarInt(), b.readLong()));
        @Override public Type<Request> type() { return TYPE; }
    }

    /** Authoritative server totals, in AccessoryRolls.Stat order. Reach is stored in tenths of a block. */
    public record Bonus(int amount, int cap) {}

    public record State(Vault vault, int page, int count, long revision, List<ItemStack> items, List<ItemStack> worn,
                        List<Bonus> bonuses)
            implements CustomPacketPayload {
        static final Type<State> TYPE = new Type<>(MaxMod.id("matrix_storage"));
        static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.of((b, s) -> {
            b.writeEnum(s.vault).writeVarInt(s.page).writeVarInt(s.count).writeLong(s.revision);
            for (var item : s.items) ItemStack.OPTIONAL_STREAM_CODEC.encode(b, item);
            for (var item : s.worn) ItemStack.OPTIONAL_STREAM_CODEC.encode(b, item);
            if (s.vault == Vault.ACCESSORIES) {
                for (var bonus : s.bonuses) b.writeVarInt(bonus.amount()).writeVarInt(bonus.cap());
            }
        }, b -> {
            Vault vault = b.readEnum(Vault.class);
            int page = b.readVarInt(), count = b.readVarInt();
            long revision = b.readLong();
            var items = read(b, PAGE);
            var worn = read(b, Accessories.COUNT);
            var bonuses = new ArrayList<Bonus>();
            if (vault == Vault.ACCESSORIES) {
                for (var stat : AccessoryRolls.Stat.values())
                    bonuses.add(new Bonus(b.readVarInt(), b.readVarInt()));
            }
            return new State(vault, page, count, revision, items, worn, List.copyOf(bonuses));
        });
        @Override public Type<State> type() { return TYPE; }
    }

    private static List<ItemStack> read(RegistryFriendlyByteBuf buffer, int length) {
        var items = new ArrayList<ItemStack>(length);
        for (int i = 0; i < length; i++) items.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buffer));
        return List.copyOf(items);
    }

    static void register(PayloadRegistrar registrar) {
        registrar.playToServer(Request.TYPE, Request.CODEC, (request, context) -> {
            if (context.player() instanceof ServerPlayer player && StarterQuest.allowed(player)) handle(player, request);
        });
        registrar.playToClient(State.TYPE, State.CODEC, (state, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(state);
        });
    }

    private static void handle(ServerPlayer player, Request request) {
        Vault vault = request.vault;
        int page = request.index;
        if (vault == Vault.REWARDS) DimensionalGates.queueRewards(player);
        if (request.action != Action.OPEN) {
            var view = VIEWS.get(player);
            if (view == null || view.state.vault != vault || view.state.revision != request.revision) {
                PacketDistributor.sendToPlayer(player, view(player, vault, 0));
                return;
            }
            page = view.state.page;
            if (!player.isAlive() || player.isSpectator() || TemporalMagic.locked(player)
                    || player.containerMenu != player.inventoryMenu || !player.containerMenu.getCarried().isEmpty()
                    || !sameSource(player, view, request) || !transfer(player, vault, request.action, page, request.index))
                player.sendSystemMessage(Component.literal("That transfer is unavailable. Check the item and free slots."), true);
            player.containerMenu.broadcastChanges();
        }
        PacketDistributor.sendToPlayer(player, view(player, vault, page));
    }

    private static boolean sameSource(ServerPlayer player, OpenView view, Request request) {
        int slot = request.index;
        return switch (request.action) {
            case DEPOSIT, QUICK_EQUIP -> slot >= 0 && slot < INVENTORY
                    && ItemStack.matches(view.inventory.get(slot), player.getInventory().getItem(slot));
            case STOW_WORN, UNEQUIP -> slot >= 0 && slot < Accessories.COUNT
                    && ItemStack.matches(view.state.worn.get(slot), Accessories.pouch(player).getItem(slot));
            default -> true;
        };
    }

    static State view(ServerPlayer player, Vault vault, int page) {
        List<ItemStack> stacks = player.getData(STORAGE).items(vault);
        page = Math.clamp(page, 0, Math.max(0, (stacks.size() - 1) / PAGE));
        var items = new ArrayList<ItemStack>(PAGE);
        for (int slot = 0; slot < PAGE; slot++) {
            int index = page * PAGE + slot;
            items.add(index < stacks.size() ? stacks.get(index).copy() : ItemStack.EMPTY);
        }
        var worn = new ArrayList<ItemStack>(Accessories.COUNT);
        for (int slot = 0; slot < Accessories.COUNT; slot++)
            worn.add(vault == Vault.ACCESSORIES ? Accessories.pouch(player).getItem(slot).copy() : ItemStack.EMPTY);
        var bonuses = new ArrayList<Bonus>();
        if (vault == Vault.ACCESSORIES) {
            for (var stat : AccessoryRolls.Stat.values())
                bonuses.add(new Bonus(AccessoryRolls.total(player, stat), AccessoryBalance.cap(stat)));
        }
        var view = new State(vault, page, stacks.size(), ++revision, List.copyOf(items), List.copyOf(worn),
                List.copyOf(bonuses));
        var carried = new ArrayList<ItemStack>(INVENTORY);
        for (int slot = 0; slot < INVENTORY; slot++) carried.add(player.getInventory().getItem(slot).copy());
        VIEWS.put(player, new OpenView(view, List.copyOf(carried)));
        return view;
    }

    static boolean transfer(ServerPlayer player, Vault vault, Action action, int page, int slot) {
        var store = player.getData(STORAGE).items(vault);
        var inventory = player.getInventory();
        return switch (action) {
            case DEPOSIT -> {
                if (slot < 0 || slot >= INVENTORY || !accepts(vault, inventory.getItem(slot))) yield false;
                store.add(inventory.removeItemNoUpdate(slot));
                inventory.setChanged();
                yield true;
            }
            case QUICK_EQUIP -> {
                if (vault != Vault.ACCESSORIES || slot < 0 || slot >= INVENTORY
                        || !Accessories.accepts(inventory.getItem(slot))) yield false;
                var pouch = Accessories.pouch(player);
                // Move the actual stack once, preserving all rarity and rolled components.
                var incoming = inventory.removeItemNoUpdate(slot);
                for (int free = 0; free < Accessories.COUNT && !incoming.isEmpty(); free++) {
                    if (SlotProgression.accessoryUnlocked(player,free)&&pouch.getItem(free).isEmpty()) pouch.setItem(free, incoming.split(1));
                }
                // Only overflow goes to the vault; never replace an occupied slot.
                if (!incoming.isEmpty()) store.add(incoming);
                inventory.setChanged();
                yield true;
            }
            case WITHDRAW, EQUIP -> {
                if (slot < 0 || slot >= PAGE || page < 0 || page > Math.max(0, (store.size() - 1) / PAGE)) yield false;
                int index = page * PAGE + slot;
                if (index >= store.size()) yield false;
                var stack = store.get(index);
                if (vault == Vault.REWARDS && (player.isCreative() || player.isSpectator())) yield false;
                if (vault == Vault.RELICS && superBallIndex(stack)>0) yield false;
                if (action == Action.WITHDRAW) {
                    if (!returnToInventory(inventory, stack)) yield false;
                    store.remove(index);
                } else {
                    if (vault != Vault.ACCESSORIES || !Accessories.accepts(stack)) yield false;
                    var pouch = Accessories.pouch(player);
                    int free = 0;
                    while (free < Accessories.COUNT && (!SlotProgression.accessoryUnlocked(player,free)||!pouch.getItem(free).isEmpty())) free++;
                    if (free == Accessories.COUNT) yield false;
                    pouch.setItem(free, stack.split(1));
                    if (stack.isEmpty()) store.remove(index);
                }
                yield true;
            }
            case STOW_WORN, UNEQUIP -> {
                if (vault != Vault.ACCESSORIES || slot < 0 || slot >= Accessories.COUNT) yield false;
                var pouch = Accessories.pouch(player);
                var stack = pouch.getItem(slot);
                if (!Accessories.accepts(stack)) yield false;
                if (action == Action.UNEQUIP && !returnToInventory(inventory, stack)) yield false;
                var moved = pouch.removeItemNoUpdate(slot);
                if (action == Action.STOW_WORN) store.add(moved);
                pouch.setChanged();
                yield true;
            }
            case CLAIM_ALL -> {
                if (vault != Vault.REWARDS || player.isCreative() || player.isSpectator()) yield false;
                boolean any = false;
                for (var it = store.iterator(); it.hasNext();) {
                    if (returnToInventory(inventory, it.next())) { it.remove(); any = true; }
                }
                yield any;
            }
            case REFUND_WISH -> vault == Vault.REWARDS && DragonWishes.refund(player);
            case SUPER_SUMMON -> vault == Vault.RELICS && DragonWishes.summonSuper(player);
            case MASTERY_CREDITS -> vault == Vault.REWARDS && DragonWishes.claimMastery(player);
            case REOPEN_WISH -> vault == Vault.REWARDS && DragonWishes.reopen(player);
            case OPEN -> false;
        };
    }

    /** Check room for the whole stack before modifying either inventory, including in Creative. */
    static boolean returnToInventory(Inventory inventory, ItemStack stack) {
        int remaining = stack.getCount();
        int limit = stack.getMaxStackSize();
        for (int slot = 0; slot < INVENTORY && remaining > 0; slot++) {
            var existing = inventory.getItem(slot);
            if (existing.isEmpty()) remaining -= limit;
            else if (ItemStack.isSameItemSameComponents(existing, stack))
                remaining -= Math.max(0, limit - existing.getCount());
        }
        if (remaining > 0) return false;
        var incoming = stack.copy();
        for (int slot = 0; slot < INVENTORY && !incoming.isEmpty(); slot++) {
            var existing = inventory.getItem(slot);
            if (existing.isEmpty()) inventory.setItem(slot, incoming.split(limit));
            else if (ItemStack.isSameItemSameComponents(existing, incoming))
                existing.grow(incoming.split(Math.max(0, limit - existing.getCount())).getCount());
        }
        inventory.setChanged();
        return true;
    }

    static int superBallIndex(ItemStack s){if(s.isEmpty())return 0;for(int i=1;i<=7;i++)if(s.is(MaxMod.superBall(i)))return i;return 0;}
    static int nextSuperBall(ServerPlayer p){int bits=0;for(var stack:p.getData(STORAGE).relics){int i=superBallIndex(stack);if(i>0)bits|=1<<(i-1);}for(int i=1;i<=7;i++)if((bits&(1<<(i-1)))==0)return i;return 0;}
    static void addSuperBall(ServerPlayer p,int star){if(nextSuperBall(p)==star)p.getData(STORAGE).relics.add(new ItemStack(MaxMod.superBall(star)));}
    static boolean consumeSuperBalls(ServerPlayer p){if(nextSuperBall(p)!=0)return false;p.getData(STORAGE).relics.removeIf(s->superBallIndex(s)>0);return true;}
    /** Queue earned items, not loot drops. Stack rolls are fixed before claiming. */
    static void reward(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty() || player.isCreative() || player.isSpectator()) return;
        AccessoryRolls.ensureRoll(player, stack);
        var store = player.getData(STORAGE);
        while (!stack.isEmpty()) store.rewards.add(stack.split(stack.getMaxStackSize()));
        player.sendSystemMessage(Component.literal("Reward available in Veil Matrix > Rewards."), true);
    }
    static boolean rewardOnce(ServerPlayer player, String transaction, java.util.List<ItemStack> stacks) {
        var store = player.getData(STORAGE);
        if (!store.rewardTransactions.add(transaction)) return false;
        for (var stack : stacks) reward(player, stack);
        return true;
    }
    private static final class Store implements ValueIOSerializable {
        private final List<ItemStack> accessories = new ArrayList<>();
        private final List<ItemStack> relics = new ArrayList<>();
        private final List<ItemStack> rewards = new ArrayList<>();
        private final java.util.Set<String> rewardTransactions = new java.util.HashSet<>();

        List<ItemStack> items(Vault vault) { return switch(vault) { case ACCESSORIES -> accessories; case RELICS -> relics; case REWARDS -> rewards; }; }


        @Override public void serialize(ValueOutput output) {
            output.putInt("version", DATA_VERSION);
            var transactions = output.list("reward_transactions", com.mojang.serialization.Codec.STRING);
            for (String tx : rewardTransactions) transactions.add(tx);
            for (Vault vault : Vault.values()) {
                var serialized = output.list(vault.name(), ItemStack.CODEC);
                for (var stack : items(vault)) serialized.add(stack);
            }
        }

        @Override public void deserialize(ValueInput input) {
            rewardTransactions.clear();
            for(String tx : input.listOrEmpty("reward_transactions", com.mojang.serialization.Codec.STRING)) rewardTransactions.add(tx);
            for (Vault vault : Vault.values()) {
                var items = items(vault);
                items.clear();
                for (var stack : input.listOrEmpty(vault.name(), ItemStack.CODEC)) if (!stack.isEmpty()) items.add(stack);
            }
        }
    }
}

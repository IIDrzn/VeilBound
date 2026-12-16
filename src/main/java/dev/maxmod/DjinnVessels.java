package dev.maxmod;

import java.util.UUID;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;

/** Server-authoritative Metal Vessel item binding. Djinn identity is independent of the base item. */
public final class DjinnVessels {
    private static final String DJINN = "veilbound_metal_vessel_djinn";
    private static final String OWNER = "veilbound_metal_vessel_owner";
    private static final String INSTANCE = "veilbound_metal_vessel_instance";
    private static final String VERSION = "veilbound_metal_vessel_version";

    // Third-party weapon compatibility must be explicitly opted in after auditing relic exclusions.
    public static final TagKey<Item> ELIGIBLE = TagKey.create(Registries.ITEM, MaxMod.id("metal_vessel_eligible"));
    public static final TagKey<Item> EXCLUDED = TagKey.create(Registries.ITEM, MaxMod.id("metal_vessel_excluded"));

    public enum Djinn {
        AMON("amon", "Amon");

        public final String id;
        public final String label;

        Djinn(String id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    private DjinnVessels() {}

    private static CompoundTag data(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    /** Treat malformed/unknown bindings as occupied too, so a future or damaged vessel is not overwritten. */
    public static boolean isMetalVessel(ItemStack stack) {
        return !stack.isEmpty() && data(stack).contains(DJINN);
    }

    public static Djinn djinn(ItemStack stack) {
        if (!isMetalVessel(stack)) return null;
        String id = data(stack).getStringOr(DJINN, "");
        for (Djinn djinn : Djinn.values()) if (djinn.id.equals(id)) return djinn;
        return null;
    }

    public static boolean owned(ServerPlayer player, ItemStack stack) {
        return djinn(stack) != null
                && data(stack).read(OWNER, UUIDUtil.CODEC).filter(player.getUUID()::equals).isPresent()
                && data(stack).read(INSTANCE, UUIDUtil.CODEC).isPresent();
    }

    public static boolean eligible(ItemStack stack) {
        if (stack.isEmpty() || stack.getCount() != 1 || isMetalVessel(stack)
                || stack.is(MaxMod.ASAUCHI.get()) || stack.is(EXCLUDED)
                || MatrixStorage.accepts(MatrixStorage.Vault.RELICS, stack)
                || AmonWeaponEquip.proxy(stack)) return false;
        boolean vanilla = "minecraft".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace());
        boolean supportedWeapon = stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES)
                || stack.is(Items.BOW) || stack.is(Items.TRIDENT);
        return vanilla ? supportedWeapon : stack.is(ELIGIBLE);
    }

    /** Changes only the vessel-specific CustomData keys; retains the original item and every other component. */
    static boolean bind(ServerPlayer player, ItemStack stack, Djinn djinn) {
        if (player.isSpectator() || !eligible(stack)) return false;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.putString(DJINN, djinn.id);
            tag.store(OWNER, UUIDUtil.CODEC, player.getUUID());
            tag.store(INSTANCE, UUIDUtil.CODEC, UUID.randomUUID());
            tag.putInt(VERSION, 1);
        });
        player.getInventory().setChanged();
        return true;
    }

    /** Derived tooltip, rather than overwriting the base weapon's name or lore. */
    static void tooltip(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!isMetalVessel(stack)) return;
        Djinn kind = djinn(stack);
        event.getToolTip().add(Component.literal(kind == null ? "Metal Vessel — Unknown Djinn"
                : "Metal Vessel — " + kind.label).withStyle(net.minecraft.ChatFormatting.GOLD));
        event.getToolTip().add(Component.literal("Dormant").withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    static LiteralArgumentBuilder<CommandSourceStack> commands() {
        var root = Commands.literal("djinn")
                .requires(source -> Commands.LEVEL_GAMEMASTERS.check(source.permissions()));
        var bind = Commands.literal("bind");
        var give = Commands.literal("give");
        for (Djinn kind : Djinn.values()) {
            bind.then(Commands.literal(kind.id).executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                ItemStack held = player.getMainHandItem();
                if (!bind(player, held, kind)) {
                    ctx.getSource().sendFailure(Component.literal(
                            "Hold one eligible unbound weapon. Existing relics and Metal Vessels cannot be bound."));
                    return 0;
                }
                AmonMastery.discover(player, kind);
                ctx.getSource().sendSuccess(() -> Component.literal(kind.label + " bound to ")
                        .append(held.getHoverName()), false);
                return 1;
            }));
            give.then(Commands.literal(kind.id).executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                if (player.isSpectator()) return 0;
                if (player.getInventory().getFreeSlot() < 0) {
                    ctx.getSource().sendFailure(Component.literal("Inventory full; no test vessel was awarded."));
                    return 0;
                }
                ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
                if (!bind(player, sword, kind)) return 0;
                if (!player.getInventory().add(sword)) {
                    ctx.getSource().sendFailure(Component.literal("Inventory full; no test vessel was awarded."));
                    return 0;
                }
                player.getInventory().setChanged();
                AmonMastery.discover(player, kind);
                ctx.getSource().sendSuccess(() -> Component.literal("Granted " + kind.label + " test Metal Vessel (netherite sword)."), false);
                return 1;
            }));
        }
        root.then(bind).then(give);
        var mastery = Commands.literal("mastery");
        for (Djinn kind : Djinn.values()) {
            mastery.then(Commands.literal(kind.id)
                    .executes(ctx -> {
                        var player = ctx.getSource().getPlayerOrException();
                        ctx.getSource().sendSuccess(() -> Component.literal(kind.label + " mastery M"
                                + AmonMastery.rank(player, kind) + " | " + AmonMastery.credits(player, kind)
                                + "/" + AmonMastery.MAX), false);
                        return 1;
                    })
                    .then(Commands.argument("rank", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 5))
                            .executes(ctx -> {
                                var player = ctx.getSource().getPlayerOrException();
                                int rank = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "rank");
                                if (!AmonMastery.setRank(player, kind, rank)) {
                                    ctx.getSource().sendFailure(Component.literal("Discover the Djinn and enter Creative to preview mastery."));
                                    return 0;
                                }
                                ctx.getSource().sendSuccess(() -> Component.literal(kind.label + " mastery set to M" + rank), false);
                                return 1;
                            })));
        }
        root.then(mastery);
        var cast = Commands.literal("cast");
        for (var technique : AmonCombat.Technique.values()) {
            cast.then(Commands.literal(technique.id).executes(ctx -> {
                var player = ctx.getSource().getPlayerOrException();
                if (!AmonCombat.cast(player, technique)) {
                    ctx.getSource().sendFailure(Component.literal("Amon rehearsal unavailable: check vessel, mastery M"
                            + technique.rank + ", incompatible actions and cooldown (" + AmonCombat.remaining(player, technique) + " ticks)."));
                    return 0;
                }
                ctx.getSource().sendSuccess(() -> Component.literal("Cast " + technique.label), false);
                return 1;
            }));
        }
        root.then(cast);
        var form = Commands.literal("form");
        for(int stage=1;stage<=2;stage++){
            final int selected=stage;
            form.then(Commands.literal(stage==1?"partial":"full").executes(ctx->{
                var player=ctx.getSource().getPlayerOrException();
                if(!AmonCombat.form(player,selected)){
                    ctx.getSource().sendFailure(Component.literal("Amon form unavailable: hold your owned vessel, meet mastery and recovery requirements, and end other forms."));
                    return 0;
                }
                ctx.getSource().sendSuccess(()->Component.literal("Amon form: "+(AmonForm.stage(player)==0?"ended":selected==1?"Partial":"Full")),false);
                return 1;
            }));
        }
        root.then(form);
        var equip = Commands.literal("equip");
        for (var stance : AmonWeaponEquip.Stance.values()) {
            equip.then(Commands.literal(stance.name().toLowerCase(java.util.Locale.ROOT)).executes(ctx -> {
                var player = ctx.getSource().getPlayerOrException();
                if (!AmonWeaponEquip.equip(player, stance)) {
                    ctx.getSource().sendFailure(Component.literal("Hold your Amon vessel or active sword, close inventory screens and finish incompatible actions."));
                    return 0;
                }
                ctx.getSource().sendSuccess(() -> Component.literal("Amon Weapon Equip: " + stance.label), false);
                return 1;
            }));
        }
        // Canonical command name; keep the original melting command for saved test scripts.
        equip.then(Commands.literal("saiqa").executes(ctx -> {
            var player = ctx.getSource().getPlayerOrException();
            if (!AmonWeaponEquip.equip(player, AmonWeaponEquip.Stance.MELTING)) {
                ctx.getSource().sendFailure(Component.literal("Hold your Amon vessel or active sword."));
                return 0;
            }
            ctx.getSource().sendSuccess(() -> Component.literal("Amon Weapon Equip: Amol Saiqa"), false);
            return 1;
        }));
        root.then(equip);
        for(String resourceCommand:new String[]{"heat","saturation"})root.then(Commands.literal(resourceCommand).then(Commands.literal("set")
                .then(Commands.argument("value", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, AmonHeat.MAX))
                        .executes(ctx -> {
                            var player = ctx.getSource().getPlayerOrException();
                            int value = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "value");
                            if (!AmonWeaponEquip.setHeat(player, value)) {
                                ctx.getSource().sendFailure(Component.literal("Equip Amon in Creative first."));
                                return 0;
                            }
                            ctx.getSource().sendSuccess(() -> Component.literal("Amon Thermal Saturation: " + AmonHeat.stage(value).label + " (" + value + "/100)"), false);
                            return 1;
                        }))));
        root.then(Commands.literal("restore").executes(ctx -> {
            var player = ctx.getSource().getPlayerOrException();
            if (player.containerMenu != player.inventoryMenu || !player.containerMenu.getCarried().isEmpty()
                    || !AmonWeaponEquip.restore(player)) {
                ctx.getSource().sendFailure(Component.literal("No restorable vessel, inventory busy or full; the original remains in escrow if present."));
                return 0;
            }
            ctx.getSource().sendSuccess(() -> Component.literal("Original Metal Vessel restored."), false);
            return 1;
        }));
        root.then(Commands.literal("status").executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            ItemStack held = player.getMainHandItem();
            if (AmonWeaponEquip.proxy(held)) {
                ctx.getSource().sendSuccess(() -> Component.literal(AmonWeaponEquip.report(player)), false);
                return 1;
            }
            Djinn kind = djinn(held);
            if (kind == null) {
                ctx.getSource().sendFailure(Component.literal(isMetalVessel(held)
                        ? "Unknown or damaged Metal Vessel binding." : "Hold a bound Metal Vessel."));
                return 0;
            }
            if (owned(player, held)) AmonMastery.discover(player, kind);
            ctx.getSource().sendSuccess(() -> Component.literal(kind.label + " | M" + AmonMastery.rank(player, kind) + " | dormant | "
                    + (owned(player, held) ? "owner confirmed" : "not your vessel") + " | ")
                    .append(held.getHoverName()), false);
            return 1;
        }));
        return root;
    }
}

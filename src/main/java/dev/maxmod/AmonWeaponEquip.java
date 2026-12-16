package dev.maxmod;

import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Creative rehearsal of a true item-type change. Original vessel is held in a
 * persistent server attachment, not inside a copyable display sword.
 * Production activation, mastery, combat budgets and visuals are separate work.
 */
final class AmonWeaponEquip {
    static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MaxMod.ID);
    private static final Supplier<AttachmentType<State>> EQUIP = TYPES.register("djinn_weapon_escrow",
            () -> AttachmentType.serializable(ignored -> new State()).copyOnDeath().build());
    private static final String TOKEN = "amon_equip_token";

    enum Stance {
        MELTING("Amol Saiqa"), ROYAL("Royal Sword");
        final String label;
        Stance(String label) { this.label = label; }
        ItemStack create(UUID token) {
            var stack = new ItemStack(this == MELTING ? MaxMod.AMON_MELTING.get() : MaxMod.AMON_ROYAL.get());
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.store(TOKEN, UUIDUtil.CODEC, token));
            return stack;
        }
    }

    private AmonWeaponEquip() {}
    static boolean proxy(ItemStack stack) {
        return stack.is(MaxMod.AMON_MELTING.get()) || stack.is(MaxMod.AMON_ROYAL.get());
    }
    private static State state(ServerPlayer player) { return player.getData(EQUIP); }

    private static boolean valid(ItemStack stack, State state) {
        return !state.original.isEmpty() && state.token != null && stack.getCount() == 1 && proxy(stack)
                && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()
                .read(TOKEN, UUIDUtil.CODEC).filter(state.token::equals).isPresent();
    }
    private static boolean allowed(ServerPlayer p) {
        return p.isAlive() && !p.isSpectator()
                && !HeavenlyRestriction.active(p) && !Fullbring.sealed(p)
                && !TemporalMagic.locked(p) && !CurtainVeils.noMagic(p)
                && p.containerMenu == p.inventoryMenu && p.containerMenu.getCarried().isEmpty();
    }

    static boolean equip(ServerPlayer player, Stance stance) {
        if (!allowed(player) || !MagicCasting.relicAvailable(player) || AmonCombat.extremeBusy(player)) return false;
        if (AmonMastery.rank(player,DjinnVessels.Djinn.AMON)<(stance==Stance.ROYAL?3:2)) return false;
        var state = state(player);
        var held = player.getMainHandItem();
        if (!state.original.isEmpty()) {
            if (!valid(held, state)) return false;
            player.setItemInHand(InteractionHand.MAIN_HAND, stance.create(state.token));
        } else {
            if (DjinnVessels.djinn(held) != DjinnVessels.Djinn.AMON || !DjinnVessels.owned(player, held)
                    || held.getCount() != 1 || proxy(held)) return false;
            AmonMastery.discover(player, DjinnVessels.Djinn.AMON);
            var token = UUID.randomUUID();
            var equipped = stance.create(token);
            state.original = held.copy();
            state.token = token;
            state.heat = 0;
            player.setItemInHand(InteractionHand.MAIN_HAND, equipped);
        }
        AmonEquipCycle.rememberSword(player,stance);
        applyHeatModel(player, state);
        AmonVisualNetwork.send(player,AmonVisualNetwork.EQUIP,player.position(),player.getEyePosition(),.65);
        player.getInventory().setChanged();
        return true;
    }

    /** Returns original once; if inventory is full the attachment retains it until space is available. */
    static boolean restore(ServerPlayer player) {
        var state = state(player);
        if (state.original.isEmpty()) return false;
        if (valid(player.getMainHandItem(), state)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, state.original);
        } else if (!MatrixStorage.returnToInventory(player.getInventory(), state.original)) {
            return false;
        }
        AmonForm.end(player);
        AmonCombat.clearWard(player);
        AmonCombat.endAbsorption(player);
        AmonCombat.endSustained(player);
        state.original = ItemStack.EMPTY;
        state.token = null;
        state.heat = 0;
        player.getInventory().setChanged();
        scrub(player, ItemStack.EMPTY);
        return true;
    }

    private static void scrub(ServerPlayer p, ItemStack keep) {
        boolean changed = false;
        var inventory = p.getInventory();
        for (int slot = 0; slot < MatrixStorage.INVENTORY; slot++) {
            var item = inventory.getItem(slot);
            if (item != keep && proxy(item)) {
                inventory.setItem(slot, ItemStack.EMPTY);
                changed = true;
            }
        }
        if (proxy(p.getOffhandItem())) {
            p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            changed = true;
        }
        if (changed) inventory.setChanged();
    }

    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !p.isAlive()) return;
        var state = state(p);
        var held = p.getMainHandItem();
        if (p.tickCount % 20 == 0 && DjinnVessels.djinn(held) == DjinnVessels.Djinn.AMON
                && DjinnVessels.owned(p, held)) AmonMastery.discover(p, DjinnVessels.Djinn.AMON);
        if (allowed(p) && valid(held, state)) {
            scrub(p, held);
            if (p.tickCount % 20 == 0) sampleHeat(p, state);
            applyHeatModel(p, state);
            return;
        }
        // Delete invalid or abandoned proxies first to free their slots for the real item.
        scrub(p, ItemStack.EMPTY);
        if (!state.original.isEmpty() && p.containerMenu == p.inventoryMenu
                && p.containerMenu.getCarried().isEmpty()) restore(p);
    }

    static boolean active(ServerPlayer p) { return allowed(p) && valid(p.getMainHandItem(), state(p)); }
    static boolean matches(ServerPlayer p, Stance stance) {
        return active(p) && p.getMainHandItem().is(stance == Stance.MELTING ? MaxMod.AMON_MELTING.get() : MaxMod.AMON_ROYAL.get());
    }
    static int heat(ServerPlayer p) { return active(p) ? state(p).heat : 0; }
    static boolean canPreview(ServerPlayer p) {
        var held = p.getMainHandItem();
        if (!allowed(p) || !MagicCasting.relicAvailable(p)) return false;
        if (active(p)) return true;
        return state(p).original.isEmpty() && DjinnVessels.djinn(held) == DjinnVessels.Djinn.AMON && DjinnVessels.owned(p, held);
    }

    static boolean absorb(ServerPlayer p) {
        if (!active(p)) return false;
        var state = state(p);
        boolean compatibleSource = sampleHeat(p, state, true);
        applyHeatModel(p, state);
        return compatibleSource;
    }

    private static void sampleHeat(ServerPlayer p, State state) { sampleHeat(p, state, false); }
    private static boolean sampleHeat(ServerPlayer p, State state, boolean deliberate) {
        var level = p.level();
        var center = p.blockPosition();
        boolean fire = false, lava = false;
        for (var pos : net.minecraft.core.BlockPos.betweenClosed(center.offset(-3,-3,-3), center.offset(3,3,3))) {
            if (pos.distSqr(center) > 9 || !level.isInWorldBounds(pos) || !level.hasChunkAt(pos)) continue;
            if (level.getFluidState(pos).is(net.minecraft.tags.FluidTags.LAVA)) { lava = true; break; }
            var block = level.getBlockState(pos);
            fire |= block.is(net.minecraft.world.level.block.Blocks.FIRE)
                    || block.is(net.minecraft.world.level.block.Blocks.SOUL_FIRE);
        }
        int form = AmonForm.stage(p);
        if (deliberate) {
            if (fire || lava) state.heat = AmonHeat.clamp(state.heat + (lava ? 24 : 12) * (form + 2) / 2);
        } else {
            // The approved upkeep rate replaces ambient decay during sustained modes; preserve environmental gains.
            int sampled = !fire&&!lava&&(AmonCombat.sustainedMelee(p)||AmonCombat.chargingPhoenix(p))?state.heat:AmonHeat.sample(state.heat, fire, lava);
            state.heat = AmonHeat.clamp(sampled + (fire || lava ? form * (lava ? 2 : 1) : 0));
        }
        return fire || lava;
    }

    private static void applyHeatModel(ServerPlayer p, State state) {
        var held = p.getMainHandItem();
        if (!valid(held, state)) return;
        String name = held.is(MaxMod.AMON_MELTING.get()) ? "amon_melting" : "amon_royal";
        var stage = AmonHeat.stage(state.heat);
        var model = MaxMod.id(stage == AmonHeat.Stage.DORMANT ? name
                : name + "_" + stage.name().toLowerCase(java.util.Locale.ROOT));
        if (!model.equals(held.get(DataComponents.ITEM_MODEL))) {
            held.set(DataComponents.ITEM_MODEL, model);
            p.getInventory().setChanged();
        }
    }

    /** Called exactly at a compatible external technique's committed activation/release. */
    static void externalFireCommitted(ServerPlayer p,Spell spell){
        if(spell==null||spell.djinn()||spell.retired()||spell.passive()||spell.category==Spell.Category.FORMS
                ||spell.element()!=Spell.Element.FIRE||!active(p))return;
        gainSaturation(p,AmonHeat.externalFireGain(spell.tier.name()));
    }
    static void gainSaturation(ServerPlayer p,int amount){
        if(!active(p)||amount<=0)return;
        var s=state(p);
        s.heat=AmonHeat.gain(s.heat,amount);
        applyHeatModel(p,s);
    }
    static boolean spendSaturation(ServerPlayer p,int amount){
        if(!active(p)||amount<0||state(p).heat<amount)return false;
        var s=state(p);s.heat=AmonHeat.drain(s.heat,amount);applyHeatModel(p,s);return true;
    }
    static boolean setHeat(ServerPlayer p, int value) {
        var state = state(p);
        if (!p.isCreative() || !allowed(p) || !valid(p.getMainHandItem(), state)) return false;
        state.heat = AmonHeat.clamp(value);
        applyHeatModel(p, state);
        return true;
    }

    private record BladeContact(net.minecraft.server.level.ServerLevel level,int tick,UUID target){}
    private static final java.util.Map<ServerPlayer,BladeContact> CONTACTS=new java.util.WeakHashMap<>();
    private static boolean ownedBlade(ServerPlayer p){
        var held=p.getMainHandItem();
        return active(p)||DjinnVessels.djinn(held)==DjinnVessels.Djinn.AMON&&DjinnVessels.owned(p,held);
    }
    static void attack(AttackEntityEvent event) {
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        CONTACTS.remove(p);
        var held=p.getMainHandItem();
        if(proxy(held)&&(!allowed(p)||!valid(held,state(p))||AmonCombat.extremeBusy(p)||AmonCombat.sustainedMelee(p))){event.setCanceled(true);return;}
        if(!event.isCanceled()&&allowed(p)&&ownedBlade(p)&&MagicCasting.relicAvailable(p)
                &&event.getTarget() instanceof net.minecraft.world.entity.LivingEntity target&&AdvancedMagic.canHit(p,target))
            CONTACTS.put(p,new BladeContact(p.level(),p.tickCount,event.getTarget().getUUID()));
    }
    static void bladeHit(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event){
        if(event.getInflictedDamage()<=0||!(event.getSource().getDirectEntity() instanceof ServerPlayer p)
                ||!event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK))return;
        var c=CONTACTS.get(p);
        if(c==null||c.level()!=p.level()||c.tick()!=p.tickCount||!c.target().equals(event.getEntity().getUUID()))return;
        CONTACTS.remove(p);
        if(allowed(p)&&ownedBlade(p)){
            AmonMastery.discover(p,DjinnVessels.Djinn.AMON);
            if(event.getEntity() instanceof net.minecraft.world.entity.monster.Enemy)AmonMastery.practice(p,DjinnVessels.Djinn.AMON);
            gainSaturation(p,AmonHeat.BLADE_GAIN);
        }
    }

    static String report(ServerPlayer p) {
        var state = state(p);
        if (state.original.isEmpty()) return "No active Amon Weapon Equip.";
        if (!valid(p.getMainHandItem(), state)) return "Original vessel held for recovery; free an inventory slot.";
        return "Amon | M" + AmonMastery.rank(p, DjinnVessels.Djinn.AMON) + " | "
                + (p.getMainHandItem().is(MaxMod.AMON_MELTING.get()) ? Stance.MELTING.label : Stance.ROYAL.label)
                + " | Thermal Saturation: " + AmonHeat.stage(state.heat).label + " (" + state.heat + "/100)"
                + " | original vessel: " + state.original.getHoverName().getString();
    }

    private static final class State implements ValueIOSerializable {
        ItemStack original = ItemStack.EMPTY;
        UUID token;
        int heat;
        @Override public void serialize(ValueOutput output) {
            var items = output.list("original", ItemStack.CODEC);
            if (!original.isEmpty()) items.add(original);
            if (token != null) output.putString("token", token.toString());
            output.putInt("heat", AmonHeat.clamp(heat));
        }
        @Override public void deserialize(ValueInput input) {
            original = ItemStack.EMPTY;
            for (var item : input.listOrEmpty("original", ItemStack.CODEC)) {
                if (!item.isEmpty()) { original = item; break; }
            }
            try { token = UUID.fromString(input.getStringOr("token", "")); }
            catch (IllegalArgumentException ignored) { token = null; }
            heat = original.isEmpty() ? 0 : AmonHeat.clamp(input.getIntOr("heat", 0));
        }
    }
}

package dev.maxmod;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

final class AsauchiItem extends Item {
    private static final String OWNER = "soul_reaper_owner";
    private static final String INSTANCE = "soul_reaper_relic";
    private static final Component AWAKENED_NAME = Component.translatable("item.maxmod.awakened_zanpakuto");

    AsauchiItem(Properties properties) {
        super(properties);
    }

    static boolean wield(ServerPlayer player, ItemStack stack) {
        if (!stack.is(MaxMod.ASAUCHI.get())) return false;
        var data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (data.contains(OWNER)) return data.read(OWNER, UUIDUtil.CODEC).filter(player.getUUID()::equals).isPresent();
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            tag.store(OWNER, UUIDUtil.CODEC, player.getUUID());
            tag.store(INSTANCE, UUIDUtil.CODEC, UUID.randomUUID());
            tag.putInt("soul_reaper_relic_version", 1);
        });
        player.getInventory().setChanged();
        SoulReaperAwakening.bound(player);
        return true;
    }

    static boolean owned(ServerPlayer player, ItemStack stack) {
        return stack.is(MaxMod.ASAUCHI.get()) && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().read(OWNER, UUIDUtil.CODEC).filter(player.getUUID()::equals).isPresent();
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isShiftKeyDown()) {
            return player instanceof ServerPlayer caster && hand == InteractionHand.MAIN_HAND && SoulReaperShikai.toggle(caster)
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer caster) {
            if (caster.isSpectator() || !wield(caster, caster.getItemInHand(hand))) {
                caster.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.foreign"), true);
                return InteractionResult.FAIL;
            }
            SoulReaperTraining.use(caster);
        }
        return InteractionResult.SUCCESS;
    }

    static UUID relic(ServerPlayer player, ItemStack stack) {
        if (!owned(player, stack)) return null;
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().read(INSTANCE, UUIDUtil.CODEC).orElse(null);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        if (!slotChanged && oldStack.is(this) && newStack.is(this)) {
            var oldData = oldStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            var newData = newStack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            var relic = oldData.read(INSTANCE, UUIDUtil.CODEC);
            if (relic.isPresent() && relic.equals(newData.read(INSTANCE, UUIDUtil.CODEC))) return false;
        }
        return super.shouldCauseReequipAnimation(oldStack, newStack, slotChanged);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
        if (!(owner instanceof ServerPlayer player) || player.isSpectator()) return;
        if ((slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND) && wield(player, stack)) {
            applyManifestation(player, stack);
        } else if (MaxMod.id("shikai_zangetsu").equals(stack.get(DataComponents.ITEM_MODEL))
                || MaxMod.id("tensa_zangetsu").equals(stack.get(DataComponents.ITEM_MODEL))
                || MaxMod.id("vasto_tensa_zangetsu").equals(stack.get(DataComponents.ITEM_MODEL))
                || MaxMod.id("dangai_zangetsu").equals(stack.get(DataComponents.ITEM_MODEL))
                || MaxMod.id("mugetsu_concealed").equals(stack.get(DataComponents.ITEM_MODEL))) {
            if (owned(player, stack)) applyManifestation(player, stack);
            else {
                stack.set(DataComponents.ITEM_MODEL, MaxMod.id("asauchi"));
                stack.set(DataComponents.ITEM_NAME, Component.translatable("item.maxmod.asauchi"));
            }
        }
    }

    static void applyManifestation(ServerPlayer player, ItemStack stack) {
        boolean awakened = !HeavenlyRestriction.active(player)&&SoulReaperAwakening.revealed(player) && !Fullbring.zanpakutoSealed(player);
        boolean shikai = awakened && stack == player.getMainHandItem() && SoulReaperShikai.active(player);
        boolean dangai = stack == player.getMainHandItem() && Dangai.active(player);
        // Vasto Lorde uses the Bankai model, not a second form or its stat budget.
        boolean vasto=awakened&&stack==player.getMainHandItem()&&owned(player,stack)
                &&(HollowMagic.sudo(player)||HollowRebirth.active(player)&&!HollowRebirth.entering(player));
        boolean bankai = vasto || shikai && SoulReaperShikai.bankai(player);
        var model = MaxMod.id(dangai ? Dangai.weaponModel(player)
                : vasto ? "vasto_tensa_zangetsu" : bankai ? "tensa_zangetsu" : shikai ? "shikai_zangetsu" : awakened ? "awakened_zanpakuto" : "asauchi");
        if (model.equals(stack.get(DataComponents.ITEM_MODEL))) return;
        stack.set(DataComponents.ITEM_MODEL, model);
        stack.set(DataComponents.ITEM_NAME, dangai ? Component.translatable("item.maxmod.dangai_zangetsu")
                : bankai ? Component.translatable("item.maxmod.tensa_zangetsu")
                : shikai ? Component.translatable("item.maxmod.shikai_zangetsu")
                : awakened ? AWAKENED_NAME : Component.translatable("item.maxmod.asauchi"));
        player.getInventory().setChanged();
    }
}

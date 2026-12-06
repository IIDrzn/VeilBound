package dev.maxmod;

import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

final class DelversCompassItem extends Item {
    DelversCompassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer user)) return InteractionResult.SUCCESS;
        var sites = TrialSite.forDimension(level.dimension());
        if (sites.isEmpty()) {
            user.sendSystemMessage(Component.translatable("message.maxmod.delver.overworld"), true);
            return InteractionResult.FAIL;
        }
        CustomData stored = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        String mode = level.dimension() == Level.OVERWORLD ? "trial"
                : level.dimension() == HuecoTravel.LEVEL ? "hueco" : level.dimension().identifier().getPath();
        int index = Math.floorMod(stored.copyTag().getIntOr(mode, 0), sites.size());
        if (user.isShiftKeyDown()) {
            int next = (index + 1) % sites.size();
            CompoundTag tag = stored.copyTag();
            tag.putInt(mode, next);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            stack.remove(DataComponents.LODESTONE_TRACKER);
            user.sendSystemMessage(Component.translatable("message.maxmod.delver.selected", sites.get(next).title()), true);
            return InteractionResult.CONSUME;
        }
        user.getCooldowns().addCooldown(stack, 80);
        TrialSite site = sites.get(index);
        var tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        var target = tracker == null ? null : tracker.target().filter(pos -> pos.dimension() == level.dimension())
                .map(GlobalPos::pos).orElse(null);
        if (target == null) {
            var tag = TagKey.create(Registries.STRUCTURE, MaxMod.id(site.id));
            target = user.level().findNearestMapStructure(tag, user.blockPosition(), 24, false);
            if (target == null) {
                user.sendSystemMessage(Component.translatable("message.maxmod.delver.none", site.title()), true);
                return InteractionResult.FAIL;
            }
            stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), target)), false));
        }
        UtilityMagic.bearing(user, "message.maxmod.delver.bearing", target, site.title());
        return InteractionResult.CONSUME;
    }
}

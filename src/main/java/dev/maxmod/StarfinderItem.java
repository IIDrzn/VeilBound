package dev.maxmod;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;

final class StarfinderItem extends Item {
    private static final TagKey<Structure> OBSERVATORIES = TagKey.create(Registries.STRUCTURE, MaxMod.id("observatories"));
    private static final String[] HEADINGS = {"south", "southwest", "west", "northwest", "north", "northeast", "east", "southeast"};

    StarfinderItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer user)) return InteractionResult.SUCCESS;
        if(level.dimension()==SpacePlanets.LEVEL||SpacePlanets.visitingPlanet(user)){
            user.getCooldowns().addCooldown(stack,60);
            return (level.dimension()==SpacePlanets.LEVEL?SpacePlanets.navigate(user):SpacePlanets.leavePlanet(user))?InteractionResult.CONSUME:InteractionResult.FAIL;
        }
        if (level.dimension() != Level.END) {
            user.sendSystemMessage(Component.translatable("message.maxmod.starfinder.end"), true);
            return InteractionResult.FAIL;
        }
        var end = user.level();
        user.getCooldowns().addCooldown(stack, 60);
        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        BlockPos target = null;
        if (!user.isShiftKeyDown() && tracker != null) {
            target = tracker.target().filter(pos -> pos.dimension() == Level.END).map(GlobalPos::pos).orElse(null);
        }
        if (target == null) {
            target = end.findNearestMapStructure(OBSERVATORIES, user.blockPosition(), 80, false);
            if (target == null) {
                user.sendSystemMessage(Component.translatable("message.maxmod.starfinder.none"), true);
                return InteractionResult.FAIL;
            }
            stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(Level.END, target)), false));
        }

        Vec3 offset = Vec3.atCenterOf(target).subtract(user.position()).multiply(1, 0, 1);
        double distance = offset.horizontalDistance();
        if (distance < 18) {
            user.sendSystemMessage(Component.translatable("message.maxmod.starfinder.near"), true);
        } else {
            int octant = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(-offset.x, offset.z)) / 45), 8);
            user.sendSystemMessage(Component.translatable("message.maxmod.starfinder.point",
                    (int) Math.round(distance), Component.translatable("direction.maxmod." + HEADINGS[octant]),
                    target.getX(), target.getZ()), true);
        }
        Vec3 direction = offset.normalize();
        for (int i = 1; i <= 13; i++) {
            Vec3 light = user.getEyePosition().add(direction.scale(i * .48)).add(0, i * .035, 0);
            end.sendParticles(ParticleTypes.END_ROD, light.x, light.y, light.z, 1, .07, .06, .07, 0);
        }
        return InteractionResult.CONSUME;
    }
}

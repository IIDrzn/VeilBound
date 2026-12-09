package dev.maxmod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;

final class TrainingDummyItem extends Item {
    private final boolean revealTest;
    TrainingDummyItem(Properties properties) { this(properties,false); }
    TrainingDummyItem(Properties properties,boolean revealTest) { super(properties);this.revealTest=revealTest; }

    @Override public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        var position = context.getClickedPos().relative(context.getClickedFace());
        if (player == null || !player.mayBuild() || !level.mayInteract(player, position)) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server && player instanceof ServerPlayer owner) {
            var dummy = MaxMod.TRAINING_DUMMY.get().create(server, EntitySpawnReason.TRIGGERED);
            if (dummy == null) return InteractionResult.FAIL;
            Vec3 at = Vec3.atBottomCenterOf(position);
            float facing = player.getYRot() + 180;
            dummy.snapTo(at.x, at.y, at.z, facing, 0);
            dummy.setYBodyRot(facing);
            dummy.setYHeadRot(facing);
            if (!server.getWorldBorder().isWithinBounds(position) || !server.noCollision(dummy)
                    || !server.getEntities(dummy, dummy.getBoundingBox()).isEmpty()) return InteractionResult.FAIL;
            dummy.assign(owner);
            if(revealTest)dummy.enableRevealTest(server);
            if (!server.addFreshEntity(dummy)) return InteractionResult.FAIL;
            context.getItemInHand().consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}

package dev.maxmod.client;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.maxmod.MaxMod;
import dev.maxmod.PlayerClass;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class SensedMarkers {
    private static final RenderPipeline PIPELINE = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withLocation(MaxMod.id("pipeline/sensed_markers")).withCull(false).withDepthStencilState(Optional.empty()).build();
    private static final RenderType LAYER = RenderType.create("maxmod_sensed_markers",
            RenderSetup.builder(PIPELINE).sortOnUpload().createRenderSetup());
    private static final ContextKey<Frame> FRAME = new ContextKey<>(MaxMod.id("sensed_markers"));
    private static final String[] FLAME = {"...b...", "..bb.b.", "..bb.b.", ".bcb.bb", "bbcwcbb", "bbwwwbb", ".bwwcb.", "..bbb.."};

    private record Marker(Vec3 point, int color, boolean flame) {
        Marker(Vec3 point, int color) { this(point, color, false); }
    }
    private record Frame(List<Marker> targets, Vec3 right, Vec3 up) {}

    @SubscribeEvent
    public static void pipeline(RegisterRenderPipelinesEvent event) { event.registerPipeline(PIPELINE); }

    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event) {
        var game = Minecraft.getInstance();
        if (game.level == null || game.player == null || game.gui.hud.isHidden()) return;
        int[] ids = MagicClient.sensed(game.level.getGameTime());
        var camera = event.getCamera();
        float partial = event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        List<Marker> targets = new ArrayList<>();
        if (ids != null) for (int id : ids) {
            if (game.level.getEntity(id) instanceof LivingEntity mob && mob.isAlive())
                targets.add(new Marker(mob.getPosition(partial).add(0, mob.getBbHeight() * .63, 0).subtract(camera.position()), 0xff2e7de4, true));
        }
        int[] spirits = MagicClient.spiritualSight(game.level.getGameTime());
        if (spirits != null) for (int id : spirits) {
            if (game.level.getEntity(id) instanceof LivingEntity mob && mob.isAlive() && game.player.hasLineOfSight(mob))
                targets.add(new Marker(mob.getPosition(partial).add(0, mob.getBbHeight() + .16, 0)
                        .subtract(camera.position()), 0xaee8f8ff));
        }
        if (!MagicClient.sealed() && MagicClient.playerClass() == PlayerClass.SPIRITUALIST && game.player.isShiftKeyDown()) {
            game.level.getEntitiesOfClass(LivingEntity.class, game.player.getBoundingBox().inflate(8),
                    target -> target instanceof Enemy && target.isAlive() && game.player.distanceToSqr(target) <= 64
                            && game.player.hasLineOfSight(target)).stream()
                    .min(java.util.Comparator.comparingDouble(game.player::distanceToSqr))
                    .ifPresent(target -> targets.add(new Marker(target.getPosition(partial).add(0, target.getBbHeight() + .32, 0)
                            .subtract(camera.position()), 0xdf94e8ec)));
        }
        if (!MagicClient.sealed() && MagicClient.playerClass() == PlayerClass.FIELD_MEDIC && game.player.getTeam() != null) {
            for (var teammate : game.level.players()) {
                if (teammate != game.player && teammate.isAlive() && game.player.isAlliedTo(teammate)
                        && teammate.getHealth() * 2 < teammate.getMaxHealth() && game.player.distanceToSqr(teammate) <= 144
                        && game.player.hasLineOfSight(teammate)) {
                    targets.add(new Marker(teammate.getPosition(partial).add(0, teammate.getBbHeight() + .40, 0)
                            .subtract(camera.position()), 0xdfa5e7ae));
                }
            }
        }
        event.getRenderState().setRenderData(FRAME, new Frame(List.copyOf(targets), new Vec3(camera.leftVector()).scale(-1), new Vec3(camera.upVector())));
    }

    @SubscribeEvent
    public static void render(SubmitCustomGeometryEvent event) {
        Frame frame = event.getLevelRenderState().getRenderData(FRAME);
        if (frame == null || frame.targets().isEmpty()) return;
        event.getSubmitNodeCollector().order(20).submitCustomGeometry(event.getPoseStack(), LAYER, (pose, buffer) -> {
            for (Marker marker : frame.targets()) {
                Vec3 center = marker.point();
                double size = Math.max(.22, Math.min(.46, center.length() * .026));
                if (marker.flame()) {
                    for (int y = 0; y < FLAME.length; y++) for (int x = 0; x < 7; x++) {
                        char pixel = FLAME[y].charAt(x);
                        if (pixel == '.') continue;
                        int color = pixel == 'w' ? 0xffdbfaff : pixel == 'c' ? 0xff56caff : marker.color();
                        double left = (x - 3.5) * size / 4, top = (4 - y) * size / 4;
                        for (int corner = 0; corner < 4; corner++) {
                            double dx = corner == 1 || corner == 2 ? size / 4 : 0;
                            double dy = corner >= 2 ? -size / 4 : 0;
                            Vec3 at = center.add(frame.right().scale(left + dx)).add(frame.up().scale(top + dy));
                            buffer.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(color);
                        }
                    }
                    continue;
                }
                for (int edge = 0; edge < 4; edge++) {
                    double angle = edge * Math.TAU / 4;
                    double next = angle + Math.TAU / 4;
                    Vec3 a = frame.right().scale(Math.cos(angle)).add(frame.up().scale(Math.sin(angle)));
                    Vec3 b = frame.right().scale(Math.cos(next)).add(frame.up().scale(Math.sin(next)));
                    for (Vec3 point : new Vec3[]{center.add(a.scale(size)), center.add(b.scale(size)),
                            center.add(b.scale(size * .73)), center.add(a.scale(size * .73))}) {
                        buffer.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(marker.color());
                    }
                }
            }
        });
    }
}

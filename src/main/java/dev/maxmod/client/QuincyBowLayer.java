package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.MaxMod;
import dev.maxmod.MagicNetwork;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import dev.maxmod.client.veilfx.VeilFxGraph.Attachment;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Quaternionf;

/** Bow grip follows the actual posed hand, not a networked world-space approximation. */
@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class QuincyBowLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final Map<Integer, Draw> DRAWS = new HashMap<>();
    private static Quaternionf cameraFrame;
    private static final net.minecraft.util.RandomSource CUBE = net.minecraft.util.RandomSource.create(0);
    private static final net.minecraft.client.renderer.rendertype.RenderType SOLID = RenderTypes.entityCutout(
            MaxMod.id("textures/effect/surfaces/white.png"));
    private record Draw(long expires, MagicNetwork.Visual visual) {float scale(){return visual.scale();}}
    private QuincyBowLayer(AvatarRenderer<AbstractClientPlayer> renderer) { super(renderer); }
    static void update(int id,long now,MagicNetwork.Visual visual){DRAWS.put(id,new Draw(now+8,visual));}
    static void clear() { DRAWS.clear(); cameraFrame = null; }
    static void stop(int id) { DRAWS.remove(id); }
    private static Draw current(int id) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        DRAWS.values().removeIf(draw -> draw.expires() <= level.getGameTime());
        return DRAWS.get(id);
    }
    public static MagicNetwork.Visual studioVisual(int id){var draw=current(id);return draw==null?null:draw.visual();}
    private static MagicNetwork.Visual renderedVisual(int id){return VeilFxPhaseProjects.heldVisual(id,MagicNetwork.Effect.QUINCY_BOW,studioVisual(id));}
    static float npcDraw(int id){Draw draw=current(id);return draw==null?0:draw.scale();}
    // Rendered first-person geometry is submitted in the camera-relative world frame.
    // Use the actual rendered camera axes rather than the arm or player yaw.
    @SubscribeEvent public static void captureCamera(net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent event) {
        var camera = event.getCamera();
        Vec3 x = new Vec3(camera.leftVector()).normalize();
        Vec3 y = new Vec3(camera.upVector()).scale(-1).normalize();
        Vec3 z = x.cross(y).normalize();
        // Re-orthogonalize for camera roll and altered gravity.
        y = z.cross(x).normalize();
        var basis = new org.joml.Matrix3f();
        basis.setColumn(0, (float)x.x, (float)x.y, (float)x.z);
        basis.setColumn(1, (float)y.x, (float)y.y, (float)y.z);
        basis.setColumn(2, (float)z.x, (float)z.y, (float)z.z);
        cameraFrame = new Quaternionf().setFromNormalized(basis);
    }
    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new QuincyBowLayer(renderer));
        }
    }
    @Override public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState player,
                                 float yaw, float pitch) {
        if (player.isInvisible || player.isSpectator) return;
        var visual=renderedVisual(player.id);
        if(visual==null)return;
        var model = getParentModel();
        // The existing casting pose extends the off arm to hold the bow, with the main arm drawing the string.
        ModelPart grip = player.mainArm == HumanoidArm.RIGHT ? model.leftArm : model.rightArm;
        held(stack,collector,grip,model.head.yRot,model.head.xRot,visual.scale(),1,player.id,visual);
    }
    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, ModelPart arm) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        var visual=renderedVisual(player.getId());
        // Vanilla empty-hand rendering supplies the main arm in first person.
        if (visual == null || (arm.x < 0) != (player.getMainArm() == HumanoidArm.RIGHT)) return;
        // The hand pass has its own presentation rotation. Preserve the actual
        // grip position, but build the weapon orientation in the rendered camera frame.
        var cube = arm.getRandomCube(CUBE);
        stack.pushPose();
        arm.translateAndRotate(stack);
        stack.translate((cube.minX + cube.maxX) / 32.0, (cube.maxY - .75) / 16.0,
                (cube.minZ + cube.maxZ) / 32.0);
        Quaternionf viewmodelRotation = stack.last().pose().getUnnormalizedRotation(new Quaternionf());
        stack.mulPose(viewmodelRotation.invert());
        Quaternionf frame = cameraFrame;
        if (frame == null) {
            float yaw = (float)Math.toRadians(player.getYRot());
            float pitch = (float)Math.toRadians(player.getXRot());
            frame = new Quaternionf().rotationYXZ((float)Math.PI - yaw, -pitch, 0).rotateZ((float)Math.PI);
        }
        // Express the anchored grip in camera axes: +X left, +Y down, -Z forward.
        // Aim at a distant point on the view axis instead of applying a fixed yaw.
        var grip = stack.last().pose().getTranslation(new org.joml.Vector3f());
        new Quaternionf(frame).conjugate().transform(grip);
        float aimYaw = 0f, aimPitch = 0f;
        if (grip.lengthSquared() < 9f) {
            double dx = -grip.x, dy = -grip.y, dz = -8.0 - grip.z;
            aimYaw = (float)Math.clamp(Math.atan2(-dx, -dz), -.21, .21);
            aimPitch = (float)Math.clamp(Math.atan2(dy, Math.hypot(dx, dz)), -.21, .21);
        }
        stack.mulPose(frame);
        stack.mulPose(Axis.YP.rotation(aimYaw));
        stack.mulPose(Axis.XP.rotation(aimPitch));
        // Compact viewmodel: preserve its upright limbs but shorten its depth
        // so a nock behind the grip cannot fill the foreground or clip the camera.
        stack.scale(.58f, .58f, .58f);
        collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0,0xf000f0);
            VeilFxHeldDraw.draw(out,player.getId(),visual,mask->bow(out,visual.scale(),true,mask));
        });
        stack.popPose();
    }
    static void held(PoseStack stack, SubmitNodeCollector collector, ModelPart arm,
                             float yaw, float pitch, float draw, float viewScale) {
        held(stack,collector,arm,yaw,pitch,draw,viewScale,-1,null);
    }
    private static void held(PoseStack stack,SubmitNodeCollector collector,ModelPart arm,
                             float yaw,float pitch,float draw,float viewScale,int owner,MagicNetwork.Visual visual){
        var cube = arm.getRandomCube(CUBE);
        stack.pushPose();
        arm.translateAndRotate(stack);
        stack.translate((cube.minX + cube.maxX) / 32.0, (cube.maxY - .5) / 16.0,
                (cube.minZ + cube.maxZ) / 32.0);
        // Keep the hand position but orient the bow to the aim, rather than inheriting arm roll.
        stack.mulPose(new Quaternionf().rotationZYX(arm.zRot, arm.yRot, arm.xRot).conjugate());
        stack.mulPose(Axis.YP.rotation(yaw));
        stack.mulPose(Axis.XP.rotation(pitch));
        stack.scale(viewScale, viewScale, viewScale);
        dev.maxmod.client.veilfx.VeilFxRigCapture.captureHeld(stack,owner,Attachment.OFF_HAND);
        collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0,0xf000f0);
            VeilFxHeldDraw.draw(out,owner,visual,mask->bow(out,draw,false,mask));
        });
        stack.popPose();
    }
    private static void bow(SpellSurfaces.Writer out, float encoded) {
        bow(out,encoded,false,7);
    }
    private static void bow(SpellSurfaces.Writer out,float encoded,boolean firstPerson,int mask) {
        boolean ascended = Math.abs(encoded) >= 2;
        double pull = Math.clamp(Math.abs(encoded) - (ascended ? 2 : 0), .2, 1.2);
        double size = ascended ? 1.25 : 1;
        int body = encoded < 0 ? 0xffdf397b : 0xff197ea9;
        int edge = encoded < 0 ? 0xffffa9d3 : 0xff9ff3ff;
        Vec3 grip = Vec3.ZERO;
        // Negative model Z points forward, negative Y points up.
        double arrowY = firstPerson ? -.12 : 0;
        Vec3 nock = new Vec3(0, arrowY, firstPerson ? .10 + .19 * pull : .20 + .40 * pull);
        if((mask&1)!=0)segment(out,new Vec3(0,-.105,0),new Vec3(0,.105,0),.045,.045,0xffb7f1ff);
        for (int side : new int[]{-1,1}) {
            Vec3 knee = new Vec3(0, side*.25*size, -.12);
            Vec3 shoulder = new Vec3(0,side*.55*size,-.045);
            Vec3 hook = new Vec3(0,side*.70*size,firstPerson ? .075 : .13);
            Vec3 tip = new Vec3(0,side*.77*size,firstPerson ? .12 : .22);
            if((mask&1)!=0){
                segment(out,grip,knee,.050,.080,body);
                segment(out,knee,shoulder,.080,.052,body);
                segment(out,shoulder,hook,.052,.032,edge);
                segment(out,hook,tip,.032,.004,edge);
            }
            if((mask&2)!=0)segment(out,tip,nock,.007,.007,0xffe5fdff);
            if((mask&1)!=0){
                segment(out,knee.add(.035,0,0),shoulder.add(.026,0,0),.012,.008,edge);
                segment(out,knee.add(-.035,0,0),shoulder.add(-.026,0,0),.012,.008,edge);
            }
        }
        if ((mask&4)!=0&&pull > .44) {
            arrow(out,nock,new Vec3(0,arrowY,firstPerson ? -.40 : -.48),0xffd9fbff);
            if (ascended) for (int i : new int[]{-2,-1,1,2})
                arrow(out,nock.add(i*.023,0,0),new Vec3(i*.13,arrowY,firstPerson ? -.36 : -.43),edge);
        }
    }
    private static void arrow(SpellSurfaces.Writer out, Vec3 from, Vec3 to, int color) {
        Vec3 shoulder = from.lerp(to,.82);
        segment(out,from,shoulder,.014,.014,color);
        segment(out,shoulder,to,.039,0,color);
    }
    static void segment(SpellSurfaces.Writer out, Vec3 a, Vec3 b, double r1, double r2, int color) {
        Vec3 axis = b.subtract(a).normalize();
        Vec3 u = axis.cross(Math.abs(axis.y) > .9 ? new Vec3(1,0,0) : new Vec3(0,1,0)).normalize();
        Vec3 v = axis.cross(u).normalize();
        for(int i=0;i<6;i++) {
            double t=i*Math.PI/3, q=(i+1)*Math.PI/3;
            Vec3 x=u.scale(Math.cos(t)).add(v.scale(Math.sin(t)));
            Vec3 y=u.scale(Math.cos(q)).add(v.scale(Math.sin(q)));
            out.vertex(a.add(x.scale(r1)),color); out.vertex(a.add(y.scale(r1)),color);
            out.vertex(b.add(y.scale(r2)),color); out.vertex(b.add(x.scale(r2)),color);
            out.vertex(a,color);out.vertex(a.add(y.scale(r1)),color);out.vertex(a.add(x.scale(r1)),color);out.vertex(a,color);
            out.vertex(b,color);out.vertex(b.add(x.scale(r2)),color);out.vertex(b.add(y.scale(r2)),color);out.vertex(b,color);
        }
    }
}

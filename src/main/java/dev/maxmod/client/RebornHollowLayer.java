package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class RebornHollowLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final net.minecraft.client.renderer.rendertype.RenderType SURFACE =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/reborn_hollow.png"));
    private static final net.minecraft.client.renderer.rendertype.RenderType FACE =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/vasto_lorde_face.png"));
    private static final float[] FACE_Y = {-.574f, -.518f, -.417f, -.327f, -.272f, -.196f, -.107f, -.039f, .038f};
    private static final float[] FACE_WIDTH = {.198f, .263f, .289f, .284f, .273f, .244f, .215f, .191f, .125f};
    private static final float[] FACE_DEPTH = {-.296f, -.335f, -.362f, -.354f, -.403f, -.407f, -.395f, -.373f, -.337f};
    private static final float[] FACE_WRAP = {.035f, .067f, .075f, .062f, .088f, .107f, .098f, .092f, .060f};
    private static final float[] FACE_COLUMNS = {-1, -.74f, -.36f, 0, .36f, .74f, 1};
    private final ModelPart parts;
    private final ModelPart brokenMask;

    private RebornHollowLayer(AvatarRenderer<AbstractClientPlayer> renderer) {
        super(renderer);
        var root = new MeshDefinition();
        var mesh = root.getRoot();
        var head = mesh.addOrReplaceChild("mask", CubeListBuilder.create(), PartPose.ZERO);
        head.addOrReplaceChild("intact_shell", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.25f, -8.56f, -4.24f, 8.5f, 6.48f, 7.94f)
                .texOffs(32, 0).addBox(-3.5f, -2.24f, -4.21f, 7f, 2.23f, 7.55f)
                .texOffs(32, 0).addBox(-3.25f, -9.0f, -3.55f, 6.5f, .60f, 6.0f)
                .texOffs(0, 32).addBox(-4.36f, -8.59f, 2.0f, 8.72f, 8.45f, 2.25f), PartPose.ZERO);
        head.addOrReplaceChild("broken_shell", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.25f, -8.56f, -4.24f, 4.6f, 4.05f, 7.94f)
                .texOffs(32, 0).addBox(-4.05f, -4.51f, -4.17f, 2.36f, 3.55f, 7.75f)
                .texOffs(0, 32).addBox(-4.36f, -8.59f, 2.0f, 8.72f, 8.45f, 2.25f), PartPose.ZERO);
        var torso = mesh.addOrReplaceChild("torso", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4.32f, -.3f, -2.52f, 8.64f, 12.6f, 5.04f)
                .texOffs(32, 32).addBox(-1.46f, 1.43f, -3.07f, 2.92f, 2.6f, .71f)
                .texOffs(32, 0).addBox(-4.49f, 10.5f, -2.69f, 8.98f, 1.5f, 5.38f), PartPose.ZERO);
        for (int sign : new int[]{-1, 1}) {
            String side = sign < 0 ? "left" : "right";
            hornSegment(head, side + "_horn_root", new Vec3(sign * 3.65, -5.8, -2.95),
                    new Vec3(sign * 6.48, -8.78, -3.38), 1.81f);
            hornSegment(head, side + "_horn_crown", new Vec3(sign * 6.20, -8.57, -3.33),
                    new Vec3(sign * 8.36, -10.31, -4.5), 1.6f);
            hornSegment(head, side + "_horn_bend", new Vec3(sign * 8.27, -10.28, -4.24),
                    new Vec3(sign * 7.83, -8.18, -7.24), 1.30f);
            hornSegment(head, side + "_horn_blade", new Vec3(sign * 7.87, -8.28, -6.98),
                    new Vec3(sign * 7.31, -8.95, -10.99), .99f);
            hornSegment(head, side + "_horn_tip", new Vec3(sign * 7.37, -8.87, -10.72),
                    new Vec3(sign * 6.78, -9.64, -14.8), .53f);
            for (int rib = 0; rib < 3; rib++) {
                torso.addOrReplaceChild(side + "_rib_" + rib, CubeListBuilder.create().texOffs(32, 0)
                        .addBox(-1.36f, -.31f, -.40f, 2.72f, .82f, .83f),
                        PartPose.offsetAndRotation(sign * 1.77f, 4.6f + rib * 1.62f, -2.62f, 0, 0, sign * -.25f));
            }
            torso.addOrReplaceChild(side + "_flare", CubeListBuilder.create().texOffs(68, 0)
                    .addBox(-1.07f, -2.06f, -1.31f, 2.14f, 3.6f, 2.62f),
                    PartPose.offsetAndRotation(sign * 2.84f, .30f, -.82f, .40f, 0, sign * .42f));
            for (int plume = 0; plume < 3; plume++) {
                head.addOrReplaceChild(side + "_mane_" + plume, CubeListBuilder.create().texOffs(0, 32)
                        .addBox(-1.30f, 0, -.45f, 2.60f, 10.2f - plume * 1.1f, .90f),
                        PartPose.offsetAndRotation(sign * (.82f + plume * 1.20f), -3.15f, 4.45f + plume * .17f,
                                .25f + plume * .11f, sign * .11f, -sign * (.14f + plume * .16f)));
            }
        }
        mesh.addOrReplaceChild("pale_arm", CubeListBuilder.create().texOffs(32, 0)
                .addBox(-2.19f, -2.13f, -2.19f, 4.38f, 12.27f, 4.38f)
                .texOffs(68, 0).addBox(-2.36f, 5.9f, -2.39f, 4.72f, 2.62f, 4.78f), PartPose.ZERO);
        mesh.addOrReplaceChild("dark_arm", CubeListBuilder.create().texOffs(32, 32)
                .addBox(-2.19f, -2.13f, -2.19f, 4.38f, 12.27f, 4.38f)
                .texOffs(68, 0).addBox(-2.36f, 5.9f, -2.39f, 4.72f, 2.62f, 4.78f), PartPose.ZERO);
        mesh.addOrReplaceChild("leg", CubeListBuilder.create()
                .texOffs(32, 32).addBox(-2.20f, 0, -2.22f, 4.40f, 9.7f, 4.44f)
                .texOffs(68, 0).addBox(-2.25f, 8.03f, -2.38f, 4.5f, 2.3f, 4.76f)
                .texOffs(32, 0).addBox(-2.14f, 10, -2.18f, 4.28f, 2.1f, 4.36f), PartPose.ZERO);
        var definition = LayerDefinition.create(root, 96, 64);
        parts = definition.bakeRoot();
        parts.getChild("mask").getChild("broken_shell").visible = false;
        brokenMask = definition.bakeRoot().getChild("mask");
        for (String missing : new String[]{"intact_shell", "right_horn_root", "right_horn_crown",
                "right_horn_bend", "right_horn_blade", "right_horn_tip", "left_horn_tip"})
            brokenMask.getChild(missing).visible = false;
    }

    private static void hornSegment(net.minecraft.client.model.geom.builders.PartDefinition head, String name,
                                    Vec3 from, Vec3 to, float thickness) {
        Vec3 delta = to.subtract(from);
        float length = (float) delta.length();
        float angle = (float) Math.atan2(delta.x, -delta.y);
        float pitch = (float) Math.atan2(-delta.z, Math.hypot(delta.x, delta.y));
        head.addOrReplaceChild(name, CubeListBuilder.create().texOffs(32, 0)
                .addBox(-thickness / 2, -length, -thickness / 2, thickness, length + .10f, thickness),
                PartPose.offsetAndRotation((float) from.x, (float) from.y, (float) from.z, pitch, 0, angle));
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new RebornHollowLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch) {
        var game = Minecraft.getInstance();
        if (game.level == null || state.isInvisible || state.isSpectator) return;
        long now = game.level.getGameTime();
        boolean transformed = MagicClient.vastoAppearance(state.id, now);
        boolean discovery = !transformed && SpellVisuals.hollowDiscoveryMask(state.id, now);
        if (!transformed && !discovery) return;
        var model = getParentModel();
        boolean broken = discovery || MagicClient.brokenVastoMask(state.id);
        if (discovery) {
            stack.pushPose();
            model.head.translateAndRotate(stack);
            stack.translate(0, .015 * Math.sin(state.ageInTicks * .62), -.055);
            collector.submitCustomGeometry(stack, FACE, (pose, out) -> drawFace(pose, out, light, true));
            stack.popPose();
            return;
        }
        float time=state.ageInTicks;
        // New solid silhouette is independent of equipped weapons and follows animated joints.
        shell(stack,collector,model.head,light,0,time,broken);
        stack.pushPose();model.head.translateAndRotate(stack);
        collector.submitCustomGeometry(stack,FACE,(pose,out)->drawFace(pose,out,light,broken));
        stack.popPose();
        shell(stack,collector,model.body,light,1,time,broken);
        shell(stack,collector,model.leftArm,light,2,time,broken);
        shell(stack,collector,model.rightArm,light,2,time,broken);
        shell(stack,collector,model.rightLeg,light,3,time,broken);
        shell(stack,collector,model.leftLeg,light,3,time,broken);
    }

    private static final net.minecraft.util.RandomSource CUBE=net.minecraft.util.RandomSource.create(0);
    private static final int BONE=0xffe4dfcf,SHADOW=0xff17151d,RED=0xff912a3a,HAIR=0xffc55a23;
    private static void shell(PoseStack stack,SubmitNodeCollector collector,ModelPart part,int light,int kind,float time,boolean broken){
        var cube=part.getRandomCube(CUBE);
        stack.pushPose();part.translateAndRotate(stack);
        stack.translate((cube.minX+cube.maxX)/32d,0,(cube.minZ+cube.maxZ)/32d);
        double x=(cube.maxX-cube.minX)/32d+.038,z=(cube.maxZ-cube.minZ)/32d+.041;
        double y0=cube.minY/16d-.025,y1=cube.maxY/16d+.03;
        SpellGeometry.submit(collector,stack,PortalMaterials.VASTO_BODY,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0,light);
            // Sculpted shells cover the skin/outer skin; the tapered plates and fabric have different silhouettes.
            for(int row=0;row<12;row++)for(int col=0;col<24;col++){
                double a=col*Math.TAU/24,b=(col+1)*Math.TAU/24;
                for(int k=0;k<4;k++){
                    double u=k==0||k==3?a:b,t=(row+(k>=2?1:0))/12d;
                    double widen=kind==0?1+.025*Math.sin(t*Math.PI):kind==1?1+.10*Math.sin(t*Math.PI):kind==3?1+.22*t:1+.06*Math.sin(t*Math.PI);
                    double cx=Math.cos(u),sz=Math.sin(u);
                    double px=Math.copySign(Math.pow(Math.abs(cx),.32),cx)*x*widen;
                    double pz=Math.copySign(Math.pow(Math.abs(sz),.32),sz)*z*widen;
                    double y=y0+(y1-y0)*t;
                    if(kind==3&&row==11&&k>=2)y+=.045*Math.sin(u*5+time*.10);
                    int color=kind==0?BONE:kind==1?(row>=9?SHADOW:BONE):kind==2?(row>=7?SHADOW:BONE):row>=10?BONE:SHADOW;
                    // Recessed chest sigil and segmented crimson forearm accents.
                    if(kind==1&&sz<-.7&&Math.abs(px)<.12&&t>.17&&t<.41)color=SHADOW;
                    if(kind==2&&row>=6&&row<=8&&Math.abs(cx)>.65)color=RED;
                    if(kind==0&&broken&&cx>.22&&sz<-.72&&t>.37)color=SHADOW;
                    out.vertex(new Vec3(px,y,pz),color,(float)(u/Math.TAU),(float)t);
                }
            }
            if(kind==0){
                // Rounded, curved horns rather than a chain of rectangular boxes.
                for(int sign:new int[]{-1,1}){
                    if(broken&&sign>0)continue;
                    Vec3[] curve={new Vec3(sign*.23,-.36,-.12),new Vec3(sign*.39,-.50,-.18),new Vec3(sign*.50,-.67,-.24),new Vec3(sign*.45,-.76,-.37),new Vec3(sign*.38,-.78,-.48)};
                    taper(out,curve,new double[]{.075,.069,.051,.028,.003},BONE);
                }
                // Long orange mane with individual tapered volumetric locks behind the head.
                for(int i=0;i<18;i++){
                    double a=(i/17d-.5)*Math.PI*1.26,s=Math.sin(a),c=Math.cos(a),wave=Math.sin(time*.15+i*.85);
                    Vec3 root=new Vec3(s*.25,-.51,.19+c*.12);
                    Vec3 mid=root.add(s*.08,.28,.10+c*.07);
                    Vec3 tip=mid.add(s*.11+.032*wave,.48+(i%4)*.065,.10+.045*wave);
                    taper(out,new Vec3[]{root,mid,tip},new double[]{.062,.047,.003},i%4==0?0xffe18b35:HAIR);
                }
            }
            if(kind==1){
                // Curved rib and shoulder plates, not oversized square shoulder pads.
                for(int sign:new int[]{-1,1})for(int j=0;j<3;j++){
                    double yy=.28+j*.115;
                    taper(out,new Vec3[]{new Vec3(sign*.08,yy,-.215),new Vec3(sign*.19,yy+.04,-.206),new Vec3(sign*.31,yy-.015,-.105)},new double[]{.033,.045,.008},BONE);
                }
            }
        });stack.popPose();
    }
    private static void taper(SpellSurfaces.Writer out,Vec3[] nodes,double[] radii,int color){
        for(int n=0;n<nodes.length-1;n++){
            Vec3 a=nodes[n],b=nodes[n+1],axis=b.subtract(a).normalize();
            Vec3 side=axis.cross(new Vec3(0,0,1)).normalize();if(side.lengthSqr()<.01)side=new Vec3(1,0,0);
            Vec3 up=axis.cross(side).normalize();
            for(int i=0;i<10;i++){
                double p=i*Math.TAU/10,q=(i+1)*Math.TAU/10;
                Vec3 da=side.scale(Math.cos(p)).add(up.scale(Math.sin(p))),db=side.scale(Math.cos(q)).add(up.scale(Math.sin(q)));
                out.vertex(a.add(da.scale(radii[n])),color);out.vertex(a.add(db.scale(radii[n])),color);out.vertex(b.add(db.scale(radii[n+1])),color);out.vertex(b.add(da.scale(radii[n+1])),color);
            }
        }
    }

    private static void drawFace(PoseStack.Pose pose, VertexConsumer out, int light, boolean broken) {
        for (int row = 0; row < FACE_Y.length - 1; row++) {
            for (int column = 0; column < FACE_COLUMNS.length - 1; column++) {
                float left = FACE_COLUMNS[column], right = FACE_COLUMNS[column + 1];
                if (broken && column >= (row < 2 ? 3 : row < 5 ? 2 : 1)) continue;
                faceVertex(pose, out, row, left, light);
                faceVertex(pose, out, row + 1, left, light);
                faceVertex(pose, out, row + 1, right, light);
                faceVertex(pose, out, row, right, light);
            }
        }
    }

    private static void faceVertex(PoseStack.Pose pose, VertexConsumer out, int row, float across, int light) {
        float depth = FACE_DEPTH[row] + across * across * FACE_WRAP[row];
        if (row == 3 && Math.abs(across) == .36f) depth += .036f;
        out.addVertex(pose, across * FACE_WIDTH[row], FACE_Y[row], depth).setColor(0xffffffff)
                .setUv((across + 1) / 2, row / (float) (FACE_Y.length - 1))
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, across * .52f, 0, -1);
    }

    private static void piece(PoseStack stack, SubmitNodeCollector collector, ModelPart anchor, ModelPart part, int light) {
        stack.pushPose();
        anchor.translateAndRotate(stack);
        collector.submitModelPart(part, stack, SURFACE, light, OverlayTexture.NO_OVERLAY, null);
        stack.popPose();
    }
}


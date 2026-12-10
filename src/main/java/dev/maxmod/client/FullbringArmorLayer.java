package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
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
public final class FullbringArmorLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final net.minecraft.client.renderer.rendertype.RenderType SURFACE =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/fullbring_armor.png"));
    private final ModelPart pieces;

    private FullbringArmorLayer(AvatarRenderer<AbstractClientPlayer> renderer) {
        super(renderer);
        var mesh = new MeshDefinition();
        var root = mesh.getRoot();
        var chest=root.addOrReplaceChild("chest",CubeListBuilder.create()
                .texOffs(0,32).addBox(-4.42f,-.40f,-2.40f,8.84f,12.80f,4.80f)
                .texOffs(0,0).addBox(-4.35f,.10f,-2.57f,2.05f,11.9f,.24f)
                .texOffs(0,0).addBox(2.30f,.10f,-2.57f,2.05f,11.9f,.24f)
                .texOffs(0,0).addBox(-1.10f,3.3f,-2.60f,2.20f,8.65f,.28f)
                .texOffs(0,0).addBox(-4.25f,.10f,2.36f,2.45f,11.9f,.30f)
                .texOffs(0,0).addBox(1.80f,.10f,2.36f,2.45f,11.9f,.30f)
                .texOffs(44,0).addBox(-1.0f,0,2.40f,2.0f,12,.26f),PartPose.ZERO);
        for(int sign:new int[]{-1,1}){
            chest.addOrReplaceChild("collar"+sign,CubeListBuilder.create()
                    .texOffs(0,0).addBox(-.70f,-.2f,-.14f,1.40f,5.2f,.38f),
                    PartPose.offsetAndRotation(sign*2.35f,-.10f,-2.52f,0,0,sign*.45f));
            for(int rib=0;rib<3;rib++){
                chest.addOrReplaceChild("panel"+sign+"_"+rib,CubeListBuilder.create()
                        .texOffs(0,0).addBox(-1.2f,-.40f,-.12f,2.4f,.80f,.24f),
                        PartPose.offsetAndRotation(sign*2.3f,5.0f+rib*1.70f,-2.59f,0,0,sign*-.38f));
            }
        }
        root.addOrReplaceChild("arm",CubeListBuilder.create()
                .texOffs(0,32).addBox(-2.43f,-2.38f,-2.40f,4.86f,12.78f,4.80f)
                .texOffs(0,0).addBox(-2.48f,-2.36f,-2.46f,4.96f,1.55f,4.92f)
                .texOffs(0,0).addBox(-2.42f,1.0f,-2.53f,1.32f,6.3f,.21f)
                .texOffs(0,0).addBox(1.10f,1.0f,2.32f,1.32f,6.3f,.21f)
                .texOffs(0,0).addBox(-2.47f,7.5f,-2.47f,4.94f,2.92f,4.94f),PartPose.ZERO);
        root.addOrReplaceChild("leg",CubeListBuilder.create()
                .texOffs(0,32).addBox(-2.42f,-.35f,-2.40f,4.84f,12.72f,4.80f)
                .texOffs(0,0).addBox(-2.42f,0,-2.52f,1.45f,8.9f,.24f)
                .texOffs(0,0).addBox(.97f,0,2.29f,1.45f,8.9f,.24f)
                .texOffs(0,0).addBox(-2.47f,8.25f,-2.49f,4.94f,4.19f,4.98f),PartPose.ZERO);
        var head=root.addOrReplaceChild("visor",CubeListBuilder.create()
                .texOffs(0,0).addBox(-4.32f,-4.30f,-4.43f,8.64f,1.70f,.36f)
                .texOffs(0,0).addBox(-4.42f,-4.30f,-4.08f,.32f,1.70f,3.7f)
                .texOffs(0,0).addBox(4.10f,-4.30f,-4.08f,.32f,1.70f,3.7f),PartPose.ZERO);
        pieces = LayerDefinition.create(mesh, 96, 64).bakeRoot();
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new FullbringArmorLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yaw, float pitch) {
        var game = Minecraft.getInstance();
        if (game.level == null || state.isInvisible || state.isSpectator
                || !MagicClient.mantle(state.id, game.level.getGameTime())) return;
        var model=getParentModel();
        float age=MagicClient.mantleAge(state.id,game.level.getGameTime(),state.partialTick);
        float chest=progress(age,4,12),arms=progress(age,9,17),legs=progress(age,12,21),visor=progress(age,19,24);
        if(age<24)ribbons(stack,collector,model.body,age,state.ageInTicks);
        piece(stack,collector,model.body,pieces.getChild("chest"),light,chest,0,1);
        piece(stack,collector,model.head,pieces.getChild("visor"),light,visor,0,1);
        arm(stack,collector,model.leftArm,light,arms);
        arm(stack,collector,model.rightArm,light,arms);
        piece(stack,collector,model.leftLeg,pieces.getChild("leg"),light,legs,0,1);
        piece(stack,collector,model.rightLeg,pieces.getChild("leg"),light,legs,0,1);
    }

    private static float progress(float age,float from,float to){float t=Math.clamp((age-from)/(to-from),0,1);return t*t*(3-2*t);}
    private void arm(PoseStack stack,SubmitNodeCollector collector,ModelPart anchor,int light,float growth){
        var cube=anchor.getRandomCube(net.minecraft.util.RandomSource.create(42));
        float width=cube.maxX-cube.minX,center=(cube.maxX+cube.minX)/32f;
        piece(stack,collector,anchor,pieces.getChild("arm"),light,growth,center,(width+.86f)/4.86f);
    }

    private static void piece(PoseStack stack,SubmitNodeCollector collector,ModelPart anchor,ModelPart part,int light,float growth,float offset,float scaleX){
        if(growth<=0)return;
        stack.pushPose();anchor.translateAndRotate(stack);stack.translate(offset,0,0);
        // Grow radially around the limb instead of stretching its length from the joint.
        float shell=.86f+.14f*growth;
        stack.scale(scaleX*shell,1,shell);
        collector.submitModelPart(part,stack,SURFACE,light,OverlayTexture.NO_OVERLAY,null);
        stack.popPose();
    }

    private static void ribbons(PoseStack stack,SubmitNodeCollector collector,ModelPart body,float age,float time){
        stack.pushPose();body.translateAndRotate(stack);
        // White ribbons unfurl from the front of the chest, then close around the avatar.
        SpellGeometry.submit(collector,stack,SpellSurfaces.WHITE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,time*.02f);
            double open=progress(age,0,8),close=progress(age,9,24);
            double radius=(.17+.37*open)*(1-.72*close);
            int alpha=(int)(235*(1-close));
            for(int strip=0;strip<6;strip++){
                net.minecraft.world.phys.Vec3 l0=null,r0=null;
                for(int j=0;j<=28;j++){
                    double u=j/28d,a=strip*Math.TAU/6+u*3.4+age*.09;
                    double reach=Math.sin(u*Math.PI*.86)*radius;
                    var point=new net.minecraft.world.phys.Vec3(Math.cos(a)*reach,.37+(u-.5)*.82*open,-.07+Math.sin(a)*reach);
                    var width=new net.minecraft.world.phys.Vec3(-Math.sin(a),.26,Math.cos(a)).normalize().scale(.035+.035*Math.sin(u*Math.PI));
                    var l=point.subtract(width);var r=point.add(width);
                    if(l0!=null){out.vertex(l0,(alpha<<24)|0xb3f5ff);out.vertex(r0,(alpha<<24)|0xffffff);out.vertex(r,(alpha<<24)|0xffffff);out.vertex(l,(alpha<<24)|0x78e1ef);}
                    l0=l;r0=r;
                }
            }
        });stack.popPose();
    }
}

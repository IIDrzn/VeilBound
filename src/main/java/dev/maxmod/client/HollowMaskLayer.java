package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class HollowMaskLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final RenderType VAMPIRE_MASK = RenderTypes.entityCutout(MaxMod.id("textures/item/vampire_mask.png"));
    private static final RenderType SURFACE = RenderTypes.entityCutout(MaxMod.id("textures/entity/hollow_mask.png"));
    private final ModelPart mask;

    private HollowMaskLayer(AvatarRenderer<AbstractClientPlayer> renderer) {
        super(renderer);
        var mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("mask", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.5f, -8.6f, -5.6f, 9, 8, 2)
                .texOffs(0, 13).addBox(-3.5f, -.6f, -5.35f, 7, 1, 2), PartPose.ZERO);
        mask = LayerDefinition.create(mesh, 32, 32).bakeRoot();
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new HollowMaskLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState player,
                       float yaw, float pitch) {
        var game = net.minecraft.client.Minecraft.getInstance();
        if (game.level == null) return;
        if (player.isInvisible || player.isSpectator) return;
        long now = game.level.getGameTime();
        int rank=MagicClient.hollowMaskRank(player.id,now);
        boolean hollow=rank>0;
        boolean vampireMask = game.level.getEntity(player.id) instanceof net.minecraft.world.entity.LivingEntity wearer
                && wearer.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(
                        net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(MaxMod.id("vampire_mask")));
        if (!hollow && !vampireMask) return;
        stack.pushPose();
        getParentModel().head.translateAndRotate(stack);
        if(hollow){
            float age=MagicClient.hollowMaskAge(player.id,now);
            float reveal=Math.clamp((age-6)/14f,0,1);
            float coverage=rank/5f*reveal;
            if(coverage>=.999f)collector.submitModelPart(mask,stack,SURFACE,light,OverlayTexture.NO_OVERLAY,null);
            else if(coverage>.001f)collector.submitCustomGeometry(stack,SURFACE,(pose,out)->{
                maskSection(pose,out,-4.5f,4.5f,-8.6f,-.6f,-5.6f,-3.6f,0,0,coverage,light);
                maskSection(pose,out,-3.5f,3.5f,-.6f,.4f,-5.35f,-3.35f,0,13,coverage,light);
            });
            if(age<25)SpellGeometry.submit(collector,stack,PortalMaterials.FULLBRING_INK,(pose,vertices)->{
                var out=new SpellSurfaces.Writer(pose,vertices,age*.035f);
                float fade=Math.clamp((25-age)/6f,0,1)*Math.clamp(age/5f,0,1);
                double front=-.28125+.5625*coverage;
                for(int k=0;k<9;k++){
                    double y=-.53+k*.062,a=k*2.399963;
                    double span=.09+.10*Math.sin(a+age*.28)*Math.sin(a+age*.28);
                    net.minecraft.world.phys.Vec3 from=new net.minecraft.world.phys.Vec3(front-.055,y,-.365);
                    net.minecraft.world.phys.Vec3 mid=from.add(span*.55,.025*Math.sin(a+age*.35),-.025);
                    net.minecraft.world.phys.Vec3 tip=mid.add(span*.6,.055*Math.cos(a+age*.23),.025);
                    int dark=((int)(fade*255)<<24)|0x09060c,red=((int)(fade*225)<<24)|0xdd183e;
                    out.vertex(from.add(0,-.032,0),dark);out.vertex(mid.add(0,-.017,0),dark);out.vertex(mid.add(0,.023,0),dark);out.vertex(from.add(0,.032,0),dark);
                    out.vertex(mid.add(0,-.017,0),dark);out.vertex(tip,red);out.vertex(tip,red);out.vertex(mid.add(0,.023,0),dark);
                    out.vertex(from.add(0,.034,-.003),red);out.vertex(mid.add(0,.025,-.003),red);out.vertex(mid.add(0,.018,-.003),dark);out.vertex(from.add(0,.027,-.003),dark);
                }
            });
        }
        else collector.submitCustomGeometry(stack, VAMPIRE_MASK, (pose, out) -> {
            for (int strip = 0; strip < 4; strip++) {
                float from = strip / 4f, to = (strip + 1) / 4f;
                vampireVertex(pose, out, from, 0, light);
                vampireVertex(pose, out, from, 1, light);
                vampireVertex(pose, out, to, 1, light);
                vampireVertex(pose, out, to, 0, light);
            }
        });
        stack.popPose();
    }

    // Clip the original box UV layout instead of shrinking the mask across the face.
    private static void maskSection(PoseStack.Pose pose,VertexConsumer out,float x0,float x1,float y0,float y1,float z0,float z1,int u,int v,float coverage,int light){
        float width=x1-x0,height=y1-y0,depth=z1-z0,x=x0+width*coverage;
        float left=(u+depth)/32f,right=(u+depth+width*coverage)/32f,top=(v+depth)/32f,bottom=(v+depth+height)/32f;
        mv(pose,out,x0,y0,z0,left,top,light,0,0,-1);mv(pose,out,x0,y1,z0,left,bottom,light,0,0,-1);mv(pose,out,x,y1,z0,right,bottom,light,0,0,-1);mv(pose,out,x,y0,z0,right,top,light,0,0,-1);
        float sideL=u/32f,sideR=(u+depth)/32f;
        mv(pose,out,x0,y0,z1,sideL,top,light,-1,0,0);mv(pose,out,x0,y1,z1,sideL,bottom,light,-1,0,0);mv(pose,out,x0,y1,z0,sideR,bottom,light,-1,0,0);mv(pose,out,x0,y0,z0,sideR,top,light,-1,0,0);
        float edgeL=(u+depth+width)/32f,edgeR=(u+2*depth+width)/32f;
        mv(pose,out,x,y0,z0,edgeL,top,light,1,0,0);mv(pose,out,x,y1,z0,edgeL,bottom,light,1,0,0);mv(pose,out,x,y1,z1,edgeR,bottom,light,1,0,0);mv(pose,out,x,y0,z1,edgeR,top,light,1,0,0);
        mv(pose,out,x0,y0,z1,left,v/32f,light,0,-1,0);mv(pose,out,x0,y0,z0,left,top,light,0,-1,0);mv(pose,out,x,y0,z0,right,top,light,0,-1,0);mv(pose,out,x,y0,z1,right,v/32f,light,0,-1,0);
    }
    private static void mv(PoseStack.Pose pose,VertexConsumer out,float x,float y,float z,float u,float v,int light,float nx,float ny,float nz){
        out.addVertex(pose,x/16,y/16,z/16).setColor(0xffffffff).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,nx,ny,nz);
    }

    private static void vampireVertex(PoseStack.Pose pose, VertexConsumer out, float u, float v, int light) {
        out.addVertex(pose, .76f * (u - .5f), -.55f + .59f * v,
                        -.349f + .105f * Math.abs(u - .5f))
                .setColor(0xffffffff).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, 0, 0, -1);
    }

}

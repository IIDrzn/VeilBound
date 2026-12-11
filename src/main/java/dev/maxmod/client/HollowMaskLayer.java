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
    private static final RenderType SURFACE = RenderTypes.entityCutout(MaxMod.id("textures/entity/hollow_mask_complete.png"));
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
            if(coverage>.001f)collector.submitCustomGeometry(stack,SURFACE,(pose,out)->drawMask(pose,out,coverage,light));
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

    // Fully opaque face atlas; reveal changes the horizontal UV coverage without scaling it.
    private static final double[] Y={-.557,-.500,-.38,-.275,-.16,-.07,.018};
    private static final double[] W={.255,.304,.315,.311,.294,.272,.228};
    private static final double[] Z={-.319,-.332,-.36,-.372,-.365,-.35,-.318};
    private static void drawMask(PoseStack.Pose pose,VertexConsumer out,float coverage,int light){
        double limit=2*coverage-1;
        for(int row=0;row<Y.length-1;row++)for(int col=0;col<20;col++){
            double left=-1+2*col/20d,right=Math.min(limit,-1+2*(col+1)/20d);
            if(right<=left)continue;
            face(pose,out,row,left,light);face(pose,out,row+1,left,light);face(pose,out,row+1,right,light);face(pose,out,row,right,light);
        }
    }
    private static void face(PoseStack.Pose pose,VertexConsumer out,int row,double x,int light){
        out.addVertex(pose,(float)(W[row]*x),(float)Y[row],(float)(Z[row]+.022*x*x))
                .setColor(0xffffffff).setUv((float)((x+1)/2),row/(float)(Y.length-1))
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,(float)(x*.18),0,-1);
    }

    private static void vampireVertex(PoseStack.Pose pose, VertexConsumer out, float u, float v, int light) {
        out.addVertex(pose, .76f * (u - .5f), -.55f + .59f * v,
                        -.349f + .105f * Math.abs(u - .5f))
                .setColor(0xffffffff).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, 0, 0, -1);
    }

}

package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import dev.maxmod.MagicNetwork;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import dev.maxmod.client.veilfx.VeilFxStudioStage;
import net.minecraft.world.phys.Vec3;
import static dev.maxmod.client.veilfx.VeilFxGraph.Renderer.*;
import dev.maxmod.client.veilfx.VeilFxGraph.Renderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class HierroLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private HierroLayer(AvatarRenderer<AbstractClientPlayer> renderer) { super(renderer); }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new HierroLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yaw, float pitch) {
        var level = Minecraft.getInstance().level;
        if (level == null || state.isInvisible || state.isSpectator) return;
        float fade = SpellVisuals.hierro(state.id, level.getGameTime(), state.partialTick);
        var draft=VeilFxPhaseProjects.previewForOwner(state.id);
        if(VeilFxStudioStage.active()&&(draft==null||draft.visual()==null||!draft.visual().origin().hierroPlate()))return;
        var model = getParentModel();
        boolean primal = MagicClient.reborn(state.id, level.getGameTime());
        boolean supreme=MagicClient.trueVasto(state.id,level.getGameTime());
        boolean incomplete = !primal && !supreme && MagicClient.vastoAppearance(state.id, level.getGameTime());
        int profile = supreme?3:primal ? 2 : incomplete ? 1 : 0;
        MagicNetwork.Visual visual;
        float age;
        if(draft!=null&&draft.visual()!=null&&draft.visual().origin().hierroPlate()){
            visual=draft.visual();age=draft.age();
            profile=visual.origin()==MagicNetwork.VisualOrigin.HIERRO_PLATE_SUPREME?3:visual.origin()==MagicNetwork.VisualOrigin.HIERRO_PLATE_REBIRTH?2:visual.origin()==MagicNetwork.VisualOrigin.HIERRO_PLATE_INCOMPLETE?1:0;
            fade=Math.clamp(Math.min((age+1)/5,(draft.phase().duration-age)/8),0,1);
        }else{
            if(fade<=0)return;
            var origin=profile==3?MagicNetwork.VisualOrigin.HIERRO_PLATE_SUPREME:profile==2?MagicNetwork.VisualOrigin.HIERRO_PLATE_REBIRTH:profile==1?MagicNetwork.VisualOrigin.HIERRO_PLATE_INCOMPLETE:MagicNetwork.VisualOrigin.HIERRO_PLATE_ORDINARY;
            visual=new MagicNetwork.Visual(MagicNetwork.Effect.HOLLOW_WARD,Vec3.ZERO,new Vec3(0,1,0),state.id,1,origin,-1);
            age=SpellVisuals.hierroAge(state.id,level.getGameTime(),state.partialTick);
        }
        if(fade<=0)return;
        plate(stack,collector,model.body,0,.08f,.17f,.29f,.176f,fade,profile,visual,age);
        plate(stack,collector,model.rightArm,-.06f,.045f,.095f,.30f,.177f,fade,profile,visual,age);
        plate(stack,collector,model.leftArm,.06f,.045f,.095f,.30f,.177f,fade,profile,visual,age);
    }

    private static void plate(PoseStack stack, SubmitNodeCollector collector, ModelPart part,
                              float x, float y, float width, float height, float depth, float fade, int profile,MagicNetwork.Visual visual,float age) {
        stack.pushPose();
        part.translateAndRotate(stack);
        SpellGeometry.submit(collector, stack, profile==3?PortalMaterials.FULLBRING_INK:SpellSurfaces.WHITE.layer, (pose, vertices) -> {
            var writer = new SpellSurfaces.Writer(pose, vertices, 0);
            Vec3 center=new Vec3(x,y+height*.5,0);
            writer.moveStyle(visual,center);
            VeilFxNativeDraw.draw(writer,visual,center,new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1),age,
                new Renderer[]{NATIVE_PASS_CORE,NATIVE_PASS_ACCENT},mask->{
            for (int side : new int[]{-1, 1}) {
                float z = side * depth;
                int slate = (int) (fade * (profile == 0 ? 175 : 220)) << 24 | (profile == 3 ? 0x24141f : profile == 2 ? 0xc6bec4 : profile == 1 ? 0x827582 : 0x414055);
                int edge = (int) (fade * 238) << 24 | (profile == 3 ? 0xff426e : profile == 2 ? 0xe44868 : profile == 1 ? 0xe9c4c9 : 0xd7d3e6);
                int shadow = (int) (fade * 205) << 24 | 0x281523;
                int bands=profile==3?5:3;
                for (int band = 0; band < bands; band++) {
                    float top = y + height * band / bands;
                    float end = top + height * (profile==3?.175f:.29f);
                    if((mask&1)!=0){writer.pickPrimitive(NATIVE_PASS_CORE);
                    writer.vertex(x - width, top, z, slate);
                    writer.vertex(x + width, top, z, slate);
                    writer.vertex(x + width * .72f, end, z, slate);
                    writer.vertex(x - width * .72f, end, z, slate);
                    }
                    float lip = z + side * (profile == 3 ? .038f : profile == 0 ? .006f : .025f);
                    if ((mask&1)!=0 && profile != 0) {
                        // Beveled, model-attached outer face and side walls, rather than a flat recolor.
                        float inset = width * .13f;
                        float ridge = end - .012f;
                        writer.vertex(x - width, top, z, shadow);
                        writer.vertex(x - width + inset, top + .009f, lip, slate);
                        writer.vertex(x - width * .66f, ridge, lip, slate);
                        writer.vertex(x - width * .72f, end, z, shadow);
                        writer.vertex(x + width - inset, top + .009f, lip, slate);
                        writer.vertex(x + width, top, z, shadow);
                        writer.vertex(x + width * .72f, end, z, shadow);
                        writer.vertex(x + width * .66f, ridge, lip, slate);
                        writer.vertex(x - width + inset, top + .009f, lip, slate);
                        writer.vertex(x + width - inset, top + .009f, lip, slate);
                        writer.vertex(x + width * .66f, ridge, lip, edge);
                        writer.vertex(x - width * .66f, ridge, lip, edge);
                    }
                    if((mask&2)!=0){writer.pickPrimitive(NATIVE_PASS_ACCENT);
                    writer.vertex(x - width, top, lip, edge);
                    writer.vertex(x + width, top, lip, edge);
                    writer.vertex(x + width * .95f, top + .016f, lip, edge);
                    writer.vertex(x - width * .95f, top + .016f, lip, edge);
                    }
                }
            }
            });
        });
        if(profile==3&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy()){
            SpellGeometry.submitEmission(collector,stack,PortalMaterials.vastoFlowEmission(),(pose,vertices)->{
                var writer=new SpellSurfaces.Writer(pose,vertices,age*.02f);writer.suppressPicking();writer.moveStyle(visual,new Vec3(x,y+height*.5,0));
                VeilFxNativeDraw.draw(writer,visual,new Vec3(x,y+height*.5,0),new Vec3(1,0,0),new Vec3(0,1,0),new Vec3(0,0,1),age,new Renderer[]{NATIVE_PASS_CORE,NATIVE_PASS_ACCENT},mask->{
                    if((mask&2)==0)return;
                    for(int sign:new int[]{-1,1})for(int i=0;i<5;i++){
                        float at=y+height*i/5,z=sign*(depth+.038f);int tint=((int)(fade*180)<<24)|0xff426e;
                        writer.vertex(x-width,at,z,tint);writer.vertex(x+width,at,z,tint);writer.vertex(x+width*.95f,at+.016f,z,tint);writer.vertex(x-width*.95f,at+.016f,z,tint);
                    }
                });
            });
        }
        stack.popPose();
    }
}

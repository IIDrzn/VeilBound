package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import net.minecraft.client.model.player.PlayerModel;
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
    private static final RenderType[] SURFACES = {
        RenderTypes.entityCutout(MaxMod.id("textures/entity/hollow_mask_mastery_1.png")),
        RenderTypes.entityCutout(MaxMod.id("textures/entity/hollow_mask_mastery_2.png")),
        RenderTypes.entityCutout(MaxMod.id("textures/entity/hollow_mask_mastery_3.png")),
        RenderTypes.entityCutout(MaxMod.id("textures/entity/hollow_mask_mastery_4.png")),
        RenderTypes.entityCutout(MaxMod.id("textures/entity/hollow_mask_mastery_5.png"))
    };

    private HollowMaskLayer(AvatarRenderer<AbstractClientPlayer> renderer) {
        super(renderer);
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
            // The summon assembles irregular fragments, never clips a rectangular strip.
            int target = Math.clamp(rank, 1, SURFACES.length);
            if (age >= 6) {
                int assembled = Math.min(target, 1 + (int)((age - 6) * target / 14f));
                collector.submitCustomGeometry(stack, SURFACES[assembled - 1],
                        (pose, out) -> drawMask(pose, out, light));
            }
            if(age<25)SpellGeometry.submit(collector,stack,PortalMaterials.FULLBRING_INK,(pose,vertices)->{
                var out=new SpellSurfaces.Writer(pose,vertices,age*.035f);
                float fade=Math.clamp((25-age)/6f,0,1)*Math.clamp(age/5f,0,1);
                for(int k=0;k<9;k++){
                    double y=-.508+k*.057,a=k*2.399963;
                    double span=.09+.10*Math.sin(a+age*.28)*Math.sin(a+age*.28);
                    net.minecraft.world.phys.Vec3 from=new net.minecraft.world.phys.Vec3(.20*Math.sin(a+age*.19),y,-.309);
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

    // One full head-aligned quad; cutout alpha exposes the real skin in missing fragments.
    // Slightly outside the vanilla hat overlay to avoid z-fighting on both skin rigs.
    private static void drawMask(PoseStack.Pose pose, VertexConsumer out, int light) {
        float x0 = -.282f, x1 = .282f, y0 = -.532f, y1 = .032f, z = -.291f;
        mv(pose,out,x0,y0,z,0,0,light,0,0,-1);
        mv(pose,out,x0,y1,z,0,1,light,0,0,-1);
        mv(pose,out,x1,y1,z,1,1,light,0,0,-1);
        mv(pose,out,x1,y0,z,1,0,light,0,0,-1);
    }
    private static void mv(PoseStack.Pose pose,VertexConsumer out,float x,float y,float z,float u,float v,int light,float nx,float ny,float nz){
        out.addVertex(pose,x,y,z).setColor(0xffffffff).setUv(u,v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,nx,ny,nz);
    }

    private static void vampireVertex(PoseStack.Pose pose, VertexConsumer out, float u, float v, int light) {
        out.addVertex(pose, .76f * (u - .5f), -.55f + .59f * v,
                        -.349f + .105f * Math.abs(u - .5f))
                .setColor(0xffffffff).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose, 0, 0, -1);
    }

}

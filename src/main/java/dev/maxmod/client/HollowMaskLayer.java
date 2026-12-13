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

    // One geometry cell per 2x2 texture texels; identical masks drive both art and shell.
    private static final int[][] CELLS = {
        {0x0300, 0x0300, 0x0100, 0x3000, 0xfc00, 0xfe00, 0xff00, 0xff00, 0x7f00, 0x0e00, 0x340c, 0x7818, 0x7c00, 0x3c00, 0x0000, 0x0000},
        {0x1f00, 0x7f80, 0xff80, 0xff00, 0xff00, 0xff84, 0xff0e, 0xff0e, 0x7f04, 0xcf00, 0x7f8c, 0x7f98, 0x7f00, 0x3e00, 0x3f00, 0x1f00},
        {0x1f00, 0x7f80, 0xff86, 0xff0f, 0xff8f, 0xffc7, 0xffcf, 0xff8f, 0xff86, 0xffce, 0x7fde, 0x7fbe, 0x7fbe, 0x3fcc, 0x3fe0, 0x1fe0},
        {0x1fe0, 0x7ff0, 0xfff6, 0xffff, 0xffcf, 0xffcf, 0xffcf, 0xffef, 0xfffe, 0xfffe, 0x7ffe, 0x7ffe, 0x7ffe, 0x3ffc, 0x3fe0, 0x1ff8},
        {0x1ff8, 0x7ffe, 0xffff, 0xffff, 0xffff, 0xffff, 0xffff, 0xffff, 0xffff, 0xffff, 0x7ffe, 0x7ffe, 0x7ffe, 0x3ffc, 0x3ffc, 0x1ff8}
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
            float age=MagicClient.hollowMaskAge(player.id,now) + player.partialTick;
            boolean shedding = MagicClient.sheddingHollowMask(player.id, now);
            // The summon assembles irregular fragments, never clips a rectangular strip.
            int target = Math.clamp(rank, 1, SURFACES.length);
            if (age >= 6 || shedding) {
                int assembled = shedding ? Math.max(1, target - (int)(age * target / 10f))
                        : Math.min(target, 1 + (int)((age - 6) * target / 14f));
                stack.pushPose();
                if (shedding) {
                    stack.translate(.012 * age, .003 * age * age, -.009 * age);
                    stack.mulPose(com.mojang.math.Axis.ZP.rotation(age * .022f));
                    float shrink = Math.clamp(1-age/15, .08f, 1);
                    stack.scale(shrink,shrink,shrink);
                }
                collector.submitCustomGeometry(stack, SURFACES[assembled - 1],
                        (pose, out) -> drawMask(pose, out, assembled - 1, light));
                stack.popPose();
            }
            if(age<25)SpellGeometry.submit(collector,stack,PortalMaterials.FULLBRING_INK,(pose,vertices)->{
                var out=new SpellSurfaces.Writer(pose,vertices,age*.035f);
                float fade=shedding ? Math.clamp(1-age/12,0,1) : Math.clamp((25-age)/6f,0,1)*Math.clamp(age/5f,0,1);
                for(int k=0;k<9;k++){
                    double y=-.486+k*.053,a=k*2.399963;
                    double span=.09+.10*Math.sin(a+age*.28)*Math.sin(a+age*.28);
                    net.minecraft.world.phys.Vec3 from=new net.minecraft.world.phys.Vec3(.20*Math.sin(a+age*.19),y,-.295);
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

    // Head base is 8/16 units wide. No geometry extends beyond that footprint.
    // The back meets the base skin; the thin front clears the vanilla hat layer.
    // Stepped outline and exposed fracture walls are actual geometry, not a floating quad.
    private static boolean cell(int rank, int x, int y) {
        return x >= 0 && x < 16 && y >= 0 && y < 16 && (CELLS[rank][y] & (1 << x)) != 0;
    }

    private static float front(int x, int y) {
        float u = Math.abs(x - 8) / 8f;
        float v = Math.abs(y - 7) / 9f;
        return -.2825f - .006f * (1 - u) * (1 - .45f * v);
    }

    private static void drawMask(PoseStack.Pose pose, VertexConsumer out, int rank, int light) {
        final float back = -.249f;
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            if (!cell(rank, x, y)) continue;
            float x0 = -.25f + x / 32f, x1 = x0 + 1 / 32f;
            float y0 = -.5f + y / 32f, y1 = y0 + 1 / 32f;
            float u0 = x / 16f, u1 = (x + 1) / 16f, v0 = y / 16f, v1 = (y + 1) / 16f;
            float a = front(x,y), b = front(x,y+1), c = front(x+1,y+1), d = front(x+1,y);
            mv(pose,out,x0,y0,a,u0,v0,light,0,0,-1);
            mv(pose,out,x0,y1,b,u0,v1,light,0,0,-1);
            mv(pose,out,x1,y1,c,u1,v1,light,0,0,-1);
            mv(pose,out,x1,y0,d,u1,v0,light,0,0,-1);
            // Sample inside this cell so the alpha of an adjacent missing cell
            // cannot cut away its thickness. Only exposed walls are emitted.
            float ul = u0 + 1 / 64f, ur = u1 - 1 / 64f;
            float vt = v0 + 1 / 64f, vb = v1 - 1 / 64f;
            if (!cell(rank,x-1,y)) {
                mv(pose,out,x0,y0,back,ul,vt,light,-1,0,0);
                mv(pose,out,x0,y1,back,ul,vb,light,-1,0,0);
                mv(pose,out,x0,y1,b,ul,vb,light,-1,0,0);
                mv(pose,out,x0,y0,a,ul,vt,light,-1,0,0);
            }
            if (!cell(rank,x+1,y)) {
                mv(pose,out,x1,y0,d,ur,vt,light,1,0,0);
                mv(pose,out,x1,y1,c,ur,vb,light,1,0,0);
                mv(pose,out,x1,y1,back,ur,vb,light,1,0,0);
                mv(pose,out,x1,y0,back,ur,vt,light,1,0,0);
            }
            if (!cell(rank,x,y-1)) {
                mv(pose,out,x0,y0,back,ul,vt,light,0,-1,0);
                mv(pose,out,x0,y0,a,ul,vt,light,0,-1,0);
                mv(pose,out,x1,y0,d,ur,vt,light,0,-1,0);
                mv(pose,out,x1,y0,back,ur,vt,light,0,-1,0);
            }
            if (!cell(rank,x,y+1)) {
                mv(pose,out,x0,y1,b,ul,vb,light,0,1,0);
                mv(pose,out,x0,y1,back,ul,vb,light,0,1,0);
                mv(pose,out,x1,y1,back,ur,vb,light,0,1,0);
                mv(pose,out,x1,y1,c,ur,vb,light,0,1,0);
            }
        }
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

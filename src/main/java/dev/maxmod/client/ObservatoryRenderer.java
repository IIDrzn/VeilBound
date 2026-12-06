package dev.maxmod.client;

import dev.maxmod.MaxMod;
import net.minecraft.client.renderer.entity.WitherSkeletonRenderer;
import net.minecraft.client.model.monster.skeleton.SkeletonModel;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.SkeletonRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class ObservatoryRenderer {
    private ObservatoryRenderer() {}

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MaxMod.FLAME_AVATAR.get(), FlameAvatarRenderer::new);
        event.registerEntityRenderer(MaxMod.STORM_GUARDIAN.get(), StormGuardianRenderer::new);
        event.registerEntityRenderer(MaxMod.CENTIPEDE_SPAWN.get(), CentipedeSpawnRenderer::new);
        event.registerEntityRenderer(MaxMod.TEMPEST_AVATAR.get(), context -> new WitherSkeletonRenderer(context) {
            @Override public Identifier getTextureLocation(SkeletonRenderState state) {
                return MaxMod.id("textures/entity/tempest_avatar.png");
            }
        });
        event.registerEntityRenderer(MaxMod.GRAVITY_GUARDIAN.get(), context -> new StoneGuardianRenderer(context,false));
        event.registerEntityRenderer(MaxMod.PARALLAX_KEEPER.get(), context -> new StoneGuardianRenderer(context,true));
    }

    private static final class StoneGuardianRenderer extends WitherSkeletonRenderer {
        private final boolean parallax;
        StoneGuardianRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context,boolean parallax){
            super(context);this.parallax=parallax;
            addLayer(new RenderLayer<SkeletonRenderState,SkeletonModel<SkeletonRenderState>>(this){
                @Override public void submit(com.mojang.blaze3d.vertex.PoseStack stack,
                        net.minecraft.client.renderer.SubmitNodeCollector collector,int light,SkeletonRenderState state,float yaw,float pitch){
                    if(state.isInvisible)return;
                    var model=getParentModel();
                    var solid=net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
                    int stone=parallax?0xff39394f:0xff41434b;
                    int inlay=parallax?0xff95d6ec:0xffc1a5f9;
                    stack.pushPose();model.body.translateAndRotate(stack);
                    collector.submitCustomGeometry(stack,solid,(pose,vertices)->{
                        var out=new SpellSurfaces.Writer(pose,vertices,0,light);
                        InfernalBoneLayer.box(out,0,.19,0,.23,.21,.145,stone);
                        InfernalBoneLayer.box(out,0,.39,0,.25,.045,.16,0xff777584);
                        QuincyBowLayer.segment(out,new net.minecraft.world.phys.Vec3(0,.08,-.165),new net.minecraft.world.phys.Vec3(0,.31,-.165),.085,.013,inlay);
                        for(int sign:new int[]{-1,1}){
                            QuincyBowLayer.segment(out,new net.minecraft.world.phys.Vec3(sign*.20,.06,.12),new net.minecraft.world.phys.Vec3(sign*.37,-.16,.16),.13,.035,stone);
                            if(parallax){
                                double a=state.ageInTicks*.075+sign*Math.PI;
                                var at=new net.minecraft.world.phys.Vec3(sign*.43,.14+Math.sin(a)*.18,.18+Math.cos(a)*.24);
                                QuincyBowLayer.segment(out,at.add(0,-.16,0),at.add(0,.16,0),.01,.10,inlay);
                            }
                        }
                    });stack.popPose();
                    for(var arm:new net.minecraft.client.model.geom.ModelPart[]{model.rightArm,model.leftArm}){
                        stack.pushPose();arm.translateAndRotate(stack);
                        collector.submitCustomGeometry(stack,solid,(pose,vertices)->{
                            var out=new SpellSurfaces.Writer(pose,vertices,0,light);
                            InfernalBoneLayer.box(out,0,.05,0,.115,.12,.12,stone);
                            InfernalBoneLayer.box(out,0,.39,0,.09,.13,.10,stone);
                            InfernalBoneLayer.box(out,0,.39,-.104,.033,.08,.008,inlay);
                        });stack.popPose();
                    }
                }
            });
        }
        @Override public Identifier getTextureLocation(SkeletonRenderState state){return MaxMod.id("textures/entity/parallax_keeper.png");}
    }

    private static final class FlameAvatarRenderer extends WitherSkeletonRenderer {
        private FlameAvatarRenderer(net.minecraft.client.renderer.entity.EntityRendererProvider.Context context) {
            super(context);
            addLayer(new RenderLayer<SkeletonRenderState, SkeletonModel<SkeletonRenderState>>(this) {
                @Override
                public void submit(com.mojang.blaze3d.vertex.PoseStack stack,
                                   net.minecraft.client.renderer.SubmitNodeCollector collector, int light,
                                   SkeletonRenderState state, float yaw, float pitch) {
                    if (!state.isInvisible && state instanceof AvatarState avatar)
                        InfernalBoneLayer.body(stack, collector, getParentModel(), light, avatar.profile <= 0,
                                avatar.profile == 0 ? avatar.phase : 0, avatar.assembly);
                }
            });
        }

        @Override public Identifier getTextureLocation(SkeletonRenderState state) {
            return MaxMod.id("textures/entity/infernal_body_hidden.png");
        }

        @Override public SkeletonRenderState createRenderState() { return new AvatarState(); }

        @Override public void extractRenderState(WitherSkeleton mob, SkeletonRenderState state, float tick) {
            super.extractRenderState(mob, state, tick);
            if (mob instanceof dev.maxmod.FlameAvatarMob avatar && state instanceof AvatarState rendered) {
                rendered.phase = avatar.firePhase();
                rendered.profile = avatar.previewProfile();
                rendered.assembly = SpellVisuals.avatarAssembly(mob.getId());
            }
        }

        private static final class AvatarState extends SkeletonRenderState {
            int phase = 1;
            int profile;
            float assembly = 1;
        }
    }
}

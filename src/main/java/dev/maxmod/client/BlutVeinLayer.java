package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Thin branching spiritual blood vessels, following the animated skin surface. */
@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class BlutVeinLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final RandomSource CUBE = RandomSource.create(0);
    private BlutVeinLayer(AvatarRenderer<AbstractClientPlayer> renderer) { super(renderer); }
    @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new BlutVeinLayer(renderer));
        }
    }
    @Override public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState state, float yaw, float pitch) {
        var level = Minecraft.getInstance().level;
        if (level == null || state.isInvisible || state.isSpectator || !MagicClient.blutVeins(state.id, level.getGameTime())
                || !(level.getEntity(state.id) instanceof Player wearer)) return;
        boolean red = MagicClient.blutRed(state.id);
        var model = getParentModel();
        var bends = BendAttachments.capture(state,wearer,model);
        double head = wearer.isModelPartShown(PlayerModelPart.HAT) ? .285 : .254;
        double body = wearer.isModelPartShown(PlayerModelPart.JACKET) ? .145 : .129;
        paint(bends,stack,collector,model.body,0,.25,body,.025,.70,red,false,state.ageInTicks);
        paint(bends,stack,collector,model.head,0,.25,head,-.46,-.035,red,true,state.ageInTicks);
        limb(bends,stack,collector,model.rightArm,wearer.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE),red,state.ageInTicks);
        limb(bends,stack,collector,model.leftArm,wearer.isModelPartShown(PlayerModelPart.LEFT_SLEEVE),red,state.ageInTicks+6);
        if (!red) {
            limb(bends,stack,collector,model.rightLeg,wearer.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG),false,state.ageInTicks+3);
            limb(bends,stack,collector,model.leftLeg,wearer.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG),false,state.ageInTicks+9);
        }
    }
    private static void limb(BendAttachments.Frame bends,PoseStack stack,SubmitNodeCollector collector,ModelPart part,boolean sleeve,boolean red,float age) {
        var cube=part.getRandomCube(CUBE);
        double center=(cube.minX+cube.maxX)/32.0;
        double half=(cube.maxX-cube.minX)/32.0;
        paint(bends,stack,collector,part,center,half,.129+(sleeve?.016:0),cube.minY/16.0+.035,cube.maxY/16.0-.035,red,false,age);
    }
    private static void paint(BendAttachments.Frame bends,PoseStack stack,SubmitNodeCollector collector,ModelPart part,double center,double half,double depth,
            double top,double bottom,boolean red,boolean face,float age) {
        var deform=BendAttachments.mapping(bends,part,Vec3.ZERO);
        stack.pushPose();part.translateAndRotate(stack);
        collector.submitCustomGeometry(stack,RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png")),(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0,0xf000f0).deform(deform);
            for(int side:new int[]{-1,1}) {
                if(face && side==1) continue;
                int dark=red?0xff642439:0xff204a7d;
                int mid=red?0xffde5963:0xff459cd4;
                int light=red?0xffffc2bd:0xffb2e8ff;
                // Offset the three nested widths by fractions of a pixel to avoid coplanar surfaces.
                for(int layer=0;layer<3;layer++) {
                    double z=side*(depth+.0015*layer);
                    int color=layer==0?dark:layer==1?mid:light;
                    double width=(layer==0?.010:layer==1?.0055:.0022)*(face?.7:1);
                    if(layer==2 && Math.sin(age*.15+side)<-.35) continue;
                    if(face) {
                        for(int sign:new int[]{-1,1}) {
                            path(out,center,half,top,bottom,z,width,color,new double[]{sign*.94,.42,sign*.72,.59,sign*.80,.75,sign*.52,.92});
                            path(out,center,half,top,bottom,z,width*.6,color,new double[]{sign*.72,.59,sign*.48,.64,sign*.36,.74});
                        }
                    } else {
                        path(out,center,half,top,bottom,z,width,color,new double[]{-.36,.03,-.09,.21,-.24,.38,.18,.58,.08,.78,.38,.96});
                        path(out,center,half,top,bottom,z,width*.72,color,new double[]{-.09,.21,.47,.10,.82,.18});
                        path(out,center,half,top,bottom,z,width*.74,color,new double[]{-.24,.38,-.66,.49,-.83,.68});
                        path(out,center,half,top,bottom,z,width*.68,color,new double[]{.18,.58,.62,.49,.85,.62});
                        path(out,center,half,top,bottom,z,width*.55,color,new double[]{.08,.78,-.42,.86,-.70,.96});
                    }
                }
            }
        });stack.popPose();
    }
    private static void path(SpellSurfaces.Writer out,double center,double half,double top,double bottom,double z,double width,int color,double[] points) {
        for(int i=2;i<points.length;i+=2) {
            double x=center+points[i-2]*half,y=top+points[i-1]*(bottom-top);
            double ex=center+points[i]*half,ey=top+points[i+1]*(bottom-top);
            double dx=ex-x,dy=ey-y,length=Math.hypot(dx,dy);
            if(length<.0001)continue;
            double nx=-dy/length*width,ny=dx/length*width;
            Vec3 a=new Vec3(x+nx,y+ny,z),b=new Vec3(ex+nx,ey+ny,z),c=new Vec3(ex-nx,ey-ny,z),d=new Vec3(x-nx,y-ny,z);
            if(z>0){out.vertex(d,color);out.vertex(c,color);out.vertex(b,color);out.vertex(a,color);}
            else{out.vertex(a,color);out.vertex(b,color);out.vertex(c,color);out.vertex(d,color);}
        }
    }
}

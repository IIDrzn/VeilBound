package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Gear Four inflated, dark-coated upper arms, attached to vanilla model joints. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class RubberFormLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private RubberFormLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    @SubscribeEvent public static void addLayers(EntityRenderersEvent.AddLayers e){
        for(var skin:e.getSkins()){var renderer=e.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new RubberFormLayer(renderer));}
    }
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState state,float yaw,float pitch){
        if(state.isInvisible||state.isSpectator||MagicClient.gumGear(state.id)!=4)return;
        var game=Minecraft.getInstance();
        if(game.level==null||!(game.level.getEntity(state.id) instanceof AbstractClientPlayer p))return;
        var skin=p.getSkin().body().texturePath();
        arm(stack,collector,light,getParentModel().rightArm,skin,40,16);
        arm(stack,collector,light,getParentModel().leftArm,skin,32,48);
    }
    private static void arm(PoseStack stack,SubmitNodeCollector collector,int light,ModelPart part,net.minecraft.resources.Identifier skin,int u,int v){
        stack.pushPose();part.translateAndRotate(stack);
        collector.submitCustomGeometry(stack,RenderTypes.entityCutout(skin),(pose,out)->{
            RubberLimbVisuals.prism(pose,out,new Vec3(0,-.10,0),new Vec3(0,.70,0),
                new Vec3(1,0,0),new Vec3(0,0,-1),.205,u,v,0xff4d4856,light);
        });stack.popPose();
    }
}

package dev.maxmod.client;

import dev.maxmod.CelestialEnvoy;
import dev.maxmod.MaxMod;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class CelestialEnvoyRenderer extends MobRenderer<CelestialEnvoy,HumanoidRenderState,HumanoidModel<HumanoidRenderState>> {
    private final Identifier texture;
    private CelestialEnvoyRenderer(EntityRendererProvider.Context context,CelestialEnvoy.Kind k){
        super(context,new HumanoidModel<>(bake(k)),.45f);texture=MaxMod.id("textures/entity/celestial/"+k.id+".png");
    }
    private static net.minecraft.client.model.geom.ModelPart bake(CelestialEnvoy.Kind kind){
        var mesh=HumanoidModel.createMesh(CubeDeformation.NONE,0);
        var body=mesh.getRoot().getChild("body");
        body.addOrReplaceChild("envoy_mantle",CubeListBuilder.create().texOffs(64,18).addBox(-4.5f,0,-2.5f,9,10,5),PartPose.ZERO);
        body.addOrReplaceChild("envoy_satchel",CubeListBuilder.create().texOffs(64,36).addBox(-2,3,2,4,5,3),PartPose.ZERO);
        var head=mesh.getRoot().getChild("head");
        switch(kind){
            case PYRON->head.addOrReplaceChild("forge_hood",CubeListBuilder.create().texOffs(64,0).addBox(-4.5f,-9,-4.5f,9,3,9),PartPose.ZERO);
            case CRYONIS->body.addOrReplaceChild("winter_collar",CubeListBuilder.create().texOffs(64,0).addBox(-5,-1,-3,10,3,6),PartPose.ZERO);
            case VERDANTIS->head.addOrReplaceChild("woven_crown",CubeListBuilder.create().texOffs(64,0).addBox(-4.5f,-8.5f,-4.5f,9,2,9),PartPose.ZERO);
            case MECHANOS->head.addOrReplaceChild("survey_visor",CubeListBuilder.create().texOffs(64,0).addBox(-4.5f,-6,-5,9,2.5f,1.5f),PartPose.ZERO);
            case AETHERION->body.addOrReplaceChild("ceremonial_stole",CubeListBuilder.create().texOffs(64,0).addBox(-2.5f,0,-3.5f,5,12,1),PartPose.ZERO);
        }
        return LayerDefinition.create(mesh,128,64).bakeRoot();
    }
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers e){for(var k:CelestialEnvoy.Kind.values())e.registerEntityRenderer(CelestialEnvoy.type(k),c->new CelestialEnvoyRenderer(c,k));}
    @Override public HumanoidRenderState createRenderState(){return new HumanoidRenderState();}
    @Override public Identifier getTextureLocation(HumanoidRenderState state){return texture;}
}

package dev.maxmod.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** Animated guard blended over locomotion. Vanilla arm cubes remain rigid. */
public final class GuardPose {
    private GuardPose(){}
    public static void apply(Player player,float weight,float age,ModelPart body,ModelPart head,
            ModelPart right,ModelPart left,ModelPart rightLeg,ModelPart leftLeg){
        boolean armed=!player.getMainHandItem().isEmpty();
        ModelPart main=player.getMainArm()==HumanoidArm.RIGHT?right:left;
        ModelPart off=main==right?left:right;
        float side=main==right?1:-1,breath=Mth.sin(age*Mth.TWO_PI/50f)*.025f;
        body.xRot=Mth.lerp(weight,body.xRot,.14f);
        body.yRot=Mth.lerp(weight,body.yRot,side*(armed?-.23f:-.10f));
        head.xRot+=weight*.055f;
        main.xRot=Mth.lerp(weight,main.xRot,(armed?-1.05f:-1.62f)+breath);
        off.xRot=Mth.lerp(weight,off.xRot,(armed?-1.37f:-1.46f)-breath);
        main.yRot=Mth.lerp(weight,main.yRot,side*(armed?-.46f:-.31f));
        off.yRot=Mth.lerp(weight,off.yRot,-side*(armed?-.20f:-.37f));
        main.zRot=Mth.lerp(weight,main.zRot,side*(armed?.12f:-.16f));
        off.zRot=Mth.lerp(weight,off.zRot,-side*(armed?.10f:-.12f));
        // Preserve gait; only soften leg swing instead of fixing legs in place.
        rightLeg.xRot*=1-.20f*weight;leftLeg.xRot*=1-.20f*weight;
    }
}

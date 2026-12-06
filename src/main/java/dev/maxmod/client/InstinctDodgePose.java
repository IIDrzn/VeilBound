package dev.maxmod.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

public final class InstinctDodgePose {
    private InstinctDodgePose() {}

    public static void apply(float movement, ModelPart body, ModelPart head, ModelPart rightArm,
                             ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
        float bend = Math.abs(movement);
        body.xRot = Mth.lerp(bend, body.xRot, .15f);
        body.yRot -= movement * .29f;
        body.zRot += movement * .19f;
        head.yRot += movement * .14f;
        head.zRot -= movement * .08f;
        rightArm.xRot = Mth.lerp(bend, rightArm.xRot, -.35f - movement * .30f);
        leftArm.xRot = Mth.lerp(bend, leftArm.xRot, -.35f + movement * .30f);
        rightArm.zRot = Mth.lerp(bend, rightArm.zRot, .14f + movement * .10f);
        leftArm.zRot = Mth.lerp(bend, leftArm.zRot, -.14f + movement * .10f);
        rightLeg.xRot = Mth.lerp(bend, rightLeg.xRot, -.23f + movement * .30f);
        leftLeg.xRot = Mth.lerp(bend, leftLeg.xRot, -.23f - movement * .30f);
        rightLeg.zRot += movement * .20f;
        leftLeg.zRot += movement * .20f;
    }
}

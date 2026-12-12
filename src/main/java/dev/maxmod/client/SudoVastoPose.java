package dev.maxmod.client;

import dev.maxmod.Spell;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Standing manifestation on the native player joints. Both tracks meet at MASK_GRASP. */
public final class SudoVastoPose {
    private static final Angles REST = new Angles(0, 0, 0);
    private static final Pose NEUTRAL = new Pose(0, 0, REST, REST, REST, REST, REST, REST);
    private static final Pose MASK_GRASP = new Pose(1, .20f,
            new Angles(.16f, -.08f, -.04f), new Angles(.13f, -.09f, .11f),
            new Angles(-2.53f, -.11f, .13f), new Angles(-.31f, -.17f, -.30f),
            new Angles(-.18f, 0, .06f), new Angles(.15f, 0, -.05f));
    private static final Key[] CHARGE = {
            new Key(0, NEUTRAL),
            new Key(8, new Pose(.78f, .12f,
                    new Angles(.11f, -.09f, -.04f), new Angles(.17f, .08f, .08f),
                    new Angles(-.76f, .19f, .19f), new Angles(-.48f, -.18f, -.23f),
                    new Angles(-.13f, 0, .04f), new Angles(.10f, 0, -.04f))),
            new Key(20, new Pose(1, .26f,
                    new Angles(.24f, -.08f, -.06f), new Angles(.29f, .07f, .13f),
                    new Angles(-1.62f, .13f, .22f), new Angles(-.55f, -.19f, -.17f),
                    new Angles(-.19f, 0, .06f), new Angles(.13f, 0, -.05f))),
            new Key(39, new Pose(1, .17f,
                    new Angles(.17f, -.09f, -.05f), new Angles(.19f, .07f, .12f),
                    new Angles(-1.84f, .02f, .16f), new Angles(-.40f, -.17f, -.24f),
                    new Angles(-.16f, 0, .06f), new Angles(.14f, 0, -.05f))),
            new Key(Spell.SUDO_VASTO_WINDUP, MASK_GRASP)
    };
    private static final Key[] REVEAL = {
            new Key(0, MASK_GRASP),
            new Key(6, new Pose(1, .32f,
                    new Angles(.21f, -.13f, -.08f), new Angles(.16f, -.08f, .16f),
                    new Angles(-2.55f, -.11f, .15f), new Angles(-.57f, -.22f, -.38f),
                    new Angles(-.20f, 0, .07f), new Angles(.14f, 0, -.07f))),
            new Key(MagicClient.SUDO_MASK_REVEAL_TICK, new Pose(1, .18f,
                    new Angles(.12f, -.09f, -.05f), new Angles(.09f, -.04f, .08f),
                    new Angles(-2.43f, -.23f, .19f), new Angles(-.48f, -.20f, -.42f),
                    new Angles(-.19f, 0, .07f), new Angles(.13f, 0, -.07f))),
            new Key(11, new Pose(1, .05f,
                    new Angles(-.15f, .13f, .08f), new Angles(-.32f, -.15f, -.05f),
                    new Angles(-1.77f, .15f, .75f), new Angles(-.17f, .03f, -.68f),
                    new Angles(-.15f, 0, .08f), new Angles(.20f, 0, -.08f))),
            new Key(15, new Pose(1, .02f,
                    new Angles(-.07f, .04f, .03f), new Angles(-.11f, -.05f, -.03f),
                    new Angles(-.39f, .05f, .51f), new Angles(-.06f, -.08f, -.42f),
                    new Angles(-.11f, 0, .06f), new Angles(.11f, 0, -.06f))),
            new Key(19, new Pose(.75f, .02f,
                    new Angles(0, 0, .01f), new Angles(-.02f, 0, -.02f),
                    new Angles(-.09f, -.03f, .25f), new Angles(.03f, .02f, -.21f),
                    new Angles(-.04f, 0, .03f), new Angles(.06f, 0, -.03f))),
            new Key(MagicClient.SUDO_REVEAL_TICKS, NEUTRAL)
    };

    private record Angles(float pitch, float yaw, float roll) {}
    private record Pose(float influence, float hipDrop, Angles torso, Angles head,
                        Angles leadingArm, Angles trailingArm, Angles leadingLeg, Angles trailingLeg) {}
    private record Key(float tick, Pose pose) {}

    private SudoVastoPose() {}

    public static void apply(float tick, boolean charge, boolean rightHanded, boolean grounded, float movement,
                             ModelPart body, ModelPart head, ModelPart rightArm, ModelPart leftArm,
                             ModelPart rightLeg, ModelPart leftLeg) {
        Key[] clip = charge ? CHARGE : REVEAL;
        int next = 1;
        while (next < clip.length - 1 && tick > clip[next].tick) next++;
        var from = clip[next - 1];
        var to = clip[next];
        float t = Mth.clamp((tick - from.tick) / (to.tick - from.tick), 0, 1);
        var a = from.pose;
        var b = to.pose;
        // The neutral ends use the live Minecraft stance. Keep release and charge spatially continuous.
        float weight = Mth.lerp(t, a.influence, b.influence);
        if (weight <= 0) return;
        t = t * t * (3 - 2 * t);
        float mirror = rightHanded ? 1 : -1;
        float support = grounded ? 1 - Mth.clamp(movement * 1.8f, 0, 1) : 0;
        float hips = Mth.lerp(t, a.hipDrop, b.hipDrop) * weight * support;
        float lean = Mth.lerp(t, a.torso.pitch, b.torso.pitch) * weight * (.45f + support * .55f);
        float turn = Mth.lerp(t, a.torso.yaw, b.torso.yaw) * mirror * weight;
        float tilt = Mth.lerp(t, a.torso.roll, b.torso.roll) * mirror * weight;
        var torso = new Quaternionf().rotationZYX(tilt, turn, lean);
        var anchor = new Vector3f();
        followHips(body, torso, anchor, hips);
        followHips(head, torso, anchor, hips);
        followHips(rightArm, torso, anchor, hips);
        followHips(leftArm, torso, anchor, hips);
        body.xRot += lean;
        body.yRot += turn;
        body.zRot += tilt;
        orient(head, a.head, b.head, t, weight, mirror, lean, turn, tilt);
        orient(rightHanded ? rightArm : leftArm, a.leadingArm, b.leadingArm,
                t, weight, mirror, lean, turn, tilt);
        orient(rightHanded ? leftArm : rightArm, a.trailingArm, b.trailingArm,
                t, weight, mirror, lean, turn, tilt);
        stance(rightHanded ? rightLeg : leftLeg, a.leadingLeg, b.leadingLeg, t, weight * support, mirror);
        stance(rightHanded ? leftLeg : rightLeg, a.trailingLeg, b.trailingLeg, t, weight * support, mirror);
    }

    private static void followHips(ModelPart joint, Quaternionf torso, Vector3f anchor, float hips) {
        torso.transform(anchor.set(joint.x, joint.y - 12, joint.z));
        joint.x = anchor.x;
        joint.y = 12 + anchor.y + hips;
        joint.z = anchor.z;
    }

    private static void orient(ModelPart joint, Angles a, Angles b, float t, float weight,
                               float mirror, float lean, float turn, float tilt) {
        joint.xRot = Mth.lerp(weight, joint.xRot, Mth.lerp(t, a.pitch, b.pitch)) + lean;
        joint.yRot = Mth.lerp(weight, joint.yRot, mirror * Mth.lerp(t, a.yaw, b.yaw)) + turn;
        joint.zRot = Mth.lerp(weight, joint.zRot, mirror * Mth.lerp(t, a.roll, b.roll)) + tilt;
    }

    private static void stance(ModelPart leg, Angles a, Angles b, float t, float support, float mirror) {
        float standingReach = 12 * Mth.cos(leg.xRot) * Mth.cos(leg.zRot);
        orient(leg, a, b, t, support, mirror, 0, 0, 0);
        leg.y += standingReach - 12 * Mth.cos(leg.xRot) * Mth.cos(leg.zRot);
    }
}

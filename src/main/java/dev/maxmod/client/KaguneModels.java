package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.KaguneForm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderHandEvent;

public final class KaguneModels {
    private KaguneModels() {}

    static void submit(PoseStack stack, SubmitNodeCollector collector, int light, PlayerModel model,
                       AvatarRenderState player, MagicClient.TendrilPose form, boolean active,
                       MagicClient.DirectionalDodge dodge, KaguneProfiles.Profile profile) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        float tick = level.getGameTime() % 24_000 + player.partialTick;
        float age = level.getGameTime() - form.motionAt() + player.partialTick;
        float formation = active ? level.getGameTime() - form.stageAt() + player.partialTick
                : 12 - (form.until() - level.getGameTime() - player.partialTick);
        float assembly = active ? envelope(formation / 9) : 1 - envelope(formation / 12);
        if (assembly < .015f) return;
        double guard = form.guardBlend(level.getGameTime(), player.partialTick);
        double hit = pulse(age, switch (form.motion()) {
            case STRIKE, BARRAGE -> 8;
            case SWIPE, SLAM, PIERCER, PILLAR -> 15;
            default -> 0;
        });
        double spring = dodge != null ? pulse(dodge.progress(), 1) : 0;
        double reach = Math.clamp(form.reach(), 1.5, 10);
        if (spring > 0) reach = 2 + spring * 2;
        KaguneForm shape = form.shape();
        Vec3[] first;
        Vec3[] second = null;
        if (shape == KaguneForm.REFINED_TENDRIL) {
            first = tendril(tick, reach, hit, spring, guard, dodge);
        } else {
            first = appendage(-1, shape, tick, reach, hit, guard, spring, dodge);
            second = appendage(1, shape, tick + 6, reach, hit, guard, spring, dodge);
        }
        Vec3[] opposite = second;
        var firstEdit = profile.at(0);
        var secondEdit = profile.at(1);
        edit(first, firstEdit);
        if (opposite != null) edit(opposite, secondEdit);
        float firstGrowth = limbGrowth(firstEdit, formation, active);
        float secondGrowth = limbGrowth(secondEdit, formation, active);
        stack.pushPose();
        model.body.translateAndRotate(stack);
        collector.submitCustomGeometry(stack, KaguneMesh.SOLID, (pose, output) -> {
            var mesh = new KaguneMesh(pose, output, light, profile.material());
            organic(mesh, first, shape, firstGrowth, firstEdit.width(), profile.material().aspect());
            if (opposite != null) organic(mesh, opposite, shape, secondGrowth, secondEdit.width(), profile.material().aspect());
            if (shape.dragon()) backArmor(mesh, assembly * profile.armor(), shape == KaguneForm.DRAGON_GUARD);
        });
        SpellGeometry.submit(collector, stack, PortalMaterials.BLOOD, (pose, output) -> {
            var out = new SpellSurfaces.Writer(pose, output, tick * .023f);
            seams(out, first, tick, firstGrowth, profile.material().glow(true));
            if (opposite != null) seams(out, opposite, tick + 6, secondGrowth, profile.material().glow(true));
        });
        stack.popPose();

        if (shape == KaguneForm.DRAGON_BLADE) {
            stack.pushPose();
            boolean left = player.mainArm == HumanoidArm.LEFT;
            (left ? model.leftArm : model.rightArm).translateAndRotate(stack);
            collector.submitCustomGeometry(stack, KaguneMesh.SOLID, (pose, output) -> {
                var mesh = new KaguneMesh(pose, output, light, profile.material());
                drawBlade(mesh, new Vec3(left ? .035 : -.035, .55, -.06), new Vec3(0, .78, -.62), assembly, hit);
            });
            stack.popPose();
        }
    }

    static void guard(RenderHandEvent event, KaguneForm shape, float amount) {
        double width = shape == KaguneForm.DRAGON_GUARD ? .47 : shape == KaguneForm.REFINED_CLAW ? .27 : .17;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), KaguneMesh.SOLID, (pose, output) -> {
            var mesh = new KaguneMesh(pose, output, event.getPackedLight());
            for (int side = -1; side <= 1; side += 2) {
                Vec3 shoulder = new Vec3(side * (.86 - .18 * amount), -.55, -.94);
                Vec3 wrist = new Vec3(side * (.38 + .15 * (1 - amount)), .02, -1.50);
                mesh.plate(shoulder, wrist, width * amount, .18 * amount, KaguneMesh.CARAPACE);
                mesh.taper(wrist, wrist.add(-side * .32 * amount, .33, -.19), width * .58 * amount,
                        .13 * amount, .025, .026, KaguneMesh.CREST);
            }
        });
    }

    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, ModelPart arm, int light) {
        var game = Minecraft.getInstance();
        var player = game.player;
        if (player == null || game.level == null || player.isSpectator() || player.isInvisible()) return;
        boolean right = arm.x < 0;
        if ((player.getMainArm() == HumanoidArm.RIGHT) != right) return;
        var form = MagicClient.tendrils(player.getId());
        if (form == null || form.shape() != KaguneForm.DRAGON_BLADE) return;
        var profile = KaguneProfiles.render(player.getId(), form.anatomy());
        float age = game.level.getGameTime() - form.stageAt() + game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float growth = envelope(age / 9);
        if (growth < .02f) return;
        stack.pushPose();
        arm.translateAndRotate(stack);
        collector.submitCustomGeometry(stack, KaguneMesh.SOLID, (pose, output) ->
                drawBlade(new KaguneMesh(pose, output, light, profile.material()),
                        new Vec3(right ? -.035 : .035, .55, -.06), new Vec3(0, .78, -.62), growth, 0));
        stack.popPose();
    }

    private static Vec3[] appendage(int side, KaguneForm shape, double age, double reach,
                                    double hit, double guard, double spring, MagicClient.DirectionalDodge dodge) {
        double sway = Math.sin(age * .15) * .09;
        boolean armor = shape == KaguneForm.DRAGON_GUARD;
        boolean blade = shape == KaguneForm.DRAGON_BLADE;
        double width = armor ? 1.04 : blade ? .79 : .94;
        Vec3[] idle = {
                new Vec3(side * .16, .52, .145), new Vec3(side * .40, .46, .47),
                new Vec3(side * .74 * width, .24 + sway, .45), new Vec3(side * 1.04 * width, .28 + sway, .08),
                new Vec3(side * .94 * width, armor ? .77 : .43, -.49),
                new Vec3(side * .56 * width, armor ? .96 : .62, -.69),
                new Vec3(side * .36 * width, armor ? .87 : .58, -.67)
        };
        for (int n = 1; n < idle.length; n++) {
            double t = n / (idle.length - 1d);
            double arch = Math.sin(Math.PI * t);
            Vec3 attack = idle[0].add(side * (.29 + arch * (armor ? 1.4 : .88)), -.14 * arch,
                    -reach * t * (blade ? 1 : armor ? .69 : .78));
            Vec3 shell = new Vec3(side * (.18 + .82 * arch - .24 * t), .16 + .52 * t, -t * .88);
            Vec3 brace = vaultPoint(idle[0], side, t, dodge);
            idle[n] = idle[n].lerp(attack, hit).lerp(shell, guard).lerp(brace, spring);
        }
        return idle;
    }

    private static Vec3[] tendril(double age, double reach, double hit, double spring, double guard,
                                  MagicClient.DirectionalDodge dodge) {
        Vec3 root = new Vec3(.07, .62, .15);
        Vec3[] points = new Vec3[10];
        points[0] = root;
        for (int i = 1; i < points.length; i++) {
            double t = i / (points.length - 1d);
            double arch = Math.sin(t * Math.PI);
            Vec3 idle = root.add(.86 * Math.sin(t * 3.1) + .08 * Math.sin(age * .12 - t * 9) * t,
                    -.61 * arch + .29 * t, 2.66 * t);
            Vec3 stab = root.add(.52 * arch, -.24 * arch + .24 * t, -reach * t);
            Vec3 shield = new Vec3(.97 * arch - .22 * t, .55 - .52 * arch, -t * 1.20);
            points[i] = idle.lerp(stab, hit).lerp(shield, guard).lerp(vaultPoint(root, 1, t, dodge), spring);
        }
        return points;
    }

    private static Vec3 vaultPoint(Vec3 root, int side, double progress, MagicClient.DirectionalDodge dodge) {
        double x = dodge == null ? 0 : dodge.right() * 2.8;
        double z = dodge == null ? .9 : dodge.forward() * 2.5;
        return root.add((side * .61 + x) * progress, 1.62 * progress, z * progress);
    }

    private static void edit(Vec3[] points, KaguneProfiles.Limb profile) {
        Vec3 root = points[0];
        for (int j = 1; j < points.length; j++) {
            double progress = j / (double) (points.length - 1);
            Vec3 offset = points[j].subtract(root);
            var a = profile.point((int) Math.floor(progress * 5));
            var b = profile.point((int) Math.ceil(progress * 5));
            Vec3 detail = new Vec3(a.x(), a.y(), a.z()).lerp(new Vec3(b.x(), b.y(), b.z()), progress * 5 % 1);
            points[j] = root.add(offset.multiply(profile.length() * profile.spread(), profile.length(), profile.length()))
                    .add(detail).add(0, profile.lift() * progress, 0);
        }
    }

    private static float limbGrowth(KaguneProfiles.Limb limb, float age, boolean active) {
        return limb.curve(!active).sample(active ? envelope((age - limb.delay()) / 9) : 1 - envelope(age / 12));
    }

    private static void organic(KaguneMesh mesh, Vec3[] points, KaguneForm shape, double growth,
                                double widthScale, double aspect) {
        if (growth < .015f) return;
        boolean claw = shape == KaguneForm.REFINED_CLAW;
        boolean armor = shape == KaguneForm.DRAGON_GUARD;
        boolean longLimb = shape == KaguneForm.REFINED_TENDRIL;
        double width = (armor ? .235 : claw ? .174 : .128) * widthScale;
        for (int i = 1; i < points.length; i++) {
            double t = (i - 1d) / (points.length - 1d);
            double radius = Math.max(.025, width * (1 - .71 * t) * growth);
            Vec3 a = points[0].lerp(points[i - 1], growth);
            Vec3 b = points[0].lerp(points[i], growth);
            mesh.taper(a, b, radius * .76, radius * .78, radius * .63, radius * .60, KaguneMesh.JOINT);
            mesh.plate(a.lerp(b, .06), a.lerp(b, .98), radius, radius * (armor ? .48 : .69) * aspect,
                    longLimb ? KaguneMesh.MUSCLE : KaguneMesh.CARAPACE);
        }
        Vec3 tip = points[0].lerp(points[points.length - 1], growth);
        Vec3 bend = points[0].lerp(points[points.length - 2], growth);
        Vec3 facing = tip.subtract(bend).normalize();
        KaguneMesh.Basis frame = KaguneMesh.Basis.along(facing);
        if (claw) {
            for (int finger = -1; finger <= 1; finger++) {
                Vec3 knuckle = frame.point(tip, finger * .10 * growth, 0, 0);
                Vec3 middle = frame.point(knuckle, finger * .03 * growth, .09 * growth, .25 * growth);
                Vec3 point = frame.point(middle, -finger * .018 * growth, -.14 * growth, .16 * growth);
                mesh.taper(knuckle, middle, .085 * growth, .067 * growth, .052 * growth, .039 * growth, KaguneMesh.CREST);
                mesh.taper(middle, point, .054 * growth, .041 * growth, .008, .006, KaguneMesh.BLADE);
            }
        } else {
            mesh.taper(tip, tip.add(facing.scale((longLimb ? .36 : .22) * growth)),
                    .07 * growth, .055 * growth, .009, .006, KaguneMesh.STINGER);
        }
    }

    private static void backArmor(KaguneMesh mesh, double growth, boolean thick) {
        for (int side = -1; side <= 1; side += 2) {
            for (int plate = 0; plate < 3; plate++) {
                Vec3 a = new Vec3(side * .13, .14 + plate * .12, .158);
                Vec3 b = a.add(side * (.26 - plate * .041) * growth, (-.12 + plate * .063) * growth, .04);
                mesh.plate(a, b, (thick ? .16 : .09) * growth, (thick ? .16 : .12) * growth,
                        plate == 0 ? KaguneMesh.CREST : KaguneMesh.CARAPACE);
            }
        }
    }

    private static void drawBlade(KaguneMesh mesh, Vec3 hand, Vec3 axis, double growth, double hit) {
        KaguneMesh.Basis frame = KaguneMesh.Basis.along(axis);
        Vec3 collar = frame.point(hand, 0, 0, .17 * growth);
        Vec3 bevel = frame.point(collar, -.025 * growth, 0, .49 * growth);
        Vec3 tip = frame.point(bevel, -.14 * growth, 0, (1.10 + .30 * hit) * growth);
        mesh.plate(hand.add(0, -.17, .09), collar, .155 * growth, .115 * growth, KaguneMesh.CARAPACE);
        mesh.taper(collar, bevel, .23 * growth, .11 * growth, .19 * growth, .081 * growth, KaguneMesh.BLADE);
        mesh.taper(bevel, tip, .19 * growth, .081 * growth, .006, .004, KaguneMesh.BLADE);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 barb = frame.point(collar, side * .40 * growth, 0, .33 * growth);
            mesh.taper(collar, barb, .09 * growth, .064 * growth, .006, .008, KaguneMesh.STINGER);
        }
    }

    private static void seams(SpellSurfaces.Writer out, Vec3[] points, float age, float bloom, float intensity) {
        if (bloom < .015f || intensity <= 0) return;
        for (int i = 1; i < points.length; i++) {
            float t = i / (float) points.length;
            Vec3 a = points[0].lerp(points[i - 1], bloom).add(0, -.06 * (1 - t), 0);
            Vec3 b = points[0].lerp(points[i], bloom).add(0, -.05 * (1 - t), 0);
            Vec3 side = KaguneMesh.Basis.along(b.subtract(a)).side().scale(.018 * (1 - .55 * t));
            int alpha = (int) Math.min(255, (.50 + .30 * Math.sin(age * .47 - i * .83)) * bloom * intensity * 255);
            int tint = alpha << 24 | 0xef315a;
            out.vertex(a.subtract(side), tint, 0, 0);
            out.vertex(a.add(side), tint, 1, 0);
            out.vertex(b.add(side), tint, 1, 1);
            out.vertex(b.subtract(side), tint, 0, 1);
        }
    }

    private static float envelope(float t) {
        float x = Math.clamp(t, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static double pulse(float age, float life) {
        return life > 0 && age >= 0 && age < life ? Math.sin(Math.PI * age / life) : 0;
    }
}

package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class ZangetsuWrapLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final net.minecraft.resources.Identifier RELEASE = MaxMod.id("shikai_zangetsu");
    private static final net.minecraft.resources.Identifier BANKAI = MaxMod.id("tensa_zangetsu");
    private static final net.minecraft.resources.Identifier DANGAI = MaxMod.id("dangai_zangetsu");
    private static final net.minecraft.resources.Identifier MUGETSU = MaxMod.id("mugetsu_concealed");
    private static final net.minecraft.client.renderer.rendertype.RenderType CLOTH =
            RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
    private static final net.minecraft.client.renderer.rendertype.RenderType SKIRT =
            RenderTypes.entityCutoutCull(MaxMod.id("textures/effect/surfaces/white.png"));
    private static final net.minecraft.client.renderer.rendertype.RenderType SPIRIT_CLOTH =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/mugetsu_wrap_weave.png"));

    private ZangetsuWrapLayer(AvatarRenderer<AbstractClientPlayer> renderer) { super(renderer); }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new ZangetsuWrapLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yaw, float pitch) {
        var level = Minecraft.getInstance().level;
        if (level == null || state.isInvisible || state.isSpectator
                || !(level.getEntity(state.id) instanceof AbstractClientPlayer player)) return;
        // The Hollow body is authoritative when Bankai is combined with Vasto.
        if (MagicClient.vastoBodyReveal(state.id, level.getGameTime(), state.partialTick) > 0) return;
        var manifestation = player.getMainHandItem().get(DataComponents.ITEM_MODEL);
        boolean slim = player.getSkin().model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        var transition = MagicClient.pose(state.id);
        boolean dangaiPose = transition != null && transition.spell() == dev.maxmod.Spell.MUGETSU
                && (transition.phase() == dev.maxmod.MagicNetwork.CastPhase.DANGAI_RISE
                || transition.phase() == dev.maxmod.MagicNetwork.CastPhase.DANGAI_PREVIEW);
        boolean charging = transition != null && transition.spell() == dev.maxmod.Spell.MUGETSU
                && transition.phase() == dev.maxmod.MagicNetwork.CastPhase.START
                && level.getGameTime() - transition.start() >= 21;
        if (transition != null && transition.spell() == dev.maxmod.Spell.MUGETSU
                && transition.phase() == dev.maxmod.MagicNetwork.CastPhase.START && !charging) {
            float age = level.getGameTime() - transition.start() + state.partialTick;
            MugetsuArmFire.submitMantle(stack, collector, getParentModel().body, state.ageInTicks,
                    Math.clamp(age / 30f, 0, .58f));
        }
        boolean dissipating = transition != null && transition.spell() == dev.maxmod.Spell.MUGETSU
                && transition.phase() == dev.maxmod.MagicNetwork.CastPhase.RELEASE;
        if (BANKAI.equals(manifestation) || DANGAI.equals(manifestation) || MUGETSU.equals(manifestation) || dissipating || dangaiPose || charging) {
            float assembly = dangaiPose && transition.phase() == dev.maxmod.MagicNetwork.CastPhase.DANGAI_RISE
                    ? Math.clamp((level.getGameTime() - transition.start() + state.partialTick - 5) / 31, 0, 1) : 1;
            bankai(stack, collector, state, getParentModel(), player.getMainArm(),
                    DANGAI.equals(manifestation) || dangaiPose, MUGETSU.equals(manifestation) || dissipating || charging,
                    slim, light, assembly, player);
            return;
        }
        if (!RELEASE.equals(manifestation)) return;
        boolean right = player.getMainArm() == HumanoidArm.RIGHT;
        float speed = Math.clamp(state.walkAnimationSpeed + state.attackTime * 1.3f, 0, 1);
        part(stack, collector, right ? getParentModel().rightArm : getParentModel().leftArm, light,
                out -> shikaiRibbon(out, handCenter(right, slim), state.ageInTicks, speed));
    }

    private static double handCenter(boolean right, boolean slim) {
        return (right ? -1 : 1) * (slim ? .03125 : .0625);
    }

    public static boolean hasWeaponHand(net.minecraft.resources.Identifier model) {
        return RELEASE.equals(model) || BANKAI.equals(model) || DANGAI.equals(model) || MUGETSU.equals(model);
    }

    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, PlayerModel model,
                                   AbstractClientPlayer player, net.minecraft.client.model.geom.ModelPart arm, int light) {
        boolean right = arm == model.rightArm;
        if (right != (player.getMainArm() == HumanoidArm.RIGHT)) return;
        var manifestation = player.getMainHandItem().get(DataComponents.ITEM_MODEL);
        if (!hasWeaponHand(manifestation)) return;
        var world = Minecraft.getInstance().level;
        if (world != null && MagicClient.vastoAppearance(player.getId(), world.getGameTime())) return;
        boolean slim = player.getSkin().model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        double center = handCenter(right, slim);
        float age = player.tickCount + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        if (DANGAI.equals(manifestation)) {
            var skin = RenderTypes.entityCutout(player.getSkin().body().texturePath());
            part(stack, collector, arm, skin, light, out -> skinBox(out, center, .215, 0,
                    slim ? .101 : .131, .327, .132, right));
        }
        part(stack, collector, arm, MUGETSU.equals(manifestation) ? SPIRIT_CLOTH : CLOTH, light, out -> {
            if (RELEASE.equals(manifestation)) {
                shikaiRibbon(out, center, age, player.getAttackAnim(0));
            } else if (MUGETSU.equals(manifestation)) {
                MugetsuMantle.arm(out, center, slim, true, age, 1);
            } else {
                boolean dangai = DANGAI.equals(manifestation);
                sleeve(out, center, slim, dangai, 0xff17151e, 0xffc3b9a9);
                chain(out, center, slim, right, dangai, age);
            }
        });
        if (MUGETSU.equals(manifestation)) {
            var clock = MagicClient.pose(player.getId());
            float elapsed = clock == null || player.level() == null ? 80 : player.level().getGameTime() - clock.start();
            float strength = Math.clamp((elapsed - 46) / 23, 0, 1);
            MugetsuArmFire.submit(stack, collector, arm, center, age, strength, Math.clamp((elapsed - 65) / 15, 0, 1));
        }
    }

    private static void shikaiRibbon(SpellSurfaces.Writer writer, double center, float motion, float speed) {
            Vec3 root = new Vec3(center, .597, .085);
            Vec3 before = root;
            Vec3 edge = new Vec3(.026, 0, 0);
            for (int segment = 1; segment <= 12; segment++) {
                double t = segment / 12d;
                double wave = Math.sin(motion * .29 - t * 5.4) * (.11 + speed * .24) * t;
                Vec3 next = root.add(wave, t * (.39 - speed * .23), t * (.19 + speed * .43));
                Vec3 nextEdge = new Vec3(.026 * (1 - t * .88), 0, wave * .16);
                int color = segment % 4 == 0 ? 0xffa6a0a0 : 0xffe0d8cb;
                for (int face : new int[]{-1, 1}) {
                    writer.vertex(before.add(edge.scale(face)), color);
                    writer.vertex(next.add(nextEdge.scale(face)), color);
                    writer.vertex(next.subtract(nextEdge.scale(face)), color);
                    writer.vertex(before.subtract(edge.scale(face)), color);
                }
                before = next;
                edge = nextEdge;
            }
    }

    private static void bankai(PoseStack stack, SubmitNodeCollector collector, AvatarRenderState state,
                               PlayerModel model, HumanoidArm arm, boolean dangai, boolean mugetsu,
                               boolean slim, int light, float assembly, AbstractClientPlayer player) {
        float legStride = Math.clamp(Math.max(Math.abs(model.rightLeg.xRot), Math.abs(model.leftLeg.xRot)), 0, 1.4f);
        if (mugetsu) {
            mugetsu(stack, collector, state, model, arm, slim, light, legStride);
            return;
        }
        int cloth = dangai ? 0xff17151d : 0xff1d1a22;
        int seam = dangai ? 0xffd5cabb : 0xffded3c2;
        int lining = dangai ? 0xff591c2a : 0xff682232;
        if (assembly < .12f) return;
        // The exposed V-neck and torn sleeve must not show the player's underlying shirt.
        if (dangai) {
            var skin = RenderTypes.entityCutout(player.getSkin().body().texturePath());
            boolean right = arm == HumanoidArm.RIGHT;
            part(stack, collector, model.body, skin, light, out -> skinBox(out, 0, .20, 0, .253, .20, .132, right));
            part(stack, collector, right ? model.rightArm : model.leftArm, skin, light,
                    out -> skinBox(out, handCenter(right, slim), .215, 0, slim ? .101 : .131, .327, .132, right));
        }
        part(stack, collector, model.body, light, out -> robeBodice(out, cloth, seam, dangai));
        float motion = Math.clamp(state.walkAnimationSpeed + state.attackTime, 0, 1);
        part(stack, collector, model.body, SKIRT, light,
                out -> robeSkirt(out, state.ageInTicks, motion, legStride, cloth, lining, seam, dangai, assembly));
        for (boolean right : new boolean[]{true, false}) {
            boolean weaponArm = right == (arm == HumanoidArm.RIGHT);
            double center = handCenter(right, slim);
            part(stack, collector, right ? model.rightArm : model.leftArm, light,
                    out -> sleeve(out, center, slim, dangai && weaponArm, cloth, seam));
            if (assembly > .48f) part(stack, collector, right ? model.rightLeg : model.leftLeg, light, out -> {
                InfernalBoneLayer.box(out, 0, .317, 0, .150, .436, .151, cloth);
                InfernalBoneLayer.box(out, right ? -.091 : .091, .319, -.154, .018, .394, .007, lining);
            });
        }
        boolean right = arm == HumanoidArm.RIGHT;
        part(stack, collector, right ? model.rightArm : model.leftArm, light,
                out -> chain(out, handCenter(right, slim), slim, right, dangai, state.ageInTicks,
                        Math.clamp((assembly - .37f) / .63f, 0, 1)));
    }

    private static void mugetsu(PoseStack stack, SubmitNodeCollector collector, AvatarRenderState state,
                                PlayerModel model, HumanoidArm arm, boolean slim, int light, float stride) {
        var clock = MagicClient.pose(state.id);
        var level = Minecraft.getInstance().level;
        float elapsed = clock == null || level == null || clock.spell() != dev.maxmod.Spell.MUGETSU ? dev.maxmod.Spell.MUGETSU_TRANSFORM_TICKS
                : level.getGameTime() - clock.start() + state.partialTick;
        boolean release = clock != null && clock.phase() == dev.maxmod.MagicNetwork.CastPhase.RELEASE;
        float settling = release ? 1 - Math.clamp(elapsed / dev.maxmod.Spell.MUGETSU_DISSIPATION_TICKS, 0, 1) : 1;
        float wraps = release ? settling : Math.clamp((elapsed - 21) / 16, .35f, 1);
        float shell = release ? settling : Math.clamp((elapsed - 25) / 16, .35f, 1);
        if (wraps > .24f) {
            part(stack, collector, model.head, SPIRIT_CLOTH, light, out -> MugetsuMantle.face(out, wraps));
            part(stack, collector, model.head, light, out -> MugetsuMantle.hair(out, state.ageInTicks, wraps));
        }
        float flame = release ? settling : Math.clamp(elapsed / 34f, 0, 1);
        MugetsuArmFire.submitMantle(stack, collector, model.body, state.ageInTicks, flame);
        part(stack, collector, model.body, SPIRIT_CLOTH, light, out -> {
            if (wraps > .24f) MugetsuMantle.torso(out, wraps);
            MugetsuMantle.train(out, state.ageInTicks, stride, wraps);
        });
        for (boolean right : new boolean[]{true, false}) {
            boolean weaponArm = right == (arm == HumanoidArm.RIGHT);
            var animatedArm = right ? model.rightArm : model.leftArm;
            if (shell > .27f) part(stack, collector, animatedArm, SPIRIT_CLOTH, light,
                    out -> MugetsuMantle.arm(out, handCenter(right, slim), slim, weaponArm, state.ageInTicks, shell));
            if (weaponArm) {
                float fire = release ? settling : Math.clamp((elapsed - 46) / 23, 0, 1);
                float flare = release ? settling : Math.clamp((elapsed - 65) / 15, 0, 1);
                MugetsuArmFire.submit(stack, collector, animatedArm, handCenter(right, slim), state.ageInTicks, fire, flare);
            }
            if (wraps > .25f) part(stack, collector, right ? model.rightLeg : model.leftLeg, SPIRIT_CLOTH, light,
                    out -> MugetsuMantle.leg(out, right));
        }
    }

    private static void robeBodice(SpellSurfaces.Writer out, int cloth, int trim, boolean dangai) {
        InfernalBoneLayer.box(out, 0, .358, .107, .263, .371, .048, cloth);
        if (!dangai) InfernalBoneLayer.box(out, 0, .20, -.131, .107, .20, .018, 0xffd3c8b8);
        for (int sign : new int[]{-1, 1}) {
            double x = sign * .252;
            InfernalBoneLayer.box(out, x, .359, 0, .020, .369, .147, cloth);
            InfernalBoneLayer.box(out, sign * .209, .021, .006, .059, .038, .147, cloth);
            Vec3 collar = new Vec3(sign * (dangai ? .190 : .124), -.006, -.145);
            Vec3 crossing = new Vec3(sign * .018, dangai ? .438 : .314, -.160);
            quad(out, new Vec3(x, -.004, -.147), collar, crossing, new Vec3(x, .566, -.149), cloth);
            quad(out, new Vec3(x, .566, -.149), crossing, new Vec3(0, .625, -.150),
                    new Vec3(x, .749, -.146), cloth);
            strip(out, collar, crossing, .025, trim);
            strip(out, new Vec3(sign * .197, .006, -.150), new Vec3(sign * .065, .390, -.159),
                    .014, 0xff39323b);
        }
        InfernalBoneLayer.box(out, 0, .621, -.003, .265, .035, .167, dangai ? 0xffb9ae9e : 0xffc2b9a8);
        InfernalBoneLayer.box(out, .022, .637, -.188, .062, .044, .031, trim);
        strip(out, new Vec3(-.029, .65, -.201), new Vec3(-.092, .819, -.187), .043, trim);
        strip(out, new Vec3(.041, .644, -.203), new Vec3(.089, .774, -.192), .041, trim);
    }

    private static void robeSkirt(SpellSurfaces.Writer out, float age, float motion, float stride, int cloth, int lining, int trim,
                                  boolean dangai, float assembly) {
        int panels = 16;
        double opening = dangai ? .54 : .44;
        double sweep = Math.TAU - opening * 2;
        for (int panel = 0; panel < panels; panel++) {
            double a = opening + panel * sweep / panels;
            double b = opening + (panel + 1) * sweep / panels;
            Vec3 topA = skirtPoint(a, 0, age, motion, stride, dangai);
            Vec3 topB = skirtPoint(b, 0, age, motion, stride, dangai);
            int face = panel % 3 == 1 ? (dangai ? 0xff20202a : 0xff28242d) : cloth;
            for (int row = 1; row <= 5; row++) {
                double t = row / 5d * Math.max(.10, assembly);
                Vec3 nextA = skirtPoint(a, t, age, motion, stride, dangai);
                Vec3 nextB = skirtPoint(b, t, age, motion, stride, dangai);
                if (row == 5) {
                    Vec3 bottom = nextA.lerp(nextB, .52);
                    double room = Math.max(0, bottom.y - Math.max(topA.y, topB.y));
                    double notch = Math.min(room * .60, (dangai ? .045 : .025) * (1 + panel % 3));
                    Vec3 torn = bottom.subtract(0, notch, 0);
                    linedPanel(out, topA, topB, nextB, torn, face, lining);
                    linedPanel(out, topA, torn, nextA, nextA, face, lining);
                    if (!dangai) strip(out, nextA, nextB, .018, trim);
                } else {
                    linedPanel(out, topA, topB, nextB, nextA, face, lining);
                }
                if (panel == 0 || panel == panels - 1) {
                    Vec3 start = panel == 0 ? topA : topB;
                    Vec3 end = panel == 0 ? nextA : nextB;
                    Vec3 offset = new Vec3(panel == 0 ? -.004 : .004, 0, -.008);
                    strip(out, start.add(offset), end.add(offset), .017, trim);
                }
                topA = nextA;
                topB = nextB;
            }
        }
    }

    private static void linedPanel(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int face, int lining) {
        quad(out, d, c, b, a, face);
        quad(out, a, b, c, d, lining);
    }

    private static Vec3 skirtPoint(double angle, double t, float age, float motion, float stride, boolean dangai) {
        double pleat = .012 * Math.cos(angle * 8);
        double flutter = Math.sin(age * .25 + angle * 3 - t * 5) * (.027 + motion * .05) * t;
        double facing = Math.cos(angle);
        return new Vec3(Math.sin(angle) * (.275 + t * ((dangai ? .155 : .105) + pleat + stride * .035) + flutter*.55),
                .645 + t * ((dangai ? .686 : .657) + .039 * Math.cos(angle * 3) - stride * .127),
                -facing * (.171 + t * ((dangai ? .135 : .085) + pleat + stride * .21)) + t * t * motion * .075);
    }

    private static void sleeve(SpellSurfaces.Writer out, double center, boolean slim, boolean torn, int cloth, int trim) {
        double width = slim ? .122 : .150;
        if (torn) {
            InfernalBoneLayer.box(out, center, -.055, 0, width + .012, .083, .142, cloth);
            for (int i = -1; i <= 1; i++) {
                Vec3 base = new Vec3(center + .068 * i, -.01, -.143);
                quad(out, base.add(-.032, 0, 0), base.add(.035, 0, 0),
                        base.add(.028, .095 + (i + 1) * .038, -.009), base.add(-.018, .165, -.009), cloth);
            }
        } else {
            InfernalBoneLayer.box(out, center, .180, 0, width, .322, .158, cloth);
            InfernalBoneLayer.box(out, center, .459, 0, width + .007, .029, .148, trim);
            InfernalBoneLayer.box(out, center, .424, 0, width + .010, .023, .151, cloth);
        }
    }

    private static void chain(SpellSurfaces.Writer out, double center, boolean slim, boolean right,
                              boolean wraps, float age) {
        chain(out, center, slim, right, wraps, age, 1);
    }

    private static void chain(SpellSurfaces.Writer out, double center, boolean slim, boolean right,
                              boolean wraps, float age, float assembly) {
        Vec3 anchor = new Vec3(center, .551, .162);
        int count = wraps ? 58 : 6;
        for (int link = 0; link < Math.round(count * assembly); link++) {
            Vec3 from = chainPoint(anchor, link / (double)count, slim, right, wraps, age);
            Vec3 to = chainPoint(anchor, (link + 1d) / count, slim, right, wraps, age);
            Vec3 axis = to.subtract(from).normalize();
            Vec3 middle = from.lerp(to, .5);
            Vec3 radial = wraps ? new Vec3(middle.x - center, 0, middle.z).normalize() : new Vec3(0, 0, 1);
            Vec3 width = axis.cross(radial).normalize();
            if (width.lengthSqr() < .05) width = new Vec3(1, 0, 0);
            if ((link & 1) != 0) width = axis.cross(width).normalize();
            double halfLength = from.distanceTo(to) * .56;
            Vec3[] loop = {
                    middle.add(axis.scale(-halfLength)), middle.add(axis.scale(-halfLength * .63)).add(width.scale(wraps ? .019 : .033)),
                    middle.add(axis.scale(halfLength * .63)).add(width.scale(wraps ? .019 : .033)), middle.add(axis.scale(halfLength)),
                    middle.add(axis.scale(halfLength * .63)).subtract(width.scale(wraps ? .019 : .033)),
                    middle.add(axis.scale(-halfLength * .63)).subtract(width.scale(wraps ? .019 : .033))
            };
            for (int edge = 0; edge < loop.length; edge++)
                linkBar(out, loop[edge], loop[(edge + 1) % loop.length], .0055, edge < 3 ? 0xff35343c : 0xff17171d);
        }
    }

    private static Vec3 chainPoint(Vec3 anchor, double t, boolean slim, boolean right, boolean wraps, float age) {
        if (!wraps) return anchor.add(t * (.044 * Math.sin(age * .28 + t * 4)), .28 * t - .09 * t * t,
                .18 * t + (.055 + .039 * Math.sin(age * .26)) * Math.sin(t * Math.PI));
        double turn = (right ? 1 : -1) * t * Math.TAU * 4.25;
        double sin = Math.sin(turn), cos = Math.cos(turn);
        return new Vec3(anchor.x + Math.copySign(Math.pow(Math.abs(sin), .55), sin) * (slim ? .134 : .166),
                anchor.y - .59 * t, Math.copySign(Math.pow(Math.abs(cos), .55), cos) * .165);
    }

    private static void linkBar(SpellSurfaces.Writer out, Vec3 a, Vec3 b, double radius, int color) {
        Vec3 axis = b.subtract(a).normalize();
        Vec3 side = axis.cross(new Vec3(0, 0, 1)).normalize().scale(radius);
        if (side.lengthSqr() < 1e-7) side = new Vec3(radius, 0, 0);
        Vec3 vertical = axis.cross(side).normalize().scale(radius);
        Vec3[] offsets = {side.add(vertical), side.subtract(vertical), vertical.add(side).scale(-1), vertical.subtract(side)};
        for (int face = 0; face < offsets.length; face++) {
            Vec3 u = offsets[face], v = offsets[(face + 1) % offsets.length];
            quad(out, a.add(u), a.add(v), b.add(v), b.add(u), color);
        }
    }

    /** Use an actual player hand skin texel, not the player's shirt or a fixed skin tone. */
    private static void skinBox(SpellSurfaces.Writer out,double x,double y,double z,
                                double w,double h,double d,boolean right) {
        float u=(right?45.5f:37.5f)/64f, v=(right?30.5f:62.5f)/64f;
        Vec3 a=new Vec3(x-w,y-h,z-d), b=new Vec3(x+w,y-h,z-d), c=new Vec3(x+w,y+h,z-d), e=new Vec3(x-w,y+h,z-d);
        Vec3 offset=new Vec3(0,0,d*2);
        Vec3 A=a.add(offset), B=b.add(offset), C=c.add(offset), E=e.add(offset);
        Vec3[][] faces={{a,e,c,b},{A,B,C,E},{a,b,B,A},{e,E,C,c},{a,A,E,e},{b,c,C,B}};
        for(Vec3[] face:faces) for(Vec3 point:face) out.vertex(point,0xffffffff,u,v);
    }

    private static void strip(SpellSurfaces.Writer out, Vec3 a, Vec3 b, double width, int color) {
        Vec3 edge = new Vec3(0, 0, 1).cross(b.subtract(a)).normalize().scale(width);
        quad(out, a.add(edge), b.add(edge), b.subtract(edge), a.subtract(edge), color);
        quad(out, a.subtract(edge), b.subtract(edge), b.add(edge), a.add(edge), color);
    }

    private static void quad(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int color) {
        out.vertex(a, color);
        out.vertex(b, color);
        out.vertex(c, color);
        out.vertex(d, color);
    }

    private static void part(PoseStack stack, SubmitNodeCollector collector, net.minecraft.client.model.geom.ModelPart part,
                             int light, java.util.function.Consumer<SpellSurfaces.Writer> draw) {
        part(stack, collector, part, CLOTH, light, draw);
    }

    private static void part(PoseStack stack, SubmitNodeCollector collector, net.minecraft.client.model.geom.ModelPart part,
                             net.minecraft.client.renderer.rendertype.RenderType material, int light,
                             java.util.function.Consumer<SpellSurfaces.Writer> draw) {
        stack.pushPose();
        part.translateAndRotate(stack);
        collector.submitCustomGeometry(stack, material, (pose, vertices) -> draw.accept(new SpellSurfaces.Writer(pose, vertices, 0, light)));
        stack.popPose();
    }
}

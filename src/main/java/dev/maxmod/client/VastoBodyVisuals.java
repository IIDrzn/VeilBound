package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Pixel-textured plates and cloth fitted to the live vanilla player joints. */
public final class VastoBodyVisuals {
    private static final float TORSO_START = .12f;
    private static final float COAT_START = .52f;
    private static final RandomSource CUBE = RandomSource.create(0);
    private static final RenderType SURFACE =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/vasto_body.png"));

    // Each material occupies an independent 16x16 atlas cell. Subregions keep
    // the torso, arms and clothing close to the player's native pixel density.
    private static final Tile CHEST = new Tile(0, 0, 8, 12);
    private static final Tile BACK = new Tile(1, 0, 8, 12);
    private static final Tile TORSO_SIDE = new Tile(2, 0, 4, 12);
    private static final Tile PALE_ARM = new Tile(3, 0, 4, 12);
    private static final Tile DARK_ARM = new Tile(0, 1, 4, 12);
    private static final Tile PALE_ARM_SIDE = new Tile(1, 1, 4, 12);
    private static final Tile BLACK_CLOTH = new Tile(2, 1, 4, 12);
    private static final Tile SHOULDER = new Tile(3, 1, 4, 4);
    private static final Tile FOOT = new Tile(0, 2, 4, 5);
    private static final Tile SASH = new Tile(1, 2, 8, 2);
    private static final Tile RUST = new Tile(2, 2, 4, 3);
    private static final Tile WRAP = RUST.slice(0, 1, 4, 1);
    private static final Tile COAT = new Tile(3, 2, 4, 10);
    private static final Tile RIM = new Tile(0, 3, 4, 4);
    private static final Tile VOID = new Tile(1, 3, 2, 2);
    private static final Tile FUR = new Tile(2, 2, 4, 3);
    private static final Tile BONE_EDGE = new Tile(2, 3, 4, 4);
    private static final Tile COAT_EDGE = new Tile(3, 3, 4, 10);

    private VastoBodyVisuals() {}

    static void draw(PoseStack stack, SubmitNodeCollector collector, PlayerModel model,
                     int light, float time, float reveal) {
        if (reveal >= TORSO_START) section(stack, collector, model.body, light, VastoBodyVisuals::torso);
        if (showArm(reveal, true)) section(stack, collector, model.rightArm, light, (mesh, fit) -> arm(mesh, fit, true));
        if (showArm(reveal, false)) section(stack, collector, model.leftArm, light, (mesh, fit) -> arm(mesh, fit, false));
        if (reveal >= COAT_START) {
            drawLeg(stack, collector, model.rightLeg, light, time, -1);
            drawLeg(stack, collector, model.leftLeg, light, time, 1);
        }
    }

    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, ModelPart part, int light) {
        var game = Minecraft.getInstance();
        var player = game.player;
        if (game.level == null || player == null || player.isInvisible() || player.isSpectator()) return;
        long tick = game.level.getGameTime();
        if (!MagicClient.vastoAppearance(player.getId(), tick)) return;
        float partialTick = game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean dark = part.x < 0;
        if (!showArm(MagicClient.vastoBodyReveal(player.getId(), tick, partialTick), dark)) return;
        section(stack, collector, part, light, (mesh, fit) -> arm(mesh, fit, dark));
    }

    private static boolean showArm(float reveal, boolean dark) {
        return reveal >= (dark ? .29f : .42f);
    }

    static void fitAvatarState(AvatarRenderState state, float reveal) {
        if (reveal >= TORSO_START) {
            state.showJacket = false;
            if (!state.chestEquipment.is(Items.ELYTRA)) state.chestEquipment = ItemStack.EMPTY;
        }
        if (showArm(reveal, true)) state.showRightSleeve = false;
        if (showArm(reveal, false)) state.showLeftSleeve = false;
        if (reveal >= COAT_START) {
            state.showRightPants = false;
            state.showLeftPants = false;
            state.legsEquipment = ItemStack.EMPTY;
            state.feetEquipment = ItemStack.EMPTY;
        }
    }

    private static void drawLeg(PoseStack stack, SubmitNodeCollector collector, ModelPart part, int light,
                                float time, int side) {
        section(stack, collector, part, light, VastoBodyVisuals::leg);
        if (part.isEmpty()) return;
        // Keep the coat anchored at the hip. A small rearward bend softens
        // stride reversal without swinging a skirt across the opposite leg.
        float flutter = .035f + .035f * (float) Math.sin(time * .18 + side * .9)
                + .07f * Math.min(1, Math.abs(part.xRot));
        stack.pushPose();
        part.translateAndRotate(stack);
        stack.mulPose(Axis.XP.rotation(flutter));
        collector.submitCustomGeometry(stack, SURFACE, (pose, out) -> hem(new Mesh(pose, out, light), side));
        stack.popPose();
    }

    @FunctionalInterface
    private interface PartDraw {
        void render(Mesh mesh, Box fit);
    }

    private static void section(PoseStack stack, SubmitNodeCollector collector, ModelPart part,
                                int light, PartDraw draw) {
        if (part.isEmpty()) return;
        ModelPart.Cube cube = part.getRandomCube(CUBE);
        Box fit = new Box(cube.minX, cube.minY, cube.minZ, cube.maxX, cube.maxY, cube.maxZ);
        stack.pushPose();
        part.translateAndRotate(stack);
        collector.submitCustomGeometry(stack, SURFACE, (pose, out) -> draw.render(new Mesh(pose, out, light), fit));
        stack.popPose();
    }

    private static void torso(Mesh mesh, Box fit) {
        Box shell = fit.inflate(.31f);
        mesh.box(shell, CHEST, BACK, TORSO_SIDE, BONE_EDGE);
        float z = shell.minZ;
        // Frame and well are offset from the vanilla torso. The black center
        // is physically behind the four rails while still covering the skin.
        mesh.box(new Box(-1.38f, 3.20f, z - .10f, 1.38f, 5.90f, z + .10f), VOID);
        // Shallow dark well, not a projecting black stone attachment.
        rail(mesh, z, -1.42f, 2.70f, 1.42f, 3.30f);
        rail(mesh, z, -1.42f, 5.75f, 1.42f, 6.25f);
        rail(mesh, z, -1.88f, 3.30f, -1.24f, 5.75f);
        rail(mesh, z, 1.24f, 3.30f, 1.88f, 5.75f);

        // Collar tabs remain below the neck pivot. The sash covers the hip
        // seam with a small stitched knot above the split coat.
        mesh.box(new Box(-3.52f, -.38f, z - .37f, -2.03f, 1.34f, z + .17f), RUST);
        mesh.box(new Box(2.03f, -.38f, z - .37f, 3.52f, 1.34f, z + .17f), RUST);
        // Two low angular red collar tufts, using the same material as the wrist accents.
        for (int side : new int[]{-1,1}) {
            for (int i=0;i<3;i++) {
                float x=side*(2.15f+i*.59f);
                mesh.box(new Box(x-.36f,-.36f-i*.35f,z-.48f,x+.36f,1.20f-i*.14f,z+.65f),FUR);
            }
        }
        mesh.box(new Box(-4.38f, 10.08f, -2.41f, 4.38f, 11.74f, 2.41f), SASH, SASH, RIM, RIM);
        mesh.box(new Box(-.88f, 10.25f, -2.80f, 1.07f, 11.57f, -2.28f), BONE_EDGE);
    }

    private static void rail(Mesh mesh, float front, float left, float top, float right, float bottom) {
        mesh.box(new Box(left, top, front - .25f, right, bottom, front + .08f), RIM);
    }

    private static void arm(Mesh mesh, Box fit, boolean dark) {
        Box shell = fit.inflate(.31f);
        Tile arm = dark ? DARK_ARM : PALE_ARM;
        Tile side = dark ? DARK_ARM : PALE_ARM_SIDE;
        // Slim fronts crop a single column. No 4-pixel texture is squeezed
        // onto a 3-pixel arm, and both styles use the same 4-pixel depth.
        if (fit.maxX - fit.minX < 3.5f) arm = arm.slice(0, 0, 3, 12);
        mesh.box(shell, arm, arm, side, dark ? RIM : BONE_EDGE);
        float outer = dark ? shell.minX - .27f : shell.minX;
        float far = dark ? shell.maxX : shell.maxX + .27f;
        Tile cap = dark ? SHOULDER : BONE_EDGE;
        mesh.box(new Box(outer, shell.minY - .20f, shell.minZ - .17f,
                far, shell.minY + 2.23f, shell.maxZ + .17f), cap);
        float wrist = fit.maxY - 3.25f;
        mesh.box(new Box(shell.minX - .08f, wrist, shell.minZ - .08f,
                shell.maxX + .08f, wrist + 1.05f, shell.maxZ + .08f), WRAP);
        for (int i=0;i<3;i++) {
            float x=shell.minX+(shell.maxX-shell.minX)*(i+.5f)/3;
            mesh.box(new Box(x-.24f,wrist-.46f-(i%2)*.22f,shell.minZ-.22f,
                    x+.24f,wrist+.65f,shell.minZ+.12f),FUR);
        }
        Tile glove = dark ? COAT_EDGE.slice(0, 7, 4, 3) : BONE_EDGE.slice(0, 0, 4, 3);
        mesh.box(new Box(shell.minX - .04f, wrist + 1.03f, shell.minZ - .04f,
                shell.maxX + .04f, shell.maxY + .16f, shell.maxZ + .04f), glove);
    }

    private static void leg(Mesh mesh, Box fit) {
        Box shell = new Box(fit.minX - .28f, fit.minY - .10f, fit.minZ - .30f,
                fit.maxX + .28f, fit.maxY + .16f, fit.maxZ + .30f);
        mesh.box(shell, BLACK_CLOTH);
        mesh.box(new Box(shell.minX - .09f, fit.maxY - 4.35f, shell.minZ - .19f,
                shell.maxX + .09f, shell.maxY + .12f, shell.maxZ + .08f), FOOT, FOOT, FOOT, BONE_EDGE);
        mesh.box(new Box(shell.minX - .11f, fit.maxY - 4.27f, shell.minZ - .22f,
                shell.maxX + .11f, fit.maxY - 3.35f, shell.maxZ + .11f), WRAP);
    }

    private static void hem(Mesh mesh, int side) {
        // One broad back panel and a narrower outer lapel per hip. Staggered
        // heights finish in cut pixel steps and keep the feet visible.
        coat(mesh, side, -.93f, 2.38f, -.48f, 5.50f, 2.22f, 2.78f, COAT.slice(0, 0, 4, 6));
        coat(mesh, side, -.35f, 2.38f, 5.50f, 7.65f, 2.22f, 2.78f, COAT.slice(1, 6, 3, 2));
        coat(mesh, side, .45f, 2.38f, 7.65f, 9.17f, 2.22f, 2.78f, COAT.slice(2, 8, 2, 2));
        coat(mesh, side, 1.66f, 2.65f, -.35f, 5.70f, -2.66f, 2.31f, COAT_EDGE.slice(0, 0, 4, 6));
        coat(mesh, side, 1.66f, 2.65f, 5.70f, 7.51f, -.66f, 2.31f, COAT_EDGE.slice(0, 6, 3, 2));
        coat(mesh, side, 1.66f, 2.65f, 7.51f, 8.57f, .44f, 2.31f, COAT_EDGE.slice(1, 8, 2, 2));
    }

    private static void coat(Mesh mesh, int side, float low, float high, float top, float bottom,
                             float front, float back, Tile tile) {
        float x0 = side < 0 ? -high : low;
        float x1 = side < 0 ? -low : high;
        mesh.box(new Box(x0, top, front, x1, bottom, back), tile, tile, tile, RIM);
    }

    private record Box(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        Box inflate(float amount) {
            return new Box(minX - amount, minY - amount, minZ - amount,
                    maxX + amount, maxY + amount, maxZ + amount);
        }
    }

    private record Tile(float u, float v, float width, float height) {
        Tile(int column, int row, int width, int height) {
            this(column * 16f, row * 16f, (float) width, (float) height);
        }

        Tile slice(int x, int y, int width, int height) {
            return new Tile(u + x, v + y, width, height);
        }
    }

    private record Mesh(PoseStack.Pose pose, VertexConsumer out, int light) {
        void box(Box b, Tile all) {
            box(b, all, all, all, all);
        }

        void box(Box b, Tile front, Tile rear, Tile side, Tile caps) {
            float x = b.minX, y = b.minY, z = b.minZ;
            float X = b.maxX, Y = b.maxY, Z = b.maxZ;
            quad(front, Direction.NORTH, x,y,z, x,Y,z, X,Y,z, X,y,z);
            quad(rear, Direction.SOUTH, X,y,Z, X,Y,Z, x,Y,Z, x,y,Z);
            quad(side, Direction.WEST, x,y,Z, x,Y,Z, x,Y,z, x,y,z);
            quad(side, Direction.EAST, X,y,z, X,Y,z, X,Y,Z, X,y,Z);
            quad(caps, Direction.DOWN, x,y,Z, x,y,z, X,y,z, X,y,Z);
            quad(caps, Direction.UP, x,Y,z, x,Y,Z, X,Y,Z, X,Y,z);
        }

        private void quad(Tile tile, Direction normal, float x0, float y0, float z0,
                          float x1, float y1, float z1, float x2, float y2, float z2,
                          float x3, float y3, float z3) {
            float u0 = (tile.u + .015f) / 64, u1 = (tile.u + tile.width - .015f) / 64;
            float v0 = (tile.v + .015f) / 64, v1 = (tile.v + tile.height - .015f) / 64;
            vertex(normal, x0, y0, z0, u0, v0);
            vertex(normal, x1, y1, z1, u0, v1);
            vertex(normal, x2, y2, z2, u1, v1);
            vertex(normal, x3, y3, z3, u1, v0);
        }

        private void vertex(Direction normal, float x, float y, float z, float u, float v) {
            out.addVertex(pose, x / 16, y / 16, z / 16).setColor(0xffffffff).setUv(u, v)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(pose, normal.getStepX(), normal.getStepY(), normal.getStepZ());
        }
    }
}

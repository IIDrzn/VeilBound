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

/** Reference-authored Hollow skin, angular tufts and torn cloth on the native player rig. */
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
        float flutter = .025f + .025f * (float) Math.sin(time * .18 + side * .9)
                + .05f * Math.min(1, Math.abs(part.xRot));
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

    private static void torso(Mesh mesh,Box fit) {
        Box shell=fit.inflate(.16f);
        mesh.box(shell,CHEST,BACK,TORSO_SIDE,BONE_EDGE);
        // Hollow opening is integrated in the chest artwork. Add a near-flush dark
        // octagonal interior; no separate protruding rim or armor plate.
        float z=shell.minZ-.025f;
        mesh.box(new Box(-1.14f,2.70f,z-.025f,1.14f,4.92f,z+.02f),VOID);
        mesh.box(new Box(-.75f,2.34f,z-.03f,.75f,5.28f,z+.02f),VOID);
        // Crimson collar spreads from neck to shoulder and has a tapered silhouette.
        for(int side:new int[]{-1,1}) {
            for(int i=0;i<4;i++) {
                float x=side*(1.28f+i*.72f);
                mesh.tuft(x,.80f-i*.18f,shell.minZ+.30f,side*(1.0f+i*.12f),-1.25f-i*.13f,-.35f,.67f,FUR);
                mesh.tuft(x,.75f-i*.12f,shell.maxZ-.28f,side*(.9f+i*.11f),-1.25f-i*.12f,.40f,.66f,FUR);
            }
        }
        // White waist tie and hanging ribbons, separate from the torso paint.
        mesh.box(new Box(-4.26f,10.35f,-2.24f,4.26f,11.80f,2.24f),SASH);
        mesh.box(new Box(-.78f,10.4f,-2.68f,.78f,11.8f,-2.18f),BONE_EDGE);
        mesh.box(new Box(-1.28f,11.28f,-2.58f,-.38f,14.2f,-2.18f),SASH);
        mesh.box(new Box(.35f,11.27f,-2.60f,1.15f,13.65f,-2.20f),SASH);
    }

    private static void arm(Mesh mesh,Box fit,boolean dark) {
        Box shell=fit.inflate(.16f);
        Tile material=dark?DARK_ARM:PALE_ARM;
        Tile side=dark?DARK_ARM:PALE_ARM_SIDE;
        if(fit.maxX-fit.minX<3.5f)material=material.slice(0,0,3,12);
        mesh.box(shell,material,material,side,BONE_EDGE);
        float wrist=fit.maxY-3.3f;
        mesh.box(new Box(shell.minX-.03f,wrist,shell.minZ-.03f,shell.maxX+.03f,wrist+1.0f,shell.maxZ+.03f),FUR);
        for(int i=0;i<4;i++) {
            float t=(i+.5f)/4f;
            float x=shell.minX+(shell.maxX-shell.minX)*t;
            mesh.tuft(x,wrist+.48f,shell.minZ-.05f,(t-.5f)*.7f,-1.25f-(i%2)*.30f,-.5f,.55f,FUR);
            mesh.tuft(x,wrist+.48f,shell.maxZ+.05f,(t-.5f)*.7f,-1.25f-(i%2)*.30f,.5f,.55f,FUR);
        }
        // Both hands are ivory, including the dark-sleeved weapon arm.
        mesh.box(new Box(shell.minX-.03f,wrist+1.0f,shell.minZ-.03f,shell.maxX+.03f,shell.maxY+.08f,shell.maxZ+.03f),FOOT);
    }

    private static void leg(Mesh mesh,Box fit) {
        Box shell=fit.inflate(.17f);
        // The trouser and exposed lower leg are a single painted surface.
        mesh.box(shell,BLACK_CLOTH,BLACK_CLOTH,BLACK_CLOTH,BONE_EDGE);
        mesh.box(new Box(shell.minX-.06f,fit.maxY-1.9f,shell.minZ-.35f,shell.maxX+.06f,shell.maxY+.10f,shell.maxZ+.03f),FOOT);
        float ankle=fit.maxY-2.85f;
        for(int i=0;i<3;i++) {
            float x=shell.minX+(shell.maxX-shell.minX)*(i+.5f)/3f;
            mesh.tuft(x,ankle+.5f,shell.minZ-.10f,0,-1.0f,-.30f,.65f,FUR);
            mesh.tuft(x,ankle+.5f,shell.maxZ+.10f,0,-1.0f,.30f,.65f,FUR);
        }
    }

    private static void hem(Mesh mesh,int side) {
        // Two wide joint-following ragged hakama panels per leg. The forward face
        // is open on the inner leg, with uneven stepped hems rather than trousers.
        for(int i=0;i<3;i++) {
            float low=-2.42f+i*1.63f,high=low+1.69f;
            float end=9.5f-(i%2)*1.85f;
            if(side>0&&i==0)end=6.7f;
            mesh.box(new Box(low,-.10f,-2.56f,high,end,-2.28f),COAT);
            mesh.box(new Box(low,-.10f,2.22f,high,end+.6f,2.63f),COAT_EDGE);
            // Offset shorter cloth tips keep the hem visibly torn.
            mesh.box(new Box(low+.18f,end-.1f,-2.57f,high-.42f,end+1.2f,-2.27f),COAT);
        }
        float a=side<0?-2.65f:2.2f,b=side<0?-2.2f:2.65f;
        mesh.box(new Box(a,-.2f,-2.42f,b,9.9f,2.46f),COAT_EDGE);
    }

    private record Box(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
        Box inflate(float amount) {
            return new Box(minX - amount, minY - amount, minZ - amount,
                    maxX + amount, maxY + amount, maxZ + amount);
        }
    }

    private record Tile(float u, float v, float width, float height) {
        Tile(int column, int row, int width, int height) {
            this(column * 32f, row * 32f, width * 2f, height * 2f);
        }

        Tile slice(int x, int y, int width, int height) {
            return new Tile(u + x*2f, v + y*2f, width*2f, height*2f);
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

        /** Angular tapered fur wedge, solid across the front/back and sides. */
        void tuft(float x,float y,float z,float dx,float dy,float dz,float w,Tile tile) {
            float X=x+dx,Y=y+dy,Z=z+dz;
            float t=.065f;
            quad(tile,Direction.NORTH,x-w,y,z-t,x+w,y,z-t,X+t,Y,Z-t,X-t,Y,Z-t);
            quad(tile,Direction.SOUTH,x+w,y,z+t,x-w,y,z+t,X-t,Y,Z+t,X+t,Y,Z+t);
            quad(tile,Direction.WEST,x-w,y,z+t,x-w,y,z-t,X-t,Y,Z-t,X-t,Y,Z+t);
            quad(tile,Direction.EAST,x+w,y,z-t,x+w,y,z+t,X+t,Y,Z+t,X+t,Y,Z-t);
            quad(tile,Direction.UP,x-w,y,z-t,x-w,y,z+t,x+w,y,z+t,x+w,y,z-t);
        }

        private void quad(Tile tile, Direction normal, float x0, float y0, float z0,
                          float x1, float y1, float z1, float x2, float y2, float z2,
                          float x3, float y3, float z3) {
            float u0 = (tile.u + .015f) / 128, u1 = (tile.u + tile.width - .015f) / 128;
            float v0 = (tile.v + .015f) / 128, v1 = (tile.v + tile.height - .015f) / 128;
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

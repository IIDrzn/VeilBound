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
import net.minecraft.world.phys.Vec3;

/** Reference-authored Hollow skin, angular tufts and torn cloth on the native player rig. */
public final class VastoBodyVisuals {
    private static final float TORSO_START = .12f;
    private static final float COAT_START = .52f;
    private static final RandomSource CUBE = RandomSource.create(0);
    private static final RenderType SURFACE =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/vasto_body.png"));

    // Each material occupies an independent 32x32 atlas cell. Subregions keep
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
                     int light, float time, float reveal, boolean incomplete,boolean supreme) {
        if (incomplete) {
            if (reveal >= TORSO_START) section(stack, collector, model.body, light, VastoBodyVisuals::partialTorso);
            if (showArm(reveal, true)) section(stack, collector, model.rightArm, light, (mesh, box) -> partialArm(mesh, box, true));
            if (showArm(reveal, false)) section(stack, collector, model.leftArm, light, (mesh, box) -> partialArm(mesh, box, false));
            if (reveal >= COAT_START) {
                section(stack, collector, model.leftLeg, light, (mesh, box) -> partialLeg(mesh, box, true));
                section(stack, collector, model.rightLeg, light, (mesh, box) -> partialLeg(mesh, box, false));
            }
            return;
        }
        if (reveal >= TORSO_START) section(stack, collector, model.body, light, (mesh,fit)->{torso(mesh,fit);if(supreme)supremeTorso(mesh,fit);});
        if (showArm(reveal, true)) section(stack, collector, model.rightArm, light, (mesh, fit) -> {arm(mesh, fit, true);if(supreme)supremeArm(mesh,fit);});
        if (showArm(reveal, false)) section(stack, collector, model.leftArm, light, (mesh, fit) -> {arm(mesh, fit, false);if(supreme)supremeArm(mesh,fit);});
        if (reveal >= COAT_START) {
            drawLeg(stack, collector, model.rightLeg, light, time, -1);
            drawLeg(stack, collector, model.leftLeg, light, time, 1);
            if(supreme){section(stack,collector,model.rightLeg,light,VastoBodyVisuals::supremeLeg);section(stack,collector,model.leftLeg,light,VastoBodyVisuals::supremeLeg);}
        }
    }

    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, ModelPart part, int light) {
        var game = Minecraft.getInstance();
        var player = game.player;
        if (game.level == null || player == null || player.isInvisible() || player.isSpectator()) return;
        long tick = game.level.getGameTime();
        float partialTick = game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float hierro = MagicClient.hierro(player.getId(), tick, partialTick);
        if (hierro > .01f) iron(stack,collector,part,hierro,(tick%24000)+partialTick);
        if (!MagicClient.vastoAppearance(player.getId(), tick)) return;
        boolean dark = part.x < 0;
        if (!showArm(MagicClient.vastoBodyReveal(player.getId(), tick, partialTick), dark)) return;
        boolean incomplete = MagicClient.incompleteVasto(player.getId());
        boolean supreme=MagicClient.trueVasto(player.getId(),tick);
        section(stack, collector, part, light, (mesh, fit) -> {
            if (incomplete) partialArm(mesh, fit, dark);
            else {arm(mesh, fit, dark);if(supreme)supremeArm(mesh,fit);}
        });
    }

    static void iron(PoseStack stack, SubmitNodeCollector collector, ModelPart arm, float weight, float time) {
        if (arm.isEmpty()) return;
        var cube = arm.getRandomCube(CUBE);
        double center = (cube.minX + cube.maxX) / 32;
        double width = (cube.maxX - cube.minX) / 32 + .020;
        double depth = (cube.maxZ - cube.minZ) / 32 + .022;
        double bottom = cube.maxY / 16;
        stack.pushPose();
        arm.translateAndRotate(stack);
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_INK, (pose, output) -> {
            var writer = new SpellSurfaces.Writer(pose, output, time * .021f);
            for (int facet = 0; facet < 8; facet++) {
                double a = facet * Math.TAU / 8, b = a + Math.TAU / 8;
                double high = bottom - .42 + .071 * Math.sin(a * 3 + time*.21);
                double low = bottom - .033 - .037 * Math.cos(a*2 - time*.24);
                Vec3 start = new Vec3(center + width*Math.cos(a),high,depth*Math.sin(a));
                Vec3 end = new Vec3(center + width*Math.cos(b),high+.039*Math.sin(b*4),depth*Math.sin(b));
                int dark = (int)(weight*139) << 24 | 0x2e182c;
                int edge = (int)(weight*190) << 24 | 0x9b5068;
                writer.vertex(start,edge,0,0);writer.vertex(end,edge,1,0);
                writer.vertex(end.with(net.minecraft.core.Direction.Axis.Y,low),dark,1,1);
                writer.vertex(start.with(net.minecraft.core.Direction.Axis.Y,low+.039),dark,0,1);
            }
        });
        stack.popPose();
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
        // Use the same leg frame for the shell and cloth. Rotating the hem as a
        // rigid flap made the rear panel intersect the leg and ankle during motion.
        section(stack, collector, part, light, (mesh, fit) -> hem(mesh, fit, side, time, part.xRot));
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
        mesh.chestShell(shell);
        // Crimson collar spreads from neck to shoulder and has a tapered silhouette.
        for(int side:new int[]{-1,1}) {
            for(int i=0;i<4;i++) {
                float x=side*(1.28f+i*.72f);
                mesh.tuft(x,.95f-i*.10f,shell.minZ-.26f,side*(.75f+i*.10f),-.85f-i*.10f,-.66f,.61f,FUR);
                mesh.tuft(x,.90f-i*.10f,shell.maxZ+.26f,side*(.72f+i*.10f),-.80f-i*.10f,.66f,.61f,FUR);
            }
        }
        // White waist tie and hanging ribbons, separate from the torso paint.
        mesh.box(new Box(-4.26f,10.35f,-2.24f,4.26f,11.80f,2.24f),SASH);
        mesh.box(new Box(-.78f,10.4f,-2.68f,.78f,11.8f,-2.18f),BONE_EDGE);
        mesh.box(new Box(-1.28f,11.28f,-2.58f,-.38f,14.2f,-2.18f),SASH);
        mesh.box(new Box(.35f,11.27f,-2.60f,1.15f,13.65f,-2.20f),SASH);
    }

    /** Separate controlled anatomy, following the native player joints. The central Hollow aperture stays uncovered. */
    private static void supremeTorso(Mesh mesh,Box fit){
        float front=fit.minZ-.23f,rear=fit.maxZ+.23f;
        for(int sign:new int[]{-1,1}){
            for(int row=0;row<3;row++){
                float y=2.3f+row*1.85f,x=sign*(2.65f+row*.17f);
                mesh.tuft(x,y,front,sign*.91f,1.27f,-.28f,.73f,BONE_EDGE);
                mesh.tuft(x,y+.23f,front-.12f,-sign*.68f,1.11f,-.08f,.48f,PALE_ARM_SIDE);
            }
            for(int row=0;row<3;row++)
                mesh.tuft(sign*(1.65f+row*.52f),1.2f+row*.95f,rear,sign*(1.14f+row*.22f),-1.72f+row*.13f,1.0f,.74f,BONE_EDGE);
            mesh.tuft(sign*3.22f,.62f,front,sign*1.35f,-1.48f,-.55f,.88f,BONE_EDGE);
        }
        for(int row=0;row<4;row++){
            float y=5.8f+row*1.21f;
            mesh.tuft(0,y,rear,0,1.18f,.78f,.70f-row*.08f,BONE_EDGE);
        }
    }

    private static void supremeArm(Mesh mesh,Box fit){
        float x=(fit.minX+fit.maxX)*.5f,w=(fit.maxX-fit.minX)*.5f,front=fit.minZ-.22f,rear=fit.maxZ+.23f;
        for(int row=0;row<3;row++){
            float y=fit.maxY-6.4f+row*1.22f;
            mesh.tuft(x,y,front,0,1.9f,-.49f,w*.84f,BONE_EDGE);
            mesh.tuft(x,y,rear,0,-1.38f,.58f,w*.78f,PALE_ARM_SIDE);
        }
        for(int sign:new int[]{-1,1}){
            float at=x+sign*(w-.22f);
            mesh.tuft(at,fit.minY+.9f,rear,sign*.67f,-1.34f,.78f,.53f,BONE_EDGE);
            mesh.tuft(at,fit.maxY-.32f,front,sign*.13f,1.32f,-.31f,.32f,BONE_EDGE);
        }
    }

    private static void supremeLeg(Mesh mesh,Box fit){
        float x=(fit.minX+fit.maxX)*.5f,w=(fit.maxX-fit.minX)*.5f,z=fit.minZ-.27f;
        for(int row=0;row<3;row++){
            float y=fit.maxY-4.7f+row*1.04f;
            mesh.tuft(x,y,z,0,1.45f,-.38f,w*.72f,BONE_EDGE);
        }
    }

    private static void partialTorso(Mesh mesh, Box fit) {
        float z = fit.minZ;
        mesh.tuft(-2.87f, 1.37f, z - .15f, -1.67f, -2.02f, .70f, 1.15f, BONE_EDGE);
        mesh.box(new Box(-4.00f, .66f, z - .35f, -1.70f, 3.10f, z + .07f), SHOULDER);
        mesh.box(new Box(-3.45f, 3.34f, z - .23f, -1.25f, 4.35f, z + .04f), CHEST.slice(2,3,3,1));
        mesh.tuft(-1.83f, 4.30f, z - .17f, 2.66f, 1.77f, .02f, .39f, DARK_ARM);
        mesh.tuft(.72f, 6.00f, z - .16f, 2.37f, .84f, .02f, .26f, DARK_ARM);
        mesh.tuft(-2.91f, 1.10f, fit.maxZ + .13f, -1.08f, -.91f, -.20f, .74f, FUR);
    }

    private static void partialArm(Mesh mesh, Box fit, boolean right) {
        float x = (fit.minX + fit.maxX) * .5f;
        float z = fit.minZ - .15f;
        float y = fit.maxY - (right ? 3.58f : 2.35f);
        float w = right ? 1.38f : .94f;
        mesh.box(new Box(x-w, y, z-.08f, x+w, y+1.27f, z+.23f), BONE_EDGE);
        mesh.tuft(x, y+.42f, z-.24f, right ? -.32f : .42f, -2.35f, .09f, w*.72f, PALE_ARM_SIDE);
        mesh.tuft(x-.57f, y+1.30f, z-.23f, .46f, 1.24f, .04f, .28f, DARK_ARM);
        if (right) mesh.tuft(x, fit.minY+1.08f, z-.10f, -1.30f, -1.08f, .30f, 1.14f, SHOULDER);
    }

    private static void partialLeg(Mesh mesh, Box fit, boolean large) {
        float x = (fit.minX + fit.maxX) * .5f;
        float y = fit.maxY - (large ? 5.1f : 2.7f);
        float z = fit.minZ - .12f;
        float width = large ? 1.4f : .71f;
        mesh.box(new Box(x-width, y, z-.08f, x+width, y+1.1f, z+.17f), BONE_EDGE);
        mesh.tuft(x, y+.2f, z, large ? -.38f : .68f, 2.35f, .0f, width*.81f, PALE_ARM_SIDE);
    }

    private static void arm(Mesh mesh,Box fit,boolean dark) {
        Box shell=fit.inflate(.16f);
        Tile material=dark?DARK_ARM:PALE_ARM;
        Tile side=dark?DARK_ARM:PALE_ARM_SIDE;
        if(fit.maxX-fit.minX<3.5f)material=material.slice(0,0,3,12);
        // The dark right sleeve must cover the shoulder cap as well as its sides.
        mesh.box(shell,material,material,side,dark?SHOULDER:BONE_EDGE);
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
        for (int digit = 0; digit < 3; digit++) {
            float x = shell.minX + (digit + .5f) * (shell.maxX - shell.minX) / 3;
            mesh.tuft(x, shell.maxY-.04f, shell.minZ+.43f, (digit-1)*.24f,
                    1.20f + (digit==1?.25f:0), -.42f, .36f, BONE_EDGE);
        }
    }

    private static void leg(Mesh mesh,Box fit) {
        Box shell=fit.inflate(.17f);
        // The trouser and exposed lower leg are a single painted surface.
        mesh.box(shell,BLACK_CLOTH,BLACK_CLOTH,BLACK_CLOTH,BONE_EDGE);
        mesh.box(new Box(shell.minX-.06f,fit.maxY-2.55f,shell.minZ-.08f,shell.maxX+.06f,shell.maxY+.10f,shell.maxZ+.08f),FOOT);
        float ankle=fit.maxY-2.45f;
        mesh.box(new Box(shell.minX-.09f,ankle-.25f,shell.minZ-.12f,shell.maxX+.09f,ankle+.38f,shell.maxZ+.12f),WRAP);
        for(int i=0;i<3;i++) {
            float x=shell.minX+(shell.maxX-shell.minX)*(i+.5f)/3f;
            mesh.tuft(x,ankle+.26f,shell.minZ-.16f,0,-.66f,-.30f,.58f,FUR);
            mesh.tuft(x,ankle+.26f,shell.maxZ+.16f,0,-.66f,.30f,.58f,FUR);
        }
    }

    private static void hem(Mesh mesh,Box fit,int side,float time,float stride) {
        Box shell=fit.inflate(.17f);
        // Match the actual cube bounds (also on slim models). Cloth stays above
        // the ankle accents, with a modest outward-only flutter and no intersecting boxes.
        float width=(shell.maxX-shell.minX)/3f;
        float top=fit.minY+.10f;
        float base=fit.maxY-3.65f;
        float front=shell.minZ-.19f, rear=shell.maxZ+.19f;
        for(int i=0;i<3;i++) {
            float low=shell.minX+i*width+.025f, high=low+width-.05f;
            float bottom=base-(i%2)*.92f;
            if((side>0&&i==0)||(side<0&&i==2))bottom-=1.05f;
            float flutter=.12f+.07f*(float)Math.sin(time*.18+i*.9+side)
                    +.11f*Math.min(1,Math.abs(stride));
            mesh.clothPanel(low,high,top,bottom,front,-flutter,COAT);
            mesh.clothPanel(low,high,top,bottom+.18f,rear,flutter,COAT_EDGE);
        }
        // Exterior side surface stays outside the fitted leg; the inner legs
        // remain separate so walking cannot make the two skirts fight for depth.
        float x=side<0?shell.minX-.20f:shell.maxX+.20f;
        mesh.sidePanel(x,top,base-.35f,shell.minZ-.08f,shell.maxZ+.08f,side,COAT_EDGE);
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
        void chestShell(Box box) {
            float x=box.minX, y=box.minY, z=box.minZ, X=box.maxX, Y=box.maxY, Z=box.maxZ;
            float cy=y+3.7f;
            float[][] outer={{x,y},{0,y},{X,y},{X,cy},{X,Y},{0,Y},{x,Y},{x,cy}};
            float[][] hole={{-.83f,cy-.87f},{0,cy-1.17f},{.83f,cy-.87f},{1.19f,cy},
                    {.83f,cy+.87f},{0,cy+1.18f},{-.83f,cy+.87f},{-1.19f,cy}};
            for (int i=0; i<8; i++) {
                int j=(i+1)%8;
                chestVertex(CHEST,Direction.NORTH,outer[j],z,box);
                chestVertex(CHEST,Direction.NORTH,outer[i],z,box);
                chestVertex(CHEST,Direction.NORTH,hole[i],z,box);
                chestVertex(CHEST,Direction.NORTH,hole[j],z,box);
                chestVertex(BACK,Direction.SOUTH,outer[i],Z,box);
                chestVertex(BACK,Direction.SOUTH,outer[j],Z,box);
                chestVertex(BACK,Direction.SOUTH,hole[j],Z,box);
                chestVertex(BACK,Direction.SOUTH,hole[i],Z,box);
                float[] a=hole[i],b=hole[j];
                Direction normal=Direction.getApproximateNearest(-(a[0]+b[0]),2*cy-a[1]-b[1],0);
                quad(VOID,normal,a[0],a[1],z,b[0],b[1],z,b[0],b[1],Z,a[0],a[1],Z);
            }
            quad(TORSO_SIDE,Direction.WEST,x,y,Z,x,Y,Z,x,Y,z,x,y,z);
            quad(TORSO_SIDE,Direction.EAST,X,y,z,X,Y,z,X,Y,Z,X,y,Z);
            quad(BONE_EDGE,Direction.DOWN,x,y,Z,x,y,z,X,y,z,X,y,Z);
            quad(BONE_EDGE,Direction.UP,x,Y,z,x,Y,Z,X,Y,Z,X,Y,z);
        }

        private void chestVertex(Tile tile, Direction normal, float[] point, float z, Box box) {
            float across = (point[0]-box.minX)/(box.maxX-box.minX), down = (point[1]-box.minY)/(box.maxY-box.minY);
            if (normal==Direction.SOUTH) across=1-across;
            vertex(normal,point[0],point[1],z,(tile.u+.5f+across*(tile.width-1))/128,
                    (tile.v+.5f+down*(tile.height-1))/128);
        }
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

        void clothPanel(float left,float right,float top,float bottom,float z,float flare,Tile tile) {
            float tip=(left+right)*.5f;
            float notch=bottom-.42f;
            Direction normal=flare<0?Direction.NORTH:Direction.SOUTH;
            if(flare<0) {
                quad(tile,normal,left,top,z,left,bottom,z+flare,tip,notch,z+flare,right,top,z);
                quad(tile,normal,right,top,z,tip,notch,z+flare,right,bottom-.18f,z+flare,right,top,z);
            } else {
                quad(tile,normal,right,top,z,right,bottom-.18f,z+flare,tip,notch,z+flare,left,top,z);
                quad(tile,normal,left,top,z,tip,notch,z+flare,left,bottom,z+flare,left,top,z);
            }
        }

        void sidePanel(float x,float top,float bottom,float front,float rear,int side,Tile tile) {
            if(side<0)quad(tile,Direction.WEST,x,top,rear,x,bottom,rear,x,bottom-.3f,front,x,top,front);
            else quad(tile,Direction.EAST,x,top,front,x,bottom-.3f,front,x,bottom,rear,x,top,rear);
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
            float u0 = (tile.u + .5f) / 128, u1 = (tile.u + tile.width - .5f) / 128;
            float v0 = (tile.v + .5f) / 128, v1 = (tile.v + tile.height - .5f) / 128;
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

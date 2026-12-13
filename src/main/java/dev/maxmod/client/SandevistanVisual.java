package dev.maxmod.client;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.Accessories;
import dev.maxmod.MaxMod;
import dev.maxmod.Sandevistan;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Cosmetic, bounded history of the six actual posed model cuboids. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class SandevistanVisual {
    private static final int LIFE=24, MAX_GHOSTS=26, SPEED_LIFE=5, SPEED_GHOSTS=2;
    private static boolean speedGhost(Player p){return Accessories.speedsterFlags(p)!=0&&!Accessories.sandevistanActive(p);}
    private static int life(Ghost g){return g.color()<0?LIFE:SPEED_LIFE;}
    private static final double SAMPLE_INTERVAL=.8, MIN_TRAVEL_SQUARED=.0121, MIN_POSE_CHANGE_SQUARED=.0064;
    private static final int[][] FACES={{0,1,2,3},{4,7,6,5},{0,4,5,1},{3,2,6,7},{0,3,7,4},{1,5,6,2}};
    private record Ghost(double tick,Vec3 feet,List<List<Vec3>> boxes,int color){}
    private record Frame(Vec3 camera,double tick,List<Ghost> ghosts){}
    private static final ContextKey<Frame> KEY=new ContextKey<>(MaxMod.id("sandevistan_ghosts"));
    private static final Map<UUID,ArrayDeque<Ghost>> HISTORY=new HashMap<>();
    private static ClientLevel level;
    private static Vec3 camera;
    private static final net.minecraft.util.RandomSource CUBES=net.minecraft.util.RandomSource.create(0);
    private SandevistanVisual(){}

    private static boolean active(Player p){return p.isAlive()&&!p.isInvisible()&&(Accessories.sandevistanActive(p)||Accessories.speedsterFlags(p)!=0);}
    public static boolean skipEntity(Entity e){
        var game=Minecraft.getInstance();
        if(game.level==null||e instanceof Player||e.isPassenger()||e.isVehicle()||e.isRemoved()||game.level.getGameTime()%Sandevistan.DIVISOR==0)return false;
        for(var p:game.level.players())if(p.isAlive()&&(Accessories.sandevistanActive(p)&&p.distanceToSqr(e)<=Sandevistan.RADIUS*Sandevistan.RADIUS||(Accessories.speedsterFlags(p)&1)!=0&&p.distanceToSqr(e)<=dev.maxmod.Speedster.FLASH_RADIUS*dev.maxmod.Speedster.FLASH_RADIUS))return true;
        return false;
    }
    private static void reset(ClientLevel current){if(level!=current){level=current;HISTORY.clear();camera=null;}}
    private static Vec3 transform(Matrix4f matrix,double x,double y,double z,Vec3 offset){
        var v=matrix.transformPosition(new Vector3f((float)x,(float)y,(float)z));
        return offset.add(v.x,v.y,v.z);
    }
    private static List<Vec3> box(Matrix4f m,double x,double y,double z,double X,double Y,double Z,Vec3 offset){
        return List.of(transform(m,x,y,z,offset),transform(m,X,y,z,offset),transform(m,X,Y,z,offset),transform(m,x,Y,z,offset),
                transform(m,x,y,Z,offset),transform(m,X,y,Z,offset),transform(m,X,Y,Z,offset),transform(m,x,Y,Z,offset));
    }
    private static double poseChange(Ghost previous,Vec3 feet,List<List<Vec3>> boxes){
        if(previous.boxes().size()!=boxes.size())return Double.POSITIVE_INFINITY;
        double change=0;
        for(int i=0;i<boxes.size();i++)for(int j=0;j<8;j++){
            Vec3 a=previous.boxes().get(i).get(j).subtract(previous.feet());
            Vec3 b=boxes.get(i).get(j).subtract(feet);
            change=Math.max(change,a.distanceToSqr(b));
        }
        return change;
    }
    private static void append(Player p,double tick,Vec3 feet,List<List<Vec3>> boxes){
        var q=HISTORY.computeIfAbsent(p.getUUID(),u->new ArrayDeque<>());
        boolean speed=speedGhost(p);
        Ghost prev=q.peekLast();
        if(prev!=null&&(prev.color()>=0)!=speed){q.clear();prev=null;}
        if(prev!=null){
            double elapsed=tick-prev.tick();
            if(elapsed<(speed?3:SAMPLE_INTERVAL))return;
            double travel=feet.distanceToSqr(prev.feet());
            if(travel>64){q.clear();} // Never bridge a teleport.
            else if(speed&&travel<.36)return;
            else if(travel<MIN_TRAVEL_SQUARED&&poseChange(prev,feet,boxes)<MIN_POSE_CHANGE_SQUARED)return;
            else if(!speed&&travel>.32*.32&&elapsed<4&&prev.boxes().size()==boxes.size()){
                int between=Math.min(5,Math.max(0,(int)Math.ceil(Math.sqrt(travel)/.28)-1));
                for(int n=1;n<=between;n++){
                    double t=n/(double)(between+1);
                    var intermediate=new ArrayList<List<Vec3>>();
                    for(int i=0;i<boxes.size();i++){
                        var points=new ArrayList<Vec3>();
                        for(int j=0;j<8;j++)points.add(prev.boxes().get(i).get(j).lerp(boxes.get(i).get(j),t));
                        intermediate.add(List.copyOf(points));
                    }
                    q.addLast(new Ghost(prev.tick()+elapsed*t,prev.feet().lerp(feet,t),List.copyOf(intermediate),prev.color()));
                }
            }
        }
        q.addLast(new Ghost(tick,feet,List.copyOf(boxes),speed?Accessories.speedsterColor(p):-1));
        while(q.size()>(speed?SPEED_GHOSTS:MAX_GHOSTS))q.removeFirst();
    }
    /** Capture the original avatar model after animation, not a trail of upright clones. */
    static void capture(PoseStack stack,PlayerModel model,AvatarRenderState state,Player player){
        var game=Minecraft.getInstance();
        if(game.level==null||game.level!=level||camera==null||!active(player)||dev.maxmod.client.veilfx.VeilFxStudioStage.active())return;
        double tick=game.level.getGameTime()+state.partialTick;
        Vec3 feet=player.getPosition(state.partialTick);
        if(transform(stack.last().pose(),0,0,0,camera).distanceToSqr(feet)>16)return;
        var q=HISTORY.get(player.getUUID());
        if(q!=null&&!q.isEmpty()&&tick-q.peekLast().tick()<SAMPLE_INTERVAL)return;
        var boxes=new ArrayList<List<Vec3>>();
        for(ModelPart part:List.of(model.head,model.body,model.rightArm,model.leftArm,model.rightLeg,model.leftLeg)){
            stack.pushPose();
            try{
                part.translateAndRotate(stack);
                var cube=part.getRandomCube(CUBES);
                boxes.add(box(stack.last().pose(),cube.minX/16d,cube.minY/16d,cube.minZ/16d,cube.maxX/16d,cube.maxY/16d,cube.maxZ/16d,camera));
            }finally{stack.popPose();}
        }
        append(player,tick,feet,boxes);
    }
    /** First person does not submit the avatar body layer; synthesize a moving six-part silhouette. */
    private static void firstPerson(Player p,long tick){
        Vec3 feet=p.position();
        double speed=Math.min(1,p.getDeltaMovement().horizontalDistance()*4);
        float swing=(float)(Math.sin(tick*.85)*speed*.9);
        Matrix4f base=new Matrix4f().rotateY((float)Math.toRadians(180-p.getYRot())).scale(p.getScale());
        // Lean into movement in the first-person approximation, instead of upright idle clones.
        base.translate(0,.75f,0).rotateX((float)(speed*.42)).translate(0,-.75f,0);
        var boxes=new ArrayList<List<Vec3>>();
        boxes.add(box(new Matrix4f(base).translate(0,1.5f,0).rotateX((float)Math.toRadians(p.getXRot())), -.25,0,-.25,.25,.5,.25,feet));
        boxes.add(box(base,-.25,.75,-.125,.25,1.5,.125,feet));
        for(int sign:new int[]{-1,1}){
            Matrix4f arm=new Matrix4f(base).translate(sign*.375f,1.4f,0).rotateX(sign*swing);
            boxes.add(box(arm,-.125,-.65,-.125,.125,.1,.125,feet));
            Matrix4f leg=new Matrix4f(base).translate(sign*.125f,.75f,0).rotateX(-sign*swing);
            boxes.add(box(leg,-.125,-.75,-.125,.125,0,.125,feet));
        }
        append(p,tick,feet,boxes);
    }
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event){
        var game=Minecraft.getInstance();reset(game.level);
        if(level==null)return;
        long tick=level.getGameTime();
        var activeIds=new HashSet<UUID>();
        for(var p:level.players())if(active(p))activeIds.add(p.getUUID());
        HISTORY.entrySet().removeIf(entry->{
            entry.getValue().removeIf(g->tick-g.tick()>=life(g));
            return !activeIds.contains(entry.getKey())||entry.getValue().isEmpty();
        });
        if(game.player!=null&&active(game.player)&&game.options.getCameraType().isFirstPerson())firstPerson(game.player,tick);
    }
    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event){
        var game=Minecraft.getInstance();reset(game.level);
        if(level==null||dev.maxmod.client.veilfx.VeilFxStudioStage.active())return;
        camera=event.getCamera().position();
        double tick=level.getGameTime()+event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var visible=new ArrayList<Ghost>();
        for(var q:HISTORY.values())for(Ghost g:q)if(tick-g.tick()>=.65&&tick-g.tick()<life(g)&&g.feet().distanceToSqr(camera)<96*96)visible.add(g);
        visible.sort(Comparator.comparingDouble((Ghost g)->g.feet().distanceToSqr(camera)).reversed());
        if(!visible.isEmpty())event.getRenderState().setRenderData(KEY,new Frame(camera,tick,List.copyOf(visible)));
    }
    @SubscribeEvent
    public static void render(SubmitCustomGeometryEvent event){
        Frame f=event.getLevelRenderState().getRenderData(KEY);
        if(f==null)return;
        SpellGeometry.submit(event.getSubmitNodeCollector(),event.getPoseStack(),SpellSurfaces.WHITE.layer,(pose,out)->{
            var writer=new SpellSurfaces.Writer(pose,out,0);
            writer.suppressPicking();
            for(Ghost g:f.ghosts()){
                double age=Math.clamp((f.tick()-g.tick())/life(g),0,1);
                // Dense, nearly solid newest poses; older copies shift toward cyan and dissolve.
                int alpha=(int)((g.color()<0?232:80)*Math.pow(1-age,g.color()<0?.65:1.4));
                int[] near={0x429dff,0x2066ce,0x57c7ff,0x1449a5,0x277ae4,0x328ded};
                int[] far={0x40e6df,0x178aaf,0x9af9f3,0x1a7597,0x35cddc,0x2ca5bd};
                for(var b:g.boxes())for(int i=0;i<FACES.length;i++){
                    int rgb=g.color()<0?blend(near[i],far[i],Math.min(1,age*1.5)):blend(g.color(),i%2==0?0xffffff:0x000000,i%2==0?.20+age*.28:.25);
                    for(int index:FACES[i])writer.vertex(b.get(index).subtract(f.camera()),alpha<<24|rgb);
                }
            }
        });
    }
    private static int blend(int a,int b,double t){
        int r=(int)Math.round((a>>16&255)*(1-t)+(b>>16&255)*t);
        int g=(int)Math.round((a>>8&255)*(1-t)+(b>>8&255)*t);
        int blue=(int)Math.round((a&255)*(1-t)+(b&255)*t);
        return r<<16|g<<8|blue;
    }
    public static void renderVision(GraphicsResourceAllocator resources){
        var game=Minecraft.getInstance();
        if(game.player==null||game.level==null||!game.player.isAlive()||game.options.screenEffectScale().get()<=0)return;
        boolean flash=(Accessories.speedsterFlags(game.player)&1)!=0;
        if(!flash&&!Accessories.sandevistanActive(game.player))return;
        var shader=game.getShaderManager().getPostChain(MaxMod.id(flash?"flash_time_vision":"sandevistan_vision"),LevelTargetBundle.MAIN_TARGETS);
        if(shader!=null)shader.process(game.gameRenderer.mainRenderTarget(),resources);
    }
}

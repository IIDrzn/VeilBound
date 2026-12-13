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
    private static final int LIFE=18, MAX_GHOSTS=8;
    private static final int[][] FACES={{0,1,2,3},{4,7,6,5},{0,4,5,1},{3,2,6,7},{0,3,7,4},{1,5,6,2}};
    private record Ghost(long tick,Vec3 feet,List<List<Vec3>> boxes){}
    private record Frame(Vec3 camera,long tick,List<Ghost> ghosts){}
    private static final ContextKey<Frame> KEY=new ContextKey<>(MaxMod.id("sandevistan_ghosts"));
    private static final Map<UUID,ArrayDeque<Ghost>> HISTORY=new HashMap<>();
    private static ClientLevel level;
    private static Vec3 camera;
    private static final net.minecraft.util.RandomSource CUBES=net.minecraft.util.RandomSource.create(0);
    private SandevistanVisual(){}

    private static boolean active(Player p){return p.isAlive()&&!p.isInvisible()&&Accessories.sandevistanActive(p);}
    public static boolean skipEntity(Entity e){
        var game=Minecraft.getInstance();
        if(game.level==null||e instanceof Player||e.isPassenger()||e.isVehicle()||e.isRemoved()||game.level.getGameTime()%Sandevistan.DIVISOR==0)return false;
        for(var p:game.level.players())if(p.isAlive()&&Accessories.sandevistanActive(p)&&p.distanceToSqr(e)<=Sandevistan.RADIUS*Sandevistan.RADIUS)return true;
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
    private static void append(Player p,long tick,Vec3 feet,List<List<Vec3>> boxes){
        var q=HISTORY.computeIfAbsent(p.getUUID(),u->new ArrayDeque<>());
        Ghost prev=q.peekLast();
        if(prev!=null&&(tick-prev.tick()<3||feet.distanceToSqr(prev.feet())>64&&tick-prev.tick()<5))return;
        if(prev!=null&&feet.distanceToSqr(prev.feet())<.0025&&tick-prev.tick()<6)return;
        q.addLast(new Ghost(tick,feet,List.copyOf(boxes)));
        while(q.size()>MAX_GHOSTS)q.removeFirst();
    }
    /** Capture the original avatar model after animation, not a trail of upright clones. */
    static void capture(PoseStack stack,PlayerModel model,AvatarRenderState state,Player player){
        var game=Minecraft.getInstance();
        if(game.level==null||game.level!=level||camera==null||!active(player)||dev.maxmod.client.veilfx.VeilFxStudioStage.active())return;
        long tick=game.level.getGameTime();
        Vec3 feet=player.getPosition(state.partialTick);
        if(transform(stack.last().pose(),0,0,0,camera).distanceToSqr(feet)>16)return;
        var q=HISTORY.get(player.getUUID());
        if(q!=null&&!q.isEmpty()&&tick-q.peekLast().tick()<3)return;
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
            entry.getValue().removeIf(g->tick-g.tick()>=LIFE);
            return !activeIds.contains(entry.getKey())||entry.getValue().isEmpty();
        });
        if(game.player!=null&&active(game.player)&&game.options.getCameraType().isFirstPerson())firstPerson(game.player,tick);
    }
    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event){
        var game=Minecraft.getInstance();reset(game.level);
        if(level==null||dev.maxmod.client.veilfx.VeilFxStudioStage.active())return;
        camera=event.getCamera().position();
        long tick=level.getGameTime();
        var visible=new ArrayList<Ghost>();
        for(var q:HISTORY.values())for(Ghost g:q)if(tick-g.tick()>=2&&tick-g.tick()<LIFE&&g.feet().distanceToSqr(camera)<96*96)visible.add(g);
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
                double fade=1-(f.tick()-g.tick())/(double)LIFE;
                int alpha=(int)(100*fade);
                for(var b:g.boxes())for(int i=0;i<FACES.length;i++){
                    int rgb=i%2==0?0x28aaff:0x1766d9;
                    for(int index:FACES[i])writer.vertex(b.get(index).subtract(f.camera()),alpha<<24|rgb);
                }
            }
        });
    }
    public static void renderVision(GraphicsResourceAllocator resources){
        var game=Minecraft.getInstance();
        if(game.player==null||game.level==null||!Accessories.sandevistanActive(game.player)||!game.player.isAlive()||game.options.screenEffectScale().get()<=0)return;
        var shader=game.getShaderManager().getPostChain(MaxMod.id("sandevistan_vision"),LevelTargetBundle.MAIN_TARGETS);
        if(shader!=null)shader.process(game.gameRenderer.mainRenderTarget(),resources);
    }
}

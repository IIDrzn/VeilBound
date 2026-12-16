package dev.maxmod.client;

import dev.maxmod.FlightMotion;
import dev.maxmod.Spell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import java.util.WeakHashMap;

/** Flight presentation is isolated from vanilla Elytra and explicit combat poses. */
public final class FlightPose {
    private FlightPose(){}
    private static final WeakHashMap<Player,Frame> FRAMES=new WeakHashMap<>();
    public record Frame(float pitch,float roll,float cruise,float takeoff,boolean locked,long tick){}
    public static Frame frame(Player p){
        var s=MagicClient.flightState(p.getId());
        if(s==null||p.isFallFlying()){FRAMES.remove(p);return null;}
        long now=p.level().getGameTime();
        Frame old=FRAMES.get(p);
        if(old!=null&&old.tick()==now)return old;
        float speed=(float)p.getDeltaMovement().length();
        int keys=MagicClient.flightKeys(p.getId());
        boolean locked=s.target()>=0;
        float cruise=locked?0:Math.clamp(speed/.95f,0,1);
        int side=FlightMotion.axis(keys,FlightMotion.RIGHT,FlightMotion.LEFT);
        float pitch=locked?-p.getXRot():(90-p.getXRot())*cruise;
        float roll=locked?side*12:side*((keys&FlightMotion.BOOST)!=0||speed>.95?55:18);
        float takeoff=Math.clamp(s.takeoff()/12f,0,1);
        if(takeoff>0&&!locked){pitch=0;roll=0;cruise=0;}
        if(old!=null){pitch=old.pitch()+(pitch-old.pitch())*.32f;roll=old.roll()+(roll-old.roll())*.23f;cruise=old.cruise()+(cruise-old.cruise())*.26f;}
        Frame f=new Frame(pitch,roll,cruise,takeoff,locked,now);FRAMES.put(p,f);return f;
    }
    public static float cameraRoll(Player p){var f=frame(p);return f==null||f.locked()?0:f.roll()*.7f;}
    public static void apply(PlayerModel m,AvatarRenderState state){
        var game=Minecraft.getInstance();
        if(game.level==null||!(game.level.getEntity(state.id) instanceof Player p)||state.isPassenger)return;
        Frame f=frame(p);if(f==null)return;
        var cast=MagicClient.pose(state.id);
        boolean action=(cast!=null&&cast.spell()!=Spell.KI_FLIGHT)||MagicClient.stylePose(state.id,state.partialTick)!=null
                ||MagicClient.guardBlend(state.id,state.partialTick)>0||MagicClient.reactionWeight(state.id,state.partialTick)>0
                ||MagicClient.directionalDodge(state.id,state.partialTick)!=null||MagicClient.clashPose(state.id)!=null;
        if(action)return;
        float c=f.cruise(),t=f.takeoff();
        float sway=(float)Math.sin((p.level().getGameTime()+state.partialTick)*.12)*.035f;
        m.body.xRot=0;m.body.yRot=0;m.body.zRot=0;
        m.head.xRot=f.locked()?0:(float)Math.toRadians(p.getXRot())*(1-c);
        m.head.yRot=0;m.head.zRot=0;
        m.rightLeg.xRot=-.10f*(1-c)-.32f*t+sway;
        m.leftLeg.xRot=.13f*(1-c)-.32f*t-sway;
        m.rightLeg.yRot=m.leftLeg.yRot=0;m.rightLeg.zRot=.035f*(1-c);m.leftLeg.zRot=-m.rightLeg.zRot;
        m.rightArm.xRot=f.locked()?-.72f:.08f+.48f*c;
        m.leftArm.xRot=f.locked()?-.52f:.08f+.48f*c;
        m.rightArm.yRot=m.leftArm.yRot=0;
        m.rightArm.zRot=.17f*(1-c)+.05f;m.leftArm.zRot=-m.rightArm.zRot;
        m.rightSleeve.resetPose();m.leftSleeve.resetPose();m.jacket.resetPose();
    }
}

package dev.maxmod.client;

import dev.maxmod.FightingStyle;
import dev.maxmod.MaxMod;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

/** Optional client backend. The server's existing style packets remain authoritative. */
public final class PalCombatBridge {
    private record Playback(AbstractClientPlayer player,FightingStyle style,long end){}
    private static final Map<Integer,Playback> PLAYING=new HashMap<>();
    private static boolean failed;
    private PalCombatBridge(){}
    private static boolean available(){
        return !failed&&BendAttachments.nativeBendAvailable()&&ModList.get().isLoaded("player_animation_library")
                &&ModList.get().isLoaded("playeranimationlibrarymorerotation")
                &&!ModList.get().isLoaded("bettercombat");
    }
    public static boolean owns(Player player){
        var active=PLAYING.get(player.getId());
        return active!=null&&active.player()==player;
    }
    public static float nativeHeldBend(Player player,HumanoidArm arm,Object state){
        if(!owns(player))return 0;
        try{return Backend.nativeBend(arm,state);}catch(LinkageError|RuntimeException error){return 0;}
    }
    static void play(Minecraft game,int id,FightingStyle style,int step,int ticks,boolean linked){
        if(!available()||game.level==null||!(game.level.getEntity(id) instanceof AbstractClientPlayer player))return;
        try{
            boolean mirror=player.getMainArm()==HumanoidArm.LEFT;
            if(!CombatAnimationLibrary.eligible(player,style))return;
            float speed=CombatAnimationLibrary.clip(style,step).ticks()/(float)ticks;
            boolean success=Backend.play(player,style.id+"_"+(step+1),linked?1.0f:2.0f,mirror,speed);
            if(success)PLAYING.put(id,new Playback(player,style,game.level.getGameTime()+ticks+1));
            else stop(game,id);
        }catch(LinkageError|RuntimeException error){disable();}
    }
    static void stop(Minecraft game,int id){
        var active=PLAYING.remove(id);
        if(active!=null)try{Backend.stop(active.player());}
        catch(LinkageError|RuntimeException error){disable();}
    }
    static void tick(Minecraft game){
        if(PLAYING.isEmpty())return;
        if(game.level==null){clear();return;}
        for(var entry:java.util.List.copyOf(PLAYING.entrySet())){
            var player=entry.getValue().player();int id=entry.getKey();
            if(game.level.getEntity(id)!=player||!player.isAlive()||player.isPassenger()
                    ||player.isFallFlying()||player.isSwimming()||player.isUsingItem()
                    ||!CombatAnimationLibrary.eligible(player,entry.getValue().style())
                    ||MagicClient.clashPose(id)!=null||MagicClient.pose(id)!=null
                    ||MagicClient.dodge(id,0)!=0||MagicClient.guardBlend(id,0)>.01f
                    ||game.level.getGameTime()>=entry.getValue().end())stop(game,id);
        }
    }
    static void clear(){
        var old=java.util.List.copyOf(PLAYING.values());PLAYING.clear();
        for(var active:old)try{Backend.stop(active.player());}
        catch(LinkageError|RuntimeException error){failed=true;}
    }
    private static void disable(){failed=true;clear();}
    // Loaded only after mod availability is checked; avoids resolving external
    // classes on clients without the optional libraries or on a dedicated server.
    private static final class Backend {
        private static final java.util.Map<AbstractClientPlayer,com.zigythebird.playeranimcore.animation.layered.modifier.SpeedModifier> SPEED=new java.util.WeakHashMap<>();
        static float nativeBend(HumanoidArm arm,Object state){
            var pose=com.kltyton.playeranimationlibrarymorerotation.api.pose.PlayerPoseAccess.getRenderStateSnapshot(state).orElse(null);
            if(pose==null)return 0;
            var bone=pose.bonePose(arm==HumanoidArm.RIGHT?"right_arm":"left_arm");
            return bone==null?0:bone.nativeBendX();
        }
        private static void removeSpeed(AbstractClientPlayer player){
            var mod=SPEED.remove(player);
            var controller=com.kltyton.playeranimationlibrarymorerotation.client.PalMoreClientAnimations.getController(player);
            if(mod!=null&&controller!=null)controller.removeModifierIf(value->value==mod);
        }
        static boolean play(AbstractClientPlayer player,String clip,float fade,boolean mirror,float speed){
            removeSpeed(player);
            var options=com.kltyton.playeranimationlibrarymorerotation.PalMorePlayOptions.builder()
                    .fadeInTicks(fade).fadeOutTicks(2f).mirrored(mirror).quaternionBlend(true).build();
            boolean ok=com.kltyton.playeranimationlibrarymorerotation.client.PalMoreClientAnimations.playLocal(
                    player,MaxMod.id(clip),options);
            if(ok){
                var controller=com.kltyton.playeranimationlibrarymorerotation.client.PalMoreClientAnimations.getController(player);
                if(controller!=null){
                    var modifier=new com.zigythebird.playeranimcore.animation.layered.modifier.SpeedModifier(Math.clamp(speed,.25f,4f));
                    controller.addModifierBefore(modifier);SPEED.put(player,modifier);
                }
            }
            return ok;
        }
        static void stop(AbstractClientPlayer player){
            removeSpeed(player);
            com.kltyton.playeranimationlibrarymorerotation.client.PalMoreClientAnimations.stopLocal(player,2f);
        }
    }
}

package dev.maxmod.client;

import dev.maxmod.MaxMod;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** Visual stance clips sampled from native M1 or the server's existing sustained swing.
 * The item, its actual attack timing and all gameplay values remain unchanged. */
final class AmonSwordPose {
    private record Chain(ClientLevel level,long tick,float phase,boolean royal,int side){}
    private static final Map<Integer,Chain> CHAINS=new HashMap<>();
    private AmonSwordPose(){}
    private static float ease(float t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    static void apply(PlayerModel model,AvatarRenderState state,Player p){
        var level=Minecraft.getInstance().level;if(level==null)return;
        var item=BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem());
        boolean royal=item.equals(MaxMod.id("amon_royal"));
        if(!royal&&!item.equals(MaxMod.id("amon_melting"))){CHAINS.remove(state.id);return;}
        // Offhand gestures, explicit casts and guard/reaction poses are not replaced.
        if(p.isUsingItem())return;
        long tick=level.getGameTime();
        CHAINS.values().removeIf(c->c.level()!=level||tick-c.tick()>40);
        float progress=AmonFormLayer.specialMelee(state.id)?Math.max(0,AmonFormLayer.swingProgress(state.id,state.partialTick)):state.attackTime;
        progress=Math.clamp(progress,0,1);
        var old=CHAINS.get(state.id);
        int direction=old==null||old.royal()!=royal?1:old.side();
        if(royal&&old!=null&&old.royal()&&progress>0&&(old.phase()<=0||progress<old.phase()-.25f))direction=-direction;
        CHAINS.put(state.id,new Chain(level,tick,progress,royal,direction));
        if(progress<=0||progress>=1)return;
        boolean right=state.mainArm==HumanoidArm.RIGHT;
        var main=right?model.rightArm:model.leftArm;
        var off=right?model.leftArm:model.rightArm;
        float handed=right?1:-1;
        float windup=royal?.20f:.38f,contact=royal?.53f:.62f;
        float gather=ease(progress/windup),sweep=ease((progress-windup)/(contact-windup));
        float weight=gather*(1-ease((progress-contact)/(1-contact)));
        float turn=(royal?direction:1)*handed;
        float across=Mth.lerp(sweep,royal?.83f:1.08f,royal?-.83f:-1.25f)*turn;
        float pitch=Mth.lerp(sweep,royal?-.78f:-1.43f,royal?-.95f:-.62f);
        main.xRot=Mth.lerp(weight,main.xRot,pitch);
        main.yRot=Mth.lerp(weight,main.yRot,across);
        main.zRot=Mth.lerp(weight,main.zRot,handed*(royal?.18f:.34f));
        model.body.yRot=Mth.lerp(weight,model.body.yRot,Mth.lerp(sweep,.28f,-.32f)*turn);
        model.body.xRot=Mth.lerp(weight,model.body.xRot,royal?.035f:.11f);
        if(p.getOffhandItem().isEmpty()){
            off.xRot=Mth.lerp(weight,off.xRot,royal?-.12f:-.44f);
            off.yRot=Mth.lerp(weight,off.yRot,-handed*.25f);
            off.zRot=Mth.lerp(weight,off.zRot,-handed*.16f);
        }
        model.rightSleeve.resetPose();model.leftSleeve.resetPose();model.jacket.resetPose();
    }
}

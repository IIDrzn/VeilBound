package dev.maxmod.client;

import dev.maxmod.FightingStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** Legacy internal compatibility surface. External animation playback has
 * been removed; native Veilbound poses are always the owner. */
@Deprecated
public final class PalCombatBridge {
    private PalCombatBridge(){}
    public static boolean owns(Player player){return false;}
    public static float nativeHeldBend(Player player,HumanoidArm arm,Object state){return 0;}
    static void play(Minecraft game,int id,FightingStyle style,int step,int ticks,boolean linked){}
    static void stop(Minecraft game,int id){}
    static void tick(Minecraft game){}
    static void clear(){}
}

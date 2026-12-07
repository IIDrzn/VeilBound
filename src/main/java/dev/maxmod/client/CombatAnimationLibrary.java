package dev.maxmod.client;

import dev.maxmod.CombatClips;
import dev.maxmod.FightingStyle;
import dev.maxmod.MaxMod;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;

/** Client-only override; server recovery and contact markers always remain authoritative. */
public final class CombatAnimationLibrary {
    private static Map<String,CombatClips.Clip> loaded=Map.of();
    private static Object manager;
    private static String status="Built-in clips";
    private CombatAnimationLibrary(){}
    public static void reload(){
        var resources=Minecraft.getInstance().getResourceManager();manager=resources;
        try(var input=resources.getResource(MaxMod.id("player_animations/veilbound_combat.json")).orElseThrow().open()){
            loaded=CombatClips.read(new InputStreamReader(input,StandardCharsets.UTF_8));
            status="Loaded "+loaded.size()+" clips";
        }catch(Exception ex){loaded=Map.of();status="Invalid resource: built-in fallback";}
    }
    public static CombatClips.Clip clip(FightingStyle style,int step){
        if(manager!=Minecraft.getInstance().getResourceManager())reload();
        var found=loaded.get(CombatClips.id(style,step));
        return found!=null?found:CombatClips.get(style,step);
    }
    static String status(){return status;}
    public static boolean eligible(Player p,FightingStyle style){
        if(dev.maxmod.CombatMode.STYLES_VAULTED)return false;
        return p.getOffhandItem().isEmpty()&&(style.sword()?p.getMainHandItem().is(ItemTags.SWORDS):p.getMainHandItem().isEmpty());
    }
    static boolean heldBendEnabled(ModelPart limb){return BendAttachments.nativeBendAvailable();}
}

package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;

final class GravityShrine {
    private static final ModConfigSpec.Builder B=new ModConfigSpec.Builder();
    private static final ModConfigSpec.DoubleValue GRAVITY=B.defineInRange("extremeGravity",10.0,1.0,15.0);
    private static final ModConfigSpec.DoubleValue SPEED=B.defineInRange("movementMultiplier",.30,.05,1.0);
    private static final ModConfigSpec.DoubleValue JUMP=B.defineInRange("jumpMultiplier",.20,.05,1.0);
    private static final ModConfigSpec.IntValue INTERVAL=B.defineInRange("waveIntervalTicks",100,20,600);
    private static final ModConfigSpec.IntValue RETRY=B.defineInRange("retryTicks",1200,20,7200);
    private static final ModConfigSpec.IntValue[] COUNTS=new ModConfigSpec.IntValue[5];
    static final ModConfigSpec SPEC;
    static{for(int i=0;i<5;i++)COUNTS[i]=B.defineInRange("wave"+(i+1)+"Enemies",4+i*2,1,16);SPEC=B.build();}
    private static final net.minecraft.resources.Identifier ID=MaxMod.id("shrine_extreme_gravity");
    private record Region(ServerLevel level,BlockPos altar,long lastSeen){}
    private static final Map<ServerPlayer,Region> REGIONS=new WeakHashMap<>();
    private GravityShrine(){}
    static int count(int wave){return COUNTS[Math.clamp(wave,1,5)-1].get();}
    static int interval(){return INTERVAL.get();}
    static int retry(){return RETRY.get();}
    static boolean discovered(ServerPlayer player){
        var advancement=player.level().getServer().getAdvancements().get(MaxMod.id("finding_gravity"));
        return advancement!=null&&player.getAdvancements().getOrStartProgress(advancement).isDone();
    }
    static Component requirement(ServerPlayer player){
        if(player.isCreative()||Spellbook.knows(player,Spell.GRAVITY_SOVEREIGN))return null;
        if(!discovered(player))return Component.literal("Complete Finding Gravity in the End.");
        if(!Spellbook.knows(player,Spell.SPIRITUAL_PRESSURE)||Spell.SPIRITUAL_PRESSURE.disciplineMasteryRank(Spellbook.masteryCredits(player,Spell.SPIRITUAL_PRESSURE))<4
                ||!Spellbook.knows(player,Spell.ULTIMATE_PLANETARY_BALL)||Spell.ULTIMATE_PLANETARY_BALL.disciplineMasteryRank(Spellbook.masteryCredits(player,Spell.ULTIMATE_PLANETARY_BALL))<4)
            return Component.literal("Requires Heavy Grav Zone M4 and Ultimate Planetary Ball M4.");
        return null;
    }
    static void seen(ServerPlayer player,BlockPos altar){
        if(!player.isAlive()||player.isCreative()||player.isSpectator())return;
        REGIONS.put(player,new Region(player.level(),altar.immutable(),player.level().getGameTime()));
    }
    static boolean restricted(ServerPlayer player){
        Region region=REGIONS.get(player);
        return region!=null&&region.level==player.level()&&player.isAlive()&&!player.isCreative()&&!player.isSpectator()
                &&player.level().getGameTime()-region.lastSeen<=3&&player.level().hasChunkAt(region.altar)
                &&player.level().getBlockEntity(region.altar) instanceof TrialAltar
                &&player.position().subtract(Vec3.atCenterOf(region.altar)).horizontalDistanceSqr()<=144
                &&Math.abs(player.getY()-region.altar.getY())<7;
    }
    static void tick(ServerPlayer player){
        boolean active=restricted(player);
        modifier(player,Attributes.GRAVITY,active,GRAVITY.get()-1);
        modifier(player,Attributes.MOVEMENT_SPEED,active,SPEED.get()-1);
        modifier(player,Attributes.JUMP_STRENGTH,active,JUMP.get()-1);
        if(!active){REGIONS.remove(player);return;}
        if(player.getAbilities().flying){player.getAbilities().flying=false;player.onUpdateAbilities();}
        if(player.isFallFlying())player.stopFallFlying();
    }
    private static void modifier(ServerPlayer player,net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attr,boolean active,double amount){
        var value=player.getAttribute(attr);if(value==null)return;
        if(!active){value.removeModifier(ID);return;}
        var existing=value.getModifier(ID);
        if(existing==null||existing.amount()!=amount)value.addOrUpdateTransientModifier(new AttributeModifier(ID,amount,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    static void clear(ServerPlayer player){REGIONS.remove(player);modifier(player,Attributes.GRAVITY,false,0);modifier(player,Attributes.MOVEMENT_SPEED,false,0);modifier(player,Attributes.JUMP_STRENGTH,false,0);}
}

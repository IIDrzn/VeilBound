package dev.maxmod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** Personal, server-authoritative repeatable contracts. Progress is independent per planet. */
final class CelestialContracts {
    record Region(String id,String material,String rare,String culture,String greeting){}
    static final Region[] REGIONS={
        new Region("pyron","solarite","infernal_titanium","Forge Clans","Our forges endure the heat. Help us secure the volcanic roads."),
        new Region("cryonis","cryosteel","astral_quartz","Glacier Enclave","The ice preserves our history. Keep the routes between shelters safe."),
        new Region("verdantis","living_alloy","astral_quartz","Canopy Collective","Our groves are living homes. Help restore the balance of the forest."),
        new Region("mechanos","meteoric_iron","neutron_alloy","Relay Union","Our relay network needs reliable supply lines and clear routes."),
        new Region("aetherion","starsteel","divine_fragment","Astral Order","Our sanctuaries welcome travelers who respect the celestial balance.")
    };
    private static final long COOLDOWN=24000;
    // Reputation follows completed contracts; never gates a discipline or planet.
    static int reputation(ServerPlayer p,Region r){return Math.max(0,all(p).getCompoundOrEmpty(r.id()).getIntOr("completed",0));}
    static String standing(ServerPlayer p,Region r){int n=reputation(p,r);return n>=9?"Honored":n>=3?"Trusted":n>=1?"Recognized":"Visitor";}
    static int purchaseCost(ServerPlayer p,Region r){return reputation(p,r)>=9?4:reputation(p,r)>=3?5:6;}
    static int stock(ServerPlayer p,Region r){
        var trade=all(p).getCompoundOrEmpty(r.id()).getCompoundOrEmpty("trade");
        return trade.getLongOr("day",-1)==clock(p)/COOLDOWN?Math.clamp(trade.getIntOr("remaining",0),0,8):8;
    }
    static boolean spendStock(ServerPlayer p,Region r){
        int remaining=stock(p,r);if(remaining<=0)return false;
        var data=all(p);var s=data.getCompoundOrEmpty(r.id());var trade=new CompoundTag();
        trade.putLong("day",clock(p)/COOLDOWN);trade.putInt("remaining",remaining-1);s.put("trade",trade);save(p,data,r,s);return true;
    }
    private CelestialContracts(){}
    static Region local(ServerPlayer p){
        var id=p.level().dimension().identifier();
        for(var r:REGIONS)if(id.equals(MaxMod.id(r.id())))return r;
        return null;
    }
    private static CompoundTag all(ServerPlayer p){return ExtrasData.get(p).getCompoundOrEmpty("celestial_contracts");}
    private static void save(ServerPlayer p,CompoundTag all,Region r,CompoundTag state){all.put(r.id(),state);ExtrasData.get(p).put("celestial_contracts",all);}
    private static long clock(ServerPlayer p){return p.level().getServer().overworld().getGameTime();}
    private static int stage(CompoundTag s){return Math.floorMod(s.getIntOr("completed",0),3);}
    private static int goal(int stage){return stage==0?6:stage==1?3:1;}
    private static String objective(int stage){return switch(stage){case 0->"Defeat local scouts or bruisers";case 1->"Defeat local channelers or guardians";default->"Defeat the planetary boss";};}
    private static void msg(ServerPlayer p,String text){p.sendSystemMessage(Component.literal(text),false);}
    static void report(ServerPlayer p,Region r){
        var state=all(p).getCompoundOrEmpty(r.id());int st=stage(state);
        String status=state.getBooleanOr("active",false)?objective(st)+" "+state.getIntOr("progress",0)+"/"+goal(st):"Available: "+objective(st);
        long wait=state.getLongOr("next",0)-clock(p);
        if(wait>0)status="Restocking contracts ("+Math.ceil(wait/1200.0)+" min)";
        msg(p,r.culture()+" | "+standing(p,r)+" | "+status+" | completed "+state.getIntOr("completed",0));
    }
    static void interact(ServerPlayer p,Region r){
        if(p.isSpectator()||p.isCreative()||!StarterQuest.allowed(p)){msg(p,"Contracts require an awakened survival player.");return;}
        if(local(p)!=r)return;
        var data=all(p);var s=data.getCompoundOrEmpty(r.id());int st=stage(s);
        if(!s.getBooleanOr("active",false)){
            if(s.getLongOr("next",0)>clock(p)){report(p,r);return;}
            s.putBoolean("active",true);s.putInt("progress",0);save(p,data,r,s);
            msg(p,"Accepted "+r.culture()+" contract: "+objective(st)+" (0/"+goal(st)+").");return;
        }
        if(s.getIntOr("progress",0)<goal(st)){report(p,r);return;}
        var reward=material(st==2?r.rare():r.material(),st==0?4:st==1?6:8);
        if(reward.isEmpty()){msg(p,"Contract reward unavailable; progress retained.");return;}
        s.putBoolean("active",false);s.putInt("progress",0);s.putInt("completed",s.getIntOr("completed",0)+1);s.putLong("next",clock(p)+COOLDOWN);save(p,data,r,s);
        if(!p.addItem(reward))p.drop(reward,false);
        p.giveExperiencePoints(st==2?100:st==1?35:20);msg(p,"Contract completed for "+r.culture()+". Reward delivered; next contract after one Minecraft day.");
    }
    static ItemStack material(String id,int count){
        var item=BuiltInRegistries.ITEM.getValue(MaxMod.id(id));return new ItemStack(item,count);
    }
    static void death(LivingDeathEvent event){
        if(event.isCanceled()||!(event.getEntity() instanceof PlanetCreature mob)||!(event.getSource().getEntity() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator())return;
        Region r=local(p);if(r==null||mob.level()!=p.level()||!mob.kind().planet.equals(r.id()))return;
        var data=all(p);var s=data.getCompoundOrEmpty(r.id());if(!s.getBooleanOr("active",false))return;
        int st=stage(s),progress=s.getIntOr("progress",0);if(progress>=goal(st))return;
        var role=mob.kind().role;
        boolean match=st==0?(role==PlanetCreature.Role.SCOUT||role==PlanetCreature.Role.BRUISER):st==1?(role==PlanetCreature.Role.CHANNELER||role==PlanetCreature.Role.GUARDIAN):mob.kind().boss();
        if(!match)return;
        s.putInt("progress",++progress);save(p,data,r,s);
        msg(p,"Contract: "+progress+"/"+goal(st)+(progress==goal(st)?" — use your Atlas on this planet or speak to its envoy to claim.":""));
    }
}

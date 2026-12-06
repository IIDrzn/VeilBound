package dev.maxmod;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Empty dimension, deterministic sparse regions, one shared planet per eligible region. */
public final class SpacePlanets {
    public static final ResourceKey<Level> LEVEL=ResourceKey.create(Registries.DIMENSION,MaxMod.id("space"));
    static final int REGION=4096, RADIUS=128, VIEW=2048;
    static final long RESPAWN_MS=24L*60*60*1000;
    private static final SavedDataType<World> STORE=new SavedDataType<>(MaxMod.id("super_dragon_balls"),World::new,CompoundTag.CODEC.xmap(World::load,World::save));
    private static final class World extends SavedData {
        CompoundTag regions=new CompoundTag(); long salt=new Random().nextLong();
        World(){setDirty();}
        static World load(CompoundTag t){var w=new World();w.regions=t.getCompoundOrEmpty("regions");w.salt=t.getLongOr("salt",w.salt);return w;}
        CompoundTag save(){var t=new CompoundTag();t.putLong("salt",salt);t.put("regions",regions);return t;}
    }
    private record Planet(String key,int generation,Vec3 center,int visual){}
    private static World world(ServerPlayer p){return p.level().getServer().overworld().getDataStorage().computeIfAbsent(STORE);}
    private static void say(ServerPlayer p,String msg){p.sendSystemMessage(Component.literal(msg),true);}
    private static long seed(World w,int x,int z){return w.salt^((long)x*341873128712L)^((long)z*132897987541L);}
    private static Planet planet(World w,int rx,int rz){
        long seed=seed(w,rx,rz);var spawn=new Random(seed);if(spawn.nextDouble()>=.05)return null;
        String key=rx+"/"+rz;var record=w.regions.getCompoundOrEmpty(key);long time=record.getLongOr("return",0);if(time>System.currentTimeMillis())return null;
        int generation=record.getIntOr("generation",0);var rng=new Random(seed^((generation+1L)*0x9e3779b97f4a7c15L));
        Vec3 center=new Vec3((long)rx*REGION+256+rng.nextInt(REGION-512),128,(long)rz*REGION+256+rng.nextInt(REGION-512));
        return new Planet(key,generation,center, -2-Math.floorMod(Objects.hash(rx,rz),Integer.MAX_VALUE-3));
    }
    private static List<Planet> nearby(ServerPlayer p){var w=world(p);var list=new ArrayList<Planet>();int rx=Math.floorDiv(p.blockPosition().getX(),REGION),rz=Math.floorDiv(p.blockPosition().getZ(),REGION);for(int x=rx-1;x<=rx+1;x++)for(int z=rz-1;z<=rz+1;z++){var a=planet(w,x,z);if(a!=null&&p.level().getWorldBorder().isWithinBounds(BlockPos.containing(a.center)))list.add(a);}return list;}
    static boolean allowed(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isPassenger()&&!p.isSleeping()&&!UtilityMagic.combatTagged(p)&&!ClosedDomains.locked(p)&&!TemporalMagic.locked(p)&&!CombatClashes.busy(p)&&!DimensionalGates.simulated(p);}
    static boolean ascend(ServerPlayer p){
        if(p.level().dimension()!=Level.OVERWORLD || !allowed(p) || !StarterQuest.allowed(p))return false;
        if(!travel(p))return false;
        var ex=ExtrasData.get(p);var back=ex.getCompoundOrEmpty("space_return");back.putBoolean("ki_entry",true);ex.put("space_return",back);
        say(p,"You reached Space. Descend to the lower boundary to return to Earth.");return true;
    }
    static boolean travel(ServerPlayer p){
        if(!allowed(p)||p.level().dimension()==DimensionalGates.LEVEL)return false;var level=p.level();var ex=ExtrasData.get(p);
        if(level.dimension()==LEVEL){var back=ex.getCompoundOrEmpty("space_return");var id=Identifier.tryParse(back.getStringOr("dimension","minecraft:overworld"));var target=id==null?null:level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION,id));if(target==null)target=level.getServer().overworld();
            Vec3 at=back.contains("x")?new Vec3(back.getDoubleOr("x",0),back.getDoubleOr("y",100),back.getDoubleOr("z",0)):Vec3.atBottomCenterOf(target.getRespawnData().pos().above());
            target.getChunk(BlockPos.containing(at));if(!target.noCollision(p,p.getBoundingBox().move(at.subtract(p.position())))){say(p,"Return point is blocked. Clear it before returning.");return false;}
            if(!p.teleportTo(target,at.x,at.y,at.z,Set.of(),p.getYRot(),p.getXRot(),false))return false;restore(p);ex.remove("space_return");p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
            if(back.getBooleanOr("ki_entry",false)&&!p.isCreative()&&!p.isSpectator())p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING,2400,0,false,false,false));
            return true;
        }
        var dest=level.getServer().getLevel(LEVEL);if(dest==null)return false;var back=new CompoundTag();back.putString("dimension",level.dimension().identifier().toString());back.putDouble("x",p.getX());back.putDouble("y",p.getY());back.putDouble("z",p.getZ());back.putBoolean("mayfly",p.getAbilities().mayfly);back.putBoolean("flying",p.getAbilities().flying);back.putFloat("speed",p.getAbilities().getFlyingSpeed());ex.put("space_return",back);
        Vec3 at=new Vec3(p.getX(),128,p.getZ());if(!p.teleportTo(dest,at.x,at.y,at.z,Set.of(),p.getYRot(),p.getXRot(),false)){ex.remove("space_return");return false;}flight(p);say(p,"Space: flight available. Use the gateway to return.");return true;
    }
    private static void flight(ServerPlayer p){var a=p.getAbilities();if(!a.mayfly||!a.flying){a.mayfly=true;a.flying=true;p.onUpdateAbilities();}p.resetFallDistance();}
    private static void restore(ServerPlayer p){var back=ExtrasData.get(p).getCompoundOrEmpty("space_return");if(!back.contains("dimension"))return;var a=p.getAbilities();if(!p.isCreative()&&!p.isSpectator()){a.mayfly=back.getBooleanOr("mayfly",false);a.flying=a.mayfly&&back.getBooleanOr("flying",false);a.setFlyingSpeed(back.getFloatOr("speed",.05f));p.onUpdateAbilities();}p.resetFallDistance();}
    static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p))return;if(p.level().dimension()!=LEVEL){if(ExtrasData.get(p).contains("space_return")){restore(p);ExtrasData.get(p).remove("space_return");}KiMagic.ascendToSpace(p);return;}if(!p.isAlive()||p.isSpectator())return;
        flight(p);if(p.getY()<=2&&ExtrasData.get(p).getCompoundOrEmpty("space_return").getBooleanOr("ki_entry",false)&&p.getDeltaMovement().y<-.01&&travel(p))return;
        if(p.getY()<1||p.getY()>255){p.teleportTo(p.level(),p.getX(),Math.clamp(p.getY(),2,254),p.getZ(),Set.of(),p.getYRot(),p.getXRot(),false);p.setDeltaMovement(Vec3.ZERO);}
        if(p.tickCount%20!=0)return;for(var planet:nearby(p))if(p.position().distanceToSqr(planet.center)<(VIEW+RADIUS)*(VIEW+RADIUS))send(p,planet,RADIUS);
    }
    private static void send(ServerPlayer p,Planet a,float scale){PacketDistributor.sendToPlayer(p,new MagicNetwork.Visual(MagicNetwork.Effect.SUPER_PLANET,a.center,a.center.add(0,1,0),a.visual,scale));}
    static void collect(ServerPlayer p){
        if(p.level().dimension()!=LEVEL||p.isCreative()||!allowed(p)||!StarterQuest.allowed(p))return;
        int missing=MatrixStorage.nextSuperBall(p);if(missing==0){say(p,"All seven collected. Summon Super Shenron from the Relic Vault.");return;}
        Vec3 eye=p.getEyePosition(),dir=p.getLookAngle().normalize();Planet closest=null;double best=7;
        for(var a:nearby(p)){Vec3 offset=eye.subtract(a.center);double b=offset.dot(dir),c=offset.lengthSqr()-RADIUS*RADIUS,disc=b*b-c;if(disc<0)continue;double hit=c<=0?0:-b-Math.sqrt(disc);if(hit>=0&&hit<best){closest=a;best=hit;}}
        if(closest==null)return;var w=world(p);var tag=w.regions.getCompoundOrEmpty(closest.key);tag.putInt("generation",closest.generation+1);tag.putLong("return",System.currentTimeMillis()+RESPAWN_MS);w.regions.put(closest.key,tag);w.setDirty();
        MatrixStorage.addSuperBall(p,missing);MatrixRecords.dragonDiscovery(p,DragonWishes.Dragon.SUPER,missing);for(var other:p.level().players())send(other,closest,0);say(p,"Super Dragon Ball "+missing+"/7 stored in the Relic Vault.");
    }
}

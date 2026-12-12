package dev.maxmod;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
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

/** Shared solar system, with independently generated collectible planets. */
public final class SpacePlanets {
    public static final ResourceKey<Level> LEVEL=ResourceKey.create(Registries.DIMENSION,MaxMod.id("space"));
    static final int REGION=4096, RADIUS=128, VIEW=2048;
    // Reserved negative source ID outside the collectible planet ID range; sent only to its owner.
    public static final int EARTH_VISUAL = Integer.MIN_VALUE;
    private static final int EARTH_RADIUS = 96, EARTH_OFFSET = 512;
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
        return true;
    }
    static boolean travel(ServerPlayer p){
        if(!allowed(p)||p.level().dimension()==DimensionalGates.LEVEL)return false;var level=p.level();var ex=ExtrasData.get(p);
        if(visitingPlanet(p))return leavePlanet(p);
        if(level.dimension()==LEVEL){var back=ex.getCompoundOrEmpty("space_return");var id=Identifier.tryParse(back.getStringOr("dimension","minecraft:overworld"));var target=id==null?null:level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION,id));if(target==null)target=level.getServer().overworld();
            Vec3 at=back.contains("x")?new Vec3(back.getDoubleOr("x",0),back.getDoubleOr("y",100),back.getDoubleOr("z",0)):Vec3.atBottomCenterOf(target.getRespawnData().pos().above());
            Vec3 safe=safeReturn(p,target,at);if(safe==null){say(p,"No safe solid landing found. Remain in Space and try again.");return false;}at=safe;
            if(!p.teleportTo(target,at.x,at.y,at.z,Set.of(),p.getYRot(),p.getXRot(),false))return false;restore(p);ex.remove("space_return");p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
            return true;
        }
        var dest=level.getServer().getLevel(LEVEL);if(dest==null)return false;var back=new CompoundTag();back.putString("dimension",level.dimension().identifier().toString());back.putDouble("x",p.getX());back.putDouble("y",p.getY());back.putDouble("z",p.getZ());back.putBoolean("mayfly",p.getAbilities().mayfly);back.putBoolean("flying",p.getAbilities().flying);back.putFloat("speed",p.getAbilities().getFlyingSpeed());ex.put("space_return",back);
        back.putDouble("orbit_x",0);back.putDouble("orbit_z",0);ex.put("space_return",back);
        Vec3 at=CelestialBodies.ARRIVAL;if(!dest.getWorldBorder().isWithinBounds(BlockPos.containing(at))){ex.remove("space_return");return false;}if(!p.teleportTo(dest,at.x,at.y,at.z,Set.of(),p.getYRot(),p.getXRot(),false)){ex.remove("space_return");return false;}flight(p);sendEarth(p,earth(p));say(p,"Space: fly directly into a planet to land. The Sun is not landable. Sprint to cruise; Starfinder locates planets.");return true;
    }
    // Earth is an owner-relative world-space object; the background never moves it.
    private static Vec3 earth(ServerPlayer p){
        var back=ExtrasData.get(p).getCompoundOrEmpty("space_return");
        double x=back.getDoubleOr("orbit_x",back.getDoubleOr("x",0)),z=back.getDoubleOr("orbit_z",back.getDoubleOr("z",0));
        Vec3 center=new Vec3(x,128,z+EARTH_OFFSET);
        if(!p.level().getWorldBorder().isWithinBounds(BlockPos.containing(center)))center=new Vec3(x,128,z-EARTH_OFFSET);
        return center;
    }
    private static void sendEarth(ServerPlayer p,Vec3 center){
        PacketDistributor.sendToPlayer(p,new MagicNetwork.Visual(MagicNetwork.Effect.SUPER_PLANET,center,center.add(0,1,0),EARTH_VISUAL,EARTH_RADIUS));
    }
    private static Vec3 safeReturn(ServerPlayer p,ServerLevel home,Vec3 origin){
        int x=BlockPos.containing(origin).getX(),z=BlockPos.containing(origin).getZ();
        Vec3 exact=safeColumn(p,home,x,z,origin.x,origin.z);
        if(exact!=null)return exact;
        // Keep exact X/Z whenever safe. Search nearby dry, solid surfaces only if the column cannot be used.
        for(int r=1;r<=16;r++)for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
            if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
            Vec3 at=safeColumn(p,home,x+dx,z+dz,x+dx+.5,z+dz+.5);
            if(at!=null)return at;
        }
        BlockPos spawn=home.getRespawnData().pos();
        for(int r=0;r<=16;r++)for(int dx=-r;dx<=r;dx++)for(int dz=-r;dz<=r;dz++){
            if(Math.max(Math.abs(dx),Math.abs(dz))!=r)continue;
            Vec3 at=safeColumn(p,home,spawn.getX()+dx,spawn.getZ()+dz,spawn.getX()+dx+.5,spawn.getZ()+dz+.5);
            if(at!=null)return at;
        }
        return null;
    }
    private static Vec3 safeColumn(ServerPlayer p,ServerLevel home,int x,int z,double px,double pz){
        BlockPos column=new BlockPos(x,0,z);
        if(!home.getWorldBorder().isWithinBounds(column))return null;
        home.getChunk(column);
        int top=home.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z);
        // Do not teleport into underground caves or underwater cavities.
        for(int y=top;y<=Math.min(top+3,home.getMaxY()-2);y++){
            BlockPos feet=new BlockPos(x,y,z),floor=feet.below();
            if(!home.isInWorldBounds(feet.above())||!home.getFluidState(feet).isEmpty()||!home.getFluidState(feet.above()).isEmpty())continue;
            var ground=home.getBlockState(floor);
            if(!ground.isFaceSturdy(home,floor,Direction.UP)||!home.getFluidState(floor).isEmpty()
                    ||ground.is(Blocks.MAGMA_BLOCK)||ground.is(Blocks.CACTUS)||ground.is(Blocks.CAMPFIRE)||ground.is(Blocks.SOUL_CAMPFIRE)
                    ||ground.is(Blocks.POWDER_SNOW)||ground.is(Blocks.SWEET_BERRY_BUSH))continue;
            if(!home.getBlockState(feet).isAir()||!home.getBlockState(feet.above()).isAir())continue;
            Vec3 at=new Vec3(px,y,pz);
            if(home.noCollision(p,p.getBoundingBox().move(at.subtract(p.position()))))return at;
        }
        return null;
    }
    private static final float ORBIT_FLIGHT_SPEED=.16f;
    private static void flight(ServerPlayer p){var a=p.getAbilities();if(!a.mayfly||!a.flying||a.getFlyingSpeed()!=ORBIT_FLIGHT_SPEED){a.mayfly=true;a.flying=true;a.setFlyingSpeed(ORBIT_FLIGHT_SPEED);p.onUpdateAbilities();}p.resetFallDistance();}
    // If a temporary form granted flight before entry, do not restore that expired grant on return.
    static void correctReturnFlight(ServerPlayer p,boolean mayfly,boolean flying,float speed){
        if(p.level().dimension()!=LEVEL)return;
        var ex=ExtrasData.get(p);var back=ex.getCompoundOrEmpty("space_return");
        if(!back.contains("dimension"))return;
        back.putBoolean("mayfly",mayfly);back.putBoolean("flying",mayfly&&flying);back.putFloat("speed",speed);
        ex.put("space_return",back);
    }
    private static void restore(ServerPlayer p){var back=ExtrasData.get(p).getCompoundOrEmpty("space_return");if(!back.contains("dimension"))return;var a=p.getAbilities();if(!p.isCreative()&&!p.isSpectator()){a.mayfly=back.getBooleanOr("mayfly",false);a.flying=a.mayfly&&back.getBooleanOr("flying",false);a.setFlyingSpeed(back.getFloatOr("speed",.05f));p.onUpdateAbilities();}p.resetFallDistance();}
    static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p))return;if(p.level().dimension()!=LEVEL){var ex=ExtrasData.get(p);if(visitingPlanet(p)){if(p.isAlive())KiMagic.ascendToSpace(p);return;}if(ex.contains("space_return")){if(!ex.contains("celestial_visit"))restore(p);ex.remove("space_return");}ex.remove("celestial_visit");KiMagic.ascendToSpace(p);return;}if(!p.isAlive()||p.isSpectator())return;
        flight(p);
        // Prevent old trips or fast flight from placing a player inside the non-landable photosphere.
        Vec3 offset=new Vec3(p.getX(),0,p.getZ());double exclusion=CelestialBodies.SUN_RADIUS+12;
        if(offset.horizontalDistance()<exclusion){Vec3 outward=offset.lengthSqr()<.01?new Vec3(0,0,1):offset.normalize();Vec3 safe=CelestialBodies.SUN_CENTER.add(outward.scale(exclusion+8));if(p.level().getWorldBorder().isWithinBounds(BlockPos.containing(safe))){p.teleportTo(p.level(),safe.x,Math.clamp(p.getY(),2,254),safe.z,Set.of(),p.getYRot(),p.getXRot(),false);p.setDeltaMovement(Vec3.ZERO);say(p,"The Sun is too hot to approach further.");}}
        Vec3 earth=earth(p);if(p.position().distanceToSqr(earth)<=EARTH_RADIUS*EARTH_RADIUS&&p.tickCount%5==0&&travel(p))return;
        if(p.getY()<1||p.getY()>255){p.teleportTo(p.level(),p.getX(),Math.clamp(p.getY(),2,254),p.getZ(),Set.of(),p.getYRot(),p.getXRot(),false);p.setDeltaMovement(Vec3.ZERO);}
        if(p.tickCount%5==0){for(var body:CelestialBodies.ALL){if(!p.level().getWorldBorder().isWithinBounds(BlockPos.containing(body.center())))continue;if(p.position().distanceToSqr(body.center())<=body.radius()*body.radius()&&land(p,body))return;}}
        if(p.tickCount%20!=0)return;SpaceAsteroids.tick(p);sendEarth(p,earth);for(var planet:nearby(p))if(p.position().distanceToSqr(planet.center)<(VIEW+RADIUS)*(VIEW+RADIUS))send(p,planet,RADIUS);
    }
    static boolean visitingPlanet(ServerPlayer p){
        var visit=ExtrasData.get(p).getCompoundOrEmpty("celestial_visit");
        return visit.contains("planet")&&p.level().dimension().identifier().toString().equals(visit.getStringOr("planet",""));
    }
    private static final Map<ServerPlayer,Long> LANDING_ATTEMPTS=new WeakHashMap<>();
    private static boolean land(ServerPlayer p,CelestialBodies.Body body){
        if(!allowed(p)||!StarterQuest.allowed(p))return false;
        long now=p.level().getGameTime();if(LANDING_ATTEMPTS.getOrDefault(p,Long.MIN_VALUE)>now)return false;LANDING_ATTEMPTS.put(p,now+20);
        if(body.id().equals("namek")&&!p.isCreative()&&!Spellbook.knows(p,Spell.GRAN_REY_CERO)){say(p,"Namek requires the existing Namek travel unlock.");return false;}
        var target=p.level().getServer().getLevel(body.level());if(target==null)return false;
        var ex=ExtrasData.get(p);if(!ex.contains("space_return"))return false;
        var landings=ex.getCompoundOrEmpty("celestial_landings");var previous=landings.getCompoundOrEmpty(body.id());
        Vec3 at=safeReturn(p,target,new Vec3(previous.getDoubleOr("x",.5),80,previous.getDoubleOr("z",.5)));
        if(at==null){say(p,"No safe landing found on "+body.name()+".");return false;}
        var visit=new CompoundTag();visit.putString("planet",body.level().identifier().toString());
        Vec3 outward=new Vec3(body.x(),0,body.z()).normalize().scale(body.radius()+48);
        visit.putDouble("x",body.x()+outward.x);visit.putDouble("z",body.z()+outward.z);
        if(!p.teleportTo(target,at.x,at.y,at.z,Set.of(),p.getYRot(),p.getXRot(),false))return false;
        ex.put("celestial_visit",visit);var saved=new CompoundTag();saved.putDouble("x",at.x);saved.putDouble("z",at.z);
        landings.put(body.id(),saved);ex.put("celestial_landings",landings);
        restore(p);if(!p.isCreative()&&!p.isSpectator()){p.getAbilities().flying=false;p.onUpdateAbilities();}
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
        say(p,"Landed on "+body.name()+". Ki Flight, Starfinder or Space Gateway returns to orbit.");return true;
    }
    static boolean leavePlanet(ServerPlayer p){
        if(!allowed(p)||!visitingPlanet(p)||!StarterQuest.allowed(p))return false;
        var ex=ExtrasData.get(p);var visit=ex.getCompoundOrEmpty("celestial_visit");var target=p.level().getServer().getLevel(LEVEL);
        if(target==null||!ex.contains("space_return"))return false;
        double x=visit.getDoubleOr("x",0),z=visit.getDoubleOr("z",0);
        if(!target.getWorldBorder().isWithinBounds(BlockPos.containing(x,128,z)))return false;
        var back=ex.getCompoundOrEmpty("space_return");boolean mayfly=p.getAbilities().mayfly,flying=p.getAbilities().flying;float speed=p.getAbilities().getFlyingSpeed();
        if(!p.teleportTo(target,x,128,z,Set.of(),p.getYRot(),p.getXRot(),false))return false;
        back.putBoolean("mayfly",mayfly);back.putBoolean("flying",mayfly&&flying);back.putFloat("speed",speed);ex.put("space_return",back);
        ex.remove("celestial_visit");flight(p);p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();sendEarth(p,earth(p));say(p,"Returned to orbit.");return true;
    }
    static boolean navigate(ServerPlayer p){
        if(p.level().dimension()!=LEVEL)return false;
        var ex=ExtrasData.get(p);int index=Math.floorMod(ex.getIntOr("celestial_target",0),CelestialBodies.ALL.size()+1);
        if(p.isShiftKeyDown()){index=(index+1)%(CelestialBodies.ALL.size()+1);ex.putInt("celestial_target",index);}
        Vec3 target=index==0?earth(p):CelestialBodies.ALL.get(index-1).center();String name=index==0?"Earth":CelestialBodies.ALL.get(index-1).name();
        Vec3 delta=target.subtract(p.position());String[] directions={"south","southwest","west","northwest","north","northeast","east","southeast"};
        int octant=Math.floorMod((int)Math.round(Math.toDegrees(Math.atan2(-delta.x,delta.z))/45),8);
        say(p,name+" | "+Math.round(delta.length())+" blocks "+directions[octant]+" | X "+Math.round(target.x)+" Y "+Math.round(target.y)+" Z "+Math.round(target.z)+" | Sneak-use to cycle");
        // A short local guide points toward the selected fixed destination, never a collectible.
        Vec3 direction=delta.normalize(),eye=p.getEyePosition();
        for(int i=1;i<=16;i++){Vec3 mark=eye.add(direction.scale(i*.65));p.level().sendParticles(p,net.minecraft.core.particles.ParticleTypes.END_ROD,false,false,mark.x,mark.y,mark.z,1,.025,.025,.025,0);}
        return true;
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

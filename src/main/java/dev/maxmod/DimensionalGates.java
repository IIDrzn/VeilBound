package dev.maxmod;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import java.util.*;

/** Private instance cells in a dedicated void dimension. All lifecycle state is persisted in the Overworld. */
final class DimensionalGates {
    static final ResourceKey<Level> LEVEL=ResourceKey.create(Registries.DIMENSION,MaxMod.id("dimensional_gates"));
    private static final String MOB="veil_gate_encounter", BOSS="veil_gate_boss";
    private static final int Y=80, HALF=16, STRIDE=160, MAX_SLOT=262144;
    private static final Set<UUID> TRANSFERS=new HashSet<>();
    private static final Map<UUID,net.minecraft.server.level.ServerBossEvent> BARS=new HashMap<>();
    private static final SavedDataType<Ledger> STORE=new SavedDataType<>(MaxMod.id("dimensional_gates"),Ledger::new,
        CompoundTag.CODEC.xmap(Ledger::load,Ledger::save));
    enum Rank { D,C,B,A,S,SS; final String id=name().toLowerCase(Locale.ROOT); }
    enum Variant { STANDARD,RED,DOUBLE_DUNGEON,TREASURE,UNSTABLE; final String id=name().toLowerCase(Locale.ROOT); }
    enum Environment {
        FORGOTTEN_RUINS(Blocks.STONE_BRICKS,Blocks.MOSSY_STONE_BRICKS,EntityTypes.ZOMBIE,EntityTypes.SKELETON,0xb3a17f,"archive_monocle","iron_vow_armlet"),
        HOLLOW_WASTELAND(Blocks.SANDSTONE,Blocks.SMOOTH_SANDSTONE,EntityTypes.HUSK,EntityTypes.WITHER_SKELETON,0xd9d5bd,"spirit_gourd_charm","blood_crest_choker"),
        EXTRATERRESTRIAL_FRONTIER(Blocks.PURPUR_BLOCK,Blocks.END_STONE_BRICKS,EntityTypes.ZOMBIE,EntityTypes.SKELETON,0x86d9b8,"dragon_fang_earring","gale_step_bracer"),
        CURSED_SANCTUARY(Blocks.DEEPSLATE_BRICKS,Blocks.CRACKED_DEEPSLATE_BRICKS,EntityTypes.WITHER_SKELETON,EntityTypes.HUSK,0xc884aa,"shrine_seal_tag","oni_ward_beads"),
        ELEMENTAL_ABYSS(Blocks.BLACKSTONE,Blocks.POLISHED_BLACKSTONE_BRICKS,EntityTypes.BLAZE,EntityTypes.STRAY,0xe69862,"cinder_emblem","lotus_seal_anklet"),
        SHADOW_CITADEL(Blocks.POLISHED_DEEPSLATE,Blocks.DEEPSLATE_TILES,EntityTypes.WITHER_SKELETON,EntityTypes.SPIDER,0xa28ad7,"shadow_knot","puppeteer_thread_ring"),
        CELESTIAL_DOMAIN(Blocks.QUARTZ_BLOCK,Blocks.CALCITE,EntityTypes.SKELETON,EntityTypes.STRAY,0xe4d7a0,"celestial_halo_fragment","moonwalk_sash"),
        FRACTURED_REALITY(Blocks.OBSIDIAN,Blocks.CRYING_OBSIDIAN,EntityTypes.STRAY,EntityTypes.WITHER_SKELETON,0xb795f0,"temporal_charm","afterimage_anklet");
        final String id=name().toLowerCase(Locale.ROOT); final Block floor,wall; final EntityType<? extends Mob> ordinary,elite;
        final int color;final String first,second;
        Environment(Block floor,Block wall,EntityType<? extends Mob> ordinary,EntityType<? extends Mob> elite,int color,String first,String second){
            this.floor=floor;this.wall=wall;this.ordinary=ordinary;this.elite=elite;this.color=color;this.first=first;this.second=second;}
    }
    enum State { OPEN,PREPARING,FIGHTING,SECONDARY,CLEARED,FAILED,BREACH }
    private static final class Member {
        final UUID id; boolean inside=true,contribution;
        Member(UUID id){this.id=id;}
        CompoundTag save(){var t=new CompoundTag();t.putString("id",id.toString());t.putBoolean("inside",inside);t.putBoolean("contribution",contribution);return t;}
        static Member load(CompoundTag t){var m=new Member(UUID.fromString(t.getStringOr("id","")));m.inside=t.getBooleanOr("inside",false);m.contribution=t.getBooleanOr("contribution",false);return m;}
    }
    private static final class Gate {
        final UUID id;final Rank rank;final Environment env;final Variant variant;final BlockPos origin;boolean simulated;
        final long born; long expires,next,deadline; State state=State.OPEN; int slot=-1,stage=1,wave,rune;boolean puzzle,amonTrial;
        UUID owner; final Map<UUID,Member> members=new LinkedHashMap<>(); final Set<UUID> invites=new HashSet<>(),alive=new HashSet<>();
        Gate(UUID id,Rank rank,Environment env,Variant variant,BlockPos origin,boolean simulated,long born,long expires){this.id=id;this.rank=rank;this.env=env;this.variant=variant;this.origin=origin;this.simulated=simulated;this.born=born;this.expires=expires;}
        boolean running(){return state==State.PREPARING||state==State.FIGHTING;}
        boolean finished(){return state==State.CLEARED||state==State.FAILED;}
        BlockPos center(){return center(slot,stage);}
        static BlockPos center(int slot,int stage){return new BlockPos(1024+(slot%512)*STRIDE+(stage-1)*64,Y,1024+(slot/512)*STRIDE);}
        boolean contains(Vec3 pos){if(slot<0)return false;var c=center();return Math.abs(pos.x-c.getX()-.5)<HALF-.2&&Math.abs(pos.z-c.getZ()-.5)<HALF-.2&&pos.y>=Y+.8&&pos.y<Y+11;}
        int waves(){return variant==Variant.TREASURE?1:3+rank.ordinal()/2+(stage-1);}
        int sequence(int index){return Math.floorMod(id.hashCode()+index*(1+Math.floorMod(id.hashCode(),2)),3);}
        CompoundTag save(){var t=new CompoundTag();t.putString("id",id.toString());t.putString("rank",rank.name());t.putString("env",env.name());t.putString("variant",variant.name());t.putLong("origin",origin.asLong());t.putBoolean("simulated",simulated);t.putLong("born",born);t.putLong("expires",expires);t.putLong("next",next);t.putLong("deadline",deadline);t.putString("state",state.name());t.putInt("slot",slot);t.putInt("stage",stage);t.putInt("wave",wave);t.putInt("rune",rune);t.putBoolean("puzzle",puzzle);t.putBoolean("amonTrial",amonTrial);if(owner!=null)t.putString("owner",owner.toString());
            t.putInt("members",members.size());int n=0;for(var m:members.values())t.put("m"+n++,m.save());
            t.putInt("invites",invites.size());n=0;for(var u:invites)t.putString("i"+n++,u.toString());
            t.putInt("alive",alive.size());n=0;for(var u:alive)t.putString("a"+n++,u.toString());return t;}
        static Gate load(CompoundTag t){var g=new Gate(UUID.fromString(t.getStringOr("id","")),Rank.valueOf(t.getStringOr("rank","D")),Environment.valueOf(t.getStringOr("env","FORGOTTEN_RUINS")),Variant.valueOf(t.getStringOr("variant","STANDARD")),BlockPos.of(t.getLongOr("origin",0)),t.getBooleanOr("simulated",false),t.getLongOr("born",0),t.getLongOr("expires",0));g.next=t.getLongOr("next",0);g.deadline=t.getLongOr("deadline",0);g.state=State.valueOf(t.getStringOr("state","FAILED"));g.slot=t.getIntOr("slot",-1);g.stage=Math.clamp(t.getIntOr("stage",1),1,2);g.wave=t.getIntOr("wave",0);g.rune=t.getIntOr("rune",0);g.puzzle=t.getBooleanOr("puzzle",false);g.amonTrial=t.getBooleanOr("amonTrial",false);String owner=t.getStringOr("owner","");if(!owner.isEmpty())g.owner=UUID.fromString(owner);
            for(int i=0;i<Math.clamp(t.getIntOr("members",0),0,8);i++){var m=Member.load(t.getCompoundOrEmpty("m"+i));g.members.put(m.id,m);}
            for(int i=0;i<Math.clamp(t.getIntOr("invites",0),0,8);i++)g.invites.add(UUID.fromString(t.getStringOr("i"+i,"")));
            for(int i=0;i<Math.clamp(t.getIntOr("alive",0),0,32);i++)g.alive.add(UUID.fromString(t.getStringOr("a"+i,"")));return g;}
    }
    private record Reward(UUID player,UUID gate,int stage,String a,String b,int emeralds){
        CompoundTag save(){var t=new CompoundTag();t.putString("player",player.toString());t.putString("gate",gate.toString());t.putInt("stage",stage);t.putString("a",a);t.putString("b",b);t.putInt("emeralds",emeralds);return t;}
        static Reward load(CompoundTag t){return new Reward(UUID.fromString(t.getStringOr("player","")),UUID.fromString(t.getStringOr("gate","")),t.getIntOr("stage",1),t.getStringOr("a",""),t.getStringOr("b",""),t.getIntOr("emeralds",0));}
    }
    private static final class Ledger extends SavedData {
        final Map<UUID,Gate> gates=new LinkedHashMap<>();final List<Reward> rewards=new ArrayList<>();int nextSlot;long nextSpawn;int breaches;
        static Ledger load(CompoundTag t){var d=new Ledger();d.nextSlot=Math.clamp(t.getIntOr("nextSlot",0),0,MAX_SLOT);d.nextSpawn=t.getLongOr("nextSpawn",0);d.breaches=t.getIntOr("breaches",0);
            for(int i=0;i<Math.clamp(t.getIntOr("gates",0),0,128);i++){try{var g=Gate.load(t.getCompoundOrEmpty("g"+i));d.gates.put(g.id,g);}catch(RuntimeException e){com.mojang.logging.LogUtils.getLogger().warn("Invalid gate state row",e);}}
            for(int i=0;i<Math.clamp(t.getIntOr("rewards",0),0,10000);i++){try{d.rewards.add(Reward.load(t.getCompoundOrEmpty("r"+i)));}catch(RuntimeException e){com.mojang.logging.LogUtils.getLogger().warn("Invalid gate reward row",e);}}return d;}
        CompoundTag save(){var t=new CompoundTag();t.putInt("nextSlot",nextSlot);t.putLong("nextSpawn",nextSpawn);t.putInt("breaches",breaches);t.putInt("gates",gates.size());int i=0;for(var g:gates.values())t.put("g"+i++,g.save());t.putInt("rewards",rewards.size());i=0;for(var r:rewards)t.put("r"+i++,r.save());return t;}
    }
    private DimensionalGates(){}
    private static Ledger data(ServerLevel level){return level.getServer().overworld().getDataStorage().computeIfAbsent(STORE);}
    private static long now(ServerLevel level){return level.getServer().overworld().getGameTime();}
    private static Gate memberGate(ServerPlayer p){return data(p.level()).gates.values().stream().filter(g->{var m=g.members.get(p.getUUID());return m!=null&&m.inside;}).findFirst().orElse(null);}
    static boolean sameParty(ServerPlayer a,ServerPlayer b){if(a.level().dimension()!=LEVEL||a.level()!=b.level())return false;var g=memberGate(a);return g!=null&&authorized(b,g);}
    static boolean simulated(ServerPlayer p){var g=memberGate(p);return g!=null&&g.simulated;}
    private static void say(ServerPlayer p,String s){p.sendSystemMessage(Component.literal(s),false);}
    private static String label(Gate g){if(g.amonTrial)return "Amon · temporary Djinn dungeon";return g.rank+" · "+g.env.id.replace('_',' ')+" · "+g.variant.id.replace('_',' ')+(g.simulated?" [SIMULATED]":"");}
    private static ServerLevel dungeon(ServerLevel l){return l.getServer().getLevel(LEVEL);}
    private static List<ServerPlayer> present(ServerLevel l,Gate g){return l.players().stream().filter(p->{var m=g.members.get(p.getUUID());return m!=null&&m.inside&&p.isAlive()&&g.contains(p.position());}).toList();}
    private static boolean authorized(ServerPlayer p,Gate g){var m=g.members.get(p.getUUID());return m!=null&&m.inside&&p.level().dimension()==LEVEL&&g.contains(p.position());}
    private static void broadcast(ServerLevel l,Gate g,String s){for(var p:present(l,g))say(p,s);}
    static LiteralArgumentBuilder<CommandSourceStack> commands(){
        var root=Commands.literal("gate");
        root.then(Commands.literal("status").executes(c->status(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("find").executes(c->find(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("enter").executes(c->enter(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("exit").executes(c->exit(c.getSource().getPlayerOrException(),false)));
        root.then(Commands.literal("claim").executes(c->claim(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("descend").executes(c->descend(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("invite").then(Commands.argument("player",EntityArgument.player()).executes(c->invite(c.getSource().getPlayerOrException(),EntityArgument.getPlayer(c,"player")))));
        root.then(Commands.literal("join").then(Commands.argument("owner",EntityArgument.player()).executes(c->join(c.getSource().getPlayerOrException(),EntityArgument.getPlayer(c,"owner")))));
        var rune=Commands.literal("rune");for(int i=0;i<3;i++){final int index=i;rune.then(Commands.literal(new String[]{"red","blue","green"}[i]).executes(c->rune(c.getSource().getPlayerOrException(),index)));}root.then(rune);
        for(boolean preview:new boolean[]{false,true}){
            var simulate=Commands.literal(preview?"preview":"simulate").requires(s->s.getEntity() instanceof ServerPlayer p&&p.isCreative()&&Commands.LEVEL_GAMEMASTERS.check(s.permissions()));
            for(var rank:Rank.values()){var r=Commands.literal(rank.id);for(var env:Environment.values()){var e=Commands.literal(env.id);for(var v:Variant.values())e.then(Commands.literal(v.id).executes(c->preview?preview(c.getSource().getPlayerOrException(),rank,env,v):simulate(c.getSource().getPlayerOrException(),rank,env,v)));r.then(e);}simulate.then(r);}root.then(simulate);
        }
        root.then(Commands.literal("amon").requires(s->s.getEntity() instanceof ServerPlayer p&&p.isCreative()&&Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(c->amonTrial(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("testmanifest").requires(c->c.getEntity() instanceof ServerPlayer p&&p.isCreative()&&Commands.LEVEL_GAMEMASTERS.check(c.permissions())).executes(c->testManifest(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("testbreak").requires(s->s.getEntity() instanceof ServerPlayer p&&p.isCreative()&&Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(c->testBreak(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("collapse").requires(s->s.getEntity() instanceof ServerPlayer p&&p.isCreative()&&Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(c->{var p=c.getSource().getPlayerOrException();var g=memberGate(p);if(g==null||!g.simulated||g.variant!=Variant.UNSTABLE||!g.running())return 0;g.deadline=now(p.level());data(p.level()).setDirty();return 1;}));
        root.then(Commands.literal("next").requires(s->s.getEntity() instanceof ServerPlayer p&&p.isCreative()&&Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(c->next(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("abort").requires(s->Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(c->abort(c.getSource().getPlayerOrException())));
        return root;
    }
    private static int testBreak(ServerPlayer p){if(p.level().dimension()!=Level.OVERWORLD||memberGate(p)!=null)return 0;var d=data(p.level());if(d.gates.size()>=100)return 0;var at=p.blockPosition();var g=new Gate(UUID.randomUUID(),Rank.D,Environment.FORGOTTEN_RUINS,Variant.STANDARD,at,true,now(p.level()),now(p.level())+2400);g.state=State.BREACH;d.gates.put(g.id,g);d.setDirty();breach(p.level(),g);say(p,"Simulated Dungeon Break. No survival rewards.");return 1;}
    private static int status(ServerPlayer p){var d=data(p.level());var g=memberGate(p);if(g==null){say(p,"No active instance. Open natural gates: "+d.gates.values().stream().filter(x->x.state==State.OPEN&&!x.simulated).count()+" · breaches: "+d.breaches+" · rewards: "+d.rewards.stream().filter(r->r.player.equals(p.getUUID())).count());
        say(p,"Gate dimension: "+(dungeon(p.level())==null?"MISSING":"loaded")+" · natural: "+GateBalance.NATURAL.get()+" · creative previews: "+GateBalance.CREATIVE_PREVIEW.get());
        say(p,"Natural check interval: "+GateBalance.INTERVAL.get()/20+"s · chance: "+Math.round(GateBalance.CHANCE.get()*100)+"% · next check in "+Math.max(0,Math.min(d.nextSpawn-now(p.level()),GateBalance.INTERVAL.get()))/20+"s");
        if(p.level().dimension()!=Level.OVERWORLD)say(p,"Manifestation runs only in the Overworld.");else if(p.isCreative())say(p,"Creative: real gates can manifest; switch to Survival to enter. /veil gate simulate remains a test instance.");
        return 1;}say(p,label(g)+" · "+g.state+" · stage "+g.stage+" · wave "+g.wave+"/"+g.waves()+" · remaining "+g.alive.size());if(g.variant==Variant.UNSTABLE)say(p,"Collapse in "+Math.max(0,(g.deadline-now(p.level()))/20)+"s");if(g.variant==Variant.TREASURE&&!g.puzzle){String[] n={"red","blue","green"};say(p,"Runes: "+n[g.sequence(0)]+" → "+n[g.sequence(1)]+" → "+n[g.sequence(2)]+" · progress "+g.rune+"/3");}return 1;}
    private static Gate nearest(ServerPlayer p,double radius){if(p.level().dimension()!=Level.OVERWORLD)return null;return data(p.level()).gates.values().stream().filter(g->(!g.simulated||p.isCreative()&&p.getUUID().equals(g.owner))&&g.state==State.OPEN&&g.origin.distSqr(p.blockPosition())<=radius*radius).min(Comparator.comparingDouble(g->g.origin.distSqr(p.blockPosition()))).orElse(null);}
    private static int find(ServerPlayer p){var g=nearest(p,1024);if(g==null){say(p,"No open "+(p.isCreative()?"real or simulated":"natural")+" dimensional gate within 1024 blocks.");return 0;}say(p,label(g)+" at "+g.origin.getX()+", "+g.origin.getY()+", "+g.origin.getZ()+" · "+Math.round(Math.sqrt(g.origin.distSqr(p.blockPosition())))+" blocks");return 1;}
    private static int enter(ServerPlayer p){var g=nearest(p,6);if(g==null){say(p,"Stand within six blocks of an open gate.");return 0;}if(p.isSpectator()||g.simulated&&!p.isCreative()){say(p,"Simulation requires Creative; real gates require Survival to enter.");return 0;}if(!g.simulated&&p.isCreative()){say(p,"Real gate located. Switch to Survival to enter and earn rewards.");return 0;}return begin(p,g);}
    static boolean wishGate(ServerPlayer p){
        if(HeavenlyRestriction.active(p)||p.isCreative()||p.isSpectator()||p.level().dimension()!=Level.OVERWORLD||memberGate(p)!=null||dungeon(p.level())==null)return false;
        var d=data(p.level());if(d.gates.size()>=100)return false;
        var pos=BlockPos.containing(p.position().add(Vec3.directionFromRotation(0,p.getYRot()).scale(5)));
        pos=pos.atY(p.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,pos.getX(),pos.getZ()));
        if(!safe(p.level(),pos)||!p.level().getWorldBorder().isWithinBounds(pos)){say(p,"Choose a flat open surface for your SS Gate Key.");return false;}
        final BlockPos location=pos;if(d.gates.values().stream().anyMatch(g->g.state==State.OPEN&&g.origin.distSqr(location)<144)){say(p,"Another gate is too close.");return false;}
        var env=Environment.values()[p.level().getRandom().nextInt(Environment.values().length)];long time=now(p.level());
        var g=new Gate(UUID.randomUUID(),Rank.SS,env,Variant.STANDARD,pos,false,time,time+GateBalance.LIFETIME.get());d.gates.put(g.id,g);d.setDirty();say(p,"SS-rank wish gate manifested. /veil gate find or enter near its base.");return true;
    }
    private static int amonTrial(ServerPlayer p){
        if(p.level().dimension()!=Level.OVERWORLD||memberGate(p)!=null||dungeon(p.level())==null)return 0;
        var d=data(p.level());if(d.gates.size()>=100)return 0;
        var dir=Vec3.directionFromRotation(0,p.getYRot());var check=BlockPos.containing(p.position().add(dir.scale(4)));
        var pos=check.atY(p.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,check.getX(),check.getZ()));
        if(!safe(p.level(),pos)||!p.level().getWorldBorder().isWithinBounds(pos)||d.gates.values().stream().anyMatch(g->g.state==State.OPEN&&g.origin.distSqr(pos)<144))return 0;
        long time=now(p.level());
        var g=new Gate(UUID.randomUUID(),Rank.D,Environment.ELEMENTAL_ABYSS,Variant.STANDARD,pos,false,time,time+GateBalance.LIFETIME.get());
        g.amonTrial=true;d.gates.put(g.id,g);d.setDirty();
        say(p,"Amon temporary dungeon manifested. In Survival, hold an eligible unbound weapon and enter the gate.");
        return 1;
    }
    private static int preview(ServerPlayer p,Rank rank,Environment env,Variant v){
        if(p.level().dimension()!=Level.OVERWORLD||!p.isCreative()||memberGate(p)!=null)return 0;
        var d=data(p.level());if(d.gates.size()>=100||d.gates.values().stream().filter(g->!g.simulated&&!g.finished()).count()>=GateBalance.LIMIT.get()){say(p,"Real gate limit reached.");return 0;}
        var dir=Vec3.directionFromRotation(0,p.getYRot());var pos=BlockPos.containing(p.position().add(dir.scale(4)));
        pos=pos.atY(p.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,pos.getX(),pos.getZ()));
        if(!safe(p.level(),pos)){say(p,"Choose a flat open spot for the preview.");return 0;}
        var g=new Gate(UUID.randomUUID(),rank,env,v,pos,false,now(p.level()),now(p.level())+GateBalance.LIFETIME.get());d.gates.put(g.id,g);d.setDirty();say(p,"Real dimensional gate spawned. Enter in Survival; /veil gate find locates it.");return 1;
    }
    private static int simulate(ServerPlayer p,Rank rank,Environment env,Variant v){if(p.level().dimension()!=Level.OVERWORLD||memberGate(p)!=null||!p.isCreative()||p.isSpectator()){say(p,"Start a simulation in the Overworld, outside any instance.");return 0;}var d=data(p.level());if(d.gates.size()>=100)return 0;var g=new Gate(UUID.randomUUID(),rank,env,v,p.blockPosition(),true,now(p.level()),Long.MAX_VALUE);d.gates.put(g.id,g);d.setDirty();if(begin(p,g)==0){d.gates.remove(g.id);d.setDirty();return 0;}return 1;}
    private static int begin(ServerPlayer p,Gate g){if(g.amonTrial&&(HeavenlyRestriction.active(p)||!DjinnVessels.eligible(p.getMainHandItem()))){say(p,"Hold one eligible unbound weapon to receive Amon.");return 0;}if(!g.simulated&&(UtilityMagic.combatTagged(p)||ClosedDomains.locked(p)||TemporalMagic.frozen(p)||p.isPassenger()||p.isSleeping())){say(p,"Cannot enter a gate while restrained or in combat.");return 0;}var source=p.level();var d=data(source);var room=dungeon(source);if(room==null||memberGate(p)!=null||d.nextSlot>=MAX_SLOT||g.state!=State.OPEN){say(p,"Instance unavailable.");return 0;}g.owner=p.getUUID();g.slot=d.nextSlot++;g.members.put(p.getUUID(),new Member(p.getUUID()));g.state=State.PREPARING;g.next=now(source)+GateBalance.PREPARE.get();g.deadline=now(source)+GateBalance.UNSTABLE.get();build(room,g);d.setDirty();if(!transfer(p,room,entry(g))){g.members.clear();g.state=State.FAILED;d.setDirty();say(p,"Gate travel blocked.");return 0;}if(g.amonTrial){if(!DjinnVessels.bind(p,p.getMainHandItem(),DjinnVessels.Djinn.AMON)){g.state=State.FAILED;d.setDirty();exit(p,true);return 0;}AmonMastery.discover(p,DjinnVessels.Djinn.AMON);g.state=State.CLEARED;d.setDirty();say(p,"Amon bound to your Metal Vessel. Use /veil gate exit to return.");return 1;}say(p,label(g)+" · /veil gate status, exit. Rewards are in the Matrix. "+(g.variant==Variant.TREASURE?"Solve the rune sequence before the guardian.":"Waves begin after preparation."));return 1;}
    private static int invite(ServerPlayer p,ServerPlayer target){var g=memberGate(p);if(g==null||!p.getUUID().equals(g.owner)||g.state!=State.PREPARING||g.wave!=0||g.members.size()+g.invites.size()>=4||target==p||g.simulated){say(p,"Only the gate owner may invite up to three players before wave one.");return 0;}g.invites.add(target.getUUID());data(p.level()).setDirty();say(target,"Gate invitation: "+label(g)+". Stand near the original gate and use /veil gate join "+p.getName().getString());return 1;}
    private static int join(ServerPlayer p,ServerPlayer owner){var g=memberGate(owner);if(g==null||g.state!=State.PREPARING||g.wave!=0||!g.invites.contains(p.getUUID())||g.members.size()>=4||memberGate(p)!=null||p.level().dimension()!=Level.OVERWORLD||p.blockPosition().distSqr(g.origin)>36||p.isCreative()||p.isSpectator())return 0;var room=dungeon(p.level());if(room==null)return 0;g.members.put(p.getUUID(),new Member(p.getUUID()));if(!transfer(p,room,entry(g))){g.members.remove(p.getUUID());return 0;}g.invites.remove(p.getUUID());data(room).setDirty();say(p,label(g));return 1;}
    private static Vec3 entry(Gate g){return Vec3.atBottomCenterOf(g.center().offset(0,2,HALF-3));}
    private static boolean transfer(ServerPlayer p,ServerLevel level,Vec3 at){if(level==null)return false;var pos=BlockPos.containing(at);level.getChunk(pos);if(!level.isInWorldBounds(pos.above())||!level.getWorldBorder().isWithinBounds(pos)||!level.noCollision(p,p.getBoundingBox().move(at.subtract(p.position()))))return false;TRANSFERS.add(p.getUUID());try{boolean ok=p.teleportTo(level,at.x,at.y,at.z,Set.of(),p.getYRot(),p.getXRot(),false);if(ok){p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();}return ok;}finally{TRANSFERS.remove(p.getUUID());}}
    private static Vec3 safeReturn(ServerLevel home,Gate g){var base=g.origin;home.getChunk(base);for(int r=0;r<=5;r++)for(int x=-r;x<=r;x++)for(int z=-r;z<=r;z++){var pos=base.offset(x,0,z);for(int y=-2;y<=4;y++){var q=pos.offset(0,y,0);if(safe(home,q))return Vec3.atBottomCenterOf(q);}}var spawn=home.getRespawnData().pos();home.getChunk(spawn);return Vec3.atBottomCenterOf(spawn.atY(home.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,spawn.getX(),spawn.getZ())));}
    private static boolean safe(ServerLevel l,BlockPos p){return l.isInWorldBounds(p.above())&&l.getBlockState(p).isAir()&&l.getBlockState(p.above()).isAir()&&l.getFluidState(p).isEmpty()&&l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP);}
    private static int exit(ServerPlayer p,boolean force){var g=memberGate(p);if(g==null){if(p.level().dimension()==LEVEL&&force){var h=p.level().getServer().overworld();var pos=h.getRespawnData().pos();return transfer(p,h,Vec3.atBottomCenterOf(pos.above()))?1:0;}say(p,"Not in an active gate.");return 0;}if(!force&&g.variant==Variant.RED&&!g.finished()&&g.state!=State.SECONDARY){say(p,"Red Gate is sealed until victory or defeat.");return 0;}var room=dungeon(p.level());if(room==null)return 0;var home=p.level().getServer().overworld();if(!transfer(p,home,safeReturn(home,g))){say(p,"Return blocked; try again or use /veil gate abort.");return 0;}g.members.get(p.getUUID()).inside=false;var d=data(home);d.setDirty();if(g.members.values().stream().noneMatch(m->m.inside)&&!g.finished()){g.state=State.FAILED;discard(room,g);d.setDirty();}say(p,"Returned from "+label(g)+". Claim earned items in Veil Matrix > Rewards.");return 1;}
    private static int abort(ServerPlayer p){var g=memberGate(p);if(g!=null){g.state=State.FAILED;var room=dungeon(p.level());if(room!=null)discard(room,g);data(p.level()).setDirty();}return exit(p,true);}
    private static int descend(ServerPlayer p){var g=memberGate(p);if(g==null||!authorized(p,g)||g.state!=State.SECONDARY||!p.getUUID().equals(g.owner)){say(p,"The owner can descend after clearing the first dungeon.");return 0;}var room=p.level();g.stage=2;g.wave=0;g.state=State.PREPARING;g.next=now(room)+GateBalance.BETWEEN.get();g.members.values().forEach(m->m.contribution=false);build(room,g);for(var participant:List.copyOf(room.players())){var m=g.members.get(participant.getUUID());if(m!=null&&m.inside&&!transfer(participant,room,entry(g)))m.inside=false;}data(room).setDirty();broadcast(room,g,"Hidden secondary dungeon opened. Stronger enemies await.");return 1;}
    private static int rune(ServerPlayer p,int index){var g=memberGate(p);if(g==null||!authorized(p,g)||g.variant!=Variant.TREASURE||g.puzzle)return 0;if(g.sequence(g.rune)==index){g.rune++;if(g.rune==3){g.puzzle=true;g.next=now(p.level())+GateBalance.BETWEEN.get();broadcast(p.level(),g,"Treasure chamber unlocked.");}else say(p,"Rune accepted ("+g.rune+"/3).");}else{g.rune=0;say(p,"Incorrect rune; sequence reset.");}data(p.level()).setDirty();return 1;}
    private static int next(ServerPlayer p){var g=memberGate(p);if(g==null||!g.simulated||!p.isCreative()||!authorized(p,g))return 0;if(g.state==State.SECONDARY)return descend(p);if(!g.running())return status(p);if(g.variant==Variant.TREASURE)g.puzzle=true;discard(p.level(),g);g.next=now(p.level());data(p.level()).setDirty();say(p,"Simulation only: current wave cleared/skipped.");return 1;}
    static void interact(PlayerInteractEvent.RightClickBlock e){if(!(e.getEntity() instanceof ServerPlayer p))return;if(!p.getMainHandItem().isEmpty()){var gate=nearest(p,6);if(gate!=null&&gate.amonTrial&&e.getPos().distSqr(gate.origin.below())<=2){enter(p);e.setCanceled(true);}return;}var g=memberGate(p);if(g!=null&&authorized(p,g)&&e.getPos().equals(g.center().offset(0,1,HALF-3))){exit(p,false);e.setCanceled(true);return;}
        if(g!=null&&authorized(p,g)&&g.state==State.SECONDARY&&e.getPos().equals(g.center().offset(0,1,-HALF+3))){descend(p);e.setCanceled(true);return;}
        if(g!=null&&authorized(p,g)&&g.variant==Variant.TREASURE&&!g.puzzle){for(int i=0;i<3;i++)if(e.getPos().equals(g.center().offset((i-1)*4,1,-HALF+4))){rune(p,i);e.setCanceled(true);return;}}else if(p.level().dimension()==Level.OVERWORLD){var gate=nearest(p,6);if(gate!=null&&e.getPos().distSqr(gate.origin.below())<=2){enter(p);e.setCanceled(true);}}}
    private static void build(ServerLevel room,Gate g){var c=g.center();for(int x=-HALF;x<=HALF;x++)for(int z=-HALF;z<=HALF;z++){var base=c.offset(x,0,z);if(!room.hasChunkAt(base))room.getChunk(base);boolean edge=Math.abs(x)==HALF||Math.abs(z)==HALF;room.setBlockAndUpdate(base,Blocks.BEDROCK.defaultBlockState());room.setBlockAndUpdate(base.above(),(edge?g.env.wall:g.env.floor).defaultBlockState());for(int y=2;y<=10;y++){if(edge)room.setBlockAndUpdate(base.above(y),Blocks.BEDROCK.defaultBlockState());else if(room.getBlockState(base.above(y)).isAir()==false)room.setBlockAndUpdate(base.above(y),Blocks.AIR.defaultBlockState());}room.setBlockAndUpdate(base.above(11),Blocks.BEDROCK.defaultBlockState());}
        for(int x=-HALF+1;x<HALF;x++)for(int y=2;y<=9;y++){room.setBlockAndUpdate(c.offset(x,y,-HALF+1),g.env.wall.defaultBlockState());room.setBlockAndUpdate(c.offset(x,y,HALF-1),g.env.wall.defaultBlockState());room.setBlockAndUpdate(c.offset(-HALF+1,y,x),g.env.wall.defaultBlockState());room.setBlockAndUpdate(c.offset(HALF-1,y,x),g.env.wall.defaultBlockState());}
        for(int x:new int[]{-12,12})for(int z:new int[]{-12,12})for(int y=2;y<=7;y++)room.setBlockAndUpdate(c.offset(x,y,z),(y==7?Blocks.SEA_LANTERN:g.env.wall).defaultBlockState());
        for(int x=-10;x<=10;x+=5)for(int z=-10;z<=10;z+=5)room.setBlockAndUpdate(c.offset(x,10,z),Blocks.SEA_LANTERN.defaultBlockState());
        switch(g.env){
            case FORGOTTEN_RUINS -> {for(int x:new int[]{-6,6})for(int z:new int[]{-5,5})for(int y=2;y<=4;y++)room.setBlockAndUpdate(c.offset(x,y,z),g.env.wall.defaultBlockState());}
            case HOLLOW_WASTELAND -> {for(int x:new int[]{-6,6})for(int z=-5;z<=5;z+=5)room.setBlockAndUpdate(c.offset(x,2,z),Blocks.SMOOTH_SANDSTONE.defaultBlockState());}
            case EXTRATERRESTRIAL_FRONTIER -> {for(int x:new int[]{-7,7})for(int z:new int[]{-4,4}){room.setBlockAndUpdate(c.offset(x,2,z),Blocks.PURPUR_PILLAR.defaultBlockState());room.setBlockAndUpdate(c.offset(x,3,z),Blocks.END_ROD.defaultBlockState());}}
            case CURSED_SANCTUARY -> {for(int x=-6;x<=6;x++)room.setBlockAndUpdate(c.offset(x,1,-5),Blocks.RED_NETHER_BRICKS.defaultBlockState());}
            case ELEMENTAL_ABYSS -> {for(int x:new int[]{-5,5})for(int z=-5;z<=5;z++)room.setBlockAndUpdate(c.offset(x,1,z),BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("orange_terracotta")).defaultBlockState());}
            case SHADOW_CITADEL -> {for(int x:new int[]{-6,6})for(int z:new int[]{-4,4})for(int y=2;y<=5;y++)room.setBlockAndUpdate(c.offset(x,y,z),Blocks.POLISHED_DEEPSLATE.defaultBlockState());}
            case CELESTIAL_DOMAIN -> {for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)if(Math.abs(x)==6||Math.abs(z)==6)room.setBlockAndUpdate(c.offset(x,1,z),Blocks.SEA_LANTERN.defaultBlockState());}
            case FRACTURED_REALITY -> {for(int x=-7;x<=7;x++)room.setBlockAndUpdate(c.offset(x,1,x),Blocks.CRYING_OBSIDIAN.defaultBlockState());}
        }
        if(g.variant==Variant.TREASURE){Block[] runes={BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("red_concrete")),BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("blue_concrete")),BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("lime_concrete"))};for(int i=0;i<3;i++)room.setBlockAndUpdate(c.offset((i-1)*4,1,-HALF+4),runes[i].defaultBlockState());}
        room.setBlockAndUpdate(c.offset(0,1,HALF-3),Blocks.GOLD_BLOCK.defaultBlockState());
        if(g.variant==Variant.DOUBLE_DUNGEON)room.setBlockAndUpdate(c.offset(0,1,-HALF+3),Blocks.AMETHYST_BLOCK.defaultBlockState());
    }
    private static void cleanup(ServerLevel room,Gate g){if(g.slot<0)return;for(int stage=1;stage<=(g.variant==Variant.DOUBLE_DUNGEON?g.stage:1);stage++){var c=Gate.center(g.slot,stage);for(int x=-HALF;x<=HALF;x++)for(int z=-HALF;z<=HALF;z++){var pos=c.offset(x,0,z);if(!room.hasChunkAt(pos))room.getChunk(pos);for(int y=0;y<=11;y++)if(!room.getBlockState(pos.above(y)).isAir())room.setBlockAndUpdate(pos.above(y),Blocks.AIR.defaultBlockState());}}}
    private static void discard(ServerLevel room,Gate g){clearBar(g);for(var id:List.copyOf(g.alive))if(room.getEntity(id) instanceof Mob mob)mob.discard();g.alive.clear();}
    private static void spawnWave(ServerLevel room,Gate g){boolean boss=g.wave==g.waves();int rank=g.rank.ordinal();int count=boss?1:Math.min(12,3+rank+g.wave+g.stage-1);var c=g.center();var created=new ArrayList<Mob>();for(int i=0;i<count;i++){boolean elite=boss||i%3==2;var type=elite?g.env.elite:g.env.ordinary;var mob=type.create(room,EntitySpawnReason.TRIGGERED);if(mob==null){created.forEach(Entity::discard);g.state=State.FAILED;g.alive.clear();return;}double angle=i*Math.TAU/count;var pos=c.offset((int)Math.round(Math.cos(angle)*(boss?0:9)),2,(int)Math.round(Math.sin(angle)*(boss?0:9)));mob.snapTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);mob.getPersistentData().putString(MOB,g.id.toString());mob.getPersistentData().putBoolean(BOSS,boss);mob.setCustomName(Component.literal((boss?"Gate Sovereign":elite?"Gate Elite":"Gate Guardian")+" · "+g.rank));mob.setPersistenceRequired();double health=(boss?80+rank*55:20+rank*12+g.wave*4)*(g.stage==2?1.45:1)*GateBalance.HEALTH.get();var a=mob.getAttribute(Attributes.MAX_HEALTH);if(a!=null)a.setBaseValue(health);mob.setHealth(mob.getMaxHealth());a=mob.getAttribute(Attributes.ATTACK_DAMAGE);if(a!=null)a.setBaseValue((boss?7+rank*3:3+rank)*GateBalance.DAMAGE.get());if(mob.getType()==EntityTypes.SKELETON||mob.getType()==EntityTypes.STRAY)mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.BOW));if(mob.getType()==EntityTypes.WITHER_SKELETON)mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STONE_SWORD));if(!room.addFreshEntity(mob)){mob.discard();created.forEach(Entity::discard);g.alive.clear();g.state=State.FAILED;return;}created.add(mob);g.alive.add(mob.getUUID());}broadcast(room,g,boss?"Boss wave!":"Wave "+g.wave+"/"+g.waves());}
    private static void complete(ServerLevel room,Gate g,Ledger d){clearBar(g);if(!g.simulated){double[] rates={.02,.04,.07,.10,.15,.20};double mult=switch(g.variant){case RED,UNSTABLE->1.25;case TREASURE->1.5;case DOUBLE_DUNGEON->g.stage==2?1.5:1;default->1;};for(var m:g.members.values())if(m.inside&&m.contribution){double chance=rates[g.rank.ordinal()]*mult;Random rng=new Random(g.id.getMostSignificantBits()^g.id.getLeastSignificantBits()^m.id.getMostSignificantBits()^m.id.getLeastSignificantBits()^g.stage);String a=rng.nextDouble()<chance?g.env.first:"",b=rng.nextDouble()<chance?g.env.second:"";d.rewards.add(new Reward(m.id,g.id,g.stage,a,b,2+3*g.rank.ordinal()+g.stage));}}
        g.state=g.variant==Variant.DOUBLE_DUNGEON&&g.stage==1?State.SECONDARY:State.CLEARED;d.setDirty();if(!g.simulated)for(var participant:List.copyOf(room.players()))queueRewards(participant);broadcast(room,g,g.state==State.SECONDARY?"First dungeon cleared! Owner: /veil gate descend. You may claim and exit instead.":"Gate cleared. Claim rewards in Veil Matrix > Rewards, then /veil gate exit."+(g.simulated?" Simulation grants no rewards.":""));}
    static void queueRewards(ServerPlayer p){ if(!p.isCreative()&&!p.isSpectator()) enqueue(p); }
    private static int claim(ServerPlayer p){ if(p.isCreative()||p.isSpectator())return 0;int n=enqueue(p);say(p,"Claim earned items in Veil Matrix > Rewards.");return n; }
    private static int enqueue(ServerPlayer p){var d=data(p.level());var list=d.rewards.stream().filter(r->r.player.equals(p.getUUID())).toList();var extras=ExtrasData.get(p);var claims=extras.getCompoundOrEmpty("gate_claims");
        for(var r:list){String tx=r.gate+"/"+r.stage;if(!claims.getBooleanOr(tx,false)){
            var items=new ArrayList<ItemStack>();items.add(new ItemStack(Items.EMERALD,r.emeralds));for(String id:List.of(r.a,r.b))if(!id.isEmpty()){var item=BuiltInRegistries.ITEM.getValue(MaxMod.id(id));var stack=new ItemStack(item);if(!stack.isEmpty())items.add(stack);}
            MatrixStorage.rewardOnce(p,"gate/"+tx,items);}
            d.rewards.remove(r);d.setDirty();}return list.size();}
    static ItemStack treasure(ServerPlayer p){var ids=new ArrayList<String>();for(var e:Environment.values()){ids.add(e.first);ids.add(e.second);}for(String id:List.of("sovereign_horn_fragment","divine_earrings","monarchs_crest","replay_crystal"))ids.add(id);var items=new ArrayList<ItemStack>();for(String id:ids){var stack=new ItemStack(BuiltInRegistries.ITEM.getValue(MaxMod.id(id)));if(!stack.isEmpty()&&(Accessories.accepts(stack)||MatrixStorage.accepts(MatrixStorage.Vault.RELICS,stack)))items.add(stack);}return items.isEmpty()?ItemStack.EMPTY:items.get(p.getRandom().nextInt(items.size()));}
    private static void give(ServerPlayer p,ItemStack stack){if(!p.getInventory().add(stack))p.drop(stack,false);}
    static void tick(ServerLevel level){var home=level.getServer().overworld();if(level!=home)return;var d=data(home);long now=now(home);var room=dungeon(home);if(room==null)return;
        // Saved schedules may predate a config change; never wait longer than the current interval.
        if(d.nextSpawn>now+GateBalance.INTERVAL.get()){d.nextSpawn=now+GateBalance.INTERVAL.get();d.setDirty();}
        if(now>=d.nextSpawn){d.nextSpawn=now+GateBalance.INTERVAL.get();d.setDirty();
            long natural=d.gates.values().stream().filter(g->!g.simulated&&!g.finished()).count();
            if(GateBalance.NATURAL.get()&&natural<GateBalance.LIMIT.get()&&d.gates.size()<100)for(var p:home.players()){
                if(p.isCreative()||p.isSpectator()||!p.isAlive()||memberGate(p)!=null||home.getRandom().nextDouble()>=GateBalance.CHANCE.get())continue;
                if(manifest(home,p,d,now,false))break;
            }
        }
        // Separate non-rewarding preview schedule for solo creative development.
        if(GateBalance.CREATIVE_PREVIEW.get()&&now%GateBalance.PREVIEW_INTERVAL.get()==0&&d.gates.size()<100)for(var p:home.players()){
            if(!p.isCreative()||p.isSpectator()||!p.isAlive()||memberGate(p)!=null||hasPreview(p,d,128))continue;
            if(d.gates.values().stream().filter(g->!g.simulated&&!g.finished()).count()>=GateBalance.LIMIT.get())break;
            if(manifest(home,p,d,now,false))break;
        }
        for(var g:List.copyOf(d.gates.values())){if(g.state==State.OPEN){
            if(g.simulated){g.simulated=false;g.owner=null;g.expires=now+GateBalance.LIFETIME.get();d.setDirty();}if(now>=g.expires){if(g.simulated||g.amonTrial)d.gates.remove(g.id);else {g.state=State.BREACH;g.expires=now+2400;d.breaches++;}d.setDirty();continue;}if(now%10==0&&home.hasChunkAt(g.origin)){var at=Vec3.atBottomCenterOf(g.origin);MagicNetwork.effect(home,MagicNetwork.Effect.GATE_PORTAL,at,at.add(0,3,0),~(g.variant==Variant.RED?0xf1415b:g.env.color),1+g.rank.ordinal()*.12f);}continue;}
            if(g.state==State.BREACH){
                if(now>=g.expires||g.wave>0&&g.alive.isEmpty()){discard(home,g);d.gates.remove(g.id);d.setDirty();continue;}
                if(g.wave==0&&home.hasChunkAt(g.origin)&&home.players().stream().anyMatch(p->p.blockPosition().distSqr(g.origin)<64*64)){
                    breach(home,g);d.setDirty();
                }continue;
            }
            if(g.running()&&g.variant==Variant.UNSTABLE&&now>=g.deadline){g.state=State.FAILED;discard(room,g);d.setDirty();broadcast(room,g,"Unstable gate collapsed.");}
            for(var m:g.members.values())if(m.inside){var p=home.getServer().getPlayerList().getPlayer(m.id);if(p!=null&&p.isAlive()){if(!g.simulated&&p.isCreative()&&p.level()==room){exit(p,true);continue;}if(p.level()==room&&!g.contains(p.position()))transfer(p,room,entry(g));else if(p.level()!=room){m.inside=false;d.setDirty();}}}
            var present=present(room,g);
            if(!present.isEmpty()&&now%10==0){var at=entry(g);MagicNetwork.effect(room,MagicNetwork.Effect.GATE_PORTAL,at,at.add(0,3,0),~(g.variant==Variant.RED&&!g.finished()?0xf1415b:0x70b9e5),1f);
                if(g.state==State.SECONDARY){var hidden=Vec3.atBottomCenterOf(g.center().offset(0,2,-HALF+3));MagicNetwork.effect(room,MagicNetwork.Effect.GATE_PORTAL,hidden,hidden.add(0,3,0),~0xb88af0,1.3f);}}
            if(g.finished()){for(var p:List.copyOf(present))if(g.state==State.FAILED)exit(p,true);if(g.members.values().stream().noneMatch(m->m.inside)){discard(room,g);cleanup(room,g);d.gates.remove(g.id);d.setDirty();}continue;}
            if(g.members.values().stream().noneMatch(m->m.inside)){g.state=State.FAILED;d.setDirty();continue;}if(present.isEmpty()){clearBar(g);continue;}
            if(now%20==0)for(var p:present){String timer=g.variant==Variant.UNSTABLE?" · "+Math.max(0,(g.deadline-now)/20)+"s":"";p.sendSystemMessage(Component.literal(label(g)+" · wave "+g.wave+"/"+g.waves()+" · "+g.alive.size()+" remaining"+timer),true);}
            if(g.state==State.SECONDARY)continue;if(g.variant==Variant.TREASURE&&!g.puzzle)continue;
            if(g.variant==Variant.UNSTABLE&&now%100==0&&Math.floorMod(now/400,2)==1)for(var p:present)p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS,110,0));
            for(var id:List.copyOf(g.alive))if(room.getEntity(id) instanceof Mob mob){if(!g.contains(mob.position()))mob.snapTo(g.center().getX()+.5,Y+2,g.center().getZ()+.5,0,0);if(now%20==0){var target=present.stream().filter(p->!p.isCreative()&&!p.isSpectator()).min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);if(target!=null)mob.setTarget(target);}if(mob.getPersistentData().getBooleanOr(BOSS,false))bossTick(room,g,mob,present,now);}
            if(!g.alive.isEmpty())continue;if(g.wave>=g.waves()){complete(room,g,d);continue;}if(now<g.next)continue;g.state=State.FIGHTING;g.wave++;g.next=Long.MAX_VALUE;spawnWave(room,g);d.setDirty();
        }
        // Unaffiliated entrants cannot use private dungeon rooms as a transport or storage dimension.
        if(now%20==0)for(var p:List.copyOf(room.players()))if(memberGate(p)==null){var pos=home.getRespawnData().pos();transfer(p,home,Vec3.atBottomCenterOf(pos.above()));}
    }
    private static boolean hasPreview(ServerPlayer p,Ledger d,double radius){
        return d.gates.values().stream().anyMatch(g->g.state==State.OPEN&&(!g.simulated||p.getUUID().equals(g.owner))&&g.origin.distSqr(p.blockPosition())<=radius*radius);
    }
    private static int testManifest(ServerPlayer p){
        if(p.level().dimension()!=Level.OVERWORLD||memberGate(p)!=null){say(p,"Test manifestation in the Overworld, outside a dungeon.");return 0;}
        if(dungeon(p.level())==null){say(p,"Gate dimension is missing. Check the dimension resource files and latest.log.");return 0;}
        var d=data(p.level());if(hasPreview(p,d,128)){say(p,"A portal already exists nearby.");return find(p);}
        if(d.gates.size()>=100||d.gates.values().stream().filter(g->!g.simulated&&!g.finished()).count()>=GateBalance.LIMIT.get()){say(p,"Real gate limit reached.");return 0;}
        if(manifest(p.level(),p,d,now(p.level()),false))return 1;
        say(p,"No suitable loaded surface found in 40 placement attempts. Try a flat open Overworld area.");return 0;
    }
    private static boolean manifest(ServerLevel home,ServerPlayer p,Ledger d,long now,boolean simulated){
        for(int tries=0;tries<40;tries++){
            double a=home.getRandom().nextDouble()*Math.TAU;
            int dist=tries<28?24+home.getRandom().nextInt(33):12+home.getRandom().nextInt(13);
            int x=p.blockPosition().getX()+(int)(Math.cos(a)*dist),z=p.blockPosition().getZ()+(int)(Math.sin(a)*dist);
            var check=new BlockPos(x,p.getBlockY(),z);if(!home.hasChunkAt(check))continue;
            var pos=check.atY(home.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,x,z));
            if(!safe(home,pos)||!home.getWorldBorder().isWithinBounds(pos))continue;
            if(d.gates.values().stream().anyMatch(g->(g.state==State.OPEN||g.state==State.BREACH)&&
                ((!simulated&&!g.simulated&&g.origin.distSqr(pos)<96*96)||g.origin.distSqr(pos)<12*12)))continue;
            int roll=home.getRandom().nextInt(1000);Rank rank=roll<420?Rank.D:roll<710?Rank.C:roll<880?Rank.B:roll<960?Rank.A:roll<993?Rank.S:Rank.SS;
            int v=home.getRandom().nextInt(100);Variant variant=v<72?Variant.STANDARD:v<81?Variant.RED:v<89?Variant.DOUBLE_DUNGEON:v<95?Variant.TREASURE:Variant.UNSTABLE;
            var env=Environment.values()[home.getRandom().nextInt(Environment.values().length)];
            var g=new Gate(UUID.randomUUID(),rank,env,variant,pos,simulated,now,now+(simulated?12000:GateBalance.LIFETIME.get()));
            if(simulated)g.owner=p.getUUID();d.gates.put(g.id,g);d.setDirty();
            say(p,(simulated?"Simulated gate manifested":"Dimensional gate manifested")+" at "+pos.getX()+", "+pos.getY()+", "+pos.getZ()+" · "+label(g)+" · /veil gate find");
            return true;
        }return false;
    }
    private static void breach(ServerLevel home,Gate g){
        g.wave=1;int count=3+g.rank.ordinal();for(int i=0;i<count;i++){
            double angle=i*Math.TAU/count;var pos=g.origin.offset((int)Math.round(Math.cos(angle)*5),0,(int)Math.round(Math.sin(angle)*5));
            if(!home.hasChunkAt(pos))continue;pos=pos.atY(home.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,pos.getX(),pos.getZ()));if(!safe(home,pos))continue;
            var mob=g.env.ordinary.create(home,EntitySpawnReason.TRIGGERED);if(mob==null)continue;
            mob.snapTo(pos.getX()+.5,pos.getY(),pos.getZ()+.5,0,0);mob.setPersistenceRequired();mob.getPersistentData().putString(MOB,g.id.toString());mob.setCustomName(Component.literal("Dungeon Break · "+g.rank));if(home.addFreshEntity(mob))g.alive.add(mob.getUUID());else mob.discard();
        }
        for(var p:home.players())if(p.blockPosition().distSqr(g.origin)<96*96)say(p,"Dungeon Break! Defeat the escaped guardians before the breach dissipates.");
    }
    private static Gate mobGate(Entity entity){if(!(entity.level() instanceof ServerLevel level)||!entity.getPersistentData().contains(MOB))return null;try{return data(level).gates.get(UUID.fromString(entity.getPersistentData().getStringOr(MOB,"")));}catch(IllegalArgumentException e){return null;}}
    static boolean hostile(LivingEntity a,LivingEntity b){if(a instanceof Mob&&b instanceof ServerPlayer p){var g=mobGate(a);return g!=null&&(g.running()&&authorized(p,g)||g.state==State.BREACH&&p.level().dimension()==Level.OVERWORLD&&p.blockPosition().distSqr(g.origin)<96*96);}return false;}
    private static void clearBar(Gate g){var bar=BARS.remove(g.id);if(bar!=null)for(var p:List.copyOf(bar.getPlayers()))bar.removePlayer(p);}
    private static void bossTick(ServerLevel room,Gate g,Mob mob,List<ServerPlayer> present,long now){
        if(now%10==0){var bar=BARS.computeIfAbsent(g.id,id->new net.minecraft.server.level.ServerBossEvent(UUID.randomUUID(),Component.literal("Gate Sovereign · "+g.rank),net.minecraft.world.BossEvent.BossBarColor.PURPLE,net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS));bar.setProgress(mob.getHealth()/mob.getMaxHealth());for(var p:List.copyOf(bar.getPlayers()))if(!present.contains(p))bar.removePlayer(p);for(var p:present)bar.addPlayer(p);}
        if(CombatClashes.busy(mob))return;var data=mob.getPersistentData();long release=data.getLongOr("gate_release",0);if(release>0){if(now<release)return;data.putLong("gate_release",0);Vec3 start=mob.getEyePosition(),end=new Vec3(data.getDoubleOr("gate_x",start.x),data.getDoubleOr("gate_y",start.y),data.getDoubleOr("gate_z",start.z));float power=(float)((8+g.rank.ordinal()*4)*(g.stage==2?1.4:1)*GateBalance.DAMAGE.get());CombatClashes.submit(mob,Spell.CERO,CombatInteractions.Delivery.BEAM,CombatInteractions.Material.HOLLOW,start,end,1,power,true,()->{if(!g.running()||!mob.isAlive())return;Vec3 tip=CombatInteractions.lineLimit(room,mob,start,end);MagicNetwork.effect(room,MagicNetwork.Effect.CERO,start,tip,-1,1.5f);for(var p:present(room,g))if(!p.isCreative()&&!p.isSpectator()&&p.getBoundingBox().inflate(.8).clip(start,tip).isPresent()&&!ExpansionMagic.shielded(room,mob,start,p))p.hurtServer(room,room.damageSources().mobAttack(mob),power);});return;}
        if(now<data.getLongOr("gate_next",0))return;var target=present.stream().filter(p->!p.isSpectator()&&mob.hasLineOfSight(p)).min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);if(target==null)return;Vec3 aim=target.getEyePosition();data.putDouble("gate_x",aim.x);data.putDouble("gate_y",aim.y);data.putDouble("gate_z",aim.z);data.putLong("gate_release",now+24);data.putLong("gate_next",now+(mob.getHealth()<mob.getMaxHealth()*.5?85:140));MagicNetwork.effect(room,MagicNetwork.Effect.BOSS_WARNING,mob.getEyePosition(),aim,mob.getId(),1);mob.getNavigation().stop();}
    static void protect(LivingIncomingDamageEvent e){if(e.getEntity() instanceof ServerPlayer target&&e.getSource().getEntity() instanceof ServerPlayer source&&sameParty(source,target)){e.setCanceled(true);return;}if(e.getEntity().getPersistentData().contains(MOB)){var g=mobGate(e.getEntity());if(g==null){e.setCanceled(true);return;}if(g.state==State.BREACH&&e.getEntity().level().dimension()==Level.OVERWORLD){return;}if(!(e.getSource().getEntity() instanceof ServerPlayer p)||!hostile(e.getEntity(),p)||(!g.simulated&&p.isCreative()))e.setCanceled(true);}else if(e.getSource().getEntity() instanceof Mob mob&&mob.getPersistentData().contains(MOB)){var g=mobGate(mob);if(!(e.getEntity() instanceof ServerPlayer p)||g==null||!hostile(mob,p))e.setCanceled(true);}}
    static void contributed(LivingDamageEvent.Post e){if(e.getInflictedDamage()<=0||!(e.getSource().getEntity() instanceof ServerPlayer p))return;var g=mobGate(e.getEntity());if(g!=null&&g.running()&&authorized(p,g)){g.members.get(p.getUUID()).contribution=true;data(p.level()).setDirty();}}
    static void death(LivingDeathEvent e){if(e.isCanceled())return;if(e.getEntity() instanceof ServerPlayer p){var g=memberGate(p);if(g!=null){g.members.get(p.getUUID()).inside=false;data(p.level()).setDirty();}return;}var g=mobGate(e.getEntity());if(g!=null&&g.alive.remove(e.getEntity().getUUID())&&e.getEntity().level() instanceof ServerLevel l){if(g.alive.isEmpty()){clearBar(g);g.next=now(l)+GateBalance.BETWEEN.get();}data(l).setDirty();}}
    static void drops(LivingDropsEvent e){if(e.getEntity().getPersistentData().contains(MOB))e.setCanceled(true);}
    static void experience(LivingExperienceDropEvent e){if(e.getEntity().getPersistentData().contains(MOB))e.setDroppedExperience(0);}
    static void protectBreak(BreakBlockEvent e){if(e.getLevel() instanceof ServerLevel l&&l.dimension()==LEVEL)e.setCanceled(true);}
    static void protectPlace(BlockEvent.EntityPlaceEvent e){if(e.getLevel() instanceof ServerLevel l&&l.dimension()==LEVEL)e.setCanceled(true);}
    static void travel(EntityTravelToDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p){if(p.level().dimension()==LEVEL&&!TRANSFERS.contains(p.getUUID()))e.setCanceled(true);}else if(e.getEntity().level().dimension()==LEVEL)e.setCanceled(true);}
    static void teleport(net.neoforged.neoforge.event.entity.EntityTeleportEvent e){
        if(!(e.getEntity().level() instanceof ServerLevel l))return;
        ServerLevel to=e.getTargetLevel();boolean changes=to!=null&&to!=l;
        if(e.getEntity() instanceof ServerPlayer p){
            if(TRANSFERS.contains(p.getUUID()))return;
            if(changes&&(l.dimension()==LEVEL||to.dimension()==LEVEL)){e.setCanceled(true);return;}
            if(l.dimension()==LEVEL){var g=memberGate(p);if(g==null||!g.contains(e.getTarget()))e.setCanceled(true);}
        }else if(changes&&(l.dimension()==LEVEL||to.dimension()==LEVEL))e.setCanceled(true);
    }
    static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload e){if(e.getLevel() instanceof ServerLevel l&&l.dimension()==LEVEL){for(var bar:BARS.values())for(var p:List.copyOf(bar.getPlayers()))bar.removePlayer(p);BARS.clear();}}
    static void orphan(net.neoforged.neoforge.event.tick.EntityTickEvent.Post e){if(e.getEntity() instanceof Mob m&&m.getPersistentData().contains(MOB)&&m.level() instanceof ServerLevel l&&l.getGameTime()%40==0){var g=mobGate(m);if(g==null||(!g.running()&&g.state!=State.BREACH)||!g.alive.contains(m.getUUID()))m.discard();}}
}

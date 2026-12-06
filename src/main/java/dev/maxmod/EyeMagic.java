package dev.maxmod;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class EyeMagic {
    static final ResourceKey<Level> KAMUI = ResourceKey.create(Registries.DIMENSION, MaxMod.id("kamui"));
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();
    private static final Map<LivingEntity, Visitor> VISITORS = new WeakHashMap<>();
    private static final Map<LivingEntity, FallingPhase> DROPS = new WeakHashMap<>();
    private static final String NINJA = "VeilBoundRogueNinja";
    private static final String VERSION = "sharingan_overhaul_version";
    private static final String STAGE = "susanoo_unlocked_stage";
    private static final String PENDING = "susanoo_pending_encounter";
    private static final String ACTIVE = "susanoo_encounter_uuid";
    private static final String OWNER = "susanoo_encounter_owner";
    private static final net.minecraft.resources.Identifier SPEED_ID = MaxMod.id("susanoo_ground_speed");
    private static final Map<ServerPlayer, Long> LAST_PROGRESS_TICK = new WeakHashMap<>();
    private static final String RETURN = "kamui_return";
    private static final int ROOM_Y = 96;
    private static final int ROOM_SPACE = 96;
    private static final int ROOM_OFFSET = 1024;
    private static final SavedDataType<Rooms> ROOMS = new SavedDataType<>(MaxMod.id("kamui_rooms"), Rooms::new,
            CompoundTag.CODEC.xmap(Rooms::load, Rooms::save));

    private static final class State {
        ServerLevel level;
        long phase, form, strike, slamAt;
        int stage;
        boolean grantedFlight, coreFlight, previousFlying;
        Vec3 coreReturn;
        boolean alternateArm, pendingSlam;
        Vec3 slamDirection;
        boolean originalCollision, phased;
        Vec3 lastSafe;
        long targetCast;
    }

    private static final class Rooms extends SavedData {
        int next;

        static Rooms load(CompoundTag tag) {
            var rooms = new Rooms();
            rooms.next = Math.max(0, tag.getIntOr("next", 0));
            return rooms;
        }

        CompoundTag save() {
            var tag = new CompoundTag();
            tag.putInt("next", next);
            return tag;
        }
    }

    private record Visitor(ServerLevel level, Vec3 position, long until) {}
    private record FallingPhase(LivingEntity caster, ServerLevel level, Vec3 origin, long until, boolean collision) {}
    private EyeMagic() {}

    static boolean manifested(ServerPlayer p){var state=STATES.get(p);return state!=null&&state.form>p.level().getGameTime();}
    static boolean learned(ServerPlayer player) { return ExtrasData.get(player).getBooleanOr("sharingan", false); }

    static boolean implant(ServerPlayer player) {
        if (learned(player)||!StarterQuest.curseAccess(player)) return false;
        var data = ExtrasData.get(player);
        data.putInt(VERSION, 1);
        data.putBoolean("sharingan", true);
        Spellbook.sync(player);
        player.sendSystemMessage(Component.literal("Sharingan awakened. Intangibility is available in the Veil Matrix."));
        return true;
    }

    // Legacy implantation unlocked all three abilities. Preserve them, and the original Stage II form.
    // Kamui changes from use credits to seconds: preserve rank and fractional progress in that rank.
    static void migrate(ServerPlayer player, CompoundTag book) {
        var data = ExtrasData.get(player);
        if (!learned(player) || data.getIntOr(VERSION, 0) >= 1) return;
        var mastery = book.getCompoundOrEmpty("mastery");
        int old = Math.max(0, mastery.getIntOr(Spell.KAMUI.id, 0));
        boolean oldSusanoo = mastery.getIntOr(Spell.INTANGIBILITY.id,0)>=120
                && (old>=540 || Spellbook.knows(player,Spell.RIFT_PIN) && Spellbook.rank(player,Spell.RIFT_PIN)==3);
        oldSusanoo |= mastery.getIntOr(Spell.SUSANO_FORM.id,0)>0;
        data.putBoolean("sharingan_phase_unlocked",true);
        data.putBoolean("sharingan_kamui_unlocked",true);
        if(oldSusanoo) data.putInt(STAGE,Math.max(2,data.getIntOr(STAGE,0)));
        int[] previous={0,90,270,540,648};
        var ranks=SharinganBalance.kamuiRanks();
        int[] next={0,ranks.m2(),ranks.m3(),ranks.m4(),ranks.m5()};
        int rank=0; while(rank<4 && old>=previous[rank+1]) rank++;
        int converted=rank==4?next[4]:next[rank]+(int)((long)(old-previous[rank])*(next[rank+1]-next[rank])/(previous[rank+1]-previous[rank]));
        mastery.putInt(Spell.KAMUI.id,converted);book.put("mastery",mastery);
        data.putInt(VERSION,1);
    }

    static void debugUnlock(ServerPlayer player){
        var data=ExtrasData.get(player); data.putBoolean("sharingan",true);data.putInt(VERSION,1);
        data.putBoolean("sharingan_phase_unlocked",true);data.putBoolean("sharingan_kamui_unlocked",true);
        data.putInt(STAGE,5); cancelEncounter(player,false);
    }
    static int rank(ServerPlayer player, Spell spell){return spell.disciplineMasteryRank(Spellbook.masteryCredits(player,spell));}
    static int unlocked(ServerPlayer player){return Math.clamp(ExtrasData.get(player).getIntOr(STAGE,0),0,5);}
    static boolean knows(ServerPlayer player, Spell spell) {
        if (!learned(player)) return false;
        migrate(player,Spellbook.data(player));
        var data=ExtrasData.get(player);
        return switch(spell){
            case INTANGIBILITY -> true;
            case PHASE_DROP -> data.getBooleanOr("sharingan_phase_unlocked",false) || rank(player,Spell.INTANGIBILITY)>=2;
            case KAMUI -> data.getBooleanOr("sharingan_kamui_unlocked",false) || knows(player,Spell.PHASE_DROP)&&rank(player,Spell.PHASE_DROP)>=2;
            case SUSANO_FORM -> unlocked(player)>0;
            default -> false;
        };
    }
    static void updateUnlocks(ServerPlayer player, CompoundTag book){
        if(!learned(player))return;
        migrate(player,book); var data=ExtrasData.get(player);
        if(knows(player,Spell.PHASE_DROP)&&!data.getBooleanOr("sharingan_phase_unlocked",false)){
            data.putBoolean("sharingan_phase_unlocked",true); tell(player,"Phase Drop unlocked.");
        }
        if(knows(player,Spell.KAMUI)&&!data.getBooleanOr("sharingan_kamui_unlocked",false)){
            data.putBoolean("sharingan_kamui_unlocked",true);tell(player,"Kamui unlocked.");
        }
        int stage=unlocked(player), rank=rank(player,Spell.SUSANO_FORM);
        if(stage>=3&&rank>=4&&stage<4){data.putInt(STAGE,4);tell(player,"Armored Susanoo (Stage IV) unlocked.");}
        if(unlocked(player)>=4&&rank>=5&&unlocked(player)<5){data.putInt(STAGE,5);tell(player,"Perfect Susanoo (Stage V) unlocked.");}
        if(data.getIntOr(PENDING,0)==0 && player.isAlive()&&!player.isCreative()&&!player.isSpectator()){
            int required=stage==0&&knows(player,Spell.KAMUI)&&rank(player,Spell.KAMUI)>=2?1:
                    stage==1&&rank>=2?2:stage==2&&rank>=3?3:0;
            if(required>0){data.putInt(PENDING,required);sync(player);tell(player,"Sharingan encounter "+required+" pending. Find safe open ground.");}
        }
    }
    static int masteryCap(ServerPlayer player, Spell spell){
        if(spell!=Spell.SUSANO_FORM)return spell.perfectedGoal();
        return switch(unlocked(player)){
            case 0,1 -> spell.masteryMilestone(0);
            case 2 -> spell.masteryMilestone(spell.masteryMilestone(0));
            default -> spell.perfectedGoal();
        };
    }
    static void sync(ServerPlayer player){
        var data=ExtrasData.get(player);var state=STATES.get(player);
        int active=state!=null&&state.form>player.level().getGameTime()?state.stage:0;
        PacketDistributor.sendToPlayer(player,new MagicNetwork.SharinganStatus(unlocked(player),active,data.getIntOr(PENDING,0),!data.getStringOr(ACTIVE,"").isEmpty()));
    }
    private static void tell(ServerPlayer player,String message){player.sendSystemMessage(Component.literal(message),true);}

    static void progressionTick(ServerPlayer player){
        if(!learned(player)||!player.isAlive()||player.isCreative()||player.isSpectator())return;
        long now=player.level().getServer().overworld().getGameTime();
        if(java.util.Objects.equals(LAST_PROGRESS_TICK.put(player,now),now))return;
        var data=ExtrasData.get(player);
        migrate(player,Spellbook.data(player));
        if(knows(player,Spell.KAMUI)&&player.level().dimension()==KAMUI && !TemporalMagic.frozen(player)
                && !Fullbring.sealed(player)&&!CurtainVeils.noMagic(player)&&!TrainingDummy.practicing(player)
                && data.getCompoundOrEmpty(RETURN).getLongOr("expires",0)==Long.MAX_VALUE){
            int fraction=data.getIntOr("kamui_mastery_ticks",0)+1;
            if(fraction>=20){fraction=0;Spellbook.passiveCredit(player,Spell.KAMUI,1,now%100==0);}
            data.putInt("kamui_mastery_ticks",fraction);
        }
        if(now%20!=0)return;
        updateUnlocks(player,Spellbook.data(player));
        int pending=data.getIntOr(PENDING,0);
        if(pending<1||pending>3)return;
        if(pending!=unlocked(player)+1){cancelEncounter(player,false);return;}
        var level=player.level();
        String active=data.getStringOr(ACTIVE,"");
        if(!active.isEmpty()){
            Entity entity=null;
            try{entity=findEncounterEntity(level, java.util.UUID.fromString(active));}catch(IllegalArgumentException ignored){}
            if(entity instanceof RogueNinja ninja&&ninja.isAlive()&&ninja.level()==level&&ninja.distanceToSqr(player)<48*48)return;
            if(entity instanceof RogueNinja ninja)ninja.discard();
            data.remove(ACTIVE);sync(player);
        }
        if(level.dimension()!=Level.OVERWORLD||!player.onGround()||player.isPassenger()||player.isInWater()
                ||level.getDifficulty()==net.minecraft.world.Difficulty.PEACEFUL||CurtainVeils.noMagic(player)||Fullbring.sealed(player)||TemporalMagic.locked(player))return;
        var ninja=MaxMod.ROGUE_NINJA.get().create(level,EntitySpawnReason.TRIGGERED);
        if(ninja==null)return;
        boolean found=false;
        for(int i=0;i<12&&!found;i++){
            Vec3 point=player.position().add(Vec3.directionFromRotation(0,player.getYRot()+i*30).scale(7));
            BlockPos feet=BlockPos.containing(point);
            if(!level.isInWorldBounds(feet.above())||!level.hasChunkAt(feet)||!level.mayInteract(player,feet)
                    ||!level.getWorldBorder().isWithinBounds(feet)||!level.getFluidState(feet).isEmpty()
                    ||CurtainVeils.noMagic(level,point)||CurtainVeils.deniesMovement(level,player.position(),point)
                    ||!level.getBlockState(feet.below()).isFaceSturdy(level,feet.below(),net.minecraft.core.Direction.UP))continue;
            ninja.snapTo(feet.getX()+.5,feet.getY(),feet.getZ()+.5,player.getYRot()+180,0);
            found=level.noCollision(ninja)&&player.hasLineOfSight(ninja);
        }
        if(!found)return;
        ninja.prepare(pending,player);
        if(!level.addFreshEntity(ninja))return;
        data.putString(ACTIVE,ninja.getStringUUID());ninja.setTarget(player);sync(player);
        tell(player,"Sharingan encounter "+pending+" has begun.");
    }
    static ServerPlayer encounterOwner(RogueNinja ninja){
        if(!(ninja.level() instanceof ServerLevel level))return null;
        try{
            var owner=level.getServer().getPlayerList().getPlayer(java.util.UUID.fromString(ninja.getPersistentData().getStringOr(OWNER,"")));
            if(owner==null||owner.level()!=level||!owner.isAlive()||!ExtrasData.get(owner).getStringOr(ACTIVE,"").equals(ninja.getStringUUID()))return null;
            return owner;
        }catch(IllegalArgumentException ignored){return null;}
    }
    static void markOwner(RogueNinja ninja,ServerPlayer player){ninja.getPersistentData().putString(OWNER,player.getStringUUID());}
    // Entity UUID lookup belongs to ServerLevel, not MinecraftServer.
    private static Entity findEncounterEntity(ServerLevel current, java.util.UUID uuid) {
        Entity found = current.getEntity(uuid);
        if (found != null) return found;
        for (ServerLevel other : current.getServer().getAllLevels()) {
            if (other == current) continue;
            found = other.getEntity(uuid);
            if (found != null) return found;
        }
        return null;
    }
    private static void cancelEncounter(ServerPlayer player,boolean requeue){
        var data=ExtrasData.get(player);String active=data.getStringOr(ACTIVE,"");
        data.remove(ACTIVE);
        if(!requeue)data.remove(PENDING);
        if(!active.isEmpty())try{
            if(findEncounterEntity(player.level(), java.util.UUID.fromString(active)) instanceof RogueNinja ninja)ninja.discard();
        }catch(IllegalArgumentException ignored){}
    }
    static void lockEncounterTarget(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event){
        if(event.getEntity() instanceof RogueNinja ninja&&ninja.stage()>0&&event.getNewAboutToBeSetTarget()!=null
                &&event.getNewAboutToBeSetTarget()!=encounterOwner(ninja))event.setCanceled(true);
    }
    static void protectEncounter(LivingIncomingDamageEvent event){
        if(event.getSource().getEntity() instanceof RogueNinja attacker&&attacker.stage()>0&&event.getEntity()!=encounterOwner(attacker)){
            event.setCanceled(true);return;
        }
        if(!(event.getEntity() instanceof RogueNinja ninja))return;
        if(ninja.stage()>0){ServerPlayer owner=encounterOwner(ninja);if(owner==null||event.getSource().getEntity()!=owner){event.setCanceled(true);return;}}
        if(ninja.stage()>0)event.setAmount(event.getAmount()*(1-(float)SharinganBalance.defense(ninja.stage())));
        if(ninja.phasing())event.setCanceled(true);
    }
    static void encounterDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event){
        if(event.isCanceled())return;
        if(event.getEntity() instanceof ServerPlayer player&&learned(player)){
            int pending=ExtrasData.get(player).getIntOr(PENDING,0);
            if(pending>0){
                cancelEncounter(player,false);
                if(pending==1)ExtrasData.get(player).remove("kamui_mastery_ticks");
                Spellbook.adjustMastery(player,pending==1?Spell.KAMUI:Spell.SUSANO_FORM,pending==3?2:1,false);
                tell(player,"Sharingan encounter failed. Mastery reset to the retry threshold.");
            }
            clear(player);
        }else if(event.getEntity() instanceof RogueNinja ninja&&ninja.stage()>0){
            ServerPlayer owner=encounterOwner(ninja);
            if(owner==null||event.getSource().getEntity()!=owner)return;
            var data=ExtrasData.get(owner);
            if(ninja.stage()!=unlocked(owner)+1||data.getIntOr(PENDING,0)!=ninja.stage())return;
            data.remove(ACTIVE);data.remove(PENDING);data.putInt(STAGE,ninja.stage());
            Spellbook.sync(owner);tell(owner,"Susanoo Stage "+ninja.stage()+" permanently unlocked.");
        }
    }
    static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer player){cancelEncounter(player,true);clear(player);LAST_PROGRESS_TICK.remove(player);}
    }
    static void dimensionChanged(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event){
        if(event.getEntity() instanceof ServerPlayer player){cancelEncounter(player,true);clear(player);}
    }

    private static State state(ServerPlayer player) {
        var old = STATES.get(player);
        if (old != null && old.level == player.level()) return old;
        if (old != null) {endForm(player);endPhase(player, old);}
        var value = new State();
        value.level = player.level();
        STATES.put(player, value);
        return value;
    }

    static boolean recast(ServerPlayer player, Spell spell, boolean shift) {
        if (spell == Spell.KAMUI && player.level().dimension() == KAMUI) return leave(player);
        var state = STATES.get(player);
        if (state == null || state.level != player.level()) return false;
        if (spell == Spell.INTANGIBILITY && state.phased) {
            endPhase(player, state);
            return true;
        }
        if (spell == Spell.SUSANO_FORM && state.form > player.level().getGameTime()) {
            if(shift){
                if(state.slamAt!=0){tell(player,"Finish the current Susanoo attack first.");return true;}
                if(state.stage<unlocked(player)){
                    if(state.stage==4 && !enterCore(player,state)){tell(player,"Perfect Susanoo needs clear overhead space.");return true;}
                    state.stage++;applyStage(player,state);guardianStatus(player,0);
                    PacketDistributor.sendToPlayer(player,new MagicNetwork.PhaseStatus(state.phased,state.stage>=2));
                    sync(player);tell(player,"Susanoo Stage "+state.stage+" manifested.");
                }else tell(player,"No further Susanoo evolution unlocked.");
            }else endForm(player);
            return true;
        }
        return false;
    }

    static boolean cast(ServerPlayer player, Spell spell, boolean shift) {
        if (!knows(player, spell)) return false;
        State state = state(player);
        long now = player.level().getGameTime();
        return switch (spell) {
            case INTANGIBILITY -> {
                if (player.isPassenger() || player.isSpectator() || DROPS.containsKey(player) || state.stage == 5) yield false;
                state.phased = true;
                state.phase = now + Spellbook.duration(player, spell, 55);
                state.originalCollision = player.noPhysics;
                state.lastSafe = player.position();
                ((PhasingPlayer) player).veilBound$phase(true);
                swirl(player);
                PacketDistributor.sendToPlayer(player, new MagicNetwork.PhaseStatus(true,state.stage>=2));
                yield true;
            }
            case KAMUI -> {
                if (!sendPlayer(player, false)) yield false;
                yield true;
            }
            case SUSANO_FORM -> {
                if(!shift){tell(player,"Shift-cast to manifest Susanoo.");yield false;}
                AscendedMagic.end(player);
                FireProgression.finishInfernal(player);
                DisciplineAwakening.end(player,null);
                SoulReaperShikai.endBankai(player);
                BloodMagic.end(player);
                HollowMagic.end(player);
                SaiyanMagic.end(player);
                Fullbring.endMantle(player);
                QuincyMagic.endForm(player);
                state.stage=1;
                state.form = now + Spellbook.duration(player, spell, 600);
                applyStage(player,state);
                AccessoryEffects.transformed(player,spell);
                guardianStatus(player, 0);
                PacketDistributor.sendToPlayer(player, new MagicNetwork.PhaseStatus(state.phased, false));
                sync(player);yield true;
            }
            case PHASE_DROP -> drop(player);
            default -> false;
        };
    }

    private static boolean drop(ServerPlayer caster) {
        var target = ElementalMagic.aimed(caster, 12);
        return dropTarget(caster,target);
    }

    static boolean dropFromNinja(RogueNinja caster,LivingEntity target){
        return caster.getTarget()==target&&target instanceof ServerPlayer&&caster.hasLineOfSight(target)&&dropTarget(caster,target);
    }

    private static boolean dropTarget(LivingEntity caster,LivingEntity target){
        if (!(caster.level() instanceof ServerLevel level)||CurtainVeils.noMagic(caster)||target == null||CurtainVeils.noMagic(target) || target.isPassenger() || target.noPhysics || target instanceof TrainingDummy
                || target.getType() == EntityTypes.ENDER_DRAGON || target.getType() == EntityTypes.WITHER
                || target instanceof HollowMob hollow && hollow.kind().boss() || DROPS.containsKey(target)) return false;
        DROPS.put(target, new FallingPhase(caster, level, target.position(),
                level.getGameTime() + (target instanceof ServerPlayer ? 17 : 25), target.noPhysics));
        if (target instanceof ServerPlayer player) {
            ((PhasingPlayer) player).veilBound$phase(true, false);
            PacketDistributor.sendToPlayer(player, new MagicNetwork.PhaseStatus(true, false, false));
        } else target.noPhysics = true;
        target.setDeltaMovement(0, -.52, 0);
        target.setOnGround(false);
        target.hurtMarked = true;
        var at = target.getBoundingBox().getCenter();
        MagicNetwork.effect(level, MagicNetwork.Effect.PHASE_SWIRL, at, at.add(Vec3.directionFromRotation(0, caster.getYRot())), caster.getId(),.78f);
        if (caster instanceof ServerPlayer player && target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, Spell.PHASE_DROP);
        return true;
    }

    static void tickDrops(ServerLevel level) {
        long now = level.getGameTime();
        for (var iterator = DROPS.entrySet().iterator(); iterator.hasNext();) {
            var entry = iterator.next();
            var phase = entry.getValue();
            if (phase.level() != level) continue;
            var target = entry.getKey();
            if (target.level() == level && target.isAlive() && target.getY() >= level.getMinY() + 3
                    && now < phase.until() && phase.caster().isAlive()&&phase.caster().level()==level
                    && (phase.caster() instanceof ServerPlayer caster?AdvancedMagic.canHit(caster,target):phase.caster() instanceof RogueNinja ninja
                    &&ninja.getTarget()==target&&!target.isSpectator()&&!CurtainVeils.noMagic(ninja)&&!CurtainVeils.noMagic(target))) {
                if (TemporalMagic.frozen(target)) continue;
                target.noPhysics = true;
                if (!(target instanceof ServerPlayer)) {
                    target.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(0, -.42, 0));
                }
                target.resetFallDistance();
                continue;
            }
            iterator.remove();
            target.noPhysics = phase.collision();
            if (target.level() == level && target.isAlive() && (target.getY() <= level.getMinY() + 3
                    || level.getBlockCollisions(target, target.getBoundingBox()).iterator().hasNext()))
                target.teleportTo(phase.origin().x, phase.origin().y, phase.origin().z);
            target.resetFallDistance();
            if (target instanceof ServerPlayer player) {
                ((PhasingPlayer) player).veilBound$phase(false);
                var active = STATES.get(player);
                PacketDistributor.sendToPlayer(player, new MagicNetwork.PhaseStatus(false,
                        active != null && active.stage>=2 && active.form > level.getGameTime()));
            }
        }
    }

    static boolean sendTarget(ServerPlayer caster) {
        var state = state(caster);
        long now = caster.level().getGameTime();
        if (!Spellbook.equipped(caster, Spell.KAMUI) || !knows(caster,Spell.KAMUI) || caster.level().dimension() == KAMUI
                || state.targetCast > now || CurtainVeils.noMagic(caster) || TemporalMagic.locked(caster)) return false;
        LivingEntity victim = ElementalMagic.aimed(caster, 12);
        if (victim == null || victim instanceof TrainingDummy || victim instanceof OwnableEntity
                || victim instanceof RogueNinja ninja && ninja.stage()>0
                || victim instanceof HollowMob hollow && hollow.kind().boss()
                || victim.getType() == EntityTypes.ENDER_DRAGON || victim.getType() == EntityTypes.WITHER
                || victim instanceof Mob mob && TrialAltar.trialMob(mob)) return false;
        boolean success;
        if (victim instanceof ServerPlayer player) success = sendPlayer(player, true);
        else {
            ServerLevel destination = caster.level().getServer().getLevel(KAMUI);
            if (destination == null) return false;
            Vec3 room = room(destination, caster);
            Vec3 origin = victim.position();
            ServerLevel source = caster.level();
            var teleported = teleport(victim, destination, room.add(1, 0, 0));
            success = teleported instanceof LivingEntity;
            if (teleported instanceof LivingEntity resident)
                VISITORS.put(resident, new Visitor(source, origin, source.getGameTime() + 1200));
        }
        if (!success) return false;
        state.targetCast = now + Spellbook.cooldown(caster, Spell.KAMUI);
        MagicCasting.playPose(caster, Spell.KAMUI, MagicNetwork.CastPhase.RELEASE);
        return true;
    }

    private static boolean sendPlayer(ServerPlayer player, boolean forced) {
        ServerLevel source = player.level();
        if (source.dimension() == KAMUI || player.isSpectator() || !player.isAlive()) return false;
        ServerLevel destination = source.getServer().getLevel(KAMUI);
        if (destination == null) return false;
        Vec3 at = room(destination, player);
        Vec3 from = player.position();
        var marker = new CompoundTag();
        marker.putString("dimension", source.dimension().identifier().toString());
        marker.putDouble("x", from.x);
        marker.putDouble("y", from.y);
        marker.putDouble("z", from.z);
        marker.putLong("expires", forced ? source.getServer().overworld().getGameTime() + 1200 : Long.MAX_VALUE);
        if (teleport(player, destination, at) == null) return false;
        ExtrasData.get(player).put(RETURN, marker);
        if (forced) player.sendSystemMessage(Component.literal("Kamui pulled you into your pocket. You will return in one minute."));
        return true;
    }

    private static Vec3 room(ServerLevel dimension, ServerPlayer player) {
        var tags = ExtrasData.get(player);
        int index = tags.getIntOr("kamui_room", -1);
        if (index < 0) {
            var rooms = dimension.getDataStorage().computeIfAbsent(ROOMS);
            index = rooms.next++;
            rooms.setDirty();
            tags.putInt("kamui_room", index);
        }
        int x = ROOM_OFFSET + (index % 256) * ROOM_SPACE, z = ROOM_OFFSET + (index / 256) * ROOM_SPACE;
        var center = new BlockPos(x, ROOM_Y, z);
        if (!dimension.getBlockState(center.below()).is(Blocks.SMOOTH_STONE)) {
            for (var position : BlockPos.betweenClosed(center.offset(-6, -1, -6), center.offset(6, -1, 6)))
                dimension.setBlockAndUpdate(position, Blocks.SMOOTH_STONE.defaultBlockState());
        }
        return Vec3.atBottomCenterOf(center);
    }

    private static Entity teleport(LivingEntity entity, ServerLevel destination, Vec3 at) {
        var event = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(entity, destination, at.x, at.y, at.z));
        if (event.isCanceled() || !destination.getWorldBorder().isWithinBounds(BlockPos.containing(event.getTarget()))) return null;
        var source = (ServerLevel) entity.level();
        Vec3 origin = entity.position();
        Entity moved = entity.teleport(new TeleportTransition(destination, event.getTarget(), Vec3.ZERO,
                entity.getYRot(), entity.getXRot(), TeleportTransition.PLACE_PORTAL_TICKET));
        if (moved != null && (source.dimension() == KAMUI || destination.dimension() == KAMUI)) {
            Vec3 before = origin.add(0, entity.getBbHeight() * .76, 0);
            MagicNetwork.effect(source, MagicNetwork.Effect.PHASE_SWIRL, before, before.add(Vec3.directionFromRotation(0, entity.getYRot())), -1, 1);
            Vec3 arrival = moved.position();
            Vec3 after = arrival.add(0, moved.getBbHeight() * .76, 0);
            MagicNetwork.effect(destination, MagicNetwork.Effect.PHASE_SWIRL, after, after.add(Vec3.directionFromRotation(0, moved.getYRot())), -1, -1);
        }
        return moved;
    }

    private static boolean leave(ServerPlayer player) {
        var data = ExtrasData.get(player);
        var marker = data.getCompoundOrEmpty(RETURN);
        var id = Identifier.tryParse(marker.getStringOr("dimension", "minecraft:overworld"));
        var server = player.level().getServer();
        var world = id == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (world == null || world.dimension() == KAMUI) world = server.overworld();
        BlockPos spawn = world.getRespawnData().pos();
        Vec3 at = new Vec3(marker.getDoubleOr("x", spawn.getX() + .5), marker.getDoubleOr("y", spawn.getY() + 1),
                marker.getDoubleOr("z", spawn.getZ() + .5));
        for (int i = 0; i < 8 && !world.noCollision(player, player.getBoundingBox().move(at.subtract(player.position()))); i++)
            at = at.add(0, 1, 0);
        if (!world.noCollision(player, player.getBoundingBox().move(at.subtract(player.position()))))
            at = Vec3.atBottomCenterOf(spawn.above());
        if (teleport(player, world, at) == null) return false;
        data.remove(RETURN);
        return true;
    }

    static void tickPocket(ServerLevel level) {
        if (level.dimension() != KAMUI) return;
        long now = level.getServer().overworld().getGameTime();
        for (var player : java.util.List.copyOf(level.players())) {
            var data = ExtrasData.get(player);
            if (data.getCompoundOrEmpty(RETURN).getLongOr("expires", Long.MAX_VALUE) <= now) {
                leave(player);
                continue;
            }
            Vec3 center = room(level, player), delta = player.position().subtract(center);
            if (Math.abs(delta.x) > 11 || Math.abs(delta.z) > 11 || delta.y < -7 || delta.y > 15) {
                player.teleportTo(center.x, center.y, center.z);
                player.setDeltaMovement(Vec3.ZERO);
                player.resetFallDistance();
            }
        }
        for (var iter = VISITORS.entrySet().iterator(); iter.hasNext();) {
            var entry = iter.next();
            var visitor = entry.getValue();
            var resident = entry.getKey();
            if (!resident.isAlive()) iter.remove();
            else if (resident.level() == level && now >= visitor.until()
                    && teleport(resident, visitor.level(), visitor.position()) != null) iter.remove();
            else if (resident.level() == level && resident.getY() < ROOM_Y - 6) {
                var at = resident.position();
                resident.teleportTo(ROOM_OFFSET + Math.round((at.x - ROOM_OFFSET) / ROOM_SPACE) * ROOM_SPACE + .5, ROOM_Y,
                        ROOM_OFFSET + Math.round((at.z - ROOM_OFFSET) / ROOM_SPACE) * ROOM_SPACE + .5);
                resident.resetFallDistance();
            }
        }
    }

    static void tick(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null) return;
        if (!player.isAlive() || player.isSpectator() || player.level() != state.level || Fullbring.sealed(player)) {
            clear(player);
            return;
        }
        long now = player.level().getGameTime();
        if (state.phased) {
            if (now >= state.phase) endPhase(player, state);
            else {
                player.noPhysics = true;
                if (!player.level().getBlockCollisions(player, player.getBoundingBox()).iterator().hasNext())
                    state.lastSafe = player.position();
                if (now % 6 == 0) state.level.sendParticles(net.minecraft.core.particles.ParticleTypes.REVERSE_PORTAL,
                        player.getX(), player.getY() + 1, player.getZ(), 8, .42, .65, .42, .02);
            }
        }
        if (state.form == 0) return;
        if(state.stage==5){
            if(GravityShrine.restricted(player)||CurtainVeils.noMagic(player)||state.phased||player.isPassenger()
                    || player.isInWater() || ClosedDomains.locked(player)){endForm(player);return;}
            if(!player.getAbilities().mayfly){endForm(player);return;}
            if(!player.getAbilities().flying){player.getAbilities().flying=true;player.onUpdateAbilities();}
            if(!supportCore(player,state)){endForm(player);return;}
            player.resetFallDistance();
        }
        if(now%60==0)guardianStatus(player,0);
        if (now >= state.form) endForm(player);
        else if (state.slamAt != 0 && now >= state.slamAt) {
            state.slamAt = 0;
            if (!CurtainVeils.noMagic(player)) guardianHit(player, state.slamDirection, state.pendingSlam);
        }
    }

    static void swing(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null || state.level != player.level()) return;
        long now = state.level.getGameTime();
        if (state.form <= now || state.stage<2 || state.strike > now || CurtainVeils.noMagic(player) || TemporalMagic.locked(player)) return;
        boolean slam = player.isShiftKeyDown();
        state.strike = now + (slam ? 23 : 12);
        Vec3 from = state.stage==5 && slam ? player.position().add(0,-CORE_HEIGHT+1.5,0) : player.getEyePosition().add(0,-.45,0);
        Vec3 look = state.stage==5 && !slam ? player.getLookAngle() : Vec3.directionFromRotation(0, player.getYRot());
        Vec3 end = AdvancedMagic.traceAttack(player, from, from.add(look.scale(AccessoryRolls.range(player,SharinganBalance.reach(state.stage)))));
        state.alternateArm=!state.alternateArm;
        ElementalMagic.fx(player, MagicNetwork.Effect.SUSANOO, from, end, slam ? 2 : state.stage==3&&state.alternateArm ? 3 : 1);
        MagicCasting.playPose(player, Spell.SUSANO_FORM, slam ? MagicNetwork.CastPhase.SLAM : MagicNetwork.CastPhase.RELEASE);
        state.slamAt=now+(slam?8:7);
        state.pendingSlam=slam;
        state.slamDirection=look;
    }

    private static void guardianHit(ServerPlayer player, Vec3 look, boolean slam) {
        State state=STATES.get(player);if(state==null||state.stage<2)return;
        Vec3 from = state.stage==5 && slam ? player.position().add(0,-CORE_HEIGHT+1.5,0) : player.getEyePosition().add(0,-.45,0);
        double reach=AccessoryRolls.range(player,SharinganBalance.reach(state.stage));
        Vec3 end = AdvancedMagic.traceAttack(player, from, from.add(look.scale(reach)));
        int stage=state.stage;
        CombatClashes.submit(player,Spell.SUSANO_FORM,CombatInteractions.Delivery.MELEE,CombatInteractions.Material.SPIRIT,
                from,end,slam?1.5:.8,(float)((slam?12:8)*SharinganBalance.damage(stage)),!slam,
                ()->guardianRelease(player,look,slam,from,end,reach,stage));
    }
    private static void guardianRelease(ServerPlayer player,Vec3 look,boolean slam,Vec3 from,Vec3 desired,double reach,int stage){
        State state=STATES.get(player);if(state==null||state.stage!=stage||state.form<=player.level().getGameTime())return;
        Vec3 end=AdvancedMagic.traceAttack(player,from,desired);
        if (slam) {
            Vec3 at = AdvancedMagic.traceBlock(player, end, end.add(0, -3.2, 0)).getLocation();
            MagicNetwork.effect(player, MagicNetwork.Effect.SUSANOO_SLAM, at, at.add(0, 1, 0),
                    FormColors.get(player, Spell.SUSANO_FORM));
            player.level().playSound(null, BlockPos.containing(at), net.minecraft.sounds.SoundEvents.ANVIL_LAND,
                    net.minecraft.sounds.SoundSource.PLAYERS, .8f, .62f);
        }
        boolean qualified=false;
        if(state.stage>=4)MagicNetwork.effect(player,MagicNetwork.Effect.HOLLOW_SLASH,from,end,1.4f+state.stage*.4f);
        for (var target : ElementalMagic.victims(player, from, reach+2)) {
            Vec3 delta = target.getBoundingBox().getCenter().subtract(from);
            if (delta.lengthSqr() > from.distanceToSqr(end) || delta.normalize().dot(look) < (slam ? .70 : .49)
                    || !player.hasLineOfSight(target)||ExpansionMagic.shielded(player.level(),player,from,target)) continue;
            if(ElementalMagic.hit(player,target,Spell.SUSANO_FORM,(float)((slam?12:8)*SharinganBalance.damage(state.stage)),false,false,from)){
                qualified|=target instanceof net.minecraft.world.entity.monster.Enemy;
                target.push(look.x*.48,slam?.35:.14,look.z*.48);
            }
        }
        if(qualified)Spellbook.practice(player,Spell.SUSANO_FORM);
    }

    static void defend(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var state = STATES.get(player);
        if (state == null || state.level != player.level()) return;
        if (state.phased) {
            event.setCanceled(true);
        } else if (state.form > player.level().getGameTime()) {
            if(event.isCanceled()||event.getAmount()<=0)return;
            double reduction=SharinganBalance.defense(state.stage);
            if(state.stage>=4&&event.getSource().getEntity()!=null){
                Vec3 delta=event.getSource().getEntity().position().subtract(player.position());
                if(delta.lengthSqr()>.01&&delta.normalize().dot(Vec3.directionFromRotation(0,player.getYRot()))<.25)reduction=SharinganBalance.defense(3);
            }
            event.setAmount(event.getAmount()*(1-(float)reduction));
            if(event.getSource().getEntity() instanceof net.minecraft.world.entity.monster.Enemy)Spellbook.practice(player,Spell.SUSANO_FORM);
            MagicNetwork.effect(player,MagicNetwork.Effect.SUSANOO_SLAM,player.position().add(0,.5,0),player.position().add(0,1.5,0),FormColors.get(player,Spell.SUSANO_FORM));
        }
    }

    private static void swirl(ServerPlayer player) {
        Vec3 at = player.getEyePosition().add(player.getLookAngle().scale(.24));
        MagicNetwork.effect(player, MagicNetwork.Effect.PHASE_SWIRL, at, at.add(Vec3.directionFromRotation(0, player.getYRot())), .60f);
    }

    private static void endPhase(ServerPlayer player, State state) {
        if (!state.phased) return;
        state.phased = false;
        ((PhasingPlayer) player).veilBound$phase(false);
        player.noPhysics = state.originalCollision;
        if (player.level() == state.level && state.lastSafe != null
                && player.level().getBlockCollisions(player, player.getBoundingBox()).iterator().hasNext()) {
            Vec3 safe = state.lastSafe;
            player.teleportTo(safe.x, safe.y, safe.z);
        }
        PacketDistributor.sendToPlayer(player, new MagicNetwork.PhaseStatus(false, state.stage>=2 && state.form > player.level().getGameTime()));
    }

    static void endForm(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null || state.form == 0) return;
        if(state.stage==5) leaveCore(player,state);
        state.form = 0;
        state.stage = 0;
        var speed=player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if(speed!=null)speed.removeModifier(SPEED_ID);
        if(state.grantedFlight){
            var abilities=player.getAbilities();
            abilities.mayfly=player.isCreative()||player.isSpectator();
            if(!abilities.mayfly)abilities.flying=false;
            player.onUpdateAbilities();state.grantedFlight=false;
        }
        ExtrasData.get(player).remove("susanoo_granted_flight");
        state.slamAt = 0;
        guardianStatus(player, -1);
        PacketDistributor.sendToPlayer(player, new MagicNetwork.PhaseStatus(state.phased));
        MagicCasting.playPose(player, Spell.SUSANO_FORM, MagicNetwork.CastPhase.CANCEL);
        sync(player);
    }

    // The core is an actual player position. The avatar is reconstructed below it.
    static final double CORE_HEIGHT=10.2;
    private static boolean enterCore(ServerPlayer player, State state){
        if(GravityShrine.restricted(player) || state.phased || player.isPassenger() || player.isFallFlying() || player.isInWater()
                || TemporalMagic.locked(player) || CurtainVeils.noMagic(player) || ClosedDomains.locked(player)) return false;
        Vec3 start=player.position();
        for(double y=.25;y<=CORE_HEIGHT+.25;y+=.25){
            double offset=Math.min(y,CORE_HEIGHT);
            Vec3 point=start.add(0,offset,0);
            if(!state.level.getWorldBorder().isWithinBounds(BlockPos.containing(point))
                    || point.y+player.getBbHeight()>=state.level.getMaxY()
                    || !state.level.noCollision(player,player.getBoundingBox().move(0,offset,0))
                    || CurtainVeils.noMagic(state.level,point))return false;
        }
        Vec3 target=start.add(0,CORE_HEIGHT,0);
        // Validate before and after the cancellable teleport hook.
        var event=NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player,state.level,target.x,target.y,target.z));
        if(event.isCanceled()||event.getTarget().distanceToSqr(target)>.0001)return false;
        state.coreReturn=start;
        state.previousFlying=player.getAbilities().flying;
        state.coreFlight=true;
        player.teleportTo(target.x,target.y,target.z);
        player.setDeltaMovement(Vec3.ZERO);player.resetFallDistance();
        return true;
    }
    // The avatar has no physical giant entity. Enforce its foot clearance server-side.
    // Approximate the avatar foot footprint conservatively; it is not a full giant collision entity.
    private static boolean supportCore(ServerPlayer player, State state) {
        var box=player.getBoundingBox();
        Vec3 position=player.position();
        double lift=0;
        for(double d=.25; d<=CORE_HEIGHT+.25; d+=.25){
            double down=Math.min(d,CORE_HEIGHT);
            if(state.level.getBlockCollisions(player,box.move(0,-down,0).inflate(2.6,0,2.6)).iterator().hasNext()){
                lift=CORE_HEIGHT-down+.25;
                break;
            }
        }
        if(lift<=0)return true;
        for(double d=.25;d<=lift+.25;d+=.25){
            double up=Math.min(d,lift);
            Vec3 next=position.add(0,up,0);
            if(next.y+player.getBbHeight()>=state.level.getMaxY()||!state.level.hasChunkAt(BlockPos.containing(next))
                    ||!state.level.getWorldBorder().isWithinBounds(BlockPos.containing(next))
                    ||!state.level.noCollision(player,box.move(0,up,0))||CurtainVeils.noMagic(state.level,next))return false;
        }
        Vec3 target=position.add(0,lift,0);
        var event=NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player,state.level,target.x,target.y,target.z));
        if(event.isCanceled()||event.getTarget().distanceToSqr(target)>.0001)return false;
        player.teleportTo(target.x,target.y,target.z);
        Vec3 motion=player.getDeltaMovement();player.setDeltaMovement(motion.x,Math.max(0,motion.y),motion.z);
        player.hurtMarked=true;player.resetFallDistance();
        return true;
    }
    private static void leaveCore(ServerPlayer player, State state){
        if(!state.coreFlight)return;
        state.coreFlight=false;
        if(player.isAlive()&&!player.isSpectator()&&player.level()==state.level){
            Vec3 here=player.position();
            // Descend only along a clear vertical column; do not teleport through a floor.
            Vec3 landing=null;
            for(double down=.25;down<=CORE_HEIGHT+3;down+=.25){
                var box=player.getBoundingBox().move(0,-down,0);
                Vec3 point=here.add(0,-down,0);
                if(!state.level.noCollision(player,box)){
                    if(down>.25)landing=here.add(0,-down+.25,0);
                    break;
                }
                if(!state.level.getWorldBorder().isWithinBounds(BlockPos.containing(point)))break;
            }
            if(landing!=null && state.level.noCollision(player,player.getBoundingBox().move(landing.subtract(here)))
                    && !CurtainVeils.noMagic(state.level,landing)){
                var event=NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player,state.level,landing.x,landing.y,landing.z));
                if(!event.isCanceled()&&event.getTarget().distanceToSqr(landing)<.0001)player.teleportTo(landing.x,landing.y,landing.z);
            }
            player.resetFallDistance();
            // If there is no nearby safe floor (e.g. airborne), descend normally with temporary protection.
            if(!state.previousFlying)player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING,200,0,false,false,false));
        }
        if(!state.previousFlying)player.getAbilities().flying=false;
        player.onUpdateAbilities();
    }
    private static void applyStage(ServerPlayer player,State state){
        var speed=player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if(speed!=null){
            speed.removeModifier(SPEED_ID);
            double modifier=SharinganBalance.speed(state.stage)-1;
            if(modifier!=0)speed.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(SPEED_ID,modifier,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        if(state.stage==5&&!player.getAbilities().mayfly){
            state.grantedFlight=true;ExtrasData.get(player).putBoolean("susanoo_granted_flight",true);
            player.getAbilities().mayfly=true;player.onUpdateAbilities();
        }
        if(state.stage==5&&state.coreFlight){player.getAbilities().flying=true;player.onUpdateAbilities();}
    }
    static void restoreFlight(ServerPlayer player){
        if(!ExtrasData.get(player).getBooleanOr("susanoo_granted_flight",false))return;
        ExtrasData.get(player).remove("susanoo_granted_flight");
        if(!player.isCreative()&&!player.isSpectator()){player.getAbilities().mayfly=false;player.getAbilities().flying=false;player.onUpdateAbilities();}
    }
    private static MagicNetwork.Visual guardianFrame(ServerPlayer player, float scale) {
        var at = player.position();
        if (scale == 0) scale = 10 + (FormColors.get(player, Spell.SUSANO_FORM)+5*(Math.max(1,STATES.get(player).stage)-1)) * 4;
        return new MagicNetwork.Visual(MagicNetwork.Effect.SUSANOO, at,
                at.add(Vec3.directionFromRotation(0, player.getYRot())), player.getId(), scale);
    }

    private static void guardianStatus(ServerPlayer player, float scale) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, guardianFrame(player, scale));
    }

    static void refreshGuardian(ServerPlayer player) {
        var state = STATES.get(player);
        if (state != null && state.level == player.level() && state.form > state.level.getGameTime()) guardianStatus(player, 0);
    }

    static void track(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer viewer) || !(event.getTarget() instanceof ServerPlayer player)) return;
        var state = STATES.get(player);
        if (state != null && state.level == player.level() && state.form > state.level.getGameTime())
            PacketDistributor.sendToPlayer(viewer, guardianFrame(player, 0));
    }

    static void prune(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null) return;
        if (!Spellbook.equipped(player, Spell.INTANGIBILITY)) endPhase(player, state);
        if (!Spellbook.equipped(player, Spell.SUSANO_FORM)) endForm(player);
    }

    static void clear(ServerPlayer player) {
        var state = STATES.get(player);
        if (state == null) return;
        endForm(player);
        endPhase(player, state);
        STATES.remove(player);
    }

    static void spawnNinja(FinalizeSpawnEvent event) {
        Mob mob=event.getEntity();
        if(event.isSpawnCancelled()||event.getSpawnType()!=EntitySpawnReason.NATURAL||!(mob.level() instanceof ServerLevel level)
                ||level.dimension()!=Level.OVERWORLD||mob.getType()!=EntityTypes.ZOMBIE||mob.getRandom().nextInt(95)!=0)return;
        var ninja=MaxMod.ROGUE_NINJA.get().create(level,EntitySpawnReason.TRIGGERED);
        if(ninja==null)return;
        ninja.snapTo(mob.getX(),mob.getY(),mob.getZ(),mob.getYRot(),mob.getXRot());
        ninja.prepare(0,null);
        if(level.noCollision(ninja)&&level.addFreshEntity(ninja))event.setSpawnCancelled(true);
    }
    static void ninjaLoot(LivingDropsEvent event){
        if(!(event.getEntity().level() instanceof ServerLevel level))return;
        if(event.getEntity() instanceof RogueNinja ninja&&ninja.stage()>0){event.setCanceled(true);return;}
        if(!(event.getEntity() instanceof RogueNinja)&&!event.getEntity().getPersistentData().getBooleanOr(NINJA,false))return;
        if(!level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.ENTITY_DROPS)||!(event.getSource().getEntity() instanceof ServerPlayer))return;
        Vec3 at=event.getEntity().position();
        if(event.getDrops().stream().anyMatch(drop->drop.getItem().is(MaxMod.UCHIHA_EYE.get())))return;
        var drop=new net.minecraft.world.entity.item.ItemEntity(level,at.x,at.y,at.z,new ItemStack(MaxMod.UCHIHA_EYE.get()));
        drop.setDefaultPickUpDelay();event.getDrops().add(drop);
    }
}

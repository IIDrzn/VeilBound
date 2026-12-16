package dev.maxmod;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class MagicCasting {
    static final int STEAM_TICKS = 32;
    static final int GRASP_TICKS = 28;
    static final ResourceKey<DamageType> FIRE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("fireball"));
    private static final ResourceKey<DamageType> WATER_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("water_bullet"));
    private static final Map<ServerPlayer, Session> SESSIONS = new WeakHashMap<>();
    private static final Map<ServerLevel, List<Shot>> SHOTS = new WeakHashMap<>();

    private MagicCasting() {}

    private static final class Session {
        PvPBalance.Cast steamBudget, bloodBudget, shotBudget;
        final long[] readyAt = new long[Spell.values().length];
        final java.util.EnumSet<Spell> dashReserves = java.util.EnumSet.noneOf(Spell.class);
        boolean sonidoReserve;
        boolean bankaiStep;
        ServerLevel level;
        Spell pending;
        int remaining;
        long releaseAt;
        long startedAt;
        Vec3 anchor;
        Vec3 purpleAim;
        BlackWhip.Tether whip;
        Vec3 twinAnchor;
        boolean twinAirborne;
        long twinStarted;
        long twinProbeAt;
        LivingEntity grasped;
        boolean updraft;
        long liftAt;
        Vec3 liftOrigin;
        Vec3 afterstep;
        long afterstepUntil;
        boolean alternate;
        boolean hornCero;
        boolean chargedFireball;
        FireProgression.Cast fireball = FireProgression.Cast.NORMAL;
        boolean blackFuga;
        boolean focusedSteam;
        PrimordialTide.Profile waterBarrage = PrimordialTide.Profile.ORDINARY;
        PrimordialTide.Profile steamProfile = PrimordialTide.Profile.ORDINARY;
        int steamDuration;
        boolean sweeping;
        boolean sustainRegular;
        java.util.Set<Integer> sweepHits;
        int sweepTerrain;
        HollowProgression.Profile dobleProfile;
        float dobleYaw;
        int dobleRotation, dobleRecovery;
        java.util.Set<Integer> dobleHits;
    }

    private record Shot(int owner, Spell spell, Vec3 position, Vec3 velocity, int life, boolean charged,
                        FireProgression.Cast heat, float powerScale, CombatInteractions.Budget contact, PvPBalance.Cast pvpBudget,int initialLife) {
        Shot(int owner,Spell spell,Vec3 position,Vec3 velocity,int life,boolean charged,FireProgression.Cast heat,float powerScale,CombatInteractions.Budget contact,PvPBalance.Cast pvpBudget){
            this(owner,spell,position,velocity,life,charged,heat,powerScale,contact,pvpBudget,Math.max(1,life));
        }
        float studioProgress(){return Math.clamp(1-life/(float)initialLife,0,1);}
    }

    static void collectContacts(ServerLevel level, List<CombatInteractions.Contact> contacts) {
        var shots = SHOTS.get(level);
        if (shots == null) return;
        for (Shot shot : shots) {
            // Black Flame retains its existing special behavior until explicitly integrated.
            if (shot.life <= 0 || shot.heat.black() || !(level.getEntity(shot.owner) instanceof ServerPlayer owner)) continue;
            boolean fire = shot.spell == Spell.FIREBALL;
            float scale = (shot.charged ? 1.7f : 1) * (shot.heat.awakened()
                    ? FireBalance.AWAKENED_FIREBALL_SIZE.get().floatValue() : 1) * shot.heat.scale();
            float size = AccessoryRolls.multiplier(owner, AccessoryRolls.Stat.TECHNIQUE_RADIUS);
            float radius = fire ? .24f * scale * size : .15f * size;
            CombatInteractions.register(contacts, shot, shot.contact, owner, shot.spell, shot.position, shot.velocity, radius,
                    () -> CombatInteractions.travelLimit(owner, shot.position, shot.velocity, radius, radius + .5,
                        entity -> entity != owner && entity instanceof LivingEntity living && living.isAlive()
                                && entity.isPickable() && !entity.isSpectator()
                                && CurtainVeils.projectileHit(level, shot.position, living.getBoundingBox().getCenter()) == null
                                && ClosedDomains.barrier(level, shot.position, living.getBoundingBox().getCenter()) == null
                                && !ExpansionMagic.shielded(level, owner, shot.position, living)
                                && (!(entity instanceof ServerPlayer target) || owner.canHarmPlayer(target))));
        }
    }

    static void consumeContacts(ServerLevel level, java.util.Set<Object> consumed) {
        var shots = SHOTS.get(level);
        if (shots != null) shots.removeIf(consumed::contains);
    }

    static void hornCero(ServerPlayer p){
        if(!TrueVastoLorde.active(p)||!Spellbook.knows(p,Spell.CERO)||!CombatControls.valid(p)||CombatControls.guarding(p)
                ||!FightingStyles.canDefend(p)||!relicAvailable(p)||!Fullbring.canCast(p,Spell.CERO)||!p.getMainHandItem().isEmpty()
                ||!p.getOffhandItem().isEmpty()||p.isShiftKeyDown()||p.isPassenger()||CurtainVeils.noMagic(p)||accessoryCooldownRemaining(p,Spell.CERO)>0)return;
        recover(p,Spell.CERO);
        Session s=SESSIONS.get(p);long now=p.level().getGameTime();
        s.pending=Spell.CERO;s.hornCero=true;s.alternate=false;s.sweeping=false;s.startedAt=now;
        s.remaining=AccessoryEffects.windup(p,Spell.CERO,Math.max(12,HollowInstinct.chargeTicks(24,HollowInstinct.cast(p,Spell.CERO))));
        s.releaseAt=now+s.remaining;s.dobleProfile=HollowProgression.Profile.SUPREME;
        // Intrinsic horn cast: no ordinary Cero hand-pose packets.
        Speedster.resetCharge(p);FightingStyles.interrupt(p);
        syncAccessoryCooldown(p,Spell.CERO);
        HuecoMagic.hornCharge(p,0,s.remaining);
        p.level().playSound(null,p.blockPosition(),MaxMod.CERO_CHARGE_SOUND.get(),SoundSource.PLAYERS,1f,.8f);
    }

    static void cast(ServerPlayer player, int slot) {
        cast(player, slot, 0);
    }

    static void cast(ServerPlayer player, int slot, int controls) {
        if(AmonCombat.dismiss(player,Spellbook.bound(player,slot)))return;
        if(AmonCombat.extremeBusy(player))return;
        if(slot==Spell.SLOT_COUNT&&!CombatControls.castingDodge(player))return;
        if(CombatFlow.stunned(player)||!FightingStyles.canDefend(player))return;
        if(CombatControls.guarding(player)&&!HeianSupreme.guardCast(player,Spellbook.bound(player,slot),controls))return;
        if(CombatClashes.input(player,slot))return;
        if (ClosedDomains.locked(player) || BankaiRelics.busy(player) || BloodTechniques.blooming(player)||BloodTechniques.edgePending(player)) return;
        Spell spell = Spellbook.bound(player, slot);
        if(HeavenlyRestriction.active(player)){
            if(HeavenlyRestriction.handles(spell)&&(spell!=Spell.HR_BURST_STEP||slot==Spell.SLOT_COUNT)&&Spellbook.knows(player,spell)&&CombatControls.valid(player)&&relicAvailable(player)
                    &&!CurtainVeils.noMagic(player)&&accessoryCooldownRemaining(player,spell)==0&&FormRecovery.remaining(player,spell)==0&&HeavenlyRestriction.cast(player,spell)){
                recover(player,spell);
                if(spell==Spell.HR_BURST_STEP)sendCooldown(player,spell,accessoryCooldownRemaining(player,spell));
                playPose(player,spell,MagicNetwork.CastPhase.START);
            }
            return;
        }
        if (BankaiRelics.active(player) && spell != null && ((spell.category == Spell.Category.FORMS && spell != Spell.VOLLSTANDIG) || spell == Spell.BANKAI || spell == Spell.MUGETSU)) return;
        if (ClosedDomains.forming(player)) {
            if (ClosedDomains.isDomain(spell)) ClosedDomains.cancel(player, spell);
            return;
        }
        if (GravityMagic.infinity(player)) {
            if (spell == Spell.INFINITY) GravityMagic.recast(player, spell);
            else if (spell != null) player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.maxmod.infinity.no_cast"), true);
            return;
        }
        if ((spell == Spell.THE_WORLD || spell == Spell.TIME_STOP_CONDENSED) && !CurtainVeils.noMagic(player)
                && TemporalMagic.dismiss(player)) return;
        if ((spell == Spell.THE_WORLD || spell == Spell.TIME_STOP_CONDENSED) && TemporalMagic.frozen(player) && !HollowRebirth.entering(player)
                && !CurtainVeils.noMagic(player) && Fullbring.canCast(player, spell)) {
            var counter = SESSIONS.computeIfAbsent(player, ignored -> new Session());
            long now = player.level().getGameTime();
            if ((Spellbook.noCooldowns(player) || counter.readyAt[spell.ordinal()] <= now)
                    && TemporalMagic.cast(player, spell == Spell.TIME_STOP_CONDENSED)) {
                counter.readyAt[spell.ordinal()] = now + Spellbook.cooldown(player, spell);
                playPose(player, spell, MagicNetwork.CastPhase.START);
            }
            return;
        }
        if (spell == null || spell.retired() || CurtainVeils.noMagic(player) || ReverseTechnique.active(player) || !canCast(player) || TemporalMagic.locked(player) || CursedMagic.taken(player)
                || !Fullbring.canCast(player, spell)) return;
        if (Dangai.transforming(player)) return;
        if(TrueVastoLorde.entering(player)&&spell!=Spell.TRUE_VASTO_LORDE)return;
        if(TrueVastoLorde.present(player)&&spell!=Spell.TRUE_VASTO_LORDE&&(spell.category==Spell.Category.FORMS||spell==Spell.MUGETSU||spell==Spell.BANKAI))return;
        if(HeianSupreme.entering(player)&&spell!=Spell.HEIAN_ERA)return;
        if(HeianSupreme.present(player)&&spell.category==Spell.Category.FORMS&&spell!=Spell.HEIAN_ERA)return;
        if (BloodMagic.activeSpell(player) == Spell.KAGUNE_DRAGON && spell != Spell.KAGUNE_DRAGON
                && (!BloodMagic.ready(player) || spell.category == Spell.Category.FORMS)) return;
        if (spell == Spell.MUGETSU) {
            var current = SESSIONS.get(player);
            if (Dangai.active(player) || current == null || current.pending == null) Dangai.cast(player);
            return;
        }
        if (Dangai.active(player) && (spell.category == Spell.Category.FORMS || spell == Spell.BANKAI)) return;
        if (spell == Spell.BANKAI && SoulReaperShikai.endBankai(player)) return;
        if (FireProgression.isForm(spell) && FireProgression.matchesBinding(player, spell) && FireProgression.finishInfernal(player)) return;
        if (spell == Spell.JET_STREAM && Spellbook.alternate(player, slot)
                && Spellbook.knows(player, Spell.JET_STREAM) && Spellbook.knows(player, Spell.TEMPEST_SOVEREIGN)) {
            JetStream.toggleAppearance(player);
            return;
        }
        if(spell==Spell.FLOWING_RED_SCALES&&((controls&16)!=0||player.isShiftKeyDown())
                &&FlowingScales.stage(player)==1&&FlowingScales.promote(player)){
            playPose(player,spell,MagicNetwork.CastPhase.START);return;
        }
        if (DisciplineAwakening.supports(spell) && DisciplineAwakening.end(player, spell)) return;
        if (spell==Spell.SUPER_SAIYAN_ROSE && DivineCombat.endRose(player)) return;
        if (spell==Spell.DIVINE_ENERGY_SCYTHE && DivineCombat.endScythe(player)) return;
        if (AscendedMagic.active(player, spell)) {
            AscendedMagic.end(player);
            return;
        }
        if (AscendedMagic.entering(player) || VampireMagic.bat(player)) return;
        if (ElementalMagic.recast(player, spell) || GravityMagic.recast(player, spell) || EyeMagic.recast(player, spell, (controls & 16) != 0 || player.isShiftKeyDown())
                || WaterTechniques.toggleOff(player, spell) || WindTechniques.toggleOff(player, spell)) return;
        if (LightningTechniques.dismiss(player, spell)) return;
        if (spell==Spell.HARDENED_BLOOD&&BloodResonance.dismiss(player)) return;
        if (spell == Spell.SUMMON_SWORDS && MetalSwords.release(player)) return;
        if (ElementalMagic.charging(player)) return;
        if (spell == Spell.SHADOW_SNEAK) {
            ShadowMagic.toggle(player);
            Speedster.resetCharge(player);
            return;
        }
        if (spell == Spell.EXPLOSIVE_TOUCH && !Spellbook.alternate(player, slot) && ExplosiveTouch.detonateIfMarked(player)) return;
        if (spell == Spell.CLASS_SUBSTITUTION && ClassSkills.returnToDecoy(player)) return;
        if (spell == Spell.ANTITHESIS && QuincyMagic.reverse(player)) return;
        if (spell == Spell.GUIDING_LIGHT && RitualSpells.extinguish(player)) return;
        if (spell == Spell.CLEAVE) {
            CursedMagic.toggle(player);
            Speedster.resetCharge(player);
            return;
        }
        if (spell == Spell.VOLLSTANDIG && QuincyMagic.endForm(player)) return;
        if (QuincyMagic.drawing(player) || QuincyMagic.transforming(player) || StormMagic.charging(player)) return;
        if (spell.category == Spell.Category.FORMS && HollowRebirth.active(player)) return;
        if(spell==Spell.BANKAI&&HollowMagic.sudo(player))return;
        boolean alternate = Spellbook.alternate(player, slot);
        if ((controls & 16) != 0 || player.isShiftKeyDown()) {
            if (spell == Spell.REFINED_KAGUNE || spell == Spell.KAGUNE_DRAGON) alternate = true;
            if (spell == Spell.KAGUNE_IMPALE && BloodMagic.shape(player) == KaguneForm.REFINED_TENDRIL) alternate = true;
        }
        if(spell==Spell.FLOWING_RED_SCALES&&((controls&16)!=0||player.isShiftKeyDown())&&spell.disciplineMasteryRank(Spellbook.masteryCredits(player,spell))==5)alternate=true;
        if(spell==Spell.REVERSAL_RED&&MeleeTechniques.returnRed(player))return;
        if(MeleeTechniques.busy(player))return;
        if(MeleeTechniques.handles(spell)||spell==Spell.REVERSAL_RED&&alternate){
            if(!Spellbook.knows(player,spell)||!relicAvailable(player)||accessoryCooldownRemaining(player,spell)>0)return;
            if(MeleeTechniques.handles(spell)?MeleeTechniques.cast(player,spell,alternate):MeleeTechniques.trackingRed(player)){Speedster.resetCharge(player);recover(player,spell);}
            return;
        }
        if (spell == Spell.BLACK_FLASH && AnimeMagic.finishBlackFlash(player)) return;
        if (spell == Spell.DIVERGENT_FIST) {
            ExpansionMagic.toggleDivergence(player);
            Speedster.resetCharge(player);
            return;
        }
        if (spell == Spell.BLUE && ExpansionMagic.cancelBlue(player)) return;
        if (spell == Spell.PROSPECTOR || spell == Spell.PESQUISA) {
            UtilityMagic.toggleScan(player, spell, alternate);
            Speedster.resetCharge(player);
            playPose(player, spell, MagicNetwork.CastPhase.RELEASE);
            return;
        }
        if (spell == Spell.KI_FLIGHT && KiMagic.endFlight(player)) return;
        if (spell == Spell.BRINGER_LIGHT && Fullbring.recastStep(player)) return;
        if (spell == Spell.FULLBRING_MANTLE && Fullbring.endMantle(player)) return;
        if(spell==Spell.FULLBRING_CLAD&&FullbringManifest.endClad(player))return;
        if (spell == Spell.INSTANT_TRANSMISSION && ExpansionMagic.markingTransmission(player)) {
            ExpansionMagic.cast(player, spell);
            return;
        }
        ServerLevel level = player.level();
        long now = level.getGameTime();
        if (ClosedDomains.isDomain(spell) && ClosedDomains.cancel(player, spell)) return;
        Session session = SESSIONS.computeIfAbsent(player, key -> new Session());
        if (session.level != level) {
            clearDashReserves(player);
            session.level = level;
            session.pending = null;
            session.grasped = null;
            session.whip = null;
            session.twinAnchor = null;
            session.afterstep = null;
            session.updraft = false;
        }
        if (spell.djinn()) {
            if (session.pending == null && AmonCombat.castMatrix(player,spell,(controls&16)!=0||player.isShiftKeyDown(),(controls&2)!=0,slot)) AbilityTitles.release(player,spell);
            return;
        }
        boolean airborneBeforeCast = !player.onGround();
        if (spell == Spell.FLASH_STEP && alternate && session.afterstep != null && now < session.afterstepUntil
                && session.pending == null) {
            Vec3 from = player.position();
            Vec3 to = session.afterstep;
            session.afterstep = null;
            MagicNetwork.effect(player, MagicNetwork.Effect.AFTERSTEP_END, to, to.add(0, 1, 0));
            if (UtilityMagic.safe(player, to) && (!CombatControls.castingDodge(player)||CombatControls.pathAllowed(player,to)) && UtilityMagic.approveTeleport(player, to)) {
                player.teleportTo(to.x, to.y, to.z);
                AccessoryEffects.aerialDash(player, airborneBeforeCast);
                MagicNetwork.effect(player, MagicNetwork.Effect.FLASH, from, to);
                if (Accessories.wearing(player, Accessories.ANKLET)) ShadowClone.leaveAfterimage(player, from);
            }
            return;
        }
        if (spell == Spell.BLACK_WHIP && session.pending == spell && session.alternate) {
            interruptCast(player);
            return;
        }
        if (spell.chargeTicks() > 0 && session.pending == spell) {
            int minimum = AccessoryRolls.castTime(player, KiProfiles.chargeTime(player, spell.minChargeTicks()));
            if (!session.sweeping && now - session.startedAt >= minimum) releaseCharged(player, session, now);
            return;
        }
        if (spell == Spell.KAMEHAMEHA_QUICK && session.pending == spell) {
            if (session.sweeping) interruptCast(player);
            else if (Spellbook.rank(player, spell) >= 1 && now - session.startedAt >= AccessoryRolls.castTime(player, 6))
                releaseCharged(player, session, now);
            return;
        }
        if (spell == Spell.BLOOD_BEAM && session.pending == spell) {
            stopBeam(player, session, now);
            return;
        }
        if (spell == Spell.RECALL && session.pending == null && UtilityMagic.returnIfArmed(player)) return;
        if (BloodMagic.activeSpell(player) == spell) {
            if (alternate && (spell == Spell.REFINED_KAGUNE || spell == Spell.KAGUNE_DRAGON)) {
                if(spell==Spell.KAGUNE_DRAGON&&Spellbook.alternate(player,slot)&&((controls&16)!=0||player.isShiftKeyDown()))KaguneCombat.collective(player);
                else BloodMagic.switchStance(player, spell);
            } else {
                BloodMagic.end(player);
            }
            return;
        }
        if (spell == Spell.HOLLOWFICATION && HollowMagic.end(player)) return;
        if (spell == Spell.SUDO_VASTO_LORDE && HollowMagic.sudo(player) && HollowMagic.end(player)) return;
        if (spell == Spell.SUPER_SAIYAN && SaiyanMagic.end(player)) return;
        if (spell == Spell.SUPER_SAIYAN && session.pending == spell) {
            session.pending = null;
            playPose(player, spell, MagicNetwork.CastPhase.CANCEL);
            return;
        }
        if (spell == Spell.BLACK_WHIP && !alternate && session.twinAnchor != null && !player.onGround()
                && !player.isPassenger() && !player.isFallFlying()
                && (session.pending == null || session.pending == spell)) {
            if (now < session.twinProbeAt) return;
            session.twinProbeAt = now + 4;
            var followup = BlackWhip.cast(player, session.twinAnchor);
            if (followup != null) {
                session.twinAnchor = null;
                session.whip = followup;
                session.pending = spell;
                session.alternate = false;
                session.startedAt = now;
                session.readyAt[spell.ordinal()] = now + Spellbook.cooldown(player, spell);
                playPose(player, spell, MagicNetwork.CastPhase.START);
            }
            return;
        }
        boolean noCooldowns = Spellbook.noCooldowns(player);
        if(spell==Spell.TRUE_VASTO_LORDE){if(session.pending==null)TrueVastoLorde.cast(player);return;}
        if(spell==Spell.HEIAN_ERA){
            if(session.pending==null){
                if(HeianSupreme.active(player)&&((controls&16)!=0||player.isShiftKeyDown())){
                    if(HeianSupreme.chant(player,controls))Speedster.resetCharge(player);
                }else HeianSupreme.cast(player);
            }
            return;
        }

        if(spell==Spell.GUM_GEARS){
            if(session.pending==null)GumGumProgression.cycle(player,(controls&16)!=0||player.isShiftKeyDown());
            return;
        }
        if(spell.gumGum()&&!spell.advancedDodge()){
            if(session.pending!=null||(!noCooldowns&&now<session.readyAt[spell.ordinal()]))return;
            if(GumGumProgression.cast(player,spell)){
                Speedster.resetCharge(player);
                session.readyAt[spell.ordinal()]=now+GumGumProgression.cooldown(player,spell);
                sendCooldown(player,spell,noCooldowns?0:(int)(session.readyAt[spell.ordinal()]-now));
            }
            return;
        }
        if(spell.advancedDodge()){
            if(slot!=Spell.SLOT_COUNT||session.pending!=null||DodgeTechniques.activeLightning(player))return;
            boolean follow=spell==Spell.GRAVITY_SHIFT&&DodgeTechniques.gravityFollowup(player);
            boolean cooling=!noCooldowns&&now<session.readyAt[spell.ordinal()];
            boolean bonus=cooling&&!follow&&ringReserve(player,spell);
            if(cooling&&!follow&&!bonus)return;
            if(!DodgeTechniques.cast(player,spell,controls))return;
            if(spell!=Spell.SPEED_DODGE)Speedster.resetCharge(player);
            if(spell==Spell.SPEED_DODGE)playPose(player,spell,MagicNetwork.CastPhase.START);
            if(bonus)session.dashReserves.remove(spell);
            else if(!follow){session.readyAt[spell.ordinal()]=now+Spellbook.cooldown(player,spell);Spellbook.practice(player,spell);armRing(player,session,spell);}
            refreshDodgeCooldown(player,spell);
            return;
        }
        if(Speedster.shared(spell)&&Speedster.sharedRemaining(player)>0&&!noCooldowns)return;
        boolean onCooldown = Speedster.shared(spell)?Speedster.sharedRemaining(player)>0:spell==Spell.RIFT_GATE?SpatialMagic.recovery(player)>0:ClosedDomains.isDomain(spell)
                ? Spellbook.domainCooldownRemaining(player, spell) > 0 : now < session.readyAt[spell.ordinal()] || FormRecovery.remaining(player,spell)>0;
        boolean ringFollowup = onCooldown && ringReserve(player,spell);
        boolean hollowSonido = spell == Spell.SONIDO && HollowProgression.profile(player) != HollowProgression.Profile.ORDINARY;
        boolean hollowFollowup = onCooldown && hollowSonido && session.sonidoReserve;
        boolean bankaiDash = spell == Spell.FLASH_STEP && (SoulReaperShikai.bankai(player) || Dangai.active(player));
        boolean bankaiFollowup = onCooldown && bankaiDash && session.bankaiStep;
        if (session.pending != null || onCooldown && !noCooldowns && !ringFollowup && !hollowFollowup && !bankaiFollowup) return;
        if (spell == Spell.KAGUNE_DRAGON && !KaguneCombat.canBeginDragon(player)) return;
        if (ClosedDomains.isDomain(spell)) {
            ClosedDomains.begin(player, spell, controls);
            return;
        }
        int bloodCost = BloodVitality.cost(player, spell);
        if (!BloodVitality.affordable(player, bloodCost)) return;
        WaterProgression.Source water = WaterProgression.prepare(player, spell);
        if (water == null) return;
        boolean geologicalThrow = EarthMaterials.chargedThrow(spell);
        EarthMaterials.Supply earth = geologicalThrow || spell == Spell.LAVA_CARVE ? EarthMaterials.Supply.FREE : EarthMaterials.prepare(player, spell);
        if (earth == null) return;
        if(spell.category==Spell.Category.FORMS&&spell!=Spell.FULLBRING_CLAD)FullbringManifest.endClad(player);
        if (spell.category == Spell.Category.FORMS) GumGumProgression.clear(player);
        if (spell.category == Spell.Category.FORMS && spell!=Spell.SUPER_SAIYAN_ROSE) DivineCombat.endRose(player);
        if (spell.category == Spell.Category.FORMS && spell != Spell.SUSANO_FORM) EyeMagic.endForm(player);
        if (spell.category == Spell.Category.FORMS && !FireProgression.isForm(spell)) FireProgression.finishInfernal(player);
        if (spell.category == Spell.Category.FORMS && !DisciplineAwakening.supports(spell)
                && !(spell == Spell.WATER_TENTACLES && PrimordialTide.profile(player) != PrimordialTide.Profile.ORDINARY))
            DisciplineAwakening.end(player, null);
        session.alternate = alternate;
        session.sweeping = false;
        boolean black = alternate && ElementalMagic.blackFlame(player) && (spell != Spell.FIREBALL || !player.isShiftKeyDown());
        FireProgression.Cast fireCast = FireProgression.prepare(player, spell, black);
        switch (spell) {
            case FIREBALL -> {
                session.shotBudget = new PvPBalance.Cast(spell);
                if (alternate && !fireCast.black()) {
                    if (!MasteredMagic.placeEmber(player, fireCast.scale())) return;
                    break;
                }
                session.pending = spell;
                session.remaining = 1;
                session.fireball = fireCast;
                session.startedAt = now;
                session.chargedFireball = player.isShiftKeyDown()
                        && spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell)) == 5;
                session.releaseAt = now + AccessoryEffects.windup(player, spell, session.chargedFireball ? 24 : 8);
                level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_AMBIENT, SoundSource.PLAYERS, 0.65f, 1.65f);
            }
            case WATER_BULLETS -> {
                session.shotBudget = new PvPBalance.Cast(spell);
                session.waterBarrage = PrimordialTide.profile(player);
                if (session.waterBarrage != PrimordialTide.Profile.ORDINARY) {
                    session.pending = spell;
                    session.remaining = WaterBalance.BARRAGE.get();
                    session.releaseAt = now + (session.waterBarrage == PrimordialTide.Profile.VAPOR ? 1 : 3);
                    break;
                }
                if (alternate) {
                    double spread = player.isShiftKeyDown() ? .065 : .20;
                    int lifetime = player.isShiftKeyDown() ? 12 : 5;
                    for (double offset : new double[]{-spread, 0, spread}) launch(level, player, spell, offset, lifetime);
                    break;
                }
                launch(level, player, spell);
                session.pending = spell;
                session.remaining = 2;
                session.releaseAt = now + 3;
            }
            case UPDRAFT -> {
                WindProgression.updraft(player);
                player.stopRiding();
                Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
                double lift = Spellbook.rank(player, spell) >= 2 && player.isShiftKeyDown() ? 1.48 : 1.12;
                player.setDeltaMovement(alternate ? forward.scale(1.2).add(0, .57, 0)
                        : player.getDeltaMovement().with(Direction.Axis.Y, lift));
                player.hurtMarked = true;
                player.fallDistance = 0;
                session.updraft = true;
                session.liftAt = now;
                session.liftOrigin = player.position();
                TrialAltar.technique(player, TrialSite.WINDSHORN_SPIRE);
                JetStream.Cast wind = JetStream.sample(player);
                double radius = 1.5 * wind.size() * (wind.awakened() ? 2 : 1);
                ring(level, player.position().add(0, 0.18, 0), radius, spell, 24);
                MagicNetwork.effect(player, MagicNetwork.Effect.WIND_UPDRAFT, player.position(),
                        player.position().add(0, wind.awakened() ? 4.2 : 2.8, 0), (float) radius);
                if (wind.awakened()) WindTechniques.liftNearby(player, radius);
                AtmosphericCollapse.secondary(player, player.position().add(0, .6, 0), Vec3.ZERO, (float) radius * 1.5f);
                JetStream.commitWind(player, Spell.UPDRAFT);
                level.playSound(null, player.blockPosition(), SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 0.9f, 1.1f);
            }
            case SUMMON_SWORDS -> { if (!MetalSwords.begin(player)) return; }
            case MUD_WALL -> {
                if (!raiseWall(level, player, alternate)) return;
            }
            case STEAM_BEAM -> {
                session.steamBudget = new PvPBalance.Cast(Spell.STEAM_BEAM);
                session.pending = spell;
                session.startedAt = now;
                int rank = Spellbook.rank(player, spell);
                session.focusedSteam = rank >= 2 && player.isShiftKeyDown();
                session.steamProfile = PrimordialTide.profile(player);
                session.steamDuration = AccessoryRolls.extend(player, AccessoryRolls.Stat.TECHNIQUE_DURATION, STEAM_TICKS + rank * 4 + (WaterProgression.nearWater(player) ? 8 : 0));
            }
            case SPIRIT_BALL, KAMEHAMEHA, DESTRUCTO_DISC -> {
                session.pending = spell;
                session.startedAt = now;
                playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                return;
            }
            case KAMEHAMEHA_QUICK, DESTRUCTO_DISC_QUICK -> {
                session.pending = spell;
                session.startedAt = now;
                session.sustainRegular = spell == Spell.KAMEHAMEHA_QUICK && player.isShiftKeyDown() && Spellbook.rank(player, spell) >= 2;
                playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                return;
            }
            case HOLLOW_PURPLE -> {
                if (!player.onGround() || player.isPassenger() || player.isFallFlying() || player.getAbilities().flying) return;
                Vec3 center = AnimeMagic.preparePurple(player);
                if (center == null) return;
                session.pending = spell;
                session.anchor = player.position();
                session.purpleAim = player.getLookAngle();
                player.setDeltaMovement(Vec3.ZERO);
                player.hurtMarked = true;
                session.startedAt = now;
                recover(player, spell);
                playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                return;
            }
            case INFERNAL_MANIFESTATION, BLACK_INFERNAL_MANIFESTATION -> {
                if (!FireProgression.beginInfernal(player, spell, alternate)) return;
                int recharge = FireProgression.awakeningCooldown();
                for (Spell awakening : new Spell[]{Spell.INFERNAL_MANIFESTATION, Spell.BLACK_INFERNAL_MANIFESTATION}) {
                    session.readyAt[awakening.ordinal()] = now + recharge;
                    sendCooldown(player, awakening, recharge);
                }
                playPose(player, spell, MagicNetwork.CastPhase.START);
                return;
            }
            case FLOWING_RED_SCALES, PRIMORDIAL_TIDE, JET_STREAM, THUNDER_ASCENSION, GRAVITY_SOVEREIGN, ENLIGHTENMENT, SHRINE_MANIFESTATION -> {
                if (!DisciplineAwakening.begin(player, spell, alternate)) return;
                recover(player, spell);
                playPose(player, spell, MagicNetwork.CastPhase.START);
                return;
            }
            case FLASH_STEP -> {
                Vec3 start = player.position();
                boolean dangai = Dangai.active(player);
                if (!AdvancedMagic.flashStep(player, (alternate ? 6 : 10) * (dangai ? 1.5 : bankaiDash ? 1.25 : 1))) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                            "message.maxmod.flash_blocked"), true);
                    return;
                }
                if (start.distanceToSqr(player.position()) >= 16) Spellbook.practice(player, spell);
                if (dangai || Accessories.wearing(player, Accessories.ANKLET)) ShadowClone.leaveAfterimage(player, start);
                if (alternate && !ringFollowup) {
                    session.afterstep = start;
                    session.afterstepUntil = now + 40;
                    MagicNetwork.effect(player, MagicNetwork.Effect.AFTERSTEP_MARK, start,
                            start.add(Vec3.directionFromRotation(0, player.getYRot())));
                }
            }
            case DECAY_GRASP -> {
                session.grasped = AdvancedMagic.decayGrasp(player);
                if (session.grasped == null) return;
                session.pending = spell;
                session.startedAt = now;
                session.remaining = AccessoryRolls.extend(player, AccessoryRolls.Stat.TECHNIQUE_DURATION, GRASP_TICKS);
            }
            case BLOOD_TENDRILS, CENTIPEDE, WATER_TENTACLES, REFINED_KAGUNE, KAGUNE_DRAGON -> {
                AscendedMagic.end(player);
                QuincyMagic.endForm(player);
                Fullbring.endMantle(player);
                HollowMagic.end(player);
                SaiyanMagic.end(player);
                if (spell == Spell.KAGUNE_DRAGON) SoulReaperShikai.endBankai(player);
                if (BloodMagic.begin(player, spell, alternate && spell != Spell.KAGUNE_DRAGON))
                    BloodVitality.spend(player, bloodCost);
                return;
            }
            case KAGUNE_BARRAGE -> {
                if (KaguneCombat.barrage(player)) {
                    Speedster.resetCharge(player);
                    BloodVitality.spend(player, bloodCost);
                    recover(player, spell);
                }
                return;
            }
            case BLOOD_BEAM -> {
                if (player.isPassenger() || player.isFallFlying()) return;
                session.bloodBudget = new PvPBalance.Cast(Spell.BLOOD_BEAM);
                session.pending = spell;
                session.startedAt = now;
                session.remaining = AccessoryEffects.windup(player, spell, Spell.BLOOD_BEAM_WINDUP);
                session.anchor = player.position();
                player.setDeltaMovement(Vec3.ZERO);
                playPose(player, spell, MagicNetwork.CastPhase.START);
                return;
            }
            case HOLLOWFICATION -> {
                AscendedMagic.end(player);
                QuincyMagic.endForm(player);
                Fullbring.endMantle(player);
                BloodMagic.end(player);
                SaiyanMagic.end(player);
                if (!HollowMagic.begin(player)) return;
            }
            case SUDO_VASTO_LORDE -> {
                if (!player.onGround() || player.isPassenger()) return;
                session.pending = spell;
                session.startedAt = now;
                playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                return;
            }
            case SUPER_SAIYAN -> {
                if (player.isPassenger() || player.isFallFlying()) return;
                session.pending = spell;
                session.startedAt = now;
                playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                return;
            }
            case BLACK_WHIP -> {
                if (player.isPassenger() || player.isFallFlying()) return;
                var tether = alternate ? BlackWhip.swingLine(player) : BlackWhip.cast(player);
                if (tether != null) {
                    session.whip = tether;
                    session.pending = spell;
                    session.startedAt = now;
                    if (!alternate && tether.anchor() != null && Spellbook.hasTwinAnchor(player)) {
                        session.twinAnchor = tether.anchor();
                        session.twinAirborne = !player.onGround();
                        session.twinStarted = now;
                        session.twinProbeAt = now + 2;
                    }
                } else return;
            }
            case WALL_PLACEMENT,FLOOR_PLACEMENT,PILLAR_RAISE,CONSTRUCTION_FILL -> { if(!ConstructionMagic.cast(player,spell))return; }
            case MAGIC_PULSE -> MagicUtilityBlocks.pulse(player);
            case WAYLIGHT, WATERLUNG, FEATHERFALL, WAYMARK, RECALL, CLEANSE, MENDER -> {
                if (!UtilityMagic.cast(player, spell)) return;
            }
            case KI_BLAST -> HuecoMagic.fire(player, spell, alternate);
            case SONIDO, BALA, HIERRO, NEGACION, CAJA_NEGACION, GARGANTA_ECHO, KI_BARRIER -> {
                Vec3 start = player.position();
                if (!HuecoMagic.cast(player, spell, controls)) return;
                if (spell == Spell.SONIDO && start.distanceToSqr(player.position()) >= 16) Spellbook.practice(player, spell);
                if (spell == Spell.SONIDO && Accessories.wearing(player, Accessories.ANKLET))
                    ShadowClone.leaveAfterimage(player, start);
            }
            case KI_FLIGHT -> {
                if (!KiMagic.beginFlight(player, alternate)) return;
                AscendedMagic.end(player);
                QuincyMagic.endForm(player);
            }
            case SOLAR_FLARE -> KiMagic.solarFlare(player);
            case DANKU, INSTANT_TRANSMISSION, BOOGIE_WOOGIE, WATER_PRISON, BLUE -> {
                if (!ExpansionMagic.cast(player, spell, alternate)) return;
                if (spell == Spell.BOOGIE_WOOGIE && player.isShiftKeyDown()) return;
            }
            case SPATIAL_FOLD,RIFT_ANCHOR,SPATIAL_SHEAR,RIFT_GATE -> {
                if(!SpatialMagic.cast(player,spell))return;
            }
            case FROST_NOVA, FROST_WARD, GLACIAL_SURGE, WHITEOUT -> {
                if (!IceMagic.cast(player,spell)) return;
            }
            case WATER_WALKING, ZOLTRAAK, HAINAWA, ICE_MAKE_LANCE, BLACK_FLASH, REVERSAL_RED -> {
                if (!AnimeMagic.cast(player, spell, alternate)) return;
            }
            case HAMON_OVERDRIVE, SPECIAL_BEAM_CANNON, SENBONZAKURA_KAGEYOSHI -> {
                session.pending = spell;
                session.startedAt = now;
                session.remaining = AccessoryEffects.windup(player, spell, Dangai.startup(player, spell, AnimeMagic.windup(spell)));
                AnimeMagic.charge(player, spell, 0);
            }
            case DRAGON_FIST -> {
                session.pending = spell;
                session.startedAt = now;
                level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_AMBIENT, SoundSource.PLAYERS, .9f, .65f);
            }
            case CERO, GRAN_REY_CERO, CERO_DOBLE -> {
                session.hornCero=false;
                if (spell == Spell.GRAN_REY_CERO && !HeavyKi.canUseGranRey(player)) return;
                session.pending = spell;
                session.startedAt = now;
                session.dobleProfile = HollowProgression.profile(player);
                int baseWindup = spell == Spell.CERO_DOBLE && session.dobleProfile != HollowProgression.Profile.ORDINARY
                        ? HollowBalance.dobleCharge() : HollowProgression.chargeTime(player, spell, HuecoMagic.windup(spell));
                session.remaining = AccessoryEffects.windup(player, spell, HollowInstinct.chargeTicks(baseWindup,HollowInstinct.cast(player,spell)));
                if(spell==Spell.CERO||spell==Spell.CERO_DOBLE)level.playSound(null,player.blockPosition(),MaxMod.CERO_CHARGE_SOUND.get(),SoundSource.PLAYERS,1f,Math.clamp(18f/Math.max(1,session.remaining),.5f,2f));
                if (spell == Spell.CERO_DOBLE && session.dobleProfile != HollowProgression.Profile.ORDINARY) {
                    session.dobleRotation = HollowBalance.dobleSweep();
                    session.dobleRecovery = HollowBalance.dobleRecovery();
                    session.dobleYaw = player.getYRot();
                    session.dobleHits = new java.util.HashSet<>();
                    playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                }
                session.releaseAt = now + session.remaining;
            }
            case BRINGER_LIGHT -> {
                if (!(ringFollowup ? Fullbring.extraStep(player) : Fullbring.beginStep(player))) return;
            }
            case CRESCENT_FANG -> {
                if(!Fullbring.canManifestBadge(player))return;
                session.pending=spell;session.startedAt=now;
                playPose(player,spell,MagicNetwork.CastPhase.CHARGE);
                return;
            }
            case GETSUGA_TENSHO -> { if (!SoulReaperShikai.getsuga(player)) return; }
            case FULL_POWER_GETSUGA -> {
                if (!SoulReaperShikai.canGetsuga(player)) {
                    player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.soul_reaper.shikai.required"), true);
                    return;
                }
                session.pending = spell;
                session.startedAt = now;
                session.remaining = AccessoryEffects.windup(player, spell, 40);
                session.readyAt[spell.ordinal()] = now + Spellbook.cooldown(player, spell);
                if (!ChargeAnchor.hold(player, spell)) { interruptCast(player); return; }
                playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                return;
            }
            case BANKAI -> { if (!SoulReaperShikai.releaseBankai(player)) return; }
            case FULLBRING_CLAD -> {
                if(!Fullbring.canManifestBadge(player))return;
                AscendedMagic.end(player);QuincyMagic.endForm(player);BloodMagic.end(player);HollowMagic.end(player);SaiyanMagic.end(player);Fullbring.endMantle(player);
                if(!FullbringManifest.beginClad(player))return;
            }
            case FULLBRING_GETSUGA -> {
                if(!Fullbring.active(player))return;
                session.pending=spell;session.startedAt=now;session.releaseAt=now+BindingVow.charge(player,16);
                playPose(player,spell,MagicNetwork.CastPhase.CHARGE);return;
            }
            case BRINGER_KICK -> {return;} // handled by shared MeleeTechniques before this switch
            case FULLBRING_MANTLE -> {
                AscendedMagic.end(player);
                QuincyMagic.endForm(player);
                BloodMagic.end(player);
                HollowMagic.end(player);
                SaiyanMagic.end(player);
                Fullbring.beginMantle(player);
            }
            case CROSS_FANG, ENERGY_BARRAGE -> {
                if(spell==Spell.CROSS_FANG?!Fullbring.beginCross(player):!Fullbring.active(player))return;
                session.pending=spell;session.startedAt=now;
                session.releaseAt=now+BindingVow.charge(player,spell==Spell.CROSS_FANG?Spell.CROSS_FANG_WINDUP:Spell.ENERGY_BARRAGE_WINDUP);
                playPose(player,spell,MagicNetwork.CastPhase.CHARGE);return;
            }
            case HAKAI, GOD_SPLIT_CUT, BLACK_KAMEHAMEHA, DIVINE_RIFT -> {
                if(!DivineCombat.canStart(player,spell))return;
                session.pending=spell; session.startedAt=now;
                session.releaseAt=now+BindingVow.charge(player,DivineCombat.windup(player,spell));
                playPose(player,spell,MagicNetwork.CastPhase.CHARGE);return;
            }
            case SUPER_SAIYAN_ROSE -> {DivineCombat.beginRose(player);return;}
            case DIVINE_ENERGY_SCYTHE -> {DivineCombat.beginScythe(player);return;}
            case DIVINE_KI, DIVINE_KNOWLEDGE -> {return;}
            case AEGIS_STEP, RIFT_PIN, SUTURE -> { if (!ClassMagic.cast(player, spell)) return; }
            case HEILIG_BOGEN -> {
                QuincyMagic.draw(player, slot, alternate);
                return;
            }
            case HIRENKYAKU -> { if (!QuincyMagic.glide(player, controls)) return; }
            case BLUT_VENE, BLUT_ARTERIE -> {
                if (!QuincyMagic.blut(player, spell)) return;
                int shared = Math.max(Spellbook.cooldown(player, Spell.BLUT_VENE), Spellbook.cooldown(player, Spell.BLUT_ARTERIE));
                session.readyAt[Spell.BLUT_VENE.ordinal()] = now + shared;
                session.readyAt[Spell.BLUT_ARTERIE.ordinal()] = now + shared;
                PacketDistributor.sendToPlayer(player, new MagicNetwork.Cast(player.getId(), spell.ordinal(),
                        MagicNetwork.CastPhase.BLUT_COOLDOWN));
            }
            case VOLLSTANDIG -> {
                if (QuincyMagic.beginForm(player)) {
                    recover(player, spell);
                }
                return;
            }
            case ANTITHESIS -> { if (!QuincyMagic.mark(player)) return; }
            case LIGHTNING_BOLT, CHAIN_LIGHTNING, LIGHTNING_FIST, LIGHTNING_CLOAK -> {
                if (!LightningTechniques.cast(player, spell)) return;
            }
            case CHIDORI, KIRIN, RAIGO -> { if (!StormMagic.begin(player, spell)) return; }
            case LAVA_SUMMON, WATER_SUMMON, GUIDING_LIGHT, TILL_THE_WORLD -> {
                if (!RitualSpells.cast(player, spell, alternate)) return;
            }
            case REVERSE_CURSED_TECHNIQUE -> { ReverseTechnique.begin(player, slot, alternate); return; }
            case BLOOD_SUCK, FREEZING_GRASP -> { if (!VampireMagic.cast(player, spell)) return; }
            case LEGENDARY_SUPER_SAIYAN, ULTRA_INSTINCT -> {
                if (AscendedMagic.begin(player, spell)) recover(player, spell);
                return;
            }
            case SHADOW_CLONE_JUTSU -> { if (!ShadowMagic.clones(player)) return; }
            case EXPLOSIVE_TOUCH -> { if (!ExplosiveTouch.mark(player, alternate)) return; }
            case DISMANTLE -> { if (!CursedMagic.dismantle(player,controls)) return; }
            case LAVA_WALKER, FLAME_BLADE, SPEED_DEMON, SUPER_NOVA, FIRE_PALM, FIRE_CLONE, FLAME_SHIELD, FLAME_MIRAGE,
                    STONE_WALK, ROCK_THROW, EARTH_CARVE, EARTH_PRISON, ORE_EXTRACT, ORE_SMELT, LAVA_THROW,
                    LAVA_CARVE, LAVA_PRISON, FLOOR_IS_LAVA -> { if (!ElementalMagic.cast(player, spell, fireCast)) return; }
            case REVERSE_GRAVITY, INCREASE_GRAVITY, SPIRITUAL_PRESSURE, ULTIMATE_PLANETARY_BALL, REPEL_ALL,
                    INFINITY, ROTATE_GRAVITY, GRAVITY_GRASP -> { if (!GravityMagic.cast(player, spell)) return; }
            case INTANGIBILITY, KAMUI, SUSANO_FORM, PHASE_DROP -> { if (!EyeMagic.cast(player, spell, (controls & 16) != 0 || player.isShiftKeyDown())) return; }
            case OCEANIC_COLLAPSE -> {
                if (SteamTechniques.begin(player, spell)) playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                return;
            }
            case STEAM_SPLIT, STEAM_VEIL, PRESSURE_RELEASE -> {
                if (!SteamTechniques.begin(player, spell)) return;
            }
            case ATMOSPHERIC_COLLAPSE -> {
                if (!AtmosphericCollapse.begin(player)) return;
                playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                return;
            }
            case AIR_GUST, AIR_FIST, AIR_VORTEX, TORNADO, TRI_TORNADO, MEGA_TORNADO, AIR_WALK, AIR_BARRIER, SOUNDWAVE_DISRUPTION -> { if (!WindTechniques.cast(player, spell)) return; }
            case TIDAL_WAVE, WATER_PILLAR -> { if (!WaterTechniques.cast(player, spell)) return; }
            case TIME_STOP_CONDENSED -> { if (!TemporalMagic.cast(player, true)) return; }
            case SPEED_BARRAGE,LIGHTNING_THROW,VORTEX,FLASH_TIME,TORNADO_SUMMON,INFINITE_MASS_PUNCH -> {if(!Speedster.cast(player,spell))return;}
            case GOD_OF_SPEED -> {if(!DisciplineAwakening.begin(player,spell,false))return;FormRecovery.reserve(player,spell);playPose(player,spell,MagicNetwork.CastPhase.START);return;}
            case TIME_SLOW, TIME_ACCELERATE, ACCELERATED_AGING -> { if (!TimeTechniques.cast(player, spell)) return; }
            case HARDENED_BLOOD -> { if(!BloodResonance.harden(player))return; }
            case BLOOD_RETURN -> { if(!BloodResonance.recall(player))return; }
            case CRIMSON_EDGE, CRIMSON_BINDING, SLICING_EXORCISM, CRIMSON_BLOOM -> {
                if (!BloodTechniques.cast(player, spell)) return;
            }
            default -> { if (spell.category != Spell.Category.CLASS || !ClassSkills.cast(player, spell)) return; }
            case THE_WORLD -> { if (!(alternate ? TemporalMagic.borrow(player) : TemporalMagic.cast(player))) return; }
            case HOLLOW_REHEARSAL -> { if (!HollowRebirth.rehearse(player)) return; }
            case HOLLOW_REBIRTH -> { return; }
            case FINAL_EXPLOSION -> {
                if (!FinalExplosion.begin(player)) return;
                session.pending = spell;
                session.startedAt = now;
            }
            case FUGA -> {
                if (!CursedMagic.knowsFuga(player) || player.isPassenger() || player.isFallFlying()
                        || ((RotatedGravity) player).veilBound$gravityAxis() != null) return;
                session.pending = spell;
                session.blackFuga = FireProgression.form(player) == Spell.BLACK_INFERNAL_MANIFESTATION;
                session.anchor = player.position();
                session.startedAt = now;
                session.readyAt[spell.ordinal()] = now + Spellbook.cooldown(player, spell);
                playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
                return;
            }
        }
        if (spell == Spell.FIREBALL && session.pending == spell || spell == Spell.SUPER_NOVA) {
            if (spell == Spell.FIREBALL) playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
            return;
        }
        if(!Speedster.handles(spell))Speedster.resetCharge(player);
        water.commit(player);
        earth.consume(player);
        BloodVitality.spend(player, bloodCost);
        if ((spell.school() == Spell.School.EARTH || spell.school() == Spell.School.LAVA)
                && !geologicalThrow && Spellbook.knows(player, Spell.GEOLOGICAL_AFFINITY))
            Spellbook.practice(player, Spell.GEOLOGICAL_AFFINITY);
        if ((spell == Spell.MUD_WALL || spell == Spell.EARTH_PRISON) && Spellbook.knows(player, Spell.STONE_SKIN))
            Spellbook.practice(player, Spell.STONE_SKIN);
        if (WaterProgression.usesWaterRanks(spell) && PrimordialTide.profile(player) != PrimordialTide.Profile.ORDINARY)
            Spellbook.practice(player, Spell.PRIMORDIAL_TIDE);
        if (FireProgression.FIRE_MOVES.contains(spell)) finishFireCast(player, spell, fireCast);
        if (chargeAnchored(player, session, now)) ChargeAnchor.hold(player, session.pending);
        if (session.pending == null || switch (spell) {
            case WATER_BULLETS, STEAM_BEAM, DECAY_GRASP, BLACK_WHIP -> true;
            default -> false;
        }) {
            if (!LightningTechniques.handles(spell) && spell != Spell.SUMMON_SWORDS && spell != Spell.STEAM_SPLIT && spell != Spell.PRESSURE_RELEASE && spell != Spell.OCEANIC_COLLAPSE && !MasteredMagic.requiresOutcome(spell) && !StormMagic.handles(spell) && !IceMagic.handles(spell) && !SpatialMagic.handles(spell) && !Speedster.handles(spell)
                    && (spell != Spell.BLACK_WHIP || session.whip != null))
                Spellbook.practice(player, spell);
        }
        if (!geologicalThrow && !FireProgression.FIRE_MOVES.contains(spell) && (spell != Spell.BLACK_FLASH || Spellbook.rank(player, spell) < 3)) {
            int ticks = Spellbook.cooldown(player, spell);
            if (!spell.movementDash() || !onCooldown) {
                if (!onCooldown && session.pending == null && session.readyAt[spell.ordinal()] <= now)
                    ticks = AccessoryEffects.immediateCooldown(player, spell, ticks);
                session.readyAt[spell.ordinal()] = Math.max(session.readyAt[spell.ordinal()], now + ticks);
            }
        }
        if(Speedster.shared(spell)&&!noCooldowns){
            int shared=(int)Math.max(0,session.readyAt[spell.ordinal()]-now);
            Speedster.sharedRecovery(player,shared);
        }
        if(session.pending==null)AbilityTitles.release(player,spell);
        if (!ElementalMagic.charging(player) && !(spell == Spell.CERO_DOBLE && session.dobleHits != null)) {
            int skip = spell == Spell.SENBONZAKURA_KAGEYOSHI ? AnimeMagic.windup(spell) - session.remaining : spell==Spell.CRIMSON_EDGE?5-FlowingScales.windup(player,spell,5):0;
            playPose(player, spell, spell == Spell.CRIMSON_BLOOM || spell == Spell.GRAN_REY_CERO ? MagicNetwork.CastPhase.CHARGE : MagicNetwork.CastPhase.START, skip);
        }
        if ((spell == Spell.BLUT_VENE || spell == Spell.BLUT_ARTERIE) && !noCooldowns) {
            int shared = (int) Math.max(0, session.readyAt[Spell.BLUT_VENE.ordinal()] - now);
            sendCooldown(player, Spell.BLUT_VENE, shared);
            sendCooldown(player, Spell.BLUT_ARTERIE, shared);
        }
        if(spell==Spell.RIFT_GATE)SpatialMagic.syncRecovery(player);
        if (spell.movementDash()) {
            if (spell != Spell.BRINGER_LIGHT) AccessoryEffects.aerialDash(player, airborneBeforeCast);
            if (spell == Spell.FLASH_STEP) {
                if (!onCooldown) session.bankaiStep = !noCooldowns && bankaiDash;
                else if (bankaiFollowup) session.bankaiStep = false;
            }
            if (spell == Spell.SONIDO) {
                if (!onCooldown) session.sonidoReserve = !noCooldowns && hollowSonido;
                else if (hollowFollowup) session.sonidoReserve = false;
            }
            if (!onCooldown) armRing(player,session,spell);
            else if(ringFollowup&&!hollowFollowup&&!bankaiFollowup)session.dashReserves.remove(spell);
            refreshDodgeCooldown(player,spell);
        }
    }

    private static boolean ringReserve(ServerPlayer p,Spell spell){
        var s=SESSIONS.get(p);
        return spell!=null&&spell.movementDash()&&s!=null&&s.level==p.level()
            &&s.dashReserves.contains(spell)&&BindingVow.extraDodge(p);
    }
    private static void armRing(ServerPlayer p,Session s,Spell spell){
        s.dashReserves.clear();
        if(!Spellbook.noCooldowns(p)&&BindingVow.extraDodge(p))s.dashReserves.add(spell);
    }
    static void clearRingReserve(ServerPlayer p){
        var s=SESSIONS.get(p);if(s==null)return;
        var old=java.util.List.copyOf(s.dashReserves);s.dashReserves.clear();
        for(var spell:old)refreshDodgeCooldown(p,spell);
    }
    static boolean dodgeReady(ServerPlayer p,Spell spell){
        if(accessoryCooldownRemaining(p,spell)==0||ringReserve(p,spell))return true;
        var s=SESSIONS.get(p);
        return s!=null&&s.level==p.level()&&(spell==Spell.SONIDO&&s.sonidoReserve
            ||spell==Spell.FLASH_STEP&&s.bankaiStep);
    }
    static void pursuitRecovery(ServerPlayer p,Spell spell,int ticks){
        var s=SESSIONS.computeIfAbsent(p,k->new Session());long now=p.level().getGameTime();
        if(s.level!=p.level()){s.level=p.level();s.dashReserves.clear();s.sonidoReserve=false;s.bankaiStep=false;}
        if(Spellbook.noCooldowns(p))return;
        if(s.readyAt[spell.ordinal()]<=now){recover(p,spell,ticks);armRing(p,s,spell);}
        else if(spell==Spell.SONIDO&&s.sonidoReserve)s.sonidoReserve=false;
        else if(spell==Spell.FLASH_STEP&&s.bankaiStep)s.bankaiStep=false;
        else if(ringReserve(p,spell))s.dashReserves.remove(spell);
        refreshDodgeCooldown(p,spell);
    }
    static void refreshDodgeCooldown(ServerPlayer player,Spell spell){
        var session=SESSIONS.get(player);
        if(session!=null&&session.level==player.level())sendCooldown(player,spell,(dodgeReady(player,spell)||spell==Spell.GRAVITY_SHIFT&&DodgeTechniques.gravityFollowup(player))?0:(int)Math.max(0,session.readyAt[spell.ordinal()]-player.level().getGameTime()));
    }
    private static void sendCooldown(ServerPlayer player, Spell spell, int remaining) {
        PacketDistributor.sendToPlayer(player, new MagicNetwork.CooldownClock(new int[]{spell.ordinal(), remaining}));
    }

    private static void syncAccessoryCooldown(ServerPlayer player, Spell spell) {
        if(Speedster.shared(spell)){Speedster.syncRecovery(player);return;}
        if (!Spellbook.accessoryCooldownEligible(spell) || Spellbook.noCooldowns(player)) return;
        // Existing dash reserve logic owns dash cooldown presentation.
        if (spell.movementDash()) return;
        Session session = SESSIONS.get(player);
        if (session == null) return;
        int remaining = (int) Math.max(0, session.readyAt[spell.ordinal()] - player.level().getGameTime());
        if (remaining > 0) sendCooldown(player, spell, remaining);
    }

    static void finishFireCast(ServerPlayer player, Spell spell, FireProgression.Cast cast) {
        Session session = SESSIONS.get(player);
        if (session == null || session.level != player.level()) return;
        FireProgression.commit(player, spell, cast);
        int ticks = AccessoryEffects.immediateCooldown(player, spell, FireProgression.cooldown(player, spell, cast, Spellbook.cooldown(player, spell)));
        session.readyAt[spell.ordinal()] = player.level().getGameTime() + ticks;
        sendCooldown(player, spell, ticks);
    }

    static void clearDashReserves(ServerPlayer player) {
        var session = SESSIONS.get(player);
        if (session == null) return;
        clearSonidoReserve(player, session);
        long now = player.level().getGameTime();
        for (Spell spell : session.dashReserves)
            sendCooldown(player, spell, (int) Math.max(0, session.readyAt[spell.ordinal()] - now));
        session.dashReserves.clear();
        clearBankaiStep(player);
    }

    static void clearBankaiStep(ServerPlayer player) {
        var session = SESSIONS.get(player);
        if (session == null || !session.bankaiStep) return;
        session.bankaiStep = false;
        if (!session.dashReserves.contains(Spell.FLASH_STEP))
            sendCooldown(player, Spell.FLASH_STEP, (int) Math.max(0,
                    session.readyAt[Spell.FLASH_STEP.ordinal()] - player.level().getGameTime()));
    }

    private static void clearSonidoReserve(ServerPlayer player, Session session) {
        if (!session.sonidoReserve) return;
        session.sonidoReserve = false;
        if (!session.dashReserves.contains(Spell.SONIDO))
            sendCooldown(player, Spell.SONIDO,
                    (int) Math.max(0, session.readyAt[Spell.SONIDO.ordinal()] - player.level().getGameTime()));
    }

    static void clearSonidoReserve(ServerPlayer player) {
        Session session = SESSIONS.get(player);
        if (session != null) clearSonidoReserve(player, session);
    }

    static void comboCooldown(ServerPlayer player, Spell spell, boolean maximum) {
        Session session = SESSIONS.computeIfAbsent(player, key -> new Session());
        int index = spell.ordinal();
        int ticks = BindingVow.cooldown(player, spell, Spell.HOLLOW_PURPLE_COOLDOWN * (maximum ? 2 : 1));
        if (Spellbook.accessoryCooldownEligible(spell)) ticks = AccessoryRolls.reduceCooldown(player, ticks);
        session.readyAt[index] = Math.max(session.readyAt[index], player.level().getGameTime() + ticks);
        PacketDistributor.sendToPlayer(player, new MagicNetwork.Cast(player.getId(), index,
                maximum ? MagicNetwork.CastPhase.NUKE_COOLDOWN : MagicNetwork.CastPhase.COMBO_COOLDOWN));
        syncAccessoryCooldown(player, spell);
    }

    static void refreshBlood(ServerPlayer player) {
        var session = SESSIONS.get(player);
        if (session == null) return;
        var cooldowns = new it.unimi.dsi.fastutil.ints.IntArrayList();
        for (Spell spell : Spell.values()) {
            if (spell == Spell.CRIMSON_BLOOM || (spell.school() != Spell.School.BLOOD
                    && spell.school() != Spell.School.KAGUNE && spell.school() != Spell.School.VAMPIRISM)) continue;
            session.readyAt[spell.ordinal()] = 0;
            cooldowns.add(spell.ordinal());
            cooldowns.add(0);
        }
        PacketDistributor.sendToPlayer(player, new MagicNetwork.CooldownClock(cooldowns.toIntArray()));
    }

    static void recover(ServerPlayer player, Spell spell) {
        recover(player, spell, Spellbook.cooldown(player, spell));
    }

    static void recover(ServerPlayer player, Spell spell, int ticks) {
        Session session = SESSIONS.computeIfAbsent(player, key -> new Session());
        if (session.level != player.level()) {session.level = player.level();session.pending=null;}
        session.readyAt[spell.ordinal()] = player.level().getGameTime() + ticks;
        if(FormRecovery.managed(spell))FormRecovery.end(player,spell,ticks);
        if (ClosedDomains.isDomain(spell)) {
            Spellbook.domainCooldown(player, spell, ticks);
            sendCooldown(player, spell, ticks);
        }
        else {
            PacketDistributor.sendToPlayer(player, new MagicNetwork.Cast(player.getId(), spell.ordinal(), MagicNetwork.CastPhase.RECOVERY));
            if(spell.category==Spell.Category.FORMS)sendCooldown(player,spell,ticks);
            else syncAccessoryCooldown(player, spell);
        }
    }

    static boolean clashReinforce(ServerPlayer player,int slot){
        Spell spell=Spellbook.bound(player,slot);
        if(spell==null||!Spellbook.knows(player,spell)||!CombatInteractions.contestSpell(spell)||!Fullbring.canCast(player,spell)
                ||spell==Spell.SUSANO_FORM||spell==Spell.GETSUGA_TENSHO||spell==Spell.FULL_POWER_GETSUGA||spell==Spell.CROSS_FANG||spell==Spell.ENERGY_BARRAGE||spell==Spell.FUGA||spell==Spell.HOLLOW_PURPLE
                ||spell==Spell.GRAN_REY_CERO||accessoryCooldownRemaining(player,spell)>0)return false;
        recover(player,spell);return true;
    }
    static int accessoryCooldownRemaining(ServerPlayer player, Spell spell) {
        if(spell != null && spell.djinn()) return AmonCombat.remaining(player,spell);
        if(Speedster.shared(spell))return Speedster.sharedRemaining(player);
        Session session = SESSIONS.get(player);
        return session == null || session.level != player.level() || Spellbook.noCooldowns(player) ? 0
                : (int) Math.max(0, session.readyAt[spell.ordinal()] - player.level().getGameTime());
    }

    static void refundAccessoryCooldown(ServerPlayer player, Spell spell, int ticks) {
        if(spell != null && spell.djinn()){ AmonCombat.reduceRecovery(player,spell,ticks); return; }
        if(Speedster.shared(spell)){if(ticks>0)Speedster.reduceShared(player,ticks,true);return;}
        Session session = SESSIONS.get(player);
        if (session == null || ticks <= 0 || accessoryCooldownRemaining(player, spell) <= 0) return;
        long now = player.level().getGameTime();
        session.readyAt[spell.ordinal()] = Math.max(now, session.readyAt[spell.ordinal()] - ticks);
        sendCooldown(player, spell, (int) (session.readyAt[spell.ordinal()] - now));
    }

    static void refundClassCooldown(ServerPlayer player, Spell spell, float fraction) {
        Session session = SESSIONS.get(player);
        if (session == null) return;
        int index = spell.ordinal();
        long now = player.level().getGameTime();
        if (session.readyAt[index] <= now) return;
        session.readyAt[index] = Math.max(now, session.readyAt[index] - (int) (spell.cooldown * fraction));
        PacketDistributor.sendToPlayer(player, new MagicNetwork.ClassRecovery(index, (int) (session.readyAt[index] - now)));
    }

    static void releaseFullbringBlast(ServerPlayer player,int slot){
        var session=SESSIONS.get(player);
        if(slot<0||slot>=Spell.SLOT_COUNT||session==null||session.level!=player.level()
                ||session.pending!=Spell.CRESCENT_FANG||Spellbook.bound(player,slot)!=Spell.CRESCENT_FANG)return;
        releaseFullbringBlast(player,session,player.level().getGameTime());
    }
    private static void releaseFullbringBlast(ServerPlayer player,Session session,long now){
        session.pending=null;
        if(!canCast(player)||CombatFlow.stunned(player)||TemporalMagic.locked(player)||CurtainVeils.noMagic(player)
                ||ClosedDomains.locked(player)||!Spellbook.equipped(player,Spell.CRESCENT_FANG)||!Fullbring.canManifestBadge(player)){
            playPose(player,Spell.CRESCENT_FANG,MagicNetwork.CastPhase.CANCEL);return;
        }
        if(Fullbring.energyBlast(player,(int)Math.min(30,now-session.startedAt))){
            recover(player,Spell.CRESCENT_FANG);
            playPose(player,Spell.CRESCENT_FANG,MagicNetwork.CastPhase.RELEASE);
        }else playPose(player,Spell.CRESCENT_FANG,MagicNetwork.CastPhase.CANCEL);
    }

    private static void releaseCharged(ServerPlayer player, Session session, long now) {
        Spell spell = session.pending;
        int elapsed = (int) (now - session.startedAt);
        if (spell == Spell.SPIRIT_BALL) AdvancedMagic.launchSpirit(player, elapsed, session.alternate);
        else if (spell == Spell.KAMEHAMEHA && session.alternate) {
            session.sweeping = true;
            session.sweepHits = new java.util.HashSet<>();
            session.sweepTerrain = 14;
            session.anchor = player.position();
            session.startedAt = now;
            session.remaining = elapsed;
            session.readyAt[spell.ordinal()] = now + AccessoryEffects.immediateCooldown(player, spell, Spellbook.cooldown(player, spell));
            playPose(player, spell, MagicNetwork.CastPhase.CHANNEL);
            return;
        } else if (spell == Spell.KAMEHAMEHA_QUICK && session.sustainRegular) {
            session.sweeping = true;
            session.sweepHits = new java.util.HashSet<>();
            session.startedAt = now;
            session.readyAt[spell.ordinal()] = now + AccessoryEffects.immediateCooldown(player, spell, Spellbook.cooldown(player, spell));
            playPose(player, spell, MagicNetwork.CastPhase.CHANNEL);
            return;
        } else HeavyKi.release(player, spell, elapsed, session.alternate);
        player.sendSystemMessage(net.minecraft.network.chat.Component.empty(), true);
        session.pending = null;
        if (!MasteredMagic.requiresOutcome(spell)) Spellbook.practice(player, spell);
        session.readyAt[spell.ordinal()] = now + AccessoryEffects.immediateCooldown(player, spell, Spellbook.cooldown(player, spell));
        playPose(player, spell, MagicNetwork.CastPhase.RELEASE);
    }

    static void playPose(ServerPlayer player, Spell spell, MagicNetwork.CastPhase phase) {
        playPose(player, spell, phase, 0);
    }

    static void playPose(ServerPlayer player, Spell spell, MagicNetwork.CastPhase phase, int elapsed) {
        if(!Speedster.handles(spell)&&(phase==MagicNetwork.CastPhase.START||phase==MagicNetwork.CastPhase.CHARGE))Speedster.resetCharge(player);
        if (phase == MagicNetwork.CastPhase.RELEASE || phase == MagicNetwork.CastPhase.CANCEL
                || phase == MagicNetwork.CastPhase.CHANNEL) AccessoryEffects.endWindup(player, spell);
        if(!MeleeTechniques.handles(spell)&&spell!=Spell.BLACK_FLASH&&(phase==MagicNetwork.CastPhase.START||phase==MagicNetwork.CastPhase.CHARGE
                ||phase==MagicNetwork.CastPhase.CHANNEL||phase==MagicNetwork.CastPhase.RELEASE))FightingStyles.interrupt(player);
        if(phase==MagicNetwork.CastPhase.RELEASE)AbilityTitles.release(player,spell);
        SpellReplay.pose(player, spell, phase);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                new MagicNetwork.Cast(player.getId(), spell.ordinal(), phase, elapsed));
        syncAccessoryCooldown(player, spell);
    }

    static void reportCooldowns(ServerPlayer player) {
        Session session = SESSIONS.get(player);
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            Spell spell = Spellbook.bound(player, slot);
            if (spell == null || BindingVow.locked(player, slot)) continue;
            long remaining = session == null || Spellbook.noCooldowns(player) ? 0
                    : Math.max(0, session.readyAt[spell.ordinal()] - player.level().getGameTime());
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.dummy.cooldown",
                    spell.nameText(), Spellbook.cooldown(player, spell) / 20f, remaining / 20f));
        }
    }

    /** Survival consumable: clear recovery timers without cancelling active casts or forms. */
    static void potionCooldowns(ServerPlayer player){
        AmonCombat.resetRecovery(player);
        Speedster.clearRecovery(player);
        FormRecovery.clear(player);
        BankaiRelics.resetRecoveryOnly(player);
        CombatControls.resetDodgeRecovery(player);
        Spellbook.domainCooldown(player,Spell.INFINITE_VOID,0);
        Spellbook.domainCooldown(player,Spell.SHRINE_DOMAIN,0);
        Session session=SESSIONS.get(player);
        if(session!=null&&session.level==player.level())Arrays.fill(session.readyAt,0);
        for(Spell spell:Spell.values())if(!spell.retired()&&spell!=Spell.HEIAN_ERA)sendCooldown(player,spell,0);
        HeianSupreme.sync(player);
    }
    static void resetCooldowns(ServerPlayer player) {
        AmonCombat.resetRecovery(player);
        HeavenlyMotion.clear(player);
        HeavenlySupreme.clear(player);
        HeavenlyReflexes.clear(player);
        SpatialMagic.resetRecovery(player);
        Speedster.clearRecovery(player);
        FormRecovery.clear(player);
        BankaiRelics.resetCooldowns(player);
        Spellbook.domainCooldown(player, Spell.INFINITE_VOID, 0);
        Spellbook.domainCooldown(player, Spell.SHRINE_DOMAIN, 0);
        sendCooldown(player, Spell.INFINITE_VOID, 0);
        sendCooldown(player, Spell.SHRINE_DOMAIN, 0);
        ExpansionMagic.clear(player);
        AnimeMagic.clear(player);
        IceMagic.clear(player);
        SpatialMagic.clear(player);
        Session session = SESSIONS.get(player);
        if (session != null) {
            if (session.pending != null) playPose(player, session.pending, MagicNetwork.CastPhase.CANCEL);
            session.pending = null;
            session.grasped = null;
            session.whip = null;
            session.afterstep = null;
            session.twinAnchor = null;
            Arrays.fill(session.readyAt, 0);
            session.dashReserves.clear();
            session.sonidoReserve = false;
            session.bankaiStep = false;
        }
        Spellbook.rearmMugetsu(player);
        UtilityMagic.clearRecall(player);
        PacketDistributor.sendToPlayer(player, new MagicNetwork.Cast(player.getId(), -1, MagicNetwork.CastPhase.RESET));
    }

    static void cancelForgotten(ServerPlayer player, List<Spell> stolen) {
        Session session = SESSIONS.get(player);
        if (session != null && session.pending != null && stolen.contains(session.pending)) interruptCast(player);
    }

    static void interruptCast(ServerPlayer player) {
        ClosedDomains.interruptFormation(player);
        if(BloodTechniques.edgePending(player))BloodTechniques.interrupt(player);
        Session session = SESSIONS.get(player);
        if (session == null || session.pending == null) return;
        if(session.pending==Spell.CROSS_FANG||session.pending==Spell.ENERGY_BARRAGE)MagicNetwork.effect(player,MagicNetwork.Effect.FULLBRING_CROSS_CHARGE,player.position(),player.position(),0);
        if (session.pending == Spell.BLOOD_BEAM) stopBeam(player, session, player.level().getGameTime());
        else playPose(player, session.pending, MagicNetwork.CastPhase.CANCEL);
        if (session.pending == Spell.CERO_DOBLE) session.dobleHits = null;
        session.hornCero=false;
        HollowInstinct.cancelWindow(player);
        session.pending = null;
        session.grasped = null;
        session.whip = null;
        session.anchor = null;
        session.purpleAim = null;
        session.sweeping = false;
        session.sweepHits = null;
    }

    static boolean furnaceCharging(ServerPlayer player) {
        Session session = SESSIONS.get(player);
        return session != null && session.level == player.level() && session.pending == Spell.FUGA
                && player.isAlive() && !CurtainVeils.noMagic(player);
    }

    static void prunePreset(ServerPlayer player) {
        if(HeavenlyRestriction.active(player)){HeavenlyMotion.prune(player);HeavenlySupreme.prune(player);}
        if(!Spellbook.equipped(player,Spell.RIFT_GATE))SpatialMagic.clear(player);
        if(!Spellbook.equipped(player,Spell.HEIAN_ERA))HeianSupreme.end(player);
        if(!Spellbook.equipped(player,Spell.TRUE_VASTO_LORDE))TrueVastoLorde.end(player);
        GumGumProgression.prune(player);
        VampireMagic.prune(player);
        DivineCombat.prune(player);
        Spell infernal = FireProgression.form(player);
        if (infernal != null && !FireProgression.equippedForm(player)) FireProgression.finishInfernal(player);
        DisciplineAwakening.prune(player);
        ElementalMagic.prune(player);
        GravityMagic.prune(player);
        EyeMagic.prune(player);
        AscendedMagic.prune(player);
        ShadowMagic.prune(player);
        ExplosiveTouch.prune(player);
        RitualSpells.prune(player);
        CursedMagic.prune(player);
        QuincyMagic.prune(player);
        StormMagic.prune(player);
        HollowRebirth.pruneRehearsal(player);
        Spell blood = BloodMagic.activeSpell(player);
        if (blood != null && !Spellbook.equipped(player, blood)) BloodMagic.end(player);
        BloodMagic.pruneAlternate(player);
        MasteredMagic.prune(player);
        HollowMagic.prune(player);
        if (!Spellbook.equipped(player, Spell.SUPER_SAIYAN)) SaiyanMagic.end(player);
        if (!Spellbook.equipped(player, Spell.KI_FLIGHT)) KiMagic.endFlight(player);
        else KiMagic.pruneAlternate(player);
        if (!Spellbook.equipped(player, Spell.FULLBRING_MANTLE)) Fullbring.endMantle(player);
        if(!Spellbook.equipped(player,Spell.FULLBRING_CLAD))FullbringManifest.endClad(player);
        UtilityMagic.prunePreset(player);
        ExpansionMagic.prunePreset(player);
        AnimeMagic.prunePreset(player);
        var session = SESSIONS.get(player);
        if (session == null) return;
        if (!Spellbook.alternateEquipped(player, Spell.FLASH_STEP)) session.afterstep = null;
        if (session.pending == null || session.hornCero&&session.pending==Spell.CERO&&TrueVastoLorde.active(player) || Spellbook.equipped(player, session.pending)
                && (!session.alternate || Spellbook.alternateEquipped(player, session.pending))) return;
        interruptCast(player);
    }

    private static boolean canCast(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator() && !player.isSleeping();
    }

    static boolean relicAvailable(ServerPlayer player) {return handAvailable(player,false);}
    static boolean heianHandsAvailable(ServerPlayer player){return HeianSupreme.active(player)&&handAvailable(player,true);}
    private static boolean handAvailable(ServerPlayer player,boolean independent) {
        var session = SESSIONS.get(player);
        return !CombatClashes.busy(player) && canCast(player) && !ClosedDomains.locked(player) && !ClosedDomains.forming(player)
                && (!ReverseTechnique.active(player)||independent&&ReverseTechnique.supremeSelf(player)) && !QuincyMagic.drawing(player) && !QuincyMagic.transforming(player)
                && !ElementalMagic.charging(player) && !StormMagic.charging(player) && !CursedMagic.taken(player)
                && (session == null || session.level != player.level() || session.pending == null||independent&&session.pending==Spell.FUGA);
    }

    static boolean canDrawPendant(ServerPlayer player) {
        if(HeavenlyRestriction.active(player))return false;
        var session = SESSIONS.get(player);
        return !CombatClashes.busy(player) && !BankaiRelics.busy(player) && canCast(player) && !ClosedDomains.locked(player) && !ClosedDomains.forming(player)
                && !Fullbring.sealed(player) && !TemporalMagic.locked(player)
                && !CurtainVeils.noMagic(player) && !GravityMagic.infinity(player) && !ReverseTechnique.active(player)
                && !CursedMagic.taken(player) && !StormMagic.charging(player) && !QuincyMagic.transforming(player)
                && !HollowRebirth.active(player) && !AscendedMagic.entering(player) && !VampireMagic.bat(player)
                && !ElementalMagic.charging(player) && (session == null
                || (session.level != player.level() || session.pending == null) && (Spellbook.noCooldowns(player)
                || session.readyAt[Spell.HEILIG_BOGEN.ordinal()] <= player.level().getGameTime()));
    }

    static void formEnded(ServerPlayer player, Spell spell) {
        int ticks=Spellbook.cooldown(player,spell);
        FormRecovery.end(player,spell,ticks);
        Session session = SESSIONS.get(player);
        if(session!=null && session.level==player.level()){
            session.readyAt[spell.ordinal()]=player.level().getGameTime()+ticks;
            sendCooldown(player,spell,ticks);
        }
    }

    static void clearLife(ServerPlayer player) {
        AmonForm.end(player);
        AmonCombat.cancelExtreme(player);
        Speedster.clear(player);
        FormRuntime.clear(player);
        TrueVastoLorde.end(player);
        HeianSupreme.end(player);
        DivineCombat.endRose(player);
        GravityShrine.clear(player);
        BankaiRelics.clear(player);
        SoulReaperShikai.endBankai(player);
        ClosedDomains.clear(player);
        WindMomentum.reset(player);
        AtmosphericCollapse.reset(player);
        SteamTechniques.clear(player);
        ElementalMagic.clear(player);
        FireProgression.clear(player);
        DisciplineAwakening.end(player, null);
        WaterTechniques.clear(player);
        MetalSwords.clear(player);
        LightningTechniques.clear(player);
        WindTechniques.clear(player);
        BloodTechniques.clear(player);
        TimeTechniques.clear(player);
        GravityMagic.clear(player);
        EyeMagic.clear(player);
        ReverseTechnique.clear(player);
        AscendedMagic.end(player);
        VampireMagic.clear(player);
        GumGumProgression.clear(player);
        ShadowMagic.clear(player);
        ExplosiveTouch.clear(player);
        RitualSpells.clear(player);
        CursedMagic.clear(player);
        QuincyMagic.clear(player);
        StormMagic.clear(player);
        HollowRebirth.end(player);
        ExpansionMagic.clear(player);
        AnimeMagic.clear(player);
        IceMagic.clear(player);
        SpatialMagic.clear(player);
        SESSIONS.remove(player);
        MasteredMagic.clear(player);
        BloodMagic.clearLife(player);
        HollowMagic.clearLife(player);
        SaiyanMagic.end(player);
        KiMagic.clearLife(player);
        Fullbring.clearLife(player);
        FinalExplosion.clear(player);
        UtilityMagic.clearRecall(player);
    }

    static void seal(ServerPlayer player) { stopMagic(player, true); }

    static void suppress(ServerPlayer player) {
        Speedster.clear(player);
        interruptCast(player);
        stopMagic(player, false);
    }

    private static void stopMagic(ServerPlayer player, boolean seal) {
        AmonForm.end(player);
        AmonCombat.cancelExtreme(player);
        DisciplineAwakening.end(player,Spell.FLOWING_RED_SCALES);
        FormRuntime.clear(player);
        TrueVastoLorde.end(player);
        HeianSupreme.end(player);
        DivineCombat.endRose(player);
        SoulReaperShikai.endBankai(player);
        clearDashReserves(player);
        WaterTechniques.clear(player);
        MetalSwords.clear(player);
        LightningTechniques.clear(player);
        WindTechniques.clear(player);
        BloodTechniques.clear(player);
        TimeTechniques.clear(player);
        ElementalMagic.clear(player);
        GravityMagic.clear(player);
        EyeMagic.clear(player);
        ReverseTechnique.clear(player);
        AscendedMagic.end(player);
        VampireMagic.clear(player);
        GumGumProgression.clear(player);
        ShadowMagic.clear(player);
        ExplosiveTouch.clear(player);
        RitualSpells.clear(player);
        CursedMagic.clear(player);
        QuincyMagic.clear(player);
        StormMagic.clear(player);
        HollowRebirth.end(player);
        MasteredMagic.clear(player);
        TargetLock.clear(player);
        BloodMagic.end(player);
        HollowMagic.end(player);
        SaiyanMagic.end(player);
        KiMagic.endFlight(player);
        if (seal) Fullbring.clearLife(player);
        else Fullbring.suppress(player);
        FinalExplosion.clear(player);
        UtilityMagic.seal(player);
        ExpansionMagic.clear(player);
        AnimeMagic.clear(player);
        IceMagic.clear(player);
        SpatialMagic.clear(player);
        player.removeEffect(MaxMod.WATER_WALKING);
        playPose(player, Spell.BLACK_FLASH, MagicNetwork.CastPhase.CANCEL);
        var session = SESSIONS.get(player);
        if (session == null) return;
        if (session.pending != null) playPose(player, session.pending, MagicNetwork.CastPhase.CANCEL);
        session.pending = null;
        session.whip = null;
        session.twinAnchor = null;
        session.anchor = null;
        session.grasped = null;
        session.updraft = false;
    }

    static void awakenSaiyan(ServerPlayer player) {
        DivineCombat.endRose(player);
        if (ClosedDomains.locked(player)) return;
        AscendedMagic.end(player);
        if (Fullbring.sealed(player) || HollowRebirth.active(player) || TemporalMagic.frozen(player)) return;
        QuincyMagic.clear(player);
        StormMagic.clear(player);
        Session session = SESSIONS.computeIfAbsent(player, key -> new Session());
        if (session.pending != null) {
            playPose(player, session.pending, MagicNetwork.CastPhase.CANCEL);
            session.pending = null;
            session.whip = null;
            session.grasped = null;
            session.anchor = null;
        }
        BloodMagic.end(player);
        HollowMagic.end(player);
        Fullbring.endMantle(player);
        if (!SaiyanMagic.active(player)) SaiyanMagic.begin(player);
    }

    /** A dimension change is not death or a new casting session. Keep recovery clocks,
     * discard spatial anchors and pending casts from the departing world. */
    static void transferSession(ServerPlayer player) {
        Session old = SESSIONS.get(player);
        if (old != null && old.level != player.level()) {
            long now = player.level().getGameTime();
            long oldNow = old.level == null ? now : old.level.getGameTime();
            Session next = new Session();
            next.level = player.level();
            for (int i = 0; i < old.readyAt.length; i++) {
                long remaining = Math.max(0, old.readyAt[i] - oldNow);
                next.readyAt[i] = remaining == 0 ? 0 : now + remaining;
            }
            if (old.pending == Spell.BLOOD_BEAM) {
                int index = Spell.BLOOD_BEAM.ordinal();
                next.readyAt[index] = Math.max(next.readyAt[index], now + Spellbook.cooldown(player, Spell.BLOOD_BEAM));
            }
            SESSIONS.put(player, next);
            if (old.pending != null) playPose(player, old.pending, MagicNetwork.CastPhase.CANCEL);
            var clocks = new it.unimi.dsi.fastutil.ints.IntArrayList();
            for (Spell spell : Spell.values()) {
                if (FormRecovery.managed(spell) || ClosedDomains.isDomain(spell)) continue;
                clocks.add(spell.ordinal());
                clocks.add((int)Math.min(Integer.MAX_VALUE, Math.max(0, next.readyAt[spell.ordinal()] - now)));
            }
            PacketDistributor.sendToPlayer(player, new MagicNetwork.CooldownClock(clocks.toIntArray()));
        }
    }

    static void transferDimension(ServerPlayer player) {
        transferSession(player);
        SaiyanMagic.transfer(player);
        AscendedMagic.transfer(player);
        DisciplineAwakening.transfer(player);
        ExpansionMagic.transfer(player);
        HollowMagic.transfer(player);
        BloodMagic.transfer(player);
        FireProgression.transfer(player);
        Fullbring.transfer(player);
        FullbringManifest.transfer(player);
        QuincyMagic.transfer(player);
        WindTechniques.transfer(player);
        LightningTechniques.transfer(player);
        GravityMagic.transfer(player);
        CursedMagic.transfer(player);
        ExplosiveTouch.transfer(player);
        KiMagic.transfer(player);
        BankaiRelics.dimensionTransfer(player);
        TrueVastoLorde.transfer(player);
        HeianSupreme.transfer(player);
        HollowRebirth.transfer(player);
        DivineCombat.transfer(player);
        SoulReaperShikai.transfer(player);
        BloodResonance.transfer(player);
        UtilityMagic.transferScans(player);
        VampireMagic.transfer(player);
        ElementalMagic.transfer(player);
        Dangai.transfer(player);
        Spellbook.sync(player);
    }

    static void syncRespawn(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new MagicNetwork.Cast(player.getId(), -1, MagicNetwork.CastPhase.RESPAWN));
    }

    static void tick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        DimensionalGates.tick(level);
        CurtainVeils.tick(level);
        ClosedDomains.tick(level, now);
        TemporalMagic.tick(level);
        CombatFlow.tick(level);
        TimeTechniques.tick(level);
        EyeMagic.tickPocket(level);
        EyeMagic.tickDrops(level);
        GravityMagic.tickWeights(level);
        CajaPrison.tick(level);
        ElementalMagic.tickBurns(level);
        WindTechniques.tick(level);
        var animeReady = new java.util.HashSet<ServerPlayer>();
        // A successful Rift Gate can remove its owner from this level's live player list.
        for (ServerPlayer player : java.util.List.copyOf(level.players())) {
            if(player.level()!=level)continue;
            Speedster.tick(player);
            if(HeavenlyRestriction.active(player)){
                HeavenlyRestriction.enforce(player);HeavenlyPhysiology.tick(player);HeavenlyReflexes.tick(player);HeavenlyMotion.tick(player);HeavenlySupreme.tick(player);CombatControls.tick(player);continue;
            }
            TrueVastoLorde.tick(player);
            FormRuntime.tick(player);
            MeleeTechniques.tick(player);
            HeianSupreme.tick(player);
            CombatControls.tick(player);
            FightingStyles.tick(player);
            DivineCombat.tick(player);
            GravityShrine.tick(player);
            EyeMagic.progressionTick(player);
            BankaiRelics.tick(player);
            Dangai.tick(player);
            DangaiPreview.tick(player);
            SpellReplay.tick(player);
            FireProgression.tick(player);
            WindPassives.tick(player);
            WindMomentum.tick(player);
            AtmosphericCollapse.tick(player);
            PrimordialTide.tick(player);
            SteamTechniques.tick(player);
            WindProgression.trackDescent(player);
            DisciplineAwakening.tick(player);
            FlowingScales.idle(player);
            FurnaceMagic.tick(player);
            HollowRebirth.tick(player);
            HuecoMagic.tickGuard(player);
            if (TemporalMagic.frozen(player)) {
                BloodTechniques.interrupt(player);
                Session held = SESSIONS.get(player);
                if (held != null && held.level == level && held.pending == Spell.CERO_DOBLE && held.dobleHits != null) {
                    interruptCast(player);
                } else if (held != null && held.level == level && held.pending != null) {
                    held.startedAt++;
                    held.releaseAt++;
                }
                continue;
            }
            VampireMagic.tick(player);
            GumGumProgression.tick(player);
            if (CurtainVeils.noMagic(player)) {
                ReverseTechnique.clear(player);
                EyeMagic.clear(player);
                QuincyMagic.clear(player);
                BloodTechniques.clear(player);
                var active = SESSIONS.get(player);
                if (active != null && active.pending == Spell.BLOOD_BEAM) stopBeam(player, active, now);
                if (active != null && (active.pending == Spell.STEAM_BEAM || active.pending == Spell.FIREBALL
                        || active.pending == Spell.FUGA || active.pending == Spell.HOLLOW_PURPLE
                        || active.pending == Spell.KAMEHAMEHA_QUICK || active.pending == Spell.CERO_DOBLE
                        || active.pending == Spell.CERO || active.pending == Spell.GRAN_REY_CERO)) interruptCast(player);
                TargetLock.tick(player);
                continue;
            }
            ReverseTechnique.tick(player);
            if (TimeTechniques.accelerating(player)) hastenCooldowns(player, now);
            WaterTechniques.tick(player);
            MetalSwords.tick(player);
            LightningTechniques.tick(player);
            BloodTechniques.tick(player);
            BloodVitality.tick(player);
            ElementalMagic.tick(player);
            GravityMagic.tick(player);
            EyeMagic.tick(player);
            AscendedMagic.tick(player);
            ShadowMagic.tick(player);
            ExplosiveTouch.tick(player);
            if (HollowRebirth.entering(player) || AscendedMagic.entering(player)) continue;
            CursedMagic.tick(player);
            if (CursedMagic.taken(player)) continue;
            QuincyMagic.tick(player);
            StormMagic.tick(player);
            RitualSpells.tick(player);
            RitualEffects.tick(player);
            if (PlayerClass.ENABLED) ClassSkills.tick(player);
            MasteredMagic.tick(player);
            TargetLock.tick(player);
            BloodMagic.tick(player);
            HollowMagic.tick(player);
            EndVoidDiscovery.tick(player);
            SaiyanMagic.tick(player);
            UtilityMagic.tickScans(player);
            UtilityMagic.tickFeatherfall(player);
            KiMagic.tick(player);
            ExpansionMagic.tick(player);
            AnimeMagic.tick(player);
            IceMagic.tick(player);
            SpatialMagic.tick(player);
            if(player.level()!=level)continue;
            animeReady.add(player);
            Fullbring.tick(player);
            FinalExplosion.tick(player);
            Session session = SESSIONS.get(player);
            if (session == null) continue;
            if (session.level != level || !canCast(player)) {
                if (session.pending != null) {
                    if (session.pending == Spell.BLOOD_BEAM) stopBeam(player, session, now);
                    else if (session.level == level) playPose(player, session.pending, MagicNetwork.CastPhase.CANCEL);
                }
                session.pending = null;
                session.grasped = null;
                session.whip = null;
                session.twinAnchor = null;
                session.updraft = false;
                continue;
            }
            tickTwinAnchor(player, session, now);
            tickCast(level, player, session, now);
            if (session.updraft) {
                if (player.onGround() && now - session.liftAt >= 8
                        || player.isInWater() || player.isFallFlying() || player.isPassenger()) {
                    session.updraft = false;
                    if (player.onGround() && now - session.liftAt >= 8 && session.liftOrigin != null
                            && player.position().distanceToSqr(session.liftOrigin) >= 16) Spellbook.practice(player, Spell.UPDRAFT);
                } else {
                    player.fallDistance = 0;
                    if (!player.hasEffect(MobEffects.SLOW_FALLING)) {
                        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 8, 0, false, false, false));
                    }
                    if (now % 4 == 0) ring(level, player.position().add(0, 0.4, 0), 0.78, Spell.UPDRAFT, 8);
                }
            }
        }
        CombatClashes.tick(level);
        ChargeAnchor.finishTick(level, now);
        CombatInteractions.tick(level, animeReady);
        FurnaceMagic.advanceContacts(level);
        ElementalMagic.advanceContacts(level);
        LightningTechniques.advanceContacts(level);
        BloodTechniques.advanceContacts(level);
        FireAvatar.advanceContacts(level);
        AnimeMagic.advanceContacts(level, animeReady);
        BankaiRelics.tickShots(level);
        AdvancedMagic.tickShots(level);
        HeavyKi.tick(level);
        List<Shot> shots = SHOTS.get(level);
        if (shots == null) return;
        for (var iterator = shots.listIterator(); iterator.hasNext();) {
            Shot shot = advance(level, iterator.next());
            if (shot == null) iterator.remove();
            else iterator.set(shot);
        }
        if (shots.isEmpty()) SHOTS.remove(level);
    }

    private static void hastenCooldowns(ServerPlayer player, long now) {
        Speedster.reduceShared(player,5,false);
        var session = SESSIONS.get(player);
        if (session == null) return;
        for (int i = 0; i < session.readyAt.length; i++)
            if (session.readyAt[i] > now) session.readyAt[i] = Math.max(now, session.readyAt[i] - 5);
        if (now % 4 == 0) {
            var slots = new it.unimi.dsi.fastutil.ints.IntArrayList(Spell.SLOT_COUNT * 2);
            for (int i = 0; i < Spell.SLOT_COUNT; i++) {
                var spell = Spellbook.bound(player, i);
                if (spell == null) continue;
                slots.add(spell.ordinal());
                if(Speedster.shared(spell)){slots.add(Speedster.sharedRemaining(player));continue;}
                if(spell==Spell.RIFT_GATE){slots.add(SpatialMagic.recovery(player));continue;}
                if(spell==Spell.HEIAN_ERA){slots.add(HeianSupreme.remaining(player));continue;}
                if(spell.djinn()){slots.add(AmonCombat.remaining(player,spell));continue;}
                if(FormRecovery.managed(spell)){var form=FormRuntime.active(player);slots.add(form!=null&&(form.spell()==spell||FireProgression.isForm(form.spell())&&FireProgression.isForm(spell))?0:Math.max(FormRecovery.remaining(player,spell),(int)Math.max(0,session.readyAt[spell.ordinal()]-now)));continue;}
                slots.add(session.dashReserves.contains(spell) || spell == Spell.SONIDO && session.sonidoReserve
                        || spell == Spell.FLASH_STEP && session.bankaiStep
                        ? 0 : (int) Math.max(0, session.readyAt[spell.ordinal()] - now));
            }
            PacketDistributor.sendToPlayer(player, new MagicNetwork.CooldownClock(slots.toIntArray()));
        }
    }

    private static void tickTwinAnchor(ServerPlayer player, Session session, long now) {
        if (session.twinAnchor == null) return;
        if (player.isFallFlying() || player.isPassenger()
                || player.onGround() && (session.twinAirborne || now - session.twinStarted > BlackWhip.PULL_TICKS)) {
            session.twinAnchor = null;
        } else if (!player.onGround() && !session.twinAirborne) {
            session.twinAirborne = true;
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.twin_anchor_ready"), true);
        }
    }

    private static boolean chargeAnchored(ServerPlayer player, Session session, long now) {
        if (session.pending == null || session.sweeping) return false;
        long elapsed = now - session.startedAt;
        return switch (session.pending) {
            case SPIRIT_BALL, KAMEHAMEHA, DESTRUCTO_DISC,
                    SUDO_VASTO_LORDE, SUPER_SAIYAN, DRAGON_FIST, ENERGY_BARRAGE, FINAL_EXPLOSION,
                    HAMON_OVERDRIVE, SPECIAL_BEAM_CANNON, SENBONZAKURA_KAGEYOSHI, FULL_POWER_GETSUGA -> true;
            case KAMEHAMEHA_QUICK, DESTRUCTO_DISC_QUICK -> HeavyKi.quickChargeTime(player, session.pending) >= 20;
            case CERO, GRAN_REY_CERO, CERO_DOBLE -> session.remaining >= 20 && elapsed < session.remaining;
            case FIREBALL -> session.chargedFireball && now < session.releaseAt;
            default -> false;
        };
    }

    private static void tickCast(ServerLevel level, ServerPlayer player, Session session, long now) {
        if (session.pending == null) return;
        if (chargeAnchored(player, session, now) && !ChargeAnchor.hold(player, session.pending)) {
            interruptCast(player);
            return;
        }
        int elapsed = (int) (now - session.startedAt);
        switch (session.pending) {
            case HAKAI, GOD_SPLIT_CUT, BLACK_KAMEHAMEHA, DIVINE_RIFT -> {
                Spell spell=session.pending;
                if(!DivineCombat.canStart(player,spell)){interruptCast(player);return;}
                if(now<session.releaseAt){if(elapsed%4==0)DivineCombat.charge(player,spell);return;}
                session.pending=null;
                DivineCombat.release(player,spell);
                recover(player,spell);
                playPose(player,spell,MagicNetwork.CastPhase.RELEASE);
            }
            case SUDO_VASTO_LORDE -> {
                if (!player.onGround() || player.isPassenger()) {
                    interruptCast(player);
                } else if (elapsed >= Spell.SUDO_VASTO_WINDUP) {
                    session.pending = null;
                    AscendedMagic.end(player);
                    QuincyMagic.endForm(player);
                    Fullbring.endMantle(player);
                    BloodMagic.end(player);
                    SaiyanMagic.end(player);
                    HollowMagic.end(player);
                    if (HollowMagic.begin(player, Spell.SUDO_VASTO_LORDE)) {
                        int ticks = Spellbook.cooldown(player, Spell.SUDO_VASTO_LORDE);
                        session.readyAt[Spell.SUDO_VASTO_LORDE.ordinal()] = now + ticks;
                        sendCooldown(player, Spell.SUDO_VASTO_LORDE, ticks);
                        playPose(player, Spell.SUDO_VASTO_LORDE, MagicNetwork.CastPhase.RELEASE);
                    }
                }
            }
            case FUGA -> {
                if (!CursedMagic.knowsFuga(player) || player.isPassenger() || player.isFallFlying()
                        || !level.noCollision(player, player.getBoundingBox().move(session.anchor.subtract(player.position())))) {
                    interruptCast(player);
                    return;
                }
                Vec3 at = session.anchor;
                if (at.distanceToSqr(player.position()) > .0025) player.teleportTo(at.x, at.y, at.z);
                player.setDeltaMovement(Vec3.ZERO);
                player.hurtMarked = true;
                player.resetFallDistance();
                if (elapsed < Spell.FUGA_WINDUP) FurnaceMagic.charge(player, elapsed, session.blackFuga);
                else {
                    session.pending = null;
                    session.anchor = null;
                    FurnaceMagic.release(player, session.blackFuga);
                    playPose(player, Spell.FUGA, MagicNetwork.CastPhase.RELEASE);
                }
            }
            case STEAM_BEAM -> {
                if (elapsed >= session.steamDuration || CurtainVeils.noMagic(player)) session.pending = null;
                else if (elapsed % 2 == 0) AdvancedMagic.steam(player, elapsed, session.focusedSteam, session.steamProfile, session.steamBudget);
            }
            case FULLBRING_GETSUGA -> {
                if(!Fullbring.active(player)||!Spellbook.equipped(player,Spell.FULLBRING_GETSUGA)){interruptCast(player);return;}
                if(now>=session.releaseAt){session.pending=null;if(FullbringProjectiles.launch(player,Spell.FULLBRING_GETSUGA,6,1)){recover(player,Spell.FULLBRING_GETSUGA);playPose(player,Spell.FULLBRING_GETSUGA,MagicNetwork.CastPhase.RELEASE);}else playPose(player,Spell.FULLBRING_GETSUGA,MagicNetwork.CastPhase.CANCEL);}
                else if (elapsed % 2 == 0) {
                    Vec3 hand = Fullbring.badgeOrigin(player);
                    float progress = (elapsed + 1f) / (session.releaseAt - session.startedAt);
                    MagicNetwork.effect(player, MagicNetwork.Effect.FULLBRING_GOLD_CHARGE,
                            hand, hand.add(player.getLookAngle()), progress);
                }
            }
            case CRESCENT_FANG -> {
                if(!Fullbring.canManifestBadge(player)||!Spellbook.equipped(player,Spell.CRESCENT_FANG))interruptCast(player);
                else if(elapsed>=30)releaseFullbringBlast(player,session,now);
            }
            case SPIRIT_BALL -> {
                AdvancedMagic.chargeSpirit(player, elapsed);
            }
            case KAMEHAMEHA, DESTRUCTO_DISC -> {
                if (!session.sweeping) HeavyKi.charge(player, session.pending, elapsed);
                else {
                    Vec3 shift = session.anchor.subtract(player.position());
                    if (elapsed >= 40 || player.isPassenger() || player.isFallFlying()
                            || !level.noCollision(player, player.getBoundingBox().move(shift))) interruptCast(player);
                    else {
                        if (shift.lengthSqr() > .01) player.teleportTo(session.anchor.x, session.anchor.y, session.anchor.z);
                        player.setDeltaMovement(Vec3.ZERO);
                        if (elapsed % 2 == 0)
                            session.sweepTerrain -= HeavyKi.sweep(player, session.remaining, session.sweepHits, session.sweepTerrain);
                    }
                }
            }
            case KAMEHAMEHA_QUICK -> {
                if (session.sweeping) {
                    if (elapsed >= 24 || player.isPassenger() || player.isFallFlying()) interruptCast(player);
                    else if (elapsed % 3 == 0) HeavyKi.regularBeam(player, .85f, session.alternate, true, session.sweepHits);
                    break;
                }
                int windup = HeavyKi.quickChargeTime(player, Spell.KAMEHAMEHA_QUICK);
                if (elapsed >= windup) releaseCharged(player, session, now);
                else HeavyKi.charge(player, Spell.KAMEHAMEHA_QUICK, elapsed);
            }
            case DESTRUCTO_DISC_QUICK -> {
                Spell spell = session.pending;
                if (elapsed >= HeavyKi.quickChargeTime(player, spell)) releaseCharged(player, session, now);
                else HeavyKi.charge(player, spell, elapsed);
            }
            case HOLLOW_PURPLE -> {
                if (session.anchor == null || session.purpleAim == null || player.isPassenger() || player.isFallFlying()
                        || player.getAbilities().flying || !level.noCollision(player,player.getBoundingBox().move(session.anchor.subtract(player.position())))
                        || level.noCollision(player,player.getBoundingBox().move(session.anchor.subtract(player.position()).add(0,-.14,0)))) {
                    interruptCast(player);return;
                }
                if(session.anchor.distanceToSqr(player.position())>.0025)player.teleportTo(session.anchor.x,session.anchor.y,session.anchor.z);
                player.setDeltaMovement(Vec3.ZERO);player.hurtMarked=true;player.resetFallDistance();
                if (elapsed >= Spell.DIRECT_PURPLE_WINDUP) {
                    AnimeMagic.releasePurple(player,session.purpleAim);
                    session.pending = null;
                    session.anchor = null;
                    session.purpleAim = null;
                    playPose(player, Spell.HOLLOW_PURPLE, MagicNetwork.CastPhase.RELEASE);
                }
            }
            case BLOOD_BEAM -> tickBeam(player, session, now, elapsed);
            case HAMON_OVERDRIVE, SPECIAL_BEAM_CANNON, SENBONZAKURA_KAGEYOSHI -> {
                Spell spell = session.pending;
                int windup = AnimeMagic.windup(spell);
                int actual = session.remaining > 0 ? session.remaining : windup;
                if (elapsed >= actual) {
                    AnimeMagic.release(player, spell, session.alternate);
                    if (!MasteredMagic.requiresOutcome(spell) && spell != Spell.HAMON_OVERDRIVE) Spellbook.practice(player, spell);
                    session.pending = null;
                    playPose(player, spell, MagicNetwork.CastPhase.RELEASE);
                } else if (elapsed != 0) AnimeMagic.charge(player, spell, elapsed * windup / actual);
            }
            case SUPER_SAIYAN -> {
                if (player.isPassenger() || player.isFallFlying()) {
                    session.pending = null;
                    playPose(player, Spell.SUPER_SAIYAN, MagicNetwork.CastPhase.CANCEL);
                } else if (elapsed >= Spell.SAIYAN_WINDUP) {
                    session.pending = null;
                    QuincyMagic.endForm(player);
                    AscendedMagic.end(player);
                    BloodMagic.end(player);
                    HollowMagic.end(player);
                    Fullbring.endMantle(player);
                    SaiyanMagic.begin(player);
                } else SaiyanMagic.charge(player, elapsed);
            }
            case FULL_POWER_GETSUGA -> {
                Spell spell = Spell.FULL_POWER_GETSUGA;
                if (!SoulReaperShikai.canGetsuga(player) || !Spellbook.knows(player, spell) || CurtainVeils.noMagic(player)) {
                    interruptCast(player);
                } else if (elapsed >= session.remaining) {
                    session.pending = null;
                    ChargeAnchor.release(player);
                    boolean released = SoulReaperShikai.getsuga(player, spell);
                    playPose(player, spell, released ? MagicNetwork.CastPhase.RELEASE : MagicNetwork.CastPhase.CANCEL);
                } else SoulReaperShikai.chargeFullGetsuga(player, elapsed);
            }
            case CROSS_FANG, ENERGY_BARRAGE -> {
                Spell spell=session.pending;
                if((spell==Spell.CROSS_FANG?!FullbringManifest.form(player):!Fullbring.active(player))||!Spellbook.equipped(player,spell)){interruptCast(player);return;}
                if(now>=session.releaseAt){session.pending=null;boolean released=spell==Spell.CROSS_FANG?Fullbring.cross(player):Fullbring.barrage(player);
                    MagicNetwork.effect(player,MagicNetwork.Effect.FULLBRING_CROSS_CHARGE,player.position(),player.position(),0);
                    if(released){recover(player,spell);playPose(player,spell,MagicNetwork.CastPhase.RELEASE);}else playPose(player,spell,MagicNetwork.CastPhase.CANCEL);
                }else Fullbring.chargeCross(player, spell, elapsed, session.releaseAt - session.startedAt);
            }
            case DRAGON_FIST -> {
                if (elapsed >= Spell.DRAGON_FIST_WINDUP) {
                    ExpansionMagic.dragonStrike(player);
                    Spellbook.practice(player, Spell.DRAGON_FIST);
                    session.pending = null;
                    playPose(player, Spell.DRAGON_FIST, MagicNetwork.CastPhase.RELEASE);
                } else ExpansionMagic.dragonCharge(player, elapsed);
            }
            case BLACK_WHIP -> {
                boolean attached = session.alternate ? elapsed < 80 && BlackWhip.swing(player, session.whip, elapsed)
                        : elapsed < BlackWhip.PULL_TICKS && BlackWhip.pull(player, session.whip, elapsed);
                if (!attached) {
                    session.pending = null;
                    session.whip = null;
                }
            }
            case FINAL_EXPLOSION -> {
                if (player.isPassenger() || player.isFallFlying()) {
                    session.pending = null;
                    playPose(player, Spell.FINAL_EXPLOSION, MagicNetwork.CastPhase.CANCEL);
                } else if (elapsed >= Spell.FINAL_EXPLOSION_WINDUP) {
                    session.pending = null;
                    boolean released = FinalExplosion.release(player);
                    if (released) Spellbook.practice(player, Spell.FINAL_EXPLOSION);
                    playPose(player, Spell.FINAL_EXPLOSION, released ? MagicNetwork.CastPhase.RELEASE : MagicNetwork.CastPhase.CANCEL);
                } else FinalExplosion.charge(player, elapsed);
            }
            case CERO, GRAN_REY_CERO, CERO_DOBLE -> {
                Spell spell = session.pending;
                int windup = session.remaining;
                if(spell==Spell.CERO&&session.hornCero){
                    if(!TrueVastoLorde.active(player)||!CombatControls.valid(player)||!player.getMainHandItem().isEmpty()||!player.getOffhandItem().isEmpty()){interruptCast(player);break;}
                    if(elapsed<windup)HuecoMagic.hornCharge(player,elapsed,windup);
                    else if(now>=session.releaseAt){session.hornCero=false;session.pending=null;HuecoMagic.hornFire(player);AccessoryEffects.endWindup(player,spell);AbilityTitles.release(player,spell);syncAccessoryCooldown(player,spell);}
                    break;
                }
                if (spell == Spell.CERO_DOBLE && session.dobleHits != null) {
                    int rotation = elapsed - windup;
                    if (HollowProgression.profile(player) != session.dobleProfile || player.isPassenger()) {
                        interruptCast(player);
                    } else if (rotation < 0) {
                        HuecoMagic.dobleCharge(player, elapsed, windup);
                    } else if (rotation < session.dobleRotation) {
                        if (rotation == 0) playPose(player, spell, MagicNetwork.CastPhase.CHANNEL);
                        player.setDeltaMovement(0, player.getDeltaMovement().y, 0);
                        player.setSprinting(false);
                        HuecoMagic.dobleSweep(player, session.dobleProfile, session.dobleYaw, rotation, session.dobleRotation, session.dobleHits);
                    } else if (rotation == session.dobleRotation) {
                        playPose(player, spell, MagicNetwork.CastPhase.RELEASE);
                    } else if (rotation >= session.dobleRotation + session.dobleRecovery) {
                        if(session.dobleProfile==HollowProgression.Profile.SUPREME)HollowInstinct.dobleFinished(player,!session.dobleHits.isEmpty());
                        session.dobleHits = null;
                        session.pending = null;
                    }
                    break;
                }
                if (elapsed < windup) {
                    HuecoMagic.charge(player, spell, elapsed, windup);
                } else if (now >= session.releaseAt) {
                    if (spell == Spell.CERO_DOBLE) HuecoMagic.dobleBurst(player, session.releaseAt != session.startedAt + windup);
                    else HuecoMagic.fire(player, spell, session.alternate);
                    if (spell == Spell.CERO_DOBLE && session.releaseAt == session.startedAt + windup) {
                        session.releaseAt = now + 11;
                    } else {
                        if (!MasteredMagic.requiresOutcome(spell)) Spellbook.practice(player, spell);
                        session.pending = null;
                        playPose(player, spell, MagicNetwork.CastPhase.RELEASE);
                    }
                }
            }
            case DECAY_GRASP -> {
                if (elapsed >= session.remaining || !session.grasped.isAlive()) {
                    session.pending = null;
                    session.grasped = null;
                } else if (elapsed % 3 == 0) {
                    AdvancedMagic.holdGrasp(player, session.grasped);
                }
            }
            case FIREBALL, WATER_BULLETS -> {
                if (now < session.releaseAt) {
                    if (session.pending == Spell.FIREBALL) kindle(level, player, session.fireball.black(), Math.clamp(elapsed/(float)Math.max(1,session.releaseAt-session.startedAt),0,1));
                    return;
                }
                boolean fire = session.pending == Spell.FIREBALL;
                if (!fire && session.waterBarrage != PrimordialTide.Profile.ORDINARY) {
                    double phase = (WaterBalance.BARRAGE.get() - session.remaining) * Math.TAU / WaterBalance.BARRAGE.get();
                    Vec3 focus = player.getEyePosition().add(0, -.30, 0);
                    double radius = session.waterBarrage == PrimordialTide.Profile.LIQUID ? .86 : .62;
                    Vec3 origin = focus.add(Math.cos(phase) * radius, .10 * Math.sin(phase * 2), Math.sin(phase) * radius);
                    Vec3 aim = TargetLock.aim(player, origin);
                    if (AdvancedMagic.trace(player, focus, origin).distanceToSqr(origin) > .04) origin = focus;
                    SHOTS.computeIfAbsent(level, key -> new ArrayList<>()).add(new Shot(player.getId(),
                            Spell.WATER_BULLETS, origin, aim.scale(2.7 * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.PROJECTILE_SPEED)), AccessoryRolls.projectileLife(player, 18), false, FireProgression.Cast.NORMAL, .55f,
                            CombatInteractions.budget(player, Spell.WATER_BULLETS, 2 * .55f), session.shotBudget));
                    MagicNetwork.effect(player, MagicNetwork.Effect.WATER_DRAW, focus, origin.add(aim.scale(.3)), .7f);
                } else launch(level, player, session.pending, 0, fire ? 44 : 18, fire && session.chargedFireball,
                        fire ? session.fireball : FireProgression.Cast.NORMAL);
                if (fire) {
                    playPose(player, Spell.FIREBALL, MagicNetwork.CastPhase.RELEASE);
                    finishFireCast(player, Spell.FIREBALL, session.fireball);
                }
                session.releaseAt = now + 3;
                if (--session.remaining == 0) session.pending = null;
            }
            default -> session.pending = null;
        }
    }

    private static void tickBeam(ServerPlayer player, Session session, long now, int elapsed) {
        Vec3 shift = session.anchor.subtract(player.position());
        if (player.isPassenger() || player.isFallFlying() || shift.lengthSqr() > 0.0025
                && !player.level().noCollision(player, player.getBoundingBox().move(shift))) {
            stopBeam(player, session, now);
            return;
        }
        if (shift.lengthSqr() > 0.0025) player.teleportTo(session.anchor.x, session.anchor.y, session.anchor.z);
        player.setDeltaMovement(Vec3.ZERO);
        int channel = elapsed - session.remaining;
        if (channel < 0) {
            if (elapsed % 2 == 0) BloodMagic.gatherBeam(player);
            return;
        }
        int freeTicks = Spell.BLOOD_BEAM_FREE_TICKS + Spellbook.rank(player, Spell.BLOOD_BEAM) * 10;
        if (!player.getAbilities().instabuild && channel >= freeTicks) {
            var food = player.getFoodData();
            if ((channel - freeTicks) % 20 == 0) {
                food.setFoodLevel(Math.max(0, food.getFoodLevel() - 1));
                food.setSaturation(Math.min(food.getSaturationLevel(), food.getFoodLevel()));
            }
            if (food.getFoodLevel() == 0) {
                stopBeam(player, session, now);
                return;
            }
        }
        if (channel == 0) {
            int bloodCost = BloodVitality.cost(player, Spell.BLOOD_BEAM);
            if (!BloodVitality.affordable(player, bloodCost)) {
                stopBeam(player, session, now);
                return;
            }
            BloodVitality.spend(player, bloodCost);
            playPose(player, Spell.BLOOD_BEAM, MagicNetwork.CastPhase.CHANNEL);
        }
        if (channel % 2 == 0) BloodMagic.beam(player, channel % 10 == 0, channel == 0, session.bloodBudget);
    }

    private static void stopBeam(ServerPlayer player, Session session, long now) {
        session.pending = null;
        session.anchor = null;
        session.readyAt[Spell.BLOOD_BEAM.ordinal()] = now + Spellbook.cooldown(player, Spell.BLOOD_BEAM);
        playPose(player, Spell.BLOOD_BEAM, MagicNetwork.CastPhase.CANCEL);
    }

    private static void kindle(ServerLevel level, ServerPlayer player, boolean black,float progress) {
        Vec3 look = player.getLookAngle();
        double side = player.getMainArm() == HumanoidArm.RIGHT ? 0.44 : -0.44;
        Vec3 focus = player.getEyePosition().add(look.scale(0.95))
                .add(look.cross(new Vec3(0, 1, 0)).normalize().scale(side)).add(0, -0.25, 0);
        if (black) {
            MagicNetwork.studioEffect(player, MagicNetwork.Effect.BLACK_BURN, focus.add(0, -.25, 0), focus.add(0, .35, 0), -.85f,MagicNetwork.VisualOrigin.FIREBALL_BLACK_CHARGE,progress);
            return;
        }
        if(!VeilFxNetwork.fireballParticles(level,focus,progress)){
            particle(level, focus, ParticleTypes.FLAME, 4, 0.14);
            particle(level, focus, dust(Spell.FIREBALL, 1.2f), 3, 0.10);
        }
    }

    private static void launch(ServerLevel level, ServerPlayer player, Spell spell) {
        launch(level, player, spell, 0, spell == Spell.FIREBALL ? 44 : 18);
    }

    private static void launch(ServerLevel level, ServerPlayer player, Spell spell, double angle, int lifetime) {
        launch(level, player, spell, angle, lifetime, false, FireProgression.Cast.NORMAL);
    }

    private static void launch(ServerLevel level, ServerPlayer player, Spell spell, double angle, int lifetime, boolean charged,
                               FireProgression.Cast heat) {
        boolean fire = spell == Spell.FIREBALL;
        Vec3 origin = player.getEyePosition().add(0, -0.16, 0);
        Vec3 aim = TargetLock.aim(player, origin).yRot((float) angle);
        double speed = charged ? 1.42 : fire ? 1.05 : 2.5 + .18 * Spellbook.rank(player, spell);
        SHOTS.computeIfAbsent(level, key -> new ArrayList<>()).add(
                new Shot(player.getId(), spell, origin, aim.scale(speed * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.PROJECTILE_SPEED)), AccessoryRolls.projectileLife(player, lifetime), charged, heat, 1,
                        CombatInteractions.budget(player, spell, (charged ? 10 : fire ? 6 : 2) * heat.damageMultiplier() * heat.scale()),
                        SESSIONS.get(player).shotBudget));
        level.playSound(null, player.blockPosition(), fire ? SoundEvents.BLAZE_SHOOT : SoundEvents.FISHING_BOBBER_THROW,
                SoundSource.PLAYERS, fire ? 0.9f : 0.7f, fire ? 0.85f : 1.6f);
    }

    private static Shot advance(ServerLevel level, Shot shot) {
        if (shot.contact!=null&&shot.contact.cancelled) return null;
        if (shot.contact!=null&&shot.contact.held) return shot;
        if (shot.life <= 0 || !(level.getEntity(shot.owner) instanceof ServerPlayer owner)) return null;
        if (ClosedDomains.locked(owner)) return null;
        if (TemporalMagic.frozen(owner)) return shot;
        Vec3 start = shot.position;
        Vec3 end = start.add(shot.velocity);
        if (!level.hasChunkAt(BlockPos.containing(end))) return null;
        var block = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
        Vec3 limit = block.getLocation();
        Vec3 domainBoundary = ClosedDomains.barrier(level, start, limit);
        if (domainBoundary != null) limit = domainBoundary;
        Vec3 barrier = ExpansionMagic.barrierHit(level, owner, start, limit);
        if (barrier != null) limit = barrier;
        boolean fire = shot.spell == Spell.FIREBALL;
        float projectileScale = (shot.charged ? 1.7f : 1)
                * (shot.heat.awakened() ? FireBalance.AWAKENED_FIREBALL_SIZE.get().floatValue() : 1) * shot.heat.scale();
        float sizeBonus = AccessoryRolls.multiplier(owner, AccessoryRolls.Stat.TECHNIQUE_RADIUS);
        projectileScale *= sizeBonus;
        float hitRadius = fire ? .24f * projectileScale : .15f * sizeBonus;
        var hit = ProjectileUtil.getEntityHitResult(level, owner, start, limit, new AABB(start, limit).inflate(hitRadius + .5),
                entity -> entity != owner && entity instanceof LivingEntity living && living.isAlive()
                        && entity.isPickable() && !entity.isSpectator()
                        && CurtainVeils.projectileHit(level, start, living.getBoundingBox().getCenter()) == null
                        && ClosedDomains.barrier(level, start, living.getBoundingBox().getCenter()) == null
                        && !ExpansionMagic.shielded(level, owner, start, living)
                        && (!(entity instanceof ServerPlayer target) || owner.canHarmPlayer(target)),
                hitRadius);
        Vec3 impact = hit == null ? limit : hit.getLocation();
        if (fire) {
            float size = projectileScale;
            if (shot.heat.black()) size = -size;
            float progress=shot.studioProgress();
            MagicNetwork.studioEffect(level,MagicNetwork.Effect.FIREBALL_SHELL,start,impact,-1,size,MagicNetwork.VisualOrigin.NONE,progress);
            SpellReplay.spellEffect(owner,shot.spell,
                    new MagicNetwork.Visual(MagicNetwork.Effect.FIREBALL_SHELL,start,impact,-1,size,MagicNetwork.VisualOrigin.NONE,progress));
        } else {
            MagicNetwork.effect(owner, MagicNetwork.Effect.WATER_DRAW, start, impact, .45f * sizeBonus);
        }
        boolean nativeFlight=fire&&!shot.heat.black()&&VeilFxNetwork.nativeParticles(level,VeilFxNetwork.ParticlePhase.FLIGHT,start,impact,shot.studioProgress(),0);
        for (int step = 1; step <= 4; step++) {
            if(nativeFlight)break;
            Vec3 point = start.lerp(impact, step / 4.0);
            if (fire && shot.heat.black()) continue;
            if (fire) particle(level, point, dust(shot.spell, 1.45f), 3, .16);
            particle(level, point, fire ? ParticleTypes.FLAME : ParticleTypes.FALLING_WATER, 1, .08);
        }
        if (hit != null) {
            LivingEntity target = (LivingEntity) hit.getEntity();
            var damageType = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE)
                    .getOrThrow(fire ? FIRE_DAMAGE : WATER_DAMAGE);
            float power = (shot.charged ? 10 : fire ? 6 : 2) * shot.heat.damageMultiplier() * shot.powerScale;
            boolean wasBurning = target.isOnFire();
            boolean damaged = shot.heat.black()
                    ? ElementalMagic.hit(owner, target, shot.spell, power, true, true, start, shot.heat.scale(), false, shot.pvpBudget)
                    : shot.pvpBudget.hit(level, target, new DamageSource(damageType, null, owner, start),
                            shot.spell.damage(owner, power * shot.heat.scale(), target));
            if (damaged) {
                if (fire) {
                    if (!shot.heat.black()) {
                        target.igniteForSeconds(Math.max(1, (int) ((shot.charged ? 5 : 3) * shot.heat.scale())));
                        AccessoryEffects.kindling(owner, target, wasBurning);
                    }
                }
                if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(owner, shot.spell);
            }
        }
        if (hit != null || barrier != null || domainBoundary != null || block.getType() != HitResult.Type.MISS) {
            if (shot.heat.black() && barrier == null && (domainBoundary == null || hit != null))
                ElementalMagic.blackField(owner, impact, 1.55 * projectileScale, 120,
                        shot.heat.scale() * shot.heat.damageMultiplier(), shot.pvpBudget);
            if (fire) MagicNetwork.studioEffect(level, MagicNetwork.Effect.ELEMENTAL_BURST, impact, impact.add(0, 1, 0), -1,
                    (shot.heat.black() ? -1 : 1) * projectileScale,MagicNetwork.VisualOrigin.FIREBALL_IMPACT,-1);
            double ringRadius=(fire ? 0.95 : 0.43)*shot.heat.scale();
            boolean nativeImpact=fire&&VeilFxNetwork.nativeParticles(level,shot.heat.black()?VeilFxNetwork.ParticlePhase.BLACK_IMPACT:VeilFxNetwork.ParticlePhase.IMPACT,impact,impact,0,ringRadius);
            if(!nativeImpact){
                ring(level,impact,ringRadius,shot.spell,fire?18:9);
                particle(level,impact,fire?shot.heat.black()?ParticleTypes.SOUL_FIRE_FLAME:ParticleTypes.LAVA:ParticleTypes.SPLASH,fire?9:13,.24);
            }
            level.playSound(null, BlockPos.containing(impact), fire ? SoundEvents.FIRECHARGE_USE : SoundEvents.PLAYER_SPLASH,
                    SoundSource.PLAYERS, 0.6f, fire ? 0.72f : 1.55f);
            return null;
        }
        return new Shot(shot.owner,shot.spell,end,shot.velocity,shot.life-1,shot.charged,shot.heat,shot.powerScale,shot.contact,shot.pvpBudget,shot.initialLife);
    }

    private static boolean raiseWall(ServerLevel level, ServerPlayer player, boolean ramp) {
        Direction forward = player.getDirection();
        Direction sideways = forward.getClockWise();
        BlockPos center = player.blockPosition().relative(forward, ramp ? 1 : 2);
        if (ramp) {
            for (int step = 0; step < 8; step++) {
                BlockPos tile = center.relative(forward, step).above(step / 2);
                if (!canSummonMud(level, player, tile) || !rampHeadroom(level, tile)) return false;
            }
        }
        var material = EarthMaterials.construction(player, center.below());
        if (material == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Requires nearby geological material or Earth blocks."), true);
            return false;
        }
        boolean built = false;
        int rank = Spellbook.rank(player, Spell.MUD_WALL);
        int halfWidth = !ramp && rank >= 2 && player.isShiftKeyDown() ? 2 : 1;
        for (int across = -halfWidth; across <= halfWidth; across++) {
            for (int step = 0; step < (ramp ? 8 : 3); step++) {
                BlockPos pos = center.relative(sideways, across).above(ramp ? step / 2 : step);
                if (ramp) pos = pos.relative(forward, step);
                if (!canSummonMud(level, player, pos) || ramp && !rampHeadroom(level, pos)) continue;
                int life = (ramp ? EarthBalance.RAMP_LIFETIME.get() : EarthBalance.WALL_LIFETIME.get()) + rank * 10;
                built |= material.stone(pos, life, ramp && step % 2 == 0);
            }
        }
        material.finish();
        if (built) {
            TrialAltar.technique(player, TrialSite.BRIAR_ARCHIVE);
            ring(level, Vec3.atBottomCenterOf(center).add(0, 0.1, 0), 1.45, Spell.MUD_WALL, 20);
            level.playSound(null, center, SoundEvents.MUD_PLACE, SoundSource.PLAYERS, 1.2f, 0.65f);
        }
        return built;
    }

    private static boolean rampHeadroom(ServerLevel level, BlockPos tile) {
        return level.isInWorldBounds(tile.above(2))
                && level.getBlockState(tile.above()).getCollisionShape(level, tile.above()).isEmpty()
                && level.getBlockState(tile.above(2)).getCollisionShape(level, tile.above(2)).isEmpty();
    }

    private static boolean canSummonMud(ServerLevel level, ServerPlayer player, BlockPos pos) {
        return level.isInWorldBounds(pos) && level.hasChunkAt(pos) && level.getWorldBorder().isWithinBounds(pos)
                && level.mayInteract(player, pos) && canRaiseAt(level, pos)
                && level.getEntitiesOfClass(LivingEntity.class, new AABB(pos), entity -> !entity.noPhysics && entity.isAlive()).isEmpty();
    }

    private static boolean canRaiseAt(ServerLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.isAir() || state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS);
    }

    private static void ring(ServerLevel level, Vec3 center, double radius, Spell spell, int count) {
        for (int i = 0; i < count; i++) {
            double angle = i * Math.TAU / count;
            Vec3 point = center.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
            particle(level, point, dust(spell, 1.1f), 1, 0);
        }
    }

    private static DustParticleOptions dust(Spell spell, float size) {
        return new DustParticleOptions(spell.color, size);
    }

    private static void particle(ServerLevel level, Vec3 point, ParticleOptions particle, int count, double spread) {
        level.sendParticles(particle, point.x, point.y, point.z, count, spread, spread, spread, 0.015);
    }
}

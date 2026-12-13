package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class BloodMagic {
    private static final double LASH_REACH = 7;
    private static final int GUARD_TIMEOUT = 20;
    private static final int IDLE_RED = 0xb72045;
    private static final int BRIGHT_RED = 0xff4c68;
    private static final ResourceKey<DamageType> BEAM_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("blood_beam"));
    private static final ResourceKey<DamageType> KAGUNE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("kagune"));
    private static final Map<ServerPlayer, Form> FORMS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Jump> LANDINGS = new WeakHashMap<>();

    private BloodMagic() {}

    private record Jump(ServerLevel level, long time) {}

    private static final class Form {
        ServerLevel level;
        long until;
        long readyAt;
        final Spell spell;
        final boolean alternate;
        final int anatomy;
        long formedAt;
        long drainUpdated;
        int mentalDrain;
        final PrimordialTide.Profile waterProfile;
        boolean water() { return spell == Spell.WATER_TENTACLES; }

        boolean striding;
        boolean climbing;
        long guardUntil;
        long jumpedAt;
        long nextStrike;
        boolean guarding;
        boolean airUsed;

        Form(ServerPlayer player, Spell spell, boolean alternate) {
            this.alternate = alternate;
            this.level = player.level();
            this.spell = spell;
            this.waterProfile = spell == Spell.WATER_TENTACLES ? PrimordialTide.profile(player) : PrimordialTide.Profile.ORDINARY;
            until = level.getGameTime() + Spellbook.duration(player, spell, Spell.TENDRIL_DURATION);
            formedAt = level.getGameTime();
            readyAt = formedAt + (spell == Spell.CENTIPEDE ? Spell.CENTIPEDE_ENTRY_TICKS : spell == Spell.BLOOD_TENDRILS ? 16 : 0);
            int mastery = spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell));
            anatomy = selectedAnatomy(player, spell, alternate, mastery);
            if (!water()) {
                mentalDrain = recoveredDrain(player);
                drainUpdated = formedAt;
            }
        }

        int limbCount() {
            return KaguneAnatomy.limbs(anatomy);

        }
    }

    static void villagerDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Villager villager)
                || !(villager.level() instanceof ServerLevel level)
                || !(event.getSource().getEntity() instanceof ServerPlayer)
                || !level.getGameRules().get(GameRules.ENTITY_DROPS)) return;
        ItemEntity drop = new ItemEntity(level, villager.getX(), villager.getY(), villager.getZ(),
                new ItemStack(MaxMod.BLOOD_GEM.get()));
        drop.setDefaultPickUpDelay();
        event.getDrops().add(drop);
    }

    private static Form form(ServerPlayer player) {
        Form form = FORMS.get(player);
        return form != null && form.level == player.level() && form.until > form.level.getGameTime()
                && player.isAlive() && !player.isSpectator() ? form : null;
    }

    static boolean active(ServerPlayer player) {
        return form(player) != null;
    }

    static void begin(ServerPlayer player) {
        begin(player, Spell.BLOOD_TENDRILS);
    }

    static void begin(ServerPlayer player, Spell spell) { begin(player, spell, false); }

    // Existing ability IDs and mastery credits remain the source of truth.
    // Store drain across casts; changing forms cannot reset it.
    private static final String TENDRIL_CHOICE = "kagune_rinkaku_selection";
    private static final String CENTIPEDE_CHOICE = "kagune_centipede_selection";
    private static int selectedAnatomy(ServerPlayer player, Spell spell, boolean alternate, int mastery) {
        if (spell == Spell.BLOOD_TENDRILS) {
            int max = alternate || mastery >= 2 ? 2 : 1;
            int choice = ExtrasData.get(player).getIntOr(TENDRIL_CHOICE, 0);
            return alternate ? 2 : choice >= 1 && choice <= max ? choice : max;
        }
        if (spell == Spell.CENTIPEDE) {
            int max = mastery >= 2 ? 4 : 3;
            int choice = ExtrasData.get(player).getIntOr(CENTIPEDE_CHOICE, 0);
            return alternate ? 5 : choice >= 3 && (choice <= max || choice >= 6 && advancedUnlocked(player, choice, mastery)) ? choice : max;
        }
        return 0;
    }

    static boolean selectAnatomy(ServerPlayer player, int stage) {
        if (stage < 0 || stage > 8 || stage == 5 || active(player)) return false;
        var data = ExtrasData.get(player);
        if (stage == 0) {
            data.remove(TENDRIL_CHOICE);
            data.remove(CENTIPEDE_CHOICE);
            syncSelection(player);
            return true;
        }
        Spell spell = stage <= 2 ? Spell.BLOOD_TENDRILS : Spell.CENTIPEDE;
        if (!Spellbook.knows(player, spell)) return false;
        int mastery = spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell));
        int required = switch (stage) { case 2, 4 -> 2; default -> 1; };
        if (mastery < required || stage >= 6 && !advancedUnlocked(player, stage, mastery)) return false;
        data.putInt(stage <= 2 ? TENDRIL_CHOICE : CENTIPEDE_CHOICE, stage);
        syncSelection(player);
        return true;
    }

    static String anatomyName(int stage) { return KaguneAnatomy.name(stage); }

    static void syncSelection(ServerPlayer player) {
        int mask = 0;
        int tendrilRank = Spell.BLOOD_TENDRILS.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.BLOOD_TENDRILS));
        int centipedeRank = Spell.CENTIPEDE.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.CENTIPEDE));
        if (Spellbook.knows(player, Spell.BLOOD_TENDRILS)) {
            mask |= 1 << 1;
            if (tendrilRank >= 2) mask |= 1 << 2;
        }
        if (Spellbook.knows(player, Spell.CENTIPEDE)) {
            mask |= 1 << 3;
            if (centipedeRank >= 2) mask |= 1 << 4;
            if (centipedeRank >= 4) mask |= 1 << 5;
            for (int stage = 6; stage <= 8; stage++) if (advancedUnlocked(player, stage, centipedeRank)) mask |= 1 << stage;
        }
        var data = ExtrasData.get(player);
        int rinkaku = data.getIntOr(TENDRIL_CHOICE, 0);
        int centipede = data.getIntOr(CENTIPEDE_CHOICE, 0);
        if (rinkaku < 1 || rinkaku > 2 || (mask & 1 << rinkaku) == 0) rinkaku = 0;
        if (centipede < 3 || centipede > 8 || centipede == 5 || (mask & 1 << centipede) == 0) centipede = 0;
        PacketDistributor.sendToPlayer(player, new MagicNetwork.KaguneSelection(mask, rinkaku, centipede, advancedControl(player)));
    }

    private static final String CONTROL = "kagune_advanced_control";
    private static final String CONTROL_TIME = "kagune_control_last";
    private static boolean advancedUnlocked(ServerPlayer player, int stage, int mastery) {
        if (mastery < 5) return false;
        int control = ExtrasData.get(player).getIntOr(CONTROL, 0);
        return stage == 6 || stage == 7 && control >= 15 || stage == 8 && control >= 40;
    }
    static int advancedControl(ServerPlayer player) {
        return Math.clamp(ExtrasData.get(player).getIntOr(CONTROL, 0), 0, 40);
    }
    private static void practiceControl(ServerPlayer player, Form form) {
        if (form.anatomy < 6 || player.isCreative() || player.isSpectator()
                || TrainingDummy.practicing(player) || DimensionalGates.simulated(player)) return;
        var data = ExtrasData.get(player);
        int old = advancedControl(player);
        if (old >= 40 || old >= 15 && form.anatomy == 6) return;
        long now = drainClock(player);
        if (now - data.getLongOr(CONTROL_TIME, now - 400) < 400) return;
        int next = old + 1;
        data.putInt(CONTROL, next);
        data.putLong(CONTROL_TIME, now);
        syncSelection(player);
        if (next == 15 || next == 40)
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Kagune mastery: "
                    + KaguneAnatomy.name(next == 15 ? 7 : 8) + " unlocked."), true);
    }

    private static final String DRAIN = "kagune_mental_drain";
    private static final String DRAIN_TIME = "kagune_mental_drain_time";
    private static long drainClock(ServerPlayer player) {
        return player.level().getServer().overworld().getGameTime();
    }
    private static int recoveredDrain(ServerPlayer player) {
        var data = ExtrasData.get(player);
        long elapsed = Math.max(0, drainClock(player) - data.getLongOr(DRAIN_TIME, drainClock(player)));
        return Math.clamp(data.getIntOr(DRAIN, 0) - (int)Math.min(100, elapsed / 20 * 3), 0, 100);
    }
    private static void saveDrain(ServerPlayer player, Form form) {
        if (form.water()) return;
        var data = ExtrasData.get(player);
        data.putInt(DRAIN, form.mentalDrain);
        data.putLong(DRAIN_TIME, drainClock(player));
    }

    static void begin(ServerPlayer player, Spell spell, boolean alternate) {
        end(player);
        boolean combined = spell == Spell.CENTIPEDE && alternate
                && spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell)) >= 4;
        Form form = new Form(player, spell, combined || alternate && spell == Spell.BLOOD_TENDRILS);
        FORMS.put(player, form);
        if (spell == Spell.CENTIPEDE) AccessoryEffects.transformed(player, spell);
        if(form.water()){
            sound(player,SoundEvents.WARDEN_HEARTBEAT,1,.65f);
            dust(form.level,player.getBoundingBox().getCenter(),0x68d9ff,1.4f,32,.52);
        }else{
            sound(player,MaxMod.KAGUNE_MANIFEST_SOUND.get(),.78f,kagunePitch(form.anatomy));
            if(form.anatomy>=3&&form.anatomy<=5)sound(player,SoundEvents.WARDEN_HEARTBEAT,.32f,kagunePitch(form.anatomy));
        }
        boolean evolved = spell == Spell.CENTIPEDE;
        if (form.water()) {
            form.level.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY() + .65, player.getZ(), 36, .65, .55, .65, .18);
        } else MagicNetwork.effect(player, evolved ? MagicNetwork.Effect.CENTIPEDE_ENTRY : MagicNetwork.Effect.BLOOD_ENTRY,
                player.position(), player.position().add(0, 2.8, 0));
        MagicCasting.playPose(player, spell, MagicNetwork.CastPhase.START);
        publish(player, form, MagicNetwork.TendrilMotion.NONE);
    }

    static void end(ServerPlayer player) {
        Form ended = FORMS.remove(player);
        if (ended != null) {
            saveDrain(player, ended);
            MagicCasting.formEnded(player, ended.spell);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                    new MagicNetwork.Tendrils(player.getId(), 0, false, MagicNetwork.TendrilMotion.NONE, -1, 0,
                            ended.spell == Spell.CENTIPEDE, ended.alternate, false, false, ended.water(),
                            ended.anatomy, ended.mentalDrain, (int)(ended.level.getGameTime() - ended.formedAt)));
            if (!ended.water()) {MagicCasting.playPose(player, ended.spell, MagicNetwork.CastPhase.CANCEL);sound(player,MaxMod.KAGUNE_RETRACT_SOUND.get(),.58f,kagunePitch(ended.anatomy));}
        }
    }

    static void pruneAlternate(ServerPlayer player) {
        Form form = form(player);
        if (form != null && form.spell != Spell.CENTIPEDE
                && form.alternate != Spellbook.alternateEquipped(player, form.spell)) end(player);
    }

    static Spell activeSpell(ServerPlayer player) {
        Form current = form(player);
        return current == null ? null : current.spell;
    }

    static void transfer(ServerPlayer player) {
        LANDINGS.remove(player);
        Form form = FORMS.get(player);
        if (form == null || form.level == player.level()) return;
        long oldNow = form.level.getGameTime(), now = player.level().getGameTime();
        if (form.until <= oldNow || !player.isAlive() || player.isSpectator()
                || form.spell == Spell.CENTIPEDE && form.readyAt > oldNow) { end(player); return; }
        long delta = now - oldNow;
        form.until += delta;
        form.readyAt += delta;
        form.formedAt += delta;
        form.drainUpdated += delta;
        if (form.nextStrike != 0) form.nextStrike += delta;
        if (form.jumpedAt != 0) form.jumpedAt += delta;
        form.level = player.level();
        form.striding = false;
        form.climbing = false;
        form.guarding = false;
        form.guardUntil = 0;
        publish(player, form, MagicNetwork.TendrilMotion.NONE);
    }

    static void tick(ServerPlayer player) {
        Jump jump = LANDINGS.get(player);
        if (jump != null && (jump.level != player.level() || !player.isAlive()
                || player.onGround() && player.level().getGameTime() - jump.time >= 6)) {
            LANDINGS.remove(player);
        }
        Form form = FORMS.get(player);
        if (form == null) return;
        if (!active(player)) {
            end(player);
            return;
        }
        long now = form.level.getGameTime();
        if (form.spell == Spell.CENTIPEDE && now < form.readyAt && player.onGround()
                && player.getDeltaMovement().horizontalDistanceSqr() > .001) {
            player.setDeltaMovement(0, player.getDeltaMovement().y, 0);
            player.hurtMarked = true;
        }
        if (form.spell == Spell.BLOOD_TENDRILS && now == form.readyAt) {
            sound(player,MaxMod.KAGUNE_SHELL_SOUND.get(),.48f,kagunePitch(form.anatomy)*1.30f);
        }
        if (form.spell == Spell.CENTIPEDE && now == form.readyAt) {
            sound(player,MaxMod.KAGUNE_SHELL_SOUND.get(),form.anatomy<=5?.82f:.52f,kagunePitch(form.anatomy));
        }
        if (!form.water() && now - form.drainUpdated >= 20) {
            form.drainUpdated = now;
            int mastery = form.spell.disciplineMasteryRank(Spellbook.masteryCredits(player, form.spell));
            int rate = KaguneAnatomy.drainRate(form.anatomy, mastery);
            int before=form.mentalDrain;
            form.mentalDrain = Math.clamp(form.mentalDrain + rate, 0, 100);
            if(before<80&&form.mentalDrain>=80)sound(player,MaxMod.KAGUNE_SHELL_SOUND.get(),.32f,.65f);
            saveDrain(player, form);
            if (form.mentalDrain >= 100) { end(player); return; }
            publish(player, form, MagicNetwork.TendrilMotion.NONE);
        }
        if (form.airUsed && player.onGround() && now - form.jumpedAt >= 6) form.airUsed = false;
        if (form.guarding && (now >= form.guardUntil || player.isSleeping())) guard(player, false);
        if (form.alternate && now >= form.readyAt) stride(player, form);
    }

    private static void stride(ServerPlayer player, Form form) {
        var inputs = player.getLastClientInput();
        boolean support = false;
        boolean climbing = false;
        if (inputs.jump() && !player.isPassenger() && !player.isInWater() && !player.isInLava()
                && !player.isFallFlying() && !player.getAbilities().flying && !player.isSleeping()) {
            Vec3 feet = player.position();
            Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
            Vec3 side = forward.cross(new Vec3(0, 1, 0));
            int longitudinal = (inputs.forward() ? 1 : 0) - (inputs.backward() ? 1 : 0);
            int lateral = (inputs.right() ? 1 : 0) - (inputs.left() ? 1 : 0);
            Vec3 direction = forward.scale(longitudinal).add(side.scale(lateral)).normalize();
            double ground = -.19;
            for (int sign : new int[]{-1, 1}) {
                Vec3 footRay = feet.add(side.scale(sign * .84)).add(direction.scale(.55)).add(0, .6, 0);
                var floor = AdvancedMagic.traceBlock(player, footRay, footRay.add(0, -5.0, 0));
                if (floor.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || !form.level.hasChunkAt(floor.getBlockPos())) continue;
                support = true;
                ground = Math.max(ground, Math.clamp((floor.getLocation().y + 3.20 - feet.y) * .40, -.14, .46));
            }
            Vec3 front = feet.add(0, .72, 0);
            var wall = AdvancedMagic.traceBlock(player, front, front.add(direction.scale(1.40)));
            climbing = direction.lengthSqr() > 0 && wall.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                    && wall.getDirection().getAxis().isHorizontal() && form.level.hasChunkAt(wall.getBlockPos());
            support |= climbing;
            if (support) {
                Vec3 stride = direction.scale(form.guarding ? .12 : climbing ? .20 : form.spell == Spell.CENTIPEDE ? .61 : .47);
                player.setDeltaMovement(stride.x, climbing ? (form.guarding ? .19 : form.spell == Spell.CENTIPEDE ? .56 : .42) : ground, stride.z);
                player.resetFallDistance();
                player.hurtMarked = true;
                LANDINGS.put(player, new Jump(form.level, form.level.getGameTime()));
            }
        }
        if (form.striding != support || form.climbing != climbing) {
            form.striding = support;
            form.climbing = climbing;
            publish(player, form, MagicNetwork.TendrilMotion.NONE);
        }
    }

    static void jump(ServerPlayer player) {
        Form form = form(player);
        if (form == null || form.alternate || form.airUsed || player.onGround() || player.isPassenger() || player.isSleeping()
                || player.isInWater() || player.isInLava() || player.isFallFlying() || player.getAbilities().flying
                || player.onClimbable() || LANDINGS.containsKey(player) || form.level.getGameTime() < form.readyAt) return;
        form.airUsed = true;
        form.jumpedAt = form.level.getGameTime();
        LANDINGS.put(player, new Jump(form.level, form.jumpedAt));
        Vec3 momentum = player.getDeltaMovement();
        player.setDeltaMovement(momentum.x, Math.max(0.79, momentum.y), momentum.z);
        player.resetFallDistance();
        player.hurtMarked = true;
        dust(form.level, player.position().add(0, 0.2, 0), form.water() ? 0x68d9ff : BRIGHT_RED, 1.25f, 34, 0.52);
        publish(player, form, MagicNetwork.TendrilMotion.JUMP);
    }

    static void safeLanding(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Jump jump = LANDINGS.get(player);
        if (jump != null && jump.level == player.level()) {
            LANDINGS.remove(player);
            event.setDamageMultiplier(0);
        }
    }

    static void guard(ServerPlayer player, boolean raised) {
        Form form = form(player);
        if(raised&&BindingVow.has(player,VowKind.UNTOUCHABLE))return;
        if (form == null || raised && (player.isSleeping() || form.level.getGameTime() < form.readyAt)) return;
        if (raised) form.guardUntil = form.level.getGameTime() + GUARD_TIMEOUT;
        if (form.guarding == raised) return;
        form.guarding = raised;
        publish(player, form, MagicNetwork.TendrilMotion.NONE);
    }

    static void strike(AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if(event.isCanceled()||form(player)==null)return;
        event.setCanceled(true);
        lash(player);
    }

    static void lash(ServerPlayer player) {
        if(!CombatControls.valid(player)||CombatControls.guarding(player)||MeleeTechniques.busy(player)
            ||!MagicCasting.relicAvailable(player)||CurtainVeils.noMagic(player))return;
        Form form = form(player);
        if (form != null && form.spell == Spell.CENTIPEDE) {
            centipedeStrike(player, form);
            return;
        }
        if (!reserveStrike(form)) return;
        Vec3 start = player.getEyePosition().add(0, -0.15, 0);
        double reach = form.water() ? (LASH_REACH + Spellbook.rank(player, form.spell)) * (form.waterProfile == PrimordialTide.Profile.LIQUID ? 1.4 : 1)
                : BloodVitality.TENDRIL_REACH.get() + (form.alternate ? 4 : 0);
        Vec3 tip = start.add(TargetLock.aim(player, start).scale(reach));
        Vec3 end = AdvancedMagic.traceAttack(player, start, tip);
        var hit = ProjectileUtil.getEntityHitResult(form.level, player, start, end, new AABB(start, end).inflate(0.4),
                target -> target instanceof LivingEntity living && AdvancedMagic.canHit(player, living), 0.20f);
        float strength = player.getAttackStrengthScale(0.5f);
        player.resetAttackStrengthTicker();
        strikeMotion(player, form, start, hit == null ? end : hit.getLocation());
        if (hit != null) {
            var target = hit.getEntity();
            if (target instanceof LivingEntity living&&!ExpansionMagic.shielded(form.level,player,start,living)
                    &&target.hurtServer(form.level, AdvancedMagic.damage(form.level, KAGUNE_DAMAGE, player, start),
                    form.spell.damage(player, 2 + 3.5f * strength, target))) {
                AccessoryEffects.bloodKill(player, form.spell, target);
                CombatFlow.landed(player,living,"light",8);
                if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, form.spell);
            }
        }
    }

    private static boolean reserveStrike(Form form) {
        if (form == null || form.guarding || form.level.getGameTime() < Math.max(form.nextStrike, form.readyAt)) return false;
        form.nextStrike = form.level.getGameTime() + (form.spell == Spell.CENTIPEDE ? (form.anatomy >= 6 ? KaguneAnatomy.recovery(form.anatomy) : form.alternate ? 9 : 18) : form.waterProfile == PrimordialTide.Profile.VAPOR ? 4 : 7);
        return true;
    }

    private static void strikeMotion(ServerPlayer player, Form form, Vec3 start, Vec3 end) {
        int limb = form.level.getRandom().nextInt(form.limbCount());
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new MagicNetwork.Tendrils(player.getId(),
                (int) (form.until - form.level.getGameTime()), form.guarding, MagicNetwork.TendrilMotion.STRIKE,
                limb, (float) start.distanceTo(end), false, form.alternate, form.striding, form.climbing, form.water(),
                form.anatomy, form.mentalDrain, (int)(form.level.getGameTime() - form.formedAt)));
        if(form.water())MagicNetwork.effect(player,MagicNetwork.Effect.LASH,start,end,1);
        else {
            Vec3 forward=Vec3.directionFromRotation(0,player.getYRot());
            Vec3 back=player.position().add(0,1.05,0).subtract(forward.scale(.38));
            MagicNetwork.effect(player,MagicNetwork.Effect.LASH,back,end,-1);
        }
        if (form.waterProfile != PrimordialTide.Profile.ORDINARY && start.distanceToSqr(end) > .04) {
            float width = form.waterProfile == PrimordialTide.Profile.LIQUID ? 1.4f : 1;
            MagicNetwork.effect(player, MagicNetwork.Effect.WATER_DRAW, start, end, width);
            form.level.sendParticles(ParticleTypes.SPLASH, end.x, end.y, end.z, 12, .27 * width, .24, .27 * width, .08);
            if (form.waterProfile == PrimordialTide.Profile.VAPOR)
                MagicNetwork.effect(player, MagicNetwork.Effect.STEAM_CLOUD, end, end.add(0, .6, 0), .85f);
        }
    }

    private static void centipedeStrike(ServerPlayer player, Form form) {
        if (!reserveStrike(form)) return;
        boolean slam = player.isShiftKeyDown();
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 side = forward.cross(new Vec3(0, 1, 0));
        Vec3 origin = player.position().add(0, .9, 0);
        Vec3 tip = AdvancedMagic.traceAttack(player, origin, origin.add(forward.scale(
                (slam ? BloodVitality.CENTIPEDE_SLAM : BloodVitality.CENTIPEDE_REACH).get())));
        double reach = origin.distanceTo(tip);
        float charge = .55f + .45f * player.getAttackStrengthScale(.5f);
        player.resetAttackStrengthTicker();
        var damage = AdvancedMagic.damage(form.level, KAGUNE_DAMAGE, player, origin);
        boolean practiced = false;
        for (LivingEntity target : form.level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(reach + 1, 2.2, reach + 1),
                entity -> AdvancedMagic.canHit(player, entity) && player.hasLineOfSight(entity))) {
            Vec3 offset = target.getBoundingBox().getCenter().subtract(origin);
            double along = offset.dot(forward);
            double across = Math.abs(offset.dot(side));
            Vec3 center = target.getBoundingBox().getCenter();
            if (along < .1 || along > reach || Math.abs(offset.y) > (slam ? 1.75 : 2.3)
                    || across > (slam ? 1.35 : Math.min(3, .7 + along * .72))
                    || AdvancedMagic.traceAttack(player, origin, center).distanceToSqr(center) > .1
                    || ExpansionMagic.shielded(form.level, player, origin, target)) continue;
            if (target.hurtServer(form.level, damage, Spell.CENTIPEDE.damage(player, (slam ? 14 : 10) * charge * KaguneAnatomy.power(form.anatomy), target))) {
                AccessoryEffects.bloodKill(player, Spell.CENTIPEDE, target);
                if (!practiced && target instanceof net.minecraft.world.entity.monster.Enemy) {
                    Spellbook.practice(player, Spell.CENTIPEDE);
                    practiceControl(player, form);
                    practiced = true;
                }
                target.push(forward.x * .40, slam ? .24 : .12, forward.z * .40);
                target.hurtMarked = true;
                CombatFlow.landed(player,target,slam?"heavy":"light",slam?13:8);
                dust(form.level, target.getBoundingBox().getCenter(), BRIGHT_RED, .84f, 12, .18);
            }
        }
        var motion = slam ? MagicNetwork.TendrilMotion.SLAM : MagicNetwork.TendrilMotion.SWIPE;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new MagicNetwork.Tendrils(player.getId(),
                (int) (form.until - form.level.getGameTime()), form.guarding, motion,
                slam ? 0 : form.level.getRandom().nextInt(form.limbCount()),
                (float) reach, true, form.alternate, form.striding, form.climbing, false,
                form.anatomy, form.mentalDrain, (int)(form.level.getGameTime() - form.formedAt)));
        if (slam) MagicNetwork.effect(player, MagicNetwork.Effect.CENTIPEDE_SLAM, origin, tip);
        sound(player, slam ? SoundEvents.RAVAGER_ATTACK : SoundEvents.PLAYER_ATTACK_SWEEP, .85f, slam ? .68f : .80f);
    }

    static void damage(LivingIncomingDamageEvent event) {
        if (event.getAmount() <= 0) return;
        var source = event.getSource();
        LivingEntity target = event.getEntity();
        if (source.is(DamageTypes.PLAYER_ATTACK) && source.getEntity() instanceof ServerPlayer attacker) {
            Form form = form(attacker);
            if (form != null && form.spell != Spell.CENTIPEDE && !form.guarding && AdvancedMagic.canHit(attacker, target)) {
                event.setAmount(event.getAmount() + form.spell.meleeBonus(attacker, event.getAmount() * .50f, target,false));
                dust(form.level, target.getBoundingBox().getCenter(), form.water() ? 0x68d9ff : BRIGHT_RED, 1.25f, 12, 0.24);
            }
        }
        if (source.is(DamageTypeTags.BYPASSES_SHIELD) || source.getSourcePosition() == null
                || !(target.level() instanceof ServerLevel level)) return;
        ServerPlayer player = target instanceof ServerPlayer self ? self : null;
        if (blockHit(player, target, event)) return;
        for (ServerPlayer guarder : level.players()) {
            if (guarder != player && guarder.isAlliedTo(target) && guarder.distanceToSqr(target) <= 25
                    && blockHit(guarder, target, event)) return;
        }
    }

    static void tendrilMelee(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0 || !event.getSource().is(DamageTypes.PLAYER_ATTACK)
                || !(event.getSource().getEntity() instanceof ServerPlayer player)
                || !(event.getEntity() instanceof net.minecraft.world.entity.monster.Enemy)
                || !AdvancedMagic.canHit(player, event.getEntity())) return;
        Form form = form(player);
        if (form != null && form.spell != Spell.CENTIPEDE && !form.guarding) Spellbook.practice(player, form.spell);
    }

    private static boolean blockHit(ServerPlayer player, LivingEntity target, LivingIncomingDamageEvent event) {
        if (player == null) return false;
        var source = event.getSource();
        Form form = form(player);
        if (form == null || !form.guarding || player != target && !form.alternate) return false;
        Vec3 incoming = source.getSourcePosition().subtract(player.position()).multiply(1, 0, 1).normalize();
        Vec3 facing = Vec3.directionFromRotation(0, player.getYRot());
        if (player == target) {
            if (incoming.dot(facing) <= (form.alternate ? -.12 : .30)) return false;
        } else {
            Vec3 center = player.position().add(0, 1.05, 0);
            Vec3 shield = center.add(facing.scale(.95));
            Vec3 start = source.getSourcePosition();
            if (source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile projectile)
                start = start.subtract(projectile.getDeltaMovement().normalize().scale(8));
            Vec3 finish = target.getBoundingBox().getCenter();
            double before = start.subtract(shield).dot(facing);
            double behind = finish.subtract(shield).dot(facing);
            if (before <= 0 || behind >= 0) return false;
            Vec3 contact = start.lerp(finish, before / (before - behind)).subtract(shield);
            if (Math.abs(contact.dot(facing.cross(new Vec3(0, 1, 0)))) > 3.2 || Math.abs(contact.y) > 1.65) return false;
        }
        event.setAmount(event.getAmount() * 0.25f);
        if (form.spell == Spell.BLOOD_TENDRILS && source.getEntity() instanceof net.minecraft.world.entity.monster.Enemy)
            Spellbook.practice(player, form.spell);
        dust(form.level, player.getBoundingBox().getCenter().add(facing.scale(0.65)), form.water() ? 0x68d9ff : BRIGHT_RED, 1.05f, 11, 0.24);
        sound(player, SoundEvents.SHIELD_BLOCK.value(), 0.55f, 0.83f);
        return true;
    }

    static void startTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer viewer) || !(event.getTarget() instanceof ServerPlayer player)) return;
        Form form = form(player);
        if (form != null) PacketDistributor.sendToPlayer(viewer, payload(player, form, MagicNetwork.TendrilMotion.NONE));
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Form form = FORMS.remove(player);
            if (form != null) saveDrain(player, form);
            LANDINGS.remove(player);
        }
    }

    static void clearLife(ServerPlayer player) {
        end(player);
        LANDINGS.remove(player);
    }

    private static void publish(ServerPlayer player, Form form, MagicNetwork.TendrilMotion motion) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, payload(player, form, motion));
    }

    private static MagicNetwork.Tendrils payload(ServerPlayer player, Form form, MagicNetwork.TendrilMotion motion) {
        return new MagicNetwork.Tendrils(player.getId(), (int) (form.until - form.level.getGameTime()),
                form.guarding, motion, -1, 0, form.spell == Spell.CENTIPEDE, form.alternate, form.striding, form.climbing, form.water(),
                form.anatomy, form.mentalDrain, (int)(form.level.getGameTime() - form.formedAt));
    }

    static void gatherBeam(ServerPlayer caster) {
        ServerLevel level = caster.level();
        Vec3 start = caster.getEyePosition().add(0, -0.2, 0);
        Vec3 focus = start.add(TargetLock.aim(caster, start).scale(0.72));
        MagicNetwork.effect(caster, MagicNetwork.Effect.BLOOD_ARC, focus, start, 3);
        dust(level, focus, IDLE_RED, 1.35f, 10, 0.18);
        dust(level, focus, BRIGHT_RED, 0.75f, 5, 0.09);
    }

    static void beam(ServerPlayer caster, boolean damagePulse, boolean opening) {
        beam(caster, damagePulse, opening, new PvPBalance.Cast(Spell.BLOOD_BEAM));
    }

    static void beam(ServerPlayer caster, boolean damagePulse, boolean opening, PvPBalance.Cast budget) {
        ServerLevel level = caster.level();
        Vec3 start = caster.getEyePosition().add(0, -0.17, 0);
        Vec3 aim = TargetLock.aim(caster, start);
        Vec3 desired = start.add(aim.scale(36));
        if(damagePulse){
            CombatClashes.beam(caster,Spell.BLOOD_BEAM,start,desired,.45,opening?10:4,true,
                ()->beamRelease(caster,start,aim,desired,true,opening,budget));
        }else if(!CombatClashes.busy(caster))beamRelease(caster,start,aim,desired,false,false,budget);
    }
    private static void beamRelease(ServerPlayer caster,Vec3 start,Vec3 aim,Vec3 desired,boolean damagePulse,boolean opening,PvPBalance.Cast budget){
        ServerLevel level=caster.level();
        Vec3 end=opening?FracturedTerrain.beam(caster,start,desired,5).end():AdvancedMagic.traceAttack(caster,start,desired);
        if (start.distanceToSqr(end) > 0.09) {
            MagicNetwork.effect(caster, MagicNetwork.Effect.BLOOD_BEAM, start.add(aim.scale(0.28)), end);
        }
        if (!damagePulse) return;
        var damage = AdvancedMagic.damage(level, BEAM_DAMAGE, caster, start);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(0.45),
                entity -> AdvancedMagic.canHit(caster, entity))) {
            AABB box = target.getBoundingBox().inflate(0.18);
            if ((box.contains(start) || box.clip(start, end).isPresent())
                    && !ExpansionMagic.shielded(level, caster, start, target)
                    && budget.hit((net.minecraft.server.level.ServerLevel) target.level(), target, damage, Spell.BLOOD_BEAM.damage(caster, opening ? 10 : 4, target))) {
                BloodResonance.mark(caster,target);
                AccessoryEffects.bloodKill(caster, Spell.BLOOD_BEAM, target);
                target.push(aim.x * 0.20, 0.05, aim.z * 0.20);
                if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(caster, Spell.BLOOD_BEAM);
                dust(level, target.getBoundingBox().getCenter(), IDLE_RED, 1.3f, 12, 0.21);
            }
        }
        level.sendParticles(ParticleTypes.POOF, end.x, end.y, end.z, 10, 0.19, 0.19, 0.19, 0.06);
        if (opening) sound(caster, SoundEvents.TRIDENT_THROW.value(), 0.9f, 0.8f);
    }

    private static float kagunePitch(int anatomy){return switch(anatomy){case 1->1.24f;case 2->1.08f;case 3->.92f;case 4->.80f;case 5->.68f;case 6->1.38f;case 7->1.14f;case 8->.98f;default->1f;};}
    private static void sound(ServerPlayer player, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, BlockPos.containing(player.position()), sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void dust(ServerLevel level, Vec3 pos, int color, float size, int count, double spread) {
        var dust = new DustParticleOptions(color, size);
        level.sendParticles(dust, pos.x, pos.y, pos.z, count, spread, spread, spread, 0.015);
    }
}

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
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class BloodMagic {
    private static final double LASH_REACH = 7;
    private static final int GUARD_TIMEOUT = 20;
    private static final int SANITY_ON_STRIKE = 6;
    private static final int SANITY_ON_WOUND = 8;
    private static final int SANITY_COMBAT_TICKS = 100;
    private static final int SANITY_TICK_LOSS = 3;
    private static final int STANCE_SWITCH_TICKS = 8;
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
        long formedAt;
        final Spell spell;
        final boolean alternate;
        KaguneForm shape;
        int stage = 1;
        int sanity = KaguneForm.MAX_SANITY;
        long pressureUntil;
        long nextPressure;
        long nextInstinct, nextFeed, instabilityUntil, lastPressure;
        long nextStance;
        final PrimordialTide.Profile waterProfile;
        boolean water() { return spell == Spell.WATER_TENTACLES; }
        boolean usesSanity() { return shape == KaguneForm.BLOOD || shape == KaguneForm.CENTIPEDE; }

        boolean striding;
        boolean climbing;
        long guardUntil;
        long jumpedAt;
        long nextStrike;
        long nextSecondary;
        int refinement;
        long guardRaised=-100,lastRefine=-100,lastRefinedHit=-100;
        boolean switchReward;
        long dodgeUntil;
        int lastAppendage = -1;
        boolean guarding;
        boolean airUsed;

        Form(ServerPlayer player, Spell spell, boolean alternate) {
            this.alternate = alternate;
            this.level = player.level();
            this.spell = spell;
            this.shape = switch (spell) {
                case CENTIPEDE -> KaguneForm.CENTIPEDE;
                case REFINED_KAGUNE -> KaguneForm.REFINED_CLAW;
                case KAGUNE_DRAGON -> KaguneForm.DRAGON_BURROW;
                case WATER_TENTACLES -> KaguneForm.WATER;
                default -> KaguneForm.BLOOD;
            };
            this.waterProfile = spell == Spell.WATER_TENTACLES ? PrimordialTide.profile(player) : PrimordialTide.Profile.ORDINARY;
            formedAt = level.getGameTime();
            until = formedAt + Spellbook.duration(player, spell, Spell.TENDRIL_DURATION);
            readyAt = formedAt + (spell == Spell.CENTIPEDE ? Spell.CENTIPEDE_ENTRY_TICKS : spell == Spell.BLOOD_TENDRILS ? 16 : 0);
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

    static KaguneForm shape(ServerPlayer player) {
        Form current = form(player);
        return current == null ? null : current.shape;
    }

    static int stage(ServerPlayer player) {
        Form current = form(player);
        return current == null ? 0 : current.stage;
    }

    static int nextAppendage(ServerPlayer player, int count) {
        Form current = form(player);
        if (current == null) return 0;
        current.lastAppendage = KaguneForm.nextLimb(current.lastAppendage, count);
        return current.lastAppendage;
    }

    static boolean ready(ServerPlayer player) {
        Form current = form(player);
        return current != null && current.shape != KaguneForm.DRAGON_BURROW
                && current.level.getGameTime() >= current.readyAt && !unstable(player);
    }

    static void begin(ServerPlayer player) {
        begin(player, Spell.BLOOD_TENDRILS);
    }

    static void begin(ServerPlayer player, Spell spell) { begin(player, spell, false); }

    static boolean begin(ServerPlayer player, Spell spell, boolean alternate) {
        end(player);
        Form form = new Form(player, spell, alternate && spell == Spell.BLOOD_TENDRILS);
        if (alternate && spell == Spell.REFINED_KAGUNE) form.shape = KaguneForm.REFINED_TENDRIL;
        form.stage = stage(player, form);
        FORMS.put(player, form);
        if (form.shape == KaguneForm.DRAGON_BURROW) {
            int entry = KaguneCombat.beginDragon(player);
            if (entry <= 0) {
                FORMS.remove(player);
                return false;
            }
            form.readyAt += entry;
        }
        if (spell == Spell.CENTIPEDE || form.shape.refined() || form.shape.dragon())
            AccessoryEffects.transformed(player, spell);
        FormRecovery.reserve(player, spell);
        if (form.water()) {
            sound(player, SoundEvents.WARDEN_HEARTBEAT, 1, .65f);
            dust(form.level, player.getBoundingBox().getCenter(), 0x68d9ff, 1.4f, 32, .52);
            form.level.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY() + .65, player.getZ(), 36, .65, .55, .65, .18);
        } else {
            sound(player, MaxMod.KAGUNE_MANIFEST_SOUND.get(), .78f, kagunePitch(form));
            if (form.shape == KaguneForm.CENTIPEDE)
                sound(player, SoundEvents.WARDEN_HEARTBEAT, .32f, kagunePitch(form));
            if (!form.shape.dragon())
                MagicNetwork.effect(player, spell == Spell.CENTIPEDE ? MagicNetwork.Effect.CENTIPEDE_ENTRY : MagicNetwork.Effect.BLOOD_ENTRY,
                        player.position(), player.position().add(0, 2.8, 0));
        }
        MagicCasting.playPose(player, spell, MagicNetwork.CastPhase.START);
        publish(player, form, form.water() ? MagicNetwork.TendrilMotion.NONE : MagicNetwork.TendrilMotion.MANIFEST);
        return true;
    }

    static int refinement(ServerPlayer p){Form f=form(p);return f!=null&&f.shape.refined()?f.refinement:0;}
    static boolean refinedFull(ServerPlayer p){return refinement(p)==4;}
    static int resource(ServerPlayer p){Form f=form(p);return f==null?0:f.shape.refined()?f.refinement:f.shape.dragon()?KaguneCombat.nodeCount(p):0;}
    static void refine(ServerPlayer p){
        Form f=form(p);if(f==null||!f.shape.refined())return;
        long now=f.level.getGameTime();
        if(now-f.lastRefine<5||f.refinement>=4)return;
        f.lastRefine=now;f.refinement++;refreshResource(p);
    }
    static void refinedHit(ServerPlayer p,String reaction){
        Form f=form(p);if(f==null||!f.shape.refined())return;
        long now=f.level.getGameTime();
        if(f.switchReward){f.switchReward=false;if(now-f.lastRefinedHit<=35)refine(p);}
        f.lastRefinedHit=now;
        if("heavy".equals(reaction)||"air_knockback".equals(reaction))refine(p);
    }
    static boolean spendRefinement(ServerPlayer p){
        Form f=form(p);if(f==null||!refinedFull(p))return false;
        f.refinement=0;refreshResource(p);return true;
    }
    static void refreshResource(ServerPlayer p){Form f=form(p);if(f!=null)publish(p,f,MagicNetwork.TendrilMotion.NONE);}
    static boolean switchStance(ServerPlayer player, Spell spell) {
        Form current = form(player);
        if (current == null || current.spell != spell || !ready(player) || !CombatControls.valid(player)
                || CurtainVeils.noMagic(player) || current.level.getGameTime() < current.nextStance) return false;
        KaguneForm next = switch (current.shape) {
            case REFINED_CLAW -> KaguneForm.REFINED_TENDRIL;
            case REFINED_TENDRIL -> KaguneForm.REFINED_CLAW;
            case DRAGON_GUARD -> KaguneForm.DRAGON_BLADE;
            case DRAGON_BLADE -> KaguneForm.DRAGON_GUARD;
            default -> current.shape;
        };
        if (next == current.shape) return false;
        current.nextStance = current.level.getGameTime() + STANCE_SWITCH_TICKS;
        if(current.shape.refined()){
            current.switchReward=current.level.getGameTime()-current.lastRefinedHit<=25;
            current.nextStrike=Math.min(current.nextStrike,current.level.getGameTime()+3);
            KaguneCombat.cancelForDodge(player);
        }
        current.shape = next;
        current.lastAppendage = -1;
        publish(player,current,(next.refined()||next.dragon())?MagicNetwork.TendrilMotion.REFINE_MORPH:MagicNetwork.TendrilMotion.MANIFEST);
        sound(player, MaxMod.KAGUNE_SHELL_SOUND.get(), .55f, kagunePitch(current));
        return true;
    }

    static void end(ServerPlayer player) {
        Form ended = FORMS.remove(player);
        if (ended != null) {
            KaguneCombat.end(player);
            MagicCasting.formEnded(player, ended.spell);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, payload(player, ended, 0,
                    MagicNetwork.TendrilMotion.NONE, -1, 0));
            if (!ended.water()) {
                MagicCasting.playPose(player, ended.spell, MagicNetwork.CastPhase.CANCEL);
                sound(player, MaxMod.KAGUNE_RETRACT_SOUND.get(), .58f, kagunePitch(ended));
            }
        }
    }

    static void pruneAlternate(ServerPlayer player) {
        Form form = form(player);
        if (form != null && form.spell == Spell.BLOOD_TENDRILS) {
            boolean equipped = form.alternate ? Spellbook.alternateEquipped(player, form.spell)
                    : Spellbook.standardEquipped(player, form.spell);
            if (!equipped) end(player);
        }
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
                || form.readyAt > oldNow && (form.shape == KaguneForm.CENTIPEDE || form.shape.dragon())) {
            end(player);
            return;
        }
        KaguneCombat.end(player);
        long delta = now - oldNow;
        form.until += delta;
        form.readyAt += delta;
        form.formedAt += delta;
        if (form.nextStrike != 0) form.nextStrike += delta;
        if (form.nextSecondary != 0) form.nextSecondary += delta;
        if (form.dodgeUntil != 0) form.dodgeUntil += delta;
        if (form.jumpedAt != 0) form.jumpedAt += delta;
        if (form.nextStance != 0) form.nextStance += delta;
        if (form.pressureUntil != 0) form.pressureUntil += delta;
        if (form.nextPressure != 0) form.nextPressure += delta;
        if(form.nextInstinct!=0)form.nextInstinct+=delta;
        if(form.nextFeed!=0)form.nextFeed+=delta;
        if(form.instabilityUntil!=0)form.instabilityUntil+=delta;
        if(form.lastPressure!=0)form.lastPressure+=delta;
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
        if (!form.water()) {
            KaguneCombat.tick(player);
            if (FORMS.get(player) != form) return;
        }
        if (form.shape == KaguneForm.DRAGON_BURROW && now >= form.readyAt) {
            form.shape = KaguneForm.DRAGON_GUARD;
            publish(player, form, MagicNetwork.TendrilMotion.MANIFEST);
            sound(player, MaxMod.KAGUNE_SHELL_SOUND.get(), 1, kagunePitch(form));
        }
        if (form.spell == Spell.CENTIPEDE && now < form.readyAt && player.onGround()
                && player.getDeltaMovement().horizontalDistanceSqr() > .001) {
            player.setDeltaMovement(0, player.getDeltaMovement().y, 0);
            player.hurtMarked = true;
        }
        if (form.spell == Spell.CENTIPEDE && now == form.readyAt) {
            sound(player, MaxMod.KAGUNE_SHELL_SOUND.get(), .82f, kagunePitch(form));
            dust(form.level, player.position().add(0, 1, 0), BRIGHT_RED, 1.7f, 52, .86);
        }
        if (form.spell == Spell.BLOOD_TENDRILS && now == form.readyAt)
            sound(player, MaxMod.KAGUNE_SHELL_SOUND.get(), .48f, kagunePitch(form) * 1.30f);
        if (form.airUsed && player.onGround() && now - form.jumpedAt >= 6) form.airUsed = false;
        if (form.guarding && (now >= form.guardUntil || player.isSleeping())) guard(player, false);
        if (form.shape.extendedMovement(form.stage) && now >= Math.max(form.readyAt,form.dodgeUntil)
                && !KaguneCombat.secondaryBusy(player)) stride(player, form);
        else if (form.striding || form.climbing) { form.striding = false; form.climbing = false; publish(player, form, MagicNetwork.TendrilMotion.NONE); }
        tickSanity(player, form, now);
    }

    private static int stage(ServerPlayer player, Form form) {
        if (!form.usesSanity()) return 1;
        int rank = form.spell.disciplineMasteryRank(Spellbook.masteryCredits(player, form.spell));
        return form.shape == KaguneForm.BLOOD ? KaguneForm.bloodStage(rank, form.sanity)
                : KaguneForm.centipedeStage(rank, form.sanity);
    }

    static boolean unstable(ServerPlayer p){
        Form f=form(p);return f!=null&&f.usesSanity()&&f.level.getGameTime()<f.instabilityUntil;
    }
    static void startFood(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start event){
        if(event.getEntity() instanceof ServerPlayer p && !p.getAbilities().instabuild){
            Form f=form(p);
            if(f!=null&&f.usesSanity()&&event.getItem().has(net.minecraft.core.component.DataComponents.FOOD))event.setCanceled(true);
        }
    }
    static void feed(ServerPlayer player,LivingEntity target,boolean bite){
        Form f=form(player);
        if(f==null||!f.usesSanity()||player.getAbilities().instabuild
                ||!(target instanceof Enemy||target instanceof ServerPlayer)||target==player)return;
        long now=f.level.getGameTime();
        if(now<f.nextFeed)return;
        f.nextFeed=now+(bite?12:30);
        var food=player.getFoodData();
        food.setFoodLevel(Math.min(20,food.getFoodLevel()+(bite?2:1)));
    }
    private static void tickSanity(ServerPlayer player, Form form, long now) {
        if (!form.usesSanity()) return;
        if(form.nextInstinct==0||now>=form.nextInstinct){
            form.nextInstinct=now+20;
            if(!player.getAbilities().instabuild)player.causeFoodExhaustion(KaguneInstinct.exhaustion(form.sanity));
            if(form.sanity<=50) sound(player,SoundEvents.WARDEN_HEARTBEAT,.22f+(100-form.sanity)*.004f,.85f+(100-form.sanity)*.005f);
            if(form.sanity<=25&&now<=form.pressureUntil&&now>=form.instabilityUntil+80
                    && CombatControls.valid(player)&&!KaguneCombat.secondaryBusy(player)&&!form.striding&&!form.climbing
                    &&form.level.getRandom().nextFloat()<KaguneInstinct.interruptionChance(form.sanity)){
                form.instabilityUntil=now+KaguneInstinct.interruptionTicks(form.sanity);
                form.guarding=false;form.guardUntil=0;
                publish(player,form,MagicNetwork.TendrilMotion.INSTABILITY);
            }
            if(form.lastPressure!=0&&now-form.lastPressure>=160&&!form.striding&&!form.climbing&&!KaguneCombat.secondaryBusy(player))
                setSanity(player,form,form.sanity+(form.guarding?2:1));
        }
        if (form.sanity > 0 && form.nextPressure != 0 && now >= form.nextPressure && now <= form.pressureUntil) {
            form.nextPressure = now + 20;
            setSanity(player, form, form.sanity - SANITY_TICK_LOSS);
            return;
        }
        int stage = stage(player, form);
        if (stage != form.stage) {
            manifestStage(player, form, stage);
        }
    }

    private static void setSanity(ServerPlayer player, Form form, int sanity) {
        int previous = form.sanity;
        form.sanity = Math.clamp(sanity, 0, KaguneForm.MAX_SANITY);
        int stage = stage(player, form);
        if (stage != form.stage) {
            manifestStage(player, form, stage);
        } else if (form.sanity != previous) {
            publish(player, form, MagicNetwork.TendrilMotion.NONE);
        }
    }

    private static void manifestStage(ServerPlayer player, Form form, int stage) {
        form.stage = stage;
        publish(player, form, MagicNetwork.TendrilMotion.MANIFEST);
        sound(player, MaxMod.KAGUNE_SHELL_SOUND.get(), .72f, kagunePitch(form));
    }

    private static void pressure(ServerPlayer player, Form form, int immediate) {
        if (!form.usesSanity()) return;
        long now = form.level.getGameTime();
        if (form.nextPressure == 0 || now > form.pressureUntil) form.nextPressure = now + 20;
        form.pressureUntil = now + SANITY_COMBAT_TICKS;
        form.lastPressure=now;
        setSanity(player, form, form.sanity - immediate);
    }

    static void recordStrike(ServerPlayer player, LivingEntity target) {
        recordStrike(player, target instanceof Enemy);
    }

    static void recordStrike(ServerPlayer player, boolean hostile) {
        Form form = form(player);
        if (form == null) return;
        if (hostile) Spellbook.practice(player, form.spell);
        pressure(player, form, SANITY_ON_STRIKE);
    }

    private static void stride(ServerPlayer player, Form form) {
        var inputs = player.getLastClientInput();
        boolean support = false;
        boolean climbing = false;
        if (inputs.jump() && !unstable(player) && CombatControls.valid(player) && !CurtainVeils.noMagic(player) && !Fullbring.sealed(player) && !player.isPassenger() && !player.isInWater() && !player.isInLava()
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
            // Extended walking may also suspend the avatar from a nearby overhead surface.
            var ceiling = AdvancedMagic.traceBlock(player, feet.add(0, 1.55, 0), feet.add(0, 5.0, 0));
            boolean overhead = ceiling.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                    && ceiling.getDirection() == net.minecraft.core.Direction.DOWN && form.level.hasChunkAt(ceiling.getBlockPos());
            support |= climbing || overhead;
            if (support) {
                Vec3 stride = direction.scale(form.guarding ? .12 : climbing ? .20 : form.spell == Spell.CENTIPEDE ? .61 : .47);
                double vertical = climbing ? (inputs.shift() ? -.28 : form.guarding ? .19 : .42)
                        : overhead ? Math.clamp((ceiling.getLocation().y - 2.8 - feet.y) * .35, -.30, .40) : ground;
                Vec3 from = player.position(), to = from.add(stride.x, vertical, stride.z);
                if (ClosedDomains.barrier(form.level, from, to) != null || CurtainVeils.deniesMovement(form.level, from, to)) {
                    stride = Vec3.ZERO; vertical = 0;
                }
                player.setDeltaMovement(stride.x, vertical, stride.z);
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

    static void onDodge(ServerPlayer player,int ticks) {
        Form form=form(player);
        if(form==null||form.shape==KaguneForm.DRAGON_BURROW)return;
        long now=form.level.getGameTime();
        form.dodgeUntil=Math.max(form.dodgeUntil,now+Math.max(8,ticks));
        form.striding=false;form.climbing=false;form.guarding=false;form.guardUntil=0;
        if(!form.water()){
            KaguneCombat.cancelForDodge(player);
            publish(player,form,MagicNetwork.TendrilMotion.POUNCE);
        }else publish(player,form,MagicNetwork.TendrilMotion.NONE);
    }

    static boolean movementReady(ServerPlayer player) {
        Form f=form(player);
        return f!=null&&f.shape!=KaguneForm.DRAGON_BURROW&&f.level.getGameTime()>=f.readyAt;
    }

    static void jump(ServerPlayer player) {
        Form form = form(player);
        if (form == null || unstable(player) || !CombatControls.valid(player)
                || CurtainVeils.noMagic(player) || Fullbring.sealed(player)
                || !MagicCasting.relicAvailable(player) || form.airUsed || KaguneCombat.secondaryBusy(player)
                || !form.shape.spaceSpring(form.stage,player.onGround()) || player.isPassenger() || player.isSleeping()
                || player.isInWater() || player.isInLava() || player.isFallFlying() || player.getAbilities().flying
                || player.onClimbable() || LANDINGS.containsKey(player)
                || form.level.getGameTime() < Math.max(form.readyAt,form.dodgeUntil)) return;
        Vec3 predicted=player.position().add(0,.79,0);
        if(!CombatControls.pathAllowed(player,predicted))return;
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
        if (form == null || raised && (BindingVow.has(player, VowKind.UNTOUCHABLE)
                || !CombatControls.valid(player) || CurtainVeils.noMagic(player) || !ready(player))) return;
        if (raised) form.guardUntil = form.level.getGameTime() + GUARD_TIMEOUT;
        if (form.guarding == raised) return;
        form.guarding = raised;
        if(raised)form.guardRaised=form.level.getGameTime();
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
        if (form == null || unstable(player) || form.shape == KaguneForm.DRAGON_BURROW || KaguneCombat.secondaryBusy(player) || !reserveStrike(form)) return;
        if (player.isShiftKeyDown() && KaguneCombat.launcherForm(form.shape, form.stage)) { KaguneCombat.uppercut(player); return; }
        if (form.shape == KaguneForm.CENTIPEDE || form.shape == KaguneForm.BLOOD) {
            KaguneCombat.basicBlood(player,form.shape,form.stage,form.alternate);
            return;
        }
        if (form.shape.refined() || form.shape.dragon()) {
            KaguneCombat.basic(player, form.shape);
            return;
        }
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
                recordStrike(player, living);
            }
        }
    }

    static void secondary(ServerPlayer player) {
        Form form = form(player);
        if (form == null || !form.shape.usesSecondary() || !ready(player) || form.guarding
                || !player.getMainHandItem().isEmpty() || !CombatControls.valid(player)
                || CombatControls.guarding(player) || CurtainVeils.noMagic(player)
                || KaguneCombat.secondaryBusy(player)) return;
        long now = form.level.getGameTime();
        if (now < Math.max(form.nextSecondary, form.nextStrike)) return;
        if (KaguneCombat.secondary(player, form.shape, form.stage)) {
            form.nextSecondary = now + (form.shape.dragon() ? 60 : form.shape == KaguneForm.REFINED_TENDRIL ? 30 : 35);
            form.nextStrike = now + 10;
        }
    }

    private static boolean reserveStrike(Form form) {
        long now = form.level.getGameTime();
        if (form.guarding || now < Math.max(form.nextStrike, form.readyAt)) return false;
        int cooldown = switch (form.shape) {
            case CENTIPEDE -> form.stage == 3 ? 9 : 12;
            case REFINED_CLAW -> 12;
            case REFINED_TENDRIL -> 5;
            case DRAGON_GUARD -> 12;
            case DRAGON_BLADE -> 12;
            case WATER -> form.waterProfile == PrimordialTide.Profile.VAPOR ? 4 : 7;
            default -> 7;
        };
        form.nextStrike = now + (form.shape.refined()?KaguneMastery.recovery(cooldown,form.refinement):cooldown);
        return true;
    }

    private static void strikeMotion(ServerPlayer player, Form form, Vec3 start, Vec3 end) {
        int limb = form.level.getRandom().nextInt(form.water() ? 4 : KaguneForm.bloodLimbCount(form.stage));
        motion(player, MagicNetwork.TendrilMotion.STRIKE, limb, (float) start.distanceTo(end));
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
        LivingEntity struck = null;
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
            if (target.hurtServer(form.level, damage, Spell.CENTIPEDE.damage(player, (slam ? 14 : 10) * charge, target))) {
                AccessoryEffects.bloodKill(player, Spell.CENTIPEDE, target);
                if (struck == null || !(struck instanceof Enemy) && target instanceof Enemy) struck = target;
                target.push(forward.x * .40, slam ? .24 : .12, forward.z * .40);
                target.hurtMarked = true;
                CombatFlow.landed(player,target,slam?"heavy":"light",slam?13:8);
                dust(form.level, target.getBoundingBox().getCenter(), BRIGHT_RED, .84f, 12, .18);
            }
        }
        var motion = slam ? MagicNetwork.TendrilMotion.SLAM : MagicNetwork.TendrilMotion.SWIPE;
        int limb = nextAppendage(player, form.stage == 1 ? 1 : 2);
        motion(player, motion, limb, (float) reach);
        if (struck != null) recordStrike(player, struck);
        if (slam) MagicNetwork.effect(player, MagicNetwork.Effect.CENTIPEDE_SLAM, origin, tip);
        sound(player, slam ? SoundEvents.RAVAGER_ATTACK : SoundEvents.PLAYER_ATTACK_SWEEP, .85f, slam ? .68f : .80f);
    }

    static void damage(LivingIncomingDamageEvent event) {
        if (event.getAmount() <= 0) return;
        var source = event.getSource();
        LivingEntity target = event.getEntity();
        if (source.is(DamageTypes.PLAYER_ATTACK) && source.getEntity() instanceof ServerPlayer attacker) {
            Form form = form(attacker);
            if (form != null && (form.shape == KaguneForm.BLOOD || form.water())
                    && !form.guarding && AdvancedMagic.canHit(attacker, target)) {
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
        Form defender = player == null ? null : form(player);
        if (defender != null && defender.shape == KaguneForm.DRAGON_GUARD && !CurtainVeils.noMagic(player))
            event.setAmount(event.getAmount() * .75f);
    }

    static void tendrilMelee(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0) return;
        if (event.getEntity() instanceof ServerPlayer hurt && event.getSource().getEntity() instanceof LivingEntity attacker
                && attacker != hurt && !attacker.isAlliedTo(hurt) && !CurtainVeils.noMagic(hurt)) {
            Form defender = form(hurt);
            if (defender != null) pressure(hurt, defender, SANITY_ON_WOUND);
        }
        if (event.getSource().is(DamageTypes.PLAYER_ATTACK) && event.getSource().getEntity() instanceof ServerPlayer player
                && AdvancedMagic.canHit(player, event.getEntity())) {
            Form form = form(player);
            if (form != null && (form.shape == KaguneForm.BLOOD || form.water()) && !form.guarding)
                recordStrike(player, event.getEntity());
        }
    }

    private static boolean blockHit(ServerPlayer player, LivingEntity target, LivingIncomingDamageEvent event) {
        if (player == null || !CombatControls.valid(player) || CurtainVeils.noMagic(player)) return false;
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
        boolean perfect=form.shape.refined()&&form.level.getGameTime()-form.guardRaised<=4;
        event.setAmount(event.getAmount()*(perfect?.15f:.25f));
        if(perfect&&player==target&&source.getEntity() instanceof LivingEntity enemy&&AdvancedMagic.canHit(player,enemy)){form.guardRaised=-100;refine(player);}
        if (form.spell == Spell.BLOOD_TENDRILS && source.getEntity() instanceof net.minecraft.world.entity.monster.Enemy)
            Spellbook.practice(player, form.spell);
        dust(form.level, player.getBoundingBox().getCenter().add(facing.scale(0.65)), form.water() ? 0x68d9ff : BRIGHT_RED, 1.05f, 11, 0.24);
        sound(player, SoundEvents.SHIELD_BLOCK.value(), 0.55f, 0.83f);
        return true;
    }

    static void startTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer viewer) || !(event.getTarget() instanceof ServerPlayer player)) return;
        Form form = form(player);
        if (form != null) PacketDistributor.sendToPlayer(viewer,
                payload(player, form, ticksLeft(form), MagicNetwork.TendrilMotion.NONE, -1, 0));
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            FORMS.remove(player);
            LANDINGS.remove(player);
            KaguneCombat.end(player);
        }
    }

    static void clearLife(ServerPlayer player) {
        end(player);
        LANDINGS.remove(player);
    }

    private static void publish(ServerPlayer player, Form form, MagicNetwork.TendrilMotion motion) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, payload(player, form, ticksLeft(form), motion, -1, 0));
    }

    static void motion(ServerPlayer player, MagicNetwork.TendrilMotion motion, int limb, float reach) {
        Form form = form(player);
        if (form != null) PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,
                payload(player, form, ticksLeft(form), motion, limb, reach));
    }

    private static int ticksLeft(Form form) {
        return (int) Math.clamp(form.until - form.level.getGameTime(), 0, Integer.MAX_VALUE);
    }

    private static MagicNetwork.Tendrils payload(ServerPlayer player, Form form, int ticks,
                                                 MagicNetwork.TendrilMotion motion, int limb, float reach) {
        boolean active = ticks > 0;
        boolean centipede = form.shape == KaguneForm.CENTIPEDE;
        boolean alternate = form.alternate || centipede && form.stage == 3;
        return new MagicNetwork.Tendrils(player.getId(), ticks, active && form.guarding, motion, limb, reach,
                centipede, alternate, active && form.striding, active && form.climbing, form.water(),
                form.shape, form.stage, form.sanity,
                (int) Math.clamp(form.level.getGameTime() - form.formedAt, 0, Integer.MAX_VALUE),active?resource(player):0);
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

    private static void sound(ServerPlayer player, net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, BlockPos.containing(player.position()), sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static float kagunePitch(Form form) {
        return switch (form.shape.legacyAnatomy(form.stage)) {
            case 1 -> 1.24f;
            case 2 -> 1.08f;
            case 3 -> .92f;
            case 4 -> .80f;
            case 5 -> .68f;
            case 6 -> 1.38f;
            case 7 -> 1.14f;
            case 8 -> .98f;
            default -> 1;
        };
    }

    private static void dust(ServerLevel level, Vec3 pos, int color, float size, int count, double spread) {
        var dust = new DustParticleOptions(color, size);
        level.sendParticles(dust, pos.x, pos.y, pos.z, count, spread, spread, spread, 0.015);
    }
}

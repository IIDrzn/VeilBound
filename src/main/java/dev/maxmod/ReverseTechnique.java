package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

final class ReverseTechnique {
    private static final Spell SPELL = Spell.REVERSE_CURSED_TECHNIQUE;
    private static final Map<ServerPlayer, Channel> CHANNELS = new WeakHashMap<>();
    private record Channel(ServerLevel level, ServerPlayer target, int slot, long began, boolean supreme) {}

    private ReverseTechnique() {}

    static boolean begin(ServerPlayer caster, int slot, boolean alternate) {
        if (CHANNELS.containsKey(caster) || !canPay(caster)) return false;
        ServerPlayer target = alternate ? aimedAlly(caster) : caster;
        if (target == null || !validRecipient(caster,target) || target.getHealth() >= target.getMaxHealth()) return false;
        boolean supreme=target==caster&&HeianSupreme.active(caster);
        CHANNELS.put(caster, new Channel(caster.level(), target, slot, caster.level().getGameTime(),supreme));
        MagicCasting.playPose(caster, SPELL, MagicNetwork.CastPhase.CHANNEL);
        pulse(caster,target,supreme); // one useful pulse even on a tap; further pulses require holding
        return true;
    }

    private static ServerPlayer aimedAlly(ServerPlayer caster) {
        Vec3 eyes = caster.getEyePosition();
        Vec3 end = AdvancedMagic.trace(caster, eyes, eyes.add(caster.getLookAngle().scale(13)));
        var hit = ProjectileUtil.getEntityHitResult(caster.level(), caster, eyes, end, new AABB(eyes, end).inflate(.4),
                entity -> entity instanceof ServerPlayer player && validRecipient(caster, player), .3f);
        return hit == null ? null : (ServerPlayer) hit.getEntity();
    }

    private static boolean validRecipient(ServerPlayer caster, ServerPlayer target) {
        return target.isAlive() && !target.isSpectator() && target.level() == caster.level() && !CurtainVeils.noMagic(target)
                && (target == caster || (caster.isAlliedTo(target) || !caster.canHarmPlayer(target)
                        || caster.getTeam() == null && target.getTeam() == null)
                        && caster.distanceToSqr(target) <= 13 * 13 && caster.hasLineOfSight(target)
                        && ClosedDomains.barrier(caster.level(), caster.getEyePosition(), target.getBoundingBox().getCenter()) == null
                        && !CurtainVeils.blocksSight(caster.level(), caster.position(), target.position()));
    }

    private static boolean canPay(ServerPlayer caster) {
        return caster.isCreative() || (VampireMagic.vampire(caster) ? VampireMagic.blood(caster) >= 1
                : caster.getFoodData().getFoodLevel() > 2);
    }

    static void tick(ServerPlayer caster) {
        Channel channel = CHANNELS.get(caster);
        if (channel == null) return;
        long age = channel.level().getGameTime() - channel.began();
        var target = channel.target();
        if (caster.level() != channel.level() || !caster.isAlive() || Fullbring.sealed(caster) || caster.isSpectator()
                || CurtainVeils.noMagic(caster) || channel.supreme()&&!HeianSupreme.active(caster) || !validRecipient(caster, target) || !canPay(caster)
                || Spellbook.bound(caster, channel.slot()) != SPELL
                || Spellbook.alternate(caster, channel.slot()) != (target != caster) || target.getHealth() >= target.getMaxHealth() || age >= (channel.supreme()?43:65)) {
            clear(caster);
            return;
        }
        if (age % 6 == 0)
            MagicNetwork.effect(caster, MagicNetwork.Effect.REVERSE_HEAL, caster.getBoundingBox().getCenter(),
                    target.getBoundingBox().getCenter().add(0,caster==target?.65:0,0), caster == target ? (channel.supreme()?-1.25f:-.7f) : .7f);
        int interval=channel.supreme()?12:18;
        if (age < interval || age % interval != 0 || age > 3*interval) return;
        pulse(caster,target,channel.supreme());
    }

    private static void pulse(ServerPlayer caster,ServerPlayer target,boolean supreme){
        if(!canPay(caster)||target.getHealth()>=target.getMaxHealth())return;
        if (!caster.isCreative()) {
            if (VampireMagic.vampire(caster)) VampireMagic.spendBlood(caster, 1);
            else caster.getFoodData().setFoodLevel(caster.getFoodData().getFoodLevel() - 1);
        }
        float before = target.getHealth();
        target.heal(AccessoryRolls.heal(caster, supreme?5f:caster == target ? 2.5f : 3));
        if (target.getHealth() > before) {
            AccessoryEffects.healing(caster, target);
            Vec3 torso = target.getBoundingBox().getCenter();
            MagicNetwork.effect(caster, MagicNetwork.Effect.REVERSE_HEAL, torso, torso.add(0, .75, 0), supreme?2.2f:1.4f);
            Spellbook.practice(caster, SPELL);
        }
    }

    static boolean active(ServerPlayer caster) { return CHANNELS.containsKey(caster); }
    static boolean supremeSelf(ServerPlayer caster){Channel c=CHANNELS.get(caster);return c!=null&&c.level()==caster.level()&&c.supreme()&&HeianSupreme.active(caster);}

    static void release(ServerPlayer caster, int slot) {
        Channel channel = CHANNELS.get(caster);
        if (channel != null && channel.slot() == slot) clear(caster);
    }

    static void clear(ServerPlayer caster) {
        if (CHANNELS.remove(caster) == null) return;
        MagicCasting.recover(caster, SPELL);
        MagicCasting.playPose(caster, SPELL, MagicNetwork.CastPhase.CANCEL);
    }

    static void damaged(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() > 0 && event.getEntity() instanceof ServerPlayer caster) clear(caster);
    }
}

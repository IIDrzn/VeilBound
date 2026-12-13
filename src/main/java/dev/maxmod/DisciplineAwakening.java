package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

final class DisciplineAwakening {
    private static final Map<ServerPlayer, Form> FORMS = new WeakHashMap<>();
    private record Form(ServerLevel level, Spell spell, long started, long ends) {}

    private DisciplineAwakening() {}

    static boolean supports(Spell spell) {
        return spell == Spell.FLOWING_RED_SCALES || spell == Spell.PRIMORDIAL_TIDE || spell == Spell.JET_STREAM || spell == Spell.THUNDER_ASCENSION || spell == Spell.GRAVITY_SOVEREIGN || spell==Spell.GOD_OF_SPEED;
    }

    static boolean begin(ServerPlayer player, Spell spell) {return begin(player,spell,false);}
    static boolean begin(ServerPlayer player, Spell spell,boolean alternate) {
        if (!supports(spell)) return false;
        if(spell==Spell.FLOWING_RED_SCALES&&!FlowingScales.canBegin(player,alternate))return false;
        if (!player.isCreative()&&spell!=Spell.FLOWING_RED_SCALES) {
            boolean paid = switch (spell) {
                case SHRINE_MANIFESTATION -> CursedMagic.afflicted(player) && player.getFoodData().getFoodLevel() >= 8;
                default -> player.getFoodData().getFoodLevel() >= 6;
            };
            if (!paid) {
                player.sendSystemMessage(Component.translatable("message.maxmod.awakening.resource", spell.nameText()), true);
                return false;
            }
        }
        end(player, null);
        FireProgression.finishInfernal(player);
        BloodMagic.end(player);
        EyeMagic.endForm(player);
        HollowMagic.end(player);
        SaiyanMagic.end(player);
        AscendedMagic.end(player);
        QuincyMagic.endForm(player);
        Fullbring.endMantle(player);
        ServerLevel level = player.level();
        long now = level.getGameTime();
        var form = new Form(level, spell, now, spell==Spell.FLOWING_RED_SCALES?Long.MAX_VALUE:now + (spell == Spell.JET_STREAM ? JetStream.duration(player) : spell == Spell.PRIMORDIAL_TIDE ? PrimordialTide.duration(player) : Spellbook.duration(player, spell, 360)));
        FORMS.put(player, form);
        if(spell==Spell.FLOWING_RED_SCALES)FlowingScales.begin(player,alternate);
        AccessoryEffects.transformed(player, spell);
        if (spell == Spell.PRIMORDIAL_TIDE) PrimordialTide.begin(player);
        if (spell == Spell.JET_STREAM) JetStream.apply(player);
        if (spell == Spell.THUNDER_ASCENSION) {
            Vec3 feet = player.position();
            Vec3 chest = feet.add(0, player.getBbHeight() * .66, 0);
            MagicNetwork.effect(player, MagicNetwork.Effect.THUNDER_RISE, feet, chest, player.getScale());
        }
        visual(player, form, now);
        if(spell==Spell.GOD_OF_SPEED){Speedster.resetCharge(player);Speedster.syncVisual(player);}
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.2f, .73f);
        return true;
    }

    static boolean active(ServerPlayer player, Spell spell) {
        Form form = FORMS.get(player);
        return form != null && (spell == null || form.spell == spell) && form.level == player.level()
                && form.ends > form.level.getGameTime() && !CurtainVeils.noMagic(player);
    }

    static void credit(ServerPlayer player, Spell spell, LivingEntity target) {
        if (target instanceof Enemy && active(player, spell)) Spellbook.practice(player, spell);
    }

    static boolean end(ServerPlayer player, Spell expected) {
        Form form = FORMS.get(player);
        if (form == null || expected != null && form.spell != expected) return false;
        FORMS.remove(player);
        if(form.spell==Spell.GOD_OF_SPEED){Speedster.resetCharge(player);Speedster.syncVisual(player);}
        if(form.spell==Spell.FLOWING_RED_SCALES)FlowingScales.end(player);
        if (form.spell == Spell.PRIMORDIAL_TIDE) PrimordialTide.end(player);
        if (form.spell == Spell.THUNDER_ASCENSION)
            MagicNetwork.effect(player, MagicNetwork.Effect.THUNDER_BODY, player.position(), player.position(), 0);
        if (form.spell == Spell.GRAVITY_SOVEREIGN)
            MagicNetwork.effect(player,MagicNetwork.Effect.GRAVITY_SOVEREIGN_FIELD,player.position(),player.position(),0);
        if (form.spell == Spell.JET_STREAM) {
            JetStream.remove(player);
            MagicNetwork.effect(player, MagicNetwork.Effect.JET_STREAM_END, player.position(), player.position(), 1);
        }
        MagicCasting.playPose(player, form.spell, MagicNetwork.CastPhase.CANCEL);
        MagicCasting.formEnded(player, form.spell);
        return true;
    }

    static void prune(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form != null && !Spellbook.equipped(player, form.spell)) end(player, null);
    }

    static void transfer(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form == null || form.level == player.level()) return;
        long oldNow = form.level.getGameTime(), newNow = player.level().getGameTime();
        if (oldNow >= form.ends || !player.isAlive() || player.isSpectator()) { end(player, null); return; }
        long delta = newNow - oldNow;
        FORMS.put(player, new Form(player.level(), form.spell, form.started + delta,
                form.ends == Long.MAX_VALUE ? Long.MAX_VALUE : form.ends + delta));
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        Form form = FORMS.get(player);
        if (form == null) return;
        long now = player.level().getGameTime();
        if (form.level != player.level() || now >= form.ends || !player.isAlive() || player.isSpectator()
                || Fullbring.sealed(player) || CurtainVeils.noMagic(player) || HollowRebirth.active(player)
                || HollowRebirth.entering(player) || VampireMagic.bat(player)
                || form.spell == Spell.SHRINE_MANIFESTATION && !player.isCreative() && !CursedMagic.afflicted(player)) {
            end(player, null);
            return;
        }
        if(form.spell==Spell.FLOWING_RED_SCALES){if(!FlowingScales.tick(player))end(player,null);return;}
        if (TemporalMagic.frozen(player)) return;
        if (form.spell == Spell.JET_STREAM) JetStream.tick(player);
        if (now % 20 == 0 && !player.isCreative())
            player.causeFoodExhaustion(form.spell == Spell.JET_STREAM ? JetStream.exhaustion(player) : .6f);
        if (now % 6 == 0) visual(player, form, now);
    }

    private static void visual(ServerPlayer player, Form form, long now) {
        Vec3 at = player.position();
        double age = now - form.started;
        switch (form.spell) {
            case GOD_OF_SPEED -> Speedster.aura(player,true);
            case THUNDER_ASCENSION -> {
                int capacity = LightningBalance.CAPACITY.get();
                float fill = Math.clamp(ExtrasData.get(player).getIntOr("lightning_static", 0), 0, capacity) / (float) capacity;
                MagicNetwork.effect(player, MagicNetwork.Effect.THUNDER_BODY, at, at, 1 + fill);
                if (age == 0 || (long) age % 24 == 0) {
                    Vec3 shoulder = at.add(0, player.getBbHeight() * .8, 0);
                    Vec3 overhead = shoulder.add(Math.cos(age * .3) * 1.7, age == 0 ? 6 : 2, Math.sin(age * .3) * 1.7);
                    MagicNetwork.effect(player, MagicNetwork.Effect.CHIDORI_THRUST, overhead, shoulder,
                            age == 0 ? 1.25f : .55f + fill * .25f);
                }
            }
            case JET_STREAM -> {
                Vec3 chest = at.add(0, player.getBbHeight() * .58, 0);
                Vec3 current = player.getDeltaMovement().multiply(-1, 0, -1);
                if (current.lengthSqr() < .01) current = player.getLookAngle().scale(-.18);
                MagicNetwork.studioEffect(player, MagicNetwork.Effect.WIND_STEP,
                        chest, chest.add(current.scale(JetStream.advancedAppearance(player) ? 5 : 3)), .75f, MagicNetwork.VisualOrigin.JET_STREAM_TRAIL,-1);
                MagicNetwork.effect(player, MagicNetwork.Effect.JET_STREAM_CURRENT, chest,
                        chest.add(0, player.getBbHeight() * .54, 0),
                        player.getScale() * (JetStream.advancedAppearance(player) ? -1 : 1));
            }
            case GRAVITY_SOVEREIGN -> {
                MagicNetwork.effect(player, MagicNetwork.Effect.GRAVITY_SOVEREIGN_FIELD, at, at.add(0, 1, 0), 1);
                // Real block-textured motes from surrounding terrain, without removing blocks.
                var foot = player.blockPosition().below();
                for (int i = 0; i < 3; i++) {
                    var pos = foot.offset((i+ (int)(age/6)%3)-1,0,(int)(age/6+i)%3-1);
                    if (!form.level.hasChunkAt(pos)) continue;
                    var material = form.level.getBlockState(pos);
                    if (!material.isCollisionShapeFullBlock(form.level,pos) || material.hasBlockEntity()
                            || material.getBlock() instanceof FracturedTerrain) continue;
                    double a = age * .13 + i * Math.TAU/3;
                    form.level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK,material),
                            at.x+Math.cos(a)*1.8,at.y+.6+i*.4,at.z+Math.sin(a)*1.8,2,.12,.1,.12,.014);
                }
            }
            case ENLIGHTENMENT -> {
                form.level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 1.4, at.z, 7, .55, .66, .55, .025);
                MagicNetwork.effect(player, MagicNetwork.Effect.PHASE_SWIRL, player.getEyePosition(),
                        player.getEyePosition().add(player.getLookAngle()), .47f);
            }
            case SHRINE_MANIFESTATION -> {
                Vec3 chest = at.add(0, player.getBbHeight() * .6, 0);
                Vec3 cut = new Vec3(Math.cos(age * .3), .35, Math.sin(age * .3));
                MagicNetwork.effect(player, MagicNetwork.Effect.CLEAVE_CONTACT, chest, chest.add(cut), .9f);
                form.level.sendParticles(ParticleTypes.ASH, chest.x, chest.y, chest.z, 14, .53, .65, .53, .035);
            }
            default -> { }
        }
    }
}

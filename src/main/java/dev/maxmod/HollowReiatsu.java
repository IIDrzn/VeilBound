package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;

/** Cosmetic reactions to confirmed actions. Gameplay remains in the source technique. */
public final class HollowReiatsu {
    public enum Beat {
        MASK_CAST(0), ENTRY(1), FINISHER(2), SONIDO(3), GUARD(4), CERO(5), GRAN_REY(6), LANDING(7),
        BALA_MUZZLE(8), BALA_CONTACT(9), PESQUISA(10), PESQUISA_INCOMPLETE(11), PESQUISA_PRIMAL(12),
        CAJA_RETURN(13), POINT_BLANK(14), CERO_CONTACT(15), GRAN_CONTACT(16),
        HIERRO_INCOMPLETE_FORM(17), HIERRO_PRIMAL_FORM(18), HIERRO_INCOMPLETE_HIT(19), HIERRO_PRIMAL_HIT(20),
        BALA_INCOMPLETE_MUZZLE(21),
        BALA_PRIMAL_MUZZLE(22),
        BALA_INCOMPLETE_CONTACT(23),
        BALA_PRIMAL_CONTACT(24),
        CERO_INCOMPLETE_CONTACT(25),
        CERO_PRIMAL_CONTACT(26),
        GRAN_INCOMPLETE_CONTACT(27),
        GRAN_PRIMAL_CONTACT(28),
        POINT_BLANK_INCOMPLETE(29),
        POINT_BLANK_PRIMAL(30), BALA_STORM_MUZZLE(31), BALA_STORM_CONTACT(32), SPIRITUAL_PERCEPTION(33), ABSOLUTE_HIERRO_FORM(34), ABSOLUTE_HIERRO_HIT(35), ABSOLUTE_DEFLECT(36), OSCURAS_IMPACT(37), GRAN_SUPREME_CONTACT(38), POINT_BLANK_SUPREME(39), CAJA_SUPREME_RETURN(40), INSTINCT_MELEE_STEP(41), INSTINCT_AIR_STEP(42), INSTINCT_STEP_MELEE(43), INSTINCT_FINISHER(44), INSTINCT_STEP_BALA(45), INSTINCT_STEP_CERO(46), INSTINCT_DOBLE_GRAN(47), INSTINCT_MELEE_CAST(48), ABSOLUTE_IDLE(49), ABSOLUTE_STEP(50), ABSOLUTE_CAST(51), ABSOLUTE_MELEE(52), ABSOLUTE_RISE(53), BALA_STORM_RIGHT(54), BALA_STORM_LEFT(55);
        public final int id;
        Beat(int id) { this.id = id; }
        public static Beat byId(int id) {
            return id >= 0 && id < values().length ? values()[id] : null;
        }
    }

    private HollowReiatsu() {}

    static void emit(ServerPlayer player, Beat beat, Vec3 start, Vec3 end) {
        if(TrueVastoLorde.active(player)){
            Beat supreme=switch(beat){case SONIDO->Beat.ABSOLUTE_STEP;case CERO,GRAN_REY->Beat.ABSOLUTE_CAST;default->null;};
            if(supreme!=null)detail(player,supreme,start,end);
            return;
        }
        if (beat == Beat.MASK_CAST ? !HollowMagic.active(player) : !HollowMagic.sudo(player)) return;
        MagicNetwork.effect(player, MagicNetwork.Effect.HOLLOW_PRESSURE, start, end, beat.id);
    }

    static void release(ServerPlayer player, Beat beat, Vec3 start, Vec3 end) {
        if(TrueVastoLorde.active(player)){emit(player,beat,start,end);return;}
        if (HollowMagic.active(player)) emit(player, Beat.MASK_CAST, start, end);
        else emit(player, beat, start, end);
    }

    static void detail(ServerPlayer player, Beat beat, Vec3 start, Vec3 end) {
        MagicNetwork.effect(player, MagicNetwork.Effect.HOLLOW_PRESSURE, start, end, beat.id);
    }

    /** Resolve the visual form from the originating cast, not the form at a delayed impact. */
    static void techniqueDetail(ServerPlayer player, HollowProgression.Profile profile, Beat ordinary, Vec3 start, Vec3 end) {
        Beat beat = switch (profile) {
            case ORDINARY -> ordinary;
            case SUDO -> switch (ordinary) {
                case BALA_MUZZLE -> Beat.BALA_INCOMPLETE_MUZZLE;
                case BALA_CONTACT -> Beat.BALA_INCOMPLETE_CONTACT;
                case CERO_CONTACT -> Beat.CERO_INCOMPLETE_CONTACT;
                case GRAN_CONTACT -> Beat.GRAN_INCOMPLETE_CONTACT;
                case POINT_BLANK -> Beat.POINT_BLANK_INCOMPLETE;
                default -> ordinary;
            };
            case SUPREME -> switch(ordinary){
                case BALA_MUZZLE->Beat.BALA_STORM_MUZZLE;case BALA_CONTACT->Beat.BALA_STORM_CONTACT;
                case CERO_CONTACT->Beat.OSCURAS_IMPACT;case GRAN_CONTACT->Beat.GRAN_SUPREME_CONTACT;case POINT_BLANK->Beat.POINT_BLANK_SUPREME;default->ordinary;
            };
            case VASTO -> switch (ordinary) {
                case BALA_MUZZLE -> Beat.BALA_PRIMAL_MUZZLE;
                case BALA_CONTACT -> Beat.BALA_PRIMAL_CONTACT;
                case CERO_CONTACT -> Beat.CERO_PRIMAL_CONTACT;
                case GRAN_CONTACT -> Beat.GRAN_PRIMAL_CONTACT;
                case POINT_BLANK -> Beat.POINT_BLANK_PRIMAL;
                default -> ordinary;
            };
        };
        detail(player, beat, start, end);
    }

    static void pesquisa(ServerPlayer player, double radius) {
        Beat beat = switch (HollowProgression.profile(player)) {
            case ORDINARY -> Beat.PESQUISA;
            case SUDO -> Beat.PESQUISA_INCOMPLETE;
            case VASTO -> Beat.PESQUISA_PRIMAL;
            case SUPREME -> Beat.SPIRITUAL_PERCEPTION;
        };
        Vec3 start = player.position();
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new MagicNetwork.Visual(MagicNetwork.Effect.HOLLOW_PRESSURE,start,start.add(0,radius,0),player.getId(),beat.id));
    }

    static void hierro(ServerPlayer player, HollowProgression.Profile profile, boolean hit, Vec3 start, Vec3 end) {
        Beat beat = switch (profile) {
            case ORDINARY -> null;
            case SUDO -> hit ? Beat.HIERRO_INCOMPLETE_HIT : Beat.HIERRO_INCOMPLETE_FORM;
            case VASTO -> hit ? Beat.HIERRO_PRIMAL_HIT : Beat.HIERRO_PRIMAL_FORM;
            case SUPREME -> hit?Beat.ABSOLUTE_HIERRO_HIT:Beat.ABSOLUTE_HIERRO_FORM;
        };
        if (beat != null) detail(player, beat, start, end);
    }

    static void melee(ServerPlayer player, boolean primal, int combo) {
        boolean sword = player.getMainHandItem().is(ItemTags.SWORDS);
        int band = combo + (sword ? 4 : 0) + (!player.onGround() ? 8 : 0);
        Vec3 start = player.getEyePosition().add(0, -.48, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.HOLLOW_MELEE, start,
                start.add(player.getLookAngle().scale(sword ? 2.65 : 1.82)), primal ? band : -band);
    }

    static void landed(LivingDamageEvent.Post event) {
        if(event.getInflictedDamage()>0&&event.getSource().getDirectEntity() instanceof ServerPlayer supreme
                &&event.getSource().is(DamageTypes.PLAYER_ATTACK)&&TrueVastoLorde.active(supreme)){
            HollowInstinct.melee(supreme,event.getEntity());return;
        }
        if (event.getInflictedDamage() > 0 && event.getSource().getEntity() instanceof ServerPlayer p
                && event.getSource().is(DamageTypes.PLAYER_ATTACK) && HollowMagic.sudo(p)) {
            int combo = HollowMagic.confirmedMelee(p);
            if (combo == 0) return;
            melee(p, false, combo);
            if (combo == 3) {
                Vec3 start = p.position().add(0, .72, 0);
                emit(p, Beat.FINISHER, start, start.add(p.getLookAngle().scale(3.7)));
            }
        }
    }

    static void landing(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getDistance() >= 5) {
            Vec3 at = player.position().add(0, .08, 0);
            emit(player, Beat.LANDING, at, at.add(0, 1, 0));
        }
    }
}

package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MagicNetwork;
import dev.maxmod.MaxMod;
import dev.maxmod.Spell;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.minecraft.util.context.ContextKey;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class SpellVisuals {
    public static boolean insideSealedDomain(Vec3 position) {
        var level = Minecraft.getInstance().level;
        if (level == null) return false;
        long now = level.getGameTime();
        for (Active active : EFFECTS) {
            var effect = active.effect();
            if (effect.effect() == MagicNetwork.Effect.CLOSED_DOMAIN && now - active.updatedAt() < active.lifetime()
                    && dev.maxmod.ShrineVisualStage.closedActive(effect.end().y-effect.start().y)
                    && position.distanceToSqr(effect.start()) < effect.scale() * effect.scale()) return true;
        }
        return false;
    }

    private static final Vec3 Y = new Vec3(0, 1, 0);

    static void endInfernal(int source) {
        EFFECTS.removeIf(active -> active.effect().source() == source && active.effect().effect() == MagicNetwork.Effect.INFERNAL_BODY);
    }

    static float avatarAssembly(int entity) {
        Minecraft game = Minecraft.getInstance();
        if (game.level == null) return 1;
        for (Active active : EFFECTS) {
            if (active.effect().effect() == MagicNetwork.Effect.FIRE_AVATAR_RISE && active.effect().source() == entity)
                return Math.clamp((game.level.getGameTime() - active.startedAt()
                        + game.getDeltaTracker().getGameTimeDeltaPartialTick(false)) / 31f, 0, 1);
        }
        return 1;
    }
    private static final List<Active> EFFECTS = new ArrayList<>();

    private SpellVisuals() {}

    public static void replay(MagicNetwork.Visual visual) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        if (visual.effect() == MagicNetwork.Effect.REPLAY_SHOT) {
            int color = (int) visual.scale();
            boolean fire = color == (Spell.FIREBALL.color & 0xffffff);
            var dust = new DustParticleOptions(color, fire ? 1.45f : 1f);
            for (int step = 1; step <= 4; step++) {
                Vec3 at = visual.start().lerp(visual.end(), step * .25);
            Vec3 mote = at.add((level.getRandom().nextDouble() - .5) * .23,
        (level.getRandom().nextDouble() - .5) * .23,
        (level.getRandom().nextDouble() - .5) * .23);
                level.addParticle(dust, mote.x, mote.y, mote.z, 0, 0, 0);
                level.addParticle(fire ? ParticleTypes.FLAME : ParticleTypes.SPLASH, at.x, at.y, at.z, 0, .02, 0);
            }
        }
        add(visual, level.getGameTime());
    }

    static boolean instinctAura(int id,long now){
        return EFFECTS.stream().anyMatch(a->a.effect().effect()==MagicNetwork.Effect.INSTINCT_AURA
                &&a.effect().source()==id&&a.effect().scale()>0&&now-a.updatedAt()<a.lifetime());
    }
    private record Active(MagicNetwork.Visual effect, long startedAt, long updatedAt, int lifetime, Vec3 previous) {
        Active(MagicNetwork.Visual effect, long startedAt, long updatedAt, int lifetime) {
            this(effect, startedAt, updatedAt, lifetime, effect.start());
        }
    }

    static void add(MagicNetwork.Visual visual, long now) {
        add(visual, now, -1);
    }

    static void add(MagicNetwork.Visual visual, long now, int age) {
        var kagune=MagicClient.tendrils(visual.source());
        if(kagune!=null&&kagune.shape()==dev.maxmod.KaguneForm.BLOOD){
            // Blood uses its attached organic mesh, not inherited blue pursuit or water-lash streaks.
            if(visual.effect()==MagicNetwork.Effect.COMBAT_PURSUIT||visual.effect()==MagicNetwork.Effect.STYLE_UNARMED_CONTACT
                    ||visual.effect()==MagicNetwork.Effect.WATER_DRAW||visual.effect()==MagicNetwork.Effect.LASH&&visual.scale()>=0)return;
        }
        if (visual.effect() == MagicNetwork.Effect.KAGUNE_MANIFEST && visual.scale() <= 1) {
            Vec3 heading = Vec3.ZERO;
            if (visual.scale() < 0) {
                for (Active previous : EFFECTS) {
                    if (previous.effect().effect() == visual.effect() && previous.effect().source() == visual.source())
                        heading = previous.effect().end().subtract(previous.effect().start()).multiply(1, 0, 1).normalize();
                }
            }
            EFFECTS.removeIf(active -> active.effect().effect() == visual.effect() && active.effect().source() == visual.source());
            if (visual.scale() == 0) return;
            if (visual.scale() < 0) {
                add(new MagicNetwork.Visual(visual.effect(), visual.start().subtract(heading.scale(.15)),
                        visual.start(), visual.source(), 3), now, KaguneVisuals.BURROW_EXIT);
                return;
            }
        }
        if (visual.effect() == MagicNetwork.Effect.VASTO_CERO_CHARGE && visual.scale() == 0) {
            EFFECTS.removeIf(active -> active.effect().source() == visual.source()
                    && active.effect().effect() == MagicNetwork.Effect.VASTO_CERO_CHARGE);
            return;
        }
        if(visual.effect()==MagicNetwork.Effect.METAL_SWORD){
            if(visual.scale()<0){
                int index=Math.round(-visual.scale()-1);
                EFFECTS.removeIf(a->a.effect().effect()==visual.effect()&&a.effect().source()==visual.source()&&a.effect().scale()>=10&&(int)a.effect().scale()-10==index);
                return;
            }
            if(visual.scale()>=10){
                int index=(int)visual.scale()-10;
                for(int i=0;i<EFFECTS.size();i++){
                    Active prior=EFFECTS.get(i);
                    if(prior.effect().effect()!=visual.effect()||prior.effect().source()!=visual.source()||prior.effect().scale()<10||(int)prior.effect().scale()-10!=index)continue;
                    Vec3 previous=prior.previous().lerp(prior.effect().start(),Math.clamp((now-prior.updatedAt())/2.0,0,1));
                    EFFECTS.set(i,new Active(visual,prior.startedAt(),now,7,previous));return;
                }
                EFFECTS.add(new Active(visual,now,now,7));return;
            }
        }
        if((visual.effect()==MagicNetwork.Effect.FULLBRING_GUARD||visual.effect()==MagicNetwork.Effect.FULLBRING_CROSS_CHARGE)&&visual.scale()==0){
            EFFECTS.removeIf(a->a.effect().effect()==visual.effect()&&a.effect().source()==visual.source());return;
        }
        if(visual.effect()==MagicNetwork.Effect.FULLBRING_IMPACT){
            EFFECTS.removeIf(a->a.effect().source()==visual.source()&&(a.effect().effect()==MagicNetwork.Effect.FULLBRING_BLADE_PROJECTILE||a.effect().effect()==MagicNetwork.Effect.FULLBRING_CROSS_FLIGHT||a.effect().effect()==MagicNetwork.Effect.FULLBRING_GOLD));
        }
        if(visual.effect()==MagicNetwork.Effect.BLOOD_RESONANCE&&visual.scale()==0){
            EFFECTS.removeIf(a->a.effect().effect()==visual.effect()&&a.effect().source()==visual.source()&&a.effect().scale()>0);
            return;
        }
        if(visual.effect()==MagicNetwork.Effect.DODGE_KAGUNE&&visual.scale()<=-6){TendrilLayer.grab(visual,now);return;}
        if(visual.effect()==MagicNetwork.Effect.GUM_LIMB){RubberLimbVisuals.receive(visual,now);return;}
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if(visual.effect()==MagicNetwork.Effect.REVERSAL_WAVE&&visual.scale()==-5)EFFECTS.removeIf(a->a.effect().effect()==visual.effect()&&a.effect().source()==visual.source()&&a.effect().scale()==-5);
        if (visual.effect() == MagicNetwork.Effect.FULLBRING_SUMMON) stopFullbringSummon(visual.source());
        if (visual.effect() == MagicNetwork.Effect.DIVERGENT_HIT && (visual.scale() == 0 || visual.scale() >= 10)) {
            EFFECTS.removeIf(active -> active.effect().effect() == MagicNetwork.Effect.DIVERGENT_HIT
                    && active.effect().source() == visual.source() && active.effect().scale() >= 10);
            if (visual.scale() == 0) return;
        }
        if (visual.effect() == MagicNetwork.Effect.QUINCY_BOW && level != null
                && (level.getEntity(visual.source()) instanceof net.minecraft.world.entity.player.Player
                ||level.getEntity(visual.source()) instanceof dev.maxmod.QuincyAscendant)) {
            QuincyBowLayer.update(visual.source(),now,visual);
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.ZANPAKUTO_MEDITATION && visual.scale() < 0) {
            EFFECTS.removeIf(active -> active.effect().effect() == visual.effect() && active.effect().source() == visual.source());
            return;
        }
        if ((visual.effect() == MagicNetwork.Effect.CLOSED_DOMAIN || visual.effect() == MagicNetwork.Effect.DOMAIN_GATHER)
                && visual.scale() == 0) {
            EFFECTS.removeIf(active -> active.effect().effect() == visual.effect()
                    && active.effect().source() == visual.source());
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.CRIMSON_BLOOM_FIELD) {
            EFFECTS.removeIf(active -> active.effect().effect() == visual.effect()
                    && active.effect().source() == visual.source()
                    && active.effect().scale() > 0 && active.effect().start().distanceToSqr(visual.start()) < .01);
            if (visual.scale() == 0) return;
        }
        if (visual.effect() == MagicNetwork.Effect.CENTIPEDE_NEST_RIBS) {
            for (int i = 0; i < EFFECTS.size(); i++) {
                Active prior = EFFECTS.get(i);
                if (prior.effect().effect() == visual.effect() && prior.effect().start().equals(visual.start())) {
                    EFFECTS.set(i, new Active(visual, prior.startedAt(), now, 28));
                    return;
                }
            }
        }
        if (visual.effect() == MagicNetwork.Effect.LIGHTNING_CLOAK_TRAIL)
            DivergentFistLayer.cloak(visual.source(), now, visual.scale());
        if (visual.effect() == MagicNetwork.Effect.LIGHTNING_HANDS) {
            DivergentFistLayer.lightningHands(visual.source(), now, visual.scale());
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.THUNDER_BODY) {
            DivergentFistLayer.thunder(visual.source(), now, visual.scale());
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.TIDE_BODY && visual.scale() == 0) {
            EFFECTS.removeIf(active -> active.effect().effect() == MagicNetwork.Effect.TIDE_BODY
                    && active.effect().source() == visual.source());
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.JET_STREAM_END) {
            DivergentFistLayer.jet(visual.source(), 0, false);
            EFFECTS.removeIf(active -> active.effect().source() == visual.source()
                    && active.effect().effect() == MagicNetwork.Effect.JET_STREAM_CURRENT);
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.JET_STREAM_CURRENT)
            DivergentFistLayer.jet(visual.source(), now + 18, visual.scale() < 0);
        if (visual.effect() == MagicNetwork.Effect.WIND_FISTS || visual.effect() == MagicNetwork.Effect.WIND_FISTS_END) {
            DivergentFistLayer.wind(visual.source(), visual.effect() == MagicNetwork.Effect.WIND_FISTS ? now + 24 : 0);
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.SUSANOO) {
            if (visual.scale() < 0) {
                for(int i=EFFECTS.size()-1;i>=0;i--){
                    Active old=EFFECTS.get(i);
                    if(old.effect().effect()!=MagicNetwork.Effect.SUSANOO||old.effect().source()!=visual.source())continue;
                    if(old.effect().scale()>=10&&old.lifetime()>14)
                        EFFECTS.set(i,new Active(old.effect(),old.startedAt(),now,12));
                    else if(old.effect().scale()<10)EFFECTS.remove(i);
                }
                return;
            }
            if(visual.scale()>=10)for(int i=0;i<EFFECTS.size();i++){
                Active previous=EFFECTS.get(i);
                if(previous.effect().effect()==visual.effect()&&previous.effect().source()==visual.source()&&previous.effect().scale()==visual.scale()){
                    EFFECTS.set(i,new Active(visual,previous.startedAt(),now,2400));return;
                }
            }
            EFFECTS.removeIf(active -> active.effect().effect() == MagicNetwork.Effect.SUSANOO
                    && active.effect().source() == visual.source() && (visual.scale() < 10) == (active.effect().scale() < 10));
        }
        if (visual.effect() == MagicNetwork.Effect.GUIDING_ORB_END) {
            EFFECTS.removeIf(active -> active.effect().effect() == MagicNetwork.Effect.GUIDING_ORB
                    && active.effect().source() == visual.source());
            return;
        }
        if ((visual.effect() == MagicNetwork.Effect.INSTINCT_AURA || visual.effect() == MagicNetwork.Effect.GRAVITY_SOVEREIGN_FIELD) && visual.scale() <= 0) {
            EFFECTS.removeIf(active -> active.effect().source()==visual.source() && active.effect().effect()==visual.effect());
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.HOLLOW_AURA) return;
        if (visual.effect() == MagicNetwork.Effect.AFTERSTEP_END) {
            EFFECTS.removeIf(active -> active.effect().effect() == MagicNetwork.Effect.AFTERSTEP_MARK
                    && active.effect().source() == visual.source());
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.BLUE_END) {
            EFFECTS.removeIf(active -> active.effect().effect() == MagicNetwork.Effect.BLUE_ORB
                    && active.effect().source() == visual.source()
                    && (visual.scale()<0?active.effect().scale()==-.65f:active.effect().scale()!=-.65f));
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.VAMPIRE_BAT_END) {
            EFFECTS.removeIf(effect -> effect.effect().source() == visual.source() && effect.effect().effect() == MagicNetwork.Effect.VAMPIRE_BAT);
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.HOLLOW_WARD && visual.scale() != 0)
            EFFECTS.removeIf(active -> active.effect().effect() == MagicNetwork.Effect.HOLLOW_WARD
                    && active.effect().source() == visual.source() && active.effect().scale() > 0);
        if(visual.effect()==MagicNetwork.Effect.ROSE_AURA && visual.scale()==0){EFFECTS.removeIf(a->a.effect().effect()==MagicNetwork.Effect.ROSE_AURA&&a.effect().source()==visual.source());return;}
        if(visual.effect()==MagicNetwork.Effect.SUPER_PLANET && visual.scale()==0){EFFECTS.removeIf(a->a.effect().effect()==MagicNetwork.Effect.SUPER_PLANET&&a.effect().source()==visual.source());return;}
        if(visual.effect()==MagicNetwork.Effect.DRAGON_WISH && visual.scale()==0){
            EFFECTS.removeIf(active->active.effect().effect()==MagicNetwork.Effect.DRAGON_WISH&&active.effect().source()==visual.source());return;
        }
        if(visual.effect()==MagicNetwork.Effect.SPATIAL_GATE){
            EFFECTS.removeIf(active->active.effect().effect()==MagicNetwork.Effect.SPATIAL_GATE&&active.effect().source()==visual.source());
            if(visual.scale()<=0)return;
        }
        int duration = switch (visual.effect()) {
            case DRAGON_WISH -> 34;
            case DRAGON_SUMMON -> 10;
            case SUPER_PLANET -> 42;
            case LEGACY_REMOVED_VISUAL, THUNDER_BODY, LIGHTNING_HANDS -> 0;
            case THUNDER_RISE -> 28;
            case LIGHTNING_CLOAK_TRAIL -> 22;
            case FLASH, SONIDO, BRINGER_LIGHT -> 11;
            case BALA, KI_BLAST -> 8;
            case CERO -> visual.scale()==-6?14:21;
            case KI_BEAM -> 21;
            case CERO_DOBLE -> visual.scale() == 0 ? 21 : 4;
            case GRAN_CERO -> 34;
            case CERO_CHARGE, GRAN_CHARGE, KI_CHARGE, DISK_CHARGE -> 7;
            case KI_DISK -> 7;
            case CENTIPEDE_ENTRY -> 43;
            case HOLLOW_ENTRY, KI_AURA, BLOOD_ENTRY, SPIRIT_IMPACT -> 34;
            case ZANPAKUTO_AWAKENING -> 28;
            case ZANPAKUTO_MEDITATION -> 25;
            case GETSUGA_ARC -> 18;
            case GETSUGA_WAVE -> visual.scale() >= 1000 ? 34 : 23;
            case PROJECTILE_CONTACT -> 18;
            case CLASH_LINK, CLASH_CORE -> 6;
            case GATE_PORTAL -> 16;
            case DIVINE_CHARGE, DIVINE_SCYTHE -> 8;
            case ROSE_AURA -> 12;
            case HAKAI_IMPACT -> 28;
            case GOD_SPLIT -> 14;
            case BLACK_KI_BEAM -> 24;
            case DIVINE_RIFT_FIELD -> 240;
            case GRAVITY_SOVEREIGN_FIELD -> 15;
            case BANKAI_RELEASE -> 32;
            case BANKAI_GOLD_SHOT, BANKAI_DRAGON -> 3;
            case BANKAI_GOLD_IMPACT -> 46;
            case BANKAI_ICE_FIELD -> 55;
            case BANKAI_CRIMSON_BEAM -> 24;
            case KI_FLARE, CAJA_BIND, DECAY_GRIP -> 18;
            case HOLLOW_WARD -> visual.scale() > 0 ? Math.round(visual.scale()) : 18;
            case BLOOD_BEAM -> 6;
            case STEAM -> 5; case STEAM_CLOUD, STEAM_PRESSURE -> 8; case OCEANIC_PATH -> Math.max(1, (int)(visual.end().y - visual.start().y)); case TIDE_TRANSITION -> 12; case TIDE_BODY -> 14; case METAL_SWORD -> 3; case OCEAN_COLLAPSE_WATER, OCEAN_COLLAPSE_VAPOR -> 7;
            case LASH -> visual.scale()<0?12:7;
            case MUGETSU -> 80;
            case CENTIPEDE_SLAM -> 22;
            case SAIYAN_AURA -> 13;
            case SPIRIT_ORB -> 5;
            case MUGETSU_CHARGE -> 7;
            case HOLLOW_SLASH, HOLLOW_SLASH_LEFT -> 9;
            case HOLLOW_AURA -> 12;
            case BLACK_WHIP -> 7;
            case BLUE_ORB, DANKU_WALL, DRAGON_CHARGE, WATER_CAGE, SWAP_DECOY -> 9;
            case DRAGON_STRIKE -> 24;
            case FIST_PULSE -> 10;
            case STYLE_CURSED_CONTACT -> visual.scale()>=5?12:7;
            case STYLE_GHOUL_CONTACT -> visual.scale()>=4?11:8;
            case STYLE_UNARMED_CONTACT -> visual.scale()>=3?7:5;
            case STYLE_SWORD_CONTACT -> 9;
            case COMBAT_LAUNCH, COMBAT_SLAM -> 10;
            case COMBAT_PURSUIT -> 7;
            case DODGE_KAGUNE -> 10;
            case GUM_LIMB -> RubberLimbVisuals.lifetime(Math.round(visual.scale())/100);
            case DODGE_CURSED_AURA -> Math.abs(visual.scale())<.75f?8:18;
            case BLUE_END -> 0;
            case SAIYAN_CHARGE -> 7;
            case DIVERGENT_HIT -> visual.scale() >= 10 ? Math.max(1, Math.round(visual.scale() - 10)) : visual.scale() < 0 ? 16 : visual.scale() < 1 ? 5 : 15;
            case ZOLTRAAK_BOLT -> visual.scale()<0?13:5;
            case SPATIAL_FOLD -> 18;
            case SPATIAL_ANCHOR -> 32;
            case SPATIAL_SHEAR -> 20;
            case SPATIAL_GATE -> 15;
            case HR_PRESSURE,HR_STEP,HR_BRACE -> 14;
            case HR_RISING,HR_COUNTER -> 16;
            case HR_CANNON -> 22;
            case HR_FLASH,HR_WALL,HR_METEOR_DIVE -> 14;
            case HR_METEOR_IMPACT,HR_RUPTURE -> 26;
            case HR_LIMIT -> 20;
            case HR_ABSOLUTE_RISE -> 36;
            case HR_ABSOLUTE_STEP -> 12;
            case SPEEDSTER_ARC -> 7;
            case HR_SHOCKWAVE -> 26;
            case FROST_NOVA -> 22;
            case FROST_WARD -> 12;
            case GLACIAL_SURGE -> 28;
            case WHITEOUT -> 40;
            case ICE_LANCE -> 4;
            case ICE_PIN, HAINAWA_ROPE -> 24;
            case HAMON_SPARK, SPECIAL_CHARGE, PETAL_CHARGE -> 8;
            case REVERSAL_WAVE -> visual.scale()==-5?3:21;
            case BLACK_FLASH_BURST -> 21;
            case HAMON_PUNCH -> 6;
            case SPECIAL_BEAM -> 26;
            case PETAL_WARNING -> Math.clamp(Math.round(visual.scale()), 15, 31);
            case PETAL_SWEEP -> 21;
            case HOLLOW_PURPLE_CHARGE -> visual.scale() == Spell.DIRECT_PURPLE_RADIUS ? Spell.DIRECT_PURPLE_WINDUP
                    : visual.scale() > Spell.HOLLOW_PURPLE_RADIUS ? Spell.HOLLOW_NUKE_WINDUP : Spell.HOLLOW_PURPLE_WINDUP;
            case HOLLOW_PURPLE_IMPACT -> visual.scale()<0?28:77;
            case PURPLE_FLIGHT -> 5;
            case BADGE_PARRY -> 14;
            case CRESCENT_FANG -> 15;
            case CROSS_CHARGE -> 8;
            case CROSS_FANG -> 28;
            case FULLBRING_ARMOR -> 0;
            case FULLBRING_BLADE_PROJECTILE, FULLBRING_GUARD, FULLBRING_GOLD, FULLBRING_CROSS_FLIGHT -> 3;
            case FULLBRING_CROSS_CHARGE, FULLBRING_GOLD_CHARGE -> 5;
            case FULLBRING_IMPACT -> visual.scale() == 8 ? 16 : 12;
            case FULLBRING_MANIFEST -> 0;
            case FULLBRING_KICK, FULLBRING_BLADE_EDGE -> 13;
            case FULLBRING_STEP -> 14;
            case FULLBRING_SUMMON -> Spell.FULLBRING_SUMMON_TICKS;
            case BLACK_HORIZON -> 48;
            case VASTO_SHOCK, HOLLOW_PRESSURE -> 22;
            case HOLLOW_MELEE -> 16;
            case HOLLOW_PRIMAL_AIM -> 0;
            case VASTO_CERO -> visual.scale() < 0 ? 20 : 33;
            case VASTO_CERO_CHARGE -> 6;
            case KAGUNE_MANIFEST -> visual.scale() == 3 ? KaguneVisuals.BURROW_TICKS - KaguneVisuals.BURROW_EXIT : KaguneVisuals.BURROW_TICKS;
            case KAGUNE_GROUND -> {
                var variant=dev.maxmod.KaguneTechnique.visual(visual.scale());
                yield variant!=null?variant.duration():visual.scale()<=-6f&&visual.scale()>=-9f?dev.maxmod.KaguneMastery.SEED_TRACK_INTERVAL:visual.scale()>0?KaguneVisuals.PILLAR_TICKS:visual.scale()<-.6f?KaguneVisuals.TUNNEL_TICKS:16;
            }
            case BOSS_WARNING -> 6;
            case BOSS_NOVA -> 25;
            case CELESTIAL_FORGE_RING, CELESTIAL_GLACIER_CORRIDOR, CELESTIAL_ROOT_BLOOM, CELESTIAL_RELAY_CROSS, CELESTIAL_ASTRAL_SPOKE -> 24;
            case SWEEP_BEAM -> 4;
            case AFTERSTEP_MARK -> 40;
            case TRANSMISSION_ECHO -> 17;
            case FIREBALL_SHELL -> 2;
            case FIRE_CRESCENT -> 2;
            case FIRE_BODY, INFERNAL_BODY, BLACK_BURN -> 14;
            case AFTERSTEP_END -> 0;
            case BORROWED_SECONDS -> 60;
            case WORLD_STOP -> 28;
            case WORLD_RESUME -> 16;
            case REBIRTH_RITUAL -> visual.scale() < 0 ? Spell.SUDO_VASTO_WINDUP : dev.maxmod.HollowRebirth.ENTRY_TICKS;
            case REBIRTH_RISE -> visual.scale() < 0 ? MagicClient.SUDO_REVEAL_TICKS : VastoAwakeningVisual.RISE_TICKS;
            case REBIRTH_AURA -> 15;
            case FINAL_EXPLOSION_CHARGE -> 8;
            case FINAL_EXPLOSION_WAVE -> Spell.FINAL_EXPLOSION_RADIUS * Spell.FINAL_EXPLOSION_RING_TICKS + 30;
            case QUINCY_BOW, VOLLSTANDIG_WINGS, CHIDORI_CHARGE, RAIGO_ORB -> 8;
            case QUINCY_ARROW, REISHI_STEP, CHIDORI_THRUST -> 15;
            case LIGHTNING_FLIGHT -> 2;
            case QUINCY_RAIN -> 52;
            case QUINCY_BLUT, QUINCY_MARK -> 15;
            case STORM_TARGET -> Math.round(Math.abs(visual.scale()));
            case KIRIN_DESCENT -> 31;
            case RAIGO_FALL -> 15;
            case RAIGO_WAVE -> 93;
            case RITUAL_FLASH -> 27;
            case TRANSMUTATION_CIRCLE -> visual.scale() >= 25 ? 46 : 24;
            case GUIDING_ORB -> 12;
            case GUIDING_ORB_END -> 0;
            case QUINCY_ASCENSION -> Spell.VOLLSTANDIG_ENTRY;
            case QUINCY_RISE -> 32;
            case BLUT_VEINS, RANSOTENGAI_THREADS -> 11;
            case CURSED_SLASH -> visual.scale()>10?24:12;
            case HEIAN_STATE -> 0;
            case HEIAN_RISE -> 160;
            case HEIAN_AURA -> 18;
            case HEIAN_SLASH -> 34;
            case HEIAN_CLEAVE -> 24;
            case HEIAN_FURNACE_CHARGE -> 10;
            case HEIAN_FURNACE_SHOT -> 5;
            case HEIAN_FURNACE_IMPACT -> 80;
            case INFINITY_INTERCEPT -> 17;
            case CURSED_SWAP -> 9;
            case DOMAIN_GATHER -> (int) Math.ceil(visual.end().y - visual.start().y);
            case REVERSE_HEAL -> visual.scale() > 1 ? 14 : 7;
            case CLEAVE_CONTACT, DISMANTLE_IMPACT -> 8;
            case CURSE_TAKEOVER -> 48;
            case CURSE_WARNING -> 38;
            case LEGENDARY_RISE -> 75;
            case INSTINCT_RISE -> 46;
            case LEGENDARY_AURA, INSTINCT_AURA, VAMPIRE_BAT -> 12;
            case VAMPIRE_BAT_END, SHADOW_HIDE, SHADOW_SHOW -> 0;
            case VAMPIRE_AWAKEN, ASCENDED_BREAK, TOUCH_BLAST -> 32;
            case VAMPIRE_DRAIN -> 10;
            case VAMPIRE_ICE -> 60;
            case INSTINCT_DODGE, INSTINCT_STEP -> 13;
            case REPLAY_SHOT -> 5;
            case REPLAY_PULSE -> 18;
            case FLAME_SLASH, FLAME_CONE, FLAME_TRAIL -> 14;
            case ELEMENTAL_ORB, ELEMENTAL_AURA, INFERNAL_SHIELD, DIVERGENT_HANDS -> 9;
            case ELEMENTAL_BURST, EARTH_BURST -> 36;
            case GRAVITY_HALO, GRAVITY_TETHER -> 11;
            case SUSANOO -> visual.scale() >= 10 ? 2400 : 14;
            case TIDAL_WALL -> 6;
            case WIND_GUST -> 13;
            case WIND_FUNNEL, WIND_BARRIER, WIND_HEAD, MEGA_WIND_CHARGE -> 7;
            case CRIMSON_RESTRAINT -> visual.scale() < 0 ? Math.round(-visual.scale()) : 11;
            case CRIMSON_ORB -> 3;
            case BLOOD_RESONANCE -> visual.scale()<0?12:9;
            case CRIMSON_BLOOM_FIELD -> visual.scale() < 0 ? 48 : (int) Math.round(visual.start().distanceTo(visual.end()));
            case CENTIPEDE_NEST_RIBS -> 28;
            case CLOSED_DOMAIN -> {
                int stage = (int) Math.round(visual.end().y - visual.start().y);
                yield stage < 0 ? Math.max(1, -stage) : stage > 2 ? stage : 17;
            }
            case WIND_STEP -> 13; case WIND_UPDRAFT, WATER_DRAW -> 18; case WIND_PRESSURE_SPHERE, JET_STREAM_CURRENT -> 8;
            case WIND_FISTS, WIND_FISTS_END, JET_STREAM_END -> 0;
            case PHASE_SWIRL -> 24;
            case RIFT_SPIKE, SHADOW_SINK -> 14;
            case PETAL_CYCLONE -> 44;
            case FUGA_CHARGE -> 10;
            case FUGA_ARROW -> 3;
            case FUGA_IMPACT -> 58;
            case NOVA_RING -> 40;
            case FIRE_AVATAR_RISE -> 42;
            case BLACK_FLAME_FIELD -> Math.clamp(Math.round(visual.scale()), 1, 120);
            case FIRE_PALM_RING -> 16;
            case SUSANOO_SLAM -> 22;
            case CAST_INLAY -> 9;
            case GRAVITY_DEBRIS -> 21;
            case TIME_FIELD -> 13;
            case BLOOD_ARC -> visual.scale() == 5 ? 28 : visual.scale() == 4 ? 8 : 13;
        };
        if (visual.effect()==MagicNetwork.Effect.HOLLOW_PURPLE_IMPACT)EFFECTS.removeIf(a->a.effect().effect()==MagicNetwork.Effect.PURPLE_FLIGHT&&a.effect().source()==visual.source());
        if (visual.start().distanceToSqr(visual.end()) < 0.001 && !KaguneVisuals.supports(visual.effect())) return;
        if(visual.effect()==MagicNetwork.Effect.GATE_PORTAL){
            for(int i=0;i<EFFECTS.size();i++){Active prior=EFFECTS.get(i);if(prior.effect().effect()==visual.effect()&&prior.effect().start().distanceToSqr(visual.start())<.01){EFFECTS.set(i,new Active(visual,prior.startedAt(),now,duration,visual.start()));return;}}
        }
        if(visual.effect()==MagicNetwork.Effect.KAGUNE_GROUND&&visual.scale()==-5f){
            for(int i=0;i<EFFECTS.size();i++){Active prior=EFFECTS.get(i);
                if(prior.effect().effect()==visual.effect()&&prior.effect().source()==visual.source()&&prior.effect().scale()==-5f&&prior.effect().start().distanceToSqr(visual.start())<.01){
                    EFFECTS.set(i,new Active(visual,prior.startedAt(),now,14,visual.start()));return;
                }
            }
            duration=14;
        }
        // Charge and flight previously shared the same live elemental-orb slot. Preserve replacement on release.
        if(visual.origin()==MagicNetwork.VisualOrigin.NOVA_FLIGHT)EFFECTS.removeIf(a->a.effect().source()==visual.source()&&a.effect().origin()==MagicNetwork.VisualOrigin.NOVA_CHARGE);
        if (visual.source() != -1 && switch (visual.effect()) {
            case HEIAN_AURA, HEIAN_FURNACE_CHARGE, HEIAN_FURNACE_SHOT, DIVINE_CHARGE, ROSE_AURA, DIVINE_SCYTHE, SUPER_PLANET, DRAGON_SUMMON, DRAGON_WISH, BLOOD_BEAM, HOLLOW_AURA, MUGETSU_CHARGE, BLACK_WHIP, CERO_CHARGE, GRAN_CHARGE,
                    KI_CHARGE, SPIRIT_ORB, DISK_CHARGE, KI_DISK, BALA, SAIYAN_AURA,
                    BLUE_ORB, DANKU_WALL, DRAGON_CHARGE, WATER_CAGE, SWAP_DECOY, SAIYAN_CHARGE,
                    SPECIAL_CHARGE, PETAL_CHARGE, CROSS_CHARGE, FINAL_EXPLOSION_CHARGE, REBIRTH_AURA, SWEEP_BEAM, VASTO_CERO_CHARGE,
                    QUINCY_BOW, VOLLSTANDIG_WINGS, CHIDORI_CHARGE, RAIGO_ORB, QUINCY_MARK, GUIDING_ORB, BLUT_VEINS,
                    LEGENDARY_AURA, INSTINCT_AURA, VAMPIRE_BAT, VAMPIRE_DRAIN, ELEMENTAL_ORB, ELEMENTAL_AURA,
                    GRAVITY_HALO, GRAVITY_SOVEREIGN_FIELD, DIVERGENT_HANDS, FUGA_CHARGE, FUGA_ARROW, FIRE_BODY, INFERNAL_BODY, BLACK_BURN, INFERNAL_SHIELD -> true;
            case SUSANOO -> false;
            case FROST_WARD, TIDAL_WALL, TIDE_BODY, TIME_FIELD, WIND_BARRIER, WIND_HEAD, MEGA_WIND_CHARGE, JET_STREAM_CURRENT,
                    CRIMSON_ORB, CRIMSON_RESTRAINT, LIGHTNING_CLOAK_TRAIL, CLOSED_DOMAIN -> true;
            case BLOOD_RESONANCE -> visual.scale()>=0;
            case CERO_DOBLE -> visual.scale() != 0;
            case PURPLE_FLIGHT, FULLBRING_BLADE_PROJECTILE, FULLBRING_GUARD, FULLBRING_GOLD, FULLBRING_CROSS_FLIGHT,
                    FULLBRING_CROSS_CHARGE, FULLBRING_GOLD_CHARGE -> true;
            case ZOLTRAAK_BOLT -> visual.scale()>=0;
            case BLOOD_ARC -> visual.scale() == 4 || visual.scale() == 3;
            default -> false;
        }) {
            for (int i = 0; i < EFFECTS.size(); i++) {
                Active prior = EFFECTS.get(i);
                if (prior.effect().source() == visual.source() && prior.effect().effect() == visual.effect()
                        && now - prior.updatedAt() < prior.lifetime()
                        && prior.effect().origin()==visual.origin()
                        && (visual.effect()!=MagicNetwork.Effect.ZOLTRAAK_BOLT || prior.effect().scale()>=0)
                        && (visual.effect()!=MagicNetwork.Effect.BLOOD_RESONANCE || prior.effect().scale()>0)
                        && (visual.effect()!=MagicNetwork.Effect.BLUE_ORB || (visual.scale()==-.65f)==(prior.effect().scale()==-.65f))
                        && (visual.effect() != MagicNetwork.Effect.CERO_DOBLE && visual.effect() != MagicNetwork.Effect.CERO_CHARGE
                        || Math.signum(prior.effect().scale()) == Math.signum(visual.scale()))) {
                    Vec3 previous = visual.effect() == MagicNetwork.Effect.BLUE_ORB && visual.scale() < 0
                            ? prior.previous().lerp(prior.effect().start(), Mth.clamp((now - prior.updatedAt()) / 2.0, 0, 1))
                            : visual.start();
                    EFFECTS.set(i, new Active(visual, age < 0 ? prior.startedAt() : now - age, now, duration, previous));
                    return;
                }
            }
        }
        if (EFFECTS.size() >= 192) {
            for (int oldest = 0; oldest < EFFECTS.size(); oldest++) {
                var existing = EFFECTS.get(oldest).effect();
                if (existing.effect() == MagicNetwork.Effect.SUSANOO && existing.scale() >= 10) continue;
                EFFECTS.remove(oldest);
                break;
            }
        }
        EFFECTS.add(new Active(visual, now - Math.max(0, age), now, duration));
    }

    static boolean borrowed(net.minecraft.world.entity.Entity entity, long now) {
        var owner = entity instanceof net.minecraft.world.entity.projectile.Projectile shot ? shot.getOwner() : entity;
        if (!(owner instanceof net.minecraft.world.entity.monster.Enemy)) return false;
        return EFFECTS.stream().anyMatch(active -> active.effect().effect() == MagicNetwork.Effect.BORROWED_SECONDS
                && now - active.startedAt() < 60 && entity.distanceToSqr(active.effect().start()) <= 64);
    }

    static void endHeian(int entity){EFFECTS.removeIf(a->a.effect().source()==entity&&(a.effect().effect()==MagicNetwork.Effect.HEIAN_RISE||a.effect().effect()==MagicNetwork.Effect.HEIAN_AURA));}
    static void stopBeam(int entity) {
        EFFECTS.removeIf(effect -> effect.effect().source() == entity
                && (effect.effect().effect() == MagicNetwork.Effect.BLOOD_BEAM
                    || effect.effect().effect() == MagicNetwork.Effect.BLOOD_ARC && effect.effect().scale() == 3));
    }

    static void stopSaiyanCharge(int entity) {
        EFFECTS.removeIf(active -> active.effect().source() == entity
                && active.effect().effect() == MagicNetwork.Effect.SAIYAN_CHARGE);
    }

    static void stopSaiyan(int entity) {
        stopSaiyanCharge(entity);
        EFFECTS.removeIf(active -> active.effect().source() == entity
                && active.effect().effect() == MagicNetwork.Effect.SAIYAN_AURA);
    }

    static void stopCharge(int entity, dev.maxmod.Spell spell) {
        MagicNetwork.Effect type = switch (spell) {
            case KAMEHAMEHA, KAMEHAMEHA_QUICK -> MagicNetwork.Effect.KI_CHARGE;
            case HAKAI, GOD_SPLIT_CUT, BLACK_KAMEHAMEHA, DIVINE_RIFT -> MagicNetwork.Effect.DIVINE_CHARGE;
            case DESTRUCTO_DISC, DESTRUCTO_DISC_QUICK -> MagicNetwork.Effect.DISK_CHARGE;
            case GRAN_REY_CERO -> MagicNetwork.Effect.GRAN_CHARGE;
            case SPECIAL_BEAM_CANNON -> MagicNetwork.Effect.SPECIAL_CHARGE;
            case SENBONZAKURA_KAGEYOSHI -> MagicNetwork.Effect.PETAL_CHARGE;
            case CROSS_FANG, ENERGY_BARRAGE -> MagicNetwork.Effect.FULLBRING_CROSS_CHARGE;
            case FULLBRING_GETSUGA -> MagicNetwork.Effect.FULLBRING_GOLD_CHARGE;
            case FINAL_EXPLOSION -> MagicNetwork.Effect.FINAL_EXPLOSION_CHARGE;
            default -> MagicNetwork.Effect.SPIRIT_ORB;
        };
        EFFECTS.removeIf(effect -> effect.effect().source() == entity && effect.effect().effect() == type);
    }

    // The same render-only foot-plane calculation serves the mesh, rider
    // projection and camera. Never mutate position or movement here.
    private static double susanooFootLift(net.minecraft.client.multiplayer.ClientLevel level,
            net.minecraft.world.entity.Entity owner,Vec3 at,Vec3 look){
        Vec3 lateral=Y.cross(look).normalize();
        double lift=0;
        for(double x:new double[]{-1.65,0,1.65})for(double z:new double[]{-.9,0,.9}){
            Vec3 sample=at.add(lateral.scale(x)).add(look.scale(z));
            var hit=level.clip(new net.minecraft.world.level.ClipContext(sample.add(0,2,0),sample.add(0,-.7,0),
                    net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,owner));
            if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.MISS)
                lift=Math.max(lift,Math.clamp(hit.getLocation().y-at.y,0,2));
        }
        return lift+.08;
    }
    /** Render projection only. The server hitbox and actual casting origin remain at the feet. */
    public static double susanooCoreOffset(int entityId,float partial){
        var level=Minecraft.getInstance().level;
        if(level==null||!(level.getEntity(entityId) instanceof net.minecraft.world.entity.player.Player owner)||!owner.isAlive())return 0;
        long now=level.getGameTime();
        for(Active active:EFFECTS){
            var v=active.effect();
            if(v.effect()!=MagicNetwork.Effect.SUSANOO||v.source()!=entityId||v.scale()<90
                    ||now-active.updatedAt()>=active.lifetime())continue;
            float age=now-active.startedAt()+partial;
            float opacity=opacity(active,now-active.updatedAt()+partial);
            Vec3 at=owner.getPosition(partial);
            Vec3 look=Vec3.directionFromRotation(0,Mth.rotLerp(partial,owner.yBodyRotO,owner.yBodyRot));
            double lift=susanooFootLift(level,owner,at,look);
            double offset=lift+SusanooVisuals.coreOffset(age,opacity,owner.getBbHeight());
            // Fade back to the real body position when the form disperses.
            return Math.max(0,offset)*Math.clamp(opacity,0,1);
        }
        return 0;
    }
    static boolean guardianMeleeActive(int entityId,long tick){
        return EFFECTS.stream().anyMatch(a->a.effect().source()==entityId&&a.effect().effect()==MagicNetwork.Effect.SUSANOO&&a.effect().scale()>=30&&a.lifetime()>14&&tick-a.updatedAt()<a.lifetime());
    }
    static float divineVisualStrength(int entityId,long tick,MagicNetwork.Effect type){
        for(var active:EFFECTS)if(active.effect().source()==entityId&&active.effect().effect()==type
                &&tick-active.updatedAt()<active.lifetime())return active.effect().scale();
        return 0;
    }

    public static MagicNetwork.Visual chidoriVisual(int entityId,long tick){
        for(var active:EFFECTS)if(active.effect().effect()==MagicNetwork.Effect.CHIDORI_CHARGE&&active.effect().source()==entityId&&tick-active.updatedAt()<active.lifetime())return active.effect();
        return null;
    }
    static float chidoriCharge(int entityId, long tick) {
        var visual=dev.maxmod.client.veilfx.VeilFxPhaseProjects.heldVisual(entityId,MagicNetwork.Effect.CHIDORI_CHARGE,chidoriVisual(entityId,tick));
        return visual==null?0:visual.scale();
    }

    static void chidoriHand(PoseStack.Pose pose,SpellSurfaces.Writer out,float radius,float time){chidoriHand(pose,out,radius,time,7);}
    static void chidoriHand(PoseStack.Pose pose, SpellSurfaces.Writer out, float radius, float time,int mask) {
        boolean awakened = radius < 0;
        radius = Math.abs(radius);
        if((mask&1)!=0)solidOrb(pose,out,Vec3.ZERO,radius*.72,false,0xffe9fcff);
        for (int i = 0; (mask&2)!=0&&i < 6; i++) {
            double angle = i * 2.4 + time * .31;
            Vec3 direction = new Vec3(Math.cos(angle), Math.sin(angle * 1.7) * .70, Math.sin(angle)).normalize();
            Vec3 branch = direction.scale(radius * (1.4 + i % 3 * .33));
            arcBolt(pose, out, direction.scale(radius * .52), branch, time * 1.7f + i * 9,
                    radius * .41, radius * .12, 0x3795ff, .98f);
            arcBolt(pose, out, branch.scale(.77), branch.add(perpendicular(direction).scale(radius * .51)),
                    time + i, radius * .17, radius * .075, 0x83d1ff, .86f);
        }
        if (awakened&&(mask&4)!=0) {
            for (int i = 0; i < 4; i++) {
                Vec3 previous = Vec3.ZERO;
                for (int segment = 1; segment <= 6; segment++) {
                    double angle = i * Math.TAU / 4 + segment * .9 + time * .29;
                    double reach = radius * (.78 - segment * .07);
                    Vec3 next = new Vec3(Math.cos(angle) * reach, -segment * .09, Math.sin(angle) * reach);
                    arcBolt(pose, out, previous, next, time + i * 5, .035, radius * .095, 0x56afff, .9f);
                    previous = next;
                }
            }
        }
    }

    static void thunderCurrents(PoseStack.Pose pose, SpellSurfaces.Writer out, float time, float intensity,
                               double halfWidth, double depth, double length, boolean wrist) {
        int branches = dev.maxmod.LightningBalance.branches(wrist ? 3 : 4);
        int segments = dev.maxmod.LightningBalance.arcSteps();
        time *= dev.maxmod.LightningBalance.animationIntensity();
        for (int branch = 0; branch < branches; branch++) {
            double spin = time * .13 + branch * Math.TAU / branches;
            Vec3 previous = null;
            for (int i = 0; i <= segments; i++) {
                double step = i / (double) segments;
                double angle = spin + step * (2.1 + branch * .8) + Math.sin(time * .38 + i) * .18;
                Vec3 next = new Vec3(Math.cos(angle) * halfWidth, .05 + step * length, Math.sin(angle) * depth);
                if (previous != null) {
                    arcBolt(pose, out, previous, next, time + branch * 6, .03 * intensity,
                            .014 * intensity, branch % 2 == 0 ? 0x67afff : 0xc8f2ff, Math.min(1, intensity));
                }
                previous = next;
            }
        }
        if (wrist) {
            Vec3 center = new Vec3(0, length - .04, 0);
            int forks = dev.maxmod.LightningBalance.branches(5);
            for (int fork = 0; fork < forks; fork++) {
                double angle = fork * Math.TAU / forks + time * .29;
                Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 from = center.add(radial.scale(halfWidth * .8)).add(0, -.13, 0);
                Vec3 tip = center.add(radial.scale(halfWidth * (1.2 + .35 * Math.sin(time + fork))));
                arcBolt(pose, out, from, tip, time + fork * 3, .07, .022, 0x74bbff, Math.min(1, intensity));
                arcBolt(pose, out, from.lerp(tip, .55), tip.add(radial.scale(.08)).add(0, .08, 0),
                        time + fork, .045, .011, 0xcdedff, .85f);
            }
        }
    }

    private static boolean incompleteShrine(MagicNetwork.Visual visual){
        double x=visual.end().x-visual.start().x,z=visual.end().z-visual.start().z;
        return dev.maxmod.ShrineVisualStage.supremeOffset(x,z);
    }

    private static void nestRibs(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, float time, float fade) {
        for (int side : new int[]{-1, 1}) for (int rib = 0; rib < 4; rib++) {
            Vec3 root = center.add(side * 3.1, -.10, (rib - 1.5) * 1.43);
            Vec3 previous = root;
            for (int segment = 1; segment <= 12; segment++) {
                double t = segment / 12d;
                Vec3 point = root.add(-side * 1.35 * t * t, 2.65 * t, .29 * Math.sin(t * Math.PI));
                double thickness = (.21 - .17 * t) * (segment % 3 == 0 ? .75 : 1);
                tubeStroke(pose, out, previous, point, thickness, thickness * .91, shade(0x361320, fade));
                Vec3 seam = new Vec3(-side * thickness, .012, 0);
                float pulse = .45f + .42f * (float) Math.sin(time * .23 - segment * .68 + rib);
                tubeStroke(pose, out, previous.add(seam), point.add(seam), .023, .017, shade(0xff345b, fade * pulse));
                previous = point;
            }
        }
    }

    private static void crimsonBloom(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center,
                                     float time, float fade, float profile, double windup) {
        boolean release = profile < 0;
        double radius = Math.abs(profile);
        double progress = Math.clamp(time / Math.max(1,release ? 13 : windup),0,1);
        double growth = release ? (.26 + .74 * Math.sin(progress*Math.PI*.5))
                : .08 + .30 * progress * progress;
        double decay = release ? Math.clamp((48-time)/20d,0,1) : 1;
        double extent = radius * growth * (.78 + .22 * decay);
        float opacity = (float)decay;
        energyOrb(pose,out,center,.38+extent*.14,time,0x360c20,0xc43b61,opacity);
        solidOrb(pose,out,center,.18+extent*.055,true,shade(0xffb4c5,opacity));
        Vec3 x = new Vec3(1,0,0), z = new Vec3(0,0,1);
        // The telegraph always shows the final gameplay radius.
        ring(pose,out,center,x,z,Y,radius,shade(0xe63d62,release ? opacity*.5f : .75f));
        ring(pose,out,center,x,z,Y,radius*.95,shade(0x8d213c,opacity*.5f));
        for (int layer=0;layer<3;layer++) {
            int petals=layer==0?14:layer==1?10:7;
            double layerRadius=extent*(1-layer*.19);
            for(int k=0;k<petals;k++) {
                double a=k*Math.TAU/petals+layer*.22;
                Vec3 radial=new Vec3(Math.cos(a),0,Math.sin(a)), cross=radial.cross(Y);
                Vec3 previous=null, oldEdge=null, oldOther=null;
                for(int n=0;n<=14;n++) {
                    double t=n/14d;
                    double bend=Math.sin(t*Math.PI)*(.16+layer*.07);
                    Vec3 point=center.add(radial.scale(layerRadius*t)).add(cross.scale(layerRadius*bend))
                            .add(0,Math.sin(t*Math.PI*.94)*layerRadius*(.25+layer*.18)+layer*.10,0);
                    double width=Math.sin(Math.PI*t)*layerRadius*(.13-layer*.018);
                    Vec3 edge=point.add(cross.scale(width)).add(0,width*.16,0);
                    Vec3 other=point.subtract(cross.scale(width)).add(0,-width*.14,0);
                    if(previous!=null) {
                        int body=shade(layer==0?0x581026:0x91203e,opacity*.93f);
                        vertex(pose,out,oldEdge,body);vertex(pose,out,edge,body);
                        vertex(pose,out,other,body);vertex(pose,out,oldOther,body);
                        tubeStroke(pose,out,previous,point,Math.max(.025,width*.27),Math.max(.012,width*.19),shade(0xc83459,opacity));
                        tubeStroke(pose,out,oldEdge,edge,.045,.025,shade(0xff7c9a,opacity*.85f));
                        double pulse=.35+.65*Math.pow(Math.max(0,Math.sin(t*13-time*.35+k)),3);
                        tubeStroke(pose,out,previous.add(0,.035,0),point.add(0,.035,0),.035,.022,shade(0xffcad2,opacity*(float)pulse));
                    }
                    previous=point;oldEdge=edge;oldOther=other;
                }
            }
        }
        for(int i=0;i<18;i++) {
            double a=i*2.39996+time*.06;
            double t=(i*.173+time*.044)%1;
            double r=extent*(.3+.7*t);
            Vec3 mote=center.add(Math.cos(a)*r,.12+Math.sin(Math.PI*t)*extent*.38,Math.sin(a)*r);
            tubeStroke(pose,out,mote,mote.add(0,.12+extent*.025,0),.045,.008,shade(0xff7794,opacity*.75f));
        }
        if(release && time<24) {
            double wave=radius*Math.min(1,time/14d);
            ring(pose,out,center.add(0,.12,0),x,z,Y,wave,shade(0xff809e,opacity*(1-time/24f)));
            ring(pose,out,center.add(0,.42,0),x,z,Y,wave*.87,shade(0xb33857,opacity*(1-time/24f)));
        }
    }

    static void thunderSparks(PoseStack.Pose pose, SpellSurfaces.Writer out, float time,
                              float strength, double width, double height) {
        float age = time % 17;
        double phase = Math.floor(time / 17) * 2.39996;
        float fade = Math.min(1, (5 - age) * .33f);
        for (int fork = 0; fork < (strength > 1.5 ? 3 : 2); fork++) {
            double angle = phase + fork * 1.9;
            Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 origin = radial.scale(width).add(0, height + .08 * Math.sin(angle), 0);
            Vec3 tip = origin.add(radial.scale((.37 + age * .12) * strength))
                    .add(0, (.11 + fork * .12) * Math.cos(angle), 0);
            arcBolt(pose, out, origin, tip, time + fork * 9, .09, .047, 0x569dff, fade);
            arcBolt(pose, out, origin, tip, time + fork * 9, .09, .018, 0xeaf9ff, fade);
            arcBolt(pose, out, origin.lerp(tip, .54), tip.add(radial.cross(Y).scale(.22)).add(0, -.14, 0),
                    time + fork * 4, .05, .015, 0xaccfff, fade * .85f);
        }
    }

    static void lightningFist(PoseStack.Pose pose, SpellSurfaces.Writer out, float time, float power) {
        int arcs = dev.maxmod.LightningBalance.branches(7);
        time *= dev.maxmod.LightningBalance.animationIntensity();
        for (int arc = 0; arc < arcs; arc++) {
            double angle = arc * Math.TAU / arcs + time * .21;
            Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 from = radial.scale(.13).add(0, -.22, 0);
            Vec3 knuckle = radial.scale(.157 * power).add(0, .02, 0);
            Vec3 tip = radial.scale(.07).add(0, .12 + .07 * Math.sin(time * .8 + arc), 0);
            arcBolt(pose, out, from, knuckle, time + arc * 8, .064, .051, 0x12448c, .84f);
            arcBolt(pose, out, from, knuckle, time + arc * 8, .064, .022, 0x77cfff, .99f);
            arcBolt(pose, out, knuckle, tip, time * 1.4f + arc, .038, .018, 0xeafaff, .97f);
        }
    }

    private static net.minecraft.client.multiplayer.ClientLevel summonWeatherLevel;
    private static float priorRain,priorThunder;
    static void summonWeather(Minecraft game){
        var level=game.level;boolean dark=level!=null&&EFFECTS.stream().anyMatch(a->a.effect().effect()==MagicNetwork.Effect.DRAGON_SUMMON&&a.effect().scale()>=40&&level.getGameTime()-a.updatedAt()<a.lifetime());
        if(summonWeatherLevel!=null&&(!dark||summonWeatherLevel!=level)){summonWeatherLevel.setRainLevel(priorRain);summonWeatherLevel.setThunderLevel(priorThunder);summonWeatherLevel=null;}
        if(dark){if(summonWeatherLevel==null){summonWeatherLevel=level;priorRain=level.getRainLevel(1);priorThunder=level.getThunderLevel(1);}level.setRainLevel(.40f);level.setThunderLevel(1f);}
    }
    static MagicNetwork.Visual orbitalEarth(long now){
        for(var a:EFFECTS)if(a.effect().effect()==MagicNetwork.Effect.SUPER_PLANET&&a.effect().source()==dev.maxmod.SpacePlanets.EARTH_VISUAL&&now-a.updatedAt()<a.lifetime())return a.effect();
        return null;
    }
    static void clear() {
        PlanetSky.captureCamera(null);
        RubberLimbVisuals.clear();
        TendrilLayer.clearGrabs();
        if(summonWeatherLevel!=null){summonWeatherLevel.setRainLevel(priorRain);summonWeatherLevel.setThunderLevel(priorThunder);summonWeatherLevel=null;}
        DivergentFistLayer.clearWind();
        QuincyBowLayer.clear();
        BankaiRelicLayer.clear();
        EFFECTS.clear();
    }

    static void stopNewCharge(int entity, Spell spell) {
        if (spell == Spell.HEILIG_BOGEN) QuincyBowLayer.stop(entity);
        EFFECTS.removeIf(active -> active.effect().source() == entity && switch (active.effect().effect()) {
            case QUINCY_BOW -> spell == Spell.HEILIG_BOGEN;
            case VOLLSTANDIG_WINGS, QUINCY_ASCENSION -> spell == Spell.VOLLSTANDIG;
            case FUGA_CHARGE, HEIAN_FURNACE_CHARGE -> spell == Spell.FUGA;
            case CHIDORI_CHARGE -> spell == Spell.CHIDORI;
            case RAIGO_ORB -> spell == Spell.RAIGO;
            case STORM_TARGET -> spell == Spell.RAIGO || spell == Spell.KIRIN;
            case HOLLOW_PURPLE_CHARGE -> spell == Spell.HOLLOW_PURPLE && active.effect().scale() == Spell.DIRECT_PURPLE_RADIUS;
            case CERO_CHARGE -> spell == Spell.CERO || spell == Spell.CERO_DOBLE;
            case VASTO_CERO_CHARGE -> spell == Spell.CERO && active.effect().scale() < 0;
            case REBIRTH_RITUAL -> spell == Spell.SUDO_VASTO_LORDE && active.effect().scale() < 0;
            case GRAN_CHARGE -> spell == Spell.GRAN_REY_CERO;
            case CERO_DOBLE -> spell == Spell.CERO_DOBLE && active.effect().scale() != 0;
            default -> false;
        });
    }

    static void stopFullbringSummon(int entity) {
        EFFECTS.removeIf(active -> active.effect().source() == entity
                && active.effect().effect() == MagicNetwork.Effect.FULLBRING_SUMMON);
    }

    /** Find the current cast's actual visual profile for Studio pose playback.
     * An older lingering impact or another caster cannot select a variant. */
    public static dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase activeStudioCastPhase(int entity,MagicClient.Pose pose){
        var visual=activeStudioCastVisual(entity,pose);
        return visual==null?null:dev.maxmod.client.veilfx.VeilFxMoveProfiles.phase(visual);
    }
    public record HeianFormationPose(dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase phase,double normalized){}
    /** Caster-specific marker avoids confusing simultaneous Shrine cast IDs or nearby domains. */
    public static HeianFormationPose heianFormationPose(int owner,float partial){
        var level=Minecraft.getInstance().level;if(level==null)return null;
        long now=level.getGameTime();
        Active newest=null;
        for(var a:EFFECTS){
            var v=a.effect();
            if(v.effect()!=MagicNetwork.Effect.DOMAIN_GATHER||v.source()!=owner||!dev.maxmod.ShrineVisualStage.supremeGather(v.scale())
                    ||now-a.startedAt()>=a.lifetime()||now<a.startedAt())continue;
            if(newest==null||a.startedAt()>newest.startedAt())newest=a;
        }
        if(newest==null)return null;
        var phase=dev.maxmod.ShrineVisualStage.openGather(newest.effect().scale())
                ?dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.HEIAN_SHRINE_OPEN_FORM
                :dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.HEIAN_SHRINE_FORM;
        return new HeianFormationPose(phase,Math.clamp((now-newest.startedAt()+partial)/newest.lifetime(),0,1));
    }
    public static MagicNetwork.Visual activeStudioCastVisual(int entity,MagicClient.Pose pose){
        var game=Minecraft.getInstance();if(game.level==null||pose==null)return null;
        long tick=game.level.getGameTime(),latest=Long.MIN_VALUE;
        MagicNetwork.Visual found=null;
        // A simultaneous paired beam has one player skeleton. Use the main-hand clip
        // deterministically instead of letting the last packet choose the animation.
        int preferredHand=1;
        if(game.level.getEntity(entity) instanceof net.minecraft.world.entity.LivingEntity wearer)
            preferredHand=wearer.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?1:-1;
        for(Active active:EFFECTS){
            if(active.effect().source()!=entity||active.updatedAt()<pose.start()-2||tick-active.updatedAt()>=active.lifetime())continue;
            var p=dev.maxmod.client.veilfx.VeilFxMoveProfiles.phase(active.effect());
            if(p==null||p.spell!=pose.spell()||dev.maxmod.client.veilfx.VeilFxPhaseProjects.nativeCastPhase(p)!=pose.phase())continue;
            var candidate=active.effect();
            boolean paired=found!=null&&candidate.origin().transformedDoble()&&found.origin()==candidate.origin()&&found.effect()==candidate.effect();
            if(paired&&Math.signum(found.scale())==preferredHand&&Math.signum(candidate.scale())!=preferredHand)continue;
            if(paired&&Math.signum(candidate.scale())==preferredHand&&Math.signum(found.scale())!=preferredHand
                    ||active.updatedAt()>=latest){latest=active.updatedAt();found=candidate;}
        }
        return found;
    }

    static double kiChargeRadius(int entity){
        var level=Minecraft.getInstance().level;if(level==null)return .16;
        long now=level.getGameTime();
        for(int i=EFFECTS.size()-1;i>=0;i--){var a=EFFECTS.get(i);if(a.effect().effect()==MagicNetwork.Effect.KI_CHARGE&&a.effect().source()==entity&&now-a.updatedAt()<a.lifetime())return Math.max(.07,a.effect().start().distanceTo(a.effect().end()));}
        return .16;
    }
    public static float granChargeProgress(int entity){
        var level=Minecraft.getInstance().level;
        if(level==null)return 0;
        long now=level.getGameTime();
        for(Active active:EFFECTS)if(active.effect().effect()==MagicNetwork.Effect.GRAN_CHARGE
                &&active.effect().source()==entity&&now-active.updatedAt()<active.lifetime())return Math.clamp(active.effect().scale(),0,1);
        return 0;
    }

    public static boolean hornCeroCharging(int entity){
        var level=Minecraft.getInstance().level;if(level==null)return false;long now=level.getGameTime();
        return EFFECTS.stream().anyMatch(a->a.effect().source()==entity&&a.effect().origin()==MagicNetwork.VisualOrigin.HORN_CERO&&a.effect().effect()==MagicNetwork.Effect.VASTO_CERO_CHARGE&&now-a.updatedAt()<a.lifetime());
    }
    public static float sudoCeroChargeProgress(int entity){
        var level=Minecraft.getInstance().level;if(level==null)return 0;long now=level.getGameTime();
        for(var entry:EFFECTS)if(entry.effect().source()==entity&&entry.effect().effect()==MagicNetwork.Effect.VASTO_CERO_CHARGE&&entry.effect().origin()!=MagicNetwork.VisualOrigin.HORN_CERO&&entry.effect().scale()<0&&now-entry.updatedAt()<entry.lifetime())return Math.clamp(-entry.effect().scale(),0,1);
        return 0;
    }
    public record KaguneMoveSample(dev.maxmod.KaguneTechnique.Visual visual,float age) {}
    record HollowSwing(float variant, float age) {}
    static float balaThrow(int owner,long now,float partial,int beat){
        for(int i=EFFECTS.size()-1;i>=0;i--){var a=EFFECTS.get(i);if(a.effect().source()==owner&&a.effect().effect()==MagicNetwork.Effect.HOLLOW_PRESSURE&&a.effect().scale()==beat){float age=now-a.startedAt()+partial;return age>=0&&age<4?1-age/4:0;}}
        return 0;
    }

    static HollowSwing hollowSwing(int owner, long now, float partial) {
        for (int i = EFFECTS.size() - 1; i >= 0; i--) {
            var active = EFFECTS.get(i);
            var visual = active.effect();
            if (visual.source() == owner && visual.effect() == MagicNetwork.Effect.HOLLOW_MELEE) {
                float elapsed = now - active.startedAt() + partial;
                return elapsed >= 0 && elapsed < 16 ? new HollowSwing(visual.scale(), elapsed) : null;
            }
        }
        return null;
    }
    public static KaguneMoveSample kaguneMove(int owner,long now,float partial){
        for(int i=EFFECTS.size()-1;i>=0;i--){
            var a=EFFECTS.get(i);var v=a.effect();
            if(v.source()!=owner||v.effect()!=MagicNetwork.Effect.KAGUNE_GROUND)continue;
            var variant=dev.maxmod.KaguneTechnique.visual(v.scale());
            float age=now-a.startedAt()+partial;
            if(variant!=null&&age>=0&&age<variant.duration())return new KaguneMoveSample(variant,age);
        }
        return null;
    }
    public static float kaguneDragonAge(int owner, long now, float partial) {
        for (Active active : EFFECTS) {
            if (active.effect().effect() == MagicNetwork.Effect.KAGUNE_MANIFEST && active.effect().source() == owner
                    && now - active.updatedAt() < active.lifetime()) return now - active.startedAt() + partial;
        }
        return -1;
    }

    public static float vastoChargeProgress(int entity) {
        for (var entry : EFFECTS) {
            var effect = entry.effect();
            if (effect.source() == entity && effect.effect() == MagicNetwork.Effect.VASTO_CERO_CHARGE
                    && effect.scale() > 0) return effect.scale();
        }
        return 0;
    }
    private record Frame(Vec3 camera, long tick, float partial, List<Active> effects,dev.maxmod.client.veilfx.VeilFxMoveProfiles.Preview preview) {
        boolean studio(Active active){return preview!=null&&preview.visual()==active.effect();}
        float age(Active active){return studio(active)?preview.age():tick-active.startedAt()+partial;}
        float fresh(Active active){return studio(active)?preview.aura()?0:preview.age():tick-active.updatedAt()+partial;}
        long clock(Active active){if(!studio(active))return tick%24000;return switch(active.effect().effect()){case WIND_BARRIER,WIND_HEAD,MEGA_WIND_CHARGE,WIND_FUNNEL,WIND_PRESSURE_SPHERE,JET_STREAM_CURRENT->(long)preview.age();default->0;};}
    }
    private static final ContextKey<Frame> FRAME = new ContextKey<>(MaxMod.id("spell_visuals"));

    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event) {
        dev.maxmod.client.veilfx.VeilFxRenderer.clearMoveAttachments();
        Minecraft game = Minecraft.getInstance();
        if (game.level == null) return;
        PlanetSky.captureCamera(event.getCamera().position());
        var studioSample=dev.maxmod.client.veilfx.VeilFxMoveProfiles.preview();
        if(EFFECTS.isEmpty()&&studioSample==null)return;
        long tick = game.level.getGameTime();
        EFFECTS.removeIf(effect -> tick - effect.updatedAt() >= effect.lifetime());
        float partial = event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        List<Active> visible = new ArrayList<>();
        for (Active effect : dev.maxmod.client.veilfx.VeilFxStudioStage.active()?List.<Active>of():EFFECTS) {
            MagicNetwork.Visual visual = effect.effect();
            long startedAt = effect.startedAt();
            // Earth and fixed planets belong to the distance-independent solar sky pass.
            if(visual.effect()==MagicNetwork.Effect.SUPER_PLANET&&(visual.source()==dev.maxmod.SpacePlanets.EARTH_VISUAL||dev.maxmod.CelestialBodies.forVisual(visual.source())!=null))continue;
            if (visual.effect() == MagicNetwork.Effect.KAGUNE_MANIFEST && visual.scale() == 1) {
                int phase = KaguneVisuals.dragonPhase(tick - startedAt + partial);
                visual = new MagicNetwork.Visual(visual.effect(), visual.start(), visual.end(), visual.source(), phase);
            }
            if (visual.effect() == MagicNetwork.Effect.VASTO_CERO_CHARGE && visual.source() >= 0) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity wearer)
                        || !wearer.isAlive() || !MagicClient.vastoAppearance(visual.source(), tick)) continue;
                boolean partialForm = visual.scale() < 0;
                Vec3 aim = visual.end().subtract(visual.start()).normalize();
                if (aim.lengthSqr() < .5) continue;
                Vec3 focus = wearer.getEyePosition(partial);
                float yaw = (float) Math.toDegrees(Math.atan2(-aim.x, aim.z));
                float pitch = (float) -Math.toDegrees(Math.atan2(aim.y, aim.horizontalDistance()));
                focus = visual.origin()==MagicNetwork.VisualOrigin.HORN_CERO
                        ? dev.maxmod.HollowAnatomy.supremeFocus(focus,pitch,yaw,wearer.getScale())
                        : partialForm ? focus.add(0, -.24, 0).add(aim)
                        : dev.maxmod.HollowAnatomy.rebirthFocus(focus, pitch, yaw, wearer.getScale());
                visual = new MagicNetwork.Visual(visual.effect(), focus, focus.add(aim), visual.source(), visual.scale(),visual.origin(),visual.studioProgress());
            }
            if (visual.effect() == MagicNetwork.Effect.REBIRTH_AURA && visual.source() >= 0) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity wearer)
                        || wearer.isInvisible()) continue;
                boolean isMask = visual.scale() < 0;
                if (isMask ? MagicClient.hollowMaskRank(visual.source(), tick) == 0
                        || MagicClient.sheddingHollowMask(visual.source(), tick) : visual.scale()>=2?!MagicClient.trueVasto(visual.source(),tick):!MagicClient.reborn(visual.source(), tick)) continue;
                Vec3 base = wearer.getPosition(partial);
                if(visual.scale()==3){
                    float cinematic=MagicClient.trueVastoEntryAge(visual.source(),tick,0);
                    if(cinematic<0||cinematic>=dev.maxmod.HollowAnatomy.SUPREME_ENTRY_TICKS)continue;
                    startedAt=tick-(long)cinematic;
                }
                visual = new MagicNetwork.Visual(visual.effect(), base, base.add(0, wearer.getBbHeight(), 0),
                        visual.source(), visual.scale(),visual.origin(),visual.studioProgress());
            }
            if(visual.effect()==MagicNetwork.Effect.KI_CHARGE&&visual.source()>=0&&game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.player.Player caster){
                double r=visual.start().distanceTo(visual.end());
                Vec3 at=dev.maxmod.KiChargePose.kameWorld(caster.getPosition(partial),Mth.rotLerp(partial,caster.yBodyRotO,caster.yBodyRot),r,caster.getScale(),caster.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT);
                visual=new MagicNetwork.Visual(visual.effect(),at,at.add(r,0,0),visual.source(),visual.scale(),visual.origin(),visual.studioProgress());
            }
            if(visual.effect()==MagicNetwork.Effect.GRAN_CHARGE&&visual.source()>=0){
                if(!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity caster)||!caster.isAlive()||caster.isInvisible())continue;
                boolean firstPerson=caster==game.player&&game.options.getCameraType().isFirstPerson();
                float progress=Math.clamp(visual.scale(),0,1);
                float yaw=caster.getViewYRot(partial);
                Vec3 at=dev.maxmod.GranReyPose.chargeCenter(caster.getPosition(partial),caster.getEyePosition(partial),yaw,caster.getViewXRot(partial),
                        caster.getScale(),caster.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?1:-1,progress,firstPerson,caster.onGround());
                visual=new MagicNetwork.Visual(visual.effect(),at,at.add(caster.getViewVector(partial).scale(dev.maxmod.GranReyPose.radius(progress)*caster.getScale()*visual.origin().granChargeScale())),visual.source(),progress,visual.origin(),visual.studioProgress());
            }
            if (visual.effect() == MagicNetwork.Effect.FULLBRING_GOLD_CHARGE && visual.source() >= 0) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity caster)
                        || !caster.isAlive() || caster.isInvisible()) continue;
                Vec3 aim = caster.getViewVector(partial);
                Vec3 facing = Vec3.directionFromRotation(0, caster.getViewYRot(partial));
                float bodyScale = caster.getScale();
                double handedness = caster.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
                boolean firstPerson = caster == game.player && game.options.getCameraType().isFirstPerson();
                Vec3 hand = caster.getEyePosition(partial)
                        .add(facing.cross(Y).scale(handedness * .34 * bodyScale))
                        .add(0, (-.37 + (firstPerson ? .13 : .61) * visual.scale()) * bodyScale, 0)
                        .add(aim.scale((firstPerson ? .96 : .49) * bodyScale));
                visual = new MagicNetwork.Visual(visual.effect(), hand, hand.add(aim), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.FULLBRING_CROSS_CHARGE && visual.scale() > 0
                    && game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity caster) {
                if (!caster.isAlive() || caster.isInvisible()) continue;
                boolean firstPerson = caster == game.player && game.options.getCameraType().isFirstPerson();
                Vec3 forward = caster.getViewVector(partial);
                float bodyYaw = firstPerson ? caster.getViewYRot(partial)
                        : Mth.rotLerp(partial, caster.yBodyRotO, caster.yBodyRot);
                Vec3 bodyForward = Vec3.directionFromRotation(0, bodyYaw);
                Vec3 side = bodyForward.cross(Y);
                double sign = caster.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
                double size = caster.getScale();
                Vec3 at = firstPerson
                        ? caster.getEyePosition(partial).add(0, -.43 * size, 0).add(forward.scale(1.27 * size))
                        : caster.getPosition(partial).add(0, caster.getBbHeight() * .67, 0).add(bodyForward.scale(.54 * size));
                at = at.add(side.scale(sign * .28 * size));
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(forward), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.FULLBRING_SUMMON && visual.source() >= 0) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity wearer)
                        || !wearer.isAlive() || wearer.isInvisible()) continue;
                Vec3 feet = wearer.getPosition(partial);
                if (event.getCamera().position().distanceToSqr(feet) > 64 * 64) continue;
                boolean firstPerson = wearer == game.player && game.options.getCameraType().isFirstPerson();
                float yaw = firstPerson ? wearer.getViewYRot(partial) : Mth.rotLerp(partial, wearer.yBodyRotO, wearer.yBodyRot);
                Vec3 forward = Vec3.directionFromRotation(0, yaw);
                double handedness = wearer.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
                double age = tick - effect.startedAt() + partial;
                double reach = Mth.clamp(age / 5, 0, 1);
                float size = wearer.getScale();
                Vec3 hand = feet.add(forward.scale((.26 + .47 * reach) * size))
                        .add(forward.cross(Y).scale(.35 * handedness * size))
                        .add(0, wearer.getBbHeight() * (.56 + .16 * reach), 0);
                visual = new MagicNetwork.Visual(visual.effect(), feet, hand, visual.source(), firstPerson ? -size : size);
            }
            if (visual.effect() == MagicNetwork.Effect.DIVERGENT_HIT && visual.scale() >= 10) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity target)
                        || !target.isAlive()) continue;
                Vec3 direction = visual.end().subtract(visual.start()).normalize();
                Vec3 center = target.getPosition(partial).add(0, target.getBbHeight() * .5, 0);
                Vec3 at = center.subtract(direction.scale(target.getBbWidth() * .47));
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(direction), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.ZANPAKUTO_AWAKENING) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity caster)
                        || !caster.isAlive() || !net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(caster.getMainHandItem().getItem())
                        .equals(MaxMod.id("asauchi"))) continue;
                Vec3 facing = Vec3.directionFromRotation(0, caster.getViewYRot(partial));
                double hand = caster.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
                Vec3 right = facing.cross(Y).scale(hand);
                Vec3 hilt = caster.getEyePosition(partial).add(0, -.47, 0).add(facing.scale(.56)).add(right.scale(.31));
                visual = new MagicNetwork.Visual(visual.effect(), hilt, hilt.add(Y), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.HOLLOW_ENTRY && visual.scale() > 0) {
                var caster = game.level.getEntity(visual.source());
                if (caster == null) continue;
                Vec3 at = caster.getPosition(partial);
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(0, caster.getBbHeight(), 0),
                        visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.SUSANOO) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity owner)
                        || !owner.isAlive() || owner == game.player && game.options.getCameraType().isFirstPerson()) continue;
                Vec3 at = owner.getPosition(partial);
                Vec3 look = Vec3.directionFromRotation(0, Mth.rotLerp(partial, owner.yBodyRotO, owner.yBodyRot));
                int source = visual.source();
                if (visual.scale() < 10) continue;
                Active strike = EFFECTS.stream().filter(other -> other.effect().effect() == MagicNetwork.Effect.SUSANOO
                        && other.effect().source() == source && other.effect().scale() > 0 && other.effect().scale() < 10).findFirst().orElse(null);
                float motion = 0;
                if (strike != null) {
                    float phase = (tick - strike.startedAt() + partial) / strike.lifetime();
                    motion = (float) Math.pow(Math.sin(Math.PI * Mth.clamp(phase, 0, 1)), 2.0);
                    if (strike.effect().scale() == 2) motion = -motion;
                    else if(strike.effect().scale()==3)motion=1.05f+.8f*motion;
                }
                double movement=Math.min(1,owner.getDeltaMovement().horizontalDistance()*5);
                double flight=owner instanceof net.minecraft.world.entity.player.Player wearer&&wearer.getAbilities().flying?2:0;
                int stage=Math.clamp(Math.max(0,Math.round((visual.scale()-10)/4))/5+1,1,5);
                if(stage==5)at=at.add(0,susanooFootLift(game.level,owner,at,look),0);
                double guard=MagicClient.guardBlend(source,partial)>.5f?4:0;
                double headYaw=Math.clamp(Mth.wrapDegrees(owner.getViewYRot(partial)-Mth.rotLerp(partial,owner.yBodyRotO,owner.yBodyRot)),-50,50);
                // The horizontal vector length carries a render-only head yaw;
                // its normalized direction still identifies the body basis.
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(look.scale(1+headYaw/180)).add(0,flight+movement+guard,0), source, visual.scale() + motion);
            }
            if(visual.effect()==MagicNetwork.Effect.FROST_WARD){
                var wearer=game.level.getEntity(visual.source());
                if(!(wearer instanceof net.minecraft.world.entity.LivingEntity living)||!living.isAlive()||wearer==game.player&&game.options.getCameraType().isFirstPerson())continue;
                Vec3 at=wearer.getPosition(partial);
                visual=new MagicNetwork.Visual(visual.effect(),at,at.add(0,1.9,0),visual.source(),visual.scale());
            }
            if (switch (visual.effect()) {
                case VAMPIRE_BAT, INSTINCT_RISE, INSTINCT_AURA, GRAVITY_SOVEREIGN_FIELD -> true;
                default -> false;
            }) {
                var wearer = game.level.getEntity(visual.source());
                if (wearer == null || wearer == game.player && game.options.getCameraType().isFirstPerson()
                        && visual.effect() != MagicNetwork.Effect.INSTINCT_RISE) continue;
                Vec3 at = wearer.getPosition(partial);
                Vec3 look = Vec3.directionFromRotation(0, wearer.getViewYRot(partial));
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(look), visual.source(), visual.scale());
            }
            if ((visual.effect() == MagicNetwork.Effect.FIRE_BODY || visual.effect() == MagicNetwork.Effect.INFERNAL_BODY
                    || visual.effect() == MagicNetwork.Effect.BLACK_BURN && visual.origin()!=MagicNetwork.VisualOrigin.FIREBALL_BLACK_CHARGE)
                    && game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity wearer) {
                if (visual.effect() == MagicNetwork.Effect.INFERNAL_BODY && wearer == game.player
                        && game.options.getCameraType().isFirstPerson()) continue;
                Vec3 at = wearer.getPosition(partial);
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(0, wearer.getBbHeight(), 0),
                        visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.INFERNAL_SHIELD
                    && game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity wearer) {
                Vec3 at = wearer.getPosition(partial);
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(0, wearer.getBbHeight(), 0),
                        visual.source(), visual.scale());
            }
            if ((visual.effect() == MagicNetwork.Effect.FUGA_CHARGE||visual.effect()==MagicNetwork.Effect.HEIAN_FURNACE_CHARGE)
                    && game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity caster) {
                Vec3 aim = caster.getViewVector(partial);
                Vec3 at = caster.getEyePosition(partial).add(0, -.24, 0).add(aim.scale(.54));
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(aim), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.FUGA_ARROW) {
                double remaining = 1 - Mth.clamp(tick - effect.updatedAt() + partial, 0, 1);
                Vec3 offset = visual.start().subtract(visual.end()).scale(remaining);
                visual = new MagicNetwork.Visual(visual.effect(), visual.start().add(offset),
                        visual.end().add(offset), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.GUIDING_ORB
                    && game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity owner) {
                float yaw = owner == game.player && game.options.getCameraType().isFirstPerson()
                        ? owner.getViewYRot(partial) : Mth.rotLerp(partial, owner.yBodyRotO, owner.yBodyRot);
                Vec3 look = Vec3.directionFromRotation(0, yaw);
                Vec3 shoulder = look.cross(Y).scale(.61).subtract(look.scale(.25));
                Vec3 at = owner.getPosition(partial).add(shoulder).add(0, 1.75, 0);
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(look), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.VOLLSTANDIG_WINGS) {
                var entity = game.level.getEntity(visual.source());
                if (entity == game.player && game.options.getCameraType().isFirstPerson()) continue;
                if (entity instanceof net.minecraft.world.entity.LivingEntity wearer) {
                    Vec3 at = wearer.getPosition(partial).add(0, 1.27, 0);
                    Vec3 forward = Vec3.directionFromRotation(0, wearer.yBodyRot);
                    visual = new MagicNetwork.Visual(visual.effect(), at, at.add(forward), visual.source(), visual.scale());
                }
            }
            if(visual.effect()==MagicNetwork.Effect.DIVINE_CHARGE && game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity caster){
                var cast=MagicClient.pose(visual.source());
                if(caster instanceof net.minecraft.world.entity.player.Player p&&cast!=null&&cast.spell()==Spell.BLACK_KAMEHAMEHA&&cast.phase()==MagicNetwork.CastPhase.CHARGE){
                    Vec3 at=dev.maxmod.KiChargePose.kameWorld(p.getPosition(partial),Mth.rotLerp(partial,p.yBodyRotO,p.yBodyRot),.8,p.getScale(),p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT);
                    visual=new MagicNetwork.Visual(visual.effect(),at,at.add(p.getViewVector(partial)),visual.source(),visual.scale(),visual.origin(),visual.studioProgress());
                }
                // The player hand layer supplies these charges; use the old world origin for unknown/nonplayer casters.
                if(caster instanceof net.minecraft.world.entity.player.Player && cast!=null && cast.phase()==MagicNetwork.CastPhase.CHARGE
                        &&(cast.spell()==Spell.HAKAI||cast.spell()==Spell.GOD_SPLIT_CUT||cast.spell()==Spell.DIVINE_RIFT))continue;
                Vec3 dir=caster.getViewVector(partial),at=caster.getPosition(partial).add(0,caster.getBbHeight()*.78,0).add(dir.scale(.66));
                visual=new MagicNetwork.Visual(visual.effect(),at,at.add(dir),visual.source(),visual.scale());
            }
            if(visual.effect()==MagicNetwork.Effect.HEIAN_AURA||visual.effect()==MagicNetwork.Effect.DODGE_CURSED_AURA&&Math.abs(visual.scale())>=.75f){
                if(!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity wearer)||!wearer.isAlive())continue;
                if(wearer==game.player&&game.options.getCameraType().isFirstPerson())continue;
                Vec3 at=wearer.getPosition(partial);
                visual=new MagicNetwork.Visual(visual.effect(),at,at.add(0,wearer.getBbHeight(),0),visual.source(),visual.scale());
            }
            if (VastoAwakeningVisual.supports(visual.effect())) {
                boolean ritual = visual.effect() == MagicNetwork.Effect.REBIRTH_RITUAL;
                boolean sudo = visual.scale() < 0;
                if (game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity wearer) {
                    if (!wearer.isAlive()) continue;
                    if (sudo && ritual) {
                        var cast = MagicClient.pose(wearer.getId());
                        if (cast == null || cast.spell() != Spell.SUDO_VASTO_LORDE
                                || cast.phase() != MagicNetwork.CastPhase.CHARGE
                                || tick - cast.start() >= Spell.SUDO_VASTO_WINDUP) continue;
                        startedAt = cast.start();
                    } else if (sudo) {
                        float age = MagicClient.sudoRevealAge(wearer.getId(), tick, 0);
                        if (age < 0) continue;
                        startedAt = tick - (long) age;
                    } else if (ritual ? MagicClient.rebirthRemaining(wearer.getId(), tick) <= 0
                            : !MagicClient.vastoAppearance(wearer.getId(), tick)) {
                        continue;
                    }
                    double size = wearer.getScale();
                    Vec3 feet = ritual || sudo ? wearer.getPosition(partial) : visual.start();
                    double chestHeight = wearer.getBbHeight() * .70;
                    double lean = ritual && !sudo ? Mth.lerp(partial, MagicClient.rebirthLean(wearer.getId(), tick),
                            MagicClient.rebirthLean(wearer.getId(), tick + 1)) : 0;
                    double pitch = Math.toRadians(89 * lean);
                    float yaw = Mth.rotLerp(partial, wearer.yBodyRotO, wearer.yBodyRot);
                    Vec3 facing = Vec3.directionFromRotation(0, yaw);
                    double surface = .14 * size;
                    Vec3 chest = feet.add(facing.scale(-chestHeight * Math.sin(pitch) + surface * Math.cos(pitch)))
                            .add(0, chestHeight * Math.cos(pitch) + (surface * Math.sin(pitch) + .15 * lean * size), 0);
                    float signedSize = (float) Math.copySign(size, visual.scale());
                    visual = new MagicNetwork.Visual(visual.effect(), feet, chest, visual.source(), signedSize);
                } else if (visual.source() >= 0) continue;
            }
            if (switch (visual.effect()) {
                case ROSE_AURA, SAIYAN_AURA, SAIYAN_CHARGE, FINAL_EXPLOSION_CHARGE, LEGENDARY_AURA, LEGENDARY_RISE -> true;
                default -> false;
            }) {
                var entity = game.level.getEntity(visual.source());
                boolean hiddenInFirstPerson = switch (visual.effect()) {
                    case ROSE_AURA, SAIYAN_AURA, SAIYAN_CHARGE, LEGENDARY_AURA, LEGENDARY_RISE -> true;
                    default -> false;
                };
                if (hiddenInFirstPerson && entity == game.player && game.options.getCameraType().isFirstPerson()) continue;
                if (entity instanceof net.minecraft.world.entity.LivingEntity wearer) {
                    Vec3 at = wearer.getPosition(partial);
                    double size = wearer.getScale();
                    visual = new MagicNetwork.Visual(visual.effect(), at, at.add(0, 2.8 * size, 0), visual.source(), visual.scale());
                }
            }
            if (visual.effect() == MagicNetwork.Effect.WATER_CAGE
                    && game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity prisoner) {
                if (!prisoner.isAlive()) continue;
                Vec3 center = prisoner.getPosition(partial).add(0, prisoner.getBbHeight() * .5, 0);
                visual = new MagicNetwork.Visual(visual.effect(), center, center.add(0, 1, 0), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.DOMAIN_GATHER) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity caster)) continue;
                Vec3 focus = caster.getPosition(partial).add(0, caster.getBbHeight() * .68, 0)
                        .add(caster.getLookAngle().scale(.32 * caster.getScale()));
                visual = new MagicNetwork.Visual(visual.effect(), focus,
                        focus.add(0, visual.end().y - visual.start().y, 0), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.TIDE_BODY) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity wearer)
                        || !wearer.isAlive() || wearer.isInvisible()) continue;
                Vec3 center = wearer.getPosition(partial).add(0, wearer.getBbHeight() * .5, 0);
                visual = new MagicNetwork.Visual(visual.effect(), center, center.add(0, 1, 0), visual.source(), visual.scale());
            }
            if ((visual.effect() == MagicNetwork.Effect.LIGHTNING_CLOAK_TRAIL || visual.effect() == MagicNetwork.Effect.THUNDER_RISE)
                    && game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity wearer) {
                if (!wearer.isAlive() || wearer.isInvisible()) continue;
                Vec3 at = wearer.getPosition(partial);
                if (visual.effect() == MagicNetwork.Effect.LIGHTNING_CLOAK_TRAIL)
                    at = at.add(0, wearer.getBbHeight() * .5, 0);
                visual = new MagicNetwork.Visual(visual.effect(), at,
                        at.add(visual.end().subtract(visual.start())), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.WIND_BARRIER) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity guard)
                        || !guard.isAlive()) continue;
                Vec3 facing = Vec3.directionFromRotation(0, guard.getViewYRot(partial));
                Vec3 at = guard.getPosition(partial).add(0, guard.getBbHeight() * .58, 0);
                if (visual.scale() > 0) at = at.add(facing.scale(guard.getScale() * .87));
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(facing), visual.source(), visual.scale());
            }
            if(visual.effect()==MagicNetwork.Effect.BLOOD_RESONANCE&&visual.scale()>0){
                if(!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity target)
                    ||!target.isAlive())continue;
                if(target instanceof net.minecraft.world.entity.player.Player)continue; // player model layer supplies actual limb-attached stains
                Vec3 feet=target.getPosition(partial);
                visual=new MagicNetwork.Visual(visual.effect(),feet,feet.add(0,target.getBbHeight(),0),visual.source(),target.getBbWidth());
            }
            if(visual.effect()==MagicNetwork.Effect.BLOOD_RESONANCE&&visual.scale()==-1
                    &&game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity caster){
                visual=new MagicNetwork.Visual(visual.effect(),visual.start(),caster.getEyePosition(partial).add(0,-.35,0),visual.source(),visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.WIND_HEAD || visual.effect() == MagicNetwork.Effect.CRIMSON_RESTRAINT) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.LivingEntity target)
                        || !target.isAlive()) continue;
                boolean head = visual.effect() == MagicNetwork.Effect.WIND_HEAD;
                double size = target.getScale();
                Vec3 at = head ? target.getEyePosition(partial).add(target.getViewVector(partial).scale(.09 * size))
                        .add(0, -.28 * size, 0) : target.getPosition(partial);
                Vec3 to = head ? at.add(Y.xRot((float) Math.toRadians(target.getViewXRot(partial) * .55))
                        .yRot((float) Math.toRadians(-target.getViewYRot(partial))).scale(.86 * size)) : at.add(0, target.getBbHeight(), 0);
                visual = new MagicNetwork.Visual(visual.effect(), at, to,
                        visual.source(), head ? visual.scale() * (float) size : target.getBbWidth());
            }
            if (visual.effect() == MagicNetwork.Effect.BLUE_ORB && visual.scale() < 0) {
                double progress = Mth.clamp((tick - effect.updatedAt() + partial) / 2.0, 0, 1);
                Vec3 center = effect.previous().lerp(visual.start(), progress);
                visual = new MagicNetwork.Visual(visual.effect(), center, center.add(0, 1, 0), visual.source(), -visual.scale());
            }
            if(visual.effect()==MagicNetwork.Effect.METAL_SWORD&&visual.scale()>=10){
                float size=Math.max(.15f,Math.min(1,(visual.scale()-(int)visual.scale())*10));
                Vec3 center=effect.previous().lerp(visual.start(),Math.clamp((tick-effect.updatedAt()+partial)/2.0,0,1));
                Vec3 axis=visual.end().subtract(visual.start()).normalize();
                visual=new MagicNetwork.Visual(visual.effect(),center,center.add(axis.scale(size)),visual.source(),size);
            }
            if (visual.effect() == MagicNetwork.Effect.FULLBRING_CROSS_CHARGE && visual.scale() < 0 && visual.source() >= 0) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.player.Player caster)
                        || !caster.isAlive() || caster.isInvisible()) continue;
                boolean firstPerson = caster == game.player && game.options.getCameraType().isFirstPerson();
                Vec3 aim = caster.getViewVector(partial);
                Vec3 right = Vec3.directionFromRotation(0, caster.getViewYRot(partial)).cross(Y);
                double hand = caster.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
                float size = caster.getScale();
                Vec3 at = caster.getEyePosition(partial).add(right.scale(.28 * hand * size))
                        .add(aim.scale((firstPerson ? 1.30 : .70) * size)).add(0, -.39 * size, 0);
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(aim), visual.source(), visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.FULLBRING_GUARD && visual.source() >= 0) {
                if (!(game.level.getEntity(visual.source()) instanceof net.minecraft.world.entity.player.Player wearer)
                        || !wearer.isAlive() || wearer.isInvisible() || wearer.isSpectator()) continue;
                boolean firstPerson = wearer == game.player && game.options.getCameraType().isFirstPerson();
                double handedness = wearer.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
                float size = wearer.getScale();
                Vec3 aim = wearer.getViewVector(partial);
                Vec3 right = Vec3.directionFromRotation(0, wearer.getViewYRot(partial)).cross(Y);
                Vec3 eyeUp = right.cross(aim).normalize();
                Vec3 handSide = firstPerson ? right : Vec3.directionFromRotation(0,
                        Mth.rotLerp(partial, wearer.yBodyRotO, wearer.yBodyRot)).cross(Y);
                float raised = MagicClient.guardBlend(wearer.getId(), partial);
                double handHeight = wearer.getMainHandItem().isEmpty() ? .33 : .49;
                Vec3 at = wearer.getEyePosition(partial).add(handSide.scale(handedness * (firstPerson ? .59 : .26) * size))
                        .add(aim.scale((firstPerson ? 1.20 : .50 + .27 * raised) * size))
                        .subtract((firstPerson ? eyeUp : Y).scale((firstPerson ? .53 : handHeight + .16 * (1 - raised)) * size));
                Vec3 facing = aim.add(eyeUp.scale(firstPerson ? .32 : .76))
                        .subtract(right.scale(handedness * (firstPerson ? .22 : .14))).normalize();
                visual = new MagicNetwork.Visual(visual.effect(), at, at.add(facing), visual.source(), firstPerson ? -size : size);
            }
            if(visual.effect()==MagicNetwork.Effect.FULLBRING_BLADE_PROJECTILE||visual.effect()==MagicNetwork.Effect.FULLBRING_GOLD||visual.effect()==MagicNetwork.Effect.FULLBRING_CROSS_FLIGHT){
                Vec3 head=visual.start().lerp(visual.end(),Math.clamp(tick-effect.updatedAt()+partial,0,1));
                Vec3 axis=visual.end().subtract(visual.start()).normalize();
                visual=new MagicNetwork.Visual(visual.effect(),head,head.add(axis),visual.source(),visual.scale());
            }
            if(visual.effect()==MagicNetwork.Effect.PURPLE_FLIGHT){
                Vec3 head=visual.start().lerp(visual.end(),Math.clamp((tick-effect.updatedAt()+partial),0,1));
                Vec3 axis=visual.end().subtract(visual.start()).normalize();
                visual=new MagicNetwork.Visual(visual.effect(),head.subtract(axis.scale(.85)),head,visual.source(),visual.scale());
            }
            if (visual.effect() == MagicNetwork.Effect.CLOSED_DOMAIN) {
                double range = 96 + Math.abs(visual.scale()) * 1.16;
                if (event.getCamera().position().distanceToSqr(visual.start()) > range * range) continue;
            }
            if(visual!=effect.effect()&&effect.effect().origin()!=MagicNetwork.VisualOrigin.NONE)
                visual=visual.withStudioOrigin(effect.effect().origin(),effect.effect().studioProgress());
            visible.add(new Active(visual, startedAt, effect.updatedAt(), effect.lifetime()));
        }
        if(studioSample!=null){
            long age=(long)studioSample.age();
            visible.add(new Active(studioSample.visual(),tick-age,studioSample.aura()?tick:tick-age,studioSample.duration()));
        }
        var custom=new ArrayList<dev.maxmod.client.veilfx.VeilFxRuntime.Frame>();
        for(Active active:visible){
            var v=active.effect();
            var phase=dev.maxmod.client.veilfx.VeilFxPhaseProjects.visualPhase(v);
            if(phase==null)continue;
            var project=dev.maxmod.client.veilfx.VeilFxPhaseProjects.forVisual(v);
            double age=tick-active.startedAt()+partial;
            if(studioSample!=null&&v==studioSample.visual())age=studioSample.age();
            else if (v.effect() == MagicNetwork.Effect.KAGUNE_MANIFEST) age -= KaguneVisuals.phaseOffset(v.scale());
            var authored=dev.maxmod.client.veilfx.VeilFxPhaseProjects.frameForVisual(phase,project,v,age);
            if(authored!=null&&custom.size()<64)custom.add(authored);
        }
        dev.maxmod.client.veilfx.VeilFxRenderer.extractMoveFrames(event,custom);
        visible.removeIf(a->dev.maxmod.client.veilfx.VeilFxPhaseProjects.hideOriginal(a.effect()));
        event.getRenderState().setRenderData(FRAME, new Frame(event.getCamera().position(), tick, partial, List.copyOf(visible),studioSample));
    }

    @SubscribeEvent
    public static void render(SubmitCustomGeometryEvent event) {
        Frame frame = event.getLevelRenderState().getRenderData(FRAME);
        if (frame == null || frame.effects().isEmpty()) return;
        var domains = frame.effects().stream().filter(active -> active.effect().effect() == MagicNetwork.Effect.CLOSED_DOMAIN).toList();
        boolean layeredDomain = dev.maxmod.CurseBalance.domainDepth();
        var sealed = domains.stream().filter(active -> HeianVisuals.closedStage(active.effect().end().y - active.effect().start().y)).toList();
        if (layeredDomain && !sealed.isEmpty())
            event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), PortalMaterials.SEALED_DOMAIN,
                    (pose, vertices) -> {
                        for (Active active : sealed) {
                            var visual = active.effect();
                            Vec3 at=visual.start().subtract(frame.camera());
                            VeilFxNativeDraw.raw(visual,at,at.add(0,0,1),frame.age(active),dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE,
                                    ()->DomainVisuals.shell(pose,vertices,at,Math.abs(visual.scale()),visual.scale()<0,1,frame.age(active),true));
                        }
                    });
        if (!domains.isEmpty()) event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(),
                layeredDomain ? PortalMaterials.DOMAIN : SpellSurfaces.WHITE.layer,
                (pose, vertices) -> {
                    for (Active active : domains) {
                        var visual = active.effect();
                        float age = frame.age(active);
                        float fresh = frame.fresh(active);
                        double stage = visual.end().y - visual.start().y;
                        float fade = opacity(active, fresh);
                        double radius = Math.abs(visual.scale());
                        if (stage > 2) radius *= Math.clamp((age / dev.maxmod.ShrineVisualStage.formationDuration(stage) - .23) / .6, .04, 1);
                        if (stage < 0) radius *= .65 + .35 * fade;
                        Vec3 at=visual.start().subtract(frame.camera());double extent=radius;
                        if (stage!=2&&!dev.maxmod.ShrineVisualStage.openFormation(stage)&&(!layeredDomain || !HeianVisuals.closedStage(stage)))
                            VeilFxNativeDraw.raw(visual,at,at.add(0,0,1),age,dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE,
                                    ()->DomainVisuals.shell(pose,vertices,at,extent,visual.scale()<0,fade*(stage>2?.75f:1),age,layeredDomain));
                        if (visual.scale() < 0 && stage < 2)
                            VeilFxNativeDraw.raw(visual,at,at.add(0,0,1),age,dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL,
                                    ()->DomainVisuals.shrineFloor(pose,vertices,at,extent,fade,layeredDomain,incompleteShrine(visual)));
                    }
                });
        var shrines = domains.stream().filter(active -> active.effect().scale() < 0).toList();
        for (Active active : shrines) {
            var visual = active.effect();
            double activeStage=visual.end().y-visual.start().y;
            if (!HeianVisuals.closedStage(activeStage) && activeStage!=2) continue;
            event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), ShrineModel.SOLID,
                    (pose, vertices) -> {
                        Vec3 offset = new Vec3(visual.end().x - visual.start().x, 0, visual.end().z - visual.start().z);
                        Vec3 base = visual.start().add(offset).add(0, -dev.maxmod.ClosedDomains.FLOOR_OFFSET, 0)
                                .subtract(frame.camera());
                        Vec3 facing=offset.normalize().scale(-1);
                        VeilFxNativeDraw.raw(visual,base,base.add(facing),frame.age(active),dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT,()->{
                            if(offset.lengthSqr()>25)ShrineModel.incomplete(pose,vertices,base,facing,1,1);else ShrineModel.draw(pose,vertices,base,facing,1,1);
                        });
                    });
        }
        if (!shrines.isEmpty()) event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), ShrineModel.LAYER,
                (pose, vertices) -> {
                    for (Active active : shrines) {
                        var visual = active.effect();
                        float age = frame.age(active);
                        float fresh = frame.fresh(active);
                        double stage = visual.end().y - visual.start().y;
                        float rise = stage > 2 ? (float) Math.clamp(age / dev.maxmod.ShrineVisualStage.formationDuration(stage), .01, 1) : 1;
                        Vec3 offset = new Vec3(visual.end().x - visual.start().x, 0, visual.end().z - visual.start().z);
                        Vec3 base = visual.start().add(offset).add(0, -dev.maxmod.ClosedDomains.FLOOR_OFFSET, 0).subtract(frame.camera());
                        Vec3 facing = offset.normalize().scale(-1);
                        float visibility = opacity(active, fresh);
                        VeilFxNativeDraw.raw(visual,base,base.add(facing),age,dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT,()->{
                            if(!HeianVisuals.closedStage(stage)&&stage!=2){if(offset.lengthSqr()>25)ShrineModel.incomplete(pose,vertices,base,facing,rise,visibility);else ShrineModel.draw(pose, vertices, base, facing, rise, visibility);}
                            if(stage<2&&visual.start().distanceToSqr(frame.camera())<visual.scale()*visual.scale()){
                                if(offset.lengthSqr()>25)ShrineModel.incomplete(pose,vertices,base.add(0,-.035,0),facing,-.65f,visibility*.32f);
                                else ShrineModel.draw(pose,vertices,base.add(0,-.035,0),facing,-.65f,visibility*.32f);
                            }
                        });
                    }
                });
        var byMaterial = new java.util.EnumMap<SpellSurfaces, List<Active>>(SpellSurfaces.class);
        for (Active effect : frame.effects()) {
            if(effect.effect().effect()==MagicNetwork.Effect.GUM_LIMB || VastoAwakeningVisual.supports(effect.effect().effect())
                    || KaguneVisuals.supports(effect.effect().effect()))continue;
            if (WindSurfaces.water(effect.effect()) || effect.effect().effect() == MagicNetwork.Effect.STEAM
                    || effect.effect().effect() == MagicNetwork.Effect.WATER_CAGE) continue;
            byMaterial.computeIfAbsent(SpellSurfaces.forEffect(effect.effect()), key -> new ArrayList<>()).add(effect);
            if (effect.effect().effect() == MagicNetwork.Effect.FULLBRING_GUARD)
                byMaterial.computeIfAbsent(SpellSurfaces.FULLBRING_INK, key -> new ArrayList<>()).add(effect);
        }
        for (var entry : byMaterial.entrySet()) {
            var material = entry.getKey() == SpellSurfaces.BLOOD && !dev.maxmod.BloodVitality.layeredMaterial()
                    ? SpellSurfaces.CURSE.layer : entry.getKey().layer;
            SpellGeometry.submit(event.getSubmitNodeCollector(), event.getPoseStack(), material, (pose, vertices) -> {
                for (Active effect : entry.getValue()) {
                    float elapsed = frame.age(effect);
                    float sinceUpdate = frame.fresh(effect);
                    var writer = new SpellSurfaces.Writer(pose, vertices,
                            entry.getKey() == SpellSurfaces.STONE ? 0 : (elapsed % 240) * .023f);
                    if (entry.getKey() == SpellSurfaces.FULLBRING_INK
                            && effect.effect().effect() == MagicNetwork.Effect.FULLBRING_GUARD) {
                        var guard = effect.effect();
                        FullbringBadgeVisuals.guard(writer, guard.start().subtract(frame.camera()),
                                guard.end().subtract(guard.start()).normalize(), elapsed, guard.source() >= 0 ? guard.scale() : 1, true);
                        continue;
                    }
                    draw(pose, writer, effect.effect(), frame.camera(), elapsed,
                            opacity(effect, sinceUpdate), frame.clock(effect));
                }
            });
        }
        var hollow = frame.effects().stream().filter(effect -> switch (effect.effect().effect()) {
            case HOLLOW_PRESSURE, HOLLOW_MELEE, REBIRTH_AURA, VASTO_CERO, VASTO_CERO_CHARGE -> true;
            case CERO -> effect.effect().origin().transformedPointBlank();
            case CAJA_BIND -> effect.effect().origin()==MagicNetwork.VisualOrigin.CAJA_SUPREME;
            case BALA -> effect.effect().origin()==MagicNetwork.VisualOrigin.BALA_INCOMPLETE||effect.effect().origin()==MagicNetwork.VisualOrigin.BALA_REBIRTH||effect.effect().origin()==MagicNetwork.VisualOrigin.BALA_STORM;
            default -> false;
        }).toList();
        if (!hollow.isEmpty() && dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy()) {
                SpellGeometry.submitEmission(event.getSubmitNodeCollector(), event.getPoseStack(), PortalMaterials.vastoFlowEmission(),
                        (pose, vertices) -> {
                            for (Active effect : hollow) {
                                var visual = effect.effect();
                                float age = frame.age(effect);
                                float fade = opacity(effect, frame.fresh(effect));
                                Vec3 start = visual.start().subtract(frame.camera());
                                Vec3 end = visual.end().subtract(frame.camera());
                                var writer = new SpellSurfaces.Writer(pose, vertices, age * .023f);
                                if (visual.effect() == MagicNetwork.Effect.REBIRTH_AURA)
                                    HollowPressureVisual.aura(writer, visual, start, end, age, fade, true);
                                else if(visual.effect()==MagicNetwork.Effect.CAJA_BIND){
                                    writer.suppressPicking();writer.moveStyle(visual,start);supremeCaja(pose,writer,visual,start,end,age,fade,true);
                                }else if(visual.effect()==MagicNetwork.Effect.BALA){
                                    Vec3 axis=end.subtract(start).normalize();if(axis.lengthSqr()<.001)continue;
                                    Vec3 side=Y.cross(axis).normalize();if(side.lengthSqr()<.1)side=new Vec3(1,0,0);
                                    Vec3 up=axis.cross(side).normalize();
                                    Vec3 at=start.lerp(end,visual.source()==-1?Mth.clamp(age/4,0,1):Mth.clamp((1-fade)*8,0,1));
                                    double radius=visual.scale()<=0?.23:visual.scale();
                                    writer.suppressPicking();writer.moveStyle(visual,start);
                                    VeilFxNativeDraw.draw(writer,visual,start,side,up,axis,age,new dev.maxmod.client.veilfx.VeilFxGraph.Renderer[]{dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE,dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT},mask->{
                                        if((mask&1)!=0)solidOrb(pose,writer,at,radius*.63,false,shade(0xffa0a7,fade));
                                        if((mask&2)!=0)tubeStroke(pose,writer,at.subtract(axis.scale(radius*5.4)),at,radius*.045,radius*.25,shade(0xff4254,fade*.8f));
                                    });
                                }else if(visual.effect()==MagicNetwork.Effect.VASTO_CERO||visual.effect()==MagicNetwork.Effect.VASTO_CERO_CHARGE||visual.origin().transformedPointBlank()){
                                    Vec3 axis=end.subtract(start).normalize();
                                    if(axis.lengthSqr()<.001)continue;
                                    Vec3 side=Y.cross(axis).normalize();if(side.lengthSqr()<.1)side=new Vec3(1,0,0);
                                    Vec3 up=axis.cross(side).normalize();
                                    writer.suppressPicking();writer.moveStyle(visual,start);
                                    if(visual.origin().transformedPointBlank())VastoCeroVisual.pointBlank(writer,visual,start,end,axis,side,up,age,true);
                                    else if(visual.effect()==MagicNetwork.Effect.VASTO_CERO)VastoCeroVisual.beam(writer,visual,start,end,axis,side,up,age,visual.scale(),true);
                                    else VastoCeroVisual.charge(writer,visual,start,axis,side,up,age,visual.scale(),true);
                                }else HollowPressureVisual.draw(writer, visual, start, end, age, fade, true);
                            }
                        });
        }
        var surfaces = frame.effects().stream()
                .map(effect -> new SpellMaterials.Surface(effect.effect(), (effect.effect().effect() == MagicNetwork.Effect.TIDE_BODY&&!frame.studio(effect)
                        ? frame.tick() % 24000+frame.partial() : frame.age(effect)),
                        opacity(effect, frame.fresh(effect))))
                .toList();
        var prisons = frame.effects().stream().filter(effect -> effect.effect().effect() == MagicNetwork.Effect.WATER_CAGE).toList();
        if (!prisons.isEmpty()) SpellGeometry.submit(event.getSubmitNodeCollector(), event.getPoseStack(), PortalMaterials.WATER,
                (pose, vertices) -> {
                    for (Active effect : prisons) {
                        float elapsed = frame.age(effect);
                        draw(pose, new SpellSurfaces.Writer(pose, vertices, elapsed * .023f), effect.effect(),
                                frame.camera(), elapsed, 1, frame.clock(effect));
                    }
                });
        SpellMaterials.submit(event.getSubmitNodeCollector(), event.getPoseStack(), frame.camera(), surfaces);
        SpellDepth.submit(event.getSubmitNodeCollector(), event.getPoseStack(), frame.camera(), surfaces);
        KaguneVisuals.submit(event.getSubmitNodeCollector(), event.getPoseStack(), frame.camera(), surfaces);
        submitVeilFxEmission(event,frame);
    }

    /** Replay only named luminous portions of existing scene effects. Never emit the entire material batch. */
    private static void submitVeilFxEmission(SubmitCustomGeometryEvent event,Frame frame){
        if(!dev.maxmod.client.veilfx.VeilFxBloom.legacyRequested())return;
        var selected=frame.effects().stream().filter(a->switch(a.effect().effect()){
            case SPATIAL_FOLD,SPATIAL_ANCHOR,SPATIAL_SHEAR,SPATIAL_GATE,ROSE_AURA,HEIAN_AURA,QUINCY_ASCENSION,QUINCY_RISE,VOLLSTANDIG_WINGS,FROST_NOVA,FROST_WARD,GLACIAL_SURGE,WHITEOUT,ICE_LANCE,ICE_PIN,SPEEDSTER_ARC->true;
            case DIVERGENT_HIT->a.effect().scale()!=0;
            default->false;
        }).toList();
        if(selected.isEmpty()||!dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())return;
        for(Active active:selected){
            var material=switch(active.effect().effect()){
                case ROSE_AURA->PortalMaterials.auraEmission();
                case HEIAN_AURA->PortalMaterials.cursedEmission();
                case QUINCY_ASCENSION,QUINCY_RISE,VOLLSTANDIG_WINGS->PortalMaterials.crystalAuraEmission();
                case DIVERGENT_HIT,SPEEDSTER_ARC->PortalMaterials.contactEmission();
                case SPATIAL_FOLD,SPATIAL_ANCHOR,SPATIAL_SHEAR,SPATIAL_GATE->SpatialVisual.emission();
                case FROST_NOVA,FROST_WARD,GLACIAL_SURGE,WHITEOUT,ICE_LANCE,ICE_PIN->IceDisciplineVisual.emission();
                default->null;
            };
            if(material==null)continue;
            float elapsed=frame.age(active);
            float fade=opacity(active,frame.fresh(active));
            SpellGeometry.submitEmission(event.getSubmitNodeCollector(),event.getPoseStack(),material,(pose,vertices)->{
                var writer=new SpellSurfaces.Writer(pose,vertices,(elapsed%240)*.023f);
                writer.suppressPicking();
                draw(pose,writer,active.effect(),frame.camera(),elapsed,fade,frame.clock(active));
            });
        }
    }

    private static float opacity(Active effect, float elapsed) {
        return switch (effect.effect().effect()) {
            case SPATIAL_GATE,SUPER_PLANET, HEIAN_AURA -> 1;
            case METAL_SWORD -> effect.lifetime()==7?1-Mth.clamp((elapsed-4)/3,0,1):1-Mth.clamp(elapsed/3,0,1);
            case FULLBRING_BLADE_PROJECTILE, FULLBRING_GUARD, FULLBRING_GOLD, FULLBRING_CROSS_FLIGHT, FULLBRING_CROSS_CHARGE,
                    FULLBRING_GOLD_CHARGE -> 1;
            case PURPLE_FLIGHT -> 1-Mth.clamp((elapsed-2)/3,0,1);
            case BLOOD_RESONANCE -> effect.effect().scale()>=0?1:1-Mth.clamp((elapsed-8)/4,0,1);
            case CRIMSON_RESTRAINT -> 1-Mth.clamp((elapsed-5)/6,0,1);
            case ZOLTRAAK_BOLT -> effect.effect().scale()<0?1-Mth.clamp((elapsed-8)/5,0,1):1-Mth.clamp((elapsed-1)/4,0,1);
            case KI_CHARGE -> 1-Mth.clamp((elapsed-3)/4,0,1);
            case ROSE_AURA -> 1-Mth.clamp((elapsed-8)/4,0,1);
            case DODGE_CURSED_AURA -> Math.abs(effect.effect().scale())<.75f?1-Mth.clamp(elapsed/8,0,1):1-Mth.clamp((elapsed-10)/8,0,1);
            case DRAGON_SUMMON -> 1-Mth.clamp((elapsed-7)/3,0,1);
            case DRAGON_WISH -> 1-Mth.clamp((elapsed-24)/10,0,1);
            case CENTIPEDE_NEST_RIBS -> 1 - Mth.clamp((elapsed - 20) / 8, 0, 1);
            case GETSUGA_WAVE -> 1 - Mth.clamp((elapsed - (effect.effect().scale() >= 1000 ? 24 : 14)) / (effect.effect().scale() >= 1000 ? 10f : 9f), 0, 1);
            case DOMAIN_GATHER -> 1-Mth.clamp((float)(elapsed/dev.maxmod.ShrineVisualStage.gatherVisibleTicks(effect.lifetime(),effect.effect().scale())),0,1);
            case CLOSED_DOMAIN -> effect.effect().end().y < effect.effect().start().y
                    ? 1 - Mth.clamp(elapsed / effect.lifetime(), 0, 1) : 1;
            case SUSANOO -> effect.lifetime()==12?1-Mth.clamp(elapsed/12,0,1):1;
            case QUINCY_ASCENSION -> 1;
            case CERO_DOBLE -> effect.effect().scale() == 0 ? 1 - Mth.clamp(elapsed / effect.lifetime(), 0, 1)
                    : 1 - Mth.clamp((elapsed - 2) / 2, 0, 1);
            case TIDE_BODY -> 1 - Mth.clamp((elapsed - 6) / 8, 0, 1);
            case FUGA_CHARGE, HEIAN_FURNACE_CHARGE -> 1 - Mth.clamp((elapsed - 4) / 6, 0, 1);
            case FIRE_BODY, INFERNAL_BODY, BLACK_BURN -> 1 - Mth.clamp((elapsed - 6) / 8, 0, 1);
            case BLACK_FLAME_FIELD -> Math.min(Math.clamp((elapsed + 1) / 4, 0, 1),
                    Math.clamp((effect.lifetime() - elapsed) / 12, 0, 1));
            case FIRE_CRESCENT -> 1 - Mth.clamp(elapsed - 1, 0, 1);
            case FIRE_AVATAR_RISE -> Math.min(Math.clamp((elapsed + 1) / 8, 0, 1),
                    Math.clamp((effect.lifetime() - elapsed) / 18, 0, 1));
            default -> 1 - Mth.clamp(elapsed / effect.lifetime(), 0, 1);
        };
    }

    public static float dobleYaw(int entityId, float fallback) {
        Vec3 left = null, right = null;
        for (Active active : EFFECTS) {
            var visual = active.effect();
            if (visual.source() != entityId || visual.effect() != MagicNetwork.Effect.CERO_DOBLE) continue;
            if (visual.scale() > 0) right = visual.start();
            if (visual.scale() < 0) left = visual.start();
        }
        if (left == null || right == null) return fallback;
        Vec3 axis = right.subtract(left);
        return (float) Math.toDegrees(Math.atan2(axis.z, axis.x));
    }

    private static void cajaSeal(PoseStack.Pose pose, SpellSurfaces.Writer out, MagicNetwork.Visual visual,
                                 Vec3 start, Vec3 end, float time, float fade) {
        if(visual.origin()==MagicNetwork.VisualOrigin.CAJA_SUPREME){supremeCaja(pose,out,visual,start,end,time,fade,false);return;}
        var ink = dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_VASTO_INK;
        var seam = dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_VASTO_FLOW;
        Vec3 x = new Vec3(1, 0, 0);
        Vec3 z = new Vec3(0, 0, 1);
        double half = Math.max(.5, visual.scale());
        double height = Math.max(half, (end.y - start.y) * .52);
        Vec3 center = start.add(0, height, 0);
        float closing = Mth.clamp(time / 11, 0, 1);
        double rim = half * (1.36 - .34 * closing);
        VeilFxNativeDraw.draw(out, visual, center, x, Y, z, time,
                new dev.maxmod.client.veilfx.VeilFxGraph.Renderer[]{ink, seam}, layers -> {
            if ((layers & 1) != 0) {
                out.pickPrimitive(ink);
                for (Vec3 normal : new Vec3[]{x, z}) {
                    Vec3 across = Y.cross(normal);
                    for (int sign : new int[]{-1, 1}) for (int row = 0; row < 3; row++) {
                        float slide = Mth.clamp((closing * 1.35f - row * .14f), 0, 1);
                        double offset = normal == x ? 1 : -1;
                        Vec3 slice = center.add(normal.scale(sign * (rim + half * .4 * (1 - slide))))
                                .add(across.scale(offset * half * (1 - slide))).add(0, height * (row - 1) * .65, 0);
                        boneBox(pose, out, slice, across, Y, normal, rim * .98, height * .319,
                                half * .047, shade(row == 1 ? 0x23112c : 0x321838, fade * (.30f + .62f * slide)));
                    }
                }
                double cap = height + half * (1 - closing);
                boneBox(pose, out, center.add(0, cap, 0), x, Y, z, rim, half * .055, rim,
                        shade(0x291631, fade * closing));
            }
            if ((layers & 2) == 0) return;
            out.pickPrimitive(seam);
            for (int i = 0; i < 4; i++) {
                Vec3 a = center.add((i == 0 || i == 3 ? -1 : 1) * rim, -height, (i < 2 ? -1 : 1) * rim);
                int color = shade(0xe78fca, fade * (.62f + .32f * closing));
                tubeStroke(pose, out, a, a.add(0, height * (1 + closing), 0), half * .037, half * .025, color);
                Vec3 b = center.add((i < 2 ? -1 : 1) * rim, height * (1.05 - closing), (i % 2 == 0 ? -1 : 1) * rim);
                tubeStroke(pose, out, b, center.add(0, height * .27 * (1 - closing), 0), half * .018,
                        half * .007, shade(0xab73e9, fade * (1 - closing) * .78f));
            }
        });
    }

    /** Six-sided spatial seal with separately animated structural walls and luminous locking ribs. */
    private static void supremeCaja(PoseStack.Pose pose,SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 start,Vec3 end,float age,float fade,boolean emission){
        var ink=dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_VASTO_INK;
        var seam=dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_VASTO_FLOW;
        Vec3 x=new Vec3(1,0,0),z=new Vec3(0,0,1);
        double half=Math.max(.5,visual.scale()),h=Math.max(half,(end.y-start.y)*.55);
        Vec3 center=start.add(0,h,0);
        double p=Math.clamp(age/11,0,1),closed=p*p*(3-2*p),r=half*(1.65-.62*closed);
        VeilFxNativeDraw.draw(out,visual,center,x,Y,z,age,new dev.maxmod.client.veilfx.VeilFxGraph.Renderer[]{ink,seam},mask->{
            if((mask&1)!=0&&!emission){
                out.pickPrimitive(ink);
                for(Vec3 normal:new Vec3[]{x,z})for(int sign:new int[]{-1,1}){
                    Vec3 across=Y.cross(normal);
                    for(int row=0;row<4;row++){
                        double slide=Math.clamp(closed*1.45-row*.14,0,1);
                        Vec3 at=center.add(normal.scale(sign*(r+half*.60*(1-slide)))).add(across.scale((row%2==0?1:-1)*half*.52*(1-slide))).add(0,h*(row-1.5)*.50,0);
                        boneBox(pose,out,at,across,Y,normal,r*.98,h*.246,half*.065,shade(row%2==0?0x130817:0x290a20,fade*(float)(.38+.57*slide)));
                    }
                }
                for(int sign:new int[]{-1,1})boneBox(pose,out,center.add(0,sign*(h+half*.55*(1-closed)),0),x,Y,z,r,half*.065,r,shade(0x1b0920,fade*(float)closed));
            }
            if((mask&2)==0)return;
            out.pickPrimitive(seam);
            int color=shade(0xff5178,fade*(float)(.60+.35*closed));
            for(int sx:new int[]{-1,1})for(int sz:new int[]{-1,1}){
                Vec3 a=center.add(sx*r,-h,sz*r),b=a.add(0,h*2,0);
                tubeStroke(pose,out,a,b,half*.036,half*.025,color);
                for(int sy:new int[]{-1,1}){
                    Vec3 corner=center.add(sx*r,sy*h,sz*r);
                    tubeStroke(pose,out,corner,center.add(-sx*r,sy*h,sz*r),half*.026,half*.026,color);
                    tubeStroke(pose,out,corner,center.add(sx*r,sy*h,-sz*r),half*.026,half*.026,color);
                }
            }
            for(Vec3 normal:new Vec3[]{x,z})for(int sign:new int[]{-1,1}){
                Vec3 across=Y.cross(normal);
                Vec3 c=center.add(normal.scale(sign*(r+.012)));
                double reach=r*(.55+.35*closed);
                Vec3[] diamond={c.add(0,h*.74,0),c.add(across.scale(reach)),c.add(0,-h*.74,0),c.subtract(across.scale(reach))};
                for(int i=0;i<4;i++)tubeStroke(pose,out,diamond[i],diamond[(i+1)%4],half*.021,half*.021,shade(0xfac0d2,fade*(float)closed));
            }
        });
    }

    static float hierroAge(int entityId,long now,float partialTick){
        for(Active active:EFFECTS){var v=active.effect();if(v.source()==entityId&&v.effect()==MagicNetwork.Effect.HOLLOW_WARD&&v.scale()>0)
            return Math.clamp((now-active.startedAt()+partialTick)/Math.max(1,active.lifetime()),0,1)*110;}
        return 0;
    }

    static float hierro(int entityId, long now, float partialTick) {
        for (Active active : EFFECTS) {
            var visual = active.effect();
            if (visual.source() != entityId || visual.effect() != MagicNetwork.Effect.HOLLOW_WARD || visual.scale() <= 0) continue;
            float age = now - active.startedAt() + partialTick;
            return Math.clamp(Math.min((age + 1) / 5, (active.lifetime() - age) / 8), 0, 1);
        }
        return 0;
    }

    static boolean hollowDiscoveryMask(int entityId, long now) {
        for (Active active : EFFECTS) {
            var visual = active.effect();
            long age = now - active.startedAt();
            if (visual.source() == entityId && visual.effect() == MagicNetwork.Effect.HOLLOW_ENTRY
                    && visual.scale() >= 2 && age >= 14 && age <= 31) return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void cameraImpact(ViewportEvent.ComputeCameraAngles event) {
        Minecraft game = Minecraft.getInstance();
        var cameraSubject = event.getCamera().entity();
        boolean reverse = cameraSubject instanceof net.minecraft.world.entity.LivingEntity living
                && living.hasEffect(MaxMod.REVERSED_GRAVITY);
        Vec3 axis = cameraSubject instanceof dev.maxmod.RotatedGravity gravity ? gravity.veilBound$gravityAxis() : null;
        if (axis != null) {
            float pitch = event.getPitch(), yaw = event.getYaw();
            Vec3 forward = dev.maxmod.RotatedGravity.toWorld(Vec3.directionFromRotation(pitch, yaw), axis);
            Vec3 up = dev.maxmod.RotatedGravity.toWorld(Vec3.directionFromRotation(pitch - 90, yaw), axis);
            double horizontal = Math.hypot(forward.x, forward.z);
            if (horizontal < .00001) {
                Vec3 right = forward.cross(up);
                yaw = (float) Math.toDegrees(Math.atan2(-right.z, -right.x));
            } else yaw = (float) Math.toDegrees(Math.atan2(-forward.x, forward.z));
            pitch = (float) Math.toDegrees(Math.atan2(-forward.y, horizontal));
            Vec3 right = Vec3.directionFromRotation(0, yaw).cross(Y);
            Vec3 unrolledUp = Vec3.directionFromRotation(pitch - 90, yaw);
            event.setYaw(yaw);
            event.setPitch(pitch);
            event.setRoll(event.getRoll() + (float) Math.toDegrees(Math.atan2(up.dot(right), up.dot(unrolledUp))));
        } else if (reverse && game.options.getCameraType().isFirstPerson()) event.setRoll(event.getRoll() + 180);
        if (game.level == null || game.gui.screen() != null) return;
        double scale = game.options.screenEffectScale().get();
        if (scale <= 0) return;
        var cues=new java.util.ArrayList<dev.maxmod.client.veilfx.VeilFxCinematics.Cue>();
        if (game.player != null) {
            float trueAge=MagicClient.trueVastoEntryAge(game.player.getId(),game.level.getGameTime(),(float)event.getPartialTick());
            if(trueAge>=0){
                double surge=Math.max(0,1-Math.abs(trueAge-100)/16);
                cues.add(new dev.maxmod.client.veilfx.VeilFxCinematics.Cue(10,Math.sin(trueAge*.25)*.55*surge*scale,.75*Math.sin(trueAge*.37)*surge*scale,0,0));
            }
            long left = MagicClient.rebirthRemaining(game.player.getId(), game.level.getGameTime());
            if (left > 0) {
                double age = dev.maxmod.HollowRebirth.ENTRY_TICKS - left + event.getPartialTick();
                cues.add(new dev.maxmod.client.veilfx.VeilFxCinematics.Cue(10,Math.sin(age*1.5)*1.75*scale,
                        Math.sin(age*2.2)*(.5+2.6*age/dev.maxmod.HollowRebirth.ENTRY_TICKS)*scale,0,0));
            }
        }
        for (Active active : EFFECTS) {
            boolean gold = active.effect().effect() == MagicNetwork.Effect.FINAL_EXPLOSION_WAVE;
            if (active.effect().effect() != MagicNetwork.Effect.HOLLOW_PURPLE_IMPACT && !gold) continue;
            double age = game.level.getGameTime() - active.startedAt() + event.getPartialTick();
            int duration = gold ? 22 : active.effect().scale()<0 ? 7 : 13;
            if (age < 0 || age >= duration) continue;
            double distance = event.getCamera().position().distanceTo(active.effect().start());
            double falloff = Math.max(0, 1 - distance / (gold ? 38 : 26));
            if(cues.size()<dev.maxmod.client.veilfx.VeilFxCinematics.MAX_CUES)cues.add(new dev.maxmod.client.veilfx.VeilFxCinematics.Cue(10,0,
                    Math.sin(age*1.45)*(1-age/duration)*falloff*(gold?3.5:(active.effect().scale()<0?1.1:2.9)*dev.maxmod.CurseBalance.cameraMotion())*scale,0,0));
        }
        var mixed=dev.maxmod.client.veilfx.VeilFxCinematics.mix(cues,MatrixVfxScreen.controls());
        event.setPitch(event.getPitch()+(float)mixed.pitch());
        event.setRoll(event.getRoll()+(float)mixed.roll());
    }

    private static void draw(PoseStack.Pose pose, SpellSurfaces.Writer out, MagicNetwork.Visual visual,
                             Vec3 camera, float time, float fade, long tick) {
        Vec3 start = visual.start().subtract(camera);
        Vec3 end = visual.end().subtract(camera);
        Vec3 forward = end.subtract(start).normalize();
        Vec3 side = Y.cross(forward).normalize();
        if (side.lengthSqr() < 0.1) side = new Vec3(1, 0, 0);
        Vec3 up = forward.cross(side).normalize();
        float support=AnimeArtVisuals.supportWeight(visual,start,end,time,fade);
        if(support<=.002f)return;
        out.opacityScale(support);
        out.moveStyle(visual,start);
        var phase=dev.maxmod.client.veilfx.VeilFxPhaseProjects.visualPhase(visual);
        var spatial=dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_SPATIAL;
        var detail=dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL;
        if(visual.effect()==MagicNetwork.Effect.CLOSED_DOMAIN){
            VeilFxNativeDraw.pass(out,visual,start,end,time,spatial,()->drawSpatial(pose,out,visual,camera,time,fade,tick,7));
        }else if(dev.maxmod.client.veilfx.VeilFxNativeImpactLayers.splitSpatial(phase)){
            var core=dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE;
            var accent=dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT;
            VeilFxNativeDraw.draw(out,visual,start,side,up,forward,time,new dev.maxmod.client.veilfx.VeilFxGraph.Renderer[]{spatial,core,detail,accent},mask->drawSpatial(pose,out,visual,camera,time,fade,tick,dev.maxmod.client.veilfx.VeilFxNativeImpactLayers.splitMask(mask)));
        }else if(dev.maxmod.client.veilfx.VeilFxNativeImpactLayers.supports(phase,detail)){
            VeilFxNativeDraw.draw(out,visual,start,side,up,forward,time,new dev.maxmod.client.veilfx.VeilFxGraph.Renderer[]{spatial,detail},mask->drawSpatial(pose,out,visual,camera,time,fade,tick,mask));
        }else VeilFxNativeDraw.pass(out,visual,start,end,time,spatial,()->drawSpatial(pose,out,visual,camera,time,fade,tick,7));
    }
    private static void drawSpatial(PoseStack.Pose pose,SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 camera,float time,float fade,long tick,int mask){
        Vec3 start=visual.start().subtract(camera),end=visual.end().subtract(camera),forward=end.subtract(start).normalize(),side=Y.cross(forward).normalize();if(side.lengthSqr()<.1)side=new Vec3(1,0,0);Vec3 up=forward.cross(side).normalize();
        switch (visual.effect()) {
            case WIND_UPDRAFT, JET_STREAM_END, STEAM_CLOUD, STEAM_PRESSURE, OCEANIC_PATH, TIDE_TRANSITION -> { }
            case METAL_SWORD -> {
                Vec3 tip = end.add(forward.scale(.16 * visual.scale()));
                Vec3 shoulder = start.lerp(end, .78);
                for (Vec3 face : List.of(side, up)) {
                    strand(pose, out, start, shoulder, face, .08 * visual.scale(), .072 * visual.scale(), shade(0x9faebc, fade));
                    strand(pose, out, shoulder, tip, face, .072 * visual.scale(), 0, shade(0xe3f1fb, fade));
                }
                tubeStroke(pose, out, start.subtract(forward.scale(.23)), start, .044, .044, shade(0x454953, fade));
                tubeStroke(pose, out, start.subtract(side.scale(.19)), start.add(side.scale(.19)), .035, .035, shade(0x788695, fade));
                tubeStroke(pose, out, start.add(side.scale(.012)), tip, .012, .003, shade(0xf2fcff, fade));
            }
            case WATER_DRAW, TIDAL_WALL, STEAM -> { } // Rendered by the water and steam materials.
            case SPEEDSTER_ARC -> {
                int color=dev.maxmod.FormColors.speedRgb(Math.round(visual.scale())-1);
                double length=start.distanceTo(end);
                arcBolt(pose,out,start,end,time,Math.min(.55,length*.16),.045,color,fade);
                if(length>.75){Vec3 middle=start.lerp(end,.56);arcBolt(pose,out,middle,end.add(side.scale(.22)),time+4,.16,.019,color,fade*.7f);}
            }
            case LIGHTNING_CLOAK_TRAIL -> {
                double profile = visual.scale();
                Vec3 travel = end.subtract(start);
                if (travel.horizontalDistanceSqr() < .04) break;
                Vec3 across = travel.cross(Y).normalize();
                for (int branch = -1; branch <= 1; branch++) {
                    Vec3 ankle = start.add(across.scale(branch * .29)).add(0, -.62, 0);
                    Vec3 kink = ankle.add(travel.scale(.45)).add(0, .16, 0);
                    Vec3 tip = ankle.add(travel.scale(1 + Math.abs(branch) * .22)).add(0, -.06, 0);
                    arcBolt(pose, out, ankle, kink, time + branch * 7, .068, .020 * profile, 0x62baff, fade);
                    arcBolt(pose, out, kink, tip, time + branch * 11, .11, .013 * profile, 0xc9f2ff, fade * .8f);
                }
            }
            case THUNDER_RISE -> {
                double scale = visual.scale();
                if (time < 12) for (int branch = 0; branch < 8; branch++) {
                    double angle = branch * Math.TAU / 8 + time * .13;
                    double extent = (2.1 - time * .13) * scale;
                    Vec3 approach = start.add(Math.cos(angle) * extent, .2 * scale, Math.sin(angle) * extent);
                    arcBolt(pose, out, approach, end, time + branch * 4, .18 * scale, .036 * scale, 0x76caff, fade);
                }
                if (time >= 8 && time < 17) arcBolt(pose, out, end.add(0, 5 * scale, 0), end,
                        time, .52 * scale, .14 * scale, 0x6db8ff, fade);
                if (time >= 14) ring(pose, out, end, new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y,
                        (.1 + (time - 14) * .24) * scale, shade(0xa0deff, fade));
            }
            case SPATIAL_FOLD,SPATIAL_ANCHOR,SPATIAL_SHEAR,SPATIAL_GATE -> SpatialVisual.draw(out,visual,start,end,time,fade,mask);
            case HR_PRESSURE,HR_STEP,HR_BRACE,HR_SHOCKWAVE,HR_RISING,HR_CANNON,HR_COUNTER,HR_FLASH,HR_METEOR_DIVE,HR_METEOR_IMPACT,HR_WALL,HR_RUPTURE,HR_LIMIT,HR_ABSOLUTE_RISE,HR_ABSOLUTE_STEP -> HeavenlyAirVisual.draw(out,visual,start,end,time,fade,mask);
            case WIND_GUST, WIND_FUNNEL, WIND_BARRIER, WIND_STEP, WIND_HEAD, MEGA_WIND_CHARGE, WIND_PRESSURE_SPHERE, JET_STREAM_CURRENT ->
                    wind(pose, out, visual, start, end, forward, side, up, time, fade, tick,mask);
            case LEGENDARY_RISE, INSTINCT_RISE -> ascended(pose, out, visual, start, time, fade);
            case LEGENDARY_AURA, INSTINCT_AURA -> { } // Hybrid art pass owns sustained auras.
            case ASCENDED_BREAK, TOUCH_BLAST, VAMPIRE_AWAKEN -> {
                boolean green = visual.effect() == MagicNetwork.Effect.ASCENDED_BREAK && visual.scale() > 0;
                boolean blast = visual.effect() == MagicNetwork.Effect.TOUCH_BLAST;
                int shadow = green ? 0x519e1d : blast ? 0x9a235c : 0x48649a;
                int light = green ? 0xf5ff92 : blast ? 0xffce8d : 0xe7faff;
                float radius = (float) Math.min(1, time / 10) * (blast ? visual.scale() : 3 * Math.abs(visual.scale()));
                if (visual.effect() != MagicNetwork.Effect.ASCENDED_BREAK || green)
                    rayBurst(pose, out, start.add(0, .45, 0), time, radius, 25, shadow, light, fade);
                else ring(pose, out, start.add(0,.6,0), new Vec3(1,0,0), new Vec3(0,0,1), Y, radius*.8, shade(light,fade*.5f));
                ring(pose, out, start, new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y, radius, shade(light, fade));
            }
            case INSTINCT_STEP -> flash(pose, out, start, end, forward, side, time, fade, false);
            case INSTINCT_DODGE -> {
                Vec3 lean = side.scale(Math.signum(visual.scale()) * .75);
                for (int i = 0; i < 7; i++) {
                    Vec3 at = start.add(0, i * .14 - .42, 0);
                    tubeStroke(pose, out, at.subtract(lean), at.add(lean), .026, 0, shade(0xb7dfff, fade * .68f));
                }
            }
            case VAMPIRE_DRAIN -> {
                tubeStroke(pose, out, end, start, .06, .025, shade(0x9c113c, fade));
                for (int i = 0; i < 5; i++) {
                    float t = Mth.frac(time * .14f + i / 5f);
                    energyOrb(pose, out, end.lerp(start, t), .06, time, 0x7c0b37, 0xff7b86, fade);
                }
            }
            case VAMPIRE_ICE -> {
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.TAU / 6;
                    Vec3 offset = new Vec3(Math.cos(a) * .36, 0, Math.sin(a) * .36);
                    Vec3 base = start.add(offset).add(0, -visual.scale() * .43, 0);
                    tubeStroke(pose, out, base, base.add(offset.scale(.26)).add(0, visual.scale() * (i % 2 == 0 ? 1.04 : .86), 0),
                            .17, .035, shade(i % 2 == 0 ? 0x85dbf7 : 0xc8f7ff, .24f + fade * .43f));
                }
            }
            case VAMPIRE_BAT -> bat(pose, out, start.add(0, .25, 0), side, forward, tick + Mth.frac(time));
            case VAMPIRE_BAT_END, SHADOW_SHOW, SHADOW_HIDE -> { }
            case TRANSMISSION_ECHO -> {
                float flicker = (float) (.48 + .34 * Math.sin(time * 4.2) + .18 * Math.sin(time * 10.1));
                transmissionEcho(pose, out, start, side, forward, visual.scale(), shade(0x211b2c, fade * flicker));
                transmissionEcho(pose, out, start.add(side.scale(.055 * Math.sin(time * 2.5))), side, forward,
                        visual.scale(), shade(0xffedbf, fade * (1 - flicker) * .68f));
            }
            case FIREBALL_SHELL -> {
                Vec3 head = start.lerp(end, Math.min(time, 1));
                boolean black = visual.scale() < 0;
                double size = Math.max(.4, Math.abs(visual.scale()));
                if((mask&1)!=0){pickCore(out);solidOrb(pose,out,head,.24*size,false,shade(black?0xad61ff:0xff6b20,fade));}
                if((mask&2)!=0){pickDetail(out);solidOrb(pose,out,head,.14*size,false,shade(black?0x1a0d24:0xffe39a,fade));}
            }
            case INFERNAL_BODY -> {
                var level = Minecraft.getInstance().level;
                if (level != null && level.getEntity(visual.source()) instanceof net.minecraft.world.entity.player.Player) break;
                double height = start.distanceTo(end);
                boolean black = visual.scale() < 0;
                int core = black ? 0xad58ff : 0xffac49;
                for (int i = 0; i < 9; i++) {
                    double angle = i * Math.TAU / 9 + time * .04;
                    double radius = .215 * height / 1.8;
                    Vec3 root = end.add(Math.cos(angle) * radius, -.09, Math.sin(angle) * radius);
                    Vec3 tip = root.add(Math.cos(angle) * .16, .23 + .09 * Math.sin(time * .53 + i), Math.sin(angle) * .16);
                    tubeStroke(pose, out, root, tip, .099, .007, shade(black ? 0x211127 : 0xee5228, fade));
                    tubeStroke(pose, out, root, tip, .055, .004, shade(core, fade));
                }
                if (black) {
                    Vec3 chest = start.lerp(end, .66);
                    solidOrb(pose, out, chest, .14 * height / 1.8, false, shade(0x1b0928, fade));
                    ring(pose, out, chest, new Vec3(1, 0, 0), Y, new Vec3(0, 0, 1),
                            .20 * height / 1.8, shade(core, fade * .85f));
                }
            }
            case AFTERSTEP_MARK -> silhouette(pose, out, start, side, forward, shade(0xbda9fe, .62f * fade));
            case SONIDO -> sonidoPath(pose, out, start, end, forward, side, time, fade, Math.round(visual.scale()), mask);
            case FLASH -> {
                boolean bankai = visual.scale() < 0;
                if (visual.scale() == -2) {
                    for (int lane = 0; lane < 7; lane++) {
                        Vec3 offset = side.scale((lane - 3) * .095).add(0, .44 + lane * .16, 0);
                        Vec3 tip = start.lerp(end, .62 + lane * .055).add(offset);
                        Vec3 tail = start.add(offset).add(forward.scale(time * .09));
                        strand(pose, out, tail, tip, Y, .08, 0, shade(0x100e18, .86f * fade));
                        strand(pose, out, tail.add(0, .025, 0), tip.add(0, .027, 0), Y, .017, 0,
                                shade(0xc9cede, .65f * fade));
                    }
                } else {
                    flash(pose, out, start, end, forward, side, time, fade, bankai);
                    flashStepPressure(pose, out, start, end, forward, side, time, fade, bankai);
                }
            }
            case CERO, CERO_DOBLE, KI_BEAM, SWEEP_BEAM -> {
                if(visual.effect()==MagicNetwork.Effect.CERO&&visual.origin().transformedPointBlank())
                    VastoCeroVisual.pointBlank(out,visual,start,end,forward,side,up,time,false);
                else if(visual.effect()==MagicNetwork.Effect.CERO_DOBLE&&visual.origin().transformedDoble())
                    transformedDoble(pose,out,visual,start,end,forward,side,up,time,fade,mask);
                else cero(pose,out,start,end,forward,side,up,time,fade,visual.effect(),visual.scale(),mask);
            }
            case GRAN_CERO -> {
                if(visual.origin().transformedGran()) transformedGranCone(pose,out,start,end,forward,side,up,time,fade,visual.scale(),visual.origin()!=MagicNetwork.VisualOrigin.GRAN_INCOMPLETE,visual.origin()==MagicNetwork.VisualOrigin.GRAN_SUPREME,mask);
                else granCone(pose, out, start, end, forward, side, up, time, fade, visual.scale());
            }
            case KI_BLAST -> {
                Vec3 at = start.lerp(end, Math.clamp(time * .23, 0, 1));
                if((mask&1)!=0){pickCore(out);energyOrb(pose,out,at,.24,time,0x358efb,0xe7ffff,.7f);}
                if((mask&2)!=0){pickDetail(out);solidOrb(pose,out,at,.117,false,0xfff8ffff);}
            }
            case BALA -> {
                Vec3 at = start.lerp(end, visual.source() == -1 ? Mth.clamp(time / 4, 0, 1)
                        : Mth.clamp((1 - fade) * 8, 0, 1));
                double radius = visual.scale() <= 0 ? .23 : visual.scale();
                boolean storm=visual.origin()==MagicNetwork.VisualOrigin.BALA_STORM;
                boolean primal = storm||visual.origin() == MagicNetwork.VisualOrigin.BALA_REBIRTH;
                boolean transformed = primal || visual.origin() == MagicNetwork.VisualOrigin.BALA_INCOMPLETE;
                if((mask&1)!=0){pickCore(out);solidOrb(pose,out,at,radius*.63,false,transformed?0xffffa0a7:0xffff323e);}
                if((mask&2)!=0){
                    pickDetail(out);
                    solidOrb(pose,out,at,radius,true,storm?0xe0190612:transformed?0xcd240917:0xbae81437);
                    if(transformed) {
                        for(int band=0;band<(storm?7:primal?5:3);band++){
                            Vec3 previous=null;
                            for(int j=0;j<=16;j++){
                                double t=j/16d, latitude=(t-.5)*Math.PI;
                                double angle=band*Math.TAU/(storm?7:primal?5:3)+t*Math.TAU*(storm?2.25:1.5)-time*.31;
                                Vec3 radial=side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                                Vec3 point=at.add(forward.scale(Math.sin(latitude)*radius))
                                        .add(radial.scale(Math.cos(latitude)*radius*1.05));
                                if(previous!=null)tubeStroke(pose,out,previous,point,radius*.045,radius*.035,
                                        shade(primal?0xff617b:0xba244c,fade));
                                previous=point;
                            }
                        }
                    }
                }
                if((mask&4)!=0){
                    pickAccent(out);
                    tubeStroke(pose,out,at.subtract(forward.scale(radius*(transformed?5.4:2.9))),at,radius*.045,radius*.25,shade(0xff4254,fade));
                    if(transformed)for(int i=0;i<(primal?5:3);i++){
                        double angle=i*2.399963-time*.25;
                        Vec3 radial=side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                        Vec3 root=at.add(radial.scale(radius*.9));
                        Vec3 tip=root.subtract(forward.scale(radius*(3+i*.35))).add(radial.scale(radius*.55));
                        tubeStroke(pose,out,tip,root,radius*.014,radius*.055,shade(0x9d1741,fade));
                    }
                }
            }
            case CERO_CHARGE -> ceroCoil(pose,out,start,start.distanceTo(end),time,fade,false,visual.scale(),visual.origin(),mask);
            case GRAN_CHARGE -> granGather(pose,out,start,start.distanceTo(end),time,visual.scale(),visual.origin(),mask);
            case KI_CHARGE -> {
                double radius=Math.max(.07,start.distanceTo(end));
                if((mask&1)!=0){pickCore(out);solidOrb(pose,out,start,radius*(.28+.04*Math.sin(time*.62)),false,shade(0xe7faff,fade));}
                if((mask&2)!=0){
                    pickDetail(out);
                    for(int stream=0;stream<6;stream++){
                        double theta=stream*Math.TAU/6-time*.18;
                        Vec3 prior=null;
                        for(int j=0;j<=14;j++){
                            double t=j/14d,r=radius*(1.12-.88*t),a=theta+t*2.2;
                            Vec3 next=start.add(side.scale(Math.cos(a)*r)).add(up.scale(Math.sin(a)*r)).add(forward.scale(radius*.34*Math.sin(theta+t*3)));
                            if(prior!=null)tubeStroke(pose,out,prior,next,radius*.019,radius*.012,shade(0x8cddff,fade*(float)Math.sin(Math.PI*t)));
                            prior=next;
                        }
                    }
                }
            }
            case DISK_CHARGE, KI_DISK -> disc(pose,out,AnimeArtVisuals.diskCenter(visual.effect(),start,end,fade),
                    Math.max(.23,visual.scale()),time,mask);
            case BLOOD_BEAM -> blood(pose, out, start, end, forward, side, up, time, fade);
            case LASH -> {
                if(visual.scale()<0){
                    var game=Minecraft.getInstance();
                    // The third-person model already animates the actual attached appendage.
                    if(game.player==null||visual.source()!=game.player.getId()||!game.options.getCameraType().isFirstPerson())break;
                    double extension=Math.sin(Math.PI*Math.clamp((time+1)/12,0,1));
                    Vec3 tip=start.lerp(end,extension),previous=start;
                    for(int i=1;i<=18;i++){
                        double t=i/18d;
                        Vec3 next=start.lerp(tip,t).add(side.scale(Math.sin(t*Math.PI)*.7)).add(0,Math.sin(t*Math.PI)*.75,0);
                        double r=.17*(1-t)+.035;
                        tubeStroke(pose,out,previous,next,r+.015,r,shade(0x74152e,fade));
                        tubeStroke(pose,out,previous.add(0,r*.45,0),next.add(0,r*.45,0),r*.30,r*.18,shade(0xd83d60,fade));
                        previous=next;
                    }
                }else{
                    Vec3 tip=start.lerp(end,Math.min(1,time/2.5));
                    strand(pose,out,start,tip,side,.035,.01,shade(0xe5fbff,fade));
                    strand(pose,out,start,tip,up,.11,.01,shade(0x3896e2,fade));
                }
            }
            case MUGETSU -> {
                mugetsuWave(pose, out, start, end, side, up, time, visual.scale());
            }
            case SPIRIT_ORB -> {
                double radius = start.distanceTo(end);
                if((mask&1)!=0){pickCore(out);energyOrb(pose,out,start,radius,time,0x289dff,0xb5edff,.76f);}
                if((mask&2)!=0){pickDetail(out);solidOrb(pose,out,start,radius*.42,false,0xffffffff);}
            }
            case MUGETSU_CHARGE -> { /* body-anchored Mugetsu shader fire is rendered by ZangetsuWrapLayer */ }
            case HOLLOW_SLASH, HOLLOW_SLASH_LEFT -> hollowSlash(pose, out, start, forward, side, up, time, fade,
                    visual.effect() == MagicNetwork.Effect.HOLLOW_SLASH_LEFT);
            case BLACK_WHIP -> {
                if((mask&2)!=0){pickDetail(out);ring(pose,out,end,side,up,forward,.14,shade(0x53ffc0,fade*.82f));}
                if((mask&1)!=0)pickCore(out);
                for (int i = 0; (mask&1)!=0&&i < 5; i++) {
                    Vec3 prior = start;
                    for (int j = 1; j <= 18; j++) {
                        double t = j / 18.0;
                        double turn = t * (8.5 + i * 2.4) + i * 2.1 - time * .21;
                        double slack = Math.sin(t * Math.PI) * (.19 + i * .056);
                        Vec3 next = start.lerp(end, t).add(side.scale(Math.cos(turn) * slack))
                                .add(up.scale(Math.sin(turn) * slack));
                        double width = .037 * (1 - t * .62);
                        tubeStroke(pose, out, prior, next, width * 2.3, width * 1.8, shade(0x071513, fade));
                        tubeStroke(pose, out, prior, next, width, width * .72,
                                shade(i % 2 == 0 ? 0x50ffad : 0x19ac7a, fade));
                        prior = next;
                    }
                }
            }
            case CENTIPEDE_SLAM -> centipedeSlam(pose, out, start, end, side, up, time, fade);
            case CENTIPEDE_ENTRY -> centipedeEntry(pose, out, start, time, fade);
            case SAIYAN_AURA, SAIYAN_CHARGE -> { } // Drawn by the layered flame material.
            case BLUE_ORB -> gravityOrb(pose, out, start, time, visual.scale());
            case DANKU_WALL -> barrier(pose, out, start, side, up, time,mask);
            case DRAGON_CHARGE -> {
                if((mask&1)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_SPATIAL);solidOrb(pose, out, start, visual.scale() * .36, true);}
                if((mask&2)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);ring(pose, out, start, side, up, forward, visual.scale(), 0xffffcb57);}
            }
            case DRAGON_STRIKE -> dragon(pose, out, start, end, forward, side, up, time, fade,mask);
            case FIST_PULSE -> {
                double radius = visual.scale() * (.35 + time * .11);
                ring(pose, out, start, side, up, forward, radius, shade(0x9cdfff, fade));
                ring(pose, out, start, forward, side, up, radius * .77, shade(0xf5fcff, fade));
            }
            case COMBAT_LAUNCH, COMBAT_SLAM -> {
                boolean launch=visual.effect()==MagicNetwork.Effect.COMBAT_LAUNCH;
                if(!launch&&visual.scale()<0){
                    double t=Math.clamp(time/10f,0,1),r=.35+3.2*t;
                    Vec3 axis=new Vec3(0,1,0),a=new Vec3(1,0,0),b=new Vec3(0,0,1);
                    ring(pose,out,start.add(0,.045,0),a,b,axis,r,shade(0xd7e6eb,fade));
                    ring(pose,out,start.add(0,.12,0),a,b,axis,r*.72,shade(0xbab6aa,fade*.7f));
                    for(int j=0;j<16;j++){double q=j*Math.TAU/16;Vec3 d=a.scale(Math.cos(q)).add(b.scale(Math.sin(q)));Vec3 p=start.add(d.scale(r*.66)),e=start.add(d.scale(r)).add(0,.08+.30*Math.sin(Math.PI*t),0);strand(pose,out,p,e,d,.055*fade,0,shade(0xd2c4aa,fade));}
                    break;
                }
                double t=Math.clamp(time/10f,0,1),radius=.20+t*(launch?.72:1.05);
                Vec3 axis=new Vec3(0,1,0),a=new Vec3(1,0,0),b=new Vec3(0,0,1);
                for(int j=0;j<3;j++){
                    Vec3 c=start.add(0,(launch?1:-1)*(.12+j*.26+t*.56),0);
                    ring(pose,out,c,a,b,axis,radius*(1-j*.18),shade(j==0?0xeaf8ff:0x8dcaff,fade*(.8f-j*.18f)));
                }
                for(int j=0;j<10;j++){
                    double angle=j*Math.TAU/10;Vec3 offset=a.scale(Math.cos(angle)).add(b.scale(Math.sin(angle)));
                    Vec3 from=start.add(offset.scale(radius*.55)),to=start.add(offset.scale(radius)).add(0,(launch?1:-1)*(.48+t*.7),0);
                    strand(pose,out,from,to,offset,.035*fade,0,shade(0xc5e8ff,fade*.8f));
                }
            }
            case DODGE_KAGUNE -> {
                double extension=Math.sin(Math.PI*Math.clamp((time+1)/11,0,1));
                Vec3 tip=start.lerp(end,extension),previous=start;
                for(int i=1;i<=24;i++){
                    double u=i/24d;
                    Vec3 next=start.lerp(tip,u).add(0,.6*Math.sin(Math.PI*u),0);
                    double r=.16*Math.pow(1-u,.7)+.018;
                    tubeStroke(pose,out,previous,next,r+.025,r,shade(0x591024,fade));
                    tubeStroke(pose,out,previous.add(0,r*.45,0),next.add(0,r*.45,0),r*.42,r*.26,shade(0xef3b68,fade));
                    previous=next;
                }
            }
            case DODGE_CURSED_AURA -> CursedAuraVisuals.draw(out,start,end,time,fade,visual.scale());
            case HEIAN_AURA -> CursedAuraVisuals.draw(out,start,end,time,fade*(visual.scale()>=2?1:Math.min(1,visual.scale()*1.8f)),-1,true,mask);
            case COMBAT_PURSUIT -> {
                double t=Math.clamp(time/7f,0,1);
                Vec3 travel=end.subtract(start);
                for(int j=0;j<9;j++){
                    double angle=j*Math.TAU/9;Vec3 d=side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                    Vec3 from=start.add(travel.scale(t*.55)).add(d.scale(.18+t*.16));
                    Vec3 to=start.add(travel.scale(Math.min(1,.35+t*.60))).add(d.scale(.08));
                    strand(pose,out,from,to,d,.027*fade,0,shade(0xc8e8ff,fade*.85f));
                }
            }
            case STYLE_SWORD_CONTACT -> {
                double radius=.58+time*.065;double angle=visual.scale()*.72;
                Vec3 axis=side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                Vec3 cross=forward.cross(axis).normalize();
                for(int i=0;i<22;i++){
                    double a=-1.15+i*2.3/22,b=-1.15+(i+1)*2.3/22;
                    Vec3 va=start.add(axis.scale(Math.cos(a)*radius)).add(cross.scale(Math.sin(a)*radius));
                    Vec3 vb=start.add(axis.scale(Math.cos(b)*radius)).add(cross.scale(Math.sin(b)*radius));
                    strand(pose,out,va,vb,forward,.055*fade,0,shade(0xe1f6ff,fade*.9f));
                    strand(pose,out,va.add(forward.scale(.04)),vb.add(forward.scale(.04)),forward,.019*fade,0,shade(0xffe7ae,fade));
                }
            }
            case STYLE_UNARMED_CONTACT -> {
                if(visual.scale()>=4){
                    // One localized, world-space ink accent; no full-screen flashes or hitstop.
                    double t=Math.clamp(time/7f,0,1),r=.35+1.65*t;
                    float f=(float)(1-t);
                    ring(pose,out,start,side,up,forward,r,shade(0xe8f1ff,f*.85f));
                    ring(pose,out,start.add(forward.scale(.12)),side,up,forward,r*.67,shade(0x8eaecb,f*.65f));
                    for(int i=0;i<12;i++){
                        double a=i*Math.TAU/12+.17;Vec3 d=side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                        Vec3 from=start.add(d.scale(r*.32)),to=start.add(d.scale(r*(1.06+.20*(i%3)))).add(forward.scale(.16+t*.42));
                        if(time<2)strand(pose,out,from,to,forward,.105*f,0,shade(0x161522,f*.88f));
                        strand(pose,out,from,to,forward,.034*f,0,shade(0xffffff,f*.9f));
                    }
                    break;
                }
                boolean finish=visual.scale()>=3;
                double r=(finish?.47:.25)*(.5+time*.15);
                for(int i=0;i<(finish?7:4);i++){
                    double a=i*Math.TAU/(finish?7:4)+visual.scale()*.6;
                    Vec3 d=side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                    strand(pose,out,start.add(d.scale(r*.18)),start.add(d.scale(r)),forward,
                            .024*(1+fade),0,shade(0xe5f3ff,fade*.82f));
                }
                if(finish)ring(pose,out,start,side,up,forward,r*1.55,shade(0xc6e6ff,fade*.42f));
            }
            case STYLE_GHOUL_CONTACT -> {
                int step=Math.clamp(Math.round(visual.scale())-1,0,3);
                boolean bite=step==3;
                double t=Math.clamp(time/(bite?11f:8f),0,1);
                double size=bite?.70:step==2?.62:.48;
                // Abstract crimson energy crescents: no wounds, blood or victim animation.
                int arcs=bite?2:step==2?3:2;
                for(int i=0;i<arcs;i++){
                    double sign=i%2==0?1:-1;
                    Vec3 axis=side.scale(Math.cos(step*.52)).add(up.scale(Math.sin(step*.52))).normalize();
                    Vec3 across=forward.cross(axis).normalize();
                    for(int j=0;j<18;j++){
                        double a=j/18.0,b=(j+1)/18.0;
                        double sweep=(bite?Math.PI*.85:Math.PI*.62);
                        double angle0=(a-.5)*sweep,angle1=(b-.5)*sweep;
                        double radius=size*(bite?1.08-.30*Math.min(1,t*3):.70+.68*t);
                        double offset=(i/2)*.12;
                        Vec3 from=start.add(axis.scale(Math.sin(angle0)*radius)).add(across.scale(sign*Math.cos(angle0)*radius+offset));
                        Vec3 to=start.add(axis.scale(Math.sin(angle1)*radius)).add(across.scale(sign*Math.cos(angle1)*radius+offset));
                        double w=.08*Math.pow(Math.sin(Math.PI*(a+b)*.5),.65);
                        strand(pose,out,from,to,forward,w,w*.94,shade(0x220713,fade*.85f));
                        strand(pose,out,from,to,forward,w*.33,w*.30,shade(0xff597b,fade));
                    }
                }
                if(step>=2)ring(pose,out,start,side,up,forward,size*(.45+1.0*t),shade(0xffa4b1,fade*.38f));
            }
            case STYLE_CURSED_CONTACT -> {
                int step=Math.clamp(Math.round(visual.scale())-1,0,4);
                double t=Math.clamp(time/(step==4?12f:7f),0,1);
                double expand=1-Math.pow(1-t,3);
                double size=(step==4?.95:step==3?.69:step==2?.48:step==1?.59:.39);
                // Dense dark silhouette with an emissive blue inner stroke.
                int spokes=step==4?13:7;
                for(int i=0;i<spokes;i++){
                    double a=i*Math.TAU/spokes+step*.78+Math.sin(i*2.7)*.16;
                    Vec3 radial=side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                    Vec3 tangent=side.scale(-Math.sin(a)).add(up.scale(Math.cos(a)));
                    double r=size*(.25+.85*expand)*(.82+.2*Math.sin(i*3.7));
                    Vec3 from=start.add(radial.scale(r*.11));
                    Vec3 bend=start.add(radial.scale(r*.62)).add(tangent.scale(r*.12));
                    Vec3 tip=start.add(radial.scale(r)).add(forward.scale(.18*r));
                    double width=size*(.14-.07*t);
                    strand(pose,out,from,bend,forward,width,width*.55,shade(0x080e21,fade));
                    strand(pose,out,bend,tip,forward,width*.55,0,shade(0x080e21,fade));
                    strand(pose,out,from,bend,forward,width*.27,width*.14,shade(0x429dff,fade));
                    strand(pose,out,bend,tip,forward,width*.14,0,shade(0xa3eaff,fade));
                }
                if(step==1||step==3||step==4){
                    Vec3 plane=step==1?forward:side;
                    Vec3 cross=step==1?side:up;
                    ring(pose,out,start,plane,cross,plane.cross(cross).normalize(),
                            size*(.40+expand),shade(0x8fd5ff,fade*.52f));
                    if(step==4)ring(pose,out,start,side,up,forward,
                            size*(.70+expand*1.2),shade(0x5c92df,fade*.42f));
                }
            }
            case DIVERGENT_HIT -> {
                float profile = visual.scale();
                if (profile >= 10) divergentContactLayers(pose,out,visual,start,forward,side,up,time,fade,Math.max(1,profile-10),true);
                else if(profile>=0&&profile<1)divergentContactLayers(pose,out,visual,start,forward,side,up,time,fade,profile,false);
                else divergentImpactLayers(pose,out,visual,start,forward,side,up,time,fade,Math.abs(profile),profile<0);
            }
            case SHADOW_SINK -> {
                Vec3 at = start.subtract(Y.scale(Math.min(1.7, time * .13)));
                silhouette(pose, out, at, new Vec3(1, 0, 0), new Vec3(0, 0, 1), shade(0x282036, fade));
            }
            case RIFT_SPIKE -> {
                Vec3 tip = start.lerp(end, Math.min(1, (time + 1) / 5));
                Vec3 shaft = tip.lerp(start, .27);
                tubeStroke(pose, out, shaft, tip, .235, 0, shade(0x943fff, fade));
                tubeStroke(pose, out, shaft, tip, .083, 0, shade(0xf0cdff, fade));
            }
            case PHASE_SWIRL -> kamuiVortex(pose, out, start, riftFacing(start, end), time, visual.scale());
            case PETAL_CYCLONE -> {
                Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
                for (int coil = 0; coil < 3; coil++) {
                    Vec3 last = null;
                    for (int i = 0; i < 26; i++) {
                        double scale = 5.8;
                        double ratio = i / 25d, angle = ratio * Math.TAU * 1.7 + time * .57 + coil * Math.TAU / 3;
                        Vec3 point = start.add(0, .17 + ratio * 2.12 * Math.sqrt(scale), 0).add(x.scale(Math.cos(angle) * scale * (1 - .63 * ratio)))
                                .add(z.scale(Math.sin(angle) * scale * (1 - .63 * ratio)));
                        if (last != null) tubeStroke(pose, out, last, point, .055, .015,
                                shade(coil == 0 ? 0xffd4ec : 0xef5cbe, fade));
                        last = point;
                    }
                }
            }
            case ZOLTRAAK_BOLT -> {
                if(visual.scale()<0)zoltraakCircle(pose,out,start,side,up,forward,time,fade);
                else zoltraakBeam(pose,out,start,end,side,up,forward,time,fade);
            }
            case BANKAI_GOLD_SHOT -> {
                Vec3 tail=end.subtract(forward.scale(3.3));
                Vec3 shoulder=end.subtract(forward.scale(.75));
                tubeStroke(pose,out,tail,shoulder,.32,.56,shade(0xffb947,fade));
                tubeStroke(pose,out,shoulder,end,.56,.025,shade(0xffe3a0,fade));
                tubeStroke(pose,out,tail.lerp(shoulder,.6),shoulder,.18,.43,shade(0xffffeec0,fade));
                for(int i=0;i<6;i++){
                    double a=i*Math.TAU/6;
                    Vec3 radial=side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                    Vec3 at=shoulder.add(radial.scale(.40));
                    strand(pose,out,at,tail.subtract(forward.scale(2.3)).add(radial.scale(.8)),radial.cross(forward),.12,0,shade(0xffb84c,fade));
                }
            }
            case BANKAI_GOLD_IMPACT -> {
                double radius=Math.max(.3,visual.scale()),progress=Math.min(1,(time+1)/12d);
                Vec3 center=start.add(0,radius*.18,0),x=new Vec3(1,0,0),z=new Vec3(0,0,1);
                if(time<23){
                    float f=fade*(float)(1-time/25);
                    energyOrb(pose,out,center,radius*(.12+.47*progress),time,0xffff9a24,0xffffe8a4,f*.88f);
                    energyOrb(pose,out,center,radius*(.09+.22*progress),time,0xffffd475,0xffffffff,f);
                }
                for(int i=0;i<4;i++){
                    double p=Math.clamp((time-i*3+1)/20d,0,1);
                    if(p<=0)continue;
                    ring(pose,out,start.add(0,.08+i*.38,0),x,z,Y,radius*(.12+.88*p),shade(i%2==0?0xffffe0a2:0xffb746,fade));
                }
                for(int i=0;i<32;i++){
                    double a=i*2.39996+time*.02;
                    Vec3 radial=new Vec3(Math.cos(a),0,Math.sin(a));
                    Vec3 at=center.add(radial.scale(radius*progress*.42)).add(0,Math.sin(i)*radius*.15,0);
                    Vec3 tip=start.add(radial.scale(radius*(.5+.5*progress))).add(0,radius*(.15+.65*(i%7)/6d)*progress,0);
                    strand(pose,out,at,tip,radial.cross(Y),radius*.025,0,shade(i%3==0?0xfffff2c8:0xffffa93d,fade));
                }
            }
            case BANKAI_ICE_FIELD -> {
                double radius=Math.max(.5,visual.scale());
                double growth=Math.min(1,(time+1)/9d);
                Vec3 base=start.add(0,-.45,0);
                for(int i=0;i<18;i++){
                    double angle=i*2.39996;
                    Vec3 r=new Vec3(Math.cos(angle),0,Math.sin(angle)),tangent=r.cross(Y);
                    double dist=radius*(.18+.76*((i*7)%19)/18d);
                    Vec3 seed=base.add(r.scale(dist));
                    double h=radius*(.42+.52*(i%5)/4d)*growth;
                    Vec3 top=seed.add(r.scale(radius*.12*growth)).add(0,h,0);
                    Vec3 shoulder=seed.lerp(top,.68);
                    double width=Math.max(.12,radius*.12)*growth;
                    tubeStroke(pose,out,seed,shoulder,width,width*.73,shade(i%2==0?0x76c6f0:0x9de4ff,fade*.86f));
                    tubeStroke(pose,out,shoulder,top,width*.73,0,shade(0xc9f7ff,fade));
                    strand(pose,out,seed.add(tangent.scale(width*.3)),top,tangent,.022,0,shade(0xe9fcff,fade));
                }
                ring(pose,out,base.add(0,.04,0),new Vec3(1,0,0),new Vec3(0,0,1),Y,radius*growth,shade(0xc4f7ff,fade));
            }
            case BANKAI_CRIMSON_BEAM -> {
                double r=visual.scale();
                if(r<.5){
                    impactArcs(pose,out,start,forward,side,up,time,fade,1.25,0x9d1737,0xff758a);
                }else{
                    tubeStroke(pose,out,start,end,.62*r,.40*r,shade(0xc01a3e,fade*.8f));
                    tubeStroke(pose,out,start,end,.31*r,.24*r,shade(0xff6278,fade));
                    tubeStroke(pose,out,start,end,.13*r,.11*r,shade(0xffe1ce,fade));
                    for(int i=0;i<5;i++){
                        Vec3 at=start.lerp(end,(i+1)/6d);
                        ring(pose,out,at,side,up,forward,(.78+time*.022)*r,shade(0xff8096,fade));
                    }
                }
            }
            case BANKAI_DRAGON -> {
                double scale = visual.scale()*1.35;
                Vec3 last = end.subtract(forward.scale(6.0*scale));
                for(int i=1;i<=12;i++) {
                    double t=i/12d;
                    Vec3 next=end.subtract(forward.scale((1-t)*6.0*scale))
                            .add(up.scale(Math.sin(t*10-time*.6)*.32*scale*(1-t)))
                            .add(side.scale(Math.sin(t*8-time*.5)*.18*scale*(1-t)));
                    double radius=(.09+.23*t)*scale;
                    tubeStroke(pose,out,last,next,radius*.8,radius,shade(i%2==0?0x91e9ff:0xcaf6ff,fade));
                    if(i%2==0)tubeStroke(pose,out,next,next.add(up.scale(radius*2)).subtract(forward.scale(.15)),radius*.45,0,shade(0xe0fcff,fade));
                    last=next;
                }
                Vec3 muzzle=end.add(forward.scale(.55*scale));
                tubeStroke(pose,out,end.subtract(forward.scale(.35*scale)),muzzle,.39*scale,.19*scale,shade(0xe2fbff,fade));
                for(int sign:new int[]{-1,1}) {
                    Vec3 brow=end.add(side.scale(sign*.27*scale));
                    tubeStroke(pose,out,brow,brow.subtract(forward.scale(.65*scale)).add(up.scale(.48*scale)),.15*scale,0,shade(0xa6e8ff,fade));
                    tubeStroke(pose,out,brow,brow.add(forward.scale(.18)),.065,.06,shade(0x3888cf,fade));
                }
            }
            case FROST_NOVA, FROST_WARD, GLACIAL_SURGE, WHITEOUT, ICE_LANCE, ICE_PIN -> IceDisciplineVisual.draw(out,visual,start,end,time,fade,mask);
            case HAINAWA_ROPE -> {
                tubeStroke(pose, out, start, end, .178, .154, shade(0xffbc21, fade));
                tubeStroke(pose, out, start, end, .077, .063, shade(0xfff299, fade));
                for (int i = 0; i < 3; i++) {
                    ring(pose, out, end.add(0, -.44 + i * .31, 0), forward, side, Y,
                            visual.scale() * (.44 + .04 * i), shade(0xffdd65, fade));
                }
            }
            case HAMON_SPARK -> impactArcs(pose, out, start, forward, side, up, time, fade,
                    visual.scale() * .62, 0xffaa27, 0xfff3a0);
            case HAMON_PUNCH -> {
                for (int ripple = 0; ripple < 3; ripple++)
                    ring(pose, out, start.lerp(end, .38 + ripple * .2), side, up, forward,
                            .25 + ripple * .17 + time * .095, shade(ripple == 0 ? 0xffef9c : 0xffb43c, fade));
                tubeStroke(pose, out, start, end, .15, .031, shade(0xffdf71, fade));
            }
            case BLACK_FLASH_BURST -> blackFlash(pose, out, start, time, fade);
            case REVERSAL_WAVE -> {
                if(visual.scale()==-5){Vec3 core=start.lerp(end,Math.clamp(time,0,1));energyOrb(pose,out,core,.38,time,0xb80824,0xffb4c1,1);tubeStroke(pose,out,start,core,.11,.20,shade(0xff2342,.65f));}
                else reversalOrb(pose, out, start, end, forward, side, up, time, fade, visual.scale() < 0);
            }
            case HOLLOW_PURPLE_CHARGE -> purpleCharge(pose, out, start, forward, side, up, time, visual.scale());
            case HOLLOW_PURPLE_IMPACT -> purpleImpact(pose, out, start, forward, side, up, time, fade, visual.scale());
            case PURPLE_FLIGHT -> {
                Vec3 head = end;
                purpleCore(pose, out, head, forward, side, up, .87, tick + time, fade);
                tubeStroke(pose, out, start, head, .13 * fade, .31 * fade, shade(0x9945da, fade * .64f));
            }
            case BRINGER_LIGHT -> {
                for (int i = 0; i < 5; i++) {
                    Vec3 position = start.lerp(end, i / 4.0).add(0, .03, 0);
                    double size = .44 + time * .045;
                    ring(pose, out, position, forward, side, Y, size, shade(0x7effdf, fade));
                    tubeStroke(pose, out, position.add(0, .36, 0), position.add(forward.scale(.75)).add(0, .22, 0),
                            .08, 0, shade(0xe8fff4, fade));
                }
            }
            case BADGE_PARRY -> {
                Vec3 center = start.add(forward.scale(.78));
                double radius = .53 + time * (visual.scale() > .5 ? .083 : .024);
                ring(pose, out, center, side, up, forward, radius, shade(0xe6fff2, fade));
                ring(pose, out, center.add(forward.scale(.13)), side, up, forward, radius * .78, shade(0x55ddbe, fade));
                if (visual.scale() > .5) rayBurst(pose, out, center, time, radius * 1.5, 14, 0x297d75, 0xe8fff2, fade);
            }
            case CRESCENT_FANG -> crescentFang(pose, out, start, end, forward, side, up, time, fade, visual.scale());
            case CROSS_CHARGE -> {
                Vec3 center = start.add(forward.scale(.85));
                double radius = .22 + visual.scale() * .66;
                energyOrb(pose, out, center, radius * .42, time, 0x256c68, 0xecfff1, .93f);
                ring(pose, out, center, side, up, forward, radius, shade(0xbfffe3, fade));
            }
            case CROSS_FANG -> crossFang(pose, out, start, end, forward, side, up, time, fade);
            case FULLBRING_BLADE_PROJECTILE -> FullbringBadgeVisuals.projectile(out, start, forward, side, up,
                    time, Math.clamp(Math.round(visual.scale()), 2, 6), visual.source());
            case FULLBRING_GUARD -> FullbringBadgeVisuals.guard(out, start, forward, time,
                    visual.source() >= 0 ? visual.scale() : 1, false);
            case FULLBRING_CROSS_FLIGHT -> FullbringCrossVisual.flight(out, start, forward, side, up, time, fade);
            case FULLBRING_CROSS_CHARGE -> {
                if (visual.scale() > 0) FullbringCrossVisual.charge(out, start, forward, side, up, time, visual.scale(), fade);
                else FullbringBadgeVisuals.barrageCharge(out, start, forward, side, up, time, -visual.scale());
            }
            case FULLBRING_IMPACT -> {
                if (visual.scale() == 8) FullbringCrossVisual.impact(out, start, forward, side, up, time, fade);
                else if (visual.scale() < 0) FullbringStrikeVisual.goldImpact(out, start, forward, side, up, time, fade);
                else FullbringBadgeVisuals.impact(out, start, forward, side, up, time, fade, Math.clamp(Math.round(visual.scale()), 2, 6));
            }
            case FULLBRING_MANIFEST -> { }
            case FULLBRING_GOLD -> FullbringStrikeVisual.goldFlight(out, start, forward, side, up, time, fade);
            case FULLBRING_GOLD_CHARGE -> FullbringStrikeVisual.goldCharge(out, start, forward, side, up, time,
                    Math.clamp(visual.scale(), 0, 1));
            case FULLBRING_KICK -> FullbringStrikeVisual.kick(out, end, forward, side, up, time, fade);
            case FULLBRING_STEP -> BringerLightVisual.draw(out, start, end, forward, side, up, time, fade, visual.scale());
            case FULLBRING_BLADE_EDGE -> FullbringStrikeVisual.bladeHit(out, end, forward, side, up, time, fade,
                    visual.scale() > .75f);
            case FULLBRING_ARMOR -> { }
            case FULLBRING_SUMMON -> FullbringSummonVisual.draw(out, start, end, time, visual.scale());
            case VASTO_SHOCK -> VastoCeroVisual.pressure(out, visual, start, end, forward, side, time, fade, visual.scale());
            case HOLLOW_PRESSURE, HOLLOW_MELEE -> HollowPressureVisual.draw(out, visual, start, end, time, fade);
            case REBIRTH_AURA -> HollowPressureVisual.aura(out, visual, start, end, time, fade);
            case VASTO_CERO -> VastoCeroVisual.beam(out, visual, start, end, forward, side, up, time, visual.scale());
            case VASTO_CERO_CHARGE -> VastoCeroVisual.charge(out, visual, start, forward, side, up, time, visual.scale());
            case BOSS_WARNING -> strand(pose, out, start.add(0, .06, 0), end.add(0, .06, 0), Y,
                    .04, .16, shade(visual.scale() > 0 ? 0xffda89 : 0xd260ff, fade));
            case CELESTIAL_FORGE_RING, CELESTIAL_GLACIER_CORRIDOR, CELESTIAL_ROOT_BLOOM, CELESTIAL_RELAY_CROSS, CELESTIAL_ASTRAL_SPOKE -> CelestialSignatureVisual.draw(out,visual,start,end,time,fade);
            case BOSS_NOVA -> {
                double radius = Math.abs(visual.scale());
                int color = visual.scale() > 0 ? 0xffbb58 : 0xe74eff;
                Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
                double progress = Math.min(1, .28 + time / 8);
                ring(pose, out, start.add(0, time * .065, 0), x, z, Y, radius * progress, shade(color, fade));
                if (time < 10) rayBurst(pose, out, start, time, radius * progress, 28, color, 0xffecdd, fade);
            }
            case BLACK_HORIZON -> blackHorizon(pose, out, start, end, side, time, fade);
            case BORROWED_SECONDS -> {
                if (time < 19) timeRipple(pose, out, start, time, 1 - time / 19, false, .34f);
                ring(pose, out, start.add(0, .12, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y, 8,
                        shade(0xb998f5, fade * .6f));
            }
            case WORLD_STOP, WORLD_RESUME -> timeRipple(pose, out, start, time, fade,
                    visual.effect() == MagicNetwork.Effect.WORLD_RESUME, visual.scale());
            case REBIRTH_RITUAL, REBIRTH_RISE -> { } // Dedicated ink and flow passes.
            case FINAL_EXPLOSION_CHARGE -> { } // Hybrid aura and pressure artwork own charge.
            case FINAL_EXPLOSION_WAVE -> explosionWave(pose, out, start, time, visual.scale());
            case QUINCY_BOW -> spiritBow(pose, out, start, forward, side, up, visual.scale());
            case QUINCY_ARROW -> {
                Vec3 head = start.lerp(end, Math.min(1, (time + 1) / 4.0));
                Vec3 tail = start.lerp(end, Math.max(0, (time - 4) / 11.0));
                if((mask&1)!=0){pickCore(out);tubeStroke(pose,out,tail,head,.08*visual.scale(),.008,shade(0x4ed9ff,fade));}
                if((mask&2)!=0){pickDetail(out);tubeStroke(pose,out,tail,head,.038*visual.scale(),.005,shade(0xe4fcff,fade));}
            }
            case QUINCY_RAIN -> quincyRain(pose, out, start, time, visual.scale());
            case REISHI_STEP -> {
                if((mask&1)!=0)pickCore(out);
                for (int n = 0; (mask&1)!=0&&n < 7; n++) {
                    Vec3 point = start.lerp(end, n / 6.0).add(0, .035, 0);
                    ring(pose, out, point, side, forward, Y, .34 + (n % 2) * .12, shade(0xa6efff, fade));
                }
                if((mask&2)!=0){pickDetail(out);tubeStroke(pose,out,start.add(0,.06,0),end.add(0,.06,0),.085,.04,shade(0x6de4ff,fade));}
            }
            case QUINCY_BLUT -> {
                int color = visual.scale() > 0 ? 0x728fff : 0xff739f;
                double size = Math.abs(visual.scale()) * (.6 + .05 * time);
                ring(pose, out, start, new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y, size, shade(color, fade));
                impactArcs(pose, out, start, forward, side, up, time, fade, size, color, 0xf9f6ff);
            }
            case VOLLSTANDIG_WINGS -> quincyWings(pose, out, start, forward, side, time, (int) visual.scale());
            case QUINCY_MARK -> {
                if (visual.scale() < 0) arcBolt(pose, out, start, end, time, .48, .085, 0xddacff, fade);
                else {
                    float size = visual.scale();
                    for (Vec3 center : List.of(start, end)) {
                        ring(pose, out, center, new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y, size, shade(0xacaaff, fade));
                        ring(pose, out, center.add(0, .53, 0), side, up, forward, size * .65, shade(0xd5adff, fade));
                        if (size > 1) ring(pose, out, center.add(0, -.35, 0), side, up, forward, size * .83, shade(0x8cddff, fade * .8f));
                    }
                    arcBolt(pose, out, start, end, time, .23, .024, 0xb7c6ff, fade * .65f);
                }
            }
            case CHIDORI_CHARGE -> { } // The charged orb is drawn with the animated hand.
            case CHIDORI_THRUST -> {
                if((mask&1)!=0){pickCore(out);arcBolt(pose,out,start,end,time,.24*visual.scale(),.13*visual.scale(),0x558eff,fade);}
                if((mask&2)!=0&&visual.scale()>1){pickDetail(out);impactArcs(pose,out,end,forward,side,up,time,fade,visual.scale(),0x575eff,0xffffff);}
            }
            case LIGHTNING_FLIGHT -> {
                float radius = visual.scale();
                Vec3 head = start.lerp(end, Math.min(1, time));
                solidOrb(pose, out, head, radius * .62, false, shade(0xe8faff, fade));
                arcBolt(pose, out, head.subtract(forward.scale(radius * 4)), head, time,
                        radius * .54, radius * .46, 0x4b8cff, fade);
                for (int i = 0; i < 3; i++) {
                    double angle = i * Math.TAU / 3 + tick * .56;
                    Vec3 branch = head.add(side.scale(Math.cos(angle) * radius * 1.6))
                            .add(up.scale(Math.sin(angle) * radius * 1.6)).subtract(forward.scale(radius * 2.5));
                    arcBolt(pose, out, head, branch, time + i * 7, radius * .35, radius * .18, 0x9fddff, fade);
                }
            }
            case STORM_TARGET -> {
                double radius = visual.scale() > 0 ? 6.5 : 5.2;
                Vec3 east = new Vec3(1, 0, 0), north = new Vec3(0, 0, 1);
                ring(pose, out, start, east, north, Y, radius, shade(0x90b2ff, .83f));
                ring(pose, out, start.add(0, .08, 0), east, north, Y, radius * (.25 + .69 * Mth.frac(time / 17)), shade(0xe2f2ff, .77f));
                for (Vec3 axis : List.of(east, north))
                    tubeStroke(pose, out, start.subtract(axis.scale(.7)), start.add(axis.scale(.7)), .043, .043, shade(0xe2f2ff, .87f));
            }
            case KIRIN_DESCENT -> kirinDescent(pose, out, start, time, fade, visual.scale());
            case RAIGO_ORB, RAIGO_FALL -> {
                Vec3 core = visual.effect() == MagicNetwork.Effect.RAIGO_ORB ? start :
                        start.lerp(end, Math.pow(Mth.clamp(time / 14, 0, 1), 1.45));
                stormOrb(pose, out, core, visual.scale(), time);
            }
            case RAIGO_WAVE -> raigoWave(pose, out, start, time, fade, visual.scale());
            case TRANSMUTATION_CIRCLE -> {
                double half = visual.scale();
                double radius = half >= 25 ? half * Math.sqrt(2) : half;
                Vec3 x = new Vec3(1,0,0), z = new Vec3(0,0,1);
                int bright = shade(0x8df4c7, fade), inner = shade(0xb7fff0, fade * .78f);
                ring(pose,out,start,x,z,Y,radius,bright);
                ring(pose,out,start.add(0,.015,0),x,z,Y,radius*.92,inner);
                ring(pose,out,start.add(0,.03,0),x,z,Y,radius*.46,bright);
                // The inner square is the actual field boundary, the outer ring encloses its corners.
                double h = half >= 25 ? half : radius / Math.sqrt(2);
                Vec3[] corners = {start.add(-h,0,-h),start.add(h,0,-h),start.add(h,0,h),start.add(-h,0,h)};
                double width = Math.max(.025,half*.004);
                for (int k=0;k<4;k++) {
                    tubeStroke(pose,out,corners[k],corners[(k+1)%4],width,width,bright);
                    tubeStroke(pose,out,corners[k].add(0,.015,0),start.add(0,.015,0),width*.65,width*.65,inner);
                }
                for(int k=0;k<24;k++) {
                    double a=k*Math.TAU/24, b=a+Math.PI/24;
                    Vec3 p=start.add(Math.cos(a)*radius*.94,.035,Math.sin(a)*radius*.94);
                    Vec3 q=start.add(Math.cos(b)*radius*.84,.035,Math.sin(b)*radius*.84);
                    tubeStroke(pose,out,p,q,width*.75,width*.75,inner);
                }
                double sweep = radius * Math.min(1,(time+1)/Math.max(1,half>=25?36:16));
                ring(pose,out,start.add(0,.06,0),x,z,Y,sweep,shade(0xf0fff4,fade*.7f));
            }
            case RITUAL_FLASH -> {
                if (time < 10) arcBolt(pose, out, end, start, time, .53, .115, 0x85dbff, fade);
                ring(pose, out, start.add(0, .04, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y,
                        1.28 + time * .015, shade(0xb7ddff, fade));
                if (time < 15) rayBurst(pose, out, start, time, 1.65, 17, 0xa475fb, 0xedfbff, fade);
            }
            case REPLAY_SHOT -> {
                tubeStroke(pose, out, start, end, .11, .18, shade((int) visual.scale(), fade));
                tubeStroke(pose, out, start, end, .045, .08, shade(0xfff5df, fade));
            }
            case REPLAY_PULSE -> rayBurst(pose, out, start, time, 1.35, 12, (int) visual.scale(), 0xfff5df, fade);
            case FLAME_SLASH, FLAME_CONE -> {
                boolean blade = visual.effect() == MagicNetwork.Effect.FLAME_SLASH;
                int heat = visual.scale() < 0 ? 0x36233f : 0xf15429;
                int core = visual.scale() < 0 ? 0x966cad : 0xffd475;
                Vec3 crest = start.lerp(end, Math.min(1, (time + 1) / 7));
                for (int i = 0; i < (blade ? 7 : 12); i++) {
                    double spread = (i - (blade ? 3 : 5.5)) * (blade ? .17 : .24) * Math.abs(visual.scale());
                    Vec3 bend = crest.add((blade ? up : side).scale(spread * Math.min(1.8, time * .25)));
                    Vec3 tip = bend.add(forward.scale(.7)).add(up.scale((blade ? -.45 : .28) * (1 + i % 3)));
                    strand(pose, out, start.lerp(bend, .38), tip, blade ? side : up,
                            .045, .23, shade(heat, fade * .82f));
                    tubeStroke(pose, out, bend, tip, .10, .016, shade(core, fade));
                }
            }
            case ELEMENTAL_ORB -> {
                if(Math.abs(visual.scale())==4){
                    solidOrb(pose,out,start,start.distanceTo(end)*.45,false,shade(visual.scale()<0?0x442260:0xffbc44,fade));
                    break;
                }
                boolean rock = visual.scale() > 0 && visual.scale() <= 1;
                int edge = rock ? 0x7e634f : visual.scale() < 0 ? 0x7b4a90 : 0xff3115;
                int core = rock ? 0xb09269 : visual.scale() < 0 ? 0x251727 : visual.scale() == 3 ? 0xb83917 : 0xff661d;
                if((mask&1)!=0)elementalOrb(pose, out, start, Math.max(.1, start.distanceTo(end)), time, fade, core, edge, rock);
                if ((mask&2)!=0&&visual.scale() == 3) lavaDrips(pose, out, start, start.distanceTo(end), time, fade);
            }
            case FLAME_TRAIL -> {
                for (int mark = 0; mark < 5; mark++) {
                    Vec3 base = start.lerp(end, mark / 4d).add(side.scale(Math.sin(mark * 4 + time * .6) * .15));
                    Vec3 tip = base.subtract(forward.scale(.25)).add(0, .25 + mark % 3 * .14 + time * .017, 0);
                    tubeStroke(pose, out, base, tip, .135, .015,
                            shade(visual.scale() < 0 ? 0x9a4fac : 0xff752c, fade * .89f));
                    strand(pose, out, base, tip, side, .065, 0,
                            shade(visual.scale() < 0 ? 0x352039 : 0xffdd86, fade));
                }
            }
            case ELEMENTAL_BURST, EARTH_BURST -> {
                boolean earth = visual.effect() == MagicNetwork.Effect.EARTH_BURST;
                int heat = earth ? 0xac805c : visual.scale() < 0 ? 0x8f64aa : 0xff7f3f;
                double radius = Math.abs(visual.scale()) * Math.min(1, (time + 1) / 28);
                if((mask&1)!=0)rayBurst(pose, out, start, time, radius, 24, heat, earth ? 0xdec5a1 : 0xffd5a2, fade);
                if((mask&2)!=0)ring(pose, out, start, new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y, radius, shade(heat, fade * .7f));
            }
            case INFERNAL_SHIELD -> {
                double scale = Math.abs(visual.scale());
                if (visual.source() >= 0) {
                    double wearerScale = start.distanceTo(end) / 1.8;
                    for (int i = 0; i < 4; i++) {
                        Vec3 outward = dev.maxmod.InfernalOrbit.direction(tick + Mth.frac(time), i);
                        Vec3 at = start.add(0, 1.05 * wearerScale, 0).add(outward.scale(1.35 * wearerScale));
                        FlameShieldLayer.draw(out, visual.scale() < 0, at, Y.cross(outward).scale(scale * wearerScale),
                                Y.reverse().scale(scale * wearerScale), outward.reverse());
                    }
                } else {
                    FlameShieldLayer.draw(out, visual.scale() < 0, start, side.scale(scale), Y.reverse().scale(scale), forward.reverse());
                }
            }
            case GRAVITY_HALO, ELEMENTAL_AURA -> {
                boolean gravity = visual.effect() == MagicNetwork.Effect.GRAVITY_HALO;
                if (gravity && visual.scale() < 0) {
                    double radius = -visual.scale();
                    for (int i = 0; i < 28; i++) {
                        double angle = i * 2.39996, distance = radius * Math.sqrt((i + .5) / 28);
                        Vec3 root = start.add(Math.cos(angle) * distance, (1 - (time * .17 + i * .31) % 1) * 4.2,
                                Math.sin(angle) * distance);
                        tubeStroke(pose, out, root, root.add(0, -1.05, 0), .032, .014, shade(0xb4a3fa, fade));
                    }
                    break;
                }
                if (!gravity) {
                    if (MagicClient.flameShield(visual.source()) != 0) break;
                    Vec3 at = start.add(forward.scale(.62)).add(0, 1.05, 0);
                    FlameShieldLayer.draw(out, visual.scale() < 0, at, side, Y.reverse(), forward.reverse());
                    break;
                }
                double radius = visual.scale();
                int hue = 0xa48bfa;
                Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
                if (radius == Spell.REPEL_ALL_RADIUS) {
                    for (int latitude = 0; latitude < 5; latitude++) {
                        double angle = latitude * Math.PI / 10;
                        ring(pose, out, start.add(0, .06 + Math.sin(angle) * radius, 0), x, z, Y,
                                Math.cos(angle) * radius, shade(hue, fade * (1 - latitude * .12f)));
                    }
                } else {
                    ring(pose, out, start.add(0, .15 + .15 * Math.sin(time / 3), 0), x, z, Y, radius, shade(hue, fade));
                    ring(pose, out, start.add(0, .85, 0), x, z, Y, radius * .83, shade(hue, fade * .66f));
                    for(int sector=0;sector<16;sector++){
                        double a=sector*Math.TAU/16+time*.018;
                        Vec3 dir=new Vec3(Math.cos(a),0,Math.sin(a));
                        Vec3 rim=start.add(dir.scale(radius)).add(0,.12,0);
                        Vec3 inner=start.add(dir.scale(radius*.78)).add(0,.14,0);
                        tubeStroke(pose,out,rim,inner,.035,.011,shade(0xe2d6ff,fade*.8f));
                        Vec3 raised=rim.add(0,.38+Math.sin(time*.12+sector)*.13,0);
                        tubeStroke(pose,out,rim,raised,.028,.008,shade(0x9273e7,fade*.75f));
                    }
                }
            }
            case GRAVITY_TETHER -> {
                tubeStroke(pose, out, start, end, .035, .055, shade(0xb797ff, fade));
                arcBolt(pose, out, start, end, time, .22, .036, 0x9a70f0, fade);
            }
            case SUSANOO -> {
                int profile=Math.max(0,Math.round((visual.scale()-10)/4));
                int color=profile%5,stage=Math.clamp(profile/5+1,1,5);
                double movement=visual.end().y-visual.start().y;
                SusanooVisuals.draw(out,start,forward.with(net.minecraft.core.Direction.Axis.Y,0).normalize(),time,fade,
                        visual.scale()-(10+4*profile),color,stage,movement,(end.subtract(start).horizontalDistance()-1)*180);
            }
            case SUSANOO_SLAM -> {
                float sweep = Mth.clamp(time / 15, 0, 1);
                int base = dev.maxmod.FormColors.rgb(Math.round(visual.scale()), 0xb28cf0);
                ring(pose, out, start, new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y, .25 + sweep * 4.6,
                        shade(base, fade));
                rayBurst(pose, out, start, time, 2.8, 21, mixColor(base, 0, .34f),
                        mixColor(base, 0xffffff, .38f), fade);
            }
            case FUGA_CHARGE, FUGA_ARROW, FUGA_IMPACT -> furnace(pose,out,visual,start,end,forward,side,up,time,fade);
            case NOVA_RING, FIRE_PALM_RING -> {
                double radius = Math.abs(visual.scale()) * Math.clamp(time / (visual.effect() == MagicNetwork.Effect.FIRE_PALM_RING ? 12 : 40), 0, 1);
                if (radius > .06) ring(pose, out, start.add(0, .08, 0), new Vec3(1, 0, 0),
                        new Vec3(0, 0, 1), Y, radius, shade(visual.scale() < 0 ? 0xa566ff : 0xff8228, fade));
            }
            case FIRE_AVATAR_RISE -> {
                if (time > 22) {
                    double radius = (time - 22) * .38;
                    ring(pose, out, start.add(0, .12, 0), new Vec3(1, 0, 0),
                            new Vec3(0, 0, 1), Y, radius, shade(0xc480ff, fade));
                }
            }
            case DIVERGENT_HANDS -> { }
            case CAST_INLAY -> {
                Spell spell = Spell.byIndex(Math.round(visual.scale()));
                Vec3 right = new Vec3(1, 0, 0), north = new Vec3(0, 0, 1);
                double radius = .41 + time * .085;
                int bright = shade(spell.color, fade * .76f);
                for (int mark = 0; mark < 8; mark++) {
                    double angle = mark * Math.TAU / 8 + time * .044;
                    Vec3 spoke = right.yRot((float) angle);
                    Vec3 kern = start.add(spoke.scale(radius));
                    Vec3 edge = north.yRot((float) angle);
                    strand(pose, out, kern.subtract(spoke.scale(.115)), kern.add(spoke.scale(.15)), edge,
                            .044, .075, bright);
                }
            }
            case GRAVITY_DEBRIS -> {
                double phase = Math.clamp(time / 19, 0, 1);
                Vec3 core = start.lerp(end, phase).add(0, Math.sin(phase * Math.PI) * 1.4, 0);
                Vec3 x = new Vec3(1, .38 * Math.sin(time * .35), 0).normalize();
                Vec3 z = new Vec3(0, 0, 1).yRot(time * .19f);
                Vec3 y = z.cross(x).normalize();
                double size = Math.max(.06, visual.scale() * (1 - phase * .40));
                boneBox(pose, out, core, x, y, z, size, size * .82, size, shade(0xb5926f, fade * .94f));
                strand(pose, out, core, core.lerp(start, .25), Y, .095, 0, shade(0xdfb280, fade * .46f));
            }
            case TIME_FIELD -> {
                double radius = visual.scale() < 0 ? 1.42 : Math.max(.8, visual.scale());
                boolean flat = visual.scale() > 0;
                Vec3 x = flat ? new Vec3(1, 0, 0) : side;
                Vec3 y = flat ? new Vec3(0, 0, 1) : Y;
                Vec3 normal = x.cross(y);
                Vec3 center = start.add(0, flat ? .10 : 1.2, 0);
                int color = visual.scale() == -2 ? 0xffc769 : visual.scale() < 0 ? 0xe0ebf5 : 0x75ec8c;
                int dial = shade(color, .93f * fade);
                ring(pose, out, center, x, y, normal, radius, dial);
                ring(pose, out, center, x, y, normal, radius * .92, shade(color, .6f * fade));
                String[] numerals = {"XII","I","II","III","IV","V","VI","VII","VIII","IX","X","XI"};
                for (int i = 0; i < 12; i++) {
                    double theta = i * Math.TAU / 12;
                    Vec3 point = center.add(x.scale(Math.sin(theta) * radius * .78)).add(y.scale(Math.cos(theta) * radius * .78));
                    numeral(pose, out, point, x, y, normal, numerals[i], radius * .067, dial);
                }
                double turn = time * (flat ? .49 : visual.scale() == -1 ? .041 : .25);
                for (int hand = 0; hand < 2; hand++) {
                    double angle = turn / (hand == 0 ? 1 : 6);
                    Vec3 point = center.add(x.scale(Math.sin(angle) * radius * (hand == 0 ? .69 : .47)))
                            .add(y.scale(Math.cos(angle) * radius * (hand == 0 ? .69 : .47)));
                    tubeStroke(pose, out, center, point, .043, .011, dial);
                }
                // Minute ticks and an animated thin segmented outer rim distinguish temporal fields from gravity.
                for(int mark=0;mark<60;mark++){
                    double angle=mark*Math.TAU/60;
                    Vec3 d=x.scale(Math.sin(angle)).add(y.scale(Math.cos(angle)));
                    tubeStroke(pose,out,center.add(d.scale(radius* .965)),center.add(d.scale(radius*(mark%5==0?.895:.94))),
                            mark%5==0?.027:.014,.008,shade(color,fade*.75f));
                }
            }
            case BLOOD_RESONANCE -> {
                if(visual.scale()>=0){
                    // Thin, smooth crimson magic stains and surface-flow ribbons, never crystal plates.
                    double radius=Math.max(.12,visual.scale()*.505),height=start.distanceTo(end);
                    for(int i=0;i<9;i++){
                        double a=i*2.399963, y=.17+(i*.381966%1)*.65;
                        Vec3 lastL=null,lastR=null;
                        for(int j=0;j<=12;j++){
                            double u=j/12d,angle=a+.44*Math.sin(u*3+i)+.035*Math.sin(time*.12+i);
                            double w=(.05+.08*Math.sin(Math.PI*u))*Math.max(.45,visual.scale());
                            Vec3 normal=new Vec3(Math.cos(angle),0,Math.sin(angle)),tangent=new Vec3(-normal.z,0,normal.x);
                            Vec3 at=start.add(0,height*(y-.17*u),0).add(normal.scale(radius+.006));
                            Vec3 l=at.subtract(tangent.scale(w)),r=at.add(tangent.scale(w));
                            if(lastL!=null){
                                vertex(pose,out,lastL,shade(0x79152e,fade*.88f));vertex(pose,out,lastR,shade(0xb72c45,fade*.88f));
                                vertex(pose,out,r,shade(0xa8213e,fade*.82f));vertex(pose,out,l,shade(0x6b122a,fade*.82f));
                            }
                            lastL=l;lastR=r;
                        }
                    }
                }else if(visual.scale()<=-2){
                    float strength=visual.scale()<=-3?1:.65f;
                    for(int i=0;i<3;i++){
                        Vec3 previous=null;
                        for(int j=0;j<=16;j++){
                            double u=j/16d,a=i*Math.TAU/3+u*3;
                            Vec3 p=start.lerp(end,u).add(side.scale(Math.cos(a)*(.25+.12*u))).add(up.scale(Math.sin(a)*.16));
                            if(previous!=null)tubeStroke(pose,out,previous,p,.025*(1-u),.018*(1-u),shade(0xc43251,fade*strength));
                            previous=p;
                        }
                    }
                }else{
                    double progress=Math.clamp((time+1)/9,0,1);
                    for(int branch=0;branch<5;branch++){
                        Vec3 previous=null;
                        for(int j=0;j<=14;j++){
                            double u=j/14d,q=Math.clamp(progress-u*.35,0,1),angle=branch*Math.TAU/5+u*4-time*.18;
                            double r=.27*(1-q);
                            Vec3 at=start.lerp(end,q).add(side.scale(Math.cos(angle)*r)).add(up.scale(Math.sin(angle)*r+.24*Math.sin(q*Math.PI)));
                            if(previous!=null)tubeStroke(pose,out,previous,at,.048*(1-u*.75),.034*(1-u*.75),shade(branch==0?0xef6278:0xa51b41,fade));
                            previous=at;
                        }
                    }
                }
            }
            case CRIMSON_ORB -> {
                // Traveling cluster of open, flattened liquid ribbons, no central orb.
                Vec3 tip=start.lerp(end,Math.clamp((1-fade)*2.5,0,1));
                for(int i=0;i<4;i++){
                    Vec3 last=null;
                    for(int j=0;j<=24;j++){
                        double u=j/24d,a=i*Math.TAU/4+u*5.4+time*.45,r=.32*Math.sin(Math.PI*u);
                        Vec3 at=tip.subtract(forward.scale(.80*u)).add(side.scale(Math.cos(a)*r)).add(up.scale(Math.sin(a)*r));
                        if(last!=null){
                            double w=.035+.045*Math.sin(Math.PI*u);
                            strand(pose,out,last,at,side,w,w,shade(0x80152f,fade));
                            tubeStroke(pose,out,last,at,w*.35,w*.35,shade(0xce3a55,fade*.85f));
                        }
                        last=at;
                    }
                }
            }
            case CRIMSON_RESTRAINT -> {
                // Open, three-dimensional magic loops originate on one side and converge.
                double h=start.distanceTo(end),q=Math.clamp((time-3)/5,0,1),tight=q*q*(3-2*q);
                double r=Math.max(.21,visual.scale()*.61);
                for(int band=0;band<6;band++){
                    double phase=band*.13,tilt=(band%2==0?1:-1)*(.16+band%3*.055);
                    double spread=Math.clamp((time-band*.23)/2.5,0,1);
                    spread=spread*spread*(3-2*spread);
                    if(spread<=0)continue;
                    double base=.25+band*.105;
                    Vec3[] previous=null;
                    int steps=48;
                    for(int j=0;j<=steps;j++){
                        double u=j/(double)steps,a=u*Math.TAU+phase;
                        double dx=Math.cos(a),dz=Math.sin(a),square=1/Math.max(Math.abs(dx),Math.abs(dz));
                        double expansion=1+(1-tight)*(.9+.42*Math.sin(Math.PI*u));
                        double rr=r*expansion*(1+(square-1)*tight*.65);
                        Vec3 radial=new Vec3(dx,0,dz);
                        Vec3 loop=start.add(dx*rr+(1-tight)*r*.42,h*(base+tilt*Math.sin(a)*(1.6-.6*tight)),dz*rr);
                        // The first frames fan out from a common side anchor before the wraps close.
                        Vec3 seed=start.add(r*.95,h*.53,0);
                        Vec3 center=seed.lerp(loop,spread);
                        double w=Math.max(.034,Math.min(.10,h*.041))*(.8+.2*Math.sin(a*3+phase))*Math.max(.18,spread);
                        Vec3 wide=new Vec3(-dx*tilt*Math.cos(a),1,-dz*tilt*Math.cos(a)).normalize();
                        Vec3[] ring=new Vec3[8];
                        for(int k=0;k<8;k++){double angle=k*Math.TAU/8;ring[k]=center.add(radial.scale(Math.cos(angle)*w*.52)).add(wide.scale(Math.sin(angle)*w));}
                        if(previous!=null)for(int k=0;k<8;k++){
                            int n=(k+1)%8,col=shade(k==0?0xcc3d55:k<3?0x8c1935:0x501024,fade);
                            vertex(pose,out,previous[k],col);vertex(pose,out,previous[n],col);vertex(pose,out,ring[n],col);vertex(pose,out,ring[k],col);
                        }
                        previous=ring;
                    }
                }
            }
            case CRIMSON_BLOOM_FIELD -> crimsonBloom(pose, out, start, time, fade, visual.scale(), start.distanceTo(end));
            case CENTIPEDE_NEST_RIBS -> nestRibs(pose, out, start, time, fade);
            case REVERSE_HEAL -> {
                double progress = Math.clamp(time / (visual.scale() > 1 ? 14 : 7), 0, 1);
                if (visual.scale() > 1) {
                    Vec3 pulse = start.lerp(end, progress);
                    if((mask&1)!=0){pickCore(out);ring(pose,out,pulse,new Vec3(1,0,0),new Vec3(0,0,1),Y,.32+.29*Math.sin(progress*Math.PI),shade(0xbbfff3,fade*.7f));}
                    if((mask&2)!=0){pickDetail(out);solidOrb(pose,out,pulse,.11*fade,false,shade(0xe5ffff,fade));}
                } else {
                    boolean self = visual.scale() < 0;
                    for (int strand = 0; strand < 3; strand++) {
                        Vec3 previous = null;
                        for (int step = 0; step <= 12; step++) {
                            double t = step / 12d;
                            double spin = strand * Math.TAU / 3 + t * 5 + time * .32;
                            double width = (self ? .57 : .29) * Math.sin(t * Math.PI);
                            Vec3 point = self
                                    ? start.add(Math.cos(spin) * width, (t - .65) * .83, Math.sin(spin) * width)
                                    : start.lerp(end, t).add(side.scale(Math.cos(spin) * width)).add(up.scale(Math.sin(spin) * width));
                            if (previous != null) {
                                float light = (float) (.26 + .57 * Math.pow(Math.max(0, Math.cos((t - progress) * Math.PI * 2)), 2));
                                tubeStroke(pose, out, previous, point, .026, .017,
                                        shade(strand == 1 ? 0xc8afff : 0xb7fff6, fade * light));
                            }
                            previous = point;
                        }
                    }
                }
            }
            case CURSED_SWAP -> {
                double progress = Math.clamp(time / 8, 0, 1);
                double radius = visual.scale() < 0 ? .16 + .88 * (1 - progress) : .16 + .94 * progress;
                for (int loop = 0; loop < 3; loop++) {
                    double angle = .6 * loop + time * .16;
                    Vec3 axis = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                    Vec3 bank = forward.add(up.scale(loop * .32)).normalize();
                    ring(pose, out, start, axis, bank, axis.cross(bank), radius * (1 - loop * .15),
                            shade(loop == 0 ? 0xc9bbff : 0x664ac1, fade * (.83f - loop * .16f)));
                }
            }
            case INFINITY_INTERCEPT -> {
                if (visual.scale() < 0) {
                    Vec3 previous = start.add(side.scale(-.21));
                    float alpha = fade * Math.min(time / 4, 1) * .30f;
                    for (int segment = 1; segment <= 8; segment++) {
                        double across = segment / 8d;
                        Vec3 point = start.add(side.scale((across - .5) * .42))
                                .add(up.scale(Math.sin(across * Math.PI) * (.05 + time * .004)));
                        tubeStroke(pose, out, previous, point, .008, .008, shade(0x81bfff, alpha));
                        previous = point;
                    }
                    break;
                }
                double radius = .12 + time * .075;
                for (int wave = 0; wave < 3; wave++) {
                    double width = radius - wave * .22;
                    if (width <= .02) continue;
                    Vec3 center = start.add(forward.scale(width * width * .18));
                    ring(pose, out, center, side, up, forward, width,
                            shade(wave == 0 ? 0xa7dfff : 0x517ac8, fade * (.81f - wave * .17f)));
                }
                for (int filament = 0; filament < 6; filament++) {
                    double angle = filament * Math.TAU / 6 + time * .082;
                    Vec3 lateral = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                    Vec3 root = start.add(lateral.scale(radius * .2));
                    Vec3 tip = start.add(lateral.scale(radius)).add(forward.scale(radius * radius * .18));
                    tubeStroke(pose, out, root, tip, .022 * fade, .003, shade(0xd9f3ff, fade * .8f));
                }
            }
            case DOMAIN_GATHER -> {
                int rim = visual.scale() < 0 ? 0xff627d : 0xb0adff;
                double span=end.y-start.y;
                if(dev.maxmod.ShrineVisualStage.supremeGather(visual.scale()))span=Math.max(1,span*.31);
                if(time>=Math.ceil(span))break;
                double gathering = 1 - Math.clamp(time / span, 0, 1);
                for (int strand = 0; strand < 6; strand++) {
                    double angle = strand * Math.TAU / 6 + time * .19;
                    Vec3 edge = start.add(Math.cos(angle) * gathering, .18 * Math.sin(angle * 2),
                            Math.sin(angle) * gathering);
                    Vec3 bend = edge.lerp(start, .55).add(0, .23 * gathering, 0);
                    tubeStroke(pose, out, edge, bend, .008, .028, shade(rim, fade * .7f));
                    tubeStroke(pose, out, bend, start, .028, .01, shade(rim, fade));
                }
            }
            case CLOSED_DOMAIN -> {
                double radius = Math.abs(visual.scale());
                boolean shrine = visual.scale() < 0;
                float opacity = fade * Math.min(1, (time + 1) / 8);
                double stage = end.y - start.y;
                int rim = shrine ? 0xff627d : 0xb0adff;
                if (stage > 2) {
                    double formation = Math.clamp(time / dev.maxmod.ShrineVisualStage.formationDuration(stage), 0, 1);
                    radius *= Math.clamp((formation - .23) / .6, .04, 1);
                    for (int arc = 0; arc < 3&&!dev.maxmod.ShrineVisualStage.openFormation(stage); arc++) {
                        double angle = arc * Math.TAU / 3 + time * .08;
                        Vec3 axis = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                        Vec3 plane = Y.lerp(new Vec3(-axis.z, 0, axis.x), formation * .85).normalize();
                        ring(pose, out, start, axis, plane, axis.cross(plane), radius * (.84 + .16 * formation),
                                shade(rim, opacity * .58f));
                    }
                }
                if (stage < 0) radius *= .65 + .35 * fade;
                ring(pose, out, start, new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y, radius,
                        shade(rim, opacity));
                if (stage < 0) {
                    double release = 1 - fade;
                    for (int band = -1; band <= 1; band++)
                        ring(pose, out, start.add(0, band * (.3 + release * 2), 0),
                                new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y,
                                Math.abs(visual.scale()) * (1 + release * .16), shade(rim, opacity * fade * .55f));
                    for (int index = 0; index < 16; index++) {
                        Vec3 axis = radial(index, 16);
                        Vec3 tangent = perpendicular(axis);
                        Vec3 point = start.add(axis.scale(radius + release * (index % 3 + 1) * .7));
                        double span = .22 + release * .4;
                        Vec3 elbow = point.add(axis.scale(.14 + release * .24));
                        int fracture = shade(rim, opacity * fade * .61f);
                        tubeStroke(pose, out, point.subtract(tangent.scale(span)), elbow, .014, .031, fracture);
                        tubeStroke(pose, out, elbow, point.add(tangent.scale(span * .61)), .031, .006, fracture);
                    }
                }
                if (shrine) {
                    if (stage <= 2 && stage >= 0) {
                        shrineCuts(pose, out, start, radius, time, opacity, visual.source());
                        if (stage!=2&&start.lengthSqr() < radius * radius) shrineSilhouettes(pose, out, start, radius, opacity);
                    }
                }
                if (!shrine && stage <= 2 && start.lengthSqr() < radius * radius) {
                    voidConstellation(pose, out, start, radius, time, opacity);
                    if (!dev.maxmod.CurseBalance.domainDepth()) {
                        Vec3 backdrop = start.add(0, radius * .31, radius * .78);
                        solidOrb(pose, out, backdrop, radius * .22, false, shade(0x05060e, opacity));
                        Vec3 east = new Vec3(1, 0, 0);
                        Vec3 bank = new Vec3(0, .44, .9).normalize();
                        for (int layer = 0; layer < 4; layer++)
                            ring(pose, out, backdrop.add(0, layer * .021, 0), east, bank, east.cross(bank),
                                    radius * (.27 + .024 * layer), shade(layer == 3 ? 0xf6e3af : 0xc5e7ff, opacity * (.85f - layer * .13f)));
                    }
                }
            }
            case BLOOD_ARC -> {
                if (visual.scale() >= 4) {
                    if (visual.scale() == 4) {
                        energyOrb(pose, out, start, .68 + .11 * Math.sin(time * .36), time, 0x5a112a, 0xffa2b4, fade);
                        ring(pose, out, start, new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y, 10, shade(0xce4166, .65f * fade));
                    } else rayBurst(pose, out, start, time, .9 + time * .41, 32, 0xa2294a, 0xffa5ba, fade);
                } else if (visual.scale() == 3) {
                    energyOrb(pose, out, start, .23, time, 0x66102e, 0xf74c73, fade);
                    solidOrb(pose, out, start, .09, true, shade(0xffc4c9, fade));
                    for (int coil = 0; coil < 4; coil++) {
                        Vec3 previous = start;
                        for (int step = 1; step <= 12; step++) {
                            double t = step / 12d;
                            double angle = coil * Math.TAU / 4 + t * 8 - time * .5;
                            Vec3 next = start.lerp(end, t).add(side.scale(Math.cos(angle) * t * .35))
                                    .add(up.scale(Math.sin(angle) * t * .35));
                            tubeStroke(pose, out, previous, next, .029 * (1 - t), .012, shade(0xff527b, fade));
                            previous = next;
                        }
                    }
                } else {
                    if(visual.scale()>0&&visual.scale()<2)bloodEdge(pose,out,start,end,forward,side,up,time,visual.scale()>1.1f);
                    else crimsonCut(pose, out, start, end, forward, side, up, time, fade, false);
                }
            }
            case GUIDING_ORB -> guidingFlame(pose, out, start, time);
            case GUIDING_ORB_END -> { }
            case QUINCY_ASCENSION, QUINCY_RISE -> ascension(pose, out, start, time,
                    visual.effect() == MagicNetwork.Effect.QUINCY_RISE, (int) visual.scale());
            case BLUT_VEINS -> { }
            case HEIAN_RISE -> {
                double gather=Math.clamp(time/76,0,1);
                double burst=Math.clamp((time-88)/8,0,1)*(1-Math.clamp((time-119)/32,0,1));
                Vec3 x=new Vec3(1,0,0),z=new Vec3(0,0,1);
                if((mask&1)!=0)pickCore(out);
                for(int j=0;j<8&&(mask&1)!=0;j++){
                    double angle=j*Math.TAU/8-time*.022,r=(3.1+j%2*.65)*(1-.48*gather);
                    Vec3 a=start.add(Math.cos(angle)*r,.10,Math.sin(angle)*r);
                    Vec3 b=start.add(Math.cos(angle+.35)*r*.84,.15+gather*.65,Math.sin(angle+.35)*r*.84);
                    Vec3 c=start.add(Math.cos(angle+.66)*r*.52,.25+gather*1.35,Math.sin(angle+.66)*r*.52);
                    tubeStroke(pose,out,a,b,.05,.11,shade(0x651027,(float)(gather*(1-burst*.3))));
                    tubeStroke(pose,out,b,c,.11,.012,shade(0xff566b,(float)(gather*(1-burst*.3))));
                }
                if(burst>0&&(mask&2)!=0){
                    pickDetail(out);
                    Vec3 top=start.add(0,96*burst,0);
                    tubeStroke(pose,out,start,top,2.5*burst,1.35*burst,shade(0xde1037,(float)burst));
                    tubeStroke(pose,out,start,top,.85*burst,.58*burst,shade(0xffb3bc,(float)burst));
                }
                if((mask&4)!=0)pickAccent(out);
                if(burst>0&&(mask&4)!=0){
                    for(int j=0;j<7;j++){double q=Math.clamp((time-88-j*4)/42,0,1);if(q>0&&q<1)ring(pose,out,start.add(0,.12+j*.28,0),x,z,Y,2+q*(35+j*3),shade(0xff304b,(float)(1-q)));}
                    for(int i=0;i<36;i++){double a=i*2.399963+time*.017,r=(5+i%6*1.55)*burst;Vec3 foot=start.add(Math.cos(a)*r,.07,Math.sin(a)*r);tubeStroke(pose,out,foot,foot.add(0,(16+i%9*5)*burst,0),.08+burst*.14,0,shade(i%4==0?0xff8d9c:0xba092a,(float)burst));}
                }
                for(int j=0;j<32&&(mask&4)!=0;j++){double a=j*2.399963+time*.045,ph=(time*.025+j*.381966)%1,r=(1.2+j%6*.44)*(1+.9*burst);Vec3 p=start.add(Math.cos(a)*r,.2+ph*5.8,Math.sin(a)*r);tubeStroke(pose,out,p,p.add(0,.12+.38*ph,0),.022,.005,shade(0xff314c,(float)(Math.sin(Math.PI*ph)*gather)));}
            }
            case HEIAN_SLASH -> {
                Vec3 blade=visual.scale()<0?side:up;
                HeianVisuals.spatialCut(out,start,end,blade,Math.abs(visual.scale())*.70,time,fade,mask);
            }
            case HEIAN_CLEAVE -> {
                double r=Math.abs(visual.scale()),t=Math.clamp((time+1)/8,0,1);
                if(visual.scale()<0)HeianVisuals.web(out,start,forward,r,t,fade,mask);
                else HeianVisuals.cataclysm(out,start,forward,side,up,r,time,fade,mask);
            }
            case HEIAN_FURNACE_CHARGE -> HeianVisuals.furnace(out,visual,start,end,time,fade,mask,true);
            case HEIAN_FURNACE_SHOT, HEIAN_FURNACE_IMPACT -> HeianVisuals.furnace(out,visual,start,end,time,fade,mask,true);
            case HEIAN_STATE -> {}
            case CURSED_SLASH -> {
                Vec3 cut = start.lerp(end, Mth.clamp((time + 1) / 5f, 0, 1));
                double spread = visual.scale() * (.48 + Math.min(5, time) * .055);
                Vec3 diagonal = side.add(up.scale(.54)).normalize();
                scoringCut(pose, out, cut, diagonal, spread, visual.scale()>10?.27:.071, fade);
                if(visual.scale()>10){scoringCut(pose,out,cut.add(up.scale(.32)),diagonal,spread*1.13,.075,fade*.8f);scoringCut(pose,out,cut.subtract(up.scale(.32)),diagonal,spread*1.13,.075,fade*.8f);}
            }
            case DISMANTLE_IMPACT,CLEAVE_CONTACT -> {
                for(var cut:AnimeArtVisuals.curseCuts(visual,start,end,time,fade))
                    scoringCut(pose,out,cut.at(),cut.axis(),cut.length(),cut.width()*.45,cut.opacity());
            }
            case CURSE_TAKEOVER -> {
                Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
                double reach = Math.max(.6, visual.scale() * Math.min(1, time / 32));
                ring(pose, out, start.add(0, .17, 0), x, z, Y, reach, shade(0xf44563, fade));
                for (int i = 0; i < 18; i++) {
                    double angle = i * Math.TAU / 18 + time * .03;
                    Vec3 cut = start.add(Math.cos(angle) * reach, (i % 4) * .16, Math.sin(angle) * reach);
                    Vec3 edge = cut.add(Math.sin(angle) * .9, 5.3 + i % 4, -Math.cos(angle) * .9);
                    tubeStroke(pose, out, cut, edge, .14, 0, shade(i % 3 == 0 ? 0xfa5577 : 0x250715, fade));
                }
            }
            case CURSE_WARNING -> {
                Vec3 center = start.add(0, .85, 0);
                double radius = .9 + time * .045;
                impactArcs(pose, out, center, forward, side, up, time, fade, radius, 0xb71439, 0xff6988);
                ring(pose, out, start, new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y, radius, shade(0xd32956, fade));
            }
            case SPECIAL_CHARGE -> {
                double size = .14 + visual.scale() * .28;
                impactArcs(pose, out, start, forward, side, up, time, .8f, size, 0xb34dff, 0xffe76a);
            }
            case SPECIAL_BEAM -> {
                double front = AnimeArtVisuals.beamReach(visual.effect(),visual.scale(),time);
                Vec3 tip = start.lerp(end, front);
                // Genuine round core for end-on views, in addition to the
                // existing violet helix. The shared support weight fades it.
                tubeStroke(pose,out,start,tip,.15*fade,.055*fade,shade(0xffd66b,fade));
                tubeStroke(pose,out,start,tip,.075*fade,.032*fade,shade(0xffffef,fade));
                strand(pose, out, start, tip, side, .29 * fade, .09 * fade, shade(0xff941f, fade));
                strand(pose, out, start, tip, up, .24 * fade, .08 * fade, shade(0xffc948, fade));
                strand(pose, out, start, tip, side, .105 * fade, .04 * fade, shade(0xfff9b7, fade));
                helix(pose, out, start, tip, side, up, time, .56 * fade, 0xe28aff, fade);
                helix(pose, out, start, tip, side, up, time + 10, .44 * fade, 0xffe7fa, fade * .85f);
                if (time < 12) {
                    ring(pose, out, start.add(forward.scale(.65 + time * .14)), side, up, forward,
                            .38 + time * .042, shade(0xffda73, fade));
                }
            }
            case PETAL_CHARGE -> {
                for (int i = 0; i < 16; i++) {
                    double angle = time * .16 + i * Math.TAU / 16;
                    double radius = .8 + visual.scale() * (i % 3) * .4;
                    Vec3 petal = start.add(Math.cos(angle) * radius, .15 + (i % 7) * .26, Math.sin(angle) * radius);
                    strand(pose, out, petal, petal.add(.12, .07, .14), Y, .05, 0,
                            shade(i % 3 == 0 ? 0xffecf4 : 0xf390c9, .85f));
                }
            }
            case PETAL_WARNING -> {
                Vec3 floor=start.add(0,-.87,0),stop=end.add(0,-.87,0);
                // Keep the ground warning while the blades rise along both sides of each lane.
                for(int sign:new int[]{-1,1}){
                    Vec3 offset=side.scale(sign*1.10);
                    strand(pose,out,floor.add(offset),stop.add(offset),side,.055,.055,shade(0xfabfe1,.88f));
                    int count=Math.max(1,Math.min(12,(int)(start.distanceTo(end)/1.6)));
                    for(int i=0;i<count;i++){
                        double rise=Math.clamp((time-i*.45)/5,0,1);
                        if(rise<=0)continue;
                        Vec3 base=floor.lerp(stop,(i+.5)/count).add(offset);
                        Vec3 blade=base.add(0,2.8*rise,0),shoulder=base.lerp(blade,.82);
                        tubeStroke(pose,out,base,shoulder,.085,.075,shade(0xf6b7dc,fade*.9f));
                        tubeStroke(pose,out,shoulder,blade,.075,0,shade(0xffeaf6,fade));
                    }
                }
                strand(pose,out,floor,stop,side,1.1,1.1,shade(0xe944a5,.12f));
            }
            case PETAL_SWEEP -> petalSweep(pose, out, start, end, forward, side, up, time, fade);
            case WATER_CAGE -> {
                double radius = visual.scale();
                energyOrb(pose, out, start, radius, time, 0x1261dd, 0x54d4ee, .33f);
                Vec3 last = null;
                for (int i = 0; i < 43; i++) {
                    double ratio = i / 42d, theta = ratio * Math.TAU * 2.8 + time * .16, y = 2 * ratio - 1;
                    double span = radius * Math.sqrt(1 - y * y);
                    Vec3 point = start.add(Math.cos(theta) * span, radius * y, Math.sin(theta) * span);
                    if (last != null) tubeStroke(pose, out, last, point, .061, .049, shade(0x8deeff, .78f));
                    last = point;
                }
                for (int i = -2; i <= 2; i++) {
                    ring(pose, out, start.add(0, radius * i * .36, 0), side, up, forward,
                            radius * Math.sqrt(1 - i * i * .16), shade(i % 2 == 0 ? 0x87ecff : 0x3896ef, .85f));
                }
                Vec3 axis = new Vec3(Math.sin(time * .09), 0, Math.cos(time * .09));
                ring(pose, out, start, axis, Y, axis.cross(Y), radius, 0xffb8faff);
            }
            case SWAP_DECOY -> {
                swapRock(pose, out, start, time, visual.scale() > .5);
            }
            case BLUE_END -> { }
            case KI_FLARE -> { }
            case DECAY_GRIP -> ring(pose, out, start.add(0, .15, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y,
                    .65, shade(0xa8b245, fade));
            case CAJA_BIND -> cajaSeal(pose, out, visual, start, end, time, fade);
            case HOLLOW_WARD -> {
                if (visual.scale() <= 0) burst(pose, out, start, time, fade, visual.effect(), 1);
            }
            case HOLLOW_ENTRY -> {
                if (visual.scale() == -4) {
                    Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
                    for (int wave = 0; wave < 3; wave++) {
                        float phase = Math.clamp((time - wave * 2) / 18, 0, 1);
                        float pulse = (float) Math.sin(Math.PI * phase);
                        if (pulse <= .02f) continue;
                        double radius = .4 + phase * 4.7;
                        ring(pose, out, start, x, z, Y, radius, shade(0x298bdf, .63f * pulse));
                        ring(pose, out, start.add(0, .06, 0), x, z, Y, radius * .96,
                                shade(0xa6eaff, .50f * pulse));
                    }
                } else if (visual.scale() == 0) burst(pose, out, start, time, fade, visual.effect(), 1);
                else discovery(pose, out, start, time, Math.round(visual.scale()));
            }
            case KI_AURA, BLOOD_ENTRY, SPIRIT_IMPACT ->
                    burst(pose, out, start, time, fade, visual.effect(),
                            visual.effect() == MagicNetwork.Effect.SPIRIT_IMPACT ? Math.max(1, start.distanceTo(end) / 2.6) : 1);
            case ZANPAKUTO_AWAKENING -> zanpakutoAwakening(pose, out, start, forward, side, up, time, visual.scale());
            case ZANPAKUTO_MEDITATION -> meditation(pose, out, start, time);
            case GETSUGA_ARC -> getsugaArc(pose, out, start, end, forward, side, up, time, fade, visual.scale());
            case GETSUGA_WAVE -> dramaticGetsuga(pose,out,start,end,forward,side,up,time,fade,visual.scale(),mask);
            case PROJECTILE_CONTACT -> projectileContact(pose, out, start, forward, side, up, time, fade, visual.scale());
            case CLASH_LINK -> {
                double r=Math.max(.12,Math.abs(visual.scale()));
                int color=visual.source() < -1 ? (~visual.source()) & 0xffffff : 0xd83e67;
                int light=(((color>>16&255)+255)/2<<16)|(((color>>8&255)+255)/2<<8)|((color&255)+255)/2;
                tubeStroke(pose,out,start,end,r*.84,r*.68,shade(color,.68f));
                tubeStroke(pose,out,start,end,r*.43,r*.30,shade(light,.88f));
                for(int k=0;k<3;k++){
                    Vec3 offset=side.scale(Math.cos(k*Math.TAU/3+time*.5)*r*.72).add(up.scale(Math.sin(k*Math.TAU/3+time*.5)*r*.72));
                    tubeStroke(pose,out,start.add(offset),end,r*.07,r*.025,shade(light,.66f));
                }
            }
            case SUPER_PLANET -> {
                if (visual.source() == dev.maxmod.SpacePlanets.EARTH_VISUAL) { earthGlobe(pose,out,start,visual.scale(),tick+time%1); break; }
                var body=dev.maxmod.CelestialBodies.forVisual(visual.source());
                if(body!=null){celestialGlobe(pose,out,start,visual.scale(),body);break;}
                // Smooth gold globe; identical material on every collectible planet.
                int rows=48,columns=64;double radius=visual.scale();
                for(int y=0;y<rows;y++)for(int x=0;x<columns;x++){
                    double a=(x+.5)*Math.TAU/columns,lat=Math.PI*((y+.5)/rows-.5);
                    float illumination=(float)Math.clamp(.60+.27*Math.cos(a-.85)*Math.cos(lat)+.10*Math.sin(lat),.20,1);
                    int c=shade(net.minecraft.util.ARGB.srgbLerp(illumination,0x99500d,0xffd46a)&0xffffff,1);
                    vertex(pose,out,spherePoint(start,radius,x,y,columns,rows),c);vertex(pose,out,spherePoint(start,radius,x+1,y,columns,rows),c);vertex(pose,out,spherePoint(start,radius,x+1,y+1,columns,rows),c);vertex(pose,out,spherePoint(start,radius,x,y+1,columns,rows),c);
                }
            }
            case DRAGON_SUMMON -> {
                float age=visual.scale();
                for(int i=0;i<7;i++){double a=i*Math.TAU/7+age*.022;energyOrb(pose,out,start.add(Math.cos(a)*2.1,.4,Math.sin(a)*2.1),.30+Math.sin(age*.15+i)*.05,age,0xe89516,0xffffa0,fade);}
                if(age>=80){double rise=Math.min(1,(age-80)/16d);Vec3 top=start.lerp(end,rise);double r=.30+.16*Math.sin(Math.PI*Math.min(1,(age-80)/80d));
                    smoothBeam(out,start,top,side,up,r*4,age,0xf0a82f,fade*.085f,0);
                    smoothBeam(out,start,top,side,up,r*2.0,age,0xffb947,fade*.25f,.025);
                    smoothBeam(out,start,top,side,up,r,age,0xffdd86,fade*.92f,.015);
                    smoothBeam(out,start,top,side,up,r*.38,age,0xfffff2,fade,0);
                    for(int k=0;k<4;k++){double t=((age*.022+k*.25)%1);ring(pose,out,start.add(0,.08+t*.45,0),new Vec3(1,0,0),new Vec3(0,0,1),Y,.4+t*3.8,shade(0xffd47c,(float)((1-t)*fade*.72)));}
                }
            }
            case DRAGON_WISH -> {if(visual.scale()>2.5f)superDragon(pose,out,start,time,fade);else wishDragon(pose,out,start,time,fade,visual.scale()>1.5f);}
            case GATE_PORTAL -> {if(!visual.origin().garganta())gateRift(pose,out,start,visual,tick+time%1);}
            case DIVINE_CHARGE -> {
                double r=.24+.10*Math.abs(visual.scale());boolean hakai=visual.scale()>1,base=visual.scale()<0;
                int dark=base?0x14103e:hakai?0x210d38:0x451033,hot=base?0xded9ff:hakai?0xb76afc:0xff7ebd;
                energyOrb(pose,out,start,r,time,dark,hot,fade);
                for(int k=0;k<4;k++){double a=k*Math.TAU/4+time*.09;Vec3 x=side.scale(Math.cos(a)).add(up.scale(Math.sin(a))),y=forward.cross(x);ring(pose,out,start,x,y,forward,r*(1.35+k*.12),shade(hot,fade*.44f));}
                for(int k=0;k<8;k++){double a=k*2.39996+time*.13;Vec3 d=side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));Vec3 at=start.add(d.scale(r*(1.5+.22*Math.sin(time*.3+k))));strand(pose,out,at,start.add(d.scale(r*.7)),forward,.024,.005,shade(base?0xd8d4ff:0xffd6eb,fade*.85f));}
            }
            case HAKAI_IMPACT -> {
                double progress=Math.clamp(time/28d,0,1),radius=.45+progress*1.25;
                energyOrb(pose,out,start,radius*(1-progress*.64),time,0x10051b,0xa552e6,fade);
                impactArcs(pose,out,start,forward,side,up,time*.55f,fade,.65,0x3d1459,0xd49bff);
                for(int k=0;k<30;k++){double a=k*2.39996,dy=Math.sin(k*1.79),rr=radius*(.4+progress);Vec3 at=start.add(Math.cos(a)*rr,dy*rr,Math.sin(a)*rr);strand(pose,out,at,at.add(Math.cos(a)*.18,.1+progress*.5,Math.sin(a)*.18),side,.05*(1-progress),.003,shade(k%3==0?0xf1d6ff:0x8e46c5,fade));}
            }
            case GOD_SPLIT -> divineCrescent(pose,out,start,end,forward,side,up,time,fade,visual.scale());
            case BLACK_KI_BEAM -> {
                boolean rose=visual.scale()>0;
                double r=Math.max(.15,Math.abs(visual.scale())),reach=Math.min(1,(time+1)/4d);
                Vec3 tip=start.lerp(end,reach);
                int dark=rose?0x4a103b:0x171044,mid=rose?0xcf307d:0x5545b4,bright=rose?0xff71bc:0xb1a6ff,white=rose?0xffe7f4:0xf2efff;
                smoothBeam(out,start,tip,side,up,r*1.26,time,dark,fade*.53f,.10);
                smoothBeam(out,start,tip,side,up,r,time,mid,fade*.96f,.075);
                smoothBeam(out,start,tip,side,up,r*.76,time,bright,fade,.035);
                smoothBeam(out,start,tip,side,up,r*.51,time,white,fade,0);
                // Rosé is a ragged, forward-streaming flame sheath; base is concentrated violet light.
                int streams=rose?10:4;
                for(int k=0;k<streams;k++){
                    Vec3 prev=null;
                    for(int i=0;i<=48;i++){
                        double t=i/48d,a=t*Math.TAU*(rose?2.2:3.0)-time*(rose?.61:.24)+k*Math.TAU/streams;
                        Vec3 radial=side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                        double rr=r*(1.04+(rose?.19:.045)*Math.sin(t*(rose?35:21)-time*.55+k));
                        Vec3 next=start.lerp(tip,t).add(radial.scale(rr));
                        if(prev!=null)strand(pose,out,prev,next,radial,rose?.065:.026,.006,shade(bright,fade*.78f));
                        prev=next;
                    }
                }
                if(reach>=1)energyOrb(pose,out,tip,r*.78,time,dark,white,fade*.86f);
            }
            case ROSE_AURA -> RoseAuraVisuals.world(out,visual,start,time,fade,Math.max(.75,start.distanceTo(end)/2.8));
            case DIVINE_SCYTHE -> { } // Actual hand-mounted geometry is submitted by DivineScytheLayer.
            case DIVINE_RIFT_FIELD -> divineRift(out,start,end,forward,side,up,time,fade,visual.scale());
            case CLASH_CORE -> {
                double r=Math.max(.35,Math.abs(visual.scale()));
                energyOrb(pose,out,start,r,time,0x392451,0xe6d9ff,.95f);
                for(int k=0;k<3;k++){
                    Vec3 x=k==0?side:k==1?up:forward,y=k==0?up:k==1?forward:side;
                    ring(pose,out,start,x,y,x.cross(y),r*(1.4+k*.18),shade(0xd2bcff,.8f));
                }
            }
            case GRAVITY_SOVEREIGN_FIELD -> sovereignField(pose,out,start,time,fade,visual.source());
            case BANKAI_RELEASE -> {
                if (visual.scale() < 0) innerWorldCurrents(pose, out, start, time, fade);
                else bankaiRelease(pose, out, start, time, fade);
            }
        }
    }

    private static void smoothBeam(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 side,Vec3 up,double radius,float time,int rgb,float alpha,double ripple){
        if(a.distanceToSqr(b)<.001)return;
        int bands=32,segments=40;
        for(int y=0;y<bands;y++)for(int x=0;x<segments;x++)for(int k=0;k<4;k++){
            double t=(y+(k>=2?1:0))/(double)bands,angle=(x+(k==1||k==2?1:0))*Math.TAU/segments;
            double rr=radius*(1+ripple*Math.sin(angle*5-t*21+time*.38))*Math.min(1,.52+t*12)*Math.min(1,.75+(1-t)*10);
            float light=(float)(.82+.18*Math.sin(angle*3+t*20-time*.5));
            int c=net.minecraft.util.ARGB.srgbLerp(light,0x481932,rgb)&0xffffff;
            out.vertex(a.lerp(b,t).add(side.scale(Math.cos(angle)*rr)).add(up.scale(Math.sin(angle)*rr)),shade(ripple==0?rgb:c,alpha),(float)(angle/Math.TAU),(float)(t*3));
        }
    }
    private static void divineCrescent(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 forward,Vec3 side,Vec3 up,float time,float fade,float scale){
        Vec3 axis=side.scale(.82).add(up.scale(.57)).normalize(),normal=forward.cross(axis).normalize();double reach=a.distanceTo(b),size=Math.min(2.4,reach*.45)*Math.max(.8,scale);
        Vec3 c=AnimeArtVisuals.slashCenter(a,b,time,true);
        // The two original blade faces alone can disappear edge-on; connect
        // the curved cutting edge with true depth geometry for the fallback.
        Vec3 previous=null;
        for(int i=0;i<=32;i++){
            double t=-1+2*i/32d,w=Math.max(0,1-t*t);
            Vec3 point=c.add(axis.scale(t*size)).subtract(forward.scale(t*t*size*.92));
            if(previous!=null)tubeStroke(pose,out,previous,point,.025+.065*w,.025+.065*w,shade(0xffb9df,fade));
            previous=point;
        }
        for(int face=0;face<2;face++)for(int i=0;i<64;i++)for(int k=0;k<4;k++){
            double t=-1+2*(i+(k==1||k==2?1:0))/64d,edge=k>=2?1:0,w=Math.pow(Math.max(0,1-t*t),.75);
            Vec3 point=c.add(axis.scale(t*size)).subtract(forward.scale(t*t*size*.92+edge*w*size*.34)).add(normal.scale((face==0?1:-1)*(.035+.065*w)));
            out.vertex(point,shade(edge==0?0xffb9df:0x7e164f,fade*(edge==0?1:.91f)));
        }
        for(int trail=0;trail<3;trail++)for(int i=0;i<44;i++)for(int k=0;k<4;k++){
            double t=-1+2*(i+(k==1||k==2?1:0))/44d,edge=k>=2?1:0,w=Math.max(0,1-t*t);
            Vec3 p=c.add(axis.scale(t*size*.93)).subtract(forward.scale(t*t*size*.92+w*(.16+trail*.13+edge*.08))).add(normal.scale(.12+trail*.045));
            out.vertex(p,shade(0xf65fa7,fade*.32f*(float)w));
        }
    }
    private static void divineRift(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 forward,Vec3 side,Vec3 up,float time,float fade,float width){
        double open=Math.min(1,(time+1)/12d)*Math.min(1,(240-time)/24d),w=width*.5*Math.max(0,open);
        // The damage window ends after 80 ticks; later geometry is visibly residual.
        float activeLight=1-.72f*(float)Math.clamp((time-80)/20d,0,1);
        // Intersecting jagged membranes create a true spatial fracture with depth.
        for(int plane=0;plane<3;plane++){
            Vec3 axis=up.scale(Math.cos(plane*Math.PI/3)).add(side.scale(Math.sin(plane*Math.PI/3)));
            for(int i=0;i<64;i++)for(int k=0;k<4;k++){
                double t=(i+(k==1||k==2?1:0))/64d,edge=k>=2?1:-1;
                double jag=.77+.15*Math.sin(t*59)+.08*Math.sin(t*107+plane),r=w*Math.pow(Math.sin(Math.PI*t),.65)*jag;
                Vec3 p=a.lerp(b,t).add(axis.scale(r*edge));out.vertex(p,shade(plane==0?0x17091f:0x34102e,fade*(plane==0?.86f:.52f)),(float)((edge+1)*.5),(float)(t*3+plane*.41));
            }
            for(int sign:new int[]{-1,1})for(int i=0;i<64;i++)for(int k=0;k<4;k++){
                double t=(i+(k==1||k==2?1:0))/64d,edge=k>=2?1:0,r=w*Math.pow(Math.sin(Math.PI*t),.65)*(.77+.15*Math.sin(t*59)+.08*Math.sin(t*107+plane));
                Vec3 p=a.lerp(b,t).add(axis.scale(sign*(r+edge*.065*open)));out.vertex(p,shade(edge==0?0xffb3df:0xc13786,fade*activeLight*(edge==0?.96f:.24f)));
            }
        }
    }

    /** Two-sided, volumetric aperture. Stable world orientation, animated edge, dense dark interior. */
    private static void gateRift(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 base, MagicNetwork.Visual visual, double clock){
        int color=visual.source() < -1 ? (~visual.source()) & 0xffffff : 0x3f9fee;
        double scale=Math.max(.85,visual.scale()),width=1.02*scale,height=1.65*scale;
        Vec3 center=base.add(0,height+.08,0);
        Vec3 across=new Vec3(1,0,0),normal=new Vec3(0,0,1);
        int n=80;
        for(int face=-1;face<=1;face+=2){
            double z=face*.12*scale;
            for(int band=0;band<5;band++)for(int i=0;i<n;i++){
                double a=i*Math.TAU/n,b=(i+1)*Math.TAU/n;
                double r0=band/5d,r1=(band+1)/5d;
                int c0=band==0?0xff070b17:band==1?0xff0c1528:band==2?shade(color,.25f):band==3?shade(color,.48f):shade(color,.80f);
                int c1=band==4?shade(color,.88f):band==3?shade(color,.65f):band==2?0xff101c35:0xff080d1b;
                Vec3 p0=gatePoint(center,across,normal,width,height,z,a,r0,clock),p1=gatePoint(center,across,normal,width,height,z,b,r0,clock),p2=gatePoint(center,across,normal,width,height,z,b,r1,clock),p3=gatePoint(center,across,normal,width,height,z,a,r1,clock);
                int tint=shade(color,1);
                out.vertex(p0,tint,(float)(8.5+Math.cos(a)*r0*.5),(float)(.5+Math.sin(a)*r0*.5));
                out.vertex(p1,tint,(float)(8.5+Math.cos(b)*r0*.5),(float)(.5+Math.sin(b)*r0*.5));
                out.vertex(p2,tint,(float)(8.5+Math.cos(b)*r1*.5),(float)(.5+Math.sin(b)*r1*.5));
                out.vertex(p3,tint,(float)(8.5+Math.cos(a)*r1*.5),(float)(.5+Math.sin(a)*r1*.5));
            }
            for(int i=0;i<n;i++){
                double a=i*Math.TAU/n,b=(i+1)*Math.TAU/n;
                Vec3 p=gatePoint(center,across,normal,width,height,z,a,1,clock),q=gatePoint(center,across,normal,width,height,z,b,1,clock);
                double flare=.05+.045*(.5+.5*Math.sin(i*2.7+clock*.13));
                tubeStroke(pose,out,p,q,flare*scale,flare*scale,shade(color,.88f));
                if(i%3!=0)tubeStroke(pose,out,p.add(normal.scale(face*.025)),q.add(normal.scale(face*.025)),.019*scale,.019*scale,shade(0xe8f5ff,.8f));
                if(i%8==0){Vec3 tip=gatePoint(center,across,normal,width,height,z,a+.09,1.17+.08*Math.sin(clock*.11+i),clock);tubeStroke(pose,out,p,tip,.052*scale,.005,shade(color,.65f));}
            }
            for(int k=0;k<6;k++){
                double phase=clock*.035+k*Math.TAU/6;Vec3 prev=null;
                for(int i=0;i<=24;i++){double t=i/24d,a=phase+t*2.7,r=.18+.73*t;Vec3 next=gatePoint(center,across,normal,width,height,z+face*.035,a,r,clock);if(prev!=null)tubeStroke(pose,out,prev,next,.012*scale,.009*scale,shade(color,(float)(.16+.4*t)));prev=next;}
            }
        }
        for(int i=0;i<n;i++){double a=i*Math.TAU/n,b=(i+1)*Math.TAU/n;Vec3 p=gatePoint(center,across,normal,width,height,-.12*scale,a,1,clock),q=gatePoint(center,across,normal,width,height,-.12*scale,b,1,clock),r=gatePoint(center,across,normal,width,height,.12*scale,b,1,clock),t=gatePoint(center,across,normal,width,height,.12*scale,a,1,clock);out.vertex(p,shade(color,.70f));out.vertex(q,shade(color,.70f));out.vertex(r,shade(color,.90f));out.vertex(t,shade(color,.90f));}
        for(int k=0;k<24;k++){double a=k*2.399963+clock*.012,r=1.10+.09*Math.sin(k*2.1+clock*.08);Vec3 pos=gatePoint(center,across,normal,width,height,.20*Math.sin(k*4.7),a,r,clock);tubeStroke(pose,out,pos,pos.add(0,.12*scale,0),.025*scale,.003,shade(color,.55f));}
    }
    private static Vec3 gatePoint(Vec3 center,Vec3 across,Vec3 normal,double width,double height,double z,double a,double radius,double clock){
        double edge=1+.065*Math.sin(a*7+.6)+.039*Math.sin(a*13+clock*.08)+.022*Math.sin(a*23-clock*.11);
        double x=Math.cos(a)*width*radius*edge,y=Math.sin(a)*height*radius*edge;
        return center.add(across.scale(x)).add(0,y,0).add(normal.scale(z+.04*Math.sin(a*5+clock*.04)*radius));
    }

    public static float meditationPose(int entity) {
        var level = Minecraft.getInstance().level;
        if (level == null) return 0;
        for (Active active : EFFECTS) {
            if (active.effect().source() != entity || active.effect().effect() != MagicNetwork.Effect.ZANPAKUTO_MEDITATION
                    || active.effect().scale() != 0) continue;
            long age = level.getGameTime() - active.startedAt();
            return Math.clamp(Math.min((age + 1) / 5f, (active.lifetime() - age) / 4f), 0, 1);
        }
        return 0;
    }

    private static void meditation(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 feet, float time) {
        float phase = Math.clamp(time / 24, 0, 1);
        float intensity = Math.min(1, time / 5 + .13f);
        Vec3 east = new Vec3(1, 0, 0), north = new Vec3(0, 0, 1);
        for (int band = 0; band < 3; band++) {
            double radius = 1.40 - band * .26 - phase * .28;
            ring(pose, out, feet.add(0, .03 + band * .04, 0), east, north, Y, radius,
                    shade(band == 0 ? 0xc3e1ff : 0x84b5e6, intensity * (.60f - band * .10f)));
            Vec3 prior = feet;
            for (int segment = 0; segment <= 20; segment++) {
                double t = segment / 20d;
                double angle = band * Math.TAU / 3 + t * Math.TAU * 1.3 - time * .21;
                double width = radius * (1 - t * .78);
                Vec3 next = feet.add(Math.cos(angle) * width, t * 1.24, Math.sin(angle) * width);
                if (segment > 0) tubeStroke(pose, out, prior, next, .019, .013,
                        shade(0xd8f4ff, intensity * (.34f + phase * .26f)));
                prior = next;
            }
        }
        if (phase > .75f) solidOrb(pose, out, feet.add(0, .92, 0), .19 + .76 * (phase - .75),
                false, shade(0xeaf9ff, .38f + (phase - .75f)));
    }

    private static void flashStepPressure(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 origin, Vec3 arrival,
                                          Vec3 forward, Vec3 side, float time, float fade, boolean bankai) {
        ring(pose, out, arrival.add(0, .055, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y, .33 + time * .14,
                shade(bankai ? 0xe83853 : 0xc5eaff, fade * .83f));
        silhouette(pose, out, origin, side, forward, shade(bankai ? 0x211320 : 0xe6f5ff, fade * fade * .56f));
        for (int pass : new int[]{-1, 1}) {
            Vec3 previous = origin.add(0, .95, 0);
            for (int section = 1; section <= 16; section++) {
                double t = section / 16d;
                Vec3 point = origin.lerp(arrival, t).add(0, .82 + .30 * Math.sin(t * Math.PI), 0)
                        .add(side.scale(pass * .33 * Math.sin(t * Math.PI + time * .16)));
                int tint = bankai ? (pass < 0 ? 0x281220 : 0xff526e) : (pass < 0 ? 0x6faafa : 0xedfcff);
                strand(pose, out, previous, point, Y, .023, .023, shade(tint, fade * .65f));
                previous = point;
            }
        }
    }

    private static void zanpakutoAwakening(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 hilt,
                                           Vec3 axis, Vec3 side, Vec3 up, float time, float release) {
        float phase = Math.clamp(time / 18, 0, 1);
        float reveal = Math.clamp((20 - time) / 12, 0, 1);
        double radius = release < 0 ? .30 - .20 * phase : .083 + .24 * phase;
        for (int ribbon = 0; ribbon < 2; ribbon++) {
            Vec3 previous = null;
            for (int step = 0; step <= 18; step++) {
                double t = step / 18d;
                double angle = t * Math.TAU * .79 + ribbon * Math.PI - time * .28;
                Vec3 at = hilt.add(axis.scale((t - .5) * .24)).add(side.scale(Math.cos(angle) * radius))
                        .add(up.scale(Math.sin(angle) * radius));
                double thickness = .019 * Math.sin(t * Math.PI);
                if (previous != null) tubeStroke(pose, out, previous, at, thickness, thickness,
                        shade(ribbon == 0 ? 0xf4ffff : 0x9dc4ed, reveal * .67f));
                previous = at;
            }
        }
    }

    private static void dramaticGetsuga(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
            Vec3 forward, Vec3 side, Vec3 up, float time, float fade, float profile,int mask) {
        boolean full = profile >= 1000;
        int band = (int)((profile - (full ? 1000 : 0)) / 100);
        boolean encoded = band >= 1 && band <= 3;
        boolean dangai = encoded ? band == 3 : profile < -8;
        boolean bankai = encoded ? band == 2 : profile < 0 && !dangai;
        double scale = encoded ? profile - (full ? 1000 : 0) - band * 100
                : dangai ? -profile - 8 : profile < -4 ? -profile - 4 : Math.abs(profile);
        scale = Math.clamp(scale, .5, 7.5);
        // Dense opaque material instead of translucent violet layers. A broad cross section
        // remains visible when the camera looks down the attack path.
        int body = dangai ? 0x07070c : bankai ? 0x030204 : 0x1553a0;
        int edge = dangai ? 0xd4d9ed : bankai ? 0xe21d39 : 0x81caff;
        int highlight = dangai ? 0xf2f5ff : bankai ? 0xff4b58 : 0xe5f6ff;
        double flight = Math.clamp((time + 1) / (full ? 20d : 12d), 0, 1);
        double growth = full ? .65 + .35 * Math.min(1, (time + 1) / 4d) : .83 + .17 * flight;
        double halfHeight = 2.65 * scale * growth;
        Vec3 blade = full ? up.scale(.97).add(side.scale(.24)).normalize()
                : up.scale(.78).add(side.scale(.63)).normalize();
        Vec3 cross = forward.cross(blade).normalize();
        // Lift the giant wave so its lower edge runs along the ground, not below it.
        Vec3 center = start.lerp(end, flight).add(up.scale(full ? halfHeight * .77 : 0));
        // Keep the leading surface at or behind the traced endpoint.
        double depth = halfHeight * (full ? .43 : .37);
        int slices = full ? 48 : 32, faces = 12;
        Vec3[] previous = null;
        for (int i = 0; i <= slices; i++) {
            double t = 2d * i / slices - 1;
            double taper = Math.pow(Math.max(0, 1 - t * t), .58);
            double ripple = 1 + .06 * Math.sin(t * 23 - time * .54) + .035 * Math.sin(t * 49 + time * .37);
            Vec3 axis = center.add(blade.scale(t * halfHeight))
                    .subtract(forward.scale(halfHeight * (.64 * t * t) + depth * taper));
            double width = halfHeight * (full ? .37 : .30) * taper * ripple;
            double thickness = depth * taper * ripple;
            Vec3[] section = new Vec3[faces];
            for (int k = 0; k < faces; k++) {
                double angle = k * Math.TAU / faces;
                section[k] = axis.add(cross.scale(Math.sin(angle) * width))
                        .add(forward.scale(Math.cos(angle) * thickness));
            }
            if (previous != null) {
                if((mask&1)!=0)pickCore(out);
                for (int k = 0; (mask&1)!=0&&k < faces; k++) {
                    int next = (k + 1) % faces;
                    int color = shade(body, fade);
                    vertex(pose,out,previous[k],color); vertex(pose,out,previous[next],color);
                    vertex(pose,out,section[next],color); vertex(pose,out,section[k],color);
                }
                // Rim along both transverse silhouettes, plus the crescent's trailing seam.
                // The face itself stays black; no bright additive core or white center line.
                if((mask&2)!=0)pickDetail(out);
                if((mask&2)!=0)for (int k : new int[]{3, 6, 9}) {
                    double rim = (.040 + .022 * taper) * scale;
                    tubeStroke(pose,out,previous[k],section[k],rim*2.5,rim*2.5,shade(edge,fade*.29f));
                    tubeStroke(pose,out,previous[k],section[k],rim,rim,shade(edge,fade));
                    if ((i+k)%5 != 0) tubeStroke(pose,out,previous[k],section[k],rim*.34,rim*.34,shade(highlight,fade*.85f));
                }
            }
            previous = section;
        }
        // Ragged tapering wakes behind the blade, with bounded geometry cost.
        if((mask&4)!=0)pickAccent(out);
        for(int i=0;(mask&4)!=0&&i<(full?18:8);i++) {
            double t = 2d*i/(full?17:7)-1;
            double taper = Math.max(0, 1-t*t);
            Vec3 at = center.add(blade.scale(t*halfHeight*.92))
                    .subtract(forward.scale(halfHeight*(.64*t*t+.55*taper)));
            Vec3 tail=at.subtract(forward.scale(halfHeight*(.15+.78*taper)))
                    .add(cross.scale(Math.sin(t*13+time*.22)*halfHeight*.12));
            tubeStroke(pose,out,at,tail,.035*scale,.003,shade(edge,fade*.48f));
        }
        if ((mask&4)!=0&&flight >= .95 && time < (full ? 29 : 20)) {
            double radius = halfHeight * (.42 + .035 * Math.max(0,time-(full?19:11)));
            ring(pose,out,end,side,up,forward,radius,shade(edge,fade*.55f));
        }
    }

    private static void sovereignField(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 feet,
            float time,float fade,int source) {
        var cast=MagicClient.pose(source);
        boolean surging=cast!=null && cast.spell().school()==Spell.School.GRAVITY;
        double age=time;
        float alpha=Math.max(.65f,fade);
        Vec3 center=feet.add(0,1.0,0);
        // Dark curved volume with luminous accretion arcs, rather than a generic spell halo.
        for(int ringIndex=0;ringIndex<4;ringIndex++) {
            double inclination=.23+ringIndex*.42;
            double heading=age*(ringIndex%2==0?.025:-.018)+ringIndex*1.23;
            Vec3 x=new Vec3(Math.cos(heading),0,Math.sin(heading));
            Vec3 y=new Vec3(-Math.sin(heading)*Math.cos(inclination),Math.sin(inclination),Math.cos(heading)*Math.cos(inclination));
            double radius=(2.05+ringIndex*.46)*(surging?.93:1);
            Vec3 pivot=center.add(0,(ringIndex-1.5)*.17,0);
            for(int n=0;n<48;n++) {
                double a=n*Math.TAU/48,b=(n+1)*Math.TAU/48;
                Vec3 pa=pivot.add(x.scale(Math.cos(a)*radius)).add(y.scale(Math.sin(a)*radius*.82));
                Vec3 pb=pivot.add(x.scale(Math.cos(b)*radius)).add(y.scale(Math.sin(b)*radius*.82));
                double bright=.3+.7*Math.pow(Math.max(0,Math.cos(a*3-age*.09+ringIndex)),2);
                tubeStroke(pose,out,pa,pb,.078,.078,shade(0x27123f,alpha*.84f));
                if(n%12<9) tubeStroke(pose,out,pa,pb,.026,.026,shade(ringIndex%2==0?0xc18aff:0x9370e8,alpha*(float)bright));
            }
        }
        // Small faceted fragments, irregular inclined orbits, no large identical cubes.
        for(int i=0;i<8;i++) {
            double a=age*(.034+i%3*.013)*(i%2==0?1:-1)+i*2.39996;
            double r=(1.6+i%4*.34)*(surging?.86:1);
            Vec3 point=center.add(Math.cos(a)*r,Math.sin(a*1.4+i)*(.35+i%3*.22),Math.sin(a)*r*.85);
            Vec3 axis=new Vec3(Math.cos(a),.55*Math.sin(age*.07+i),Math.sin(a)).normalize();
            Vec3 cross=perpendicular(axis), other=axis.cross(cross);
            double size=.12+i%3*.042;
            Vec3 tip=point.add(axis.scale(size*1.35)),bottom=point.subtract(axis.scale(size*.85));
            for(int k=0;k<5;k++) {
                double u=k*Math.TAU/5,v=(k+1)*Math.TAU/5;
                Vec3 pa=point.add(cross.scale(Math.cos(u)*size)).add(other.scale(Math.sin(u)*size*.76));
                Vec3 pb=point.add(cross.scale(Math.cos(v)*size)).add(other.scale(Math.sin(v)*size*.76));
                int color=shade(k%2==0?0x514052:0x84728b,alpha);
                vertex(pose,out,tip,color);vertex(pose,out,pa,color);vertex(pose,out,pb,color);vertex(pose,out,pb,color);
                vertex(pose,out,bottom,color);vertex(pose,out,pb,color);vertex(pose,out,pa,color);vertex(pose,out,pa,color);
                if(k==1)tubeStroke(pose,out,pa,pb,.014,.014,shade(0xcf9dff,alpha*.8f));
            }
            Vec3 tail=center.add(Math.cos(a-.28)*r,point.y-center.y,Math.sin(a-.28)*r*.85);
            tubeStroke(pose,out,tail,point,.009,.026,shade(0xa37aec,alpha*.45f));
        }
        for(int i=0;i<16;i++) {
            double t=(age*.025+i*.173)%1,a=i*2.39996+age*.025;
            double r=3.8*(1-t)+.55;
            Vec3 outer=center.add(Math.cos(a)*r,Math.sin(a*2)*r*.31,Math.sin(a)*r);
            double nr=r*.81;
            Vec3 inner=center.add(Math.cos(a+.18)*nr,Math.sin(a*2+.12)*nr*.31,Math.sin(a+.18)*nr);
            tubeStroke(pose,out,outer,inner,.009,.031,shade(0xcab0ff,alpha*(float)Math.sin(t*Math.PI)*.67f));
        }
        ring(pose,out,feet.add(0,.08,0),new Vec3(1,0,0),new Vec3(0,0,1),Y,3.35,shade(0x6945ac,alpha*.75f));
    }

    private static void getsugaArc(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                                   Vec3 forward, Vec3 side, Vec3 up, float time, float fade, float profile) {
        double travel = Math.min(1, (time + 1) / 8d);
        boolean dark = profile < 0;
        boolean dangai = profile < -4;
        boolean hollow = profile <= -3 && !dangai;
        double scale = profile == 0 ? 1 : dangai ? -profile - 4 : hollow ? -profile - 2 : Math.abs(profile);
        Vec3 diagonal = side.scale(.77).add(up.scale(.64)).normalize();
        Vec3 bladeUp = forward.cross(diagonal);
        for (int layer = 0; layer < 3; layer++) {
            Vec3 center = start.lerp(end, travel).subtract(forward.scale(layer * .34));
            double length = (1.14 + travel * .5) * (1 - layer * .13) * scale;
            Vec3 prior = null;
            for (int i = -13; i <= 13; i++) {
                double t = i / 13d;
                Vec3 point = center.add(diagonal.scale(t * length))
                        .subtract(forward.scale(t * t * length * 1.42))
                        .add(bladeUp.scale((hollow ? .16 : .035) * Math.sin(i * .8 - time * .53 + layer)));
                if (prior != null) {
                    double width = (.025 + .19 * (1 - t * t)) * (1 - layer * .17) * fade * scale;
                    int material = dangai ? (layer == 0 ? 0x0b0a10 : 0x55576c)
                            : dark ? (layer == 0 ? 0x220e1a : 0x971e3d) : (layer == 0 ? 0x174b84 : 0x388dcf);
                    tubeStroke(pose, out, prior, point, width, width * .95,
                            shade(material, fade * (1 - layer * .22f)));
                    tubeStroke(pose, out, prior.add(bladeUp.scale(.045)), point.add(bladeUp.scale(.045)),
                            width * .46, width * .40, shade(dangai ? 0xe2e4ef
                                    : dark ? (layer == 0 ? 0xffb0be : 0xee375a) : 0xeefcff,
                                    fade * (1 - layer * .28f)));
                }
                prior = point;
            }
        }
    }

    private static void innerWorldCurrents(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, float time, float fade) {
        for (int flow = 0; flow < 7; flow++) {
            double heading = flow * Math.TAU / 7;
            Vec3 tangent = new Vec3(Math.cos(heading), 0, Math.sin(heading));
            Vec3 radial = tangent.cross(Y);
            Vec3 prior = null;
            for (int segment = 0; segment <= 22; segment++) {
                double t = segment / 22d;
                double crest = t * 6.5 - time * .14 + flow;
                Vec3 at = center.add(radial.scale(6 + 1.45 * Math.sin(crest)))
                        .add(tangent.scale(22 * t - 11 + time * .17))
                        .add(0, .30 + (flow % 3) * .62 + .27 * Math.cos(crest), 0);
                if (prior != null) {
                    float opacity = (float)Math.sin(Math.PI * t) * fade;
                    tubeStroke(pose, out, prior, at, .09, .055, shade(0x151319, opacity * .64f));
                    tubeStroke(pose, out, prior.add(0, .05, 0), at.add(0, .05, 0),
                            .016, .012, shade(0xe9e7ef, opacity * .75f));
                }
                prior = at;
            }
        }
    }

    private static void bankaiRelease(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 feet, float time, float fade) {
        Vec3 east = new Vec3(1, 0, 0), north = new Vec3(0, 0, 1);
        float phase = Math.clamp(time / 18f, 0, 1);
        for (int ribbon = 0; ribbon < 5; ribbon++) {
            Vec3 previous = feet;
            for (int step = 0; step <= 20; step++) {
                double t = step / 20d;
                double angle = ribbon * Math.TAU / 5 + t * 7.4 - time * .28;
                double radius = (1.65 - phase * 1.10) * (1 - t * .51);
                Vec3 at = feet.add(Math.cos(angle) * radius, .08 + t * 2.1, Math.sin(angle) * radius);
                if (step > 0) {
                    tubeStroke(pose, out, previous, at, .052, .038, shade(0x1c1421, fade * .93f));
                    tubeStroke(pose, out, previous.add(0, .034, 0), at.add(0, .034, 0), .016, .012,
                            shade(mixColor(0xd6eeff, 0xf83857, phase), fade));
                }
                previous = at;
            }
        }
        if (time > 11) ring(pose, out, feet.add(0, .08, 0), east, north, Y,
                .43 + (time - 11) * .21, shade(0xe6304d, fade));
    }

    private static void discovery(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 feet, float age, int channels) {
        float progress = Mth.clamp(age / 32, 0, 1);
        float fade = Math.min(1, Math.min(age / 4, (34 - age) / 5));
        Vec3 heart = feet.add(0, .95, 0);
        for (int layer = 0; layer < 3; layer++) {
            int hue = channels == 1 || channels == 3 && layer == 1 ? 0x8f52ee : 0xff3654;
            double radius = (1.85 - 1.60 * progress) * (1 + .22 * layer);
            double tilt = (layer - 1) * .88;
            Vec3 horizontal = new Vec3(Math.cos(age * .071 + layer), 0, Math.sin(age * .071 + layer));
            Vec3 second = horizontal.cross(Y).scale(Math.cos(tilt)).add(Y.scale(Math.sin(tilt)));
            ring(pose, out, heart, horizontal, second, horizontal.cross(second), radius, shade(hue, fade * .76f));
            for (int spark = 0; spark < 7; spark++) {
                double turn = (spark + layer * .15) * Math.TAU / 7 - age * .17;
                Vec3 radial = horizontal.scale(Math.cos(turn)).add(second.scale(Math.sin(turn)));
                Vec3 tip = heart.add(radial.scale(radius));
                Vec3 tail = heart.add(radial.scale(radius * 1.48)).add(second.scale(.14));
                tubeStroke(pose, out, tail, tip, .007, .025, shade(hue, fade));
            }
        }
        solidOrb(pose, out, heart, .13 + progress * .19, false, shade(0x160b1d, fade * .93f));
    }

    private static void explosionCharge(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 feet, float time, float progress, double playerScale) {
        Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
        double size = (1.5 + progress * 3.4) * playerScale;
        auraShell(pose, out, feet, (.76 + progress * 1.27) * playerScale, (2.8 + progress * 5.1) * playerScale, time, 0xffc12f, .55f);
        for (int i = 0; i < 3; i++) {
            double pulse = Mth.frac(time * .074f + i / 3f);
            float alpha = (float) (Math.sin(pulse * Math.PI) * (.30 + progress * .55));
            ring(pose, out, feet.add(0, .08 + pulse * .8 * progress, 0), x, z, Y,
                    size * (.37 + .75 * pulse), shade(i == 0 ? 0xfff7bd : 0xffac35, alpha));
        }
        for (int i = 0; i < 24; i++) {
            double angle = i * Math.TAU / 24 + time * (.014 + progress * .043);
            double pulse = Mth.frac(time * .087f + i * .183f);
            Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 base = feet.add(radial.scale(size * (.50 + pulse * .48))).add(0, .05, 0);
            Vec3 peak = feet.add(radial.scale(size * (.53 + pulse * .23))).add(0,
                    .28 + (.7 + progress * 6.5) * Math.sin(Math.PI * pulse), 0);
            tubeStroke(pose, out, base, peak, .045 + .17 * progress, 0,
                    shade(i % 4 == 0 ? 0xffffe8 : 0xffca55, .72f + progress * .2f));
        }
        if (progress > .72f) {
            rayBurst(pose, out, feet.add(0, .6, 0), time, 2.4 + progress * 1.6, 17,
                    0xf69e37, 0xfff8c5, Math.min(.9f, (progress - .72f) * 4));
        }
    }

    private static void explosionWave(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, float time, float reach) {
        Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
        double radius = Math.min(reach, 1 + time / Spell.FINAL_EXPLOSION_RING_TICKS);
        float fade = 1 - Mth.clamp((time - reach * Spell.FINAL_EXPLOSION_RING_TICKS) / 28, 0, 1);
        if (time < 14) {
            float flash = 1 - time / 14;
            energyOrb(pose, out, center, Math.min(radius, 2.7 + time * .21), time, 0xffb62c, 0xffffee, flash * .78f);
            rayBurst(pose, out, center, time, 3.2 + time * .29, 24, 0xeb9529, 0xffffcf, flash);
        }
        energyOrb(pose, out, center, radius, time, 0xc47718, 0xffd982, fade * .10f);
        for (int latitude = -3; latitude <= 3; latitude++) {
            double inclination = latitude * Math.PI / 8;
            ring(pose, out, center.add(0, Math.sin(inclination) * radius, 0), x, z, Y,
                    Math.cos(inclination) * radius, shade(latitude == 0 ? 0xfff2ad : 0xffb84f, fade * .70f));
        }
        for (int longitude = 0; longitude < 4; longitude++) {
            double angle = longitude * Math.PI / 4 + time * .020;
            Vec3 edge = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            ring(pose, out, center, edge, Y, edge.cross(Y), radius, shade(0xffdf83, fade * .53f));
        }
        for (int i = 0; i < 64; i++) {
            double angle = i * Math.TAU / 64;
            double nextAngle = (i + 1) * Math.TAU / 64;
            double flicker = .45 + .55 * Math.abs(Math.sin(time * .18 + i * 2.4));
            Vec3 normal = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 nextNormal = new Vec3(Math.cos(nextAngle), 0, Math.sin(nextAngle));
            Vec3 surface = center.add(normal.scale(radius - .3 + flicker * .42)).add(0, -.44, 0);
            Vec3 next = center.add(nextNormal.scale(radius - .3 + flicker * .42)).add(0, -.44, 0);
            double height = (.95 + radius * .17) * flicker;
            Vec3 crest = surface.add(normal.scale(-.6 - flicker * .9)).add(0, height, 0);
            Vec3 nextCrest = next.add(nextNormal.scale(-.6 - flicker * .9)).add(0, height * .79, 0);
            int lower = shade(i % 4 == 0 ? 0xffdf62 : 0xffa12b, fade * .35f);
            int upper = shade(0xffef95, fade * .018f);
            vertex(pose, out, surface, lower);
            vertex(pose, out, next, lower);
            vertex(pose, out, nextCrest, upper);
            vertex(pose, out, crest, upper);
            tubeStroke(pose, out, surface, crest, .06 + flicker * .19, 0,
                    shade(i % 4 == 0 ? 0xffffe6 : 0xfab52f, fade * .84f));
        }
    }

    private static void crescentFang(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 forward,
                                     Vec3 side, Vec3 up, float time, float fade, float scale) {
        Vec3 center = start.lerp(end, Math.min(1, (time + 1) / 6));
        Vec3 prior = null;
        for (int i = -12; i <= 12; i++) {
            double fraction = i / 12.0;
            Vec3 point = center.add(side.scale(fraction * (1.0 + time * .055) * scale))
                    .subtract(forward.scale(fraction * fraction * scale * .9))
                    .add(up.scale(.46 * fraction * scale));
            if (prior != null) {
                double width = (.21 - .16 * Math.abs(fraction)) * fade * scale;
                tubeStroke(pose, out, prior, point, width, width, shade(0x5ae7bf, fade));
                tubeStroke(pose, out, prior.add(up.scale(.05)), point.add(up.scale(.05)), width * .40, width * .4,
                        shade(0xecfff4, fade));
            }
            prior = point;
        }
    }

    private static void crossFang(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 forward,
                                  Vec3 side, Vec3 up, float time, float fade) {
        double ease = 1 - Math.pow(1 - Math.min(1, (time + 1) / 10), 2);
        Vec3 head = start.lerp(end, ease);
        for (int sign : new int[]{-1, 1}) {
            Vec3 diagonal = up.add(side.scale(sign)).normalize();
            for (int layer = 0; layer < 3; layer++) {
                Vec3 center = head.subtract(forward.scale(layer * 1.13));
                double width = (1.65 + ease * 2.38) * (1 - layer * .16);
                Vec3 left = center.subtract(diagonal.scale(width)), right = center.add(diagonal.scale(width));
                float opacity = fade * (1 - layer * .23f);
                tubeStroke(pose, out, left, center, .024, .34 * fade, shade(0x308878, opacity));
                tubeStroke(pose, out, center, right, .34 * fade, .024, shade(0x308878, opacity));
                tubeStroke(pose, out, left, right, .095 * opacity, .04, shade(0xebfff8, opacity));
            }
        }
        if (time < 17) rayBurst(pose, out, head, time, 2 + ease * 2, 22, 0x306b62, 0xe8fff3, fade * .80f);
    }

    private static void helix(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 side,
                              Vec3 up, float time, double radius, int color, float fade) {
        int segments = Math.min(90, Math.max(12, (int) (start.distanceTo(end) * 4.4)));
        Vec3 previous = null;
        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;
            double angle = i * .65 - time * .30;
            Vec3 outward = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 point = start.lerp(end, t).add(outward.scale(radius * (.75 + .25 * Math.sin(t * Math.PI))));
            if (previous != null) strand(pose, out, previous, point, outward, .06, .034, shade(color, fade));
            previous = point;
        }
    }

    private static void gravityOrb(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, float time, float radius) {
        energyOrb(pose, out, center, radius * .72, time, 0x081452, 0x68f9ff, 1);
        energyOrb(pose, out, center, radius * 1.06, -time, 0x123bff, 0x91fbff, .29f);
        for (int arm = 0; arm < 10; arm++) {
            Vec3 axis = radial(arm, 10);
            Vec3 tangent = perpendicular(axis);
            Vec3 normal = axis.cross(tangent);
            double flow = Mth.frac(time * .071 + arm * .291);
            Vec3 last = null;
            for (int i = 0; i <= 9; i++) {
                double t = i / 9.0;
                double progress = Mth.clamp(flow + t * .30, 0, 1);
                double reach = radius * .78 + 3.1 * Math.pow(1 - progress, 1.25);
                double turn = progress * 1.9 + time * .05;
                Vec3 point = center.add(axis.scale(.62 * reach))
                        .add(tangent.scale(Math.cos(turn) * .78 * reach))
                        .add(normal.scale(Math.sin(turn) * .78 * reach));
                if (last != null) {
                    double width = .014 + .057 * Math.sin(t * Math.PI);
                    tubeStroke(pose, out, last, point, width, width * .77,
                            shade(arm % 3 == 0 ? 0xd2ffff : 0x4888ff, (float) (.92 * Math.sin(t * Math.PI))));
                }
                last = point;
            }
        }
    }

    private static void reversalOrb(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 forward,
                                    Vec3 side, Vec3 up, float time, float fade, boolean combo) {
        if (time < Spell.RED_ORB_FLIGHT) {
            double flight = Mth.clamp((time - 1.8) / 4, 0, 1);
            Vec3 origin = start.lerp(end, .075).add(side.scale(.20 * (1 - flight)));
            Vec3 core = origin.lerp(end, flight);
            double radius = .19 + Math.min(time, 1.8) * .11;
            energyOrb(pose, out, core, radius, time, 0x680315, 0xff6170, 1);
            energyOrb(pose, out, core, radius * 1.28, time, 0xdb0825, 0xffc6ce, .40f);
            if (flight < .2) {
                double convergence = Math.clamp(time / 2.6, 0, 1);
                for (int strand = 0; strand < 5; strand++) {
                    double angle = strand * Math.TAU / 5 + time * .32;
                    Vec3 spoke = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                    Vec3 tip = core.add(spoke.scale(radius * (1.5 + 2 * (1 - convergence))));
                    Vec3 bend = core.lerp(tip, .55).subtract(forward.scale(.11 * (1 - convergence)));
                    tubeStroke(pose, out, tip, bend, .006, .025, shade(0xab1735, fade));
                    tubeStroke(pose, out, bend, core, .025, .012, shade(0xffa0a9, fade));
                }
            }
            rayBurst(pose, out, core, time, radius * 2.0, 8, 0x9e0225, 0xff7683, .81f);
            Vec3 wake = origin.lerp(end, Math.max(0, flight - .32));
            tubeStroke(pose, out, wake, core, .016, radius * .56, shade(0xff2342, .8f));
            return;
        }
        if (combo) return;
        float age = time - Spell.RED_ORB_FLIGHT;
        double radius = .5 + age * .185;
        if (age < 5) energyOrb(pose, out, end, .41 + age * .105, time, 0xcd1037, 0xffefe6, fade);
        rayBurst(pose, out, end, age, radius, 15, 0x900019, 0xff6375, fade);
        ring(pose, out, end, side, up, forward, radius, shade(0xff5369, fade));
        ring(pose, out, end, side, forward, up, radius * .77, shade(0xf91c42, fade * .75f));
        for (int layer = 1; layer <= 3; layer++) {
            double release = Math.max(0, age - layer * 1.4);
            if (release == 0) continue;
            Vec3 center = end.add(forward.scale(release * .12));
            ring(pose, out, center, side, up, forward, .32 + release * .23,
                    shade(0xff526d, fade * (.62f - layer * .13f)));
        }
    }

    private static void purpleCharge(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 forward,
                                     Vec3 side, Vec3 up, float time, float radius) {
        boolean direct = radius == Spell.DIRECT_PURPLE_RADIUS;
        if(direct){
            double progress=Mth.clamp(time/Spell.DIRECT_PURPLE_WINDUP,0,1);
            double join=Mth.clamp((progress-.15)/.60,0,1);join=join*join*(3-2*join);
            double spread=1.12*(1-join)+.045;
            Vec3 blue=center.add(side.scale(spread)).add(up.scale(.18*(1-join)));
            Vec3 red=center.subtract(side.scale(spread)).subtract(up.scale(.18*(1-join)));
            float separate=(float)(1-join);
            if(separate>.03f){
                energyOrb(pose,out,blue,.25+progress*.12,time,0x132cae,0x97eaff,separate);
                energyOrb(pose,out,red,.25+progress*.12,-time,0x960e35,0xff8c9d,separate);
                arcBolt(pose,out,blue,center,time,.10,.022,0x62aaff,separate);
                arcBolt(pose,out,red,center,-time,.10,.022,0xff4774,separate);
            }
            double core=.13+.74*join;
            purpleCore(pose,out,center,forward,side,up,core,time,(float)(.32+.64*join));
            for(int i=0;i<3;i++){
                double a=time*.16+i*Math.TAU/3;
                Vec3 axis=side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                Vec3 normal=axis.cross(forward).normalize();
                ring(pose,out,center,axis,forward,normal,core*(1.19+i*.09),shade(i==0?0xffd7ff:0x9061ee,(float)(.30+.37*join)));
            }
            return;
        }
        int lead = Spell.RED_ORB_FLIGHT;
        if (time < lead) return;
        boolean nuke = radius > Spell.HOLLOW_PURPLE_RADIUS;
        int windup = direct ? Spell.DIRECT_PURPLE_WINDUP : nuke ? Spell.HOLLOW_NUKE_WINDUP : Spell.HOLLOW_PURPLE_WINDUP;
        double progress = Mth.clamp((time - lead) / (windup - lead), 0, 1);
        double angle = progress * Math.TAU + .55;
        Vec3 axis = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
        double orbit = (direct ? 2.4 : nuke ? 8 : 4.6) * Math.pow(1 - progress, 1.1);
        Vec3 blue = center.add(axis.scale(orbit)), red = center.subtract(axis.scale(orbit));
        energyOrb(pose, out, blue, .33, time, 0x0732bd, 0x8bfbff, (float) (1 - progress * .65));
        energyOrb(pose, out, red, .31, time, 0x870419, 0xff6871, (float) (1 - progress * .65));
        tubeStroke(pose, out, blue, center, .045, .13, shade(0x61a3ff, .88f));
        tubeStroke(pose, out, red, center, .045, .13, shade(0xff4c73, .88f));
        if (direct) purpleCore(pose, out, center, forward, side, up, .18 + .69 * progress, time, .96f);
        else energyOrb(pose, out, center, .32 + (nuke ? 4.56 : 2.28) * progress, time, 0x360361, 0xfbd9ff, .97f);
        rayBurst(pose, out, center, time, 5.4 * (.35 + progress), 24, 0x6320aa, 0xecc0ff, .81f);
        ring(pose, out, center.add(0, -.85, 0), side, forward, up, direct ? 1 + progress * .6 : radius - .05,
                shade(0xc67cf8, .33f + .28f * (float) progress));
    }

    private static void purpleCore(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 forward,
                                   Vec3 side, Vec3 up, double radius, float time, float alpha) {
        solidOrb(pose, out, center, radius * .66, false, shade(0x1b082c, alpha));
        energyOrb(pose, out, center, radius, time, 0x551699, 0xeeadff, alpha * .65f);
        for (int ribbon = 0; ribbon < 4; ribbon++) {
            double angle = ribbon * Math.TAU / 4 + time * (ribbon % 2 == 0 ? .17 : -.12);
            Vec3 axis = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 bank = forward.add(up.scale(.23 * Math.sin(angle * 2))).normalize();
            Vec3 previous = null;
            int samples = dev.maxmod.CurseBalance.trailSegments();
            for (int sample = 0; sample <= samples; sample++) {
                double phase = sample * Math.TAU / samples;
                double contour = radius * (.88 + .10 * Math.sin(phase * 3 + time * .28 + ribbon));
                Vec3 next = center.add(axis.scale(Math.cos(phase) * contour)).add(bank.scale(Math.sin(phase) * contour));
                if (previous != null)
                    tubeStroke(pose, out, previous, next, radius * .022, radius * .019,
                            shade(ribbon % 2 == 0 ? 0xd77aff : 0x9a59ef, alpha * .59f));
                previous = next;
            }
        }
    }

    private static void purpleImpact(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 forward,
                                     Vec3 side, Vec3 up, float time, float fade, float profile) {
        double reach = Math.abs(profile);
        if(profile<0){
            // Ordinary projectile impact: directional compression, expanding rings and short ionized fragments.
            double phase=Mth.clamp(time/24,0,1), expansion=1-Math.pow(1-phase,2);
            double r=Math.max(.25,reach*expansion);
            if(time<9)purpleCore(pose,out,center,forward,side,up,.90*(1-time/10),time,fade);
            for(int i=0;i<3;i++){
                double delay=Mth.clamp((time-i*2.4)/23,0,1);
                if(delay<=0)continue;
                double wave=reach*(1-Math.pow(1-delay,2.3));
                Vec3 plane=center.add(forward.scale(i*.23+delay*.6));
                ring(pose,out,plane,side,up,forward,wave,shade(i==0?0xffddff:i==1?0xb77dff:0x6d3dba,fade*(1-(float)delay*.5f)));
            }
            if(time<15) for(int i=0;i<16;i++){
                double a=i*Math.TAU/16+time*.035;
                Vec3 axis=side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                Vec3 point=center.add(axis.scale(r*.82)).add(forward.scale(phase*(i%3-1)));
                tubeStroke(pose,out,point,point.subtract(axis.scale(.28+phase*.4)),.034,.008,shade(i%3==0?0xffe6ff:0xa76df7,fade));
            }
            return;
        }
        double growth = 1 - Math.pow(1 - Mth.clamp(time / 31, 0, 1), 2.4);
        double radius = reach * (.11 + .89 * growth);
        if (profile < 0 && time < 8)
            purpleCore(pose, out, center, forward, side, up, .92 * (1 - time / 9), time, fade);
        if (time < 15) {
            float flash = 1 - time / 15;
            energyOrb(pose, out, center, .8 + Math.sin(time / 15 * Math.PI) * 2.3, time, 0x6611b3, 0xffffff, flash);
            energyOrb(pose, out, center, radius * .94, -time, 0x4a059b, 0xf4bfff, flash * .23f);
        }
        for (int front = 0; front < 3; front++) {
            double wave = radius * (1 - front * .14);
            int color = front == 0 ? 0xf7dbff : front == 1 ? 0x9846f3 : 0x501cae;
            ring(pose, out, center.add(up.scale(-.25 - front * .23)), side, forward, up, wave, shade(color, fade));
            ring(pose, out, center, side, up, forward, wave * .72, shade(color, fade * .74f));
        }
        rayBurst(pose, out, center, time, radius * 1.13, 32, 0x290941, 0xe4a6ff, fade);
        for (int i = 0; i < 18; i++) {
            Vec3 ray = radial(i, 18);
            Vec3 fragment = center.add(ray.scale(radius * (.68 + i % 4 * .12)));
            double size = .10 + i % 4 * .046;
            tubeStroke(pose, out, fragment, fragment.add(ray.scale(size * 4)), size, 0,
                    shade(i % 4 == 0 ? 0xffeaff : 0xa270f4, fade * .75f));
        }
    }

    private static void blackFlash(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, float time, float fade) {
        fade *= dev.maxmod.CurseBalance.flashIntensity();
        if (fade <= 0) return;
        double radius = 1.05 + time * .143;
        if (time < 5) energyOrb(pose, out, center, .26 + time * .052, time, 0x090510, 0x77283d, fade);
        int fragments = dev.maxmod.CurseBalance.flashFragments();
        for (int i = 0; i < fragments; i++) {
            Vec3 ray = radial(i, fragments), edge = perpendicular(ray);
            Vec3 normal = ray.cross(edge);
            double length = radius * (.64 + (i * 7 % 13) * .06);
            double flicker = .82 + .18 * Math.sin(time * .9 + i);
            Vec3 point = center.add(ray.scale(.11 * length));
            for (int joint = 1; joint <= 5; joint++) {
                double t = joint / 5.0;
                double bend = ((i + joint) % 2 == 0 ? 1 : -1) * .16 * Math.sin(Math.PI * t) * flicker;
                Vec3 next = center.add(ray.scale(t * length)).add(edge.scale(bend * length))
                        .add(normal.scale(length * .08 * Math.sin(i + joint * 2.1)));
                double width = .108 * (1 - (joint - 1) / 5.0);
                tubeStroke(pose, out, point, next, width, Math.max(0, width - .022), shade(0x140810, fade));
                Vec3 rim = normal.scale(width * .6);
                tubeStroke(pose, out, point.add(rim), next.add(rim), width * .29, width * .19,
                        shade(joint % 3 == 0 ? 0xff838e : 0xff2042, fade * .90f));
                if (joint == 3 && i % 3 == 0) {
                    Vec3 branch = next.add(ray.scale(length * .19)).add(edge.scale(length * .31));
                    tubeStroke(pose, out, next, branch, .034, 0, shade(0xf43555, fade));
                }
                point = next;
            }
        }
        Vec3 axis = radial(2, 5), tangent = perpendicular(axis);
        ring(pose, out, center, tangent, axis.cross(tangent), axis, radius * .79, shade(0xff324b, fade * .72f));
    }

    private static void punchTrail(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 side,
                                   Vec3 up, float time, float fade, float hand) {
        Vec3 fist = start.add(side.scale(Math.copySign(.40, hand))).subtract(up.scale(.32));
        Vec3 lead = fist.lerp(end, Math.min(1, (time + 1) / 2));
        tubeStroke(pose, out, fist, lead, .21 * fade, .055, shade(0xffa724, fade));
        tubeStroke(pose, out, fist.lerp(lead, .25), lead, .10 * fade, .030, shade(0xffffce, fade));
        if (Math.abs(hand) > 1 && time > .8f) {
            rayBurst(pose, out, end, time, .48 + time * .11, 9, 0xffa520, 0xffffb1, fade);
        }
    }

    private static void scoringCut(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center,
                                   Vec3 axis, double length, double width, float fade) {
        Vec3 from = center.subtract(axis.scale(length));
        Vec3 to = center.add(axis.scale(length));
        tubeStroke(pose, out, center, from, width * 1.7, 0, shade(0x25091a, fade));
        tubeStroke(pose, out, center, to, width * 1.7, 0, shade(0x25091a, fade));
        tubeStroke(pose, out, center, from, width * .57, 0, shade(0xffeeed, fade));
        tubeStroke(pose, out, center, to, width * .57, 0, shade(0xffeeed, fade));
    }

    static double auraSize(MagicNetwork.Visual visual) {
        return Math.clamp(visual.end().distanceTo(visual.start()) / 2.8, .15, 8);
    }

    private static void wind(PoseStack.Pose pose, SpellSurfaces.Writer out, MagicNetwork.Visual visual,
                             Vec3 start, Vec3 end, Vec3 forward, Vec3 side, Vec3 up, float time, float fade, long tick,int mask) {
        if (visual.effect() == MagicNetwork.Effect.JET_STREAM_CURRENT) {
            boolean advanced = visual.scale() < 0;
            double size = Math.abs(visual.scale());
            for (int layer = 0; layer < (advanced ? 2 : 1); layer++) {
                if((mask&(1<<layer))==0)continue;
                Vec3 previous = null;
                for (int step = 0; step <= 30; step++) {
                    double t = step / 30.0;
                    double angle = t * Math.TAU * 1.55 + tick * (layer == 0 ? .30 : -.17);
                    Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                    Vec3 point = start.add(0, (t - .55) * size * 1.7, 0)
                            .add(radial.scale(size * (.48 + .19 * layer) * (.76 + .24 * Math.sin(Math.PI * t))));
                    double width = size * .075 * Math.sin(Math.PI * t);
                    if (previous != null) strand(pose, out, previous, point, radial, width, width,
                            shade(layer == 0 ? 0xc8f7f4 : 0xa5ddff, fade * .61f));
                    previous = point;
                }
            }
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.MEGA_WIND_CHARGE) {
            double scale = visual.scale();
            for (int i = 0; i < 4; i++) {
                if((mask&(i%2==0?1:2))==0)continue;
                double pulse = Mth.frac((float) (time * .052 + i * .25));
                ring(pose, out, start.add(0, pulse * (1 + scale * 5), 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1),
                        Y, (1 + scale * 5) * (.3 + pulse), shade(i % 2 == 0 ? 0xd9fff4 : 0x76cec9, fade * .81f));
            }
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.WIND_FUNNEL || visual.effect() == MagicNetwork.Effect.WIND_HEAD) {
            boolean small = visual.scale() < 0;
            double radius = Math.abs(visual.scale());
            double height = start.distanceTo(end);
            int streams = small ? 5 : radius > 6 ? 12 : 8;
            for (int stream = 0; stream < streams; stream++) {
                Vec3 previous = null;
                for (int segment = 0; segment <= 26; segment++) {
                    double t = segment / 26.0;
                    double radiusAt = radius * (small ? .75 + .11 * Math.sin(t * Math.PI) : .13 + .87 * Math.pow(t, 1.25));
                    double a = stream * Math.TAU / streams + t * (9 + stream % 3) + tick * .32;
                    Vec3 radial = small ? side.scale(Math.cos(a)).add(up.scale(Math.sin(a)))
                            : new Vec3(Math.cos(a), 0, Math.sin(a));
                    Vec3 point = small ? start.add(forward.scale(t * height)).add(radial.scale(radiusAt))
                            : start.add(radial.scale(radiusAt)).add(0, t * height, 0);
                    if (previous != null) {
                        double width = radius * (.050 + .042 * Math.sin(t * Math.PI));
                        if((mask&1)!=0)strand(pose, out, previous, point, radial.cross(previous.subtract(point)).normalize(),
                                width, width, shade(stream % 2 == 0 ? 0xbcebe1 : 0xe3fff8, .5f * fade));
                        if ((mask&2)!=0 && segment % 3 != 0) tubeStroke(pose, out, previous, point, width * .2, width * .24,
                                shade(0xf4fff9, .62f * fade));
                    }
                    previous = point;
                }
            }
        } else if (visual.effect() == MagicNetwork.Effect.WIND_PRESSURE_SPHERE) {
            double radius = Math.abs(visual.scale());
            for (int layer = 0; layer < 3; layer++) {
                if((mask&(1<<layer))==0)continue;
                for (int band = 0; band < 7; band++) {
                    double angle = band * 2.399963 + tick * (.08 + layer * .035) * (layer == 1 ? -1 : 1);
                    Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                    Vec3 tangent = radial.cross(Y);
                    double tilt = (band - 3) * .39 + layer * .31;
                    Vec3 vertical = Y.scale(Math.cos(tilt)).add(tangent.scale(Math.sin(tilt)));
                    ring(pose, out, start, radial, vertical, radial.cross(vertical), radius * (1 - .11 * layer),
                            shade(layer == 0 ? 0xe9fff9 : 0x91dcd6, fade * (.48f - .09f * layer)));
                }
            }
        } else if (visual.effect() == MagicNetwork.Effect.WIND_BARRIER && visual.scale() < 0) {
            double radius = -visual.scale() * 1.42;
            for (int i = 0; i < 9; i++) {
                if((mask&(i%3==0?1:2))==0)continue;
                double angle = tick * .11 + i * 2.399963;
                Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 axis = new Vec3(-radial.z, 0, radial.x);
                double tilt = (i - 4) * .27 + Math.sin(tick * .09 + i) * .14;
                Vec3 vertical = Y.scale(Math.cos(tilt)).add(axis.scale(Math.sin(tilt)));
                ring(pose, out, start, radial, vertical, radial.cross(vertical),
                        radius * (1 - (i % 3) * .018), shade(i % 3 == 0 ? 0xebfff8 : 0x8dded9, .48f * fade));
            }
        } else if (visual.effect() == MagicNetwork.Effect.WIND_BARRIER) {
            for (int i = 0; i < 5; i++) {
                if((mask&(i<3?1:2))==0)continue;
                double a = i * Math.TAU / 5;
                Vec3 at = start.add(side.scale(.26 * Math.cos(a))).add(up.scale(.26 * Math.sin(a)));
                ring(pose, out, at.add(forward.scale((i - 2) * .074)), side, up, forward,
                        visual.scale() * (1.10 + i * .059 + .033 * Math.sin(tick * .26 + a)), shade(0xa4e6de, .61f * fade));
            }
        } else if (visual.effect() == MagicNetwork.Effect.WIND_STEP) {
            ring(pose, out, start, new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y,
                    visual.scale() * (.32 + time * .032), shade(0xc3f5e9, .67f * fade));
        } else {
            for (int i = 0; i < 4; i++) {
                if((mask&(i%2==0?1:2))==0)continue;
                double t = Math.min(1, (1 + time + i * .65) / 11);
                Vec3 at = start.lerp(end, t);
                ring(pose, out, at, side, up, forward, visual.scale() * (.2 + t * (.50 + .14 * i)),
                        shade(i % 2 == 0 ? 0xeafff6 : 0x9cdbd3, fade * .72f));
            }
        }
    }

    private static void ascended(PoseStack.Pose pose, SpellSurfaces.Writer out, MagicNetwork.Visual visual, Vec3 at,
                                 float time, float fade) {
        boolean green = visual.effect() == MagicNetwork.Effect.LEGENDARY_RISE || visual.effect() == MagicNetwork.Effect.LEGENDARY_AURA;
        boolean entry = visual.effect() == MagicNetwork.Effect.LEGENDARY_RISE || visual.effect() == MagicNetwork.Effect.INSTINCT_RISE;
        int dark = green ? 0x468e13 : 0x5367a6;
        int light = green ? 0xf4ff9b : 0xe7f9ff;
        double progress = entry ? Math.min(1, time / (green ? 75 : 46)) : 1;
        double stage = (entry ? .42 + progress * 1.08 : .76 + visual.scale() * .086) * (green ? auraSize(visual) : 1);
        float alpha = entry ? (float) Math.min(.77, .18 + progress * .59) : .52f * Math.max(.55f, fade);
        if (!green) {
            double spread = entry ? .5 + progress * .43 : .88;
            for (int i = 0; i < 14; i++) {
                double a = i * 2.39996 + time * .032;
                double h = ((time * .029 + i * .173) % 1);
                Vec3 previous = null;
                for (int j = 0; j <= 8; j++) {
                    double t = j / 8d, theta = a + t * .36;
                    Vec3 point = at.add(Math.cos(theta) * (spread + .08 * Math.sin(t * Math.PI)),
                            .1 + h * 1.82 + t * .30, Math.sin(theta) * (spread + .08 * Math.sin(t * Math.PI)));
                    if (previous != null) tubeStroke(pose, out, previous, point, .014 + .014 * Math.sin(t * Math.PI),
                            .015, shade(0xdaf4ff, alpha * .75f * (float)Math.sin(t * Math.PI)));
                    previous = point;
                }
            }
            if (entry) {
                for (int i = 0; i < 2; i++) {
                    double cycle = (time * .035 + i * .5) % 1;
                    ring(pose, out, at.add(0,.10,0), new Vec3(1,0,0), new Vec3(0,0,1), Y,
                            .6 + 2.5 * cycle, shade(0xc6e9ff, alpha * (float)(1-cycle)));
                }
            }
            return;
        }
        if (entry) {
            for (int i = 0; i < 3; i++) {
                float cycle = Mth.frac(time * .09f + i / 3f);
                double radius = .5 + cycle * stage * (green ? 8 : 5);
                ring(pose, out, at.add(0, .13 + i * .04, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1),
                        Y, radius, shade(light, alpha * (1 - cycle)));
            }
            if (progress > .72) rayBurst(pose, out, at.add(0, 1.15, 0), time, stage * 2.45, 19, dark, light, .54f);
        }
    }

    private static void bat(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 side, Vec3 forward, float time) {
        energyOrb(pose, out, center, .165, 0, 0x160d19, 0x371b34, 1);
        Vec3 head = center.add(forward.scale(.14)).add(0, .065, 0);
        energyOrb(pose, out, head, .112, 0, 0x291122, 0x5e2d49, 1);
        double flap = Math.sin(time * .76) * .46;
        for (int sign : new int[]{-1, 1}) {
            Vec3 outward = side.scale(sign);
            Vec3 shoulder = center.add(outward.scale(.095)).add(forward.scale(.06));
            Vec3 joint = center.add(outward.scale(.46)).add(0, flap * .68 + .12, 0);
            Vec3 tip = center.add(outward.scale(.90)).add(forward.scale(-.12)).add(0, flap, 0);
            Vec3 notch = center.add(outward.scale(.50)).add(forward.scale(-.37)).add(0, flap * .49 - .03, 0);
            Vec3 tail = center.add(outward.scale(.17)).add(forward.scale(-.23));
            vertex(pose, out, shoulder, 0xff502739);
            vertex(pose, out, joint, 0xff3b1c33);
            vertex(pose, out, tip, 0xff1a111f);
            vertex(pose, out, notch, 0xff291624);
            vertex(pose, out, shoulder, 0xff431e35);
            vertex(pose, out, notch, 0xff291624);
            vertex(pose, out, tail, 0xff200e1b);
            vertex(pose, out, tail, 0xff200e1b);
            Vec3 ear = head.add(outward.scale(.08)).add(0, .07, 0);
            tubeStroke(pose, out, ear, ear.add(outward.scale(.044)).add(0, .17, 0), .045, 0, 0xff382035);
            energyOrb(pose, out, head.add(outward.scale(.054)).add(forward.scale(.092)), .021, 0, 0xff4161, 0xff9da8, 1);
        }
    }

    private static void rayBurst(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, float time,
                                 double radius, int count, int dark, int light, float fade) {
        for (int i = 0; i < count; i++) {
            Vec3 ray = radial(i, count);
            Vec3 side = perpendicular(ray);
            double length = radius * (.66 + .36 * (i * 7 % 13) / 12);
            double flicker = .78 + .22 * Math.sin(i * 1.8 + time * .82);
            Vec3 root = center.add(ray.scale(length * (.17 + (i % 4) * .10)));
            Vec3 knee = center.add(ray.scale(length * .70)).add(side.scale(length * .13 * flicker));
            Vec3 tip = center.add(ray.scale(length)).subtract(side.scale(length * .10));
            double width = Math.min(.18, length * .13) * flicker;
            tubeStroke(pose, out, root, knee, width, width * .72, shade(dark, fade));
            tubeStroke(pose, out, knee, tip, width * .72, 0, shade(dark, fade));
            tubeStroke(pose, out, knee.add(side.scale(width * .62)), tip, width * .27, 0, shade(light, fade));
            if (i % 3 == 0) {
                Vec3 branch = knee.add(ray.scale(length * .21)).add(side.scale(length * .31));
                tubeStroke(pose, out, knee, branch, width * .48, 0, shade(light, fade * .81f));
            }
        }
    }

    private static Vec3 radial(int index, int count) {
        double y = 1 - 2 * (index + .5) / count;
        double latitude = Math.sqrt(1 - y * y);
        double angle = index * 2.399963;
        return new Vec3(Math.cos(angle) * latitude, y, Math.sin(angle) * latitude);
    }

    private static void blackHorizon(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                                    Vec3 side, float time, float fade) {
        double travel = Math.min(time / 11.0, 1);
        double distance = start.distanceTo(end);
        for (int lane = -3; lane <= 3; lane++) {
            Vec3 offset = side.scale(lane * (0.32 + travel * 2.6));
            Vec3 tip = start.lerp(end, travel).add(offset);
            Vec3 root = start.lerp(end, Math.max(0, travel - .49)).add(offset.scale(.48));
            tubeStroke(pose, out, root, tip, .38 + Math.abs(lane) * .14, .18, shade(0x362744, fade));
            tubeStroke(pose, out, root.add(0, .11, 0), tip.add(0, .11, 0), .24, .12, shade(0x09070f, fade));
            if (time < 26) rayBurst(pose, out, tip, time, 1.8, 6, 0x261d36, 0x9478b2, fade * .63f);
        }
    }

    private static void timeRipple(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 base, float time, float fade, boolean resume, float scale) {
        Vec3 center = base.add(0, 1.05, 0);
        double size = scale < 0 ? .20 : scale > 0 ? scale : 1;
        double radius = (.3 + time * (resume ? .9 : 1.45)) * size;
        Vec3 east = new Vec3(1, 0, 0), north = new Vec3(0, 0, 1);
        double dialRadius = Math.max(1.3, Math.min(scale < 0 ? 4.5 : 15, radius * .85));
        Vec3 dial = base.add(0, .17, 0);
        int dialColor = shade(resume ? 0xffe4a2 : 0xdcc8ff, fade);
        ring(pose, out, dial, east, north, Y, dialRadius, dialColor);
        String[] numbers = {"XII", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI"};
        for (int i = 0; i < numbers.length; i++) {
            double angle = i * Math.TAU / 12;
            Vec3 place = dial.add(Math.sin(angle) * dialRadius * .83, 0, Math.cos(angle) * dialRadius * .83);
            numeral(pose, out, place, east, north, Y, numbers[i], dialRadius * .083, dialColor);
        }
        tubeStroke(pose, out, dial, dial.add(0, 0, dialRadius * .66), .06, .025, dialColor);
        tubeStroke(pose, out, dial, dial.add(-dialRadius * .44, 0, 0), .08, .03, dialColor);
        if (!resume && time < 18) {
            energyOrb(pose, out, center, (1.0 + time * .12) * size, time, 0x361987, 0xf6b3ff, fade * .43f);
            rayBurst(pose, out, center, time, (3.7 + time * .45) * size, 30, 0x6327bd, 0xfce0ff, fade * .75f);
        }
        for (int layer = 0; layer < 3; layer++) {
            Vec3 tangent = new Vec3(Math.cos(layer * 2.09), 0, Math.sin(layer * 2.09));
            Vec3 normal = Y.scale(layer == 0 ? .09 : 1).add(tangent.cross(Y).scale(layer == 0 ? 1 : .09)).normalize();
            double reach = radius * (1 - layer * .11);
            Vec3 previous = center.add(tangent.scale(reach));
            for (int step = 1; step <= 48; step++) {
                double angle = Math.TAU * step / 48;
                Vec3 point = center.add(tangent.scale(Math.cos(angle) * reach)).add(normal.scale(Math.sin(angle) * reach));
                tubeStroke(pose, out, previous, point, .10 + fade * .14, .10 + fade * .14,
                        shade(resume ? 0xffda88 : 0xa24aff, .7f * fade));
                previous = point;
            }
        }
    }

    private static void spiritBow(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 forward,
                                  Vec3 side, Vec3 up, float draw) {
        int edge = draw < 0 ? 0xff6eae : 0x47cfff;
        boolean ascended = Math.abs(draw) >= 2;
        float pull = Math.clamp(Math.abs(draw) - (ascended ? 2 : 0), .2f, 1.2f);
        double size = ascended ? 1.38 : 1;
        Vec3 grip = center.add(side.scale(-.29)).add(up.scale(-.18));
        Vec3 string = grip.subtract(forward.scale(.22 + pull * .57));
        for (int sign : new int[]{-1, 1}) {
            Vec3 knee = grip.add(up.scale(sign * .39 * size)).add(forward.scale(.16));
            Vec3 shoulder = grip.add(up.scale(sign * .76 * size)).subtract(forward.scale(.09));
            Vec3 tip = grip.add(up.scale(sign * .92 * size)).subtract(forward.scale(.32));
            tubeStroke(pose, out, grip, knee, .06, .09, shade(edge, .86f));
            tubeStroke(pose, out, knee, shoulder, .09, .06, shade(edge, .86f));
            tubeStroke(pose, out, shoulder, tip, .06, 0, shade(0xd8fbff, .95f));
            tubeStroke(pose, out, tip, string, .012, .012, shade(0xecffff, .94f));
        }
        if (pull > .44) {
            tubeStroke(pose, out, string, grip.add(forward.scale(.38)), .025, .038, shade(0xd9faff, 1));
            if (ascended) for (int i : new int[]{-2, -1, 1, 2}) {
                Vec3 nock = string.add(side.scale(i * .045));
                Vec3 tip = grip.add(forward.scale(.38)).add(side.scale(i * .18));
                tubeStroke(pose, out, nock, tip, .016, .025, shade(0xb6ecff, .85f));
            }
        }
    }

    private static void quincyWings(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side, float time, int color) {
        Vec3 base = center.subtract(forward.scale(.24));
        for (int sign : new int[]{-1, 1}) {
            Vec3 wing = side.scale(sign);
            Vec3 joint = base.add(wing.scale(.83)).add(0, .60, 0).subtract(forward.scale(.47));
            tubeStroke(pose, out, base, joint, .22, .19, shade(dev.maxmod.FormColors.rgb(color, 0x5ef4ff), .85f));
            for (int feather = 0; feather < 6; feather++) {
                double flicker = .09 * Math.sin(time * .18 + feather);
                Vec3 root = base.lerp(joint, .44 + feather * .095);
                Vec3 bend = joint.add(wing.scale(.64 + feather * .24)).add(0, .87 - feather * .12 + flicker, 0)
                        .subtract(forward.scale(.39 + feather * .10));
                Vec3 tip = bend.add(wing.scale(.70)).add(0, feather == 0 ? .63 : .14 - feather * .07, 0)
                        .subtract(forward.scale(.26 + feather * .08));
                tubeStroke(pose, out, root, bend, .14, .20, shade(dev.maxmod.FormColors.rgb(color, 0x3ac4f9), .56f));
                tubeStroke(pose, out, bend, tip, .20, 0, shade(dev.maxmod.FormColors.rgb(color, feather % 2 == 0 ? 0x9af4ff : 0x64dbff), .68f));
                tubeStroke(pose, out, root, tip, .046, 0, shade(0xe4feff, .95f));
            }
        }
        Vec3 halo = center.add(0, 1.05, 0).subtract(forward.scale(.20));
        ring(pose, out, halo, side, forward, Y, .49, shade(dev.maxmod.FormColors.rgb(color, 0xb5fbff), .97f));
        for (Vec3 axis : List.of(side, forward)) {
            Vec3 edge = halo.add(axis.scale(.46));
            tubeStroke(pose, out, edge, edge.add(0, .22, 0), .034, .01, shade(dev.maxmod.FormColors.rgb(color, 0x8ce7ff), .92f));
        }
    }

    private static void quincyRain(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, float time, float radius) {
        boolean ascended = radius < 0;
        radius = Math.abs(radius);
        Vec3 east = new Vec3(1, 0, 0), north = new Vec3(0, 0, 1);
        ring(pose, out, center, east, north, Y, radius, shade(0xa2efff, .86f));
        ring(pose, out, center.add(0, 8, 0), east, north, Y, radius * .84, shade(0x69cfff, .62f));
        int formation = ascended ? 12 : 24;
        if (ascended) ring(pose, out, center.add(0, 7.7, 0), east, north, Y, radius * .68, shade(0xd3f9ff, .75f));
        if (time < formation) return;
        int count = ascended ? 42 : 25;
        for (int i = 0; i < count; i++) {
            double angle = i * 2.399963, spread = Math.sqrt((i + .5) / count) * radius;
            float phase = Mth.frac((time - formation + i * 1.25f) / 16);
            Vec3 point = center.add(Math.cos(angle) * spread, (1 - phase) * 9, Math.sin(angle) * spread);
            tubeStroke(pose, out, point.add(0, 1.9, 0), point, .055, .012, shade(0xc2faff, .91f));
        }
    }

    private static void arcBolt(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, float time,
                                double jitter, double width, int color, float opacity) {
        Vec3 axis = end.subtract(start).normalize(), side = perpendicular(axis), up = axis.cross(side);
        Vec3 prior = start;
        int segments = Math.clamp((int) (start.distanceTo(end) * 1.5), 4, 18);
        for (int i = 1; i <= segments; i++) {
            double amount = i / (double) segments;
            double swing = Math.sin(Math.PI * amount) * jitter;
            Vec3 next = start.lerp(end, amount).add(side.scale(Math.sin(i * 11.9 + time * .85) * swing))
                    .add(up.scale(Math.cos(i * 8.8 - time * .95) * swing));
            tubeStroke(pose, out, prior, next, width, width * .75, shade(color, opacity * .73f));
            tubeStroke(pose, out, prior, next, width * .35, width * .24, shade(0xebfcff, opacity));
            prior = next;
        }
    }

    private static void kirinDescent(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 ground, float time, float fade, float radius) {
        if (time < 13) {
            double size = radius / 9.0;
            double height = (1 - Math.pow(Math.min(1, time / 9), 1.4)) * 26 + .48;
            Vec3 head = ground.add(0, height, 0);
            double drift = time * .15;
            Vec3 side = new Vec3(Math.cos(drift), 0, Math.sin(drift)).scale(size);
            Vec3 forward = side.cross(Y);
            Vec3 crest = head.add(0, 2, 0).subtract(forward.scale(1.4));
            for (int sign : new int[]{-1, 1}) {
                Vec3 cheek = head.add(side.scale(sign * 1.16)).add(0, .68, 0);
                Vec3 eye = cheek.add(forward.scale(.39)).add(0, .28, 0);
                Vec3 muzzle = head.add(forward.scale(1.7));
                tubeStroke(pose, out, crest, cheek, .74 * size, .48 * size, shade(0x436eff, .79f));
                tubeStroke(pose, out, cheek, muzzle, .65 * size, .13 * size, shade(0xc3eeff, .99f));
                tubeStroke(pose, out, eye, muzzle.add(side.scale(sign * .31)), .19, .02, shade(0xffffff, .98f));
                Vec3 horn = crest.add(side.scale(sign * 2.3)).add(0, 2.2, 0).subtract(forward.scale(1.2));
                arcBolt(pose, out, cheek, horn, time, .24, .15, 0x629cff, 1);
            }
            Vec3 previous = crest;
            for (int i = 1; i <= 12; i++) {
                double bend = i * .48 + drift;
                Vec3 next = crest.add(side.scale(Math.sin(bend) * i * .53)).subtract(forward.scale(i * .57))
                        .add(0, i * 1.34, 0);
                double width = .77 - i * .052;
                arcBolt(pose, out, previous, next, time, .26 * size, width * size, 0x5685ff, .95f);
                if (i % 2 == 0) arcBolt(pose, out, next, next.add(side.scale(i % 4 == 0 ? 2.2 : -2.2)).add(0, .9, 0), time, .3, .13, 0x97c9ff, .8f);
                previous = next;
            }
            if (size > 1) {
                for (int i = 0; i < 4; i++) {
                    double angle = i * Math.TAU / 4 + drift;
                    Vec3 fork = head.add(Math.cos(angle) * size * 3, size, Math.sin(angle) * size * 3);
                    Vec3 rise = fork.add(Math.sin(angle) * size * 2, size * 5, Math.cos(angle) * size * 2);
                    arcBolt(pose, out, crest, fork, time + i * 9, .52 * size, .18 * size, 0x729dff, .94f);
                    arcBolt(pose, out, fork, rise, time + i * 5, .43 * size, .11 * size, 0xacd6ff, .77f);
                }
            }
        }
        if (time >= 8) {
            Vec3 east = new Vec3(1, 0, 0), north = new Vec3(0, 0, 1);
            float pulse = Math.min(1, (time - 8) / 10);
            ring(pose, out, ground.add(0, pulse * .38, 0), east, north, Y, Math.max(.15, pulse * radius), shade(0xb9dbff, fade));
            if (time <= 19) rayBurst(pose, out, ground, time - 8, radius, 22, 0x416dff, 0xe6faff, fade);
        }
    }

    private static void stormOrb(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, double radius, float time) {
        solidOrb(pose, out, center, radius * .34, false, 0xffe1f6ff);
        energyOrb(pose, out, center, radius * .62, -time * 1.4f, 0x366aff, 0xc2eaff, .53f);
        energyOrb(pose, out, center, radius * .96, time * .65f, 0x121733, 0x4d64c2, .48f);
        energyOrb(pose, out, center, radius * 1.07, -time * .33f, 0x272855, 0x879fff, .31f);
        for (int i = 0; i < 6; i++) {
            double angle = i * Math.TAU / 6 + time * .083;
            Vec3 a = center.add(Math.cos(angle) * radius, .39 * radius * Math.sin(time * .14 + i), Math.sin(angle) * radius);
            Vec3 b = center.add(Math.cos(angle + .86) * radius * .98, .72 * radius * Math.cos(time * .10 + i), Math.sin(angle + .86) * radius * .98);
            arcBolt(pose, out, a, b, time + i * 4, radius * .23, .045 + radius * .014, 0x768dff, .92f);
        }
    }

    private static void raigoWave(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, float time, float fade, float max) {
        Vec3 east = new Vec3(1, 0, 0), north = new Vec3(0, 0, 1);
        double front = Math.min(max, 1 + time / 3);
        ring(pose, out, center.add(0, .24, 0), east, north, Y, front, shade(0xd0e2ff, fade));
        ring(pose, out, center.add(0, Math.max(.24, front * .12), 0), east, north, Y, front * .93, shade(0x6788ff, fade * .86f));
        for (int i = 0; i < 18 && time < 75; i++) {
            double angle = i * Math.TAU / 18;
            Vec3 at = center.add(front * Math.cos(angle), .22, front * Math.sin(angle));
            Vec3 to = at.add(.58 * Math.cos(angle + .7), .8 + 2 * Math.abs(Math.sin(time * .17 + i)), .58 * Math.sin(angle + .7));
            arcBolt(pose, out, at, to, time, .40, .10, 0x5866ff, fade);
        }
        if (time < 15) rayBurst(pose, out, center, time, 10.8, 35, 0x535ceb, 0xf3fbff, fade);
    }

    private static void guidingFlame(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 shoulder, float time) {
        Vec3 flame = shoulder.add(0, .055 * Math.sin(time * .15), 0);
        energyOrb(pose, out, flame, .164, time, 0xff7529, 0xfff3bd, .98f);
        energyOrb(pose, out, flame, .225, time, 0xff641e, 0xffca6c, .28f);
        for (int i = 0; i < 5; i++) {
            double angle = i * Math.TAU / 5 + time * .068;
            Vec3 root = flame.add(.105 * Math.cos(angle), -.043, .105 * Math.sin(angle));
            Vec3 tip = root.add(.07 * Math.sin(angle), .29 + .09 * Math.sin(time * .24 + i), .07 * Math.cos(angle));
            tubeStroke(pose, out, root, tip, .051, 0, shade(i % 2 == 0 ? 0xffab39 : 0xff6325, .83f));
        }
    }

    private static void ascension(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 base, float time, boolean risen, int color) {
        Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
        float fade = risen ? 1 - Mth.clamp(time / 31, 0, 1) : 1;
        double centerRise = risen ? 1 : Mth.clamp((time - 12) / 15, 0, 1);
        if (centerRise > 0) {
            reishiPillar(pose, out, base, x, 38 * centerRise, time, dev.maxmod.FormColors.rgb(color, 0x86d7ff), fade);
            ring(pose, out, base.add(0, .08, 0), x, z, Y, 2 + centerRise * 6, shade(0xc5ecff, fade));
            ring(pose, out, base.add(0, 2.4 + (time % 16) * .17, 0), x, z, Y, 2.4 + centerRise * 2.5,
                    shade(0x82c4ff, fade * .72f));
        }
        if (risen && time < 18) rayBurst(pose, out, base.add(0, 1, 0), time, 7.6, 30,
                0x419cff, 0xf0faff, fade);
    }

    private static void numeral(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 at, Vec3 x, Vec3 y,
                                Vec3 normal, String text, double size, int color) {
        for (int i = 0; i < text.length(); i++) {
            Vec3 point = at.add(x.scale((i - (text.length() - 1) * .5) * size * .95));
            Vec3 left = point.subtract(x.scale(size * .37)), right = point.add(x.scale(size * .37)), top = y.scale(size);
            switch (text.charAt(i)) {
                case 'V' -> {
                    strand(pose, out, left.add(top), point.subtract(top), normal, .023, .021, color);
                    strand(pose, out, right.add(top), point.subtract(top), normal, .023, .021, color);
                }
                case 'X' -> {
                    tubeStroke(pose, out, left.add(top), right.subtract(top), .024, .023, color);
                    tubeStroke(pose, out, right.add(top), left.subtract(top), .024, .023, color);
                }
                default -> tubeStroke(pose, out, point.add(top), point.subtract(top), .024, .023, color);
            }
        }
    }

    private static void reishiPillar(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 at, Vec3 across, double height,
                                     float time, int color, float opacity) {
        Vec3 top = at.add(0, height, 0);
        int bright = shade(0xf2fbff, opacity * .98f), halo = shade(color, opacity * .63f);
        tubeStroke(pose, out, at, top, .87, .25, halo);
        tubeStroke(pose, out, at, top, .49, .15, bright);
        Vec3 depth = Y.cross(across).normalize();
        double radius = Math.min(2.8, height * .085);
        for (Vec3 horizontal : new Vec3[]{across, depth}) {
            ring(pose, out, top, horizontal, Y, Y.cross(horizontal), radius, bright);
            for (int i = 0; i < 6; i++) {
                double angle = i * Math.TAU / 6 + Math.PI / 2;
                Vec3 spoke = horizontal.scale(Math.cos(angle)).add(Y.scale(Math.sin(angle)));
                Vec3 width = horizontal.scale(-Math.sin(angle)).add(Y.scale(Math.cos(angle)));
                strand(pose, out, top.add(spoke.scale(radius * .39)), top.add(spoke.scale(radius * (i % 3 == 0 ? 2.17 : 1.55))),
                        width, .19, 0, bright);
            }
        }
        for (int i = 0; i < 9; i++) {
            double progress = Mth.frac((time + i * 3) * .055f);
            Vec3 glint = at.add(0, height * progress, 0).add(across.scale(Math.sin(i * 4 + time * .2) * .74));
            tubeStroke(pose, out, glint, glint.add(0, .55 + i % 3 * .42, 0), .034, 0, bright);
        }
    }

    private static void furnace(PoseStack.Pose pose, SpellSurfaces.Writer out, MagicNetwork.Visual visual, Vec3 start, Vec3 end,
                                Vec3 forward, Vec3 side, Vec3 up, float time, float fade) {
        boolean black = visual.scale() < 0;
        int ember = shade(black ? 0x150d22 : 0xff3418, fade * .9f);
        int flame = shade(black ? 0x8c40ed : 0xff7322, fade);
        int core = shade(black ? 0xdab1ff : 0xffe3a6, fade);
        if (visual.effect() == MagicNetwork.Effect.FUGA_IMPACT) {
            double rise = Math.clamp(time / 13, 0, 1);
            double radius = Math.clamp(time / 37, 0, 1) * Math.abs(visual.scale());
            Vec3 top = start.add(0, rise * (Math.abs(visual.scale())>=48?72:31), 0);
            tubeStroke(pose, out, start, top, .80 + radius * .22, .25 + radius * .12, ember);
            tubeStroke(pose, out, start, top, .40 + radius * .10, .11 + radius * .09, flame);
            tubeStroke(pose, out, start, top, .28 + radius * .045, .05, core);
            for (int i = 0; i < 30; i++) {
                double angle = i * 2.39996 + time * .017;
                Vec3 outward = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 foot = start.add(outward.scale(radius * (.34 + i % 7 * .10)));
                Vec3 tip = foot.add(outward.scale(1.9 + time * .03)).add(0, rise * (2 + i % 8 * 1.32), 0);
                strand(pose, out, foot, tip, outward.cross(Y), .49 + i % 3 * .3, 0, i % 4 == 0 ? core : ember);
            }
            for (int i = 0; i < 3; i++) {
                double spread = Math.max(0, radius - i * 2.45);
                if (spread > .15) ring(pose, out, start.add(0, .17 + i * .29, 0), new Vec3(1, 0, 0),
                        new Vec3(0, 0, 1), Y, spread, i == 0 ? core : flame);
            }
            return;
        }
        boolean supreme=visual.effect()==MagicNetwork.Effect.HEIAN_FURNACE_CHARGE;
        boolean charging = visual.effect() == MagicNetwork.Effect.FUGA_CHARGE||supreme;
        double progress = Math.abs(visual.scale())*(supreme?1.5:1);
        Vec3 tip = charging ? start.add(forward.scale(.74 + progress * 1.67)) : end;
        Vec3 tail = charging ? start.subtract(forward.scale(.43)) : start.subtract(forward.scale(.55));
        tubeStroke(pose, out, tail, tip, .13 + progress * .09, 0, ember);
        tubeStroke(pose, out, tail, tip, .057 + progress * .03, 0, core);
    }

    private static void cross(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 at, Vec3 axis, double height, int blue, int core) {
        Vec3 top = at.add(0, height, 0);
        Vec3 bar = at.add(0, height * .67, 0);
        tubeStroke(pose, out, at, top, height * .035, height * .052, blue);
        tubeStroke(pose, out, at, top, height * .020, height * .026, core);
        Vec3 first = bar.subtract(axis.scale(height * .29)), last = bar.add(axis.scale(height * .29));
        tubeStroke(pose, out, first, last, height * .048, height * .048, blue);
        tubeStroke(pose, out, first, last, height * .022, height * .022, core);
    }

    private static Vec3 perpendicular(Vec3 direction) {
        return direction.cross(Math.abs(direction.y) > .92 ? new Vec3(1, 0, 0) : Y).normalize();
    }

    // Continuous serpentine body: ring-to-ring mesh with a tapered tail, articulated head, horns and whiskers.
    private static Vec3 wishSpine(Vec3 root,double t,float age,boolean porunga){
        double a=t*(porunga?Math.TAU*.85:Math.TAU*1.8)+age*.012;
        double r=(porunga?3.2:4.7)*(1-.42*t);
        return root.add(Math.cos(a)*r,1.5+t*(porunga?13:15)+.34*Math.sin(a*2+age*.06),Math.sin(a)*r);
    }
    private static Vec3 superSpine(Vec3 root,double t,float age){double a=t*Math.TAU*2.3+age*.004;double r=57*(1-.48*t);return root.add(Math.cos(a)*r,7+155*t+7*Math.sin(a*1.8),Math.sin(a)*r);}
    private static void superDragon(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 root,float age,float fade){
        int n=120,sides=20;Vec3[][] points=new Vec3[n+1][sides];
        for(int i=0;i<=n;i++){double t=i/(double)n;Vec3 c=superSpine(root,t,age),axis=superSpine(root,Math.min(1,t+.008),age).subtract(superSpine(root,Math.max(0,t-.008),age)).normalize(),side=perpendicular(axis),up=axis.cross(side).normalize();double radius=7.5*Math.min(1,.12+t*4)*(1-.20*t);for(int k=0;k<sides;k++){double a=k*Math.TAU/sides;points[i][k]=c.add(side.scale(Math.cos(a)*radius)).add(up.scale(Math.sin(a)*radius));}}
        for(int i=0;i<n;i++)for(int k=0;k<sides;k++){int next=(k+1)%sides,c=shade(k<5?0xffe39d:(i+k)%3==0?0xffca50:0xc88922,fade);vertex(pose,out,points[i][k],c);vertex(pose,out,points[i+1][k],c);vertex(pose,out,points[i+1][next],c);vertex(pose,out,points[i][next],c);}
        Vec3 head=superSpine(root,1,age),f=head.subtract(superSpine(root,.97,age)).normalize(),right=perpendicular(f);energyOrb(pose,out,head,12,age,0xa96418,0xffd85e,fade);Vec3 snout=head.add(f.scale(10));energyOrb(pose,out,snout,8,age,0xad7019,0xffc14b,fade);
        for(int sign:new int[]{-1,1}){Vec3 eye=head.add(right.scale(sign*9)).add(f.scale(4)).add(0,3,0);energyOrb(pose,out,eye,2.1,age,0x8e190c,0xfff6b9,fade);Vec3 horn=head.add(right.scale(sign*8)).add(0,8,0);tubeStroke(pose,out,horn,horn.add(right.scale(sign*8)).add(0,19,0).subtract(f.scale(5)),3,0,shade(0xfff0a0,fade));Vec3 whisker=snout.add(right.scale(sign*7));tubeStroke(pose,out,whisker,whisker.add(right.scale(sign*24)).add(0,-5,0),.7,0,shade(0xffd571,fade));}
    }
    private static void wishDragon(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 root,float age,float fade,boolean porunga){
        int count=72, sides=14;int green=porunga?0x316b38:0x2e8b4d,light=porunga?0x91bb63:0x83c969,belly=porunga?0xe1c885:0xf3ce89;
        Vec3[][] points=new Vec3[count+1][sides];
        for(int i=0;i<=count;i++){double t=i/(double)count;Vec3 center=wishSpine(root,t,age,porunga);Vec3 axis=wishSpine(root,Math.min(1,t+.01),age,porunga).subtract(wishSpine(root,Math.max(0,t-.01),age,porunga)).normalize();Vec3 across=perpendicular(axis),up=axis.cross(across).normalize();double radius=(porunga?1.15:.72)*Math.min(1,.13+t*3.5)*(1-.16*t);for(int j=0;j<sides;j++){double a=j*Math.TAU/sides;points[i][j]=center.add(across.scale(Math.cos(a)*radius)).add(up.scale(Math.sin(a)*radius));}}
        for(int i=0;i<count;i++)for(int j=0;j<sides;j++){int k=(j+1)%sides;int c=shade(j<4?belly:(i+j)%3==0?light:green,fade);vertex(pose,out,points[i][j],c);vertex(pose,out,points[i+1][j],c);vertex(pose,out,points[i+1][k],c);vertex(pose,out,points[i][k],c);}
        Vec3 head=wishSpine(root,1,age,porunga),direction=head.subtract(wishSpine(root,.97,age,porunga)).normalize(),right=perpendicular(direction);
        double size=porunga?1.55:1.1;energyOrb(pose,out,head,size,age,green,light,fade);Vec3 snout=head.add(direction.scale(size*.85)).add(0,-.26,0);energyOrb(pose,out,snout,size*.67,age,green,light,fade);
        for(int sign:new int[]{-1,1}){Vec3 eye=head.add(right.scale(sign*size*.77)).add(direction.scale(size*.47)).add(0,.28,0);energyOrb(pose,out,eye,.19*size,age,0x7c191e,0xffd173,fade);Vec3 horn=head.add(right.scale(sign*size*.55)).add(0,size*.65,0);tubeStroke(pose,out,horn,horn.add(right.scale(sign*.6)).add(0,size*1.3,0).subtract(direction.scale(.65)),.20,0,shade(0xe8d3a2,fade));Vec3 whisker=snout.add(right.scale(sign*size*.35));tubeStroke(pose,out,whisker,whisker.add(right.scale(sign*size*1.6)).add(0,.20,0),.055,.025,shade(0xf2d48b,fade));tubeStroke(pose,out,whisker.add(right.scale(sign*size*1.6)),whisker.add(right.scale(sign*size*2.6)).add(0,-.55,0),.025,0,shade(0xf2d48b,fade));}
        if(porunga){Vec3 chest=wishSpine(root,.89,age,true);energyOrb(pose,out,chest,1.7,age,green,light,fade);for(int sign:new int[]{-1,1}){Vec3 shoulder=chest.add(right.scale(sign*1.2));Vec3 elbow=shoulder.add(right.scale(sign*1.5)).add(0,-1.3,0);Vec3 fist=elbow.add(direction.scale(.8)).add(0,-.65,0);tubeStroke(pose,out,shoulder,elbow,.64,.49,shade(green,fade));tubeStroke(pose,out,elbow,fist,.49,.52,shade(light,fade));energyOrb(pose,out,fist,.52,age,green,light,fade);}}
        for(int i=0;i<7;i++){double a=i*Math.TAU/7;Vec3 ball=root.add(Math.cos(a)*2.1,.45+Math.sin(age*.07+i)*.12,Math.sin(a)*2.1);energyOrb(pose,out,ball,.25,age,0xd06a09,0xffcf51,fade);}
    }
    private static void tubeStroke(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 from, Vec3 to,
                                   double width, double tip, int color) {
        Vec3 axis = to.subtract(from).normalize();
        Vec3 side = perpendicular(axis);
        strand(pose, out, from, to, side, width, tip, color);
        strand(pose, out, from, to, axis.cross(side), width, tip, color);
    }

    static void pointBlankCharge(PoseStack.Pose pose,SpellSurfaces.Writer out,float time,float growth){
        ceroCoil(pose,out,Vec3.ZERO,.13+.10*growth,time,.95f,false,0,MagicNetwork.VisualOrigin.NONE,7);
    }
    private static void energyOrb(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, double radius,
                                  float time, int shadow, int hot, float opacity) {
        int layers = 8, columns = 16;
        for (int y = 0; y < layers; y++) {
            for (int x = 0; x < columns; x++) {
                double h = y * .53 + time * .32;
                float light = (float) Mth.clamp(.48 + .22 * Math.sin(h + x * .75)
                        + .30 * Math.sin(x * 1.24 - h * 1.88), 0, 1);
                int color = shade(net.minecraft.util.ARGB.srgbLerp(light, shadow, hot) & 0xffffff, opacity);
                vertex(pose, out, spherePoint(center, radius, x, y, columns, layers), color);
                vertex(pose, out, spherePoint(center, radius, x + 1, y, columns, layers), color);
                vertex(pose, out, spherePoint(center, radius, x + 1, y + 1, columns, layers), color);
                vertex(pose, out, spherePoint(center, radius, x, y + 1, columns, layers), color);
            }
        }
    }

    // World-space Earth surface: shaded oceans, procedural continents, moving cloud patterns and limb tint.
    private static void earthGlobe(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 center,double radius,double clock){
        int rows=48,cols=96;
        Vec3 sun=new Vec3(-.55,.72,.42).normalize();
        for(int y=0;y<rows;y++)for(int x=0;x<cols;x++){
            for(int corner=0;corner<4;corner++){
                int xx=x+(corner==1||corner==2?1:0),yy=y+(corner>=2?1:0);
                Vec3 point=spherePoint(center,radius,xx,yy,cols,rows),n=point.subtract(center).normalize();
                double land=Math.sin(n.x*9+n.z*5)+Math.cos(n.y*12-n.z*7)+.46*Math.sin(n.x*23+n.y*18-n.z*11)+.21*Math.cos(n.z*38+n.x*17);
                int base=land>.57?(land>1.4?0x8b9a64:0x427c50):0x174c99;
                if(Math.abs(n.y)>.88)base=0xd4e3ea;
                double cloud=Math.sin(n.x*19+n.z*23+clock*.002)+Math.cos(n.y*27-n.z*13)+.36*Math.sin(n.x*48+n.y*31);
                float opacity=(float)Math.clamp((cloud-1.08)*.55,0,.72);
                base=net.minecraft.util.ARGB.srgbLerp(opacity,base,0xe4edf5)&0xffffff;
                double light=.10+.90*Math.max(0,n.dot(sun));
                Vec3 cameraDirection=center.scale(-1).normalize();
                double limb=Math.pow(1-Math.abs(n.dot(cameraDirection)),4)*.35;
                int red=(int)Math.clamp(((base>>16)&255)*light+limb*33,0,255);
                int green=(int)Math.clamp(((base>>8)&255)*light+limb*87,0,255);
                int blue=(int)Math.clamp((base&255)*light+limb*180,0,255);
                vertex(pose,out,point,0xff000000|red<<16|green<<8|blue);
            }
        }
    }
    private static void celestialGlobe(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 center,double radius,dev.maxmod.CelestialBodies.Body body){
        int rows=36,cols=64;Vec3 sun=new Vec3(-.55,.72,.42).normalize();
        for(int y=0;y<rows;y++)for(int x=0;x<cols;x++)for(int corner=0;corner<4;corner++){
            int xx=x+(corner==1||corner==2?1:0),yy=y+(corner>=2?1:0);
            Vec3 point=spherePoint(center,radius,xx,yy,cols,rows),n=point.subtract(center).normalize();
            double mask=Math.sin(n.x*10+n.z*7)+Math.cos(n.y*15-n.z*8)+.35*Math.sin(n.x*31+n.y*23);
            double detail=switch(body.id()){
                case "pyron" -> 1-Math.abs(Math.sin(mask*2.6));
                case "cryonis" -> Math.max(Math.abs(n.y),Math.abs(Math.sin(mask*1.6))*.8);
                case "verdantis","namek" -> Math.clamp(.45+mask*.32,0,1);
                case "mechanos" -> Math.max(Math.pow(Math.abs(Math.sin(n.y*34)),12),Math.pow(Math.abs(Math.sin(Math.atan2(n.z,n.x)*20)),12));
                case "aetherion" -> .5+.5*Math.sin(mask*2+n.y*14);
                default -> .5;
            };
            int base=net.minecraft.util.ARGB.srgbLerp((float)detail,body.shadow(),body.surface())&0xffffff;
            base=net.minecraft.util.ARGB.srgbLerp((float)(Math.pow(detail,5)*.65),base,body.highlight())&0xffffff;
            double light=.20+.80*Math.max(0,n.dot(sun));
            int r=(int)(((base>>16)&255)*light),g=(int)(((base>>8)&255)*light),b=(int)((base&255)*light);
            vertex(pose,out,point,0xff000000|r<<16|g<<8|b);
        }
    }
    private static Vec3 spherePoint(Vec3 center, double radius, int x, int y, int columns, int layers) {
        double latitude = Math.PI * ((double) y / layers - .5);
        double azimuth = Math.TAU * x / columns;
        double ring = Math.cos(latitude) * radius;
        return center.add(ring * Math.cos(azimuth), radius * Math.sin(latitude), ring * Math.sin(azimuth));
    }

    private static void impactArcs(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 forward, Vec3 side,
                                   Vec3 up, float time, float fade, double size, int dark, int light) {
        double radius = size * (.55 + time * .078);
        for (int i = 0; i < 17; i++) {
            double angle = i * Math.TAU / 17 + .14;
            Vec3 ray = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 tangent = forward.cross(ray);
            double branch = .74 + (i * 13 % 11) * .055;
            Vec3 root = center.add(ray.scale(radius * .14));
            Vec3 joint = center.add(ray.scale(radius * branch * .62)).add(tangent.scale(size * (i % 2 == 0 ? .17 : -.17)));
            Vec3 tip = center.add(ray.scale(radius * branch)).add(forward.scale((i % 3 - 1) * .19));
            strand(pose, out, root, joint, tangent, .09 * size, .058 * size, shade(dark, fade));
            strand(pose, out, joint, tip, tangent, .058 * size, 0, shade(dark, fade));
            strand(pose, out, joint, tip, tangent, .018 * size, 0, shade(light, fade));
        }
        ring(pose, out, center, side, up, forward, radius * .77, shade(light, fade));
    }

    private static void petalSweep(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 forward,
                                   Vec3 side, Vec3 up, float time, float fade) {
        double leading = Math.min(1, (time + 1) / 8);
        for (int i = 0; i < 280; i++) {
            double t = leading * (.10 + (i * 23 % 97) / 107.0);
            double lateral = Math.sin(i * 12.04 + time * .27) * (i % 3 == 0 ? 1.48 : 1.05);
            double height = .45 + Math.cos(i * 3.12 - time * .25) * 1.08;
            Vec3 point = start.lerp(end, t).add(side.scale(lateral)).add(up.scale(height));
            Vec3 tail = point.subtract(forward.scale(.18 + (i % 6) * .11)).add(up.scale(.12 * Math.sin(i)));
            strand(pose, out, point, tail, up, .04 + (i % 3) * .015, 0,
                    shade(i % 4 == 0 ? 0xffe8f7 : i % 3 == 0 ? 0xd9368d : 0xf593c6, fade));
        }
        Vec3 tip = start.lerp(end, leading);
        for (int layer = 0; layer < 3; layer++) {
            Vec3 root = tip.subtract(forward.scale(.52 + layer * .34)).add(up.scale(.10 + layer * .26));
            Vec3 left = root.subtract(side.scale(1.05));
            Vec3 right = root.add(side.scale(1.05));
            Vec3 peak = root.add(forward.scale(.61 - layer * .12)).add(up.scale(.14));
            strand(pose, out, left, peak, up, .035, .105, shade(0xc92885, fade * .6f));
            strand(pose, out, peak, right, up, .105, .035, shade(0xffb8df, fade));
        }
    }

    private static void barrier(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 side, Vec3 up, float time,int mask) {
        Vec3 left = center.subtract(side.scale(1.7));
        Vec3 right = center.add(side.scale(1.7));
        Vec3 bottom = up.scale(-1.45);
        Vec3 top = up.scale(1.45);
        if((mask&1)!=0){pickCore(out);strand(pose,out,left,right,up,1.45,1.45,0x323393d5);}
        if((mask&2)!=0){
            pickDetail(out);
            for (Vec3 height : new Vec3[]{bottom, top}) {
                strand(pose, out, left.add(height), right.add(height), up, .035, .035, 0xffbffbff);
            }
            for (Vec3 edge : new Vec3[]{left, right}) {
                strand(pose, out, edge.add(bottom), edge.add(top), side, .04, .04, 0xffbffbff);
            }
        }
        if((mask&4)!=0)pickAccent(out);
        for (int i = 0; (mask&4)!=0&&i < 4; i++) {
            Vec3 band = up.scale(-1.4 + 2.8 * Mth.frac(time * .016f + i * .25f));
            strand(pose, out, left.add(band), right.add(band), up, .018, .018, 0x9674dfff);
        }
    }

    private static void dragon(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 forward,
                               Vec3 side, Vec3 up, float time, float fade,int mask) {
        float progress = Math.min(1, (time + 1) / Spell.DRAGON_FIST_DASH);
        Vec3 head = start.lerp(end, progress);
        Vec3 prior = start;
        if((mask&1)!=0)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_SPATIAL);
        for (int i = 1; (mask&1)!=0&&i <= 18; i++) {
            double t = i / 18.0;
            double angle = t * Math.TAU * 1.35 - time * .23;
            Vec3 point = start.lerp(head, t).add(up.scale(Math.sin(angle) * .65 * Math.sin(t * Math.PI)))
                    .add(side.scale(Math.cos(angle) * .75 * Math.sin(t * Math.PI)));
            strand(pose, out, prior, point, up, t * .42, t * .44, shade(0xff851d, fade));
            strand(pose, out, prior, point, side, t * .31, t * .33, shade(0xffd464, fade));
            strand(pose, out, prior, point, up, t * .08, t * .09, shade(0xfff7c1, fade));
            prior = point;
        }
        if((mask&2)==0)return;
        out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);
        Vec3 snout = head.add(forward.scale(.78));
        strand(pose, out, head, snout, side, .58, .24, shade(0xffd67c, fade));
        for (int sign : new int[]{-1, 1}) {
            Vec3 eye = head.add(side.scale(.38 * sign)).add(up.scale(.26));
            Vec3 horn = eye.add(side.scale(.42 * sign)).add(up.scale(.61)).subtract(forward.scale(.64));
            strand(pose, out, eye, horn, side, .12, 0, shade(0xfff1ad, fade));
            strand(pose, out, eye, snout.add(side.scale(.26 * sign)), up, .08, .018, shade(0xfffffdeb, fade));
        }
    }

    private static void solidOrb(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, double radius) {
        solidOrb(pose, out, center, radius, false);
    }

    private static void lavaDrips(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, double radius, float time, float fade) {
        for (int i = 0; i < 12; i++) {
            double angle = i * 2.39996;
            double drop = (time * .13 + i * .37) % 1;
            Vec3 start = center.add(Math.cos(angle) * radius * .68, -radius * (.58 + drop), Math.sin(angle) * radius * .68);
            tubeStroke(pose, out, start, start.add(0, -.18 - radius * .19, 0), .047, 0, shade(0xff9b33, fade));
        }
    }
    private static void elementalOrb(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, double radius,
                                     float time, float fade, int core, int edge, boolean rock) {
        int layers = rock ? 5 : 8;
        int columns = rock ? 10 : 16;
        for (int row = 0; row < layers; row++) for (int column = 0; column < columns; column++) {
            int rgb = rock && (row + column) % 3 == 0 ? edge : core;
            for (int corner = 0; corner < 4; corner++) {
                double polar = Math.PI * ((row + (corner >= 2 ? 1 : 0)) / (double) layers - .5);
                double angle = Math.TAU * (column + (corner == 1 || corner == 2 ? 1 : 0)) / columns + time * .07;
                Vec3 normal = new Vec3(Math.cos(polar) * Math.cos(angle), Math.sin(polar), Math.cos(polar) * Math.sin(angle));
                double r = radius * (rock ? 1 + Math.sin(angle * 5 + polar * 4) * .13 : 1);
                vertex(pose, out, center.add(normal.scale(r)), shade(rgb, Math.min(1, fade * 1.8f)));
            }
        }
        if (!rock) {
            Vec3 x = new Vec3(Math.cos(time * .21), 0, Math.sin(time * .21));
            Vec3 z = Y.cross(x);
            ring(pose, out, center, x, z.add(Y.scale(.75)).normalize(), Y, radius * 1.26, shade(edge, fade * .85f));
            rayBurst(pose, out, center, time, radius * 1.8, 13, edge, core, fade * .56f);
        }
    }

    static Vec3 riftFacing(Vec3 start, Vec3 end) {
        Vec3 front = end.subtract(start).multiply(1, 0, 1).normalize();
        if (front.lengthSqr() < .01) front = start.reverse().normalize();
        if (front.lengthSqr() < .01) return new Vec3(0, 0, 1);
        return front.dot(start) > 0 ? front.reverse() : front;
    }

    private static void kamuiVortex(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 face,
                                    float time, float scale) {
        Vec3 right = Y.cross(face).normalize();
        if (right.lengthSqr() < .01) right = new Vec3(1, 0, 0);
        Vec3 up = face.cross(right);
        double life = Mth.clamp(time / 24, 0, 1);
        double envelope = Math.pow(Math.sin(life * Math.PI), .70);
        double radius = Math.max(.45, Math.abs(scale)) * (1.42 * envelope + .05);
        double pull = scale < 0 ? -1 : 1;
        for (int arm = 0; arm < 4; arm++) {
            Vec3 last = center;
            for (int segment = 1; segment <= 38; segment++) {
                double t = segment / 38.0;
                double spin = arm * Math.TAU / 4 + (t * 9.3 + time * .39) * pull;
                Vec3 ray = right.scale(Math.cos(spin)).add(up.scale(Math.sin(spin)));
                Vec3 point = center.add(ray.scale(radius * Math.pow(t, 1.27)))
                        .add(face.scale(.30 * (1 - t) * radius));
                double width = radius * Math.sin(t * Math.PI) * (.13 + t * .13) + .008;
                strand(pose, out, last, point, face.cross(ray), width, width, shade(0x101015, .81f));
                strand(pose, out, last.add(face.scale(.015)), point.add(face.scale(.015)), face.cross(ray),
                        width * .29, width * .16, shade(0xb2a9aa, (float) (.58 * envelope)));
                last = point;
            }
        }
    }

    private static void pickCore(SpellSurfaces.Writer out){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE);}
    private static void pickDetail(SpellSurfaces.Writer out){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);}
    private static void pickAccent(SpellSurfaces.Writer out){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT);}
    private static void granGather(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 core,double r,float time,float progress,MagicNetwork.VisualOrigin origin,int mask){
        boolean hollow=origin.transformedGran(),supreme=origin==MagicNetwork.VisualOrigin.GRAN_SUPREME,primal=supreme||origin==MagicNetwork.VisualOrigin.GRAN_REBIRTH;
        double radius=Math.max(.075,r);
        float swell=Math.clamp(progress,0,1);
        // Concentrated cyan-white energy rather than a large billboard.
        if((mask&1)!=0){
            pickCore(out);
            solidOrb(pose,out,core,radius*.61,false,shade(hollow?0xffdce5:0xf3ffff,1));
            solidOrb(pose,out,core,radius*.89,false,shade(hollow?0x510b26:0x35bbff,.64f));
            solidOrb(pose,out,core,radius*1.12,false,shade(hollow?0x180711:0x0a70e6,hollow?.58f:.16f));
        }
        if((mask&2)!=0)pickDetail(out);
        for(int k=0;(mask&2)!=0&&k<(supreme?16:primal?13:hollow?10:8);k++){
            double az=k*2.399963+time*.047,lat=Math.sin(k*1.83)*.84;
            Vec3 ray=new Vec3(Math.cos(az)*Math.sqrt(1-lat*lat),lat,Math.sin(az)*Math.sqrt(1-lat*lat));
            Vec3 a=perpendicular(ray),b=ray.cross(a).normalize(),previous=null;
            double length=radius*(supreme?2.7+3.6*swell:2.2+3.1*swell);
            for(int i=0;i<=10;i++){
                double f=i/10d,phase=time*.25+k*1.7-f*2.8;
                Vec3 next=core.add(ray.scale(radius*.78+length*f))
                        .add(a.scale(Math.sin(phase+f*8)*radius*.34*f))
                        .add(b.scale(Math.cos(phase*.72+f*5)*radius*.39*f));
                if(previous!=null){
                    double w=radius*(.095*(1-f)+.008);
                    tubeStroke(pose,out,previous,next,w*2.4,w*1.6,shade(hollow?0x210719:0x1163db,.35f));
                    tubeStroke(pose,out,previous,next,w,w*.64,shade(hollow?(k%3==0?0xffc0cb:0xd62a53):(k%3==0?0xdefdff:0x50d9ff),.92f));
                }
                previous=next;
            }
        }
        if(supreme&&(mask&4)!=0){
            pickAccent(out);
            for(int i=0;i<3;i++){
                Vec3 axis=new Vec3(Math.cos(i*Math.TAU/3+time*.09),.45,Math.sin(i*Math.TAU/3+time*.09)).normalize();
                Vec3 side=perpendicular(axis),up=axis.cross(side).normalize();
                double compression=1+2.4*(1-swell)+i*.22;
                ring(pose,out,core,side,up,axis,radius*compression,shade(0xff547a,.65f));
            }
        }
        // Crawling arcs on the surface remain irregular and close to the core.
        if((mask&4)!=0)pickAccent(out);
        for(int k=0;(mask&4)!=0&&k<(primal?9:hollow?7:5);k++){
            Vec3 axis=new Vec3(Math.sin(k*2.1+time*.11),.70,Math.cos(k*1.7+time*.12)).normalize();
            Vec3 side=perpendicular(axis),up=axis.cross(side).normalize(),previous=null;
            for(int j=0;j<=14;j++){
                double a=k*.9+time*.23+j*.28,rad=radius*(.98+.05*Math.sin(j*2.8+time*.38));
                Vec3 next=core.add(side.scale(Math.cos(a)*rad)).add(up.scale(Math.sin(a)*rad));
                if(previous!=null)tubeStroke(pose,out,previous,next,radius*.025,radius*.015,shade(hollow?0xff536f:0xb9faff,.9f));
                previous=next;
            }
        }
    }
    private static void ceroCoil(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 core, double scale,
                                 float time, float fade, boolean gran, float variant,MagicNetwork.VisualOrigin origin,int mask) {
        boolean transformed=origin.transformedDoble(),supreme=origin==MagicNetwork.VisualOrigin.DOBLE_SUPREME,primal=supreme||origin==MagicNetwork.VisualOrigin.DOBLE_REBIRTH;
        double radius = Math.max(.13, scale) * (gran ? 1.23 : 1.10);
        int rim = gran ? 0x1264a3 : variant == 1 ? 0xb53b10 : 0xb00832;
        int live = gran ? 0x80ddff : variant == 1 ? 0xffa044 : 0xff3f65;
        int shadow = gran ? 0x192341 : variant == 1 ? 0x56160f : 0x470b20;
        if(transformed){rim=0x310718;shadow=0x170513;live=variant>0?0xff8458:0xff355e;}
        if(supreme){rim=0x240713;shadow=0x09040e;live=variant>0?0xffc784:0xff285e;}
        if((mask&1)!=0){
            pickCore(out);
            solidOrb(pose,out,core,radius*.69,false,0xffffffff);
            solidOrb(pose,out,core,radius*1.03,false,shade(rim,.48f));
            solidOrb(pose,out,core,radius*1.19,false,shade(live,.18f));
        }

        // Tilt the two bands in opposite directions so the charge has depth from every side.
        if((mask&2)!=0)pickDetail(out);
        for (int band = 0; (mask&2)!=0&&band < (supreme?7:primal?5:transformed?4:3); band++) {
            double tilt = band * 1.13 + time * .047;
            Vec3 axis = new Vec3(Math.sin(tilt) * .58, band == 1 ? -.82 : .74, Math.cos(tilt) * .58).normalize();
            Vec3 side = perpendicular(axis), up = axis.cross(side);
            Vec3 previous = null;
            for (int step = 0; step <= 26; step++) {
                double t = step / 26d;
                double angle = time * .26 + band * Math.TAU / 3 + t * Math.TAU * 1.13;
                double latitude = -.71 + t * 1.42;
                double width = radius * (1.02 + .025 * band) * Math.sqrt(1 - latitude * latitude);
                Vec3 point = core.add(axis.scale(radius * latitude))
                        .add(side.scale(Math.cos(angle) * width)).add(up.scale(Math.sin(angle) * width));
                if (previous != null) {
                    double taper = Math.sin(Math.PI * t);
                    tubeStroke(pose, out, previous, point, radius * (.031 + .072 * taper),
                            radius * (.022 + .059 * taper), shade(shadow, .90f));
                    tubeStroke(pose, out, previous.add(point.subtract(core).scale(.045)),
                            point.add(point.subtract(core).scale(.045)), radius * (.011 + .033 * taper),
                            radius * (.008 + .029 * taper), shade(band == 1 ? 0xffedf3 : live, .96f));
                }
                previous = point;
            }
        }

        Vec3 normal = new Vec3(.24, .91, -.31).normalize();
        Vec3 tangent = perpendicular(normal), bitangent = normal.cross(tangent);
        if((mask&4)!=0)pickAccent(out);
        for (int ribbon = 0; (mask&4)!=0&&ribbon < (primal?8:transformed?6:5); ribbon++) {
            boolean longTail = variant == 3 || gran || transformed;
            double twist = time * .21 + ribbon * Math.TAU / 5;
            Vec3 prior = null;
            for (int step = 0; step <= 16; step++) {
                double t = step / 16d;
                double angle = twist - t * (1.6 + .24 * (ribbon % 3));
                double reach = radius * (1.0 + (longTail ? 4.6 : 2.1) * t * t);
                Vec3 radial = tangent.scale(Math.cos(angle)).add(bitangent.scale(Math.sin(angle)));
                Vec3 next = core.add(radial.scale(reach)).add(normal.scale(radius * (.15 + t * .52) * (ribbon % 2 == 0 ? 1 : -1)));
                if (prior != null) {
                    float opacity = (float) ((.68 + .32 * fade) * (1 - .73 * t));
                    double width = radius * (.12 * (1 - t) + .006);
                    strand(pose, out, prior, next, normal, width, width * .82, shade(shadow, opacity));
                    strand(pose, out, prior.add(radial.scale(radius * .018)), next.add(radial.scale(radius * .018)),
                            normal, width * .39, width * .27, shade(live, opacity));
                }
                prior = next;
            }
        }
    }
    private static int mixColor(int from, int to, float amount) {
        int red = Math.round(Mth.lerp(amount, (from >> 16) & 255, (to >> 16) & 255));
        int green = Math.round(Mth.lerp(amount, (from >> 8) & 255, (to >> 8) & 255));
        int blue = Math.round(Mth.lerp(amount, from & 255, to & 255));
        return red << 16 | green << 8 | blue;
    }

    private static void shrineSilhouettes(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center,
                                           double radius, float opacity) {
        for (int index = 0; index < 7; index++) {
            double angle = index * Math.TAU / 7;
            Vec3 depth = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 width = new Vec3(-depth.z, 0, depth.x);
            Vec3 base = center.add(depth.scale(radius * (index % 2 == 0 ? .79 : .62))).add(0, -.6, 0);
            double size = radius / 15;
            int column = shade(0x200c18, opacity * .63f);
            int lintel = shade(0x54202b, opacity * .53f);
            for (int side : new int[]{-1, 1})
                boneBox(pose, out, base.add(width.scale(side * .68 * size)).add(0, size, 0), width, Y, depth,
                        .10 * size, size, .14 * size, column);
            boneBox(pose, out, base.add(0, size * 2, 0), width, Y, depth,
                    size, .12 * size, .2 * size, lintel);
            boneBox(pose, out, base.add(0, size * 1.71, 0), width, Y, depth,
                    .84 * size, .055 * size, .10 * size, column);
        }
    }

    private static void voidConstellation(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center,
                                          double radius, float time, float opacity) {
        for (int index = 0; index < 44; index++) {
            Vec3 direction = radial(index, 44);
            double depth = .65 + .25 * Math.abs(Math.sin(index * 2.29));
            Vec3 point = center.add(direction.scale(radius * depth))
                    .add(0, Math.sin(time * .025 + index) * .19, 0);
            float light = opacity * (.26f + .49f * (float) (.5 + .5 * Math.sin(time * .081 + index)));
            Vec3 across = perpendicular(direction);
            Vec3 vertical = direction.cross(across);
            double size = .025 + .037 * (index % 4) / 3;
            int color = shade(index % 7 == 0 ? 0xffdcac : 0xb3d1ff, light);
            tubeStroke(pose, out, point.subtract(across.scale(size)), point.add(across.scale(size)), .009, .009, color);
            if (index % 4 != 0) continue;
            Vec3 top = point.add(vertical.scale(size * 2));
            Vec3 shoulder = top.add(across.scale(size * 1.5));
            tubeStroke(pose, out, point, top, .009, .009, color);
            tubeStroke(pose, out, top, shoulder, .009, .009, color);
            if (index % 8 == 0)
                tubeStroke(pose, out, shoulder, shoulder.subtract(vertical.scale(size)), .009, .004, color);
        }
    }

    private static void shrineCuts(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center,
                                   double radius, float time, float opacity, int seed) {
        int count = center.lengthSqr() < radius * radius * 2.25 ? 8 : 3;
        for (int index = 0; index < count; index++) {
            double elapsed = time + index * 2.13;
            long cycle = (long) (elapsed / 13);
            double life = elapsed / 13 - cycle;
            double angle = (seed * .61 + index * 2.39996 + cycle * 1.73) % Math.TAU;
            double elevation = Math.sin(angle * 2.3 + index) * .58;
            Vec3 radial = new Vec3(Math.cos(angle), elevation, Math.sin(angle)).normalize();
            Vec3 tangent = new Vec3(-radial.z, 0, radial.x).normalize();
            Vec3 cut = tangent.add(Y.scale(Math.sin(angle * 3.9) * .95)).normalize();
            Vec3 origin = center.add(radial.scale(radius * (.23 + .41 * Math.abs(Math.sin(angle * 4.1)))));
            double span = Math.min(3.7, radius * .23) * (.2 + .8 * Math.min(1, life * 5));
            double bend = ((index + cycle) & 1) == 0 ? .63 : .12;
            float alpha = opacity * (float) Math.min(life * 12, (1 - life) * 2.4);
            Vec3 previous = origin.subtract(cut.scale(span)).subtract(radial.scale(span * bend));
            for (int segment = 1; segment <= 20; segment++) {
                double t = segment / 20d;
                double taper = Math.sin(t * Math.PI);
                Vec3 point = origin.add(cut.scale(span * (2 * t - 1)))
                        .subtract(radial.scale(span * bend * (1 - taper)));
                double thickness = .008 + taper * (.05 + bend * .13);
                tubeStroke(pose, out, previous, point, thickness, thickness, shade(0x270911, alpha));
                Vec3 edge = Y.scale(.018 + thickness * .7);
                tubeStroke(pose, out, previous.add(edge), point.add(edge), thickness * .26, thickness * .26,
                        shade(0xffa9ab, alpha));
                Vec3 wake = radial.scale(-.05 - life * .3);
                tubeStroke(pose, out, previous.add(wake), point.add(wake), .012, .012,
                        shade(0xc73555, alpha * .53f));
                previous = point;
            }
        }
    }

    private static void boneBox(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 x, Vec3 y, Vec3 z,
                                double width, double height, double depth, int color) {
        Vec3[] v = new Vec3[8];
        for (int i = 0; i < 8; i++) v[i] = center.add(x.scale((i & 1) == 0 ? -width : width))
                .add(y.scale((i & 2) == 0 ? -height : height)).add(z.scale((i & 4) == 0 ? -depth : depth));
        int[] faces = {0, 1, 3, 2, 5, 4, 6, 7, 4, 0, 2, 6, 1, 5, 7, 3, 2, 3, 7, 6, 4, 5, 1, 0};
        for (int index : faces) vertex(pose, out, v[index], color);
    }

    private static void solidOrb(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, double radius, boolean bala) {
        solidOrb(pose, out, center, radius, bala, 0);
    }

    private static void solidOrb(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, double radius, boolean bala, int fill) {
        int layers = bala ? 6 : 12;
        int columns = bala ? 12 : 24;
        for (int y = 0; y < layers; y++) {
            for (int x = 0; x < columns; x++) {
                orbVertex(pose, out, center, radius, x / (double) columns, y / (double) layers, bala, fill);
                orbVertex(pose, out, center, radius, (x + 1d) / columns, y / (double) layers, bala, fill);
                orbVertex(pose, out, center, radius, (x + 1d) / columns, (y + 1d) / layers, bala, fill);
                orbVertex(pose, out, center, radius, x / (double) columns, (y + 1d) / layers, bala, fill);
            }
        }
    }

    private static void orbVertex(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, double radius,
                                  double column, double row, boolean bala, int fill) {
        double latitude = Math.PI * (row - .5), angle = column * Math.TAU;
        Vec3 normal = new Vec3(Math.cos(latitude) * Math.cos(angle), Math.sin(latitude), Math.cos(latitude) * Math.sin(angle));
        double light = Mth.clamp(.54 + normal.y * .27 - normal.x * .17 + normal.z * .09, 0, 1);
        int rgb = bala ? 0xff0000 | ((int) (62 + light * 151) << 8) | (int) (93 + light * 146)
                : ((int) (24 + light * 137) << 16) | ((int) (122 + light * 115) << 8) | 255;
        vertex(pose, out, center.add(normal.scale(radius)), fill == 0 ? shade(rgb, 1) : fill);
    }

    private static void mugetsuWave(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                                    Vec3 side, Vec3 up, float time, float previewRank) {
        double reach = Math.clamp((time + 1) / 11, 0, 1);
        float opacity = Math.clamp((78 - time) / 24, 0, 1);
        if (opacity <= 0 || start.distanceToSqr(end) < .1) return;
        int sections = Math.min(start.lengthSqr(), end.lengthSqr()) > 4096 ? 28 : 52;
        int facets = sections == 52 ? 24 : 14;
        Vec3[] previous = new Vec3[facets];
        Vec3[] ring = new Vec3[facets];
        for (int index = 0; index <= sections; index++) {
            double t = index / (double)sections;
            double envelope = (.12 + .88 * Math.pow(Math.sin(Math.PI * t), .66))
                    * (previewRank > 0 ? .95 + .025 * Math.clamp(previewRank, 1, 5) : 1);
            Vec3 center = start.lerp(end, t * reach)
                    .add(side.scale(envelope * .75 * Math.sin(t * 5.7 - time * .085)))
                    .add(up.scale(.55 + envelope * .54));
            for (int facet = 0; facet < facets; facet++) {
                double turn = facet * Math.TAU / facets;
                double fray = .12 * Math.sin(t * 59 - time * .24 + turn * 3);
                ring[facet] = center.add(side.scale(Math.cos(turn) * envelope * (.68 + t * 1.65 + fray)))
                        .add(up.scale(Math.sin(turn) * envelope * (5.25 + fray * 3)));
            }
            if (index > 0) for (int facet = 0; facet < facets; facet++) {
                int next = (facet + 1) % facets;
                float grain = .5f + .5f * (float)Math.sin(t * 42 - time * .18 + facet * .48);
                int body = shade(mixColor(0x08070e, 0x2e293d, grain * .53f), opacity);
                vertex(pose, out, previous[facet], body);
                vertex(pose, out, ring[facet], body);
                vertex(pose, out, ring[next], body);
                vertex(pose, out, previous[next], body);
                if (facet % 5 == 1 && index % 17 > 3) {
                    Vec3 guide = side.scale(Math.cos(facet * Math.TAU / facets) * .08);
                    strand(pose, out, previous[facet].add(guide), ring[facet].add(guide), up,
                            .024 + grain * .025, .036, shade(0xe3e4ef, opacity * (.27f + grain * .43f)));
                }
            }
            Vec3[] swap = previous;
            previous = ring;
            ring = swap;
        }
        mugetsuWake(pose, out, start, end, side, up, reach, time, opacity, sections == 52);
        Vec3 direction = end.subtract(start).normalize();
        if (time < 20) {
            float pressure = 1 - time / 20;
            ring(pose, out, start.add(direction.scale(.45 + time * .48)), side, up, direction,
                    .38 + time * .25, shade(0x888b9b, pressure * .56f));
        }
        if (time >= 11 && time < 44) {
            float pressure = 1 - (time - 11) / 33;
            ring(pose, out, end, side, up, direction, 1 + (time - 11) * .17, shade(0x9fa1b5, pressure * .48f));
        }
    }

    private static void mugetsuWake(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                                    Vec3 side, Vec3 up, double reach, float time, float opacity, boolean near) {
        int count = near ? 9 : 5;
        int segments = near ? 28 : 16;
        for (int ribbon = 0; ribbon < count; ribbon++) {
            Vec3 previous = null;
            double heading = ribbon * Math.TAU / count;
            double detach = Math.clamp((time - 7 - ribbon * .8) / 34, 0, 1);
            for (int step = 0; step <= segments; step++) {
                double t = step / (double)segments;
                double taper = Math.sin(t * Math.PI);
                double turn = heading + t * (3.1 + detach) - time * .024;
                double sway = Math.sin(t * 19 - time * .16 + heading) * .21;
                Vec3 point = start.lerp(end, t * reach)
                        .add(side.scale(taper * Math.cos(turn) * (1.65 + detach * 1.15 + sway)))
                        .add(up.scale(taper * Math.sin(turn) * (5.1 + detach * 1.8) + .92));
                if (previous != null) {
                    double width = .32 * taper * (1 - detach * .65);
                    strand(pose, out, previous, point, up, width, width, shade(0x12131e, opacity * .79f));
                    Vec3 edge = up.scale(width * .50);
                    float glint = (float)(.3 + .7 * Math.pow(Math.max(0, Math.sin(t * 21 - time * .22 + heading)), 2));
                    strand(pose, out, previous.add(edge), point.add(edge), side, width * .13, width * .10,
                            shade(0xd5d9e8, opacity * glint * .59f));
                }
                previous = point;
            }
        }
    }

    private static void granCone(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 forward,
                                 Vec3 side, Vec3 up, float time, float fade, float finalRadius) {
        float reach = (float)AnimeArtVisuals.beamReach(MagicNetwork.Effect.GRAN_CERO,finalRadius,time);
        Vec3 head = start.lerp(end, reach);
        double width = Mth.lerp(reach, .35, Math.max(.35, finalRadius));
        float alpha = Math.min(1, fade * 1.75f);
        int segments = dev.maxmod.HollowBalance.spiralSegments();
        if (Math.min(start.lengthSqr(), head.lengthSqr()) > 1024) segments /= 2;
        for (int stream = 0; stream < 3; stream++) {
            Vec3 previous = start;
            for (int step = 0; step <= segments; step++) {
                double t = step / (double) segments;
                double angle = t * Math.TAU * 2.4 - time * (.27 + stream * .04) + stream * Math.TAU / 3;
                Vec3 radial = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                Vec3 at = start.lerp(head, t).add(radial.scale(granRadius(width, t) * 1.08));
                if (step > 0) strand(pose, out, previous, at, radial, .038, .038,
                        shade(stream == 0 ? 0xe6fbff : 0x46b6ff, alpha * .74f));
                previous = at;
            }
        }
        for (int i = 0; i < 23; i++) {
            double along = (i * 11 % 23) / 25.0;
            double roll = i * 2.39996 + time * .13;
            Vec3 radial = side.scale(Math.cos(roll)).add(up.scale(Math.sin(roll)));
            Vec3 root = start.lerp(head, along).add(radial.scale(granRadius(width, along) + .08));
            Vec3 bend = root.add(forward.scale(1.3)).add(radial.scale(.48 + along * .48));
            Vec3 finish = bend.add(forward.scale(.9)).add(radial.scale(-.28));
            strand(pose, out, root, bend, radial, .069, .10, shade(0x44bffc, alpha));
            strand(pose, out, bend, finish, radial, .095, .008, shade(0xd3faff, alpha));
        }
        if (time > 3) {
            double pressure = width * (.92 + .055 * (time - 3));
            ring(pose, out, head, side, up, forward, pressure, shade(0x6ddfff, fade * .8f));
            ring(pose, out, head, side, up, forward, pressure * .84, shade(0xf1feff, fade * .92f));
        }
    }

    /** The transformed beam uses its resolved endpoint radius and separate native Studio geometry. */
    private static void transformedGranCone(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 start,Vec3 end,
            Vec3 forward,Vec3 side,Vec3 up,float time,float fade,float finalRadius,boolean primal,boolean supreme,int mask){
        double reach=AnimeArtVisuals.beamReach(MagicNetwork.Effect.GRAN_CERO,finalRadius,time);
        Vec3 tip=start.lerp(end,reach);
        if(start.distanceToSqr(tip)<.001)return;
        double width=Mth.lerp(reach,.35,Math.max(.35,finalRadius));
        int sides=dev.maxmod.HollowBalance.beamSides();
        int sections=dev.maxmod.HollowBalance.spiralSegments();
        if(Math.min(start.lengthSqr(),tip.lengthSqr())>1024){sides=Math.max(8,sides/2);sections=Math.max(8,sections/2);}
        if((mask&1)!=0){
            pickCore(out);
            for(int j=0;j<sections;j++){
                double a=j/(double)sections,b=(j+1d)/sections;
                Vec3 p=start.lerp(tip,a),q=start.lerp(tip,b);
                for(int k=0;k<sides;k++){
                    double theta=Math.TAU*k/sides,next=Math.TAU*(k+1)/sides;
                    Vec3 u=side.scale(Math.cos(theta)).add(up.scale(Math.sin(theta)));
                    Vec3 v=side.scale(Math.cos(next)).add(up.scale(Math.sin(next)));
                    double ra=granRadius(width,a)*(supreme?.88+.15*Math.cos(theta*3-a*12+time*.25):.94+.08*Math.sin(theta*5+a*17-time*.48));
                    double rb=granRadius(width,b)*(supreme?.88+.15*Math.cos(theta*3-b*12+time*.25):.94+.08*Math.sin(theta*5+b*17-time*.48));
                    int ink=shade((k+j)%4==0?0x520c2a:0x180613,fade*.78f);
                    out.vertex(p.add(u.scale(ra)),ink,0,(float)(a*7));
                    out.vertex(p.add(v.scale(ra)),ink,1,(float)(a*7));
                    out.vertex(q.add(v.scale(rb)),ink,1,(float)(b*7));
                    out.vertex(q.add(u.scale(rb)),ink,0,(float)(b*7));
                }
            }
        }
        if((mask&2)!=0){
            pickDetail(out);
            int streams=supreme?7:primal?5:3;
            for(int stream=0;stream<streams;stream++){
                Vec3 previous=null;
                for(int j=0;j<=sections*2;j++){
                    double t=j/(sections*2d);
                    double angle=t*Math.TAU*(supreme?(stream%2==0?2.2:-2.2):primal?3.3:2.5)-time*(.28+stream*.036)+stream*Math.TAU/streams;
                    Vec3 radial=side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                    double radius=granRadius(width,t);
                    Vec3 point=start.lerp(tip,t).add(radial.scale(radius*(1.08+.06*Math.sin(t*15+time*.3+stream))));
                    if(previous!=null){
                        double w=Math.max(.018,radius*(.038+.018*Math.sin(t*18+stream)));
                        strand(pose,out,previous,point,radial,w*2.6,w*1.8,shade(0x42091e,fade*.9f));
                        strand(pose,out,previous,point,radial,w,w*.64,shade(stream%2==0?0xff9daf:0xed2855,fade*.94f));
                    }
                    previous=point;
                }
            }
        }
        if((mask&4)!=0){
            pickAccent(out);
            int count=primal?30:19;
            for(int i=0;i<count;i++){
                double t=(i*11%count)/(double)count,roll=i*2.399963+time*.16;
                Vec3 radial=side.scale(Math.cos(roll)).add(up.scale(Math.sin(roll)));
                double radius=granRadius(width,t);
                Vec3 root=start.lerp(tip,t).add(radial.scale(radius));
                Vec3 bend=root.add(forward.scale(.65+radius*.18)).add(radial.scale(radius*.19));
                Vec3 finish=bend.add(forward.scale(.6)).add(radial.scale(-radius*.12));
                double w=Math.max(.018,radius*.025);
                strand(pose,out,root,bend,radial,w,w*1.4,shade(0xe3234c,fade*.8f));
                strand(pose,out,bend,finish,radial,w*1.4,.003,shade(0xffa8b7,fade*.83f));
            }
            for(int i=0;i<(supreme?6:primal?4:3);i++){
                double t=(time*.075+i*.21)%1;
                double r=granRadius(width,t)*(1.12+.13*i);
                ring(pose,out,start.lerp(tip,t),side,up,forward,r,shade(0xff536f,fade*.62f));
            }
        }
    }

    static double granRadius(double width, double along) {
        double shoulder = Mth.lerp(along, .35, width);
        if (along < .88) return shoulder;
        double cap = (along - .88) / .12;
        return shoulder * Math.sqrt(Math.max(0, 1 - cap * cap));
    }

    private static void disc(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, double radius, float time,int mask) {
        double[] bands = {0, .59, .77, 1};
        int[] colors = {0xffffc5, 0xffc736, 0xffef65, 0xff8028};
        double height = Math.max(.022, Math.min(.08, radius * .046));
        if((mask&1)!=0)pickCore(out);
        if((mask&1)!=0)for (int face : new int[]{1, -1}) {
            for (int i = 0; i < 48; i++) {
                int current = face > 0 ? i + 1 : i;
                int next = face > 0 ? i : i + 1;
                for (int band = 0; band < bands.length - 1; band++) {
                    Vec3 a = discPoint(center, current, bands[band], radius, face * height, time);
                    Vec3 b = discPoint(center, next, bands[band], radius, face * height, time);
                    Vec3 c = discPoint(center, next, bands[band + 1], radius, face * height, time);
                    Vec3 d = discPoint(center, current, bands[band + 1], radius, face * height, time);
                    vertex(pose, out, a, shade(colors[band], 1));
                    vertex(pose, out, d, shade(colors[band + 1], 1));
                    vertex(pose, out, c, shade(colors[band + 1], 1));
                    vertex(pose, out, b, shade(colors[band], 1));
                }
            }
        }
        if((mask&2)!=0)pickDetail(out);
        for (int i = 0; (mask&2)!=0&&i < 48; i++) {
            Vec3 top = discPoint(center, i, 1, radius, height, time);
            Vec3 next = discPoint(center, i + 1, 1, radius, height, time);
            vertex(pose, out, top, shade(0xff9b3e, 1));
            vertex(pose, out, next, shade(0xff9b3e, 1));
            vertex(pose, out, next.add(0, -2 * height, 0), shade(0xff781f, 1));
            vertex(pose, out, top.add(0, -2 * height, 0), shade(0xff781f, 1));
        }
    }

    private static Vec3 discPoint(Vec3 center, int sample, double band, double radius, double height, float time) {
        double angle = sample * Math.TAU / 48 + time * .28;
        double tooth = band == 1 ? (sample % 2 == 0 ? .90 : 1.05) : band;
        return center.add(Math.cos(angle) * tooth * radius, height, Math.sin(angle) * tooth * radius);
    }

    private static void centipedeEntry(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 feet, float time, float fade) {
        float phase = Mth.clamp(time / 31, 0, 1);
        double radius = .54 + 2.35 * phase * phase;
        for (int ribbon = 0; ribbon < 5; ribbon++) {
            for (int i = 0; i < 13; i++) {
                double a = i / 13d, b = (i + 1) / 13d;
                double turnA = a * 4.8 - time * .17 + ribbon * 1.26;
                double turnB = b * 4.8 - time * .17 + ribbon * 1.26;
                Vec3 root = feet.add(Math.cos(turnA) * radius, .13 + a * 3.45, Math.sin(turnA) * radius);
                Vec3 tip = feet.add(Math.cos(turnB) * radius, .13 + b * 3.45, Math.sin(turnB) * radius);
                double thickness = .24 * Math.sin(a * Math.PI) + .015;
                strand(pose, out, root, tip, Y, thickness, thickness, shade(0x160614, fade));
                strand(pose, out, root.add(0, .10, 0), tip.add(0, .10, 0), Y, .029, .026, shade(0xff2254, fade));
            }
        }
        if (time >= 27) burst(pose, out, feet, time - 27, fade, MagicNetwork.Effect.BLOOD_ENTRY, 1.32);
    }

    private static void centipedeSlam(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 side,
                                      Vec3 up, float time, float fade) {
        Vec3 forward = end.subtract(start).normalize();
        Vec3 point = start.lerp(end, .82).subtract(up.scale(.70));
        ring(pose, out, point, side, forward, up, .8 + time * .13, shade(0xf53a61, fade));
        ring(pose, out, point, side, forward, up, 1.25 + time * .22, shade(0xce5687, fade * .65f));
        for (int i = 0; i < 11; i++) {
            Vec3 root = start.lerp(end, i / 11.0).subtract(up.scale(.71));
            Vec3 tip = root.add(up.scale(.4 + i % 3 * .35 + time * .022))
                    .add(side.scale((i % 2 == 0 ? 1 : -1) * (.2 + time * .04)));
            strand(pose, out, root, tip, side, .12, 0, shade(0xff3f67, fade));
        }
    }

    private static void auraShell(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 feet, double width,
                                  double height, float time, int color, float opacity) {
        int tint = shade(color, opacity);
        for (int band = 0; band < 14; band++) {
            double low = band / 14d, high = (band + 1) / 14d;
            for (int i = 0; i < 36; i++) {
                double left = i * Math.TAU / 36, right = (i + 1) * Math.TAU / 36;
                vertex(pose, out, auraPoint(feet, width, height, time, low, left), tint);
                vertex(pose, out, auraPoint(feet, width, height, time, low, right), tint);
                vertex(pose, out, auraPoint(feet, width, height, time, high, right), tint);
                vertex(pose, out, auraPoint(feet, width, height, time, high, left), tint);
            }
        }
    }

    static Vec3 auraPoint(Vec3 base, double width, double height, float time, double rise, double angle) {
        double lower = Math.min(1, rise / .21);
        double radius = width * Math.sqrt(lower * (2 - lower)) * Math.pow(1 - rise, .61);
        radius *= 1 + .075 * Math.sin(angle * 7 + time * .22 + rise * 11) * Math.sin(rise * Math.PI);
        return base.add(Math.cos(angle) * radius, height * rise - .13, Math.sin(angle) * radius);
    }

    private static void divergentPending(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 at, Vec3 forward,
                                        Vec3 side, Vec3 up, float time, float fade, float duration) {
        out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PENDING_STREAKS);
        double progress = Mth.clamp(time / duration, 0, 1);
        double radius = .14 + .14 * progress;
        for (int i = 0; i < 5; i++) {
            double angle = i * Math.TAU / 5 + time * .19;
            Vec3 radial = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 tangent = side.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle)));
            Vec3 a = at.add(radial.scale(radius * 1.25));
            Vec3 b = at.add(radial.scale(radius * .70)).add(tangent.scale(.07));
            strand(pose, out, a, b, forward, .035, .018, shade(0x080b18, .83f));
            strand(pose, out, b, at.add(radial.scale(.035)), forward, .017, 0, shade(0x5798e5, .72f));
        }
    }

    /** Native graph nodes call the same procedural geometry and emission replay as the original contact. */
    private static void divergentContactLayers(PoseStack.Pose pose,SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 at,Vec3 forward,Vec3 side,Vec3 up,float time,float fade,float durationOrStrength,boolean pending){
        var phase=dev.maxmod.client.veilfx.VeilFxPhaseProjects.visualPhase(visual);
        var project=dev.maxmod.client.veilfx.VeilFxPhaseProjects.forVisual(visual);
        if(project==null||!dev.maxmod.client.veilfx.VeilFxNativeImpactLayers.supports(phase)||dev.maxmod.client.veilfx.VeilFxNativeImpactLayers.unmodified(project.graph(),phase)){
            if(pending)divergentPending(pose,out,at,forward,side,up,time,fade,durationOrStrength);
            else divergentImpact(pose,out,at,forward,side,up,time,fade,durationOrStrength,false,dev.maxmod.client.veilfx.VeilFxMoveProfiles.style(visual).impact());
            return;
        }
        var base=impactPose(at,forward,side,up);
        double age=project.graph().normalizedAge(time);
        for(var n:project.graph().nodes()){
            if(!n.renderer().nativeImpact()||!n.enabled()||!n.window().active(age))continue;
            double local=n.window().local(age);
            var look=n.nativeLook();
            out.pickNative(n);
            withImpactLayer(out,n,base,at,forward,side,up,local,()->{
                int count=look.count(5);
                double strength=look.strength(1),thickness=look.thickness(1)*strength;
                if(strength<=0)return;
                if(pending){
                    double progress=Mth.clamp(time/durationOrStrength,0,1);
                    double radius=(.14+.14*progress)*look.reach(1);
                    for(int i=0;i<count;i++){
                        double angle=i*Math.TAU/count+time*.19;
                        Vec3 radial=side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                        Vec3 tangent=side.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle)));
                        Vec3 a=at.add(radial.scale(radius*1.25)),b=at.add(radial.scale(radius*.70)).add(tangent.scale(.07));
                        strand(pose,out,a,b,forward,.035*thickness,.018*thickness,shade(0x080b18,.83f));
                        strand(pose,out,b,at.add(radial.scale(.035)),forward,.017*thickness,0,shade(look.tint(0x5798e5),.72f));
                    }
                }else{
                    double radius=(.12+time*.027)*look.reach(1);
                    for(int i=0;i<count;i++){
                        double angle=i*Math.TAU/count;
                        Vec3 radial=side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                        strand(pose,out,at,at.add(radial.scale(radius)),forward,.023*thickness,0,shade(look.tint(0xdedbd5),fade));
                    }
                }
            });
        }
        out.pickNative(null);
    }

    private static dev.maxmod.client.veilfx.VeilFxTransforms.Pose impactPose(Vec3 at,Vec3 forward,Vec3 side,Vec3 up){
        return new dev.maxmod.client.veilfx.VeilFxTransforms.Pose(
            new dev.maxmod.client.veilfx.VeilFxTransforms.V(at.x,at.y,at.z),
            new dev.maxmod.client.veilfx.VeilFxTransforms.V(side.x,side.y,side.z),
            new dev.maxmod.client.veilfx.VeilFxTransforms.V(up.x,up.y,up.z),
            new dev.maxmod.client.veilfx.VeilFxTransforms.V(forward.x,forward.y,forward.z));
    }
    private static void withImpactLayer(SpellSurfaces.Writer out,dev.maxmod.client.veilfx.VeilFxGraph.Node n,dev.maxmod.client.veilfx.VeilFxTransforms.Pose base,Vec3 at,Vec3 forward,Vec3 side,Vec3 up,double local,Runnable draw){
        double sx=n.width().sample(local),sy=n.height().sample(local),sz=n.depth().sample(local),alpha=n.opacity().sample(local);
        if(sx<=0||sy<=0||sz<=0||alpha<=0)return;
        var localPose=base.local(n.spatialAt(local),1,1,1);
        out.withLayer(point->{
            Vec3 delta=point.subtract(at);
            var mapped=localPose.point(new dev.maxmod.client.veilfx.VeilFxTransforms.V(delta.dot(side)*sx,delta.dot(up)*sy,delta.dot(forward)*sz));
            return new Vec3(mapped.x(),mapped.y(),mapped.z());
        },alpha,n.emissiveMultiplier().sample(local),draw);
    }

    private static void divergentImpactLayers(PoseStack.Pose pose,SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 at,Vec3 forward,Vec3 side,Vec3 up,float time,float fade,float strength,boolean cursed){
        var style=dev.maxmod.client.veilfx.VeilFxMoveProfiles.style(visual).impact();
        var phase=dev.maxmod.client.veilfx.VeilFxPhaseProjects.visualPhase(visual);
        var project=dev.maxmod.client.veilfx.VeilFxPhaseProjects.forVisual(visual);
        if(project==null||!dev.maxmod.client.veilfx.VeilFxNativeImpactLayers.supports(phase)||dev.maxmod.client.veilfx.VeilFxNativeImpactLayers.unmodified(project.graph(),phase)){
            divergentImpact(pose,out,at,forward,side,up,time,fade,strength,cursed,style);return;
        }
        var origin=new dev.maxmod.client.veilfx.VeilFxTransforms.V(at.x,at.y,at.z);
        var base=new dev.maxmod.client.veilfx.VeilFxTransforms.Pose(origin,
            new dev.maxmod.client.veilfx.VeilFxTransforms.V(side.x,side.y,side.z),
            new dev.maxmod.client.veilfx.VeilFxTransforms.V(up.x,up.y,up.z),
            new dev.maxmod.client.veilfx.VeilFxTransforms.V(forward.x,forward.y,forward.z));
        double age=project.graph().normalizedAge(time);
        for(var n:project.graph().nodes()){
            if(!n.renderer().nativeImpact()||!n.enabled()||!n.window().active(age))continue;
            double local=n.window().local(age),sx=n.width().sample(local),sy=n.height().sample(local),sz=n.depth().sample(local),alpha=n.opacity().sample(local);
            if(sx<=0||sy<=0||sz<=0||alpha<=0)continue;
            var localPose=base.local(n.spatialAt(local),1,1,1);
            var isolated=dev.maxmod.client.veilfx.VeilFxNativeImpactLayers.isolate(style,n);
            out.pickNative(n);
            out.withLayer(point->{
                Vec3 delta=point.subtract(at);
                var mapped=localPose.point(new dev.maxmod.client.veilfx.VeilFxTransforms.V(delta.dot(side)*sx,delta.dot(up)*sy,delta.dot(forward)*sz));
                return new Vec3(mapped.x(),mapped.y(),mapped.z());
            },alpha,n.emissiveMultiplier().sample(local),()->divergentImpact(pose,out,at,forward,side,up,time,fade,strength,cursed,isolated));
        }
        out.pickNative(null);
    }

    private static void divergentImpact(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 at, Vec3 forward,
                                         Vec3 side, Vec3 up, float time, float fade, float strength, boolean cursed,dev.maxmod.client.veilfx.VeilFxMoveProfiles.Impact style) {
        // The ordinary first hit is deliberately small and neutral, not a second supernatural burst.
        if (!cursed && strength < 1) {
            out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_INITIAL_STREAKS);
            double r = .12 + time * .027;
            for (int i = 0; i < 5; i++) {
                double a = i * Math.TAU / 5;
                Vec3 v = side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                strand(pose, out, at, at.add(v.scale(r)), forward, .023, 0, shade(0xdedbd5, fade));
            }
            return;
        }
        int core = cursed ? 0x080507 : 0x080b18;
        int edge = cursed ? 0x9e1233 : 0x3679c7;
        int current = cursed ? 0xcf2047 : 0x6ca9f2;
        int highlight = cursed ? 0xec3658 : 0xb4d6ff;
        edge=style.tint(edge,.66);current=style.tint(current,.91);highlight=style.tint(highlight,1.35);
        double progress = Mth.clamp(time / (cursed ? 16f : 15f), 0, 1);
        double burst = 1 - Math.pow(1 - progress, style.expansion());
        double radius = strength * (.19 + .67 * burst)*style.reach();
        float flash = (float) Math.max(0, 1 - time / 4.0);
        if (flash > 0&&style.core()>0) {
            out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_IMPACT_CORE);
            solidOrb(pose, out, at, strength * (.18 + .05 * flash)*style.core(), false, shade(core, fade));
            solidOrb(pose, out, at.subtract(forward.scale(.04)), strength * .075*style.core(), false, shade(highlight, flash));
        }
        for (int i = 0; i < style.count(); i++) {
            double angle = i * Math.TAU / style.count() + Math.sin(i * 2.1) * .16;
            Vec3 radial = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 tangent = side.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle)));
            double reach = radius * (.82 + .34 * Math.sin(i * 4.3 + 1));
            Vec3 from = at.add(radial.scale(radius * .17));
            Vec3 mid = at.add(radial.scale(reach * .58)).add(tangent.scale(.12 * radius * Math.sin(i)))
                    .add(forward.scale(.16 * radius * Math.cos(i * 3.2)));
            Vec3 tip = at.add(radial.scale(reach)).add(tangent.scale(.18 * radius * Math.cos(i * 2.7)))
                    .add(forward.scale(radius * (.12 + .17 * Math.sin(i))));
            double w = (.06 + .08 * (1 - progress)) * strength*style.thickness()*style.rays();
            if(style.rays()>0){
            out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_IMPACT_STREAKS);
            strand(pose, out, from, mid, forward, w, w * .65, shade(core, fade));
            strand(pose, out, mid, tip, forward, w * .65, 0, shade(core, fade));
            strand(pose, out, from, mid, forward, w * .31, w * .20, shade(edge, fade));
            strand(pose, out, mid, tip, forward, w * .20, 0, shade(i % 4 == 0 ? highlight : current, fade));
            }
            if (style.ring()>0&&time > 2 && i % 2 == 0) {
                out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_IMPACT_RING);
                double ringRadius = radius * 1.23*style.ring();
                Vec3 a = at.add(radial.scale(ringRadius));
                double next = angle + .33*13/style.count();
                Vec3 b = at.add(side.scale(Math.cos(next) * ringRadius)).add(up.scale(Math.sin(next) * ringRadius));
                strand(pose, out, a, b, forward, .026 * (1 - progress)*style.thickness(), .012*style.thickness(), shade(edge, fade * .76f));
            }
        }
        if(style.shockwave()>0&&progress>0){
            out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_IMPACT_SHOCKWAVE);
            double r=radius*(1.1+.65*progress);
            ring(pose,out,at,side,up,forward,r,shade(highlight,fade*(float)(style.shockwave()*(1-progress))));
        }
        out.pickNative(null);
    }

    private static void swapRock(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 at, float time, boolean landed) {
        double spin = .42;
        Vec3 top = at.add(.025, .17, .035);
        Vec3 bottom = at.add(-.055, -.15, 0);
        int[] colors = {0xff6b6471, 0xff585160, 0xff77717d, 0xff504958, 0xff80788a};
        for (int i = 0; i < colors.length; i++) {
            double a = spin + i * Math.TAU / colors.length;
            double b = spin + (i + 1) * Math.TAU / colors.length;
            Vec3 left = at.add(Math.cos(a) * .22, i % 2 * .046, Math.sin(a) * .19);
            Vec3 right = at.add(Math.cos(b) * .22, ((i + 1) % colors.length) % 2 * .046, Math.sin(b) * .19);
            vertex(pose, out, top, colors[i]);
            vertex(pose, out, left, colors[i]);
            vertex(pose, out, bottom, colors[i]);
            vertex(pose, out, right, colors[i]);
            if (i % 2 == 0) {
                Vec3 edge = left.lerp(right, .54);
                strand(pose, out, top.lerp(edge, .36), bottom.lerp(edge, .57), right.subtract(left).normalize(),
                        .017, .011, 0xffb79bfb);
            }
        }
        Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
        if (landed) ring(pose, out, at.add(0, -.12, 0), x, z, Y, .42 + .045 * Math.sin(time * .14), 0xb38c65d8);
    }

    private static void transformedDoble(PoseStack.Pose pose,SpellSurfaces.Writer out,MagicNetwork.Visual visual,
            Vec3 start,Vec3 end,Vec3 forward,Vec3 side,Vec3 up,float time,float fade,int mask){
        if(start.distanceToSqr(end)<.001)return;
        boolean supreme=visual.origin()==MagicNetwork.VisualOrigin.DOBLE_SUPREME,primal=supreme||visual.origin()==MagicNetwork.VisualOrigin.DOBLE_REBIRTH;
        int live=visual.scale()>0?(supreme?0xffc784:0xff8650):(supreme?0xff285e:0xff375e);
        double width=Math.max(.06,Math.abs(visual.scale()))*Math.sqrt(fade);
        double spin=visual.studioProgress()>=0?visual.studioProgress()*Math.TAU:time*.16;
        if((mask&1)!=0){
            pickCore(out);
            solidOrb(pose,out,start,width*.72,false,shade(0xffebef,fade));
            solidOrb(pose,out,start,width*1.05,true,shade(0x36071d,fade*.75f));
        }
        if((mask&2)!=0){
            pickDetail(out);
            int strands=supreme?7:primal?5:3,segments=Math.min(32,dev.maxmod.HollowBalance.spiralSegments());
            for(int strandIndex=0;strandIndex<strands;strandIndex++){
                Vec3 previous=null;
                for(int j=0;j<=segments;j++){
                    double t=j/(double)segments;
                    double angle=t*Math.TAU*(supreme?(strandIndex%2==0?3.8:-2.2):3.1)-spin*2+strandIndex*Math.TAU/strands;
                    Vec3 radial=side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
                    double envelope=Math.min(1,.4+t*3)*Math.sqrt(Math.clamp((1-t)/.10,0,1));
                    Vec3 point=start.lerp(end,t).add(radial.scale(width*envelope*(1.10+.10*Math.sin(t*19-spin*3))));
                    if(previous!=null){
                        double w=Math.max(.006,width*.055*envelope);
                        strand(pose,out,previous,point,radial,w*3,w*2,shade(0x2c071c,fade*.88f));
                        strand(pose,out,previous,point,radial,w,w*.7,shade(live,fade*.9f));
                    }
                    previous=point;
                }
            }
        }
        if((mask&4)!=0){
            pickAccent(out);
            for(int i=0;i<(primal?5:3);i++){
                double t=(spin/Math.TAU+i*.23)%1;
                double r=width*(1.08+.31*Math.sin(Math.PI*t));
                ring(pose,out,start.lerp(end,t),side,up,forward,r,shade(live,fade*.7f));
            }
        }
    }

    private static void cero(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end, Vec3 forward,
                             Vec3 side, Vec3 up, float time, float fade, MagicNetwork.Effect effect, float scale,int mask) {
        boolean ki = effect == MagicNetwork.Effect.KI_BEAM || effect == MagicNetwork.Effect.SWEEP_BEAM;
        boolean dual = effect == MagicNetwork.Effect.CERO_DOBLE;
        boolean sustained = dual && scale != 0;
        boolean pointBlank=effect==MagicNetwork.Effect.CERO&&scale==-6;
        double sizeFactor=pointBlank?.28:1;
        double width = (ki ? scale > 0 ? scale : 1.12 : pointBlank?.17:.58 * Math.max(1, Math.abs(scale))) * Math.sqrt(fade);
        int bright = ki ? 0x81afff : dual && scale >= 0 ? 0xffa02d : 0xff364f;
        int core = 0xffffff;
        Vec3 tip = start.lerp(end,AnimeArtVisuals.beamReach(effect,scale,time));
        if((mask&1)!=0)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_SPATIAL);
        if ((mask&1)!=0&&!ki && !sustained) {
            float ignition = Mth.clamp(1 - time / 5, 0, 1);
            solidOrb(pose, out, start.add(forward.scale(.22)), width * (.46 + ignition * .30),
                    false, shade(0xffffff, fade));
            ring(pose, out, start.add(forward.scale(.35)), side, up, forward, width * (1 + time * .14),
                    shade(bright, ignition * .84f));
        }
        if ((mask&1)!=0&&ki) {
            for (int pulse = 0; pulse < 5; pulse++) {
                double reach = (time * .075 + pulse * .2) % 1;
                Vec3 point = start.lerp(tip, reach);
                double rim = width * (.85 + 1.35 * reach);
                ring(pose, out, point, side, up, forward, rim, shade(0x56afff, fade * .77f));
                ring(pose, out, point, side, up, forward, rim * .87, shade(0xeeffff, fade * .91f));
            }
            solidOrb(pose, out, start.add(forward.scale(.17)), width * .53, false, shade(0xfffeff, fade));
        }
        for (int i = 0; (mask&1)!=0&&i < (sustained ? 0 : 3); i++) {
            double travel = Mth.clamp(.045 + time * .032 + i * .115, 0, .95);
            Vec3 center = start.lerp(tip, travel);
            double radius = width * (1.2 + i * .12) + time * .049*sizeFactor;
            ring(pose, out, center, side, up, forward, radius, shade(bright, fade * .85f));
        }
        if((mask&2)!=0)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);
        for (int i = 0; (mask&2)!=0&&i < 16; i++) {
            double angle = i * 2.39996 + time * (i % 2 == 0 ? .065 : -.055);
            Vec3 radial = side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 center = start.lerp(tip, .12 + (i * 11 % 29) / 35.0);
            Vec3 from = center.add(radial.scale(width * (.49 + i % 4 * .15)));
            Vec3 bend = from.add(forward.scale((.4 + i % 7 * .20)*sizeFactor)).add(radial.scale(width * .41));
            Vec3 to = bend.add(forward.scale((.7 + i % 3 * .7)*sizeFactor)).subtract(radial.scale(width * .30));
            strand(pose, out, from, bend, radial, width * .065, width * .09, shade(bright, fade));
            strand(pose, out, bend, to, radial, width * .09, .005, shade(core, fade));
        }
        if ((mask&1)!=0&&!sustained && time > 1.5) {
            out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_SPATIAL);
            double front = width * 1.17 + time * .105*sizeFactor;
            ring(pose, out, tip, side, up, forward, front, shade(bright, fade));
            ring(pose, out, tip, side, up, forward, front * .78, shade(core, fade * .9f));
        }
    }

    private static void projectileContact(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center,
                                          Vec3 axis, Vec3 side, Vec3 up, float time, float fade, float scale) {
        boolean steam = scale < 0;
        double size = Math.abs(scale), progress = Mth.clamp(time / 18f, 0, 1);
        int dark = steam ? 0x71848a : 0x241c3b;
        int light = steam ? 0xe1f1f4 : 0xb8a7ff;
        double core = size * (.16 + .38 * Math.min(1, time / 3f)) * Math.max(.05, 1 - progress);
        energyOrb(pose, out, center, core, time, dark, light, fade * (steam ? .48f : .90f));
        for (int plane = 0; plane < 3; plane++) {
            Vec3 x = plane == 0 ? side : plane == 1 ? up : axis;
            Vec3 y = plane == 0 ? up : plane == 1 ? axis : side;
            Vec3 normal = x.cross(y).normalize();
            double radius = size * (.26 + progress * (1.65 - plane * .18));
            ring(pose, out, center, x, y, normal, radius, shade(light, fade * .65f));
            ring(pose, out, center, x, y, normal, radius * .84, shade(dark, fade * .50f));
            for (int i = 0; i < 9; i++) {
                double angle = i * Math.TAU / 9 + plane * .71 + time * .045;
                Vec3 radial = x.scale(Math.cos(angle)).add(y.scale(Math.sin(angle)));
                Vec3 at = center.add(radial.scale(radius)).add(normal.scale((i % 3 - 1) * .12 * size));
                Vec3 tip = at.add(radial.scale(size * (.14 + progress * .31)));
                tubeStroke(pose, out, at, tip, size * .028, 0, shade(light, fade * .7f));
            }
        }
    }

    private static void burst(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, float time, float fade,
                              MagicNetwork.Effect effect, double scale) {
        int tint = switch (effect) {
            case HOLLOW_ENTRY -> 0xff365d;
            case BLOOD_ENTRY -> 0xbe153f;
            case DECAY_GRIP -> 0xcad84e;
            case CAJA_BIND -> 0xc888ff;
            case HOLLOW_WARD -> 0xffd08e;
            case KI_FLARE -> 0xffffff;
            default -> 0x6aeaff;
        };
        Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
        double radius = (.65 + Math.min(time * .16, 3.8)) * scale;
        for (int row = 0; row < 3; row++) {
            ring(pose, out, center.add(0, row * .6 + .06, 0), x, z, Y, radius * (1 - row * .17), shade(tint, fade));
        }
        for (int i = 0; i < 16; i++) {
            double angle = i * Math.TAU / 16 + time * .036;
            Vec3 outward = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 side = outward.cross(Y);
            Vec3 root = center.add(outward.scale(radius * .55)).add(0, .09, 0);
            Vec3 shoulder = center.add(outward.scale(radius)).add(0, .5 + i % 3 * .38, 0);
            Vec3 tip = shoulder.add(0, .7 + i % 4 * .45 + time * .026, 0).add(side.scale(.32));
            strand(pose, out, root, shoulder, side, .02, .095, shade(tint, fade));
            strand(pose, out, shoulder, tip, side, .12, 0, shade(i % 3 == 0 ? 0xfffcf5 : tint, fade));
        }
    }

    private static void shroud(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 feet, double height,
                               float time, float fade, boolean hollow) {
        double width = hollow ? .85 : 1.4 + height * .15;
        int light = hollow ? 0xff415e : 0xc2a4db;
        int shade = hollow ? 0x250912 : 0x0b0710;
        for (int i = 0; i < (hollow ? 6 : 12); i++) {
            double angle = i * 2.39996 + time * .065;
            Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 rim = new Vec3(-radial.z, 0, radial.x);
            Vec3 root = feet.add(radial.scale(width * .95)).add(0, .1, 0);
            Vec3 elbow = feet.add(radial.scale(width * (1.12 + i % 3 * .15))).add(0, height * .39, 0);
            Vec3 tip = feet.add(radial.scale(width * .62)).add(rim.scale(.5)).add(0, height * (.65 + i % 4 * .14), 0);
            strand(pose, out, root, elbow, rim, .04, .16 + width * .12, shade(shade, fade * .85f));
            strand(pose, out, elbow, tip, rim, .16 + width * .12, 0, shade(shade, fade * .85f));
            strand(pose, out, elbow.add(rim.scale(.14)), tip, rim, .037, 0, shade(light, fade * .65f));
        }
        ring(pose, out, feet.add(0, .06, 0), new Vec3(1, 0, 0), new Vec3(0, 0, 1), Y,
                width * 1.25, shade(light, fade * .65f));
    }

    private static void hollowSlash(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 forward,
                                    Vec3 side, Vec3 up, float time, float fade, boolean leftHanded) {
        Vec3 handSide = side.scale(leftHanded ? 1 : -1);
        Vec3 tilt = handSide.add(up.scale(.69)).normalize();
        Vec3 blade = up.subtract(handSide.scale(.66)).normalize();
        double radius = 1.18 + Mth.clamp(time / 7, 0, 1) * 1.40;
        double leading = 1.32 - Mth.clamp((time + .25) / 4.25, 0, 1) * 2.64;
        double trailing = Math.min(1.40, leading + .47 + time * .18);
        for (int i = 0; i < 13; i++) {
            double a = Mth.lerp(i / 13.0, trailing, leading);
            double b = Mth.lerp((i + 1) / 13.0, trailing, leading);
            Vec3 start = center.add(forward.scale(Math.cos(a) * radius)).add(tilt.scale(Math.sin(a) * radius));
            Vec3 end = center.add(forward.scale(Math.cos(b) * radius)).add(tilt.scale(Math.sin(b) * radius));
            float edge = (float) Math.sin((i + 1) / 14.0 * Math.PI);
            strand(pose, out, start, end, blade, .36 * edge, .33 * edge, shade(0x160610, fade));
            strand(pose, out, start.add(blade.scale(.24 * edge)), end.add(blade.scale(.20 * edge)), blade,
                    .062, .043, shade(0xff3255, fade));
        }
    }

    private static void whip(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                             Vec3 side, Vec3 up, float time, float fade) {
        Vec3 tip = start.lerp(end, Mth.clamp(.4f + time / 3, 0, 1));
        for (int branch = 0; branch < 4; branch++) {
            Vec3 previous = start;
            for (int i = 1; i <= 26; i++) {
                double ratio = i / 26.0;
                double envelope = Math.sin(ratio * Math.PI);
                double amplitude = branch == 0 ? .36 : .72 + branch * .22;
                double turn = i * .47 - time * .64 + branch * 2.1;
                Vec3 next = start.lerp(tip, ratio).add(side.scale(Math.sin(turn) * envelope * amplitude))
                        .add(up.scale(Math.cos(turn * 1.12) * envelope * amplitude * .75));
                double width = (branch == 0 ? .126 : .085) * (1 - .59 * ratio);
                for (Vec3 axis : List.of(side, up)) {
                    strand(pose, out, previous, next, axis, width * 1.57, width * 1.48, shade(0x00cbeb, fade));
                    strand(pose, out, previous, next, axis, width, width * .90, shade(0x041116, fade));
                }
                previous = next;
            }
        }
    }

    private static void spirit(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, double radius,
                               float tick, float fade, int color) {
        float alpha = Math.min(1, fade * 1.4f);
        for (int i = 0; i < 7; i++) {
            float spin = tick * (0.055f + i * 0.017f) + i * 1.4f;
            Vec3 a = new Vec3(1, 0, 0).yRot(spin);
            Vec3 b = Y.xRot(0.65f + i * 0.62f).yRot(spin);
            ring(pose, out, center, a, b, a.cross(b), radius * (0.85 + i * 0.032),
                    shade(i % 2 == 0 ? color : 0xe8ffff, alpha * 0.74f));
        }
        Vec3 axis = center.normalize();
        Vec3 side = Y.cross(axis).normalize();
        if (side.lengthSqr() < 0.1) side = new Vec3(1, 0, 0);
        Vec3 up = axis.cross(side).normalize();
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.TAU / 12;
            double next = (i + 1) * Math.TAU / 12;
            Vec3 a = center.add(side.scale(Math.cos(angle) * radius)).add(up.scale(Math.sin(angle) * radius));
            Vec3 b = center.add(side.scale(Math.cos(next) * radius)).add(up.scale(Math.sin(next) * radius));
            vertex(pose, out, center, shade(0xe0fcff, alpha * 0.5f));
            vertex(pose, out, a, shade(color, alpha * 0.30f));
            vertex(pose, out, b, shade(color, alpha * 0.35f));
            vertex(pose, out, center, shade(0xe0fcff, alpha * 0.5f));
        }
    }

    private static void sonidoPath(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                                    Vec3 forward, Vec3 side, float time, float fade, int profile, int mask) {
        int rim = switch (profile) {
            case 2 -> 0xda848a;
            case 3 -> 0xff3c62;
            case 4 -> 0xffa2ad;
            case 5 -> 0xffc5d0;
            default -> 0xa382b5;
        };
        if ((mask & 1) != 0) {
            pickCore(out);
            float ghost = fade * Math.max(0, 1 - time / 8);
            silhouette(pose, out, start, side, forward, shade(0x180e22, .83f * ghost));
            if (profile >= 3) {
                Vec3 root = start.add(0, 1.53, 0);
                for (int direction : new int[]{-1, 1}) {
                    Vec3 brow = root.add(side.scale(.13 * direction));
                    Vec3 shoulder = brow.add(side.scale(.33 * direction)).add(0, .32, 0);
                    Vec3 tip = shoulder.add(forward.scale(.34)).add(0, -.29, 0);
                    tubeStroke(pose, out, brow, shoulder, .043, .036, shade(rim, ghost));
                    tubeStroke(pose, out, shoulder, tip, .036, .004, shade(rim, ghost));
                    if (profile == 3) break;
                }
            }
        }
        if ((mask & 2) != 0) {
            pickDetail(out);
            int count = profile==5?12:profile >= 3 ? 21 : 13;
            double spread = profile>=4 ? .38 : .21;
            for (int i = 0; i < count; i++) {
                float progress = ((i * 17 % 23) + 1) / 24f;
                Vec3 shift = side.scale(spread * Math.sin(i * 2.4)).add(0, .24 + (i * 11 % 17) * .082, 0);
                Vec3 point = start.lerp(end, progress).add(shift);
                Vec3 tail = start.lerp(end, Math.max(0, progress - .24 - .13 * (i % 3))).add(shift)
                        .add(side.scale(.13 * Math.sin(time * .28 + i)));
                strand(pose, out, point, tail, Y, i % 3 == 0 ? .034 : .018, .002,
                        shade(i % 3 == 0 ? 0x271122 : rim, fade * (.65f - progress * .22f)));
            }
        }
        if ((mask & 4) != 0) {
            pickAccent(out);
            float arrival = (float) Math.sin(Math.PI * Math.clamp((time + 1) / 12, 0, 1));
            Vec3 at = end.add(0, .12, 0);
            for (int i = -2; i <= 2; i++) {
                Vec3 from = at.add(side.scale(.13 * i));
                Vec3 peak = from.add(0, .50 + .13 * (2 - Math.abs(i)), 0).add(forward.scale(.10));
                Vec3 to = peak.add(side.scale(i * (.14 + .015 * time))).add(0, .24, 0)
                        .subtract(forward.scale(.28 + time * .018));
                tubeStroke(pose, out, from, peak, .028, .021, shade(rim, arrival * fade));
                tubeStroke(pose, out, peak, to, .021, .002, shade(0x2a132d, arrival * fade));
            }
        }
    }

    private static void flash(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                              Vec3 forward, Vec3 side, float time, float fade, boolean sonido) {
        for (int i = 0; i < 26; i++) {
            double along = (i * 17 % 29) / 28.0;
            double shift = ((i * 11 % 19) - 9) * 0.105;
            double y = 0.16 + (i * 7 % 17) * 0.105;
            Vec3 front = start.lerp(end, along).add(side.scale(shift)).add(0, y, 0)
                    .add(forward.scale(time * 0.03));
            Vec3 back = front.subtract(forward.scale(0.5 + (i % 8) * 0.33));
            int tint = sonido ? i % 4 == 0 ? 0x210c1b : i % 3 == 0 ? 0x981c3d : 0xf38e9f
                    : i % 4 == 0 ? 0x191224 : i % 3 == 0 ? 0xa596cb : 0xeff7ff;
            strand(pose, out, front, back, Y, 0.013 + i % 4 * 0.007, 0, shade(tint, fade * 0.76f));
        }
        for (int i = 0; i < 4; i++) {
            Vec3 ghost = start.lerp(end, i * 0.20).add(0, 0.03, 0);
            int shadow = shade(sonido ? 0x3f1227 : 0x201a34, fade * (0.45f - i * 0.075f));
            silhouette(pose, out, ghost, side, forward, shadow);
        }
    }

    private static void transmissionEcho(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 at,
                                         Vec3 side, Vec3 forward, float scale, int color) {
        tubeStroke(pose, out, at.add(0, 1.37 * scale, 0), at.add(0, 1.79 * scale, 0), .22 * scale, .22 * scale, color);
        tubeStroke(pose, out, at.add(0, .74 * scale, 0), at.add(0, 1.40 * scale, 0), .25 * scale, .27 * scale, color);
        for (int sign : new int[]{-1, 1}) {
            Vec3 shoulder = at.add(side.scale(sign * .35 * scale)).add(0, 1.40 * scale, 0);
            Vec3 wrist = shoulder.add(side.scale(sign * .035 * scale)).add(forward.scale(.09 * scale)).add(0, -.61 * scale, 0);
            tubeStroke(pose, out, shoulder, wrist, .105 * scale, .094 * scale, color);
            Vec3 thigh = at.add(side.scale(sign * .12 * scale)).add(0, .77 * scale, 0);
            tubeStroke(pose, out, thigh, thigh.add(0, -.71 * scale, 0), .105 * scale, .10 * scale, color);
        }
    }

    private static void silhouette(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 at, Vec3 side, Vec3 forward, int color) {
        for (Vec3 axis : List.of(side, forward)) {
            strand(pose, out, at.add(0, 0.74, 0), at.add(0, 1.39, 0), axis, 0.26, 0.29, color);
            strand(pose, out, at.add(0, 1.39, 0), at.add(0, 1.80, 0), axis, 0.18, 0.17, color);
            for (int sign = -1; sign <= 1; sign += 2) {
                Vec3 leg = axis.scale(sign * 0.13);
                strand(pose, out, at.add(leg).add(0, 0.76, 0), at.add(leg).add(0, 0.06, 0), axis, 0.09, 0.08, color);
            }
        }
    }

    static void crimsonHandBlade(PoseStack.Pose pose, SpellSurfaces.Writer out, float age) {
        float fade=Math.clamp((6-age)/2,0,1);
        double grow=Math.clamp((age+.5)/1.5,0,1);
        for(int k=0;k<4;k++){
            Vec3 last=Vec3.ZERO;
            for(int j=1;j<=12;j++){
                double u=j/12d,a=k*Math.TAU/4+u*3-age*.25,r=.08*Math.sin(Math.PI*u);
                Vec3 next=new Vec3(Math.cos(a)*r,.34*u*grow,Math.sin(a)*r-.12*u);
                tubeStroke(pose,out,last,next,.045*(1-u*.8),.034*(1-u*.8),shade(k%2==0?0x8a1738:0xd43a55,fade));
                last=next;
            }
        }
    }

    /** A broad, bevelled rising crescent, not a chain of round tubes. */
    private static void bloodEdge(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 start,Vec3 end,Vec3 forward,Vec3 side,Vec3 up,float time,boolean leftHand){
        double progress=Math.clamp(time/6,0,1);
        float alpha=(float)Math.clamp((13-time)/4,0,1);
        Vec3 center=start.lerp(end,progress);
        Vec3 axis=side.scale(leftHand?-1:1).add(up).normalize(),across=forward.cross(axis).normalize();
        double span=1.58*(.68+.32*Math.min(1,progress*2));
        Vec3[] prev=null;
        for(int i=0;i<=48;i++){
            double u=i/48d,x=2*u-1,e=Math.sin(Math.PI*u),bow=e*e;
            Vec3 spine=center.add(axis.scale(x*span)).add(across.scale(bow*.35*span)).add(forward.scale(bow*.23));
            double width=.012+.33*Math.pow(e,.8),depth=.014+.25*e;
            Vec3[] ring=new Vec3[10];
            for(int k=0;k<10;k++){
                double a=k*Math.TAU/10;
                ring[k]=spine.add(across.scale(Math.cos(a)*width)).add(forward.scale(Math.sin(a)*depth));
            }
            if(prev!=null)for(int k=0;k<10;k++){
                int j=(k+1)%10,color=shade(k==1||k==2?0xe14a60:k<5?0xa92140:0x60112b,alpha);
                vertex(pose,out,prev[k],color);vertex(pose,out,prev[j],color);vertex(pose,out,ring[j],color);vertex(pose,out,ring[k],color);
            }
            if(i%7==0&&i>0&&i<48){
                Vec3 back=spine.subtract(forward.scale(.40+.36*e));
                tubeStroke(pose,out,spine,back,.038*e,.002,shade(0xa82443,alpha*.55f));
            }
            prev=ring;
        }
    }

    private static void crimsonCut(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                                   Vec3 forward, Vec3 side, Vec3 up, float time, float fade, boolean edge) {
        double progress = Math.clamp((time + 1) / (edge ? 5 : 8), 0, 1);
        Vec3 center = start.lerp(end, progress);
        double span = (edge ? 1.94 : 1.19) * (.48 + .52 * progress);
        Vec3 plane = side.add(up.scale(edge ? .64 : .92)).normalize();
        Vec3 previous = null;
        double priorWidth = .012;
        for (int step = 0; step <= 24; step++) {
            double t = step / 24d;
            double envelope = Math.sin(t * Math.PI);
            Vec3 next = center.add(plane.scale((t * 2 - 1) * span))
                    .subtract(forward.scale(span * .59 * (1 - envelope)));
            double width = .011 + .15 * envelope * (1 + .20 * Math.sin(step * 2.3 + time));
            if (previous != null) {
                tubeStroke(pose, out, previous, next, priorWidth, width, shade(0x65102c, fade));
                Vec3 lead = forward.scale(.068 * envelope);
                tubeStroke(pose, out, previous.add(lead), next.add(lead), width * .36, width * .29,
                        shade(0xff537c, fade * (.71f + .29f * (float) Math.sin(time * .72 - t * 18))));
                if (step % 6 == 0 && step < 24) {
                    Vec3 tail = next.subtract(forward.scale((.2 + progress * .44) * envelope));
                    tubeStroke(pose, out, next, tail, width * .39, .005, shade(0xbc315b, fade * .66f));
                }
            }
            previous = next;
            priorWidth = width;
        }
        if (progress >= 1) {
            float impactAge = Math.max(0, time - (edge ? 4 : 7));
            impactArcs(pose, out, end, forward, side, up, impactAge, fade * .55f, edge ? .9 : 1.1, 0xb32246, 0xff9aab);
            if (!edge) for (int fragment = -2; fragment <= 2; fragment++) {
                Vec3 root = end.add(plane.scale(fragment * (.28 + impactAge * .14)))
                        .subtract(forward.scale(impactAge * .085));
                Vec3 tip = root.add(plane.scale(fragment * .07)).add(up.scale(.14)).subtract(forward.scale(.27));
                Vec3 bend = root.lerp(tip, .5).add(up.scale(.065));
                tubeStroke(pose, out, root, bend, .056 * fade, .036 * fade, shade(0xb9224d, fade));
                tubeStroke(pose, out, bend, tip, .036 * fade, .003, shade(0xf05f7e, fade));
            }
        }
    }

    private static void blood(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                              Vec3 forward, Vec3 side, Vec3 up, float time, float fade) {
        Vec3 tip = start.lerp(end, Mth.clamp(.35f + time / 1.6f, 0, 1));
        fade = Math.min(1, fade * 1.65f);
        double width = 0.23 * (0.55 + fade * 0.45);
        tubeStroke(pose, out, start, tip, width, width * .64, shade(0x790d2f, fade));
        tubeStroke(pose, out, start, tip, width * .23, width * .12, shade(0xffc5cb, fade));
        for (int filament = 0; filament < 4; filament++) {
            Vec3 previous = start;
            for (int step = 1; step <= 24; step++) {
                double t = step / 24d;
                double angle = t * 17 - time * .82 + filament * Math.TAU / 4;
                double r = width * (1.04 - t * .36);
                Vec3 next = start.lerp(tip, t).add(side.scale(Math.cos(angle) * r)).add(up.scale(Math.sin(angle) * r));
                tubeStroke(pose, out, previous, next, width * .23, width * .16,
                        shade(filament % 2 == 0 ? 0xff3e67 : 0xd92558, fade));
                previous = next;
            }
        }
        for (int i = 0; i < 3; i++) {
            Vec3 center = start.add(forward.scale(0.3 + i * 0.55 + time % 10 * 0.15));
            if (center.distanceToSqr(start) >= start.distanceToSqr(tip)) break;
            ring(pose, out, center, side, up, forward, 0.32 + i * 0.12 + time * 0.028,
                    shade(i % 2 == 0 ? 0xff7e80 : 0x99163b, fade * 0.8f));
        }
        for (int i = 0; i < 12; i++) {
            double phase = i * 2.39996 + time * .29;
            Vec3 radial = side.scale(Math.cos(phase)).add(up.scale(Math.sin(phase)));
            Vec3 spark = start.lerp(tip, .08 + ((i * 13 + time * 5) % 31) / 36.0).add(radial.scale(.34 + i % 3 * .18));
            strand(pose, out, spark, spark.add(forward.scale(.5 + i % 4 * .28)), radial, .065, 0,
                    shade(i % 3 == 0 ? 0xffd5c9 : 0xe9295b, fade * .9f));
        }
    }

    private static Vec3 zolPoint(Vec3 center,Vec3 side,Vec3 up,double radius,double angle){
        return center.add(side.scale(radius*Math.cos(angle))).add(up.scale(radius*Math.sin(angle)));
    }
    // Ribbon lies in the circle plane; it remains readable head-on, not just edge-on.
    private static void zolLine(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 normal,double width,int color){
        if(a.distanceToSqr(b)<1e-8)return;
        strand(pose,out,a,b,normal.cross(b.subtract(a)).normalize(),width,width,color);
    }
    private static void zolRing(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 center,Vec3 side,Vec3 up,Vec3 normal,double radius,double width,int color){
        for(int i=0;i<64;i++){
            Vec3 a=zolPoint(center,side,up,radius,i*Math.TAU/64);
            Vec3 b=zolPoint(center,side,up,radius,(i+1)*Math.TAU/64);
            zolLine(pose,out,a,b,normal,width,color);
        }
    }
    private static void zoltraakCircle(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 center,Vec3 side,Vec3 up,Vec3 normal,float time,float fade){
        double r=1.10*(.87+.13*Math.clamp((time+1)/2.0,0,1));
        double rotation=time*.035;
        int cyan=shade(0x72dfff,fade),white=shade(0xe9fbff,fade),soft=shade(0x409fff,fade*.40f);
        for(double band:new double[]{1,.95,.77,.68,.38,.18}){
            zolRing(pose,out,center,side,up,normal,r*band,.030,soft);
            zolRing(pose,out,center,side,up,normal,r*band,.011,band==1||band==.18?white:cyan);
        }
        // Interlocked hexagrams and curved inner petals, counterrotating relative to the glyph band.
        for(int triangle=0;triangle<2;triangle++)for(int i=0;i<3;i++){
            double a=i*Math.TAU/3+triangle*Math.PI/3-rotation;
            zolLine(pose,out,zolPoint(center,side,up,r*.67,a),zolPoint(center,side,up,r*.67,a+Math.TAU/3),normal,.011,white);
        }
        for(int petal=0;petal<6;petal++){
            double angle=petal*Math.TAU/6-rotation;
            Vec3 node=zolPoint(center,side,up,r*.36,angle);
            zolRing(pose,out,node,side,up,normal,r*.30,.009,cyan);
            Vec3 outer=zolPoint(center,side,up,r*.77,angle);
            zolRing(pose,out,outer,side,up,normal,r*.065,.012,white);
        }
        // Original procedural angular glyphs, not a texture or a billboard.
        for(int glyph=0;glyph<24;glyph++){
            double a=glyph*Math.TAU/24+rotation;
            Vec3 base=zolPoint(center,side,up,r*.815,a);
            Vec3 tip=zolPoint(center,side,up,r*.914,a);
            Vec3 left=zolPoint(center,side,up,r*.864,a-.035);
            Vec3 right=zolPoint(center,side,up,r*.864,a+.035);
            zolLine(pose,out,base,tip,normal,.009,white);
            zolLine(pose,out,(glyph%2==0?base:tip),left,normal,.008,cyan);
            zolLine(pose,out,(glyph%3==0?tip:base),right,normal,.008,cyan);
        }
        for(int i=0;i<4;i++){
            double a=i*Math.TAU/4+rotation;
            Vec3 tip=zolPoint(center,side,up,r*1.10,a);
            Vec3 l=zolPoint(center,side,up,r*.92,a-.055),rr=zolPoint(center,side,up,r*.92,a+.055);
            zolLine(pose,out,l,tip,normal,.013,white);zolLine(pose,out,tip,rr,normal,.013,white);
        }
        energyOrb(pose,out,center,r*.12,time,0x79ddff,0xffffff,fade*.92f);
    }
    private static void zoltraakBeam(PoseStack.Pose pose,SpellSurfaces.Writer out,Vec3 start,Vec3 end,Vec3 side,Vec3 up,Vec3 forward,float time,float fade){
        double length=start.distanceTo(end);if(length<.035)return;
        // Closed cylindrical meshes, bright inner core and translucent animated cyan envelope.
        for(int layer=0;layer<3;layer++){
            double radius=layer==0?.235:layer==1?.145:.082;
            int color=shade(layer==0?0x55c5ff:layer==1?0xc2f5ff:0xffffff,fade*(layer==0?.24f:layer==1?.64f:1));
            for(int i=0;i<24;i++){
                double a=i*Math.TAU/24,b=(i+1)*Math.TAU/24;
                double taper=layer==0?.78:.91;
                vertex(pose,out,zolPoint(start,side,up,radius,a),color);
                vertex(pose,out,zolPoint(start,side,up,radius,b),color);
                vertex(pose,out,zolPoint(end,side,up,radius*taper,b),color);
                vertex(pose,out,zolPoint(end,side,up,radius*taper,a),color);
            }
        }
        for(int i=0;i<9;i++){
            double phase=(time*.16+i/9.0)%1;
            Vec3 from=start.lerp(end,phase);
            Vec3 to=start.lerp(end,Math.min(1,phase+Math.min(.17,1.4/length)));
            double a=i*2.39996+time*.14;
            Vec3 offset=side.scale(Math.cos(a)*.24).add(up.scale(Math.sin(a)*.24));
            strand(pose,out,from.add(offset),to.add(offset),offset.normalize(),.018,0,shade(0xacf1ff,fade*.8f));
        }
    }

    private static void ring(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 center, Vec3 side, Vec3 up,
                             Vec3 forward, double radius, int color) {
        for (int i = 0; i < 14; i++) {
            double a = i * Math.TAU / 14;
            double b = (i + 1) * Math.TAU / 14;
            Vec3 point = center.add(side.scale(Math.cos(a) * radius)).add(up.scale(Math.sin(a) * radius));
            Vec3 next = center.add(side.scale(Math.cos(b) * radius)).add(up.scale(Math.sin(b) * radius));
            strand(pose, out, point, next, forward, 0.025, 0.025, color);
        }
    }

    private static int shade(int rgb, float alpha) {
        return ((int) (Mth.clamp(alpha, 0, 1) * 255) << 24) | rgb;
    }

    private static void strand(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 from, Vec3 to, Vec3 axis,
                               double wide, double narrow, int color) {
        Vec3 left = axis.scale(wide);
        Vec3 tip = axis.scale(narrow);
        vertex(pose, out, from.subtract(left), color);
        vertex(pose, out, from.add(left), color);
        vertex(pose, out, to.add(tip), color);
        vertex(pose, out, to.subtract(tip), color);
    }

    private static void vertex(PoseStack.Pose pose, SpellSurfaces.Writer out, Vec3 at, int color) {
        out.vertex(at, color);
    }
}

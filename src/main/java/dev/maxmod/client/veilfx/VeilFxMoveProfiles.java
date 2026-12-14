package dev.maxmod.client.veilfx;

import dev.maxmod.MagicNetwork;
import dev.maxmod.Spell;
import dev.maxmod.client.MagicClient;
import dev.maxmod.client.KaguneVisuals;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.List;
import java.util.Properties;

/** Local visual-only overrides. Stable phase keys; no packet, spell cast or gameplay mutation. */
public final class VeilFxMoveProfiles {
    private VeilFxMoveProfiles(){}
    public enum Phase {
        SSJ(Spell.SUPER_SAIYAN,"Aura",MagicNetwork.Effect.SAIYAN_AURA,1,40,true),
        SSJ_CHARGE(Spell.SUPER_SAIYAN,"Charging aura",MagicNetwork.Effect.SAIYAN_CHARGE,1,40,true),
        LSSJ(Spell.LEGENDARY_SUPER_SAIYAN,"Aura",MagicNetwork.Effect.LEGENDARY_AURA,2,40,true),
        INSTINCT(Spell.ULTRA_INSTINCT,"Aura",MagicNetwork.Effect.INSTINCT_AURA,1,40,true),
        ROSE(Spell.SUPER_SAIYAN_ROSE,"World aura",MagicNetwork.Effect.ROSE_AURA,1,40,true),
        FIST_STARTUP(Spell.DIVERGENT_FIST,"Startup / activation",MagicNetwork.Effect.DIVERGENT_HANDS,1,17,false),
        FIST_COATING(Spell.DIVERGENT_FIST,"Hand coating",MagicNetwork.Effect.DIVERGENT_HANDS,1,60,false),
        FIST_INITIAL(Spell.DIVERGENT_FIST,"Initial contact",MagicNetwork.Effect.DIVERGENT_HIT,.60f,5,false),
        FIST_PENDING(Spell.DIVERGENT_FIST,"Pending energy",MagicNetwork.Effect.DIVERGENT_HIT,24,14,false),
        FIST_DELAYED(Spell.DIVERGENT_FIST,"Second impact",MagicNetwork.Effect.DIVERGENT_HIT,1.35f,15,false),
        FIST_CRIMSON(Spell.DIVERGENT_FIST,"Crimson impact",MagicNetwork.Effect.DIVERGENT_HIT,-1.35f,16,false),
        VASTO_RITUAL(Spell.HOLLOW_REBIRTH, "Awakening intake", MagicNetwork.Effect.REBIRTH_RITUAL, 1, dev.maxmod.HollowRebirth.ENTRY_TICKS, true),
        VASTO_RISE(Spell.HOLLOW_REBIRTH, "Awakening reveal", MagicNetwork.Effect.REBIRTH_RISE, 1, 36, true),
        VASTO_CHARGE(Spell.HOLLOW_REBIRTH, "Horn Cero charge", MagicNetwork.Effect.VASTO_CERO_CHARGE, 1, 80, false),
        VASTO_RELEASE(Spell.HOLLOW_REBIRTH, "Horn Cero release", MagicNetwork.Effect.VASTO_CERO, 3.8f, 33, false),
        VASTO_PRESSURE(Spell.HOLLOW_REBIRTH, "Third-swing pressure", MagicNetwork.Effect.VASTO_SHOCK, 1.4f, 22, false),
        SUDO_RISE(Spell.SUDO_VASTO_LORDE, "Controlled reveal", MagicNetwork.Effect.REBIRTH_RISE, -1, MagicClient.SUDO_REVEAL_TICKS, true),
        SUDO_CERO_CHARGE(Spell.CERO, "Sudō Cero charge", MagicNetwork.Effect.VASTO_CERO_CHARGE, -1, 18, false),
        SUDO_CERO_RELEASE(Spell.CERO, "Sudō Cero release", MagicNetwork.Effect.VASTO_CERO, -1.2f, 20, false),
        SUDO_CHARGE(Spell.SUDO_VASTO_LORDE, "Standing concentration", MagicNetwork.Effect.REBIRTH_RITUAL, -1, Spell.SUDO_VASTO_WINDUP, true),
        GRAN_CHARGE(Spell.GRAN_REY_CERO,"Charge",MagicNetwork.Effect.GRAN_CHARGE,1,Spell.GRAN_REY_WINDUP,false),
        GRAN_RELEASE(Spell.GRAN_REY_CERO,"Release",MagicNetwork.Effect.GRAN_CERO,2,34,false),
        SPECIAL_CHARGE(Spell.SPECIAL_BEAM_CANNON,"Charge",MagicNetwork.Effect.SPECIAL_CHARGE,1,Spell.SPECIAL_BEAM_WINDUP,false),
        SPECIAL_RELEASE(Spell.SPECIAL_BEAM_CANNON,"Release",MagicNetwork.Effect.SPECIAL_BEAM,1,26,false),
        BALA_FLIGHT(Spell.BALA,"Projectile",MagicNetwork.Effect.BALA,1,8,false),
        KI_BLAST_FLIGHT(Spell.KI_BLAST,"Projectile",MagicNetwork.Effect.KI_BLAST,1,8,false),
        BLUE_STATIONARY(Spell.BLUE,"Stationary attraction",MagicNetwork.Effect.BLUE_ORB,.68f,40,true),
        BLUE_ORBIT(Spell.BLUE,"Orbiting attraction",MagicNetwork.Effect.BLUE_ORB,4.2f,40,true),
        RED_RELEASE(Spell.REVERSAL_RED,"Projectile / pressure",MagicNetwork.Effect.REVERSAL_WAVE,1,21,false),
        RED_MERGE(Spell.REVERSAL_RED,"Blue collision",MagicNetwork.Effect.REVERSAL_WAVE,-.1f,21,false),
        PURPLE_DIRECT_CHARGE(Spell.HOLLOW_PURPLE,"Direct charge",MagicNetwork.Effect.HOLLOW_PURPLE_CHARGE,Spell.DIRECT_PURPLE_RADIUS,Spell.DIRECT_PURPLE_WINDUP,false),
        PURPLE_TRAVEL(Spell.HOLLOW_PURPLE,"Direct projectile",MagicNetwork.Effect.PURPLE_FLIGHT,1,5,false),
        PURPLE_DIRECT_IMPACT(Spell.HOLLOW_PURPLE,"Direct impact",MagicNetwork.Effect.HOLLOW_PURPLE_IMPACT,-Spell.DIRECT_PURPLE_RADIUS,28,false),
        PURPLE_COMBO_CHARGE(Spell.HOLLOW_PURPLE,"Blue + Red merge",MagicNetwork.Effect.HOLLOW_PURPLE_CHARGE,Spell.HOLLOW_PURPLE_RADIUS,Spell.HOLLOW_PURPLE_WINDUP,false),
        PURPLE_COMBO_IMPACT(Spell.HOLLOW_PURPLE,"Merged impact",MagicNetwork.Effect.HOLLOW_PURPLE_IMPACT,Spell.HOLLOW_PURPLE_RADIUS,77,false),
        PURPLE_NUKE_CHARGE(Spell.HOLLOW_PURPLE,"Maximum merge",MagicNetwork.Effect.HOLLOW_PURPLE_CHARGE,Spell.HOLLOW_PURPLE_RADIUS*2,Spell.HOLLOW_NUKE_WINDUP,false),
        PURPLE_NUKE_IMPACT(Spell.HOLLOW_PURPLE,"Maximum impact",MagicNetwork.Effect.HOLLOW_PURPLE_IMPACT,Spell.HOLLOW_PURPLE_RADIUS*2,77,false),
        FINAL_CHARGE(Spell.FINAL_EXPLOSION,"Charge",MagicNetwork.Effect.FINAL_EXPLOSION_CHARGE,1,Spell.FINAL_EXPLOSION_WINDUP,false),
        FINAL_WAVE(Spell.FINAL_EXPLOSION,"Expanding wave",MagicNetwork.Effect.FINAL_EXPLOSION_WAVE,Spell.FINAL_EXPLOSION_RADIUS,Spell.FINAL_EXPLOSION_RADIUS*Spell.FINAL_EXPLOSION_RING_TICKS+30,false),
        SPIRIT_IMPACT(Spell.SPIRIT_BALL,"Impact",MagicNetwork.Effect.SPIRIT_IMPACT,1,34,false),
        FUGA_CHARGE(Spell.FUGA,"Charge",MagicNetwork.Effect.FUGA_CHARGE,1,Spell.FUGA_WINDUP,false),
        FUGA_BLACK_CHARGE(Spell.FUGA,"Black flame charge",MagicNetwork.Effect.FUGA_CHARGE,-1,Spell.FUGA_WINDUP,false),
        FUGA_TRAVEL(Spell.FUGA,"Projectile",MagicNetwork.Effect.FUGA_ARROW,1,3,false),
        FUGA_BLACK_TRAVEL(Spell.FUGA,"Black flame projectile",MagicNetwork.Effect.FUGA_ARROW,-1,3,false),
        FUGA_IMPACT(Spell.FUGA,"Impact",MagicNetwork.Effect.FUGA_IMPACT,24,58,false),
        FUGA_BLACK_IMPACT(Spell.FUGA,"Black flame impact",MagicNetwork.Effect.FUGA_IMPACT,-24,58,false),
        HEIAN_FUGA_CHARGE(Spell.FUGA,"Heian charge",MagicNetwork.Effect.HEIAN_FURNACE_CHARGE,1,Spell.FUGA_WINDUP,false),
        HEIAN_FUGA_BLACK_CHARGE(Spell.FUGA,"Heian black charge",MagicNetwork.Effect.HEIAN_FURNACE_CHARGE,-1,Spell.FUGA_WINDUP,false),
        HEIAN_FUGA_TRAVEL(Spell.FUGA,"Heian projectile",MagicNetwork.Effect.HEIAN_FURNACE_SHOT,3,5,false),
        HEIAN_FUGA_BLACK_TRAVEL(Spell.FUGA,"Heian black projectile",MagicNetwork.Effect.HEIAN_FURNACE_SHOT,-1,5,false),
        HEIAN_FUGA_IMPACT(Spell.FUGA,"Heian impact",MagicNetwork.Effect.HEIAN_FURNACE_IMPACT,48,80,false),
        HEIAN_FUGA_BLACK_IMPACT(Spell.FUGA,"Heian black impact",MagicNetwork.Effect.HEIAN_FURNACE_IMPACT,-48,80,false),
        RAIGO_CHARGE(Spell.RAIGO,"Thunder sphere charge",MagicNetwork.Effect.RAIGO_ORB,5.8f,Spell.RAIGO_WINDUP,false),
        RAIGO_FALL(Spell.RAIGO,"Descent",MagicNetwork.Effect.RAIGO_FALL,5.8f,15,false),
        RAIGO_WAVE(Spell.RAIGO,"Expanding field",MagicNetwork.Effect.RAIGO_WAVE,24,93,false),
        KIRIN_DESCENT(Spell.KIRIN,"Descent",MagicNetwork.Effect.KIRIN_DESCENT,5,31,false),
        ZOLTRAAK_CIRCLE(Spell.ZOLTRAAK,"Casting circle",MagicNetwork.Effect.ZOLTRAAK_BOLT,-1,13,false),
        ZOLTRAAK_RELEASE(Spell.ZOLTRAAK,"Release",MagicNetwork.Effect.ZOLTRAAK_BOLT,0,5,false),
        HAKAI_IMPACT(Spell.HAKAI,"Destruction effect",MagicNetwork.Effect.HAKAI_IMPACT,1.4f,28,false),
        GOD_SPLIT_BASE(Spell.GOD_SPLIT_CUT,"Base crescent",MagicNetwork.Effect.GOD_SPLIT,1,14,false),
        GOD_SPLIT_ROSE(Spell.GOD_SPLIT_CUT,"Rosé crescent",MagicNetwork.Effect.GOD_SPLIT,1.5f,14,false),
        BLACK_BEAM_BASE(Spell.BLACK_KAMEHAMEHA,"Base beam",MagicNetwork.Effect.BLACK_KI_BEAM,-1,24,false),
        BLACK_BEAM_ROSE(Spell.BLACK_KAMEHAMEHA,"Rosé beam",MagicNetwork.Effect.BLACK_KI_BEAM,1.4f,24,false),
        CERO_RELEASE(Spell.CERO,"Standard beam",MagicNetwork.Effect.CERO,1,21,false),
        CERO_POINT_BLANK(Spell.POINT_BLANK_CERO,"Point-blank beam",MagicNetwork.Effect.CERO,-6,14,false),
        DOBLE_RELEASE(Spell.CERO_DOBLE,"Release burst",MagicNetwork.Effect.CERO_DOBLE,0,21,false),
        DOBLE_ORANGE(Spell.CERO_DOBLE,"Orange sustained beam",MagicNetwork.Effect.CERO_DOBLE,1,4,false),
        DOBLE_RED(Spell.CERO_DOBLE,"Red sustained beam",MagicNetwork.Effect.CERO_DOBLE,-1,4,false),
        DRAGON_CHARGE(Spell.DRAGON_FIST,"Charge geometry",MagicNetwork.Effect.DRAGON_CHARGE,1,Spell.DRAGON_FIST_WINDUP,false),
        DRAGON_STRIKE(Spell.DRAGON_FIST,"Dragon strike",MagicNetwork.Effect.DRAGON_STRIKE,1,24,false),
        WHIP_TRAVEL(Spell.BLACK_WHIP,"Tether",MagicNetwork.Effect.BLACK_WHIP,1,7,false),
        BLOOD_BEAM(Spell.BLOOD_BEAM,"Channel",MagicNetwork.Effect.BLOOD_BEAM,1,6,false),
        SONIDO_STEP(Spell.SONIDO,"Step",MagicNetwork.Effect.SONIDO,1,11,false),
        SONIDO_MASK(Spell.SONIDO,"Hollowfication step",MagicNetwork.Effect.SONIDO,2,11,false),
        SONIDO_INCOMPLETE(Spell.SONIDO,"Incomplete Vasto step",MagicNetwork.Effect.SONIDO,3,11,false),
        SONIDO_REBIRTH(Spell.SONIDO,"Rebirth step",MagicNetwork.Effect.SONIDO,4,11,false),
        TRANSMISSION_ECHO(Spell.INSTANT_TRANSMISSION,"Transmission echo",MagicNetwork.Effect.TRANSMISSION_ECHO,1,17,false),
        KAME_CHARGE(Spell.KAMEHAMEHA,"Charge",MagicNetwork.Effect.KI_CHARGE,1,160,false),
        KAME_RELEASE(Spell.KAMEHAMEHA,"Release",MagicNetwork.Effect.KI_BEAM,2.5f,21,false),
        KAME_SWEEP(Spell.KAMEHAMEHA,"Sweeping beam",MagicNetwork.Effect.SWEEP_BEAM,3.5f,40,false),
        QUICK_KAME_CHARGE(Spell.KAMEHAMEHA_QUICK,"Charge",MagicNetwork.Effect.KI_CHARGE,1,24,false),
        QUICK_KAME_RELEASE(Spell.KAMEHAMEHA_QUICK,"Release",MagicNetwork.Effect.KI_BEAM,.39f,21,false),
        QUICK_KAME_CHANNEL(Spell.KAMEHAMEHA_QUICK,"Channeled beam",MagicNetwork.Effect.SWEEP_BEAM,.39f,24,false),
        DISC_CHARGE(Spell.DESTRUCTO_DISC,"Charge",MagicNetwork.Effect.DISK_CHARGE,1,240,false),
        DISC_FLIGHT(Spell.DESTRUCTO_DISC,"Disc projectile",MagicNetwork.Effect.KI_DISK,2,24,false),
        QUICK_DISC_CHARGE(Spell.DESTRUCTO_DISC_QUICK,"Charge",MagicNetwork.Effect.DISK_CHARGE,1,18,false),
        QUICK_DISC_FLIGHT(Spell.DESTRUCTO_DISC_QUICK,"Disc projectile",MagicNetwork.Effect.KI_DISK,.92f,14,false),
        CERO_CHARGE(Spell.CERO,"Charge",MagicNetwork.Effect.CERO_CHARGE,0,18,false),
        DOBLE_CHARGE(Spell.CERO_DOBLE,"Ordinary charge",MagicNetwork.Effect.CERO_CHARGE,0,22,false),
        DOBLE_CHARGE_ORANGE(Spell.CERO_DOBLE,"Orange hand charge",MagicNetwork.Effect.CERO_CHARGE,1,22,false),
        DOBLE_CHARGE_RED(Spell.CERO_DOBLE,"Red hand charge",MagicNetwork.Effect.CERO_CHARGE,-1,22,false),
        SPIRIT_CHARGE(Spell.SPIRIT_BALL,"Overhead charge",MagicNetwork.Effect.SPIRIT_ORB,0,Spell.SPIRIT_CHARGE_TICKS,false),
        SPIRIT_FLIGHT(Spell.SPIRIT_BALL,"Traveling sphere",MagicNetwork.Effect.SPIRIT_ORB,0,65,false),
        GETSUGA_SHIKAI(Spell.GETSUGA_TENSHO,"Shikai crescent",MagicNetwork.Effect.GETSUGA_WAVE,101,23,false),
        GETSUGA_BANKAI(Spell.GETSUGA_TENSHO,"Bankai crescent",MagicNetwork.Effect.GETSUGA_WAVE,201.45f,23,false),
        GETSUGA_DANGAI(Spell.GETSUGA_TENSHO,"Dangai crescent",MagicNetwork.Effect.GETSUGA_WAVE,301.75f,23,false),
        FULL_GETSUGA_SHIKAI(Spell.FULL_POWER_GETSUGA,"Shikai full-power wave",MagicNetwork.Effect.GETSUGA_WAVE,1103,34,false),
        FULL_GETSUGA_BANKAI(Spell.FULL_POWER_GETSUGA,"Bankai full-power wave",MagicNetwork.Effect.GETSUGA_WAVE,1203.55f,34,false),
        FULL_GETSUGA_DANGAI(Spell.FULL_POWER_GETSUGA,"Dangai full-power wave",MagicNetwork.Effect.GETSUGA_WAVE,1304.25f,34,false),
        QUINCY_ARROW_LIGHT(Spell.HEILIG_BOGEN,"Light arrow",MagicNetwork.Effect.QUINCY_ARROW,.65f,15,false),
        QUINCY_ARROW_HEAVY(Spell.HEILIG_BOGEN,"Strong arrow",MagicNetwork.Effect.QUINCY_ARROW,1.2f,15,false),
        REISHI_GLIDE(Spell.HIRENKYAKU,"Glide trail",MagicNetwork.Effect.REISHI_STEP,0,15,false),
        DANKU_BARRIER(Spell.DANKU,"Barrier",MagicNetwork.Effect.DANKU_WALL,0,60,true),
        CHIDORI_CONTACT(Spell.CHIDORI,"Thrust and contact",MagicNetwork.Effect.CHIDORI_THRUST,1.45f,15,false),
        REVERSE_SELF(Spell.REVERSE_CURSED_TECHNIQUE,"Self-healing current",MagicNetwork.Effect.REVERSE_HEAL,-.7f,7,false),
        REVERSE_LINK(Spell.REVERSE_CURSED_TECHNIQUE,"Linked healing current",MagicNetwork.Effect.REVERSE_HEAL,.7f,7,false),
        REVERSE_PULSE(Spell.REVERSE_CURSED_TECHNIQUE,"Healing pulse",MagicNetwork.Effect.REVERSE_HEAL,1.4f,14,false),
        CHIDORI_HAND(Spell.CHIDORI,"Hand charge",MagicNetwork.Effect.CHIDORI_CHARGE,.37f,Spell.CHIDORI_WINDUP,false),
        CHIDORI_AWAKENED_HAND(Spell.CHIDORI,"Awakened hand charge",MagicNetwork.Effect.CHIDORI_CHARGE,-.37f,Spell.CHIDORI_WINDUP,false),
        BOW_DRAW(Spell.HEILIG_BOGEN,"Bow draw",MagicNetwork.Effect.QUINCY_BOW,1.2f,Spell.HEILIG_BOGEN_DRAW,false),
        BOW_BLUT_DRAW(Spell.HEILIG_BOGEN,"Blut-enhanced bow draw",MagicNetwork.Effect.QUINCY_BOW,-1.2f,Spell.HEILIG_BOGEN_DRAW,false),
        BOW_ASCENDED_DRAW(Spell.HEILIG_BOGEN,"Ascended bow draw",MagicNetwork.Effect.QUINCY_BOW,3.2f,Spell.HEILIG_BOGEN_DRAW,false),
        BOW_ASCENDED_BLUT_DRAW(Spell.HEILIG_BOGEN,"Ascended Blut bow draw",MagicNetwork.Effect.QUINCY_BOW,-3.2f,Spell.HEILIG_BOGEN_DRAW,false),
        ICE_LANCE_FLIGHT(Spell.ICE_MAKE_LANCE,"Lance release",MagicNetwork.Effect.ICE_LANCE,0,4,false),
        ICE_LANCE_PIN(Spell.ICE_MAKE_LANCE,"Target pin",MagicNetwork.Effect.ICE_PIN,0,24,false),
        FROST_NOVA_RELEASE(Spell.FROST_NOVA,"Frost ring",MagicNetwork.Effect.FROST_NOVA,3.5f,22,false),
        FROST_WARD_FIELD(Spell.FROST_WARD,"Crystalline ward",MagicNetwork.Effect.FROST_WARD,1.1f,60,true),
        GLACIAL_SURGE_RELEASE(Spell.GLACIAL_SURGE,"Crystal corridor",MagicNetwork.Effect.GLACIAL_SURGE,1.4f,28,false),
        WHITEOUT_RELEASE(Spell.WHITEOUT,"Glacial burst",MagicNetwork.Effect.WHITEOUT,7,40,false),
        FIREBALL_FLIGHT(Spell.FIREBALL,"Fireball flight",MagicNetwork.Effect.FIREBALL_SHELL,1,44,false),
        BLACK_FIREBALL_FLIGHT(Spell.FIREBALL,"Black-flame flight",MagicNetwork.Effect.FIREBALL_SHELL,-1,44,false),
        HR_PRESSURE_RELEASE(Spell.HR_PRESSURE_STRIKE,"Pressure fronts",MagicNetwork.Effect.HR_PRESSURE,1.15f,14,false),
        HR_STEP_RELEASE(Spell.HR_BURST_STEP,"Air displacement",MagicNetwork.Effect.HR_STEP,1,14,false),
        HR_BRACE_RELEASE(Spell.HR_IRON_STANCE,"Ground air ring",MagicNetwork.Effect.HR_BRACE,1,14,false),
        HR_SKYBREAK_RELEASE(Spell.HR_SKYBREAK,"Expanding shockwaves",MagicNetwork.Effect.HR_SHOCKWAVE,5,26,false),
        HR_RISING_RELEASE(Spell.HR_RISING_IMPACT,"Ascending air fronts",MagicNetwork.Effect.HR_RISING,.85f,16,false),
        HR_CANNON_RELEASE(Spell.HR_AIR_CANNON,"Concentrated pressure corridor",MagicNetwork.Effect.HR_CANNON,.85f,22,false),
        HR_COUNTER_RELEASE(Spell.HR_COUNTER_STANCE,"Counter air rings",MagicNetwork.Effect.HR_COUNTER,1,16,false),
        AIR_BARRIER_FRONT(Spell.AIR_BARRIER,"Forward barrier",MagicNetwork.Effect.WIND_BARRIER,1,60,true),
        AIR_BARRIER_SHELL(Spell.AIR_BARRIER,"Awakened shell",MagicNetwork.Effect.WIND_BARRIER,-1,60,true),
        AIR_VORTEX_HEAD(Spell.AIR_VORTEX,"Target vortex",MagicNetwork.Effect.WIND_HEAD,-.73f,60,true),
        MEGA_TORNADO_CHARGE(Spell.MEGA_TORNADO,"Gathering wind",MagicNetwork.Effect.MEGA_WIND_CHARGE,.5f,60,false),
        TORNADO_TRAVEL(Spell.TORNADO,"Traveling funnel",MagicNetwork.Effect.WIND_FUNNEL,3.3f,72,false),
        TRI_TORNADO_TRAVEL(Spell.TRI_TORNADO,"Traveling funnel",MagicNetwork.Effect.WIND_FUNNEL,2,59,false),
        MEGA_TORNADO_TRAVEL(Spell.MEGA_TORNADO,"Traveling mega funnel",MagicNetwork.Effect.WIND_FUNNEL,8.4f,125,false),
        COLLAPSE_FUNNEL(Spell.ATMOSPHERIC_COLLAPSE,"Aftermath funnel",MagicNetwork.Effect.WIND_FUNNEL,2,200,false),
        AIR_WALK_RING(Spell.AIR_WALK,"Foot air ring",MagicNetwork.Effect.WIND_STEP,1,13,false),
        WIND_STEP_RING(Spell.WIND_STEP,"Pursuit air ring",MagicNetwork.Effect.WIND_STEP,1,13,false),
        AIR_FIST_IMPACT(Spell.AIR_FIST,"Contact gust",MagicNetwork.Effect.WIND_GUST,.58f,13,false),
        AIR_BARRIER_IMPACT(Spell.AIR_BARRIER,"Barrier contact gust",MagicNetwork.Effect.WIND_GUST,1,13,false),
        COLLAPSE_CHARGE(Spell.ATMOSPHERIC_COLLAPSE,"Pressure contraction",MagicNetwork.Effect.WIND_PRESSURE_SPHERE,-8,70,false),
        COLLAPSE_BURST(Spell.ATMOSPHERIC_COLLAPSE,"Pressure expansion",MagicNetwork.Effect.WIND_PRESSURE_SPHERE,16,20,false),
        COLLAPSE_ECHO(Spell.ATMOSPHERIC_COLLAPSE,"Delayed pressure wave",MagicNetwork.Effect.WIND_PRESSURE_SPHERE,14.4f,10,false),
        TEMPEST_SECONDARY(Spell.TEMPEST_SOVEREIGN,"Secondary pressure wave",MagicNetwork.Effect.WIND_PRESSURE_SPHERE,5,10,false),
        SOUNDWAVE_PULSE(Spell.SOUNDWAVE_DISRUPTION,"Disruption pulse",MagicNetwork.Effect.WIND_PRESSURE_SPHERE,8,8,false),
        JET_STREAM_STANDARD(Spell.JET_STREAM,"Standard currents",MagicNetwork.Effect.JET_STREAM_CURRENT,1,60,true),
        JET_STREAM_ADVANCED(Spell.JET_STREAM,"Tempest currents",MagicNetwork.Effect.JET_STREAM_CURRENT,-1,60,true),
        JET_STREAM_TRAIL(Spell.JET_STREAM,"Trailing air ring",MagicNetwork.Effect.WIND_STEP,.75f,13,false),
        UPDRAFT_COLUMN(Spell.UPDRAFT,"Air column artwork",MagicNetwork.Effect.WIND_UPDRAFT,1.5f,18,false),
        SPATIAL_FOLD_APERTURES(Spell.SPATIAL_FOLD,"Departure and arrival",MagicNetwork.Effect.SPATIAL_FOLD,1,18,false),
        RIFT_ANCHOR_MARK(Spell.RIFT_ANCHOR,"Anchor seal",MagicNetwork.Effect.SPATIAL_ANCHOR,1,32,false),
        SPATIAL_SHEAR_RELEASE(Spell.SPATIAL_SHEAR,"Spatial tear",MagicNetwork.Effect.SPATIAL_SHEAR,1,20,false),
        RIFT_GATE_OPEN(Spell.RIFT_GATE,"Open aperture",MagicNetwork.Effect.SPATIAL_GATE,1,120,false),
        RIFT_GATE_ARRIVAL(Spell.RIFT_GATE,"Arrival aperture",MagicNetwork.Effect.SPATIAL_FOLD,1,18,false),
        AIR_FIST_COATING(Spell.AIR_FIST,"Hand currents",MagicNetwork.Effect.WIND_FISTS,1,60,true),
        JET_STREAM_LIMBS(Spell.JET_STREAM,"Standard limb currents",MagicNetwork.Effect.JET_STREAM_CURRENT,1,60,true),
        JET_STREAM_STORM_LIMBS(Spell.JET_STREAM,"Tempest limb currents",MagicNetwork.Effect.JET_STREAM_CURRENT,-1,60,true),
        AIR_GUST_CAST(Spell.AIR_GUST,"Cast animation",MagicNetwork.Effect.WIND_GUST,1,17,false),
        AIR_VORTEX_CAST(Spell.AIR_VORTEX,"Cast animation",MagicNetwork.Effect.WIND_HEAD,-1,17,false),
        TORNADO_CAST(Spell.TORNADO,"Cast animation",MagicNetwork.Effect.WIND_FUNNEL,1,17,false),
        TRI_TORNADO_CAST(Spell.TRI_TORNADO,"Cast animation",MagicNetwork.Effect.WIND_FUNNEL,1,17,false),
        MEGA_TORNADO_CAST(Spell.MEGA_TORNADO,"Initial cast animation",MagicNetwork.Effect.MEGA_WIND_CHARGE,.5f,17,false),
        UPDRAFT_CAST(Spell.UPDRAFT,"Cast animation",MagicNetwork.Effect.WIND_UPDRAFT,1,17,false),
        RIFT_ANCHOR_CAST(Spell.RIFT_ANCHOR,"Cast animation",MagicNetwork.Effect.SPATIAL_ANCHOR,1,28,false),
        RIFT_GATE_CAST(Spell.RIFT_GATE,"Opening animation",MagicNetwork.Effect.SPATIAL_GATE,1,28,false),
        STEAM_SPLIT_STREAM(Spell.STEAM_SPLIT,"Primary rotating stream",MagicNetwork.Effect.STEAM,0,40,false),
        PRESSURE_CONTRACTION(Spell.PRESSURE_RELEASE,"Pressure contraction",MagicNetwork.Effect.STEAM_PRESSURE,-.8f,6,false),
        PRESSURE_EXPANSION(Spell.PRESSURE_RELEASE,"Pressure expansion",MagicNetwork.Effect.STEAM_PRESSURE,7,14,false),
        OCEAN_ORDINARY_GATHER(Spell.OCEANIC_COLLAPSE,"Water gather",MagicNetwork.Effect.OCEAN_COLLAPSE_WATER,5,30,false),
        OCEAN_ORDINARY_COMPRESS(Spell.OCEANIC_COLLAPSE,"Water compression",MagicNetwork.Effect.OCEAN_COLLAPSE_WATER,3,20,false),
        OCEAN_ORDINARY_RELEASE(Spell.OCEANIC_COLLAPSE,"Water release",MagicNetwork.Effect.OCEAN_COLLAPSE_WATER,10,15,false),
        OCEAN_LIQUID_GATHER(Spell.OCEANIC_COLLAPSE,"Liquid gather",MagicNetwork.Effect.OCEAN_COLLAPSE_WATER,-5,40,false),
        OCEAN_LIQUID_COMPRESS(Spell.OCEANIC_COLLAPSE,"Liquid compression",MagicNetwork.Effect.OCEAN_COLLAPSE_WATER,-3,30,false),
        OCEAN_LIQUID_RELEASE(Spell.OCEANIC_COLLAPSE,"Liquid release",MagicNetwork.Effect.OCEAN_COLLAPSE_WATER,-10,25,false),
        OCEAN_VAPOR_GATHER(Spell.OCEANIC_COLLAPSE,"Vapor gather",MagicNetwork.Effect.OCEAN_COLLAPSE_VAPOR,5,24,false),
        OCEAN_VAPOR_COMPRESS(Spell.OCEANIC_COLLAPSE,"Vapor compression",MagicNetwork.Effect.OCEAN_COLLAPSE_VAPOR,3,30,false),
        OCEAN_VAPOR_RELEASE(Spell.OCEANIC_COLLAPSE,"Vapor release",MagicNetwork.Effect.OCEAN_COLLAPSE_VAPOR,10,25,false),
        OCEAN_LIQUID_AFTERMATH(Spell.OCEANIC_COLLAPSE,"Liquid aftermath",MagicNetwork.Effect.OCEAN_COLLAPSE_WATER,-6,240,false),
        OCEAN_AFTER_CLOUD(Spell.OCEANIC_COLLAPSE,"Liquid aftermath cloud",MagicNetwork.Effect.STEAM_CLOUD,8,240,false),
        OCEAN_VAPOR_AFTER_CLOUD(Spell.OCEANIC_COLLAPSE,"Vapor aftermath cloud",MagicNetwork.Effect.STEAM_CLOUD,9,240,false),
        STEAM_SPLIT_OPPOSITE(Spell.STEAM_SPLIT,"Opposite rotating stream",MagicNetwork.Effect.STEAM,0,40,false),
        STEAM_SPLIT_CROSS_A(Spell.STEAM_SPLIT,"Awakened cross stream A",MagicNetwork.Effect.STEAM,0,40,false),
        STEAM_SPLIT_CROSS_B(Spell.STEAM_SPLIT,"Awakened cross stream B",MagicNetwork.Effect.STEAM,0,40,false),
        HR_FLASH_RELEASE(Spell.HR_FLASH_ASSAULT,"Air contact and displacement",MagicNetwork.Effect.HR_FLASH,1.1f,14,false),
        HR_METEOR_DIVE(Spell.HR_METEOR_CRASH,"Descending air fronts",MagicNetwork.Effect.HR_METEOR_DIVE,.8f,14,false),
        HR_METEOR_LANDING(Spell.HR_METEOR_CRASH,"Ground contact shockwave",MagicNetwork.Effect.HR_METEOR_IMPACT,4.2f,26,false),
        HR_WALL_RELEASE(Spell.HR_WALL_KICK,"Wall contact and rebound",MagicNetwork.Effect.HR_WALL,.8f,14,false),
        HR_RUPTURE_RELEASE(Spell.HR_GROUND_RUPTURE,"Ground pressure corridor",MagicNetwork.Effect.HR_RUPTURE,1.4f,26,false),
        HR_LIMIT_RELEASE(Spell.HR_LIMIT_BREAK,"Physical exertion air rings",MagicNetwork.Effect.HR_LIMIT,1.5f,20,false),
        HR_ABSOLUTE_RISE(Spell.HR_ABSOLUTE_PHYSIQUE,"SSS transformation pressure eruption",MagicNetwork.Effect.HR_ABSOLUTE_RISE,6,36,false),
        HR_ABSOLUTE_STEP(Spell.HR_ABSOLUTE_PHYSIQUE,"Cracking footstep shockwave",MagicNetwork.Effect.HR_ABSOLUTE_STEP,1.65f,12,false),
        TIDAL_WAVE_ORDINARY(Spell.TIDAL_WAVE,"Ordinary wave",MagicNetwork.Effect.TIDAL_WALL,2.5f,29,false),
        TIDAL_WAVE_LIQUID(Spell.TIDAL_WAVE,"Liquid wave",MagicNetwork.Effect.TIDAL_WALL,7,29,false),
        TIDAL_WAVE_VAPOR(Spell.TIDAL_WAVE,"Vapor wave",MagicNetwork.Effect.TIDAL_WALL,5,29,false),
        WATERLUNG_TRAIL(Spell.WATERLUNG,"Awakened swim trail",MagicNetwork.Effect.WATER_DRAW,.6f,18,false),
        OCEAN_PATH_DRAW(Spell.WATER_WALKING,"Platform water column",MagicNetwork.Effect.WATER_DRAW,1.1f,18,false),
        OCEAN_PATH_LIQUID(Spell.WATER_WALKING,"Liquid platform rings",MagicNetwork.Effect.OCEANIC_PATH,1.48f,60,false),
        OCEAN_PATH_VAPOR(Spell.WATER_WALKING,"Vapor platform rings",MagicNetwork.Effect.OCEANIC_PATH,1.29f,60,false),
        WATER_PILLAR_SECONDARY(Spell.WATER_PILLAR,"Secondary pillar currents",MagicNetwork.Effect.WATER_DRAW,1.4f,18,false),
        WATER_PILLAR_CLOUD(Spell.WATER_PILLAR,"Vapor pillar cloud",MagicNetwork.Effect.STEAM_CLOUD,.9f,8,false),
        FIREBALL_BLACK_CHARGE(Spell.FIREBALL,"Black-flame charge",MagicNetwork.Effect.BLACK_BURN,-.85f,24,false),
        FIREBALL_IMPACT(Spell.FIREBALL,"Fireball impact",MagicNetwork.Effect.ELEMENTAL_BURST,1.7f,36,false),
        BLACK_FIREBALL_IMPACT(Spell.FIREBALL,"Black-flame impact",MagicNetwork.Effect.ELEMENTAL_BURST,-1.7f,36,false),
        ROCK_THROW_IMPACT(Spell.ROCK_THROW,"Rock contact burst",MagicNetwork.Effect.EARTH_BURST,2.1f,36,false),
        LAVA_THROW_IMPACT(Spell.LAVA_THROW,"Lava contact burst",MagicNetwork.Effect.ELEMENTAL_BURST,2.1f,36,false),
        EARTH_CARVE_OPEN(Spell.EARTH_CARVE,"Cavern opening burst",MagicNetwork.Effect.EARTH_BURST,3,36,false),
        LAVA_CARVE_OPEN(Spell.LAVA_CARVE,"Molten cavern opening burst",MagicNetwork.Effect.ELEMENTAL_BURST,3,36,false),
        EARTH_PRISON_OPEN(Spell.EARTH_PRISON,"Prison formation burst",MagicNetwork.Effect.EARTH_BURST,3,36,false),
        LAVA_PRISON_OPEN(Spell.LAVA_PRISON,"Molten prison formation burst",MagicNetwork.Effect.ELEMENTAL_BURST,3,36,false),
        LAVA_FLOOR_OPEN(Spell.FLOOR_IS_LAVA,"Molten floor opening",MagicNetwork.Effect.ELEMENTAL_BURST,4,36,false),
        VOLCANIC_FLOOR_OPEN(Spell.FLOOR_IS_LAVA,"Volcanic floor opening",MagicNetwork.Effect.EARTH_BURST,4,36,false),
        LAVA_THROW_CHARGE(Spell.LAVA_THROW,"Molten bundle charge overlay",MagicNetwork.Effect.ELEMENTAL_ORB,3,150,false),
        LAVA_THROW_TRAVEL(Spell.LAVA_THROW,"Molten bundle flight overlay",MagicNetwork.Effect.ELEMENTAL_ORB,3,9,false),
        NOVA_CHARGE(Spell.SUPER_NOVA,"Solar gathering",MagicNetwork.Effect.ELEMENTAL_ORB,4,360,false),
        NOVA_BLACK_CHARGE(Spell.SUPER_NOVA,"Black-flame gathering",MagicNetwork.Effect.ELEMENTAL_ORB,-4,360,false),
        NOVA_FLIGHT(Spell.SUPER_NOVA,"Solar projectile",MagicNetwork.Effect.ELEMENTAL_ORB,4,9,false),
        NOVA_BLACK_FLIGHT(Spell.SUPER_NOVA,"Black-flame projectile",MagicNetwork.Effect.ELEMENTAL_ORB,-4,9,false),
        NOVA_IMPACT(Spell.SUPER_NOVA,"Solar impact",MagicNetwork.Effect.ELEMENTAL_BURST,9,36,false),
        NOVA_BLACK_IMPACT(Spell.SUPER_NOVA,"Black-flame impact",MagicNetwork.Effect.ELEMENTAL_BURST,-9,36,false),
        NOVA_AWAKENED_RING(Spell.SUPER_NOVA,"Awakened expanding front",MagicNetwork.Effect.NOVA_RING,12,40,false),
        NOVA_BLACK_RING(Spell.SUPER_NOVA,"Black-flame expanding front",MagicNetwork.Effect.NOVA_RING,-12,40,false),
        FIREBALL_CHARGE_POSE(Spell.FIREBALL,"Charge animation & ordinary particles",MagicNetwork.Effect.BLACK_BURN,1,24,false),
        FIREBALL_RELEASE_POSE(Spell.FIREBALL,"Release animation",MagicNetwork.Effect.FIREBALL_SHELL,1,17,false),
        NOVA_RELEASE_POSE(Spell.SUPER_NOVA,"Release animation",MagicNetwork.Effect.ELEMENTAL_ORB,4,17,false),
        HR_SSS_PRESSURE_RELEASE(Spell.HR_PRESSURE_STRIKE,"SSS · Pressure fronts",MagicNetwork.Effect.HR_PRESSURE,2.185f,14,false),
        HR_SSS_STEP_RELEASE(Spell.HR_BURST_STEP,"SSS · Air displacement",MagicNetwork.Effect.HR_STEP,1.900f,14,false),
        HR_SSS_BRACE_RELEASE(Spell.HR_IRON_STANCE,"SSS · Ground air ring",MagicNetwork.Effect.HR_BRACE,1.900f,14,false),
        HR_SSS_SKYBREAK_RELEASE(Spell.HR_SKYBREAK,"SSS · Expanding shockwaves",MagicNetwork.Effect.HR_SHOCKWAVE,9.500f,26,false),
        HR_SSS_RISING_RELEASE(Spell.HR_RISING_IMPACT,"SSS · Ascending air fronts",MagicNetwork.Effect.HR_RISING,1.615f,16,false),
        HR_SSS_CANNON_RELEASE(Spell.HR_AIR_CANNON,"SSS · Concentrated pressure corridor",MagicNetwork.Effect.HR_CANNON,1.615f,22,false),
        HR_SSS_COUNTER_RELEASE(Spell.HR_COUNTER_STANCE,"SSS · Counter air rings",MagicNetwork.Effect.HR_COUNTER,1.900f,16,false),
        HR_SSS_FLASH_RELEASE(Spell.HR_FLASH_ASSAULT,"SSS · Air contact and displacement",MagicNetwork.Effect.HR_FLASH,2.090f,14,false),
        HR_SSS_METEOR_DIVE(Spell.HR_METEOR_CRASH,"SSS · Descending air fronts",MagicNetwork.Effect.HR_METEOR_DIVE,1.520f,14,false),
        HR_SSS_METEOR_LANDING(Spell.HR_METEOR_CRASH,"SSS · Ground contact shockwave",MagicNetwork.Effect.HR_METEOR_IMPACT,7.980f,26,false),
        HR_SSS_WALL_RELEASE(Spell.HR_WALL_KICK,"SSS · Wall contact and rebound",MagicNetwork.Effect.HR_WALL,1.520f,14,false),
        HR_SSS_RUPTURE_RELEASE(Spell.HR_GROUND_RUPTURE,"SSS · Ground pressure corridor",MagicNetwork.Effect.HR_RUPTURE,2.660f,26,false),
        STEAM_VEIL_ORDINARY(Spell.STEAM_VEIL,"Ordinary cloud particles",MagicNetwork.Effect.STEAM_CLOUD,5,160,false),
        STEAM_VEIL_LIQUID(Spell.STEAM_VEIL,"Liquid cloud particles",MagicNetwork.Effect.STEAM_CLOUD,8,240,false),
        STEAM_VEIL_VAPOR(Spell.STEAM_VEIL,"Vapor cloud particles",MagicNetwork.Effect.STEAM_CLOUD,8,240,false),
        OCEAN_PATH_EXPIRY(Spell.WATER_WALKING,"Expiring platform drips",MagicNetwork.Effect.WATER_DRAW,1,10,false),
        WATER_PILLAR_SPRAY(Spell.WATER_PILLAR,"Primary pillar spray",MagicNetwork.Effect.WATER_DRAW,1,20,true),
        WATER_PILLAR_DROPS(Spell.WATER_PILLAR,"Primary pillar falling water",MagicNetwork.Effect.WATER_DRAW,1,20,true),
        SPEED_BARRAGE_COATING(Spell.SPEED_BARRAGE,"Fist lightning",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_BARRAGE_CONTACT(Spell.SPEED_BARRAGE,"Barrage contact",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_DODGE_TRAIL(Spell.SPEED_DODGE,"Directional trail",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_THROW_FLIGHT(Spell.LIGHTNING_THROW,"Projectile flight",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_VORTEX_CURRENT(Spell.VORTEX,"Twin currents",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_FLASH_AURA(Spell.FLASH_TIME,"Perception aura",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_TORNADO_CIRCUIT(Spell.TORNADO_SUMMON,"Circular running trail",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_TORNADO_FUNNEL(Spell.TORNADO_SUMMON,"Developing funnel",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_MASS_CIRCUIT(Spell.INFINITE_MASS_PUNCH,"Simulated world circuits",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_MASS_RETURN(Spell.INFINITE_MASS_PUNCH,"Return streak",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_MASS_CONTACT(Spell.INFINITE_MASS_PUNCH,"Final impact",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_GOD_AURA(Spell.GOD_OF_SPEED,"Body lightning",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_GOD_TRAIL(Spell.GOD_OF_SPEED,"Sprint trail",MagicNetwork.Effect.SPEEDSTER_ARC,1,7,false),
        SPEED_BARRAGE_POSE(Spell.SPEED_BARRAGE,"Barrage motion",MagicNetwork.Effect.SPEEDSTER_ARC,1,44,false),
        SPEED_DODGE_POSE(Spell.SPEED_DODGE,"Dodge motion",MagicNetwork.Effect.SPEEDSTER_ARC,1,12,false),
        LIGHTNING_THROW_POSE(Spell.LIGHTNING_THROW,"Throw motion",MagicNetwork.Effect.SPEEDSTER_ARC,1,18,false),
        VORTEX_POSE(Spell.VORTEX,"Spinning hand motion",MagicNetwork.Effect.SPEEDSTER_ARC,1,36,false),
        FLASH_TIME_POSE(Spell.FLASH_TIME,"Activation motion",MagicNetwork.Effect.SPEEDSTER_ARC,1,18,false),
        TORNADO_SUMMON_POSE(Spell.TORNADO_SUMMON,"Circular running motion",MagicNetwork.Effect.SPEEDSTER_ARC,1,24,false),
        INFINITE_MASS_PUNCH_POSE(Spell.INFINITE_MASS_PUNCH,"Circuit and return motion",MagicNetwork.Effect.SPEEDSTER_ARC,1,42,false),
        GOD_OF_SPEED_POSE(Spell.GOD_OF_SPEED,"Transformation motion",MagicNetwork.Effect.SPEEDSTER_ARC,1,32,false),
        KAGUNE_DRAGON_START(Spell.KAGUNE_DRAGON, "Kakuja manifestation", MagicNetwork.Effect.KAGUNE_MANIFEST, 1,
                KaguneVisuals.BURROW_LAUNCH, false),
        KAGUNE_DRAGON_TRAVEL(Spell.KAGUNE_DRAGON, "Burrow attack", MagicNetwork.Effect.KAGUNE_MANIFEST, 2,
                KaguneVisuals.BURROW_EXIT - KaguneVisuals.BURROW_LAUNCH, false),
        KAGUNE_DRAGON_EMERGE(Spell.KAGUNE_DRAGON, "Emergence", MagicNetwork.Effect.KAGUNE_MANIFEST, 3,
                KaguneVisuals.BURROW_TICKS - KaguneVisuals.BURROW_EXIT, false),
        KAGUNE_TRAP(Spell.KAGUNE_IMPALE, "Trap placement", MagicNetwork.Effect.KAGUNE_GROUND, -.35f, 16, false),
        KAGUNE_TUNNEL(Spell.KAGUNE_IMPALE, "Tunneling tendril", MagicNetwork.Effect.KAGUNE_GROUND, -1,
                KaguneVisuals.TUNNEL_TICKS, false),
        KAGUNE_PILLAR(Spell.KAGUNE_IMPALE, "Ground impale", MagicNetwork.Effect.KAGUNE_GROUND, 2.7f,
                KaguneVisuals.PILLAR_TICKS, false),
        KAGUNE_SINGLE_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.SINGLE),
        KAGUNE_SINGLE_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.SINGLE),
        KAGUNE_SINGLE_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.SINGLE),
        KAGUNE_FOUR_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.FOUR),
        KAGUNE_FOUR_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.FOUR),
        KAGUNE_FOUR_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.FOUR),
        KAGUNE_LARGE_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.LARGE),
        KAGUNE_LARGE_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.LARGE),
        KAGUNE_LARGE_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.LARGE),
        KAGUNE_FRAYED_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.FRAYED),
        KAGUNE_FRAYED_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.FRAYED),
        KAGUNE_FRAYED_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.FRAYED),
        KAGUNE_CENTIPEDE_I_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.CENTIPEDE_I),
        KAGUNE_CENTIPEDE_I_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.CENTIPEDE_I),
        KAGUNE_CENTIPEDE_I_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.CENTIPEDE_I),
        KAGUNE_CENTIPEDE_II_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.CENTIPEDE_II),
        KAGUNE_CENTIPEDE_II_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.CENTIPEDE_II),
        KAGUNE_CENTIPEDE_II_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.CENTIPEDE_II),
        KAGUNE_CENTIPEDE_III_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.CENTIPEDE_III),
        KAGUNE_CENTIPEDE_III_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.CENTIPEDE_III),
        KAGUNE_CENTIPEDE_III_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.CENTIPEDE_III),
        KAGUNE_CLAW_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.CLAW),
        KAGUNE_CLAW_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.CLAW),
        KAGUNE_CLAW_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.CLAW),
        KAGUNE_REFINED_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.REFINED),
        KAGUNE_REFINED_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.REFINED),
        KAGUNE_REFINED_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.REFINED),
        KAGUNE_MULTI_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.MULTI),
        KAGUNE_MULTI_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.MULTI),
        KAGUNE_MULTI_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.MULTI),
        KAGUNE_SWORD_VAULT(Spell.KAGUNE_VAULT, dev.maxmod.KaguneTechnique.SWORD),
        KAGUNE_SWORD_IMPALE(Spell.KAGUNE_IMPALE, dev.maxmod.KaguneTechnique.SWORD),
        KAGUNE_SWORD_BARRAGE(Spell.KAGUNE_BARRAGE, dev.maxmod.KaguneTechnique.SWORD),
        KAGUNE_CLAW_VAULT_ENHANCED(Spell.KAGUNE_VAULT,dev.maxmod.KaguneTechnique.CLAW,true),
        KAGUNE_CLAW_IMPALE_ENHANCED(Spell.KAGUNE_IMPALE,dev.maxmod.KaguneTechnique.CLAW,true),
        KAGUNE_CLAW_BARRAGE_ENHANCED(Spell.KAGUNE_BARRAGE,dev.maxmod.KaguneTechnique.CLAW,true),
        KAGUNE_REFINED_VAULT_ENHANCED(Spell.KAGUNE_VAULT,dev.maxmod.KaguneTechnique.REFINED,true),
        KAGUNE_REFINED_IMPALE_ENHANCED(Spell.KAGUNE_IMPALE,dev.maxmod.KaguneTechnique.REFINED,true),
        KAGUNE_REFINED_BARRAGE_ENHANCED(Spell.KAGUNE_BARRAGE,dev.maxmod.KaguneTechnique.REFINED,true),
        HEIAN_INCARNATION(Spell.HEIAN_ERA,"Incarnation cinematic",MagicNetwork.Effect.HEIAN_RISE,1,160,false),
        HEIAN_MANTLE(Spell.HEIAN_ERA,"Incarnated aura",MagicNetwork.Effect.HEIAN_AURA,2,120,true),
        HEIAN_CLEAVE_CONTACT(Spell.CLEAVE,"Cataclysmic contact",MagicNetwork.Effect.HEIAN_CLEAVE,4,24,false),
        HEIAN_CLEAVE_WEB(Spell.CLEAVE,"Surface Spiderweb",MagicNetwork.Effect.HEIAN_CLEAVE,-5.5f,24,false),
        HEIAN_SLASH_VERTICAL(Spell.DISMANTLE,"World Cutting Slash · vertical",MagicNetwork.Effect.HEIAN_SLASH,13,34,false),
        HEIAN_SLASH_HORIZONTAL(Spell.DISMANTLE,"World Cutting Slash · horizontal",MagicNetwork.Effect.HEIAN_SLASH,-13,34,false),
        HEIAN_SHRINE_EXPANSION(Spell.SHRINE_DOMAIN,"Authority · Expansion",MagicNetwork.Effect.CLOSED_DOMAIN,-48,120,true),
        HEIAN_SHRINE_CONCENTRATION(Spell.SHRINE_DOMAIN,"Authority · Concentration",MagicNetwork.Effect.CLOSED_DOMAIN,-24,120,true),
        HEIAN_SHRINE_SEALED(Spell.SHRINE_DOMAIN,"Authority · Sealed",MagicNetwork.Effect.CLOSED_DOMAIN,-24,120,true),
        HEIAN_SHRINE_FURNACE(Spell.SHRINE_DOMAIN,"Authority · Furnace",MagicNetwork.Effect.CLOSED_DOMAIN,-48,120,true),
        HEIAN_SHRINE_OPEN(Spell.SHRINE_DOMAIN,"Authority · Open",MagicNetwork.Effect.CLOSED_DOMAIN,-48,120,true),
        HEIAN_SHRINE_FORM(Spell.SHRINE_DOMAIN,"Supreme Shrine · formation",MagicNetwork.Effect.CLOSED_DOMAIN,-48,40,false),
        HEIAN_SHRINE_OPEN_FORM(Spell.SHRINE_DOMAIN,"Open Shrine · formation",MagicNetwork.Effect.CLOSED_DOMAIN,-48,40,false),
        HEIAN_SHRINE_END(Spell.SHRINE_DOMAIN,"Supreme Shrine · dissipation",MagicNetwork.Effect.CLOSED_DOMAIN,-48,30,false),
        HOLLOW_MASK_PRESSURE(Spell.HOLLOWFICATION,"Reiatsu reaction",MagicNetwork.Effect.HOLLOW_PRESSURE,0,22,false),
        HOLLOW_REIATSU_ENTRY(Spell.SUDO_VASTO_LORDE,"Primitive Reiatsu · awakening",MagicNetwork.Effect.HOLLOW_PRESSURE,1,22,false),
        HOLLOW_REIATSU_HEAVY(Spell.SUDO_VASTO_LORDE,"Primitive Reiatsu · finisher",MagicNetwork.Effect.HOLLOW_PRESSURE,2,22,false),
        HOLLOW_REIATSU_STEP(Spell.SONIDO,"Incomplete Vasto · step distortion",MagicNetwork.Effect.HOLLOW_PRESSURE,3,22,false),
        HOLLOW_REIATSU_GUARD(Spell.SUDO_VASTO_LORDE,"Primitive Reiatsu · guard",MagicNetwork.Effect.HOLLOW_PRESSURE,4,22,false),
        HOLLOW_REIATSU_CERO(Spell.CERO,"Incomplete Vasto · release pressure",MagicNetwork.Effect.HOLLOW_PRESSURE,5,22,false),
        HOLLOW_REIATSU_GRAN(Spell.GRAN_REY_CERO,"Incomplete Vasto · release pressure",MagicNetwork.Effect.HOLLOW_PRESSURE,6,22,false),
        HOLLOW_REIATSU_LANDING(Spell.SUDO_VASTO_LORDE,"Primitive Reiatsu · landing",MagicNetwork.Effect.HOLLOW_PRESSURE,7,22,false),
        HOLLOW_INCOMPLETE_MELEE(Spell.SUDO_VASTO_LORDE,"Unarmed combination",MagicNetwork.Effect.HOLLOW_MELEE,-2,16,false),
        HOLLOW_INCOMPLETE_SWORD(Spell.SUDO_VASTO_LORDE,"One-handed sword",MagicNetwork.Effect.HOLLOW_MELEE,-6,16,false),
        HOLLOW_PRIMAL_MELEE(Spell.HOLLOW_REBIRTH,"Primal combination",MagicNetwork.Effect.HOLLOW_MELEE,2,16,false),
        HOLLOW_PRIMAL_SWORD(Spell.HOLLOW_REBIRTH,"Primal sword",MagicNetwork.Effect.HOLLOW_MELEE,6,16,false),
        HOLLOW_MASK_AURA(Spell.HOLLOWFICATION,"Mask pressure mantle",MagicNetwork.Effect.REBIRTH_AURA,-5,48,true),
        HOLLOW_PRIMAL_AURA(Spell.HOLLOW_REBIRTH,"Primal Reiatsu",MagicNetwork.Effect.REBIRTH_AURA,1,48,true),
        BALA_HOLLOW_MUZZLE(Spell.BALA,"Compressed muzzle",MagicNetwork.Effect.HOLLOW_PRESSURE,8,22,false),
        BALA_HOLLOW_CONTACT(Spell.BALA,"Projectile contact",MagicNetwork.Effect.HOLLOW_PRESSURE,9,22,false),
        PESQUISA_HOLLOW_SCAN(Spell.PESQUISA,"Pesquisa · private pulse",MagicNetwork.Effect.HOLLOW_PRESSURE,10,22,false),
        PESQUISA_INCOMPLETE_SCAN(Spell.PESQUISA,"Incomplete Vasto · private pulse",MagicNetwork.Effect.HOLLOW_PRESSURE,11,22,false),
        PESQUISA_PRIMAL_SCAN(Spell.PESQUISA,"Rebirth · private pulse",MagicNetwork.Effect.HOLLOW_PRESSURE,12,22,false),
        CAJA_HOLLOW_BIND(Spell.CAJA_NEGACION,"Containment seal",MagicNetwork.Effect.CAJA_BIND,.68f,18,false),
        CAJA_HOLLOW_RETURN(Spell.CAJA_NEGACION,"Containment expiry",MagicNetwork.Effect.HOLLOW_PRESSURE,13,22,false),
        POINT_BLANK_HOLLOW_CONTACT(Spell.POINT_BLANK_CERO,"Target contact",MagicNetwork.Effect.HOLLOW_PRESSURE,14,22,false),
        CERO_HOLLOW_CONTACT(Spell.CERO,"Beam contact",MagicNetwork.Effect.HOLLOW_PRESSURE,15,22,false),
        GRAN_HOLLOW_CONTACT(Spell.GRAN_REY_CERO,"Beam contact",MagicNetwork.Effect.HOLLOW_PRESSURE,16,22,false),
        HIERRO_INCOMPLETE_FORM(Spell.HIERRO,"Incomplete Vasto · plating formation",MagicNetwork.Effect.HOLLOW_PRESSURE,17,22,false),
        HIERRO_PRIMAL_FORM(Spell.HIERRO,"Rebirth · plating formation",MagicNetwork.Effect.HOLLOW_PRESSURE,18,22,false),
        HIERRO_INCOMPLETE_HIT(Spell.HIERRO,"Incomplete Vasto · guard contact",MagicNetwork.Effect.HOLLOW_PRESSURE,19,22,false),
        HIERRO_PRIMAL_HIT(Spell.HIERRO,"Rebirth · guard contact",MagicNetwork.Effect.HOLLOW_PRESSURE,20,22,false),
        BALA_INCOMPLETE_FLIGHT(Spell.BALA,"Incomplete Vasto · projectile",MagicNetwork.Effect.BALA,.23f,8,false),
        BALA_REBIRTH_FLIGHT(Spell.BALA,"Rebirth · projectile",MagicNetwork.Effect.BALA,.23f,8,false),
        BALA_INCOMPLETE_MUZZLE(Spell.BALA,"Incomplete Vasto · muzzle compression",MagicNetwork.Effect.HOLLOW_PRESSURE,21,22,false),
        BALA_PRIMAL_MUZZLE(Spell.BALA,"Rebirth · muzzle compression",MagicNetwork.Effect.HOLLOW_PRESSURE,22,22,false),
        BALA_INCOMPLETE_CONTACT(Spell.BALA,"Incomplete Vasto · projectile impact",MagicNetwork.Effect.HOLLOW_PRESSURE,23,22,false),
        BALA_PRIMAL_CONTACT(Spell.BALA,"Rebirth · projectile impact",MagicNetwork.Effect.HOLLOW_PRESSURE,24,22,false),
        CERO_INCOMPLETE_CONTACT(Spell.CERO,"Incomplete Vasto · beam impact",MagicNetwork.Effect.HOLLOW_PRESSURE,25,22,false),
        CERO_PRIMAL_CONTACT(Spell.CERO,"Rebirth · beam impact",MagicNetwork.Effect.HOLLOW_PRESSURE,26,22,false),
        GRAN_INCOMPLETE_CONTACT(Spell.GRAN_REY_CERO,"Incomplete Vasto · beam impact",MagicNetwork.Effect.HOLLOW_PRESSURE,27,22,false),
        GRAN_PRIMAL_CONTACT(Spell.GRAN_REY_CERO,"Rebirth · beam impact",MagicNetwork.Effect.HOLLOW_PRESSURE,28,22,false),
        POINT_BLANK_INCOMPLETE(Spell.POINT_BLANK_CERO,"Incomplete Vasto · target impact",MagicNetwork.Effect.HOLLOW_PRESSURE,29,22,false),
        POINT_BLANK_PRIMAL(Spell.POINT_BLANK_CERO,"Rebirth · target impact",MagicNetwork.Effect.HOLLOW_PRESSURE,30,22,false),
        GRAN_INCOMPLETE_CHARGE(Spell.GRAN_REY_CERO,"Incomplete Vasto · compression",MagicNetwork.Effect.GRAN_CHARGE,1,Spell.GRAN_REY_WINDUP,false),
        GRAN_PRIMAL_CHARGE(Spell.GRAN_REY_CERO,"Rebirth · compression",MagicNetwork.Effect.GRAN_CHARGE,1,Spell.GRAN_REY_WINDUP,false),
        GRAN_INCOMPLETE_RELEASE(Spell.GRAN_REY_CERO,"Incomplete Vasto · spiral beam",MagicNetwork.Effect.GRAN_CERO,5.65f,34,false),
        GRAN_PRIMAL_RELEASE(Spell.GRAN_REY_CERO,"Rebirth · spiral beam",MagicNetwork.Effect.GRAN_CERO,8.06f,34,false),
        DOBLE_INCOMPLETE_RIGHT_CHARGE(Spell.CERO_DOBLE,"Incomplete · right charge",MagicNetwork.Effect.CERO_CHARGE,1,30,false),
        DOBLE_INCOMPLETE_LEFT_CHARGE(Spell.CERO_DOBLE,"Incomplete · left charge",MagicNetwork.Effect.CERO_CHARGE,-1,30,false),
        DOBLE_PRIMAL_RIGHT_CHARGE(Spell.CERO_DOBLE,"Rebirth · right charge",MagicNetwork.Effect.CERO_CHARGE,1,30,false),
        DOBLE_PRIMAL_LEFT_CHARGE(Spell.CERO_DOBLE,"Rebirth · left charge",MagicNetwork.Effect.CERO_CHARGE,-1,30,false),
        DOBLE_INCOMPLETE_RIGHT_SWEEP(Spell.CERO_DOBLE,"Incomplete · right sweep",MagicNetwork.Effect.CERO_DOBLE,.6f,40,false),
        DOBLE_INCOMPLETE_LEFT_SWEEP(Spell.CERO_DOBLE,"Incomplete · left sweep",MagicNetwork.Effect.CERO_DOBLE,-.6f,40,false),
        DOBLE_PRIMAL_RIGHT_SWEEP(Spell.CERO_DOBLE,"Rebirth · right sweep",MagicNetwork.Effect.CERO_DOBLE,.8f,40,false),
        DOBLE_PRIMAL_LEFT_SWEEP(Spell.CERO_DOBLE,"Rebirth · left sweep",MagicNetwork.Effect.CERO_DOBLE,-.8f,40,false),
        POINT_BLANK_INCOMPLETE_BEAM(Spell.POINT_BLANK_CERO,"Incomplete · compressed beam",MagicNetwork.Effect.CERO,-6,14,false),
        POINT_BLANK_PRIMAL_BEAM(Spell.POINT_BLANK_CERO,"Rebirth · compressed beam",MagicNetwork.Effect.CERO,-6,14,false),
        HIERRO_PLATE_ORDINARY(Spell.HIERRO,"Persistent armor · ordinary",MagicNetwork.Effect.HOLLOW_WARD,1,110,false),
        HIERRO_PLATE_INCOMPLETE(Spell.HIERRO,"Persistent armor · Incomplete",MagicNetwork.Effect.HOLLOW_WARD,1,110,false),
        HIERRO_PLATE_PRIMAL(Spell.HIERRO,"Persistent armor · Rebirth",MagicNetwork.Effect.HOLLOW_WARD,1,110,false),
        GARGANTA_APERTURE_OPEN(Spell.GARGANTA_ECHO,"Opening aperture",MagicNetwork.Effect.GATE_PORTAL,1,18,false),
        GARGANTA_APERTURE_STABLE(Spell.GARGANTA_ECHO,"Stable aperture",MagicNetwork.Effect.GATE_PORTAL,1,40,true),
        GARGANTA_APERTURE_CLOSE(Spell.GARGANTA_ECHO,"Closing aperture",MagicNetwork.Effect.GATE_PORTAL,1,14,false),
        TRUE_VASTO_CONVERGENCE(Spell.TRUE_VASTO_LORDE,"Controlled Reiatsu convergence",MagicNetwork.Effect.REBIRTH_AURA,3,100,false),
        TRUE_VASTO_AURA(Spell.TRUE_VASTO_LORDE,"Absolute Reiatsu",MagicNetwork.Effect.REBIRTH_AURA,2,48,true),
        BALA_STORM_FLIGHT(Spell.BALA,"Supreme · Bala Storm flight",MagicNetwork.Effect.BALA,.23f,8,false),
        BALA_STORM_MUZZLE(Spell.BALA,"Supreme · Bala Storm muzzle",MagicNetwork.Effect.HOLLOW_PRESSURE,31,22,false),
        BALA_STORM_CONTACT(Spell.BALA,"Supreme · Bala Storm contact",MagicNetwork.Effect.HOLLOW_PRESSURE,32,22,false),
        SPIRITUAL_PERCEPTION(Spell.PESQUISA,"Supreme · Spiritual Perception",MagicNetwork.Effect.HOLLOW_PRESSURE,33,22,false),
        ABSOLUTE_HIERRO_FORM(Spell.HIERRO,"Supreme · Absolute Hierro formation",MagicNetwork.Effect.HOLLOW_PRESSURE,34,22,false),
        ABSOLUTE_HIERRO_HIT(Spell.HIERRO,"Supreme · Absolute Hierro guard",MagicNetwork.Effect.HOLLOW_PRESSURE,35,22,false),
        ABSOLUTE_DEFLECT(Spell.TRUE_VASTO_LORDE,"Supreme Negación · projectile interference",MagicNetwork.Effect.HOLLOW_PRESSURE,36,22,false),
        PHANTOM_SONIDO(Spell.SONIDO,"Supreme · Phantom Sonido",MagicNetwork.Effect.SONIDO,5,18,false),
        OSCURAS_CHARGE(Spell.CERO,"Supreme · Cero Oscuras compression",MagicNetwork.Effect.VASTO_CERO_CHARGE,-1,18,false),
        OSCURAS_RELEASE(Spell.CERO,"Supreme · Cero Oscuras release",MagicNetwork.Effect.VASTO_CERO,-.94f,20,false),
        OSCURAS_IMPACT(Spell.CERO,"Supreme · Cero Oscuras impact",MagicNetwork.Effect.HOLLOW_PRESSURE,37,22,false),
        GRAN_SUPREME_CHARGE(Spell.GRAN_REY_CERO,"Supreme · convergent compression",MagicNetwork.Effect.GRAN_CHARGE,1,Spell.GRAN_REY_WINDUP,false),
        GRAN_SUPREME_RELEASE(Spell.GRAN_REY_CERO,"Supreme · counterwound cone",MagicNetwork.Effect.GRAN_CERO,8.8f,34,false),
        GRAN_SUPREME_CONTACT(Spell.GRAN_REY_CERO,"Supreme · beam impact",MagicNetwork.Effect.HOLLOW_PRESSURE,38,22,false),
        DOBLE_SUPREME_RIGHT_CHARGE(Spell.CERO_DOBLE,"Supreme · right charge",MagicNetwork.Effect.CERO_CHARGE,1,30,false),
        DOBLE_SUPREME_LEFT_CHARGE(Spell.CERO_DOBLE,"Supreme · left charge",MagicNetwork.Effect.CERO_CHARGE,-1,30,false),
        DOBLE_SUPREME_RIGHT_SWEEP(Spell.CERO_DOBLE,"Supreme · right sweep",MagicNetwork.Effect.CERO_DOBLE,.94f,40,false),
        DOBLE_SUPREME_LEFT_SWEEP(Spell.CERO_DOBLE,"Supreme · left sweep",MagicNetwork.Effect.CERO_DOBLE,-.94f,40,false),
        POINT_BLANK_SUPREME_BEAM(Spell.POINT_BLANK_CERO,"Supreme · compressed discharge",MagicNetwork.Effect.CERO,-6,14,false),
        POINT_BLANK_SUPREME_CONTACT(Spell.POINT_BLANK_CERO,"Supreme · confirmed impact",MagicNetwork.Effect.HOLLOW_PRESSURE,39,22,false),
        HIERRO_PLATE_SUPREME(Spell.HIERRO,"Absolute Hierro · layered carapace",MagicNetwork.Effect.HOLLOW_WARD,1,110,false),
        CAJA_SUPREME_BIND(Spell.CAJA_NEGACION,"Supreme · spatial containment",MagicNetwork.Effect.CAJA_BIND,.68f,18,false),
        CAJA_SUPREME_RETURN(Spell.CAJA_NEGACION,"Supreme · release seal",MagicNetwork.Effect.HOLLOW_PRESSURE,40,22,false),
        RUPTURE_OPEN(Spell.GARGANTA_ECHO,"Spatial Rupture · opening",MagicNetwork.Effect.GATE_PORTAL,1,18,false),
        RUPTURE_STABLE(Spell.GARGANTA_ECHO,"Spatial Rupture · stable",MagicNetwork.Effect.GATE_PORTAL,1,40,true),
        RUPTURE_CLOSE(Spell.GARGANTA_ECHO,"Spatial Rupture · closing",MagicNetwork.Effect.GATE_PORTAL,1,14,false),
        INSTINCT_MELEE_STEP(Spell.TRUE_VASTO_LORDE,"Instinct · melee to step",MagicNetwork.Effect.HOLLOW_PRESSURE,41,22,false),
        INSTINCT_AIR_STEP(Spell.TRUE_VASTO_LORDE,"Instinct · aerial step",MagicNetwork.Effect.HOLLOW_PRESSURE,42,22,false),
        INSTINCT_STEP_MELEE(Spell.TRUE_VASTO_LORDE,"Instinct · step to melee",MagicNetwork.Effect.HOLLOW_PRESSURE,43,22,false),
        INSTINCT_FINISHER(Spell.TRUE_VASTO_LORDE,"Instinct · third strike pressure",MagicNetwork.Effect.HOLLOW_PRESSURE,44,22,false),
        INSTINCT_STEP_BALA(Spell.TRUE_VASTO_LORDE,"Instinct · step to Bala",MagicNetwork.Effect.HOLLOW_PRESSURE,45,22,false),
        INSTINCT_STEP_CERO(Spell.TRUE_VASTO_LORDE,"Instinct · step to Cero",MagicNetwork.Effect.HOLLOW_PRESSURE,46,22,false),
        INSTINCT_DOBLE_GRAN(Spell.TRUE_VASTO_LORDE,"Instinct · Doble to Gran Rey",MagicNetwork.Effect.HOLLOW_PRESSURE,47,22,false),
        INSTINCT_MELEE_CAST(Spell.TRUE_VASTO_LORDE,"Instinct · melee to technique",MagicNetwork.Effect.HOLLOW_PRESSURE,48,22,false),
        ABSOLUTE_IDLE(Spell.TRUE_VASTO_LORDE,"Absolute Reiatsu · atmospheric distortion",MagicNetwork.Effect.HOLLOW_PRESSURE,49,22,false),
        ABSOLUTE_STEP(Spell.TRUE_VASTO_LORDE,"Absolute Reiatsu · step compression",MagicNetwork.Effect.HOLLOW_PRESSURE,50,22,false),
        ABSOLUTE_CAST(Spell.TRUE_VASTO_LORDE,"Absolute Reiatsu · cast pressure",MagicNetwork.Effect.HOLLOW_PRESSURE,51,22,false),
        ABSOLUTE_MELEE(Spell.TRUE_VASTO_LORDE,"Absolute Reiatsu · contact pressure",MagicNetwork.Effect.HOLLOW_PRESSURE,52,22,false),
        ABSOLUTE_RISE(Spell.TRUE_VASTO_LORDE,"Absolute Reiatsu · controlled emergence",MagicNetwork.Effect.HOLLOW_PRESSURE,53,22,false),
        BALA_STORM_RIGHT(Spell.BALA,"Bala Storm · right hand",MagicNetwork.Effect.HOLLOW_PRESSURE,54,22,false),
        BALA_STORM_LEFT(Spell.BALA,"Bala Storm · left hand",MagicNetwork.Effect.HOLLOW_PRESSURE,55,22,false),
        HORN_CERO_CHARGE(Spell.TRUE_VASTO_LORDE,"Horn Cero · compression",MagicNetwork.Effect.VASTO_CERO_CHARGE,-1,24,false),
        HORN_CERO_RELEASE(Spell.TRUE_VASTO_LORDE,"Horn Cero · release",MagicNetwork.Effect.VASTO_CERO,-.94f,20,false);
        public final Spell spell;public final String label;public final MagicNetwork.Effect effect;
        public final float sampleScale;public final int duration;public final boolean aura;
        Phase(Spell spell,dev.maxmod.KaguneTechnique variant){
            this(spell,variant.formName+" · "+variant.name(spell),MagicNetwork.Effect.KAGUNE_GROUND,variant.visualScale(spell),variant.duration(dev.maxmod.KaguneTechnique.slot(spell)),false);
        }
        Phase(Spell spell,dev.maxmod.KaguneTechnique variant,boolean enhanced){
            this(spell,variant.formName+" · "+dev.maxmod.KaguneMastery.enhanced(variant,spell),MagicNetwork.Effect.KAGUNE_GROUND,variant.visualScale(spell,enhanced),new dev.maxmod.KaguneTechnique.Visual(variant,dev.maxmod.KaguneTechnique.slot(spell),enhanced).duration(),false);
        }
        Phase(Spell spell,String label,MagicNetwork.Effect effect,float sampleScale,int duration,boolean aura){
            this.spell=spell;this.label=label;this.effect=effect;this.sampleScale=sampleScale;this.duration=duration;this.aura=aura;
        }
    }
    /** Cast-only tracks are driven by the native cast clock, never the associated visual packet. */
    public static boolean heavenlySupreme(Phase phase){return phase!=null&&switch(phase){case HR_SSS_PRESSURE_RELEASE,HR_SSS_STEP_RELEASE,HR_SSS_BRACE_RELEASE,HR_SSS_SKYBREAK_RELEASE,HR_SSS_RISING_RELEASE,HR_SSS_CANNON_RELEASE,HR_SSS_COUNTER_RELEASE,HR_SSS_FLASH_RELEASE,HR_SSS_METEOR_DIVE,HR_SSS_METEOR_LANDING,HR_SSS_WALL_RELEASE,HR_SSS_RUPTURE_RELEASE->true;default->false;};}
    public static boolean particleOnly(Phase phase){return phase==Phase.STEAM_VEIL_ORDINARY||phase==Phase.STEAM_VEIL_LIQUID||phase==Phase.STEAM_VEIL_VAPOR||phase==Phase.OCEAN_PATH_EXPIRY||phase==Phase.WATER_PILLAR_SPRAY||phase==Phase.WATER_PILLAR_DROPS;}
    public static boolean castOnly(Phase phase){return phase!=null&&switch(phase){
        case AIR_GUST_CAST,AIR_VORTEX_CAST,TORNADO_CAST,TRI_TORNADO_CAST,MEGA_TORNADO_CAST,UPDRAFT_CAST,RIFT_ANCHOR_CAST,RIFT_GATE_CAST,FIREBALL_CHARGE_POSE,FIREBALL_RELEASE_POSE,NOVA_RELEASE_POSE,SPEED_BARRAGE_POSE,SPEED_DODGE_POSE,LIGHTNING_THROW_POSE,VORTEX_POSE,FLASH_TIME_POSE,TORNADO_SUMMON_POSE,INFINITE_MASS_PUNCH_POSE,GOD_OF_SPEED_POSE->true;
        default->false;
    };}
    /** Independent second-impact layer controls. Zero layer strength disables that layer.
     * Default values reconstruct the original geometry and palette exactly. */
    public record Impact(double core,double rays,double ring,double reach,double thickness,int count,
                         double expansion,int color,double shockwave){
        public static final Impact DEFAULT=new Impact(1,1,1,1,1,13,3,-1,0);
        public Impact{
            for(double v:new double[]{core,rays,ring,reach,thickness,expansion,shockwave})
                if(!Double.isFinite(v))throw new IllegalArgumentException("Nonfinite impact parameter");
            if(core<0||core>2||rays<0||rays>2||ring<0||ring>2||reach<.5||reach>2||
                thickness<.25||thickness>2||count<3||count>32||expansion<.5||expansion>5||
                color< -1||color>0xffffff||shockwave<0||shockwave>1)throw new IllegalArgumentException("Invalid impact parameter");
        }
        public Impact channel(int channel,double v){
            return new Impact(channel==0?v:core,channel==1?v:rays,channel==2?v:ring,channel==3?v:reach,
                    channel==4?v:thickness,channel==5?(int)Math.round(v):count,channel==6?v:expansion,color,channel==7?v:shockwave);
        }
        public Impact palette(int rgb){return new Impact(core,rays,ring,reach,thickness,count,expansion,rgb,shockwave);}
        public int tint(int original,double amount){
            if(color<0)return original;
            int r=(int)Math.round(((color>>16)&255)*amount),g=(int)Math.round(((color>>8)&255)*amount),b=(int)Math.round((color&255)*amount);
            return Math.clamp(r,0,255)<<16|Math.clamp(g,0,255)<<8|Math.clamp(b,0,255);
        }
    }
    public record Style(double width,double height,double opacity,Impact impact){
        public Style(double width,double height,double opacity){this(width,height,opacity,Impact.DEFAULT);}
        public Style withImpact(Impact value){return new Style(width,height,opacity,value);}
        public static final Style DEFAULT=new Style(1,1,1);
        public Style {
            java.util.Objects.requireNonNull(impact);
            if(!Double.isFinite(width)||!Double.isFinite(height)||!Double.isFinite(opacity)||
                width<.5||width>2||height<.5||height>2||opacity<0||opacity>1)throw new IllegalArgumentException("Invalid visual profile");
        }
        public Vec3 point(Vec3 point,Vec3 origin){
            if(width==1&&height==1)return point;
            Vec3 d=point.subtract(origin);
            return origin.add(d.x*width,d.y*height,d.z*width);
        }
    }
    public record Preview(MagicNetwork.Visual visual,Style style,float age,int duration,boolean aura){}
    private static volatile java.util.Map<Phase,Style> saved=java.util.Map.of();
    private static volatile Preview preview;
    private static boolean loaded;
    public static Phase kagunePhase(dev.maxmod.KaguneTechnique.Visual variant){
        String suffix=switch(variant.slot()){case 0->"VAULT";case 1->"IMPALE";default->"BARRAGE";};
        return Phase.valueOf("KAGUNE_"+variant.variant().name()+"_"+suffix+(variant.enhanced()?"_ENHANCED":""));
    }
    public static List<Phase> phases(Spell spell){
        if (spell == Spell.SUDO_VASTO_LORDE)
            return java.util.stream.Stream.concat(java.util.stream.Stream.of(Phase.SUDO_CHARGE, Phase.SUDO_RISE),
                    java.util.Arrays.stream(Phase.values()).filter(p->p.spell==spell && hollowReiatsu(p))).toList();
        return java.util.Arrays.stream(Phase.values()).filter(p->p.spell==spell).toList();
    }
    public static boolean hollowReiatsu(Phase phase) {
        return phase != null && (phase.effect == MagicNetwork.Effect.HOLLOW_PRESSURE || phase.effect == MagicNetwork.Effect.HOLLOW_MELEE
                || phase.effect == MagicNetwork.Effect.REBIRTH_AURA || phase == Phase.CAJA_HOLLOW_BIND || phase==Phase.CAJA_SUPREME_BIND);
    }
    /** The CLOSED_DOMAIN phase is encoded in the full visual, not its radius. */
    static double shrineSampleStage(Phase phase){
        return switch(phase){
            case HEIAN_SHRINE_EXPANSION->1.125;case HEIAN_SHRINE_CONCENTRATION->1.25;
            case HEIAN_SHRINE_SEALED->1.375;case HEIAN_SHRINE_FURNACE->1.4375;case HEIAN_SHRINE_OPEN->2;
            case HEIAN_SHRINE_FORM->dev.maxmod.ShrineVisualStage.formation(phase.duration,false);
            case HEIAN_SHRINE_OPEN_FORM->dev.maxmod.ShrineVisualStage.formation(phase.duration,true);
            case HEIAN_SHRINE_END->-phase.duration;default->throw new IllegalArgumentException("Not a Shrine phase");
        };
    }
    // Pure stage decoder also exercised by the headless foundation suite.
    // No payload construction: Visual initializes the mod registry.
    static Phase shrinePhase(float scale,double stage,double offsetX,double offsetZ){
        if(!(scale<0)||!Double.isFinite(stage))return null;
        double snapped=Math.rint(stage*16)/16;
        if(Math.abs(stage-snapped)<1e-7)stage=snapped;
        if(stage==1.125)return Phase.HEIAN_SHRINE_EXPANSION;
        if(stage==1.25)return Phase.HEIAN_SHRINE_CONCENTRATION;
        if(stage==1.375)return Phase.HEIAN_SHRINE_SEALED;
        if(stage==1.4375)return Phase.HEIAN_SHRINE_FURNACE;
        if(stage==2)return Phase.HEIAN_SHRINE_OPEN;
        if(dev.maxmod.ShrineVisualStage.supremeOffset(offsetX,offsetZ)){
            if(stage>2)return dev.maxmod.ShrineVisualStage.openFormation(stage)?Phase.HEIAN_SHRINE_OPEN_FORM:Phase.HEIAN_SHRINE_FORM;
            if(stage<0)return Phase.HEIAN_SHRINE_END;
        }
        return null;
    }
    public static Phase phase(MagicNetwork.Visual v){
        if(v.effect()==MagicNetwork.Effect.CLOSED_DOMAIN)
            return shrinePhase(v.scale(),v.end().y-v.start().y,v.end().x-v.start().x,v.end().z-v.start().z);
        return v.origin()==MagicNetwork.VisualOrigin.NONE?phase(v.effect(),v.scale()):taggedPhase(v.effect(),v.scale(),v.origin());
    }
    static Phase taggedPhase(MagicNetwork.Effect effect,float scale,MagicNetwork.VisualOrigin origin){
        return switch(origin){
            case KAMEHAMEHA->switch(effect){case KI_CHARGE->Phase.KAME_CHARGE;case KI_BEAM->Phase.KAME_RELEASE;case SWEEP_BEAM->Phase.KAME_SWEEP;default->null;};
            case KAMEHAMEHA_QUICK->switch(effect){case KI_CHARGE->Phase.QUICK_KAME_CHARGE;case KI_BEAM->Phase.QUICK_KAME_RELEASE;case SWEEP_BEAM->Phase.QUICK_KAME_CHANNEL;default->null;};
            case DESTRUCTO_DISC->switch(effect){case DISK_CHARGE->Phase.DISC_CHARGE;case KI_DISK->Phase.DISC_FLIGHT;default->null;};
            case DESTRUCTO_DISC_QUICK->switch(effect){case DISK_CHARGE->Phase.QUICK_DISC_CHARGE;case KI_DISK->Phase.QUICK_DISC_FLIGHT;default->null;};
            case CAJA_SUPREME->effect==MagicNetwork.Effect.CAJA_BIND&&scale>0&&Float.isFinite(scale)?Phase.CAJA_SUPREME_BIND:null;
            case HIERRO_PLATE_SUPREME->effect==MagicNetwork.Effect.HOLLOW_WARD&&scale>0&&Float.isFinite(scale)?Phase.HIERRO_PLATE_SUPREME:null;
            case HIERRO_PLATE_ORDINARY,HIERRO_PLATE_INCOMPLETE,HIERRO_PLATE_REBIRTH->effect==MagicNetwork.Effect.HOLLOW_WARD&&scale>0&&Float.isFinite(scale)?switch(origin){case HIERRO_PLATE_ORDINARY->Phase.HIERRO_PLATE_ORDINARY;case HIERRO_PLATE_INCOMPLETE->Phase.HIERRO_PLATE_INCOMPLETE;default->Phase.HIERRO_PLATE_PRIMAL;}:null;
            case RUPTURE_OPEN,RUPTURE_STABLE,RUPTURE_CLOSE->effect==MagicNetwork.Effect.GATE_PORTAL&&scale==1?switch(origin){case RUPTURE_OPEN->Phase.RUPTURE_OPEN;case RUPTURE_CLOSE->Phase.RUPTURE_CLOSE;default->Phase.RUPTURE_STABLE;}:null;
            case GARGANTA_OPEN,GARGANTA_STABLE,GARGANTA_CLOSE->effect==MagicNetwork.Effect.GATE_PORTAL&&scale==1?switch(origin){case GARGANTA_OPEN->Phase.GARGANTA_APERTURE_OPEN;case GARGANTA_CLOSE->Phase.GARGANTA_APERTURE_CLOSE;default->Phase.GARGANTA_APERTURE_STABLE;}:null;
            case POINT_BLANK_SUPREME->effect==MagicNetwork.Effect.CERO&&scale==-6?Phase.POINT_BLANK_SUPREME_BEAM:null;
            case POINT_BLANK_INCOMPLETE,POINT_BLANK_REBIRTH->effect==MagicNetwork.Effect.CERO&&scale==-6?(origin==MagicNetwork.VisualOrigin.POINT_BLANK_INCOMPLETE?Phase.POINT_BLANK_INCOMPLETE_BEAM:Phase.POINT_BLANK_PRIMAL_BEAM):null;
            case DOBLE_SUPREME->!Float.isFinite(scale)||scale==0?null:switch(effect){case CERO_CHARGE->Math.abs(scale)!=1?null:scale>0?Phase.DOBLE_SUPREME_RIGHT_CHARGE:Phase.DOBLE_SUPREME_LEFT_CHARGE;case CERO_DOBLE->scale>0?Phase.DOBLE_SUPREME_RIGHT_SWEEP:Phase.DOBLE_SUPREME_LEFT_SWEEP;default->null;};
            case DOBLE_INCOMPLETE,DOBLE_REBIRTH->!Float.isFinite(scale)||scale==0?null:switch(effect){
                case CERO_CHARGE->Math.abs(scale)!=1?null:origin==MagicNetwork.VisualOrigin.DOBLE_INCOMPLETE?(scale>0?Phase.DOBLE_INCOMPLETE_RIGHT_CHARGE:Phase.DOBLE_INCOMPLETE_LEFT_CHARGE):(scale>0?Phase.DOBLE_PRIMAL_RIGHT_CHARGE:Phase.DOBLE_PRIMAL_LEFT_CHARGE);
                case CERO_DOBLE->origin==MagicNetwork.VisualOrigin.DOBLE_INCOMPLETE?(scale>0?Phase.DOBLE_INCOMPLETE_RIGHT_SWEEP:Phase.DOBLE_INCOMPLETE_LEFT_SWEEP):(scale>0?Phase.DOBLE_PRIMAL_RIGHT_SWEEP:Phase.DOBLE_PRIMAL_LEFT_SWEEP);
                default->null;};
            case GRAN_SUPREME->switch(effect){case GRAN_CHARGE->Float.isFinite(scale)&&scale>=0&&scale<=1?Phase.GRAN_SUPREME_CHARGE:null;case GRAN_CERO->Float.isFinite(scale)&&scale>0?Phase.GRAN_SUPREME_RELEASE:null;default->null;};
            case GRAN_INCOMPLETE,GRAN_REBIRTH->switch(effect){
                case GRAN_CHARGE->Float.isFinite(scale)&&scale>=0&&scale<=1?(origin==MagicNetwork.VisualOrigin.GRAN_INCOMPLETE?Phase.GRAN_INCOMPLETE_CHARGE:Phase.GRAN_PRIMAL_CHARGE):null;
                case GRAN_CERO->Float.isFinite(scale)&&scale>0?(origin==MagicNetwork.VisualOrigin.GRAN_INCOMPLETE?Phase.GRAN_INCOMPLETE_RELEASE:Phase.GRAN_PRIMAL_RELEASE):null;
                default->null;};
            case HORN_CERO->!Float.isFinite(scale)||scale>=0?null:switch(effect){case VASTO_CERO_CHARGE->Phase.HORN_CERO_CHARGE;case VASTO_CERO->Phase.HORN_CERO_RELEASE;default->null;};
            case CERO_OSCURAS->!Float.isFinite(scale)||scale>=0?null:switch(effect){case VASTO_CERO_CHARGE->Phase.OSCURAS_CHARGE;case VASTO_CERO->Phase.OSCURAS_RELEASE;default->null;};
            case BALA_STORM->effect==MagicNetwork.Effect.BALA&&Float.isFinite(scale)&&scale>0?Phase.BALA_STORM_FLIGHT:null;
            case BALA_INCOMPLETE,BALA_REBIRTH->effect==MagicNetwork.Effect.BALA&&Float.isFinite(scale)&&scale>0?(origin==MagicNetwork.VisualOrigin.BALA_INCOMPLETE?Phase.BALA_INCOMPLETE_FLIGHT:Phase.BALA_REBIRTH_FLIGHT):null;
            case CERO->effect==MagicNetwork.Effect.CERO_CHARGE&&scale==0?Phase.CERO_CHARGE:null;
            case CERO_DOBLE->effect!=MagicNetwork.Effect.CERO_CHARGE?null:scale>0?Phase.DOBLE_CHARGE_ORANGE:scale<0?Phase.DOBLE_CHARGE_RED:Phase.DOBLE_CHARGE;
            case SPIRIT_CHARGE->effect==MagicNetwork.Effect.SPIRIT_ORB?Phase.SPIRIT_CHARGE:null;
            case SPIRIT_FLIGHT->effect==MagicNetwork.Effect.SPIRIT_ORB?Phase.SPIRIT_FLIGHT:null;
            case TORNADO->effect==MagicNetwork.Effect.WIND_FUNNEL&&Float.isFinite(scale)&&scale>0?Phase.TORNADO_TRAVEL:null;
            case TRI_TORNADO->effect==MagicNetwork.Effect.WIND_FUNNEL&&Float.isFinite(scale)&&scale>0?Phase.TRI_TORNADO_TRAVEL:null;
            case MEGA_TORNADO->effect==MagicNetwork.Effect.WIND_FUNNEL&&Float.isFinite(scale)&&scale>0?Phase.MEGA_TORNADO_TRAVEL:null;
            case COLLAPSE_AFTERMATH->effect==MagicNetwork.Effect.WIND_FUNNEL&&Float.isFinite(scale)&&scale>0?Phase.COLLAPSE_FUNNEL:null;
            case AIR_WALK->effect==MagicNetwork.Effect.WIND_STEP&&Float.isFinite(scale)&&scale>0?Phase.AIR_WALK_RING:null;
            case WIND_STEP->effect==MagicNetwork.Effect.WIND_STEP&&Float.isFinite(scale)&&scale>0?Phase.WIND_STEP_RING:null;
            case AIR_FIST_CONTACT->effect==MagicNetwork.Effect.WIND_GUST&&Float.isFinite(scale)&&scale>0?Phase.AIR_FIST_IMPACT:null;
            case AIR_BARRIER_CONTACT->effect==MagicNetwork.Effect.WIND_GUST&&Float.isFinite(scale)&&scale>0?Phase.AIR_BARRIER_IMPACT:null;
            case ATMOSPHERIC_COLLAPSE->effect!=MagicNetwork.Effect.WIND_PRESSURE_SPHERE||!Float.isFinite(scale)||scale==0?null:scale<0?Phase.COLLAPSE_CHARGE:Phase.COLLAPSE_BURST;
            case COLLAPSE_ECHO->effect==MagicNetwork.Effect.WIND_PRESSURE_SPHERE&&Float.isFinite(scale)&&scale>0?Phase.COLLAPSE_ECHO:null;
            case TEMPEST_SECONDARY->effect==MagicNetwork.Effect.WIND_PRESSURE_SPHERE&&Float.isFinite(scale)&&scale>0?Phase.TEMPEST_SECONDARY:null;
            case SOUNDWAVE_DISRUPTION->effect==MagicNetwork.Effect.WIND_PRESSURE_SPHERE&&Float.isFinite(scale)&&scale>0?Phase.SOUNDWAVE_PULSE:null;
            case JET_STREAM_TRAIL->effect==MagicNetwork.Effect.WIND_STEP&&Float.isFinite(scale)&&scale>0?Phase.JET_STREAM_TRAIL:null;
            case SPATIAL_FOLD->effect==MagicNetwork.Effect.SPATIAL_FOLD&&scale==1?Phase.SPATIAL_FOLD_APERTURES:null;
            case RIFT_GATE_ARRIVAL->effect==MagicNetwork.Effect.SPATIAL_FOLD&&scale==1?Phase.RIFT_GATE_ARRIVAL:null;
            case RIFT_GATE_OPEN->effect==MagicNetwork.Effect.SPATIAL_GATE&&scale==1?Phase.RIFT_GATE_OPEN:null;
            case STEAM_SPLIT,STEAM_SPLIT_OPPOSITE,STEAM_SPLIT_CROSS_A,STEAM_SPLIT_CROSS_B->effect==MagicNetwork.Effect.STEAM&&scale==0?switch(origin){case STEAM_SPLIT->Phase.STEAM_SPLIT_STREAM;case STEAM_SPLIT_OPPOSITE->Phase.STEAM_SPLIT_OPPOSITE;case STEAM_SPLIT_CROSS_A->Phase.STEAM_SPLIT_CROSS_A;case STEAM_SPLIT_CROSS_B->Phase.STEAM_SPLIT_CROSS_B;default->null;}:null;
            case PRESSURE_RELEASE->effect!=MagicNetwork.Effect.STEAM_PRESSURE||!Float.isFinite(scale)||scale==0?null:scale<0?Phase.PRESSURE_CONTRACTION:Phase.PRESSURE_EXPANSION;
            case OCEAN_GATHER,OCEAN_COMPRESS,OCEAN_RELEASE,OCEAN_AFTERMATH->oceanPhase(effect,scale,origin);
            case OCEAN_CLOUD,OCEAN_VAPOR_CLOUD->effect==MagicNetwork.Effect.STEAM_CLOUD&&Float.isFinite(scale)&&scale>=0?(origin==MagicNetwork.VisualOrigin.OCEAN_VAPOR_CLOUD?Phase.OCEAN_VAPOR_AFTER_CLOUD:Phase.OCEAN_AFTER_CLOUD):null;
            case TIDAL_WAVE_ORDINARY->effect==MagicNetwork.Effect.TIDAL_WALL&&Float.isFinite(scale)&&scale>0?Phase.TIDAL_WAVE_ORDINARY:null;
            case TIDAL_WAVE_LIQUID->effect==MagicNetwork.Effect.TIDAL_WALL&&Float.isFinite(scale)&&scale>0?Phase.TIDAL_WAVE_LIQUID:null;
            case TIDAL_WAVE_VAPOR->effect==MagicNetwork.Effect.TIDAL_WALL&&Float.isFinite(scale)&&scale>0?Phase.TIDAL_WAVE_VAPOR:null;
            case WATERLUNG_TRAIL->effect==MagicNetwork.Effect.WATER_DRAW&&Float.isFinite(scale)&&scale>0?Phase.WATERLUNG_TRAIL:null;
            case OCEAN_PATH_DRAW->effect==MagicNetwork.Effect.WATER_DRAW&&Float.isFinite(scale)&&scale>0?Phase.OCEAN_PATH_DRAW:null;
            case OCEAN_PATH_LIQUID->effect==MagicNetwork.Effect.OCEANIC_PATH&&Float.isFinite(scale)&&scale>0?Phase.OCEAN_PATH_LIQUID:null;
            case OCEAN_PATH_VAPOR->effect==MagicNetwork.Effect.OCEANIC_PATH&&Float.isFinite(scale)&&scale>0?Phase.OCEAN_PATH_VAPOR:null;
            case WATER_PILLAR_SECONDARY->effect==MagicNetwork.Effect.WATER_DRAW&&Float.isFinite(scale)&&scale>0?Phase.WATER_PILLAR_SECONDARY:null;
            case WATER_PILLAR_CLOUD->effect==MagicNetwork.Effect.STEAM_CLOUD&&Float.isFinite(scale)&&scale>0?Phase.WATER_PILLAR_CLOUD:null;
            case FIREBALL_BLACK_CHARGE->effect==MagicNetwork.Effect.BLACK_BURN&&scale==-.85f?Phase.FIREBALL_BLACK_CHARGE:null;
            case FIREBALL_IMPACT->effect==MagicNetwork.Effect.ELEMENTAL_BURST&&Float.isFinite(scale)&&scale!=0?(scale<0?Phase.BLACK_FIREBALL_IMPACT:Phase.FIREBALL_IMPACT):null;
            case ROCK_THROW_IMPACT->effect==MagicNetwork.Effect.EARTH_BURST&&Float.isFinite(scale)&&scale>0?Phase.ROCK_THROW_IMPACT:null;
            case LAVA_THROW_IMPACT->effect==MagicNetwork.Effect.ELEMENTAL_BURST&&Float.isFinite(scale)&&scale!=0?Phase.LAVA_THROW_IMPACT:null;
            case EARTH_CARVE_OPEN->effect==MagicNetwork.Effect.EARTH_BURST&&Float.isFinite(scale)&&scale>0?Phase.EARTH_CARVE_OPEN:null;
            case LAVA_CARVE_OPEN->effect==MagicNetwork.Effect.ELEMENTAL_BURST&&Float.isFinite(scale)&&scale>0?Phase.LAVA_CARVE_OPEN:null;
            case EARTH_PRISON_OPEN->effect==MagicNetwork.Effect.EARTH_BURST&&Float.isFinite(scale)&&scale>0?Phase.EARTH_PRISON_OPEN:null;
            case LAVA_PRISON_OPEN->effect==MagicNetwork.Effect.ELEMENTAL_BURST&&Float.isFinite(scale)&&scale>0?Phase.LAVA_PRISON_OPEN:null;
            case LAVA_FLOOR_OPEN->effect==MagicNetwork.Effect.ELEMENTAL_BURST&&Float.isFinite(scale)&&scale>0?Phase.LAVA_FLOOR_OPEN:null;
            case VOLCANIC_FLOOR_OPEN->effect==MagicNetwork.Effect.EARTH_BURST&&Float.isFinite(scale)&&scale>0?Phase.VOLCANIC_FLOOR_OPEN:null;
            case LAVA_THROW_CHARGE->effect==MagicNetwork.Effect.ELEMENTAL_ORB&&scale==3?Phase.LAVA_THROW_CHARGE:null;
            case LAVA_THROW_TRAVEL->effect==MagicNetwork.Effect.ELEMENTAL_ORB&&scale==3?Phase.LAVA_THROW_TRAVEL:null;
            case NOVA_CHARGE->effect==MagicNetwork.Effect.ELEMENTAL_ORB&&Math.abs(scale)==4?(scale<0?Phase.NOVA_BLACK_CHARGE:Phase.NOVA_CHARGE):null;
            case NOVA_FLIGHT->effect==MagicNetwork.Effect.ELEMENTAL_ORB&&Math.abs(scale)==4?(scale<0?Phase.NOVA_BLACK_FLIGHT:Phase.NOVA_FLIGHT):null;
            case NOVA_IMPACT->effect==MagicNetwork.Effect.ELEMENTAL_BURST&&Float.isFinite(scale)&&scale!=0?(scale<0?Phase.NOVA_BLACK_IMPACT:Phase.NOVA_IMPACT):null;
            case NOVA_RING->effect==MagicNetwork.Effect.NOVA_RING&&Float.isFinite(scale)&&scale!=0?(scale<0?Phase.NOVA_BLACK_RING:Phase.NOVA_AWAKENED_RING):null;
            case HR_ABSOLUTE->!Float.isFinite(scale)||scale<=0?null:switch(effect){
                case HR_PRESSURE->Phase.HR_SSS_PRESSURE_RELEASE;
                case HR_STEP->Phase.HR_SSS_STEP_RELEASE;
                case HR_BRACE->Phase.HR_SSS_BRACE_RELEASE;
                case HR_SHOCKWAVE->Phase.HR_SSS_SKYBREAK_RELEASE;
                case HR_RISING->Phase.HR_SSS_RISING_RELEASE;
                case HR_CANNON->Phase.HR_SSS_CANNON_RELEASE;
                case HR_COUNTER->Phase.HR_SSS_COUNTER_RELEASE;
                case HR_FLASH->Phase.HR_SSS_FLASH_RELEASE;
                case HR_METEOR_DIVE->Phase.HR_SSS_METEOR_DIVE;
                case HR_METEOR_IMPACT->Phase.HR_SSS_METEOR_LANDING;
                case HR_WALL->Phase.HR_SSS_WALL_RELEASE;
                case HR_RUPTURE->Phase.HR_SSS_RUPTURE_RELEASE;
                case HR_LIMIT->phase(effect,scale);
                default->null;
            };
            case SPEED_BARRAGE_COATING->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_BARRAGE_COATING:null;
            case SPEED_BARRAGE_CONTACT->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_BARRAGE_CONTACT:null;
            case SPEED_DODGE_TRAIL->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_DODGE_TRAIL:null;
            case SPEED_THROW_FLIGHT->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_THROW_FLIGHT:null;
            case SPEED_VORTEX_CURRENT->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_VORTEX_CURRENT:null;
            case SPEED_FLASH_AURA->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_FLASH_AURA:null;
            case SPEED_TORNADO_CIRCUIT->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_TORNADO_CIRCUIT:null;
            case SPEED_TORNADO_FUNNEL->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_TORNADO_FUNNEL:null;
            case SPEED_MASS_CIRCUIT->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_MASS_CIRCUIT:null;
            case SPEED_MASS_RETURN->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_MASS_RETURN:null;
            case SPEED_MASS_CONTACT->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_MASS_CONTACT:null;
            case SPEED_GOD_AURA->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_GOD_AURA:null;
            case SPEED_GOD_TRAIL->effect==MagicNetwork.Effect.SPEEDSTER_ARC&&Float.isFinite(scale)&&scale>=1&&scale<=9&&scale==(int)scale?Phase.SPEED_GOD_TRAIL:null;
            case NONE->null;
        };
    }
    static Phase oceanPhase(MagicNetwork.Effect effect,float scale,MagicNetwork.VisualOrigin origin){
        if(!Float.isFinite(scale))return null;
        if(origin==MagicNetwork.VisualOrigin.OCEAN_AFTERMATH)return effect==MagicNetwork.Effect.OCEAN_COLLAPSE_WATER&&scale<=0?Phase.OCEAN_LIQUID_AFTERMATH:null;
        if(scale==0)return null;
        if(effect==MagicNetwork.Effect.OCEAN_COLLAPSE_VAPOR&&scale<0)return null;
        if(effect!=MagicNetwork.Effect.OCEAN_COLLAPSE_WATER&&effect!=MagicNetwork.Effect.OCEAN_COLLAPSE_VAPOR)return null;
        boolean vapor=effect==MagicNetwork.Effect.OCEAN_COLLAPSE_VAPOR;
        return switch(origin){
            case OCEAN_GATHER->vapor?Phase.OCEAN_VAPOR_GATHER:scale<0?Phase.OCEAN_LIQUID_GATHER:Phase.OCEAN_ORDINARY_GATHER;
            case OCEAN_COMPRESS->vapor?Phase.OCEAN_VAPOR_COMPRESS:scale<0?Phase.OCEAN_LIQUID_COMPRESS:Phase.OCEAN_ORDINARY_COMPRESS;
            case OCEAN_RELEASE->vapor?Phase.OCEAN_VAPOR_RELEASE:scale<0?Phase.OCEAN_LIQUID_RELEASE:Phase.OCEAN_ORDINARY_RELEASE;
            default->null;
        };
    }
    static MagicNetwork.VisualOrigin origin(Phase phase){
        if(heavenlySupreme(phase))return MagicNetwork.VisualOrigin.HR_ABSOLUTE;
        return switch(phase){
            case SPEED_BARRAGE_COATING->MagicNetwork.VisualOrigin.SPEED_BARRAGE_COATING;
            case SPEED_BARRAGE_CONTACT->MagicNetwork.VisualOrigin.SPEED_BARRAGE_CONTACT;
            case SPEED_DODGE_TRAIL->MagicNetwork.VisualOrigin.SPEED_DODGE_TRAIL;
            case SPEED_THROW_FLIGHT->MagicNetwork.VisualOrigin.SPEED_THROW_FLIGHT;
            case SPEED_VORTEX_CURRENT->MagicNetwork.VisualOrigin.SPEED_VORTEX_CURRENT;
            case SPEED_FLASH_AURA->MagicNetwork.VisualOrigin.SPEED_FLASH_AURA;
            case SPEED_TORNADO_CIRCUIT->MagicNetwork.VisualOrigin.SPEED_TORNADO_CIRCUIT;
            case SPEED_TORNADO_FUNNEL->MagicNetwork.VisualOrigin.SPEED_TORNADO_FUNNEL;
            case SPEED_MASS_CIRCUIT->MagicNetwork.VisualOrigin.SPEED_MASS_CIRCUIT;
            case SPEED_MASS_RETURN->MagicNetwork.VisualOrigin.SPEED_MASS_RETURN;
            case SPEED_MASS_CONTACT->MagicNetwork.VisualOrigin.SPEED_MASS_CONTACT;
            case SPEED_GOD_AURA->MagicNetwork.VisualOrigin.SPEED_GOD_AURA;
            case SPEED_GOD_TRAIL->MagicNetwork.VisualOrigin.SPEED_GOD_TRAIL;
            case KAME_CHARGE,KAME_RELEASE,KAME_SWEEP->MagicNetwork.VisualOrigin.KAMEHAMEHA;
            case QUICK_KAME_CHARGE,QUICK_KAME_RELEASE,QUICK_KAME_CHANNEL->MagicNetwork.VisualOrigin.KAMEHAMEHA_QUICK;
            case DISC_CHARGE,DISC_FLIGHT->MagicNetwork.VisualOrigin.DESTRUCTO_DISC;
            case QUICK_DISC_CHARGE,QUICK_DISC_FLIGHT->MagicNetwork.VisualOrigin.DESTRUCTO_DISC_QUICK;
            case HIERRO_PLATE_ORDINARY->MagicNetwork.VisualOrigin.HIERRO_PLATE_ORDINARY;
            case HIERRO_PLATE_INCOMPLETE->MagicNetwork.VisualOrigin.HIERRO_PLATE_INCOMPLETE;
            case HIERRO_PLATE_PRIMAL->MagicNetwork.VisualOrigin.HIERRO_PLATE_REBIRTH;
            case HIERRO_PLATE_SUPREME->MagicNetwork.VisualOrigin.HIERRO_PLATE_SUPREME;
            case CAJA_SUPREME_BIND->MagicNetwork.VisualOrigin.CAJA_SUPREME;
            case GARGANTA_APERTURE_OPEN->MagicNetwork.VisualOrigin.GARGANTA_OPEN;
            case GARGANTA_APERTURE_STABLE->MagicNetwork.VisualOrigin.GARGANTA_STABLE;
            case GARGANTA_APERTURE_CLOSE->MagicNetwork.VisualOrigin.GARGANTA_CLOSE;
            case RUPTURE_OPEN->MagicNetwork.VisualOrigin.RUPTURE_OPEN;
            case RUPTURE_STABLE->MagicNetwork.VisualOrigin.RUPTURE_STABLE;
            case RUPTURE_CLOSE->MagicNetwork.VisualOrigin.RUPTURE_CLOSE;
            case POINT_BLANK_INCOMPLETE_BEAM->MagicNetwork.VisualOrigin.POINT_BLANK_INCOMPLETE;
            case POINT_BLANK_PRIMAL_BEAM->MagicNetwork.VisualOrigin.POINT_BLANK_REBIRTH;
            case POINT_BLANK_SUPREME_BEAM->MagicNetwork.VisualOrigin.POINT_BLANK_SUPREME;
            case DOBLE_INCOMPLETE_RIGHT_CHARGE,DOBLE_INCOMPLETE_LEFT_CHARGE,DOBLE_INCOMPLETE_RIGHT_SWEEP,DOBLE_INCOMPLETE_LEFT_SWEEP->MagicNetwork.VisualOrigin.DOBLE_INCOMPLETE;
            case DOBLE_PRIMAL_RIGHT_CHARGE,DOBLE_PRIMAL_LEFT_CHARGE,DOBLE_PRIMAL_RIGHT_SWEEP,DOBLE_PRIMAL_LEFT_SWEEP->MagicNetwork.VisualOrigin.DOBLE_REBIRTH;
            case GRAN_INCOMPLETE_CHARGE,GRAN_INCOMPLETE_RELEASE->MagicNetwork.VisualOrigin.GRAN_INCOMPLETE;
            case GRAN_PRIMAL_CHARGE,GRAN_PRIMAL_RELEASE->MagicNetwork.VisualOrigin.GRAN_REBIRTH;
            case GRAN_SUPREME_CHARGE,GRAN_SUPREME_RELEASE->MagicNetwork.VisualOrigin.GRAN_SUPREME;
            case DOBLE_SUPREME_RIGHT_CHARGE,DOBLE_SUPREME_LEFT_CHARGE,DOBLE_SUPREME_RIGHT_SWEEP,DOBLE_SUPREME_LEFT_SWEEP->MagicNetwork.VisualOrigin.DOBLE_SUPREME;
            case BALA_INCOMPLETE_FLIGHT->MagicNetwork.VisualOrigin.BALA_INCOMPLETE;
            case BALA_REBIRTH_FLIGHT->MagicNetwork.VisualOrigin.BALA_REBIRTH;
            case BALA_STORM_FLIGHT->MagicNetwork.VisualOrigin.BALA_STORM;
            case HORN_CERO_CHARGE,HORN_CERO_RELEASE->MagicNetwork.VisualOrigin.HORN_CERO;
            case OSCURAS_CHARGE,OSCURAS_RELEASE->MagicNetwork.VisualOrigin.CERO_OSCURAS;
            case CERO_CHARGE->MagicNetwork.VisualOrigin.CERO;
            case DOBLE_CHARGE,DOBLE_CHARGE_ORANGE,DOBLE_CHARGE_RED->MagicNetwork.VisualOrigin.CERO_DOBLE;
            case SPIRIT_CHARGE->MagicNetwork.VisualOrigin.SPIRIT_CHARGE;
            case SPIRIT_FLIGHT->MagicNetwork.VisualOrigin.SPIRIT_FLIGHT;
            case TORNADO_TRAVEL->MagicNetwork.VisualOrigin.TORNADO;
            case TRI_TORNADO_TRAVEL->MagicNetwork.VisualOrigin.TRI_TORNADO;
            case MEGA_TORNADO_TRAVEL->MagicNetwork.VisualOrigin.MEGA_TORNADO;
            case COLLAPSE_FUNNEL->MagicNetwork.VisualOrigin.COLLAPSE_AFTERMATH;
            case AIR_WALK_RING->MagicNetwork.VisualOrigin.AIR_WALK;
            case WIND_STEP_RING->MagicNetwork.VisualOrigin.WIND_STEP;
            case AIR_FIST_IMPACT->MagicNetwork.VisualOrigin.AIR_FIST_CONTACT;
            case AIR_BARRIER_IMPACT->MagicNetwork.VisualOrigin.AIR_BARRIER_CONTACT;
            case COLLAPSE_CHARGE,COLLAPSE_BURST->MagicNetwork.VisualOrigin.ATMOSPHERIC_COLLAPSE;
            case COLLAPSE_ECHO->MagicNetwork.VisualOrigin.COLLAPSE_ECHO;
            case TEMPEST_SECONDARY->MagicNetwork.VisualOrigin.TEMPEST_SECONDARY;
            case SOUNDWAVE_PULSE->MagicNetwork.VisualOrigin.SOUNDWAVE_DISRUPTION;
            case JET_STREAM_TRAIL->MagicNetwork.VisualOrigin.JET_STREAM_TRAIL;
            case SPATIAL_FOLD_APERTURES->MagicNetwork.VisualOrigin.SPATIAL_FOLD;
            case RIFT_GATE_ARRIVAL->MagicNetwork.VisualOrigin.RIFT_GATE_ARRIVAL;
            case RIFT_GATE_OPEN->MagicNetwork.VisualOrigin.RIFT_GATE_OPEN;
            case STEAM_SPLIT_STREAM->MagicNetwork.VisualOrigin.STEAM_SPLIT;
            case STEAM_SPLIT_OPPOSITE->MagicNetwork.VisualOrigin.STEAM_SPLIT_OPPOSITE;
            case STEAM_SPLIT_CROSS_A->MagicNetwork.VisualOrigin.STEAM_SPLIT_CROSS_A;
            case STEAM_SPLIT_CROSS_B->MagicNetwork.VisualOrigin.STEAM_SPLIT_CROSS_B;
            case TIDAL_WAVE_ORDINARY->MagicNetwork.VisualOrigin.TIDAL_WAVE_ORDINARY;
            case TIDAL_WAVE_LIQUID->MagicNetwork.VisualOrigin.TIDAL_WAVE_LIQUID;
            case TIDAL_WAVE_VAPOR->MagicNetwork.VisualOrigin.TIDAL_WAVE_VAPOR;
            case WATERLUNG_TRAIL->MagicNetwork.VisualOrigin.WATERLUNG_TRAIL;
            case OCEAN_PATH_DRAW->MagicNetwork.VisualOrigin.OCEAN_PATH_DRAW;
            case OCEAN_PATH_LIQUID->MagicNetwork.VisualOrigin.OCEAN_PATH_LIQUID;
            case OCEAN_PATH_VAPOR->MagicNetwork.VisualOrigin.OCEAN_PATH_VAPOR;
            case WATER_PILLAR_SECONDARY->MagicNetwork.VisualOrigin.WATER_PILLAR_SECONDARY;
            case WATER_PILLAR_CLOUD->MagicNetwork.VisualOrigin.WATER_PILLAR_CLOUD;
            case FIREBALL_BLACK_CHARGE->MagicNetwork.VisualOrigin.FIREBALL_BLACK_CHARGE;
            case FIREBALL_IMPACT,BLACK_FIREBALL_IMPACT->MagicNetwork.VisualOrigin.FIREBALL_IMPACT;
            case ROCK_THROW_IMPACT->MagicNetwork.VisualOrigin.ROCK_THROW_IMPACT;
            case LAVA_THROW_IMPACT->MagicNetwork.VisualOrigin.LAVA_THROW_IMPACT;
            case EARTH_CARVE_OPEN->MagicNetwork.VisualOrigin.EARTH_CARVE_OPEN;
            case LAVA_CARVE_OPEN->MagicNetwork.VisualOrigin.LAVA_CARVE_OPEN;
            case EARTH_PRISON_OPEN->MagicNetwork.VisualOrigin.EARTH_PRISON_OPEN;
            case LAVA_PRISON_OPEN->MagicNetwork.VisualOrigin.LAVA_PRISON_OPEN;
            case LAVA_FLOOR_OPEN->MagicNetwork.VisualOrigin.LAVA_FLOOR_OPEN;
            case VOLCANIC_FLOOR_OPEN->MagicNetwork.VisualOrigin.VOLCANIC_FLOOR_OPEN;
            case LAVA_THROW_CHARGE->MagicNetwork.VisualOrigin.LAVA_THROW_CHARGE;
            case LAVA_THROW_TRAVEL->MagicNetwork.VisualOrigin.LAVA_THROW_TRAVEL;
            case NOVA_CHARGE,NOVA_BLACK_CHARGE->MagicNetwork.VisualOrigin.NOVA_CHARGE;
            case NOVA_FLIGHT,NOVA_BLACK_FLIGHT->MagicNetwork.VisualOrigin.NOVA_FLIGHT;
            case NOVA_IMPACT,NOVA_BLACK_IMPACT->MagicNetwork.VisualOrigin.NOVA_IMPACT;
            case NOVA_AWAKENED_RING,NOVA_BLACK_RING->MagicNetwork.VisualOrigin.NOVA_RING;
            case PRESSURE_CONTRACTION,PRESSURE_EXPANSION->MagicNetwork.VisualOrigin.PRESSURE_RELEASE;
            case OCEAN_ORDINARY_GATHER,OCEAN_LIQUID_GATHER,OCEAN_VAPOR_GATHER->MagicNetwork.VisualOrigin.OCEAN_GATHER;
            case OCEAN_ORDINARY_COMPRESS,OCEAN_LIQUID_COMPRESS,OCEAN_VAPOR_COMPRESS->MagicNetwork.VisualOrigin.OCEAN_COMPRESS;
            case OCEAN_ORDINARY_RELEASE,OCEAN_LIQUID_RELEASE,OCEAN_VAPOR_RELEASE->MagicNetwork.VisualOrigin.OCEAN_RELEASE;
            case OCEAN_LIQUID_AFTERMATH->MagicNetwork.VisualOrigin.OCEAN_AFTERMATH;
            case OCEAN_AFTER_CLOUD->MagicNetwork.VisualOrigin.OCEAN_CLOUD;
            case OCEAN_VAPOR_AFTER_CLOUD->MagicNetwork.VisualOrigin.OCEAN_VAPOR_CLOUD;
            default->MagicNetwork.VisualOrigin.NONE;
        };
    }
    /** Authored layer time follows explicit normalized progress when supplied; original renderer time is unchanged. */
    public static double authoredAge(MagicNetwork.Visual visual,Phase phase,double originalAge){
        if(phase==Phase.HEIAN_SHRINE_FORM||phase==Phase.HEIAN_SHRINE_OPEN_FORM||phase==Phase.HEIAN_SHRINE_END){
            double stage=visual.end().y-visual.start().y;
            return platformAge(originalAge,stage<0?-stage:dev.maxmod.ShrineVisualStage.formationDuration(stage),phase.duration);
        }
        if((phase==Phase.OCEAN_PATH_LIQUID||phase==Phase.OCEAN_PATH_VAPOR)&&taggedPhase(visual.effect(),visual.scale(),visual.origin())==phase)
            return platformAge(originalAge,visual.end().y-visual.start().y,phase.duration);
        return authoredAge(visual.effect(),visual.scale(),visual.origin(),visual.studioProgress(),phase,originalAge);
    }
    static double platformAge(double age,double lifetime,int authoredDuration){
        return !Double.isFinite(lifetime)||lifetime<=0?age:Math.clamp(age/lifetime,0,1)*authoredDuration;
    }
    static double authoredAge(MagicNetwork.Effect effect,float scale,MagicNetwork.VisualOrigin origin,float progress,Phase phase,double originalAge){
        float normalized=MagicNetwork.VisualOrigin.sanitizeProgress(progress);
        if(phase==Phase.MEGA_TORNADO_CHARGE&&effect==MagicNetwork.Effect.MEGA_WIND_CHARGE&&Float.isFinite(scale)&&scale>=0&&scale<=1)
            return Math.min(Math.nextDown((double)phase.duration),scale*(double)phase.duration);
        if(phase!=null&&normalized>=0&&(origin!=MagicNetwork.VisualOrigin.NONE&&taggedPhase(effect,scale,origin)==phase||origin==MagicNetwork.VisualOrigin.NONE&&effect==MagicNetwork.Effect.FIREBALL_SHELL&&phase(effect,scale)==phase))
            return Math.min(Math.nextDown((double)phase.duration),normalized*(double)phase.duration);
        return originalAge;
    }
    static Phase phase(MagicNetwork.Effect effect, float scale) {
        switch (effect) {
            case HOLLOW_WARD,GATE_PORTAL -> {return null;}
            case KI_CHARGE,KI_BEAM,SWEEP_BEAM,DISK_CHARGE,KI_DISK,CERO_CHARGE,SPIRIT_ORB,WIND_FUNNEL,WIND_GUST,WIND_STEP,WIND_PRESSURE_SPHERE,SPATIAL_FOLD,SPATIAL_GATE,STEAM,STEAM_PRESSURE,STEAM_CLOUD,OCEAN_COLLAPSE_WATER,OCEAN_COLLAPSE_VAPOR,WATER_DRAW,OCEANIC_PATH,TIDAL_WALL,BLACK_BURN,ELEMENTAL_BURST,EARTH_BURST,ELEMENTAL_ORB,NOVA_RING,SPEEDSTER_ARC -> {return null;}
            case CHIDORI_CHARGE,QUINCY_BOW -> {return heldPhase(effect,scale);}
            case SPATIAL_ANCHOR -> {return scale==1?Phase.RIFT_ANCHOR_MARK:null;}
            case SPATIAL_SHEAR -> {return scale==1?Phase.SPATIAL_SHEAR_RELEASE:null;}
            case JET_STREAM_CURRENT -> {return !Float.isFinite(scale)||scale==0?null:scale<0?Phase.JET_STREAM_ADVANCED:Phase.JET_STREAM_STANDARD;}
            case WIND_UPDRAFT -> {return Float.isFinite(scale)&&scale>0?Phase.UPDRAFT_COLUMN:null;}
            case WIND_BARRIER -> {return !Float.isFinite(scale)||scale==0?null:scale<0?Phase.AIR_BARRIER_SHELL:Phase.AIR_BARRIER_FRONT;}
            case WIND_HEAD -> {return Float.isFinite(scale)&&scale<0?Phase.AIR_VORTEX_HEAD:null;}
            case MEGA_WIND_CHARGE -> {return Float.isFinite(scale)&&scale>=0&&scale<=1?Phase.MEGA_TORNADO_CHARGE:null;}
            case FIREBALL_SHELL -> {return !Float.isFinite(scale)||scale==0?null:scale<0?Phase.BLACK_FIREBALL_FLIGHT:Phase.FIREBALL_FLIGHT;}
            case GETSUGA_WAVE -> {return getsugaPhase(scale);}
            case QUINCY_ARROW -> {return scale==.65f?Phase.QUINCY_ARROW_LIGHT:scale==1.2f?Phase.QUINCY_ARROW_HEAVY:null;}
            case REVERSE_HEAL -> {return scale==-.7f?Phase.REVERSE_SELF:scale==.7f?Phase.REVERSE_LINK:scale==1.4f?Phase.REVERSE_PULSE:null;}
            case CERO -> {return scale==-6?Phase.CERO_POINT_BLANK:Phase.CERO_RELEASE;}
            case CERO_DOBLE -> {return scale==0?Phase.DOBLE_RELEASE:scale<0?Phase.DOBLE_RED:Phase.DOBLE_ORANGE;}
            case KAGUNE_MANIFEST -> {
                return scale < 0 ? null : scale >= 3 ? Phase.KAGUNE_DRAGON_EMERGE
                        : scale >= 2 ? Phase.KAGUNE_DRAGON_TRAVEL : Phase.KAGUNE_DRAGON_START;
            }
            case KAGUNE_GROUND -> {
                var variant=dev.maxmod.KaguneTechnique.visual(scale);
                if(variant!=null)return kagunePhase(variant);
                return scale > 0 ? Phase.KAGUNE_PILLAR : scale < -.6f ? Phase.KAGUNE_TUNNEL : Phase.KAGUNE_TRAP;
            }
            case REBIRTH_RITUAL -> { return scale < 0 ? Phase.SUDO_CHARGE : Phase.VASTO_RITUAL; }
            case REBIRTH_RISE -> { return scale < 0 ? Phase.SUDO_RISE : Phase.VASTO_RISE; }
            case VASTO_CERO_CHARGE -> {
                return scale == 0 ? null : scale < 0 ? Phase.SUDO_CERO_CHARGE : Phase.VASTO_CHARGE;
            }
            case VASTO_CERO -> { return scale < 0 ? Phase.SUDO_CERO_RELEASE : Phase.VASTO_RELEASE; }
            case REBIRTH_AURA -> { return scale<0?Phase.HOLLOW_MASK_AURA:scale==2?Phase.TRUE_VASTO_AURA:scale==3?Phase.TRUE_VASTO_CONVERGENCE:Phase.HOLLOW_PRIMAL_AURA; }
            case CAJA_BIND -> { return Phase.CAJA_HOLLOW_BIND; }
            case SONIDO -> {
                return switch (Math.round(scale)) {
                    case 2 -> Phase.SONIDO_MASK;
                    case 3 -> Phase.SONIDO_INCOMPLETE;
                    case 4 -> Phase.SONIDO_REBIRTH;
                    case 5 -> Phase.PHANTOM_SONIDO;
                    default -> Phase.SONIDO_STEP;
                };
            }
            case HOLLOW_PRESSURE -> {
                if (scale != Math.round(scale)) return null;
                return switch ((int) scale) {
                    case 0 -> Phase.HOLLOW_MASK_PRESSURE; case 1 -> Phase.HOLLOW_REIATSU_ENTRY;
                    case 2 -> Phase.HOLLOW_REIATSU_HEAVY; case 3 -> Phase.HOLLOW_REIATSU_STEP;
                    case 4 -> Phase.HOLLOW_REIATSU_GUARD; case 5 -> Phase.HOLLOW_REIATSU_CERO;
                    case 6 -> Phase.HOLLOW_REIATSU_GRAN; case 7 -> Phase.HOLLOW_REIATSU_LANDING;
                    case 8 -> Phase.BALA_HOLLOW_MUZZLE; case 9 -> Phase.BALA_HOLLOW_CONTACT;
                    case 10 -> Phase.PESQUISA_HOLLOW_SCAN; case 11 -> Phase.PESQUISA_INCOMPLETE_SCAN;
                    case 12 -> Phase.PESQUISA_PRIMAL_SCAN; case 13 -> Phase.CAJA_HOLLOW_RETURN;
                    case 14 -> Phase.POINT_BLANK_HOLLOW_CONTACT; case 15 -> Phase.CERO_HOLLOW_CONTACT;
                    case 16 -> Phase.GRAN_HOLLOW_CONTACT;
                    case 17 -> Phase.HIERRO_INCOMPLETE_FORM; case 18 -> Phase.HIERRO_PRIMAL_FORM;
                    case 19 -> Phase.HIERRO_INCOMPLETE_HIT; case 20 -> Phase.HIERRO_PRIMAL_HIT;
                    case 21 -> Phase.BALA_INCOMPLETE_MUZZLE;
                    case 22 -> Phase.BALA_PRIMAL_MUZZLE;
                    case 23 -> Phase.BALA_INCOMPLETE_CONTACT;
                    case 24 -> Phase.BALA_PRIMAL_CONTACT;
                    case 25 -> Phase.CERO_INCOMPLETE_CONTACT;
                    case 26 -> Phase.CERO_PRIMAL_CONTACT;
                    case 27 -> Phase.GRAN_INCOMPLETE_CONTACT;
                    case 28 -> Phase.GRAN_PRIMAL_CONTACT;
                    case 29 -> Phase.POINT_BLANK_INCOMPLETE;
                    case 30 -> Phase.POINT_BLANK_PRIMAL;
                    case 31 -> Phase.BALA_STORM_MUZZLE;case 32 -> Phase.BALA_STORM_CONTACT;case 33 -> Phase.SPIRITUAL_PERCEPTION;
                    case 34 -> Phase.ABSOLUTE_HIERRO_FORM;case 35 -> Phase.ABSOLUTE_HIERRO_HIT;case 36 -> Phase.ABSOLUTE_DEFLECT;case 37 -> Phase.OSCURAS_IMPACT;case 38 -> Phase.GRAN_SUPREME_CONTACT;case 39 -> Phase.POINT_BLANK_SUPREME_CONTACT;case 40 -> Phase.CAJA_SUPREME_RETURN;
                    case 41 -> Phase.INSTINCT_MELEE_STEP;case 42 -> Phase.INSTINCT_AIR_STEP;case 43 -> Phase.INSTINCT_STEP_MELEE;case 44 -> Phase.INSTINCT_FINISHER;case 45 -> Phase.INSTINCT_STEP_BALA;case 46 -> Phase.INSTINCT_STEP_CERO;case 47 -> Phase.INSTINCT_DOBLE_GRAN;case 48 -> Phase.INSTINCT_MELEE_CAST;
                    case 49 -> Phase.ABSOLUTE_IDLE;case 50 -> Phase.ABSOLUTE_STEP;case 51 -> Phase.ABSOLUTE_CAST;case 52 -> Phase.ABSOLUTE_MELEE;case 53 -> Phase.ABSOLUTE_RISE;case 54 -> Phase.BALA_STORM_RIGHT;case 55 -> Phase.BALA_STORM_LEFT;
                    default -> null;
                };
            }
            case HOLLOW_MELEE -> {
                int band = Math.round(Math.abs(scale));
                if (band < 1 || band > 15 || band % 4 == 0 || band != Math.abs(scale)) return null;
                boolean sword = (band & 4) != 0;
                return scale < 0 ? (sword ? Phase.HOLLOW_INCOMPLETE_SWORD : Phase.HOLLOW_INCOMPLETE_MELEE)
                        : (sword ? Phase.HOLLOW_PRIMAL_SWORD : Phase.HOLLOW_PRIMAL_MELEE);
            }
            case FUGA_CHARGE -> {return scale<0?Phase.FUGA_BLACK_CHARGE:Phase.FUGA_CHARGE;}
            case FUGA_ARROW -> {return scale<0?Phase.FUGA_BLACK_TRAVEL:Phase.FUGA_TRAVEL;}
            case FUGA_IMPACT -> {return scale<0?Phase.FUGA_BLACK_IMPACT:Phase.FUGA_IMPACT;}
            case HEIAN_RISE -> {return Phase.HEIAN_INCARNATION;}
            case HEIAN_AURA -> {return Phase.HEIAN_MANTLE;}
            case HEIAN_CLEAVE -> {return scale<0?Phase.HEIAN_CLEAVE_WEB:Phase.HEIAN_CLEAVE_CONTACT;}
            case HEIAN_SLASH -> {return scale<0?Phase.HEIAN_SLASH_HORIZONTAL:Phase.HEIAN_SLASH_VERTICAL;}
            case HEIAN_FURNACE_CHARGE -> {return scale<0?Phase.HEIAN_FUGA_BLACK_CHARGE:Phase.HEIAN_FUGA_CHARGE;}
            case HEIAN_FURNACE_SHOT -> {return scale<0?Phase.HEIAN_FUGA_BLACK_TRAVEL:Phase.HEIAN_FUGA_TRAVEL;}
            case HEIAN_FURNACE_IMPACT -> {return scale<0?Phase.HEIAN_FUGA_BLACK_IMPACT:Phase.HEIAN_FUGA_IMPACT;}
            case ZOLTRAAK_BOLT -> {return scale<0?Phase.ZOLTRAAK_CIRCLE:Phase.ZOLTRAAK_RELEASE;}
            case GOD_SPLIT -> {return scale>1.25f?Phase.GOD_SPLIT_ROSE:Phase.GOD_SPLIT_BASE;}
            case BLACK_KI_BEAM -> {return scale<0?Phase.BLACK_BEAM_BASE:Phase.BLACK_BEAM_ROSE;}
            case BLUE_ORB -> {float size=Math.abs(scale);return Math.abs(size-.68f)<.01f?Phase.BLUE_STATIONARY:Math.abs(size-4.2f)<.01f?Phase.BLUE_ORBIT:null;}
            case REVERSAL_WAVE -> {return scale==-5?null:scale<0?Phase.RED_MERGE:Phase.RED_RELEASE;}
            case HOLLOW_PURPLE_CHARGE -> {return scale==Spell.DIRECT_PURPLE_RADIUS?Phase.PURPLE_DIRECT_CHARGE:scale>Spell.HOLLOW_PURPLE_RADIUS?Phase.PURPLE_NUKE_CHARGE:Phase.PURPLE_COMBO_CHARGE;}
            case HOLLOW_PURPLE_IMPACT -> {return scale<0?Phase.PURPLE_DIRECT_IMPACT:scale>Spell.HOLLOW_PURPLE_RADIUS?Phase.PURPLE_NUKE_IMPACT:Phase.PURPLE_COMBO_IMPACT;}
            default -> {}
        }
        for(Phase p:Phase.values()){
            if(p==Phase.FIST_STARTUP||castOnly(p)||particleOnly(p)||heavenlySupreme(p)||effect!=p.effect)continue;
            if(effect!=MagicNetwork.Effect.DIVERGENT_HIT)return p;
            return scale==0?null:scale<0?Phase.FIST_CRIMSON:scale>=10?Phase.FIST_PENDING:scale<1?Phase.FIST_INITIAL:Phase.FIST_DELAYED;
        }
        return null;
    }
    /** Match the authoritative encoded form bands. Legacy unencoded effects keep their original renderer. */
    static Phase getsugaPhase(float profile){
        if(!Float.isFinite(profile)||profile<100)return null;
        boolean full=profile>=1000;
        float encoded=profile-(full?1000:0);
        int band=(int)(encoded/100);
        float radius=encoded-band*100;
        if(radius<=0||radius>=100)return null;
        return switch(band){
            case 1->full?Phase.FULL_GETSUGA_SHIKAI:Phase.GETSUGA_SHIKAI;
            case 2->full?Phase.FULL_GETSUGA_BANKAI:Phase.GETSUGA_BANKAI;
            case 3->full?Phase.FULL_GETSUGA_DANGAI:Phase.GETSUGA_DANGAI;
            default->null;
        };
    }
    public static Phase heldPhase(MagicNetwork.Effect effect,float scale){
        if(!Float.isFinite(scale)||scale==0)return null;
        return switch(effect){
            case CHIDORI_CHARGE->scale<0?Phase.CHIDORI_AWAKENED_HAND:Phase.CHIDORI_HAND;
            case QUINCY_BOW->Math.abs(scale)>=2?(scale<0?Phase.BOW_ASCENDED_BLUT_DRAW:Phase.BOW_ASCENDED_DRAW):(scale<0?Phase.BOW_BLUT_DRAW:Phase.BOW_DRAW);
            default->null;
        };
    }
    public static float heldProgress(MagicNetwork.Effect effect,float scale,float authoritative){
        if(Float.isFinite(authoritative)&&authoritative>=0&&authoritative<=1)return authoritative;
        return effect==MagicNetwork.Effect.QUINCY_BOW?Math.clamp(Math.abs(scale)-(Math.abs(scale)>=2?2:0)-.2f,0,1):Math.clamp((Math.abs(scale)-.16f)/.21f,0,1);
    }
    private static Path file(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/veilfx-move-visuals.properties");}
    private static synchronized void load(){
        if(loaded)return;loaded=true;
        var next=new EnumMap<Phase,Style>(Phase.class);var props=new Properties();
        try{
            if(!Files.exists(file()))return;
            if(Files.size(file())>65536)throw new IOException("Oversized visual profiles");
            try(var reader=Files.newBufferedReader(file())){props.load(reader);}
            for(Phase p:Phase.values()){
                String raw=props.getProperty(p.name());if(raw==null)continue;
                String[] values=raw.split(",",-1);if(values.length!=3&&values.length!=12)continue;
                try{
                    Impact impact=values.length==3?Impact.DEFAULT:new Impact(Double.parseDouble(values[3]),Double.parseDouble(values[4]),Double.parseDouble(values[5]),Double.parseDouble(values[6]),Double.parseDouble(values[7]),Integer.parseInt(values[8]),Double.parseDouble(values[9]),Integer.parseInt(values[10]),Double.parseDouble(values[11]));
                    next.put(p,new Style(Double.parseDouble(values[0]),Double.parseDouble(values[1]),Double.parseDouble(values[2]),impact));
                }
                catch(IllegalArgumentException ignored){}
            }
            saved=java.util.Map.copyOf(next);
        }catch(IOException|RuntimeException ex){LogUtils.getLogger().warn("VeilFX visual profiles could not load",ex);}
    }
    static Phase inheritedPhase(Phase phase){return switch(phase){case OCEAN_VAPOR_AFTER_CLOUD->Phase.OCEAN_AFTER_CLOUD;case STEAM_SPLIT_OPPOSITE,STEAM_SPLIT_CROSS_A,STEAM_SPLIT_CROSS_B->Phase.STEAM_SPLIT_STREAM;default->null;};}
    public static Style saved(Phase phase){var applied=VeilFxWorkspaceStore.entry(phase);if(applied!=null)return applied.style();load();var local=saved.get(phase);if(local!=null)return local;var parent=inheritedPhase(phase);return parent==null?Style.DEFAULT:saved(parent);}
    public static boolean save(Phase phase,Style style){
        if(!VeilFxClient.studioAllowed())return false;
        return VeilFxWorkspaceStore.save(java.util.Map.of(phase,new VeilFxWorkspaceStore.Entry(VeilFxPhaseProjects.load(phase),style)));
    }
    public static Style style(MagicNetwork.Visual v){
        Preview sample=preview;
        if(sample!=null&&v==sample.visual)return sample.style;
        // Saved customization is local single-player only; multiplayer preserves the server's ordinary appearance.
        if(Minecraft.getInstance().getSingleplayerServer()==null)return Style.DEFAULT;
        Phase phase=phase(v);return phase==null?Style.DEFAULT:saved(phase);
    }
    public static void sample(Phase phase,Style draft,float age){
        if(!VeilFxClient.studioAllowed()||phase==null){clear();return;}
        var p=Minecraft.getInstance().player;
        Vec3 facing=Vec3.directionFromRotation(0,p.getYRot());
        Vec3 feet=p.position();
        Vec3 start=phase.aura?feet:feet.add(0,p.getBbHeight()*.67,0).add(facing.scale(.72));
        Vec3 end=phase.aura?start.add(0,2.8,0):start.add(facing);
        float scale = phase.sampleScale;
        var kagune=phase.effect==MagicNetwork.Effect.KAGUNE_GROUND?dev.maxmod.KaguneTechnique.visual(scale):null;
        if(kagune!=null){
            start=feet.add(0,.95,0);
            end=start.add(facing.scale(kagune.slot()==0?kagune.variant().probe:5.0));
        }
        switch (phase) {
            case HOLLOW_REIATSU_ENTRY,HOLLOW_REIATSU_LANDING,ABSOLUTE_IDLE,ABSOLUTE_RISE -> {
                start = feet.add(0,.10,0);
                end = start.add(0,1,0);
            }
            case PESQUISA_HOLLOW_SCAN,PESQUISA_INCOMPLETE_SCAN,PESQUISA_PRIMAL_SCAN,SPIRITUAL_PERCEPTION -> {
                start = feet;
                end = start.add(0, phase == Phase.PESQUISA_HOLLOW_SCAN ? 27 : phase == Phase.PESQUISA_INCOMPLETE_SCAN ? 40.5 : phase==Phase.SPIRITUAL_PERCEPTION?67.5:54, 0);
            }
            case HIERRO_PLATE_ORDINARY,HIERRO_PLATE_INCOMPLETE,HIERRO_PLATE_PRIMAL,HIERRO_PLATE_SUPREME -> {start=feet;end=start.add(0,1,0);}
            case GARGANTA_APERTURE_OPEN,GARGANTA_APERTURE_STABLE,GARGANTA_APERTURE_CLOSE,RUPTURE_OPEN,RUPTURE_STABLE,RUPTURE_CLOSE -> {
                start=feet.add(facing.scale(3)).add(0,dev.maxmod.client.GargantaRenderer.portalCenterHeight(origin(phase).rupture()),0);end=start.subtract(facing);
            }
            case HIERRO_INCOMPLETE_FORM,HIERRO_PRIMAL_FORM,HIERRO_INCOMPLETE_HIT,HIERRO_PRIMAL_HIT,ABSOLUTE_HIERRO_FORM,ABSOLUTE_HIERRO_HIT,ABSOLUTE_DEFLECT -> {
                start = feet.add(0,.9,0);
                end = start.add(facing);
            }
            case HOLLOW_REIATSU_STEP,INSTINCT_MELEE_STEP,INSTINCT_AIR_STEP,ABSOLUTE_STEP -> { start = feet; end = feet.add(facing.scale(6)); }
            case CAJA_HOLLOW_BIND, CAJA_HOLLOW_RETURN,CAJA_SUPREME_BIND,CAJA_SUPREME_RETURN -> {
                start = feet.add(facing.scale(3));
                end = start.add(0,1.85,0);
            }
            case BALA_STORM_RIGHT,BALA_STORM_LEFT -> {start=dev.maxmod.HollowAnatomy.balaHand(p.getEyePosition(),p.getYRot(),facing,p.getScale(),phase==Phase.BALA_STORM_RIGHT);end=start.add(facing);}
            case HORN_CERO_CHARGE,HORN_CERO_RELEASE -> {start=dev.maxmod.HollowAnatomy.supremeFocus(p.getEyePosition(),p.getXRot(),p.getYRot(),p.getScale());end=start.add(facing.scale(phase==Phase.HORN_CERO_CHARGE?1:27));if(phase==Phase.HORN_CERO_CHARGE)scale=-Math.clamp(age/phase.duration,.02f,1);}
            case BALA_INCOMPLETE_MUZZLE,BALA_PRIMAL_MUZZLE,BALA_STORM_MUZZLE -> { start = start.add(facing.scale(.52)); end = start.add(facing); }
            case BALA_HOLLOW_CONTACT, POINT_BLANK_HOLLOW_CONTACT, CERO_HOLLOW_CONTACT, GRAN_HOLLOW_CONTACT,
                    BALA_INCOMPLETE_CONTACT,BALA_PRIMAL_CONTACT,BALA_STORM_CONTACT,OSCURAS_IMPACT,CERO_INCOMPLETE_CONTACT,CERO_PRIMAL_CONTACT,
                    GRAN_INCOMPLETE_CONTACT,GRAN_PRIMAL_CONTACT,GRAN_SUPREME_CONTACT,POINT_BLANK_INCOMPLETE,POINT_BLANK_PRIMAL,POINT_BLANK_SUPREME_CONTACT -> {
                start = start.add(facing.scale(2.5));
                end = start.add(facing);
            }
            case KAGUNE_DRAGON_START, KAGUNE_DRAGON_TRAVEL, KAGUNE_DRAGON_EMERGE -> {
                // The Studio avatar remains beside the Kakuja at the selected phase.
                double shift = phase == Phase.KAGUNE_DRAGON_TRAVEL
                        ? Math.clamp(age / phase.duration, 0, 1) * 8 : phase == Phase.KAGUNE_DRAGON_EMERGE ? 8 : 0;
                start = feet.add(facing.scale(-shift));
                end = start.add(facing.scale(8));
            }
            case KAGUNE_TRAP, KAGUNE_PILLAR -> {
                start = feet.add(facing.scale(2.3));
                end = phase == Phase.KAGUNE_PILLAR ? start.add(0, scale, 0) : start;
            }
            case KAGUNE_TUNNEL -> {
                start = feet;
                end = feet.add(facing.scale(5));
            }
            case VASTO_CHARGE, SUDO_CERO_CHARGE,OSCURAS_CHARGE -> {
                start = p.getEyePosition().add(0, phase == Phase.VASTO_CHARGE ? .25 : -.24, 0)
                        .add(facing.scale(phase == Phase.VASTO_CHARGE ? 1.83 : 1));
                end = start.add(facing);
                scale *= Math.clamp(age / phase.duration, .02f, 1);
            }
            case GRAN_INCOMPLETE_RELEASE, GRAN_PRIMAL_RELEASE,GRAN_SUPREME_RELEASE -> end = start.add(facing.scale(18));
            case VASTO_RELEASE, SUDO_CERO_RELEASE,OSCURAS_RELEASE, GRAN_RELEASE, SPECIAL_RELEASE,CERO_RELEASE,DOBLE_RELEASE,DOBLE_ORANGE,DOBLE_RED,BLOOD_BEAM -> end = start.add(facing.scale(18));
            case CERO_POINT_BLANK -> end=start.add(facing.scale(2.5));
            case POINT_BLANK_INCOMPLETE_BEAM,POINT_BLANK_PRIMAL_BEAM,POINT_BLANK_SUPREME_BEAM -> {
                Vec3 side=new Vec3(0,1,0).cross(facing).normalize();
                start=p.getEyePosition().add(0,-.3,0).add(side.scale(p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?.3:-.3));
                end=start.add(facing.scale(4.5));
            }
            case KAME_RELEASE,KAME_SWEEP,QUICK_KAME_RELEASE,QUICK_KAME_CHANNEL -> end=start.add(facing.scale(24));
            case KAME_CHARGE,QUICK_KAME_CHARGE -> {
                double progress=Math.clamp(age/phase.duration,0,1),radius=phase==Phase.KAME_CHARGE?.16+progress*.5:.13+progress*.15;
                start=dev.maxmod.KiChargePose.kameWorld(feet,p.yBodyRot,radius,p.getScale(),p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT);
                end=start.add(radius,0,0);scale=(float)radius;
            }
            case DISC_CHARGE,QUICK_DISC_CHARGE -> {
                double progress=Math.clamp(age/phase.duration,0,1),radius=phase==Phase.DISC_CHARGE?.36+progress*1.64:.36+progress*.55;
                start=feet.add(0,p.getBbHeight()+.78,0);end=start.add(radius,0,0);scale=(float)radius;
            }
            case DISC_FLIGHT,QUICK_DISC_FLIGHT -> end=start.add(facing.scale(1.9));
            case DOBLE_INCOMPLETE_RIGHT_CHARGE,DOBLE_INCOMPLETE_LEFT_CHARGE,DOBLE_PRIMAL_RIGHT_CHARGE,DOBLE_PRIMAL_LEFT_CHARGE,DOBLE_SUPREME_RIGHT_CHARGE,DOBLE_SUPREME_LEFT_CHARGE -> {
                double progress=Math.clamp((age-6)/Math.max(1,phase.duration-6),0,1);
                Vec3 side=new Vec3(facing.z,0,-facing.x);
                start=feet.add(0,p.getBbHeight()*(.64+.11*progress),0)
                        .add(facing.scale((.32+.34*progress)*p.getScale()))
                        .add(side.scale(Math.signum(scale)*(.46-.11*progress)*p.getScale()));
                end=start.add((.10+.35*progress)*origin(phase).dobleChargeScale(),0,0);
            }
            case DOBLE_INCOMPLETE_RIGHT_SWEEP,DOBLE_INCOMPLETE_LEFT_SWEEP,DOBLE_PRIMAL_RIGHT_SWEEP,DOBLE_PRIMAL_LEFT_SWEEP,DOBLE_SUPREME_RIGHT_SWEEP,DOBLE_SUPREME_LEFT_SWEEP -> {
                double angle=age/Math.max(1,phase.duration-1)*Math.TAU;
                Vec3 heading=facing.yRot((float)-angle);
                Vec3 side=new Vec3(heading.z,0,-heading.x).scale(Math.signum(scale));
                start=feet.add(0,p.getBbHeight()*.77,0).add(side.scale(p.getBbWidth()*1.36));
                end=start.add(side.scale(27));
            }
            case CERO_CHARGE,DOBLE_CHARGE,DOBLE_CHARGE_ORANGE,DOBLE_CHARGE_RED -> {
                double progress=Math.clamp(age/phase.duration,0,1),radius=.16+progress*.39;
                if(phase==Phase.DOBLE_CHARGE_ORANGE||phase==Phase.DOBLE_CHARGE_RED){
                    Vec3 side=new Vec3(facing.z,0,-facing.x);start=feet.add(0,p.getBbHeight()*.68,0).add(facing.scale(.38)).add(side.scale(scale*.4));radius=.1+progress*.35;
                }else start=p.getEyePosition().add(0,-.24,0).add(facing);
                end=start.add(radius,0,0);
            }
            case SPIRIT_CHARGE,SPIRIT_FLIGHT -> {
                double radius=phase==Phase.SPIRIT_CHARGE?.35+Math.clamp(age/phase.duration,0,1)*3:2;
                start=phase==Phase.SPIRIT_CHARGE?feet.add(0,p.getBbHeight()+radius+.55,0):feet.add(0,2,0).add(facing.scale(6));
                end=start.add(radius,0,0);
            }
            case DRAGON_CHARGE -> {scale=.2f+Math.clamp(age/phase.duration,0,1)*.8f;end=start.add(facing.scale(scale));}
            case DRAGON_STRIKE,WHIP_TRAVEL -> end=start.add(facing.scale(7));
            case TIDAL_WAVE_ORDINARY,TIDAL_WAVE_LIQUID,TIDAL_WAVE_VAPOR -> {
                double t=Math.clamp(age/phase.duration,0,1);
                double size=phase==Phase.TIDAL_WAVE_LIQUID?2.8:phase==Phase.TIDAL_WAVE_VAPOR?2:1;
                start=feet.add(facing.scale(.6+8*t));end=start.add(facing).add(0,size-1,0);
                scale=(float)((2+age*.08)*size);
            }
            case WATERLUNG_TRAIL -> {end=feet.add(0,p.getBbHeight()*.5,0);start=end.subtract(facing.scale(2));}
            case OCEAN_PATH_EXPIRY -> {start=feet.add(facing.scale(2));end=start.add(0,1,0);}
            case WATER_PILLAR_SPRAY,WATER_PILLAR_DROPS -> {start=feet.add(0,phase==Phase.WATER_PILLAR_DROPS?.05:0,0);end=start.add(0,1,0);}
            case OCEAN_PATH_DRAW -> {end=feet.add(facing.scale(2));start=end.add(0,-.65,0);}
            case OCEAN_PATH_LIQUID,OCEAN_PATH_VAPOR -> {start=feet.add(facing.scale(2));end=start.add(0,phase.duration,0);}
            case WATER_PILLAR_SECONDARY -> {start=feet.add(facing.scale(2)).add(0,-3,0);end=start.add(0,5,0);}
            case WATER_PILLAR_CLOUD -> {start=feet.add(facing.scale(2)).add(0,2,0);end=start.add(0,1,0);}
            case STEAM_SPLIT_STREAM,STEAM_SPLIT_OPPOSITE,STEAM_SPLIT_CROSS_A,STEAM_SPLIT_CROSS_B -> {
                Vec3 torso=feet.add(0,p.getBbHeight()*.78,0);
                Vec3 aim=Vec3.directionFromRotation(0,p.getYRot()+90+360f*age/phase.duration);
                if(phase==Phase.STEAM_SPLIT_OPPOSITE)aim=aim.scale(-1);
                if(phase==Phase.STEAM_SPLIT_CROSS_A||phase==Phase.STEAM_SPLIT_CROSS_B){aim=aim.yRot((float)(Math.PI/2));if(phase==Phase.STEAM_SPLIT_CROSS_B)aim=aim.scale(-1);start=torso;}
                else start=torso.add(aim.scale(.67*p.getScale()));
                end=start.add(aim.scale(12));
            }
            case PRESSURE_CONTRACTION,PRESSURE_EXPANSION,OCEAN_AFTER_CLOUD,OCEAN_VAPOR_AFTER_CLOUD -> {
                start=feet.add(0,p.getBbHeight()*.5,0);end=start.add(0,1,0);
                float t=Math.clamp(age/phase.duration,0,1);
                scale=phase==Phase.PRESSURE_CONTRACTION?-.95f+t*.66f:phase==Phase.PRESSURE_EXPANSION?7*Math.max(.05f,t):phase.sampleScale*Math.max(.05f,1-t);
            }
            case OCEAN_ORDINARY_GATHER,OCEAN_LIQUID_GATHER,OCEAN_VAPOR_GATHER,OCEAN_ORDINARY_COMPRESS,OCEAN_LIQUID_COMPRESS,OCEAN_VAPOR_COMPRESS,OCEAN_ORDINARY_RELEASE,OCEAN_LIQUID_RELEASE,OCEAN_VAPOR_RELEASE,OCEAN_LIQUID_AFTERMATH -> {
                start=feet.add(0,p.getBbHeight()*.5,0);
                var tag=origin(phase);
                int stage=switch(tag){case OCEAN_GATHER->1;case OCEAN_COMPRESS->2;case OCEAN_RELEASE->3;default->4;};
                end=start.add(0,stage,0);
                float t=Math.clamp(age/phase.duration,0,1);
                scale=phase.sampleScale*(stage==1?.4f+.6f*t:stage==2?1-.9f*t:stage==3?Math.max(.05f,t):Math.max(.05f,1-t));
            }
            case SPATIAL_FOLD_APERTURES -> {start=feet;end=feet.add(facing.scale(7));}
            case RIFT_GATE_ARRIVAL -> {start=feet;end=feet.add(facing.scale(.02));}
            case RIFT_ANCHOR_MARK -> {start=feet;end=feet.add(0,2,0);}
            case SPATIAL_SHEAR_RELEASE -> {start=p.getEyePosition().add(facing.scale(.2));end=start.add(facing.scale(12));}
            case RIFT_GATE_OPEN -> {start=feet.add(facing.scale(2));end=start.add(facing);}
            case COLLAPSE_CHARGE,COLLAPSE_BURST,COLLAPSE_ECHO,TEMPEST_SECONDARY,SOUNDWAVE_PULSE -> {
                start=feet.add(0,p.getBbHeight()*.5,0);end=start.add(0,1,0);
                float progress=Math.clamp(age/phase.duration,0,1);
                scale=switch(phase){
                    case COLLAPSE_CHARGE -> -16*(age<40?.45f+age/80f:Math.max(.08f,(70-age)/32f));
                    case COLLAPSE_BURST -> 16*(age+1)/21;
                    case COLLAPSE_ECHO,TEMPEST_SECONDARY -> phase.sampleScale*Math.max(.1f,progress);
                    default -> phase.sampleScale;
                };
            }
            case JET_STREAM_STANDARD,JET_STREAM_ADVANCED -> {start=feet.add(0,p.getBbHeight()*.58,0);end=start.add(0,p.getBbHeight()*.54,0);}
            case JET_STREAM_TRAIL -> {start=feet.add(0,p.getBbHeight()*.58,0);end=start.subtract(facing.scale(.54));}
            case UPDRAFT_COLUMN -> {start=feet;end=start.add(0,2.8,0);}
            case TORNADO_TRAVEL,TRI_TORNADO_TRAVEL,MEGA_TORNADO_TRAVEL,COLLAPSE_FUNNEL -> {
                double progress=Math.clamp(age/phase.duration,0,1);
                start=feet.add(facing.scale(2+progress*(phase==Phase.MEGA_TORNADO_TRAVEL?14:6)));
                end=start.add(0,phase==Phase.MEGA_TORNADO_TRAVEL?23:phase==Phase.TORNADO_TRAVEL?7.8:5,0);
            }
            case AIR_WALK_RING -> {start=feet.add(0,-.12,0);end=feet.add(0,1,0);}
            case WIND_STEP_RING -> {start=feet.add(0,.8,0);end=start.add(facing.scale(2));}
            case AIR_FIST_IMPACT -> {start=feet.add(0,1.1,0).add(facing.scale(2));end=start.add(facing.scale(1.8));}
            case AIR_BARRIER_IMPACT -> {start=feet.add(0,1.1,0).add(facing.scale(1.4));end=start.add(0,1,0);}
            case AIR_BARRIER_FRONT,AIR_BARRIER_SHELL -> {start=feet.add(0,p.getBbHeight()*.58,0);if(phase==Phase.AIR_BARRIER_FRONT)start=start.add(facing.scale(p.getScale()*.87));end=start.add(facing);}
            case AIR_VORTEX_HEAD -> {start=p.getEyePosition().add(facing.scale(3)).add(0,-.28,0);end=start.add(0,.86,0);}
            case MEGA_TORNADO_CHARGE -> {start=feet.add(facing.scale(2));end=start.add(0,5,0);scale=Math.clamp(age/phase.duration,0,1);}
            case HR_PRESSURE_RELEASE,HR_SSS_PRESSURE_RELEASE -> {start=p.getEyePosition().add(facing.scale(.15));end=start.add(facing.scale(5));}
            case HR_STEP_RELEASE,HR_SSS_STEP_RELEASE -> {start=feet;end=start.add(facing.scale(3.5));}
            case HR_BRACE_RELEASE,HR_SSS_BRACE_RELEASE -> {start=feet;end=start.add(0,1.8,0);}
            case HR_SKYBREAK_RELEASE,HR_SSS_SKYBREAK_RELEASE -> {start=feet;end=start.add(0,1,0);}
            case SPEED_BARRAGE_COATING,SPEED_BARRAGE_CONTACT,SPEED_DODGE_TRAIL,SPEED_THROW_FLIGHT,SPEED_VORTEX_CURRENT,SPEED_FLASH_AURA,SPEED_TORNADO_CIRCUIT,SPEED_TORNADO_FUNNEL,SPEED_MASS_CIRCUIT,SPEED_MASS_RETURN,SPEED_MASS_CONTACT,SPEED_GOD_AURA,SPEED_GOD_TRAIL -> {start=feet.add(0,.9,0);end=start.add(facing.scale(phase==Phase.SPEED_MASS_CIRCUIT?8:3));scale=dev.maxmod.client.MagicClient.speedsterPaletteIndex()+1;}
            case HR_RISING_RELEASE,HR_SSS_RISING_RELEASE -> {start=feet.add(facing.scale(1.8)).add(0,.8,0);end=start.add(0,2.4,0);}
            case HR_CANNON_RELEASE,HR_SSS_CANNON_RELEASE -> {start=p.getEyePosition().add(facing.scale(.15));end=start.add(facing.scale(14));}
            case HR_ABSOLUTE_RISE,HR_ABSOLUTE_STEP,HR_COUNTER_RELEASE,HR_SSS_COUNTER_RELEASE,HR_LIMIT_RELEASE -> {start=feet;end=start.add(0,1.8,0);}
            case HR_FLASH_RELEASE,HR_SSS_FLASH_RELEASE -> {start=p.getEyePosition();end=start.add(facing.scale(2.3));}
            case HR_METEOR_DIVE,HR_SSS_METEOR_DIVE -> {start=feet.add(0,1.8,0);end=feet.add(0,-1.6,0);}
            case HR_METEOR_LANDING,HR_SSS_METEOR_LANDING -> {start=feet;end=start.add(0,1,0);}
            case HR_WALL_RELEASE,HR_SSS_WALL_RELEASE -> {start=feet.add(facing.scale(.7)).add(0,.8,0);end=feet.subtract(facing.scale(1.3)).add(0,1.9,0);}
            case HR_RUPTURE_RELEASE,HR_SSS_RUPTURE_RELEASE -> {start=feet.add(0,.18,0);end=start.add(facing.multiply(1,0,1).normalize().scale(7));}
            case STEAM_VEIL_ORDINARY,STEAM_VEIL_LIQUID,STEAM_VEIL_VAPOR -> {
                start=phase==Phase.STEAM_VEIL_ORDINARY?feet.add(0,1,0).add(facing.scale(6)):feet.add(0,p.getBbHeight()*.5,0);
                end=start.add(0,1,0);scale*=Math.min(1,age/(phase==Phase.STEAM_VEIL_VAPOR?10f:16f));
            }
            case FIREBALL_CHARGE_POSE,FIREBALL_BLACK_CHARGE -> {
                Vec3 look=p.getLookAngle();double side=p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?.44:-.44;
                Vec3 focus=p.getEyePosition().add(look.scale(.95)).add(look.cross(new Vec3(0,1,0)).normalize().scale(side)).add(0,-.25,0);
                start=phase==Phase.FIREBALL_CHARGE_POSE?focus:focus.add(0,-.25,0);end=focus.add(0,.35,0);
            }
            case FIREBALL_IMPACT,BLACK_FIREBALL_IMPACT,ROCK_THROW_IMPACT,LAVA_THROW_IMPACT,EARTH_CARVE_OPEN,LAVA_CARVE_OPEN,EARTH_PRISON_OPEN,LAVA_PRISON_OPEN -> {start=feet.add(facing.scale(5));end=start.add(0,1,0);}
            case LAVA_FLOOR_OPEN,VOLCANIC_FLOOR_OPEN -> {start=feet;end=start.add(0,1,0);}
            case NOVA_CHARGE,NOVA_BLACK_CHARGE -> {double radius=.65+4.4*Math.min(1,age/200d);start=feet.add(0,4.15+radius*1.18,0);end=start.add(radius,0,0);}
            case NOVA_FLIGHT,NOVA_BLACK_FLIGHT -> {start=feet.add(0,5,0).add(facing.scale(3+age));end=start.add(5.05,0,0);}
            case NOVA_IMPACT,NOVA_BLACK_IMPACT,NOVA_AWAKENED_RING,NOVA_BLACK_RING -> {start=feet.add(facing.scale(9));end=start.add(0,1,0);}
            case LAVA_THROW_CHARGE,LAVA_THROW_TRAVEL -> {double t=Math.clamp(age/phase.duration,0,1);double radius=phase==Phase.LAVA_THROW_CHARGE?.5+.9*t:1;start=feet.add(0,p.getBbHeight()*.7,0).add(facing.scale(phase==Phase.LAVA_THROW_CHARGE?2.1+radius*.23:2+6*t));end=start.add(radius*.65,0,0);}
            case FIREBALL_FLIGHT,BLACK_FIREBALL_FLIGHT -> {start=start.add(facing.scale(1+7*Math.clamp(age/phase.duration,0,1)));end=start.add(facing.scale(.7));}
            case ICE_LANCE_FLIGHT -> {start=p.getEyePosition().add(facing.scale(.25));end=start.add(facing.scale(7));}
            case ICE_LANCE_PIN -> {start=feet.add(facing.scale(4)).add(0,.85,0);end=start.add(0,1,0);}
            case FROST_NOVA_RELEASE,FROST_WARD_FIELD,WHITEOUT_RELEASE -> {start=feet;end=start.add(0,phase==Phase.FROST_WARD_FIELD?1.9:1,0);}
            case GLACIAL_SURGE_RELEASE -> {start=p.getEyePosition().add(facing.scale(.25));end=start.add(facing.scale(13));}
            case CHIDORI_HAND,CHIDORI_AWAKENED_HAND -> {scale=Math.copySign(.16f+.21f*Math.clamp(age/phase.duration,0,1),phase.sampleScale);}
            case BOW_DRAW,BOW_BLUT_DRAW,BOW_ASCENDED_DRAW,BOW_ASCENDED_BLUT_DRAW -> {scale=Math.copySign((Math.abs(phase.sampleScale)>=2?2:0)+.2f+Math.clamp(age/phase.duration,0,1),phase.sampleScale);}
            case SONIDO_STEP,SONIDO_MASK,SONIDO_INCOMPLETE,SONIDO_REBIRTH,REISHI_GLIDE -> {start=feet;end=feet.add(facing.scale(6));}
            case GETSUGA_SHIKAI,GETSUGA_BANKAI,GETSUGA_DANGAI -> end=start.add(facing.scale(22));
            case FULL_GETSUGA_SHIKAI,FULL_GETSUGA_BANKAI,FULL_GETSUGA_DANGAI -> end=start.add(facing.scale(40));
            case QUINCY_ARROW_LIGHT,QUINCY_ARROW_HEAVY -> {start=p.getEyePosition().add(facing.scale(.35));end=start.add(facing.scale(18));}
            case DANKU_BARRIER -> {start=p.getEyePosition().add(facing.scale(1.65)).add(0,-.15,0);end=start.add(facing);}
            case CHIDORI_CONTACT -> end=start.add(facing.scale(3));
            case REVERSE_SELF,REVERSE_PULSE -> {start=feet.add(0,p.getBbHeight()*.5,0);end=start.add(0,.75,0);}
            case REVERSE_LINK -> {start=feet.add(0,p.getBbHeight()*.5,0);end=start.add(facing.scale(5));}
            case TRANSMISSION_ECHO -> {start=feet;end=feet.add(facing.scale(1));}
            case GRAN_CHARGE,GRAN_INCOMPLETE_CHARGE,GRAN_PRIMAL_CHARGE,GRAN_SUPREME_CHARGE -> {
                float progress=Math.clamp(age/phase.duration,.01f,1);
                start=dev.maxmod.GranReyPose.chargeCenter(feet,p.getEyePosition(),p.getYRot(),p.getXRot(),p.getScale(),p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?1:-1,progress,false,p.onGround());
                end=start.add(p.getViewVector(1).scale(dev.maxmod.GranReyPose.radius(progress)*p.getScale()*origin(phase).granChargeScale()));scale=progress;
            }
            case SPECIAL_CHARGE -> {scale=Math.clamp(age/phase.duration,.01f,1);start=p.getEyePosition().add(facing.scale(.65));end=start.add(facing);}
            case BALA_FLIGHT, BALA_INCOMPLETE_FLIGHT, BALA_REBIRTH_FLIGHT,BALA_STORM_FLIGHT, KI_BLAST_FLIGHT -> end=start.add(facing.scale(6));
            case BLUE_STATIONARY,BLUE_ORBIT -> {start=feet.add(0,1,0).add(facing.scale(phase==Phase.BLUE_ORBIT?5:3));end=start.add(0,1,0);}
            case RED_RELEASE,RED_MERGE -> end=start.add(facing.scale(8));
            case PURPLE_DIRECT_CHARGE -> {start=p.getEyePosition().add(0,-.24,0).add(facing.scale(1.45));end=start.add(facing);}
            case PURPLE_TRAVEL -> end=start.add(facing.scale(.85));
            case PURPLE_DIRECT_IMPACT,PURPLE_COMBO_CHARGE,PURPLE_COMBO_IMPACT,PURPLE_NUKE_CHARGE,PURPLE_NUKE_IMPACT -> {start=feet.add(0,1,0).add(facing.scale(8));end=start.add(facing);}
            case FINAL_CHARGE -> {start=feet;end=feet.add(0,2.8,0);scale=Math.clamp(age/phase.duration,0,1);}
            case FINAL_WAVE -> {start=feet;end=feet.add(facing);}
            case SPIRIT_IMPACT -> {start=feet.add(facing.scale(6));end=start.add(0,6,0);}
            case FUGA_CHARGE,FUGA_BLACK_CHARGE,HEIAN_FUGA_CHARGE,HEIAN_FUGA_BLACK_CHARGE -> {
                start=p.getEyePosition().add(0,-.24,0).add(facing.scale(.54));end=start.add(facing);
                scale=Math.copySign(Math.max(.001f,age/phase.duration),phase.sampleScale);
            }
            case HEIAN_SHRINE_EXPANSION,HEIAN_SHRINE_CONCENTRATION,HEIAN_SHRINE_SEALED,HEIAN_SHRINE_FURNACE,HEIAN_SHRINE_OPEN -> {
                double stage=shrineSampleStage(phase);
                start=feet.add(0,dev.maxmod.ClosedDomains.FLOOR_OFFSET,0);
                end=start.add(facing.scale(-6.4)).add(0,stage,0);
            }
            case HEIAN_SHRINE_FORM,HEIAN_SHRINE_OPEN_FORM,HEIAN_SHRINE_END -> {
                start=feet.add(0,dev.maxmod.ClosedDomains.FLOOR_OFFSET,0);
                double stage=shrineSampleStage(phase);
                end=start.add(facing.scale(-6.4)).add(0,stage,0);
            }
            case HEIAN_INCARNATION -> {start=feet;end=start.add(0,96,0);}
            case HEIAN_MANTLE -> {start=feet;end=start.add(0,p.getBbHeight(),0);}
            case HEIAN_CLEAVE_CONTACT -> {start=feet.add(0,1,0).add(facing.scale(2.5));end=start.add(facing);}
            case HEIAN_CLEAVE_WEB -> {start=feet.add(facing.scale(4)).add(0,.04,0);end=start.add(0,1,0);}
            case HEIAN_SLASH_VERTICAL,HEIAN_SLASH_HORIZONTAL -> {start=p.getEyePosition().add(0,-.25,0);end=start.add(facing.scale(64));}
            case FUGA_TRAVEL,FUGA_BLACK_TRAVEL,HEIAN_FUGA_TRAVEL,HEIAN_FUGA_BLACK_TRAVEL -> end=start.add(facing.scale(5));
            case FUGA_IMPACT,FUGA_BLACK_IMPACT,HEIAN_FUGA_IMPACT,HEIAN_FUGA_BLACK_IMPACT -> {
                start=feet.add(facing.scale(12));end=start.add(0,phase.effect==MagicNetwork.Effect.HEIAN_FURNACE_IMPACT?104:44,0);
            }
            case RAIGO_CHARGE -> {float progress=Math.clamp(age/phase.duration,0,1);start=feet.add(0,4.4+progress*4.1,0);end=start.add(0,1,0);scale=.6f+progress*5.2f;}
            case RAIGO_FALL -> {start=feet.add(facing.scale(12)).add(0,10,0);end=start.add(0,-10,0);}
            case RAIGO_WAVE,KIRIN_DESCENT -> {start=feet.add(facing.scale(12));end=start.add(0,phase==Phase.KIRIN_DESCENT?29:1,0);}
            case ZOLTRAAK_RELEASE,BLACK_BEAM_BASE,BLACK_BEAM_ROSE -> end=start.add(facing.scale(18));
            case GOD_SPLIT_BASE,GOD_SPLIT_ROSE -> end=start.add(facing.scale(5));
            case HAKAI_IMPACT -> {start=feet.add(0,1,0).add(facing.scale(4));end=start.add(0,1,0);}
            case VASTO_PRESSURE -> {
                start = feet.add(0, .3, 0);
                end = start.add(facing.scale(17));
            }
            default -> {}
        }
        var visual=new MagicNetwork.Visual(phase.effect,start,end,-1,scale,origin(phase),origin(phase).transformedDoble()?Math.clamp(age/Math.max(1,phase.duration-1),0,1):-1);
        boolean fresh=phase.aura||origin(phase).transformedDoble()||phase.effect==MagicNetwork.Effect.GRAN_CHARGE||phase==Phase.SPECIAL_CHARGE||phase==Phase.FINAL_CHARGE||phase.effect==MagicNetwork.Effect.FUGA_CHARGE||phase.effect==MagicNetwork.Effect.HEIAN_FURNACE_CHARGE||phase==Phase.RAIGO_CHARGE||phase==Phase.DRAGON_CHARGE||switch(phase){case KAME_CHARGE,QUICK_KAME_CHARGE,DISC_CHARGE,QUICK_DISC_CHARGE,CERO_CHARGE,DOBLE_CHARGE,DOBLE_CHARGE_ORANGE,DOBLE_CHARGE_RED,SPIRIT_CHARGE,SPIRIT_FLIGHT,DISC_FLIGHT,QUICK_DISC_FLIGHT,KAME_SWEEP,QUICK_KAME_CHANNEL,FIREBALL_FLIGHT,BLACK_FIREBALL_FLIGHT,FIREBALL_BLACK_CHARGE,LAVA_THROW_CHARGE,NOVA_CHARGE,NOVA_BLACK_CHARGE,MEGA_TORNADO_CHARGE,TORNADO_TRAVEL,TRI_TORNADO_TRAVEL,MEGA_TORNADO_TRAVEL,COLLAPSE_FUNNEL,COLLAPSE_CHARGE,COLLAPSE_BURST,COLLAPSE_ECHO,TEMPEST_SECONDARY,RIFT_GATE_OPEN,TIDAL_WAVE_ORDINARY,TIDAL_WAVE_LIQUID,TIDAL_WAVE_VAPOR,STEAM_SPLIT_STREAM,STEAM_SPLIT_OPPOSITE,STEAM_SPLIT_CROSS_A,STEAM_SPLIT_CROSS_B,PRESSURE_CONTRACTION,PRESSURE_EXPANSION,OCEAN_AFTER_CLOUD,OCEAN_VAPOR_AFTER_CLOUD,OCEAN_ORDINARY_GATHER,OCEAN_LIQUID_GATHER,OCEAN_VAPOR_GATHER,OCEAN_ORDINARY_COMPRESS,OCEAN_LIQUID_COMPRESS,OCEAN_VAPOR_COMPRESS,OCEAN_ORDINARY_RELEASE,OCEAN_LIQUID_RELEASE,OCEAN_VAPOR_RELEASE,OCEAN_LIQUID_AFTERMATH->true;default->false;};
        preview=new Preview(visual,draft,Math.clamp(age,0,phase.duration-.01f),phase.duration,fresh);
    }
    public static Preview rawPreview(){return VeilFxClient.studioAllowed()?preview:null;}
    public static Preview preview(){
        Preview sample=preview;
        var draft=VeilFxPhaseProjects.preview();
        if(draft!=null&&(castOnly(draft.phase())||particleOnly(draft.phase())||VeilFxNativeImpactLayers.jetLimbs(draft.phase())))return null;
        return VeilFxClient.studioAllowed()&&sample!=null&&sample.visual.effect()!=MagicNetwork.Effect.DIVERGENT_HANDS&&sample.visual.effect()!=MagicNetwork.Effect.WIND_FISTS&&!VeilFxNativeImpactLayers.held(phase(sample.visual))?sample:null;
    }
    public static boolean handPreview(int owner){
        var game=Minecraft.getInstance();var sample=preview;
        return VeilFxClient.studioAllowed()&&game.player.getId()==owner&&sample!=null&&sample.visual.effect()==MagicNetwork.Effect.DIVERGENT_HANDS;
    }
    public static Style handStyle(int owner){
        if(handPreview(owner)){var sample=preview;if(sample!=null)return sample.style;}
        var phase=VeilFxPhaseProjects.handSample(owner);return phase==null?Style.DEFAULT:saved(phase.phase());
    }
    public static float handAge(int owner,float fallback){var sample=preview;return handPreview(owner)&&sample!=null?sample.age:fallback;}
    public static void clear(){preview=null;}
}

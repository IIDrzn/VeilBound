package dev.maxmod.client.veilfx;
import java.util.*;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;
import static dev.maxmod.client.veilfx.VeilFxMoveProfiles.*;

/** Native second-impact primitives: graph tracks drive the existing production geometry. */
public final class VeilFxNativeImpactLayers {
    private VeilFxNativeImpactLayers(){}
    public static final int MAX_LAYERS=17;
    public static boolean held(Phase p){return p!=null&&switch(p){case CHIDORI_HAND,CHIDORI_AWAKENED_HAND,BOW_DRAW,BOW_BLUT_DRAW,BOW_ASCENDED_DRAW,BOW_ASCENDED_BLUT_DRAW->true;default->false;};}
    public static boolean jetLimbs(Phase p){return p==Phase.JET_STREAM_LIMBS||p==Phase.JET_STREAM_STORM_LIMBS;}
    public static boolean windHand(Phase p){return p==Phase.AIR_FIST_COATING;}
    public static boolean hand(Phase p){return p==Phase.FIST_STARTUP||p==Phase.FIST_COATING;}
    public static boolean aura(Phase p){return p==Phase.SSJ||p==Phase.SSJ_CHARGE||p==Phase.LSSJ||p==Phase.INSTINCT||p==Phase.ROSE;}
    public static boolean saiyan(Phase p){return p==Phase.SSJ||p==Phase.SSJ_CHARGE;}
    public static boolean vasto(Phase p){return hollowReiatsu(p)||p==Phase.VASTO_RITUAL||p==Phase.VASTO_RISE||p==Phase.SUDO_CHARGE||p==Phase.SUDO_RISE||p==Phase.VASTO_CHARGE||p==Phase.SUDO_CERO_CHARGE||p==Phase.VASTO_RELEASE||p==Phase.SUDO_CERO_RELEASE||p==Phase.VASTO_PRESSURE||p==Phase.POINT_BLANK_INCOMPLETE_BEAM||p==Phase.POINT_BLANK_PRIMAL_BEAM||p==Phase.POINT_BLANK_SUPREME_BEAM||p==Phase.OSCURAS_CHARGE||p==Phase.OSCURAS_RELEASE||p==Phase.HORN_CERO_CHARGE||p==Phase.HORN_CERO_RELEASE;}
    public static boolean passes(Phase p){return p!=null&&switch(p){case HIERRO_PLATE_ORDINARY,HIERRO_PLATE_INCOMPLETE,HIERRO_PLATE_PRIMAL,HIERRO_PLATE_SUPREME,GARGANTA_APERTURE_OPEN,GARGANTA_APERTURE_STABLE,GARGANTA_APERTURE_CLOSE,RUPTURE_OPEN,RUPTURE_STABLE,RUPTURE_CLOSE,HEIAN_SHRINE_FORM,HEIAN_SHRINE_OPEN_FORM,HEIAN_SHRINE_END,HEIAN_SHRINE_EXPANSION,HEIAN_SHRINE_CONCENTRATION,HEIAN_SHRINE_SEALED,HEIAN_SHRINE_FURNACE,HEIAN_SHRINE_OPEN,HEIAN_INCARNATION,HEIAN_MANTLE,HEIAN_CLEAVE_CONTACT,HEIAN_CLEAVE_WEB,HEIAN_SLASH_VERTICAL,HEIAN_SLASH_HORIZONTAL,GRAN_CHARGE,GRAN_RELEASE,GRAN_INCOMPLETE_CHARGE,GRAN_PRIMAL_CHARGE,GRAN_SUPREME_CHARGE,GRAN_INCOMPLETE_RELEASE,GRAN_PRIMAL_RELEASE,GRAN_SUPREME_RELEASE,SPECIAL_CHARGE,SPECIAL_RELEASE,BALA_FLIGHT,BALA_INCOMPLETE_FLIGHT,BALA_REBIRTH_FLIGHT,BALA_STORM_FLIGHT,KI_BLAST_FLIGHT,BLUE_STATIONARY,BLUE_ORBIT,RED_RELEASE,RED_MERGE,PURPLE_DIRECT_CHARGE,PURPLE_TRAVEL,PURPLE_DIRECT_IMPACT,PURPLE_COMBO_CHARGE,PURPLE_COMBO_IMPACT,PURPLE_NUKE_CHARGE,PURPLE_NUKE_IMPACT,FINAL_CHARGE,FINAL_WAVE,SPIRIT_IMPACT,FUGA_CHARGE,FUGA_BLACK_CHARGE,FUGA_TRAVEL,FUGA_BLACK_TRAVEL,FUGA_IMPACT,FUGA_BLACK_IMPACT,HEIAN_FUGA_CHARGE,HEIAN_FUGA_BLACK_CHARGE,HEIAN_FUGA_TRAVEL,HEIAN_FUGA_BLACK_TRAVEL,HEIAN_FUGA_IMPACT,HEIAN_FUGA_BLACK_IMPACT,RAIGO_CHARGE,RAIGO_FALL,RAIGO_WAVE,KIRIN_DESCENT,ZOLTRAAK_CIRCLE,ZOLTRAAK_RELEASE,HAKAI_IMPACT,GOD_SPLIT_BASE,GOD_SPLIT_ROSE,BLACK_BEAM_BASE,BLACK_BEAM_ROSE,CERO_RELEASE,CERO_POINT_BLANK,DOBLE_RELEASE,DOBLE_ORANGE,DOBLE_RED,DOBLE_INCOMPLETE_RIGHT_CHARGE,DOBLE_INCOMPLETE_LEFT_CHARGE,DOBLE_PRIMAL_RIGHT_CHARGE,DOBLE_PRIMAL_LEFT_CHARGE,DOBLE_SUPREME_RIGHT_CHARGE,DOBLE_SUPREME_LEFT_CHARGE,DOBLE_INCOMPLETE_RIGHT_SWEEP,DOBLE_INCOMPLETE_LEFT_SWEEP,DOBLE_PRIMAL_RIGHT_SWEEP,DOBLE_PRIMAL_LEFT_SWEEP,DOBLE_SUPREME_RIGHT_SWEEP,DOBLE_SUPREME_LEFT_SWEEP,DRAGON_CHARGE,DRAGON_STRIKE,WHIP_TRAVEL,BLOOD_BEAM,SONIDO_STEP,SONIDO_MASK,SONIDO_INCOMPLETE,SONIDO_REBIRTH,PHANTOM_SONIDO,TRANSMISSION_ECHO,KAME_CHARGE,KAME_RELEASE,KAME_SWEEP,QUICK_KAME_CHARGE,QUICK_KAME_RELEASE,QUICK_KAME_CHANNEL,DISC_CHARGE,DISC_FLIGHT,QUICK_DISC_CHARGE,QUICK_DISC_FLIGHT,CERO_CHARGE,DOBLE_CHARGE,DOBLE_CHARGE_ORANGE,DOBLE_CHARGE_RED,SPIRIT_CHARGE,SPIRIT_FLIGHT,GETSUGA_SHIKAI,GETSUGA_BANKAI,GETSUGA_DANGAI,FULL_GETSUGA_SHIKAI,FULL_GETSUGA_BANKAI,FULL_GETSUGA_DANGAI,QUINCY_ARROW_LIGHT,QUINCY_ARROW_HEAVY,REISHI_GLIDE,DANKU_BARRIER,CHIDORI_CONTACT,REVERSE_SELF,REVERSE_LINK,REVERSE_PULSE,ICE_LANCE_FLIGHT,ICE_LANCE_PIN,FROST_NOVA_RELEASE,FROST_WARD_FIELD,GLACIAL_SURGE_RELEASE,WHITEOUT_RELEASE,FIREBALL_FLIGHT,BLACK_FIREBALL_FLIGHT,FIREBALL_IMPACT,BLACK_FIREBALL_IMPACT,NOVA_IMPACT,NOVA_BLACK_IMPACT,ROCK_THROW_IMPACT,LAVA_THROW_IMPACT,EARTH_CARVE_OPEN,LAVA_CARVE_OPEN,EARTH_PRISON_OPEN,LAVA_PRISON_OPEN,LAVA_FLOOR_OPEN,VOLCANIC_FLOOR_OPEN,LAVA_THROW_CHARGE,LAVA_THROW_TRAVEL,HR_PRESSURE_RELEASE,HR_STEP_RELEASE,HR_BRACE_RELEASE,HR_SKYBREAK_RELEASE,HR_RISING_RELEASE,HR_CANNON_RELEASE,HR_COUNTER_RELEASE,HR_FLASH_RELEASE,HR_METEOR_DIVE,HR_METEOR_LANDING,HR_WALL_RELEASE,HR_RUPTURE_RELEASE,HR_LIMIT_RELEASE,HR_ABSOLUTE_RISE,HR_ABSOLUTE_STEP,HR_SSS_PRESSURE_RELEASE,HR_SSS_STEP_RELEASE,HR_SSS_BRACE_RELEASE,HR_SSS_SKYBREAK_RELEASE,HR_SSS_RISING_RELEASE,HR_SSS_CANNON_RELEASE,HR_SSS_COUNTER_RELEASE,HR_SSS_FLASH_RELEASE,HR_SSS_METEOR_DIVE,HR_SSS_METEOR_LANDING,HR_SSS_WALL_RELEASE,HR_SSS_RUPTURE_RELEASE,AIR_BARRIER_FRONT,AIR_BARRIER_SHELL,AIR_VORTEX_HEAD,MEGA_TORNADO_CHARGE,TORNADO_TRAVEL,TRI_TORNADO_TRAVEL,MEGA_TORNADO_TRAVEL,COLLAPSE_FUNNEL,AIR_FIST_IMPACT,AIR_BARRIER_IMPACT,AIR_WALK_RING,WIND_STEP_RING,COLLAPSE_CHARGE,COLLAPSE_BURST,COLLAPSE_ECHO,TEMPEST_SECONDARY,SOUNDWAVE_PULSE,JET_STREAM_ADVANCED,JET_STREAM_STANDARD,JET_STREAM_TRAIL,UPDRAFT_COLUMN,SPATIAL_FOLD_APERTURES,RIFT_ANCHOR_MARK,SPATIAL_SHEAR_RELEASE,RIFT_GATE_OPEN,RIFT_GATE_ARRIVAL,STEAM_SPLIT_STREAM,STEAM_SPLIT_OPPOSITE,STEAM_SPLIT_CROSS_A,STEAM_SPLIT_CROSS_B,PRESSURE_CONTRACTION,PRESSURE_EXPANSION,OCEAN_ORDINARY_GATHER,OCEAN_ORDINARY_COMPRESS,OCEAN_ORDINARY_RELEASE,OCEAN_LIQUID_GATHER,OCEAN_LIQUID_COMPRESS,OCEAN_LIQUID_RELEASE,OCEAN_VAPOR_GATHER,OCEAN_VAPOR_COMPRESS,OCEAN_VAPOR_RELEASE,OCEAN_LIQUID_AFTERMATH,OCEAN_AFTER_CLOUD,OCEAN_VAPOR_AFTER_CLOUD,TIDAL_WAVE_ORDINARY,TIDAL_WAVE_LIQUID,TIDAL_WAVE_VAPOR,WATERLUNG_TRAIL,OCEAN_PATH_DRAW,OCEAN_PATH_LIQUID,OCEAN_PATH_VAPOR,WATER_PILLAR_SECONDARY,WATER_PILLAR_CLOUD,FIREBALL_BLACK_CHARGE,NOVA_CHARGE,NOVA_BLACK_CHARGE,NOVA_FLIGHT,NOVA_BLACK_FLIGHT,NOVA_AWAKENED_RING,NOVA_BLACK_RING,SPEED_BARRAGE_COATING,SPEED_BARRAGE_CONTACT,SPEED_DODGE_TRAIL,SPEED_THROW_FLIGHT,SPEED_VORTEX_CURRENT,SPEED_FLASH_AURA,SPEED_TORNADO_CIRCUIT,SPEED_TORNADO_FUNNEL,SPEED_MASS_CIRCUIT,SPEED_MASS_RETURN,SPEED_MASS_CONTACT,SPEED_GOD_AURA,SPEED_GOD_TRAIL->true;default->false;};}
    public static boolean supports(Phase p){return VeilFxMoveProfiles.particleOnly(p)||p==Phase.FIREBALL_CHARGE_POSE||held(p)||passes(p)||vasto(p)||aura(p)||hand(p)||windHand(p)||jetLimbs(p)||p==Phase.FIST_INITIAL||p==Phase.FIST_PENDING||p==Phase.FIST_DELAYED||p==Phase.FIST_CRIMSON;}
    public static boolean supports(Phase p,Renderer type){if(VeilFxMoveProfiles.particleOnly(p))return type==switch(p){case OCEAN_PATH_EXPIRY->Renderer.NATIVE_PASS_PARTICLE_DRIPPING_WATER;case WATER_PILLAR_SPRAY->Renderer.NATIVE_PASS_PARTICLE_SPLASH;case WATER_PILLAR_DROPS->Renderer.NATIVE_PASS_PARTICLE_FALLING_WATER;default->Renderer.NATIVE_PASS_PARTICLE_CLOUD;};if(p==Phase.FIREBALL_CHARGE_POSE)return type==Renderer.NATIVE_PASS_PARTICLE_FLAME||type==Renderer.NATIVE_PASS_PARTICLE_DUST;if(type.nativeParticle())return switch(p){case FIREBALL_FLIGHT->type==Renderer.NATIVE_PASS_PARTICLE_FLAME||type==Renderer.NATIVE_PASS_PARTICLE_DUST;case FIREBALL_IMPACT->type==Renderer.NATIVE_PASS_PARTICLE_DUST_RING||type==Renderer.NATIVE_PASS_PARTICLE_LAVA;case BLACK_FIREBALL_IMPACT->type==Renderer.NATIVE_PASS_PARTICLE_DUST_RING||type==Renderer.NATIVE_PASS_PARTICLE_SOUL_FLAME;case TIDAL_WAVE_ORDINARY,TIDAL_WAVE_LIQUID,TIDAL_WAVE_VAPOR,OCEAN_ORDINARY_GATHER,OCEAN_ORDINARY_COMPRESS,OCEAN_ORDINARY_RELEASE,OCEAN_LIQUID_GATHER,OCEAN_LIQUID_COMPRESS,OCEAN_LIQUID_RELEASE,OCEAN_LIQUID_AFTERMATH->type==Renderer.NATIVE_PASS_PARTICLE_FALLING_WATER;case OCEAN_PATH_DRAW->type==Renderer.NATIVE_PASS_PARTICLE_SPLASH;case null,default->false;};if(type==Renderer.NATIVE_PASS_SPATIAL&&splitSpatial(p))return true;return (held(p)||passes(p)||vasto(p)||jetLimbs(p))?defaults(p).stream().anyMatch(n->n.renderer()==type):aura(p)?type.nativeAura()&&(!saiyan(p)||type==Renderer.NATIVE_AURA_SILHOUETTE):(hand(p)||windHand(p))?type.nativeHand()&&!type.nativeHeld():p==Phase.FIST_INITIAL?type==Renderer.NATIVE_INITIAL_STREAKS:p==Phase.FIST_PENDING?type==Renderer.NATIVE_PENDING_STREAKS:supports(p)&&DEFAULTS.stream().anyMatch(n->n.renderer()==type);}
    private static final List<Node> DEFAULTS=List.of(
        node("core_flash",Renderer.NATIVE_IMPACT_CORE),node("energy_streaks",Renderer.NATIVE_IMPACT_STREAKS),
        node("broken_ring",Renderer.NATIVE_IMPACT_RING),node("shockwave",Renderer.NATIVE_IMPACT_SHOCKWAVE));
    private static final List<Node> INITIAL=List.of(node("contact_streaks",Renderer.NATIVE_INITIAL_STREAKS));
    private static final List<Node> PENDING=List.of(node("pending_energy",Renderer.NATIVE_PENDING_STREAKS));
    private static final List<Node> HAND=List.of(node("main_hand_wrap",Renderer.NATIVE_HAND_WRAP,Attachment.MAIN_HAND),node("main_hand_wisps",Renderer.NATIVE_HAND_WISPS,Attachment.MAIN_HAND),node("off_hand_wrap",Renderer.NATIVE_HAND_WRAP,Attachment.OFF_HAND),node("off_hand_wisps",Renderer.NATIVE_HAND_WISPS,Attachment.OFF_HAND));
    private static final List<Node> WIND_HAND=List.of(node("main_primary_current",Renderer.NATIVE_HAND_WRAP,Attachment.MAIN_HAND),node("main_secondary_current",Renderer.NATIVE_HAND_WISPS,Attachment.MAIN_HAND),node("off_primary_current",Renderer.NATIVE_HAND_WRAP,Attachment.OFF_HAND),node("off_secondary_current",Renderer.NATIVE_HAND_WISPS,Attachment.OFF_HAND));
    private static List<Node> jetNodes(boolean storm){
        var nodes=new ArrayList<Node>();
        for(var attachment:List.of(Attachment.RIGHT_ARM,Attachment.LEFT_ARM,Attachment.RIGHT_LEG,Attachment.LEFT_LEG)){
            String prefix=attachment.name().toLowerCase(java.util.Locale.ROOT);
            nodes.add(node(prefix+"_primary",Renderer.NATIVE_LIMB_PRIMARY,attachment));
            nodes.add(node(prefix+"_secondary",Renderer.NATIVE_LIMB_SECONDARY,attachment));
            if(storm)nodes.add(node(prefix+"_storm",Renderer.NATIVE_LIMB_STORM,attachment));
        }
        return List.copyOf(nodes);
    }
    private static final List<Node> JET_LIMBS=jetNodes(false),JET_STORM_LIMBS=jetNodes(true);
    private static final List<Node> CHIDORI_HAND=List.of(node("lightning_core",Renderer.NATIVE_HELD_CORE,Attachment.MAIN_HAND),node("branching_lightning",Renderer.NATIVE_HELD_DETAIL,Attachment.MAIN_HAND));
    private static final List<Node> CHIDORI_AWAKENED=List.of(CHIDORI_HAND.get(0),CHIDORI_HAND.get(1),node("forearm_currents",Renderer.NATIVE_HELD_ACCENT,Attachment.MAIN_HAND));
    private static final List<Node> BOW_HAND=List.of(node("bow_limbs_and_grip",Renderer.NATIVE_HELD_CORE,Attachment.OFF_HAND),node("bowstring",Renderer.NATIVE_HELD_DETAIL,Attachment.OFF_HAND),node("nocked_arrows",Renderer.NATIVE_HELD_ACCENT,Attachment.OFF_HAND));
    public static Attachment heldAttachment(Phase phase){return phase==Phase.CHIDORI_HAND||phase==Phase.CHIDORI_AWAKENED_HAND?Attachment.MAIN_HAND:Attachment.OFF_HAND;}
    private static final List<Node> AURA=List.of(node("upright_silhouette",Renderer.NATIVE_AURA_SILHOUETTE),node("foot_pressure_field",Renderer.NATIVE_AURA_FIELD),node("volumetric_currents",Renderer.NATIVE_AURA_CURRENTS));
    private static final List<Node> SAIYAN=List.of(AURA.getFirst());
    private static final List<Node> AWAKEN=List.of(node("dark_ink",Renderer.NATIVE_VASTO_INK),node("red_current",Renderer.NATIVE_VASTO_FLOW));
    private static final List<Node> CHARGE=List.of(node("charge_orb",Renderer.NATIVE_VASTO_ORB),node("spiral_intake",Renderer.NATIVE_VASTO_INTAKE),node("violet_sparks",Renderer.NATIVE_VASTO_SPARKS));
    private static final List<Node> RELEASE=List.of(node("beam_core",Renderer.NATIVE_VASTO_BEAM_CORE),node("beam_shell",Renderer.NATIVE_VASTO_BEAM_SHELL),node("beam_rings",Renderer.NATIVE_VASTO_BEAM_RINGS));
    private static final List<Node> PRESSURE=List.of(node("pressure_plume",Renderer.NATIVE_VASTO_PRESSURE));
    private static final Node DETAIL=node("procedural_detail",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);
    private static final Node SHADER=node("flame_material",Renderer.NATIVE_PASS_SHADER);
    private static final Node WIND_MATERIAL=node("wind_material",Renderer.NATIVE_PASS_WIND_MATERIAL);
    private static final Node WATER_MATERIAL=node("water_material",Renderer.NATIVE_PASS_WATER_MATERIAL);
    private static final Node STEAM_MATERIAL=node("steam_material",Renderer.NATIVE_PASS_STEAM_MATERIAL);
    private static final Node FIREBALL_FLAME=node("vanilla_flame_particles",Renderer.NATIVE_PASS_PARTICLE_FLAME);
    private static final Node FIREBALL_DUST=node("vanilla_dust_particles",Renderer.NATIVE_PASS_PARTICLE_DUST);
    private static final Node FIREBALL_DUST_RING=node("vanilla_dust_ring",Renderer.NATIVE_PASS_PARTICLE_DUST_RING);
    private static final Node FIREBALL_LAVA=node("vanilla_lava_particles",Renderer.NATIVE_PASS_PARTICLE_LAVA);
    private static final Node FIREBALL_SOUL=node("vanilla_soul_flame_particles",Renderer.NATIVE_PASS_PARTICLE_SOUL_FLAME);
    private static final Node STEAM_VEIL_CLOUD=node("vanilla_cloud_particles",Renderer.NATIVE_PASS_PARTICLE_CLOUD);
    private static final Node OCEAN_FALLING_WATER=node("vanilla_falling_water",Renderer.NATIVE_PASS_PARTICLE_FALLING_WATER);
    private static final Node WATER_SPLASH=node("vanilla_splash_particles",Renderer.NATIVE_PASS_PARTICLE_SPLASH);
    private static final Node WATER_DRIPS=node("vanilla_dripping_water",Renderer.NATIVE_PASS_PARTICLE_DRIPPING_WATER);
    public static boolean windMaterial(Phase p){return p!=null&&switch(p){case AIR_BARRIER_FRONT,AIR_BARRIER_SHELL,AIR_VORTEX_HEAD,MEGA_TORNADO_CHARGE,TORNADO_TRAVEL,TRI_TORNADO_TRAVEL,MEGA_TORNADO_TRAVEL,COLLAPSE_FUNNEL,AIR_FIST_IMPACT,AIR_BARRIER_IMPACT,AIR_WALK_RING,WIND_STEP_RING,COLLAPSE_CHARGE,COLLAPSE_BURST,COLLAPSE_ECHO,TEMPEST_SECONDARY,SOUNDWAVE_PULSE,JET_STREAM_TRAIL,UPDRAFT_COLUMN->true;default->false;};}
    /** Before schema 9 the wind material was always rendered outside the graph. Preserve it even if other layers were deleted. */
    public static VeilFxGraph migrateWindMaterial(VeilFxGraph graph,Phase phase){
        if(!windMaterial(phase)||graph.nodes().stream().anyMatch(n->n.renderer()==Renderer.NATIVE_PASS_WIND_MATERIAL))return graph;
        return add(graph,Renderer.NATIVE_PASS_WIND_MATERIAL);
    }
    public static boolean shaderPass(Phase p){return p!=null&&switch(p){
        case HEIAN_SHRINE_EXPANSION,HEIAN_SHRINE_CONCENTRATION,HEIAN_SHRINE_SEALED,HEIAN_SHRINE_FURNACE,HEIAN_SHRINE_OPEN,HEIAN_INCARNATION,HEIAN_MANTLE,FUGA_CHARGE,FUGA_BLACK_CHARGE,FUGA_TRAVEL,FUGA_BLACK_TRAVEL,FUGA_IMPACT,FUGA_BLACK_IMPACT,
             HEIAN_FUGA_CHARGE,HEIAN_FUGA_BLACK_CHARGE,HEIAN_FUGA_TRAVEL,HEIAN_FUGA_BLACK_TRAVEL,HEIAN_FUGA_IMPACT,HEIAN_FUGA_BLACK_IMPACT,FIREBALL_FLIGHT,BLACK_FIREBALL_FLIGHT,FIREBALL_BLACK_CHARGE,FIREBALL_IMPACT,BLACK_FIREBALL_IMPACT,LAVA_THROW_IMPACT,LAVA_CARVE_OPEN,LAVA_PRISON_OPEN,LAVA_FLOOR_OPEN,NOVA_IMPACT,NOVA_BLACK_IMPACT,NOVA_AWAKENED_RING,NOVA_BLACK_RING->true;
        default->false;
    };}
    public static boolean ice(Phase p){return p!=null&&switch(p){case ICE_LANCE_FLIGHT,ICE_LANCE_PIN,FROST_NOVA_RELEASE,FROST_WARD_FIELD,GLACIAL_SURGE_RELEASE,WHITEOUT_RELEASE->true;default->false;};}
    public static boolean iceEmission(Phase p,Renderer renderer){return ice(p)&&supports(p,renderer);}
    public static boolean spatialEmission(Phase p,Renderer renderer){return p!=null&&switch(p){case SPATIAL_FOLD_APERTURES,RIFT_ANCHOR_MARK,SPATIAL_SHEAR_RELEASE,RIFT_GATE_OPEN,RIFT_GATE_ARRIVAL,SPEED_BARRAGE_COATING,SPEED_BARRAGE_CONTACT,SPEED_DODGE_TRAIL,SPEED_THROW_FLIGHT,SPEED_VORTEX_CURRENT,SPEED_FLASH_AURA,SPEED_TORNADO_CIRCUIT,SPEED_TORNADO_FUNNEL,SPEED_MASS_CIRCUIT,SPEED_MASS_RETURN,SPEED_MASS_CONTACT,SPEED_GOD_AURA,SPEED_GOD_TRAIL->supports(p,renderer);default->false;};}
    public static boolean extraBloom(Phase p,Renderer renderer){
        return renderer==Renderer.NATIVE_PASS_SHADER&&shaderPass(p)
            ||renderer==Renderer.NATIVE_PASS_DEPTH&&supports(p,renderer);
    }
    public static double extraBloomStrength(Node n,double normalizedAge){
        if(!n.enabled()||!n.window().active(normalizedAge))return 0;
        return Math.max(0,n.emissiveMultiplier().sample(n.window().local(normalizedAge))-1);
    }
    /** Schema 7 and earlier had an implicit shader pass; preserve it without reviving deleted spatial layers. */
    public static VeilFxGraph migrateShader(VeilFxGraph graph,Phase phase){
        if(!shaderPass(phase)||graph.nodes().stream().anyMatch(n->n.renderer()==Renderer.NATIVE_PASS_SHADER))return graph;
        var template=defaults(phase).stream().filter(n->n.renderer()==Renderer.NATIVE_PASS_SHADER).findFirst().orElse(SHADER);
        if(graph.nodes().stream().filter(n->n.renderer().nativeImpact()).count()>=MAX_LAYERS)throw new IllegalArgumentException("Native impact layer budget exceeded");
        var used=new HashSet<String>();graph.nodes().forEach(n->used.add(n.id()));
        String id=template.id();int suffix=1;while(used.contains(id))id=template.id()+"_"+suffix++;
        var nodes=new ArrayList<>(graph.nodes());nodes.add(node(id,template.renderer(),template.attachment()));
        return new VeilFxGraph(graph.id(),graph.schemaVersion(),graph.durationTicks(),graph.looping(),nodes);
    }
    private static final Node CORE=node("procedural_core",Renderer.NATIVE_PASS_CORE);
    private static final Node ACCENT=node("procedural_accent",Renderer.NATIVE_PASS_ACCENT);
    /** Existing authored aggregate layers remain valid; new projects expose these actual sub-primitives. */
    public static boolean splitSpatial(Phase phase){return phase!=null&&switch(phase){
        case DOBLE_INCOMPLETE_RIGHT_CHARGE,DOBLE_INCOMPLETE_LEFT_CHARGE,DOBLE_PRIMAL_RIGHT_CHARGE,DOBLE_PRIMAL_LEFT_CHARGE,DOBLE_SUPREME_RIGHT_CHARGE,DOBLE_SUPREME_LEFT_CHARGE,DOBLE_INCOMPLETE_RIGHT_SWEEP,DOBLE_INCOMPLETE_LEFT_SWEEP,DOBLE_PRIMAL_RIGHT_SWEEP,DOBLE_PRIMAL_LEFT_SWEEP,DOBLE_SUPREME_RIGHT_SWEEP,DOBLE_SUPREME_LEFT_SWEEP,SONIDO_STEP,SONIDO_MASK,SONIDO_INCOMPLETE,SONIDO_REBIRTH,PHANTOM_SONIDO,GRAN_INCOMPLETE_CHARGE,GRAN_PRIMAL_CHARGE,GRAN_SUPREME_CHARGE,GRAN_INCOMPLETE_RELEASE,GRAN_PRIMAL_RELEASE,GRAN_SUPREME_RELEASE->true;
        case HEIAN_INCARNATION,HEIAN_MANTLE,HEIAN_FUGA_CHARGE,HEIAN_FUGA_BLACK_CHARGE,HEIAN_FUGA_TRAVEL,HEIAN_FUGA_BLACK_TRAVEL,HEIAN_FUGA_IMPACT,HEIAN_FUGA_BLACK_IMPACT,HEIAN_CLEAVE_CONTACT,HEIAN_CLEAVE_WEB,HEIAN_SLASH_VERTICAL,HEIAN_SLASH_HORIZONTAL,GRAN_CHARGE,CERO_CHARGE,DOBLE_CHARGE,DOBLE_CHARGE_ORANGE,DOBLE_CHARGE_RED,BALA_FLIGHT,BALA_INCOMPLETE_FLIGHT,BALA_REBIRTH_FLIGHT,BALA_STORM_FLIGHT,KI_BLAST_FLIGHT,SPIRIT_CHARGE,SPIRIT_FLIGHT,DISC_CHARGE,DISC_FLIGHT,QUICK_DISC_CHARGE,QUICK_DISC_FLIGHT,WHIP_TRAVEL,QUINCY_ARROW_LIGHT,QUINCY_ARROW_HEAVY,REISHI_GLIDE,DANKU_BARRIER,CHIDORI_CONTACT,REVERSE_PULSE,GETSUGA_SHIKAI,GETSUGA_BANKAI,GETSUGA_DANGAI,FULL_GETSUGA_SHIKAI,FULL_GETSUGA_BANKAI,FULL_GETSUGA_DANGAI,ICE_LANCE_FLIGHT,ICE_LANCE_PIN,FROST_NOVA_RELEASE,FROST_WARD_FIELD,GLACIAL_SURGE_RELEASE,WHITEOUT_RELEASE,FIREBALL_FLIGHT,BLACK_FIREBALL_FLIGHT,FIREBALL_IMPACT,BLACK_FIREBALL_IMPACT,NOVA_IMPACT,NOVA_BLACK_IMPACT,ROCK_THROW_IMPACT,LAVA_THROW_IMPACT,EARTH_CARVE_OPEN,LAVA_CARVE_OPEN,EARTH_PRISON_OPEN,LAVA_PRISON_OPEN,LAVA_FLOOR_OPEN,VOLCANIC_FLOOR_OPEN,LAVA_THROW_CHARGE,LAVA_THROW_TRAVEL,HR_PRESSURE_RELEASE,HR_STEP_RELEASE,HR_SKYBREAK_RELEASE,HR_RISING_RELEASE,HR_CANNON_RELEASE,HR_COUNTER_RELEASE,HR_FLASH_RELEASE,HR_METEOR_DIVE,HR_METEOR_LANDING,HR_WALL_RELEASE,HR_RUPTURE_RELEASE,HR_LIMIT_RELEASE,HR_ABSOLUTE_RISE,HR_ABSOLUTE_STEP,HR_SSS_PRESSURE_RELEASE,HR_SSS_STEP_RELEASE,HR_SSS_BRACE_RELEASE,HR_SSS_SKYBREAK_RELEASE,HR_SSS_RISING_RELEASE,HR_SSS_CANNON_RELEASE,HR_SSS_COUNTER_RELEASE,HR_SSS_FLASH_RELEASE,HR_SSS_METEOR_DIVE,HR_SSS_METEOR_LANDING,HR_SSS_WALL_RELEASE,HR_SSS_RUPTURE_RELEASE,AIR_BARRIER_FRONT,AIR_BARRIER_SHELL,AIR_VORTEX_HEAD,MEGA_TORNADO_CHARGE,TORNADO_TRAVEL,TRI_TORNADO_TRAVEL,MEGA_TORNADO_TRAVEL,COLLAPSE_FUNNEL,AIR_FIST_IMPACT,AIR_BARRIER_IMPACT,COLLAPSE_CHARGE,COLLAPSE_BURST,COLLAPSE_ECHO,TEMPEST_SECONDARY,SOUNDWAVE_PULSE,JET_STREAM_ADVANCED,SPATIAL_FOLD_APERTURES,RIFT_ANCHOR_MARK,SPATIAL_SHEAR_RELEASE,RIFT_GATE_OPEN->true;
        default->false;
    };}
    private static List<Node> buildSplitParts(Phase phase){return switch(phase){
        case SONIDO_STEP,SONIDO_MASK,SONIDO_INCOMPLETE,SONIDO_REBIRTH,PHANTOM_SONIDO->List.of(
                node("departure_silhouette",Renderer.NATIVE_PASS_CORE),
                node("movement_filaments",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),
                node("arrival_edge",Renderer.NATIVE_PASS_ACCENT));
        case HEIAN_INCARNATION->List.of(node("incarnation_gather",Renderer.NATIVE_PASS_CORE),node("incarnation_column",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("incarnation_pressure_and_sparks",Renderer.NATIVE_PASS_ACCENT));
        case HEIAN_MANTLE->List.of(node("ink_silhouette",Renderer.NATIVE_PASS_CORE),node("side_ink_layers",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("drifting_ink_scraps",Renderer.NATIVE_PASS_ACCENT));
        case HEIAN_FUGA_CHARGE,HEIAN_FUGA_BLACK_CHARGE->List.of(node("charge_core",Renderer.NATIVE_PASS_CORE),node("charge_flames",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HEIAN_FUGA_TRAVEL,HEIAN_FUGA_BLACK_TRAVEL->List.of(node("arrow_core",Renderer.NATIVE_PASS_CORE),node("arrow_head_and_tail",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("curling_exhaust",Renderer.NATIVE_PASS_ACCENT));
        case HEIAN_FUGA_IMPACT,HEIAN_FUGA_BLACK_IMPACT->List.of(node("impact_column",Renderer.NATIVE_PASS_CORE),node("impact_flame_lobes",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("impact_crown_and_rings",Renderer.NATIVE_PASS_ACCENT));
        case HEIAN_CLEAVE_CONTACT,HEIAN_CLEAVE_WEB,HEIAN_SLASH_VERTICAL,HEIAN_SLASH_HORIZONTAL->List.of(node("dark_cut_body",Renderer.NATIVE_PASS_CORE),node("luminous_cut_edge",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("volumetric_bevel",Renderer.NATIVE_PASS_ACCENT));
        case SPATIAL_FOLD_APERTURES->List.of(node("departure_aperture",Renderer.NATIVE_PASS_CORE),node("arrival_aperture",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case RIFT_ANCHOR_MARK->List.of(node("ground_seal",Renderer.NATIVE_PASS_CORE),node("upright_seal",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case SPATIAL_SHEAR_RELEASE->List.of(node("upper_tear",Renderer.NATIVE_PASS_CORE),node("lower_tear",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("cross_section",Renderer.NATIVE_PASS_ACCENT));
        case RIFT_GATE_OPEN->List.of(node("parallax_interior",Renderer.NATIVE_PASS_CORE),node("faceted_rim",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("rim_depth",Renderer.NATIVE_PASS_ACCENT));
        case COLLAPSE_CHARGE,COLLAPSE_BURST,COLLAPSE_ECHO,TEMPEST_SECONDARY,SOUNDWAVE_PULSE->List.of(node("outer_pressure_bands",Renderer.NATIVE_PASS_CORE),node("middle_pressure_bands",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("inner_pressure_bands",Renderer.NATIVE_PASS_ACCENT));
        case JET_STREAM_ADVANCED->List.of(node("primary_current",Renderer.NATIVE_PASS_CORE),node("counter_rotating_current",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case TORNADO_TRAVEL,TRI_TORNADO_TRAVEL,MEGA_TORNADO_TRAVEL,COLLAPSE_FUNNEL->List.of(node("funnel_ribbons",Renderer.NATIVE_PASS_CORE),node("funnel_filaments",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case AIR_FIST_IMPACT,AIR_BARRIER_IMPACT->List.of(node("bright_gust_rings",Renderer.NATIVE_PASS_CORE),node("teal_gust_rings",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case AIR_BARRIER_FRONT->List.of(node("inner_barrier_rings",Renderer.NATIVE_PASS_CORE),node("outer_barrier_rings",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case AIR_BARRIER_SHELL->List.of(node("bright_shell_rings",Renderer.NATIVE_PASS_CORE),node("secondary_shell_rings",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case AIR_VORTEX_HEAD->List.of(node("spiral_ribbons",Renderer.NATIVE_PASS_CORE),node("filament_strokes",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case MEGA_TORNADO_CHARGE->List.of(node("bright_gathering_rings",Renderer.NATIVE_PASS_CORE),node("teal_gathering_rings",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_PRESSURE_RELEASE->List.of(node("leading_pressure_front",Renderer.NATIVE_PASS_CORE),node("trailing_pressure_front",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_STEP_RELEASE->List.of(node("air_streaks_a",Renderer.NATIVE_PASS_CORE),node("air_streaks_b",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_SKYBREAK_RELEASE->List.of(node("lower_shockwave",Renderer.NATIVE_PASS_CORE),node("upper_shockwave",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_RISING_RELEASE->List.of(node("ascending_fronts_a",Renderer.NATIVE_PASS_CORE),node("ascending_fronts_b",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_CANNON_RELEASE->List.of(node("pressure_fronts_a",Renderer.NATIVE_PASS_CORE),node("pressure_fronts_b",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_COUNTER_RELEASE->List.of(node("ground_counter_ring",Renderer.NATIVE_PASS_CORE),node("torso_counter_ring",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_FLASH_RELEASE,HR_METEOR_DIVE,HR_WALL_RELEASE->List.of(node("displacement_front",Renderer.NATIVE_PASS_CORE),node("air_streaks",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_METEOR_LANDING->List.of(node("landing_shockwave",Renderer.NATIVE_PASS_CORE),node("rising_air_fronts",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_RUPTURE_RELEASE->List.of(node("directional_pressure_fronts",Renderer.NATIVE_PASS_CORE),node("ground_air_rings",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_LIMIT_RELEASE->List.of(node("ground_pressure_ring",Renderer.NATIVE_PASS_CORE),node("upper_pressure_ring",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_ABSOLUTE_RISE,HR_ABSOLUTE_STEP->List.of(node("ground_pressure_shell",Renderer.NATIVE_PASS_CORE),node("rising_air_shells",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case HR_SSS_PRESSURE_RELEASE,HR_SSS_STEP_RELEASE,HR_SSS_BRACE_RELEASE,HR_SSS_SKYBREAK_RELEASE,HR_SSS_RISING_RELEASE,HR_SSS_CANNON_RELEASE,HR_SSS_COUNTER_RELEASE,HR_SSS_FLASH_RELEASE,HR_SSS_METEOR_DIVE,HR_SSS_METEOR_LANDING,HR_SSS_WALL_RELEASE,HR_SSS_RUPTURE_RELEASE->List.of(node("amplified_primary_front",Renderer.NATIVE_PASS_CORE),node("amplified_secondary_detail",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("sss_pressure_shell",Renderer.NATIVE_PASS_ACCENT));
        case FIREBALL_FLIGHT,BLACK_FIREBALL_FLIGHT->List.of(node("outer_fireball",Renderer.NATIVE_PASS_CORE),node("inner_core",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case FIREBALL_IMPACT,BLACK_FIREBALL_IMPACT,NOVA_IMPACT,NOVA_BLACK_IMPACT,ROCK_THROW_IMPACT,LAVA_THROW_IMPACT,EARTH_CARVE_OPEN,LAVA_CARVE_OPEN,EARTH_PRISON_OPEN,LAVA_PRISON_OPEN,LAVA_FLOOR_OPEN,VOLCANIC_FLOOR_OPEN->List.of(node("impact_rays",Renderer.NATIVE_PASS_CORE),node("expanding_ring",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case LAVA_THROW_CHARGE,LAVA_THROW_TRAVEL->List.of(node("molten_orb",Renderer.NATIVE_PASS_CORE),node("lava_drips",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case ICE_LANCE_FLIGHT->List.of(node("central_lance",Renderer.NATIVE_PASS_CORE),node("side_crystals",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case ICE_LANCE_PIN->List.of(node("low_pin_crystals",Renderer.NATIVE_PASS_CORE),node("tall_pin_crystals",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case GLACIAL_SURGE_RELEASE->List.of(node("central_spires",Renderer.NATIVE_PASS_CORE),node("flanking_spires",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case FROST_WARD_FIELD->List.of(node("crystal_wall_faces",Renderer.NATIVE_PASS_CORE),node("vertical_crystal_ribs",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case FROST_NOVA_RELEASE->List.of(node("frost_ring",Renderer.NATIVE_PASS_CORE),node("outer_crystals",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case WHITEOUT_RELEASE->List.of(node("frost_ring",Renderer.NATIVE_PASS_CORE),node("outer_crystals",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("inner_crystals",Renderer.NATIVE_PASS_ACCENT));
        case GRAN_CHARGE,GRAN_INCOMPLETE_CHARGE,GRAN_PRIMAL_CHARGE,GRAN_SUPREME_CHARGE->List.of(node("charge_sphere",Renderer.NATIVE_PASS_CORE),node("energy_intake",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("surface_arcs",Renderer.NATIVE_PASS_ACCENT));
        case DOBLE_INCOMPLETE_RIGHT_CHARGE,DOBLE_INCOMPLETE_LEFT_CHARGE,DOBLE_PRIMAL_RIGHT_CHARGE,DOBLE_PRIMAL_LEFT_CHARGE,DOBLE_SUPREME_RIGHT_CHARGE,DOBLE_SUPREME_LEFT_CHARGE,CERO_CHARGE,DOBLE_CHARGE,DOBLE_CHARGE_ORANGE,DOBLE_CHARGE_RED->List.of(node("charge_sphere",Renderer.NATIVE_PASS_CORE),node("spiral_bands",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("energy_tails",Renderer.NATIVE_PASS_ACCENT));
        case DOBLE_INCOMPLETE_RIGHT_SWEEP,DOBLE_INCOMPLETE_LEFT_SWEEP,DOBLE_PRIMAL_RIGHT_SWEEP,DOBLE_PRIMAL_LEFT_SWEEP,DOBLE_SUPREME_RIGHT_SWEEP,DOBLE_SUPREME_LEFT_SWEEP->List.of(node("hand_muzzle",Renderer.NATIVE_PASS_CORE),node("rotating_spiral_shell",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("sweep_pressure_rings",Renderer.NATIVE_PASS_ACCENT));
        case GRAN_INCOMPLETE_RELEASE,GRAN_PRIMAL_RELEASE,GRAN_SUPREME_RELEASE->List.of(node("turbulent_shell",Renderer.NATIVE_PASS_CORE),node("helical_ribbons",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("release_pressure_and_filaments",Renderer.NATIVE_PASS_ACCENT));
        case BALA_FLIGHT,BALA_INCOMPLETE_FLIGHT,BALA_REBIRTH_FLIGHT,BALA_STORM_FLIGHT->List.of(node("projectile_core",Renderer.NATIVE_PASS_CORE),node("outer_shell",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("travel_streak",Renderer.NATIVE_PASS_ACCENT));
        case KI_BLAST_FLIGHT,SPIRIT_CHARGE,SPIRIT_FLIGHT->List.of(node("energy_sphere",Renderer.NATIVE_PASS_CORE),node("white_core",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case DISC_CHARGE,DISC_FLIGHT,QUICK_DISC_CHARGE,QUICK_DISC_FLIGHT->List.of(node("disc_faces",Renderer.NATIVE_PASS_CORE),node("serrated_rim",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case WHIP_TRAVEL->List.of(node("target_ring",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("tether_strands",Renderer.NATIVE_PASS_CORE));
        case QUINCY_ARROW_LIGHT,QUINCY_ARROW_HEAVY->List.of(node("blue_arrow_body",Renderer.NATIVE_PASS_CORE),node("white_arrow_core",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case REISHI_GLIDE->List.of(node("reishi_rings",Renderer.NATIVE_PASS_CORE),node("ground_trail",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case DANKU_BARRIER->List.of(node("barrier_face",Renderer.NATIVE_PASS_CORE),node("barrier_frame",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("scanning_bands",Renderer.NATIVE_PASS_ACCENT));
        case CHIDORI_CONTACT->List.of(node("thrust_lightning",Renderer.NATIVE_PASS_CORE),node("contact_arcs",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case REVERSE_PULSE->List.of(node("pulse_ring",Renderer.NATIVE_PASS_CORE),node("pulse_orb",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL));
        case GETSUGA_SHIKAI,GETSUGA_BANKAI,GETSUGA_DANGAI,FULL_GETSUGA_SHIKAI,FULL_GETSUGA_BANKAI,FULL_GETSUGA_DANGAI->List.of(node("crescent_body",Renderer.NATIVE_PASS_CORE),node("luminous_rim",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),node("wake_and_arrival_ring",Renderer.NATIVE_PASS_ACCENT));
        default->List.of();
    };}
    private static final Map<Phase,List<Node>> SPLIT_PARTS=makeSplitParts();
    private static Map<Phase,List<Node>> makeSplitParts(){
        var result=new EnumMap<Phase,List<Node>>(Phase.class);
        for(var phase:Phase.values())if(splitSpatial(phase))result.put(phase,buildSplitParts(phase));
        return Map.copyOf(result);
    }
    private static List<Node> splitParts(Phase phase){return SPLIT_PARTS.getOrDefault(phase,List.of());}
    public static String label(Phase phase,Node n){
        if(splitSpatial(phase)){
            if(n.renderer()==Renderer.NATIVE_PASS_SPATIAL)return n.id()+" [combined]";
            for(Node part:splitParts(phase))if(part.renderer()==n.renderer()){
                if(n.id().equals(part.id()))return n.id();
                return n.id()+" ["+part.id()+"]";
            }
        }
        if(n.renderer()==Renderer.NATIVE_PASS_PROCEDURAL_DETAIL)return n.id()+" ["+switch(phase){
            case DRAGON_CHARGE->"charge ring";case DRAGON_STRIKE->"head and horns";
            case CERO_RELEASE,CERO_POINT_BLANK,DOBLE_RELEASE,DOBLE_ORANGE,DOBLE_RED,KAME_RELEASE,KAME_SWEEP,QUICK_KAME_RELEASE,QUICK_KAME_CHANNEL->"streamers";
            default->"detail";
        }+"]";
        return n.id();
    }
    /** Bit 0 is a legacy aggregate; the other three bits select individual core/detail/accent callbacks. */
    public static int splitMask(int mask){return (mask&1)!=0?7:(mask>>1)&7;}
    /** Opt-in conversion: each original subprimitive inherits every authored channel and visibility.
     * Invalid/budget-exceeding candidates fail atomically; the combined original remains editable. */
    public static VeilFxGraph splitCombined(VeilFxGraph graph,Phase phase,int index){
        Node source=graph.nodes().get(index);
        if(!splitSpatial(phase)||source.renderer()!=Renderer.NATIVE_PASS_SPATIAL)throw new IllegalArgumentException("Select a combined native spatial layer");
        var parts=splitParts(phase);
        long nativeCount=graph.nodes().stream().filter(n->n.renderer().nativeImpact()).count();
        if(nativeCount+parts.size()-1>MAX_LAYERS)throw new IllegalArgumentException("Not enough native layer slots to split");
        var used=new HashSet<String>();graph.nodes().forEach(n->used.add(n.id()));used.remove(source.id());
        var nodes=new ArrayList<>(graph.nodes());nodes.remove(index);
        for(int i=0;i<parts.size();i++){
            var part=parts.get(i);String id=i==0?source.id():part.id();
            String base=id;int suffix=1;while(!used.add(id))id=base+"_"+suffix++;
            nodes.add(index+i,new Node(id,source.parent(),part.renderer(),source.attachment(),source.orientation(),source.material(),
                source.width(),source.height(),source.depth(),source.opacity(),source.emissiveMultiplier(),source.frameCount(),
                source.framesPerTick(),source.maxParticles(),source.spatial(),source.asset(),source.emitter(),source.window(),
                source.nativeLook(),source.enabled(),source.spatialCurves()));
        }
        return new VeilFxGraph(graph.id(),graph.schemaVersion(),graph.durationTicks(),graph.looping(),nodes);
    }
    private static List<Node> splitDefaults(Phase phase,Node... remainder){
        var nodes=new ArrayList<>(splitParts(phase));nodes.addAll(List.of(remainder));return List.copyOf(nodes);
    }
    private static final Node SHRINE_SHELL=node("barrier_shell",Renderer.NATIVE_PASS_CORE);
    private static final Node SHRINE_FLOOR=node("reflective_floor",Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);
    private static final Node SHRINE_MODEL=node("shrine_and_reflection",Renderer.NATIVE_PASS_ACCENT);
    private static final Node SHRINE_ENERGY=node("authority_energy",Renderer.NATIVE_PASS_SHADER);
    private static final Node SHRINE_CUTS=node("perimeter_and_slashes",Renderer.NATIVE_PASS_SPATIAL);
    private static final List<Node> PASS=List.of(node("spatial_geometry",Renderer.NATIVE_PASS_SPATIAL),node("animated_artwork",Renderer.NATIVE_PASS_ART),node("depth_material",Renderer.NATIVE_PASS_DEPTH),node("filament_detail",Renderer.NATIVE_PASS_FILAMENT));
    public static List<Node> defaults(){return DEFAULTS;}
    private static List<Node> originalDefaults(Phase phase){return VeilFxMoveProfiles.particleOnly(phase)?List.of(switch(phase){case OCEAN_PATH_EXPIRY->WATER_DRIPS;case WATER_PILLAR_SPRAY->WATER_SPLASH;case WATER_PILLAR_DROPS->OCEAN_FALLING_WATER;default->STEAM_VEIL_CLOUD;}):phase==Phase.FIREBALL_CHARGE_POSE?List.of(FIREBALL_FLAME,FIREBALL_DUST):held(phase)?phase==Phase.CHIDORI_HAND?CHIDORI_HAND:phase==Phase.CHIDORI_AWAKENED_HAND?CHIDORI_AWAKENED:BOW_HAND:passes(phase)?switch(phase){case HIERRO_PLATE_ORDINARY,HIERRO_PLATE_INCOMPLETE,HIERRO_PLATE_PRIMAL,HIERRO_PLATE_SUPREME->List.of(node("model_attached_plates",Renderer.NATIVE_PASS_CORE),node("model_attached_edges",Renderer.NATIVE_PASS_ACCENT));case RUPTURE_OPEN,RUPTURE_STABLE,RUPTURE_CLOSE->List.of(node("rupture_depth",Renderer.NATIVE_PASS_DEPTH),node("folded_inner_surfaces",Renderer.NATIVE_PASS_ACCENT),node("fractured_edge",Renderer.NATIVE_PASS_FILAMENT));case GARGANTA_APERTURE_OPEN,GARGANTA_APERTURE_STABLE,GARGANTA_APERTURE_CLOSE->List.of(node("rift_aperture",Renderer.NATIVE_PASS_DEPTH),node("inner_rift_material",Renderer.NATIVE_PASS_ACCENT));case HEIAN_SHRINE_FORM->List.of(SHRINE_SHELL,SHRINE_MODEL,SHRINE_CUTS);case HEIAN_SHRINE_OPEN_FORM->List.of(SHRINE_MODEL,SHRINE_CUTS);case HEIAN_SHRINE_END->List.of(SHRINE_SHELL,SHRINE_FLOOR,SHRINE_MODEL,SHRINE_CUTS);case HEIAN_SHRINE_EXPANSION,HEIAN_SHRINE_CONCENTRATION,HEIAN_SHRINE_SEALED,HEIAN_SHRINE_FURNACE->List.of(SHRINE_SHELL,SHRINE_FLOOR,SHRINE_MODEL,SHRINE_CUTS,SHRINE_ENERGY);case HEIAN_SHRINE_OPEN->List.of(SHRINE_MODEL,SHRINE_CUTS,SHRINE_ENERGY);case HEIAN_INCARNATION,HEIAN_MANTLE->splitDefaults(phase,SHADER);case HEIAN_CLEAVE_CONTACT,HEIAN_CLEAVE_WEB,HEIAN_SLASH_VERTICAL,HEIAN_SLASH_HORIZONTAL->splitDefaults(phase);case SPEED_BARRAGE_COATING,SPEED_BARRAGE_CONTACT,SPEED_DODGE_TRAIL,SPEED_THROW_FLIGHT,SPEED_VORTEX_CURRENT,SPEED_FLASH_AURA,SPEED_TORNADO_CIRCUIT,SPEED_TORNADO_FUNNEL,SPEED_MASS_CIRCUIT,SPEED_MASS_RETURN,SPEED_MASS_CONTACT,SPEED_GOD_AURA,SPEED_GOD_TRAIL->List.of(PASS.get(0));case SPIRIT_IMPACT->List.of(PASS.get(0));case HR_BRACE_RELEASE,AIR_WALK_RING,WIND_STEP_RING,JET_STREAM_STANDARD,JET_STREAM_TRAIL->List.of(PASS.get(0));case UPDRAFT_COLUMN->List.of(PASS.get(1));case STEAM_SPLIT_STREAM,STEAM_SPLIT_OPPOSITE,STEAM_SPLIT_CROSS_A,STEAM_SPLIT_CROSS_B,OCEAN_VAPOR_GATHER,OCEAN_VAPOR_COMPRESS,OCEAN_VAPOR_RELEASE->List.of(STEAM_MATERIAL);case PRESSURE_CONTRACTION,PRESSURE_EXPANSION,OCEAN_AFTER_CLOUD,OCEAN_VAPOR_AFTER_CLOUD,WATER_PILLAR_CLOUD->List.of(STEAM_MATERIAL,PASS.get(1));case TIDAL_WAVE_ORDINARY,TIDAL_WAVE_LIQUID,TIDAL_WAVE_VAPOR->List.of(WATER_MATERIAL,OCEAN_FALLING_WATER);case OCEAN_PATH_DRAW->List.of(WATER_MATERIAL,WATER_SPLASH);case WATERLUNG_TRAIL,OCEAN_PATH_LIQUID,OCEAN_PATH_VAPOR,WATER_PILLAR_SECONDARY->List.of(WATER_MATERIAL);case OCEAN_ORDINARY_GATHER,OCEAN_ORDINARY_COMPRESS,OCEAN_ORDINARY_RELEASE,OCEAN_LIQUID_GATHER,OCEAN_LIQUID_COMPRESS,OCEAN_LIQUID_RELEASE,OCEAN_LIQUID_AFTERMATH->List.of(WATER_MATERIAL,OCEAN_FALLING_WATER);case SPATIAL_FOLD_APERTURES,RIFT_ANCHOR_MARK,SPATIAL_SHEAR_RELEASE,RIFT_GATE_OPEN->splitDefaults(phase);case RIFT_GATE_ARRIVAL->List.of(PASS.get(0));case COLLAPSE_CHARGE,COLLAPSE_BURST,COLLAPSE_ECHO,TEMPEST_SECONDARY,SOUNDWAVE_PULSE->splitDefaults(phase,PASS.get(1));case JET_STREAM_ADVANCED->splitDefaults(phase);case TORNADO_TRAVEL,TRI_TORNADO_TRAVEL,MEGA_TORNADO_TRAVEL,COLLAPSE_FUNNEL->splitDefaults(phase);case AIR_FIST_IMPACT,AIR_BARRIER_IMPACT->splitDefaults(phase,PASS.get(1));case HR_PRESSURE_RELEASE,HR_STEP_RELEASE,HR_SKYBREAK_RELEASE,HR_RISING_RELEASE,HR_CANNON_RELEASE,HR_COUNTER_RELEASE,HR_FLASH_RELEASE,HR_METEOR_DIVE,HR_METEOR_LANDING,HR_WALL_RELEASE,HR_RUPTURE_RELEASE,HR_LIMIT_RELEASE,HR_ABSOLUTE_RISE,HR_ABSOLUTE_STEP,HR_SSS_PRESSURE_RELEASE,HR_SSS_STEP_RELEASE,HR_SSS_BRACE_RELEASE,HR_SSS_SKYBREAK_RELEASE,HR_SSS_RISING_RELEASE,HR_SSS_CANNON_RELEASE,HR_SSS_COUNTER_RELEASE,HR_SSS_FLASH_RELEASE,HR_SSS_METEOR_DIVE,HR_SSS_METEOR_LANDING,HR_SSS_WALL_RELEASE,HR_SSS_RUPTURE_RELEASE,AIR_BARRIER_FRONT,AIR_BARRIER_SHELL,AIR_VORTEX_HEAD,MEGA_TORNADO_CHARGE->splitDefaults(phase);case FIREBALL_FLIGHT->splitDefaults(phase,PASS.get(1),FIREBALL_FLAME,FIREBALL_DUST,SHADER);case FIREBALL_IMPACT->splitDefaults(phase,PASS.get(1),FIREBALL_DUST_RING,FIREBALL_LAVA,SHADER);case BLACK_FIREBALL_IMPACT->splitDefaults(phase,PASS.get(1),FIREBALL_DUST_RING,FIREBALL_SOUL,SHADER);case BLACK_FIREBALL_FLIGHT->splitDefaults(phase,PASS.get(1),SHADER);case FIREBALL_BLACK_CHARGE->List.of(SHADER);case NOVA_CHARGE,NOVA_BLACK_CHARGE,NOVA_FLIGHT,NOVA_BLACK_FLIGHT->List.of(PASS.get(0),PASS.get(1));case NOVA_AWAKENED_RING,NOVA_BLACK_RING->List.of(PASS.get(0),SHADER);case NOVA_IMPACT,NOVA_BLACK_IMPACT->splitDefaults(phase,PASS.get(1),SHADER);case ROCK_THROW_IMPACT,EARTH_CARVE_OPEN,EARTH_PRISON_OPEN,VOLCANIC_FLOOR_OPEN,LAVA_THROW_CHARGE,LAVA_THROW_TRAVEL->splitDefaults(phase,PASS.get(1));case LAVA_THROW_IMPACT,LAVA_CARVE_OPEN,LAVA_PRISON_OPEN,LAVA_FLOOR_OPEN->splitDefaults(phase,PASS.get(1),SHADER);case ICE_LANCE_FLIGHT,ICE_LANCE_PIN,FROST_NOVA_RELEASE,FROST_WARD_FIELD,GLACIAL_SURGE_RELEASE,WHITEOUT_RELEASE->splitDefaults(phase);case DANKU_BARRIER->splitDefaults(phase);case QUINCY_ARROW_LIGHT,QUINCY_ARROW_HEAVY,CHIDORI_CONTACT->splitDefaults(phase,PASS.get(1),PASS.get(3));case REISHI_GLIDE,REVERSE_PULSE->splitDefaults(phase,PASS.get(1));case REVERSE_SELF,REVERSE_LINK->PASS.subList(0,2);case GETSUGA_SHIKAI,GETSUGA_BANKAI,GETSUGA_DANGAI,FULL_GETSUGA_SHIKAI,FULL_GETSUGA_BANKAI,FULL_GETSUGA_DANGAI->splitDefaults(phase,PASS.get(1));case GRAN_CHARGE,GRAN_INCOMPLETE_CHARGE,GRAN_PRIMAL_CHARGE,GRAN_SUPREME_CHARGE->splitDefaults(phase);
        case DOBLE_INCOMPLETE_RIGHT_CHARGE,DOBLE_INCOMPLETE_LEFT_CHARGE,DOBLE_PRIMAL_RIGHT_CHARGE,DOBLE_PRIMAL_LEFT_CHARGE,DOBLE_SUPREME_RIGHT_CHARGE,DOBLE_SUPREME_LEFT_CHARGE->splitDefaults(phase);
        case DOBLE_INCOMPLETE_RIGHT_SWEEP,DOBLE_INCOMPLETE_LEFT_SWEEP,DOBLE_PRIMAL_RIGHT_SWEEP,DOBLE_PRIMAL_LEFT_SWEEP,DOBLE_SUPREME_RIGHT_SWEEP,DOBLE_SUPREME_LEFT_SWEEP,GRAN_INCOMPLETE_RELEASE,GRAN_PRIMAL_RELEASE,GRAN_SUPREME_RELEASE->splitDefaults(phase,PASS.get(2));case DRAGON_CHARGE,DRAGON_STRIKE->List.of(PASS.get(0),DETAIL);case CERO_RELEASE,CERO_POINT_BLANK,DOBLE_RELEASE->List.of(PASS.get(0),PASS.get(1),PASS.get(2),DETAIL);case DOBLE_ORANGE,DOBLE_RED->List.of(DETAIL,PASS.get(1),PASS.get(2));case WHIP_TRAVEL->splitDefaults(phase,PASS.get(2));case BLOOD_BEAM->List.of(PASS.get(0),PASS.get(1),PASS.get(3));case SONIDO_STEP,SONIDO_MASK,SONIDO_INCOMPLETE,SONIDO_REBIRTH,PHANTOM_SONIDO->splitDefaults(phase);case TRANSMISSION_ECHO,KAME_CHARGE,QUICK_KAME_CHARGE->PASS.subList(0,2);case DISC_CHARGE,DISC_FLIGHT,QUICK_DISC_CHARGE,QUICK_DISC_FLIGHT,CERO_CHARGE,DOBLE_CHARGE,DOBLE_CHARGE_ORANGE,DOBLE_CHARGE_RED,BALA_FLIGHT->splitDefaults(phase,PASS.get(1));case BALA_INCOMPLETE_FLIGHT,BALA_REBIRTH_FLIGHT,BALA_STORM_FLIGHT->splitDefaults(phase);case KAME_RELEASE,KAME_SWEEP,QUICK_KAME_RELEASE,QUICK_KAME_CHANNEL->List.of(PASS.get(0),PASS.get(1),PASS.get(2),DETAIL);case SPIRIT_CHARGE,SPIRIT_FLIGHT,KI_BLAST_FLIGHT->splitDefaults(phase,PASS.get(1),PASS.get(3));case GRAN_RELEASE,BLUE_STATIONARY,BLUE_ORBIT,RED_RELEASE,RED_MERGE->PASS.subList(0,3);case SPECIAL_CHARGE,PURPLE_TRAVEL,FINAL_WAVE->PASS.subList(0,2);case FINAL_CHARGE->List.of(PASS.get(1));case SPECIAL_RELEASE,PURPLE_DIRECT_CHARGE,PURPLE_DIRECT_IMPACT,PURPLE_COMBO_CHARGE,PURPLE_COMBO_IMPACT,PURPLE_NUKE_CHARGE,PURPLE_NUKE_IMPACT->List.of(PASS.get(0),PASS.get(1),PASS.get(3));case FUGA_CHARGE,FUGA_BLACK_CHARGE->List.of(PASS.get(0),SHADER);case HEIAN_FUGA_CHARGE,HEIAN_FUGA_BLACK_CHARGE,HEIAN_FUGA_TRAVEL,HEIAN_FUGA_BLACK_TRAVEL,HEIAN_FUGA_IMPACT,HEIAN_FUGA_BLACK_IMPACT->splitDefaults(phase,SHADER);case ZOLTRAAK_CIRCLE,BLACK_BEAM_BASE,BLACK_BEAM_ROSE->List.of(PASS.get(0));case FUGA_TRAVEL,FUGA_BLACK_TRAVEL,FUGA_IMPACT,FUGA_BLACK_IMPACT->List.of(PASS.get(0),PASS.get(1),SHADER);case RAIGO_FALL,RAIGO_WAVE,HAKAI_IMPACT,GOD_SPLIT_BASE,GOD_SPLIT_ROSE->List.of(PASS.get(0),PASS.get(1));case RAIGO_CHARGE,ZOLTRAAK_RELEASE->List.of(PASS.get(0),PASS.get(1),PASS.get(3));case KIRIN_DESCENT->List.of(PASS.get(0),PASS.get(3));default->throw new IllegalArgumentException("Unknown pass phase");}:vasto(phase)?switch(phase){case VASTO_CHARGE,SUDO_CERO_CHARGE,OSCURAS_CHARGE,HORN_CERO_CHARGE->CHARGE;case VASTO_RELEASE,SUDO_CERO_RELEASE,OSCURAS_RELEASE,HORN_CERO_RELEASE,POINT_BLANK_INCOMPLETE_BEAM,POINT_BLANK_PRIMAL_BEAM,POINT_BLANK_SUPREME_BEAM->RELEASE;case VASTO_PRESSURE->PRESSURE;default->AWAKEN;}:aura(phase)?saiyan(phase)?SAIYAN:AURA:jetLimbs(phase)?phase==Phase.JET_STREAM_STORM_LIMBS?JET_STORM_LIMBS:JET_LIMBS:windHand(phase)?WIND_HAND:hand(phase)?HAND:phase==Phase.FIST_INITIAL?INITIAL:phase==Phase.FIST_PENDING?PENDING:DEFAULTS;}
    private static final Map<Phase,List<Node>> PHASE_DEFAULTS=makeDefaults();
    private static List<Node> buildDefaults(Phase phase){
        var original=originalDefaults(phase);
        if(!windMaterial(phase))return original;
        var nodes=new ArrayList<>(original);nodes.add(WIND_MATERIAL);return List.copyOf(nodes);
    }
    private static Map<Phase,List<Node>> makeDefaults(){var result=new EnumMap<Phase,List<Node>>(Phase.class);for(var phase:Phase.values())if(supports(phase))result.put(phase,buildDefaults(phase));return Map.copyOf(result);}
    public static List<Node> defaults(Phase phase){return phase==null?DEFAULTS:PHASE_DEFAULTS.getOrDefault(phase,DEFAULTS);}
    private static Node node(String id,Renderer renderer){return node(id,renderer,Attachment.WORLD);}
    private static Node node(String id,Renderer renderer,Attachment attachment){
        if(!renderer.nativeImpact())throw new IllegalArgumentException("Not a native impact primitive");
        var one=Curve.constant(1);return new Node(id,null,renderer,attachment,Orientation.FIXED,null,one,one,one,one,one,1,0,0);
    }
    public static VeilFxGraph migrate(VeilFxGraph graph){return migrate(graph,Phase.FIST_DELAYED);}
    public static VeilFxGraph migrate(VeilFxGraph graph,Phase phase){
        if(graph.nodes().stream().anyMatch(n->n.renderer().nativeImpact()))return graph;
        var nodes=new ArrayList<>(graph.nodes());var used=new HashSet<String>();nodes.forEach(n->used.add(n.id()));
        for(Node n:defaults(phase)){
            String id=n.id();int i=1;while(!used.add(id))id=n.id()+"_native"+i++;
            nodes.add(node(id,n.renderer(),n.attachment()));
        }
        return new VeilFxGraph(graph.id(),graph.schemaVersion(),graph.durationTicks(),graph.looping(),nodes);
    }
    public static VeilFxGraph add(VeilFxGraph graph,Renderer renderer){return add(graph,renderer,Attachment.WORLD);}
    public static VeilFxGraph add(VeilFxGraph graph,Renderer renderer,Attachment attachment){
        if(graph.nodes().stream().filter(n->n.renderer().nativeImpact()).count()>=MAX_LAYERS)throw new IllegalArgumentException("Native impact layer budget exceeded");
        String base=java.util.stream.Stream.of(DEFAULTS,INITIAL,PENDING,HAND,WIND_HAND,JET_STORM_LIMBS,CHIDORI_AWAKENED,BOW_HAND,AURA,AWAKEN,CHARGE,RELEASE,PRESSURE,PASS,List.of(DETAIL,CORE,ACCENT,SHADER,WIND_MATERIAL,WATER_MATERIAL,STEAM_MATERIAL,FIREBALL_FLAME,FIREBALL_DUST,FIREBALL_DUST_RING,FIREBALL_LAVA,FIREBALL_SOUL,STEAM_VEIL_CLOUD,OCEAN_FALLING_WATER,WATER_SPLASH,WATER_DRIPS)).flatMap(List::stream).filter(n->n.renderer()==renderer&&n.attachment()==attachment).findFirst().orElseThrow().id();
        var used=new HashSet<String>();graph.nodes().forEach(n->used.add(n.id()));
        String id=base;int i=1;while(used.contains(id))id=base+"_"+i++;
        var nodes=new ArrayList<>(graph.nodes());nodes.add(node(id,renderer,attachment));
        return new VeilFxGraph(graph.id(),graph.schemaVersion(),graph.durationTicks(),graph.looping(),nodes);
    }
    public static boolean unmodified(VeilFxGraph graph){return unmodified(graph,Phase.FIST_DELAYED);}
    public static boolean unmodified(VeilFxGraph graph,Phase phase){
        var nativeNodes=graph.nodes().stream().filter(n->n.renderer().nativeImpact()).toList();
        if(matchesDefaults(nativeNodes,defaults(phase)))return true;
        return splitSpatial(phase)&&matchesDefaults(nativeNodes,legacySpatialDefaults(phase));
    }
    private static List<Node> legacySpatialDefaults(Phase phase){
        var nodes=new ArrayList<Node>();nodes.add(PASS.getFirst());
        for(var node:defaults(phase))if(node.renderer()!=Renderer.NATIVE_PASS_CORE&&node.renderer()!=Renderer.NATIVE_PASS_PROCEDURAL_DETAIL&&node.renderer()!=Renderer.NATIVE_PASS_ACCENT)nodes.add(node);
        return nodes;
    }
    private static boolean matchesDefaults(List<Node> nativeNodes,List<Node> defaults){
        if(nativeNodes.size()!=defaults.size())return false;
        for(int i=0;i<defaults.size();i++){
            Node actual=nativeNodes.get(i);
            Node d=defaults.get(i);if(actual.renderer()!=d.renderer()||actual.attachment()!=d.attachment()||!actual.width().equals(d.width())||!actual.height().equals(d.height())||!actual.depth().equals(d.depth())||!actual.opacity().equals(d.opacity())||!actual.emissiveMultiplier().equals(d.emissiveMultiplier())||!actual.spatial().equals(d.spatial())||!actual.window().equals(d.window())||!actual.nativeLook().equals(NativeLook.INHERIT)||!actual.enabled()||!actual.spatialCurves().isEmpty())return false;
        }
        return true;
    }
    public static Impact isolate(Impact style,Node node){
        var look=node.nativeLook();var renderer=node.renderer();
        return new Impact(renderer==Renderer.NATIVE_IMPACT_CORE?look.strength(style.core()):0,
            renderer==Renderer.NATIVE_IMPACT_STREAKS?look.strength(style.rays()):0,
            renderer==Renderer.NATIVE_IMPACT_RING?look.strength(style.ring()):0,look.reach(style.reach()),look.thickness(style.thickness()),look.count(style.count()),look.expansion(style.expansion()),look.tint(style.color()),
            renderer==Renderer.NATIVE_IMPACT_SHOCKWAVE?Math.min(1,look.strength(style.shockwave())):0);
    }
    public static Impact isolate(Impact style,Renderer renderer){
        return new Impact(renderer==Renderer.NATIVE_IMPACT_CORE?style.core():0,
            renderer==Renderer.NATIVE_IMPACT_STREAKS?style.rays():0,
            renderer==Renderer.NATIVE_IMPACT_RING?style.ring():0,style.reach(),style.thickness(),style.count(),style.expansion(),style.color(),
            renderer==Renderer.NATIVE_IMPACT_SHOCKWAVE?style.shockwave():0);
    }
}

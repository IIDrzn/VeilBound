package dev.maxmod;

/** Stable-ID balance overrides. No changes to enum order, unlock IDs or mastery credits. */
public final class TechniqueBalance {
    private TechniqueBalance() {}
    public static Spell.Tier tier(String id, Spell.Tier original) {
        return switch (id) {
            case "prospector", "ore_smelt", "lava_summon", "cleanse" -> Spell.Tier.D;
            case "flash_step", "bala", "ki_blast", "gum_pistol", "flame_fist", "crimson_edge", "sonido", "hirenkyaku", "air_fist", "water_pillar", "flame_resistance", "wind_momentum", "aerodynamic", "feather_body", "geological_affinity", "stone_skin", "mineral_affinity", "water_vapor", "shadow_sneak", "gum_rocket", "rubber_rebound", "wind_step", "ki_burst_step", "kagune_vault", "cursed_reinforcement_step", "divergent_fist", "earth_carve", "ore_extract", "ice_make_lance", "lava_walker", "soundwave_disruption", "increase_gravity" -> Spell.Tier.C;
            case "chain_lightning", "gum_bazooka", "black_whip", "solar_flare", "pesquisa", "rotate_gravity", "crescent_fang", "freezing_grasp", "air_walk" -> Spell.Tier.B;
            case "cross_fang", "point_blank_cero", "kagune_impale", "blood_regeneration", "tornado", "repel_all", "time_accelerate", "lava_carve", "lava_prison", "pressure_release" -> Spell.Tier.A;
            case "antithesis", "raigo", "super_nova", "ultimate_planetary_ball", "fuga", "mega_tornado", "tempest_sovereign", "atmospheric_collapse", "oceanic_collapse", "sudo_vasto_lorde" -> Spell.Tier.S;
            case "heian_era" -> Spell.Tier.SSS;
            default -> original;
        };
    }

    public static int cooldown(String id, int original, int floor) {
        if (original == 0) return 0;
        return switch (id) {
            case "flowing_red_scales" -> 40;
            case "air_gust" -> 60;
            case "fireball" -> 40;
            case "water_bullets" -> 40;
            case "zoltraak" -> 40;
            case "lightning_bolt" -> 45;
            case "fire_palm" -> 45;
            case "flame_blade" -> 100;
            case "ki_blast" -> 75;
            case "bala" -> 80;
            case "gum_pistol" -> 90;
            case "flame_fist" -> 120;
            case "crimson_edge" -> 120;
            case "ice_make_lance" -> 120;
            case "rock_throw" -> 100;
            case "chain_lightning" -> 140;
            case "steam_beam" -> 120;
            case "blood_beam" -> 180;
            case "crimson_binding" -> 180;
            case "kamehameha_quick" -> 140;
            case "destructo_disc_quick" -> 150;
            case "gum_gatling" -> 160;
            case "gum_bazooka" -> 200;
            case "getsuga_tensho" -> 160;
            case "flash_step_assault" -> 120;
            case "blue_impact" -> 140;
            case "red_counter" -> 180;
            case "meteor_combination" -> 200;
            case "point_blank_cero" -> 240;
            case "kagune_impale" -> 240;
            case "cero" -> 200;
            case "cero_doble" -> 260;
            case "chidori" -> 240;
            case "crescent_fang" -> 200;
            case "slicing_exorcism" -> 280;
            case "tidal_wave" -> 340;
            case "blue" -> 320;
            case "reversal_red" -> 280;
            case "black_kamehameha" -> 360;
            case "full_power_getsuga" -> 360;
            case "god_split_cut" -> 140;
            case "dragon_fist" -> 620;
            case "special_beam_cannon" -> 600;
            case "kamehameha" -> 480;
            case "destructo_disc" -> 520;
            case "gran_rey_cero" -> 600;
            case "spirit_ball" -> 600;
            case "cross_fang" -> 240;
            case "energy_barrage" -> 560;
            case "dismantle" -> 400;
            case "fuga" -> 900;
            case "super_nova" -> 900;
            case "ultimate_planetary_ball" -> 900;
            case "mega_tornado" -> 900;
            case "atmospheric_collapse" -> 900;
            case "crimson_bloom" -> 720;
            case "raigo" -> 900;
            case "kirin" -> 800;
            case "final_explosion" -> 2400;
            case "hakai" -> 1800;
            case "tornado" -> 360;
            case "tri_tornado" -> 680;
            case "repel_all" -> 360;
            case "pressure_release" -> 320;
            case "antithesis" -> 900;
            case "flash_step", "sonido", "bringer_light", "instant_transmission", "boogie_woogie", "hr_burst_step" -> original;
            default -> Math.max(original, floor);
        };
    }

    /** Raw damage multiplier, applied once before the tier power multiplier. */
    public static float rawScale(String id) {
        return switch (id) {
            case "fire_palm" -> 1.25f;
            case "zoltraak" -> 1.25f;
            case "bala" -> 0.75f;
            case "gum_pistol" -> 0.9f;
            case "flame_fist" -> 0.85f;
            case "flame_blade" -> 1.2f;
            case "cero" -> 1.25f;
            case "destructo_disc_quick" -> 1.1f;
            case "crescent_fang" -> 1.5f;
            case "slicing_exorcism" -> 1.3f;
            case "tidal_wave" -> 1.6f;
            case "point_blank_cero" -> 1.1f;
            case "dragon_fist" -> 1.3f;
            case "special_beam_cannon" -> 1.1f;
            case "energy_barrage" -> 1.2f;
            case "kirin" -> 1.15f;
            case "ultimate_planetary_ball" -> 1.5f;
            case "super_nova" -> 1.5f;
            case "atmospheric_collapse" -> 1.5f;
            case "oceanic_collapse" -> 1.5f;
            case "raigo" -> 0.85f;
            case "hakai" -> 1.35f;
            // P0 role-aware tuning: conditional close-range and underpowered impact techniques.
            case "flash_step_assault" -> 1.3f;
            case "red_counter" -> 1.25f;
            case "meteor_combination" -> 0.85f;
            case "kagune_impale" -> 1.3f;
            case "pressure_release" -> 1.35f;
            case "lava_throw" -> 1.75f;
            case "chain_lightning" -> 1.25f;
            case "reversal_red" -> 1.5f;
            case "cero_doble" -> 1.2f;
            case "gran_rey_cero" -> 0.9f;
            default -> 1f;
        };
    }

    /** Only explicitly audited single-impact handlers use the new direct-hit PvP ceiling. */
    public static boolean singleImpact(String id) {
        return switch (id) {
            case "spatial_shear", "hr_pressure_strike", "hr_skybreak", "frost_nova", "glacial_surge", "whiteout", "fire_palm", "flame_blade", "zoltraak", "crimson_edge", "slicing_exorcism", "gum_pistol", "flame_fist", "ice_make_lance", "cero", "crescent_fang", "cross_fang", "energy_barrage", "fullbring_getsuga", "bringer_kick", "dragon_fist", "dismantle", "fuga", "hakai", "final_explosion", "special_beam_cannon", "crimson_bloom", "oceanic_collapse", "ultimate_planetary_ball", "hollow_purple", "susano_form", "hollow_rebirth", "mugetsu", "spirit_ball", "fireball", "water_bullets", "rock_throw", "lava_throw", "ki_blast", "lightning_bolt", "reversal_red", "gran_rey_cero", "antithesis" -> true;
            default -> false;
        };
    }

    public static boolean supremeVariant(Spell spell) {
        return spell == Spell.CLEAVE || spell == Spell.DISMANTLE || spell == Spell.FUGA || spell == Spell.SHRINE_DOMAIN;
    }
}

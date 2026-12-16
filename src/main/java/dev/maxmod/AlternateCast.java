package dev.maxmod;

public enum AlternateCast {
    BLACK_INFERNAL(Spell.INFERNAL_MANIFESTATION, "Black Infernal Manifestation", "Transform with Black Flame after attuning to it."),
    BLACK_FIREBALL(Spell.FIREBALL, "Black Flame · Fireball", "Hurl a dark fireball that burns until its magic expires."),
    BLACK_FLAME_BLADE(Spell.FLAME_BLADE, "Black Flame · Flame Blade", "Slash with dark flames that water cannot extinguish."),
    BLACK_SPEED_DEMON(Spell.SPEED_DEMON, "Black Flame · Speed Demon", "Leave dark fire and ignite enemies on contact."),
    BLACK_SUPER_NOVA(Spell.SUPER_NOVA, "Black Flame · Super Nova", "Charge and throw a sun of black fire."),
    BLACK_FIRE_PALM(Spell.FIRE_PALM, "Black Flame · Fire Palm", "Scorch the cone with dark fire."),
    BLACK_FIRE_CLONE(Spell.FIRE_CLONE, "Black Flame · Fire Clone", "The clone attacks hostile mobs and spreads dark fire on contact."),
    BLACK_FLAME_SHIELD(Spell.FLAME_SHIELD, "Black Flame · Flame Shield", "Counter incoming hits with dark fire."),
    BLACK_FLAME_MIRAGE(Spell.FLAME_MIRAGE, "Black Flame · Flame Mirage", "Slip behind an attacker and ignite them with dark fire."),
    CROSS_CURRENT(Spell.WATER_BULLETS, "Cross Current", "Fire three water shots in a fan. Sneak-cast for a tighter, longer-range volley."),
    WIND_VAULT(Spell.UPDRAFT, "Wind Vault", "Vault across a gap with a low forward gust."),
    MUD_RAMP(Spell.MUD_WALL, "Mud Ramp", "Summon a temporary staircase in front of you."),
    AFTERSTEP(Spell.FLASH_STEP, "Afterstep", "Blink a short distance. Recast within two seconds to return."),
    SWING_LINE(Spell.BLACK_WHIP, "Swing Line", "Swing from an overhead block. Recast to release."),
    RESIDUAL_TRACE(Spell.PESQUISA, "Residual Trace", "Track a single hostile mob's recent route through walls."),
    FOURFOLD_GUARD(Spell.BLOOD_TENDRILS, "Fourfold Guard", "Longer limbs. Hold jump to stride and climb. Guard covers allies."),
    CERO_SPLIT(Spell.CERO, "Cero Split", "Fire two weaker Ceros at opposing angles."),
    KI_OVERDRIVE(Spell.KI_FLIGHT, "Ki Overdrive", "Fly much faster for eight seconds with wider turns."),
    ORBIT_BLUE(Spell.BLUE, "Maximum Blue", "Aim up to 32 blocks away. A huge gravity core orbits that point and tears up terrain."),
    FOCUS_RELEASE(Spell.BLACK_FLASH, "Focus Release", "Your next hit trades burst damage for a longer focus boost."),
    SWEEP_BEAM(Spell.KAMEHAMEHA, "Sweep Beam", "Steer a wider, weaker two-second beam while anchored."),
    BORROWED_SECONDS(Spell.THE_WORLD, "Borrowed Seconds", "Freeze nearby hostile mobs and their shots for three seconds."),
    PETAL_CYCLONE(Spell.SENBONZAKURA_KAGEYOSHI, "Petal Cyclone", "Whirl blades around the caster and pull nearby enemies inward."),
    SPIRIT_COMET(Spell.SPIRIT_BALL, "Spirit Comet", "Launch a fast, compact orb for precise hits."),
    LICHT_REGEN(Spell.HEILIG_BOGEN, "Licht Regen", "Rain spirit arrows on a marked area."),
    ULTIMATE_TILL_THE_WORLD(Spell.TILL_THE_WORLD, "Ultimate Till the World", "Till a 50 × 50 area centered on you."),
    EXPLOSIVE_STRIKE(Spell.EXPLOSIVE_TOUCH, "Explosive Strike", "Arm your next landed melee hit to blast the target."),
    REVERSE_CURSED_HEAL(Spell.REVERSE_CURSED_TECHNIQUE, "Heal Ally", "Aim at another player and hold to heal them."),
    WIDE_BEAM(Spell.KAMEHAMEHA_QUICK, "Wide Beam", "Spread the regular Kamehameha across a wider, shorter path."),
    KI_VOLLEY(Spell.KI_BLAST, "Ki Volley", "Fire three weaker blasts that fan outward."),
    TRACKING_RED(Spell.REVERSAL_RED,"Tracking Red","Mastery 5. Steer a slow Red using your aim. Recast to send it back toward you."),
    RED_SCALES_STACK(Spell.FLOWING_RED_SCALES,"Flowing Red Scales: Stack","Mastery 5. Sneak-cast or bind this alternate to enter Stack; stronger burst stats and higher Vitality upkeep."),
    REFINED_STANCE(Spell.REFINED_KAGUNE, "Switch Refined stance", "Enter long tendrils or switch between claws and tendrils while active."),
    DRAGON_STANCE(Spell.KAGUNE_DRAGON, "Switch Dragon stance", "Switch between Multi Sword Form and Sword Form after the awakening attack."),
    KAGUNE_TRAP(Spell.KAGUNE_IMPALE, "Tunneling Trap", "Use Refined Kagune’s long-tendril stance to arm a ground spike trap."),
    AMON_BERKA_PERSONAL(Spell.AMOL_BERKA,"Personal Flame Barrier","Form a circular defensive flame wall around yourself."),
    AMON_DHERRSAIQA_RELEASE(Spell.AMOL_DHERRSAIQA,"Thermal Wave","Release the sword vortex as a ranged wave."),
    AMON_PHOENIX(Spell.AMOL_AL_BADOR_SAIQA,"Six-Winged Phoenix","Mastery 5; spend 100% Thermal Saturation on a directed finisher.");

    public static boolean kaguneStanceOrTrap(Spell spell) {
        return spell == Spell.REFINED_KAGUNE || spell == Spell.KAGUNE_DRAGON || spell == Spell.KAGUNE_IMPALE;
    }

    public final Spell spell;
    public final String label;
    public final String description;

    AlternateCast(Spell spell, String label, String description) {
        this.spell = spell;
        this.label = label;
        this.description = description;
    }

    private static final AlternateCast[] BY_SPELL = new AlternateCast[Spell.values().length];
    static {
        for (AlternateCast cast : values()) BY_SPELL[cast.spell.ordinal()] = cast;
    }

    public static AlternateCast forSpell(Spell spell) { return BY_SPELL[spell.ordinal()]; }
}


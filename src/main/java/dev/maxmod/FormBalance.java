package dev.maxmod;

/** One authoritative 5-axis form profile for both client display and server calculations.
 * Mastery adds exactly one point from M1 to M5. Multi-stage forms have separate budgets. */
public final class FormBalance {
    private FormBalance() {}
    public record Stats(double power, double defense, double mobility, double coverage, double efficiency) {
        public double total() { return power+defense+mobility+coverage+efficiency; }
        public double axis(int axis) { return switch(axis) { case 0 -> power; case 1 -> defense; case 2 -> mobility; case 3 -> coverage; default -> efficiency; }; }
        public Stats grow(Stats growth, double amount) {
            return new Stats(power+growth.power*amount, defense+growth.defense*amount,
                    mobility+growth.mobility*amount, coverage+growth.coverage*amount, efficiency+growth.efficiency*amount);
        }
    }
    public record Profile(Spell.Tier tier, String label, Stats base, Stats growth, String feature) {
        public Profile {
            if (Math.abs(base.total()-budget(tier))>.0001 || Math.abs(growth.total()-1)>.0001)
                throw new IllegalArgumentException("Invalid form budget: "+label);
            for (int i=0;i<5;i++) if (base.axis(i)<0 || growth.axis(i)<0 || base.axis(i)+growth.axis(i)>(label.equals("God of Speed")&&i==2?18:5))
                throw new IllegalArgumentException("Invalid form axis: "+label);
        }
        public Stats stats(int mastery) { return base.grow(growth, (Math.clamp(mastery,1,5)-1)/4d); }
    }
    public static int budget(Spell.Tier tier) {
        return switch(tier) { case D -> 3; case C -> 5; case B -> 8; case A -> 11; case S -> 14; case SS -> 17; case SSS -> 20; };
    }
    /** Timed conventional forms; stage/resource driven and configured awakenings are explicit exceptions. */
    public record Timing(int durationSeconds,int recoverySeconds) {
        public int durationTicks(int mastery){return durationSeconds*20*(20+Math.clamp(mastery-1,0,4))/20;}
        public int recoveryTicks(int mastery){return recoverySeconds*20*(40-Math.clamp(mastery-1,0,4))/40;}
    }
    public static Timing timing(Spell spell){
        return switch(spell){
            case BLOOD_TENDRILS -> new Timing(90,20);
            case WATER_TENTACLES -> new Timing(75,30);
            case CENTIPEDE -> new Timing(90,120);
            case REFINED_KAGUNE -> new Timing(90,240);
            case KAGUNE_DRAGON,TRUE_VASTO_LORDE -> new Timing(120,1800);
            case SUPER_SAIYAN,FULLBRING_CLAD -> new Timing(55,45);
            case HOLLOWFICATION,FULLBRING_MANTLE -> new Timing(60,60);
            case BANKAI,VOLLSTANDIG,SUDO_VASTO_LORDE,THUNDER_ASCENSION,GRAVITY_SOVEREIGN,JET_STREAM -> new Timing(75,120);
            case LEGENDARY_SUPER_SAIYAN,ULTRA_INSTINCT,SUPER_SAIYAN_ROSE,HOLLOW_REBIRTH,GOD_OF_SPEED,DJINN_EQUIP_AMON -> new Timing(75,240);
            default -> null;
        };
    }
    /** One activation timer; advancement never grants extra duration. Recovery uses highest manifested stage. */
    public static Timing susanooTiming(int stage){return new Timing(75,switch(Math.clamp(stage,1,5)){case 1->20;case 2->45;case 3->60;case 4->120;default->240;});}
    /** Gears trade shorter windows for stronger burst; stage advancement is not a new activation. */
    public static Timing gearTiming(int gear){
        return switch(Math.clamp(gear,2,4)){
            case 2 -> new Timing(45,30);
            case 3 -> new Timing(35,45);
            default -> new Timing(25,90);
        };
    }
    /** stage: Susanoo I-V; Gear II-IV; Tide 1 liquid, 2 vapor. */
    public static Profile profile(Spell spell, int stage) {
        return switch(spell) {
            case FLOWING_RED_SCALES -> stage==2?new Profile(Spell.Tier.A,"Flowing Red Scales: Stack",new Stats(3,1,4,0,3),new Stats(0,0,0.5,0,0.5),"Burst speed, escalating Vitality upkeep and Blood Return recovery."):new Profile(Spell.Tier.A,"Flowing Red Scales",new Stats(2,1,3,2,3),new Stats(0.25,0,0.5,0,0.25),"Short burst enhancement; exact Blood-specific modifiers and escalating upkeep.");
            case BLOOD_TENDRILS -> new Profile(Spell.Tier.C, "Blood Tendrils", new Stats(1.5, 1.5, 1.5, 0.5, 0), new Stats(0.5, 0, 0.5, 0, 0), "Appendage lashes, climbing, guarding and aerial mobility.");
            case WATER_TENTACLES -> new Profile(Spell.Tier.B, "Water Tentacles", new Stats(2, 2, 1.5, 2, 0.5), new Stats(0, 0.5, 0, 0.5, 0), "Water appendages, guarding and double jump.");
            case SUPER_SAIYAN -> new Profile(Spell.Tier.B, "Super Saiyan", new Stats(3, 1, 2, 1, 1), new Stats(0.5, 0, 0.5, 0, 0), "Ki charge acceleration.");
            case HOLLOWFICATION -> new Profile(Spell.Tier.A, "Hollowfication", new Stats(3, 3, 2, 1, 2), new Stats(0.5, 0.5, 0, 0, 0), "Hollow combat identity and enhanced regeneration.");
            case FULLBRING_CLAD -> new Profile(Spell.Tier.B,"Clad-Type Fullbring",new Stats(2,1,3,1,1),new Stats(.5,0,.5,0,0),"Spiritual blade and Bringer Light mobility.");
            case FULLBRING_MANTLE -> new Profile(Spell.Tier.A, "Fullbring Mantle", new Stats(3, 2, 2, 3, 1), new Stats(0.5, 0, 0, 0.5, 0), "Sword energy edge and Cross Fang release.");
            case SUDO_VASTO_LORDE -> new Profile(Spell.Tier.S, "Incomplete Vasto Lorde", new Stats(4, 3, 3, 2, 2), new Stats(0.5, 0.5, 0, 0, 0), "Evolved Hollow projectiles and reserve Sonido.");
            case CENTIPEDE -> new Profile(Spell.Tier.S, "Centipede", new Stats(4, 3, 3, 3, 1), new Stats(0.5, 0, 0.5, 0, 0), "Sanity and mastery determine how many tails manifest.");
            case REFINED_KAGUNE -> stage == 2
                    ? new Profile(Spell.Tier.SS, "Refined Kagune · Tendrils", new Stats(3, 2, 4, 5, 3), new Stats(.5, 0, 0, 0, .5), "Fast long-range strikes, tunneling traps and ground spikes.")
                    : new Profile(Spell.Tier.SS, "Refined Kagune · Claws", new Stats(4.5, 4, 3, 2.5, 3), new Stats(.5, .5, 0, 0, 0), "Heavy close-range strikes and wide claw sweeps.");
            case KAGUNE_DRAGON -> stage == 2
                    ? new Profile(Spell.Tier.SSS, "Dragon · Blade", new Stats(5, 4, 4, 3, 4), new Stats(0, 0, .5, .5, 0), "Offensive blade and piercing jabs.")
                    : new Profile(Spell.Tier.SSS, "Dragon · Guard", new Stats(4, 5, 3, 4, 4), new Stats(.5, 0, 0, .5, 0), "Defensive carapace and area sweeps.");
            case BANKAI -> new Profile(Spell.Tier.S, "Bankai", new Stats(4, 2, 3, 3, 2), new Stats(0.5, 0, 0, 0.5, 0), "Zanpakuto release and spirit technique variants.");
            case INFERNAL_MANIFESTATION -> new Profile(Spell.Tier.S, "Infernal Manifestation", new Stats(4, 3, 2, 3, 2), new Stats(0.5, 0, 0, 0.5, 0), "Fire awakening, heat interactions and enhanced casts.");
            case BLACK_INFERNAL_MANIFESTATION -> new Profile(Spell.Tier.SS, "Black Infernal", new Stats(5, 4, 2, 4, 2), new Stats(0, 0.5, 0, 0, 0.5), "Black Flame awakening.");
            case THUNDER_ASCENSION -> new Profile(Spell.Tier.S, "Thunder Ascension", new Stats(3, 2, 5, 2, 2), new Stats(0.5, 0, 0, 0, 0.5), "Lightning charge and accelerated windups.");
            case GRAVITY_SOVEREIGN -> new Profile(Spell.Tier.S, "Gravity Sovereign", new Stats(3, 4, 1, 4, 2), new Stats(0, 0.5, 0, 0.5, 0), "Gravity manipulation and multi-target grasp.");
            case JET_STREAM -> new Profile(Spell.Tier.S, "Jet Stream", new Stats(3, 1, 5, 3, 2), new Stats(0, 0, 0, 0.5, 0.5), "Wind Momentum and aerial enhancements.");
            case VOLLSTANDIG -> new Profile(Spell.Tier.S, "Vollstandig", new Stats(3, 2, 4, 3, 2), new Stats(0.5, 0, 0, 0.5, 0), "Reishi wings and Quincy attack variants.");
            case MUGETSU -> new Profile(Spell.Tier.SS, "Dangai / Mugetsu", new Stats(5, 3, 3, 4, 2), new Stats(0, 0.5, 0.5, 0, 0), "Final Getsuga finisher consumes the form.");
            case HOLLOW_REBIRTH -> new Profile(Spell.Tier.SS, "Hollow Rebirth", new Stats(5, 3, 4, 3, 2), new Stats(0, 0.5, 0, 0.5, 0), "Secret rebirth and evolved Cero.");
            case HOLLOW_REHEARSAL -> new Profile(Spell.Tier.SS, "Hollow Rehearsal", new Stats(5, 3, 4, 3, 2), new Stats(0, 0.5, 0, 0.5, 0), "Creative preview of Hollow Rebirth.");
            case LEGENDARY_SUPER_SAIYAN -> new Profile(Spell.Tier.SS, "Legendary Super Saiyan", new Stats(5, 4, 2, 4, 2), new Stats(0, 0.5, 0.5, 0, 0), "Escalating combat stages and idle limitation.");
            case DJINN_EQUIP_AMON -> stage==2
                    ? new Profile(Spell.Tier.SS,"Full Djinn Equip: Amon",new Stats(4.5,3,3,4,2.5),new Stats(.5,0,.25,.25,0),"Enhanced heat absorption, magical swordsmanship and Extreme Magic.")
                    : new Profile(Spell.Tier.S,"Partial Djinn Equip: Amon",new Stats(4,3,2,3,2),new Stats(.5,0,.25,.25,0),"Blackened arms and enhanced thermal swordsmanship.");
            case GOD_OF_SPEED -> new Profile(Spell.Tier.SS,"God of Speed",new Stats(0,0,17,0,0),new Stats(0,0,1,0,0),"All form points allocated to mobility. Five sprint-built Speedforce tiers; full charge empowers one Speedster technique to SS." );
            case ULTRA_INSTINCT -> new Profile(Spell.Tier.SS, "Ultra Instinct", new Stats(4, 4, 5, 1, 3), new Stats(0.5, 0.5, 0, 0, 0), "Automatic evasion and fatigue.");
            case SUPER_SAIYAN_ROSE -> new Profile(Spell.Tier.SS, "Super Saiyan Rose", new Stats(5, 2, 4, 4, 2), new Stats(0, 0.5, 0, 0, 0.5), "Divine blade, scythe and rupture mechanics.");
            case TRUE_VASTO_LORDE -> new Profile(Spell.Tier.SSS,"True Vasto Lorde",new Stats(5,4,5,3,3),new Stats(0,.5,0,.25,.25),"Absolute Reiatsu and controlled Hollow combat.");
            case HEIAN_ERA -> new Profile(Spell.Tier.SSS, "Heian Era", new Stats(5, 3, 3, 5, 4), new Stats(0, 0.5, 0, 0, 0.5), "Supreme Shrine variants and enhanced incantations.");
            case SUSANO_FORM -> switch(Math.clamp(stage,1,5)) {
                case 1 -> new Profile(Spell.Tier.C, "Susanoo I", new Stats(0, 3, 0, 1, 1), new Stats(0, 0.5, 0, 0, 0.5), "Guardian defense; no independent guardian attack.");
                case 2 -> new Profile(Spell.Tier.B, "Susanoo II", new Stats(2, 3, 0, 2, 1), new Stats(0.5, 0.5, 0, 0, 0), "Guardian melee.");
                case 3 -> new Profile(Spell.Tier.A, "Susanoo III", new Stats(3, 4, 0, 3, 1), new Stats(0.5, 0.5, 0, 0, 0), "Alternating guardian attacks.");
                case 4 -> new Profile(Spell.Tier.S, "Susanoo IV", new Stats(4, 4, 1, 4, 1), new Stats(0, 0.5, 0, 0.5, 0), "Frontal guardian protection.");
                default -> new Profile(Spell.Tier.SS, "Perfect Susanoo", new Stats(4, 5, 1, 5, 2), new Stats(0.5, 0, 0, 0, 0.5), "Giant guardian, flight and enhanced attacks.");
            };
            case GUM_GEARS -> switch(Math.clamp(stage,2,4)) {
                case 2 -> new Profile(Spell.Tier.B, "Gear Second", new Stats(2, 1, 3, 0, 2), new Stats(0.5, 0, 0, 0, 0.5), "Fast elastic moveset.");
                case 3 -> new Profile(Spell.Tier.A, "Gear Third", new Stats(4, 2, 0, 4, 1), new Stats(0.5, 0, 0, 0.5, 0), "Giant limb moveset.");
                default -> new Profile(Spell.Tier.S, "Gear Fourth", new Stats(4, 2, 4, 3, 1), new Stats(0.5, 0, 0.5, 0, 0), "Bounded rubber moveset and enhanced impacts.");
            };
            case PRIMORDIAL_TIDE -> stage==2
                ? new Profile(Spell.Tier.S, "Primordial Tide: Vapor", new Stats(3, 2, 4, 2, 3), new Stats(0, 0, 0.5, 0, 0.5), "Vapor steam techniques and retaliation.")
                : new Profile(Spell.Tier.S, "Primordial Tide: Liquid", new Stats(3, 4, 1, 4, 2), new Stats(0, 0.5, 0, 0.5, 0), "Liquid water manipulation and control.");
            default -> null;
        };
    }
    /** Coverage uses the technique's eligible size/range path, not all geometry. */
    public static double power(Stats s, boolean pvp) { return 1+s.power*(pvp?.04:.08); }
    public static double defense(Stats s) { return 1-s.defense*.06; }
    public static double mobility(Stats s) { return s.mobility*.08; }
    public static double coverage(Stats s) { return 1+s.coverage*.06; }
    public static double efficiency(Stats s) { return 1-s.efficiency*.04; }
}

package dev.maxmod;

import java.util.List;
import java.util.Locale;

public enum PlayerClass {
    SWORDSMAN("Swordsman", "Master sword timing, parries, and wide blade attacks.", 0xe0c4a5, List.of(Spell.CLASS_DRAW_CUT, Spell.CLASS_STEEL_PARRY, Spell.CLASS_CRESCENT_EDGE, Spell.CLASS_RISING_CUT, Spell.CLASS_CROSSING_BLADES, Spell.CLASS_BLADE_STORM, Spell.CLASS_HEAVEN_SPLITTER),
            List.of(new Passive(1, "Sword Discipline", "Fully charged sword hits deal 10% more damage to mobs and 5% more in PvP."),
                    new Passive(8, "Riposte", "A successful Steel Parry empowers your next sword hit within 3 seconds for 2 bonus damage against mobs or 1 against players. This can trigger once every 8 seconds."),
                    new Passive(16, "Follow Through", "Land Draw Cut or Rising Cut on a hostile mob to refund 15% of Crescent Edge’s base cooldown. This can trigger once every 10 seconds."))),
    NINJA("Ninja", "Control distance with tricks, smoke, and quick movement.", 0xaea0f5, List.of(Spell.CLASS_WALL_KICK, Spell.CLASS_SMOKE_VEIL, Spell.CLASS_SUBSTITUTION, Spell.CLASS_SHADOW_WIRE, Spell.CLASS_CLONE_FEINT, Spell.CLASS_NIGHT_RAID, Spell.CLASS_THOUSAND_SHADOWS),
            List.of(new Passive(1, "Soft Step", "Sneaking reduces the distance at which ordinary mobs notice you by 25%. Boss detection follows its encounter rules."),
                    new Passive(8, "Safe Landing", "Wall Kick grants one landing with 50% less fall damage within 4 seconds."),
                    new Passive(16, "Vanishing Act", "Returning to your Substitution decoy grants Speed I for 2 seconds. Against mobs, it also breaks tracking until you attack or enter their detection range again."))),
    SPIRITUALIST("Spiritualist", "Read the battlefield and fight with seals and spirit wards.", 0x94e8ec, List.of(Spell.CLASS_SPIRIT_LIGHT, Spell.CLASS_SOUL_THREAD, Spell.CLASS_SPIRIT_WARD, Spell.CLASS_ECHO_WALK, Spell.CLASS_SEAL_CIRCLE, Spell.CLASS_REQUIEM_GATE, Spell.CLASS_ASTRAL_CONVERGENCE),
            List.of(new Passive(1, "Spirit Sense", "See a faint cue toward the closest hostile mob within 8 blocks while sneaking. Echo Walk shows multiple mobs and works through walls."),
                    new Passive(8, "Resonance", "Hitting a Soul Thread mark with another Spiritualist skill consumes the mark for 2 bonus damage against mobs or 1 against players. Once every 8 seconds."),
                    new Passive(16, "Warding Echo", "When Spirit Ward absorbs a hit, its recipient gains 2 absorption health for 4 seconds. Each recipient can gain this once every 15 seconds."))),
    WARDEN("Warden", "Guard teammates and control incoming attacks with barriers.", 0xe2bb6e, List.of(Spell.CLASS_BRACE, Spell.CLASS_AEGIS_STEP, Spell.CLASS_BASTION, Spell.CLASS_ESCORT, Spell.CLASS_SHIELD_BREAKER, Spell.CLASS_CITADEL, Spell.CLASS_LAST_STAND),
            List.of(new Passive(1, "Stalwart", "Take 20% less knockback from damage while actively guarding with a shield or Brace."),
                    new Passive(8, "Covering Step", "After using Aegis Step, the nearest teammate within 4 blocks gains Resistance I for 1 second. Once every 12 seconds."),
                    new Passive(16, "Reinforced Guard", "Bastion and Citadel can each absorb one additional hit. Only one of your barriers can be active at a time."))),
    ELEMENTALIST("Elementalist", "Shape terrain and alternate fire, water, wind, earth, and lightning.", 0x7be0bd, List.of(Spell.CLASS_EMBER_SPARK, Spell.CLASS_ICE_PATH, Spell.CLASS_GALE_BURST, Spell.CLASS_STONE_SPIRE, Spell.CLASS_THUNDER_FORK, Spell.CLASS_STORMFRONT, Spell.CLASS_CATACLYSM),
            List.of(new Passive(1, "Attunement", "Casting an Elementalist mobility or terrain skill grants 10% movement speed for 2 seconds. Once every 8 seconds."),
                    new Passive(8, "Thermal Cycle", "Alternate elements on successful class casts to shorten the second skill’s cooldown by 10%. Once every 12 seconds. S and SS skills are excluded."),
                    new Passive(16, "Grounded", "Your own class-created terrain and class wind effects grant fall protection until your next landing, up to 5 seconds."))),
    BRAWLER("Brawler", "Close the gap and chain punches, counters, and heavy slams.", 0xf18b72, List.of(Spell.CLASS_HEAVY_JAB, Spell.CLASS_VAULT_KICK, Spell.CLASS_COUNTER_RUSH, Spell.CLASS_GROUND_POUND, Spell.CLASS_IRON_BARRAGE, Spell.CLASS_BREAKER_STEP, Spell.CLASS_MOUNTAIN_BREAKER),
            List.of(new Passive(1, "Bare Knuckle", "Unarmed main-hand hits deal 2 bonus damage to mobs and 1 to players."),
                    new Passive(8, "Momentum", "Land three fully charged melee hits within 6 seconds to gain Speed I for 2 seconds. Once every 12 seconds."),
                    new Passive(16, "Second Wind", "A successful Counter Rush below half health grants 2 absorption health for 5 seconds. Once every 30 seconds."))),
    MARKSMAN("Marksman", "Fight at range with trick shots, volleys, and precision fire.", 0xa7d8f2, List.of(Spell.CLASS_QUICKSHOT, Spell.CLASS_FLARE_ARROW, Spell.CLASS_SNARE_SHOT, Spell.CLASS_RECOIL_SHOT, Spell.CLASS_RICOCHET, Spell.CLASS_METEOR_VOLLEY, Spell.CLASS_HORIZON_BREAKER),
            List.of(new Passive(1, "Steady Aim", "Marksman projectiles travel 15% faster after you hold aim while sneaking for 1 second."),
                    new Passive(8, "Rangefinder", "Hit a mob from at least 16 blocks with a Marksman skill to mark it for yourself for 4 seconds. Your next shot consumes the mark for 2 bonus damage."),
                    new Passive(16, "Quick Draw", "Landing a Ricochet or Snare Shot refunds 15% of Quickshot’s base cooldown. Once every 10 seconds."))),
    FIELD_MEDIC("Field Medic", "Protect your team with healing, cleanses, and rescues.", 0xa5e7ae, List.of(Spell.CLASS_FIRST_AID, Spell.CLASS_SUTURE, Spell.CLASS_TRIAGE, Spell.CLASS_REMEDY, Spell.CLASS_RESCUE_LINE, Spell.CLASS_RALLY, Spell.CLASS_SANCTUARY),
            List.of(new Passive(1, "Triage Sight", "See a small cue over visible teammates below half health within 12 blocks."),
                    new Passive(8, "Careful Dose", "When Suture or Triage restores health to a teammate below half health, it heals 1 extra health, subject to the PvP healing cap. Each recipient can benefit once every 12 seconds."),
                    new Passive(16, "Rapid Response", "Gain Speed I for 3 seconds after successfully using Rescue Line or cleansing a teammate with Remedy. Once every 15 seconds.")));

    private static final int[] LEVELS = {1, 4, 7, 10, 14, 18, 20};
    public static final int MAX_LEVEL = 20;
    public static final boolean ENABLED = false;

    public final String label;
    public final String description;
    public final int color;
    public final List<Spell> skills;
    public final List<Passive> passives;

    PlayerClass(String label, String description, int color, List<Spell> skills, List<Passive> passives) {
        this.label = label;
        this.description = description;
        this.color = color;
        this.skills = skills;
        this.passives = passives;
    }

    public record Passive(int level, String name, String description) {}

    public static int xpNeeded(int level) { return 65 + level * 15; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public int skillLevel(Spell spell) {
        int index = skills.indexOf(spell);
        return index < 0 ? Integer.MAX_VALUE : LEVELS[index];
    }

    public static PlayerClass byIndex(int index) {
        var classes = values();
        return index >= 0 && index < classes.length ? classes[index] : null;
    }
}

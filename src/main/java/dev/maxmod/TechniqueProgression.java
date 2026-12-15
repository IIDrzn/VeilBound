package dev.maxmod;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class TechniqueProgression {
    public enum Objective {
        CAST("Carry out the technique successfully"),
        KAMUI_TIME("Spend qualifying time inside your own Kamui pocket"),
        SUSANOO_COMBAT("Block hostile attacks or land manifested Susanoo attacks"),
        HIT("Land the technique on a hostile mob"),
        HIT_OR_COMBO("Hit a hostile mob or detonate a Hollow Nuke"),
        PULL("Pull a hostile mob or detonate a Hollow Nuke"),
        COUNTER("Counter an attack from a hostile mob"),
        GUARD("Reduce damage from a frontal projectile"),
        DEFLECT("Block an attack from a hostile mob"),
        INFUSE("Land a charged spirit arrow empowered by Blut Arterie"),
        MARIONETTE("Walk while the threads compensate for ordinary Slowness"),
        REVERSE("Successfully reverse damage taken from a hostile mob"),
        ACCELERATE("Accelerate crop growth or an animal's age"),
        EVADE("Break a hostile mob's pursuit while entering shadow"),
        LIGHT("Use Waylight in a genuinely dark area"),
        HEAT_EXPOSURE("Spend time near fire or lava, or while burning"),
        AIRBORNE("Travel through the air"),
        MOMENTUM("Cast with Momentum or travel at 50 Momentum or higher"),
        WARM_CAST("Use a Fire spell while Infernal Heart shortens its cooldown"),
        TILL("Turn an eligible block of soil into farmland"),
        ANCHOR("Successfully create or relocate a Waymark"),
        DETECT("Locate a target or ore within range"),
        IMPRINT("Detonate a marked item or target"),
        TRANSFER("Complete a portal transfer"),
        DISCOVER("Discover and unlock the passive"),
        REBIRTH("Survive a qualifying defeat through Hollow Rebirth"),
        DRAIN("Complete a drain that restores blood"),
        AWAKENING("Land Fire attacks or guard against hostile mobs while transformed"),
        CONTROL_FORM("Successfully use this discipline against hostile mobs while transformed"),
        DODGE("Evade a hostile attack or blink behind a hostile mob"),
        FILL("Fill an empty bucket"),
        BIND("Keep a hostile mob contained for at least one second"),
        RESTRAIN("Successfully slow a hostile mob with the binding orb"),
        SLOW("Successfully slow a hostile mob"),
        DISPLACE("Move a hostile mob with the gravity tether"),
        TENDRILS("Hit a hostile mob or guard against one with tendrils"),
        EXCAVATE("Temporarily carve eligible terrain"),
        EXTRACT("Mine a supported ore with the correct pickaxe"),
        PROCESS("Convert ore into ingots"),
        BUILD("Successfully place a temporary construct"),
        MELT("Temporarily convert solid terrain into molten blocks"),
        HEAL("Restore missing health"),
        CLEANSE("Remove a negative status effect"),
        REPAIR("Restore durability to a worn tool"),
        TRAVERSE("Finish a qualifying traversal"),
        BOSS("Land a qualifying hit on a powerful enemy"),
        FULLBRING_RECOVERY("Complete Lost Badge trials, then master Cross Fang");

        public final String label;
        Objective(String label) { this.label = label; }
    }

    public record Requirement(Spell spell, int credits) {}
    public record Milestones(int m2, int m3, int m4, int m5, int practiceInterval) {}
    public record Technique(Objective objective, List<Requirement> requirements, List<Requirement> alternatives,
                            Milestones mastery) {}

    private static final Technique DEFAULT = new Technique(Objective.CAST, List.of(), List.of(), null);
    private static final Map<Spell, Technique> TECHNIQUES = load();

    static { validate(TECHNIQUES); }

    private TechniqueProgression() {}

    public static Technique forSpell(Spell spell) {
        return TECHNIQUES.getOrDefault(spell, DEFAULT);
    }

    public static int secondaryCooldown(Spell spell, String secondary, int ticks) {
        return discipline(spell).equals(secondary) ? (ticks * 95 + 99) / 100 : ticks;
    }

    private static Map<Spell, Technique> load() {
        var techniques = new EnumMap<Spell, Technique>(Spell.class);
        try (var input = new InputStreamReader(Objects.requireNonNull(
                TechniqueProgression.class.getResourceAsStream("/veilbound/progression.json")), StandardCharsets.UTF_8)) {
            for (var entry : JsonParser.parseReader(input).getAsJsonObject().entrySet()) {
                Spell spell = byId(entry.getKey());
                var data = entry.getValue().getAsJsonObject();
                techniques.put(spell, new Technique(Objective.valueOf(data.get("objective").getAsString()),
                        requirements(spell, data.getAsJsonArray("requires")), requirements(spell, data.getAsJsonArray("requires_one_of")),
                        milestones(spell, data.getAsJsonObject("mastery"))));
            }
        } catch (java.io.IOException error) {
            throw new IllegalStateException("Could not read technique progression", error);
        }
        return Map.copyOf(techniques);
    }

    static void validate(Map<Spell, Technique> techniques) {
        for (var entry : techniques.entrySet()) {
            var spell = entry.getKey();
            var rule = entry.getValue();
            if (spell.retired()) throw new IllegalArgumentException("Progression rule for retired technique " + spell.id);
            for (var route : List.of(rule.requirements(), rule.alternatives())) {
                var seen = EnumSet.noneOf(Spell.class);
                for (var requirement : route) {
                    Spell required = requirement.spell();
                    if (required == spell || required.retired() || required.creativeOnly() && !spell.creativeOnly()
                            || requirement.credits() < 0 || requirement.credits() > required.perfectedGoal() || !seen.add(required))
                        throw new IllegalArgumentException("Invalid prerequisite " + required.id + " for " + spell.id);
                }
            }
        }
        var reachable = EnumSet.noneOf(Spell.class);
        boolean changed;
        do {
            changed = false;
            for (Spell spell : Spell.values()) {
                if (spell.retired() || reachable.contains(spell)) continue;
                var rule = techniques.getOrDefault(spell, DEFAULT);
                if (rule.requirements().stream().allMatch(requirement -> reachable.contains(requirement.spell()))
                        && (rule.alternatives().isEmpty()
                                || rule.alternatives().stream().anyMatch(requirement -> reachable.contains(requirement.spell()))))
                    changed |= reachable.add(spell);
            }
        } while (changed);
        var blocked = techniques.keySet().stream().filter(spell -> !reachable.contains(spell)).map(spell -> spell.id).toList();
        if (!blocked.isEmpty()) throw new IllegalArgumentException("Closed technique prerequisite chain: " + blocked);
    }

    private static Milestones milestones(Spell spell, com.google.gson.JsonObject data) {
        if (data == null) return null;
        var values = new Milestones(data.get("m2").getAsInt(), data.get("m3").getAsInt(),
                data.get("m4").getAsInt(), data.get("m5").getAsInt(), data.get("interval_ticks").getAsInt());
        if (values.m2 <= 0 || values.m3 <= values.m2 || values.m4 <= values.m3
                || values.m5 <= values.m4 || values.practiceInterval < 20)
            throw new IllegalArgumentException("Invalid mastery milestones for " + spell.id);
        return values;
    }

    private static List<Requirement> requirements(Spell spell, com.google.gson.JsonArray entries) {
        if (entries == null) return List.of();
        var requirements = new java.util.ArrayList<Requirement>();
        for (var value : entries) {
            String[] parts = value.getAsString().split(":", 2);
            Spell previous = byId(parts[0]);
            int credits = parts.length == 2 ? Integer.parseInt(parts[1]) : 0;
            if (previous == spell || credits < 0) throw new IllegalArgumentException(value.getAsString());
            requirements.add(new Requirement(previous, credits));
        }
        return List.copyOf(requirements);
    }

    private static Spell byId(String id) {
        for (Spell spell : Spell.values()) if (spell.id.equals(id)) return spell;
        throw new IllegalArgumentException("Unknown progression technique " + id);
    }

    public static String discipline(Spell spell) {
        if(spell.djinn())return spell.schoolLabel();
        if(spell.gumGum())return "Devil Fruit";
        if(OriginPath.isPassive(spell))return "Origins";
        return switch (spell) {
            case LAVA_SUMMON, WATER_SUMMON, GUIDING_LIGHT, TILL_THE_WORLD -> "Transmutation";
            case WAYLIGHT, WATERLUNG, FEATHERFALL, PROSPECTOR, WAYMARK, RECALL, CLEANSE,
                    MENDER, SUTURE, LOCK_ON, WATER_WALKING -> "General Magic";
            case CHIDORI, KIRIN, RAIGO, THUNDER_ASCENSION -> "Lightning";
            case BLUE, REVERSAL_RED, INFINITY, HOLLOW_PURPLE, ENLIGHTENMENT, INFINITE_VOID -> "Limitless";
            case GRAVITY_SOVEREIGN -> "Gravity";
            case RESURRECCION -> "Hollow";
            case HEIAN_ERA, CURSED_INCANTATION, CLEAVE, DISMANTLE, FUGA, SHRINE_MANIFESTATION, SHRINE_DOMAIN -> "Shrine";
            case SHADOW_CLONE_JUTSU, SHADOW_SNEAK -> "Shadow";
            case ULTIMATE_PLANETARY_BALL -> "Gravity";
            case THE_WORLD -> "Temporal";
            case RIFT_PIN -> "Spatial";
            default -> switch (spell.school()) {
                case STEAM -> "Water";
                case WIND -> "Air";
                case SPIRIT, KIDO -> "Soul Reaper";
                case KAGUNE -> "Blood";
                case CURSE -> "Cursed Energy";
                case SHARINGAN -> "Sharingan";
                case TIME -> "Temporal";
                case VAMPIRISM, HAMON -> "Vampire / Hamon";
                case ARCANE, QUIRK, STAND, WITHER, NINJUTSU -> "Independent";
                default -> spell.school().label;
            };
        };
    }
}

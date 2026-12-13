package dev.maxmod;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

public final class DisciplineStages {
    public record Milestone(Spell spell, int rank) {}
    public record Path(String discipline, List<Milestone> milestones) {}

    public static final List<Path> PATHS = load();

    private DisciplineStages() {}

    private static List<Path> load() {
        var paths = new ArrayList<Path>();
        var resource = Objects.requireNonNull(DisciplineStages.class.getResourceAsStream("/veilbound/discipline_stages.json"));
        try (var reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {
            for (var entry : JsonParser.parseReader(reader).getAsJsonObject().entrySet()) {
                var milestones = new ArrayList<Milestone>();
                for (var value : entry.getValue().getAsJsonArray()) {
                    String[] parts = value.getAsString().split(":", 2);
                    Spell spell = Spell.valueOf(parts[0]);
                    int rank = parts.length == 1 ? 1 : Integer.parseInt(parts[1]);
                    if (spell.retired() || spell.creativeOnly() || rank < 1 || rank > 5
                            || !validDiscipline(spell, entry.getKey()))
                        throw new IllegalArgumentException("Invalid stage milestone " + value + " for " + entry.getKey());
                    milestones.add(new Milestone(spell, rank));
                }
                if (milestones.size() < 4 || milestones.size() > 5)
                    throw new IllegalArgumentException("Invalid number of stages for " + entry.getKey());
                paths.add(new Path(entry.getKey(), List.copyOf(milestones)));
            }
        } catch (java.io.IOException error) {
            throw new IllegalStateException("Could not read discipline stages", error);
        }
        return List.copyOf(paths);
    }

    // Lava Summon is a Transmutation technique but remains the first Lava progression milestone.
    private static boolean validDiscipline(Spell spell, String discipline) {
        return TechniqueProgression.discipline(spell).equals(discipline)
                || (spell == Spell.LAVA_SUMMON && discipline.equals("Lava"));
    }

    static int[] snapshot(ServerPlayer player, CompoundTag book) {
        CompoundTag saved = book.getCompoundOrEmpty("discipline_stages");
        int[] stages = new int[PATHS.size()];
        for (int i = 0; i < stages.length; i++) {
            Path path = PATHS.get(i);
            if(HeavenlyRestriction.active(player)&&!path.discipline().equals("Heavenly Restriction"))continue;
            if(!HeavenlyRestriction.active(player)&&path.discipline().equals("Heavenly Restriction"))continue;
            int stage = path.discipline().equalsIgnoreCase("Gravity") || path.discipline().equalsIgnoreCase("Temporal") ? 0 : Math.clamp(saved.getIntOr(path.discipline(), 0), 0, path.milestones().size());
            while (stage < path.milestones().size()) {
                Milestone next = path.milestones().get(stage);
                if (!Spellbook.knows(player, next.spell())
                        || next.spell().disciplineMasteryRank(Spellbook.masteryCredits(player, next.spell())) < next.rank()) break;
                stage++;
            }
            saved.putInt(path.discipline(), stage);
            stages[i] = stage;
        }
        book.put("discipline_stages", saved);
        return stages;
    }
}

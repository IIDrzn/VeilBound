package dev.maxmod.client;

import dev.maxmod.MatrixRecords;
import dev.maxmod.RitualDiscovery;
import dev.maxmod.TrialSite;
import dev.maxmod.Spell;
import dev.maxmod.TechniqueProgression;
import dev.maxmod.VowKind;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

final class MatrixRecordsScreen extends MatrixScreen {
    private static final int HEIGHT = 224;
    private static final int ROWS = 6;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, HH:mm").withZone(ZoneId.systemDefault());
    private static final List<String> ARCHIVE_FILTER = List.of("All", "Entities", "Structures", "Materials", "Dimensions", "Artifacts", "Phenomena");
    private static final List<String> HISTORY_FILTER = List.of("All", "Technique", "Mastery", "Trial", "Transmutation", "Vow", "Discovery", "Title");
    private int left, top, page, filter, discipline;
    private String query = "";
    private boolean openKnowledge;
    private Button back, next;

    MatrixRecordsScreen(MatrixNavigation navigation, MatrixNavigation.Section section) {
        super(navigation, section, Component.literal(section == MatrixNavigation.Section.TITLES ? "Titles & Achievements" : section.label));
        openKnowledge = MatrixTheme.get().archiveOpenKnowledge;
    }

    @Override protected void init() {
        super.init();
        left = contentLeft();
        top = topFor(HEIGHT);
        if (section == MatrixNavigation.Section.TITLES) {
            button("Prefix / suffix", 12, 195, 100, () -> choose(MagicClient.records.equipped(), !MagicClient.records.suffix()));
            button("Clear title", 177, 195, 107, () -> choose("", MagicClient.records.suffix()));
            for (int i = 0; i < MatrixRecords.TITLES.size(); i++) {
                var entry = MatrixRecords.TITLES.get(i);
                var control = button("Equip", 224, 32 + i * 25, 59, () -> choose(entry.id(), MagicClient.records.suffix()));
                control.active = MagicClient.records.titles().contains(entry.id());
            }
            return;
        }
        var field = field(left + 12, top + 28, 124, 18, Component.literal("Search records"));
        field.setHint(Component.literal("Search…"));
        field.setValue(query);
        field.setResponder(value -> {query = value; page = 0;});
        addRenderableWidget(field);
        button(filters().get(filter) + " ▾", 141, 28, 143, () -> {
            filter = (filter + 1) % filters().size();
            page = 0;
            rebuildWidgets();
        });
        back = button("‹", 12, 193, 25, () -> page = Math.max(0, page - 1));
        next = button("›", 259, 193, 25, () -> page++);
        if (section == MatrixNavigation.Section.ARCHIVE) {
            button(openKnowledge ? "Open knowledge" : "Discovery mode", 12, 50, 126, () -> {
                openKnowledge = !openKnowledge;
                MatrixTheme.get().archiveOpenKnowledge = openKnowledge;
                MatrixTheme.get().save();
                page = 0;
                rebuildWidgets();
            });
        } else {
            button(disciplineNames().get(discipline) + " ▾", 12, 50, 126, () -> {
                discipline = (discipline + 1) % disciplineNames().size();
                page = 0;
                rebuildWidgets();
            });
        }
    }

    private List<String> filters() { return section == MatrixNavigation.Section.ARCHIVE ? ARCHIVE_FILTER : HISTORY_FILTER; }

    private static List<String> disciplineNames() {
        return java.util.stream.Stream.concat(java.util.stream.Stream.of("All disciplines"),
                VeilCodexScreen.CATALOG.stream().map(TechniqueProgression::discipline).distinct().sorted()).toList();
    }

    private Button button(String label, int x, int y, int width, Runnable action) {
        return addRenderableWidget(themed(Button.builder(Component.literal(font.plainSubstrByWidth(label, width - 6)), ignored -> action.run())
                .bounds(left + x, top + y, width, 18)));
    }

    private void choose(String id, boolean suffix) {
        ClientPacketDistributor.sendToServer(MatrixRecords.titleChoice(id, suffix));
    }

    private record Row(String main, String detail, boolean highlighted) {}

    private List<Row> rows() {
        String term = query.strip().toLowerCase(Locale.ROOT);
        String category = filters().get(filter);
        if (section == MatrixNavigation.Section.ARCHIVE) {
            return MatrixRecords.archive().stream().filter(entry -> filter == 0 || entry.category().equals(category))
                    .map(entry -> {
                        boolean known = MagicClient.records.discoveries().contains(entry.id());
                        String name = known || openKnowledge ? entry.name().getString() : "Unknown record";
                        return new Row(name, entry.category() + " · " + (known ? "Discovered" : entry.hint()), known);
                    }).filter(row -> row.main.toLowerCase(Locale.ROOT).contains(term)).toList();
        }
        String school = disciplineNames().get(discipline);
        return MagicClient.records.history().stream()
                .filter(entry -> filter == 0 || (entry.kind()==MatrixRecords.Kind.RITUAL?"Transmutation":entry.kind().name()).equalsIgnoreCase(category))
                .filter(entry -> discipline == 0 || school.equals(discipline(entry)))
                .map(entry -> new Row(eventName(entry), (entry.kind()==MatrixRecords.Kind.RITUAL?"Transmutation":entry.kind().name()) + " · " + DATE.format(Instant.ofEpochMilli(entry.when())),
                        entry.kind() == MatrixRecords.Kind.TITLE))
                .filter(row -> row.main.toLowerCase(Locale.ROOT).contains(term)).toList();
    }

    private static String discipline(MatrixRecords.Entry entry) {
        if (entry.kind() != MatrixRecords.Kind.TECHNIQUE && entry.kind() != MatrixRecords.Kind.MASTERY
                && entry.kind() != MatrixRecords.Kind.VOW) return "";
        for (Spell spell : Spell.values()) if (spell.id.equals(entry.key())) return TechniqueProgression.discipline(spell);
        return "";
    }

    static String eventName(MatrixRecords.Entry entry) {
        return switch (entry.kind()) {
            case TECHNIQUE, MASTERY, VOW -> {
                Spell spell = java.util.Arrays.stream(Spell.values()).filter(value -> value.id.equals(entry.key())).findFirst().orElse(null);
                String name = spell == null ? entry.key() : MagicClient.spellName(spell).getString();
                yield entry.kind() == MatrixRecords.Kind.MASTERY ? name + " reached M" + entry.value()
                        : entry.kind() == MatrixRecords.Kind.TECHNIQUE ? "Learned " + name
                        : entry.value() == 0 ? "Binding Vow cleared" : VowKind.byIndex(entry.value() - 1).label + " · " + name;
            }
            case TRIAL -> java.util.Arrays.stream(TrialSite.values()).filter(site -> site.getSerializedName().equals(entry.key()))
                    .map(site -> site.title().getString()).findFirst().orElse(entry.key());
            case RITUAL -> RitualDiscovery.valueOf(entry.key()).nameText().getString();
            case DISCOVERY -> MatrixRecords.archive().stream().filter(record -> record.id().equals(entry.key()))
                    .map(record -> record.name().getString()).findFirst().orElse(entry.key());
            case TITLE -> MatrixRecords.TITLES.stream().filter(value -> value.id().equals(entry.key()))
                    .map(MatrixRecords.Title::name).findFirst().orElse(entry.key());
        };
    }

    @Override public void matrixExtractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
        matrixBackground(g, left, top, 296, HEIGHT);
        g.text(font, title, left + 12, top + 11, TEXT, false);
        if (section == MatrixNavigation.Section.TITLES) {
            for (int i = 0; i < MatrixRecords.TITLES.size(); i++) {
                var title = MatrixRecords.TITLES.get(i);
                boolean earned = MagicClient.records.titles().contains(title.id());
                String suffix = title.id().equals(MagicClient.records.equipped())
                        ? MagicClient.records.suffix() ? " · Suffix" : " · Prefix" : earned ? " · Earned" : " · Locked";
                int y = top + 32 + i * 25;
                g.text(font, title.name() + suffix, left + 12, y + 1, earned ? title.color() : MUTED, false);
                g.text(font, title.requirement(), left + 12, y + 12, MUTED, false);
            }
            return;
        }
        var rows = rows();
        int pages = Math.max(1, (rows.size() + ROWS - 1) / ROWS);
        page = Math.clamp(page, 0, pages - 1);
        back.active = page > 0;
        next.active = page + 1 < pages;
        for (int i = 0; i < ROWS && page * ROWS + i < rows.size(); i++) {
            var row = rows.get(page * ROWS + i);
            int y = top + 74 + i * 19;
            g.text(font, font.plainSubstrByWidth(row.main, 266), left + 14, y, row.highlighted ? accent() : TEXT, false);
            g.text(font, font.plainSubstrByWidth(row.detail, 266), left + 14, y + 9, MUTED, false);
        }
        if (rows.isEmpty()) g.text(font, "No records match.", left + 14, top + 80, MUTED, false);
        g.centeredText(font, (page + 1) + " / " + pages, left + 148, top + 200, MUTED);
    }
}

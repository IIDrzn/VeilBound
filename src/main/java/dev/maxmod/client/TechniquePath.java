package dev.maxmod.client;

import dev.maxmod.Spell;
import dev.maxmod.TechniqueProgression;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

final class TechniquePath {
    private static final int HORIZONTAL_SPACING = 124;
    private static final int VERTICAL_SPACING = 36;
    private record Node(Spell spell, int column, int row) {}

    private final EnumMap<Spell, Node> layout = new EnumMap<>(Spell.class);
    private List<Spell> entries = List.of();
    private double zoom = 1, panX, panY;
    private int left, top;
    private static final int WIDTH = 268, HEIGHT = 102;

    void draw(GuiGraphicsExtractor g, Font font, List<Spell> techniques, int x, int y, int mouseX, int mouseY) {
        left = x;
        top = y;
        if (!entries.equals(techniques)) {
            entries = techniques;
            layout.clear();
            var levels = new EnumMap<Spell, Integer>(Spell.class);
            int[] rows = new int[entries.size()];
            for (var spell : entries) {
                int column = depth(spell, levels, EnumSet.noneOf(Spell.class));
                layout.put(spell, new Node(spell, column, rows[column]++));
            }
            reset();
        }
        g.fill(left, top, left + WIDTH, top + HEIGHT, 0xe7111625);
        g.enableScissor(left, top, left + WIDTH, top + HEIGHT);
        var hovered = hit(mouseX, mouseY);
        for (var node : layout.values()) {
            if (secret(node.spell)) continue;
            var requirements = TechniqueProgression.forSpell(node.spell);
            for (var prerequisite : requirements.requirements()) edge(g, node, prerequisite, false, hovered);
            for (var prerequisite : requirements.alternatives()) edge(g, node, prerequisite, true, hovered);
        }
        for (var node : layout.values()) {
            int nx = x(node), ny = y(node), width = nodeWidth(), height = nodeHeight();
            var spell = node.spell;
            boolean known = MagicClient.knows(spell);
            boolean secret = secret(spell);
            var requirements = TechniqueProgression.forSpell(spell);
            boolean eligible = !secret && requirements.requirements().stream().allMatch(TechniquePath::satisfies)
                    && (requirements.alternatives().isEmpty() || requirements.alternatives().stream().anyMatch(TechniquePath::satisfies));
            boolean external = !secret && (requirements.requirements().stream().anyMatch(req -> !layout.containsKey(req.spell()))
                    || requirements.alternatives().stream().anyMatch(req -> !layout.containsKey(req.spell())));
            int rank = known ? spell.disciplineMasteryRank(MagicClient.masteryUses(spell)) : 0;
            int color = rank == 5 ? 0xffefbc60 : secret ? 0xff6c718d : MatrixTheme.get().accent(spell.color);
            g.fill(nx, ny, nx + width, ny + height, spell == hovered ? 0xff393c4c : known ? 0xff242738 : 0xff1e2131);
            g.fill(nx, ny, nx + 2, ny + height, color);
            String title = secret ? "Unknown" : MagicClient.spellName(spell).getString();
            String symbol = spell.passive() ? "◇ " : spell.category == Spell.Category.FORMS ? "▣ " : spell.category == Spell.Category.ULTIMATES ? "✦ " : "";
            g.text(font, font.plainSubstrByWidth(symbol + title, width - 10), nx + 6, ny + 3, MatrixScreen.TEXT, false);
            if (height < 21) continue;
            String state = known ? MagicClient.sealed() ? "Sealed · M" + rank : "M" + rank
                    : secret ? "Undiscovered" : eligible ? "See acquisition" : "Locked";
            if (external) state += " · ↗";
            g.text(font, font.plainSubstrByWidth(state, width - 10), nx + 6, ny + 13,
                    known || eligible ? color : MatrixScreen.MUTED, false);
        }
        g.disableScissor();
    }

    private int depth(Spell spell, EnumMap<Spell, Integer> levels, EnumSet<Spell> visiting) {
        var cached = levels.get(spell);
        if (cached != null) return cached;
        if (!visiting.add(spell)) return 0;
        int depth = 0;
        for (var requirement : TechniqueProgression.forSpell(spell).requirements()) {
            Spell source = requirement.spell();
            if (entries.contains(source) && !visiting.contains(source))
                depth = Math.max(depth, 1 + depth(source, levels, visiting));
        }
        visiting.remove(spell);
        levels.put(spell, depth);
        return depth;
    }

    private void edge(GuiGraphicsExtractor g, Node target, TechniqueProgression.Requirement requirement,
            boolean optional, Spell hovered) {
        Node source = layout.get(requirement.spell());
        if (source == null || secret(source.spell)) return;
        int x1 = x(source) + nodeWidth(), x2 = x(target);
        int y1 = y(source) + nodeHeight() / 2, y2 = y(target) + nodeHeight() / 2;
        if (x2 <= x1) {
            x1 = x(source);
            x2 = x(target);
        }
        int elbow = x1 == x2 ? Math.max(left + 3, x1 - 6) : (x1 + x2) / 2;
        boolean highlight = hovered == target.spell || hovered == source.spell;
        int color = optional ? 0xff9475c9 : satisfies(requirement) ? 0xff81cbad : 0xff61708d;
        if (highlight) color = 0xff000000 | MatrixTheme.mix(color, 0xffffff, 35);
        g.horizontalLine(x1, elbow, y1, color);
        g.verticalLine(elbow, Math.min(y1, y2), Math.max(y1, y2), color);
        g.horizontalLine(elbow, x2, y2, color);
    }

    private static boolean satisfies(TechniqueProgression.Requirement requirement) {
        return MagicClient.knows(requirement.spell()) && MagicClient.masteryUses(requirement.spell()) >= requirement.credits();
    }

    private static boolean secret(Spell spell) { return VeilCodexScreen.hidden(MagicClient.knows(spell), spell); }

    boolean contains(double x, double y) { return x >= left && x < left + WIDTH && y >= top && y < top + HEIGHT; }

    Spell hit(double x, double y) {
        if (!contains(x, y)) return null;
        for (var node : layout.values()) {
            int nx = x(node), ny = y(node);
            if (x >= nx && x < nx + nodeWidth() && y >= ny && y < ny + nodeHeight()) return node.spell;
        }
        return null;
    }

    void zoom(double x, double y, double direction) {
        double next = Math.clamp(zoom * (direction > 0 ? 1.15 : 1 / 1.15), .7, 1.6);
        double factor = next / zoom;
        panX = x - left - (x - left - panX) * factor;
        panY = y - top - (y - top - panY) * factor;
        zoom = next;
        move(0, 0);
    }

    void move(double dx, double dy) {
        int columns = layout.values().stream().mapToInt(Node::column).max().orElse(0);
        int rows = layout.values().stream().mapToInt(Node::row).max().orElse(0);
        panX = Math.clamp(panX + dx, Math.min(0, WIDTH - 22 - (columns * HORIZONTAL_SPACING + 104) * zoom), 42);
        panY = Math.clamp(panY + dy, Math.min(0, HEIGHT - 17 - (rows * VERTICAL_SPACING + 25) * zoom), 30);
    }

    void focus(Spell spell) {
        var node = layout.get(spell);
        if (node == null) return;
        move(WIDTH * .5 - nodeWidth() * .5 - (x(node) - left), HEIGHT * .5 - nodeHeight() * .5 - (y(node) - top));
    }

    void reset() {
        zoom = 1;
        panX = panY = 0;
    }

    private int x(Node node) { return left + (int) Math.round(panX + (8 + node.column * HORIZONTAL_SPACING) * zoom); }
    private int y(Node node) { return top + (int) Math.round(panY + (7 + node.row * VERTICAL_SPACING) * zoom); }
    private int nodeWidth() { return (int) (104 * zoom); }
    private int nodeHeight() { return Math.max(21, (int) (25 * zoom)); }
}

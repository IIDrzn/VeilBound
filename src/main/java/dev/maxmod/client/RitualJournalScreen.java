package dev.maxmod.client;

import dev.maxmod.RitualDiscovery;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class RitualJournalScreen extends MatrixScreen {
    private static final RitualDiscovery[] ENTRIES = java.util.Arrays.stream(RitualDiscovery.values()).filter(entry -> entry != RitualDiscovery.HOLY_WATER).toArray(RitualDiscovery[]::new);
    private int page, left, top, panelWidth;
    private Button back, next;

    RitualJournalScreen(MatrixNavigation navigation) {
        super(navigation, MatrixNavigation.Section.RITUALS, Component.translatable("screen.maxmod.matrix.rituals"));
    }

    public static void open(int discoveries) {
        MatrixNavigation.openRituals(discoveries);
    }

    @Override protected void init() {
        super.init();
        panelWidth = 296;
        left = contentLeft();
        top = Math.max(4, (matrixHeight() - 188) / 2);
        back = addRenderableWidget(themed(Button.builder(Component.literal("‹"), ignored -> change(-1))
                .bounds(left + 15, top + 155, 32, 20)));
        next = addRenderableWidget(themed(Button.builder(Component.literal("›"), ignored -> change(1))
                .bounds(left + panelWidth - 47, top + 155, 32, 20)));
        change(0);
    }

    private void change(int direction) {
        page = Math.clamp(page + direction, 0, ENTRIES.length - 1);
        back.active = page > 0;
        next.active = page < ENTRIES.length - 1;
    }

    @Override public void matrixExtractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        matrixBackground(graphics, left, top, panelWidth, 188);
        graphics.text(font, title, left + 15, top + 13, TEXT, false);
        int discoveries = navigation.rituals();
        int stage = RitualDiscovery.stage(discoveries);
        String stageName = switch (stage) {
            case 1 -> "Initiate";
            case 2 -> "Practitioner";
            case 3 -> "Architect";
            case 4 -> "Transmutation Master";
            default -> "Undiscovered";
        };
        graphics.text(font, stageName, left + panelWidth - 15 - font.width(stageName), top + 13, ACCENT, false);
        graphics.fill(left + 15, top + 28, left + panelWidth - 15, top + 29, 0xff345975);
        var ritual = ENTRIES[page];
        boolean known = ritual.discovered(discoveries);
        graphics.text(font, known ? ritual.nameText() : Component.translatable("screen.maxmod.journal.unknown"),
                left + 15, top + 41, TEXT, false);
        var detail = known ? ritual.instructions() : ritual.hint();
        if (known && stage >= 3 && ritual == RitualDiscovery.SENTRY) {
            detail = detail.copy().append("\n").append(Component.translatable("screen.maxmod.journal.sentry_advanced"));
        } else if (known && stage == 4 && ritual == RitualDiscovery.WAYSTONE) {
            detail = detail.copy().append("\n").append(Component.translatable("screen.maxmod.journal.waystone_advanced"));
        }
        if (known) graphics.text(font, Component.translatable("screen.maxmod.journal.chalk", ritual.chalk),
                left + 15, top + 57, ACCENT, false);
        int lineY = top + (known ? 73 : 60);
        for (var line : font.split(detail, panelWidth - 30)) {
            graphics.text(font, line, left + 15, lineY, MUTED, false);
            lineY += 11;
        }
        var count = Component.translatable("screen.maxmod.journal.count", page + 1,
                ENTRIES.length, Integer.bitCount(discoveries & ~(1 << RitualDiscovery.HOLY_WATER.ordinal())));
        graphics.text(font, count, left + (panelWidth - font.width(count)) / 2, top + 162, MUTED, false);
    }
}

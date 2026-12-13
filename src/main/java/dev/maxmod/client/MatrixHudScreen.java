package dev.maxmod.client;

import dev.maxmod.Spell;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

final class MatrixHudScreen extends MatrixScreen {
    private static final int HEIGHT = 232;
    private static final int PREVIEW_W = 268, PREVIEW_H = 109;
    private static final Spell[] EXAMPLES = {Spell.FIREBALL, Spell.WATER_BULLETS, Spell.UPDRAFT, Spell.FLASH_STEP, Spell.MUD_WALL};
    private int left, top;
    private double offsetX, offsetY;
    private boolean dragging;

    MatrixHudScreen(MatrixNavigation navigation) {
        super(navigation, MatrixNavigation.Section.SETTINGS, Component.literal("Combat HUD"));
    }

    @Override protected void init() {
        super.init();
        left = contentLeft();
        top = topFor(HEIGHT);
        var theme = MatrixTheme.get();
        var settings = theme.hud();
        var presets = MatrixHudLayout.Preset.values();
        for (int index = 0; index < presets.length; index++) {
            var preset = presets[index];
            String name = preset.name().charAt(0) + preset.name().substring(1).toLowerCase(java.util.Locale.ROOT);
            var button = themed(Button.builder(Component.literal(name), ignored -> {
                theme.hudPreset = preset;
                rebuildWidgets();
            }).bounds(left + 12 + index % 3 * 91, top + 24 + index / 3 * 19, 87, 17));
            button.active = preset != theme.hudPreset;
            addRenderableWidget(button);
        }
        percentage("Spacing", left + 12, top + 177, 132, () -> settings.spacing, value -> settings.spacing = value);
        percentage("Size", left + 151, top + 177, 132, () -> settings.size, value -> settings.size = value);
        percentage("Opacity", left + 12, top + 198, 132, () -> settings.opacity, value -> settings.opacity = value);
        addRenderableWidget(themed(Button.builder(Component.literal("Reset layout"), ignored -> {
            theme.hudLayouts.remove(theme.hudPreset);
            rebuildWidgets();
        }).bounds(left + 151, top + 198, 132, 18)));
        addRenderableWidget(themed(Button.builder(Component.literal("Lock: " + theme.lockStyle().label), ignored -> {
            theme.lockStyle=theme.lockStyle().next();theme.save();rebuildWidgets();
        }).bounds(left + 105, top + 4, 117, 16)));
        addRenderableWidget(themed(Button.builder(Component.literal("Back"), ignored ->
                minecraft.setScreenAndShow(new MatrixSettingsScreen(navigation))).bounds(left + 226, top + 4, 57, 16)));
    }

    @Override public void removed() { MatrixTheme.get().save(); }

    @Override public boolean matrixMouseClicked(MouseButtonEvent event, boolean twice) {
        if (super.matrixMouseClicked(event, twice)) return true;
        if (event.button() != 0 || event.x() < left + 14 || event.x() >= left + 14 + PREVIEW_W
                || event.y() < top + 64 || event.y() >= top + 64 + PREVIEW_H) return false;
        dragging = true;
        offsetX = MatrixTheme.get().hud().x;
        offsetY = MatrixTheme.get().hud().y;
        return true;
    }

    @Override public boolean matrixMouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.matrixMouseDragged(event, dx, dy);
        offsetX = Math.clamp(offsetX + dx * 100 / PREVIEW_W, -90, 90);
        offsetY = Math.clamp(offsetY + dy * 100 / PREVIEW_H, -90, 90);
        MatrixTheme.get().hud().x = (int) Math.round(offsetX);
        MatrixTheme.get().hud().y = (int) Math.round(offsetY);
        return true;
    }

    @Override public boolean matrixMouseReleased(MouseButtonEvent event) {
        if (!dragging) return super.matrixMouseReleased(event);
        dragging = false;
        return true;
    }

    @Override public void matrixExtractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
        matrixBackground(g, left, top, 296, HEIGHT);
        g.text(font, title, left + 12, top + 10, TEXT, false);
        int x = left + 14, y = top + 64;
        var theme = MatrixTheme.get();
        var settings = theme.hud();
        g.fill(x, y, x + PREVIEW_W, y + PREVIEW_H, 0xff111929);
        g.centeredText(font, "Drag to move the technique group", x + PREVIEW_W / 2, y + 4, MUTED);
        LockReticle.draw(g,font,x+PREVIEW_W/2,y+36,theme.lockStyle(),Component.literal("Target"),.75f,15,20);
        g.enableScissor(x, y, x + PREVIEW_W, y + PREVIEW_H);
        g.pose().pushMatrix().translate(x, y).scale(.72f);
        for (int i = 0; i < Spell.SLOT_COUNT; i++) {
            Spell spell = MagicClient.spell(i);
            MagicClient.drawPreviewSlot(g, font, i, spell == null ? EXAMPLES[i] : spell, Spell.SLOT_COUNT,
                    Math.round(PREVIEW_W / .72f), Math.round(PREVIEW_H / .72f));
        }
        g.pose().popMatrix();
        g.disableScissor();
    }
}

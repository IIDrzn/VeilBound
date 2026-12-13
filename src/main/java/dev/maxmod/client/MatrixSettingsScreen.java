package dev.maxmod.client;

import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

final class MatrixSettingsScreen extends MatrixScreen {
    private static final int HEIGHT = 228;
    private int left, top;
    private final EditBox[] colors = new EditBox[3];

    MatrixSettingsScreen(MatrixNavigation navigation) {
        super(navigation, MatrixNavigation.Section.SETTINGS, Component.literal("Settings"));
    }

    @Override protected void init() {
        super.init();
        left = contentLeft();
        top = topFor(HEIGHT);
        addRenderableWidget(themed(Button.builder(Component.literal("Combat HUD"), ignored ->
                minecraft.setScreenAndShow(new MatrixHudScreen(navigation)))
                .bounds(left + 182, top + 5, 101, 17)));
        addRenderableWidget(themed(Button.builder(Component.literal("VFX"), ignored ->
                minecraft.setScreenAndShow(new MatrixVfxScreen(navigation))).bounds(left+122,top+5,56,17)));
        var theme = MatrixTheme.get();
        var palettes = MatrixTheme.Palette.values();
        for (int index = 0; index < palettes.length; index++) {
            var choice = palettes[index];
            var button = addRenderableWidget(themed(Button.builder(Component.literal(choice.label), ignored -> {
                theme.choose(choice);
                theme.save();
                rebuildWidgets();
            }).bounds(left + 12 + index % 4 * 69, top + 26 + index / 4 * 20, 65, 18)));
            button.active = theme.palette != choice;
        }
        makeColor(0, "Primary", theme.primary, value -> theme.primary = value);
        makeColor(1, "Secondary", theme.secondary, value -> theme.secondary = value);
        makeColor(2, "Background", theme.background, value -> theme.background = value);
        percentage("Panel", left + 12, top + 111, 132, () -> theme.panelOpacity, value -> theme.panelOpacity = value);
        percentage("Borders", left + 152, top + 111, 132, () -> theme.borderOpacity, value -> theme.borderOpacity = value);
        percentage("Glow", left + 12, top + 132, 132, () -> theme.glow, value -> theme.glow = value);
        percentage("Dimming", left + 152, top + 132, 132, () -> theme.dimming, value -> theme.dimming = value);
        percentage("Animation", left + 12, top + 153, 132, () -> theme.animation, value -> theme.animation = value);
        addRenderableWidget(themed(Button.builder(Component.literal("Blur " + (theme.blur ? "on" : "off")), ignored -> {
            theme.blur = !theme.blur;
            rebuildWidgets();
        }).bounds(left + 152, top + 153, 132, 18)));
        addRenderableWidget(themed(Button.builder(Component.literal(theme.disciplineAccents ? "Discipline accents" : "Theme accents"),
                ignored -> {
                    theme.disciplineAccents = !theme.disciplineAccents;
                    rebuildWidgets();
                }).bounds(left + 12, top + 183, 132, 19)));
        addRenderableWidget(themed(Button.builder(Component.literal("Reset appearance"), ignored -> {
            MatrixTheme.reset();
            rebuildWidgets();
        }).bounds(left + 152, top + 183, 132, 19)));
        addRenderableWidget(themed(Button.builder(Component.literal(theme.shoulderCamera ? "Shoulder cam" : "Vanilla cam"), ignored -> {
            theme.shoulderCamera=!theme.shoulderCamera;theme.save();rebuildWidgets();
        }).bounds(left+12,top+206,88,17)));
        addRenderableWidget(themed(Button.builder(Component.literal(theme.leftShoulder ? "Left side" : "Right side"), ignored -> {
            theme.leftShoulder=!theme.leftShoulder;theme.save();rebuildWidgets();
        }).bounds(left+104,top+206,76,17)));
        addRenderableWidget(themed(Button.builder(Component.literal(theme.progressNotices ? "Notices on" : "Notices off"), ignored -> {
            theme.progressNotices = !theme.progressNotices;
            rebuildWidgets();
        }).bounds(left + 185, top + 206, 98, 17)));
    }

    private void makeColor(int index, String label, int rgb, java.util.function.IntConsumer apply) {
        var field = colors[index] = field(left + 12 + index * 92, top + 87, 84, 17, Component.literal(label));
        field.setMaxLength(7);
        field.setValue(String.format(Locale.ROOT, "#%06X", rgb & 0xffffff));
        field.setResponder(input -> {
            String hex = input.startsWith("#") ? input.substring(1) : input;
            if (!hex.matches("[0-9a-fA-F]{6}")) {
                field.setTextColor(0xffff9494);
                return;
            }
            field.setTextColor(TEXT);
            MatrixTheme.get().choose(MatrixTheme.Palette.CUSTOM);
            apply.accept(Integer.parseInt(hex, 16));
        });
        addRenderableWidget(field);
    }

    @Override public void removed() { MatrixTheme.get().save(); }

    @Override public void matrixExtractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
        matrixBackground(g, left, top, 296, HEIGHT);
        g.text(font, title, left + 12, top + 11, TEXT, false);
        g.text(font, "Primary", left + 12, top + 76, accent(), true);
        g.text(font, "Secondary", left + 104, top + 76, MUTED, true);
        g.text(font, "Background", left + 196, top + 76, MUTED, true);

    }
}

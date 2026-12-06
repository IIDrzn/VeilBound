package dev.maxmod.client;

import dev.maxmod.MagicNetwork;
import dev.maxmod.PlayerClass;
import dev.maxmod.Spell;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

final class ClassScreen extends Screen {
    private static final int PAPER = 0xfff0ddba;
    private static final int MUTED = 0xffc3b5cb;
    private static final int GOLD = 0xffd5a96e;
    private final Screen parent;
    private PlayerClass selection;
    private int left;
    private int top;
    private int widthOfPanel;
    private Button confirm;
    private int details;

    ClassScreen(Screen parent) {
        super(Component.literal(parent == null ? "Choose your class" : "Class progression"));
        this.parent = parent;
        selection = MagicClient.playerClass();
    }

    boolean choosing() { return parent == null; }

    @Override
    protected void init() {
        widthOfPanel = Math.min(width - 12, 330);
        left = (width - widthOfPanel) / 2;
        top = Math.max(3, (height - 203) / 2);
        if (choosing()) {
            int cell = (widthOfPanel - 30) / 2;
            for (PlayerClass playerClass : PlayerClass.values()) {
                int index = playerClass.ordinal();
                button(playerClass.label, left + 12 + (index % 2) * (cell + 6), top + 28 + (index / 2) * 22,
                        cell, playerClass, b -> {
                    selection = playerClass;
                    confirm.active = true;
                    confirm.setMessage(Component.literal("Choose " + selection.label));
                });
            }
            confirm = button(selection == null ? "Choose a class" : "Choose " + selection.label, left + 12, top + 172,
                    widthOfPanel - 24, null, b -> {
                        if (selection != null) ClientPacketDistributor.sendToServer(new MagicNetwork.ClassChoice(selection.ordinal()));
                    });
            confirm.active = selection != null;
        } else {
            button("Skills", left + 12, top + 28, 72, null, b -> details = 0);
            button("Passives", left + 88, top + 28, 72, null, b -> details = 1);
            button("Back", left + widthOfPanel - 69, top + 28, 57, null, b -> onClose());
        }
    }

    private Button button(String label, int x, int y, int size, PlayerClass option, Button.OnPress press) {
        return addRenderableWidget(new Button(x, y, size, 19, Component.literal(label), press, java.util.function.Supplier::get) {
            @Override
            protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick) {
                boolean selected = option != null && option == selection || !choosing()
                        && (label.equals("Skills") && details == 0 || label.equals("Passives") && details == 1);
                int accent = option == null ? GOLD : 0xff000000 | option.color;
                int background = active && (selected || isHoveredOrFocused()) ? 0xff433752 : 0xff292137;
                graphics.fill(x, y, x + size, y + 19, background);
                graphics.fill(x, y, x + (selected ? 3 : 1), y + 19, active ? accent : 0xff645664);
                graphics.centeredText(font, getMessage(), x + size / 2, y + 6, active ? PAPER : MUTED);
            }
        });
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xc0110e19);
        g.fill(left, top, left + widthOfPanel, top + 200, GOLD);
        g.fillGradient(left + 1, top + 1, left + widthOfPanel - 1, top + 199, 0xff292137, 0xff191522);
        g.text(font, title, left + 12, top + 10, PAPER, false);
        if (choosing()) {
            if (selection == null) {
                g.text(font, "Select a class to see how it plays.", left + 12, top + 130, MUTED, false);
            } else {
                g.text(font, selection.label, left + 12, top + 123, color(), false);
                wrap(g, selection.description, top + 136, MUTED);
                wrap(g, "Starting skill · " + selection.skills.getFirst().nameText().getString(), top + 155, PAPER);
            }
        } else if (selection != null) {
            String level = selection.label + " · Level " + MagicClient.classLevel();
            g.text(font, level, left + widthOfPanel - 12 - font.width(level), top + 10, color(), false);
            if (details == 0) {
                int y = top + 55;
                for (Spell spell : selection.skills) {
                    int unlock = selection.skillLevel(spell);
                    boolean known = MagicClient.knows(spell);
                    g.text(font, "Lv " + unlock + "  ·  " + spell.tier + "  ·  "
                            + (known ? spell.nameText().getString() : "Locked"), left + 12, y, known ? PAPER : MUTED, false);
                    y += 19;
                }
            } else {
                int y = top + 55;
                for (PlayerClass.Passive passive : selection.passives) {
                    boolean known = MagicClient.classLevel() >= passive.level();
                    g.text(font, "Lv " + passive.level() + "  ·  " + (known ? passive.name() : "Locked"),
                            left + 12, y, known ? PAPER : MUTED, false);
                    y += known ? 14 + wrap(g, passive.description(), y + 13, MUTED) : 22;
                }
            }
        }
    }

    private int wrap(GuiGraphicsExtractor g, String text, int y, int color) {
        var lines = font.split(Component.literal(text), widthOfPanel - 24);
        for (int i = 0; i < lines.size(); i++) g.text(font, lines.get(i), left + 12, y + i * 10, color, false);
        return lines.size() * 10;
    }

    private int color() { return 0xff000000 | selection.color; }

    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean shouldCloseOnEsc() { return !choosing(); }
    @Override public void onClose() { if (parent != null) minecraft.setScreenAndShow(parent); }
}

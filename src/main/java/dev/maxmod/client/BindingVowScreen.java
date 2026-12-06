package dev.maxmod.client;

import dev.maxmod.MagicNetwork;
import dev.maxmod.Spell;
import dev.maxmod.VowKind;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

final class BindingVowScreen extends MatrixScreen {
    private static final int PAGE_SIZE = 5;
    private static final int INK = 0xff282136;
    private static final int ACCENT = 0xffd5a96e;
    private static final int PAPER = 0xfff0ddba;
    private final Button[] rows = new Button[PAGE_SIZE];
    private final Button[] terms = new Button[VowKind.values().length];
    private List<Spell> choices = List.of();
    private VowKind selectedKind = VowKind.SHORT_TERM;
    private Spell choice;
    private final FilterDropdown<Spell.School> dropdown = new FilterDropdown<>(value -> value == null ? "All schools" : value.label);
    private Spell.School school;
    private Button filter;
    private Button activate;
    private Button previous;
    private Button next;
    private int page;
    private int left;
    private int top;
    private int panelWidth;

    BindingVowScreen(MatrixNavigation navigation) {
        super(navigation, MatrixNavigation.Section.VOWS, Component.literal("Binding Vows"));
    }

    @Override protected void init() {
        super.init();
        dropdown.close();
        panelWidth = 296;
        left = contentLeft();
        top = Math.max(4, (height - 220) / 2);
        int tabWidth = (panelWidth - 32) / terms.length;
        for (VowKind kind : VowKind.values()) {
            terms[kind.ordinal()] = button(kind.label, 12 + kind.ordinal() * (tabWidth + 4), 24, tabWidth,
                    () -> chooseKind(kind));
        }
        for (int index = 0; index < PAGE_SIZE; index++) {
            int row = index;
            rows[index] = button("", 12, 71 + index * 16, panelWidth - 24, () -> {
                choice = at(row);
                updateRows();
            });
        }
        previous = button("<", 12, 154, 25, () -> { page--; updateRows(); });
        next = button(">", panelWidth - 37, 154, 25, () -> { page++; updateRows(); });
        activate = button("Activate", 12, 185, panelWidth - 94,
                () -> ClientPacketDistributor.sendToServer(new MagicNetwork.VowChoice(selectedKind.ordinal(), choice.ordinal())));
        filter = button("All schools", panelWidth - 116, 5, 104, () -> dropdown.toggle(filter.getX(), filter.getY() + 15, filter.getWidth(),
                Arrays.stream(Spell.values()).filter(spell -> MagicClient.knows(spell) && selectedKind.allows(spell))
                        .map(Spell::school).distinct().sorted().toList(), school));
        refreshChoices();
    }

    private void chooseKind(VowKind kind) {
        if (selectedKind != kind) choice = null;
        selectedKind = kind;
        page = 0;
        refreshChoices();
    }

    private void refreshChoices() {
        choices = Arrays.stream(Spell.values()).filter(spell -> MagicClient.knows(spell) && selectedKind.allows(spell))
                .filter(spell -> school == null || spell.school() == school).toList();
        if (choice != null && !choices.contains(choice)) choice = null;
        page = Math.clamp(page, 0, pages() - 1);
        filter.setMessage(Component.literal((school == null ? "All schools" : school.label) + "  ▾"));
        updateRows();
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int x, int y, float tick) {
        super.extractRenderState(g, dropdown.isOpen() ? -1 : x, dropdown.isOpen() ? -1 : y, tick);
        dropdown.draw(g, font, x, y, school);
    }

    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        return dropdown.click(event.x(), event.y(), this::selectSchool) || super.mouseClicked(event, doubleClick);
    }

    private void selectSchool(Spell.School selected) {
        school = selected;
        choice = null;
        chooseKind(selectedKind);
    }

    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        return dropdown.key(event, this::selectSchool) || super.keyPressed(event);
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        return dropdown.scroll(vertical) || super.mouseScrolled(x, y, horizontal, vertical);
    }

    private Spell at(int row) {
        int index = page * PAGE_SIZE + row;
        return index < choices.size() ? choices.get(index) : null;
    }

    private Button button(String label, int x, int y, int size, Runnable action) {
        return addRenderableWidget(new Button(left + x, top + y, size, 15, Component.literal(label),
                ignored -> action.run(), java.util.function.Supplier::get) {
            @Override protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float ticks) {
                int x = getX(), y = getY();
                boolean highlighted = this == terms[(MagicClient.vowKind() == null ? selectedKind : MagicClient.vowKind()).ordinal()];
                control(graphics, x, y, getWidth(), getHeight(), active || highlighted, highlighted || isHoveredOrFocused());
                graphics.centeredText(font, getMessage(), x + getWidth() / 2, y + 3,
                        highlighted ? ACCENT : active ? PAPER : 0xff98899f);
            }
        });
    }

    private int pages() { return Math.max(1, (choices.size() + PAGE_SIZE - 1) / PAGE_SIZE); }

    private void updateRows() {
        boolean activeVow = MagicClient.favored() != null;
        filter.active = !activeVow;
        for (Button term : terms) term.active = !activeVow;
        for (int i = 0; i < rows.length; i++) {
            Spell spell = at(i);
            rows[i].visible = spell != null && !activeVow;
            rows[i].active = rows[i].visible;
            if (spell != null) {
                String label = (choice == spell ? "› " : "") + spell.nameText().getString();
                rows[i].setMessage(Component.literal(font.plainSubstrByWidth(label, panelWidth - 36)));
            }
        }
        previous.visible = next.visible = !activeVow && pages() > 1;
        previous.active = page > 0;
        next.active = page + 1 < pages();
        activate.active = choice != null && !activeVow && !MagicClient.sealed() && !MagicClient.hasOtherCurse() && MagicClient.knows(choice);
        activate.setMessage(Component.literal(activeVow ? "Vow active" : "Activate " + selectedKind.label));
    }

    @Override public void tick() { updateRows(); }

    @Override public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
        matrixBackground(g, left, top, panelWidth, 210);
        g.text(font, title, left + 12, top + 9, PAPER, false);
        VowKind kind = MagicClient.vowKind() == null ? selectedKind : MagicClient.vowKind();
        String first = switch (kind) {
            case SHORT_TERM -> "One spell gets a 25% shorter cooldown.";
            case DEDICATED_STUDY -> "One spell earns double mastery credits.";
            case OVERCHARGE -> "One attack spell deals 30% more base damage.";
        };
        String second = switch (kind) {
            case SHORT_TERM -> "Sacrifice " + MagicClient.label(Spell.SLOT_COUNT - 1) + " in every preset.";
            case DEDICATED_STUDY -> "Sacrifice " + MagicClient.label(Spell.SLOT_COUNT - 2) + " and "
                    + MagicClient.label(Spell.SLOT_COUNT - 1) + " in every preset.";
            case OVERCHARGE -> "Its cooldown is 50% longer. PvP caps still apply.";
        };
        g.text(font, font.plainSubstrByWidth(first, panelWidth - 24), left + 12, top + 45, PAPER, false);
        g.text(font, font.plainSubstrByWidth(second, panelWidth - 24), left + 12, top + 57, PAPER, false);
        Spell active = MagicClient.favored();
        if (active != null) {
            g.text(font, "Favored spell", left + 12, top + 86, ACCENT, false);
            g.text(font, active.nameText(), left + 12, top + 99, PAPER, false);
            g.text(font, "Drink Holy Water to end the vow.", left + 12, top + 127, PAPER, false);
        } else {
            if (choices.isEmpty()) g.text(font, "Learn an eligible spell first.", left + 12, top + 92, PAPER, false);
            if (MagicClient.hasOtherCurse())
                g.text(font, "Cleanse your current curse first.", left + 12, top + 173, 0xffefaba7, false);
            if (pages() > 1) g.centeredText(font, (page + 1) + " / " + pages(), left + panelWidth / 2, top + 158, PAPER);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}

package dev.maxmod.client;

import dev.maxmod.Spell;
import dev.maxmod.MatrixLoadouts;
import dev.maxmod.MatrixLoadouts.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

final class MatrixLoadoutsScreen extends MatrixScreen {
    private static final int WIDTH = 296;
    private static final int HEIGHT = 228;
    private final Button[] presets = new Button[Spell.PRESET_COUNT];
    private int left, top, selected = -1;
    private boolean confirmDelete;
    private boolean includePassives;
    private EditBox name;
    private Button previous, next, create, rename, duplicate, update, delete, apply;
    private String draft = "";

    MatrixLoadoutsScreen(MatrixNavigation navigation) {
        super(navigation, MatrixNavigation.Section.LOADOUTS, Component.literal("Loadouts"));
    }

    @Override protected void init() {
        super.init();
        left = contentLeft();
        top = Math.max(4, (matrixHeight() - HEIGHT) / 2);
        if(MagicClient.restricted())includePassives=false;
        else addRenderableWidget(themed(Button.builder(Component.literal(passiveLabel()), button -> {
            includePassives = !includePassives;
            button.setMessage(Component.literal(passiveLabel()));
        }).bounds(left + 151, top + 7, 132, 17)));
        for (int index = 0; index < presets.length; index++) {
            int preset = index;
            presets[index] = addRenderableWidget(themed(Button.builder(Component.literal("Set " + (index + 1)),
                    ignored -> {
                        MagicClient.activatePreset(preset);
                        if (selected >= 0) {
                            selected = -1;
                            name.setValue("");
                        }
                        confirmDelete = false;
                        refreshSaved();
                    }).bounds(left + 12 + index * 69, top + 30, 65, 19)));
        }
        previous = button("‹", 12, 53, 21, () -> select(-1));
        next = button("›", 263, 53, 21, () -> select(1));
        previous.setTooltip(Tooltip.create(Component.literal("Previous saved copy or return to the active set")));
        next.setTooltip(Tooltip.create(Component.literal("Browse saved copies")));
        name = field(left + 12, top + 154, 272, 17, Component.literal("Loadout name"));
        name.setHint(Component.literal("Name a saved copy").withColor(MUTED & 0xffffff));
        name.setMaxLength(MatrixLoadouts.NAME_LENGTH);
        name.setValue(draft);
        name.setResponder(input -> draft = input);
        addRenderableWidget(name);
        create = button("Save new", 12, 177, 65, () -> request(Operation.CREATE));
        rename = button("Rename", 81, 177, 65, () -> request(Operation.RENAME));
        duplicate = button("Duplicate", 150, 177, 65, () -> request(Operation.DUPLICATE));
        update = button("Update", 219, 177, 65, () -> request(Operation.UPDATE));
        apply = button("Apply", 12, 199, 65, () -> request(Operation.APPLY));
        delete = button("Delete", 81, 199, 65, () -> {
            if (confirmDelete) request(Operation.DELETE);
            else confirmDelete = true;
        });
        addRenderableWidget(themed(Button.builder(Component.literal("Edit assignments"),
                ignored -> navigation.show(MatrixNavigation.Section.TECHNIQUES))
                .bounds(left + 150, top + 199, 134, 18)));
        tick();
    }

    private Button button(String text, int x, int y, int width, Runnable action) {
        return addRenderableWidget(themed(Button.builder(Component.literal(text), ignored -> action.run())
                .bounds(left + x, top + y, width, 18)));
    }

    private void select(int direction) {
        var entries = MagicClient.savedLoadouts.loadouts();
        int index = selectionIndex() + direction;
        if (index < -1 || index >= entries.size()) return;
        selected = index < 0 ? -1 : entries.get(index).id();
        confirmDelete = false;
        if (index >= 0) name.setValue(entries.get(index).name());
        else name.setValue("");
        tick();
    }

    private int selectionIndex() {
        var entries = MagicClient.savedLoadouts.loadouts();
        for (int index = 0; index < entries.size(); index++) if (entries.get(index).id() == selected) return index;
        return -1;
    }

    private MatrixLoadouts.Loadout preview() {
        int index = selectionIndex();
        return index < 0 ? null : MagicClient.savedLoadouts.loadouts().get(index);
    }

    private void request(Operation action) {
        confirmDelete = false;
        ClientPacketDistributor.sendToServer(new MatrixLoadouts.Action(action, selected, draft, includePassives,MagicClient.restricted()));
        if (action == Operation.DELETE) {
            selected = -1;
            name.setValue("");
        }
    }

    static void refreshSaved() {
        ClientPacketDistributor.sendToServer(new MatrixLoadouts.Action(Operation.OPEN, -1, "", false,MagicClient.restricted()));
    }

    private String passiveLabel() { return includePassives ? "Save with passives" : "Save techniques only"; }

    @Override public void tick() {
        for (int index = 0; index < presets.length; index++) {
            boolean current = MagicClient.preset() == index;
            presets[index].active = !current;
            presets[index].setMessage(Component.literal((current ? "◆ " : "") + "Set " + (index + 1)));
        }
        var saved = preview();
        if (saved == null) confirmDelete = false;
        previous.active = saved != null;
        next.active = selectionIndex() + 1 < MagicClient.savedLoadouts.loadouts().size();
        boolean hasName = !draft.isBlank();
        create.active = hasName && MagicClient.savedLoadouts.loadouts().size() < 16;
        rename.active = saved != null && hasName;
        duplicate.active = saved != null && create.active;
        update.active = saved != null;
        delete.active = saved != null;
        delete.setMessage(Component.literal(confirmDelete ? "Confirm" : "Delete"));
        apply.active = saved != null && saved.unavailable() == 0 && !saved.unavailablePassive();
    }

    @Override public void matrixExtractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
        matrixBackground(g, left, top, WIDTH, HEIGHT);
        g.text(font, title, left + 12, top + 11, TEXT, false);
        var saved = preview();
        String heading = saved == null ? "Active set " + (MagicClient.preset() + 1) : "Saved · " + saved.name();
        if (saved != null && saved.passives() > 0)
            heading += saved.unavailablePassive() ? " · Passive unavailable" : " · " + saved.passives() + " passives";
        g.centeredText(font, font.plainSubstrByWidth(heading, 215), left + 148, top + 58, accent());
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            int y = top + 73 + slot * 16;
            g.fill(left + 12, y, left + WIDTH - 12, y + 16, 0xff15243a);
            g.text(font, MagicClient.label(slot), left + 17, y + 4, ACCENT, false);
            MatrixLoadouts.Slot entry = saved == null ? null : saved.slots().get(slot);
            Spell spell = entry == null ? MagicClient.spell(slot) : entry.spell();
            boolean alternate = entry == null ? MagicClient.alternate(slot) : entry.alternate();
            boolean unavailable = saved != null && (saved.unavailable() & (1 << slot)) != 0;
            String label = spell == null ? "Unassigned" : MagicClient.spellName(spell).getString()
                    + (alternate ? " · Alternate" : "");
            if (unavailable) label = "Unavailable · " + (spell == null ? "Locked slot" : label);
            else if (MagicClient.vowBlocks(slot)) label += " · Vow locked";
            if (spell != null) g.item(MagicClient.icon(spell), left + 44, y);
            g.text(font, font.plainSubstrByWidth(label, 211), left + 64, y + 4,
                    unavailable ? 0xffff9494 : spell == null ? MUTED : TEXT, false);
        }
    }
}

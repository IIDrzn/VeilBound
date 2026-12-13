package dev.maxmod.client;

import dev.maxmod.FlameAvatarMob;
import dev.maxmod.MaxMod;
import dev.maxmod.Spell;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntitySpawnReason;

final class FireFormPreviewScreen extends MatrixScreen {
    private final MatrixScreen parent;
    private final boolean blackUnlocked = MagicClient.knows(Spell.BLACK_INFERNAL_MANIFESTATION);
    private boolean black;
    private FlameAvatarMob model;

    FireFormPreviewScreen(MatrixScreen parent, Spell spell) {
        super(parent.navigation, parent.section, Component.literal("Fire awakening preview"));
        this.parent = parent;
        black = blackUnlocked && spell == Spell.BLACK_INFERNAL_MANIFESTATION;
    }

    @Override protected void init() {
        super.init();
        if (model == null && minecraft.level != null)
            model = MaxMod.FLAME_AVATAR.get().create(minecraft.level, EntitySpawnReason.TRIGGERED);
        int left = contentLeft(), top = topFor(228);
        addRenderableWidget(themed(Button.builder(Component.literal("Back"), button -> onClose())
                .bounds(left + 14, top + 195, 54, 18)));
        if (blackUnlocked) addRenderableWidget(themed(Button.builder(profile(), button -> {
            black = !black;
            button.setMessage(profile());
        }).bounds(left + 117, top + 195, 165, 18)));
    }

    private Component profile() {
        return (black ? Spell.BLACK_INFERNAL_MANIFESTATION : Spell.INFERNAL_MANIFESTATION).nameText();
    }

    @Override protected void matrixExtractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick) {
        int left = contentLeft(), top = topFor(228);
        matrixBackground(graphics, left, top, 296, 228);
        graphics.centeredText(font, profile(), left + 148, top + 15, accent());
        if (model == null) return;
        model.setPreviewProfile(black ? -1 : 1);
        InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, left + 65, top + 35,
                left + 231, top + 183, 55, .05f, mouseX, mouseY, model);
    }

    @Override public void onClose() { minecraft.setScreenAndShow(parent); }
}

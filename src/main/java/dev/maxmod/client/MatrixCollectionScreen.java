package dev.maxmod.client;

import dev.maxmod.TrialSite;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

final class MatrixCollectionScreen extends MatrixScreen {
    private static final int HEIGHT = 218;
    private static final int TRIALS_PER_PAGE = 6;
    private int left, top, page;

    MatrixCollectionScreen(MatrixNavigation navigation, MatrixNavigation.Section section) {
        super(navigation, section, Component.literal(section.label));
    }

    @Override protected void init() {
        super.init();
        left = contentLeft();
        top = topFor(HEIGHT);
        int rewards=(int)java.util.Arrays.stream(dev.maxmod.OriginPath.values()).filter(path->MagicClient.knows(path.passive)).count();
        addRenderableWidget(themed(Button.builder(Component.literal("Origin quests · "+rewards+"/"+dev.maxmod.OriginPath.values().length), ignored->navigation.show(MatrixNavigation.Section.ORIGINS)).bounds(left+100,top+8,112,17)));
        pageButton(-1, left + 217, "‹", page > 0);
        pageButton(1, left + 263, "›", (page + 1) * TRIALS_PER_PAGE < TrialSite.values().length);
        var pinned = MatrixTheme.get().pinned();
        if (pinned != null && !VeilCodexScreen.hidden(MagicClient.knows(pinned), pinned)) {
            addRenderableWidget(themed(Button.builder(pinned.nameText(), ignored -> navigation.openTechnique(pinned))
                    .bounds(left + 72, top + 196, 211, 17)));
        }
    }

    private void pageButton(int step, int x, String label, boolean active) {
        addRenderableWidget(themed(Button.builder(Component.literal(label), ignored -> {
            page += step;
            rebuildWidgets();
        }).bounds(x, top + 8, 20, 17))).active = active;
    }

    @Override public void matrixExtractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
        matrixBackground(g, left, top, 296, HEIGHT);
        g.text(font, title, left + 12, top + 11, TEXT, false);
        trials(g);
    }

    private void trials(GuiGraphicsExtractor g) {
        var sites = TrialSite.values();
        row(g,top+32);
        g.text(font,"Veil Awakening",left+18,top+38,TEXT,true);
        String starter=MagicClient.starterEarned()?"Completed":"Access granted";
        g.text(font,starter,left+278-font.width(starter),top+38,0xff8ee9bd,true);
        g.centeredText(font, Integer.toString(page + 1), left + 250, top + 12, TEXT);
        for (int index = page * TRIALS_PER_PAGE; index < Math.min(sites.length, (page + 1) * TRIALS_PER_PAGE); index++) {
            int y = top + 55 + (index % TRIALS_PER_PAGE) * 23;
            boolean complete = (MagicClient.completedTrials & (1 << index)) != 0;
            row(g, y);
            g.text(font, complete ? sites[index].title() : Component.literal("Undiscovered trial"), left + 18, y + 6, TEXT, true);
            String label = complete ? "Completed" : "Undiscovered";
            g.text(font, label, left + 278 - font.width(label), y + 6, complete ? 0xff8ee9bd : MUTED, true);
        }
        var pinned = MatrixTheme.get().pinned();
        if (pinned != null && !VeilCodexScreen.hidden(MagicClient.knows(pinned), pinned))
            g.text(font, "Pinned", left + 16, top + 201, accent(), false);
    }

    private void row(GuiGraphicsExtractor g, int y) {
        g.fill(left + 12, y, left + 284, y + 20, 0xe2101924);
    }
}

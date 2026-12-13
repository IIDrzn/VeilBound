package dev.maxmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class KaguneHud {
    private KaguneHud() {}

    static void draw(GuiGraphicsExtractor graphics, Minecraft game, MagicClient.TendrilPose form, boolean hasHeat) {
        if (form == null || form.water() || form.until() <= game.level.getGameTime()) return;
        String formName = Component.translatable("hud.maxmod.kagune." + form.shape().name().toLowerCase(java.util.Locale.ROOT))
                .getString();
        boolean buffered = form.shape() == dev.maxmod.KaguneForm.BLOOD || form.evolved();
        if (form.shape() == dev.maxmod.KaguneForm.BLOOD) formName = dev.maxmod.KaguneForm.bloodStageName(form.stage());
        else if (buffered) formName += " " + form.stage();
        String sanity = Component.translatable("hud.maxmod.kagune.sanity", form.sanity()).getString()+" · "+dev.maxmod.KaguneInstinct.state(form.sanity());
        if(form.motion()==dev.maxmod.MagicNetwork.TendrilMotion.INSTABILITY&&game.level.getGameTime()-form.motionAt()<12)sanity="Kagune control disrupted";
        int width = Math.max(86, Math.max(game.font.width(formName), game.font.width(sanity)) + 10);
        int x = Math.max(6, graphics.guiWidth() / 2 - 101 - width);
        int y = graphics.guiHeight() - (hasHeat ? 88 : 55);
        graphics.fill(x, y, x + width, y + (buffered ? 27 : 17), 0xdc1d111a);
        graphics.fill(x, y, x + width, y + 1, 0xffa64558);
        graphics.text(game.font, formName, x + 5, y + 4, 0xfff1dce2, false);
        if (!buffered) return;
        graphics.text(game.font, sanity, x + 5, y + 14, 0xffcba7b1, false);
        graphics.fill(x + 5, y + 24, x + width - 5, y + 26, 0xff442332);
        int progress = (width - 10) * form.sanity() / 100;
        if (progress > 0) graphics.fill(x + 5, y + 24, x + 5 + progress, y + 26,
                form.sanity() <= 30 ? 0xffdc3f55 : 0xffdfa6ac);
    }
}

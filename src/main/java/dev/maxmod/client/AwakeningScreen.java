package dev.maxmod.client;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import dev.maxmod.HollowRebirth;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;

public final class AwakeningScreen {
    private AwakeningScreen() {}

    public static void render(float partial, GraphicsResourceAllocator resources) {
        var game = Minecraft.getInstance();
        if (game.player == null || game.level == null) return;
        double left = MagicClient.seesStasis() ? MagicClient.stasisRemaining() : 0;
        double rise = MagicClient.rebirthRemaining(game.player.getId(), game.level.getGameTime());
        if (left <= 0 && rise <= 0) return;
        double scale = game.options.screenEffectScale().get();
        if (scale <= 0) return;
        String chain;
        if (rise > 0) {
            int step = Math.clamp((int) Math.ceil((1 - rise / HollowRebirth.ENTRY_TICKS) * scale * 3), 1, 3);
            chain = "rebirth_vision_" + step;
        } else {
            double age = MagicClient.stasisDuration() - left + partial;
            if (age < 9 && MagicClient.fullTimeStop() && !game.options.hideLightningFlash().get()) {
                chain = age < 5 && scale > .5 ? "time_vision_negative" : "time_vision_negative_soft";
            } else if (age < 5 && scale > .5) chain = "time_vision_snap";
            else if (left < 5 && scale > .5) chain = "time_vision_return";
            else chain = scale > .5 ? "time_vision_held" : "time_vision_dim";
        }
        var shader = game.getShaderManager().getPostChain(MaxMod.id(chain), LevelTargetBundle.MAIN_TARGETS);
        if (shader != null) shader.process(game.gameRenderer.mainRenderTarget(), resources);
    }
}


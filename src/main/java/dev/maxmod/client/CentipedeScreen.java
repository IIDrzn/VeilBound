package dev.maxmod.client;

import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import dev.maxmod.MaxMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelTargetBundle;

public final class CentipedeScreen {
    private CentipedeScreen() {}

    public static void render(float partial, GraphicsResourceAllocator frameResources) {
        var game = Minecraft.getInstance();
        if (game.player == null || game.level == null) return;
        var preview=KagunePreviewScreen.current(game.player.getId());
        if(preview!=null&&!preview.showVision())return;
        float amount = MagicClient.centipedeVision(game.player.getId(), game.level.getGameTime(), partial)
                * game.options.screenEffectScale().get().floatValue();
        int step = Math.clamp(Math.round(amount * 16), 0, 16);
        if (step == 0) return;
        int anatomy = MagicClient.kaguneAnatomy(game.player.getId());
        if (anatomy < 1 || anatomy > 8) return;
        var shader = game.getShaderManager().getPostChain(MaxMod.id("kagune_vision_" + anatomy + "_" + step), LevelTargetBundle.MAIN_TARGETS);
        if (shader != null) shader.process(game.gameRenderer.mainRenderTarget(), frameResources);
    }
}

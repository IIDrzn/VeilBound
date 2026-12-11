package dev.maxmod.client.veilfx;

import com.mojang.logging.LogUtils;
import dev.maxmod.MaxMod;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.slf4j.Logger;

/** Client-only entry point; optional local render probe, no ability packet interception. */
@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class VeilFxClient {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final VeilFxRuntime RUNTIME = new VeilFxRuntime();
    private static final int MAX_TOTAL_CHARS = 8 * 1024 * 1024;
    private static ClientLevel activeLevel;
    private static final boolean PREVIEW = Boolean.getBoolean("veilfx.preview");
    private static boolean previewStarted;

    private VeilFxClient() {}

    @SubscribeEvent
    public static void registerReload(AddClientReloadListenersEvent event) {
        event.addListener(MaxMod.id("veilfx_graphs"), (ResourceManagerReloadListener) VeilFxClient::reload);
    }

    private static void reload(ResourceManager manager) {
        try {
            var resources = manager.listResources("veilfx/graphs",
                    id -> id.getNamespace().equals(MaxMod.ID) && id.getPath().endsWith(".json"));
            if (resources.size() > VeilFxRuntime.MAX_GRAPHS) throw new IllegalArgumentException("Too many VeilFX graphs");
            List<String> texts = new ArrayList<>(resources.size());
            int total = 0;
            for (var entry : resources.entrySet()) {
                try (var reader = entry.getValue().openAsReader()) {
                    StringBuilder text = new StringBuilder();
                    char[] buffer = new char[4096];
                    int count;
                    while ((count = reader.read(buffer)) != -1) {
                        if (text.length() + count > 262144 || total + count > MAX_TOTAL_CHARS)
                            throw new IOException("VeilFX resource size exceeded: " + entry.getKey());
                        text.append(buffer, 0, count);
                        total += count;
                    }
                    texts.add(text.toString());
                }
            }
            VeilFxJson.reload(RUNTIME, texts);
            LOGGER.info("VeilFX: loaded {} effect graphs", RUNTIME.graphs().size());
        } catch (IOException | RuntimeException ex) {
            LOGGER.warn("VeilFX: graph reload rejected; retaining previous definitions", ex);
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var level = Minecraft.getInstance().level;
        if (level != activeLevel) {
            activeLevel = level;
            previewStarted = false;
            RUNTIME.resetWorld(level == null ? null : level.dimension().identifier().toString());
        }
        if (level != null) {
            RUNTIME.tick(level.getGameTime());
            var player = Minecraft.getInstance().player;
            if(PREVIEW && !previewStarted && player!=null && player.isAlive()){
                // Place a local-only diagnostic four blocks ahead, never attach to production abilities.
                var at=player.getEyePosition().add(player.getLookAngle().scale(4));
                long now=level.getGameTime();
                previewStarted=RUNTIME.start(new VeilFxRuntime.Start(UUID.randomUUID(),"maxmod:veilfx/render_probe",
                        level.dimension().identifier().toString(),null,null,
                        new VeilFxRuntime.Position(at.x,at.y,at.z),123,now),now);
            }
        }
    }
    static List<VeilFxRuntime.Frame> snapshot(long tick,double partial){
        return RUNTIME.snapshot(tick,partial);
    }
}

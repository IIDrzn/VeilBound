package dev.maxmod.client.veilfx;

import com.mojang.logging.LogUtils;
import dev.maxmod.MaxMod;
import java.io.IOException;
import java.io.DataInputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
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
    private static UUID previewOwner;
    private static UUID worldProbe,handProbe;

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
            List<VeilFxGraph> graphs = new ArrayList<>(texts.size());
            Map<String,AtlasSize> dimensions = new HashMap<>();
            for (String text : texts) {
                VeilFxGraph graph = VeilFxJson.decode(text);
                for (var node : graph.nodes()) {
                    var asset = node.asset();
                    if (asset == null) continue;
                    AtlasSize size = dimensions.get(asset.texture());
                    if (size == null) {
                        size = atlasSize(manager, asset.texture());
                        dimensions.put(asset.texture(), size);
                    }
                    if (size.width() != asset.columns()*asset.frameWidth()
                            || size.height() != asset.rows()*asset.frameHeight())
                        throw new IOException("VeilFX atlas size mismatch: "+asset.texture());
                }
                graphs.add(graph);
            }
            RUNTIME.publish(graphs);
            VeilFxMaterials.clear();
            stopPreview();
            LOGGER.info("VeilFX: loaded {} effect graphs", RUNTIME.graphs().size());
        } catch (IOException | RuntimeException ex) {
            LOGGER.warn("VeilFX: graph reload rejected; retaining previous definitions", ex);
        }
    }

    private record AtlasSize(int width,int height) {}
    /** Read the bounded PNG header, not the entire image, before publication. */
    private static AtlasSize atlasSize(ResourceManager manager,String texture) throws IOException {
        var resource=manager.getResource(Identifier.tryParse(texture))
                .orElseThrow(()->new IOException("Missing VeilFX texture: "+texture));
        try(var in=new DataInputStream(resource.open())){
            if(in.readLong()!=0x89504e470d0a1a0aL||in.readInt()!=13||in.readInt()!=0x49484452)
                throw new IOException("Invalid VeilFX PNG header: "+texture);
            int w=in.readInt(),h=in.readInt();
            if(w<1||w>1024||h<1||h>1024)throw new IOException("VeilFX atlas outside size limit: "+texture);
            return new AtlasSize(w,h);
        }
    }

    private static void ensureLevel(ClientLevel level){
        if (level != activeLevel) {
            activeLevel = level;
            previewStarted = false;
            previewOwner = null;
            worldProbe = null;
            handProbe = null;
            RUNTIME.resetWorld(level == null ? null : level.dimension().identifier().toString());
        }
    }
    public static void receive(dev.maxmod.VeilFxNetwork.Event event){
        if(!PREVIEW)return;
        var level=Minecraft.getInstance().level;
        ensureLevel(level);
        if(level==null||!level.dimension().identifier().toString().equals(event.dimension()))return;
        long now=level.getGameTime();
        if(event.tick()>now+20)return;
        var p=event.position();var position=new VeilFxRuntime.Position(p.x,p.y,p.z);
        switch(event.action()){
            case START -> RUNTIME.start(new VeilFxRuntime.Start(event.instance(),event.graph(),event.dimension(),event.owner(),event.target(),position,event.seed(),Math.min(now,event.tick())),now);
            case UPDATE -> RUNTIME.update(new VeilFxRuntime.Update(event.instance(),event.dimension(),position,event.tick()));
            case STOP -> RUNTIME.stop(new VeilFxRuntime.Stop(event.instance(),event.dimension()));
        }
    }
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var level=Minecraft.getInstance().level;
        ensureLevel(level);
        if (level != null) {
            RUNTIME.tick(level.getGameTime());
            var player = Minecraft.getInstance().player;
            if(PREVIEW && player!=null && player.isAlive() && !player.getUUID().equals(previewOwner))stopPreview();
            if(PREVIEW && !previewStarted && player!=null && player.isAlive()){
                // Place a local-only diagnostic four blocks ahead, never attach to production abilities.
                var at=player.getEyePosition().add(player.getLookAngle().scale(4));
                long now=level.getGameTime();
                String world=level.dimension().identifier().toString();
                worldProbe=UUID.randomUUID();
                handProbe=UUID.randomUUID();
                boolean a=RUNTIME.start(new VeilFxRuntime.Start(worldProbe,"maxmod:veilfx/render_probe",
                        world,null,null,new VeilFxRuntime.Position(at.x,at.y,at.z),123,now),now);
                boolean b=RUNTIME.start(new VeilFxRuntime.Start(handProbe,"maxmod:veilfx/attachment_probe",
                        world,player.getUUID(),null,new VeilFxRuntime.Position(player.getX(),player.getY(),player.getZ()),321,now),now);
                previewStarted=a||b;
                previewOwner=player.getUUID();
            }
        }
    }
    private static void stopPreview(){
        if(activeLevel!=null){
            String world=activeLevel.dimension().identifier().toString();
            if(worldProbe!=null)RUNTIME.stop(new VeilFxRuntime.Stop(worldProbe,world));
            if(handProbe!=null)RUNTIME.stop(new VeilFxRuntime.Stop(handProbe,world));
        }
        worldProbe=null;handProbe=null;previewStarted=false;previewOwner=null;
    }
    public static boolean previewEnabled(){return PREVIEW;}
    static List<VeilFxRuntime.Frame> snapshot(long tick,double partial){
        return RUNTIME.snapshot(tick,partial);
    }
}

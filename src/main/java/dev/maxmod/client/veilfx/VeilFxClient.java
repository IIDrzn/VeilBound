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
    private static final boolean PATH_PREVIEW=Boolean.getBoolean("veilfx.pathPreview");
    private static VeilFxRuntime.Position pathOrigin;
    private static long pathStart;
    private static boolean previewStarted;
    private static UUID previewOwner;
    private static UUID worldProbe,handProbe;
    private static VeilFxRuntime.Frame studioFrame;
    private static UUID studioInstance;
    private static VeilFxRuntime.Position studioPosition;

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
                if(graph.nodes().stream().anyMatch(n->n.renderer().nativeImpact()))throw new IOException("Native impact adapters belong in move phase projects");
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
            pathOrigin=null;
            RUNTIME.resetWorld(level == null ? null : level.dimension().identifier().toString());
            studioFrame=null;studioInstance=null;studioPosition=null;
            VeilFxPhaseProjects.resetWorld();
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
            long nowTick=level.getGameTime();
            if(PATH_PREVIEW&&pathOrigin!=null&&worldProbe!=null&&nowTick>pathStart){
                double angle=(nowTick-pathStart)*.075;
                var position=new VeilFxRuntime.Position(pathOrigin.x()+1.5*(Math.cos(angle)-1),pathOrigin.y()+.45*Math.sin(angle*2),pathOrigin.z()+1.5*Math.sin(angle));
                RUNTIME.update(new VeilFxRuntime.Update(worldProbe,level.dimension().identifier().toString(),position,nowTick));
            }
            RUNTIME.tick(nowTick);
            var player = Minecraft.getInstance().player;
            if(studioInstance!=null){
                if(!studioAllowed())closeStudio();else return;
            }
            if(PREVIEW && player!=null && player.isAlive() && !player.getUUID().equals(previewOwner))stopPreview();
            if(PREVIEW && !previewStarted && player!=null && player.isAlive()){
                // Place a local-only diagnostic four blocks ahead, never attach to production abilities.
                var at=player.getEyePosition().add(player.getLookAngle().scale(4));
                long now=level.getGameTime();
                String world=level.dimension().identifier().toString();
                worldProbe=UUID.randomUUID();
                handProbe=UUID.randomUUID();
                pathOrigin=new VeilFxRuntime.Position(at.x,at.y,at.z);pathStart=now;
                boolean a=RUNTIME.start(new VeilFxRuntime.Start(worldProbe,PATH_PREVIEW?"maxmod:veilfx/path_probe":"maxmod:veilfx/render_probe",
                        world,null,null,pathOrigin,123,now),now);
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
        worldProbe=null;handProbe=null;pathOrigin=null;previewStarted=false;previewOwner=null;
    }
    /** Launch flag controls automatic diagnostics and experimental network routing only. */
    public static boolean previewEnabled(){return PREVIEW;}
    /** The normal client may render an explicitly opened, permitted Studio session. */
    public static boolean renderSessionActive(){return PREVIEW||(studioInstance!=null&&studioAllowed())||VeilFxPhaseProjects.avatarAttachmentActive()||VeilFxRenderer.hasMoveAttachments();}
    public static boolean studioAllowed(){
        var game=Minecraft.getInstance();
        return game.level!=null&&game.player!=null&&game.player.isAlive()
                &&game.player.isCreative()&&game.getSingleplayerServer()!=null;
    }
    static List<VeilFxGraph> studioGraphs(){
        return RUNTIME.graphs().values().stream().sorted(java.util.Comparator.comparing(VeilFxGraph::id)).toList();
    }
    static boolean beginStudio(){
        if(!studioAllowed())return false;
        var game=Minecraft.getInstance();ensureLevel(game.level);stopPreview();
        studioInstance=UUID.randomUUID();
        repositionStudio();return true;
    }
    static void repositionStudio(){
        if(!studioAllowed()||studioInstance==null)return;
        var p=Minecraft.getInstance().player;
        var at=p.getEyePosition().add(p.getLookAngle().scale(4));
        studioPosition=new VeilFxRuntime.Position(at.x,at.y,at.z);
    }
    static void studioSample(VeilFxGraph graph,double age){
        if(!studioAllowed()||studioInstance==null||studioPosition==null)return;
        var game=Minecraft.getInstance();long now=game.level.getGameTime();
        var start=new VeilFxRuntime.Start(studioInstance,graph.id(),game.level.dimension().identifier().toString(),
                game.player.getUUID(),null,studioPosition,123,now);
        double clamped=Math.clamp(age,0,Math.nextDown((double)graph.durationTicks()));
        studioFrame=new VeilFxRuntime.Frame(start,graph,studioPosition,clamped,graph.normalizedAge(clamped));
    }
    static void closeStudio(){studioFrame=null;studioInstance=null;studioPosition=null;}
    static List<VeilFxRuntime.Frame> snapshot(long tick,double partial){
        if(studioInstance!=null)return studioAllowed()&&studioFrame!=null?List.of(studioFrame):List.of();
        var out=new ArrayList<VeilFxRuntime.Frame>();
        if(PREVIEW&&!VeilFxStudioStage.active())out.addAll(RUNTIME.snapshot(tick,partial));
        out.addAll(VeilFxPhaseProjects.avatarFrames(tick,partial));
        return List.copyOf(out);
    }
}

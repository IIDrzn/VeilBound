package dev.maxmod.client.veilfx;

import com.google.gson.*;
import dev.maxmod.Spell;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import static dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase;
import static dev.maxmod.client.veilfx.VeilFxPhaseProjects.Project;

/** Local, bounded ZIP roundtrip. Read and validate all phases before exposing any draft. */
final class VeilFxMoveBundle {
    private VeilFxMoveBundle(){}
    static final int MAX_TOTAL=40*1024*1024,MAX_ENTRY=2*1024*1024,MAX_ENTRIES=256;
    private static final Gson GSON=new Gson();
    record Imported(Spell spell,Map<Phase,Project> projects,Map<Phase,VeilFxMoveProfiles.Style> styles){
        Imported{projects=Map.copyOf(projects);styles=Map.copyOf(styles);}
    }
    static List<String> inbox(String extension)throws IOException{
        if(!VeilFxClient.studioAllowed())throw new IOException("Studio unavailable");
        Path dir=VeilFxPhaseProjects.directory().resolve("imports");Files.createDirectories(dir);
        try(var stream=Files.list(dir)){
            return stream.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))
                .map(p->p.getFileName().toString()).filter(n->validName(n,extension)).limit(256).sorted(String.CASE_INSENSITIVE_ORDER).toList();
        }
    }
    private static boolean validName(String name,String extension){
        return name!=null&&name.matches("[A-Za-z0-9_. -]{1,100}\\."+extension)&&!name.contains("..");
    }
    static Imported read(String name)throws IOException{
        if(!VeilFxClient.studioAllowed())throw new IOException("Studio unavailable");
        if(!validName(name,"zip"))throw new IOException("Select a ZIP from veilfx-studio/imports");
        Path path=VeilFxPhaseProjects.directory().resolve("imports").resolve(name);
        if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)||Files.size(path)>MAX_TOTAL)throw new IOException("Missing or oversized move ZIP");
        Map<String,byte[]> entries=readEntries(path);
        try{
            JsonObject manifest=json(entries,"manifest.json");
            if(manifest.get("schema").getAsInt()!=1)throw new IOException("Unsupported bundle version");
            Spell spell=Spell.valueOf(manifest.get("move").getAsString());
            List<Phase> expected=listedPhases(spell,manifest.getAsJsonArray("phases"));
            var projects=new EnumMap<Phase,Project>(Phase.class);
            var styles=new EnumMap<Phase,VeilFxMoveProfiles.Style>(Phase.class);
            var assets=new LinkedHashMap<String,VeilFxGraph.Asset>();
            var textureManifest=manifest.getAsJsonObject("textures");
            Set<String> consumed=new HashSet<>(List.of("manifest.json"));
            if(entries.containsKey("README.txt"))consumed.add("README.txt");
            for(Phase phase:expected){
                String prefix="phases/"+phase.name().toLowerCase(Locale.ROOT)+"/";
                String phasePath=prefix+"phase.json",stylePath=prefix+"legacy-profile.json";
                Project project=VeilFxPhaseProjects.decode(phase,new String(require(entries,phasePath,524288),StandardCharsets.UTF_8));
                VeilFxPhaseProjects.validateStructure(phase,project);
                var style=GSON.fromJson(json(entries,stylePath),VeilFxMoveProfiles.Style.class);
                if(style==null)throw new IOException("Missing phase style");
                projects.put(phase,project);styles.put(phase,style);consumed.add(phasePath);consumed.add(stylePath);
                for(var node:project.graph().nodes())if(node.asset()!=null){
                    var asset=node.asset();String id=asset.texture(),entry="assets/"+id.replace(':','/');
                    if(!textureManifest.has(id)||!textureManifest.get(id).getAsString().equals(entry))throw new IOException("Missing or invalid texture manifest entry");
                    byte[] data=require(entries,entry,MAX_ENTRY);VeilFxImportedTextures.verifyBundleAsset(asset,data);assets.putIfAbsent(id,asset);consumed.add(entry);
                }
            }
            if(!textureManifest.keySet().equals(assets.keySet())||!consumed.equals(entries.keySet()))throw new IOException("Unexpected bundle entries");
            // Only content-addressed local assets can be installed. Projects are not saved or activated here.
            for(var e:assets.entrySet())VeilFxImportedTextures.installBundleAsset(e.getValue(),entries.get("assets/"+e.getKey().replace(':','/')));
            for(var e:projects.entrySet())VeilFxPhaseProjects.validate(e.getKey(),e.getValue());
            return new Imported(spell,projects,styles);
        }catch(RuntimeException ex){throw new IOException("Invalid move bundle: "+ex.getMessage(),ex);}
    }
    /** Older bundles may cover a strict subset; omitted phases are never replaced. */
    static List<Phase> listedPhases(Spell spell,JsonArray phaseIds){
        var expected=VeilFxMoveProfiles.phases(spell);
        if(expected.isEmpty()||phaseIds==null||phaseIds.isEmpty())throw new IllegalArgumentException("No connected phases in bundle");
        Set<Phase> listed=EnumSet.noneOf(Phase.class);
        for(var id:phaseIds){
            Phase phase=Phase.valueOf(id.getAsString());
            if(!expected.contains(phase)||!listed.add(phase))throw new IllegalArgumentException("Unknown, unrelated or duplicate phase");
        }
        return expected.stream().filter(listed::contains).toList();
    }
    static final class ExportBudget {
        private long bytes;private int entries;
        void accept(int length)throws IOException{
            if(length<0||length>MAX_ENTRY||entries+1>MAX_ENTRIES||bytes+length>MAX_TOTAL)throw new IOException("Move bundle exceeds entry or total size budget");
            entries++;bytes+=length;
        }
    }
    private static Map<String,byte[]> readEntries(Path path)throws IOException{
        Map<String,byte[]> result=new LinkedHashMap<>();long total=0;
        try(var zip=new ZipInputStream(Files.newInputStream(path))){
            for(ZipEntry entry;(entry=zip.getNextEntry())!=null;){
                String name=entry.getName();
                if(entry.isDirectory()||name.length()>512||!name.matches("[A-Za-z0-9_./-]+")||name.startsWith("/")||Arrays.stream(name.split("/",-1)).anyMatch(s->s.isEmpty()||s.equals(".")||s.equals(".."))||result.size()>=MAX_ENTRIES||result.containsKey(name))throw new IOException("Invalid ZIP entry");
                byte[] data=zip.readNBytes(MAX_ENTRY+1);total+=data.length;
                if(data.length>MAX_ENTRY||total>MAX_TOTAL)throw new IOException("ZIP exceeds uncompressed size budget");
                result.put(name,data);zip.closeEntry();
            }
        }
        return result;
    }
    private static byte[] require(Map<String,byte[]> entries,String name,int max)throws IOException{
        byte[] data=entries.get(name);if(data==null||data.length>max)throw new IOException("Missing or oversized entry: "+name);return data;
    }
    private static JsonObject json(Map<String,byte[]> entries,String name)throws IOException{
        return JsonParser.parseString(new String(require(entries,name,524288),StandardCharsets.UTF_8)).getAsJsonObject();
    }
}

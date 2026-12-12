package dev.maxmod.client.veilfx;

import com.google.gson.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import static dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase;
import static dev.maxmod.client.veilfx.VeilFxMoveProfiles.Style;
import static dev.maxmod.client.veilfx.VeilFxPhaseProjects.Project;

/** Atomic applied workspace. Legacy per-phase files and profile properties remain read-only fallback.
 * All graph/style pairs are persisted by one atomic rename before any new state becomes live. */
final class VeilFxWorkspaceStore {
    private VeilFxWorkspaceStore(){}
    private static final int MAX_BYTES=64*1024*1024;
    private static final Gson GSON=new Gson();
    record Entry(Project project,Style style){Entry{Objects.requireNonNull(project);Objects.requireNonNull(style);}}
    private static volatile Map<Phase,Entry> entries=Map.of();
    private static volatile boolean loaded,blocked;
    private static Path path(){return VeilFxPhaseProjects.directory().resolve("workspace.json");}
    static Entry entry(Phase phase){load();return entries.get(phase);}
    private static synchronized void load(){
        if(loaded)return;
        try{
            Path file=path();
            if(Files.exists(file)){
                if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||Files.size(file)>MAX_BYTES)throw new IOException("Invalid workspace file");
                var candidate=decode(Files.readString(file,StandardCharsets.UTF_8));
                for(var e:candidate.entrySet())VeilFxPhaseProjects.validate(e.getKey(),e.getValue().project());
                entries=candidate;
            }
        }catch(Exception ex){blocked=true;com.mojang.logging.LogUtils.getLogger().warn("VeilFX workspace rejected; preserving file, using legacy fallback",ex);}
        finally{loaded=true;}
    }
    static synchronized boolean save(Map<Phase,Entry> changes){
        if(!VeilFxClient.studioAllowed())return false;
        load();if(blocked)return false;
        if(changes.isEmpty())return true;
        try{
            var candidate=new EnumMap<Phase,Entry>(Phase.class);candidate.putAll(entries);
            for(var e:changes.entrySet()){
                VeilFxPhaseProjects.validate(e.getKey(),e.getValue().project());candidate.put(e.getKey(),e.getValue());
            }
            String json=encode(candidate);
            if(json.getBytes(StandardCharsets.UTF_8).length>MAX_BYTES)throw new IOException("Workspace exceeds size limit");
            VeilFxPhaseProjects.write(path(),json);
            entries=Map.copyOf(candidate);return true;
        }catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("VeilFX atomic workspace save rejected",ex);return false;}
    }
    static String encode(Map<Phase,Entry> source){
        JsonObject root=new JsonObject(),phases=new JsonObject();root.addProperty("schema",1);root.add("phases",phases);
        for(Phase p:Phase.values()){Entry e=source.get(p);if(e==null)continue;
            JsonObject entry=new JsonObject();entry.add("project",JsonParser.parseString(VeilFxPhaseProjects.encode(p,e.project())));entry.add("style",GSON.toJsonTree(e.style()));phases.add(p.name(),entry);
        }
        return GSON.toJson(root);
    }
    static Map<Phase,Entry> decode(String text){
        if(text.length()>MAX_BYTES)throw new IllegalArgumentException("Workspace too large");
        var root=JsonParser.parseString(text).getAsJsonObject();
        if(root.get("schema").getAsInt()!=1)throw new IllegalArgumentException("Unsupported workspace schema");
        var values=root.getAsJsonObject("phases");
        if(values.size()>Phase.values().length)throw new IllegalArgumentException("Too many phases");
        var result=new EnumMap<Phase,Entry>(Phase.class);
        for(var row:values.entrySet()){
            Phase p=Phase.valueOf(row.getKey());var object=row.getValue().getAsJsonObject();
            Project project=VeilFxPhaseProjects.decode(p,GSON.toJson(object.get("project")));
            VeilFxPhaseProjects.validateStructure(p,project);
            Style style=GSON.fromJson(object.get("style"),Style.class);
            result.put(p,new Entry(project,style));
        }
        return Map.copyOf(result);
    }
    static String failureReason(){return blocked?"Workspace unreadable; back up workspace.json before repairing it":"Save failed; no drafts applied";}
}

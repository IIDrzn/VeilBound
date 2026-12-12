package dev.maxmod.client.veilfx;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import static dev.maxmod.client.veilfx.VeilFxPhaseProjects.*;

/** Local visual presets only; never apply a project or run code from disk. */
final class VeilFxPresets {
    private VeilFxPresets(){}
    private static final int MAX_BYTES=524288,MAX_PRESETS=128;
    private static final String PREFIX="preset-",SUFFIX=".json";
    private static Path folder(){return directory().resolve("presets");}
    private static String safeName(String name){
        String n=name.strip();
        if(!n.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,47}"))throw new IllegalArgumentException("Use 1–48 letters, numbers, spaces, underscores or hyphens");
        return n;
    }
    private static Path file(String name){return folder().resolve(PREFIX+safeName(name)+SUFFIX);}
    static List<String> names()throws IOException{
        Path dir=folder();Files.createDirectories(dir);
        if(Files.isSymbolicLink(dir))throw new IOException("Preset folder must not be a symbolic link");
        try(var paths=Files.list(dir)){
            return paths.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS))
                .map(p->p.getFileName().toString()).filter(n->n.startsWith(PREFIX)&&n.endsWith(SUFFIX))
                .map(n->n.substring(PREFIX.length(),n.length()-SUFFIX.length()))
                .filter(n->n.matches("[A-Za-z0-9][A-Za-z0-9 _-]{0,47}")&&n.equals(n.strip()))
                .sorted(String.CASE_INSENSITIVE_ORDER).limit(MAX_PRESETS+1L).toList();
        }
    }
    static void save(String name,VeilFxGraph graph)throws IOException{
        if(!VeilFxClient.studioAllowed())throw new IOException("Studio unavailable");
        String n=safeName(name);VeilFxGraphEdits.validatePreset(graph);
        for(var node:graph.nodes())if(node.asset()!=null)VeilFxImportedTextures.validate(node.asset());
        var names=names();if(names.size()>=MAX_PRESETS)throw new IOException("Preset library limit reached");
        if(names.stream().anyMatch(s->s.equalsIgnoreCase(n)))throw new IOException("Preset name already exists; choose another name");
        byte[] data=VeilFxJson.encode(graph).getBytes(StandardCharsets.UTF_8);
        if(data.length>MAX_BYTES)throw new IOException("Preset too large");
        Path dest=file(n),temp=Files.createTempFile(folder(),"draft-",".tmp");
        try{
            Files.write(temp,data);
            if(Files.exists(dest,LinkOption.NOFOLLOW_LINKS))throw new IOException("Preset name already exists");
            Files.move(temp,dest,StandardCopyOption.ATOMIC_MOVE);
        }finally{Files.deleteIfExists(temp);}
    }
    static VeilFxGraph load(String name)throws IOException{
        if(!VeilFxClient.studioAllowed())throw new IOException("Studio unavailable");
        if(Files.isSymbolicLink(folder()))throw new IOException("Preset folder must not be a symbolic link");
        Path p=file(name);
        if(!Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)||Files.size(p)>MAX_BYTES)throw new IOException("Missing or oversized preset");
        byte[] data;
        try(var in=Files.newInputStream(p,LinkOption.NOFOLLOW_LINKS)){data=in.readNBytes(MAX_BYTES+1);}
        if(data.length>MAX_BYTES)throw new IOException("Preset too large");
        var graph=VeilFxJson.decode(new String(data,StandardCharsets.UTF_8));VeilFxGraphEdits.validatePreset(graph);
        for(var node:graph.nodes())if(node.asset()!=null)VeilFxImportedTextures.validate(node.asset());
        return graph;
    }
}

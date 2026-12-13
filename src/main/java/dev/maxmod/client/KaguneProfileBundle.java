package dev.maxmod.client;

import dev.maxmod.client.veilfx.VeilFxClient;
import dev.maxmod.client.veilfx.VeilFxImportedTextures;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** A portable profile plus exact referenced PNGs; never extracts arbitrary ZIP paths. */
final class KaguneProfileBundle {
    private KaguneProfileBundle(){}
    private static final int MAX_ENTRY=2*1024*1024,MAX_TOTAL=40*1024*1024;
    private static final String PREFIX="maxmod:textures/veilfx/imported/";
    private static Set<String> assets(Map<Integer,KaguneProfiles.Profile> profiles){
        var ids=new TreeSet<String>();for(var p:profiles.values())ids.addAll(p.material().assets());return ids;
    }
    private static String name(String id){return "textures/"+id.substring(PREFIX.length());}
    private static void entry(ZipOutputStream z,String name,byte[] data)throws IOException{
        z.putNextEntry(new ZipEntry(name));z.write(data);z.closeEntry();
    }
    static void export(Map<Integer,KaguneProfiles.Profile> drafts)throws IOException{
        if(!VeilFxClient.studioAllowed())throw new IOException("Studio unavailable");
        var profiles=KaguneProfiles.all(drafts);
        Path folder=KaguneProfiles.exchangeFolder().resolve("exports");Files.createDirectories(folder);
        Path target=folder.resolve("kagune-visual-profiles.zip"),tmp=Files.createTempFile(folder,"kagune-",".tmp");
        try{
            byte[] json=KaguneProfiles.encode(profiles).getBytes(StandardCharsets.UTF_8);
            int total=json.length;if(total>MAX_ENTRY)throw new IOException("Profile too large");
            try(var z=new ZipOutputStream(Files.newOutputStream(tmp))){
                entry(z,"profiles.json",json);
                if(assets(profiles).size()>64)throw new IOException("Too many bundled texture frames (64 max)");
                for(String id:assets(profiles)){
                    byte[] data=VeilFxImportedTextures.bytes(id);VeilFxImportedTextures.verifyLocal(id,data);
                    total+=data.length;if(total>MAX_TOTAL)throw new IOException("Bundle exceeds 40 MiB");
                    entry(z,name(id),data);
                }
            }
            Files.move(tmp,target,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE);
        }finally{Files.deleteIfExists(tmp);}
    }
    static Map<Integer,KaguneProfiles.Profile> importDraft()throws IOException{
        if(!VeilFxClient.studioAllowed())throw new IOException("Studio unavailable");
        Path file=KaguneProfiles.exchangeFolder().resolve("imports/kagune-visual-profiles.zip");
        if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||Files.size(file)>MAX_TOTAL)throw new IOException("Missing or oversized Kagune ZIP");
        Map<String,byte[]> entries=new HashMap<>();int total=0;
        try(var zip=new ZipInputStream(Files.newInputStream(file))){
            for(ZipEntry e;(e=zip.getNextEntry())!=null;){
                String name=e.getName();
                if(e.isDirectory()||!name.equals("profiles.json")&&!name.matches("textures/[0-9a-f]{64}\\.png")||entries.containsKey(name)||entries.size()>=65)
                    throw new IOException("Invalid or duplicate bundle entry");
                byte[] data=zip.readNBytes(MAX_ENTRY+1);total+=data.length;
                if(data.length>MAX_ENTRY||total>MAX_TOTAL)throw new IOException("Bundle decompression limit exceeded");
                entries.put(name,data);zip.closeEntry();
            }
        }
        byte[] json=entries.remove("profiles.json");if(json==null)throw new IOException("Missing profiles.json");
        var profiles=KaguneProfiles.decode(new String(json,StandardCharsets.UTF_8));
        Set<String> ids=assets(profiles);
        if(entries.size()!=ids.size())throw new IOException("Texture list mismatch");
        for(String id:ids){byte[] data=entries.get(name(id));if(data==null)throw new IOException("Missing bundled texture");VeilFxImportedTextures.verifyLocal(id,data);}
        // Only after the whole bundle passes validation, install immutable content into the shared library.
        for(String id:ids)VeilFxImportedTextures.installLocal(id,entries.get(name(id)));
        return profiles;
    }
}

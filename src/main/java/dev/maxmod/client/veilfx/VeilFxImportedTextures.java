package dev.maxmod.client.veilfx;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;

/** Content-addressed, local-only texture library. No remote URL or arbitrary-path loading. */
public final class VeilFxImportedTextures {
    private VeilFxImportedTextures(){}
    private static final String PREFIX="maxmod:textures/veilfx/imported/";
    private static final int MAX_BYTES=2*1024*1024,MAX_TEXTURES=64;
    private static final Set<String> REGISTERED=new HashSet<>();
    private static Path library(){return VeilFxPhaseProjects.directory().resolve("textures");}
    private static String filename(String id){
        if(!id.startsWith(PREFIX))throw new IllegalArgumentException("Not a local texture");
        String name=id.substring(PREFIX.length());
        if(!name.matches("[0-9a-f]{64}\\.png"))throw new IllegalArgumentException("Invalid texture ID");
        return name;
    }
    public static byte[] bytes(String id)throws IOException{
        if(id.startsWith(PREFIX)){
            Path file=library().resolve(filename(id));
            if(!Files.isRegularFile(file)||Files.isSymbolicLink(file)||Files.size(file)>MAX_BYTES)throw new IOException("Missing or oversized imported PNG");
            return Files.readAllBytes(file);
        }
        try(var in=Minecraft.getInstance().getResourceManager().getResource(Identifier.tryParse(id)).orElseThrow(()->new IOException("Missing texture "+id)).open()){
            byte[] data=in.readNBytes(MAX_BYTES+1);if(data.length>MAX_BYTES)throw new IOException("Texture too large");return data;
        }
    }
    public static int[] dimensions(byte[] data)throws IOException{
        try(var in=new DataInputStream(new ByteArrayInputStream(data))){
            if(in.readLong()!=0x89504e470d0a1a0aL||in.readInt()!=13||in.readInt()!=0x49484452)throw new IOException("Not a PNG");
            int w=in.readInt(),h=in.readInt();if(w<1||h<1||w>1024||h>1024||(long)w*h>262144)throw new IOException("Atlas too large");
            return new int[]{w,h};
        }
    }
    static void validate(Asset asset){
        try{
            byte[] data=bytes(asset.texture());int[] d=dimensions(data);
            if(d[0]!=asset.columns()*asset.frameWidth()||d[1]!=asset.rows()*asset.frameHeight())throw new IOException("Atlas dimensions do not match frames");
            if(asset.texture().startsWith(PREFIX))register(asset.texture(),data);
        }catch(IOException ex){throw new IllegalArgumentException(ex.getMessage(),ex);}
    }
    private static void register(String id,byte[] data)throws IOException{
        if(REGISTERED.contains(id))return;
        if(REGISTERED.size()>=MAX_TEXTURES)throw new IOException("Local texture limit reached");
        NativeImage image=NativeImage.read(new ByteArrayInputStream(data));
        DynamicTexture texture=null;
        try{
            texture=new DynamicTexture(()->id,image);
            Minecraft.getInstance().getTextureManager().register(Identifier.tryParse(id),texture);
            REGISTERED.add(id);
        }catch(RuntimeException ex){if(texture!=null)texture.close();else image.close();throw new IOException("Texture registration failed",ex);}
    }
    public static void verifyLocal(String id,byte[] data)throws IOException{
        if(data.length>MAX_BYTES||!filename(id).equals(hash(data)+".png"))throw new IOException("Invalid texture hash or size");
        int[] d=dimensions(data);try(NativeImage image=NativeImage.read(new ByteArrayInputStream(data))){if(image.getWidth()!=d[0]||image.getHeight()!=d[1])throw new IOException("PNG decode mismatch");}
    }
    public static void installLocal(String id,byte[] data)throws IOException{
        verifyLocal(id,data);Files.createDirectories(library());Path dest=library().resolve(filename(id));
        if(Files.exists(dest,LinkOption.NOFOLLOW_LINKS)){if(!Arrays.equals(bytes(id),data))throw new IOException("Existing texture differs");}
        else Files.write(dest,data,StandardOpenOption.CREATE_NEW);
        register(id,data);
    }
    public static boolean ensureLocal(String id){
        try{if(REGISTERED.contains(id))return true;byte[] data=bytes(id);dimensions(data);if(!filename(id).equals(hash(data)+".png"))return false;register(id,data);return true;}
        catch(Exception ex){return false;}
    }
    /** Validate before importing a move bundle; no arbitrary path extraction. */
    static void verifyBundleAsset(Asset asset,byte[] data)throws IOException{
        if(data.length>MAX_BYTES)throw new IOException("Texture too large");
        int[] d=dimensions(data);
        if(d[0]!=asset.columns()*asset.frameWidth()||d[1]!=asset.rows()*asset.frameHeight())throw new IOException("Atlas dimensions do not match frames");
        String id=asset.texture();
        if(id.startsWith(PREFIX)){
            if(!filename(id).equals(hash(data)+".png"))throw new IOException("Imported texture content hash mismatch");
            try(NativeImage image=NativeImage.read(new ByteArrayInputStream(data))){if(image.getWidth()!=d[0]||image.getHeight()!=d[1])throw new IOException("PNG decode mismatch");}
        }else if(!Arrays.equals(bytes(id),data))throw new IOException("Bundled texture differs from installed resource: "+id);
    }
    static void installBundleAsset(Asset asset,byte[] data)throws IOException{
        String id=asset.texture();if(!id.startsWith(PREFIX))return;
        verifyBundleAsset(asset,data);Files.createDirectories(library());
        Path dest=library().resolve(filename(id));
        if(Files.exists(dest,LinkOption.NOFOLLOW_LINKS)){
            if(!Arrays.equals(bytes(id),data))throw new IOException("Existing texture content differs");
        }else Files.write(dest,data,StandardOpenOption.CREATE_NEW);
        register(id,data);
    }
    private static String hash(byte[] data)throws IOException{
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));}catch(java.security.NoSuchAlgorithmException ex){throw new IOException(ex);}
    }
    public static java.util.List<String> importFrames(String name,int columns,int rows)throws IOException{
        if(!VeilFxClient.studioAllowed())throw new IOException("Studio unavailable");
        if(!name.matches("[A-Za-z0-9_. -]{1,100}\\.png")||name.contains(".."))throw new IOException("Use an imports PNG filename");
        if(columns<1||rows<1||columns*rows<2||columns*rows>8)throw new IOException("Use 2–8 atlas frames");
        Path file=VeilFxPhaseProjects.directory().resolve("imports").resolve(name);
        if(!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)||Files.size(file)>MAX_BYTES)throw new IOException("Missing or oversized atlas");
        byte[] data=Files.readAllBytes(file);int[] d=dimensions(data);
        if(d[0]%columns!=0||d[1]%rows!=0)throw new IOException("Atlas dimensions do not divide evenly");
        var img=javax.imageio.ImageIO.read(new ByteArrayInputStream(data));
        if(img==null||img.getWidth()!=d[0]||img.getHeight()!=d[1])throw new IOException("Invalid atlas");
        int w=d[0]/columns,h=d[1]/rows;var frames=new LinkedHashMap<String,byte[]>();var order=new ArrayList<String>();
        for(int row=0;row<rows;row++)for(int col=0;col<columns;col++){
            var out=new ByteArrayOutputStream();if(!javax.imageio.ImageIO.write(img.getSubimage(col*w,row*h,w,h),"png",out))throw new IOException("PNG encoder unavailable");
            byte[] png=out.toByteArray();String id=PREFIX+hash(png)+".png";verifyLocal(id,png);frames.put(id,png);order.add(id);
        }
        if(REGISTERED.size()+frames.keySet().stream().filter(id->!REGISTERED.contains(id)).count()>MAX_TEXTURES)throw new IOException("Local texture limit reached");
        for(var row:frames.entrySet())installLocal(row.getKey(),row.getValue());return List.copyOf(order);
    }
    public static Asset importPng(String name,int columns,int rows,Shape shape,int rgb)throws IOException{
        if(!VeilFxClient.studioAllowed())throw new IOException("Studio unavailable");
        if(!name.matches("[A-Za-z0-9_. -]{1,100}\\.png")||name.contains(".."))throw new IOException("Use a PNG filename in the imports folder");
        Path inbox=VeilFxPhaseProjects.directory().resolve("imports");Files.createDirectories(inbox);
        Path file=inbox.resolve(name);
        if(!Files.isRegularFile(file)||Files.isSymbolicLink(file)||Files.size(file)>MAX_BYTES)throw new IOException("Put a PNG in veilfx-studio/imports first");
        byte[] data=Files.readAllBytes(file);int[] d=dimensions(data);
        if(columns<1||rows<1||columns>16||rows>16||d[0]%columns!=0||d[1]%rows!=0)throw new IOException("Invalid atlas grid");
        String hash;
        try{hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));}catch(java.security.NoSuchAlgorithmException ex){throw new IOException(ex);}
        String id=PREFIX+hash+".png";Asset asset=new Asset(id,shape,columns,rows,d[0]/columns,d[1]/rows,rgb);
        register(id,data);Files.createDirectories(library());
        Path dest=library().resolve(filename(id));if(!Files.exists(dest))Files.write(dest,data,StandardOpenOption.CREATE_NEW);
        return asset;
    }
}

package dev.maxmod.client.veilfx;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import dev.maxmod.MagicNetwork;
import static dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;

/** The original renderer is retained unless explicitly hidden by a supported phase adapter. */
public final class VeilFxPhaseProjects {
    private VeilFxPhaseProjects(){}
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final EnumMap<Phase,Project> SAVED=new EnumMap<>(Phase.class);
    private static final Set<Phase> LOADED=EnumSet.noneOf(Phase.class);
    private static Draft preview;
    private static Phase contactPhase;
    private static long contactTick;
    private static Object contactLevel;
    public record Project(VeilFxGraph graph,VeilFxPoseClip animation,boolean originalVisible) {
        public Project{Objects.requireNonNull(graph);Objects.requireNonNull(animation);}
    }
    public record Draft(Phase phase,Project project,float age,MagicNetwork.Visual visual){}
    public enum Template {
        ENERGY_RING("Ring sprite"), SOFT_CORE("Soft core"), ENERGY_SPHERE("Sphere"), SPARKS("Sparks"), BEAM("Beam"),
        CYLINDER("Cylinder"), CONE("Cone"), TORUS("3D ring"), ARC("3D arc"), CRESCENT("Crescent"),
        SHOCKWAVE("Shockwave"), FLASH("Flash"), SMOKE("Smoke"), EMBERS("Embers"), MOTES("Energy motes"),
        LIGHTNING("Lightning"), SLASH("Slash"), AURA("Aura shell");
        public final String label;Template(String label){this.label=label;}
    }
    static Path directory(){return Minecraft.getInstance().gameDirectory.toPath().resolve("veilfx-studio");}
    static Path projectFile(Phase phase){return directory().resolve("projects").resolve(phase.name().toLowerCase(Locale.ROOT)+".json");}
    static String id(Phase p){return "maxmod:veilfx/moves/"+p.name().toLowerCase(Locale.ROOT);}
    public static Project empty(Phase p){
        var one=Curve.constant(1);
        var nodes=new ArrayList<Node>();nodes.add(new Node("root",null,Renderer.TRANSFORM,Attachment.WORLD,Orientation.FIXED,null,one,one,one,one,one,1,0,0));
        if(VeilFxNativeImpactLayers.supports(p))nodes.addAll(VeilFxNativeImpactLayers.defaults(p));
        return new Project(new VeilFxGraph(id(p),1,p.duration,p.aura,nodes),VeilFxPoseClip.EMPTY,true);
    }
    static void validate(Phase p,Project project){
        validateStructure(p,project);
        for(var n:project.graph.nodes())if(n.asset()!=null)VeilFxImportedTextures.validate(n.asset());
    }
    static void validateStructure(Phase p,Project project){
        if(!heianRig(p)&&project.animation().keys().stream().anyMatch(k->k.joint().heian()))throw new IllegalArgumentException("Additional Heian joints in unrelated phase");
        if(!project.graph.id().equals(id(p))||project.graph.durationTicks()!=p.duration||project.graph.looping()!=p.aura)
            throw new IllegalArgumentException("Project phase or duration mismatch");
        if(project.graph.nodes().stream().filter(n->n.renderer().nativeImpact()).count()>VeilFxNativeImpactLayers.MAX_LAYERS)throw new IllegalArgumentException("Native impact layer budget exceeded");
        for(var n:project.graph.nodes()){
            if(n.renderer().nativeImpact()&&!VeilFxNativeImpactLayers.supports(p,n.renderer()))throw new IllegalArgumentException("Native impact layer in unrelated phase");
            if(n.renderer()==Renderer.TRAIL||n.emitter()!=null&&n.emitter().simulation()!=Simulation.LOCAL||!supportsAttachment(p,n))
                throw new IllegalArgumentException("Unsupported phase attachment or renderer");
        }
    }
    static boolean supportsAttachment(Phase phase,Node node){
        if(node.renderer().nativeLimb())return VeilFxNativeImpactLayers.jetLimbs(phase)&&node.attachment().limb()&&VeilFxNativeImpactLayers.supports(phase,node.renderer());
        if(node.attachment()==Attachment.WORLD)return true;
        if(node.renderer().nativeHeld())return VeilFxNativeImpactLayers.held(phase)&&node.attachment()==VeilFxNativeImpactLayers.heldAttachment(phase);
        if(node.renderer().nativeImpact())return node.renderer().nativeHand()&&(VeilFxNativeImpactLayers.hand(phase)||VeilFxNativeImpactLayers.windHand(phase))&&(node.attachment()==Attachment.MAIN_HAND||node.attachment()==Attachment.OFF_HAND);
        if(node.attachment()==Attachment.ENTITY)return true;
        return node.attachment()!=Attachment.WEAPON&&node.renderer()!=Renderer.EMITTER&&
                (node.orientation()==Orientation.FIXED||node.orientation()==Orientation.HORIZONTAL||node.orientation()==Orientation.VERTICAL);
    }
    public static boolean avatarAttachmentActive(){
        var game=Minecraft.getInstance();
        if(game.level==null||game.player==null||game.getSingleplayerServer()==null)return false;
        var d=preview();
        if(d!=null)return d.project.graph.nodes().stream().anyMatch(n->n.attachment()!=Attachment.WORLD);
        for(var effect:List.of(MagicNetwork.Effect.CHIDORI_CHARGE,MagicNetwork.Effect.QUINCY_BOW)){
            var sample=heldSample(game.player.getId(),liveHeldVisual(game.player.getId(),effect,game.level.getGameTime()));
            if(sample!=null&&sample.project().graph().nodes().stream().anyMatch(n->n.attachment()!=Attachment.WORLD&&!n.renderer().nativeImpact()))return true;
        }
        var castPose=dev.maxmod.client.MagicClient.pose(game.player.getId());
        if(castPose!=null){
            var cast=motionForCast(castPose.spell(),castPose.phase(),null);
            if(VeilFxMoveProfiles.castOnly(cast)&&game.level.getGameTime()-castPose.start()<cast.duration&&load(cast).graph.nodes().stream().anyMatch(n->n.attachment()!=Attachment.WORLD&&!n.renderer().nativeImpact()))return true;
        }
        var jet=jetLimbSample(game.player.getId());
        if(jet!=null&&jet.project().graph().nodes().stream().anyMatch(n->n.attachment()!=Attachment.WORLD&&!n.renderer().nativeImpact()))return true;
        var wind=windHandSample(game.player.getId());
        if(wind!=null&&wind.project().graph().nodes().stream().anyMatch(n->n.attachment()!=Attachment.WORLD&&!n.renderer().nativeImpact()))return true;
        var pose=dev.maxmod.client.MagicClient.pose(game.player.getId());
        boolean startup=pose!=null&&pose.spell()==dev.maxmod.Spell.DIVERGENT_FIST&&pose.phase()==MagicNetwork.CastPhase.START;
        return (startup&&load(Phase.FIST_STARTUP).graph.nodes().stream().anyMatch(n->n.attachment()!=Attachment.WORLD))
            ||(dev.maxmod.client.MagicClient.divergentArms(game.player.getId())&&load(Phase.FIST_COATING).graph.nodes().stream().anyMatch(n->n.attachment()!=Attachment.WORLD));
    }
    public static Project load(Phase p){
        var applied=VeilFxWorkspaceStore.entry(p);if(applied!=null)return applied.project();
        if(LOADED.add(p)){
            try{
                Path file=projectFile(p);
                if(Files.isRegularFile(file)&&Files.size(file)<=524288){
                    var project=decode(p,Files.readString(file));validate(p,project);SAVED.put(p,project);
                }
            }catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("VeilFX rejected phase project "+p,ex);}
        }
        var local=SAVED.get(p);
        if(local!=null)return local;
        // Previously shared projects remain the fallback until a dedicated project is saved.
        var parent=VeilFxMoveProfiles.inheritedPhase(p);
        if(parent!=null)return inheritProject(p,load(parent));
        return SAVED.computeIfAbsent(p,VeilFxPhaseProjects::empty);
    }
    static Project inheritProject(Phase phase,Project shared){
        var graph=shared.graph();
        return new Project(new VeilFxGraph(id(phase),graph.schemaVersion(),phase.duration,phase.aura,graph.nodes()),shared.animation(),shared.originalVisible());
    }
    public static boolean save(Phase p,Project project){
        if(!VeilFxClient.studioAllowed())return false;
        return VeilFxWorkspaceStore.save(Map.of(p,new VeilFxWorkspaceStore.Entry(project,VeilFxMoveProfiles.saved(p))));
    }
    static void write(Path file,String value)throws IOException{
        Files.createDirectories(file.getParent());Path temp=Files.createTempFile(file.getParent(),"veilfx-",".tmp");
        try{Files.writeString(temp,value);Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
        finally{Files.deleteIfExists(temp);}
    }
    public static String encode(Phase p,Project project){
        var root=new JsonObject();root.addProperty("schema",13);root.addProperty("move",p.spell.name());
        root.addProperty("phase",p.name());root.addProperty("original_visible",project.originalVisible);
        root.add("graph",JsonParser.parseString(VeilFxJson.encode(project.graph)));
        root.add("animation",GSON.toJsonTree(project.animation.keys()));
        return GSON.toJson(root);
    }
    public static Project decode(Phase p,String json){
        if(json.length()>524288)throw new IllegalArgumentException("Project too large");
        var root=JsonParser.parseString(json).getAsJsonObject();
        int schema=root.get("schema").getAsInt();
        if((schema<1||schema>13)||!p.name().equals(root.get("phase").getAsString())||!p.spell.name().equals(root.get("move").getAsString()))throw new IllegalArgumentException("Wrong move or phase");
        var keys=root.getAsJsonArray("animation");if(keys.size()>(heianRig(p)?VeilFxPoseClip.MAX_HEIAN_KEYS:VeilFxPoseClip.MAX_KEYS))throw new IllegalArgumentException("Too many animation keys");
        var list=new ArrayList<VeilFxPoseClip.Key>();
        for(var value:keys){var k=value.getAsJsonObject();list.add(new VeilFxPoseClip.Key(VeilFxPoseClip.Joint.valueOf(k.get("joint").getAsString()),VeilFxPoseClip.Axis.valueOf(k.get("axis").getAsString()),k.get("time").getAsDouble(),k.get("value").getAsDouble(),k.has("absolute")&&k.get("absolute").getAsBoolean()));}
        var graph=VeilFxJson.decode(GSON.toJson(root.get("graph")));
        if(VeilFxNativeImpactLayers.supports(p)&&(schema==1||schema==2&&(p==Phase.FIST_INITIAL||p==Phase.FIST_PENDING)||schema<4&&VeilFxNativeImpactLayers.hand(p)||schema<5&&VeilFxNativeImpactLayers.aura(p)||schema<6&&VeilFxNativeImpactLayers.vasto(p)))graph=VeilFxNativeImpactLayers.migrate(graph,p);
        if(schema<8)graph=VeilFxNativeImpactLayers.migrateShader(graph,p);
        if(schema<9)graph=VeilFxNativeImpactLayers.migrateWindMaterial(graph,p);
        if(schema<10&&p==Phase.FIREBALL_CHARGE_POSE)graph=VeilFxNativeParticles.migrate(graph,p);
        if(schema<11&&VeilFxNativeParticles.expandedPhase(p))graph=VeilFxNativeParticles.migrate(graph,p);
        if(schema<12&&VeilFxNativeParticles.waterPhase(p))graph=VeilFxNativeParticles.migrate(graph,p);
        if(schema<13&&VeilFxNativeParticles.waterExtension(p))graph=VeilFxNativeParticles.migrate(graph,p);
        return new Project(graph,new VeilFxPoseClip(list),root.get("original_visible").getAsBoolean());
    }
    public static Project add(Project p,Template template){
        var nodes=new ArrayList<>(p.graph.nodes());int i=1;
        var ids=nodes.stream().map(Node::id).collect(java.util.stream.Collectors.toSet());
        while(ids.contains(template.name().toLowerCase(Locale.ROOT)+"_"+i))i++;
        String id=template.name().toLowerCase(Locale.ROOT)+"_"+i;
        Renderer kind=switch(template){
            case ENERGY_SPHERE,CYLINDER,CONE,TORUS,ARC,CRESCENT,SLASH,AURA->Renderer.MESH;
            case SPARKS,SMOKE,EMBERS,MOTES->Renderer.EMITTER;case BEAM->Renderer.BEAM;default->Renderer.SPRITE;
        };
        Shape shape=switch(template){case ENERGY_SPHERE,AURA->Shape.ELLIPSOID;case CYLINDER->Shape.CYLINDER;case CONE->Shape.CONE;case TORUS->Shape.TORUS;case ARC->Shape.ARC;case CRESCENT,SLASH->Shape.CRESCENT;case BEAM->Shape.TUBE;default->Shape.QUAD;};
        boolean ring=template==Template.ENERGY_RING||template==Template.SPARKS||template==Template.SHOCKWAVE;
        boolean lightning=template==Template.LIGHTNING;
        boolean solid=kind==Renderer.MESH&&template!=Template.AURA||kind==Renderer.BEAM;
        String texture=ring?"template_ring":lightning?"template_lightning":solid?"template_white":template==Template.SMOKE?"template_smoke":"template_core";
        int frames=ring||lightning?4:1;
        var asset=new Asset("maxmod:textures/veilfx/"+texture+".png",shape,frames,1,32,32,0xffffff);
        var material=new Material("maxmod:veilfx/template",Blend.ALPHA,template==Template.SMOKE?0:1,template==Template.SMOKE?0:.5,8,true,false,.25,.15);
        var one=Curve.constant(1);Curve w=one,h=one,d=Curve.constant(kind==Renderer.BEAM?2:1),alpha=one;
        Orientation orientation=kind==Renderer.SPRITE||kind==Renderer.EMITTER?Orientation.BILLBOARD:Orientation.FIXED;
        Emitter emitter=null;int budget=0;
        switch(template){
            case SPARKS -> {w=h=Curve.constant(.16);emitter=new Emitter(2,4,10,.4,.06,Motion.REPEL);budget=32;}
            case SMOKE -> {w=h=new Curve(List.of(new Key(0,.25),new Key(1,.85)));emitter=new Emitter(2,4,26,.28,.025,Motion.DRIFT);budget=64;alpha=Curve.constant(.55);}
            case EMBERS -> {w=h=Curve.constant(.09);emitter=new Emitter(3,6,20,.48,.055,Motion.SPIRAL);budget=96;}
            case MOTES -> {w=h=Curve.constant(.13);emitter=new Emitter(2,8,24,.62,.035,Motion.ORBIT);budget=64;}
            case SHOCKWAVE -> {w=h=new Curve(List.of(new Key(0,.1),new Key(1,4)),Interpolation.SMOOTH);alpha=new Curve(List.of(new Key(0,1),new Key(1,0)));orientation=Orientation.HORIZONTAL;}
            case FLASH -> {w=h=new Curve(List.of(new Key(0,.3),new Key(.15,1.6),new Key(1,.1)));alpha=new Curve(List.of(new Key(0,1),new Key(.25,.7),new Key(1,0)));}
            case LIGHTNING -> {w=Curve.constant(.6);h=Curve.constant(2);orientation=Orientation.ADAPTIVE;}
            case SLASH -> {w=Curve.constant(2);h=Curve.constant(1.4);d=Curve.constant(.35);alpha=new Curve(List.of(new Key(0,1),new Key(1,0))); }
            case AURA -> {w=d=Curve.constant(1.25);h=Curve.constant(2.6);alpha=new Curve(List.of(new Key(0,.5),new Key(.5,.8),new Key(1,.5))); }
            default -> {}
        }
        nodes.add(new Node(id,null,kind,Attachment.WORLD,orientation,material,w,h,d,alpha,one,frames,frames>1?.3:0,budget,
                Spatial.IDENTITY,asset,emitter,Window.ALWAYS));
        return withGraph(p,new VeilFxGraph(p.graph.id(),1,p.graph.durationTicks(),p.graph.looping(),nodes));
    }
    static Project withGraph(Project p,VeilFxGraph g){return new Project(g,p.animation,p.originalVisible);}
    static Project replace(Project p,int index,Node n){
        var nodes=new ArrayList<>(p.graph.nodes());nodes.set(index,n);return withGraph(p,new VeilFxGraph(p.graph.id(),1,p.graph.durationTicks(),p.graph.looping(),nodes));
    }
    public static Path export(Phase phase,Project project)throws IOException{return export(phase,project,VeilFxMoveProfiles.saved(phase));}
    public static Path export(Phase phase,Project project,VeilFxMoveProfiles.Style style)throws IOException{
        if(!VeilFxClient.studioAllowed())throw new IOException("Studio unavailable");
        validate(phase,project);var dir=directory().resolve("exports");Files.createDirectories(dir);
        Path output=dir.resolve(phase.name().toLowerCase(Locale.ROOT)+"-"+UUID.randomUUID()+".zip"),temp=Files.createTempFile(dir,"export-",".tmp");
        try{
            try(var zip=new ZipOutputStream(Files.newOutputStream(temp))){
                var budget=new VeilFxMoveBundle.ExportBudget();
                entry(zip,budget,"phase.json",encode(phase,project).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                entry(zip,budget,"legacy-profile.json",GSON.toJson(style).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                var assets=new TreeSet<String>();for(Node n:project.graph.nodes())if(n.asset()!=null)assets.add(n.asset().texture());
                var manifest=new JsonObject();
                for(String texture:assets){
                    String path="assets/"+texture.replace(':','/');entry(zip,budget,path,VeilFxImportedTextures.bytes(texture));manifest.addProperty(texture,path);
                }
                entry(zip,budget,"assets.json",GSON.toJson(manifest).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                entry(zip,budget,"README.txt",("VeilFX phase bundle v1\nMove: "+phase.spell.name()+"\nPhase: "+phase.name()+"\nOriginal renderer remains part of Veilbound. No gameplay data.\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
            if(Files.size(temp)>VeilFxMoveBundle.MAX_TOTAL)throw new IOException("Compressed move bundle exceeds import budget");
            Files.move(temp,output,StandardCopyOption.ATOMIC_MOVE);return output;
        }finally{Files.deleteIfExists(temp);}
    }
    public static Path exportMove(Phase selected,Project draft,VeilFxMoveProfiles.Style style)throws IOException{
        return exportMove(selected,Map.of(selected,draft),Map.of(selected,style));
    }
    public static Path exportMove(Phase selected,Map<Phase,Project> drafts,Map<Phase,VeilFxMoveProfiles.Style> styles)throws IOException{
        if(!VeilFxClient.studioAllowed())throw new IOException("Studio unavailable");
        var dir=directory().resolve("exports");Files.createDirectories(dir);
        Path output=dir.resolve(selected.spell.name().toLowerCase(Locale.ROOT)+"-"+UUID.randomUUID()+".zip");
        Path temp=Files.createTempFile(dir,"move-",".tmp");
        try{
            try(var zip=new ZipOutputStream(Files.newOutputStream(temp))){
                var budget=new VeilFxMoveBundle.ExportBudget();
                var manifest=new JsonObject();manifest.addProperty("schema",1);manifest.addProperty("move",selected.spell.name());
                var phases=new JsonArray();var assets=new TreeSet<String>();
                for(Phase phase:VeilFxMoveProfiles.phases(selected.spell)){
                    Project p=drafts.getOrDefault(phase,load(phase));validate(phase,p);
                    String prefix="phases/"+phase.name().toLowerCase(Locale.ROOT)+"/";
                    entry(zip,budget,prefix+"phase.json",encode(phase,p).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    entry(zip,budget,prefix+"legacy-profile.json",GSON.toJson(styles.getOrDefault(phase,VeilFxMoveProfiles.saved(phase))).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    phases.add(phase.name());
                    for(Node n:p.graph.nodes())if(n.asset()!=null)assets.add(n.asset().texture());
                }
                manifest.add("phases",phases);var textures=new JsonObject();
                long total=0;
                for(String texture:assets){
                    byte[] data=VeilFxImportedTextures.bytes(texture);total+=data.length;
                    if(total>32L*1024*1024)throw new IOException("Move bundle exceeds asset budget");
                    String path="assets/"+texture.replace(':','/');entry(zip,budget,path,data);textures.addProperty(texture,path);
                }
                manifest.add("textures",textures);entry(zip,budget,"manifest.json",GSON.toJson(manifest).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                entry(zip,budget,"README.txt","VeilFX move bundle v1. All connected phases, authored animation keys, settings and referenced PNGs. Original procedural geometry resides in Veilbound source. No gameplay data.\n".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
            if(Files.size(temp)>VeilFxMoveBundle.MAX_TOTAL)throw new IOException("Compressed move bundle exceeds import budget");
            Files.move(temp,output,StandardCopyOption.ATOMIC_MOVE);return output;
        }finally{Files.deleteIfExists(temp);}
    }
    private static void entry(ZipOutputStream zip,VeilFxMoveBundle.ExportBudget budget,String path,byte[] data)throws IOException{
        budget.accept(data.length);
        zip.putNextEntry(new ZipEntry(path));zip.write(data);zip.closeEntry();
    }
    public static void sample(Phase phase,Project project,float age){sample(phase,project,VeilFxMoveProfiles.saved(phase),age);}
    public static void sample(Phase phase,Project project,VeilFxMoveProfiles.Style style,float age){
        VeilFxMoveProfiles.sample(phase,style,age);
        var visual=VeilFxMoveProfiles.rawPreview();
        if(visual!=null)preview=new Draft(phase,project,age,visual.visual());
    }
    public static void clear(){preview=null;VeilFxPlayerAnimation.clearNative();VeilFxMoveProfiles.clear();}
    public static void resetWorld(){clear();contactPhase=null;contactLevel=null;VeilFxRenderer.clearMoveAttachments();}
    public static void observe(MagicNetwork.Visual v,long tick){
        var game=Minecraft.getInstance();
        if(game.level==null||game.player==null||game.getSingleplayerServer()==null||v.source()!=game.player.getId())return;
        Phase phase=VeilFxMoveProfiles.phase(v);
        if(phase==Phase.FIST_INITIAL||phase==Phase.FIST_DELAYED||phase==Phase.FIST_CRIMSON){contactPhase=phase;contactTick=tick;contactLevel=game.level;}
    }
    public static Draft preview(){return VeilFxClient.studioAllowed()?preview:null;}
    public static Draft previewForOwner(int owner){
        var game=Minecraft.getInstance();return game.player!=null&&game.player.getId()==owner?preview():null;
    }
    /** Existing native cast evaluator, selected for rendering only. Contacts/coating have no dedicated cast pose. */
    public static MagicNetwork.CastPhase nativeCastPhase(Phase phase){
        return switch(phase){
            case SPEED_BARRAGE_POSE,SPEED_DODGE_POSE,LIGHTNING_THROW_POSE,VORTEX_POSE,FLASH_TIME_POSE,TORNADO_SUMMON_POSE,INFINITE_MASS_PUNCH_POSE,GOD_OF_SPEED_POSE,AIR_GUST_CAST,AIR_VORTEX_CAST,TORNADO_CAST,TRI_TORNADO_CAST,MEGA_TORNADO_CAST,UPDRAFT_CAST,RIFT_ANCHOR_CAST,RIFT_GATE_CAST,SPATIAL_FOLD_APERTURES,SPATIAL_SHEAR_RELEASE,HR_PRESSURE_RELEASE,HR_STEP_RELEASE,HR_BRACE_RELEASE,HR_SKYBREAK_RELEASE,HR_RISING_RELEASE,HR_CANNON_RELEASE,HR_COUNTER_RELEASE,HR_FLASH_RELEASE,HR_METEOR_DIVE,HR_WALL_RELEASE,HR_RUPTURE_RELEASE,HR_LIMIT_RELEASE,HR_ABSOLUTE_RISE,HR_SSS_PRESSURE_RELEASE,HR_SSS_STEP_RELEASE,HR_SSS_BRACE_RELEASE,HR_SSS_SKYBREAK_RELEASE,HR_SSS_RISING_RELEASE,HR_SSS_CANNON_RELEASE,HR_SSS_COUNTER_RELEASE,HR_SSS_FLASH_RELEASE,HR_SSS_METEOR_DIVE,HR_SSS_WALL_RELEASE,HR_SSS_RUPTURE_RELEASE,FROST_NOVA_RELEASE,FROST_WARD_FIELD,GLACIAL_SURGE_RELEASE,WHITEOUT_RELEASE,FIST_STARTUP,CERO_CHARGE,DOBLE_CHARGE,CHIDORI_HAND,CHIDORI_AWAKENED_HAND -> MagicNetwork.CastPhase.START;
            case TRUE_VASTO_CONVERGENCE,OSCURAS_CHARGE,DOBLE_INCOMPLETE_RIGHT_CHARGE,DOBLE_INCOMPLETE_LEFT_CHARGE,DOBLE_PRIMAL_RIGHT_CHARGE,DOBLE_PRIMAL_LEFT_CHARGE,DOBLE_SUPREME_RIGHT_CHARGE,DOBLE_SUPREME_LEFT_CHARGE -> MagicNetwork.CastPhase.CHARGE;
            case DOBLE_INCOMPLETE_RIGHT_SWEEP,DOBLE_INCOMPLETE_LEFT_SWEEP,DOBLE_PRIMAL_RIGHT_SWEEP,DOBLE_PRIMAL_LEFT_SWEEP,DOBLE_SUPREME_RIGHT_SWEEP,DOBLE_SUPREME_LEFT_SWEEP -> MagicNetwork.CastPhase.CHANNEL;
            case ABSOLUTE_RISE,OSCURAS_RELEASE,POINT_BLANK_INCOMPLETE_BEAM,POINT_BLANK_PRIMAL_BEAM,POINT_BLANK_SUPREME_BEAM,CERO_POINT_BLANK -> MagicNetwork.CastPhase.RELEASE;
            case HEIAN_SHRINE_FORM,HEIAN_SHRINE_OPEN_FORM,HEIAN_INCARNATION,FIREBALL_CHARGE_POSE,NOVA_CHARGE,NOVA_BLACK_CHARGE,SSJ_CHARGE, SUDO_CHARGE, SUDO_CERO_CHARGE, GRAN_CHARGE, GRAN_INCOMPLETE_CHARGE, GRAN_PRIMAL_CHARGE,GRAN_SUPREME_CHARGE, PURPLE_DIRECT_CHARGE,FUGA_CHARGE,FUGA_BLACK_CHARGE,HEIAN_FUGA_CHARGE,HEIAN_FUGA_BLACK_CHARGE,KAME_CHARGE,QUICK_KAME_CHARGE,DISC_CHARGE,QUICK_DISC_CHARGE,SPIRIT_CHARGE,BOW_DRAW,BOW_BLUT_DRAW,BOW_ASCENDED_DRAW,BOW_ASCENDED_BLUT_DRAW -> MagicNetwork.CastPhase.CHARGE;
            case FIREBALL_RELEASE_POSE,NOVA_RELEASE_POSE,HR_METEOR_LANDING,HR_SSS_METEOR_LANDING,SUDO_RISE, GRAN_RELEASE, GRAN_INCOMPLETE_RELEASE, GRAN_PRIMAL_RELEASE,GRAN_SUPREME_RELEASE, SPECIAL_RELEASE, PURPLE_TRAVEL, FINAL_WAVE,RAIGO_FALL,HAKAI_IMPACT,GOD_SPLIT_BASE,GOD_SPLIT_ROSE,BLACK_BEAM_BASE,BLACK_BEAM_ROSE,KAME_RELEASE,QUICK_KAME_RELEASE,CHIDORI_CONTACT -> MagicNetwork.CastPhase.RELEASE;
            case KAME_SWEEP,QUICK_KAME_CHANNEL -> MagicNetwork.CastPhase.CHANNEL;
            case SPECIAL_CHARGE, FINAL_CHARGE,RAIGO_CHARGE -> MagicNetwork.CastPhase.START;
            case KAGUNE_DRAGON_START -> MagicNetwork.CastPhase.START;
            case KAGUNE_DRAGON_TRAVEL -> MagicNetwork.CastPhase.CHANNEL;
            case KAGUNE_DRAGON_EMERGE -> MagicNetwork.CastPhase.RELEASE;
            default -> null;
        };
    }
    /** Variant motion must be selected from the actual current cast visual, never inferred from enum order. */
    public static boolean requiresVisualMotion(Phase phase){if(VeilFxMoveProfiles.heavenlySupreme(phase))return true;return switch(phase){case OSCURAS_CHARGE,OSCURAS_RELEASE,DOBLE_INCOMPLETE_RIGHT_CHARGE,DOBLE_INCOMPLETE_LEFT_CHARGE,DOBLE_PRIMAL_RIGHT_CHARGE,DOBLE_PRIMAL_LEFT_CHARGE,DOBLE_SUPREME_RIGHT_CHARGE,DOBLE_SUPREME_LEFT_CHARGE,DOBLE_INCOMPLETE_RIGHT_SWEEP,DOBLE_INCOMPLETE_LEFT_SWEEP,DOBLE_PRIMAL_RIGHT_SWEEP,DOBLE_PRIMAL_LEFT_SWEEP,DOBLE_SUPREME_RIGHT_SWEEP,DOBLE_SUPREME_LEFT_SWEEP,POINT_BLANK_INCOMPLETE_BEAM,POINT_BLANK_PRIMAL_BEAM,POINT_BLANK_SUPREME_BEAM,GRAN_INCOMPLETE_CHARGE,GRAN_PRIMAL_CHARGE,GRAN_SUPREME_CHARGE,GRAN_INCOMPLETE_RELEASE,GRAN_PRIMAL_RELEASE,GRAN_SUPREME_RELEASE,HEIAN_SHRINE_FORM,HEIAN_SHRINE_OPEN_FORM,NOVA_CHARGE,NOVA_BLACK_CHARGE,CHIDORI_CONTACT,CHIDORI_HAND,CHIDORI_AWAKENED_HAND,BOW_DRAW,BOW_BLUT_DRAW,BOW_ASCENDED_DRAW,BOW_ASCENDED_BLUT_DRAW,FUGA_CHARGE,FUGA_BLACK_CHARGE,HEIAN_FUGA_CHARGE,HEIAN_FUGA_BLACK_CHARGE,HAKAI_IMPACT,GOD_SPLIT_BASE,GOD_SPLIT_ROSE,BLACK_BEAM_BASE,BLACK_BEAM_ROSE,CERO_CHARGE,DOBLE_CHARGE,KAME_CHARGE,QUICK_KAME_CHARGE,DISC_CHARGE,QUICK_DISC_CHARGE,SPIRIT_CHARGE,KAME_RELEASE,QUICK_KAME_RELEASE,KAME_SWEEP,QUICK_KAME_CHANNEL->true;default->false;};}
    public static Phase motionForCast(dev.maxmod.Spell spell,MagicNetwork.CastPhase cast,Phase observed){
        if(observed!=null&&observed.spell==spell&&nativeCastPhase(observed)==cast)return observed;
        var candidates=VeilFxMoveProfiles.phases(spell).stream().filter(p->nativeCastPhase(p)==cast&&!requiresVisualMotion(p)).toList();
        return candidates.size()==1?candidates.getFirst():null;
    }
    public static boolean heianRig(Phase phase){return phase==Phase.HEIAN_INCARNATION||phase==Phase.HEIAN_MANTLE||phase==Phase.HEIAN_FUGA_CHARGE||phase==Phase.HEIAN_FUGA_BLACK_CHARGE||phase==Phase.HEIAN_SHRINE_FORM||phase==Phase.HEIAN_SHRINE_OPEN_FORM;}
    public static boolean hasNativeMotion(Phase phase){return heianRig(phase)||phase==Phase.VASTO_CHARGE||nativeCastPhase(phase)!=null;}
    public static dev.maxmod.client.MagicClient.Pose nativePreviewPose(Draft draft,long now){
        var cast=nativeCastPhase(draft.phase());
        return cast==null?null:new dev.maxmod.client.MagicClient.Pose(draft.phase().spell,now-(long)draft.age(),cast);
    }
    public static Project forVisual(MagicNetwork.Visual v){
        var d=preview();if(d!=null&&v==d.visual)return d.project;
        if(Minecraft.getInstance().getSingleplayerServer()==null)return null;
        Phase p=VeilFxMoveProfiles.phase(v);return p==null?null:load(p);
    }
    public static Phase visualPhase(MagicNetwork.Visual v){var d=preview();return d!=null&&d.visual==v?d.phase:VeilFxMoveProfiles.phase(v);}
    public static boolean hideOriginal(MagicNetwork.Visual v){
        var p=forVisual(v);return p!=null&&!p.originalVisible();
    }
    /** Startup has its own authoritative Cast START clock, not the repeated hand visual packet. */
    public static List<VeilFxRuntime.Frame> avatarFrames(long tick,double partial){
        var game=Minecraft.getInstance();
        if(game.level==null||game.player==null||game.getSingleplayerServer()==null)return List.of();
        var p=game.player;var draft=preview();var out=new ArrayList<VeilFxRuntime.Frame>();
        if(draft!=null){
            if(VeilFxMoveProfiles.castOnly(draft.phase)||VeilFxMoveProfiles.particleOnly(draft.phase)||draft.phase==Phase.FIST_STARTUP||draft.phase==Phase.FIST_COATING||VeilFxNativeImpactLayers.windHand(draft.phase)||VeilFxNativeImpactLayers.jetLimbs(draft.phase)||VeilFxNativeImpactLayers.held(draft.phase)){
                var f=frame(draft.phase,draft.project,p.getPosition((float)partial),draft.age);
                if(f!=null)out.add(f);
            }
            if(draft.phase==Phase.FIREBALL_CHARGE_POSE||VeilFxNativeParticles.expandedPhase(draft.phase)||VeilFxNativeParticles.waterPhase(draft.phase)){
                var particlePreview=VeilFxNativeParticles.preview(draft.project,draft.phase,draft.age,Math.abs(draft.visual.scale()));
                if(particlePreview!=null){var f=frame(draft.phase,particlePreview,VeilFxNativeParticles.previewAnchor(draft.phase,draft.visual),draft.age,null);if(f!=null)out.add(f);}
            }
            return List.copyOf(out);
        }
        for(var effect:List.of(MagicNetwork.Effect.CHIDORI_CHARGE,MagicNetwork.Effect.QUINCY_BOW)){
            var v=liveHeldVisual(p.getId(),effect,tick);var sample=heldSample(p.getId(),v);
            if(sample!=null){var f=frame(sample.phase(),sample.project(),p.getPosition((float)partial),sample.normalized()*sample.phase().duration);if(f!=null)out.add(f);}
        }
        var pose=dev.maxmod.client.MagicClient.pose(p.getId());
        if(pose!=null){
            var cast=motionForCast(pose.spell(),pose.phase(),null);
            double age=tick-pose.start()+partial;
            if(VeilFxMoveProfiles.castOnly(cast)&&age>=0&&age<cast.duration){
                var f=frame(cast,load(cast),p.getPosition((float)partial),age);
                if(f!=null)out.add(f);
            }
        }
        if(pose!=null&&pose.spell()==dev.maxmod.Spell.DIVERGENT_FIST&&pose.phase()==MagicNetwork.CastPhase.START){
            double age=tick-pose.start()+partial;
            if(age>=0&&age<Phase.FIST_STARTUP.duration){
                var f=frame(Phase.FIST_STARTUP,load(Phase.FIST_STARTUP),p.getPosition((float)partial),age);
                if(f!=null)out.add(f);
            }
        }
        if(dev.maxmod.client.MagicClient.divergentArms(p.getId())){
            var f=frame(Phase.FIST_COATING,load(Phase.FIST_COATING),p.getPosition((float)partial),(tick+partial)%Phase.FIST_COATING.duration);
            if(f!=null)out.add(f);
        }
        var jet=jetLimbSample(p.getId());
        if(jet!=null){var f=frame(jet.phase(),jet.project(),p.getPosition((float)partial),jet.normalized()*jet.phase().duration);if(f!=null)out.add(f);}
        var wind=windHandSample(p.getId());
        if(wind!=null){var f=frame(wind.phase(),wind.project(),p.getPosition((float)partial),wind.normalized()*wind.phase().duration);if(f!=null)out.add(f);}
        return List.copyOf(out);
    }
    public record HeldSample(Phase phase,Project project,double normalized,VeilFxMoveProfiles.Style style,MagicNetwork.Visual visual){}
    private static MagicNetwork.Visual liveHeldVisual(int owner,MagicNetwork.Effect effect,long tick){
        return effect==MagicNetwork.Effect.CHIDORI_CHARGE?dev.maxmod.client.SpellVisuals.chidoriVisual(owner,tick):dev.maxmod.client.QuincyBowLayer.studioVisual(owner);
    }
    public static MagicNetwork.Visual heldVisual(int owner,MagicNetwork.Effect effect,MagicNetwork.Visual original){
        var d=previewForOwner(owner);
        return d==null?original:d.visual().effect()==effect?d.visual():null;
    }
    public static HeldSample heldSample(int owner,MagicNetwork.Visual visual){
        var game=Minecraft.getInstance();
        if(visual==null||game.player==null||game.level==null||game.player.getId()!=owner||game.getSingleplayerServer()==null)return null;
        var d=previewForOwner(owner);
        if(d!=null){
            if(!VeilFxNativeImpactLayers.held(d.phase())||d.visual()!=visual)return null;
            return new HeldSample(d.phase(),d.project(),Math.clamp(d.age()/d.phase().duration,0,1),VeilFxMoveProfiles.style(visual),visual);
        }
        var phase=VeilFxMoveProfiles.phase(visual);if(!VeilFxNativeImpactLayers.held(phase))return null;
        return new HeldSample(phase,load(phase),VeilFxMoveProfiles.heldProgress(visual.effect(),visual.scale(),visual.studioProgress()),VeilFxMoveProfiles.saved(phase),visual);
    }
    public record HandSample(Phase phase,Project project,double normalized){}
    public static HandSample handSample(int owner){
        var game=Minecraft.getInstance();if(game.player==null||game.level==null||game.player.getId()!=owner||game.getSingleplayerServer()==null)return null;
        var d=preview();if(d!=null&&VeilFxNativeImpactLayers.hand(d.phase))return new HandSample(d.phase,d.project,d.project.graph.normalizedAge(d.age));
        var pose=dev.maxmod.client.MagicClient.pose(owner);double tick=game.level.getGameTime()+game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        if(pose!=null&&pose.spell()==dev.maxmod.Spell.DIVERGENT_FIST&&pose.phase()==MagicNetwork.CastPhase.START){double age=tick-pose.start();if(age>=0&&age<Phase.FIST_STARTUP.duration)return new HandSample(Phase.FIST_STARTUP,load(Phase.FIST_STARTUP),age/Phase.FIST_STARTUP.duration);}
        return new HandSample(Phase.FIST_COATING,load(Phase.FIST_COATING),(tick%Phase.FIST_COATING.duration)/Phase.FIST_COATING.duration);
    }
    public static HandSample jetLimbSample(int owner){
        var game=Minecraft.getInstance();
        if(game.player==null||game.level==null||game.player.getId()!=owner||game.getSingleplayerServer()==null)return null;
        var d=previewForOwner(owner);
        if(d!=null)return VeilFxNativeImpactLayers.jetLimbs(d.phase())?new HandSample(d.phase(),d.project(),d.project().graph().normalizedAge(d.age())):null;
        var phase=dev.maxmod.client.DivergentFistLayer.jetLimbPhase(owner,game.level.getGameTime());
        if(phase==null)return null;
        double tick=game.level.getGameTime()+game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        return new HandSample(phase,load(phase),(tick%phase.duration)/phase.duration);
    }
    public static HandSample windHandSample(int owner){
        var game=Minecraft.getInstance();
        if(game.player==null||game.level==null||game.player.getId()!=owner||game.getSingleplayerServer()==null)return null;
        var d=previewForOwner(owner);
        if(d!=null)return VeilFxNativeImpactLayers.windHand(d.phase())?new HandSample(d.phase(),d.project(),d.project().graph().normalizedAge(d.age())):null;
        if(!dev.maxmod.client.DivergentFistLayer.windActive(owner))return null;
        var phase=Phase.AIR_FIST_COATING;
        double tick=game.level.getGameTime()+game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        return new HandSample(phase,load(phase),(tick%phase.duration)/phase.duration);
    }
    public static boolean handOriginalVisible(int owner){var sample=handSample(owner);return sample==null||sample.project().originalVisible();}
    public record PoseSample(VeilFxPoseClip clip,double normalized){}
    public static PoseSample poseSample(int owner,float partial){
        var game=Minecraft.getInstance();
        if(game.level==null||game.player==null||game.player.getId()!=owner||game.getSingleplayerServer()==null)return null;
        var d=preview();if(d!=null)return new PoseSample(d.project.animation,Math.clamp(d.age/d.phase.duration,0,1));
        var current=dev.maxmod.client.MagicClient.pose(owner);
        if(current!=null&&current.spell()==dev.maxmod.Spell.SHRINE_DOMAIN&&current.phase()==MagicNetwork.CastPhase.CHARGE&&dev.maxmod.client.MagicClient.heian(owner)>=2){
            var formation=dev.maxmod.client.SpellVisuals.heianFormationPose(owner,partial);
            if(formation!=null)return new PoseSample(load(formation.phase()).animation(),formation.normalized());
        }
        var kagune=dev.maxmod.client.SpellVisuals.kaguneMove(owner,game.level.getGameTime(),partial);
        if(kagune!=null){
            Phase phase=VeilFxMoveProfiles.kagunePhase(kagune.visual());
            return new PoseSample(load(phase).animation,Math.clamp(kagune.age()/phase.duration,0,1));
        }
        float dragonAge = dev.maxmod.client.SpellVisuals.kaguneDragonAge(owner, game.level.getGameTime(), partial);
        if (dragonAge >= 0) {
            int stage = dev.maxmod.client.KaguneVisuals.dragonPhase(dragonAge);
            Phase phase = switch (stage) {
                case 1 -> Phase.KAGUNE_DRAGON_START;
                case 2 -> Phase.KAGUNE_DRAGON_TRAVEL;
                default -> Phase.KAGUNE_DRAGON_EMERGE;
            };
            double phaseAge = dragonAge - dev.maxmod.client.KaguneVisuals.phaseOffset(stage);
            return new PoseSample(load(phase).animation, Math.clamp(phaseAge / phase.duration, 0, 1));
        }
        if(contactLevel==game.level&&contactPhase!=null){
            double t=game.level.getGameTime()-contactTick+partial;
            if(t>=0&&t<contactPhase.duration){var clip=load(contactPhase).animation;if(!clip.keys().isEmpty())return new PoseSample(clip,t/contactPhase.duration);}
        }
        float horn=dev.maxmod.client.SpellVisuals.vastoChargeProgress(owner);
        if(horn>0)return new PoseSample(load(Phase.VASTO_CHARGE).animation,Math.clamp(horn,0,1));
        float sudo=dev.maxmod.client.SpellVisuals.sudoCeroChargeProgress(owner);
        if(sudo>0)return new PoseSample(load(Phase.SUDO_CERO_CHARGE).animation,sudo);
        var pose=dev.maxmod.client.MagicClient.pose(owner);
        if(pose==null){
            if(dev.maxmod.client.MagicClient.divergentArms(owner)){
                var clip=load(Phase.FIST_COATING).animation;
                if(!clip.keys().isEmpty())return new PoseSample(clip,((game.level.getGameTime()+partial)%Phase.FIST_COATING.duration)/Phase.FIST_COATING.duration);
            }
            var wind=windHandSample(owner);
            if(wind!=null&&!wind.project().animation().keys().isEmpty())return new PoseSample(wind.project().animation(),wind.normalized());
            var jet=jetLimbSample(owner);
            if(jet!=null&&!jet.project().animation().keys().isEmpty())return new PoseSample(jet.project().animation(),jet.normalized());
            if(dev.maxmod.client.MagicClient.heian(owner)>=2){var clip=load(Phase.HEIAN_MANTLE).animation();if(!clip.keys().isEmpty())return new PoseSample(clip,((game.level.getGameTime()+partial)%Phase.HEIAN_MANTLE.duration)/Phase.HEIAN_MANTLE.duration);}
            return null;
        }
        Phase phase=null;
        if(pose.phase()==MagicNetwork.CastPhase.START&&pose.spell()==dev.maxmod.Spell.DIVERGENT_FIST)phase=Phase.FIST_STARTUP;
        if(pose.phase()==MagicNetwork.CastPhase.CHARGE&&pose.spell()==dev.maxmod.Spell.SUPER_SAIYAN)phase=Phase.SSJ_CHARGE;
        if (pose.spell() == dev.maxmod.Spell.SUDO_VASTO_LORDE) {
            if (pose.phase() == MagicNetwork.CastPhase.CHARGE) phase = Phase.SUDO_CHARGE;
            if (pose.phase() == MagicNetwork.CastPhase.RELEASE) phase = Phase.SUDO_RISE;
        }
        if(pose.spell()==dev.maxmod.Spell.CHIDORI||pose.spell()==dev.maxmod.Spell.HEILIG_BOGEN){
            var effect=pose.spell()==dev.maxmod.Spell.CHIDORI?MagicNetwork.Effect.CHIDORI_CHARGE:MagicNetwork.Effect.QUINCY_BOW;
            var sample=heldSample(owner,liveHeldVisual(owner,effect,game.level.getGameTime()));
            if(sample!=null&&nativeCastPhase(sample.phase())==pose.phase())return new PoseSample(sample.project().animation(),sample.normalized());
        }
        var castVisual=dev.maxmod.client.SpellVisuals.activeStudioCastVisual(owner,pose);
        if(phase==null){phase=motionForCast(pose.spell(),pose.phase(),castVisual==null?null:VeilFxMoveProfiles.phase(castVisual));}
        if(phase==null)return null;
        if(castVisual!=null&&castVisual.origin()!=MagicNetwork.VisualOrigin.NONE&&castVisual.studioProgress()>=0&&VeilFxMoveProfiles.phase(castVisual)==phase)
            return new PoseSample(load(phase).animation,castVisual.studioProgress());
        double age = phase == Phase.SUDO_RISE
                ? dev.maxmod.client.MagicClient.sudoRevealAge(owner, game.level.getGameTime(), partial)
                : game.level.getGameTime() - pose.start() + partial;
        if(age<0||age>=phase.duration)return null;
        return new PoseSample(load(phase).animation,age/phase.duration);
    }
    public static VeilFxRuntime.Frame frame(Phase phase,Project project,Vec3 at,double age){
        var game=Minecraft.getInstance();return frame(phase,project,at,age,game.player==null?null:game.player.getUUID());
    }
    public static VeilFxRuntime.Frame frameForVisual(Phase phase,Project project,MagicNetwork.Visual visual,double age){
        if(VeilFxMoveProfiles.castOnly(phase)||VeilFxMoveProfiles.particleOnly(phase)||VeilFxNativeImpactLayers.held(phase)||VeilFxNativeImpactLayers.windHand(phase)||VeilFxNativeImpactLayers.jetLimbs(phase))return null; // emitted once via avatarFrames
        var game=Minecraft.getInstance();if(game.level==null||game.player==null)return null;
        var d=preview();var entity=d!=null&&d.visual()==visual?game.player:game.level.getEntity(visual.source());
        return frame(phase,project,visual.start(),VeilFxMoveProfiles.authoredAge(visual,phase,age),entity==null?null:entity.getUUID());
    }
    private static VeilFxRuntime.Frame frame(Phase phase,Project project,Vec3 at,double age,UUID owner){
        if(project==null||project.graph.nodes().stream().noneMatch(n->n.renderer()!=Renderer.TRANSFORM&&!n.renderer().nativeImpact()))return null;
        var game=Minecraft.getInstance();if(game.level==null||game.player==null)return null;
        var position=new VeilFxRuntime.Position(at.x,at.y,at.z);
        var id=UUID.nameUUIDFromBytes((phase.name()+":"+owner).getBytes(java.nio.charset.StandardCharsets.UTF_8));
        var start=new VeilFxRuntime.Start(id,project.graph.id(),game.level.dimension().identifier().toString(),owner,null,position,123,game.level.getGameTime());
        double t=project.graph.looping()?Math.max(0,age)%phase.duration:Math.clamp(age,0,Math.nextDown((double)phase.duration));
        return new VeilFxRuntime.Frame(start,project.graph,position,t,project.graph.normalizedAge(t));
    }
}

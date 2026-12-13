package dev.maxmod.client.veilfx;

import dev.maxmod.Spell;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.function.DoubleConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;
import static dev.maxmod.client.veilfx.VeilFxViewportMath.Point;

import static dev.maxmod.client.veilfx.VeilFxGraph.*;
import static dev.maxmod.client.veilfx.VeilFxPhaseProjects.*;
import static dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase;

/** Move-phase workspace with a real player viewer. Only explicit saves affect local gameplay. */
public final class VeilFxPhaseStudioScreen extends Screen {
    private enum Tab { SHAPE, MATERIAL, TRANSFORM, TEXTURE, KEYS, PLAYER, NATIVE, LAYER }
    private enum Browser { MOVES, PHASES, LAYERS, ASSETS, TEMPLATES }
    private Phase phase;
    private Project project;
    private VeilFxMoveProfiles.Style legacy;
    private final EnumMap<Phase,VeilFxEditHistory<Document>> documents=new EnumMap<>(Phase.class);
    private final EnumMap<Phase,VeilFxPoseClip> nativeReferences=new EnumMap<>(Phase.class);
    private final HashSet<Phase> captureAttempted=new HashSet<>();
    private record Document(Project project,VeilFxMoveProfiles.Style style){}
    private Browser browser=Browser.PHASES;
    private int movePage,phasePage,nativePage,templatePage;
    private String templateQuery="";
    private List<Template> filteredTemplates=List.of();
    private final List<Button> templateRows=new ArrayList<>();
    private Template auditioned;
    private Project auditionProject;
    private boolean customTemplates;
    private List<String> presetNames=List.of(),filteredPresets=List.of();
    private String presetName="",auditionedPreset;
    private VeilFxGraph presetGraph;
    private float beforeGallery;
    private boolean beforeGalleryOriginal;
    private String query="",zipName="",assetQuery="",assetExtension="png";
    private Browser returnBrowser=Browser.LAYERS;
    private int assetPage;
    private List<String> assetNames=List.of(),filteredAssets=List.of();
    private final List<Button> assetRows=new ArrayList<>();
    private boolean loop=true,automaticCapture,closeArmed,widePreview,linkedOnly=true,timelineDrag;
    private boolean trackDrag,orbitDrag,panDrag,particleMode,numericTransform,dragReference,hierarchyMode;
    private enum Tool { PICK, MOVE, ROTATE, SCALE }
    private Tool viewportTool=Tool.PICK;
    private record Anchor(int index,Point point,Point label,Pose parent,Pose local){}
    private record AxisHandle(int axis,Point origin,Point endpoint,double dx,double dy){}
    private List<Anchor> anchors=List.of();
    private List<AxisHandle> axisHandles=List.of();
    private record Gesture(Project start,int index,AxisHandle handle,double mouseX,double mouseY,Tool tool){}
    private Gesture gesture;
    private record JointHandle(VeilFxPoseClip.Joint joint,Point point,Point tip){}
    private record JointGesture(Project start,VeilFxPoseClip.Joint joint,VeilFxPoseClip.Axis axis,double value,AxisHandle handle,double x,double y){}
    private List<JointHandle> jointHandles=List.of();
    private JointGesture jointGesture;
    private double[] poseClipboard;
    private double[][] rigClipboard;
    private boolean rigTools,poseAxisTracks,exactPose;
    private final String[] exactPoseValues={"","",""};
    private final EditBox[] exactPoseFields=new EditBox[3];
    private double exactPoseTime=Double.NaN;
    private boolean exactPoseDirty,syncingExactPose;
    private VeilFxPoseClip.Axis poseAxis=VeilFxPoseClip.Axis.PITCH;
    private boolean pointerDown,sliderGesture,curveMode;
    private record KeyClipboard(VeilFxGraphEdits.Channel channel,double value,Curve curve){}
    private KeyClipboard keyClipboard;
    private record CurveGesture(Project start,int index,VeilFxGraphEdits.Channel channel,double from,double mouseX,double mouseY){}
    private CurveGesture curveGesture;
    private record Navigation(String layer,Tab tab,Browser browser,float age,int offset,int trackOffset,VeilFxPoseClip.Joint joint,VeilFxGraphEdits.Channel channel){}
    private final EnumMap<Phase,Navigation> navigation=new EnumMap<>(Phase.class);
    private double dragFrom=Double.NaN,dragTo=Double.NaN,dragStartX;
    private int trackOffset;
    private VeilFxTimelineRange trackRange=VeilFxTimelineRange.FULL;
    private List<Spell> moves=List.of();
    private final List<Button> moveRows=new ArrayList<>();
    private Tab tab=Tab.SHAPE;
    private int selected,offset,left,right,rx,mid,mw;
    private float age;
    private boolean playing,original,solo,colorMode,channelMenu,viewportLayoutInitialized,cameraMenu;
    private Project soloSource,soloProject,originalProject;
    private Phase originalPhase;
    private String soloId;
    private float colorH,colorS,colorV;
    private int colorDrag;
    private String colorHex="";
    private String status="Select an original layer or add a template; Save All applies edits.";
    private VeilFxPoseClip.Joint joint=VeilFxPoseClip.Joint.RIGHT_ARM;
    private VeilFxGraphEdits.Channel channel=VeilFxGraphEdits.Channel.OPACITY;
    private double keyValue=1;
    private String png="",cols="1",rows="1";
    private final List<ValueSlider> poseSliders=new ArrayList<>();
    private Timeline timeline;
    private final List<VeilFxPoseClip.Key> captured=new ArrayList<>();
    private VeilFxPoseClip.Joint captureJoint;
    private int captureStep,captureWait;
    private boolean captureAll;
    private float beforeCapture;
    private int captureSteps=12;
    private VeilFxPhaseStudioScreen(Phase phase,VeilFxMoveProfiles.Style legacy,float age,boolean animation){
        super(Component.literal("VeilFX Studio 2.0"));this.phase=phase;this.legacy=legacy;this.age=Math.clamp(age,0,phase.duration-.01f);
        project=load(phase);documents.put(phase,new VeilFxEditHistory<>(new Document(project,legacy)));selected=firstVisualLayer();browser=Browser.LAYERS;if(animation)tab=Tab.PLAYER;else if(node().renderer().nativeImpact())tab=Tab.MATERIAL;
    }
    public static void open(Phase p,VeilFxMoveProfiles.Style style,float age,boolean animation){
        if(!VeilFxClient.studioAllowed())return;
        Minecraft.getInstance().setScreenAndShow(new VeilFxPhaseStudioScreen(p,style,age,animation));VeilFxStudioCamera.begin();
    }
    public static void openDefault(){open(Phase.FIST_DELAYED,VeilFxMoveProfiles.saved(Phase.FIST_DELAYED),3,false);}
    @Override public boolean isPauseScreen(){return false;}
    private VeilFxEditHistory<Document> history(){return documents.get(phase);}
    private boolean dirty(Phase p,Document d){return !d.project().equals(load(p))||!d.style().equals(VeilFxMoveProfiles.saved(p));}
    private boolean anyDirty(){return documents.entrySet().stream().anyMatch(e->dirty(e.getKey(),e.getValue().current()));}
    @Override public void onClose(){
        finishGesture();endSlider();
        if(anyDirty()&&!closeArmed&&VeilFxClient.studioAllowed()){playing=false;closeArmed=true;status="Unsaved drafts: Save All or close again to discard";return;}
        super.onClose();
    }
    private void restore(Document d){colorMode=false;channelMenu=false;String id=node().id();project=d.project();legacy=d.style();selected=Math.clamp(selected,0,project.graph().nodes().size()-1);for(int i=0;i<project.graph().nodes().size();i++)if(project.graph().nodes().get(i).id().equals(id)){selected=i;break;}keyValue=VeilFxGraphEdits.curve(node(),channel).sample(keyTime());original=false;closeArmed=false;revealSelectedLayer();drawSample();rebuildWidgets();}
    private void undo(){finishGesture();endSlider();cancelCapture();if(history().canUndo()){restore(history().undo());status="Undone";}}
    private void redo(){finishGesture();endSlider();cancelCapture();if(history().canRedo()){restore(history().redo());status="Redone";}}
    private void saveAll(){
        finishGesture();endSlider();cancelCapture();
        var changes=new EnumMap<Phase,VeilFxWorkspaceStore.Entry>(Phase.class);
        for(var e:documents.entrySet()){var d=e.getValue().current();if(dirty(e.getKey(),d))changes.put(e.getKey(),new VeilFxWorkspaceStore.Entry(d.project(),d.style()));}
        boolean ok=VeilFxWorkspaceStore.save(changes);
        closeArmed=false;status=ok?"All open drafts saved atomically":VeilFxWorkspaceStore.failureReason();rebuildWidgets();
    }
    private void switchPhase(Phase target){
        if(target==phase){browser=Browser.LAYERS;revealSelectedLayer();rebuildWidgets();return;}
        finishGesture();endSlider();cancelCapture();navigation.put(phase,new Navigation(node().id(),tab,browser,age,offset,trackOffset,joint,channel));phase=target;var d=documents.computeIfAbsent(target,t->new VeilFxEditHistory<>(new Document(load(t),VeilFxMoveProfiles.saved(t)))).current();
        project=d.project();legacy=d.style();selected=firstVisualLayer();solo=false;colorMode=false;channelMenu=false;offset=0;trackOffset=0;trackRange=VeilFxTimelineRange.FULL;particleMode=false;age=target==Phase.FIST_DELAYED||target==Phase.FIST_CRIMSON?3:0;playing=false;original=false;closeArmed=false;nativePage=1;
        if(tab!=Tab.PLAYER)tab=node().renderer().nativeImpact()?Tab.MATERIAL:Tab.SHAPE;
        browser=Browser.LAYERS;
        var nav=navigation.get(target);if(nav!=null){for(int i=0;i<project.graph().nodes().size();i++)if(project.graph().nodes().get(i).id().equals(nav.layer())){selected=i;break;}tab=nav.tab();browser=nav.browser()==Browser.ASSETS||nav.browser()==Browser.TEMPLATES?Browser.LAYERS:nav.browser();age=Math.clamp(nav.age(),0,target.duration-.01f);offset=nav.offset();trackOffset=nav.trackOffset();joint=nav.joint();channel=nav.channel();}
        if(joint.heian()&&!VeilFxPhaseProjects.heianRig(phase))joint=VeilFxPoseClip.Joint.RIGHT_ARM;
        revealSelectedLayer();refreshKeyValue();status="Editing "+target.label;drawSample();rebuildWidgets();
    }
    private void setTab(Tab t){finishGesture();endSlider();cancelCapture();colorMode=false;channelMenu=false;tab=t;if(t==Tab.PLAYER||t==Tab.LAYER)browser=Browser.LAYERS;refreshKeyValue();rebuildWidgets();}
    private void autoReference(){if(!templateBrowserActive()&&tab==Tab.PLAYER&&hasNativeMotion(phase)&&!captureAttempted.contains(phase)&&VeilFxPlayerAnimation.nativeAt(phase,age)!=null){captureAttempted.add(phase);startCapture(true);automaticCapture=true;}}
    private VeilFxPoseClip reference(){return nativeReferences.getOrDefault(phase,VeilFxPoseClip.EMPTY);}
    @Override public void removed(){clear();VeilFxStudioCamera.end();super.removed();}
    private Project previewProject(){
        if(templateBrowserActive()&&auditionProject!=null)return auditionProject;
        if(original){if(originalProject==null||originalPhase!=phase){originalPhase=phase;originalProject=empty(phase);}return originalProject;}
        if(!solo||selected<0||selected>=project.graph().nodes().size()||node().id().equals("root"))return project;
        String id=node().id();
        if(soloSource!=project||!id.equals(soloId)){
            soloSource=project;soloId=id;
            var g=VeilFxGraphEdits.isolate(project.graph(),id);
            soloProject=new Project(g,project.animation(),node().renderer().nativeImpact());
        }
        return soloProject;
    }
    private void drawSample(){sample(phase,previewProject(),original||templateBrowserActive()&&auditionProject!=null?VeilFxMoveProfiles.Style.DEFAULT:legacy,age);}
    @Override public void tick(){
        if(!VeilFxClient.studioAllowed()){onClose();return;}
        if(captureJoint!=null){captureTick();drawSample();return;}
        autoReference();if(captureJoint!=null)return;
        syncPose();
        if(playing){age+=1;if(age>=phase.duration){if(loop)age=0;else{age=phase.duration-.01f;playing=false;rebuildWidgets();}}if(timeline!=null)timeline.sync();}
        drawSample();
    }
    private void btn(String s,int x,int y,int w,int h,Runnable a){
        var button=Button.builder(Component.literal(font.plainSubstrByWidth(s,Math.max(1,w-5))),b->a.run()).bounds(x,y,w,h).build();button.setTooltip(Tooltip.create(Component.literal(s)));addRenderableWidget(button);
    }
    private EditBox field(String value,String hint,int x,int y,int w,int max,java.util.function.Consumer<String> update){
        var box=new EditBox(font,x,y,w,18,Component.literal(hint));box.setMaxLength(max);box.setHint(Component.literal(hint));
        box.setValue(value);box.setResponder(update);addRenderableWidget(box);return box;
    }
    private Node node(){return project.graph().nodes().get(selected);}
    private int firstVisualLayer(){var nodes=project.graph().nodes();for(int i=0;i<nodes.size();i++)if(nodes.get(i).renderer().nativeImpact())return i;for(int i=0;i<nodes.size();i++)if(nodes.get(i).renderer()!=Renderer.TRANSFORM)return i;return 0;}
    private void changed(Project next){changeDocument(next,legacy);}
    private void changeDocument(Project next,VeilFxMoveProfiles.Style style){if(!history().record(new Document(next,style)))return;project=next;legacy=style;original=false;closeArmed=false;status="Unsaved phase changes";drawSample();}
    private void style(VeilFxMoveProfiles.Style next){changeDocument(project,next);}
    private void edit(Node n){changed(replace(project,selected,n));}
    private Node copy(Node n,Material m,Asset a,Spatial s,Orientation orientation,Curve w,Curve h,Curve d,Curve alpha,int frames,double fps,Emitter emitter,Window window){
        return new Node(n.id(),n.parent(),n.renderer(),n.attachment(),orientation,m,w,h,d,alpha,n.emissiveMultiplier(),
                frames,fps,n.maxParticles(),s,a,emitter,window,n.nativeLook(),n.enabled(),n.spatialCurves());
    }
    private void modify(java.util.function.UnaryOperator<Node> action){try{var next=action.apply(node());if(!supportsAttachment(phase,next))throw new IllegalArgumentException("Unsupported joint orientation");edit(next);}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private int layerRows(){return Math.max(1,Math.min(6,(height-217)/18));}
    private void revealSelectedLayer(){if(node().id().equals("root"))solo=false;int count=layerRows();if(selected<offset)offset=selected;else if(selected>=offset+count)offset=selected-count+1;}
    private void refreshKeyValue(){keyValue=VeilFxGraphEdits.curve(node(),channel).sample(keyTime());}
    private void choose(int i){colorMode=false;channelMenu=false;selected=i;trackOffset=Math.clamp(selected-2,0,Math.max(0,project.graph().nodes().size()-6));particleMode=false;revealSelectedLayer();refreshKeyValue();rebuildWidgets();}
    private void addLayer(Template t){try{browser=Browser.LAYERS;tab=Tab.SHAPE;changed(add(project,t));selected=project.graph().nodes().size()-1;revealSelectedLayer();trackOffset=Math.max(0,selected-5);refreshKeyValue();rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void deleteLayer(){try{colorMode=false;channelMenu=false;if(node().id().equals("root")){status="Root is the coordinate anchor";return;}changed(withGraph(project,VeilFxGraphEdits.removeNode(project.graph(),selected)));selected=Math.min(selected,project.graph().nodes().size()-1);revealSelectedLayer();refreshKeyValue();rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void duplicateLayer(){try{colorMode=false;channelMenu=false;if(node().renderer().nativeImpact()&&project.graph().nodes().stream().filter(n->n.renderer().nativeImpact()).count()>=VeilFxNativeImpactLayers.MAX_LAYERS)throw new IllegalArgumentException("Native impact layer budget exceeded");changed(withGraph(project,VeilFxGraphEdits.duplicate(project.graph(),selected)));selected=project.graph().nodes().size()-1;revealSelectedLayer();trackOffset=Math.max(0,selected-5);refreshKeyValue();rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    @Override protected void init(){
        timeline=null;poseSliders.clear();java.util.Arrays.fill(exactPoseFields,null);exactPoseDirty=false;exactPoseTime=Double.NaN;
        if(width<380||height<265){btn("Reduce GUI scale or enlarge window",8,8,width-16,20,this::onClose);return;}
        left=Math.clamp(width/4,112,164);right=Math.clamp(width/3,150,202);rx=width-right-6;mid=left+12;mw=rx-mid-6;
        if(!viewportLayoutInitialized){widePreview=height<340;viewportLayoutInitialized=true;}
        updateCameraViewport();
        int third=(left-12)/3;
        btn("Moves",10,25,third,18,()->{leaveGallery();browser=Browser.MOVES;rebuildWidgets();});
        btn("Phases",12+third,25,third,18,()->{leaveGallery();browser=Browser.PHASES;rebuildWidgets();});
        btn("Layers",14+2*third,25,third,18,()->{leaveGallery();browser=Browser.LAYERS;rebuildWidgets();});
        if(browser==Browser.MOVES)moveBrowser();
        else if(browser==Browser.PHASES)phaseBrowser();
        else if(browser==Browser.ASSETS)assetBrowser();
        else if(templateBrowserActive())templateBrowser();
        else if(tab==Tab.PLAYER){
            var joints=visiblePoseJoints();
            for(int i=0;i<joints.length;i++){
                var j=joints[i];long count=project.animation().keys().stream().filter(k->k.joint()==j).count();
                btn((j==joint?"● ":"")+j.name().replace('_',' ')+" ("+count+")",10,48+i*17,left-8,16,()->{cancelCapture();joint=j;rebuildWidgets();});
            }
            btn("Reload native reference",10,153,left-8,18,()->{startCapture(true);automaticCapture=true;});
            btn("Copy native joint",10,173,left-8,18,()->startCapture(false));
            btn("Clear joint edits",10,193,left-8,18,()->{
                cancelCapture();changed(new Project(project.graph(),project.animation().replaceJoint(joint,List.of()),project.originalVisible()));rebuildWidgets();
            });
            int half=(left-10)/2;
            btn("Prev key",10,214,half,17,()->seekKey(-1));btn("Next key",12+half,214,half,17,()->seekKey(1));
            btn(poseAxisTracks?"Delete axis key":"Delete joint keys",10,233,left-8,17,this::deletePoseKeys);
            if(VeilFxPhaseProjects.heianRig(phase))btn(joint.heian()?"Standard joints":"Additional arms",10,253,left-8,17,()->{cancelCapture();joint=joint.heian()?VeilFxPoseClip.Joint.RIGHT_ARM:VeilFxPoseClip.Joint.HEIAN_RIGHT_SHOULDER;rebuildWidgets();});
        }else{
        int visibilityWidth=(left-10)/2;
        btn(project.originalVisible()?"Original on":"Original off",10,48,visibilityWidth,18,()->{changed(new Project(project.graph(),project.animation(),!project.originalVisible()));rebuildWidgets();});
        btn(solo?"Exit solo":"Solo layer",12+visibilityWidth,48,visibilityWidth,18,()->{if(!solo&&node().id().equals("root")){status="Choose a visual layer or group";return;}solo=!solo;original=false;status=solo?"Solo preview only; unmapped native passes may remain":"All layers restored";drawSample();rebuildWidgets();});
        int count=layerRows();
        offset=Math.clamp(offset,0,Math.max(0,project.graph().nodes().size()-count));
        for(int i=0;i<count;i++){
            int index=offset+i;if(index>=project.graph().nodes().size())break;
            Node n=project.graph().nodes().get(index);
            btn((index==selected?"● ":"")+(n.enabled()?"":"× ")+"  ".repeat(Math.min(3,VeilFxGraphEdits.depth(project.graph(),n)))+(n.id().equals("root")?"Root anchor":VeilFxNativeImpactLayers.label(phase,n).replace('_',' ')),10,85+i*18,left-8,17,()->{if(tab==Tab.NATIVE)tab=Tab.SHAPE;choose(index);});
        }
        int ly=85+count*18;
        btn("↑",10,ly,24,17,()->{offset=Math.max(0,offset-count);rebuildWidgets();});
        btn("↓",36,ly,24,17,()->{offset+=count;rebuildWidgets();});
        btn("Copy",62,ly,left-60,17,this::duplicateLayer);
        int actionWidth=(left-10)/2;
        btn(node().enabled()?"Hide layer":"Show layer",10,ly+19,actionWidth,17,()->{if(node().id().equals("root")){status="Choose a visual layer or group first";return;}modify(n->n.withEnabled(!n.enabled()));rebuildWidgets();});
        btn("Delete layer",12+actionWidth,ly+19,actionWidth,17,this::deleteLayer);
        int ty=height-81;
        Template[] quick={Template.ENERGY_RING,Template.ENERGY_SPHERE,Template.SPARKS,Template.BEAM};
        int tw=(left-10)/2;
        for(int i=0;i<quick.length;i++){Template t=quick[i];btn("+ "+t.label,10+i%2*(tw+2),ty+i/2*19,tw,17,()->addLayer(t));}
        btn("Templates / my presets",10,ty+38,left-8,17,this::openTemplates);
        }
        btn("Close",rx+right-47,8,43,17,this::onClose);
        int tabW=(right-14)/4;
        String[] labels={"Shape","Material","Move","Texture","Keys","Player","Native","Layer"};
        if(!templateBrowserActive())for(int i=0;i<Tab.values().length;i++){Tab t=Tab.values()[i];btn((t==tab?"●":"")+labels[i],rx+4+i%4*(tabW+2),43+i/4*19,tabW,17,()->setTab(t));}
        int y=85;
        if(templateBrowserActive())templateInspector(y);
        else if(colorOpen())colorControls(y);
        else switch(tab){
            case SHAPE->shape(y);
            case MATERIAL->material(y);
            case TRANSFORM->transform(y);
            case TEXTURE->texture(y);
            case KEYS->keys(y);
            case PLAYER->player(y);
            case NATIVE->nativeControls(y);
            case LAYER->layerControls(y);
        }
        int bottom=height-48;
        if(!templateBrowserActive()){
        btn("Save All / Apply",rx+4,bottom,right-8,18,()->{
            if(captureJoint!=null){status="Finish or cancel native capture first";return;}
            saveAll();
        });
        btn("Export move ZIP",rx+4,bottom+20,(right-10)/2,18,()->{
            finishGesture();endSlider();cancelCapture();
            try{var graphs=new EnumMap<Phase,Project>(Phase.class);var styles=new EnumMap<Phase,VeilFxMoveProfiles.Style>(Phase.class);documents.forEach((k,v)->{graphs.put(k,v.current().project());styles.put(k,v.current().style());});status="Exported "+exportMove(phase,graphs,styles).getFileName();}catch(Exception ex){status="Export: "+ex.getMessage();}
        });
        btn("Restore phase defaults",rx+6+(right-10)/2,bottom+20,(right-10)/2,18,()->{finishGesture();endSlider();cancelCapture();solo=false;colorMode=false;channelMenu=false;changeDocument(empty(phase),VeilFxMoveProfiles.Style.DEFAULT);selected=firstVisualLayer();offset=0;revealSelectedLayer();refreshKeyValue();rebuildWidgets();});
        }
        if(mw>=68){
            int w=(mw-6)/4;
            if(cameraMenu){
                var directions=VeilFxStudioCamera.Direction.values();for(int i=0;i<4;i++){var direction=directions[i];btn(direction.name(),mid+i*(w+2),27,w,18,()->{VeilFxStudioCamera.direction(direction);status=direction.name()+" inspection view";});}
                btn("Top",mid,47,w,18,()->{VeilFxStudioCamera.direction(VeilFxStudioCamera.Direction.TOP);status="Top inspection view";});
                btn("Home",mid+w+2,47,w,18,()->{VeilFxStudioCamera.reset();status="Player view reset";});
                btn("Frame all (A)",mid+2*(w+2),47,w,18,this::frameAll);
                btn("Back",mid+3*(w+2),47,w,18,()->{cameraMenu=false;rebuildWidgets();});
            }else{
            if(!templateBrowserActive()){btn("Undo",mid,27,w,18,this::undo);btn("Redo",mid+w+2,27,w,18,this::redo);}
            btn(loop?"Loop":"Once",mid+2*(w+2),27,w,18,()->{loop=!loop;rebuildWidgets();});btn("Frame selected (F); Home resets",mid+3*(w+2),27,w,18,this::frameSelection);
            btn(VeilFxStudioStage.active()?"World":"Stage",mid,47,w,18,()->{VeilFxStudioStage.set(!VeilFxStudioStage.active());status=VeilFxStudioStage.active()?"Dedicated stage; World restores terrain":"World camera restored";rebuildWidgets();});
            if(!templateBrowserActive())btn(widePreview?"Tracks":"Expand",mid+w+2,47,w,18,()->{widePreview=!widePreview;rebuildWidgets();});
            btn("Zoom in (+ / wheel)",mid+2*(w+2),47,w,18,()->VeilFxStudioCamera.zoomSteps(1));btn("Zoom out (- / wheel)",mid+3*(w+2),47,w,18,()->VeilFxStudioCamera.zoomSteps(-1));
            }
            if(!templateBrowserActive())btn(viewportTool.name(),mid,67,w,18,()->{viewportTool=Tool.values()[(viewportTool.ordinal()+1)%Tool.values().length];rebuildWidgets();});
            btn(cameraMenu?"Tools":"View",mid+w+2,67,w,18,()->{cameraMenu=!cameraMenu;rebuildWidgets();});
            if(tracksVisible()){
                btn("Time -",mid+2*(w+2),67,w,18,()->zoomTracks(2));btn("Time +",mid+3*(w+2),67,w,18,()->zoomTracks(.5));
                int yy=trackTop()-18;
                btn("‹ time",mid,yy,w,16,()->panTracks(-.5));btn("time ›",mid+w+2,yy,w,16,()->panTracks(.5));
                if(tab==Tab.PLAYER){btn(poseAxisTracks?"Joints":"Axes",mid+2*(w+2),yy,w*2+2,16,()->{poseAxisTracks=!poseAxisTracks;rebuildWidgets();});}
                else{btn("↑ rows",mid+2*(w+2),yy,w,16,()->scrollTracks(-6));btn("↓ rows",mid+3*(w+2),yy,w,16,()->scrollTracks(6));}
            }else{btn("-1t",mid+2*(w+2),67,w,18,()->step(-1));btn("+1t",mid+3*(w+2),67,w,18,()->step(1));}

            btn(playing?"Pause":"Play",mid,height-48,mw/2-1,18,()->{cancelCapture();playing=!playing;rebuildWidgets();});
            if(!templateBrowserActive())btn(original?"Edited":"Original",mid+mw/2+1,height-48,mw/2-1,18,()->{cancelCapture();original=!original;drawSample();rebuildWidgets();});
            timeline=addRenderableWidget(new Timeline(mid,height-26,mw));
        }
        drawSample();
    }
    private void step(int delta){cancelCapture();playing=false;age=Math.clamp(age+delta,0,phase.duration-.01f);refreshKeyValue();drawSample();rebuildWidgets();}
    private void moveBrowser(){
        moveRows.clear();field(query,"Search moves",10,48,left-8,80,v->{query=v;movePage=0;refreshMoves();});
        btn(linkedOnly?"Linked moves only":"All moves",10,70,left-8,17,()->{linkedOnly=!linkedOnly;movePage=0;rebuildWidgets();});
        btn("Kagune anatomy preview",10,90,left-8,17,()->{if(anyDirty()){status="Save All before opening Kagune preview";return;}
            var v=phase.effect==dev.maxmod.MagicNetwork.Effect.KAGUNE_GROUND?dev.maxmod.KaguneTechnique.visual(phase.sampleScale):null;
            dev.maxmod.client.KagunePreviewScreen.openVariant(this,v);
        });
        int count=Math.max(1,(height-199)/18);
        for(int i=0;i<count;i++){final int row=i;moveRows.add(addRenderableWidget(Button.builder(Component.empty(),ignored->{int index=movePage*count+row;if(index<moves.size()){var phases=VeilFxMoveProfiles.phases(moves.get(index));if(phases.isEmpty()){status="This move is not connected yet";return;}phasePage=0;switchPhase(phases.getFirst());browser=Browser.PHASES;rebuildWidgets();}}).bounds(10,108+i*18,left-8,17).build()));}
        btn("Prev",10,height-86,(left-10)/2,17,()->{movePage=Math.max(0,movePage-1);refreshMoves();});
        btn("Next",12+(left-10)/2,height-86,(left-10)/2,17,()->{movePage++;refreshMoves();});
        field(zipName,"Move ZIP in imports",10,height-65,left-8,104,v->zipName=v);
        btn("Browse ZIPs",10,height-44,left-8,17,()->openAssets("zip"));
        btn("Import as draft",10,height-24,left-8,17,this::importMove);refreshMoves();
    }
    private boolean templateBrowserActive(){return browser==Browser.TEMPLATES;}
    private void openTemplates(){
        finishGesture();endSlider();cancelCapture();playing=false;beforeGallery=age;beforeGalleryOriginal=original;
        templateQuery="";templatePage=0;customTemplates=false;clearAudition();
        browser=Browser.TEMPLATES;status="Select a template to preview its real effect";rebuildWidgets();
    }
    private void clearAudition(){auditioned=null;auditionedPreset=null;presetGraph=null;auditionProject=null;}
    private void leaveGallery(){if(!templateBrowserActive())return;clearAudition();age=beforeGallery;original=beforeGalleryOriginal;playing=false;}
    private void closeTemplates(){leaveGallery();browser=Browser.LAYERS;status="Template preview closed; no draft changes";rebuildWidgets();}
    private void togglePresetGallery(){
        clearAudition();customTemplates=!customTemplates;templatePage=0;templateQuery="";
        if(customTemplates){try{presetNames=VeilFxPresets.names();status=presetNames.isEmpty()?"Save a selected layer as your first preset":"Select a saved preset";}catch(Exception ex){presetNames=List.of();status=ex.getMessage();}}
        rebuildWidgets();
    }
    private void savePreset(){
        try{
            var captured=VeilFxGraphEdits.preset(project.graph(),node().id());
            VeilFxPresets.save(presetName,captured);presetNames=VeilFxPresets.names();templatePage=0;
            status="Saved reusable preset: "+presetName.strip();presetName="";rebuildWidgets();
        }catch(Exception ex){status="Preset: "+ex.getMessage();}
    }
    private void previewPreset(String name){
        try{
            var captured=VeilFxPresets.load(name);
            var graph=new VeilFxGraph(VeilFxPhaseProjects.id(phase),1,phase.duration,phase.aura,captured.nodes());
            var candidate=new Project(graph,project.animation(),false);validate(phase,candidate);
            clearAudition();presetGraph=captured;auditionedPreset=name;auditionProject=candidate;playing=false;original=false;
            age=Math.min(phase.duration-.01f,phase.duration*.2f);status="Preview only: "+name;rebuildWidgets();
        }catch(Exception ex){clearAudition();status="Preset: "+ex.getMessage();rebuildWidgets();}
    }
    private void commitPreset(){
        if(presetGraph==null)return;
        try{
            var merged=VeilFxGraphEdits.appendPreset(project.graph(),presetGraph);
            var candidate=withGraph(project,merged);validate(phase,candidate);
            int first=project.graph().nodes().size();
            for(int i=first;i<merged.nodes().size();i++)if(merged.nodes().get(i).parent()==null){first=i;break;}
            String name=auditionedPreset;leaveGallery();browser=Browser.LAYERS;
            solo=false;colorMode=false;tab=Tab.SHAPE;changed(candidate);selected=first;revealSelectedLayer();trackOffset=Math.max(0,selected-5);refreshKeyValue();
            status="Added preset: "+name;rebuildWidgets();
        }catch(Exception ex){status="Preset: "+ex.getMessage();}
    }
    private void previewTemplate(Template template){
        try{
            var candidate=add(empty(phase),template);
            var id=candidate.graph().nodes().getLast().id();
            auditionProject=new Project(VeilFxGraphEdits.isolate(candidate.graph(),id),project.animation(),false);
            auditioned=template;auditionedPreset=null;presetGraph=null;playing=false;original=false;
            age=Math.min(phase.duration-.01f,Math.max(0,phase.duration*.2f));
            status="Preview only: "+template.label;rebuildWidgets();
        }catch(IllegalArgumentException ex){status=ex.getMessage();}
    }
    private void commitTemplate(){
        if(auditioned==null){status="Choose a template first";return;}
        var t=auditioned;leaveGallery();browser=Browser.LAYERS;playing=false;addLayer(t);rebuildWidgets();
    }
    private void templateBrowser(){
        templateRows.clear();field(templateQuery,customTemplates?"Search presets":"Search templates",10,48,left-8,80,v->{templateQuery=v;templatePage=0;refreshTemplates();});
        btn(customTemplates?"My presets / Built-in":"Built-in / My presets",10,70,left-8,17,this::togglePresetGallery);
        int count=Math.max(1,(height-145)/18);
        for(int i=0;i<count;i++){final int row=i;templateRows.add(addRenderableWidget(Button.builder(Component.empty(),ignored->{int at=templatePage*count+row;if(customTemplates){if(at<filteredPresets.size())previewPreset(filteredPresets.get(at));}else if(at<filteredTemplates.size())previewTemplate(filteredTemplates.get(at));}).bounds(10,90+i*18,left-8,17).build()));}
        int half=(left-10)/2;
        btn("Prev",10,height-48,half,17,()->{templatePage=Math.max(0,templatePage-1);refreshTemplates();});
        btn("Next",12+half,height-48,half,17,()->{templatePage++;refreshTemplates();});
        btn("Back to layers",10,height-27,left-8,17,this::closeTemplates);refreshTemplates();
    }
    private void refreshTemplates(){
        String q=templateQuery.toLowerCase(Locale.ROOT).strip();
        filteredTemplates=java.util.Arrays.stream(Template.values()).filter(t->(t.label+" "+t.name().replace('_',' ')).toLowerCase(Locale.ROOT).contains(q)).toList();
        filteredPresets=presetNames.stream().filter(n->n.toLowerCase(Locale.ROOT).contains(q)).toList();
        int count=templateRows.size();if(count==0)return;int total=customTemplates?filteredPresets.size():filteredTemplates.size();templatePage=Math.clamp(templatePage,0,Math.max(0,(total-1)/count));
        for(int i=0;i<count;i++){int at=templatePage*count+i;Button row=templateRows.get(i);row.visible=at<total;if(row.visible){
            String name;boolean active;
            if(customTemplates){name=filteredPresets.get(at);active=name.equals(auditionedPreset);}
            else{var t=filteredTemplates.get(at);name=t.label;active=t==auditioned;}
            row.setMessage(Component.literal(font.plainSubstrByWidth((active?"● ":"")+name,left-14)));row.setTooltip(Tooltip.create(Component.literal(name+" — preview before adding")));
        }}
    }
    private void templateInspector(int y){
        if(customTemplates){
            if(auditionedPreset!=null)btn("Add "+auditionedPreset,rx+4,y,right-8,20,this::commitPreset);
            btn("Cancel preview",rx+4,y+23,right-8,18,this::closeTemplates);
            field(presetName,"New preset name",rx+4,y+82,right-8,48,v->presetName=v);
            btn("Save selected draft layer",rx+4,y+102,right-8,18,this::savePreset);
            return;
        }
        if(auditioned==null)return;
        btn("Add "+auditioned.label,rx+4,y,right-8,20,this::commitTemplate);
        btn("Cancel preview",rx+4,y+23,right-8,18,this::closeTemplates);
    }
    private void openAssets(String extension){
        cancelCapture();if(browser!=Browser.ASSETS)returnBrowser=browser;assetExtension=extension;assetQuery="";assetPage=0;browser=Browser.ASSETS;reloadAssets();rebuildWidgets();
    }
    private void reloadAssets(){
        try{assetNames=VeilFxMoveBundle.inbox(assetExtension);if(assetNames.isEmpty())status="Place "+assetExtension.toUpperCase(Locale.ROOT)+" files in veilfx-studio/imports";}
        catch(Exception ex){assetNames=List.of();status=ex.getMessage();}
    }
    private void assetBrowser(){
        assetRows.clear();
        field(assetQuery,"Search "+assetExtension.toUpperCase(Locale.ROOT),10,48,left-8,100,v->{assetQuery=v;assetPage=0;refreshAssets();});
        int count=Math.max(1,(height-142)/18);
        for(int i=0;i<count;i++){final int row=i;assetRows.add(addRenderableWidget(Button.builder(Component.empty(),ignored->{
            int at=assetPage*count+row;if(at>=filteredAssets.size())return;
            String selectedFile=filteredAssets.get(at);if(assetExtension.equals("zip"))zipName=selectedFile;else png=selectedFile;
            browser=returnBrowser;status="Selected "+selectedFile;rebuildWidgets();
        }).bounds(10,70+i*18,left-8,17).build()));}
        int half=(left-10)/2;
        btn("Prev",10,height-65,half,17,()->{assetPage=Math.max(0,assetPage-1);refreshAssets();});
        btn("Next",12+half,height-65,half,17,()->{assetPage++;refreshAssets();});
        btn("Refresh folder",10,height-44,left-8,17,()->{reloadAssets();refreshAssets();});
        btn("Cancel",10,height-24,left-8,17,()->{browser=returnBrowser;rebuildWidgets();});refreshAssets();
    }
    private void refreshAssets(){
        String q=assetQuery.toLowerCase(Locale.ROOT).strip();filteredAssets=assetNames.stream().filter(n->n.toLowerCase(Locale.ROOT).contains(q)).toList();
        int count=assetRows.size();if(count==0)return;assetPage=Math.clamp(assetPage,0,Math.max(0,(filteredAssets.size()-1)/count));
        for(int i=0;i<count;i++){int at=assetPage*count+i;Button row=assetRows.get(i);row.visible=at<filteredAssets.size();if(row.visible){String name=filteredAssets.get(at);row.setMessage(Component.literal(font.plainSubstrByWidth(name,left-14)));row.setTooltip(Tooltip.create(Component.literal(name)));}}
    }
    private void importMove(){
        finishGesture();endSlider();cancelCapture();
        try{
            var imported=VeilFxMoveBundle.read(zipName);
            for(var e:imported.projects().entrySet()){
                var p=e.getKey();var h=documents.computeIfAbsent(p,t->new VeilFxEditHistory<>(new Document(load(t),VeilFxMoveProfiles.saved(t))));
                h.record(new Document(e.getValue(),imported.styles().get(p)));
            }
            var first=VeilFxMoveProfiles.phases(imported.spell()).stream().filter(imported.projects()::containsKey).findFirst().orElseThrow();
            if(first==phase)restore(history().current());else switchPhase(first);
            browser=Browser.PHASES;closeArmed=false;status="Imported "+imported.projects().size()+" phase drafts; other phases unchanged; Save All to apply";rebuildWidgets();
        }catch(Exception ex){status="Import failed: "+ex.getMessage();}
    }
    private void refreshMoves(){
        String q=query.toLowerCase(Locale.ROOT).strip();
        moves=java.util.Arrays.stream(Spell.values()).filter(s->!linkedOnly||!VeilFxMoveProfiles.phases(s).isEmpty()).filter(s->(s.nameText().getString()+" "+s.id).toLowerCase(Locale.ROOT).contains(q)).sorted(Comparator.<Spell,Boolean>comparing(s->VeilFxMoveProfiles.phases(s).isEmpty()).thenComparing(s->s.nameText().getString(),String.CASE_INSENSITIVE_ORDER)).toList();
        int count=moveRows.size();if(count==0)return;movePage=Math.clamp(movePage,0,Math.max(0,(moves.size()-1)/count));
        for(int i=0;i<count;i++){int at=movePage*count+i;Button row=moveRows.get(i);row.visible=at<moves.size();if(row.visible){Spell s=moves.get(at);boolean supported=!VeilFxMoveProfiles.phases(s).isEmpty();row.setMessage(Component.literal(font.plainSubstrByWidth((s==phase.spell?"● ":"")+s.nameText().getString()+(supported?"":" [not linked]"),left-14)));row.setTooltip(Tooltip.create(Component.literal(s.nameText().getString()+(supported?"":" — not connected"))));}}
    }
    private void phaseBrowser(){
        var phases=VeilFxMoveProfiles.phases(phase.spell);
        int count=Math.max(1,(height-99)/22);phasePage=Math.clamp(phasePage,0,Math.max(0,(phases.size()-1)/count));
        for(int i=0;i<count&&phasePage*count+i<phases.size();i++){Phase item=phases.get(phasePage*count+i);var h=documents.get(item);String title=(item==phase?"● ":"")+item.label+(h!=null&&dirty(item,h.current())?" *":"");btn(title,10,48+i*22,left-8,20,()->switchPhase(item));}
        btn("Prev",10,height-24,(left-10)/2,17,()->{phasePage=Math.max(0,phasePage-1);rebuildWidgets();});
        btn("Next",12+(left-10)/2,height-24,(left-10)/2,17,()->{phasePage++;rebuildWidgets();});
    }
    private void nativeControls(int y){
        var s=legacy;boolean impact=phase==Phase.FIST_DELAYED||phase==Phase.FIST_CRIMSON;
        if(impact){String[] names={"Size","Original layers","Burst shape","Palette","Native templates"};btn(names[nativePage]+" >",rx+4,y,right-8,17,()->{nativePage=(nativePage+1)%names.length;rebuildWidgets();});y+=20;}
        if(VeilFxNativeImpactLayers.hand(phase)){
            int half=(right-10)/2;
            btn("+ Main wrap",rx+4,y+64,half,17,()->addNative(Renderer.NATIVE_HAND_WRAP,Attachment.MAIN_HAND));btn("+ Off wrap",rx+6+half,y+64,half,17,()->addNative(Renderer.NATIVE_HAND_WRAP,Attachment.OFF_HAND));
            btn("+ Main wisps",rx+4,y+83,half,17,()->addNative(Renderer.NATIVE_HAND_WISPS,Attachment.MAIN_HAND));btn("+ Off wisps",rx+6+half,y+83,half,17,()->addNative(Renderer.NATIVE_HAND_WISPS,Attachment.OFF_HAND));
        }else if(VeilFxNativeImpactLayers.windHand(phase)||VeilFxNativeImpactLayers.jetLimbs(phase)||VeilFxNativeImpactLayers.held(phase)||VeilFxNativeImpactLayers.vasto(phase)||VeilFxNativeImpactLayers.passes(phase)||VeilFxMoveProfiles.particleOnly(phase)||phase==Phase.FIREBALL_CHARGE_POSE){
            var layers=VeilFxNativeImpactLayers.defaults(phase);int count=VeilFxNativeImpactLayers.jetLimbs(phase)?Math.min(4,layers.size()):layers.size();int pages=(layers.size()+count-1)/count;int page=pages>1?Math.floorMod(nativePage,pages):0;for(int i=0;i<count&&page*count+i<layers.size();i++){var layer=layers.get(page*count+i);btn("+ "+layer.id().replace('_',' '),rx+4,y+64+i*19,right-8,17,()->addNative(layer.renderer(),layer.attachment()));}if(pages>1)btn("Native templates "+(page+1)+"/"+pages+" >",rx+4,y+64+count*19,right-8,17,()->{nativePage++;rebuildWidgets();});
        }else if(VeilFxNativeImpactLayers.aura(phase)){
            btn("+ Aura silhouette",rx+4,y+64,right-8,17,()->addNative(Renderer.NATIVE_AURA_SILHOUETTE));
            if(!VeilFxNativeImpactLayers.saiyan(phase)){btn("+ Pressure field",rx+4,y+83,right-8,17,()->addNative(Renderer.NATIVE_AURA_FIELD));btn("+ Volumetric currents",rx+4,y+102,right-8,17,()->addNative(Renderer.NATIVE_AURA_CURRENTS));}
        }else if(!impact&&VeilFxNativeImpactLayers.supports(phase)){btn("+ Native contact layer",rx+4,y+64,right-8,17,()->addNative(phase==Phase.FIST_INITIAL?Renderer.NATIVE_INITIAL_STREAKS:Renderer.NATIVE_PENDING_STREAKS));}
        if(!impact||nativePage==0){slider("Width",y,.5,2,s.width(),v->style(new VeilFxMoveProfiles.Style(v,legacy.height(),legacy.opacity(),legacy.impact())));slider("Height",y+19,.5,2,s.height(),v->style(new VeilFxMoveProfiles.Style(legacy.width(),v,legacy.opacity(),legacy.impact())));slider("Opacity",y+38,0,1,s.opacity(),v->style(new VeilFxMoveProfiles.Style(legacy.width(),legacy.height(),v,legacy.impact())));}
        else if(nativePage==1){var i=s.impact();nativeSlider("Core flash",y,0,2,i.core(),0);nativeSlider("Energy streaks",y+19,0,2,i.rays(),1);nativeSlider("Broken ring",y+38,0,2,i.ring(),2);nativeSlider("Shockwave",y+57,0,1,i.shockwave(),7);}
        else if(nativePage==2){var i=s.impact();nativeSlider("Burst radius",y,.5,2,i.reach(),3);nativeSlider("Streak thickness",y+19,.25,2,i.thickness(),4);nativeSlider("Streak count",y+38,3,32,i.count(),5);nativeSlider("Expansion",y+57,.5,5,i.expansion(),6);}
        else if(nativePage==3){field(s.impact().color()<0?"":String.format(Locale.ROOT,"%06X",s.impact().color()),"RRGGBB",rx+4,y,right-8,6,v->{if(v.matches("[0-9a-fA-F]{6}"))style(legacy.withImpact(legacy.impact().palette(Integer.parseInt(v,16))));});btn("Default palette",rx+4,y+21,right-8,17,()->{style(legacy.withImpact(legacy.impact().palette(-1)));rebuildWidgets();});}
        else{btn("+ Core flash",rx+4,y,right-8,17,()->addNative(Renderer.NATIVE_IMPACT_CORE));btn("+ Energy streaks",rx+4,y+19,right-8,17,()->addNative(Renderer.NATIVE_IMPACT_STREAKS));btn("+ Broken ring",rx+4,y+38,right-8,17,()->addNative(Renderer.NATIVE_IMPACT_RING));btn("+ Shockwave",rx+4,y+57,right-8,17,()->addNative(Renderer.NATIVE_IMPACT_SHOCKWAVE));}
    }
    private void addNative(Renderer type){addNative(type,Attachment.WORLD);}
    private void addNative(Renderer type,Attachment attachment){try{var graph=VeilFxNativeImpactLayers.add(project.graph(),type,attachment);var style=legacy;if(type==Renderer.NATIVE_IMPACT_SHOCKWAVE&&style.impact().shockwave()==0){var nodes=new ArrayList<>(graph.nodes());var last=nodes.getLast();nodes.set(nodes.size()-1,last.withNativeLook(last.nativeLook().with(1,1)));graph=new VeilFxGraph(graph.id(),graph.schemaVersion(),graph.durationTicks(),graph.looping(),nodes);}changeDocument(withGraph(project,graph),style);selected=graph.nodes().size()-1;revealSelectedLayer();trackOffset=Math.max(0,selected-5);refreshKeyValue();tab=Tab.SHAPE;browser=Browser.LAYERS;rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void nativeSlider(String name,int y,double min,double max,double value,int channel){slider(name,y,min,max,value,v->style(legacy.withImpact(legacy.impact().channel(channel,v))));}
    private void layerControls(int y){
        if(node().id().equals("root"))return;
        if(!node().renderer().nativeImpact()){btn(hierarchyMode?"Hierarchy > Properties":"Properties > Hierarchy",rx+4,y,right-8,17,()->{hierarchyMode=!hierarchyMode;rebuildWidgets();});y+=19;if(hierarchyMode){hierarchy(y);return;}}
        if(node().emitter()!=null){btn(particleMode?"Particles > Layer":"Layer > Particles",rx+4,y,right-8,17,()->{particleMode=!particleMode;rebuildWidgets();});y+=20;if(particleMode){particles(y);return;}}
        field(node().id(),"Layer ID",rx+4,y,right-8,64,v->renameDraft=v);
        renameDraft=node().id();
        btn("Rename layer",rx+4,y+21,right-8,17,()->{try{changed(withGraph(project,VeilFxGraphEdits.rename(project.graph(),selected,renameDraft)));rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}});
        btn("Move up",rx+4,y+42,(right-10)/2,17,()->reorder(-1));btn("Move down",rx+6+(right-10)/2,y+42,(right-10)/2,17,()->reorder(1));
        slider("Start time",y+63,0,.99,node().window().start(),v->window(v,node().window().end()));
        slider("End time",y+83,.01,1,node().window().end(),v->window(node().window().start(),v));
        if(node().renderer().nativeImpact())btn(node().enabled()?"Hide layer":"Show layer",rx+4,y+103,right-8,17,()->{modify(n->n.withEnabled(!n.enabled()));rebuildWidgets();});
    }
    private void hierarchy(int y){
        var n=node();
        btn(n.enabled()?"Hide layer / subtree":"Show layer / subtree",rx+4,y,right-8,18,()->{modify(a->a.withEnabled(!a.enabled()));rebuildWidgets();});
        btn("Group selected",rx+4,y+20,right-8,18,()->{try{changed(withGraph(project,VeilFxGraphEdits.group(project.graph(),selected)));rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}});
        var groups=project.graph().nodes().stream().filter(a->a.renderer()==Renderer.TRANSFORM&&!a.id().equals(n.id())).map(Node::id).toList();
        if(!groups.isEmpty())btn("Parent: "+(n.parent()==null?"none":n.parent()),rx+4,y+40,right-8,18,()->{
            int at=groups.indexOf(n.parent());String parent=at+1<groups.size()?groups.get(at+1):null;
            try{var graph=VeilFxGraphEdits.reparent(project.graph(),selected,parent);var candidate=withGraph(project,graph);validateStructure(phase,candidate);changed(candidate);rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}
        });
        if(n.parent()!=null)btn("Detach to original anchor",rx+4,y+60,right-8,18,()->{try{changed(withGraph(project,VeilFxGraphEdits.reparent(project.graph(),selected,null)));rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}});
        btn("Parent uses local coordinates",rx+4,y+80,right-8,18,()->{status="Reparenting retains local values and may move the layer";});
    }
    private void particles(int y){
        var e=node().emitter();if(e==null)return;
        slider("Rate / tick",y,0,64,e.rate(),v->emitter(0,v));
        slider("Burst",y+16,0,256,e.burst(),v->emitter(1,v));
        slider("Lifetime",y+32,1,200,e.lifetime(),v->emitter(2,v));
        slider("Radius",y+48,0,8,e.radius(),v->emitter(3,v));
        slider("Speed",y+64,0,4,e.speed(),v->emitter(4,v));
        btn("Motion: "+e.motion(),rx+4,y+81,right-8,17,()->{emitter(5,0);rebuildWidgets();});
    }
    private void emitter(int i,double v){modify(n->{var e=n.emitter();var motions=Motion.values();
        var next=new Emitter(i==0?(int)Math.round(v):e.rate(),i==1?(int)Math.round(v):e.burst(),i==2?(int)Math.round(v):e.lifetime(),i==3?v:e.radius(),i==4?v:e.speed(),i==5?motions[(e.motion().ordinal()+1)%motions.length]:e.motion(),e.simulation());
        return copy(n,n.material(),n.asset(),n.spatial(),n.orientation(),n.width(),n.height(),n.depth(),n.opacity(),n.frameCount(),n.framesPerTick(),next,n.window());});}
    private void window(double start,double end){if(start>=end){status="Start must precede end";return;}modify(n->copy(n,n.material(),n.asset(),n.spatial(),n.orientation(),n.width(),n.height(),n.depth(),n.opacity(),n.frameCount(),n.framesPerTick(),n.emitter(),new Window(start,end)));}
    private String renameDraft="";
    private void reorder(int delta){int next=selected+delta;if(next<1||next>=project.graph().nodes().size()||selected==0)return;try{changed(withGraph(project,VeilFxGraphEdits.reorder(project.graph(),selected,next)));selected=next;rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void slider(String label,int y,double lo,double hi,double value,DoubleConsumer setter){addRenderableWidget(new ValueSlider(label,rx+4,y,right-8,lo,hi,value,setter));}
    private final class ValueSlider extends AbstractSliderButton {
        final String label;final double lo,hi;final DoubleConsumer setter;
        ValueSlider(String label,int x,int y,int w,double lo,double hi,double initial,DoubleConsumer setter){
            super(x,y,w,17,Component.literal(format(label,initial)),Math.clamp((initial-lo)/(hi-lo),0,1));
            this.label=label;this.lo=lo;this.hi=hi;this.setter=setter;
        }
        @Override protected void updateMessage(){setMessage(Component.literal(format(label,lo+(hi-lo)*value)));}
        @Override protected void applyValue(){if(pointerDown&&!sliderGesture){history().begin();sliderGesture=true;}setter.accept(lo+(hi-lo)*value);}
        void sync(double actual){value=Math.clamp((actual-lo)/(hi-lo),0,1);updateMessage();}
    }
    private void endSlider(){if(sliderGesture){history().end();sliderGesture=false;}pointerDown=false;}
    private static String format(String label,double v){return label+" "+String.format(Locale.ROOT,"%.2f",v);}
    private void shape(int y){
        Node n=node();if(n.renderer().nativeParticle()){
            boolean ring=n.renderer()==Renderer.NATIVE_PASS_PARTICLE_DUST_RING;
            slider(ring?"Ring radius X":"Spread X",y,0,8,n.width().sample(keyTime()),v->dimensions(0,v));
            if(!ring)slider("Spread Y",y+19,0,8,n.height().sample(keyTime()),v->dimensions(1,v));
            slider(ring?"Ring radius Z":"Spread Z",y+38,0,8,n.depth().sample(keyTime()),v->dimensions(2,v));
            slider("Emission density",y+57,0,1,n.opacity().sample(keyTime()),v->dimensions(3,v));return;
        }
        slider("Width",y,0,8,n.width().sample(keyTime()),v->dimensions(0,v));
        slider("Height",y+19,0,8,n.height().sample(keyTime()),v->dimensions(1,v));
        slider("Depth",y+38,0,8,n.depth().sample(keyTime()),v->dimensions(2,v));
        slider("Opacity",y+57,0,1,n.opacity().sample(keyTime()),v->dimensions(3,v));
        if(n.renderer().nativeImpact()){btn((n.renderer().nativeHand()||n.renderer().nativeLimb())?"Anchor: "+n.attachment():"Native impact orientation",rx+4,y+76,right-8,17,()->{status="Use Move tab to rotate native geometry";});return;}
        btn("Facing: "+n.orientation().name(),rx+4,y+76,right-8,17,()->{modify(a->copy(a,a.material(),a.asset(),a.spatial(),Orientation.values()[(a.orientation().ordinal()+1)%Orientation.values().length],a.width(),a.height(),a.depth(),a.opacity(),a.frameCount(),a.framesPerTick(),a.emitter(),a.window()));rebuildWidgets();});
        btn("Anchor: "+n.attachment().name(),rx+4,y+95,right-8,17,this::cycleAttachment);
        if(n.renderer()==Renderer.MESH&&n.asset()!=null)btn("Mesh: "+n.asset().shape(),rx+4,y+114,right-8,17,this::cycleMesh);
    }
    private void cycleMesh(){modify(n->{var a=n.asset();var shapes=java.util.Arrays.stream(Shape.values()).filter(Shape::mesh).toList();var next=shapes.get((shapes.indexOf(a.shape())+1)%shapes.size());return copy(n,n.material(),new Asset(a.texture(),next,a.columns(),a.rows(),a.frameWidth(),a.frameHeight(),a.rgb()),n.spatial(),n.orientation(),n.width(),n.height(),n.depth(),n.opacity(),n.frameCount(),n.framesPerTick(),n.emitter(),n.window());});rebuildWidgets();}
    private void dimensions(int index,double value){try{playing=false;var c=VeilFxGraphEdits.Channel.values()[index];var curve=VeilFxGraphEdits.curve(node(),c);changed(withGraph(project,curve.keys().size()==1?VeilFxGraphEdits.setCurveValue(project.graph(),selected,c,value):VeilFxGraphEdits.putKey(project.graph(),selected,c,keyTime(),value)));}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void material(int y){
        var n=node();if(n.material()==null){if(n.renderer().nativeImpact())nativeLookControls(y);return;}
        var m=n.material();slider("Emissivity",y,0,32,m.emissivity(),v->materialValue(0,v));
        slider(VeilFxBloom.available()?"Bloom strength":"Bloom (GPU gated)",y+19,0,8,m.bloom(),v->materialValue(1,v));
        slider("Bloom radius",y+38,0,32,m.bloomRadius(),v->materialValue(2,v));
        slider("Parallax",y+57,0,1,m.parallax(),v->materialValue(3,v));
        slider("Distortion",y+76,0,1,m.distortion(),v->materialValue(4,v));
        btn("Blend: "+m.blend(),rx+4,y+95,right-8,17,()->{materialValue(5,0);rebuildWidgets();});
        String depth=m.depthTest()?(m.depthWrite()?"Test + write":"Test only"):(m.depthWrite()?"Always + write":"No test/write");
        btn("Depth: "+depth,rx+4,y+114,right-8,17,()->{materialValue(6,0);rebuildWidgets();});
    }
    private void nativeLookControls(int y){
        var n=node();var look=n.nativeLook();var i=legacy.impact();
        if(n.renderer().nativeParticle()){
            slider("Count multiplier",y,0,2,look.strength(1),v->nativeLook(1,v));
            slider(n.renderer()==Renderer.NATIVE_PASS_PARTICLE_DUST_RING?"Ring radius multiplier":"Spread multiplier",y+21,.5,2,look.reach(1),v->nativeLook(2,v));
            if(n.renderer()==Renderer.NATIVE_PASS_PARTICLE_DUST||n.renderer()==Renderer.NATIVE_PASS_PARTICLE_DUST_RING){
                slider("Dust size multiplier",y+42,.25,2,look.thickness(1),v->nativeLook(3,v));
                btn(look.rgb()<0?"Dust tint: original":"Dust tint: #"+String.format(Locale.ROOT,"%06X",look.rgb()),rx+4,y+63,right-8,18,this::openColor);
            }
            btn("Reset particle material settings",rx+4,y+84,right-8,18,()->{modify(a->a.withNativeLook(NativeLook.INHERIT));rebuildWidgets();});
            btn("Preview: approximate sprites",rx+4,y+105,right-8,18,()->{status="Native Minecraft particles are spawned during the corresponding ability phase.";});return;
        }
        boolean hand=n.renderer().nativeHand();
        boolean contact=n.renderer()==Renderer.NATIVE_INITIAL_STREAKS||n.renderer()==Renderer.NATIVE_PENDING_STREAKS;
        double fallback=switch(n.renderer()){case NATIVE_IMPACT_CORE->i.core();case NATIVE_IMPACT_STREAKS->i.rays();case NATIVE_IMPACT_RING->i.ring();case NATIVE_IMPACT_SHOCKWAVE->i.shockwave();default->1;};
        btn(look.rgb()<0?"Tint: original":"Tint: #"+String.format(Locale.ROOT,"%06X",look.rgb()),rx+4,y,right-8,18,this::openColor);
        slider("Strength",y+21,0,n.renderer()==Renderer.NATIVE_IMPACT_SHOCKWAVE?1:2,look.strength(fallback),v->nativeLook(1,v));
        if(hand||n.renderer().nativeLimb()||n.renderer().nativeAura()||n.renderer().nativeVasto()||n.renderer().nativePass()){
            boolean extra=VeilFxNativeImpactLayers.extraBloom(phase,n.renderer());
            boolean emission=extra||VeilFxNativeImpactLayers.iceEmission(phase,n.renderer())||VeilFxNativeImpactLayers.spatialEmission(phase,n.renderer())||!VeilFxNativeImpactLayers.windHand(phase)&&!n.renderer().nativeLimb()&&!n.renderer().nativeHeld()&&!n.renderer().nativePass()&&(!n.renderer().nativeVasto()||n.renderer()==Renderer.NATIVE_VASTO_FLOW);
            if(emission)slider(extra?(VeilFxBloom.legacyRequested()&&VeilFxBloom.available()?"Extra glow (1=original)":"Extra glow (GPU gated)"):(VeilFxBloom.available()?"Emission multiplier":"Emission (GPU gated)"),y+42,0,32,n.emissiveMultiplier().sample(keyTime()),this::nativeEmission);
            btn("Inherit original look",rx+4,y+63,right-8,17,()->{modify(a->a.withNativeLook(NativeLook.INHERIT));rebuildWidgets();});
            if(extra)btn("Reset glow curve",rx+4,y+83,right-8,18,()->{
                changed(withGraph(project,VeilFxGraphEdits.pasteCurve(project.graph(),selected,VeilFxGraphEdits.Channel.EMISSIVITY,Curve.constant(1))));
                refreshKeyValue();rebuildWidgets();
            });
            else if(n.renderer()==Renderer.NATIVE_PASS_SPATIAL&&VeilFxNativeImpactLayers.splitSpatial(phase))btn("Split original components",rx+4,y+83,right-8,18,this::splitCombinedLayer);
            return;
        }
        if(n.renderer()!=Renderer.NATIVE_IMPACT_CORE)slider("Reach",y+40,.5,2,look.reach(contact?1:i.reach()),v->nativeLook(2,v));
        if(n.renderer()!=Renderer.NATIVE_IMPACT_CORE&&n.renderer()!=Renderer.NATIVE_IMPACT_SHOCKWAVE){slider("Thickness",y+59,.25,2,look.thickness(contact?1:i.thickness()),v->nativeLook(3,v));slider("Count",y+78,3,32,look.count(contact?5:i.count()),v->nativeLook(4,v));}
        if(!contact&&n.renderer()!=Renderer.NATIVE_IMPACT_CORE)slider("Expansion",y+97,.5,5,look.expansion(i.expansion()),v->nativeLook(5,v));
        btn("Inherit original look",rx+4,y+116,right-8,17,()->{modify(a->a.withNativeLook(NativeLook.INHERIT));rebuildWidgets();});
    }
    private void splitCombinedLayer(){
        try{
            var next=VeilFxNativeImpactLayers.splitCombined(project.graph(),phase,selected);
            changed(withGraph(project,next));status="Split original into editable components; Undo restores combined layer";
            revealSelectedLayer();refreshKeyValue();rebuildWidgets();
        }catch(IllegalArgumentException ex){status=ex.getMessage();}
    }
    private void nativeEmission(double value){try{changed(withGraph(project,VeilFxGraphEdits.editAt(project.graph(),selected,VeilFxGraphEdits.Channel.EMISSIVITY,keyTime(),value)));}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void nativeLook(int channel,double value){modify(n->n.withNativeLook(n.nativeLook().with(channel,value)));}
    private void materialValue(int i,double v){modify(n->{var m=n.material();var next=new Material(m.id(),i==5?Blend.values()[(m.blend().ordinal()+1)%Blend.values().length]:m.blend(),i==0?v:m.emissivity(),i==1?v:m.bloom(),i==2?v:m.bloomRadius(),i==6?(m.depthWrite()?!m.depthTest():m.depthTest()):m.depthTest(),i==6?!m.depthWrite():m.depthWrite(),i==3?v:m.parallax(),i==4?v:m.distortion());
        return copy(n,next,n.asset(),n.spatial(),n.orientation(),n.width(),n.height(),n.depth(),n.opacity(),n.frameCount(),n.framesPerTick(),n.emitter(),n.window());});}
    private void transform(int y){
        var s=node().spatialAt(keyTime());String[] names={"X","Y","Z","Yaw","Pitch","Roll"};double[] values={s.x(),s.y(),s.z(),s.yaw(),s.pitch(),s.roll()};
        for(int i=0;i<6;i++){final int axis=i;double bound=i<3?128:360;int yy=y+i*19;
            if(numericTransform)field(String.format(Locale.ROOT,"%.4f",values[i]),names[i],rx+right/2,yy,right/2-4,14,v->{try{double number=Double.parseDouble(v);if(Double.isFinite(number)&&Math.abs(number)<=bound)spatial(axis,number);}catch(NumberFormatException ignored){}});
            else slider(names[i],yy,i<3?-4:-180,i<3?4:180,values[i],v->spatial(axis,v));
        }
        btn(numericTransform?"Sliders":"Exact values",rx+4,y+114,right-8,17,()->{numericTransform=!numericTransform;rebuildWidgets();});
    }
    private void cycleAttachment(){
        var n=node();if(n.parent()!=null||n.id().equals("root")){status="Select an independent visual layer";return;}
        var attachments=List.of(Attachment.WORLD,Attachment.ENTITY,Attachment.MAIN_HAND,Attachment.OFF_HAND,Attachment.HEAD,Attachment.RIGHT_ARM,Attachment.LEFT_ARM,Attachment.RIGHT_LEG,Attachment.LEFT_LEG);
        for(int step=1;step<=attachments.size();step++){
            var a=attachments.get((Math.max(0,attachments.indexOf(n.attachment()))+step)%attachments.size());
            var orientation=a==Attachment.WORLD||a==Attachment.ENTITY?n.orientation():Orientation.FIXED;
            var changedNode=new Node(n.id(),n.parent(),n.renderer(),a,orientation,n.material(),n.width(),n.height(),n.depth(),n.opacity(),n.emissiveMultiplier(),n.frameCount(),n.framesPerTick(),n.maxParticles(),n.spatial(),n.asset(),n.emitter(),n.window(),n.nativeLook(),n.enabled(),n.spatialCurves());
            if(!supportsAttachment(phase,changedNode))continue;
            edit(changedNode);rebuildWidgets();return;
        }
        status="No other supported attachment for this layer";
    }
    private void spatial(int i,double v){try{playing=false;changed(withGraph(project,VeilFxGraphEdits.editAt(project.graph(),selected,VeilFxGraphEdits.Channel.values()[5+i],keyTime(),v)));}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void texture(int y){
        Node n=node();if(n.asset()==null){if(n.renderer().nativeImpact())btn("Procedural; no PNG",rx+4,y,right-8,17,()->{status="Add a sprite layer for custom textures";});return;}
        field(png,"PNG filename",rx+4,y,right-48,104,v->png=v);
        btn("Browse",rx+right-42,y,38,18,()->openAssets("png"));
        field(cols,"Columns",rx+4,y+21,(right-10)/2,2,v->cols=v);field(rows,"Rows",rx+6+(right-10)/2,y+21,(right-10)/2,2,v->rows=v);
        btn("Import PNG / atlas",rx+4,y+42,right-8,18,()->{
            try{var old=node();var asset=VeilFxImportedTextures.importPng(png,Integer.parseInt(cols),Integer.parseInt(rows),old.asset().shape(),old.asset().rgb());
                edit(copy(old,old.material(),asset,old.spatial(),old.orientation(),old.width(),old.height(),old.depth(),old.opacity(),asset.columns()*asset.rows(),.3,old.emitter(),old.window()));rebuildWidgets();
            }catch(Exception ex){status=ex.getMessage();}
        });
        btn("Tint: #"+String.format(Locale.ROOT,"%06X",n.asset().rgb()),rx+4,y+63,right-8,18,this::openColor);
        slider("Frames / tick",y+84,0,2,n.framesPerTick(),v->modify(old->copy(old,old.material(),old.asset(),old.spatial(),old.orientation(),old.width(),old.height(),old.depth(),old.opacity(),old.frameCount(),v,old.emitter(),old.window())));
    }
    private boolean colorOpen(){return !templateBrowserActive()&&colorMode&&(tab==Tab.MATERIAL||tab==Tab.TEXTURE)&&(node().renderer().nativeImpact()||node().asset()!=null);}
    private int tint(){return node().renderer().nativeImpact()?node().nativeLook().rgb():node().asset()==null?-1:node().asset().rgb();}
    private void readColor(int rgb){
        int value=rgb<0?0xffffff:rgb;
        var hsv=java.awt.Color.RGBtoHSB(value>>16&255,value>>8&255,value&255,null);
        colorH=hsv[0];colorS=hsv[1];colorV=hsv[2];colorHex=String.format(Locale.ROOT,"%06X",value);
    }
    private void openColor(){finishGesture();endSlider();cancelCapture();playing=false;readColor(tint());colorMode=true;rebuildWidgets();}
    private void setTint(int rgb){
        if(node().renderer().nativeImpact()){nativeLook(0,rgb);return;}
        modify(old->{var a=old.asset();return copy(old,old.material(),new Asset(a.texture(),a.shape(),a.columns(),a.rows(),a.frameWidth(),a.frameHeight(),rgb),old.spatial(),old.orientation(),old.width(),old.height(),old.depth(),old.opacity(),old.frameCount(),old.framesPerTick(),old.emitter(),old.window());});
    }
    private int hsv(float h,float sat,float v){return java.awt.Color.HSBtoRGB(h,sat,v)&0xffffff;}
    private int colorX(){return rx+5;}private int colorY(){return 106;}
    private int colorW(){return right-10;}private int colorHgt(){return 48;}
    private int hueY(){return colorY()+colorHgt()+4;}
    private void colorControls(int y){
        btn("Back to properties",rx+4,y,right-8,17,()->{colorMode=false;rebuildWidgets();});
        int half=(right-10)/2;
        field(colorHex,"RRGGBB",rx+4,y+96,half,6,v->colorHex=v);
        btn("Apply hex",rx+6+half,y+96,half,18,()->{if(colorHex.matches("[0-9a-fA-F]{6}")){int rgb=Integer.parseInt(colorHex,16);setTint(rgb);readColor(rgb);rebuildWidgets();}else status="Enter six hexadecimal digits";});
        btn(node().renderer().nativeImpact()?"Inherit original tint":"Reset to white",rx+4,y+115,right-8,17,()->{setTint(node().renderer().nativeImpact()?-1:0xffffff);readColor(tint());rebuildWidgets();});
    }
    private void drawColor(GuiGraphicsExtractor g){
        int x=colorX(),y=colorY(),w=colorW(),h=colorHgt();
        for(int row=0;row<12;row++)for(int col=0;col<24;col++){
            int rgb=hsv(colorH,col/23f,1-row/11f);
            g.fill(x+col*w/24,y+row*h/12,x+(col+1)*w/24,y+(row+1)*h/12,0xff000000|rgb);
        }
        for(int i=0;i<36;i++)g.fill(x+i*w/36,hueY(),x+(i+1)*w/36,hueY()+10,0xff000000|hsv(i/36f,1,1));
        int cx=x+Math.round(colorS*(w-1)),cy=y+Math.round((1-colorV)*(h-1));
        g.fill(cx-2,cy-2,cx+3,cy+3,0xff000000);g.fill(cx-1,cy-1,cx+2,cy+2,0xffffffff);
        int hx=x+Math.min(w-1,Math.round(colorH*(w-1)));g.fill(hx-1,hueY()-1,hx+2,hueY()+11,0xffffffff);
        int rgb=tint();g.fill(x, hueY()+13,x+16,hueY()+23,0xff000000|(rgb<0?0xffffff:rgb));
        g.text(font,rgb<0?"Original tint":"#"+String.format(Locale.ROOT,"%06X",rgb),x+20,hueY()+14,0xffe7f6ff,false);
    }
    private boolean colorClick(MouseButtonEvent e){
        if(!colorOpen()||e.button()!=0||e.x()<colorX()||e.x()>=colorX()+colorW())return false;
        if(e.y()>=colorY()&&e.y()<colorY()+colorHgt())colorDrag=1;
        else if(e.y()>=hueY()&&e.y()<hueY()+10)colorDrag=2;
        else return false;
        history().begin();sliderGesture=true;applyColorDrag(e.x(),e.y());return true;
    }
    private void applyColorDrag(double x,double y){
        float t=(float)Math.clamp((x-colorX())/Math.max(1,colorW()-1),0,1);
        if(colorDrag==1){colorS=t;colorV=(float)(1-Math.clamp((y-colorY())/Math.max(1,colorHgt()-1),0,1));}
        else colorH=Math.min(.999999f,t);
        int rgb=hsv(colorH,colorS,colorV);colorHex=String.format(Locale.ROOT,"%06X",rgb);setTint(rgb);
    }
    private double phaseTime(){return age>=phase.duration-.011f?1:Math.clamp(age/phase.duration,0,1);}
    private double keyTime(){return rounded(node().window().local(phaseTime()));}
    private void keys(int y){
        int half=(right-10)/2;
        btn((channelMenu?"Back: ":"Channel: ")+channel.name(),rx+4,y,right-8,17,()->{channelMenu=!channelMenu;rebuildWidgets();});
        if(channelMenu){
            var channels=VeilFxGraphEdits.Channel.values();int cell=(right-12)/3;
            for(int i=0;i<channels.length;i++){var c=channels[i];btn((c==channel?"● ":"")+c.name(),rx+4+i%3*(cell+2),y+22+i/3*20,cell,18,()->{channel=c;channelMenu=false;refreshKeyValue();rebuildWidgets();});}
            return;
        }
        field(String.format(Locale.ROOT,"%.4f",keyValue),"Exact key value",rx+4,y+20,right-8,16,v->{try{double val=Double.parseDouble(v);if(Double.isFinite(val)&&val>=VeilFxGraphEdits.min(channel)&&val<=VeilFxGraphEdits.max(channel))keyValue=val;}catch(NumberFormatException ignored){}});
        btn("Set key",rx+4,y+40,half,17,()->setGraphKey(keyValue));btn("Remove",rx+6+half,y+40,half,17,this::removeGraphKey);
        btn("Interpolation: "+VeilFxGraphEdits.curve(node(),channel).interpolation(),rx+4,y+60,right-8,17,()->{try{var old=VeilFxGraphEdits.curve(node(),channel).interpolation();var all=Interpolation.values();changed(withGraph(project,VeilFxGraphEdits.interpolation(project.graph(),selected,channel,all[(old.ordinal()+1)%all.length])));rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}});
        btn("Copy key",rx+4,y+80,half,17,this::copyGraphKey);btn("Paste key",rx+6+half,y+80,half,17,()->pasteGraphKey(false));
        btn("Paste curve",rx+4,y+100,half,17,()->pasteGraphKey(true));btn(curveMode?"Viewport":"Curve editor",rx+6+half,y+100,half,17,()->{curveMode=!curveMode;playing=false;rebuildWidgets();});
    }
    private void setGraphKey(double value){try{playing=false;changed(withGraph(project,VeilFxGraphEdits.putKey(project.graph(),selected,channel,keyTime(),value)));rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void removeGraphKey(){try{playing=false;changed(withGraph(project,VeilFxGraphEdits.removeKey(project.graph(),selected,channel,keyTime())));rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void copyGraphKey(){var curve=VeilFxGraphEdits.curve(node(),channel);keyClipboard=new KeyClipboard(channel,curve.sample(keyTime()),curve);status="Copied "+channel.name()+" value and curve";}
    private void pasteGraphKey(boolean full){
        if(keyClipboard==null){status="Copy a key first";return;}
        if(keyClipboard.channel()!=channel){status="Choose copied channel "+keyClipboard.channel();return;}
        if(!full){setGraphKey(keyClipboard.value());return;}
        try{changed(withGraph(project,VeilFxGraphEdits.pasteCurve(project.graph(),selected,channel,keyClipboard.curve())));keyValue=VeilFxGraphEdits.curve(node(),channel).sample(keyTime());rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}
    }
    private double poseTime(){return rounded(phaseTime());}
    private void player(int y){
        if(rigTools){rigControls(y);return;}
        var axes=VeilFxPoseClip.Axis.values();
        boolean translations=translationMode;
        int third=(right-12)/3;
        btn(translations?"Position":"Rotation",rx+4,y,third,17,()->{cancelCapture();translationMode=!translationMode;rebuildWidgets();});
        btn(exactPose?"Sliders":"Exact",rx+6+third,y,third,17,()->{cancelCapture();playing=false;exactPose=!exactPose;rebuildWidgets();});
        btn("Full rig",rx+8+third*2,y,third,17,()->{rigTools=true;rebuildWidgets();});
        if(exactPose){exactPoseControls(y);return;}
        for(int i=0;i<3;i++){
            var axis=axes[(translations?3:0)+i];double bound=translations?32:180;
            var frame=VeilFxPlayerAnimation.nativeAt(phase,age);
            double base=frame==null?reference().sample(joint,axis,poseTime()):frame.value(joint,axis);
            double initial=project.animation().resolve(joint,axis,poseTime(),base);
            var slider=new ValueSlider(axis.name(),rx+4,y+22+i*21,right-8,-bound,bound,initial,v->{
                if(captureJoint!=null){status="Capturing original motion";return;}
                playing=false;poseAxis=axis;
                try{var clip=authorPoseAxis(project.animation(),joint,axis,v);changed(new Project(project.graph(),clip,project.originalVisible()));}
                catch(IllegalArgumentException ex){status=ex.getMessage();}
            });
            poseSliders.add(addRenderableWidget(slider));
        }
        int half=(right-10)/2;
        btn("Copy pose",rx+4,y+89,half,18,this::copyPose);btn("Paste pose",rx+6+half,y+89,half,18,this::pastePose);
        btn("Mirror to other side",rx+4,y+109,right-8,18,this::mirrorPose);
    }
    private void exactPoseControls(int y){
        var axes=VeilFxPoseClip.Axis.values();
        exactPoseTime=Double.NaN;exactPoseDirty=false;
        for(int i=0;i<3;i++){
            final int row=i;var axis=axes[(translationMode?3:0)+i];
            var frame=VeilFxPlayerAnimation.nativeAt(phase,age);
            double base=frame==null?reference().sample(joint,axis,poseTime()):frame.value(joint,axis);
            double value=original?base:project.animation().resolve(joint,axis,poseTime(),base);
            exactPoseValues[i]=String.format(Locale.ROOT,"%.4f",value);
            exactPoseFields[i]=field(exactPoseValues[i],axis.name(),rx+right/2,y+22+i*21,right/2-4,16,v->{exactPoseValues[row]=v;if(!syncingExactPose){playing=false;exactPoseDirty=true;}});
        }
        syncExactPose();
        btn("Apply 3 exact keys",rx+4,y+89,right-8,18,()->{
            cancelCapture();playing=false;
            try{
                if(exactPoseTime!=poseTime()){syncExactPose();throw new IllegalArgumentException("Playhead changed; values refreshed");}
                var clip=project.animation();
                for(int i=0;i<3;i++){double v=Double.parseDouble(exactPoseValues[i]);if(!Double.isFinite(v))throw new IllegalArgumentException("Enter finite pose values");clip=authorPoseAxis(clip,joint,axes[(translationMode?3:0)+i],v);}
                changed(new Project(project.graph(),clip,project.originalVisible()));status="Applied exact joint keys";rebuildWidgets();
            }catch(IllegalArgumentException ex){status="Pose: "+ex.getMessage();}
        });
        btn("Key current joint",rx+4,y+109,right-8,18,()->{try{applyPose(joint,readPose(joint));status="Keyed joint pose";}catch(IllegalArgumentException ex){status=ex.getMessage();}});
    }
    private void rigControls(int y){
        btn("Back to joint properties",rx+4,y,right-8,17,()->{rigTools=false;rebuildWidgets();});
        int half=(right-10)/2;
        btn("Key whole pose",rx+4,y+20,right-8,18,()->editRig(false));
        btn("Copy rig",rx+4,y+40,half,18,this::copyRig);
        btn("Paste rig",rx+6+half,y+40,half,18,()->editRig(true));
        btn("Delete whole frame",rx+4,y+60,right-8,18,()->{cancelCapture();playing=false;changed(new Project(project.graph(),project.animation().removeFrame(poseTime()),project.originalVisible()));rebuildWidgets();});
        btn("Reset "+poseAxis.name()+" axis",rx+4,y+80,right-8,18,()->{cancelCapture();playing=false;changed(new Project(project.graph(),project.animation().resetAxis(joint,poseAxis),project.originalVisible()));rebuildWidgets();});
        btn("Replace with native clip",rx+4,y+100,right-8,18,()->startCapture(true));
    }
    private VeilFxPoseClip.Joint[] phasePoseJoints(){return VeilFxPhaseProjects.heianRig(phase)?VeilFxPoseClip.Joint.values():VeilFxPoseClip.Joint.vanilla();}
    private VeilFxPoseClip.Joint[] visiblePoseJoints(){return joint.heian()&&VeilFxPhaseProjects.heianRig(phase)?VeilFxPoseClip.Joint.heianArms():VeilFxPoseClip.Joint.vanilla();}
    private double[][] readRig(){
        var result=new double[VeilFxPoseClip.Joint.values().length][];
        for(var j:phasePoseJoints())result[j.ordinal()]=readPose(j);
        return result;
    }
    private void copyRig(){
        cancelCapture();playing=false;
        try{rigClipboard=readRig();status="Copied all phase joints at this frame";}catch(IllegalArgumentException ex){status=ex.getMessage();}
    }
    private void editRig(boolean paste){
        cancelCapture();playing=false;
        if(paste&&rigClipboard==null){status="Copy a rig pose first";return;}
        try{
            var values=paste?rigClipboard:readRig();var clip=project.animation();
            for(var j:phasePoseJoints()){
                if(j.ordinal()>=values.length||values[j.ordinal()]==null)throw new IllegalArgumentException("Copied rig does not contain all joints for this phase");
                for(var a:VeilFxPoseClip.Axis.values())clip=authorPoseAxis(clip,j,a,values[j.ordinal()][a.ordinal()]);
            }
            changed(new Project(project.graph(),clip,project.originalVisible()));status=paste?"Pasted whole rig pose":"Keyed all phase joints";rebuildWidgets();
        }catch(IllegalArgumentException ex){status=ex.getMessage();}
    }
    private double nativeValue(VeilFxPoseClip.Joint j,VeilFxPoseClip.Axis a){
        var actual=VeilFxPlayerAnimation.nativeAt(phase,age);
        if(actual!=null)return actual.value(j,a);
        if(reference().keys().stream().anyMatch(k->k.joint()==j&&k.axis()==a))return reference().sample(j,a,poseTime());
        throw new IllegalArgumentException("Native pose not ready at this frame");
    }
    private VeilFxPoseClip authorPoseAxis(VeilFxPoseClip clip,VeilFxPoseClip.Joint j,VeilFxPoseClip.Axis axis,double value){
        clip=clip.promoteAxis(j,axis,reference());
        double at=poseTime();boolean absolute=clip.absolute(j,axis);
        double keyed=absolute?value:value-nativeValue(j,axis);
        double limit=axis.ordinal()<3?180:absolute?32:8;
        if(Math.abs(keyed)>limit)throw new IllegalArgumentException("Pose value outside supported track range");
        if(clip.keys().stream().noneMatch(k->k.joint()==j&&k.axis()==axis)){
            if(at>0)clip=clip.put(new VeilFxPoseClip.Key(j,axis,0,0));
            if(at<1)clip=clip.put(new VeilFxPoseClip.Key(j,axis,1,0));
        }
        return clip.put(new VeilFxPoseClip.Key(j,axis,at,keyed,absolute));
    }
    private double[] readPose(VeilFxPoseClip.Joint j){
        var values=new double[VeilFxPoseClip.Axis.values().length];
        for(var axis:VeilFxPoseClip.Axis.values()){var clip=project.animation();values[axis.ordinal()]=original?nativeValue(j,axis):clip.absolute(j,axis)?clip.sample(j,axis,poseTime()):clip.resolve(j,axis,poseTime(),nativeValue(j,axis));}
        return values;
    }
    private void copyPose(){cancelCapture();playing=false;try{poseClipboard=readPose(joint);status="Copied "+joint.name()+" pose";}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void applyPose(VeilFxPoseClip.Joint target,double[] values){
        var clip=project.animation();for(var axis:VeilFxPoseClip.Axis.values())clip=authorPoseAxis(clip,target,axis,values[axis.ordinal()]);
        changed(new Project(project.graph(),clip,project.originalVisible()));joint=target;rebuildWidgets();
    }
    private void pastePose(){cancelCapture();playing=false;if(poseClipboard==null){status="Copy a joint pose first";return;}try{applyPose(joint,poseClipboard);status="Pasted pose";}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void mirrorPose(){
        cancelCapture();playing=false;
        try{var values=readPose(joint);var target=switch(joint){
            case RIGHT_ARM->VeilFxPoseClip.Joint.LEFT_ARM;case LEFT_ARM->VeilFxPoseClip.Joint.RIGHT_ARM;
            case RIGHT_LEG->VeilFxPoseClip.Joint.LEFT_LEG;case LEFT_LEG->VeilFxPoseClip.Joint.RIGHT_LEG;
            case HEIAN_RIGHT_SHOULDER->VeilFxPoseClip.Joint.HEIAN_LEFT_SHOULDER;case HEIAN_LEFT_SHOULDER->VeilFxPoseClip.Joint.HEIAN_RIGHT_SHOULDER;
            case HEIAN_RIGHT_ELBOW->VeilFxPoseClip.Joint.HEIAN_LEFT_ELBOW;case HEIAN_LEFT_ELBOW->VeilFxPoseClip.Joint.HEIAN_RIGHT_ELBOW;default->joint;};
            for(var axis:List.of(VeilFxPoseClip.Axis.YAW,VeilFxPoseClip.Axis.ROLL,VeilFxPoseClip.Axis.X))values[axis.ordinal()]*=-1;
            applyPose(target,values);status="Mirrored pose to "+target.name();
        }catch(IllegalArgumentException ex){status=ex.getMessage();}
    }
    private boolean translationMode;
    private void syncPose(){
        if(tab!=Tab.PLAYER||rigTools||sliderGesture||jointGesture!=null)return;
        if(exactPose){syncExactPose();return;}
        var frame=VeilFxPlayerAnimation.nativeAt(phase,age);if(hasNativeMotion(phase)&&frame==null&&reference().keys().isEmpty())return;
        var axes=VeilFxPoseClip.Axis.values();
        for(int i=0;i<poseSliders.size();i++){
            var axis=axes[(translationMode?3:0)+i];
            double base=frame==null?reference().sample(joint,axis,poseTime()):frame.value(joint,axis);
            poseSliders.get(i).sync(original?base:project.animation().resolve(joint,axis,poseTime(),base));
        }
    }
    private void syncExactPose(){
        if(exactPoseFields[0]==null||captureJoint!=null)return;
        double time=poseTime();
        if(exactPoseDirty&&exactPoseTime==time)return;
        if(exactPoseDirty){status="Playhead changed; unapplied exact values cleared";exactPoseDirty=false;}
        var frame=VeilFxPlayerAnimation.nativeAt(phase,age);
        if(frame==null&&reference().keys().isEmpty()){exactPoseTime=Double.NaN;return;}
        exactPoseTime=time;
        syncingExactPose=true;
        try{
            var axes=VeilFxPoseClip.Axis.values();
            for(int i=0;i<3;i++){
                var axis=axes[(translationMode?3:0)+i];
                double base=frame==null?reference().sample(joint,axis,time):frame.value(joint,axis);
                String value=String.format(Locale.ROOT,"%.4f",original?base:project.animation().resolve(joint,axis,time,base));
                if(!value.equals(exactPoseValues[i])){exactPoseValues[i]=value;exactPoseFields[i].setValue(value);}
            }
        }finally{syncingExactPose=false;}
    }
    private void startCapture(boolean all){
        if(captureJoint!=null){cancelCapture();return;}
        automaticCapture=false;captureAll=all;captureJoint=joint;captureStep=0;captureWait=0;captureSteps=Math.clamp(phase.duration,12,32);captured.clear();beforeCapture=age;
        playing=false;age=0;status="Loading "+(all?"all original joints":"original joint")+" — 0 / "+(captureSteps+1);drawSample();
        if(timeline!=null)timeline.sync();
    }
    private void cancelCapture(){
        if(captureJoint==null)return;
        captureJoint=null;captured.clear();age=beforeCapture;playing=false;status="Native capture cancelled";drawSample();
    }
    private void captureTick(){
        var frame=VeilFxPlayerAnimation.nativeAt(phase,age);
        if(frame==null){if(++captureWait>60){cancelCapture();status="Native model is not visible; orbit the player and retry";}return;}
        captureWait=0;
        double t=Math.rint(captureStep*1000d/captureSteps)/1000d;
        try{
            for(var j:phasePoseJoints())if(captureAll||j==captureJoint)
                for(var axis:VeilFxPoseClip.Axis.values())
                    captured.add(new VeilFxPoseClip.Key(j,axis,t,frame.value(j,axis),true));
            if(captureStep==captureSteps){
                var clip=captureAll?new VeilFxPoseClip(captured):project.animation().replaceJoint(captureJoint,captured);
                captureJoint=null;captured.clear();age=beforeCapture;
                if(automaticCapture){nativeReferences.put(phase,clip);status="Native reference ready: edit any joint directly";automaticCapture=false;}
                else{if(captureAll)nativeReferences.put(phase,clip);changed(new Project(project.graph(),clip,project.originalVisible()));status=(captureAll?"Original motion loaded":"Original joint loaded")+": "+(captureSteps+1)+" editable frames";}rebuildWidgets();return;
            }
            captureStep++;
            age=(float)Math.min(phase.duration-.01,Math.rint(captureStep*1000d/captureSteps)/1000d*phase.duration);
            status="Loading "+(captureAll?"all original joints":"original joint")+" — "+captureStep+" / "+(captureSteps+1);
            if(timeline!=null)timeline.sync();
        }catch(IllegalArgumentException ex){cancelCapture();status=ex.getMessage();}
    }
    private void seekKey(int direction){
        cancelCapture();playing=false;
        var times=java.util.stream.Stream.concat(project.animation().keys().stream(),reference().keys().stream()).filter(k->k.joint()==joint&&(!poseAxisTracks||k.axis()==poseAxis)).map(VeilFxPoseClip.Key::time).distinct().sorted().toList();
        double at=poseTime(),target=at;
        if(direction<0){for(double t:times)if(t<at-1e-6)target=t;}
        else{for(double t:times)if(t>at+1e-6){target=t;break;}}
        age=(float)Math.min(phase.duration-.01,target*phase.duration);drawSample();if(timeline!=null)timeline.sync();
    }
    private void deletePoseKeys(){
        cancelCapture();var clip=project.animation();
        for(var axis:VeilFxPoseClip.Axis.values())if(!poseAxisTracks||axis==poseAxis)clip=clip.remove(joint,axis,poseTime());
        changed(new Project(project.graph(),clip,project.originalVisible()));rebuildWidgets();
    }
    private final class Timeline extends AbstractSliderButton{
        Timeline(int x,int y,int w){super(x,y,w,18,Component.literal("Tick "+String.format(Locale.ROOT,"%.1f",age)),phaseTime());}
        void sync(){value=phaseTime();updateMessage();syncPose();}
        @Override protected void updateMessage(){setMessage(Component.literal(String.format(Locale.ROOT,"%.1f / %d ticks",value*phase.duration,phase.duration)));}
        @Override protected void applyValue(){cancelCapture();playing=false;age=(float)Math.min(phase.duration-.01,value*phase.duration);syncPose();drawSample();}
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){
        if(width<380||height<265)return;
        updateCameraViewport();
        if(VeilFxStudioViewport.ready()&&!curveOpen()&&mw>=68&&viewportBottom()>87){
            // Only the viewport shows captured color; opaque UI chrome never leaks the world behind it.
            g.fill(0,0,width,height,0xff101923);
            VeilFxStudioViewport.draw(g,frameRect());
        }
        panel(g,6,6,left,height-12);panel(g,rx,6,right,height-12);
        g.text(font,templateBrowserActive()?"TEMPLATE GALLERY":browser==Browser.ASSETS?"ASSET INBOX":browser==Browser.MOVES?"ABILITY LIBRARY":browser==Browser.PHASES?"MOVE PHASES":tab==Tab.PLAYER?"ANIMATION TRACKS":"PHASE LAYERS",10,10,0xff80d9f8,false);
        if(browser==Browser.LAYERS&&tab!=Tab.PLAYER){g.text(font,"Layers ("+Math.max(0,project.graph().nodes().size()-1)+")",10,72,0xffaac0d3,false);g.text(font,"TEMPLATE LIBRARY",10,height-94,0xffaac0d3,false);}
        g.text(font,templateBrowserActive()?"LIVE TEMPLATE PREVIEW":tab==Tab.PLAYER?(!hasNativeMotion(phase)?"STANDING RIG":"NATIVE RIG"):"PROPERTIES",rx+4,12,0xff80d9f8,false);
        g.text(font,font.plainSubstrByWidth(templateBrowserActive()?(auditionedPreset!=null?auditionedPreset:auditioned==null?"Choose a template":auditioned.label):tab==Tab.PLAYER?joint.name().replace('_',' '):tab==Tab.NATIVE?"Original renderer":VeilFxNativeImpactLayers.label(phase,node()).replace('_',' '),right-8),rx+4,30,0xffe7f6ff,false);
        if(colorOpen())drawColor(g);
        if(templateBrowserActive()){g.text(font,"Preview only",rx+4,132,0xff80d9f8,false);g.text(font,customTemplates?font.plainSubstrByWidth("Save: "+node().id(),right-8):"Add to edit or save",rx+4,145,0xffaac0d3,false);}
        if(!templateBrowserActive()&&tab==Tab.PLAYER&&exactPose&&!rigTools){var axes=VeilFxPoseClip.Axis.values();for(int i=0;i<3;i++)g.text(font,axes[(translationMode?3:0)+i].name(),rx+4,112+i*21,0xffaac0d3,false);}
        if(!templateBrowserActive()&&tab==Tab.TRANSFORM&&numericTransform){String[] names={"X","Y","Z","Yaw","Pitch","Roll"};for(int i=0;i<6;i++)g.text(font,names[i],rx+4,90+i*19,0xffaac0d3,false);}
        if(mw>=68){
            g.fill(mid,6,mid+mw,24,0xe0182735);g.centeredText(font,font.plainSubstrByWidth((solo&&!original?"[SOLO] ":"")+phase.spell.nameText().getString()+" / "+phase.label+(dirty(phase,history().current())?" *":""),mw-4),mid+mw/2,11,0xff80d9f8);
            if(VeilFxStudioStage.active())g.text(font,font.plainSubstrByWidth(VeilFxStudioViewport.status(),mw-4),mid+2,86,0xffb4c7d6,false);
            if(!templateBrowserActive()){if(curveOpen())drawCurve(g);else{drawViewportHandles(g);if(!widePreview)drawTracks(g);}}
            g.fill(mid,height-62,mid+mw,height-50,0xe0182735);g.centeredText(font,font.plainSubstrByWidth(status==null?"":status,mw-4),mid+mw/2,height-60,0xffe7f6ff);
        }
    }
    private static V v(Vec3 p){return new V(p.x,p.y,p.z);}
    private Point projectPoint(V world){
        var view=VeilFxStudioCamera.rendered();if(view==null)return null;
        var f=Vec3.directionFromRotation(view.pitch(),view.yaw());var r=Vec3.directionFromRotation(0,view.yaw()+90);var u=r.cross(f).normalize();
        var source=VeilFxViewportMath.project(world,v(view.position()),v(r),v(u),v(f),Minecraft.getInstance().options.fov().get(),width,height);
        return dedicatedViewport()?frameRect().toPanel(source):source;
    }
    private void updateCameraViewport(){
        if(width<=0||height<=0||mw<68)return;
        var rect=VeilFxStudioStage.active()||!VeilFxStudioCamera.active()?frameRect():new VeilFxViewportMath.FrameRect(0,0,width,height,width,height);
        VeilFxStudioCamera.viewport(rect,Minecraft.getInstance().options.fov().get());
    }
    private boolean dedicatedViewport(){return VeilFxStudioViewport.ready()&&!curveOpen()&&mw>=68&&viewportBottom()>87;}
    private VeilFxViewportMath.FrameRect frameRect(){return new VeilFxViewportMath.FrameRect(mid,87,mw,Math.max(1,viewportBottom()-87),width,height);}
    private boolean inViewport(Point p){return p!=null&&p.x()>=mid+2&&p.x()<mid+mw-2&&p.y()>=87&&p.y()<viewportBottom();}
    private List<Anchor> collectAnchors(){
        var draft=preview();var game=Minecraft.getInstance();if(draft==null||game.player==null||tab==Tab.PLAYER||original)return List.of();
        Vec3 start=draft.visual().start(),end=draft.visual().end();
        boolean hand=phase==Phase.FIST_STARTUP||phase==Phase.FIST_COATING||VeilFxNativeImpactLayers.windHand(phase)||VeilFxNativeImpactLayers.jetLimbs(phase)||VeilFxNativeImpactLayers.held(phase);
        var world=Pose.at(v(hand?game.player.position():start));var entity=Pose.at(v(game.player.position()));
        var forward=end.subtract(start).normalize();var side=new Vec3(0,1,0).cross(forward).normalize();if(side.lengthSqr()<.1)side=new Vec3(1,0,0);var up=forward.cross(side).normalize();
        var nativeBase=new Pose(v(start),v(side),v(up),v(forward));
        var rig=VeilFxRigCapture.at(phase,age);
        var evaluated=VeilFxEvaluator.evaluate(project.graph(),age);
        var placed=new java.util.HashMap<String,VeilFxTransforms.Placed>();
        for(var item:VeilFxTransforms.place(evaluated,a->a==Attachment.WORLD?world:a==Attachment.ENTITY?entity:rig==null?null:rig.attachments().get(a)))placed.put(item.evaluated().node().id(),item);
        var list=new ArrayList<Anchor>();
        for(int i=0;i<project.graph().nodes().size();i++){
            var n=project.graph().nodes().get(i);
            if(n.id().equals("root"))continue;
            var item=placed.get(n.id());
            Pose base,local;
            if(n.renderer().nativeLimb()){
                var limb=rig==null?null:rig.attachments().get(n.attachment());if(limb==null)continue;
                base=new Pose(limb.origin(),limb.right().mul(legacy.width()),limb.up().mul(legacy.height()),limb.forward().mul(legacy.width()));local=base.local(n.spatialAt(n.window().local(phaseTime())),1,1,1);
            }else if(n.renderer().nativeHand()){
                var handPose=n.renderer().nativeHeld()?VeilFxRigCapture.heldAt(phase,age,n.attachment()):rig==null?null:rig.attachments().get(n.attachment());if(handPose==null)continue;
                base=new Pose(n.renderer().nativeHeld()?handPose.origin():handPose.point(new V(0,-.14,0)),handPose.right().mul(legacy.width()),handPose.up().mul(legacy.height()),handPose.forward().mul(legacy.width()));
                local=base.local(n.spatialAt(n.window().local(phaseTime())),1,1,1);
            }else if(n.renderer().nativeAura()||n.renderer()==Renderer.NATIVE_VASTO_INK||n.renderer()==Renderer.NATIVE_VASTO_FLOW){base=world;local=base.local(n.spatialAt(n.window().local(phaseTime())),1,1,1);}
            else if(n.renderer().nativeImpact()){base=nativeBase;local=base.local(n.spatialAt(n.window().local(phaseTime())),1,1,1);}
            else if(item==null)continue;
            else{
                local=item.pose();
                if(n.parent()!=null){var parent=placed.get(n.parent());if(parent==null)continue;var q=parent.pose();var ch=parent.evaluated().channels();base=new Pose(q.origin(),q.right().mul(ch.width()),q.up().mul(ch.height()),q.forward().mul(ch.depth()));}
                else base=n.attachment()==Attachment.WORLD?world:n.attachment()==Attachment.ENTITY?entity:rig==null?null:rig.attachments().get(n.attachment());
                if(base==null)continue;
            }
            Point point=projectPoint(local.origin());if(!inViewport(point))continue;
            // Co-located procedural layers get separate selectable badges, not invented geometry hit boxes.
            double x=point.x()+8,y=point.y()-8;
            for(int step=0;step<18;step++){boolean overlap=false;for(var other:list)if(other.label().distanceSquared(x,y)<100){overlap=true;break;}if(!overlap)break;y+=11;if(y>=viewportBottom()-6){y=88;x+=13;}}
            Point label=new Point(x,y);if(!inViewport(label))label=point;
            list.add(new Anchor(i,point,label,base,local));
        }
        return List.copyOf(list);
    }
    private void drawViewportHandles(GuiGraphicsExtractor g){
        anchors=collectAnchors();axisHandles=List.of();jointHandles=List.of();
        if(tab==Tab.PLAYER){drawJointHandles(g);return;}if(original)return;
        for(var a:anchors){int x=(int)Math.round(a.label().x()),y=(int)Math.round(a.label().y());int color=a.index()==selected?0xffffd166:project.graph().nodes().get(a.index()).enabled()?0xff80d9f8:0xff6b8291;
            line(g,a.point(),a.label(),0x906ea8c0);g.fill(x-4,y-4,x+5,y+5,0xee182838);g.fill(x-3,y-3,x+4,y+4,color);
            g.text(font,Integer.toString(a.index()),x+5,y-3,color,false);
        }
        if(viewportTool==Tool.PICK)return;
        var selectedAnchor=anchors.stream().filter(a->a.index()==selected).findFirst().orElse(null);if(selectedAnchor==null)return;
        var a=selectedAnchor;var origin=a.point();var axes=viewportTool==Tool.MOVE?List.of(a.parent().right(),a.parent().up(),a.parent().forward()):List.of(a.local().right(),a.local().up(),a.local().forward());
        drawAxisHandles(g,origin,a.local().origin(),axes);
    }
    private void drawAxisHandles(GuiGraphicsExtractor g,Point origin,V anchor,List<V> axes){
        var handles=new ArrayList<AxisHandle>();int[] colors={0xffff6060,0xff62e58c,0xff67a8ff};
        for(int i=0;i<3;i++){
            Point unit=projectPoint(anchor.add(axes.get(i)));if(unit==null)continue;
            double dx=unit.x()-origin.x(),dy=unit.y()-origin.y(),length=Math.hypot(dx,dy);if(length<3)continue;
            double size=Math.clamp(length,14,28);Point endpoint=new Point(origin.x()+dx/length*size,origin.y()+dy/length*size);if(!inViewport(endpoint))continue;
            handles.add(new AxisHandle(i,origin,endpoint,dx,dy));line(g,origin,endpoint,colors[i]);
            int x=(int)Math.round(endpoint.x()),y=(int)Math.round(endpoint.y());g.fill(x-3,y-3,x+4,y+4,colors[i]);g.text(font,"XYZ".substring(i,i+1),x+4,y-4,colors[i],false);
        }
        axisHandles=List.copyOf(handles);
    }
    private void drawJointHandles(GuiGraphicsExtractor g){
        var rig=VeilFxRigCapture.at(phase,age);if(rig==null)return;
        var list=new ArrayList<JointHandle>();
        for(var entry:rig.bones().entrySet()){
            var b=entry.getValue();Point a=projectPoint(b.pose().origin()),tip=projectPoint(b.tip());
            if(!inViewport(a)||tip==null)continue;
            int color=entry.getKey()==joint?0xffffd166:0xff80d9f8;
            line(g,a,tip,color);
            int x=(int)Math.round(a.x()),y=(int)Math.round(a.y());g.fill(x-3,y-3,x+4,y+4,color);
            if(inViewport(tip)){int tx=(int)Math.round(tip.x()),ty=(int)Math.round(tip.y());g.fill(tx-2,ty-2,tx+3,ty+3,color);}
            list.add(new JointHandle(entry.getKey(),a,tip));
        }
        jointHandles=List.copyOf(list);
        if(original||viewportTool==Tool.PICK||viewportTool==Tool.SCALE)return;
        var bone=rig.bones().get(joint);if(bone==null)return;Point anchor=projectPoint(bone.pose().origin());if(!inViewport(anchor))return;
        var axes=viewportTool==Tool.MOVE?rig.model():bone.pose();
        drawAxisHandles(g,anchor,bone.pose().origin(),List.of(axes.right(),axes.up(),axes.forward()));
    }
    private double jointDistance(JointHandle handle,double x,double y){
        double ax=handle.point().x(),ay=handle.point().y(),dx=handle.tip().x()-ax,dy=handle.tip().y()-ay;
        double length=dx*dx+dy*dy,t=length<1?0:Math.clamp(((x-ax)*dx+(y-ay)*dy)/length,0,1);
        return Math.pow(x-ax-dx*t,2)+Math.pow(y-ay-dy*t,2);
    }
    private boolean pickJoint(MouseButtonEvent e){
        var handle=axisHandles.stream().filter(h->h.endpoint().distanceSquared(e.x(),e.y())<=64).min(Comparator.comparingDouble(h->h.endpoint().distanceSquared(e.x(),e.y()))).orElse(null);
        if(handle!=null&&!original){
            cancelCapture();playing=false;
            var axis=VeilFxPoseClip.Axis.values()[handle.axis()+(viewportTool==Tool.MOVE?3:0)];poseAxis=axis;
            try{var clip=project.animation();double value=clip.absolute(joint,axis)?clip.sample(joint,axis,poseTime()):clip.resolve(joint,axis,poseTime(),nativeValue(joint,axis));jointGesture=new JointGesture(project,joint,axis,value,handle,e.x(),e.y());}
            catch(IllegalArgumentException ex){status=ex.getMessage();}
            return true;
        }
        var picked=jointHandles.stream().filter(h->jointDistance(h,e.x(),e.y())<=49).min(Comparator.comparingDouble(h->jointDistance(h,e.x(),e.y()))).orElse(null);
        if(picked==null)return false;
        cancelCapture();joint=picked.joint();browser=Browser.LAYERS;translationMode=viewportTool==Tool.MOVE;rebuildWidgets();return true;
    }
    private void dragJoint(double x,double y){
        var drag=jointGesture;if(drag==null)return;
        double delta=VeilFxViewportMath.constrainedDelta(x-drag.x(),y-drag.y(),drag.handle().dx(),drag.handle().dy());
        double bound=drag.axis().ordinal()<3?180:32,mult=drag.axis().ordinal()<3?45:16;
        try{var clip=authorPoseAxis(drag.start().animation(),drag.joint(),drag.axis(),Math.clamp(drag.value()+delta*mult,-bound,bound));project=new Project(drag.start().graph(),clip,drag.start().originalVisible());drawSample();}
        catch(IllegalArgumentException ex){status=ex.getMessage();}
    }
    private void line(GuiGraphicsExtractor g,Point a,Point b,int color){
        double dx=b.x()-a.x(),dy=b.y()-a.y();int steps=Math.clamp((int)Math.ceil(Math.hypot(dx,dy)),1,128);
        for(int i=0;i<=steps;i++){int x=(int)Math.round(a.x()+dx*i/steps),y=(int)Math.round(a.y()+dy*i/steps);if(x>=mid&&x<mid+mw&&y>=87&&y<viewportBottom())g.fill(x,y,x+1,y+1,color);}
    }
    private void frameSelection(){
        if(templateBrowserActive()||original){VeilFxStudioCamera.reset();status="Player view reset";return;}
        playing=false;
        if(tab==Tab.PLAYER){
            var rig=VeilFxRigCapture.at(phase,age);var bone=rig==null?null:rig.bones().get(joint);
            if(bone!=null){var p=bone.pose().origin();if(VeilFxStudioCamera.focus(new Vec3(p.x(),p.y(),p.z()),.65)){status="Framed "+joint.name();return;}}
        }else{
            var bounds=VeilFxPickCapture.bounds(phase,previewProject(),age,selected);
            if(bounds!=null){var p=bounds.center();if(VeilFxStudioCamera.focus(new Vec3(p.x(),p.y(),p.z()),bounds.radius())){status=VeilFxStudioCamera.framingClipped()?"Centered; effect exceeds camera range":"Framed "+node().id();return;}}
            var anchor=anchors.stream().filter(a->a.index()==selected).findFirst().orElse(null);
            if(anchor!=null){var p=anchor.local().origin();if(VeilFxStudioCamera.focus(new Vec3(p.x(),p.y(),p.z()),1)){status="Framed layer anchor (no visible geometry)";return;}}
        }
        VeilFxStudioCamera.reset();status="No visible selection at this time; player view reset";
    }
    private void frameAll(){
        playing=false;cancelCapture();
        var player=Minecraft.getInstance().player;if(player==null)return;
        V center=v(player.position().add(0,player.getBbHeight()*.5,0));
        var sphere=new VeilFxViewportMath.Sphere(center,Math.max(.6,player.getBbHeight()*.62));
        var bounds=VeilFxPickCapture.bounds(phase,previewProject(),age,-1);
        if(bounds!=null)sphere=sphere.union(new VeilFxViewportMath.Sphere(bounds.center(),bounds.radius()));
        var at=sphere.center();
        if(VeilFxStudioCamera.focus(new Vec3(at.x(),at.y(),at.z()),sphere.radius()))
            status=VeilFxStudioCamera.framingClipped()?"Centered; scene exceeds camera range":bounds==null?"Framed player (no visible effect)":"Framed player and visible effects";
        else{VeilFxStudioCamera.reset();status="Scene outside inspection range";}
    }
    private boolean pickViewport(MouseButtonEvent e){
        if(tab==Tab.PLAYER)return pickJoint(e);
        var handle=axisHandles.stream().filter(h->h.endpoint().distanceSquared(e.x(),e.y())<=64).min(Comparator.comparingDouble(h->h.endpoint().distanceSquared(e.x(),e.y()))).orElse(null);
        if(handle!=null){cancelCapture();playing=false;gesture=new Gesture(project,selected,handle,e.x(),e.y(),viewportTool);return true;}
        var anchor=anchors.stream().filter(a->a.label().distanceSquared(e.x(),e.y())<=81).min(Comparator.comparingDouble(a->a.label().distanceSquared(e.x(),e.y()))).orElse(null);
        var source=dedicatedViewport()?frameRect().toSource(e.x(),e.y()):new Point(e.x(),e.y());
        int index=anchor==null?VeilFxPickCapture.pick(phase,previewProject(),age,width,height,source.x(),source.y()):anchor.index();
        if(index<0||original)return false;
        selected=index;browser=Browser.LAYERS;tab=viewportTool==Tool.SCALE?Tab.SHAPE:viewportTool==Tool.MOVE||viewportTool==Tool.ROTATE?Tab.TRANSFORM:Tab.SHAPE;offset=Math.max(0,selected-2);choose(selected);return true;
    }
    private void dragGizmo(double x,double y){
        var drag=gesture;if(drag==null)return;var h=drag.handle();var start=drag.start();Node n=start.graph().nodes().get(drag.index());
        double delta=VeilFxViewportMath.constrainedDelta(x-drag.mouseX(),y-drag.mouseY(),h.dx(),h.dy());
        try{
            if(drag.tool()==Tool.SCALE){var channel=VeilFxGraphEdits.Channel.values()[h.axis()];var curve=VeilFxGraphEdits.curve(n,channel);double local=n.window().local(phaseTime());double value=Math.clamp(curve.sample(local)+delta,0,128);var graph=curve.keys().size()==1?VeilFxGraphEdits.setCurveValue(start.graph(),drag.index(),channel,value):VeilFxGraphEdits.putKey(start.graph(),drag.index(),channel,rounded(local),value);project=withGraph(start,graph);}
            else{
                int axis=h.axis();if(drag.tool()==Tool.ROTATE)axis=switch(axis){case 0->4;case 1->3;default->5;};
                var channel=VeilFxGraphEdits.Channel.values()[5+axis];double local=rounded(n.window().local(phaseTime()));
                double value=VeilFxGraphEdits.curve(n,channel).sample(local)+delta*(drag.tool()==Tool.ROTATE?45:1);
                project=withGraph(start,VeilFxGraphEdits.editAt(start.graph(),drag.index(),channel,local,Math.clamp(value,VeilFxGraphEdits.min(channel),VeilFxGraphEdits.max(channel))));
            }
            drawSample();
        }catch(IllegalArgumentException ex){status=ex.getMessage();}
    }
    private void finishGesture(){if(curveGesture!=null){var next=project;project=curveGesture.start();curveGesture=null;changed(next);return;}if(jointGesture!=null){var next=project;project=jointGesture.start();jointGesture=null;changed(next);return;}if(gesture==null)return;var next=project;project=gesture.start();gesture=null;changed(next);}
    private int trackTop(){return widePreview||templateBrowserActive()?height-63:height-124;}
    private boolean tracksVisible(){return !templateBrowserActive()&&!widePreview&&!curveOpen()&&mw>=68;}
    private int viewportBottom(){return tracksVisible()?trackTop()-20:trackTop()-4;}
    private void zoomTracks(double factor){cancelCapture();playing=false;trackRange=trackRange.zoom(phaseTime(),factor);status=trackRangeLabel();rebuildWidgets();}
    private void panTracks(double amount){cancelCapture();playing=false;trackRange=trackRange.pan(amount);status=trackRangeLabel();rebuildWidgets();}
    private String trackRangeLabel(){return String.format(Locale.ROOT,"Timeline %.1f–%.1f / %dt",trackRange.start()*phase.duration,trackRange.end()*phase.duration,phase.duration);}
    private void scrollTracks(int amount){if(tab==Tab.PLAYER)return;trackOffset=Math.clamp(trackOffset+amount,0,Math.max(0,project.graph().nodes().size()-6));rebuildWidgets();}
    private int trackPixel(double time){return trackX()+(int)Math.round(trackWidth()*trackRange.fraction(time));}
    private double trackDistance(double a,double b){return Math.abs(a-b)*trackWidth()/trackRange.span();}

    private int trackLabel(){return Math.min(62,mw/3);}
    private int trackX(){return mid+trackLabel();}
    private int trackWidth(){return Math.max(1,mw-trackLabel()-2);}
    private double trackTime(double mouseX){return trackRange.time((mouseX-trackX())/trackWidth());}
    private double rounded(double time){return Math.rint(Math.clamp(time,0,1)*1000)/1000;}
    private void seekTime(double t){playing=false;age=(float)Math.min(phase.duration-.01,t*phase.duration);drawSample();if(timeline!=null)timeline.sync();}
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick){
        endSlider();pointerDown=e.button()==0;timelineDrag=false;colorDrag=0;
        if(colorClick(e))return true;
        if(curveOpen()&&curveContains(e.x(),e.y()))return clickCurve(e,doubleClick);
        if(!templateBrowserActive()&&!curveOpen()&&!widePreview&&mw>=68&&e.button()==0&&e.x()>=mid&&e.x()<=mid+mw&&e.y()>=trackTop()&&e.y()<trackTop()+60){
            cancelCapture();int row=(int)(e.y()-trackTop())/10;dragFrom=Double.NaN;dragReference=false;dragStartX=e.x();double time=trackTime(e.x());
            if(tab==Tab.PLAYER){if(poseAxisTracks){if(row>=VeilFxPoseClip.Axis.values().length)return true;poseAxis=VeilFxPoseClip.Axis.values()[row];translationMode=poseAxis.ordinal()>=3;}else{var joints=visiblePoseJoints();if(row>=joints.length)return true;joint=joints[row];}if(e.x()>=trackX()){dragFrom=nearestPoseKey(time);if(Double.isNaN(dragFrom)){dragFrom=nearestReferenceKey(time);dragReference=!Double.isNaN(dragFrom);}}}
            else{int index=trackOffset+row;if(index>=project.graph().nodes().size())return true;selected=index;browser=Browser.LAYERS;colorMode=false;channelMenu=false;revealSelectedLayer();if(tab!=Tab.KEYS)tab=Tab.KEYS;if(e.x()>=trackX())dragFrom=nearestGraphKey(time);}
            if(e.x()<trackX()){refreshKeyValue();rebuildWidgets();return true;}
            trackDrag=true;dragTo=time;seekTime(Double.isNaN(dragFrom)?time:tab==Tab.PLAYER?dragFrom:node().window().start()+(node().window().end()-node().window().start())*dragFrom);return true;
        }
        if(!curveOpen()&&mw>=68&&e.x()>=mid&&e.x()<mid+mw&&e.y()>=87&&e.y()<viewportBottom()){
            if(e.button()==0){if(!templateBrowserActive()&&pickViewport(e))return true;orbitDrag=true;return true;}
            if(e.button()==1){orbitDrag=true;return true;}
            if(e.button()==2){panDrag=true;return true;}
        }
        timelineDrag=e.button()==0&&timeline!=null&&e.x()>=mid&&e.x()<mid+mw&&e.y()>=height-26&&e.y()<height-8;
        return super.mouseClicked(e,doubleClick);
    }
    private double nearestPoseKey(double time){return project.animation().keys().stream().filter(k->k.joint()==joint&&(!poseAxisTracks||k.axis()==poseAxis)&&trackRange.contains(k.time())&&trackDistance(k.time(),time)<=4).min(Comparator.comparingDouble(k->Math.abs(k.time()-time))).map(VeilFxPoseClip.Key::time).orElse(Double.NaN);}
    private double nearestReferenceKey(double time){return reference().keys().stream().filter(k->k.joint()==joint&&(!poseAxisTracks||k.axis()==poseAxis)&&trackRange.contains(k.time())&&trackDistance(k.time(),time)<=4).min(Comparator.comparingDouble(k->Math.abs(k.time()-time))).map(VeilFxPoseClip.Key::time).orElse(Double.NaN);}
    private double nearestGraphKey(double time){
        var n=node();double best=Double.NaN,distance=Double.POSITIVE_INFINITY;
        var selectedChannel=channel;
        for(var c:VeilFxGraphEdits.Channel.values()){
            if(!VeilFxGraphEdits.explicit(n,c))continue;
            for(var k:VeilFxGraphEdits.curve(n,c).keys()){
                double key=n.window().start()+(n.window().end()-n.window().start())*k.time();if(!trackRange.contains(key))continue;double d=trackDistance(key,time);
                if(d<=4&&(d<distance-1e-6||Math.abs(d-distance)<=1e-6&&c==selectedChannel)){
                    best=k.time();distance=d;channel=c;
                }
            }
        }
        return best;
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        if(!curveOpen()&&mw>=68&&x>=mid&&x<mid+mw&&y>=87&&y<viewportBottom()){
            VeilFxStudioCamera.zoomSteps(vertical);return true;
        }
        if(tracksVisible()&&x>=mid&&x<mid+mw&&y>=trackTop()&&y<trackTop()+60){
            if(Math.abs(horizontal)>0)panTracks(horizontal*.15);
            else if(tab==Tab.PLAYER)zoomTracks(Math.pow(1.25,-vertical));
            else scrollTracks(vertical>0?-1:1);
            return true;
        }
        return super.mouseScrolled(x,y,horizontal,vertical);
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){
        if(colorDrag!=0){applyColorDrag(e.x(),e.y());return true;}
        if(curveGesture!=null){dragCurve(e.x(),e.y());return true;}
        if(jointGesture!=null){dragJoint(e.x(),e.y());return true;}
        if(gesture!=null){dragGizmo(e.x(),e.y());return true;}
        if(panDrag){VeilFxStudioCamera.pan(-dx,dy);return true;}
        if(orbitDrag){VeilFxStudioCamera.orbit((float)(dx*1.5));VeilFxStudioCamera.tilt((float)(dy*1.1));return true;}
        if(trackDrag){dragTo=trackTime(e.x());seekTime(dragTo);return true;}
        return super.mouseDragged(e,dx,dy);
    }
    @Override public boolean mouseReleased(MouseButtonEvent e){
        if(colorDrag!=0){colorDrag=0;endSlider();rebuildWidgets();return true;}
        if(curveGesture!=null||gesture!=null||jointGesture!=null){finishGesture();rebuildWidgets();return true;}
        if(panDrag){panDrag=false;return true;}
        if(orbitDrag){orbitDrag=false;return true;}
        if(trackDrag){trackDrag=false;
            try{if(!Double.isNaN(dragFrom)&&Math.abs(e.x()-dragStartX)>2){
                if(tab==Tab.PLAYER){var clip=project.animation();if(dragReference)for(var axis:VeilFxPoseClip.Axis.values())if(!poseAxisTracks||axis==poseAxis)clip=clip.promoteAxis(joint,axis,reference());clip=poseAxisTracks?clip.moveAxis(joint,poseAxis,dragFrom,rounded(dragTo)):clip.moveFrame(joint,dragFrom,rounded(dragTo));changed(new Project(project.graph(),clip,project.originalVisible()));}
                else{double to=rounded(node().window().local(dragTo));changed(withGraph(project,VeilFxGraphEdits.moveKey(project.graph(),selected,channel,dragFrom,to)));}
            }}catch(IllegalArgumentException ex){status=ex.getMessage();}
            dragFrom=Double.NaN;keyValue=VeilFxGraphEdits.curve(node(),channel).sample(keyTime());rebuildWidgets();return true;
        }
        boolean consumed=super.mouseReleased(e);endSlider();if(timelineDrag){timelineDrag=false;refreshKeyValue();rebuildWidgets();return true;}return consumed;
    }
    private boolean curveOpen(){return !templateBrowserActive()&&curveMode&&tab==Tab.KEYS&&mw>=68;}
    private int curveX(){return mid+24;}private int curveY(){return 104;}
    private int curveW(){return Math.max(1,mw-32);}private int curveH(){return Math.max(1,height-176);}
    private boolean curveContains(double x,double y){return x>=curveX()-5&&x<=curveX()+curveW()+5&&y>=curveY()-5&&y<=curveY()+curveH()+5;}
    private double[] curveRange(Curve c){
        double min=c.keys().stream().mapToDouble(Key::value).min().orElse(0),max=c.keys().stream().mapToDouble(Key::value).max().orElse(1);
        double padding=Math.max((max-min)*.25,channel.spatialAxis()==null?.1:1);
        if(channel==VeilFxGraphEdits.Channel.OPACITY)return new double[]{0,1};
        return new double[]{Math.max(VeilFxGraphEdits.min(channel),min-padding),Math.min(VeilFxGraphEdits.max(channel),max+padding)};
    }
    private Point curvePoint(double time,double value,double[] range){
        return new Point(curveX()+curveW()*time,curveY()+curveH()*(1-(value-range[0])/(range[1]-range[0])));
    }
    private double curveTime(double x){return rounded((x-curveX())/curveW());}
    private double curveValue(double y,double[] range){return Math.rint(Math.clamp(range[1]-(y-curveY())/curveH()*(range[1]-range[0]),range[0],range[1])*10000)/10000;}
    private void curveSeek(double t){var w=node().window();seekTime(w.start()+(w.end()-w.start())*t);}
    private void drawCurve(GuiGraphicsExtractor g){
        var c=VeilFxGraphEdits.curve(node(),channel);var range=curveRange(curveGesture==null?c:VeilFxGraphEdits.curve(curveGesture.start().graph().nodes().get(curveGesture.index()),channel));
        g.fill(mid,88,mid+mw,height-63,0xff14202b);
        g.text(font,font.plainSubstrByWidth(channel.name()+" | "+c.interpolation(),mw-6),mid+3,91,0xff80d9f8,false);
        for(int i=0;i<=4;i++){int x=curveX()+curveW()*i/4,y=curveY()+curveH()*i/4;g.fill(x,curveY(),x+1,curveY()+curveH()+1,0xff354b5d);g.fill(curveX(),y,curveX()+curveW()+1,y+1,0xff354b5d);}
        g.text(font,font.plainSubstrByWidth(String.format(Locale.ROOT,"%.2f",range[1]),22),mid+1,curveY(),0xffaac0d3,false);
        g.text(font,font.plainSubstrByWidth(String.format(Locale.ROOT,"%.2f",range[0]),22),mid+1,curveY()+curveH()-7,0xffaac0d3,false);
        Point prev=curvePoint(0,c.sample(0),range);
        int samples=Math.clamp(curveW(),16,256);for(int i=1;i<=samples;i++){double t=i/(double)samples;Point next=curvePoint(t,c.sample(t),range);curveLine(g,prev,next,0xff80d9f8);prev=next;}
        int cursor=(int)Math.round(curvePoint(keyTime(),range[0],range).x());g.fill(cursor,curveY(),cursor+1,curveY()+curveH(),0xfff5c770);
        for(var key:c.keys()){Point pt=curvePoint(key.time(),key.value(),range);int x=(int)Math.round(pt.x()),y=(int)Math.round(pt.y());g.fill(x-3,y-3,x+4,y+4,0xff0c1420);g.fill(x-2,y-2,x+3,y+3,0xfff5c770);}
        g.text(font,"0",curveX(),curveY()+curveH()+3,0xffaac0d3,false);
        g.text(font,"1",curveX()+curveW()-5,curveY()+curveH()+3,0xffaac0d3,false);
    }
    private void curveLine(GuiGraphicsExtractor g,Point a,Point b,int color){
        int steps=Math.clamp((int)Math.ceil(Math.hypot(b.x()-a.x(),b.y()-a.y())),1,256);
        for(int i=0;i<=steps;i++){int x=(int)Math.round(a.x()+(b.x()-a.x())*i/steps),y=(int)Math.round(a.y()+(b.y()-a.y())*i/steps);g.fill(x,y,x+1,y+1,color);}
    }
    private boolean clickCurve(MouseButtonEvent e,boolean doubleClick){
        cancelCapture();playing=false;var c=VeilFxGraphEdits.curve(node(),channel);var range=curveRange(c);
        var nearest=c.keys().stream().filter(k->curvePoint(k.time(),k.value(),range).distanceSquared(e.x(),e.y())<=49).min(Comparator.comparingDouble(k->curvePoint(k.time(),k.value(),range).distanceSquared(e.x(),e.y()))).orElse(null);
        if(e.button()==1&&nearest!=null){try{changed(withGraph(project,VeilFxGraphEdits.removeKey(project.graph(),selected,channel,nearest.time())));rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}return true;}
        if(e.button()!=0)return true;
        if(nearest!=null){curveSeek(nearest.time());keyValue=nearest.value();curveGesture=new CurveGesture(project,selected,channel,nearest.time(),e.x(),e.y());}
        else{curveSeek(curveTime(e.x()));keyValue=curveValue(e.y(),range);if(doubleClick)setGraphKey(keyValue);else rebuildWidgets();}
        return true;
    }
    private void dragCurve(double x,double y){
        var d=curveGesture;if(d==null)return;var c=VeilFxGraphEdits.curve(d.start().graph().nodes().get(d.index()),d.channel());
        if(Math.hypot(x-d.mouseX(),y-d.mouseY())<2)return;
        double t=curveTime(x),value=curveValue(y,curveRange(c));
        try{project=withGraph(d.start(),VeilFxGraphEdits.editKey(d.start().graph(),d.index(),d.channel(),d.from(),t,value));keyValue=value;curveSeek(t);}
        catch(IllegalArgumentException ex){status=ex.getMessage();}
    }
    @Override public boolean keyPressed(KeyEvent e){
        if(templateBrowserActive()&&e.key()==GLFW.GLFW_KEY_ESCAPE){closeTemplates();return true;}
        if(getFocused() instanceof EditBox)return super.keyPressed(e);
        boolean ctrl=(e.modifiers()&(GLFW.GLFW_MOD_CONTROL|GLFW.GLFW_MOD_SUPER))!=0,shift=(e.modifiers()&GLFW.GLFW_MOD_SHIFT)!=0;
        if(templateBrowserActive()&&(ctrl||e.key()==GLFW.GLFW_KEY_DELETE))return true;
        if(ctrl)switch(e.key()){
            case GLFW.GLFW_KEY_Z->{if(shift)redo();else undo();return true;}
            case GLFW.GLFW_KEY_Y->{redo();return true;}
            case GLFW.GLFW_KEY_S->{saveAll();return true;}
            case GLFW.GLFW_KEY_C->{if(tab==Tab.PLAYER)copyPose();else copyGraphKey();return true;}
            case GLFW.GLFW_KEY_V->{if(tab==Tab.PLAYER)pastePose();else pasteGraphKey(shift);return true;}
            case GLFW.GLFW_KEY_D->{if(tab!=Tab.PLAYER)duplicateLayer();return true;}
            default->{}
        }
        if(!ctrl)switch(e.key()){
            case GLFW.GLFW_KEY_SPACE->{cancelCapture();playing=!playing;rebuildWidgets();return true;}
            case GLFW.GLFW_KEY_LEFT->{step(-1);return true;}
            case GLFW.GLFW_KEY_RIGHT->{step(1);return true;}
            case GLFW.GLFW_KEY_HOME->{VeilFxStudioCamera.reset();status="Player view reset";return true;}
            case GLFW.GLFW_KEY_F->{frameSelection();return true;}
            case GLFW.GLFW_KEY_A->{frameAll();return true;}
            case GLFW.GLFW_KEY_KP_ADD,GLFW.GLFW_KEY_EQUAL->{VeilFxStudioCamera.zoomSteps(1);return true;}
            case GLFW.GLFW_KEY_KP_SUBTRACT,GLFW.GLFW_KEY_MINUS->{VeilFxStudioCamera.zoomSteps(-1);return true;}
            case GLFW.GLFW_KEY_KP_1,GLFW.GLFW_KEY_KP_2,GLFW.GLFW_KEY_KP_3,GLFW.GLFW_KEY_KP_4,GLFW.GLFW_KEY_KP_5->{var direction=VeilFxStudioCamera.Direction.values()[e.key()-GLFW.GLFW_KEY_KP_1];VeilFxStudioCamera.direction(direction);status=direction.name()+" inspection view";return true;}
            case GLFW.GLFW_KEY_DELETE->{if(tab==Tab.PLAYER)deletePoseKeys();else if(tab==Tab.KEYS)removeGraphKey();else deleteLayer();return true;}
            default->{}
        }
        return super.keyPressed(e);
    }
    private void drawTracks(GuiGraphicsExtractor g){
        int rowH=10,top=trackTop(),label=trackLabel(),trackX=trackX(),trackW=trackWidth();
        g.fill(mid,top-2,mid+mw,height-63,0xe0182735);
        for(int i=0;i<=4;i++){int x=trackX+trackW*i/4;g.fill(x,top,x+1,height-64,0xff354b5d);}
        if(tab==Tab.PLAYER&&poseAxisTracks){
            for(var axis:VeilFxPoseClip.Axis.values()){
                int yy=top+axis.ordinal()*rowH;
                g.text(font,font.plainSubstrByWidth(axis.name(),label-3),mid+2,yy,axis==poseAxis?0xff80d9f8:0xffaac0d3,false);
                g.fill(trackX,yy+4,trackX+trackW,yy+5,0xff52748a);
                for(var k:reference().keys())if(k.joint()==joint&&k.axis()==axis&&trackRange.contains(k.time())){int x=trackPixel(k.time());g.fill(x,yy+2,x+1,yy+7,0xff647d91);}
                for(var k:project.animation().keys())if(k.joint()==joint&&k.axis()==axis&&trackRange.contains(k.time())){int x=trackPixel(k.time());g.fill(x,yy+1,x+2,yy+8,0xff80d9f8);}
            }
        }else if(tab==Tab.PLAYER){
            var joints=visiblePoseJoints();
            for(int index=0;index<joints.length;index++){
                var j=joints[index];int yy=top+index*rowH;
                g.text(font,font.plainSubstrByWidth(j.name().replace('_',' '),label-3),mid+2,yy,j==joint?0xff80d9f8:0xffaac0d3,false);
                g.fill(trackX,yy+4,trackX+trackW,yy+5,0xff52748a);
                for(var k:reference().keys())if(k.joint()==j&&trackRange.contains(k.time())){int x=trackPixel(k.time());g.fill(x,yy+2,x+1,yy+7,0xff647d91);}
                for(var k:project.animation().keys())if(k.joint()==j&&trackRange.contains(k.time())){int x=trackPixel(k.time());g.fill(x,yy+1,x+2,yy+8,0xff80d9f8);}
            }
        }else{
            trackOffset=Math.clamp(trackOffset,0,Math.max(0,project.graph().nodes().size()-6));
            int rows=Math.min(6,project.graph().nodes().size()-trackOffset);
            for(int i=0;i<rows;i++){
                int index=trackOffset+i;var n=project.graph().nodes().get(index);int yy=top+i*rowH;
                g.text(font,font.plainSubstrByWidth(VeilFxNativeImpactLayers.label(phase,n).replace('_',' '),label-3),mid+2,yy,index==selected?0xff80d9f8:0xffaac0d3,false);
                double from=Math.max(trackRange.start(),n.window().start()),to=Math.min(trackRange.end(),n.window().end());
                if(from<=to){int a=trackPixel(from),b=trackPixel(to);g.fill(a,yy+4,Math.max(a+1,b),yy+5,n.enabled()?0xff52748a:0xff3a444b);}
                for(var c:VeilFxGraphEdits.Channel.values())if(VeilFxGraphEdits.explicit(n,c))for(var k:VeilFxGraphEdits.curve(n,c).keys()){
                    double time=n.window().start()+(n.window().end()-n.window().start())*k.time();
                    if(trackRange.contains(time)){int x=trackPixel(time);g.fill(x,yy+1,x+2,yy+8,c==channel?0xff80d9f8:0xff647d91);}
                }
            }
        }
        if(trackRange.contains(phaseTime())){int cursor=trackPixel(phaseTime());g.fill(cursor,top,cursor+1,height-64,0xfff5c770);}
    }
    private static void panel(GuiGraphicsExtractor g,int x,int y,int w,int h){g.fill(x,y,x+w,y+h,0xee101923);g.fill(x,y,x+w,y+1,0xff80d9f8);}
}

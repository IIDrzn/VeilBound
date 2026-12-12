package dev.maxmod.client.veilfx;

import java.util.ArrayList;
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
import net.minecraft.network.chat.Component;

import static dev.maxmod.client.veilfx.VeilFxGraph.*;
import static dev.maxmod.client.veilfx.VeilFxPhaseProjects.*;
import static dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase;

/** Move-phase workspace with a real player viewer. Only explicit saves affect local gameplay. */
public final class VeilFxPhaseStudioScreen extends Screen {
    private enum Tab { SHAPE, MATERIAL, TRANSFORM, TEXTURE, KEYS, PLAYER }
    private final Phase phase;
    private Project project;
    private final VeilFxMoveProfiles.Style legacy;
    private Tab tab=Tab.SHAPE;
    private int selected,offset,left,right,rx,mid,mw;
    private float age;
    private boolean playing,original;
    private String status="Add a template, select its layer, then edit properties.";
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
    private static final int CAPTURE_STEPS=12;
    private VeilFxPhaseStudioScreen(Phase phase,VeilFxMoveProfiles.Style legacy,float age,boolean animation){
        super(Component.literal("VeilFX Phase Workshop"));this.phase=phase;this.legacy=legacy;this.age=Math.clamp(age,0,phase.duration-.01f);
        project=load(phase);selected=Math.max(0,project.graph().nodes().size()-1);if(animation)tab=Tab.PLAYER;
    }
    public static void open(Phase p,VeilFxMoveProfiles.Style style,float age,boolean animation){
        if(!VeilFxClient.studioAllowed())return;
        Minecraft.getInstance().setScreenAndShow(new VeilFxPhaseStudioScreen(p,style,age,animation));VeilFxStudioCamera.begin();
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void removed(){clear();VeilFxStudioCamera.end();super.removed();}
    private void drawSample(){sample(phase,original?empty(phase):project,original?VeilFxMoveProfiles.Style.DEFAULT:legacy,age);}
    @Override public void tick(){
        if(!VeilFxClient.studioAllowed()){onClose();return;}
        if(captureJoint!=null){captureTick();drawSample();return;}
        syncPose();
        if(playing){age=(age+1)%phase.duration;if(timeline!=null)timeline.sync();}
        drawSample();
    }
    private void btn(String s,int x,int y,int w,int h,Runnable a){
        addRenderableWidget(Button.builder(Component.literal(s),b->a.run()).bounds(x,y,w,h).build());
    }
    private EditBox field(String value,String hint,int x,int y,int w,int max,java.util.function.Consumer<String> update){
        var box=new EditBox(font,x,y,w,18,Component.literal(hint));box.setMaxLength(max);box.setHint(Component.literal(hint));
        box.setValue(value);box.setResponder(update);addRenderableWidget(box);return box;
    }
    private Node node(){return project.graph().nodes().get(selected);}
    private void changed(Project next){project=next;original=false;status="Unsaved phase changes";drawSample();}
    private void edit(Node n){changed(replace(project,selected,n));}
    private Node copy(Node n,Material m,Asset a,Spatial s,Orientation orientation,Curve w,Curve h,Curve d,Curve alpha,int frames,double fps,Emitter emitter,Window window){
        return new Node(n.id(),n.parent(),n.renderer(),n.attachment(),orientation,m,w,h,d,alpha,n.emissiveMultiplier(),
                frames,fps,n.maxParticles(),s,a,emitter,window);
    }
    private void modify(java.util.function.UnaryOperator<Node> action){try{var next=action.apply(node());if(!supportsAttachment(phase,next))throw new IllegalArgumentException("Unsupported joint orientation");edit(next);}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void choose(int i){selected=i;keyValue=VeilFxGraphEdits.curve(node(),channel).sample(node().window().local(age/phase.duration));rebuildWidgets();}
    private void addLayer(Template t){try{changed(add(project,t));selected=project.graph().nodes().size()-1;offset=Math.max(0,selected-2);rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void deleteLayer(){try{if(node().id().equals("root")){status="Root is the coordinate anchor";return;}changed(withGraph(project,VeilFxGraphEdits.removeNode(project.graph(),selected)));selected=Math.min(selected,project.graph().nodes().size()-1);rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private void duplicateLayer(){try{changed(withGraph(project,VeilFxGraphEdits.duplicate(project.graph(),selected)));selected=project.graph().nodes().size()-1;offset=Math.max(0,selected-2);rebuildWidgets();}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    @Override protected void init(){
        timeline=null;poseSliders.clear();
        if(width<380||height<265){btn("Reduce GUI scale or enlarge window",8,8,width-16,20,this::onClose);return;}
        left=Math.clamp(width/4,112,164);right=Math.clamp(width/3,150,202);rx=width-right-6;mid=left+12;mw=rx-mid-6;
        btn("Back to moves",10,25,left-8,18,()->VeilFxMoveStudioScreen.openPhase(phase,legacy,age));
        if(tab==Tab.PLAYER){
            var joints=VeilFxPoseClip.Joint.values();
            for(int i=0;i<joints.length;i++){
                var j=joints[i];long count=project.animation().keys().stream().filter(k->k.joint()==j).count();
                btn((j==joint?"● ":"")+j.name().replace('_',' ')+" ("+count+")",10,48+i*17,left-8,16,()->{cancelCapture();joint=j;rebuildWidgets();});
            }
            btn("Load original motion",10,153,left-8,18,()->startCapture(true));
            btn("Load original joint",10,173,left-8,18,()->startCapture(false));
            btn("Clear joint edits",10,193,left-8,18,()->{
                cancelCapture();changed(new Project(project.graph(),project.animation().replaceJoint(joint,List.of()),project.originalVisible()));rebuildWidgets();
            });
            int half=(left-10)/2;
            btn("Prev key",10,214,half,17,()->seekKey(-1));btn("Next key",12+half,214,half,17,()->seekKey(1));
            btn("Delete frame keys",10,233,left-8,17,this::deletePoseKeys);
        }else{
        btn(project.originalVisible()?"Original: visible":"Original: hidden",10,48,left-8,18,()->{changed(new Project(project.graph(),project.animation(),!project.originalVisible()));rebuildWidgets();});
        int count=Math.max(1,Math.min(6,(height-217)/18));
        offset=Math.clamp(offset,0,Math.max(0,project.graph().nodes().size()-count));
        for(int i=0;i<count;i++){
            int index=offset+i;if(index>=project.graph().nodes().size())break;
            Node n=project.graph().nodes().get(index);
            btn((index==selected?"● ":"")+font.plainSubstrByWidth(n.id(),left-24),10,85+i*18,left-8,17,()->choose(index));
        }
        int ly=85+count*18;
        btn("↑",10,ly,24,17,()->{offset=Math.max(0,offset-count);rebuildWidgets();});
        btn("↓",36,ly,24,17,()->{offset+=count;rebuildWidgets();});
        btn("Copy",62,ly,left-60,17,this::duplicateLayer);
        btn("Delete selected",10,ly+19,left-8,17,this::deleteLayer);
        int ty=height-81;
        String[] names={"Ring","Core","Sphere","Sparks","Beam"};
        Template[] templates=Template.values();
        int tw=(left-10)/2;
        for(int i=0;i<templates.length;i++){Template t=templates[i];btn("+ "+names[i],10+i%2*(tw+2),ty+i/2*19,tw,17,()->addLayer(t));}
        }
        btn("Close",rx+right-47,8,43,17,this::onClose);
        int tabW=(right-12)/3;
        String[] labels={"Shape","Material","Transform","Texture","VFX keys","Player"};
        for(int i=0;i<Tab.values().length;i++){Tab t=Tab.values()[i];btn((t==tab?"●":"")+labels[i],rx+4+i%3*(tabW+2),43+i/3*19,tabW,17,()->{cancelCapture();tab=t;rebuildWidgets();});}
        int y=85;
        switch(tab){
            case SHAPE->shape(y);
            case MATERIAL->material(y);
            case TRANSFORM->transform(y);
            case TEXTURE->texture(y);
            case KEYS->keys(y);
            case PLAYER->player(y);
        }
        int bottom=height-48;
        btn("Save / Apply",rx+4,bottom,right-8,18,()->{
            if(captureJoint!=null){status="Finish or cancel native capture first";return;}
            if(save(phase,project)){status=VeilFxMoveProfiles.save(phase,legacy)?"Saved phase for local gameplay":"Graph saved; legacy profile save failed";}else status="Save failed — see latest.log";
        });
        btn("Export move ZIP",rx+4,bottom+20,(right-10)/2,18,()->{
            try{status="Exported "+exportMove(phase,project,legacy).getFileName();}catch(Exception ex){status="Export: "+ex.getMessage();}
        });
        btn("Restore defaults",rx+6+(right-10)/2,bottom+20,(right-10)/2,18,()->{cancelCapture();changed(empty(phase));selected=0;offset=0;rebuildWidgets();});
        if(mw>=68){
            int w=(mw-6)/4;
            btn("←",mid,27,w,18,()->VeilFxStudioCamera.orbit(-30));btn("→",mid+w+2,27,w,18,()->VeilFxStudioCamera.orbit(30));
            btn("+",mid+2*(w+2),27,w,18,()->VeilFxStudioCamera.zoom(-.6));btn("−",mid+3*(w+2),27,w,18,()->VeilFxStudioCamera.zoom(.6));
            btn("↑",mid,47,w,18,()->VeilFxStudioCamera.tilt(-15));btn("↓",mid+w+2,47,w,18,()->VeilFxStudioCamera.tilt(15));
            btn("Home",mid+2*(w+2),47,2*w+2,18,VeilFxStudioCamera::reset);

            btn(playing?"Pause":"Play",mid,height-48,mw/2-1,18,()->{cancelCapture();playing=!playing;rebuildWidgets();});
            btn(original?"Edited":"Original",mid+mw/2+1,height-48,mw/2-1,18,()->{cancelCapture();original=!original;drawSample();rebuildWidgets();});
            timeline=addRenderableWidget(new Timeline(mid,height-26,mw));
        }
        drawSample();
    }
    private void slider(String label,int y,double lo,double hi,double value,DoubleConsumer setter){addRenderableWidget(new ValueSlider(label,rx+4,y,right-8,lo,hi,value,setter));}
    private final class ValueSlider extends AbstractSliderButton {
        final String label;final double lo,hi;final DoubleConsumer setter;
        ValueSlider(String label,int x,int y,int w,double lo,double hi,double initial,DoubleConsumer setter){
            super(x,y,w,17,Component.literal(format(label,initial)),Math.clamp((initial-lo)/(hi-lo),0,1));
            this.label=label;this.lo=lo;this.hi=hi;this.setter=setter;
        }
        @Override protected void updateMessage(){setMessage(Component.literal(format(label,lo+(hi-lo)*value)));}
        @Override protected void applyValue(){setter.accept(lo+(hi-lo)*value);}
        void sync(double actual){value=Math.clamp((actual-lo)/(hi-lo),0,1);updateMessage();}
    }
    private static String format(String label,double v){return label+" "+String.format(Locale.ROOT,"%.2f",v);}
    private void shape(int y){
        Node n=node();slider("Width",y,0,8,n.width().sample(0),v->dimensions(0,v));
        slider("Height",y+19,0,8,n.height().sample(0),v->dimensions(1,v));
        slider("Depth",y+38,0,8,n.depth().sample(0),v->dimensions(2,v));
        slider("Opacity",y+57,0,1,n.opacity().sample(0),v->dimensions(3,v));
        btn("Facing: "+n.orientation().name(),rx+4,y+76,right-8,17,()->{modify(a->copy(a,a.material(),a.asset(),a.spatial(),Orientation.values()[(a.orientation().ordinal()+1)%Orientation.values().length],a.width(),a.height(),a.depth(),a.opacity(),a.frameCount(),a.framesPerTick(),a.emitter(),a.window()));rebuildWidgets();});
        btn("Anchor: "+n.attachment().name(),rx+4,y+95,right-8,17,this::cycleAttachment);
    }
    private void dimensions(int index,double value){modify(n->copy(n,n.material(),n.asset(),n.spatial(),n.orientation(),
            index==0?Curve.constant(value):n.width(),index==1?Curve.constant(value):n.height(),index==2?Curve.constant(value):n.depth(),index==3?Curve.constant(value):n.opacity(),n.frameCount(),n.framesPerTick(),n.emitter(),n.window()));}
    private void material(int y){
        var n=node();if(n.material()==null)return;
        var m=n.material();slider("Emissivity",y,0,8,m.emissivity(),v->materialValue(0,v));
        slider("Bloom strength",y+19,0,4,m.bloom(),v->materialValue(1,v));
        slider("Bloom radius",y+38,0,32,m.bloomRadius(),v->materialValue(2,v));
        slider("Parallax",y+57,0,1,m.parallax(),v->materialValue(3,v));
        slider("Distortion",y+76,0,1,m.distortion(),v->materialValue(4,v));
        btn("Blend: "+m.blend(),rx+4,y+95,right-8,17,()->{materialValue(5,0);rebuildWidgets();});
    }
    private void materialValue(int i,double v){modify(n->{var m=n.material();var next=new Material(m.id(),i==5?Blend.values()[(m.blend().ordinal()+1)%Blend.values().length]:m.blend(),i==0?v:m.emissivity(),i==1?v:m.bloom(),i==2?v:m.bloomRadius(),m.depthTest(),m.depthWrite(),i==3?v:m.parallax(),i==4?v:m.distortion());
        return copy(n,next,n.asset(),n.spatial(),n.orientation(),n.width(),n.height(),n.depth(),n.opacity(),n.frameCount(),n.framesPerTick(),n.emitter(),n.window());});}
    private void transform(int y){
        var s=node().spatial();slider("X offset",y,-4,4,s.x(),v->spatial(0,v));
        slider("Y offset",y+19,-4,4,s.y(),v->spatial(1,v));
        slider("Z offset",y+38,-4,4,s.z(),v->spatial(2,v));
        slider("Yaw",y+57,-180,180,s.yaw(),v->spatial(3,v));
        slider("Pitch",y+76,-180,180,s.pitch(),v->spatial(4,v));
        slider("Roll",y+95,-180,180,s.roll(),v->spatial(5,v));
    }
    private void cycleAttachment(){
        if(phase!=Phase.FIST_STARTUP&&phase!=Phase.FIST_COATING){status="This phase uses its actual world impact anchor";return;}
        var n=node();if(n.parent()!=null||n.id().equals("root")){status="Select an independent visual layer";return;}
        var attachments=List.of(Attachment.WORLD,Attachment.ENTITY,Attachment.MAIN_HAND,Attachment.OFF_HAND,Attachment.HEAD);
        var a=attachments.get((attachments.indexOf(n.attachment())+1)%attachments.size());
        var orientation=a==Attachment.WORLD||a==Attachment.ENTITY?n.orientation():Orientation.FIXED;
        var changedNode=new Node(n.id(),n.parent(),n.renderer(),a,orientation,n.material(),n.width(),n.height(),n.depth(),n.opacity(),n.emissiveMultiplier(),n.frameCount(),n.framesPerTick(),n.maxParticles(),n.spatial(),n.asset(),n.emitter(),n.window());
        if(!supportsAttachment(phase,changedNode)){status="This layer type cannot attach to that joint";return;}
        edit(changedNode);rebuildWidgets();
    }
    private void spatial(int i,double v){modify(n->{var s=n.spatial();return copy(n,n.material(),n.asset(),new Spatial(i==0?v:s.x(),i==1?v:s.y(),i==2?v:s.z(),i==3?v:s.yaw(),i==4?v:s.pitch(),i==5?v:s.roll()),n.orientation(),n.width(),n.height(),n.depth(),n.opacity(),n.frameCount(),n.framesPerTick(),n.emitter(),n.window());});}
    private void texture(int y){
        Node n=node();if(n.asset()==null)return;
        field(png,"PNG filename in imports",rx+4,y,right-8,104,v->png=v);
        field(cols,"Columns",rx+4,y+21,(right-10)/2,2,v->cols=v);field(rows,"Rows",rx+6+(right-10)/2,y+21,(right-10)/2,2,v->rows=v);
        btn("Import PNG / atlas",rx+4,y+42,right-8,18,()->{
            try{var old=node();var asset=VeilFxImportedTextures.importPng(png,Integer.parseInt(cols),Integer.parseInt(rows),old.asset().shape(),old.asset().rgb());
                edit(copy(old,old.material(),asset,old.spatial(),old.orientation(),old.width(),old.height(),old.depth(),old.opacity(),asset.columns()*asset.rows(),.3,old.emitter(),old.window()));rebuildWidgets();
            }catch(Exception ex){status=ex.getMessage();}
        });
        field(String.format(Locale.ROOT,"%06X",n.asset().rgb()),"RRGGBB",rx+4,y+63,right-8,6,v->{
            if(v.matches("[0-9a-fA-F]{6}"))modify(old->{var a=old.asset();return copy(old,old.material(),new Asset(a.texture(),a.shape(),a.columns(),a.rows(),a.frameWidth(),a.frameHeight(),Integer.parseInt(v,16)),old.spatial(),old.orientation(),old.width(),old.height(),old.depth(),old.opacity(),old.frameCount(),old.framesPerTick(),old.emitter(),old.window());});
        });
        slider("Frames / tick",y+84,0,2,n.framesPerTick(),v->modify(old->copy(old,old.material(),old.asset(),old.spatial(),old.orientation(),old.width(),old.height(),old.depth(),old.opacity(),old.frameCount(),v,old.emitter(),old.window())));
    }
    private double keyTime(){return Math.rint(node().window().local(age/phase.duration)*1000)/1000;}
    private void keys(int y){
        btn("Channel: "+channel.name(),rx+4,y,right-8,17,()->{var values=VeilFxGraphEdits.Channel.values();channel=values[(channel.ordinal()+1)%values.length];keyValue=VeilFxGraphEdits.curve(node(),channel).sample(keyTime());rebuildWidgets();});
        slider("Key value",y+21,0,Math.min(8,VeilFxGraphEdits.max(channel)),keyValue,v->keyValue=v);
        btn("Set key at playhead",rx+4,y+42,right-8,18,()->{try{changed(withGraph(project,VeilFxGraphEdits.putKey(project.graph(),selected,channel,keyTime(),keyValue)));}catch(IllegalArgumentException ex){status=ex.getMessage();}});
        btn("Remove key",rx+4,y+63,right-8,18,()->{try{changed(withGraph(project,VeilFxGraphEdits.removeKey(project.graph(),selected,channel,keyTime())));}catch(IllegalArgumentException ex){status=ex.getMessage();}});
        btn("Sample at playhead",rx+4,y+84,right-8,18,()->{keyValue=VeilFxGraphEdits.curve(node(),channel).sample(keyTime());rebuildWidgets();});
    }
    private double poseTime(){return age>=phase.duration-.011?1:Math.rint(Math.clamp(age/phase.duration,0,1)*1000)/1000;}
    private void player(int y){
        var axes=VeilFxPoseClip.Axis.values();
        boolean translations=translationMode;
        btn(translations?"Position (switch)":"Rotation (switch)",rx+4,y,right-8,17,()->{cancelCapture();translationMode=!translationMode;rebuildWidgets();});
        for(int i=0;i<3;i++){
            var axis=axes[(translations?3:0)+i];double bound=translations?32:180;
            var frame=VeilFxPlayerAnimation.nativeAt(phase,age);
            double base=frame==null?0:frame.value(joint,axis);
            double initial=project.animation().resolve(joint,axis,poseTime(),base);
            var slider=new ValueSlider(axis.name(),rx+4,y+22+i*21,right-8,-bound,bound,initial,v->{
                if(captureJoint!=null){status="Capturing original motion";return;}
                playing=false;var nativePose=VeilFxPlayerAnimation.nativeAt(phase,age);
                if(nativePose==null){status="Waiting for the native pose at this frame";return;}
                var clip=project.animation();double at=poseTime();
                boolean absolute=clip.absolute(joint,axis);
                double limit=axis.ordinal()<3?180:absolute?32:8;
                double keyed=absolute?v:v-nativePose.value(joint,axis);
                if(Math.abs(keyed)>limit){status="Use Load original joint for larger absolute edits";return;}
                try{
                    if(clip.keys().stream().noneMatch(k->k.joint()==joint&&k.axis()==axis)){
                        if(at>0)clip=clip.put(new VeilFxPoseClip.Key(joint,axis,0,0));
                        if(at<1)clip=clip.put(new VeilFxPoseClip.Key(joint,axis,1,0));
                    }
                    changed(new Project(project.graph(),clip.put(new VeilFxPoseClip.Key(joint,axis,at,keyed,absolute)),project.originalVisible()));
                }catch(IllegalArgumentException ex){status=ex.getMessage();}
            });
            poseSliders.add(addRenderableWidget(slider));
        }
        btn("Load original joint",rx+4,y+89,right-8,18,()->startCapture(false));
    }
    private boolean translationMode;
    private void syncPose(){
        if(tab!=Tab.PLAYER)return;
        var frame=VeilFxPlayerAnimation.nativeAt(phase,age);if(frame==null)return;
        var axes=VeilFxPoseClip.Axis.values();
        for(int i=0;i<poseSliders.size();i++){
            var axis=axes[(translationMode?3:0)+i];
            double base=frame.value(joint,axis);
            poseSliders.get(i).sync(original?base:project.animation().resolve(joint,axis,poseTime(),base));
        }
    }
    private void startCapture(boolean all){
        if(captureJoint!=null){cancelCapture();return;}
        captureAll=all;captureJoint=joint;captureStep=0;captureWait=0;captured.clear();beforeCapture=age;
        playing=false;age=0;status="Loading "+(all?"all original joints":"original joint")+" — 0 / 13";drawSample();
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
        double t=Math.rint(captureStep*1000d/CAPTURE_STEPS)/1000d;
        try{
            for(var j:VeilFxPoseClip.Joint.values())if(captureAll||j==captureJoint)
                for(var axis:VeilFxPoseClip.Axis.values())
                    captured.add(new VeilFxPoseClip.Key(j,axis,t,frame.value(j,axis),true));
            if(captureStep==CAPTURE_STEPS){
                var clip=captureAll?new VeilFxPoseClip(captured):project.animation().replaceJoint(captureJoint,captured);
                captureJoint=null;captured.clear();age=beforeCapture;
                changed(new Project(project.graph(),clip,project.originalVisible()));
                status=(captureAll?"Original motion loaded":"Original joint loaded")+": 13 editable frames";rebuildWidgets();return;
            }
            captureStep++;
            age=(float)Math.min(phase.duration-.01,Math.rint(captureStep*1000d/CAPTURE_STEPS)/1000d*phase.duration);
            status="Loading "+(captureAll?"all original joints":"original joint")+" — "+captureStep+" / 13";
            if(timeline!=null)timeline.sync();
        }catch(IllegalArgumentException ex){cancelCapture();status=ex.getMessage();}
    }
    private void seekKey(int direction){
        cancelCapture();playing=false;
        var times=project.animation().keys().stream().filter(k->k.joint()==joint).map(VeilFxPoseClip.Key::time).distinct().sorted().toList();
        double at=poseTime(),target=at;
        if(direction<0){for(double t:times)if(t<at-1e-6)target=t;}
        else{for(double t:times)if(t>at+1e-6){target=t;break;}}
        age=(float)Math.min(phase.duration-.01,target*phase.duration);drawSample();if(timeline!=null)timeline.sync();
    }
    private void deletePoseKeys(){
        cancelCapture();var clip=project.animation();
        for(var axis:VeilFxPoseClip.Axis.values())clip=clip.remove(joint,axis,poseTime());
        changed(new Project(project.graph(),clip,project.originalVisible()));rebuildWidgets();
    }
    private final class Timeline extends AbstractSliderButton{
        Timeline(int x,int y,int w){super(x,y,w,18,Component.literal("Tick "+String.format(Locale.ROOT,"%.1f",age)),age/phase.duration);}
        void sync(){value=age/phase.duration;updateMessage();syncPose();}
        @Override protected void updateMessage(){setMessage(Component.literal(String.format(Locale.ROOT,"%.1f / %d ticks",value*phase.duration,phase.duration)));}
        @Override protected void applyValue(){cancelCapture();playing=false;age=(float)Math.min(phase.duration-.01,value*phase.duration);syncPose();drawSample();}
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){
        if(width<380||height<265)return;
        panel(g,6,6,left,height-12);panel(g,rx,6,right,height-12);
        g.text(font,tab==Tab.PLAYER?"ANIMATION TRACKS":"PHASE LAYERS",10,10,0xff80d9f8,false);
        if(tab!=Tab.PLAYER){g.text(font,"Layer stack",10,72,0xffaac0d3,false);g.text(font,"Add tintable template",10,height-94,0xffaac0d3,false);}
        g.text(font,"PROPERTIES",rx+4,12,0xff80d9f8,false);
        g.text(font,font.plainSubstrByWidth(tab==Tab.PLAYER?joint.name().replace('_',' '):node().id(),right-8),rx+4,30,0xffe7f6ff,false);
        if(tab==Tab.PLAYER){
            g.text(font,nativeCastPhase(phase)==null?"Standing reference":"Native cast replay",rx+4,196,0xffaac0d3,false);
        }
        if(mw>=68){
            g.fill(mid,6,mid+mw,24,0xe0182735);g.centeredText(font,font.plainSubstrByWidth(phase.spell.nameText().getString()+" / "+phase.label,mw-4),mid+mw/2,11,0xff80d9f8);
            if(tab==Tab.PLAYER)for(var k:project.animation().keys())if(k.joint()==joint){
                int marker=mid+(int)Math.round((mw-2)*k.time());g.fill(marker,height-29,marker+2,height-27,0xff80d9f8);
            }
            g.fill(mid,height-62,mid+mw,height-50,0xe0182735);g.centeredText(font,font.plainSubstrByWidth(status==null?"":status,mw-4),mid+mw/2,height-60,0xffe7f6ff);
        }
    }
    private static void panel(GuiGraphicsExtractor g,int x,int y,int w,int h){g.fill(x,y,x+w,y+h,0xee101923);g.fill(x,y,x+w,y+1,0xff80d9f8);}
}

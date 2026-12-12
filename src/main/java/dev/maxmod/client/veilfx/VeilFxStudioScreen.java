package dev.maxmod.client.veilfx;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import static dev.maxmod.client.veilfx.VeilFxGraph.*;

/** Local development preview. No server commands, gameplay actions, or writes to bundled assets. */
public final class VeilFxStudioScreen extends Screen {
    private final List<VeilFxGraph> library;
    private VeilFxGraph graph;
    private int graphIndex,nodeIndex,x,y,panel;
    private double age,speed=1;
    private boolean playing,authoring;
    private VeilFxGraphEdits.Channel channel=VeilFxGraphEdits.Channel.OPACITY;
    private double keyValue=1;
    private String status="Local Studio — exported copies only";
    private VeilFxStudioScreen(List<VeilFxGraph> library){
        super(Component.literal("VeilFX Studio"));
        this.library=List.copyOf(library);graph=library.getFirst();
        for(int i=0;i<library.size();i++)if(library.get(i).id().equals("maxmod:veilfx/render_probe")){graphIndex=i;graph=library.get(i);break;}
    }
    public static void open(){
        var list=VeilFxClient.studioGraphs();
        if(list.isEmpty()||!VeilFxClient.beginStudio())return;
        Minecraft.getInstance().setScreenAndShow(new VeilFxStudioScreen(list));
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void removed(){VeilFxClient.closeStudio();super.removed();}
    @Override public void tick(){
        if(!VeilFxClient.studioAllowed()){onClose();return;}
        if(playing)age=(age+speed)%graph.durationTicks();
        VeilFxClient.studioSample(graph,age);
    }
    private void button(String label,int dx,int dy,int w,Runnable action){
        addRenderableWidget(Button.builder(Component.literal(label),b->action.run()).bounds(x+dx,y+dy,w,18).build());
    }
    @Override protected void init(){
        panel=Math.min(296,width-8);x=4;y=Math.max(4,(height-228)/2);
        if(panel<252||height<236){button("Close — enlarge window",4,26,Math.max(40,panel-8),()->onClose());return;}
        button("< Graph",8,26,72,()->chooseGraph(-1));
        button("Graph >",84,26,72,()->chooseGraph(1));
        button("Reset",160,26,60,()->{graph=library.get(graphIndex);nodeIndex=0;age=0;rebuildWidgets();});
        button("Close",224,26,panel-232,()->onClose());
        button("Move",panel-62,45,54,()->{VeilFxClient.repositionStudio();VeilFxClient.studioSample(graph,age);});
        button("< Layer",8,63,72,()->chooseNode(-1));
        button("Layer >",84,63,72,()->chooseNode(1));
        button(playing?"Pause":"Play",160,63,60,()->{playing=!playing;rebuildWidgets();});
        button(String.format(Locale.ROOT,"%.2fx",speed),224,63,panel-232,()->{speed=speed==1?.25:speed==.25?.5:speed==.5?2:1;rebuildWidgets();});
        addRenderableWidget(new AbstractSliderButton(x+8,y+85,panel-16,18,Component.empty(),age/graph.durationTicks()){
            @Override protected void updateMessage(){setMessage(Component.literal(String.format(Locale.ROOT,"Tick %.1f / %d",value*graph.durationTicks(),graph.durationTicks())));}
            @Override protected void applyValue(){playing=false;age=Math.min(Math.nextDown((double)graph.durationTicks()),value*graph.durationTicks());VeilFxClient.studioSample(graph,age);}
        });
        if(authoring){
            button("Add root",8,123,66,()->author(0));
            button("Duplicate",78,123,66,()->author(1));
            button("Delete",148,123,66,()->author(2));
            button("Properties",218,123,panel-226,()->{authoring=false;rebuildWidgets();});
            button(channel.name(),8,145,82,()->{var modes=VeilFxGraphEdits.Channel.values();channel=modes[(channel.ordinal()+1)%modes.length];sampleKey();rebuildWidgets();});
            button("Value -",94,145,62,()->changeKey(-1));
            button("Value +",160,145,62,()->changeKey(1));
            button("Set key",226,145,panel-234,()->author(3));
            button("Remove key",8,170,88,()->author(4));
            button("Sample value",100,170,88,()->{sampleKey();rebuildWidgets();});
            button("Export JSON",192,170,panel-200,()->export());
            VeilFxClient.studioSample(graph,age);return;
        }
        button("Width -",8,123,66,()->edit(0,.8));
        button("Width +",78,123,66,()->edit(0,1.25));
        button("Height -",148,123,66,()->edit(1,.8));
        button("Height +",218,123,panel-226,()->edit(1,1.25));
        button("Alpha -",8,145,66,()->edit(2,.8));
        button("Alpha +",78,145,66,()->edit(2,1.25));
        button("Bloom -",148,145,66,()->edit(3,.8));
        button("Bloom +",218,145,panel-226,()->edit(3,1.25));
        button("Curve mode",8,170,88,()->cycleCurve());
        button("Authoring",100,170,88,()->{authoring=true;sampleKey();rebuildWidgets();});
        button("Export JSON",192,170,panel-200,()->export());
        VeilFxClient.studioSample(graph,age);
    }
    private double keyTime(){return Math.rint(graph.nodes().get(nodeIndex).window().local(graph.normalizedAge(age))*1000)/1000;}
    private void sampleKey(){keyValue=VeilFxGraphEdits.curve(graph.nodes().get(nodeIndex),channel).sample(keyTime());}
    private void changeKey(int direction){
        double step=channel==VeilFxGraphEdits.Channel.OPACITY?.05:channel==VeilFxGraphEdits.Channel.EMISSIVITY?.25:.1;
        keyValue=Math.clamp(keyValue+direction*step,0,VeilFxGraphEdits.max(channel));
    }
    private void author(int action){
        try{
            graph=switch(action){
                case 0->VeilFxGraphEdits.addTransform(graph);
                case 1->VeilFxGraphEdits.duplicate(graph,nodeIndex);
                case 2->VeilFxGraphEdits.removeNode(graph,nodeIndex);
                case 3->VeilFxGraphEdits.putKey(graph,nodeIndex,channel,keyTime(),keyValue);
                case 4->VeilFxGraphEdits.removeKey(graph,nodeIndex,channel,keyTime());
                default->graph;
            };
            if(action==0||action==1)nodeIndex=graph.nodes().size()-1;
            else nodeIndex=Math.min(nodeIndex,graph.nodes().size()-1);
            status="Validated authoring edit";VeilFxClient.studioSample(graph,age);sampleKey();rebuildWidgets();
        }catch(IllegalArgumentException ex){status=ex.getMessage();}
    }
    private void chooseGraph(int delta){
        graphIndex=Math.floorMod(graphIndex+delta,library.size());graph=library.get(graphIndex);
        nodeIndex=0;age=0;sampleKey();status="Selected "+graph.id();rebuildWidgets();
    }
    private void chooseNode(int delta){nodeIndex=Math.floorMod(nodeIndex+delta,graph.nodes().size());sampleKey();rebuildWidgets();}
    private static Curve scale(Curve c,double factor,double max){
        return new Curve(c.keys().stream().map(k->new Key(k.time(),Math.clamp(k.value()*factor,0,max))).toList(),c.interpolation());
    }
    private void edit(int channel,double factor){
        Node n=graph.nodes().get(nodeIndex);var m=n.material();
        if(channel==3&&m==null)return;
        if(channel==3){
            double amount=Math.clamp(m.bloom()==0&&factor>1?.1:m.bloom()*factor,0,8);
            m=new Material(m.id(),m.blend(),m.emissivity(),amount,m.bloomRadius(),m.depthTest(),m.depthWrite(),m.parallax(),m.distortion());
        }
        replace(new Node(n.id(),n.parent(),n.renderer(),n.attachment(),n.orientation(),m,
                channel==0?scale(n.width(),factor,128):n.width(),channel==1?scale(n.height(),factor,128):n.height(),
                n.depth(),channel==2?scale(n.opacity(),factor,1):n.opacity(),n.emissiveMultiplier(),
                n.frameCount(),n.framesPerTick(),n.maxParticles(),n.spatial(),n.asset(),n.emitter(),n.window(),n.nativeLook(),n.enabled(),n.spatialCurves()));
    }
    private void cycleCurve(){
        Node n=graph.nodes().get(nodeIndex);var modes=Interpolation.values();
        var curve=new Curve(n.opacity().keys(),modes[(n.opacity().interpolation().ordinal()+1)%modes.length]);
        replace(new Node(n.id(),n.parent(),n.renderer(),n.attachment(),n.orientation(),n.material(),n.width(),n.height(),n.depth(),
                curve,n.emissiveMultiplier(),n.frameCount(),n.framesPerTick(),n.maxParticles(),n.spatial(),n.asset(),n.emitter(),n.window(),n.nativeLook(),n.enabled(),n.spatialCurves()));
    }
    private void replace(Node node){
        var nodes=new ArrayList<>(graph.nodes());nodes.set(nodeIndex,node);
        graph=new VeilFxGraph(graph.id(),graph.schemaVersion(),graph.durationTicks(),graph.looping(),nodes);
        status="Edited "+node.id();VeilFxClient.studioSample(graph,age);
    }
    private void export(){
        if(!VeilFxClient.studioAllowed())return;
        Path temporary=null;
        try{
            Path directory=Minecraft.getInstance().gameDirectory.toPath().resolve("veilfx-studio");
            Files.createDirectories(directory);
            String name=graph.id().replaceAll("[^a-z0-9_.-]","_");
            String json=VeilFxJson.encode(graph);
            if(!VeilFxJson.decode(json).equals(graph))throw new IOException("Roundtrip mismatch");
            temporary=Files.createTempFile(directory,name+"-",".tmp");
            Files.writeString(temporary,json);
            Path output=directory.resolve(name+"-"+System.currentTimeMillis()+".json");
            Files.move(temporary,output,StandardCopyOption.ATOMIC_MOVE);
            status="Exported "+output.getFileName();
        }catch(IOException|RuntimeException ex){status="Export failed: "+ex.getClass().getSimpleName();}
        finally{if(temporary!=null)try{Files.deleteIfExists(temporary);}catch(IOException ignored){}}
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mouseX,int mouseY,float partial){
        g.fill(x,y,x+panel,y+226,0xed101822);
        g.fill(x,y,x+panel,y+2,0xff67d9ff);
        g.text(font,title,x+8,y+9,0xffe7f6ff,false);
        g.text(font,font.plainSubstrByWidth(graph.id(),panel-76),x+8,y+49,0xff92cde5,false);
        if(panel<252||height<236)return;
        Node n=graph.nodes().get(nodeIndex);
        double t=graph.normalizedAge(age);
        var e=VeilFxEvaluator.evaluate(graph,age).get(nodeIndex);
        g.text(font,font.plainSubstrByWidth(n.id()+" — "+n.renderer()+" ("+(nodeIndex+1)+"/"+graph.nodes().size()+")",panel-16),x+8,y+108,0xffe0edf9,false);
        String values=String.format(Locale.ROOT,"W %.2f H %.2f A %.2f B %.2f",e.channels().width(),e.channels().height(),e.channels().opacity(),n.material()==null?0:n.material().bloom());
        if(authoring)values=String.format(Locale.ROOT,"%s @ %.3f = %.3f (%d keys)",channel,keyTime(),keyValue,VeilFxGraphEdits.curve(n,channel).keys().size());
        g.text(font,font.plainSubstrByWidth(values,panel-16),x+8,y+192,0xffa8dfff,false);
        g.text(font,font.plainSubstrByWidth(status,panel-16),x+8,y+205,0xffd4dce7,false);
        g.fill(x+8,y+219,x+panel-8,y+222,0xff263d4b);
        g.fill(x+8,y+219,x+8+(int)((panel-16)*t),y+222,0xff64d8ff);
    }
}

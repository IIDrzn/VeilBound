package dev.maxmod.client.veilfx;

import dev.maxmod.Spell;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static dev.maxmod.client.veilfx.VeilFxMoveProfiles.*;

/** Move-first editor; advanced graph authoring remains a separate workspace. */
public final class VeilFxMoveStudioScreen extends Screen {
    private static final int TEXT=0xffe0edf9,MUTED=0xff9eafc4,ACCENT=0xff80d9f8;
    private final List<Spell> moves;
    private final List<Button> rows=new ArrayList<>();
    private List<Spell> filtered=List.of();
    private Spell selected=Spell.SUPER_SAIYAN;
    private Phase phase=Phase.SSJ;
    private Style draft=Style.DEFAULT;
    private String query="",status="Select a move and phase to edit its actual VFX.";
    private boolean editableOnly=false,playing=true,original;
    private int inspectorTab;
    private final java.util.EnumMap<Phase,Style> drafts=new java.util.EnumMap<>(Phase.class);
    private int page,x,y,left,right,bodyH,listCount,inspectorX;
    private float age=0;
    private Button previous,next;
    private Timeline timeline;
    private VeilFxMoveStudioScreen(){
        super(Component.literal("VeilFX Studio"));
        moves=java.util.Arrays.stream(Spell.values()).sorted(Comparator.<Spell,Boolean>comparing(s->phases(s).isEmpty()).thenComparing(s->s.nameText().getString(),String.CASE_INSENSITIVE_ORDER)).toList();
        draft=saved(phase);
    }
    public static void open(){
        if(!VeilFxClient.studioAllowed())return;
        Minecraft.getInstance().setScreenAndShow(new VeilFxMoveStudioScreen());
        VeilFxStudioCamera.begin();
    }
    public static void openPhase(Phase p,Style style,float age){
        if(!VeilFxClient.studioAllowed())return;
        var screen=new VeilFxMoveStudioScreen();screen.phase=p;screen.selected=p.spell;screen.draft=style;screen.drafts.put(p,style);screen.age=age;screen.playing=false;
        screen.inspectorTab=(p==Phase.FIST_DELAYED||p==Phase.FIST_CRIMSON)?1:0;
        Minecraft.getInstance().setScreenAndShow(screen);VeilFxStudioCamera.begin();
    }
    private void sampleMove(){VeilFxPhaseProjects.sample(phase,original?VeilFxPhaseProjects.empty(phase):VeilFxPhaseProjects.load(phase),original?Style.DEFAULT:draft,age);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void removed(){VeilFxPhaseProjects.clear();VeilFxStudioCamera.end();super.removed();}
    @Override public void tick(){
        if(!VeilFxClient.studioAllowed()){onClose();return;}
        if(phase!=null){
            if(playing)age=(age+1)%phase.duration;
            sampleMove();
            if(timeline!=null&&playing)timeline.sync();
        }else VeilFxPhaseProjects.clear();
    }
    private Button button(String label,int xx,int yy,int w,int h,Runnable action){
        var b=Button.builder(Component.literal(label),ignored->action.run()).bounds(xx,yy,w,h).build(spec->new Button(spec){
            @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float partial){
                int color=active?(isHoveredOrFocused()?0xff334b60:0xff233343):0xff1b2630;
                g.fill(getX(),getY(),getX()+getWidth(),getY()+getHeight(),color);
                g.fill(getX(),getY()+getHeight()-1,getX()+getWidth(),getY()+getHeight(),active?0xff52748a:0xff344352);
                if(active&&isHoveredOrFocused())g.fill(getX(),getY(),getX()+2,getY()+getHeight(),ACCENT);
                g.centeredText(font,font.plainSubstrByWidth(getMessage().getString(),getWidth()-6),getX()+getWidth()/2,getY()+(getHeight()-8)/2,active?TEXT:MUTED);
            }
        });
        return addRenderableWidget(b);
    }
    @Override protected void init(){
        rows.clear();timeline=null;x=6;y=6;bodyH=height-12;
        if(width<380||height<244){button("Enlarge window or reduce GUI scale",x,y,width-12,20,this::onClose);return;}
        left=Math.clamp(width/4,104,166);right=Math.clamp(width/3,140,188);inspectorX=width-x-right;
        button("Advanced graphs",x+4,y+19,left-8,18,()->VeilFxStudioScreen.open());
        var search=new EditBox(font,x+4,y+44,left-8,18,Component.literal("Search techniques"));
        search.setMaxLength(80);search.setValue(query);search.setHint(Component.literal("Search moves..."));
        search.setResponder(value->{query=value;page=0;refreshLibrary();});
        addRenderableWidget(search);
        button(editableOnly?"Filter: editable":"Filter: all moves",x+4,y+66,left-8,17,()->{editableOnly=!editableOnly;page=0;rebuildWidgets();});
        listCount=Math.max(3,(bodyH-116)/19);
        for(int i=0;i<listCount;i++){
            final int index=i;
            rows.add(button("",x+4,y+88+i*19,left-8,17,()->{
                int slot=page*listCount+index;
                if(slot<filtered.size())select(filtered.get(slot));
            }));
        }
        previous=button("<",x+4,y+bodyH-22,27,17,()->{page=Math.max(0,page-1);refreshLibrary();});
        next=button(">",x+left-31,y+bodyH-22,27,17,()->{page++;refreshLibrary();});
        refreshLibrary();
        button("Close",inspectorX+right-54,y+4,50,16,this::onClose);
        if(phase==null)return;
        var phases=phases(selected);
        int base=y+53;
        boolean detailed=phase==Phase.FIST_DELAYED||phase==Phase.FIST_CRIMSON;
        boolean compact=height<280;
        int controls;
        if(compact){
            button("<",inspectorX+4,base,20,17,()->selectPhase(phases.get(Math.floorMod(phases.indexOf(phase)-1,phases.size()))));
            button(phase.label,inspectorX+26,base,right-52,17,()->selectPhase(phases.get((phases.indexOf(phase)+1)%phases.size())));
            button(">",inspectorX+right-24,base,20,17,()->selectPhase(phases.get((phases.indexOf(phase)+1)%phases.size())));
            controls=base+22;
        }else{
            int cols=phases.size()>3?2:1,cell=(right-8-(cols-1)*2)/cols;
            for(int i=0;i<phases.size();i++){
                Phase target=phases.get(i);
                String name=switch(target){
                    case FIST_STARTUP->"Startup";case FIST_COATING->"Coating";case FIST_INITIAL->"First hit";case FIST_PENDING->"Pending";
                    case FIST_DELAYED->"Second hit";case FIST_CRIMSON->"Crimson";default->target.label;
                };
                var b=button((target==phase?"● ":"")+name,inspectorX+4+(i%cols)*(cell+2),base+(i/cols)*17,cell,16,()->selectPhase(target));
                b.setTooltip(Tooltip.create(Component.literal(target.label)));
            }
            controls=base+((phases.size()+cols-1)/cols)*17+4;
        }
        if(detailed){
            int w=(right-14)/4;
            String[] labels={"Size","Layers","Shape","Color"};
            for(int i=0;i<4;i++){int tab=i;button((inspectorTab==i?"●":"")+labels[i],inspectorX+4+i*(w+2),controls,w,17,()->{inspectorTab=tab;rebuildWidgets();});}
            controls+=21;
        }
        int n=0;
        if(!detailed||inspectorTab==0){
            slider("Width",controls,.5,2,draft.width(),0);
            slider("Height",controls+19,.5,2,draft.height(),1);
            slider("Opacity",controls+38,0,1,draft.opacity(),2);
            n=3;
        }else if(inspectorTab==1){
            impactSlider("Core flash",controls,0,2,draft.impact().core(),0,false);
            impactSlider("Energy streaks",controls+19,0,2,draft.impact().rays(),1,false);
            impactSlider("Broken ring",controls+38,0,2,draft.impact().ring(),2,false);
            impactSlider("Add shockwave",controls+57,0,1,draft.impact().shockwave(),7,false);
            n=4;
        }else if(inspectorTab==2){
            impactSlider("Burst radius",controls,.5,2,draft.impact().reach(),3,false);
            impactSlider("Streak thickness",controls+19,.25,2,draft.impact().thickness(),4,false);
            impactSlider("Streak count",controls+38,3,32,draft.impact().count(),5,true);
            impactSlider("Expansion curve",controls+57,.5,5,draft.impact().expansion(),6,true);
            n=4;
        }else{
            var field=new EditBox(font,inspectorX+4,controls,right-8,18,Component.literal("Energy RGB hex"));
            field.setMaxLength(7);field.setHint(Component.literal("#RRGGBB"));
            field.setValue(draft.impact().color()<0?"":String.format(Locale.ROOT,"#%06X",draft.impact().color()));
            field.setResponder(raw->{
                String hex=raw.startsWith("#")?raw.substring(1):raw;
                if(hex.matches("[0-9a-fA-F]{6}")){draft=draft.withImpact(draft.impact().palette(Integer.parseInt(hex,16)));changed();}
            });
            addRenderableWidget(field);
            button("Blue",inspectorX+4,controls+21,(right-12)/2,17,()->{draft=draft.withImpact(draft.impact().palette(0x6ca9f2));changed();rebuildWidgets();});
            button("Crimson",inspectorX+8+(right-12)/2,controls+21,(right-12)/2,17,()->{draft=draft.withImpact(draft.impact().palette(0xcf2047));changed();rebuildWidgets();});
            button("Default palette",inspectorX+4,controls+42,right-8,17,()->{draft=draft.withImpact(draft.impact().palette(-1));changed();rebuildWidgets();});
            n=3;
        }
        int saveY=controls+n*19+4;
        button("Save / Apply",inspectorX+4,saveY,right-8,18,()->{
            if(save(phase,draft)){drafts.remove(phase);status="Saved — applies to this phase in local gameplay.";}
            else status="Save failed. Changes are still in the editor.";
        });
        button("Reset phase",inspectorX+4,saveY+21,(right-12)/2,17,()->{draft=Style.DEFAULT;drafts.put(phase,draft);original=false;status="Defaults restored in draft. Save to apply.";rebuildWidgets();});
        button(original?"Show edited":"Show original",inspectorX+8+(right-12)/2,saveY+21,(right-12)/2,17,()->{original=!original;rebuildWidgets();});
        int midX=x+left+4,midW=inspectorX-midX-4;
        if(midW>=70){
            int orbitW=(midW-8)/5;
            if(orbitW>=12){
                button("←",midX,y+30,orbitW,17,()->VeilFxStudioCamera.orbit(-30)).setTooltip(Tooltip.create(Component.literal("Orbit left")));
                button("→",midX+orbitW+2,y+30,orbitW,17,()->VeilFxStudioCamera.orbit(30)).setTooltip(Tooltip.create(Component.literal("Orbit right")));
                button("+",midX+2*(orbitW+2),y+30,orbitW,17,()->VeilFxStudioCamera.zoom(-.6)).setTooltip(Tooltip.create(Component.literal("Zoom in")));
                button("−",midX+3*(orbitW+2),y+30,orbitW,17,()->VeilFxStudioCamera.zoom(.6)).setTooltip(Tooltip.create(Component.literal("Zoom out")));
                button("Home",midX+4*(orbitW+2),y+30,orbitW,17,VeilFxStudioCamera::reset);
                button("↑",midX,y+49,orbitW,17,()->VeilFxStudioCamera.tilt(-15));
                button("↓",midX+orbitW+2,y+49,orbitW,17,()->VeilFxStudioCamera.tilt(15));
            }
            button("Edit layers",midX,y+69,midW,18,()->VeilFxPhaseStudioScreen.open(phase,draft,age,false));
            button("Player animation",midX,y+89,midW,18,()->VeilFxPhaseStudioScreen.open(phase,draft,age,true));
            button(playing?"Pause":"Play",midX,height-47,Math.max(32,midW/2-2),18,()->{playing=!playing;rebuildWidgets();});
            button("Restart",midX+midW/2+2,height-47,Math.max(32,midW/2-2),18,()->{age=0;playing=true;rebuildWidgets();});
            timeline=addRenderableWidget(new Timeline(midX,height-26,midW));
            timeline.sync();
        }
        sampleMove();
    }
    private void refreshLibrary(){
        String needle=query.toLowerCase(Locale.ROOT).strip();
        filtered=moves.stream().filter(s->!editableOnly||!phases(s).isEmpty()).filter(s->
                (s.nameText().getString()+" "+s.id+" "+s.school().name()).toLowerCase(Locale.ROOT).contains(needle)).toList();
        int last=Math.max(0,(filtered.size()-1)/Math.max(1,listCount));page=Math.clamp(page,0,last);
        for(int i=0;i<rows.size();i++){
            int slot=page*listCount+i;Button row=rows.get(i);row.visible=slot<filtered.size();
            if(row.visible){Spell move=filtered.get(slot);row.setMessage(Component.literal((move==selected?"● ":"")+move.nameText().getString()+(phases(move).isEmpty()?" ·":"")));
                row.setTooltip(Tooltip.create(Component.literal(move.nameText().getString()+" — "+(phases(move).isEmpty()?"Not yet editable":phases(move).size()+" editable phases"))));}
        }
        if(previous!=null)previous.active=page>0;if(next!=null)next.active=page<last;
    }
    private void select(Spell spell){
        selected=spell;var list=phases(spell);
        if(list.isEmpty()){phase=null;status="This technique has not been connected to the editor yet.";VeilFxPhaseProjects.clear();rebuildWidgets();}
        else selectPhase(list.getFirst());
    }
    private void selectPhase(Phase value){
        phase=value;selected=value.spell;inspectorTab=(value==Phase.FIST_DELAYED||value==Phase.FIST_CRIMSON)?1:0;draft=drafts.getOrDefault(value,saved(value));original=false;age=inspectorTab==1?3:0;playing=inspectorTab!=1;
        status="Edit sliders; Save / Apply persists this phase.";rebuildWidgets();
    }
    private void slider(String label,int yy,double min,double max,double initial,int channel){
        var slider=new AbstractSliderButton(inspectorX+4,yy,right-8,18,Component.literal(label+"  "+Math.round(initial*100)+"%"),(initial-min)/(max-min)){
            @Override protected void updateMessage(){setMessage(Component.literal(label+"  "+Math.round((min+value*(max-min))*100)+"%"));}
            @Override protected void applyValue(){
                double v=min+value*(max-min);
                draft=new Style(channel==0?v:draft.width(),channel==1?v:draft.height(),channel==2?v:draft.opacity(),draft.impact());
                changed();
            }
        };
        addRenderableWidget(slider);
    }
    private void changed(){
        drafts.put(phase,draft);original=false;status="Unsaved changes";sampleMove();
    }
    private void impactSlider(String label,int yy,double min,double max,double initial,int channel,boolean numeric){
        addRenderableWidget(new AbstractSliderButton(inspectorX+4,yy,right-8,17,
                Component.literal(impactLabel(label,initial,channel,numeric)),(initial-min)/(max-min)){
            @Override protected void updateMessage(){setMessage(Component.literal(impactLabel(label,min+value*(max-min),channel,numeric)));}
            @Override protected void applyValue(){
                draft=draft.withImpact(draft.impact().channel(channel,min+value*(max-min)));changed();
            }
        });
    }
    private static String impactLabel(String label,double value,int channel,boolean numeric){
        return label+"  "+(channel==5?Integer.toString((int)Math.round(value)):numeric?String.format(Locale.ROOT,"%.1f",value):Math.round(value*100)+"%");
    }
    private final class Timeline extends AbstractSliderButton {
        Timeline(int x,int y,int w){super(x,y,w,18,Component.empty(),0);}
        void sync(){value=phase==null?0:age/phase.duration;updateMessage();}
        @Override protected void updateMessage(){setMessage(Component.literal(phase==null?"Timeline":Math.round(value*phase.duration)+" / "+phase.duration+" ticks"));}
        @Override protected void applyValue(){if(phase==null)return;playing=false;age=(float)Math.min(phase.duration-.01,value*phase.duration);sampleMove();}
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){
        if(width<380||height<244)return;
        panel(g,x,y,left,bodyH);panel(g,inspectorX,y,right,bodyH);
        g.text(font,"TECHNIQUES",x+5,y+6,ACCENT,false);
        g.text(font,"INSPECTOR",inspectorX+5,y+8,ACCENT,false);
        g.text(font,font.plainSubstrByWidth(selected.nameText().getString(),right-10),inspectorX+5,y+28,selected.color|0xff000000,false);
        g.text(font,phase==null?"Not connected yet":draft.equals(saved(phase))?"Editable phases":"Unsaved changes",inspectorX+5,y+41,MUTED,false);
        int midX=x+left+4,midW=inspectorX-midX-4;
        if(midW>65){
            g.fill(midX,y,midX+midW,y+27,0xd918222e);
            g.centeredText(font,"PLAYER VIEWER",midX+midW/2,y+4,ACCENT);
            g.centeredText(font,original?"Original":"Edited",midX+midW/2,y+16,TEXT);
            g.fill(midX,height-61,midX+midW,height-49,0xd918222e);
            g.centeredText(font,font.plainSubstrByWidth(status,midW-4),midX+midW/2,height-59,MUTED);
        }
        g.centeredText(font,(page+1)+"/"+Math.max(1,(filtered.size()+listCount-1)/listCount),x+left/2,y+bodyH-18,MUTED);
        if(phase==null){
            g.text(font,"Renderer migration pending.",inspectorX+5,y+60,MUTED,false);
            g.text(font,"No placeholder edits.",inspectorX+5,y+73,MUTED,false);
        }
    }
    private static void panel(GuiGraphicsExtractor g,int x,int y,int w,int h){
        g.fill(x,y,x+w,y+h,0xee101923);g.fill(x,y,x+w,y+1,ACCENT);g.fill(x,y+h-1,x+w,y+h,0xff364e61);
    }
}

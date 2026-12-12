package dev.maxmod.client;

import dev.maxmod.KaguneAnatomy;
import dev.maxmod.MagicNetwork;
import dev.maxmod.client.veilfx.VeilFxClient;
import dev.maxmod.client.veilfx.VeilFxStudioCamera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Read-only local visual preview. Never inserts fake packets or edits authoritative form state. */
public final class KagunePreviewScreen extends Screen {
    private enum Mode { SUMMON, IDLE, RETRACT, GUARD, MOVE, STRIKE }
    private final Screen parent;
    private int stage=5,sanity=100,age=0;
    private Mode mode=Mode.SUMMON;
    private boolean playing=true,vision=true;
    private Timeline timeSlider;
    private KagunePreviewScreen(Screen parent){super(Component.literal("VeilFX | Kagune anatomy"));this.parent=parent;}
    public static void open(Screen parent){
        if(!VeilFxClient.studioAllowed())return;
        Minecraft.getInstance().setScreenAndShow(new KagunePreviewScreen(parent));
        VeilFxStudioCamera.begin();
        VeilFxStudioCamera.zoom(2.5);
    }
    static KagunePreviewScreen current(int owner){
        var g=Minecraft.getInstance();
        return g.gui.screen() instanceof KagunePreviewScreen s && g.player!=null&&g.player.getId()==owner&&VeilFxClient.studioAllowed()?s:null;
    }
    public static float movement(int owner,float actual){
        var p=current(owner);return p==null?actual:p.moving()?1:0;
    }
    boolean moving(){return mode==Mode.MOVE;}
    boolean showVision(){return vision;}
    private int duration(){return switch(mode){case SUMMON->KaguneMotion.duration(stage);case RETRACT->12;case STRIKE->17;default->40;};}
    MagicClient.TendrilPose sample(boolean retract){
        if(retract!=(mode==Mode.RETRACT))return null;
        long now=minecraft.level.getGameTime();
        int drain=100-sanity;
        boolean guarding=mode==Mode.GUARD;
        var motion=mode==Mode.STRIKE?MagicNetwork.TendrilMotion.SWIPE:MagicNetwork.TendrilMotion.NONE;
        long formed=now-(mode==Mode.SUMMON?age:KaguneMotion.duration(stage)+5);
        return new MagicClient.TendrilPose(retract?now+12-age:now+100,guarding,now-4,motion,now-age,
                0,3.5f,stage>=3,formed,stage==5,mode==Mode.MOVE,false,false,stage,drain,drain,now);
    }
    private void btn(String text,int x,int y,int w,Runnable action){
        addRenderableWidget(Button.builder(Component.literal(text),b->action.run()).bounds(x,y,w,18).build());
    }
    @Override protected void init(){
        int panel=Math.min(138,width/3),x=6,r=width-panel-6,w=panel-8;
        btn("‹ Form",x,27,w/2-1,()->{stage=stage==1?8:stage-1;age=0;rebuildWidgets();});
        btn("Form ›",x+w/2+1,27,w/2-1,()->{stage=stage==8?1:stage+1;age=0;rebuildWidgets();});
        int y=70;
        for(var m:Mode.values()){
            int yy=y;btn((m==mode?"● ":"")+m.name(),x,yy,w,()->{mode=m;age=0;playing=true;rebuildWidgets();});y+=20;
        }
        btn("Orbit left",r,27,w/2-1,()->VeilFxStudioCamera.orbit(-30));
        btn("Orbit right",r+w/2+1,27,w/2-1,()->VeilFxStudioCamera.orbit(30));
        btn("Zoom +",r,48,w/2-1,()->VeilFxStudioCamera.zoom(-.7));
        btn("Zoom -",r+w/2+1,48,w/2-1,()->VeilFxStudioCamera.zoom(.7));
        addRenderableWidget(new AbstractSliderButton(r,78,w,18,Component.literal("Sanity "+sanity+"%"),sanity/100d){
            @Override protected void updateMessage(){setMessage(Component.literal("Sanity "+Math.round(value*100)+"%"));}
            @Override protected void applyValue(){sanity=(int)Math.round(value*100);}
        });
        btn(vision?"Screen FX on":"Screen FX off",r,100,w,()->{vision=!vision;rebuildWidgets();});
        btn(playing?"Pause":"Play",r,130,w,()->{playing=!playing;rebuildWidgets();});
        btn("Reset time",r,151,w,()->{age=0;rebuildWidgets();});
        btn("Back",r,181,w,this::onClose);
        int tx=panel+8,tw=Math.max(50,width-2*tx);
        timeSlider=addRenderableWidget(new Timeline(tx,height-27,tw));
    }
    private final class Timeline extends AbstractSliderButton {
        Timeline(int x,int y,int w){super(x,y,w,18,Component.literal("Timeline "+age+"t"),age/(double)duration());}
        void sync(){value=age/(double)duration();updateMessage();}
        @Override protected void updateMessage(){setMessage(Component.literal("Timeline "+Math.round(value*duration())+"t"));}
        @Override protected void applyValue(){age=(int)Math.round(value*duration());playing=false;}
    }
    @Override public void tick(){
        if(!VeilFxClient.studioAllowed()){onClose();return;}
        if(playing&&++age>duration())age=0;
        if(playing&&timeSlider!=null)timeSlider.sync();
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){
        int p=Math.min(138,width/3);
        g.fill(3,3,p+2,height-3,0xe01a1724);g.fill(width-p-8,3,width-3,height-3,0xe01a1724);
        g.text(font,"KAGUNE PREVIEW",6,10,0xfff7b3c5,false);
        g.text(font,font.plainSubstrByWidth(KaguneAnatomy.name(stage),p-8),6,50,0xfff0dae2,false);
        g.text(font,"Visual inspection only",width-p-6,10,0xfff7b3c5,false);
        g.centeredText(font,KaguneAnatomy.name(stage)+" · "+mode.name()+" · "+age+"/"+duration()+"t",width/2,8,0xfff0dae2);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void removed(){VeilFxStudioCamera.end();super.removed();}
    @Override public void onClose(){
        if(parent!=null&&VeilFxClient.studioAllowed()){
            minecraft.setScreenAndShow(parent);
            if(parent.getClass().getName().endsWith("VeilFxPhaseStudioScreen"))VeilFxStudioCamera.begin();
        }else super.onClose();
    }
}

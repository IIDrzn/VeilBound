package dev.maxmod.client;

import dev.maxmod.CombatClips;
import dev.maxmod.FightingStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.joml.Vector3f;
import org.joml.Quaternionf;

/** Local-only articulated schematic, timeline and speed controls. No gameplay packets. */
final class CombatAnimationScreen extends MatrixScreen {
    private FightingStyle style=FightingStyle.UNARMED;
    private int step,left,top,speedIndex=2;
    private float progress;private boolean playing=true,loop=true;
    private final float[] speeds={.25f,.5f,1,1.5f,2};
    CombatAnimationScreen(MatrixNavigation navigation){super(navigation,MatrixNavigation.Section.FIGHTING_STYLE,Component.literal("Animation Inspector"));}
    @Override protected void init(){
        super.init();left=contentLeft();top=topFor(218);CombatAnimationLibrary.reload();
        control("Style",12,25,69,()->{style=FightingStyle.values()[(style.ordinal()+1)%FightingStyle.values().length];step=0;progress=0;});
        control("Prev clip",85,25,65,()->{step=(step+style.steps()-1)%style.steps();progress=0;});
        control("Next clip",154,25,65,()->{step=(step+1)%style.steps();progress=0;});
        control("Reload",223,25,61,CombatAnimationLibrary::reload);
        control("Play/Pause",12,181,72,()->playing=!playing);
        control("Loop",88,181,44,()->loop=!loop);
        control("Speed",136,181,52,()->speedIndex=(speedIndex+1)%speeds.length);
        control("- frame",192,181,44,()->{playing=false;progress=Math.max(0,progress-.05f);});
        control("+ frame",240,181,44,()->{playing=false;progress=Math.min(1,progress+.05f);});
        control("Back",223,7,61,()->navigation.show(MatrixNavigation.Section.FIGHTING_STYLE));
    }
    private void control(String text,int x,int y,int w,Runnable action){
        addRenderableWidget(themed(Button.builder(Component.literal(text),b->action.run()).bounds(left+x,top+y,w,16)));
    }
    @Override public void tick(){
        if(!playing)return;
        progress+=speeds[speedIndex]/CombatAnimationLibrary.clip(style,step).ticks();
        if(progress>=1){if(loop)progress%=1;else{progress=1;playing=false;}}
    }
    @Override public void matrixExtractBackground(GuiGraphicsExtractor g,int mouseX,int mouseY,float partial){
        matrixBackground(g,left,top,296,218);g.text(font,title,left+12,top+9,TEXT,false);
        var clip=CombatAnimationLibrary.clip(style,step);
        g.text(font,style.label+" / "+(step+1)+" / "+clip.route(),left+12,top+47,style.color,false);
        g.text(font,"Skeleton preview (local)",left+12,top+60,MUTED,false);
        drawRig(g,clip,left+148,top+106,progress);
        int x=left+12,y=top+161,w=272;
        g.fill(x,y,x+w,y+6,0xff263744);g.fill(x,y,x+(int)(w*progress),y+6,style.color);
        int hit=x+(int)(w*clip.hit());g.fill(hit,y-3,hit+2,y+9,0xffffd166);
        g.text(font,"Hit "+clip.hitTick(clip.ticks())+"t / Cancel "+clip.comboTick(clip.ticks())+"t",left+12,top+170,MUTED,false);
        g.text(font,speeds[speedIndex]+"x  "+(playing?"Playing":"Paused")+" / "+(loop?"Loop":"Once"),left+150,top+170,TEXT,false);
        g.text(font,font.plainSubstrByWidth(CombatAnimationLibrary.status(),272),left+12,top+204,MUTED,false);
    }
    private static Vector3f rotate(float[] a,Vector3f v){
        return new Quaternionf().rotationZYX((float)Math.toRadians(-a[2]),(float)Math.toRadians(-a[1]),(float)Math.toRadians(a[0])).transform(v);
    }
    private static void drawRig(GuiGraphicsExtractor g,CombatClips.Clip clip,int cx,int cy,float t){
        Vector3f hip=new Vector3f(0,0,0),shoulder=rotate(clip.sample("torso","rotation",t),new Vector3f(0,-12,0));
        line(g,cx,cy,hip,shoulder,0xffb7c5d6,5);
        Vector3f head=new Vector3f(shoulder).add(rotate(clip.sample("head","rotation",t),new Vector3f(0,-5,0)));
        dot(g,cx,cy,head,8,0xffb7c5d6);
        for(boolean right:new boolean[]{true,false}){
            String side=right?"right":"left";float sign=right?-1:1;
            for(boolean leg:new boolean[]{false,true}){
                String bone=side+(leg?"_leg":"_arm");float[] r=clip.sample(bone,"rotation",t),b=clip.sample(bone,"bend",t);
                Vector3f origin=new Vector3f(leg?hip:shoulder).add(sign*(leg?2:5),0,0);
                Vector3f elbow=new Vector3f(origin).add(rotate(r,new Vector3f(0,6,0)));
                Vector3f tip=new Vector3f(elbow).add(rotate(r,new Quaternionf().rotateX((float)Math.toRadians(b[0])).transform(new Vector3f(0,6,0))));
                line(g,cx,cy,origin,elbow,0xff8aadd1,3);line(g,cx,cy,elbow,tip,0xffafcbea,3);
                dot(g,cx,cy,elbow,3,0xff69e5ac);
            }
        }
    }
    private static int px(int c,Vector3f v){return c+Math.round((v.x+.42f*v.z)*2.4f);}
    private static int py(int c,Vector3f v){return c+Math.round((v.y-.23f*v.z)*2.4f);}
    private static void dot(GuiGraphicsExtractor g,int cx,int cy,Vector3f p,int size,int color){
        int x=px(cx,p),y=py(cy,p);g.fill(x-size/2,y-size/2,x+size/2+1,y+size/2+1,color);
    }
    private static void line(GuiGraphicsExtractor g,int cx,int cy,Vector3f a,Vector3f b,int color,int width){
        int n=Math.max(1,(int)Math.ceil(a.distance(b)*3));
        for(int i=0;i<=n;i++)dot(g,cx,cy,new Vector3f(a).lerp(b,i/(float)n),width,color);
    }
}

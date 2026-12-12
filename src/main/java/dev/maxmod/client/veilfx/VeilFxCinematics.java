package dev.maxmod.client.veilfx;

import java.util.ArrayList;
import java.util.List;

/** Pure frame compositor for cosmetic camera/overlay requests. No input or gameplay mutation. */
public final class VeilFxCinematics {
    private VeilFxCinematics(){}
    public static final int MAX_CUES=64;
    public record Controls(double motion,double flash,boolean shake){
        public Controls{
            VeilFxGraph.finite(motion,"motion");VeilFxGraph.finite(flash,"flash");
            motion=Math.clamp(motion,0,1);flash=Math.clamp(flash,0,1);
        }
    }
    public record Cue(int priority,double pitch,double roll,int rgb,double alpha){
        public Cue{
            VeilFxGraph.finite(pitch,"pitch");VeilFxGraph.finite(roll,"roll");VeilFxGraph.finite(alpha,"alpha");
            if(rgb<0||rgb>0xffffff||priority<0||priority>100)throw new IllegalArgumentException("Invalid cinematic cue");
            pitch=Math.clamp(pitch,-3,3);roll=Math.clamp(roll,-3,3);alpha=Math.clamp(alpha,0,1);
        }
    }
    public record Frame(double pitch,double roll,int argb){}
    /** Highest overlay priority wins; equal priorities blend in stable submission order. Motion sums with caps. */
    public static Frame mix(List<Cue> cues,Controls controls){
        var ordered=new ArrayList<>(cues.subList(0,Math.min(cues.size(),MAX_CUES)));
        double pitch=0,roll=0,red=0,green=0,blue=0,a=0;
        int priority=ordered.stream().filter(c->c.alpha()>0).mapToInt(Cue::priority).max().orElse(-1);
        for(var cue:ordered){
            pitch+=cue.pitch();roll+=cue.roll();
            if(cue.priority()!=priority)continue;
            double w=cue.alpha()*controls.flash();
            red=((cue.rgb()>>16)&255)*w+red*(1-w);
            green=((cue.rgb()>>8)&255)*w+green*(1-w);
            blue=(cue.rgb()&255)*w+blue*(1-w);
            a=w+a*(1-w);
        }
        double motion=controls.shake()?controls.motion():0;
        int argb=a<=0?0:((int)Math.round(a*255)<<24)|((int)Math.round(red/a)<<16)|((int)Math.round(green/a)<<8)|(int)Math.round(blue/a);
        return new Frame(Math.clamp(pitch*motion,-3,3),Math.clamp(roll*motion,-3,3),argb);
    }
}

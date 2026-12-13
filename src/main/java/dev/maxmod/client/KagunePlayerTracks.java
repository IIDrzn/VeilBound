package dev.maxmod.client;

import dev.maxmod.client.veilfx.VeilFxPoseClip;
import net.minecraft.client.model.geom.ModelPart;
import static dev.maxmod.client.veilfx.VeilFxPoseClip.*;

/** Reuse the VeilFX model-space sampler after native Kagune and guard poses. */
public final class KagunePlayerTracks {
    private KagunePlayerTracks(){}
    private static final java.util.Map<VeilFxPoseClip,VeilFxPoseClip.Sampler> CACHE=new java.util.WeakHashMap<>();
    public static void apply(int owner,float partial,float speed,ModelPart head,ModelPart body,ModelPart right,ModelPart left,ModelPart rleg,ModelPart lleg){
        var sample=MagicClient.kagunePoseSample(owner,partial,speed);
        if(sample==null||sample.stage()<1||sample.stage()>8)return;
        var preview=KagunePreviewScreen.current(owner);
        var clip=KaguneProfiles.render(owner,sample.stage()).pose(sample.phase()); // Active move profile overrides the base form profile.
        if(preview==null&&clip.keys().isEmpty())return;
        ModelPart[] parts={head,body,right,left,rleg,lleg};
        if(preview!=null){
            double[] values=new double[36];
            for(Joint j:Joint.vanilla())for(Axis a:Axis.values())values[j.ordinal()*6+a.ordinal()]=read(parts[j.ordinal()],a);
            preview.nativePose(values);
        }
        if(clip.keys().isEmpty())return;
        var sampler=CACHE.computeIfAbsent(clip,VeilFxPoseClip::sampler);
        for(Joint j:Joint.vanilla())for(Axis a:Axis.values())if(sampler.has(j,a)){
            var p=parts[j.ordinal()];write(p,a,sampler.resolve(j,a,sample.normalized(),read(p,a)));
        }
    }
    private static double read(ModelPart p,Axis a){return switch(a){case PITCH->Math.toDegrees(p.xRot);case YAW->Math.toDegrees(p.yRot);case ROLL->Math.toDegrees(p.zRot);case X->p.x;case Y->p.y;case Z->p.z;};}
    private static void write(ModelPart p,Axis a,double v){switch(a){case PITCH->p.xRot=(float)Math.toRadians(v);case YAW->p.yRot=(float)Math.toRadians(v);case ROLL->p.zRot=(float)Math.toRadians(v);case X->p.x=(float)v;case Y->p.y=(float)v;case Z->p.z=(float)v;}}
}

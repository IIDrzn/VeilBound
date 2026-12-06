package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MagicNetwork;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

/** Typed supplementary animated artwork. Physical shapes remain in the original renderers. */
final class AnimeArtVisuals {
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final float FLASH=32, CHARGE=40, IMPACT=48, BEAM=56, SLASH=64;
    private AnimeArtVisuals(){}
    private static int tint(int rgb,double a){return ((int)(255*Math.clamp(a,0,1))<<24)|(rgb&0xffffff);}
    private static double clamp(double n,double a,double b){return Math.clamp(n,a,b);}
    private static boolean supports(MagicNetwork.Effect e){
        return switch(e){
            case SAIYAN_AURA,SAIYAN_CHARGE,LEGENDARY_AURA,LEGENDARY_RISE,INSTINCT_AURA,INSTINCT_RISE,
                BLACK_FLASH_BURST,KI_CHARGE,SPIRIT_ORB,CERO_CHARGE,GRAN_CHARGE,SPECIAL_CHARGE,
                DISK_CHARGE,HOLLOW_PURPLE_CHARGE,CROSS_CHARGE,
                KI_BEAM,SWEEP_BEAM,CERO,CERO_DOBLE,GRAN_CERO,
                HAKAI_IMPACT,PROJECTILE_CONTACT,HOLLOW_PURPLE_IMPACT,DISMANTLE_IMPACT,
                CURSED_SWAP,TRANSMISSION_ECHO,GETSUGA_ARC,GOD_SPLIT -> true;
            default -> false;
        };
    }
    static void submit(SubmitNodeCollector collector,PoseStack stack,Vec3 camera,List<SpellMaterials.Surface> all){
        var selected=all.stream().filter(s->supports(s.effect().effect())&&s.opacity()>0).toList();
        if(selected.isEmpty())return;
        SpellGeometry.submit(collector,stack,PortalMaterials.ROSE_FLAME,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);
            for(var s:selected)draw(out,camera,s);
        });
    }
    private static void quad(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,float domain){
        out.vertex(a,color,domain,0);out.vertex(b,color,domain+1,0);out.vertex(c,color,domain+1,1);out.vertex(d,color,domain,1);
    }
    private static Vec3 side(Vec3 v){Vec3 s=UP.cross(v).normalize();return s.lengthSqr()<.001?new Vec3(1,0,0):s;}
    private static void billboard(SpellSurfaces.Writer out,Vec3 center,double radius,int color,float domain){
        Vec3 n=center.scale(-1).normalize();if(n.lengthSqr()<.001)return;
        Vec3 x=side(n).scale(radius),y=n.cross(x.normalize()).scale(radius);
        quad(out,center.subtract(x).subtract(y),center.add(x).subtract(y),center.add(x).add(y),center.subtract(x).add(y),color,domain);
    }
    private static void beam(SpellSurfaces.Writer out,Vec3 start,Vec3 end,double width,int color,boolean cone){
        Vec3 axis=end.subtract(start).normalize();if(axis.lengthSqr()<.001)return;
        Vec3 view=start.lerp(end,.5).scale(-1).normalize(),across=axis.cross(view).normalize();
        if(across.lengthSqr()<.001)return;
        Vec3 x=across.scale(cone?Math.min(width*1.55,.60):width*1.55),y=across.scale(width*1.55);
        quad(out,start.subtract(x),start.add(x),end.add(y),end.subtract(y),color,BEAM);
    }
    private static void slash(SpellSurfaces.Writer out,Vec3 center,Vec3 forward,Vec3 axis,double length,double bend,double width,int color){
        Vec3 normal=forward.cross(axis).normalize();
        for(int i=0;i<28;i++)for(int k=0;k<4;k++){
            double t=(i+(k>=2?1:0))/28d,x=t*2-1;
            boolean edge=k==1||k==2;
            Vec3 p=center.add(axis.scale(x*length)).subtract(forward.scale(x*x*length*bend))
                .add(normal.scale(.055)).add(forward.scale((edge?1:-1)*width*Math.max(.1,1-x*x)));
            out.vertex(p,color,SLASH+(edge?1:0),(float)t);
        }
    }
    private static void draw(SpellSurfaces.Writer out,Vec3 camera,SpellMaterials.Surface s){
        var v=s.effect();Vec3 start=v.start().subtract(camera),end=v.end().subtract(camera);
        if(start.lengthSqr()>150*150&&end.lengthSqr()>150*150)return;
        float age=s.age(),fade=s.opacity(),scale=v.scale();
        double distance=start.distanceTo(end),size=Math.max(.15,Math.abs(scale));
        switch(v.effect()){
            case SAIYAN_AURA,SAIYAN_CHARGE -> {
                double strength=v.effect()==MagicNetwork.Effect.SAIYAN_AURA?1:clamp(scale,.1,2);
                RoseAuraVisuals.worldProfile(out,start,age,Math.min(1,fade*1.8f),SpellVisuals.auraSize(v),
                    .79+.39*strength,1.58+1.42*strength,.98,8);
            }
            case LEGENDARY_AURA,LEGENDARY_RISE -> {
                boolean entry=v.effect()==MagicNetwork.Effect.LEGENDARY_RISE;
                double stage=clamp(entry?.42+Math.min(1,age/75d)*1.08:.76+scale*.086,.3,4);
                RoseAuraVisuals.worldProfile(out,start,age,entry?(float)Math.min(.78,.13+age*.009):Math.min(1,fade*1.8f),
                    SpellVisuals.auraSize(v),stage*1.30,stage*2.85,stage*1.18,16);
            }
            case INSTINCT_AURA,INSTINCT_RISE -> {
                boolean entry=v.effect()==MagicNetwork.Effect.INSTINCT_RISE;
                RoseAuraVisuals.worldProfile(out,start,age,Math.min(.86f,fade*1.5f),entry?.58+.42*Math.min(1,age/46d):1,
                    1.02,2.62,.94,24);
            }
            case BLACK_FLASH_BURST -> billboard(out,start,.72+Math.min(age,12)*.13,
                    tint(0xff3045,fade*dev.maxmod.CurseBalance.flashIntensity()*(1-clamp(age/21d,0,1)*.60)),FLASH);
            case KI_CHARGE,SPIRIT_ORB,CERO_CHARGE,GRAN_CHARGE,SPECIAL_CHARGE,DISK_CHARGE,HOLLOW_PURPLE_CHARGE,CROSS_CHARGE -> {
                int rgb=switch(v.effect()){
                    case CERO_CHARGE -> 0xff3249;case GRAN_CHARGE -> 0x59caff;case HOLLOW_PURPLE_CHARGE -> 0xb379ff;
                    case CROSS_CHARGE -> 0x84ffdb;case DISK_CHARGE -> 0xffe070;case SPECIAL_CHARGE -> 0xffdc92;default -> 0x87cdff;
                };
                double r=clamp(distance,.18,1.65);
                if(v.effect()==MagicNetwork.Effect.DISK_CHARGE||v.effect()==MagicNetwork.Effect.HOLLOW_PURPLE_CHARGE)r=clamp(size,.22,1.65);
                billboard(out,start,r*1.55,tint(rgb,fade*.49),CHARGE);
            }
            case KI_BEAM,SWEEP_BEAM,CERO,CERO_DOBLE,GRAN_CERO -> {
                boolean ki=v.effect()==MagicNetwork.Effect.KI_BEAM||v.effect()==MagicNetwork.Effect.SWEEP_BEAM;
                boolean gran=v.effect()==MagicNetwork.Effect.GRAN_CERO,dual=v.effect()==MagicNetwork.Effect.CERO_DOBLE;
                double reach=dual&&scale!=0?1:gran?clamp(.18+age/4d,0,1):clamp(.15+age*.48,0,1);
                double r=gran?(.35+(Math.max(.35,scale)-.35)*reach):ki?(scale>0?scale:1.12):.58*Math.max(1,size);
                int rgb=gran?0x54c5ff:ki?0x81afff:dual&&scale>=0?0xffa02d:0xff364f;
                beam(out,start,start.lerp(end,reach),r*Math.sqrt(fade),tint(rgb,fade*.42),gran);
            }
            case HAKAI_IMPACT,PROJECTILE_CONTACT,HOLLOW_PURPLE_IMPACT,DISMANTLE_IMPACT,CURSED_SWAP,TRANSMISSION_ECHO -> {
                int rgb=switch(v.effect()){
                    case HAKAI_IMPACT -> 0xb46cff;case HOLLOW_PURPLE_IMPACT -> 0xab70ff;case DISMANTLE_IMPACT -> 0xff8b9f;
                    case CURSED_SWAP -> 0xab92ff;case TRANSMISSION_ECHO -> 0xffedbf;default -> scale<0?0xd9edf0:0xb8a7ff;
                };
                double r=switch(v.effect()){
                    case HAKAI_IMPACT -> .45+Math.min(age/28d,1)*1.25;
                    case HOLLOW_PURPLE_IMPACT -> Math.min(size,3.5)*(.24+.76*clamp(age/18d,0,1));
                    case PROJECTILE_CONTACT -> size*(.38+clamp(age/18d,0,1));
                    default -> .38+Math.min(age,10)*.07;
                };
                billboard(out,start,clamp(r,.20,4.5),tint(rgb,fade*.52),IMPACT);
            }
            case GETSUGA_ARC,GOD_SPLIT -> {
                Vec3 forward=end.subtract(start).normalize();if(forward.lengthSqr()<.001)return;
                Vec3 side=side(forward),up=forward.cross(side).normalize();
                boolean god=v.effect()==MagicNetwork.Effect.GOD_SPLIT;
                double travel=Math.min(1,(age+1)/(god?6d:8d));
                Vec3 axis=side.scale(god?.82:.77).add(up.scale(god?.57:.64)).normalize();
                double power=scale==0?1:scale< -4?-scale-4:scale<= -3?-scale-2:Math.abs(scale);
                double length=god?Math.min(2.4,distance*.45)*Math.max(.8,scale):(1.14+travel*.5)*power;
                int rgb=god?0xf65fa7:scale< -4?0xd9dbea:scale<0?0xf24468:0x83cbff;
                slash(out,start.lerp(end,travel),forward,axis,length,god?.92:1.42,.16*Math.max(.5,power),tint(rgb,fade*.66));
            }
            default -> {}
        }
    }
}

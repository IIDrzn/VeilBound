package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

/** Animated shader sprites in camera-relative world space, anchored to the wearer.
 * Broad silhouette, translucent interior, ink rim and independent drifting scraps. */
final class CursedAuraVisuals {
    private static final Vec3 UP=new Vec3(0,1,0);
    private CursedAuraVisuals(){}
    private static double smooth(double x){x=Math.clamp(x,0,1);return x*x*(3-2*x);}
    // RGB encodes palette, sprite role, and seed; alpha is the real opacity.
    private static int style(boolean red,boolean scrap,int seed,double opacity){
        return ((int)(255*Math.clamp(opacity,0,1))<<24)|(red?0xff0000:0)|(scrap?0xff00:0)|(seed&255);
    }
    private static void sprite(SpellSurfaces.Writer out,Vec3 center,Vec3 right,Vec3 up,double width,double height,int style){
        Vec3 x=right.scale(width*.5),y=up.scale(height*.5);
        out.vertex(center.subtract(x).subtract(y),style,0,0);
        out.vertex(center.add(x).subtract(y),style,1,0);
        out.vertex(center.add(x).add(y),style,1,1);
        out.vertex(center.subtract(x).add(y),style,0,1);
    }
    static void draw(SpellSurfaces.Writer out,Vec3 feet,Vec3 top,float age,float fade,float variant){draw(out,feet,top,age,fade,variant,false);}
    static void draw(SpellSurfaces.Writer out,Vec3 feet,Vec3 top,float age,float fade,float variant,boolean supreme){draw(out,feet,top,age,fade,variant,supreme,7);}
    static void draw(SpellSurfaces.Writer out,Vec3 feet,Vec3 top,float age,float fade,float variant,boolean supreme,int mask){
        boolean red=variant<0,echo=Math.abs(variant)<.75f;
        double height=Math.max(1.1,feet.distanceTo(top)),unit=height/1.8;
        Vec3 center=feet.add(0,height*.58,0),toward=center.scale(-1).normalize();
        if(toward.lengthSqr()<.001)toward=new Vec3(0,0,1);
        Vec3 horizontal=new Vec3(toward.x,0,toward.z).normalize();
        if(horizontal.lengthSqr()<.001)horizontal=new Vec3(0,0,1);
        Vec3 right=UP.cross(horizontal).normalize();
        Vec3 cameraUp=toward.cross(right).normalize();
        double steep=smooth((Math.abs(toward.y)-.55)/.40);
        Vec3 axis=UP.lerp(cameraUp,steep).normalize();
        double reveal=smooth((age+.6)/2.2),pulse=1+.14*Math.exp(-Math.pow((age-2)/2.1,2));
        double breath=1+.025*Math.sin(age*.75);
        double w=(supreme?3.25:1.88)*unit*pulse*breath,h=(supreme?3.65:2.65)*unit*pulse;
        double alpha=fade*reveal*(echo?.40:1);
        if(supreme){w*=1+.045*Math.sin(age*.31);h*=1+.06*Math.cos(age*.41);}
        // The primary sprite is behind the body; side billboards provide
        // thickness and a soft transparent pressure layer without obscuring it.
        if((mask&1)!=0){if(supreme)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE);sprite(out,center.subtract(horizontal.scale(.30*unit)),right,axis,w,h,style(red,false,23,alpha*.94));}
        if(echo)return;
        if((mask&2)!=0){if(supreme)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);}
        for(int i=0;i<2&&(mask&2)!=0;i++){
            int side=i==0?-1:1;
            Vec3 c=center.add(right.scale(side*.39*unit)).subtract(horizontal.scale(.06*unit)).add(0,side*.08*unit,0);
            sprite(out,c,right,axis,w*.53,h*.81,style(red,false,79+i*65,alpha*.49));
        }
        // Small individual sprite particles: rise, rotate around the wearer,
        // grow and fade on separate deterministic cycles.
        if((mask&4)!=0&&supreme)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT);
        for(int i=0;i<(supreme?20:9)&&(mask&4)!=0;i++){
            double phase=(age*.10+i*.381966)%1,angle=i*2.399963+age*.035;
            double r=unit*(.74+.20*Math.sin(angle*2+i))*(supreme?1.6:1);
            Vec3 at=feet.add(Math.cos(angle)*r,height*(.16+phase*1.35),Math.sin(angle)*r);
            double envelope=Math.sin(Math.PI*phase),size=unit*(.12+.11*(i%3)/2d)*(.65+.35*envelope);
            sprite(out,at,right,axis,size,size*(1.1+.4*(i%2)),style(red,true,17+i*21,alpha*envelope*.90));
        }
    }
}

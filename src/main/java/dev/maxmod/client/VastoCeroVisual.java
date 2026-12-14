package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;
import dev.maxmod.MagicNetwork;
import static dev.maxmod.client.veilfx.VeilFxGraph.Renderer;
import static dev.maxmod.client.veilfx.VeilFxGraph.Renderer.*;

final class VastoCeroVisual {
    private static final Vec3 Y = new Vec3(0, 1, 0);
    private static final int INK_RED = 0x65041f;
    private static final int RED = 0xff1943;
    private static final int HOT = 0xff6984;
    private static final int WHITE = 0xfffafc;
    private static final int VIOLET = 0xbf6aff;
    private static final int RING = 22;

    private VastoCeroVisual() {}

    static void charge(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 center,Vec3 axis,Vec3 side,Vec3 up,float time,float signedCharge){
        charge(out,visual,center,axis,side,up,time,signedCharge,false);
    }
    static void charge(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 center,Vec3 axis,Vec3 side,Vec3 up,float time,float signedCharge,boolean emissionOnly){
        if(visual.origin()==MagicNetwork.VisualOrigin.HORN_CERO){
            VeilFxNativeDraw.draw(out,visual,center,side,up,axis,time,new Renderer[]{NATIVE_VASTO_ORB,NATIVE_VASTO_INTAKE,NATIVE_VASTO_SPARKS},mask->hornCharge(out,center,axis,side,up,time,signedCharge,mask,emissionOnly));return;
        }
        if(visual.origin()==MagicNetwork.VisualOrigin.CERO_OSCURAS){
            VeilFxNativeDraw.draw(out,visual,center,side,up,axis,time,new Renderer[]{NATIVE_VASTO_ORB,NATIVE_VASTO_INTAKE,NATIVE_VASTO_SPARKS},mask->oscurasCharge(out,center,axis,side,up,time,signedCharge,mask,emissionOnly));return;
        }
        VeilFxNativeDraw.draw(out,visual,center,side,up,axis,time,new Renderer[]{NATIVE_VASTO_ORB,NATIVE_VASTO_INTAKE,NATIVE_VASTO_SPARKS},mask->charge(out,center,axis,side,up,time,signedCharge,emissionOnly?mask&5:mask));
    }
    private static void charge(SpellSurfaces.Writer out, Vec3 center, Vec3 axis, Vec3 side, Vec3 up,
                       float time, float signedCharge,int mask) {
        boolean partial = signedCharge < 0;
        double progress = Math.clamp(Math.abs(signedCharge) + (time % 2) * .006, 0, 1);
        double volume = .16 + (partial ? .32 : .58) * smooth(progress);
        if((mask&1)!=0){out.pickPrimitive(NATIVE_VASTO_ORB);orb(out, center, axis, side, up, volume);}
        out.pickPrimitive(NATIVE_VASTO_INTAKE);
        int strands = partial ? 5 : 9;
        for (int i = 0; (mask&2)!=0&&i < strands; i++) {
            double offset = i * Math.TAU / strands - time * (.26 + (i % 3) * .041);
            double length = volume * (2.06 + .83 * progress + .44 * (i % 3));
            for (int j = 0; j < 20; j++) {
                double a = j / 20.0, b = (j + 1) / 20.0;
                strand(out, gather(center, axis, side, up, offset, length, volume, a),
                        gather(center, axis, side, up, offset, length, volume, b),
                        radial(side, up, offset + a * 1.86), ribbonWidth(a, volume), ribbonWidth(b, volume),
                        inkFade(a, progress), inkFade(b, progress));
            }
        }
        out.pickPrimitive(NATIVE_VASTO_SPARKS);
        int sparking = partial ? 2 : 4;
        for (int i = 0; (mask&4)!=0&&i < sparking; i++) {
            double rotation = time * .38 + i * Math.TAU / sparking;
            double phase = (time + i * 1.81) % 5.5 / 5.5;
            Vec3 a = center.add(radial(side, up, rotation).scale(volume * .81));
            for (int j = 1; j <= 5; j++) {
                double f = j / 5.0;
                Vec3 b = center.add(radial(side, up, rotation + (j % 2 == 0 ? .18 : -.17) + f * .46)
                                .scale(volume * (.82 + f * (1.15 + phase))))
                        .add(axis.scale(volume * (.27 + .39 * f) * Math.sin(j * 1.81 + i)));
                float alpha = (float) (Math.sin(Math.PI * phase) * (1 - f * .76) * (.52 + .48 * progress));
                strand(out, a, b, axis, .024 * volume, .016 * volume, color(VIOLET, alpha), color(VIOLET, alpha * .72));
                a = b;
            }
        }
    }

    private static Vec3 gather(Vec3 center, Vec3 axis, Vec3 side, Vec3 up, double angle, double length,
                               double volume, double t) {
        double twist = angle + 1.86 * t + .34 * t * t;
        double reach = .86 * volume + Math.pow(t, 1.37) * length;
        return center.add(radial(side, up, twist).scale(reach))
                .add(axis.scale(volume * (Math.sin(angle * 1.4 + t * 2.4) * t - .68 * t * t)));
    }

    private static double ribbonWidth(double t, double volume) {
        return volume * (.038 + .13 * Math.sin(Math.PI * t)) * (1 - t * t);
    }

    private static int inkFade(double t, double progress) {
        int hue = t < .42 ? RED : INK_RED;
        return color(hue, (.54 + .42 * progress) * Math.pow(1 - t, .48));
    }

    private static void orb(SpellSurfaces.Writer out, Vec3 center, Vec3 axis, Vec3 side, Vec3 up, double radius) {
        Vec3 eye = center.normalize().scale(-1);
        for (int j = 0; j < 14; j++) {
            double a = Math.PI * j / 14, b = Math.PI * (j + 1) / 14;
            for (int k = 0; k < RING; k++) {
                double angle = k * Math.TAU / RING, next = (k + 1) * Math.TAU / RING;
                sphereQuad(out, center, axis, side, up, radius, a, b, angle, next, color(WHITE, 1));
                sphereHalo(out, center, axis, side, up, eye, radius * 1.24, a, b, angle, next);
            }
        }
    }

    private static void sphereHalo(SpellSurfaces.Writer out, Vec3 center, Vec3 axis, Vec3 side, Vec3 up,
                                   Vec3 eye, double radius, double a, double b, double angle, double next) {
        Vec3 radial = radial(side, up, angle), other = radial(side, up, next);
        haloPoint(out, center, eye, spherePoint(center, axis, radial, radius, a), radius);
        haloPoint(out, center, eye, spherePoint(center, axis, other, radius, a), radius);
        haloPoint(out, center, eye, spherePoint(center, axis, other, radius, b), radius);
        haloPoint(out, center, eye, spherePoint(center, axis, radial, radius, b), radius);
    }

    private static void haloPoint(SpellSurfaces.Writer out, Vec3 center, Vec3 eye, Vec3 point, double radius) {
        double edge = 1 - Math.abs(point.subtract(center).dot(eye)) / radius;
        out.vertex(point, color(RED, .56 * Math.pow(Math.clamp(edge, 0, 1), 3)));
    }

    private static void sphereQuad(SpellSurfaces.Writer out, Vec3 center, Vec3 axis, Vec3 side, Vec3 up,
                                   double radius, double a, double b, double angle, double next, int tint) {
        Vec3 radial = radial(side, up, angle), other = radial(side, up, next);
        out.vertex(spherePoint(center, axis, radial, radius, a), tint);
        out.vertex(spherePoint(center, axis, other, radius, a), tint);
        out.vertex(spherePoint(center, axis, other, radius, b), tint);
        out.vertex(spherePoint(center, axis, radial, radius, b), tint);
    }

    private static Vec3 spherePoint(Vec3 center, Vec3 axis, Vec3 radial, double radius, double angle) {
        return center.add(axis.scale(radius * Math.cos(angle))).add(radial.scale(radius * Math.sin(angle)));
    }

    static void beam(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 from,Vec3 to,Vec3 forward,Vec3 side,Vec3 up,float time,float signedWidth){
        beam(out,visual,from,to,forward,side,up,time,signedWidth,false);
    }
    static void beam(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 from,Vec3 to,Vec3 forward,Vec3 side,Vec3 up,float time,float signedWidth,boolean emissionOnly){
        if((visual.origin()==MagicNetwork.VisualOrigin.CERO_OSCURAS||visual.origin()==MagicNetwork.VisualOrigin.HORN_CERO)){
            VeilFxNativeDraw.draw(out,visual,from,side,up,forward,time,new Renderer[]{NATIVE_VASTO_BEAM_CORE,NATIVE_VASTO_BEAM_SHELL,NATIVE_VASTO_BEAM_RINGS},mask->oscurasBeam(out,from,to,forward,side,up,time,Math.abs(signedWidth),mask,emissionOnly));return;
        }
        VeilFxNativeDraw.draw(out,visual,from,side,up,forward,time,new Renderer[]{NATIVE_VASTO_BEAM_CORE,NATIVE_VASTO_BEAM_SHELL,NATIVE_VASTO_BEAM_RINGS},mask->beam(out,from,to,forward,side,up,time,signedWidth,emissionOnly?mask&5:mask));
    }
    private static void beam(SpellSurfaces.Writer out, Vec3 from, Vec3 to, Vec3 forward, Vec3 side, Vec3 up,
                     float time, float signedWidth,int mask) {
        boolean partial = signedWidth < 0;
        double reach = smooth((time + 1.5) / (partial ? 3.4 : 5.3));
        double rear = smooth((time - (partial ? 5 : 9)) / (partial ? 13 : 21));
        if (rear >= reach) return;
        double span = from.distanceTo(to);
        if (span < .04) return;
        double power = partial ? .74 * Math.abs(signedWidth) : .72 * signedWidth;
        double collapse = 1 - .79 * smooth((time - (partial ? 5 : 10)) / (partial ? 12 : 22));
        double alpha = 1 - smooth((time - (partial ? 9 : 16)) / (partial ? 11 : 18));
        Vec3 start = from.lerp(to, rear), end = from.lerp(to, reach);
        double tube = Math.min(power * collapse, Math.max(.065, span * .46));
        int sections = partial ? 16 : 28;
        for (int j = 0; (mask&3)!=0&&j < sections; j++) {
            double a = j / (double) sections, b = (j + 1d) / sections;
            Vec3 p = start.lerp(end, a), q = start.lerp(end, b);
            double ra = envelope(a) * tube, rb = envelope(b) * tube;
            for (int k = 0; k < RING; k++) {
                double theta = k * Math.TAU / RING, next = (k + 1) * Math.TAU / RING;
                Vec3 d = radial(side, up, theta), e = radial(side, up, next);
                if((mask&1)!=0){out.pickPrimitive(NATIVE_VASTO_BEAM_CORE);shell(out, p, q, d, e, ra * .71, rb * .71, color(WHITE, alpha));}
                double surge = .98 + .10 * Math.sin(time * .88 - a * 19 + theta * 3) + .06 * Math.sin(theta * 7);
                if((mask&2)!=0){out.pickPrimitive(NATIVE_VASTO_BEAM_SHELL);shell(out,p,q,d,e,ra*surge,rb*surge,color(0x260619,alpha*.68));
                    shell(out,p,q,d,e,ra*(surge+.045),rb*(surge+.045),color(RED,alpha*.23));}
                if ((mask&2)!=0&&(k + (int) (time * .29 - a * 11)) % 6 == 0) {
                    shell(out, p, q, d, e, ra * (surge + .033), rb * (surge + .029), color(HOT, alpha * .36));
                }
            }
        }
        if((mask&2)!=0){
            out.pickPrimitive(NATIVE_VASTO_BEAM_SHELL);
            int streams=partial?3:5;
            for(int i=0;i<streams;i++){
                Vec3 previous=null;
                for(int j=0;j<=sections*2;j++){
                    double t=j/(sections*2d),angle=t*Math.TAU*2.7-time*.36+i*Math.TAU/streams;
                    Vec3 radial=radial(side,up,angle);
                    Vec3 point=start.lerp(end,t).add(radial.scale(tube*envelope(t)*1.12));
                    if(previous!=null){
                        double w=tube*(.025+.025*Math.sin(Math.PI*t));
                        strand(out,previous,point,radial,w*2,w*1.8,color(INK_RED,alpha*.85),color(INK_RED,alpha*.72));
                        strand(out,previous,point,radial,w,w*.65,color(HOT,alpha*.86),color(RED,alpha*.8));
                    }
                    previous=point;
                }
            }
        }
        out.pickPrimitive(NATIVE_VASTO_BEAM_RINGS);
        for (int i = 0; (mask&4)!=0&&i < (partial ? 2 : 4); i++) {
            double phase = (i * .29 + time * .12) % 1;
            if (phase > reach || phase < rear) continue;
            Vec3 at = from.lerp(to, phase);
            double radius = tube * (1.53 + i % 2 * .31);
            for (int k = 0; k < RING; k++) {
                double a = k * Math.TAU / RING, b = (k + 1) * Math.TAU / RING;
                Vec3 d = radial(side, up, a), e = radial(side, up, b);
                Vec3 p = at.add(d.scale(radius)), q = at.add(e.scale(radius));
                double width = radius * .055;
                strand(out, p, q, forward, width, width, color(HOT, alpha * .47), color(RED, alpha * .46));
            }
        }
    }

    static void pointBlank(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 from,Vec3 to,
                           Vec3 forward,Vec3 side,Vec3 up,float time,boolean emissionOnly){
        boolean supreme=visual.origin()==MagicNetwork.VisualOrigin.POINT_BLANK_SUPREME;
        boolean primal=supreme||visual.origin()==MagicNetwork.VisualOrigin.POINT_BLANK_REBIRTH;
        VeilFxNativeDraw.draw(out,visual,from,side,up,forward,time,
                new Renderer[]{NATIVE_VASTO_BEAM_CORE,NATIVE_VASTO_BEAM_SHELL,NATIVE_VASTO_BEAM_RINGS},mask->{
            if(emissionOnly)mask &= 5;
            double reach=smooth((time+1)/3.0),rear=smooth((time-3)/9.0);
            double alpha=1-smooth((time-5)/9.0);
            if(rear>=reach||from.distanceToSqr(to)<.001||alpha<=0)return;
            Vec3 start=from.lerp(to,rear),end=from.lerp(to,reach);
            double radius=(supreme?.46:primal?.34:.24)*(1-.65*smooth((time-4)/9));
            for(int j=0;j<12&&(mask&3)!=0;j++){
                double a=j/12d,b=(j+1)/12d;
                Vec3 p=start.lerp(end,a),q=start.lerp(end,b);
                double ra=radius*envelope(a),rb=radius*envelope(b);
                for(int k=0;k<RING;k++){
                    double angle=k*Math.TAU/RING,next=(k+1)*Math.TAU/RING;
                    Vec3 d=radial(side,up,angle),e=radial(side,up,next);
                    if((mask&1)!=0){out.pickPrimitive(NATIVE_VASTO_BEAM_CORE);shell(out,p,q,d,e,ra*.58,rb*.58,color(supreme?HOT:WHITE,alpha));}
                    if((mask&2)!=0){out.pickPrimitive(NATIVE_VASTO_BEAM_SHELL);
                        double corrugation=supreme?1+.13*Math.cos(angle*4+time*.8-j*.5):1;
                        shell(out,p,q,d,e,ra*corrugation,rb*corrugation,color(0x240619,alpha*.83));
                        if((j+k)%4==0)shell(out,p,q,d,e,ra*1.09,rb*1.09,color(HOT,alpha*.72));
                    }
                }
            }
            if((mask&4)!=0){
                out.pickPrimitive(NATIVE_VASTO_BEAM_RINGS);
                for(int i=0;i<(supreme?6:primal?4:2);i++){
                    double t=(i*.24+time*.12)%1;
                    Vec3 center=start.lerp(end,t);
                    double r=radius*(supreme?1.4+1.25*t:1.2+.8*t);
                    for(int k=0;k<RING;k++){
                        Vec3 a=center.add(radial(side,up,k*Math.TAU/RING).scale(r));
                        Vec3 b=center.add(radial(side,up,(k+1)*Math.TAU/RING).scale(r));
                        strand(out,a,b,forward,r*.075,r*.075,color(HOT,alpha*.73),color(RED,alpha*.6));
                    }
                }
            }
        });
    }

    /** Horn-only charge: expanding dark core, moving helical surface currents,
     * inward compression streams and orbiting sparks. Continuous age drives the
     * geometry independently of refreshed server progress samples. */
    private static void hornCharge(SpellSurfaces.Writer out,Vec3 at,Vec3 axis,Vec3 side,Vec3 up,float age,float signed,int mask,boolean emission){
        double progress=smooth(Math.abs(signed));
        double radius=(.075+.41*progress)*(1+.065*Math.sin(age*.87)+.035*Math.sin(age*1.73));
        if((mask&1)!=0){
            out.pickPrimitive(NATIVE_VASTO_ORB);
            for(int i=0;i<16;i++)for(int j=0;j<36;j++){
                double a=i*Math.PI/16,b=(i+1)*Math.PI/16,u=j*Math.TAU/36,v=(j+1)*Math.TAU/36;
                if(!emission)sphereQuad(out,at,axis,side,up,radius*.92,a,b,u,v,color(0x09030c,.98));
                double phase=u*3+a*5-age*.60+.46*Math.sin(a*7+age*.25);
                double alpha=Math.pow(.5+.5*Math.sin(phase),4);
                if(alpha>.07){
                    double r=radius*(1.025+.055*Math.sin(phase+age*.33));
                    Vec3 p=spherePoint(at,axis,radial(side,up,u),r,a),q=spherePoint(at,axis,radial(side,up,v),r,a),
                         t=spherePoint(at,axis,radial(side,up,v),r,b),w=spherePoint(at,axis,radial(side,up,u),r,b);
                    int tint=color(alpha>.73?HOT:RED,alpha*(.35+.64*progress));
                    float tex=(float)(age*.055+j/36d);
                    out.vertex(p,tint,tex,i/16f);out.vertex(q,tint,tex+1/36f,i/16f);
                    out.vertex(t,tint,tex+1/36f,(i+1)/16f);out.vertex(w,tint,tex,(i+1)/16f);
                }
            }
        }
        if((mask&2)!=0){
            out.pickPrimitive(NATIVE_VASTO_INTAKE);
            for(int stream=0;stream<10;stream++){
                double phase=(age*.095+stream*.618034)%1,theta=stream*2.399963+age*.29;
                for(int j=0;j<14;j++){
                    double a=j/14d,b=(j+1)/14d;
                    Vec3 p=hornIntake(at,axis,side,up,theta,phase,a,radius),q=hornIntake(at,axis,side,up,theta,phase,b,radius);
                    double fade=Math.sin(Math.PI*a),next=Math.sin(Math.PI*b);
                    strand(out,p,q,axis,radius*(emission?.025:.065)*fade,radius*(emission?.025:.065)*next,
                        color(emission?HOT:INK_RED,fade*(.20+.65*progress)),color(emission?RED:INK_RED,next*(.20+.65*progress)));
                }
            }
        }
        if((mask&4)!=0){
            out.pickPrimitive(NATIVE_VASTO_SPARKS);
            for(int orbit=0;orbit<3;orbit++)for(int j=0;j<32;j++){
                double a=j*Math.TAU/32+age*(orbit%2==0?.25:-.29)+orbit,b=a+Math.TAU/32;
                double gate=Math.pow(.5+.5*Math.sin(a*2-age*.35+orbit),3);
                if(gate<.07)continue;
                double r=radius*(1.17+orbit*.20);
                Vec3 p=at.add(radial(side,up,a).scale(r)).add(axis.scale(r*.57*Math.sin(a+orbit*1.4)));
                Vec3 q=at.add(radial(side,up,b).scale(r)).add(axis.scale(r*.57*Math.sin(b+orbit*1.4)));
                strand(out,p,q,axis,radius*.025,radius*.021,color(HOT,gate*(.4+.5*progress)),color(RED,gate*.57));
            }
        }
    }
    private static Vec3 hornIntake(Vec3 at,Vec3 axis,Vec3 side,Vec3 up,double theta,double phase,double t,double radius){
        double angle=theta+2.6*t+phase*1.7,reach=radius*(1+2.4*(1-t)*(1-.52*phase));
        return at.add(radial(side,up,angle).scale(reach)).add(axis.scale(radius*(1-t)*Math.sin(theta+phase*2)*1.6));
    }

    /** Supreme Cero uses an occluding dark nucleus and luminous boundary, never an emissive black core. */
    private static void oscurasCharge(SpellSurfaces.Writer out,Vec3 at,Vec3 axis,Vec3 side,Vec3 up,float age,float signed,int mask,boolean emission){
        double progress=smooth(Math.abs(signed)),r=.12+.51*progress;
        if((mask&1)!=0){
            out.pickPrimitive(NATIVE_VASTO_ORB);
            for(int i=0;i<12;i++)for(int j=0;j<32;j++){
                double a=i*Math.PI/12,b=(i+1)*Math.PI/12,u=j*Math.TAU/32,v=(j+1)*Math.TAU/32;
                if(!emission)sphereQuad(out,at,axis,side,up,r,a,b,u,v,color(0x08030b,.98));
                if((i+j)%5<2)sphereQuad(out,at,axis,side,up,r*1.035,a,b,u,v,color(RED,.72+.22*progress));
            }
        }
        if((mask&2)!=0&&!emission){
            out.pickPrimitive(NATIVE_VASTO_INTAKE);
            for(int stream=0;stream<12;stream++){
                double theta=stream*Math.TAU/12-age*.19;
                for(int j=0;j<18;j++){
                    double a=j/18d,b=(j+1)/18d;
                    strand(out,gather(at,axis,side,up,theta,r*2.5,r,a),gather(at,axis,side,up,theta,r*2.5,r,b),radial(side,up,theta+a*1.8),ribbonWidth(a,r),ribbonWidth(b,r),inkFade(a,progress),inkFade(b,progress));
                }
            }
        }
        if((mask&4)!=0){
            out.pickPrimitive(NATIVE_VASTO_SPARKS);
            for(int i=0;i<3;i++)for(int j=0;j<32;j++){
                double a=j*Math.TAU/32+age*.16+i,b=(j+1)*Math.TAU/32+age*.16+i;
                double radius=r*(1.2+i*.31);
                Vec3 p=at.add(radial(side,up,a).scale(radius)).add(axis.scale(r*.36*Math.sin(a*2+i)));
                Vec3 q=at.add(radial(side,up,b).scale(radius)).add(axis.scale(r*.36*Math.sin(b*2+i)));
                strand(out,p,q,axis,r*.025,r*.025,color(HOT,.55*progress),color(RED,.42*progress));
            }
        }
    }
    private static void oscurasBeam(SpellSurfaces.Writer out,Vec3 from,Vec3 to,Vec3 axis,Vec3 side,Vec3 up,float age,double radius,int mask,boolean emission){
        double reach=smooth((age+1)/3.5),rear=smooth((age-6)/13.0),alpha=1-smooth((age-8)/12.0);
        if(reach<=rear||alpha<=0||from.distanceToSqr(to)<.001)return;
        Vec3 start=from.lerp(to,rear),end=from.lerp(to,reach);
        double r=Math.min(radius,from.distanceTo(to)*.42)*(1-.66*smooth((age-5)/14));
        int sections=24,sides=32;
        for(int j=0;j<sections&&(mask&3)!=0;j++){
            double a=j/(double)sections,b=(j+1)/(double)sections;
            Vec3 p=start.lerp(end,a),q=start.lerp(end,b);
            double ra=r*envelope(a),rb=r*envelope(b);
            for(int k=0;k<sides;k++){
                double theta=k*Math.TAU/sides,next=(k+1)*Math.TAU/sides;
                Vec3 d=radial(side,up,theta),e=radial(side,up,next);
                if((mask&1)!=0&&!emission){out.pickPrimitive(NATIVE_VASTO_BEAM_CORE);shell(out,p,q,d,e,ra*.88,rb*.88,color(0x09040d,alpha*.99));}
                if((mask&2)!=0){
                    out.pickPrimitive(NATIVE_VASTO_BEAM_SHELL);
                    double wave=1+.10*Math.sin(theta*5-a*27+age*.53);
                    if(!emission)shell(out,p,q,d,e,ra*wave,rb*wave,color(INK_RED,alpha*.60));
                    if((j+2*k)%7<3)shell(out,p,q,d,e,ra*(wave+.045),rb*(wave+.045),color(RED,alpha*.87));
                }
            }
        }
        if((mask&4)!=0){
            out.pickPrimitive(NATIVE_VASTO_BEAM_RINGS);
            for(int i=0;i<5;i++){
                double t=(i*.21+age*.085)%1;
                Vec3 at=start.lerp(end,t);double ring=r*(1.22+.4*t);
                for(int k=0;k<sides;k++){
                    double a=k*Math.TAU/sides,b=(k+1)*Math.TAU/sides;
                    Vec3 p=at.add(radial(side,up,a).scale(ring)).add(axis.scale(r*.21*Math.sin(a*3)));
                    Vec3 q=at.add(radial(side,up,b).scale(ring)).add(axis.scale(r*.21*Math.sin(b*3)));
                    strand(out,p,q,axis,r*.027,r*.027,color(HOT,alpha*.65),color(RED,alpha*.52));
                }
            }
        }
    }

    private static double envelope(double t) {
        return Math.min(1, .42 + t * 1.75) * Math.sqrt(Math.clamp((1 - t) / .13, 0, 1));
    }

    static void pressure(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 from,Vec3 to,Vec3 forward,Vec3 side,float time,float fade,float scale){
        VeilFxNativeDraw.draw(out,visual,from,side,forward.cross(side).normalize(),forward,time,new Renderer[]{NATIVE_VASTO_PRESSURE},mask->{out.pickPrimitive(NATIVE_VASTO_PRESSURE);pressure(out,from,to,forward,side,time,fade,scale);});
    }
    private static void pressure(SpellSurfaces.Writer out, Vec3 from, Vec3 to, Vec3 forward, Vec3 side,
                         float time, float fade, float scale) {
        double front = smooth((time + 1) / 12);
        double back = smooth((time - 6) / 18);
        if (back >= front) return;
        for (int puff = 0; puff < 5; puff++) {
            double t = puff / 5.0;
            Vec3 crest = from.lerp(to, back + (front - back) * (1 - .62 * t))
                    .add(side.scale(Math.sin(puff * 2.76 + time * .14) * scale * (.38 + .56 * t)));
            double opening = scale * (.36 + .28 * t + time * .036);
            double alpha = fade * (.55 - .30 * t);
            for (int step = 0; step < 14; step++) {
                double a = step / 14.0, b = (step + 1) / 14.0;
                Vec3 p = smoke(crest, forward, side, opening, time, puff, a);
                Vec3 q = smoke(crest, forward, side, opening, time, puff, b);
                double width = opening * (.17 + .28 * Math.sin(Math.PI * a));
                out.vertex(p.subtract(Y.scale(width * .54)), color(0x8d8581, 0));
                out.vertex(q.subtract(Y.scale(width * .54)), color(0xc9c3be, 0));
                out.vertex(q.add(Y.scale(width)), color(0xefe7db, alpha * Math.sin(Math.PI * b)));
                out.vertex(p.add(Y.scale(width)), color(0xf9f6ed, alpha * Math.sin(Math.PI * a)));
                strand(out, p, q, forward, width * .44, width * .44,
                        color(0xf0e9e0, alpha * Math.sin(Math.PI * a)), color(0xc9c3be, alpha * Math.sin(Math.PI * b)));
            }
        }
    }

    private static Vec3 smoke(Vec3 at, Vec3 forward, Vec3 side, double scale, float time, int seed, double t) {
        double curve = Math.sin(Math.PI * t);
        return at.add(side.scale(scale * (t * 2 - 1))).subtract(forward.scale(scale * (.46 - .45 * curve)))
                .add(0, scale * curve * (.52 + .13 * Math.sin(t * 25 - time * .42 + seed)), 0);
    }

    private static void shell(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 side, Vec3 other,
                              double ra, double rb, int tint) {
        out.vertex(a.add(side.scale(ra)), tint);
        out.vertex(a.add(other.scale(ra)), tint);
        out.vertex(b.add(other.scale(rb)), tint);
        out.vertex(b.add(side.scale(rb)), tint);
    }

    private static void strand(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 side, double w, double v, int ca, int cb) {
        out.vertex(a.subtract(side.scale(w)), ca);
        out.vertex(a.add(side.scale(w)), ca & 0xffffff);
        out.vertex(b.add(side.scale(v)), cb & 0xffffff);
        out.vertex(b.subtract(side.scale(v)), cb);
    }

    private static Vec3 radial(Vec3 side, Vec3 up, double angle) {
        return side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
    }

    private static double smooth(double t) {
        t = Math.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static int color(int rgb, double alpha) {
        return (int) (255 * Math.clamp(alpha, 0, 1)) << 24 | rgb;
    }
}

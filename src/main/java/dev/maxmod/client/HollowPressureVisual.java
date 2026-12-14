package dev.maxmod.client;

import dev.maxmod.HollowReiatsu.Beat;
import dev.maxmod.MagicNetwork;
import net.minecraft.world.phys.Vec3;
import static dev.maxmod.client.veilfx.VeilFxGraph.Renderer.*;

final class HollowPressureVisual {
    private static final Vec3 Y = new Vec3(0, 1, 0);

    private HollowPressureVisual() {}

    static void aura(SpellSurfaces.Writer out, MagicNetwork.Visual visual, Vec3 at, Vec3 end, float age, float opacity) {
        aura(out, visual, at, end, age, opacity, false);
    }

    static void aura(SpellSurfaces.Writer out, MagicNetwork.Visual visual, Vec3 at, Vec3 end, float age,
                     float opacity, boolean emissionOnly) {
        Vec3 side = new Vec3(1, 0, 0), back = new Vec3(0, 0, 1);
        VeilFxNativeDraw.draw(out, visual, at, side, Y, back, age,
                new dev.maxmod.client.veilfx.VeilFxGraph.Renderer[]{NATIVE_VASTO_INK, NATIVE_VASTO_FLOW}, mask -> {
            for (int layer = 0; layer < 2; layer++) {
                if ((mask & 1 << layer) == 0) continue;
                boolean luminous = layer == 1;
                if (emissionOnly && !luminous) continue;
                out.pickPrimitive(luminous ? NATIVE_VASTO_FLOW : NATIVE_VASTO_INK);
                double height = Math.clamp(end.y - at.y, .3, 5);
                boolean masked = visual.scale() < 0;
                int rank = Math.clamp(Math.round(-visual.scale()), 1, 5);
                boolean supreme=visual.scale()>=2;
                boolean convergence=visual.scale()==3;
                if(convergence){supremeConvergence(out,at,height,age,opacity,luminous);continue;}
                int tongues = masked ? 3 + rank : supreme?15:9;
                for (int tongue = 0; tongue < tongues; tongue++) {
                    double angle = tongue * 2.399963 + age * (supreme?-.045:.08 + tongue % 3 * .013);
                    Vec3 radial = side.scale(Math.cos(angle)).add(back.scale(Math.sin(angle)));
                    Vec3 tangent = Y.cross(radial);
                    double drift = .15 * Math.sin(age * .19 + tongue);
                    Vec3 root = at.add(radial.scale((supreme?.66:.41) + tongue % 3 * .11)).add(0, .14 + (tongue % 3) * .19, 0);
                    double length = height * (.43 + .21 * Math.sin(age*.16 + tongue*1.47));
                    double width = (luminous ? .024 : .115) * (1 + tongue % 3 * .15);
                    if (masked) {
                        length *= .35 + rank * .07;
                        width *= .65;
                    }
                    if(supreme)length*=1.22;
                    Vec3 middle = root.add(radial.scale((convergence?-.32:.38) + drift)).add(tangent.scale(.15 + drift)).add(0,length*.57,0);
                    Vec3 tip = middle.add(radial.scale(convergence?-.22:.15)).add(tangent.scale(drift+.17)).add(0,length*.50,0);
                    int base = rgba(luminous ? 0xbb123b : 0x0f0613, opacity*(luminous ? .45 : .76));
                    int flare = rgba(luminous ? 0xf95b78 : 0x24091d, opacity*(luminous ? .69 : .58));
                    int vanish = luminous ? 0xf95b78 : 0x140617;
                    out.vertex(root.subtract(tangent.scale(width)),base,0,0);
                    out.vertex(root.add(tangent.scale(width)),base,1,0);
                    out.vertex(middle.add(tangent.scale(width*.64)),flare,1,.53f);
                    out.vertex(middle.subtract(tangent.scale(width*.64)),flare,0,.53f);
                    out.vertex(middle.subtract(tangent.scale(width*.64)),flare,0,.53f);
                    out.vertex(middle.add(tangent.scale(width*.64)),flare,1,.53f);
                    out.vertex(tip,vanish,1,1);
                    out.vertex(tip,vanish,0,1);
                }
                if(supreme){
                    for(int ring=0;ring<3;ring++){
                        double progress=(age*.045+ring/3d)%1,radius=convergence?2.5-1.9*progress:.75+2.4*progress;
                        int tint=rgba(luminous?0xff4569:0x160512,opacity*(float)(1-progress)*(luminous?.52f:.63f));
                        double width=luminous?.018:.10;
                        for(int i=0;i<48;i++){
                            double a=i*Math.TAU/48,b=(i+1)*Math.TAU/48;
                            Vec3 ra=new Vec3(Math.cos(a),0,Math.sin(a)),rb=new Vec3(Math.cos(b),0,Math.sin(b));
                            Vec3 center=at.add(0,.045+ring*.038,0);
                            out.vertex(center.add(ra.scale(radius-width)),tint,0,0);out.vertex(center.add(rb.scale(radius-width)),tint,1,0);
                            out.vertex(center.add(rb.scale(radius+width)),tint,1,1);out.vertex(center.add(ra.scale(radius+width)),tint,0,1);
                        }
                    }
                }
            }
        });
    }

    private static void supremeConvergence(SpellSurfaces.Writer out,Vec3 at,double height,float age,float opacity,boolean luminous){
        double gather=dev.maxmod.HollowAnatomy.reveal(age,0,58),open=dev.maxmod.HollowAnatomy.reveal(age,78,100);
        double visible=dev.maxmod.HollowAnatomy.reveal(age,0,14)*(1-.60*open)*opacity;
        int edge=rgba(luminous?0xff789d:0x18071c,visible*(luminous?.86:.75));
        int inner=rgba(luminous?0x99113f:0x480d34,visible*.30);
        for(int strand=0;strand<9;strand++){
            double theta=strand*Math.TAU/9-age*.032;
            for(int i=0;i<24;i++){
                double a=i/24d,b=(i+1)/24d;
                Vec3 p=convergencePoint(at,height,theta,a,gather,open),q=convergencePoint(at,height,theta,b,gather,open);
                Vec3 sa=new Vec3(Math.cos(theta+a*3),0,Math.sin(theta+a*3)),sb=new Vec3(Math.cos(theta+b*3),0,Math.sin(theta+b*3));
                double w=(luminous?.029:.17)*(.4+.6*Math.sin(a*Math.PI));
                out.vertex(p,edge,0,(float)a);out.vertex(q,edge,0,(float)b);
                out.vertex(q.add(sb.scale(w)),inner,1,(float)b);out.vertex(p.add(sa.scale(w)),inner,1,(float)a);
            }
        }
        for(int ring=0;ring<3;ring++){
            double r=2.9-1.95*gather+open*2.2+ring*.26;
            double y=.05+ring*.15;
            for(int i=0;i<48;i++){
                double a=i*Math.TAU/48+age*.025,b=a+Math.TAU/48;
                Vec3 p=new Vec3(Math.cos(a),0,Math.sin(a)),q=new Vec3(Math.cos(b),0,Math.sin(b));
                double w=luminous?.025:.12;
                Vec3 base=at.add(0,y,0);
                out.vertex(base.add(p.scale(r)),edge,0,0);out.vertex(base.add(q.scale(r)),edge,1,0);
                out.vertex(base.add(q.scale(r-w)),inner,1,1);out.vertex(base.add(p.scale(r-w)),inner,0,1);
            }
        }
    }
    private static Vec3 convergencePoint(Vec3 at,double height,double theta,double t,double gather,double open){
        double turn=theta+t*3,r=(2.3-1.48*gather)*(1-.78*t)+open*(.2+1.2*t);
        return at.add(Math.cos(turn)*r,height*(.06+.96*t)+open*.55*t,Math.sin(turn)*r);
    }

    static void draw(SpellSurfaces.Writer out, MagicNetwork.Visual visual, Vec3 at, Vec3 end, float age, float opacity) {
        draw(out, visual, at, end, age, opacity, false);
    }

    static void draw(SpellSurfaces.Writer out, MagicNetwork.Visual visual, Vec3 at, Vec3 end, float age,
                     float opacity, boolean emissionOnly) {
        Vec3 axis = end.subtract(at).normalize();
        if (axis.lengthSqr() == 0) axis = new Vec3(0, 0, 1);
        Vec3 side = Y.cross(axis).normalize();
        if (side.lengthSqr() < .001) side = new Vec3(1, 0, 0);
        Vec3 up = axis.cross(side).normalize();
        Vec3 facing = axis;
        Vec3 right = side;
        VeilFxNativeDraw.draw(out, visual, at, right, up, facing, age,
                new dev.maxmod.client.veilfx.VeilFxGraph.Renderer[]{NATIVE_VASTO_INK, NATIVE_VASTO_FLOW}, mask -> {
            out.pickPrimitive(NATIVE_VASTO_INK);
            if ((mask & 1) != 0 && !emissionOnly) mesh(out, visual, at, end, facing, right, up, age, opacity, false);
            out.pickPrimitive(NATIVE_VASTO_FLOW);
            if ((mask & 2) != 0) mesh(out, visual, at, end, facing, right, up, age, opacity, true);
        });
    }

    private static void mesh(SpellSurfaces.Writer out, MagicNetwork.Visual visual, Vec3 at, Vec3 end,
                             Vec3 axis, Vec3 side, Vec3 up, float age, float opacity, boolean luminous) {
        boolean melee = visual.effect() == MagicNetwork.Effect.HOLLOW_MELEE;
        float t = Math.clamp(age / (melee ? 16 : 22), 0, 1);
        double fade = opacity * Math.sin(Math.PI * Math.pow(t, .66));
        if (fade < .015) return;
        Beat beat = melee ? Beat.FINISHER : Beat.byId(Math.round(visual.scale()));
        if (beat == null) return;
        if(beat==Beat.BALA_STORM_RIGHT||beat==Beat.BALA_STORM_LEFT){techniqueBurst(out,Beat.BALA_STORM_MUZZLE,at,axis,side,up,t,fade,luminous);return;}
        if(beat==Beat.ABSOLUTE_DEFLECT){negacion(out,at,axis,side,up,t,fade,luminous);return;}
        if(beat.id>=Beat.INSTINCT_MELEE_STEP.id&&beat.id<=Beat.INSTINCT_MELEE_CAST.id){instinct(out,beat,at,end,axis,side,up,t,fade,luminous);return;}
        if(beat.id>=Beat.ABSOLUTE_IDLE.id&&beat.id<=Beat.ABSOLUTE_RISE.id){absolute(out,beat,at,end,axis,side,up,t,fade,luminous);return;}
        boolean scan = beat == Beat.PESQUISA || beat == Beat.PESQUISA_INCOMPLETE || beat == Beat.PESQUISA_PRIMAL || beat==Beat.SPIRITUAL_PERCEPTION;
        if (scan) {
            scanShell(out, at, at.distanceTo(end), beat, t, fade, luminous);
            return;
        }
        if (beat.id >= Beat.BALA_INCOMPLETE_MUZZLE.id && beat.id <= Beat.POINT_BLANK_PRIMAL.id || beat==Beat.BALA_STORM_MUZZLE || beat==Beat.BALA_STORM_CONTACT || beat==Beat.OSCURAS_IMPACT||beat==Beat.GRAN_SUPREME_CONTACT||beat==Beat.POINT_BLANK_SUPREME) {
            techniqueBurst(out, beat, at, axis, side, up, t, fade, luminous);
            return;
        }
        boolean armor = beat == Beat.HIERRO_INCOMPLETE_FORM || beat == Beat.HIERRO_PRIMAL_FORM || beat==Beat.ABSOLUTE_HIERRO_FORM;
        boolean floor = beat == Beat.ENTRY || beat == Beat.LANDING || beat == Beat.CAJA_RETURN || beat==Beat.CAJA_SUPREME_RETURN;
        boolean guard = beat == Beat.GUARD || beat == Beat.POINT_BLANK
                || beat == Beat.HIERRO_INCOMPLETE_HIT || beat == Beat.HIERRO_PRIMAL_HIT || beat==Beat.ABSOLUTE_HIERRO_HIT || beat==Beat.ABSOLUTE_DEFLECT;
        boolean blink = beat == Beat.SONIDO;
        boolean fan = beat == Beat.FINISHER || guard;
        double extent = switch (beat) {
            case MASK_CAST -> .67;
            case ENTRY -> 3.45;
            case FINISHER -> melee ? 1.38 : 2.65;
            case SONIDO, LANDING -> 2.44;
            case GUARD -> 1.03;
            case CERO -> 1.49;
            case GRAN_REY -> 3.07;
            case BALA_MUZZLE -> .47;
            case BALA_CONTACT -> .80;
            case PESQUISA -> 3.5;
            case PESQUISA_INCOMPLETE -> 4.6;
            case PESQUISA_PRIMAL -> 5.4;
            case CAJA_RETURN -> 1.14;
            case CAJA_SUPREME_RETURN -> 2.15;
            case POINT_BLANK -> 1.28;
            case CERO_CONTACT -> 1.09;
            case GRAN_CONTACT -> 2.41;
            case HIERRO_INCOMPLETE_FORM -> .92;
            case HIERRO_PRIMAL_FORM -> 1.22;
            case HIERRO_INCOMPLETE_HIT -> 1.42;
            case HIERRO_PRIMAL_HIT -> 1.87;
            case ABSOLUTE_HIERRO_FORM -> 1.35;case ABSOLUTE_HIERRO_HIT -> 2.1;case ABSOLUTE_DEFLECT -> .78;
            default -> throw new IllegalArgumentException("Unhandled pressure beat " + beat);
        };
        double radius = extent * (.17 + .83 * Math.pow(t, .68));
        Vec3 right = floor || armor ? new Vec3(1, 0, 0) : side;
        Vec3 vertical = floor || armor ? new Vec3(0, 0, 1) : up;
        double swing = Math.abs(visual.scale()) % 4 == 2 ? -1 : 1;
        double sweep = fan ? (guard ? 2.35 : 3.80) : Math.TAU;
        int seams = fan ? 16 : 22;
        int rings = beat == Beat.PESQUISA ? 1 : floor || blink || beat == Beat.GRAN_REY ? 3 : 2;
        int glint = switch (beat) {
            case PESQUISA -> 0x72d4ed;
            case PESQUISA_INCOMPLETE -> 0x9c7bf7;
            case PESQUISA_PRIMAL -> 0xe956b0;
            case CAJA_RETURN -> 0x8764d8;
            case CAJA_SUPREME_RETURN -> 0xff7198;
            case BALA_MUZZLE, BALA_CONTACT -> 0xff9654;
            case GRAN_CONTACT -> 0xf7c1ee;
            case HIERRO_INCOMPLETE_FORM, HIERRO_INCOMPLETE_HIT -> 0xfca1ac;
            case HIERRO_PRIMAL_FORM, HIERRO_PRIMAL_HIT -> 0xff456d;
            default -> 0xf93556;
        };
        for (int ring = 0; ring < rings; ring++) {
            double shell = radius * (1 - ring * .21);
            Vec3 center = armor ? at.add(0, -.38 + ring * .42, 0)
                    : floor ? at.add(0, .08 + ring * .14, 0)
                    : blink ? at.lerp(end, Math.min(1, t * 1.2 + ring * .18))
                    : at.add(axis.scale((fan ? .62 : .27) + (beat == Beat.CERO ? .59 : 1.28) * t + ring * .19));
            for (int n = 0; n < seams; n++) {
                if (ring != 0 && (n + ring) % 7 == 2) continue;
                double a = -sweep * .5 + sweep * n / seams, b = a + sweep / seams;
                if (melee) { a *= swing; b *= swing; }
                a += (melee ? -.25 : .08) + ring * .14; b += (melee ? -.25 : .08) + ring * .14;
                double swell = .15 + .11 * Math.sin(a * 5 + ring + t * 4);
                Vec3 p = rim(center, right, vertical, axis, a, shell, swell, t, ring);
                Vec3 q = rim(center, right, vertical, axis, b, shell, swell, t, ring);
                double width = shell * (luminous ? .026 : .14) * (.64 + .34 * Math.sin(n * 2.3 + t * 4));
                Vec3 r = rim(center, right, vertical, axis, b, shell - width, -swell * .64, t, ring);
                Vec3 s = rim(center, right, vertical, axis, a, shell - width, -swell * .64, t, ring);
                double falloff = fade * (1 - ring * .18);
                int crown = rgba(luminous ? glint : 0x150713, falloff * (guard || scan ? .72 : .86));
                int shadow = rgba(luminous ? 0x8e0d3a : 0x310921, falloff * .39);
                out.vertex(p, crown, 0, n*.22f); out.vertex(q, crown, 0, (n+1)*.22f);
                out.vertex(r, shadow, 1, (n+1)*.22f); out.vertex(s, shadow, 1, n*.22f);
            }
        }
    }

    /** Curved pressure shells, expanding through space without changing terrain or collision. */
    private static void absolute(SpellSurfaces.Writer out,Beat beat,Vec3 at,Vec3 end,Vec3 axis,Vec3 side,Vec3 up,float t,double fade,boolean luminous){
        boolean ground=beat==Beat.ABSOLUTE_IDLE||beat==Beat.ABSOLUTE_RISE;
        boolean step=beat==Beat.ABSOLUTE_STEP;
        double radius=switch(beat){case ABSOLUTE_IDLE->3.4;case ABSOLUTE_RISE->4.8;case ABSOLUTE_STEP->1.1;case ABSOLUTE_CAST->1.8;default->1.15;};
        int shells=beat==Beat.ABSOLUTE_RISE?5:3;
        double growth=1-Math.pow(1-t,2);
        Vec3 right=ground?new Vec3(1,0,0):side,vertical=ground?new Vec3(0,0,1):up;
        for(int ring=0;ring<shells;ring++){
            double r=radius*(.22+.78*growth)*(1-ring*.13);
            Vec3 center=ground?at.add(0,.08+ring*.24,0):step?at.lerp(end,Math.min(1,t+ring*.19)):at.add(axis.scale(ring*.35*growth));
            int edge=rgba(luminous?0xff779c:0x1a061c,fade*(1-ring*.13)*(luminous?.67:.45));
            int inner=rgba(luminous?0x9b134b:0x451039,fade*.07);
            double w=luminous?.026:.15;
            for(int i=0;i<40;i++){
                if((i+ring*3)%13==0)continue;
                double a=i*Math.TAU/40,b=(i+1)*Math.TAU/40;
                Vec3 p=right.scale(Math.cos(a)).add(vertical.scale(Math.sin(a))),q=right.scale(Math.cos(b)).add(vertical.scale(Math.sin(b)));
                Vec3 x=center.add(p.scale(r*(1+.055*Math.sin(a*9+t*7)))).add(axis.scale(.10*Math.sin(a*5+t*9)));
                Vec3 y=center.add(q.scale(r*(1+.055*Math.sin(b*9+t*7)))).add(axis.scale(.10*Math.sin(b*5+t*9)));
                out.vertex(x,edge,0,(float)a);out.vertex(y,edge,0,(float)b);
                out.vertex(y.subtract(q.scale(w)),inner,1,(float)b);out.vertex(x.subtract(p.scale(w)),inner,1,(float)a);
            }
        }
    }

    /** Path-bound step ribbons or converging technique seams; no collision geometry. */
    private static void instinct(SpellSurfaces.Writer out,Beat beat,Vec3 at,Vec3 end,Vec3 axis,Vec3 side,Vec3 up,float t,double fade,boolean luminous){
        boolean step=beat==Beat.INSTINCT_MELEE_STEP||beat==Beat.INSTINCT_AIR_STEP;
        boolean burst=beat==Beat.INSTINCT_FINISHER||beat==Beat.INSTINCT_STEP_MELEE;
        double reach=step?Math.min(32,at.distanceTo(end)):burst?2.15:1.45;
        double radius=(burst?.28+1.4*t:step?.52:.76*(1-t)+.13);
        int tint=rgba(luminous?0xff789d:0x22061c,fade*(luminous?.86:.68));
        int faint=rgba(luminous?0xa11149:0x440b30,fade*.24);
        int streams=beat==Beat.INSTINCT_DOBLE_GRAN?8:step?4:6;
        for(int strand=0;strand<streams;strand++){
            for(int i=0;i<20;i++){
                double a=i/20d,b=(i+1)/20d,theta=strand*Math.TAU/streams;
                double r1=radius*(.70+.30*Math.sin(a*Math.PI)),r2=radius*(.70+.30*Math.sin(b*Math.PI));
                double spin=step?1.4:burst?3.4:-2.1;
                Vec3 radialA=side.scale(Math.cos(theta+a*spin+t)).add(up.scale(Math.sin(theta+a*spin+t)));
                Vec3 radialB=side.scale(Math.cos(theta+b*spin+t)).add(up.scale(Math.sin(theta+b*spin+t)));
                Vec3 p=at.add(axis.scale(reach*a*(step?1:burst?t:1-t))).add(radialA.scale(r1));
                Vec3 q=at.add(axis.scale(reach*b*(step?1:burst?t:1-t))).add(radialB.scale(r2));
                double w=luminous?.023:.11;
                out.vertex(p,tint,0,(float)a);out.vertex(q,tint,0,(float)b);
                out.vertex(q.subtract(radialB.scale(w)),faint,1,(float)b);out.vertex(p.subtract(radialA.scale(w)),faint,1,(float)a);
            }
        }
    }

    /** A short-lived, segmented spatial membrane at the confirmed projectile contact. */
    private static void negacion(SpellSurfaces.Writer out,Vec3 at,Vec3 axis,Vec3 side,Vec3 up,float t,double fade,boolean luminous){
        double growth=1-Math.pow(1-t,3),radius=.28+.84*growth;
        int edge=rgba(luminous?0xffa3bd:0x200a23,fade*.94);
        int shade=rgba(luminous?0xbd184e:0x430d34,fade*.38);
        for(int shell=0;shell<2;shell++){
            double r=radius*(1-shell*.27),depth=.13+shell*.13;
            Vec3 center=at.add(axis.scale((shell==0?-.12:.12)*growth));
            for(int facet=0;facet<6;facet++){
                double a=facet*Math.TAU/6+t*.36+shell*.22,b=a+Math.TAU/6;
                Vec3 p=side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                Vec3 q=side.scale(Math.cos(b)).add(up.scale(Math.sin(b)));
                Vec3 outerP=center.add(p.scale(r)).add(axis.scale(-depth));
                Vec3 outerQ=center.add(q.scale(r)).add(axis.scale(-depth));
                double inner=r*(luminous?.945:.48);
                Vec3 innerP=center.add(p.scale(inner)).add(axis.scale(depth));
                Vec3 innerQ=center.add(q.scale(inner)).add(axis.scale(depth));
                out.vertex(outerP,edge,0,0);out.vertex(outerQ,edge,1,0);
                out.vertex(innerQ,shade,1,1);out.vertex(innerP,shade,0,1);
                if(shell==0){
                    Vec3 tip=center.add(p.scale(r*(1+.55*t))).add(axis.scale(.46*growth));
                    Vec3 offset=q.subtract(p).normalize().scale(luminous?.016:.06);
                    out.vertex(outerP.subtract(offset),edge,0,0);out.vertex(outerP.add(offset),edge,1,0);
                    out.vertex(tip,shade&0xffffff,1,1);out.vertex(tip,shade&0xffffff,0,1);
                }
            }
        }
    }

    /** Form-specific release compression and impact, anchored at the resolved event position. */
    private static void techniqueBurst(SpellSurfaces.Writer out, Beat beat, Vec3 center, Vec3 axis,
                                       Vec3 side, Vec3 up, float t, double opacity, boolean luminous) {
        boolean primal = switch (beat) {
            case BALA_PRIMAL_MUZZLE, BALA_PRIMAL_CONTACT, CERO_PRIMAL_CONTACT, GRAN_PRIMAL_CONTACT,
                    POINT_BLANK_PRIMAL,BALA_STORM_MUZZLE,BALA_STORM_CONTACT,OSCURAS_IMPACT,GRAN_SUPREME_CONTACT,POINT_BLANK_SUPREME -> true;
            default -> false;
        };
        boolean storm=beat==Beat.BALA_STORM_MUZZLE||beat==Beat.BALA_STORM_CONTACT;
        boolean muzzle = beat == Beat.BALA_INCOMPLETE_MUZZLE || beat == Beat.BALA_PRIMAL_MUZZLE || beat==Beat.BALA_STORM_MUZZLE;
        double size = switch (beat) {
            case BALA_INCOMPLETE_MUZZLE, BALA_PRIMAL_MUZZLE -> .62;
            case BALA_STORM_MUZZLE -> .55;case BALA_STORM_CONTACT -> .95;case OSCURAS_IMPACT -> 2.4;case GRAN_SUPREME_CONTACT -> 4.0;
            case BALA_INCOMPLETE_CONTACT, BALA_PRIMAL_CONTACT -> 1.04;
            case CERO_INCOMPLETE_CONTACT, CERO_PRIMAL_CONTACT -> 1.65;
            case GRAN_INCOMPLETE_CONTACT, GRAN_PRIMAL_CONTACT -> 3.4;
            case POINT_BLANK_INCOMPLETE, POINT_BLANK_PRIMAL -> 1.36;
            case POINT_BLANK_SUPREME -> 1.85;
            default -> 1;
        };
        if (primal) size *= 1.32;
        double growth = 1 - Math.pow(1-t, 2.6);
        int rings = storm?(muzzle?3:5):muzzle ? 2 : primal ? 4 : 3;
        int segments = 28;
        int edge = rgba(luminous ? (primal ? 0xffa0ad : 0xe93b62) : 0x170615, opacity * .88);
        int dark = rgba(luminous ? 0x9e153a : 0x35091e, opacity * .32);
        for (int ring = 0; ring < rings; ring++) {
            double radius = size * (.12 + .88 * growth) * (1-ring*.16);
            Vec3 origin = center.add(axis.scale(size*(muzzle ? .28 : .08)*ring*growth));
            for (int j = 0; j < segments; j++) {
                if (ring > 0 && (j + ring*3) % 11 == 0) continue;
                double a = Math.TAU*j/segments + ring*.21 - t*.55;
                double b = a + Math.TAU/segments;
                double depth = size*(muzzle ? .12 : .35) * growth;
                Vec3 p = rim(origin,side,up,axis,a,radius,depth,t,ring);
                Vec3 q = rim(origin,side,up,axis,b,radius,depth,t,ring);
                double width = radius*(luminous ? .034 : .20);
                Vec3 innerQ = rim(origin,side,up,axis,b,radius-width,-depth*.55,t,ring);
                Vec3 innerP = rim(origin,side,up,axis,a,radius-width,-depth*.55,t,ring);
                out.vertex(p,edge,0,j*.15f);out.vertex(q,edge,0,(j+1)*.15f);
                out.vertex(innerQ,dark,1,(j+1)*.15f);out.vertex(innerP,dark,1,j*.15f);
            }
        }
        // Curved detached filaments: all geometry is cosmetic and independent of collision.
        int streams = muzzle ? 6 : primal ? 13 : 9;
        for (int i = 0; i < streams; i++) {
            double a = i*2.399963 + t*.9;
            Vec3 radial = side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
            Vec3 tangent = axis.cross(radial);
            Vec3 root = center.add(radial.scale(size*growth*.34));
            Vec3 middle = center.add(radial.scale(size*growth*.85))
                    .add(axis.scale(size*(.18+.28*Math.sin(i*2.1))*growth));
            Vec3 tip = middle.add(radial.scale(size*.24*growth)).add(tangent.scale(size*.17*growth));
            double w = size*(luminous ? .018 : .075)*(1-t);
            out.vertex(root.subtract(tangent.scale(w)),dark,0,0);
            out.vertex(root.add(tangent.scale(w)),dark,1,0);
            out.vertex(middle.add(tangent.scale(w*.65)),edge,1,.6f);
            out.vertex(middle.subtract(tangent.scale(w*.65)),edge,0,.6f);
            out.vertex(middle.subtract(tangent.scale(w*.65)),edge,0,.6f);
            out.vertex(middle.add(tangent.scale(w*.65)),edge,1,.6f);
            out.vertex(tip,edge & 0xffffff,1,1);out.vertex(tip,edge & 0xffffff,0,1);
        }
    }

    /** Sparse world-space spherical wave. The outer radius is the exact server detection radius. */
    private static void scanShell(SpellSurfaces.Writer out, Vec3 center, double reach, Beat beat,
                                  float t, double fade, boolean luminous) {
        if (!Double.isFinite(reach) || reach <= 0) return;
        double radius = reach * Math.min(1, t / .82);
        if (radius < .01) return;
        int color = switch (beat) {
            case PESQUISA_INCOMPLETE -> 0xd92d56;
            case PESQUISA_PRIMAL -> 0xff456d;
            case SPIRITUAL_PERCEPTION -> 0xffc0cd;
            default -> 0x72d4ed;
        };
        int bands = beat==Beat.SPIRITUAL_PERCEPTION?9:beat == Beat.PESQUISA ? 3 : beat == Beat.PESQUISA_INCOMPLETE ? 5 : 7;
        for (int band = 0; band < bands; band++) {
            double tilt = Math.PI * band / bands + t * .12;
            Vec3 side = new Vec3(Math.cos(tilt), Math.sin(tilt), 0);
            Vec3 up = new Vec3(0, 0, 1);
            double width = Math.min(radius * .08, luminous ? .10 : .25);
            int edge = rgba(luminous ? color : 0x220d27, fade * (luminous ? .40 : .24));
            int inner = rgba(luminous ? color : 0x220d27, fade * .035);
            for (int n = 0; n < 64; n++) {
                if (band != 0 && (n + band * 3) % 13 < 2) continue;
                double a = Math.TAU * n / 64, b = Math.TAU * (n + 1) / 64;
                Vec3 p = side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                Vec3 q = side.scale(Math.cos(b)).add(up.scale(Math.sin(b)));
                out.vertex(center.add(p.scale(radius)), edge, 0, n / 8f);
                out.vertex(center.add(q.scale(radius)), edge, 0, (n + 1) / 8f);
                out.vertex(center.add(q.scale(radius - width)), inner, 1, (n + 1) / 8f);
                out.vertex(center.add(p.scale(radius - width)), inner, 1, n / 8f);
            }
        }
    }

    private static Vec3 rim(Vec3 center, Vec3 side, Vec3 up, Vec3 axis, double angle,
                            double radius, double depth, float t, int turn) {
        double ripple = 1 + .09 * Math.sin(angle * 6 + t * 6) + .07 * Math.cos(angle * 3 - turn);
        return center.add(side.scale(Math.cos(angle) * radius * ripple))
                .add(up.scale(Math.sin(angle) * radius * ripple * .77))
                .add(axis.scale(depth * Math.sin(angle * 4 + turn + t * 6)));
    }

    private static int rgba(int rgb, double alpha) {
        return (int) (255 * Math.clamp(alpha, 0, 1)) << 24 | rgb;
    }
}

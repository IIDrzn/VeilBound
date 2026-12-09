package dev.maxmod.client;

import net.minecraft.world.phys.Vec3;

/** Camera-relative, articulated chakra mesh. Existing network stage and color
 * IDs are unchanged. UV role bands match SUSANOO_CHAKRA in portal_material. */
final class SusanooVisuals {
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final double TAU=Math.PI*2;
    private static final int SHELL=0,EYES=2,MANTLE=4,SOCKET=6,INNER=8,HEAD=10;
    private final SpellSurfaces.Writer out;
    private final Vec3 origin,forward,right;
    private final double k,age,fade;
    private final int tint;
    private SusanooVisuals(SpellSurfaces.Writer out,Vec3 origin,Vec3 forward,double k,double age,double fade,int tint){
        this.out=out;this.origin=origin;this.forward=forward;this.right=UP.cross(forward).normalize();
        this.k=k;this.age=age;this.fade=fade;this.tint=tint;
    }
    static void draw(SpellSurfaces.Writer out,Vec3 feet,Vec3 facing,float age,float opacity,float motion,int color,int stage,double move,double headYaw){
        if(facing.lengthSqr()<.001)facing=new Vec3(0,0,1);
        double grow=smooth(age/19);
        double k=scaleFor(stage,age,opacity);
        // Grounded locomotion and the visual core share this foot plane.
        // The player's rendered model is projected into the core separately.
        Vec3 origin=stage==5?feet.add(0,PERFECT_PELVIS*k,0):feet;
        var m=new SusanooVisuals(out,origin,facing,k,age,opacity,dev.maxmod.FormColors.rgb(color,0xb28cf0));
        boolean guard=move>=4;
        if(guard)move-=4;
        m.body(stage,motion,move,guard,grow,headYaw,feet);
    }
    private static final double PERFECT_PELVIS=2.16,CORE_CENTER=1.27;
    static double scaleFor(int stage,double age,double opacity){
        double[] sizes={1.12,1.55,2.05,2.65,3.65};
        double previous=stage==1?.48:sizes[stage-2];
        return (previous+(sizes[stage-1]-previous)*smooth(age/19))*(.78+.22*opacity);
    }
    static double coreOffset(double age,double opacity,double playerHeight){
        return (PERFECT_PELVIS+CORE_CENTER)*scaleFor(5,age,opacity)-playerHeight*.5;
    }
    private static double smooth(double x){x=Math.clamp(x,0,1);return x*x*(3-2*x);}
    private Vec3 p(double x,double y,double z){return origin.add(right.scale(x*k)).add(0,y*k,0).add(forward.scale(z*k));}
    private int rgba(double alpha){return ((int)(255*Math.clamp(alpha*fade,0,1))<<24)|(tint&0xffffff);}
    private void quad(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int role,double opacity){
        quadUV(a,b,c,d,role,opacity,0,1,0,1);
    }
    private void quadUV(Vec3 a,Vec3 b,Vec3 c,Vec3 d,int role,double opacity,double u,double v,double lo,double hi){
        int col=rgba(opacity);
        out.vertex(a,col,(float)(role+u),(float)lo);out.vertex(b,col,(float)(role+v),(float)lo);
        out.vertex(c,col,(float)(role+v),(float)hi);out.vertex(d,col,(float)(role+u),(float)hi);
    }
    // Continuous parallel-frame sweeps: each rib/limb is a faceted volume,
    // rather than a chain of intersecting cuboids or disconnected rings.
    private void tube(Vec3[] points,double[] radius,int role,double opacity,int sectors){
        if(points.length<2)return;
        Vec3[][] ring=new Vec3[points.length][sectors];
        for(int i=0;i<points.length;i++){
            Vec3 axis=points[Math.min(i+1,points.length-1)].subtract(points[Math.max(0,i-1)]).normalize();
            Vec3 x=axis.cross(forward).normalize();
            if(x.lengthSqr()<.01)x=axis.cross(right).normalize();
            if(x.lengthSqr()<.01)x=right;
            Vec3 y=axis.cross(x).normalize();
            for(int j=0;j<sectors;j++){
                double a=TAU*j/sectors;
                ring[i][j]=points[i].add(x.scale(Math.cos(a)*radius[i]*k)).add(y.scale(Math.sin(a)*radius[i]*k*.88));
            }
        }
        for(int i=0;i<points.length-1;i++)for(int j=0;j<sectors;j++){
            int next=(j+1)%sectors;
            quadUV(ring[i][j],ring[i][next],ring[i+1][next],ring[i+1][j],role,opacity,
                    j/(double)sectors,(j+1d)/sectors,i/(double)(points.length-1),(i+1d)/(points.length-1));
        }
        for(int j=0;j<sectors;j++){
            int next=(j+1)%sectors;
            quad(points[0],ring[0][next],ring[0][j],points[0],role,opacity);
            int last=points.length-1;
            quad(points[last],ring[last][j],ring[last][next],points[last],role,opacity);
        }
    }
    private void bone(Vec3 a,Vec3 b,double r0,double r1,int role,double alpha){
        tube(new Vec3[]{a,a.lerp(b,.12),a.lerp(b,.36),a.lerp(b,.76),a.lerp(b,.91),b},
                new double[]{r0*.64,r0,r0*.73,r1*.84,r1,r1*.65},role,alpha,10);
    }
    private Vec3 ell(Vec3 c,Vec3 x,Vec3 y,Vec3 z,double rx,double ry,double rz,double u,double v){
        double a=TAU*u,b=(v-.5)*Math.PI;
        return c.add(x.scale(rx*k*Math.cos(a)*Math.cos(b))).add(y.scale(ry*k*Math.sin(b))).add(z.scale(rz*k*Math.sin(a)*Math.cos(b)));
    }
    private void oval(Vec3 c,Vec3 x,Vec3 y,Vec3 z,double rx,double ry,double rz,int role,double alpha){
        int cols=14,rows=8;
        for(int i=0;i<rows;i++)for(int j=0;j<cols;j++){
            double u=j/(double)cols,v=(j+1d)/cols,lo=i/(double)rows,hi=(i+1d)/rows;
            quadUV(ell(c,x,y,z,rx,ry,rz,u,lo),ell(c,x,y,z,rx,ry,rz,v,lo),
                ell(c,x,y,z,rx,ry,rz,v,hi),ell(c,x,y,z,rx,ry,rz,u,hi),role,alpha,u,v,lo,hi);
        }
    }
    private void joint(Vec3 c,double x,double y,double z,int role,double opacity){
        oval(c,right,UP,forward,x,y,z,role,opacity);
    }
    // Convex raised, beveled plate with an actual front ridge and thick edges.
    private void plate(Vec3 center,Vec3 across,Vec3 up,Vec3 normal,double[][] outline,double thickness,int role,double opacity){
        int n=outline.length;Vec3[] outer=new Vec3[n],inner=new Vec3[n],back=new Vec3[n];
        for(int i=0;i<n;i++){
            double x=outline[i][0],y=outline[i][1];
            outer[i]=center.add(across.scale(x*k)).add(up.scale(y*k));
            inner[i]=center.add(across.scale(x*.78*k)).add(up.scale(y*.78*k)).add(normal.scale(thickness*k));
            back[i]=outer[i].subtract(normal.scale(thickness*.45*k));
        }
        Vec3 ridge=center.add(normal.scale(thickness*1.35*k));
        for(int i=0;i<n;i++){
            int j=(i+1)%n;
            quad(outer[i],outer[j],inner[j],inner[i],role,opacity);
            quad(inner[i],inner[j],ridge,ridge,role,opacity);
            quad(back[i],back[j],outer[j],outer[i],role,opacity);
            quad(center.subtract(normal.scale(thickness*.45*k)),back[j],back[i],center.subtract(normal.scale(thickness*.45*k)),role,opacity);
        }
    }
    private void mantle(int stage,double grow){
        double h=stage==5?6.0:stage>=3?3.65:2.65;
        double w=stage==5?3.6:stage>=3?2.2:1.55;
        double bottom=stage==5?-2.12:0;
        Vec3 center=p(0,bottom+h*.5,-.10);
        Vec3 view=center.scale(-1).normalize();if(view.lengthSqr()<.01)view=forward;
        Vec3 across=UP.cross(view).normalize();if(across.lengthSqr()<.01)across=right;
        Vec3 vertical=view.cross(across).normalize();
        center=center.subtract(view.scale(.48*k));
        Vec3 x=across.scale(w*k),y=vertical.scale(h*.5*k);
        quad(center.subtract(x).subtract(y),center.add(x).subtract(y),center.add(x).add(y),center.subtract(x).add(y),MANTLE,.78*grow);
    }
    private void body(int stage,float motion,double movement,boolean guard,double grow,double headYaw,Vec3 feet){
        double breath=.027*Math.sin(age*.11);
        mantle(stage,grow);
        double chestReveal=smooth(age/9),armReveal=smooth((age-3)/12),headReveal=smooth((age-5)/12),armorReveal=smooth((age-8)/13);
        // Spectral inner volume, distinct from the denser skeletal structure.
        joint(p(0,CORE_CENTER,0),.87,1.01,.69,INNER,.56*chestReveal);
        for(int row=0;row<7;row++){
            double y=.45+row*.248;
            joint(p(0,y,-.68+.026*Math.sin(row*.8)),.18,.128,.19,SHELL,.91*chestReveal);
            bone(p(0,y,-.82),p(0,y+.04,-.96),.085,.033,SHELL,.72*chestReveal);
        }
        for(int row=0;row<6;row++){
            double y=.60+row*.276;
            double width=(.78+.25*Math.sin((row+1)*Math.PI/7))*(1+breath);
            double depth=.66+.05*Math.sin(row*.65);
            for(int sign:new int[]{-1,1}){
                Vec3[] curve=new Vec3[17];double[] rad=new double[17];
                for(int i=0;i<curve.length;i++){
                    double t=i/16d,a=t*Math.PI*.92;
                    curve[i]=p(sign*width*Math.sin(a),y+.13*Math.sin(Math.PI*t)-.16*t*t,-depth*Math.cos(a));
                    rad[i]=(.105+.032*Math.sin(Math.PI*t))*(1-.48*t*t);
                }
                tube(curve,rad,SHELL,.91*chestReveal,10);
            }
        }
        if(stage<2)return;
        if(stage>=3){
            bone(p(0,2.00,-.12),p(0,2.39,-.04),.19,.17,SHELL,headReveal);
            double nod=.035*Math.sin(age*.09);
            Vec3 head=p(.025*Math.sin(age*.065),2.64+nod,.035);
            double turn=Math.toRadians(headYaw);
            Vec3 headForward=forward.scale(Math.cos(turn)).subtract(right.scale(Math.sin(turn)));
            // Keep the face proportionate to the broad chest and shoulder plates.
            new SusanooVisuals(out,origin,headForward,k*(stage>=4?1.28:1.20),age,fade,tint).skull(head,stage,headReveal);
            for(int sign:new int[]{-1,1}){
                Vec3 shoulder=p(sign*1.06,1.99,-.02);
                bone(p(sign*.13,2.10,.32),p(sign*.64,2.19,.18),.105,.11,SHELL,armReveal);
                bone(p(sign*.64,2.19,.18),shoulder,.11,.14,SHELL,armReveal);
                bone(p(sign*.21,2.05,-.60),shoulder,.14,.16,SHELL,armReveal);
            }
        }
        boolean left=motion>1;
        double amount=left?Math.clamp((motion-1.05)/.8,0,1):Math.abs(motion);
        for(int sign:new int[]{1,-1}){
            if(sign<0&&stage<3)continue;
            double attack=sign==(left?-1:1)?amount:0;
            Vec3 shoulder=p(sign*(stage==2?.90:1.06),1.98,-.01);
            Vec3 elbowRest=p(sign*1.62,1.39+.05*Math.sin(age*.12+sign),.05);
            Vec3 fistRest=p(sign*1.64,1.02,.55);
            Vec3 elbowAttack=p(sign*1.30,1.70,.84);
            Vec3 fistAttack=p(sign*.57,motion<0?.72:1.55,stage==5?2.65:2.03);
            if(guard&&attack<.08){
                elbowRest=p(sign*1.24,1.48,.27);fistRest=p(sign*.67,1.63,.98);
            }
            Vec3 elbow=elbowRest.lerp(elbowAttack,attack),fist=fistRest.lerp(fistAttack,attack);
            if(motion<0){Vec3 lift=UP.scale(Math.sin(attack*Math.PI)*1.2*k);elbow=elbow.add(lift.scale(.7));fist=fist.add(lift);}
            joint(shoulder,.25,.26,.25,SHELL,.90*armReveal);
            bone(shoulder,elbow,.20,.17,SHELL,.91*armReveal);
            joint(elbow,.18,.18,.18,SHELL,.91*armReveal);
            Vec3 lateral=right.scale(.087*k);
            bone(elbow.add(lateral),fist.add(lateral),.105,.08,SHELL,.94*armReveal);
            bone(elbow.subtract(lateral),fist.subtract(lateral),.10,.079,SHELL,.94*armReveal);
            Vec3 wrist=fist.subtract(elbow).normalize();
            hand(fist,wrist,armReveal);
            if(stage>=4){
                for(int i=0;i<3;i++){
                    Vec3 c=shoulder.lerp(elbow,.07+i*.16).add(0,.19*k,0);
                    plate(c,right,UP,forward,new double[][]{{-.35,.12},{-.23,.28},{.23,.28},{.37,.09},{.24,-.18},{-.27,-.18}},.13,SHELL,.93*armorReveal);
                }
                bone(elbow.lerp(fist,.13),elbow.lerp(fist,.85),.27,.21,SHELL,.82*armorReveal);
                if(sign>0)sword(fist,attack,motion,armorReveal,stage);
                else shield(fist,armorReveal);
            }
        }
        if(stage>=4){
            for(int row=0;row<4;row++)for(int sign:new int[]{-1,1}){
                double y=1.11+row*.235;
                Vec3 c=p(sign*(.39+.045*row),y,.49+.05*row);
                plate(c,right,UP,forward,new double[][]{{-.44,.10},{-.28,.20},{.35,.16},{.47,-.03},{.29,-.19},{-.39,-.16}},.12,SHELL,.93*armorReveal);
                Vec3 back=p(sign*(.39+.045*row),y,-.58);
                plate(back,right,UP,forward.scale(-1),new double[][]{{-.44,.10},{-.28,.20},{.35,.16},{.47,-.03},{.29,-.19},{-.39,-.16}},.11,SHELL,.80*armorReveal);
            }
        }
        if(stage==5)perfect(movement,grow,armorReveal,feet);
    }
    private void skull(Vec3 head,int stage,double reveal){
        // Rounded cranial vault, recessed facial planes and independent jaw.
        oval(head,right,UP,forward,.46,.43,.38,HEAD,.98*reveal);
        Vec3 face=head.add(forward.scale(.31*k));
        plate(face,right,UP,forward,new double[][]{{-.37,.14},{-.27,.30},{.27,.30},{.37,.14},{.29,-.17},{.15,-.28},{-.15,-.28},{-.29,-.17}},.085,HEAD,.90*reveal);
        for(int s:new int[]{-1,1}){
            Vec3 socket=face.add(right.scale(s*.205*k)).add(0,.045*k,0).add(forward.scale(.15*k));
            // The deep angular recess is larger than the light inside it.
            // Mirrored brow angles give the eyes an inward aggressive slant.
            double[][] recess={{-.175,.105+s*.020},{.175,.105-s*.020},{.135,-.12},{-.135,-.12}};
            plate(socket,right,UP,forward,recess,.025,SOCKET,reveal);
            Vec3 eye=socket.add(forward.scale(.052*k));
            plate(eye,right,UP,forward,new double[][]{{-.124,.061+s*.014},{.124,.061-s*.014},{.095,-.059},{-.095,-.059}},.022,EYES,reveal);
            bone(socket.add(right.scale(-.16*k)).add(0,.13*k,0),socket.add(right.scale(.16*k)).add(0,.13*k,0),.045,.035,HEAD,reveal);
            bone(head.add(right.scale(s*.32*k)).add(0,-.11*k,0),face.add(right.scale(s*.22*k)).add(0,-.23*k,0),.10,.067,HEAD,reveal);
        }
        plate(face.add(0,-.12*k,0).add(forward.scale(.115*k)),right,UP,forward,
                new double[][]{{0,.065},{.055,-.043},{-.055,-.043}},.012,SOCKET,reveal);
        Vec3 jaw=head.add(0,-.34*k,0).add(forward.scale(.13*k));
        oval(jaw,right,UP,forward,.33,.15,.30,HEAD,reveal);
        for(int s:new int[]{-1,1}){
            Vec3 hinge=head.add(right.scale(s*.35*k)).add(0,-.17*k,0);
            bone(hinge,jaw.add(right.scale(s*.25*k)),.085,.105,HEAD,reveal);
        }
        for(int i=0;i<7;i++){
            double x=(i-3)*.068;
            Vec3 tooth=jaw.add(right.scale(x*k)).add(forward.scale((.27-.3*x*x)*k)).add(0,.096*k,0);
            bone(tooth,tooth.add(0,.082*k,0),.036,.028,HEAD,reveal);
        }
        if(stage>=4){
            plate(head.add(0,.22*k,0).add(forward.scale(.22*k)),right,UP,forward,
                new double[][]{{-.49,.02},{-.28,.24},{0,.34},{.28,.24},{.49,.02},{.27,-.14},{0,-.04},{-.27,-.14}},.16,HEAD,reveal);
            for(int s:new int[]{-1,1}){
                Vec3 a=head.add(right.scale(s*.34*k)).add(0,.15*k,0);
                Vec3 b=a.add(right.scale(s*.24*k)).add(0,.33*k,0).subtract(forward.scale(.12*k));
                Vec3 c=b.add(right.scale(s*.18*k)).add(0,.30*k,0).subtract(forward.scale(.11*k));
                tube(new Vec3[]{a,b,c},new double[]{.15,.092,.006},HEAD,reveal,10);
                plate(head.add(right.scale(s*.39*k)).add(0,-.13*k,0),forward,UP,right.scale(s),
                    new double[][]{{-.24,.23},{.15,.20},{.20,-.14},{.05,-.36},{-.21,-.25}},.10,HEAD,reveal);
            }
        }
    }
    private void hand(Vec3 fist,Vec3 axis,double reveal){
        if(axis.lengthSqr()<.01)axis=forward;
        Vec3 x=UP.cross(axis).normalize();if(x.lengthSqr()<.01)x=right;
        Vec3 y=axis.cross(x).normalize();
        oval(fist,x,y,axis,.27,.20,.20,SHELL,reveal);
        for(int i=0;i<4;i++){
            Vec3 a=fist.add(x.scale((i-1.5)*.13*k)).add(axis.scale(.12*k)).add(y.scale(.07*k));
            Vec3 b=a.add(axis.scale(.13*k)).add(y.scale(.035*k));
            Vec3 c=b.subtract(y.scale(.145*k)).subtract(axis.scale(.045*k));
            bone(a,b,.071,.065,SHELL,reveal);bone(b,c,.065,.052,SHELL,reveal);
        }
        Vec3 thumb=fist.add(x.scale(.24*k)).subtract(y.scale(.08*k));
        bone(thumb,thumb.add(axis.scale(.14*k)).subtract(x.scale(.11*k)),.09,.067,SHELL,reveal);
    }
    private void sword(Vec3 fist,double attack,float motion,double reveal,int stage){
        Vec3 axis=UP.scale(1-attack*.92).add(forward.scale(.14+attack)).normalize();
        if(motion<0)axis=axis.lerp(forward,attack*.40).normalize();
        Vec3 across=axis.cross(forward).normalize();if(across.lengthSqr()<.02)across=right;
        Vec3 normal=across.cross(axis).normalize();
        Vec3 hilt=fist.add(axis.scale(.24*k)),base=hilt.add(axis.scale(.29*k));
        bone(fist.subtract(axis.scale(.24*k)),base,.10,.085,SHELL,reveal);
        plate(hilt,across,axis,normal,new double[][]{{-.41,0},{-.24,.13},{.24,.13},{.41,0},{.23,-.10},{-.23,-.10}},.09,SHELL,reveal);
        double length=stage==5?3.45:2.52;
        plate(base.add(axis.scale(length*.46*k)),across,axis,normal,
            new double[][]{{-.21,-length*.46},{.21,-length*.46},{.20,length*.28},{0,length*.54},{-.17,length*.32}},.095,SHELL,reveal);
        Vec3 tip=base.add(axis.scale(length*k));
        tube(new Vec3[]{base,base.lerp(tip,.75),tip},new double[]{.039,.034,.004},SHELL,reveal,6);
    }
    private void shield(Vec3 fist,double reveal){
        Vec3 c=fist.add(forward.scale(.25*k)).add(0,.15*k,0);
        plate(c,right,UP,forward,new double[][]{{0,.79},{.48,.62},{.64,.26},{.57,-.38},{0,-.88},{-.57,-.38},{-.64,.26},{-.48,.62}},.17,SHELL,reveal);
        plate(c.add(forward.scale(.19*k)),right,UP,forward,new double[][]{{0,.39},{.29,.13},{.26,-.18},{0,-.45},{-.26,-.18},{-.29,.13}},.07,SHELL,reveal);
        joint(c.add(forward.scale(.28*k)),.105,.14,.075,SHELL,reveal);
    }
    private void perfect(double movement,double grow,double reveal,Vec3 feet){
        boolean flying=movement>=2;
        double gait=flying?0:Math.min(1,movement)*Math.sin(age*.24);
        // One continuous torso-to-pelvis foundation. Layered front, rear
        // and side plates bridge the lowest ribs into the hips.
        joint(p(0,.29,-.05),.73,.49,.57,INNER,.91*reveal);
        bone(p(0,.67,-.55),p(0,-.19,-.23),.25,.30,SHELL,reveal);
        joint(p(0,.10,0),.71,.31,.48,SHELL,.94*reveal);
        joint(p(0,-.17,0),.67,.31,.46,SHELL,reveal);
        for(int row=0;row<3;row++){
            double y=.47-row*.20;
            plate(p(0,y,.48),right,UP,forward,new double[][]{{-.64,.12},{-.52,.20},{.52,.20},{.64,.12},{.55,-.15},{-.55,-.15}},.105,SHELL,reveal);
            plate(p(0,y,-.46),right,UP,forward.scale(-1),new double[][]{{-.59,.12},{-.46,.18},{.46,.18},{.59,.12},{.51,-.15},{-.51,-.15}},.09,SHELL,reveal);
        }
        for(int sign:new int[]{-1,1}){
            // Long, broad armored thighs and shins. Feet are defined from the
            // SAME foot plane as the torso, with a positive sole clearance.
            double stride=gait*sign;
            double lift=(flying?.12:Math.max(0,stride)*.15);
            Vec3 hip=p(sign*.38,-.19,0);
            Vec3 knee=p(sign*.43,-1.01,.10+stride*.20);
            Vec3 foot=feet.add(right.scale(sign*.43*k)).add(0,(.23+lift)*k,0).add(forward.scale(-stride*.36*k));
            Vec3 ankle=foot.add(0,.18*k,0);
            joint(hip,.32,.31,.31,SHELL,reveal);
            bone(hip,knee,.32,.25,SHELL,reveal);
            joint(knee,.29,.27,.27,SHELL,reveal);
            bone(knee,ankle,.25,.19,SHELL,reveal);
            // Sculpted elongated greaves wrap the animated shin rather than
            // hanging as separate blocks under a disconnected torso.
            Vec3 shinAxis=ankle.subtract(knee).normalize();
            Vec3 shinSide=forward.cross(shinAxis).normalize();
            if(shinSide.lengthSqr()<.01)shinSide=right;
            Vec3 shinFront=shinAxis.cross(shinSide).normalize();
            if(shinFront.dot(forward)<0)shinFront=shinFront.scale(-1);
            Vec3 shin=knee.lerp(ankle,.49).add(shinFront.scale(.19*k));
            plate(shin,shinSide,shinAxis,shinFront,new double[][]{{-.21,-.38},{.21,-.38},{.28,-.10},{.19,.38},{-.19,.38},{-.28,-.10}},.095,SHELL,reveal);
            plate(knee.add(forward.scale(.25*k)),right,UP,forward,new double[][]{{-.26,.09},{0,.29},{.26,.09},{.21,-.18},{0,-.26},{-.21,-.18}},.08,SHELL,reveal);
            // Beveled broad toe and heel, with a flat bottom above terrain.
            Vec3 boot=foot.add(forward.scale(.12*k));
            oval(boot,right,UP,forward,.27,.17,.43,SHELL,reveal);
            plate(boot.add(forward.scale(.27*k)).add(0,.035*k,0),right,UP,forward,new double[][]{{-.24,-.10},{-.27,.025},{-.18,.12},{.18,.12},{.27,.025},{.24,-.10}},.085,SHELL,reveal);
            for(int i=0;i<4;i++){
                Vec3 c=hip.lerp(knee,.08+i*.16).add(forward.scale(.27*k));
                plate(c,right,UP,forward,new double[][]{{-.29,.13},{.28,.13},{.34,-.12},{.20,-.19},{-.25,-.18}},.10,SHELL,reveal);
                Vec3 sidePlate=hip.lerp(knee,.10+i*.15).add(right.scale(sign*.25*k));
                plate(sidePlate,forward,UP,right.scale(sign),new double[][]{{-.23,.13},{.25,.13},{.30,-.14},{-.24,-.19}},.085,SHELL,reveal);
            }
            Vec3 root=p(sign*.69,1.85,-.51);
            double flap=Math.sin(age*(flying?.19:.075))*(flying?.37:.12);
            double spread=(flying?1:.76)*grow;
            Vec3 elbow=root.add(right.scale(sign*1.12*k*spread)).add(0,(.69+flap)*k,0).subtract(forward.scale(.29*k));
            Vec3 tip=elbow.add(right.scale(sign*1.13*k*spread)).add(0,(.37+flap)*k,0).subtract(forward.scale(.44*k));
            bone(root,elbow,.19,.13,SHELL,reveal);bone(elbow,tip,.13,.033,SHELL,reveal);
            // Three overlapping rows of individually shaped, thick feather plates.
            for(int row=0;row<3;row++)for(int i=0;i<10;i++){
                double u=i/9d;Vec3 a=u<.5?root.lerp(elbow,u*2):elbow.lerp(tip,(u-.5)*2);
                a=a.add(0,-row*.19*k,0).subtract(forward.scale(row*.075*k));
                Vec3 b=a.add(right.scale(sign*(.29+.26*u)*k*spread)).add(0,-(.91-.36*u-row*.13)*k,0).subtract(forward.scale((.18+.18*u)*k));
                Vec3 axis=b.subtract(a).normalize(),across=forward.cross(axis).normalize();
                if(across.lengthSqr()<.01)across=right;
                Vec3 normal=axis.cross(across).normalize();
                double len=a.distanceTo(b)/k;
                plate(a.lerp(b,.5),across,axis,normal,new double[][]{{-.16,-len*.5},{.16,-len*.5},{.18,len*.17},{.06,len*.5},{-.10,len*.37}},.045,SHELL,reveal*.88);
            }
        }
    }
}

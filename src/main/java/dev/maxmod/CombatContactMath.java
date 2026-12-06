package dev.maxmod;

/** Minecraft-independent, deterministic continuous contact kernel for one server tick. */
final class CombatContactMath {
    private CombatContactMath() {}
    static final double MISS = Double.POSITIVE_INFINITY;

    /** First simultaneous contact of two swept spheres, not just intersecting paths. */
    static double firstContact(double px, double py, double pz,
                               double vx, double vy, double vz, double radius) {
        if (!Double.isFinite(radius) || radius <= 0) return MISS;
        double c = px * px + py * py + pz * pz - radius * radius;
        if (!Double.isFinite(c)) return MISS;
        if (c <= 0) return 0;
        double a = vx * vx + vy * vy + vz * vz;
        double b = px * vx + py * vy + pz * vz;
        if (!Double.isFinite(a) || !Double.isFinite(b) || a < 1e-12 || b >= 0) return MISS;
        double discriminant = b * b - a * c;
        if (discriminant < 0 || !Double.isFinite(discriminant)) return MISS;
        // Equivalent to (-b - sqrt(discriminant)) / a, but more stable near contact.
        double denominator = -b + Math.sqrt(discriminant);
        double time = c / denominator;
        return time >= 0 && time <= 1 ? time : MISS;
    }

    record Remaining(double first, double second) {}

    /** Interaction strength is spent, never copied or converted into damage. */
    static Remaining resolve(double first, double second, double neutralRatio) {
        if (!Double.isFinite(first) || !Double.isFinite(second) || first <= 0 || second <= 0)
            throw new IllegalArgumentException("Invalid interaction strength");
        if (!Double.isFinite(neutralRatio) || neutralRatio < 1)
            throw new IllegalArgumentException("Invalid neutral ratio");
        if (Math.max(first, second) / Math.min(first, second) <= neutralRatio)
            return new Remaining(0, 0);
        return first > second ? new Remaining(first - second, 0) : new Remaining(0, second - first);
    }

    record SegmentHit(double first,double second,double distanceSquared) {}
    static double clamp(double value){return Math.max(0,Math.min(1,value));}
    static double initialAdvantage(double a,double b){return Math.max(-.65,Math.min(.65,(a-b)/(a+b)));}
    static double shift(double score,double delta){return Math.max(-1,Math.min(1,score+delta));}
    static double timing(int phase,int center,int window){int miss=Math.abs(phase-center);return miss<=1?.16:miss<=window?.09:-.055;}
    static SegmentHit segments(double ax,double ay,double az,double ux,double uy,double uz,
                               double bx,double by,double bz,double vx,double vy,double vz){
        double wx=ax-bx,wy=ay-by,wz=az-bz;
        double a=ux*ux+uy*uy+uz*uz,b=ux*vx+uy*vy+uz*vz,c=vx*vx+vy*vy+vz*vz;
        double d=ux*wx+uy*wy+uz*wz,e=vx*wx+vy*wy+vz*wz;
        double t=0,q=0;
        if(a<=1e-12){q=c<=1e-12?0:clamp(e/c);}
        else if(c<=1e-12){t=clamp(-d/a);}
        else {double den=a*c-b*b;t=den>1e-12?clamp((b*e-c*d)/den):0;
            q=(b*t+e)/c;if(q<0){q=0;t=clamp(-d/a);}else if(q>1){q=1;t=clamp((b-d)/a);}}
        double x=wx+ux*t-vx*q,y=wy+uy*t-vy*q,z=wz+uz*t-vz*q;
        return new SegmentHit(t,q,x*x+y*y+z*z);
    }
    /** Moving point versus finite stationary capsule; includes both hemispheres and cylinder. */
    static double capsule(double px,double py,double pz,double vx,double vy,double vz,
                          double lx,double ly,double lz,double radius){
        double n=lx*lx+ly*ly+lz*lz;
        if(n<1e-12)return firstContact(px,py,pz,vx,vy,vz,radius);
        double initial=clamp((px*lx+py*ly+pz*lz)/n);
        double ix=px-lx*initial,iy=py-ly*initial,iz=pz-lz*initial;
        if(ix*ix+iy*iy+iz*iz<=radius*radius)return 0;
        double best=Math.min(firstContact(px,py,pz,vx,vy,vz,radius),firstContact(px-lx,py-ly,pz-lz,vx,vy,vz,radius));
        double p=(px*lx+py*ly+pz*lz)/n,v=(vx*lx+vy*ly+vz*lz)/n;
        double t=firstContact(px-p*lx,py-p*ly,pz-p*lz,vx-v*lx,vy-v*ly,vz-v*lz,radius);
        if(Double.isFinite(t)&&p+t*v>=0&&p+t*v<=1)best=Math.min(best,t);
        return best;
    }
}

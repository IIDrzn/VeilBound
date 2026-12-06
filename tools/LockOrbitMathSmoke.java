package dev.maxmod.client;
public final class LockOrbitMathSmoke {
    private static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);}
    public static void main(String[] args){
        check(LockLookSmoothing.wrap(-358)==2,"angle seam");
        check(LockLookSmoothing.yaw(1,3)<0,"positive X aim");
        check(LockLookSmoothing.yaw(-1,3)>0,"negative X aim");
        check(LockLookSmoothing.acquisitionRemaining(0,.18)==1,"acquire start");
        check(LockLookSmoothing.acquisitionRemaining(.18,.18)==0,"acquire end");
        for(int fps:new int[]{30,60,144}){
            for(int i=0;i<fps*4;i++){
                double angle=i*1.4/fps;
                double x=-3*Math.sin(angle),z=3*Math.cos(angle);
                double yaw=LockLookSmoothing.yaw(x,z);
                check(Math.abs(LockLookSmoothing.wrap(yaw-Math.toDegrees(angle)))<1e-8,"orbit aim "+fps);
            }
        }
        System.out.println("Geometric orbit smoke passed");
    }
}

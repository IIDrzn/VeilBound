package dev.maxmod.client;

/** Run with javac -d <dir> LockLookSmoothing.java LockOrbitMathSmoke.java; then java -cp <dir> dev.maxmod.client.LockOrbitMathSmoke. */
public final class LockOrbitMathSmoke {
    private static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);}
    public static void main(String[] args){
        check(LockLookSmoothing.yawRate(0,3,1,0)<0,"D counter-steer");
        check(LockLookSmoothing.yawRate(0,3,-1,0)>0,"A counter-steer");
        check(Math.abs(LockLookSmoothing.yawRate(0,2,1,0))>
                Math.abs(LockLookSmoothing.yawRate(0,10,1,0)),"distance scaling");
        check(LockLookSmoothing.wrap(-358)==2,"angle seam");
        check(LockLookSmoothing.pitchRate(0,0,3,0,1,0)<0,"upward aim");
        for(int fps:new int[]{30,60,144}){
            float angle=179;
            double velocity=0,dt=1.0/fps;
            for(int i=1;i<=fps*3;i++){
                velocity=LockLookSmoothing.rate(velocity,90,dt);
                angle=LockLookSmoothing.steer(angle,179+90f*i/fps,velocity,dt,.055/Math.log(10),.05);
            }
            check(Math.abs(LockLookSmoothing.wrap(angle-(179+270)))<.2,"steady orbit "+fps);
            for(int i=0;i<fps*2;i++){
                velocity=LockLookSmoothing.rate(velocity,0,dt);
                angle=LockLookSmoothing.steer(angle,449,velocity,dt,.080/Math.log(10),.25);
            }
            check(Math.abs(LockLookSmoothing.wrap(angle-449))<.3,"release "+fps);
        }
        System.out.println("Lock orbit math smoke passed");
    }
}

package dev.maxmod;

public final class SpeedforceChargeTest {
    public static void main(String[] args){
        var run=new SpeedforceCharge();
        for(int i=1;i<=100;i++)check(run.tick(true,true,true,false)==i,"continuous sprint tick "+i);
        check(run.tick(true,true,true,false)==100,"full charge cap");
        check(run.tick(false,true,true,false)==0,"release clears immediately");
        for(int i=0;i<25;i++){run.tick(true,true,false,false);run.tick(true,true,false,false);run.tick(true,true,false,false);run.tick(true,true,true,false);}
        check(run.value()==100,"batched movement packets can reach full");
        for(int i=0;i<3;i++)check(run.tick(true,true,false,false)==100,"short packet gap retains charge");
        check(run.tick(true,true,false,false)==0,"blocked movement clears after grace");
        for(int i=0;i<20;i++)run.tick(true,true,true,false);
        for(int i=0;i<3;i++)check(run.tick(true,false,true,false)==21+i,"transient sprint flag loss");
        check(run.tick(true,false,true,false)==0,"sprint ending clears charge");
        for(int i=0;i<20;i++)run.tick(true,true,true,false);
        check(run.tick(true,true,true,true)==0,"teleport discontinuity clears");
        for(int i=0;i<20;i++)run.tick(true,true,true,false);
        run.reset();check(run.value()==0,"explicit cast/lifecycle reset");
        System.out.println("SpeedforceChargeTest passed");
    }
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
}

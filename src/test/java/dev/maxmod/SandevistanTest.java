package dev.maxmod;

public final class SandevistanTest {
    public static void main(String[] args){
        require(SandevistanTiming.crossed(11,10,20),"exact half");
        require(SandevistanTiming.crossed(20,1,20),"surviving threshold crossing");
        require(!SandevistanTiming.crossed(20,0,20),"not death prevention");
        require(!SandevistanTiming.crossed(10,9,20),"no retrigger below half");
        require(!SandevistanTiming.crossed(12,11,20),"above threshold");
        require(!SandevistanTiming.crossed(9,12,20),"healing is not trigger");
        require(!SandevistanTiming.crossed(1,1,Float.NaN),"invalid max");
        require(SandevistanTiming.DURATION==200,"ten seconds");
        require(SandevistanTiming.readyAt(1000,500)==1700,"25-second recovery begins after 10-second activation");
        require(SandevistanTiming.readyAt(1000,500)-(1000+SandevistanTiming.DURATION)==500,"500 recovery ticks");
        int allowed=0;
        for(long t=0;t<SandevistanTiming.DURATION;t++){
            int delay=SandevistanTiming.delay(t);
            require(delay>=0&&delay<4,"bounded block delay");
            require((t+delay)%4==0,"next eligible tick");
            if(delay==0)allowed++;
        }
        require(allowed==50,"quarter-rate simulation");
        require(Accessories.SANDEVISTAN==(1<<30),"stable appended appearance bit");
        System.out.println("SandevistanTest passed");
    }
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
}

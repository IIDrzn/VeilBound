package dev.maxmod;

/** Client-only logical fade state, independent of Minecraft and GPU resources. */
public final class WeatherVisualTransition {
    private WeatherCycle.Kind kind,requestedKind;
    private float target,amount,previous;
    public WeatherCycle.Kind kind(){return kind;}
    public void accept(WeatherCycle.Kind next,float strength){
        requestedKind=next;
        if(kind==null&&next!=null){kind=next;amount=previous=0;}
        target=next==null||!Float.isFinite(strength)?0:Math.clamp(strength,0,1);
    }
    public void tick(){
        previous=amount;
        float goal=kind==requestedKind?target:0;
        amount+=(goal-amount)*.16f;
        if(amount<.003f&&goal==0){amount=previous=0;kind=requestedKind;}
    }
    public float interpolated(float partial){
        return previous+(amount-previous)*Math.clamp(partial,0,1);
    }
    public void reset(){kind=requestedKind=null;target=amount=previous=0;}
}

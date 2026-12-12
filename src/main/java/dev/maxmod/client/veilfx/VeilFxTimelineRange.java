package dev.maxmod.client.veilfx;

/** Pure track viewport mapping. Does not change the authoritative phase or authored key times. */
public record VeilFxTimelineRange(double start,double end) {
    public static final VeilFxTimelineRange FULL=new VeilFxTimelineRange(0,1);
    private static final double MIN_SPAN=1d/32;
    public VeilFxTimelineRange{
        if(!Double.isFinite(start)||!Double.isFinite(end)||start<0||end>1||end-start<MIN_SPAN-1e-9)
            throw new IllegalArgumentException("Invalid timeline range");
    }
    public double span(){return end-start;}
    private static double clamp(double value,double low,double high){return Math.max(low,Math.min(high,value));}
    public double time(double fraction){return start+span()*clamp(fraction,0,1);}
    public double fraction(double time){return (time-start)/span();}
    public boolean contains(double time){return time>=start-1e-9&&time<=end+1e-9;}
    public VeilFxTimelineRange zoom(double focus,double factor){
        if(!Double.isFinite(focus)||!Double.isFinite(factor)||factor<=0)throw new IllegalArgumentException("Invalid timeline zoom");
        double size=clamp(span()*factor,MIN_SPAN,1);
        double anchor=clamp(focus,0,1),relative=clamp(fraction(anchor),0,1);
        double left=clamp(anchor-relative*size,0,1-size);
        return new VeilFxTimelineRange(left,Math.min(1,left+size));
    }
    public VeilFxTimelineRange pan(double fraction){
        if(!Double.isFinite(fraction))throw new IllegalArgumentException("Invalid timeline pan");
        double left=clamp(start+span()*fraction,0,1-span());
        return new VeilFxTimelineRange(left,Math.min(1,left+span()));
    }
}

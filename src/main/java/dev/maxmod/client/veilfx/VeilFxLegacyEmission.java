package dev.maxmod.client.veilfx;

/** Legacy emission shader metadata in the unused low overlay coordinate.
 * Zero is the unmodified legacy sentinel, 1 encodes a real zero intensity. */
public final class VeilFxLegacyEmission {
    private VeilFxLegacyEmission(){}
    public static int encode(double multiplier){
        if(!Double.isFinite(multiplier))throw new IllegalArgumentException("Nonfinite emission multiplier");
        if(multiplier==1)return 0;
        return 1+(int)Math.round(Math.clamp(multiplier,0,32)*256);
    }
    public static double decode(int encoded){return encoded==0?1:Math.clamp((encoded-1)/256d,0,32);}
    public static int overlay(int original,double multiplier){return (original&0xffff0000)|encode(multiplier);}
}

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
    /** 5-bit/channel authored tint in the unused high overlay coordinate of opted-in shaders only. */
    public static int shaderTint(int original,int rgb){
        if(rgb<0)return original;
        int packed=0x8000|((rgb>>19&31)<<10)|((rgb>>11&31)<<5)|(rgb>>3&31);
        return (original&0xffff)|(packed<<16);
    }
    public static int decodedTint(int overlay){
        int packed=overlay>>>16;if((packed&0x8000)==0)return -1;
        int r=packed>>10&31,g=packed>>5&31,b=packed&31;
        return ((r<<3|r>>2)<<16)|((g<<3|g>>2)<<8)|(b<<3|b>>2);
    }
}

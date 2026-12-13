package dev.maxmod.client;

/** Logical Matrix canvas, independent of the player's global Minecraft GUI scale. */
record MatrixViewport(int width,int height,float scale){
    private static final int FULL_CANVAS_W=406, COMPACT_CANVAS_W=332, CANVAS_H=245;
    static MatrixViewport identity(int width,int height){return new MatrixViewport(Math.max(1,width),Math.max(1,height),1f);}
    static MatrixViewport fit(int width,int height){return fit(width,height,2.5f);}
    static MatrixViewport fitResponsive(int width,int height){return fit(width,height,1f);}
    private static MatrixViewport fit(int width,int height,float maxScale){
        int w=Math.max(1,width),h=Math.max(1,height);
        int targetWidth=w>=FULL_CANVAS_W?FULL_CANVAS_W:COMPACT_CANVAS_W;
        float scale=Math.min(maxScale,Math.min(w/(float)targetWidth,h/(float)CANVAS_H));
        return new MatrixViewport((int)Math.floor(w/(double)scale),(int)Math.floor(h/(double)scale),scale);
    }
    double logical(double value){return value/scale;}
    int pixel(int value){return (int)Math.floor(logical(value));}
}

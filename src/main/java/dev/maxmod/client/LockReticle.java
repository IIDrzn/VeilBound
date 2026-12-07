package dev.maxmod.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

final class LockReticle {
    enum Style {
        BRACKETS("Brackets"), DIAMOND("Diamond"), CIRCLE("Circle"), CROSS("Cross"), MINIMAL("Minimal");
        final String label;
        Style(String label){this.label=label;}
        Style next(){return values()[(ordinal()+1)%values().length];}
    }
    private LockReticle(){}
    private static void line(GuiGraphicsExtractor g,int x,int y,int ex,int ey,int color){
        int dx=Math.abs(ex-x),dy=-Math.abs(ey-y),sx=x<ex?1:-1,sy=y<ey?1:-1,err=dx+dy;
        while(true){g.fill(x,y,x+1,y+1,color);if(x==ex&&y==ey)break;int e=2*err;if(e>=dy){err+=dy;x+=sx;}if(e<=dx){err+=dx;y+=sy;}}
    }
    static void draw(GuiGraphicsExtractor g,Font font,int x,int y,Style style,Component name,float fraction,int hp,int max){
        var theme=MatrixTheme.get();int accent=theme.accent(),border=theme.border();
        switch(style){
            case BRACKETS -> {
                for(int d:new int[]{-1,1}){
                    int a=x+d*15;g.verticalLine(a,y-8,y+8,accent);
                    line(g,a,y-8,a-d*5,y-8,accent);line(g,a,y+8,a-d*5,y+8,accent);
                }
            }
            case DIAMOND -> {
                line(g,x,y-13,x+13,y,accent);line(g,x+13,y,x,y+13,accent);
                line(g,x,y+13,x-13,y,accent);line(g,x-13,y,x,y-13,accent);
            }
            case CIRCLE -> {
                for(int a=0;a<360;a+=6){if(a%90<12||a%90>78)continue;
                    double r=Math.toRadians(a),n=Math.toRadians(a+6);
                    line(g,x+(int)Math.round(13*Math.cos(r)),y+(int)Math.round(13*Math.sin(r)),
                           x+(int)Math.round(13*Math.cos(n)),y+(int)Math.round(13*Math.sin(n)),accent);
                }
            }
            case CROSS -> {
                for(int d:new int[]{-1,1}){
                    line(g,x+d*7,y,x+d*15,y,accent);line(g,x,y+d*7,x,y+d*15,accent);
                }
            }
            case MINIMAL -> {g.fill(x-2,y-2,x+3,y+3,border);g.fill(x-1,y-1,x+2,y+2,accent);}
        }
        int half=Math.max(37,Math.min(85,font.width(name)/2+5));
        g.fill(x-half,y+15,x+half,y+45,theme.panel());
        g.horizontalLine(x-half,x+half,y+15,border);
        g.horizontalLine(x-half,x+half,y+44,border);
        g.centeredText(font,name,x,y+17,accent);
        g.fill(x-33,y+28,x+33,y+33,0xff111723);
        int filled=Math.round(66*Math.clamp(fraction,0,1));
        if(filled>0)g.fill(x-33,y+28,x-33+filled,y+33,accent);
        g.centeredText(font,Component.translatable("hud.maxmod.lock_health",hp,max),x,y+35,0xffe6e6ee);
    }
}

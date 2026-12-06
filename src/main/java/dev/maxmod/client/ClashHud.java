package dev.maxmod.client;

import dev.maxmod.MagicNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** The clash overlay shares the existing Matrix appearance, never the world-space VFX palette. */
final class ClashHud {
    private ClashHud() {}
    static void draw(GuiGraphicsExtractor g,Minecraft game,MagicNetwork.ClashStatus status,long elapsed){
        int w=Math.min(296,g.guiWidth()-12);
        if(w<104 || g.guiHeight()<84)return;
        int x=(g.guiWidth()-w)/2, y=8, h=72, cx=x+w/2;
        var theme=MatrixTheme.get();
        int accent=theme.accent(), muted=MatrixScreen.MUTED, text=MatrixScreen.TEXT;
        int left=x+10, right=x+w-10, bar=right-left;
        MatrixScreen.panel(g,x,y,w,h);
        String kind=switch(status.kind()){case 1->"PROJECTILE";case 2->"BEAM";case 3->"MELEE";default->"TECHNIQUE";};
        int seconds=(int)Math.max(0,(status.ticks()-elapsed+19)/20);
        String clock=seconds+"s";
        g.text(game.font,game.font.plainSubstrByWidth(kind+" CLASH",w-54),left,y+6,accent,false);
        g.text(game.font,clock,right-game.font.width(clock),y+6,text,false);
        int advantage=Math.clamp(status.advantage(),-100,100), own=(advantage+100)/2;
        int split=left+Math.round(bar*(advantage+100)/200f);
        int ownColor=theme.disciplineAccents?0xff000000|status.ownColor():0xff000000|theme.primary;
        int enemyColor=theme.disciplineAccents?0xff000000|status.enemyColor():0xff000000|theme.secondary;
        String ownLabel="YOU "+own+"%", otherLabel=(100-own)+"% OPP";
        g.text(game.font,ownLabel,left,y+18,ownColor,false);
        g.text(game.font,otherLabel,right-game.font.width(otherLabel),y+18,enemyColor,false);
        g.fill(left,y+29,right,y+35,MatrixTheme.alpha(theme.secondary,35));
        if(split>left)g.fill(left,y+29,split,y+35,ownColor);
        if(split<right)g.fill(split,y+29,right,y+35,enemyColor);
        g.fill(left,y+28,right,y+29,theme.border());
        g.fill(left,y+35,right,y+36,theme.border());
        if(split>left&&split<right)g.fill(split-1,y+28,split+1,y+36,text);
        // Each beat is 24 ticks; success is inclusive of +/- window and perfect is +/- 1.
        int window=Math.clamp(status.window(),1,6), phase=Math.floorMod((int)(status.phase()+elapsed),24);
        int goodL=left+bar*(12-window)/24, goodR=left+bar*(13+window)/24;
        int perfectL=left+bar*11/24, perfectR=left+bar*14/24;
        g.fill(left,y+41,right,y+51,MatrixTheme.alpha(MatrixTheme.mix(theme.background,theme.secondary,45),theme.panelOpacity));
        g.fill(goodL,y+41,goodR,y+51,MatrixTheme.alpha(theme.secondary,94));
        g.fill(perfectL,y+41,perfectR,y+51,MatrixTheme.alpha(theme.primary,100));
        int marker=Math.clamp(left+(int)(bar*(phase+.5f)/24f),left,right-2);
        g.fill(marker-1,y+39,marker+3,y+53,MatrixTheme.alpha(theme.primary,theme.glow));
        g.fill(marker,y+39,marker+2,y+53,text);
        g.fill(left,y+40,right,y+41,theme.border());
        g.fill(left,y+51,right,y+52,theme.border());
        String timing="Cast: time input", reinforce="Shift+cast "+status.reinforcements()+"/2";
        if(game.font.width(timing)+game.font.width(reinforce)+8<=bar){
            g.text(game.font,timing,left,y+58,muted,false);
            g.text(game.font,reinforce,right-game.font.width(reinforce),y+58,muted,false);
        }else g.centeredText(game.font,game.font.plainSubstrByWidth("Cast · Shift+cast "+status.reinforcements()+"/2",bar),cx,y+58,muted);
    }
}

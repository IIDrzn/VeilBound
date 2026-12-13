package dev.maxmod.client;

import dev.maxmod.VowKind;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class BindingVowScreen extends MatrixScreen {
    private int left,top;
    BindingVowScreen(MatrixNavigation navigation){super(navigation,MatrixNavigation.Section.VOWS,Component.literal("Binding Vows"));}
    @Override protected void init(){super.init();left=contentLeft();top=topFor(200);}
    @Override public void tick(){if(MagicClient.vowKind()==null)navigation.show(MatrixNavigation.Section.OVERVIEW);}
    @Override public void matrixExtractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){
        matrixBackground(g,left,top,296,200);
        g.text(font,title,left+12,top+10,TEXT,false);
        VowKind k=MagicClient.vowKind();if(k==null)return;
        g.text(font,k.label,left+12,top+34,accent(),false);
        int y=top+54;
        if(k.targeted&&MagicClient.favored()!=null){g.text(font,MagicClient.favored().nameText(),left+12,y,TEXT,false);y+=20;}
        g.text(font,"Benefit",left+12,y,0xff9ad9b3,false);y+=13;
        for(var line:font.split(Component.literal(k.benefit),272)){g.text(font,line,left+12,y,TEXT,false);y+=11;}
        y+=9;g.text(font,"Restriction",left+12,y,0xffe7a0a0,false);y+=13;
        for(var line:font.split(Component.literal(k.cost),272)){g.text(font,line,left+12,y,TEXT,false);y+=11;}
        y+=13;for(var line:font.split(Component.literal("Use a Vow Severance Seal outside combat to end this covenant."),272)){g.text(font,line,left+12,y,MUTED,false);y+=11;}
    }
    @Override public boolean isPauseScreen(){return false;}
}

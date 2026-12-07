package dev.maxmod.client;

import dev.maxmod.FightingStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** All three styles unlocked for the combat prototype; mastery/acquisition deferred. */
final class FightingStyleScreen extends MatrixScreen {
    private int left,top,panelHeight;
    private final Button[] buttons=new Button[FightingStyle.values().length];
    FightingStyleScreen(MatrixNavigation navigation){
        super(navigation,MatrixNavigation.Section.FIGHTING_STYLE,Component.literal("Fighting Style"));
    }
    @Override protected void init(){
        super.init();left=contentLeft();panelHeight=42+54*FightingStyle.values().length;top=topFor(panelHeight);
        for(var style:FightingStyle.values()){
            int i=style.ordinal();
            buttons[i]=addRenderableWidget(themed(Button.builder(Component.literal("Equip"),
                    b->MagicClient.chooseStyle(style)).bounds(left+202,top+43+i*54,72,17)));
        }
        tick();
    }
    @Override public void tick(){
        for(var style:FightingStyle.values()){
            Button b=buttons[style.ordinal()];if(b==null)continue;
            boolean active=MagicClient.fightingStyle()==style;
            b.active=!active;b.setMessage(Component.literal(active?"Equipped":"Equip"));
        }
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mouseX,int mouseY,float partial){
        matrixBackground(g,left,top,296,panelHeight);
        g.text(font,title,left+12,top+9,TEXT,false);
        g.text(font,"All styles unlocked / Empty hands",left+12,top+21,MUTED,false);
        for(var style:FightingStyle.values()){
            int i=style.ordinal(),y=top+34+i*54;
            g.fill(left+12,y,left+284,y+50,0xbf101924);
            g.fill(left+12,y,left+15,y+50,style.color);
            g.text(font,style.label,left+22,y+6,style.color,true);
            String combo=switch(style){
                case UNARMED -> "Jab > Cross > Rising strike";
                case CURSED_ENERGY -> "Straight > Kick > Knee > Spin > Fist";
                case GHOUL -> "Swipe > Rake > Pounce > Bite";
            };
            String desc=switch(style){
                case UNARMED -> "Quick, grounded three-hit chain";
                case CURSED_ENERGY -> "Five-hit acrobatic cursed chain";
                case GHOUL -> "Feral four-hit chain / crimson trails";
            };
            g.text(font,font.plainSubstrByWidth(combo,250),left+22,y+24,TEXT,false);
            g.text(font,font.plainSubstrByWidth(desc,250),left+22,y+37,MUTED,false);
        }
    }
}

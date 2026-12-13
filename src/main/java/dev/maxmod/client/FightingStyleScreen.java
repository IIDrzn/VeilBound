package dev.maxmod.client;

import dev.maxmod.FightingStyle;
import dev.maxmod.CombatMastery;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Four independent style ranks, selection, and local animation inspector. */
final class FightingStyleScreen extends MatrixScreen {
    private int left,top,panelHeight;
    private final Button[] buttons=new Button[FightingStyle.values().length];
    FightingStyleScreen(MatrixNavigation navigation){
        super(navigation,MatrixNavigation.Section.FIGHTING_STYLE,Component.literal("Fighting Style"));
    }
    @Override protected void init(){
        super.init();left=contentLeft();panelHeight=224;top=topFor(panelHeight);
        addRenderableWidget(themed(Button.builder(Component.literal("Animations"),
                b->Minecraft.getInstance().setScreenAndShow(new CombatAnimationScreen(navigation)))
                .bounds(left+202,top+7,82,17)));
        for(var style:FightingStyle.values()){
            int i=style.ordinal();
            buttons[i]=addRenderableWidget(themed(Button.builder(Component.literal("Equip"),
                    b->MagicClient.chooseStyle(style)).bounds(left+204,top+39+i*42,70,17)));
        }
        tick();
    }
    @Override public void tick(){
        for(var style:FightingStyle.values()){
            Button b=buttons[style.ordinal()];if(b==null)continue;
            boolean active=MagicClient.fightingStyle()==style;b.active=!active;b.setMessage(Component.literal(active?"Equipped":"Equip"));
        }
    }
    @Override public void matrixExtractBackground(GuiGraphicsExtractor g,int mouseX,int mouseY,float partial){
        matrixBackground(g,left,top,296,panelHeight);
        g.text(font,title,left+12,top+9,TEXT,false);
        g.text(font,"Empty hands / swords as indicated",left+12,top+22,MUTED,false);
        for(var style:FightingStyle.values()){
            int i=style.ordinal(),y=top+32+i*42,lv=MagicClient.styleLevel(style),xp=MagicClient.styleXp(style);
            g.fill(left+12,y,left+284,y+39,0xbf101924);g.fill(left+12,y,left+15,y+39,style.color);
            g.text(font,style.label+"  Lv. "+lv+"/100",left+22,y+4,style.color,true);
            String combo=switch(style){
                case UNARMED -> "Jab / Cross / Rising strike";
                case CURSED_ENERGY -> "Straight / Kick / Knee / Spin / Fist";
                case GHOUL -> "Swipe / Rake / Pounce / Bite";
                case SWORDSMANSHIP -> "Diagonal / Reverse / Rise / Sweep / Finish";
            };
            g.text(font,font.plainSubstrByWidth(combo,177),left+22,y+15,TEXT,false);
            g.fill(left+22,y+29,left+164,y+33,0xff354253);
            g.fill(left+22,y+29,left+22+142*xp/1000,y+33,style.color);
            g.text(font,"-"+(int)Math.round(CombatMastery.reduction(lv)*100)+"%",left+169,y+27,MUTED,false);
        }
        g.text(font,"Shift + M1: launch | Dodge: pursue | M1: air",left+12,top+202,MUTED,false);
        g.text(font,"Sprint opener/finish | Shift in air: slam",left+12,top+211,MUTED,false);
    }
}

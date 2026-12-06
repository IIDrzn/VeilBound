package dev.maxmod.client;

import dev.maxmod.FightingStyle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Both styles are available immediately; mastery/acquisition deliberately deferred. */
final class FightingStyleScreen extends MatrixScreen {
    private int left,top;
    private final Button[] buttons=new Button[2];
    FightingStyleScreen(MatrixNavigation navigation){
        super(navigation,MatrixNavigation.Section.FIGHTING_STYLE,Component.literal("Fighting Style"));
    }
    @Override protected void init(){
        super.init();left=contentLeft();top=topFor(208);
        for(var style:FightingStyle.values()){
            int i=style.ordinal();
            buttons[i]=addRenderableWidget(themed(Button.builder(Component.literal("Equip"),
                    b->MagicClient.chooseStyle(style)).bounds(left+198,top+76+i*76,82,18)));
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
        matrixBackground(g,left,top,296,208);
        g.text(font,title,left+12,top+10,TEXT,false);
        g.text(font,"Both styles unlocked  /  Empty hands",left+12,top+24,MUTED,false);
        for(var style:FightingStyle.values()){
            int i=style.ordinal(),y=top+39+i*76;
            g.fill(left+12,y,left+284,y+69,0xbf101924);
            g.fill(left+12,y,left+15,y+69,style.color);
            g.text(font,style.label,left+22,y+7,style.color,true);
            g.text(font,"Unlocked",left+226,y+7,MUTED,false);
            g.text(font,i==0?"Jab > Cross > Rising strike":"Straight > Kick > Knee > Spin > Fist",left+22,y+20,TEXT,false);
            g.text(font,i==0?"Quick, balanced three-hit chain":"Five-hit acrobatic chain",left+22,y+32,MUTED,false);
            g.text(font,i==0?"Native melee / short recovery":"Existing cursed passives still apply",left+22,y+45,MUTED,false);
        }
        g.text(font,"Mastery and acquisition coming later.",left+12,top+193,MUTED,false);
    }
}

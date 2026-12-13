package dev.maxmod.client;

import dev.maxmod.OriginPath;
import dev.maxmod.MagicNetwork;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

final class MatrixOriginScreen extends MatrixScreen {
    private int left,top,selection=-1,last=-3;
    private boolean submitted;
    MatrixOriginScreen(MatrixNavigation navigation){super(navigation,MatrixNavigation.Section.ORIGINS,Component.literal("Origins"));}
    @Override protected void init(){
        super.init();left=contentLeft();top=topFor(226);last=MagicClient.chosenOrigin;
        if(selection<0)selection=last>=0?last:0;
        for(var path:OriginPath.values()){
            int i=path.ordinal();
            var button=addRenderableWidget(themed(Button.builder(Component.literal(path.label+(last==i?"  [Chosen]":"")),ignored->{selection=i;rebuildWidgets();}).bounds(left+12,top+39+i*25,86,22)));
            button.active=true;
        }
        var path=OriginPath.byIndex(selection);
        addRenderableWidget(themed(Button.builder(Component.literal(last>=0?"Continue to Matrix":last==-2?"Synchronizing":"Confirm "+path.label+" origin"),ignored->{
            if(last>=0){navigation.show(MatrixNavigation.Section.TECHNIQUES);return;}
            submitted=true;ClientPacketDistributor.sendToServer(new MagicNetwork.OriginChoice(selection));
        }).bounds(left+108,top+189,176,21))).active=last>=-1&&!MagicClient.restricted();
    }
    @Override public void tick(){
        super.tick();
        if(last!=MagicClient.chosenOrigin){
            if(submitted&&last==-1&&MagicClient.chosenOrigin>=0){submitted=false;navigation.show(MatrixNavigation.Section.TECHNIQUES);return;}
            rebuildWidgets();
        }
    }
    @Override public void matrixExtractBackground(GuiGraphicsExtractor g,int mouseX,int mouseY,float tick){
        matrixBackground(g,left,top,296,226);g.text(font,title,left+12,top+11,TEXT,false);
        g.text(font,last==-2?"Synchronizing your Matrix...":last==-1?"Choose your first technique and passive.":"Your origin is permanent; all rewards remain available.",left+12,top+25,MUTED,false);
        for(var path:OriginPath.values()){
            int y=top+39+path.ordinal()*25;
            if(selection==path.ordinal())g.fill(left+9,y,left+11,y+22,0xff000000|path.starter.color);
        }
        var path=OriginPath.byIndex(selection);if(path==null)return;
        g.fill(left+108,top+39,left+284,top+180,0xc8101825);
        g.text(font,path.label+" origin",left+116,top+47,0xff000000|path.starter.color,true);
        g.item(MagicClient.icon(path.starter),left+116,top+61);
        g.text(font,font.plainSubstrByWidth(path.starter.nameText().getString(),143),left+138,top+65,TEXT,false);
        g.item(MagicClient.icon(path.passive),left+116,top+84);
        g.text(font,font.plainSubstrByWidth(path.passive.nameText().getString(),143),left+138,top+88,TEXT,false);
        String remaining=path.passive.description;int y=top+108;
        while(!remaining.isEmpty()&&y<top+140){String line=font.plainSubstrByWidth(remaining,160);if(line.isEmpty())break;g.text(font,line,left+116,y,MUTED,false);remaining=remaining.substring(line.length()).stripLeading();y+=10;}
        int progress=Math.min(OriginPath.QUEST_CREDITS,MagicClient.masteryUses(path.starter));
        g.text(font,"Universal reward quest",left+116,top+144,TEXT,false);
        g.fill(left+116,top+158,left+276,top+163,0xff263244);
        g.fill(left+116,top+158,left+116+160*progress/OriginPath.QUEST_CREDITS,top+163,0xff000000|path.starter.color);
        g.text(font,MagicClient.knows(path.passive)?"Reward unlocked":progress+" / "+OriginPath.QUEST_CREDITS+" starter mastery credits",left+116,top+167,MUTED,false);
        g.text(font,last==-1?"No discipline is locked by your choice.":"Other origins' passives unlock through quests.",left+12,top+214,MUTED,false);
    }
}

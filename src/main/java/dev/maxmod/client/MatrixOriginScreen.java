package dev.maxmod.client;

import dev.maxmod.OriginPath;
import dev.maxmod.MagicNetwork;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

final class MatrixOriginScreen extends MatrixScreen {
    private int left,top,selection=-1,last=-3;
    @Override int matrixContentWidth(){return matrixFrameWidth();}
    @Override int matrixContentHeight(){return matrixFrameHeight();}
    private int right(){return left+matrixContentWidth()-12;}
    private int detailLeft(){return left+Math.max(108,matrixContentWidth()/3);}
    private int extraHeight(){return matrixContentHeight()-226;}
    private int optionStride(){return 25+extraHeight()/6;}
    MatrixOriginScreen(MatrixNavigation navigation){super(navigation,MatrixNavigation.Section.ORIGINS,Component.literal("Origins"));}
    @Override protected void init(){
        super.init();left=contentLeft();top=matrixFrameTop();last=MagicClient.chosenOrigin;
        if(selection<0)selection=last>=0?last:0;
        for(var path:OriginPath.values()){
            int i=path.ordinal();
            var button=addRenderableWidget(themed(Button.builder(Component.literal(path.label+(last==i?"  [Chosen]":"")),ignored->{selection=i;rebuildWidgets();}).bounds(left+12,top+39+i*optionStride(),detailLeft()-left-22,22+extraHeight()/6)));
            button.active=true;
        }
        var path=OriginPath.byIndex(selection);
        addRenderableWidget(themed(Button.builder(Component.literal(last>=0?"Continue to Matrix":last==-2?"Synchronizing":"Confirm "+path.label+" origin"),ignored->{
            if(last>=0){navigation.show(MatrixNavigation.Section.TECHNIQUES);return;}
            ClientPacketDistributor.sendToServer(new MagicNetwork.OriginChoice(selection));
        }).bounds(detailLeft(),top+189+extraHeight(),right()-detailLeft(),21))).active=last>=-1&&!MagicClient.restricted();
    }
    @Override public void tick(){
        super.tick();
        if(last!=MagicClient.chosenOrigin){
            if(last<0&&OriginPath.byIndex(MagicClient.chosenOrigin)!=null){navigation.show(MatrixNavigation.Section.TECHNIQUES);return;}
            rebuildWidgets();
        }
    }
    @Override public void matrixExtractBackground(GuiGraphicsExtractor g,int mouseX,int mouseY,float tick){
        matrixBackground(g,left,top,matrixContentWidth(),matrixContentHeight());g.text(font,title,left+12,top+11,TEXT,false);
        g.text(font,last==-2?"Synchronizing your Matrix...":last==-1?"Choose your first technique and passive.":"Your origin is permanent; all rewards remain available.",left+12,top+25,MUTED,false);
        for(var path:OriginPath.values()){
            int y=top+39+path.ordinal()*optionStride();
            if(selection==path.ordinal())g.fill(left+9,y,left+11,y+22+extraHeight()/6,0xff000000|path.starter.color);
        }
        var path=OriginPath.byIndex(selection);if(path==null)return;
        g.fill(detailLeft(),top+39,right(),top+180+extraHeight(),0xc8101825);
        g.text(font,path.label+" origin",detailLeft()+8,top+47,0xff000000|path.starter.color,true);
        g.item(MagicClient.icon(path.starter),detailLeft()+8,top+61);
        g.text(font,font.plainSubstrByWidth(path.starter.nameText().getString(),right()-detailLeft()-35),detailLeft()+30,top+65,TEXT,false);
        g.item(MagicClient.icon(path.passive),detailLeft()+8,top+84);
        g.text(font,font.plainSubstrByWidth(path.passive.nameText().getString(),right()-detailLeft()-35),detailLeft()+30,top+88,TEXT,false);
        String remaining=path.passive.description;int y=top+108;
        while(!remaining.isEmpty()&&y<top+140+extraHeight()){String line=font.plainSubstrByWidth(remaining,right()-detailLeft()-16);if(line.isEmpty())break;g.text(font,line,detailLeft()+8,y,MUTED,false);remaining=remaining.substring(line.length()).stripLeading();y+=10;}
        int progress=Math.min(OriginPath.QUEST_CREDITS,MagicClient.masteryUses(path.starter));
        g.text(font,"Universal reward quest",detailLeft()+8,top+144+extraHeight(),TEXT,false);
        g.fill(detailLeft()+8,top+158+extraHeight(),right()-8,top+163+extraHeight(),0xff263244);
        g.fill(detailLeft()+8,top+158+extraHeight(),detailLeft()+8+(right()-detailLeft()-16)*progress/OriginPath.QUEST_CREDITS,top+163+extraHeight(),0xff000000|path.starter.color);
        g.text(font,MagicClient.knows(path.passive)?"Reward unlocked":progress+" / "+OriginPath.QUEST_CREDITS+" starter mastery credits",detailLeft()+8,top+167+extraHeight(),MUTED,false);
        g.text(font,last==-1?"No discipline is locked by your choice.":"Other origins' passives unlock through quests.",left+12,top+214+extraHeight(),MUTED,false);
    }
}

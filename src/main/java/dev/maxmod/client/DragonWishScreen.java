package dev.maxmod.client;

import dev.maxmod.DragonWishes;
import dev.maxmod.MagicNetwork;
import dev.maxmod.Spell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Dedicated wish selection; choices are validated by the server's nonce and eligibility mask. */
public final class DragonWishScreen extends Screen {
    private final MagicNetwork.WishMenu menu;
    private DragonWishes.Wish selected;
    private int techniqueIndex,left,top,panelWidth,panelHeight;
    private Button confirm,previous,next;
    private boolean submitted;
    private DragonWishScreen(MagicNetwork.WishMenu menu){super(Component.literal(menu.dragon()==0?"Shenron":menu.dragon()==1?"Porunga":"Super Shenron"));this.menu=menu;}
    public static void open(MagicNetwork.WishMenu menu){Minecraft.getInstance().setScreenAndShow(new DragonWishScreen(menu));}
    @Override protected void init(){panelWidth=Math.min(320,width-8);panelHeight=Math.min(206,height-8);left=(width-panelWidth)/2;top=(height-panelHeight)/2;
        int cell=(panelWidth-24)/2;int row=Math.min(20,Math.max(13,(panelHeight-100)/4));
        int visible=0;
        for(var wish:DragonWishes.Wish.values()){
            int index=wish.ordinal();if((menu.mask()&(1<<index))==0)continue;int cellIndex=visible++;var b=addRenderableWidget(button(wish.title,left+9+(cellIndex%2)*(cell+6),top+27+(cellIndex/2)*row,cell,row-2,()->{selected=wish;update();}));b.active=(menu.mask()&(1<<index))!=0&&!submitted;
        }
        previous=addRenderableWidget(button("‹",left+9,top+panelHeight-44,22,17,()->{if(menu.techniques().length>0)techniqueIndex=Math.floorMod(techniqueIndex-1,menu.techniques().length);update();}));
        next=addRenderableWidget(button("›",left+panelWidth-31,top+panelHeight-44,22,17,()->{if(menu.techniques().length>0)techniqueIndex=(techniqueIndex+1)%menu.techniques().length;update();}));
        confirm=addRenderableWidget(button("Grant wish",left+9,top+panelHeight-22,panelWidth-18,17,()->{if(submitted||selected==null)return;submitted=true;confirm.active=false;int index=selected==DragonWishes.Wish.MASTERY&&menu.techniques().length>0?menu.techniques()[techniqueIndex]:-1;ClientPacketDistributor.sendToServer(new MagicNetwork.WishChoice(menu.nonce(),selected.ordinal(),index));onClose();}));update();
    }
    private Button button(String label,int x,int y,int w,int h,Runnable press){return new Button(x,y,w,h,Component.literal(label),b->press.run(),java.util.function.Supplier::get){@Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float partial){MatrixScreen.control(g,x,y,w,h,active,isHoveredOrFocused());g.centeredText(font,font.plainSubstrByWidth(getMessage().getString(),w-4),x+w/2,y+(h-8)/2,active?MatrixScreen.TEXT:MatrixScreen.MUTED);}};}
    private void update(){boolean mastery=selected==DragonWishes.Wish.MASTERY;previous.visible=next.visible=mastery&&menu.techniques().length>0;confirm.active=!submitted&&selected!=null&&(menu.mask()&(1<<selected.ordinal()))!=0&&(!mastery||menu.test()||menu.techniques().length>0);confirm.setMessage(Component.literal(selected==null?"Choose a wish":"Confirm: "+selected.title));}
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){MatrixScreen.panel(g,left,top,panelWidth,panelHeight);g.text(font,title,left+10,top+8,MatrixTheme.get().accent(),false);String count=(menu.test()?"SIMULATION · ":"")+menu.left()+" wish(es)";g.text(font,count,left+panelWidth-10-font.width(count),top+8,MatrixScreen.MUTED,false);
        int y=top+panelHeight-78;String detail=selected==null?"Select a wish, then confirm. Choose carefully before confirming.":selected.detail;for(var line:font.split(Component.literal(detail),panelWidth-18)){g.text(font,line,left+9,y,MatrixScreen.TEXT,false);y+=10;if(y>top+panelHeight-47)break;}
        if(selected==DragonWishes.Wish.MASTERY&&menu.techniques().length>0){Spell spell=Spell.byIndex(menu.techniques()[techniqueIndex]);if(spell!=null)g.centeredText(font,font.plainSubstrByWidth(spell.nameText().getString(),panelWidth-70),left+panelWidth/2,top+panelHeight-40,MatrixTheme.get().accent());}
    }
    @Override public boolean isPauseScreen(){return false;}
}

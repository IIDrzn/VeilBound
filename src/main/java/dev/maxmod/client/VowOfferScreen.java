package dev.maxmod.client;

import dev.maxmod.MagicNetwork;
import dev.maxmod.Spell;
import dev.maxmod.VowKind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public final class VowOfferScreen extends Screen {
    private static final int GOLD=0xffffd395, PINK=0xffe9a6b7, TEXT=0xffeee5e2, MUTED=0xffb9a9b8, GREEN=0xff9ce3bb, RED=0xffffacb6, RARE=0xffc7a0ff;
    private final MagicNetwork.VowOffers offer;
    private int left,top,w,h,selected=-1,listW,detailX,detailW,detailY;
    private boolean submitted,wide;
    private Button confirm;
    private VowOfferScreen(MagicNetwork.VowOffers offer){super(Component.literal("Binding Covenant"));this.offer=offer;}
    public static void open(MagicNetwork.VowOffers offer){Minecraft.getInstance().setScreenAndShow(new VowOfferScreen(offer));}
    private VowKind kind(int i){return VowKind.byIndex(offer.entries()[i*2]);}
    private Spell spell(int i){return Spell.byIndex(offer.entries()[i*2+1]);}
    private String name(int i){var k=kind(i);return k==null?"Rare Reroll":k.label;}
    private String subtitle(int i){var k=kind(i);var spell=spell(i);return k==null?"Renew your five offers":k.targeted&&spell!=null?spell.nameText().getString():"General covenant";}
    @Override protected void init(){
        w=Math.min(388,width-8);wide=w>=320;h=Math.min(wide?224:284,height-8);
        left=(width-w)/2;top=(height-h)/2;listW=wide?(w*45/100):w-16;
        int stride=wide?Math.min(29,Math.max(16,(h-60)/5)):Math.min(24,Math.max(13,(h-110)/5));
        detailX=wide?left+listW+14:left+8;detailY=wide?top+34:top+34+5*stride;
        detailW=wide?left+w-8-detailX:w-16;
        for(int i=0;i<offer.entries().length/2;i++){
            final int slot=i;int x=left+8,y=top+32+i*stride;
            var button=new Button(x,y,listW,stride-3,Component.literal(name(i)),b->{selected=slot;update();},java.util.function.Supplier::get){
                @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float partial){
                    int x=getX(),y=getY(),ww=getWidth(),hh=getHeight();boolean chosen=selected==slot,hover=isHoveredOrFocused(),rare=kind(slot)==null;
                    int accent=rare?RARE:chosen?GOLD:PINK;
                    g.fill(x,y,x+ww,y+hh,chosen?0xff3b2934:hover?0xff302436:0xff211d2b);
                    outline(g,x,y,ww,hh,chosen?accent:hover?0xff8a637e:0xff524152);
                    g.fill(x+1,y+2,x+3,y+hh-2,chosen?accent:rare?RARE:0xff6a4a62);
                    g.text(font,chosen?"»":rare?"✧":"◇",x+6,y+4,accent,false);
                    g.text(font,font.plainSubstrByWidth(name(slot),ww-24),x+18,y+4,chosen||rare?accent:TEXT,false);
                    if(hh>=24)g.text(font,font.plainSubstrByWidth(subtitle(slot),ww-24),x+18,y+15,MUTED,false);
                }
            };
            var k=kind(slot);
            button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(k==null?"Replace all five offers. One reroll per covenant.":k.benefit+"\n"+k.cost)));
            addRenderableWidget(button);
        }
        int skipW=Math.min(72,w/4);
        confirm=addRenderableWidget(action(left+8,top+h-24,w-24-skipW,17,"Select a vow",()->submit(selected),true));
        addRenderableWidget(action(left+w-8-skipW,top+h-24,skipW,17,"Skip",()->{selected=5;update();},false));
        update();
    }
    private Button action(int x,int y,int ww,int hh,String label,Runnable press,boolean primary){
        return new Button(x,y,ww,hh,Component.literal(label),b->press.run(),java.util.function.Supplier::get){
            @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float partial){
                int a=active?(primary?GOLD:MUTED):0xff736372;
                g.fill(getX(),getY(),getX()+getWidth(),getY()+getHeight(),active?(primary?(isHoveredOrFocused()?0xff63433e:0xff45303b):0xff292230):0xff211d27);
                outline(g,getX(),getY(),getWidth(),getHeight(),a);
                g.centeredText(font,font.plainSubstrByWidth(getMessage().getString(),getWidth()-8),getX()+getWidth()/2,getY()+(getHeight()-8)/2,a);
            }
        };
    }
    private static void outline(GuiGraphicsExtractor g,int x,int y,int ww,int hh,int color){
        g.fill(x,y,x+ww,y+1,color);g.fill(x,y+hh-1,x+ww,y+hh,color);g.fill(x,y,x+1,y+hh,color);g.fill(x+ww-1,y,x+ww,y+hh,color);
    }
    private void update(){
        confirm.active=selected>=0&&!submitted;
        confirm.setMessage(Component.literal(selected<0?"Select a vow":selected==5?"Confirm Skip":kind(selected)==null?"Use Rare Reroll":"Accept "+name(selected)));
    }
    private void submit(int slot){if(submitted||slot<0)return;submitted=true;ClientPacketDistributor.sendToServer(new MagicNetwork.VowChoice(slot,offer.nonce()));onClose();}
    private int lines(GuiGraphicsExtractor g,String text,int x,int y,int maxY,int ww,int color){
        for(var line:font.split(Component.literal(text),ww)){if(y+8>maxY)break;g.text(font,line,x,y,color,false);y+=10;}return y;
    }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){
        g.fill(0,0,width,height,0x920b0910);
        g.fill(left,top,left+w,top+h,0xf4171420);outline(g,left,top,w,h,0xff775267);
        g.fill(left+5,top+1,left+w-5,top+2,PINK);
        int cx=left+w/2,cy=top+h/2;
        int radius=Math.min(w,h)/2-10;
        for(int i=0;i<96;i++){
            double a=i*Math.PI/48;
            for(int rr:new int[]{radius,Math.max(5,radius-9)}){
                int xx=cx+(int)Math.round(Math.cos(a)*rr),yy=cy+(int)Math.round(Math.sin(a)*rr);
                g.fill(xx,yy,xx+1,yy+1,0x346a4a73);
            }
        }
        g.centeredText(font,"◇  BINDING COVENANT  ◇",cx,top+8,GOLD);
        g.centeredText(font,"Five terms · one commitment",cx,top+20,MUTED);
        int end=top+h-39;
        if(end>detailY+8){
            g.fill(detailX,detailY,detailX+detailW,end,0xe91c1926);outline(g,detailX,detailY,detailW,end-detailY,0xff68495d);
            int x=detailX+7,y=detailY+6,tw=detailW-14,limit=end-3;
            if(selected<0){
                y=lines(g,"Select an offer",x,y,limit,tw,GOLD)+5;
                lines(g,"Review its benefit and restriction before accepting.",x,y,limit,tw,MUTED);
            }else if(selected==5){
                y=lines(g,"Decline the covenant",x,y,limit,tw,GOLD)+4;
                y=lines(g,"No vow will be applied.",x,y,limit,tw,TEXT)+4;
                lines(g,"The spent covenant is not refunded.",x,y,limit,tw,RED);
            }else {
                VowKind k=kind(selected);Spell s=spell(selected);
                y=lines(g,name(selected),x,y,limit,tw,k==null?RARE:GOLD)+4;
                if(k!=null&&k.targeted&&s!=null)y=lines(g,"Technique: "+s.nameText().getString(),x,y,limit,tw,TEXT)+3;
                y=lines(g,"BENEFIT",x,y,limit,tw,GREEN)+1;
                y=lines(g,k==null?"Replace all five offers.":k.benefit,x,y,limit,tw,GREEN)+4;
                y=lines(g,"RESTRICTION",x,y,limit,tw,RED)+1;
                lines(g,k==null?"Only one reroll per covenant.":k.cost,x,y,limit,tw,RED);
            }
        }
        g.centeredText(font,"Closing preserves current offers.",cx,top+h-34,MUTED);
    }
    @Override public boolean isPauseScreen(){return false;}
}

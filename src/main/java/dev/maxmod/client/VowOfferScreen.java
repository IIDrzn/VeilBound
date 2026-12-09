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
    private final MagicNetwork.VowOffers offer;
    private int left,top,w,h,selected=-1;private boolean submitted;
    private Button confirm;
    private VowOfferScreen(MagicNetwork.VowOffers offer){super(Component.literal("Binding Covenant"));this.offer=offer;}
    public static void open(MagicNetwork.VowOffers offer){Minecraft.getInstance().setScreenAndShow(new VowOfferScreen(offer));}
    private String name(int i){
        int kind=offer.entries()[i*2];VowKind k=VowKind.byIndex(kind);Spell s=Spell.byIndex(offer.entries()[i*2+1]);
        return kind==-1?"Rare Reroll":k==null?"Unknown":k.label+(k.targeted&&s!=null?" · "+s.nameText().getString():"");
    }
    @Override protected void init(){
        w=Math.min(340,width-8);h=Math.min(240,height-8);left=(width-w)/2;top=(height-h)/2;
        int stride=Math.min(23,Math.max(13,(h-104)/5));
        for(int i=0;i<offer.entries().length/2;i++){
            final int slot=i;VowKind k=VowKind.byIndex(offer.entries()[i*2]);
            var button=Button.builder(Component.literal(font.plainSubstrByWidth(name(i),w-24)),b->{selected=slot;update();}).bounds(left+8,top+22+i*stride,w-16,stride-2).build();
            if(k!=null)button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(k.benefit+"\n"+k.cost)));
            else button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Replace all five offers. No further reroll for this covenant.")));
            addRenderableWidget(button);
        }
        int half=(w-20)/2;
        confirm=addRenderableWidget(Button.builder(Component.literal("Confirm"),b->submit(selected)).bounds(left+8,top+h-20,half,16).build());
        addRenderableWidget(Button.builder(Component.literal("Skip"),b->{selected=5;update();}).bounds(left+12+half,top+h-20,half,16).build());update();
    }
    private void update(){confirm.active=selected>=0&&!submitted;confirm.setMessage(Component.literal(selected==5?"Confirm skip":selected>=0&&offer.entries()[selected*2]==-1?"Confirm reroll":"Accept vow"));}
    private void submit(int slot){if(submitted||slot<0)return;submitted=true;ClientPacketDistributor.sendToServer(new MagicNetwork.VowChoice(slot,offer.nonce()));onClose();}
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){
        MatrixScreen.panel(g,left,top,w,h);g.centeredText(font,title,left+w/2,top+8,MatrixTheme.get().accent());
        int y=top+h-75;
        String heading,benefit,cost;
        if(selected==5){heading="Skip all offers";benefit="End this selection without taking a vow.";cost="The covenant has already been spent.";}
        else if(selected<0){heading="Select one of the five offers";benefit="Read its terms before accepting.";cost="Closing preserves your selection.";}
        else {VowKind k=VowKind.byIndex(offer.entries()[selected*2]);heading=name(selected);benefit=k==null?"Replace all five offers.":k.benefit;cost=k==null?"One reroll per covenant.":k.cost;}
        g.text(font,font.plainSubstrByWidth(heading,w-16),left+8,y,MatrixTheme.get().accent(),false);y+=11;
        for(var line:font.split(Component.literal(benefit),w-16)){if(y>top+h-35)break;g.text(font,line,left+8,y,0xff9ad9b3,false);y+=10;}
        for(var line:font.split(Component.literal(cost),w-16)){if(y>top+h-30)break;g.text(font,line,left+8,y,0xffe7a0a0,false);y+=10;}
    }
    @Override public boolean isPauseScreen(){return false;}
}

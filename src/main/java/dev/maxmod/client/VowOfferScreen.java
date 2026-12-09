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
    private int left,top,w,h;private boolean submitted;
    private VowOfferScreen(MagicNetwork.VowOffers offer){super(Component.literal("Binding Covenant"));this.offer=offer;}
    public static void open(MagicNetwork.VowOffers offer){Minecraft.getInstance().setScreenAndShow(new VowOfferScreen(offer));}
    @Override protected void init(){
        w=Math.min(340,width-8);h=Math.min(224,height-8);left=(width-w)/2;top=(height-h)/2;int stride=Math.min(32,Math.max(18,(h-42)/5));
        for(int i=0;i<offer.entries().length/2;i++){
            int slot=i,kind=offer.entries()[i*2];VowKind k=VowKind.byIndex(kind);Spell s=Spell.byIndex(offer.entries()[i*2+1]);
            String name=kind==-1?"Rare Reroll":k==null?"Unknown":k.label+(k.targeted&&s!=null?" · "+s.nameText().getString():"");
            var button=Button.builder(Component.literal(font.plainSubstrByWidth(name,w-24)),b->submit(slot)).bounds(left+8,top+22+i*stride,w-16,stride-2).build();
            if(k!=null)button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(k.benefit+"\n"+k.cost)));
            else button.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Replace all five offers. No further reroll for this covenant.")));
            addRenderableWidget(button);
        }
        addRenderableWidget(Button.builder(Component.literal("Skip (consume covenant)"),b->submit(5)).bounds(left+8,top+h-18,w-16,16).build());
    }
    private void submit(int slot){if(submitted)return;submitted=true;ClientPacketDistributor.sendToServer(new MagicNetwork.VowChoice(slot,offer.nonce()));onClose();}
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){MatrixScreen.panel(g,left,top,w,h);g.centeredText(font,title,left+w/2,top+8,MatrixTheme.get().accent());}
    @Override public boolean isPauseScreen(){return false;}
}

package dev.maxmod.client;

import dev.maxmod.KaguneAnatomy;
import dev.maxmod.MagicNetwork;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Server-authoritative choices; locked entries are descriptive and never send packets. */
final class KaguneSelectionScreen extends MatrixScreen {
    private final MatrixScreen parent;
    private final Button[] choices = new Button[9];
    private int left, top;
    KaguneSelectionScreen(MatrixScreen parent) {
        super(parent.navigation, parent.section, Component.literal("Kagune forms"));
        this.parent = parent;
    }
    @Override protected void init() {
        super.init();
        left = contentLeft(); top = topFor(230);
        for (int i = 1; i <= 8; i++) {
            final int stage = i;
            int y = top + 40 + (stage - 1) * 19;
            choices[i] = addRenderableWidget(themed(Button.builder(Component.empty(), b -> {
                if (stage != 5) ClientPacketDistributor.sendToServer(new MagicNetwork.KaguneChoice(stage));
            }).bounds(left+165, y, 118, 17)));
        }
        choices[0] = addRenderableWidget(themed(Button.builder(Component.literal("Automatic"), b ->
                ClientPacketDistributor.sendToServer(new MagicNetwork.KaguneChoice(0))).bounds(left+12,top+198,96,18)));
        addRenderableWidget(themed(Button.builder(Component.literal("Back"), b -> onClose()).bounds(left+210,top+198,73,18)));
        var preview=addRenderableWidget(themed(Button.builder(Component.literal("Preview"),b->KagunePreviewScreen.open(this)).bounds(left+210,top+6,73,17)));
        preview.active=dev.maxmod.client.veilfx.VeilFxClient.studioAllowed();
        tick();
    }
    @Override public void tick() {
        var status = MagicClient.kaguneSelection;
        boolean activeForm = minecraft.player != null && MagicClient.kaguneAnatomy(minecraft.player.getId()) != 0;
        for (int i=1; i<=8; i++) {
            boolean unlocked=(status.unlocked() & (1 << i)) != 0;
            boolean selected=i<=2?status.rinkaku()==i:status.centipede()==i;
            choices[i].active=unlocked && !activeForm && !selected && i!=5;
            choices[i].setMessage(Component.literal(!unlocked?requirement(i):i==5?"M4 alternate":selected?"Selected":activeForm?"Retract first":"Select"));
        }
        choices[0].active=!activeForm && (status.rinkaku()!=0 || status.centipede()!=0);
    }
    private static String requirement(int stage) {
        return switch(stage) {
            case 1 -> "Learn Blood Tendrils"; case 2 -> "Tendrils M2"; case 3 -> "Centipede trial";
            case 4 -> "Centipede M2"; case 5 -> "Centipede M4"; case 6 -> "Centipede M5";
            case 7 -> "15 control"; case 8 -> "40 control"; default -> "";
        };
    }
    @Override protected void matrixExtractBackground(GuiGraphicsExtractor g,int mx,int my,float partial) {
        matrixBackground(g,left,top,296,230);
        g.text(font,title,left+12,top+10,TEXT,false);
        g.text(font,"Advanced control: "+MagicClient.kaguneSelection.control()+"/40",left+12,top+23,MUTED,false);
        for(int i=1;i<=8;i++){
            int y=top+40+(i-1)*19;
            boolean unlocked=(MagicClient.kaguneSelection.unlocked() & (1<<i))!=0;
            g.fill(left+12,y,left+160,y+17,unlocked?0xff332431:0xff20202b);
            g.text(font,KaguneAnatomy.name(i),left+16,y+5,unlocked?TEXT:MUTED,false);
        }
        g.text(font,"Normal cast selection",left+112,top+203,MUTED,false);
    }
    @Override public void onClose(){minecraft.setScreenAndShow(parent);}
}

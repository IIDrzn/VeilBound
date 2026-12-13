package dev.maxmod.client;

import dev.maxmod.client.veilfx.VeilFxCinematics;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

final class MatrixVfxScreen extends MatrixScreen {
    private int left,top;
    MatrixVfxScreen(MatrixNavigation navigation){
        super(navigation,MatrixNavigation.Section.SETTINGS,Component.literal("Visual effects"));
    }
    static VeilFxCinematics.Controls controls(){
        var t=MatrixTheme.get();
        return new VeilFxCinematics.Controls(t.vfxMotion/100d,t.vfxFlash/100d,t.vfxShake);
    }
    @Override protected void init(){
        super.init();left=contentLeft();top=topFor(178);
        var t=MatrixTheme.get();
        t.vfxMotion=Math.clamp(t.vfxMotion,0,100);t.vfxFlash=Math.clamp(t.vfxFlash,0,100);
        percentage("Camera motion",left+12,top+44,272,()->t.vfxMotion,v->t.vfxMotion=v);
        percentage("Flash strength",left+12,top+66,272,()->t.vfxFlash,v->t.vfxFlash=v);
        addRenderableWidget(themed(Button.builder(Component.literal(t.vfxShake?"Camera shake on":"Camera shake off"),b->{
            t.vfxShake=!t.vfxShake;t.save();rebuildWidgets();
        }).bounds(left+12,top+88,132,18)));
        var studio=addRenderableWidget(themed(Button.builder(Component.literal("Open VeilFX Studio (F9)"),b->{
            t.save();dev.maxmod.client.veilfx.VeilFxMoveStudioScreen.open();
        }).bounds(left+12,top+110,272,18)));
        studio.active=dev.maxmod.client.veilfx.VeilFxClient.studioAllowed();
        addRenderableWidget(themed(Button.builder(Component.literal("Back"),b->{
            t.save();minecraft.setScreenAndShow(new MatrixSettingsScreen(navigation));
        }).bounds(left+152,top+88,132,18)));
    }
    @Override public void removed(){MatrixTheme.get().save();}
    @Override public void matrixExtractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){
        matrixBackground(g,left,top,296,178);
        g.text(font,title,left+12,top+11,TEXT,false);
        g.text(font,"Independent cosmetic controls",left+12,top+27,MUTED,false);
        g.text(font,"Studio requires a local Creative world.",left+12,top+140,MUTED,false);
        g.text(font,"Gameplay and ability timings are unchanged.",left+12,top+154,MUTED,false);
    }
}

package dev.maxmod.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.components.AbstractSliderButton;

abstract class MatrixScreen extends Screen {
    static final int TEXT = 0xffe0edf9;
    static final int MUTED = 0xffadc0d5;
    static final int ACCENT = 0xff8bdcff;
    private static final int CONTENT_WIDTH = 296;
    private static final int GAP = 4;
    private static final int COMPACT_WIDTH = 20;
    private static final int FULL_WIDTH = 94;
    final MatrixNavigation navigation;
    final MatrixNavigation.Section section;
    private int railX, railY, railWidth, railHeight;
    private MatrixViewport viewport = MatrixViewport.identity(1,1);
    private boolean extractingMatrix;

    MatrixScreen(MatrixNavigation navigation, MatrixNavigation.Section section, Component title) {
        super(title);
        this.navigation = navigation;
        this.section = section;
    }

    private boolean canExpand() { return matrixWidth() >= CONTENT_WIDTH + FULL_WIDTH + GAP + 8; }
    final int matrixWidth(){return viewport.width();}
    final int matrixHeight(){return viewport.height();}
    final int actualMatrixX(int x){return Math.round(x*viewport.scale());}
    final int actualMatrixY(int y){return Math.round(y*viewport.scale());}

    // Entity previews are deferred PiP submissions, not ordinary transformed GUI quads.
    // Submit their rectangle, model size and pointer in actual GUI coordinates together.
    final void matrixEntityPreview(GuiGraphicsExtractor g,int x0,int y0,int x1,int y1,
            int size,float offsetY,float mouseX,float mouseY,net.minecraft.world.entity.LivingEntity entity){
        float scale=viewport.scale();
        g.pose().pushMatrix().scale(1f/scale);
        try{
            net.minecraft.client.gui.screens.inventory.InventoryScreen.extractEntityInInventoryFollowsMouse(
                    g,actualMatrixX(x0),actualMatrixY(y0),actualMatrixX(x1),actualMatrixY(y1),
                    Math.max(1,Math.round(size*scale)),offsetY,mouseX*scale,mouseY*scale,entity);
        }finally{g.pose().popMatrix();}
    }

    int matrixContentWidth() { return CONTENT_WIDTH; }
    int matrixContentHeight() { return 235; }
    final int availableMatrixWidth() { return Math.max(CONTENT_WIDTH, matrixWidth() - (compact() ? COMPACT_WIDTH : FULL_WIDTH) - GAP - 12); }

    // One shared frame, sized exactly like Techniques, regardless of the active page.
    final int matrixFrameWidth(){return Math.min(620,availableMatrixWidth());}
    final int matrixFrameHeight(){return Math.max(235,Math.min(390,matrixHeight()-10));}
    final int matrixFrameLeft(){
        int side=compact()?COMPACT_WIDTH:FULL_WIDTH;
        int total=matrixFrameWidth()+GAP+side;
        return Math.max(0,(matrixWidth()-total)/2)+side+GAP;
    }
    final int matrixFrameTop(){return topFor(matrixFrameHeight());}

    private boolean compact() { return MatrixTheme.get().collapseSidebar || !canExpand(); }

    final int accent() { return MatrixTheme.get().accent(); }

    final int topFor(int panelHeight) { return Math.max(2, (matrixHeight() - panelHeight) / 2); }

    // Shared logical canvas; transform both drawing and pointer input at the boundary.
    @Override public final void extractRenderState(GuiGraphicsExtractor g,int x,int y,float tick){
        g.pose().pushMatrix().scale(viewport.scale());
        extractingMatrix=true;
        try{matrixExtractRenderState(g,viewport.pixel(x),viewport.pixel(y),tick);}
        finally{extractingMatrix=false;g.pose().popMatrix();}
    }
    protected void matrixExtractRenderState(GuiGraphicsExtractor g,int x,int y,float tick){super.extractRenderState(g,x,y,tick);}
    @Override public final void extractBackground(GuiGraphicsExtractor g,int x,int y,float tick){
        if(extractingMatrix){matrixExtractBackground(g,x,y,tick);return;}
        g.pose().pushMatrix().scale(viewport.scale());
        try{matrixExtractBackground(g,viewport.pixel(x),viewport.pixel(y),tick);}
        finally{g.pose().popMatrix();}
    }
    protected abstract void matrixExtractBackground(GuiGraphicsExtractor g,int x,int y,float tick);
    private MouseButtonEvent matrixEvent(MouseButtonEvent e){
        return new MouseButtonEvent(viewport.logical(e.x()),viewport.logical(e.y()),e.buttonInfo());
    }
    @Override public final boolean mouseClicked(MouseButtonEvent e,boolean twice){return matrixMouseClicked(matrixEvent(e),twice);}
    protected boolean matrixMouseClicked(MouseButtonEvent e,boolean twice){return super.mouseClicked(e,twice);}
    @Override public final boolean mouseReleased(MouseButtonEvent e){return matrixMouseReleased(matrixEvent(e));}
    protected boolean matrixMouseReleased(MouseButtonEvent e){return super.mouseReleased(e);}
    @Override public final boolean mouseDragged(MouseButtonEvent e,double dx,double dy){return matrixMouseDragged(matrixEvent(e),viewport.logical(dx),viewport.logical(dy));}
    protected boolean matrixMouseDragged(MouseButtonEvent e,double dx,double dy){return super.mouseDragged(e,dx,dy);}
    @Override public final boolean mouseScrolled(double x,double y,double horizontal,double vertical){return matrixMouseScrolled(viewport.logical(x),viewport.logical(y),horizontal,vertical);}
    protected boolean matrixMouseScrolled(double x,double y,double horizontal,double vertical){return super.mouseScrolled(x,y,horizontal,vertical);}
    @Override public void mouseMoved(double x,double y){super.mouseMoved(viewport.logical(x),viewport.logical(y));}

    final Button themed(Button.Builder builder) {
        return builder.build(spec -> new Button(spec) {
            @Override protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick) {
                control(graphics, getX(), getY(), getWidth(), getHeight(), active, isHoveredOrFocused());
                graphics.centeredText(font, font.plainSubstrByWidth(getMessage().getString(), getWidth() - 5),
                        getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2,
                        active ? isHoveredOrFocused() ? accent() : TEXT : MUTED);
            }
        });
    }

    final EditBox field(int x, int y, int w, int h, Component label) {
        var field = new EditBox(font, x + 4, y + (h - 8) / 2, w - 8, h, label) {
            @Override public void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
                control(g, x, y, w, h, active, isFocused() || isHovered());
                super.extractWidgetRenderState(g, mouseX, mouseY, tick);
            }
        };
        field.setBordered(false);
        field.setTextColor(TEXT);
        field.setTextColorUneditable(MUTED);
        return field;
    }

    static void control(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean active, boolean focused) {
        var theme = MatrixTheme.get();
        int mix = active ? focused ? 29 : 14 : 5;
        g.fill(x, y + 1, x + w, y + h - 1, 0xff000000 | MatrixTheme.mix(0x101720, theme.secondary, mix));
        g.fill(x + 2, y, x + w - 2, y + 1, focused && active ? theme.accent() : theme.border());
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, MatrixTheme.alpha(theme.secondary, active ? 70 : 35));
        if (focused && active) g.fill(x, y + 2, x + 1, y + h - 2, theme.accent());
    }

    final int contentLeft() {
        return matrixFrameLeft()+(matrixFrameWidth()-matrixContentWidth())/2;
    }

    @Override protected void init() {
        viewport = MatrixViewport.fitResponsive(width,height);
        railWidth = compact() ? COMPACT_WIDTH : FULL_WIDTH;
        railX = matrixFrameLeft() - railWidth - GAP;
        railY = matrixFrameTop();
        int y = railY + 4;
        int rows=(int)java.util.Arrays.stream(MatrixNavigation.Section.values()).filter(MatrixScreen::visibleSection).count()+(canExpand()?1:0);
        int stride = Math.clamp((Math.min(matrixFrameHeight(),matrixHeight() - railY - 2) - 8) / Math.max(1,rows), 10, 18);
        if (canExpand()) {
            var resize = navButton("Sidebar", compact() ? "›" : "‹", y, stride - 1, false, () -> {
                MatrixTheme.get().collapseSidebar = !MatrixTheme.get().collapseSidebar;
                MatrixTheme.get().save();
                rebuildWidgets();
            });
            resize.setTooltip(Tooltip.create(Component.literal(compact() ? "Expand sidebar" : "Collapse sidebar")));
            y += stride;
        }
        for (var target : MatrixNavigation.Section.values()) {
            if(!visibleSection(target))continue;
            var button = navButton(target.label, target.icon, y, stride - 1, section == target, () -> navigation.show(target));
            button.setTooltip(Tooltip.create(Component.literal(target.label)));
            y += stride;
        }
        railHeight = matrixFrameHeight();
    }

    final void refreshOriginNavigation(){rebuildWidgets();}

    private static boolean visibleSection(MatrixNavigation.Section target){
        return target!=MatrixNavigation.Section.FORMS&&MatrixNavigation.allowed(target)
            &&!(dev.maxmod.CombatMode.STYLES_VAULTED&&target==MatrixNavigation.Section.FIGHTING_STYLE)
            &&!(target==MatrixNavigation.Section.VOWS&&MagicClient.vowKind()==null)
            &&!(target==MatrixNavigation.Section.ORIGINS&&dev.maxmod.OriginPath.byIndex(MagicClient.chosenOrigin)!=null);
    }

    private Button navButton(String label, String icon, int y, int rowHeight, boolean selected, Runnable action) {
        return addRenderableWidget(new Button(railX + 3, y, railWidth - 6, rowHeight, Component.literal(label),
                ignored -> action.run(), java.util.function.Supplier::get) {
            @Override protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
                int x = getX(), y = getY();
                int labelY = y + (getHeight() - 8) / 2;
                int shade = selected ? 25 : isHoveredOrFocused() ? 13 : 5;
                g.fill(x, y, x + getWidth(), y + getHeight(),
                        0xff000000 | MatrixTheme.mix(0x101720, MatrixTheme.get().secondary, shade));
                if (selected) g.fill(x, y + 2, x + 1, y + getHeight() - 2, accent());
                g.centeredText(font, icon, x + 7, labelY, selected ? accent() : MUTED);
                if (!compact()) g.text(font, font.plainSubstrByWidth(label, getWidth() - 17),
                        x + 16, labelY, selected ? TEXT : MUTED, false);
            }
        });
    }

    final void matrixBackground(GuiGraphicsExtractor graphics, int left, int top, int panelWidth, int panelHeight) {
        if (MatrixTheme.get().blur) {
            graphics.nextStratum();
            graphics.blurBeforeThisStratum();
        }
        graphics.fill(0, 0, matrixWidth()+1, matrixHeight()+1, MatrixTheme.alpha(0x071020, MatrixTheme.get().dimming));
        int frameLeft=matrixFrameLeft(), frameTop=matrixFrameTop();
        int frameWidth=matrixFrameWidth(), frameHeight=matrixFrameHeight();
        panel(graphics, frameLeft, frameTop, frameWidth, frameHeight);
        panel(graphics, railX, railY, railWidth, railHeight);
        if(MagicClient.restricted()){
            crack(graphics,frameLeft+frameWidth-4,frameTop+2,frameLeft+frameWidth-39,frameTop+27,frameLeft+frameWidth-33,frameTop+47,frameLeft+frameWidth-72,frameTop+63);
            crack(graphics,frameLeft+2,frameTop+frameHeight-3,frameLeft+28,frameTop+frameHeight-30,frameLeft+20,frameTop+frameHeight-49,frameLeft+46,frameTop+frameHeight-72);
            crack(graphics,railX+railWidth-1,railY+5,railX+railWidth-8,railY+21,railX+railWidth-4,railY+33,railX+railWidth-15,railY+45);
        }
    }

    private static void crack(GuiGraphicsExtractor g,int... points){
        for(int j=0;j+3<points.length;j+=2){int x=points[j],y=points[j+1],dx=points[j+2]-x,dy=points[j+3]-y,n=Math.max(Math.abs(dx),Math.abs(dy));
            for(int i=0;i<=n;i++){int xx=x+dx*i/Math.max(1,n),yy=y+dy*i/Math.max(1,n);g.fill(xx,yy,xx+2,yy+2,0xff101015);g.fill(xx+1,yy+1,xx+2,yy+2,0xff8c8990);}
        }
    }

    static void panel(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        var theme = MatrixTheme.get();
        graphics.fill(x + 4, y, x + width - 4, y + height, theme.panel());
        graphics.fill(x, y + 4, x + 4, y + height - 4, theme.panel());
        graphics.fill(x + width - 4, y + 4, x + width, y + height - 4, theme.panel());
        graphics.fill(x + 4, y, x + width - 4, y + 1, theme.border());
        graphics.fill(x + 4, y + height - 1, x + width - 4, y + height, theme.border());
        graphics.fill(x, y + 4, x + 1, y + height - 4, theme.border());
        graphics.fill(x + width - 1, y + 4, x + width, y + height - 4, theme.border());
        int pulse = 70 + (int) (30 * Math.sin(System.nanoTime() / 850_000_000.0));
        int glow = theme.glow * (100 - theme.animation + theme.animation * pulse / 100) / 100;
        graphics.fill(x + 5, y + 1, x + width - 5, y + 2, MatrixTheme.alpha(theme.primary, glow));
    }

    final void percentage(String label, int x, int y, int width,
            java.util.function.IntSupplier get, java.util.function.IntConsumer set) {
        var slider = new AbstractSliderButton(x, y, width, 18, Component.empty(), get.getAsInt() / 100.0) {
            @Override public void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
                control(g, getX(), getY(), getWidth(), getHeight(), active, isHoveredOrFocused());
                int start = getX() + 4, bottom = getY() + getHeight() - 4;
                g.fill(start, bottom, getX() + getWidth() - 4, bottom + 2, MatrixTheme.get().border());
                g.fill(start, bottom, start + (int) ((getWidth() - 8) * value), bottom + 2, accent());
                g.centeredText(font, getMessage(), getX() + getWidth() / 2, getY() + 3, TEXT);
            }
            @Override protected void updateMessage() {
                setMessage(Component.literal(label + " " + Math.round(value * 100) + "%"));
            }

            @Override protected void applyValue() { set.accept((int) Math.round(value * 100)); }
        };
        slider.setMessage(Component.literal(label + " " + get.getAsInt() + "%"));
        addRenderableWidget(slider);
    }

    private static final int[] MASTERY = {0xffc4ccd6, 0xff65d9aa, 0xff6bb6fa, 0xffc692fa, 0xffffcf65};

    final void mastery(GuiGraphicsExtractor g, int x, int y, int rank) {
        for (int index = 0; index < MASTERY.length; index++) {
            g.text(font, index < rank ? "◆" : "◇", x + index * 7, y, index < rank ? MASTERY[index] : MUTED, false);
        }
    }

    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (!(getFocused() instanceof net.minecraft.client.gui.components.EditBox) && MagicClient.isBookKey(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public boolean isPauseScreen() { return false; }
}

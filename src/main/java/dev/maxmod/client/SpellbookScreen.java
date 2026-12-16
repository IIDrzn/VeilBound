package dev.maxmod.client;

import dev.maxmod.Spell;
import dev.maxmod.AlternateCast;
import dev.maxmod.TechniqueProgression;
import net.minecraft.client.gui.components.Tooltip;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

final class SpellbookScreen extends MatrixScreen {
    private static final int INK = 0xff172238;
    private static final int GOLD = 0xffd5a96e;
    private static final int PAPER = 0xfff0ddba;
    private static final int PANEL_WIDTH = 296;
    private static final int PANEL_HEIGHT = 235;
    private static final int LEGACY_ROWS = 5, TECHNIQUE_ROWS = 20;
    private static final int DISCIPLINE_ROWS = TECHNIQUE_ROWS;
    @Override int matrixContentWidth(){return compactTechniques()?matrixFrameWidth():PANEL_WIDTH;}
    @Override int matrixContentHeight(){return compactTechniques()?matrixFrameHeight():PANEL_HEIGHT;}
    private int extraW(){return matrixContentWidth()-PANEL_WIDTH;}
    private int extraH(){return matrixContentHeight()-PANEL_HEIGHT;}
    private int px(int base){return left+base+Math.round(extraW()*base/296f);}
    private int span(int start,int end){return px(end)-px(start);}
    private int py(int base){return top+base+(base>=150?extraH():0);}
    private int disciplineCount(){return rowCount();}
    private int slotStride(){return span(13,68);}
    private int slotWidth(){return slotStride()-5;}
    private final Entry[] disciplines = new Entry[DISCIPLINE_ROWS];
    private int disciplineOffset;
    private java.util.List<String> disciplineChoices = java.util.List.of();
    private boolean compactTechniques(){return section==MatrixNavigation.Section.TECHNIQUES;}
    private int rowCount(){return compactTechniques()?Math.min(TECHNIQUE_ROWS,8+extraH()/12):LEGACY_ROWS;}
    private int rowStride(){return compactTechniques()?12:19;}
    private int rowHeight(){return compactTechniques()?11:18;}
    private int rowLeft(){return px(compactTechniques()?82:13);}
    private int rowWidth(){return compactTechniques()?span(82,184):270;}
    private static Spell.Category lastCategory = Spell.Category.COMBAT;
    private static String lastFilter;
    private static final java.util.EnumMap<Spell.Category,String> SECTION_FILTERS = new java.util.EnumMap<>(Spell.Category.class);
    private static int lastPage;
    private Spell.Category category;
    private final FilterDropdown<String> dropdown = new FilterDropdown<>(value -> value == null
            ? Component.translatable("screen.maxmod.matrix.all").getString() : value);
    private String filter = lastFilter;
    private dev.maxmod.CombatClassification.Delivery delivery = dev.maxmod.CombatClassification.Delivery.ALL;
    private dev.maxmod.CombatClassification.Role role = dev.maxmod.CombatClassification.Role.ALL;
    private Entry deliveryFilter, roleFilter;
    private Spell[] spells;
    private EditBox search;
    private String query = "";
    private boolean favoritesOnly, dragging, dragged;
    private Spell draggedSpell;
    private boolean draggedAlternate;
    private final Entry[] rows = new Entry[TECHNIQUE_ROWS];
    private int left;
    private int top;
    private Spell selected;
    private Spell previewForm;
    private int previewStage;
    private boolean selectedAlternate;
    private Entry castMode;
    private Entry dodgeSlot;
    private final Entry[] normalSlots=new Entry[Spell.SLOT_COUNT];
    private int page = lastPage;
    private Entry previousPage;
    private Entry nextPage;
    private Button classProgress;
    private Button flameProfile;

    SpellbookScreen(MatrixNavigation navigation, MatrixNavigation.Section section) {
        super(navigation, section, section == MatrixNavigation.Section.TECHNIQUES
                ? Component.translatable("screen.maxmod.matrix.title") : Component.literal(section.label));
        category = switch (section) {
            case PASSIVES -> Spell.Category.PASSIVES;
            case FORMS -> Spell.Category.FORMS;
            default -> lastCategory == Spell.Category.ULTIMATES ? Spell.Category.COMBAT : lastCategory;
        };
        if (section != MatrixNavigation.Section.TECHNIQUES) page = 0;
        filter = compactTechniques()?lastFilter:SECTION_FILTERS.get(category);
        spells = spellsFor(category, filter);
    }

    @Override
    protected void init() {
        super.init();
        String remembered=compactTechniques()?lastFilter:SECTION_FILTERS.get(category);
        if (!java.util.Objects.equals(filter,remembered)) {
            filter=remembered;page=0;selected=null;selectedAlternate=false;
        }
        dropdown.close();
        dragging = dragged = false;
        left = contentLeft();
        top = topFor(matrixContentHeight());
        java.util.Arrays.fill(rows,null);
        java.util.Arrays.fill(disciplines,null);
        if (section == MatrixNavigation.Section.TECHNIQUES) {
            search = field(px(13), top + 6, span(13,105), 15, Component.literal("Search techniques"));
            search.setHint(Component.literal("Search…"));
            search.setMaxLength(64);
            search.setValue(query);
            search.setResponder(value -> {
                query = value;
                page = 0;
                refreshRows();
            });
            addRenderableWidget(search);
            addCombatFilters();
        }
        if(compactTechniques()) addDisciplineNavigation();
        for (int index = 0; index < rowCount(); index++) {
            int row = index;
            int y = top + 52 + rowStride() * index;
            rows[index] = addRenderableWidget(new Entry(rowLeft(), y, rowWidth(), rowHeight(), Component.empty(),
                    button -> {
                        if(selected!=spellAt(row)){previewForm=null;previewStage=0;}
                        selected = spellAt(row);
                        selectedAlternate = false;
                        refreshRows();
                    }) {
                @Override
                protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
                    Spell spell = spellAt(row);
                    if (spell == null) return;
                    int x = getX();
                    int color = MatrixTheme.get().accent(spell.color);
                    if(compactTechniques()){
                        boolean focus=selected==spell||isHoveredOrFocused();
                        g.fill(x,y,x+getWidth(),y+getHeight(),focus?0xff3e3445:0xff211d2f);
                        g.fill(x,y,x+2,y+getHeight(),color);
                        String tier=spell.tier.name();
                        String label=MagicClient.spellName(spell).getString();
                        boolean favorite=MatrixTheme.get().favorites.contains(spell.id);
                        g.text(font,font.plainSubstrByWidth((favorite?"★ ":"")+label,getWidth()-24),x+4,y+2,PAPER,false);
                        g.text(font,tier,x+getWidth()-4-font.width(tier),y+2,0xff000000|spell.tier.color,false);
                        return;
                    }
                    boolean focused = active && (isHoveredOrFocused() || selected == spell);
                    g.fill(x, y, x + getWidth(), y + 18, focused ? 0xff352e44 : 0xff211d2f);
                    g.fill(x, y, x + 2, y + 18, active ? color : 0xff52465d);
                    if (active) g.item(MagicClient.icon(spell), x + 6, y + 1);
                    String name = spell.schoolLabel() + " · " + MagicClient.spellName(spell).getString();
                    boolean favorite = MatrixTheme.get().favorites.contains(spell.id);
                    g.text(font, font.plainSubstrByWidth(name, favorite ? 170 : 182), x + 28, y + 1, active ? PAPER : 0xffa193a4, false);
                    if (favorite) g.text(font, "★", x + 201, y + 1, GOLD, false);
                    mastery(g, x + 215, y + 1, spell.disciplineMasteryRank(MagicClient.masteryUses(spell)));
                    String rank = spell.tier.name();
                    g.text(font, rank, x + getWidth() - 8 - font.width(rank), y + 1, 0xff000000 | spell.tier.color, false);
                    String detail = MagicClient.spellDescription(spell);
                    if (active && spell == Spell.BLACK_FLASH && spell.masteryRank(MagicClient.masteryUses(spell)) == 3)
                        detail = "Arm Black Flash for your next landed melee hit.";
                    if (spell == Spell.BLACK_WHIP && MagicClient.hasTwinAnchor()) {
                        detail = "Twin Anchor · Chain a second aerial grapple";
                    }
                    if (selected == spell && selectedAlternate)
                        detail = cinderMine(spell) ? "Plant an ember that bursts near hostile mobs." : AlternateCast.forSpell(spell).description;
                    if (active && MagicClient.sealed()) detail = "Sealed · Complete the Lost Badge recovery trial";
                    if (spell == Spell.MUGETSU) detail = MagicClient.dangaiStatus();
                    String visible = font.width(detail) <= 236 ? detail : font.plainSubstrByWidth(detail, 230).stripTrailing() + "…";
                    g.text(font, visible, x + 28, y + 10,
                            active ? 0xffbfb3c7 : 0xff918297, false);
                }
            });
        }
        previousPage = addPageButton(px(213), -1, "<", "Previous page");
        nextPage = addPageButton(px(266), 1, ">", "Next page");
        if (section == MatrixNavigation.Section.TECHNIQUES) addCategoryTabs();
        if (section == MatrixNavigation.Section.TECHNIQUES) {
            var favorites = addRenderableWidget(themed(Button.builder(Component.literal(favoritesOnly ? "★" : "☆"), button -> {
                favoritesOnly = !favoritesOnly;
                button.setMessage(Component.literal(favoritesOnly ? "★" : "☆"));
                page = 0;
                refreshRows();
            }).bounds(px(263), py(206), span(263,283), 17)));
            favorites.setTooltip(Tooltip.create(Component.literal("Show favorites · Right-click a technique to favorite it")));
        }
        if(!compactTechniques())addFilter(left + 90, 111, "Filter techniques", () -> filter == null
                        ? Component.translatable("screen.maxmod.matrix.all").getString() : filter,
                () -> dropdown.toggle(left + 90, top + 21, 111, filters(), filter));
        classProgress = addRenderableWidget(new Entry(px(207), py(153), span(207,283), 16, Component.literal("Progression"),
                button -> minecraft.setScreenAndShow(new ClassScreen(this))) {
            @Override
            protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
                control(g, getX(), getY(), getWidth(), getHeight(), active, isHoveredOrFocused());
                g.centeredText(font, getMessage(), getX() + getWidth() / 2, getY() + 4, PAPER);
            }
        });
        addCastMode();
        refreshRows();
        addSlots();
        addLoadoutsLink();
        flameProfile = addRenderableWidget(themed(Button.builder(Component.empty(), ignored ->
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
                        new dev.maxmod.MagicNetwork.FlameChoice(!MagicClient.blackFireProfile)))
                .bounds(px(181), py(206), span(181,259), 17)));
        flameProfile.setTooltip(Tooltip.create(Component.literal("Change Flame type. An active awakening keeps its original timer.")));
        refreshFlameProfile();
    }

    private void addCombatFilters(){
        deliveryFilter=addRenderableWidget(new Entry(px(108),top+6,span(108,156),15,Component.literal("Type: All"),ignored->{
            var values=dev.maxmod.CombatClassification.Delivery.values();
            delivery=values[(delivery.ordinal()+1)%values.length];page=0;selected=null;refreshRows();
        }){
            @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float tick){
                control(g,getX(),getY(),getWidth(),getHeight(),active,isHoveredOrFocused());
                g.centeredText(font,font.plainSubstrByWidth(delivery==dev.maxmod.CombatClassification.Delivery.ALL?"Type: All":delivery.name(),getWidth()-4),getX()+getWidth()/2,getY()+4,PAPER);
            }
        });
        roleFilter=addRenderableWidget(new Entry(px(158),top+6,span(158,202),15,Component.literal("Role: All"),ignored->{
            var values=dev.maxmod.CombatClassification.Role.values();
            role=values[(role.ordinal()+1)%values.length];page=0;selected=null;refreshRows();
        }){
            @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float tick){
                control(g,getX(),getY(),getWidth(),getHeight(),active,isHoveredOrFocused());
                g.centeredText(font,font.plainSubstrByWidth(role==dev.maxmod.CombatClassification.Role.ALL?"Role: All":role.name(),getWidth()-4),getX()+getWidth()/2,getY()+4,PAPER);
            }
        });
    }

    private void addDisciplineNavigation(){
        for(int i=0;i<disciplineCount();i++){
            final int row=i;int y=top+52+i*12;
            disciplines[i]=addRenderableWidget(new Entry(px(13),y,span(13,78),11,Component.empty(),ignored->{
                int index=disciplineOffset+row;
                if(index<disciplineChoices.size())selectFilter(index==0?null:disciplineChoices.get(index));
            }){
                @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float tick){
                    int index=disciplineOffset+row;
                    if(index>=disciplineChoices.size())return;
                    String label=disciplineChoices.get(index);
                    boolean current=index==0?filter==null:label.equals(filter);
                    control(g,getX(),getY(),getWidth(),getHeight(),true,current||isHoveredOrFocused());
                    g.text(font,font.plainSubstrByWidth(label,getWidth()-8),getX()+4,getY()+2,current?GOLD:PAPER,false);
                }
            });
        }
    }

    private void refreshDisciplines(){
        if(!compactTechniques())return;
        var values=new java.util.ArrayList<String>();
        values.add("All schools");
        values.addAll(Arrays.stream(Spell.values()).filter(spell->visibleIn(spell,Spell.Category.COMBAT)||visibleIn(spell,Spell.Category.UTILITY)||visibleIn(spell,Spell.Category.TOGGLES)||visibleIn(spell,Spell.Category.FORMS)||visibleIn(spell,Spell.Category.DODGE)||(dev.maxmod.PlayerClass.ENABLED&&visibleIn(spell,Spell.Category.CLASS)))
                .map(spell->spell.schoolLabel()).distinct().sorted().toList());
        disciplineChoices=values;
        disciplineOffset=Math.clamp(disciplineOffset,0,Math.max(0,values.size()-disciplineCount()));
        for(int i=0;i<disciplines.length;i++){
            Entry entry=disciplines[i];if(entry==null)continue;
            int index=disciplineOffset+i;entry.visible=index<values.size();entry.active=entry.visible;
            if(entry.visible){
                String name=values.get(index);entry.setMessage(Component.literal(name));
                entry.setTooltip(Tooltip.create(Component.literal(name+" · Scroll for more schools")));
            }
        }
    }

    private void addFilter(int x, int width, String name, java.util.function.Supplier<String> label, Runnable open) {
        addRenderableWidget(new Entry(x, top + 6, width, 15, Component.literal(name), ignored -> open.run()) {
            @Override protected void extractContents(GuiGraphicsExtractor g, int mx, int my, float partial) {
                int y = getY();
                control(g, x, y, width, 15, true, isHoveredOrFocused());
                g.centeredText(font, font.plainSubstrByWidth(label.get(), width - 15) + " ▾", x + width / 2, y + 4, PAPER);
            }
        });
    }

    private java.util.List<String> filters() {
        return Arrays.stream(Spell.values()).filter(spell -> visibleIn(spell, category))
                .flatMap(spell -> java.util.stream.Stream.of(spell.schoolLabel(), spell.element().label))
                .distinct().sorted().toList();
    }

    private static boolean visibleIn(Spell spell,Spell.Category category) {
        return !spell.retired() && spell != Spell.SENBONZAKURA_KAGEYOSHI
                && spell != Spell.BLACK_INFERNAL_MANIFESTATION
                && (dev.maxmod.PlayerClass.ENABLED || spell.category != Spell.Category.CLASS)
                && spell.displayCategory() == category && MagicClient.knows(spell);
    }

    private static Spell[] spellsFor(Spell.Category category, String filter) {
        return Arrays.stream(Spell.values()).filter(spell -> visibleIn(spell,category))
                .filter(spell -> filter == null || filter.equals(spell.schoolLabel())
                        || filter.equals(spell.element().label) && !(filter.equals(Spell.School.GRAVITY.label) && spell.school()==Spell.School.CURSE))
                .sorted(Comparator.comparing(spell -> spell.tier)).toArray(Spell[]::new);
    }

    @Override public void matrixExtractRenderState(GuiGraphicsExtractor g, int x, int y, float tick) {
        super.matrixExtractRenderState(g, dropdown.isOpen() ? -1 : x, dropdown.isOpen() ? -1 : y, tick);
        dropdown.draw(g, font, x, y, filter);
        if (dragging && dragged) g.item(MagicClient.icon(draggedSpell), x - 8, y - 8);
    }

    @Override public boolean matrixMouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (dropdown.click(event.x(), event.y(), this::selectFilter)) return true;
        if(compactTechniques()&&selected!=null&&event.button()==GLFW.GLFW_MOUSE_BUTTON_RIGHT
                &&event.x()>=px(188)&&event.x()<px(283)&&event.y()>=top+52&&event.y()<top+75&&previewForm==selected){previewForm=null;previewStage=0;return true;}
        if(compactTechniques()&&selected!=null&&event.button()==GLFW.GLFW_MOUSE_BUTTON_LEFT
                &&event.x()>=px(188)&&event.x()<px(283)&&event.y()>=top+52&&event.y()<top+75
                &&cycleFormPreview(selected))return true;
        int localY = (int) Math.floor(event.y() - top - 52);
        if (!dropdown.isOpen() && event.x() >= rowLeft() && event.x() < rowLeft()+rowWidth()
                && localY >= 0 && localY < rowStride()*rowCount() && localY % rowStride()<rowHeight()) {
            Spell spell = spellAt(localY / rowStride());
            if (spell != null && event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && section == MatrixNavigation.Section.TECHNIQUES) {
                var theme = MatrixTheme.get();
                if (!theme.favorites.add(spell.id)) theme.favorites.remove(spell.id);
                theme.save();
                refreshRows();
                return true;
            }
            if (spell != null && !spell.passive() && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
                draggedSpell = spell;
                draggedAlternate = spell == selected && selectedAlternate;
                dragging = true;
                dragged = false;
            }
        }
        return super.matrixMouseClicked(event, doubleClick);
    }

    @Override public boolean matrixMouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.matrixMouseDragged(event, dx, dy);
        dragged = true;
        return true;
    }

    @Override public boolean matrixMouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        if (dragging && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            dragging = false;
            int localX = (int) Math.floor(event.x() - px(13));
            if(dragged&&category==Spell.Category.DODGE&&localX>=0&&localX<span(13,283)&&event.y()>=py(174)&&event.y()<py(198)){
                if(draggedSpell!=null&&draggedSpell.movementDash())MagicClient.chooseDodge(draggedSpell,draggedAlternate);
                return true;
            }
            if (dragged && localX >= 0 && localX < slotStride() * Spell.SLOT_COUNT && localX % slotStride() < slotWidth()
                    && event.y() >= py(174) && event.y() < py(198) && !MagicClient.vowBlocks(localX / slotStride()))
                MagicClient.bind(localX / slotStride(), draggedSpell, draggedAlternate);
        }
        return super.matrixMouseReleased(event);
    }

    private void selectFilter(String value) {
        filter = value;
        if(compactTechniques())lastFilter=value;
        else if(value==null)SECTION_FILTERS.remove(category);else SECTION_FILTERS.put(category,value);
        page = 0;
        selected = null;
        refreshRows();
    }

    private static boolean cinderMine(Spell spell) {
        return spell == Spell.FIREBALL && !MagicClient.knows(Spell.BLACK_FLAME_ATTUNEMENT);
    }

    void openForms() {
        category = Spell.Category.FORMS;
        filter = null;
        lastFilter = null;
        page = 0;
        selected = null;
        dropdown.close();
        refreshRows();
    }

    private void addCategoryTabs() {
        int count = dev.maxmod.PlayerClass.ENABLED ? 6 : 5;
        int index = 0;
        for (Spell.Category tab : Spell.Category.values()) {
            if (!dev.maxmod.PlayerClass.ENABLED && tab == Spell.Category.CLASS) continue;
            if (tab == Spell.Category.PASSIVES || tab == Spell.Category.ULTIMATES) continue;
            int stride = span(13,283) / count;
            int tabWidth = stride - 1;
            int x = px(13) + index++ * stride;
            int y = top + 25;
            addRenderableWidget(new Entry(x, y, tabWidth, 17, Component.literal(tab.label), button -> {
                category = tab;
                filter = lastFilter;
                dropdown.close();
                page = 0;
                selected = null;
                refreshRows();
            }) {
                @Override
                protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
                    boolean current = category == tab;
                    control(g, x, y, tabWidth, 17, true, current || isHoveredOrFocused());
                    String label = tab.label;
                    g.centeredText(font, label, x + tabWidth / 2, y + 5, current ? PAPER : 0xffbfb3c7);
                }
            });
        }
    }

    private void addCastMode() {
        int x = px(153);
        int y = py(154);
        castMode = addRenderableWidget(new Entry(x, y, span(153,283), 15, Component.literal("Standard cast"), button -> {
            if (selected != null && selected.toggleablePassive()) {
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
                        new dev.maxmod.MagicNetwork.PassiveChoice(selected.ordinal(),
                                !MagicClient.enabledPassives.get(selected.ordinal())));
            } else if (selected==Spell.DJINN_EQUIP_AMON) MagicClient.cycleAmonStart();
            else if (dev.maxmod.FormColors.supports(selected)) MagicClient.cycleFormColor(selected);
            else selectedAlternate = !selectedAlternate;
            refreshRows();
        }) {
            @Override
            protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
                control(g, x, y, 130, 15, active, selectedAlternate || isHoveredOrFocused());
                g.centeredText(font, getMessage(), x + 65, y + 4, selectedAlternate ? GOLD : PAPER);
            }
        });
    }

    private Button loadouts;

    private void addLoadoutsLink() {
        loadouts = addRenderableWidget(themed(Button.builder(Component.empty(),
                ignored -> navigation.show(MatrixNavigation.Section.LOADOUTS))
                .bounds(px(13), py(206), span(13,179), 17)));
        refreshLoadoutsLink();
    }

    private void refreshLoadoutsLink() {
        loadouts.setMessage(Component.literal("Loadouts · Active set " + (MagicClient.preset() + 1)));
    }

    @Override
    public void tick() {
        refreshLoadoutsLink();
        refreshFlameProfile();
        refreshRows();
    }

    private void refreshFlameProfile() {
        flameProfile.visible = MagicClient.knows(Spell.BLACK_FLAME_ATTUNEMENT) && selected != null
                && (selected.blackFlameAlternate() || selected == Spell.INFERNAL_MANIFESTATION
                || selected == Spell.BLACK_INFERNAL_MANIFESTATION);
        flameProfile.setMessage(Component.literal(MagicClient.blackFireProfile ? "Black Flame" : "Normal Fire"));
    }

    private Spell spellAt(int row) {
        int index = (compactTechniques()?page:page*LEGACY_ROWS)+row;
        return index < spells.length ? spells[index] : null;
    }

    private void refreshRows() {

        spells = spellsFor(category, filter);
        boolean combat=category==Spell.Category.COMBAT;
        if(deliveryFilter!=null){
            deliveryFilter.active=deliveryFilter.visible=combat;
            deliveryFilter.setTooltip(Tooltip.create(Component.literal("Delivery: "+delivery.name()+" · Click to cycle")));
        }
        if(roleFilter!=null){
            roleFilter.active=roleFilter.visible=combat;
            roleFilter.setTooltip(Tooltip.create(Component.literal("Combat role: "+role.name()+" · Click to cycle")));
        }
        if(combat)spells=Arrays.stream(spells)
                .filter(spell->delivery==dev.maxmod.CombatClassification.Delivery.ALL||dev.maxmod.CombatClassification.delivery(spell)==delivery)
                .filter(spell->role==dev.maxmod.CombatClassification.Role.ALL||dev.maxmod.CombatClassification.role(spell)==role)
                .toArray(Spell[]::new);
        refreshDisciplines();
        if (favoritesOnly) spells = Arrays.stream(spells)
                .filter(spell -> MatrixTheme.get().favorites.contains(spell.id)).toArray(Spell[]::new);
        if (!query.isBlank()) {
            String term = query.strip().toLowerCase(Locale.ROOT);
            spells = Arrays.stream(spells)
                    .filter(spell -> MagicClient.spellName(spell).getString().toLowerCase(Locale.ROOT).contains(term))
                    .toArray(Spell[]::new);
        }
        classProgress.visible = category == Spell.Category.CLASS && MagicClient.playerClass() != null;
        page = Math.clamp(page, 0, pageCount() - 1);
        if (section == MatrixNavigation.Section.TECHNIQUES) {
            lastCategory = category;
            lastFilter = filter;
            lastPage = page;
        }
        if (selected != null && (!visibleIn(selected,category) || !Arrays.asList(spells).contains(selected))) {selected = null;selectedAlternate=false;}
        for (int i = 0; i < rows.length; i++) {
            Entry row = rows[i];
            if(row==null)continue;
            Spell spell = i<rowCount()?spellAt(i):null;
            row.visible = spell != null;
            row.active = spell != null && MagicClient.knows(spell);
            if (spell != null && !row.getMessage().equals(MagicClient.spellName(spell))) {
                row.setMessage(MagicClient.spellName(spell));
                row.setTooltip(Tooltip.create(Component.literal((spell.schoolLabel().equals(spell.element().label) ? spell.schoolLabel() : spell.schoolLabel() + " · " + spell.element().label)
                        + "\n" + MagicClient.spellDescription(spell) + "\n" + TechniqueProgression.forSpell(spell).objective().label + (compactTechniques()?inspectorTooltip(spell):""))));
            }
        }
        if (castMode != null) {
            AlternateCast alternate = selected == null ? null : AlternateCast.forSpell(selected);
            boolean color = dev.maxmod.FormColors.supports(selected);
            boolean passive = selected != null && selected.toggleablePassive();
            boolean amon=selected==Spell.DJINN_EQUIP_AMON && MagicClient.knows(selected);
            castMode.visible = amon || passive || color || alternate != null && (selected == Spell.INFERNAL_MANIFESTATION ? MagicClient.knows(Spell.BLACK_FLAME_ATTUNEMENT) : (selected == Spell.FLOWING_RED_SCALES || selected == Spell.AMOL_AL_BADOR_SAIQA)
                    ? selected.disciplineMasteryRank(MagicClient.masteryUses(selected)) == 5 : selected == Spell.HEILIG_BOGEN || AlternateCast.kaguneStanceOrTrap(selected) || selected.masteryRank(MagicClient.masteryUses(selected)) == 3)
                    && (!selected.blackFlameAlternate() || selected == Spell.FIREBALL
                            || MagicClient.knows(Spell.BLACK_FLAME_ATTUNEMENT));
            castMode.active = castMode.visible;
            if (passive) {
                castMode.setMessage(Component.literal(MagicClient.enabledPassives.get(selected.ordinal()) ? "Passive enabled" : "Passive disabled"));
                castMode.setTooltip(Tooltip.create(Component.literal("Toggle this learned passive")));
            } else if (amon) {
                selectedAlternate=false;
                castMode.setMessage(Component.literal(font.plainSubstrByWidth("Start · "+dev.maxmod.AmonEquipCycle.label(MagicClient.amonStart()),121)));
                castMode.setTooltip(Tooltip.create(Component.literal("Alt Cast: choose the first unlocked Djinn Equip stage. Normal cast equips/restores; sneak-cast advances; sneak + back switches swords in Partial/Full Equip.")));
            } else if (color) {
                castMode.setMessage(Component.literal("Color · " + dev.maxmod.FormColors.name(selected,MagicClient.formColor(selected))));
                castMode.setTooltip(Tooltip.create(Component.literal("Cycle form color")));
            } else if (castMode.visible) {
                String label = cinderMine(selected) ? "Cinder Mine" : alternate.label;
                String detail = cinderMine(selected) ? "Plant an ember that bursts near hostile mobs." : alternate.description;
                castMode.setMessage(Component.literal(selectedAlternate ? font.plainSubstrByWidth(label, 121) : "Standard cast"));
                castMode.setTooltip(Tooltip.create(Component.literal(label + " · " + detail + "\nStandard and alternate casts can use separate keys.")));
            } else selectedAlternate = false;
        }
        updateDodgeSlots();
        if (previousPage != null) previousPage.active = page > 0;
        if (nextPage != null) nextPage.active = page + 1 < pageCount();
        if (previousPage != null) previousPage.visible = pageCount() > 1;
        if (nextPage != null) nextPage.visible = pageCount() > 1;
    }

    private int pageCount() {
        return compactTechniques()?Math.max(1,spells.length-rowCount()+1):Math.max(1,(spells.length+LEGACY_ROWS-1)/LEGACY_ROWS);
    }

    private Entry addPageButton(int x, int direction, String arrow, String name) {
        return addRenderableWidget(new Entry(x, top + 6, 17, 15, Component.literal(name),
                entry -> turnPage(compactTechniques()?direction*rowCount():direction)) {
            @Override
            protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick) {
                int y = getY();
                control(graphics, x, y, getWidth(), getHeight(), active, isHoveredOrFocused());
                graphics.centeredText(font, arrow, x + 8, y + 4, active ? GOLD : 0xff766677);
            }
        });
    }

    private boolean turnPage(int direction) {
        int next = Math.clamp(page+direction,0,pageCount()-1);
        if (next==page) return false;
        page = next;
        refreshRows();
        return true;
    }

    @Override
    public boolean matrixMouseScrolled(double x, double y, double horizontal, double vertical) {
        if (dropdown.scroll(vertical)) return true;
        if(compactTechniques()&&x>=px(13)&&x<px(78)&&y>=top+52&&y<py(150)&&vertical!=0){
            disciplineOffset=Math.clamp(disciplineOffset+(vertical>0?-1:1),0,Math.max(0,disciplineChoices.size()-disciplineCount()));
            refreshDisciplines();return true;
        }
        if (vertical != 0 && turnPage(vertical > 0 ? -1 : 1)) return true;
        return super.matrixMouseScrolled(x, y, horizontal, vertical);
    }

    private void addSlots() {
        for (int i = 0; i < Spell.SLOT_COUNT; i++) {
            int slot = i;
            int x = px(13) + i * slotStride();
            int y = py(174);
            normalSlots[i]=addRenderableWidget(new Entry(x, y, slotWidth(), 24, Component.literal("Cast slot " + MagicClient.label(slot)),
                    button -> assign(slot)) {
                @Override
                protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
                    if(!MagicClient.abilitySlotUnlocked(slot)){
                        control(g,x,y,slotWidth(),24,false,isHoveredOrFocused());
                        String requirement=slot==0?"Origin":Integer.bitCount(dev.maxmod.SlotProgression.earnedTierMask(minecraft.player))+"/"+slot+" tiers";
                        g.centeredText(font,"Locked",x+slotWidth()/2,y+3,MUTED);
                        g.centeredText(font,requirement,x+slotWidth()/2,y+13,GOLD);
                        return;
                    }
                    Spell bound = MagicClient.spell(slot);
                    int color = bound == null ? 0xff6a5768 : 0xff000000 | bound.color;
                    control(g, x, y, slotWidth(), 24, active, isHoveredOrFocused());
                    g.fill(x, y + 23, x + slotWidth(), y + 24, color);
                    g.text(font, font.plainSubstrByWidth(MagicClient.label(slot), 24), x + 5, y + 8, PAPER, false);
                    if (MagicClient.vowBlocks(slot)) g.text(font, "Vow", x + 25, y + 8, GOLD, false);
                    if (bound != null) g.item(MagicClient.icon(bound), x + slotWidth()-19, y + 4);
                    if (MagicClient.alternate(slot)) g.text(font, "A", x + 24, y + 8, GOLD, false);
                }

                @Override
                public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
                    if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT && isMouseOver(event.x(), event.y())) {
                        MagicClient.bind(slot, null);
                        return true;
                    }
                    return super.mouseClicked(event, doubleClick);
                }
            });
        }
        dodgeSlot=addRenderableWidget(new Entry(px(13),py(174),span(13,283),24,Component.literal("Dodge slot"),button->{
            if(selected!=null&&selected.movementDash()&&MagicClient.knows(selected))
                MagicClient.chooseDodge(selected,selectedAlternate);
        }){
            @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float tick){
                control(g,getX(),getY(),getWidth(),getHeight(),active,isHoveredOrFocused());
                Spell bound=MagicClient.dodgeSpell();
                String name=bound==null?"Basic Dodge":MagicClient.spellName(bound).getString()+(MagicClient.dodgeAlternate()?" · Alt":"");
                g.text(font,MagicClient.dodgeLabel()+" · "+name,getX()+7,getY()+8,PAPER,false);
                if(bound!=null)g.item(MagicClient.icon(bound),getX()+getWidth()-22,getY()+4);
            }
            @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event,boolean doubleClick){
                if(event.button()==GLFW.GLFW_MOUSE_BUTTON_RIGHT&&isMouseOver(event.x(),event.y())){
                    MagicClient.chooseDodge(null,false);return true;
                }
                return super.mouseClicked(event,doubleClick);
            }
        });
        dodgeSlot.setTooltip(Tooltip.create(Component.literal("Select a learned dodge and click to equip. Right-click for Basic Dodge.")));
        updateDodgeSlots();
    }
    private void updateDodgeSlots(){
        boolean dodge=category==Spell.Category.DODGE;
        for(int i=0;i<normalSlots.length;i++){
            Entry entry=normalSlots[i];if(entry==null)continue;
            entry.visible=!dodge;entry.active=MagicClient.abilitySlotUnlocked(i);
            entry.setTooltip(Tooltip.create(Component.literal(entry.active?"Cast slot "+(i+1):dev.maxmod.SlotProgression.abilityRequirement(minecraft.player,i))));
        }
        if(dodgeSlot!=null)dodgeSlot.visible=dodge;
    }

    private void assign(int slot) {
        if(category==Spell.Category.DODGE){if(selected!=null&&selected.movementDash())MagicClient.chooseDodge(selected,selectedAlternate);return;}
        if (selected != null && !selected.passive() && MagicClient.knows(selected) && !MagicClient.vowBlocks(slot))
            MagicClient.bind(slot, selected, selectedAlternate);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (dropdown.key(event, this::selectFilter)) return true;
        if (search != null && search.isFocused() && event.key() != GLFW.GLFW_KEY_ESCAPE) return super.keyPressed(event);
        int code = event.key();
        if (code == GLFW.GLFW_KEY_PAGE_UP && turnPage(-1)
                || code == GLFW.GLFW_KEY_PAGE_DOWN && turnPage(1)) return true;
        if (MagicClient.isBookKey(event)) {
            onClose();
            return true;
        }
        if(selected!=null&&category==Spell.Category.DODGE&&MagicClient.isDodgeKey(event)){
            MagicClient.chooseDodge(selected,selectedAlternate);return true;
        }
        if (selected != null) {
            for (int i = 0; i < Spell.SLOT_COUNT; i++) {
                if (MagicClient.KEYS[i].matches(event)) {
                    assign(i);
                    return true;
                }
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public void matrixExtractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
        matrixBackground(g, left, top, matrixContentWidth(), matrixContentHeight());
        if (search == null) g.text(font, title, left + 13, top + 10, PAPER, false);
        if (pageCount() > 1) {
            String position=compactTechniques()?(page+1)+"–"+Math.min(spells.length,page+rowCount())+"/"+spells.length:(page+1)+" / "+pageCount();
            position=font.plainSubstrByWidth(position,Math.max(12,px(266)-px(213)-21));
            g.centeredText(font, position, (px(213)+17+px(266))/2, top + 10, PAPER);
        }
        g.horizontalLine(px(13), px(282), top + 47, GOLD);
        g.horizontalLine(px(13), px(282), py(150), GOLD);
        if(compactTechniques()){
            drawInspector(g);
            if(spells.length==0)g.text(font,"No matches",rowLeft()+4,top+62,MUTED,false);
        }
        if (spells.length == 0 && !compactTechniques()) g.centeredText(font, query.isBlank() ? "No learned techniques here" : "No matching learned techniques",
                left + PANEL_WIDTH / 2, top + 93, 0xffbfb3c7);
        if (category == Spell.Category.CLASS && MagicClient.playerClass() != null) {
            int level = MagicClient.classLevel();
            String xp = level == dev.maxmod.PlayerClass.MAX_LEVEL ? "" :
                    " · " + MagicClient.classXp() + "/" + dev.maxmod.PlayerClass.xpNeeded(level) + " XP";
            g.text(font, MagicClient.playerClass().label + " · Lv " + level + xp, px(13), py(158), PAPER, false);
        } else if (selected != null && MagicClient.knows(selected)) {
            int uses = MagicClient.masteryUses(selected);
            int rank = selected.disciplineMasteryRank(uses);
            String label = switch (rank) {
                case 2 -> "Practiced";
                case 3 -> "Proficient";
                case 4 -> "Mastered";
                case 5 -> "Perfected";
                default -> "Learned";
            };
            int goal = rank == 4 ? selected.perfectedGoal() : selected.masteryMilestone(uses);
            String objective = "credits";
            String detail = "M" + rank + " " + (rank == 5 ? label : label + " · " + uses + "/" + goal + " " + objective);
            if (rank >= 4 && selected == Spell.BLACK_FLASH && !castMode.visible) detail += " · Next hit triggers";
            if ((selected.school() == Spell.School.BLOOD || selected.school() == Spell.School.KAGUNE)
                    && MagicClient.bloodVitalityLabel() != null)
                detail += " · " + MagicClient.bloodVitalityLabel();
            int recovery = MagicClient.cooldown(selected);
            g.text(font, font.plainSubstrByWidth(detail, recovery > 0 && !castMode.visible ? 190 : 270),
                    px(13), py(158), rank >= 4 ? GOLD : PAPER, false);
            if (recovery > 0 && !castMode.visible) {
                String display = String.format(java.util.Locale.ROOT, "%.1fs cooldown", recovery / 20.0);
                g.text(font, display, px(283) - font.width(display), py(158), 0xffc1a9b7, false);
            }
        }
    }

    private String inspectorTooltip(Spell spell){
        var progress=TechniqueProgression.forSpell(spell);
        int uses=MagicClient.masteryUses(spell);
        StringBuilder text=new StringBuilder("\nRegistry cooldown: "+String.format(Locale.ROOT,"%.2fs",spell.cooldown/20d));
        text.append("\nMastery-only cooldown: ").append(String.format(Locale.ROOT,"%.2fs",spell.cooldownAt(spell.recoveryRank(uses))/20d));
        text.append("\nMastery credits: ").append(uses);
        if(spell.meleeCoating())text.append(spell==Spell.EXPLOSIVE_TOUCH?"\nAlternate melee mode replaces the active coating.":"\nMelee coating · replaces other active coatings.");
        if(spell.displayCategory()==Spell.Category.COMBAT)text.append("\nDelivery: ").append(dev.maxmod.CombatClassification.delivery(spell)).append(" · Role: ").append(dev.maxmod.CombatClassification.role(spell));
        for(var req:progress.requirements())text.append("\nRequires ").append(MagicClient.spellName(req.spell()).getString()).append(" · ").append(req.credits()).append(" credits");
        for(var req:progress.alternatives())text.append("\nAlternative: ").append(MagicClient.spellName(req.spell()).getString()).append(" · ").append(req.credits()).append(" credits");
        var alternate=AlternateCast.forSpell(spell);
        if(alternate!=null)text.append("\nAlternate: ").append(alternate.label).append(" · ").append(alternate.description);
        if(spell.chargeTicks()>0)text.append("\nRegistered maximum charge: ").append(spell.chargeTicks()/20d).append("s");
        var form=formProfile(spell);
        var timing=spell==Spell.GUM_GEARS?dev.maxmod.FormBalance.gearTiming(formStage(spell)):spell==Spell.SUSANO_FORM?dev.maxmod.FormBalance.susanooTiming(formStage(spell)):dev.maxmod.FormBalance.timing(spell);
        if(spell==Spell.FLOWING_RED_SCALES)text.append("\nResource-driven burst · 2s recovery · Upkeep increases after 5/10/15s · Pressure clears after up to 8s outside the form. M5 Stack: +35% movement, +25% attack speed, +20% melee, +15% Blood power, +20% cast/dodge speed, 10% resistance (PvP power reduced).");
        if(timing!=null){int mastery=spell.disciplineMasteryRank(uses);text.append("\nForm duration: ").append(timing.durationTicks(mastery)/20d).append("s · Recovery: ").append(timing.recoveryTicks(mastery)/20d).append("s (before accessories/vows)");}
        if(form!=null){
            var stat=form.stats(formRank(spell,spell.disciplineMasteryRank(uses)));
            String[] names={"Power","Defense","Mobility","Coverage","Efficiency"};
            text.append("\n").append(form.label()).append(" · ").append(form.tier()).append(liveProfile(spell)!=null?" active profile":" preview profile");
            if(previewCount(spell)>1)text.append("\nClick profile header to cycle; right-click to reset.");
            for(int i=0;i<5;i++)text.append("\n").append(names[i]).append(": ").append(String.format(Locale.ROOT,"%.2f/%d",stat.axis(i),spell==Spell.GOD_OF_SPEED&&i==2?18:5));
            text.append("\n").append(form.feature());
        }
        return text.toString();
    }

    private void drawInspector(GuiGraphicsExtractor g){
        int x=px(188),y=top+52,w=span(188,283);
        g.fill(x,y,x+w,py(150)-2,0xff211d2f);
        if(selected==null){
            g.text(font,"Technique details",x+4,y+5,GOLD,false);
            g.text(font,"Select a move",x+4,y+19,MUTED,false);
            return;
        }
        Spell spell=selected;int uses=MagicClient.masteryUses(spell);
        int rank=spell.disciplineMasteryRank(uses);
        g.item(MagicClient.icon(spell),x+4,y+3);
        g.text(font,font.plainSubstrByWidth(MagicClient.spellName(spell).getString(),w-26),x+23,y+4,PAPER,false);
        var form=formProfile(spell);
        g.text(font,(form==null?spell.tier:form.tier()).name()+" · "+font.plainSubstrByWidth(spell.schoolLabel(),w-38),x+23,y+14,MUTED,false);
        if(form!=null){
            if(previewCount(spell)>1||liveProfile(spell)!=null)g.text(font,font.plainSubstrByWidth(form.label()+(previewCount(spell)>1?" ▸":""),w-8),x+4,y+21,GOLD,false);
            drawFormRadar(g,x,y,w,form,formRank(spell,rank));return;
        }
        mastery(g,x+4,y+25,rank);
        g.text(font,"M"+rank,x+45,y+25,GOLD,false);
        String cd=spell.cooldown==0?"Special / toggle":String.format(Locale.ROOT,"Base CD %.1fs",spell.cooldown/20d);
        g.text(font,font.plainSubstrByWidth(cd,w-8),x+4,y+37,PAPER,false);
        int remaining=MagicClient.remainingCooldown(spell);
        String timer=remaining>0?String.format(Locale.ROOT,"Ready in %.1fs",remaining/20d):"Ready";
        g.text(font,timer,x+4,y+47,MUTED,false);
        String detail=selectedAlternate&&AlternateCast.forSpell(spell)!=null?AlternateCast.forSpell(spell).description:MagicClient.spellDescription(spell);
        int detailLines=Math.max(3,(py(150)-y-61)/10);
        for(int line=0;line<detailLines&&!detail.isBlank();line++){
            String part=font.plainSubstrByWidth(detail,w-8);
            if(part.isEmpty())break;
            if(line==detailLines-1&&part.length()<detail.length())part=font.plainSubstrByWidth(part,w-15)+"…";
            g.text(font,part,x+4,y+58+line*10,MUTED,false);
            if(line<detailLines-1)detail=detail.substring(Math.min(part.length(),detail.length())).stripLeading();
        }
    }

    private int previewCount(Spell spell){
        if(spell==Spell.SUSANO_FORM)return Math.max(1,MagicClient.sharinganStatus.unlocked());
        if(spell==Spell.GUM_GEARS)return Math.max(1,MagicClient.gumUnlocked()-1);
        if(spell==Spell.PRIMORDIAL_TIDE)return 2;
        if (spell == Spell.REFINED_KAGUNE || spell == Spell.KAGUNE_DRAGON) return 2;
        if(spell==Spell.FLOWING_RED_SCALES)return spell.disciplineMasteryRank(MagicClient.masteryUses(spell))==5?2:1;
        return 1;
    }
    private int firstPreview(Spell spell){return spell==Spell.GUM_GEARS?2:1;}
    private boolean cycleFormPreview(Spell spell){
        int count=previewCount(spell);if(count<=1)return false;
        int first=firstPreview(spell);
        int stage=formStage(spell);
        previewForm=spell;previewStage=first+(stage-first+1)%count;return true;
    }
    private Spell liveProfile(Spell spell){
        if(previewForm==spell)return null;
        int ordinal=MagicClient.balanceForm.spell();
        if(ordinal<0||ordinal>=Spell.values().length)return null;
        Spell active=Spell.values()[ordinal];
        boolean fire=(spell==Spell.INFERNAL_MANIFESTATION||spell==Spell.BLACK_INFERNAL_MANIFESTATION)&&(active==Spell.INFERNAL_MANIFESTATION||active==Spell.BLACK_INFERNAL_MANIFESTATION);
        return active==spell||fire?active:null;
    }
    private int formRank(Spell spell,int fallback){return liveProfile(spell)==null?fallback:Math.clamp(MagicClient.balanceForm.mastery(),1,5);}
    private dev.maxmod.FormBalance.Profile formProfile(Spell spell){var live=liveProfile(spell);return dev.maxmod.FormBalance.profile(live==null?spell:live,formStage(spell));}
    private int formStage(Spell spell){
        if(liveProfile(spell)!=null)return MagicClient.balanceForm.stage();
        int stage=1;
        if(spell==Spell.SUSANO_FORM)stage=MagicClient.sharinganStatus.active()>0
                ?MagicClient.sharinganStatus.active():Math.max(1,MagicClient.sharinganStatus.unlocked());
        if(spell==Spell.GUM_GEARS){
            var player=net.minecraft.client.Minecraft.getInstance().player;
            stage=player==null?2:Math.max(2,MagicClient.gumGear(player.getId()));
        }
        if(previewForm==spell)stage=Math.clamp(previewStage,firstPreview(spell),firstPreview(spell)+previewCount(spell)-1);
        return stage;
    }
    private void drawFormRadar(GuiGraphicsExtractor g,int x,int y,int w,dev.maxmod.FormBalance.Profile profile,int rank){
        var stat=profile.stats(rank);
        boolean speedProfile=profile.label().equals("God of Speed");
        int cx=x+w/2,cy=y+60,radius=20;
        int[][] point=new int[5][2];
        for(int ring=1;ring<=5;ring++){
            for(int i=0;i<5;i++){double a=i*Math.PI*2/5;point[i][0]=cx+(int)Math.round(Math.sin(a)*radius*ring/5d);point[i][1]=cy-(int)Math.round(Math.cos(a)*radius*ring/5d);}
            for(int i=0;i<5;i++)radarLine(g,point[i][0],point[i][1],point[(i+1)%5][0],point[(i+1)%5][1],0xff564967);
        }
        String[] labels={"P","D","M","C","E"};
        for(int i=0;i<5;i++){
            double a=i*Math.PI*2/5;
            int lx=cx+(int)Math.round(Math.sin(a)*27),ly=cy-(int)Math.round(Math.cos(a)*27)-3;
            g.text(font,labels[i],lx-font.width(labels[i])/2,ly,MUTED,false);
            // Deliberately overshoot the shared five-point radar for this exceptional mobility profile.
            // God of Speed has a cosmetic one-point floor on the other axes.
            // Never modify the actual profile, tooltip values or stat total.
            double extent=speedProfile
                    ?(i==2?Math.min(1.60,stat.axis(i)/5d):Math.max(1d,stat.axis(i))/5d)
                    :stat.axis(i)/5d;
            point[i][0]=cx+(int)Math.round(Math.sin(a)*radius*extent);
            point[i][1]=cy-(int)Math.round(Math.cos(a)*radius*extent);
        }
        int color=0xff000000|profile.tier().color;
        // Scanline fill keeps the polygon legible without a custom render pipeline.
        int minY=java.util.Arrays.stream(point).mapToInt(p->p[1]).min().orElse(cy),maxY=java.util.Arrays.stream(point).mapToInt(p->p[1]).max().orElse(cy);
        for(int py=minY;py<=maxY;py++){
            double lo=Double.POSITIVE_INFINITY,hi=Double.NEGATIVE_INFINITY;
            for(int i=0;i<5;i++){int[] a=point[i],b=point[(i+1)%5];if((a[1]<=py&&b[1]>py)||(b[1]<=py&&a[1]>py)){double px=a[0]+(double)(py-a[1])*(b[0]-a[0])/(b[1]-a[1]);lo=Math.min(lo,px);hi=Math.max(hi,px);}}
            if(lo<=hi)g.fill((int)Math.ceil(lo),py,(int)Math.floor(hi)+1,py+1,0x50000000|profile.tier().color);
        }
        for(int i=0;i<5;i++){int[] a=point[i],b=point[(i+1)%5];radarLine(g,a[0],a[1],b[0],b[1],color);g.fill(a[0]-1,a[1]-1,a[0]+2,a[1]+2,color);}
        g.text(font,String.format(Locale.ROOT,"M%d · %.2f pts",rank,stat.total()),x+4,y+(speedProfile?89:84),color,false);
    }
    private static void radarLine(GuiGraphicsExtractor g,int x0,int y0,int x1,int y1,int color){
        int dx=Math.abs(x1-x0),sx=x0<x1?1:-1,dy=-Math.abs(y1-y0),sy=y0<y1?1:-1,err=dx+dy;
        while(true){g.fill(x0,y0,x0+1,y0+1,color);if(x0==x1&&y0==y1)break;int e=2*err;if(e>=dy){err+=dy;x0+=sx;}if(e<=dx){err+=dx;y0+=sy;}}
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private abstract static class Entry extends Button {
        Entry(int x, int y, int width, int height, Component name, OnPress press) {
            super(x, y, width, height, name, press, DEFAULT_NARRATION);
        }
    }
}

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
    private static final int SPELLS_PER_PAGE = 5;
    private static Spell.Category lastCategory = Spell.Category.COMBAT;
    private static String lastFilter;
    private static final java.util.EnumMap<Spell.Category,String> SECTION_FILTERS = new java.util.EnumMap<>(Spell.Category.class);
    private static int lastPage;
    private Spell.Category category;
    private final FilterDropdown<String> dropdown = new FilterDropdown<>(value -> value == null
            ? Component.translatable("screen.maxmod.matrix.all").getString() : value);
    private String filter = lastFilter;
    private Spell[] spells;
    private EditBox search;
    private String query = "";
    private boolean favoritesOnly, dragging, dragged;
    private Spell draggedSpell;
    private boolean draggedAlternate;
    private final Entry[] rows = new Entry[SPELLS_PER_PAGE];
    private int left;
    private int top;
    private Spell selected;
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
            default -> lastCategory;
        };
        if (section != MatrixNavigation.Section.TECHNIQUES) page = 0;
        filter = SECTION_FILTERS.get(category);
        spells = spellsFor(category, filter);
    }

    @Override
    protected void init() {
        super.init();
        if (!java.util.Objects.equals(filter,SECTION_FILTERS.get(category))) {
            filter=SECTION_FILTERS.get(category);page=0;selected=null;selectedAlternate=false;
        }
        dropdown.close();
        dragging = dragged = false;
        left = contentLeft();
        top = (height - PANEL_HEIGHT) / 2;
        if (section == MatrixNavigation.Section.TECHNIQUES) {
            search = field(left + 13, top + 6, 73, 15, Component.literal("Search techniques"));
            search.setHint(Component.literal("Search…"));
            search.setMaxLength(64);
            search.setValue(query);
            search.setResponder(value -> {
                query = value;
                page = 0;
                refreshRows();
            });
            addRenderableWidget(search);
        }
        for (int index = 0; index < SPELLS_PER_PAGE; index++) {
            int row = index;
            int y = top + 52 + 19 * index;
            rows[index] = addRenderableWidget(new Entry(left + 13, y, 270, 18, Component.empty(),
                    button -> {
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
                    boolean focused = active && (isHoveredOrFocused() || selected == spell);
                    g.fill(x, y, x + getWidth(), y + 18, focused ? 0xff352e44 : 0xff211d2f);
                    g.fill(x, y, x + 2, y + 18, active ? color : 0xff52465d);
                    if (active) g.item(MagicClient.icon(spell), x + 6, y + 1);
                    String name = spell.school().label + " · " + MagicClient.spellName(spell).getString();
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
        previousPage = addPageButton(left + 213, -1, "<", "Previous page");
        nextPage = addPageButton(left + 266, 1, ">", "Next page");
        if (section == MatrixNavigation.Section.TECHNIQUES) addCategoryTabs();
        if (section == MatrixNavigation.Section.TECHNIQUES) {
            var favorites = addRenderableWidget(themed(Button.builder(Component.literal(favoritesOnly ? "★" : "☆"), button -> {
                favoritesOnly = !favoritesOnly;
                button.setMessage(Component.literal(favoritesOnly ? "★" : "☆"));
                page = 0;
                refreshRows();
            }).bounds(left + 263, top + 206, 20, 17)));
            favorites.setTooltip(Tooltip.create(Component.literal("Show favorites · Right-click a technique to favorite it")));
        }
        addFilter(left + 90, 111, "Filter techniques", () -> filter == null
                        ? Component.translatable("screen.maxmod.matrix.all").getString() : filter,
                () -> dropdown.toggle(left + 90, top + 21, 111, filters(), filter));
        classProgress = addRenderableWidget(new Entry(left + 207, top + 153, 76, 16, Component.literal("Progression"),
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
                .bounds(left + 181, top + 206, 78, 17)));
        flameProfile.setTooltip(Tooltip.create(Component.literal("Change Flame type. An active awakening keeps its original timer.")));
        refreshFlameProfile();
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
                .flatMap(spell -> java.util.stream.Stream.of(spell.school().label, spell.element().label))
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
                .filter(spell -> filter == null || filter.equals(spell.school().label) || filter.equals(spell.element().label))
                .sorted(Comparator.comparing(spell -> spell.tier)).toArray(Spell[]::new);
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int x, int y, float tick) {
        super.extractRenderState(g, dropdown.isOpen() ? -1 : x, dropdown.isOpen() ? -1 : y, tick);
        dropdown.draw(g, font, x, y, filter);
        if (dragging && dragged) g.item(MagicClient.icon(draggedSpell), x - 8, y - 8);
    }

    @Override public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        if (dropdown.click(event.x(), event.y(), this::selectFilter)) return true;
        int localY = (int) Math.floor(event.y() - top - 52);
        if (!dropdown.isOpen() && event.x() >= left + 13 && event.x() < left + 283
                && localY >= 0 && localY < 19 * SPELLS_PER_PAGE && localY % 19 < 18) {
            Spell spell = spellAt(localY / 19);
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
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseDragged(net.minecraft.client.input.MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.mouseDragged(event, dx, dy);
        dragged = true;
        return true;
    }

    @Override public boolean mouseReleased(net.minecraft.client.input.MouseButtonEvent event) {
        if (dragging && event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            dragging = false;
            int localX = (int) Math.floor(event.x() - left - 13);
            if(dragged&&category==Spell.Category.DODGE&&localX>=0&&localX<270&&event.y()>=top+174&&event.y()<top+198){
                if(draggedSpell!=null&&draggedSpell.movementDash())MagicClient.chooseDodge(draggedSpell,draggedAlternate);
                return true;
            }
            if (dragged && localX >= 0 && localX < 55 * Spell.SLOT_COUNT && localX % 55 < 50
                    && event.y() >= top + 174 && event.y() < top + 198 && !MagicClient.vowBlocks(localX / 55))
                MagicClient.bind(localX / 55, draggedSpell, draggedAlternate);
        }
        return super.mouseReleased(event);
    }

    private void selectFilter(String value) {
        filter = value;
        if(value==null)SECTION_FILTERS.remove(category);else SECTION_FILTERS.put(category,value);
        if(section==MatrixNavigation.Section.TECHNIQUES)lastFilter=value;
        page = 0;
        selected = null;
        refreshRows();
    }

    private static boolean cinderMine(Spell spell) {
        return spell == Spell.FIREBALL && !MagicClient.knows(Spell.BLACK_FLAME_ATTUNEMENT);
    }

    private void addCategoryTabs() {
        int count = dev.maxmod.PlayerClass.ENABLED ? 6 : 5;
        int index = 0;
        for (Spell.Category tab : Spell.Category.values()) {
            if (!dev.maxmod.PlayerClass.ENABLED && tab == Spell.Category.CLASS) continue;
            if (tab == Spell.Category.PASSIVES || tab == Spell.Category.FORMS) continue;
            int stride = 270 / count;
            int tabWidth = stride - 1;
            int x = left + 13 + index++ * stride;
            int y = top + 25;
            addRenderableWidget(new Entry(x, y, tabWidth, 17, Component.literal(tab.label), button -> {
                category = tab;
                filter = SECTION_FILTERS.get(tab);
                dropdown.close();
                page = 0;
                selected = null;
                refreshRows();
            }) {
                @Override
                protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
                    boolean current = category == tab;
                    control(g, x, y, tabWidth, 17, true, current || isHoveredOrFocused());
                    String label = tab == Spell.Category.ULTIMATES && font.width(tab.label) > tabWidth - 3
                            ? "Ultimate" : tab.label;
                    g.centeredText(font, label, x + tabWidth / 2, y + 5, current ? PAPER : 0xffbfb3c7);
                }
            });
        }
    }

    private void addCastMode() {
        int x = left + 153;
        int y = top + 154;
        castMode = addRenderableWidget(new Entry(x, y, 130, 15, Component.literal("Standard cast"), button -> {
            if (selected != null && selected.toggleablePassive()) {
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
                        new dev.maxmod.MagicNetwork.PassiveChoice(selected.ordinal(),
                                !MagicClient.enabledPassives.get(selected.ordinal())));
            } else if (dev.maxmod.FormColors.supports(selected)) MagicClient.cycleFormColor(selected);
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
                .bounds(left + 13, top + 206, 166, 17)));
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
        int index = page * SPELLS_PER_PAGE + row;
        return index < spells.length ? spells[index] : null;
    }

    private void refreshRows() {

        spells = spellsFor(category, filter);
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
            Spell spell = spellAt(i);
            Entry row = rows[i];
            row.visible = spell != null;
            row.active = spell != null && MagicClient.knows(spell);
            if (spell != null && !row.getMessage().equals(MagicClient.spellName(spell))) {
                row.setMessage(MagicClient.spellName(spell));
                row.setTooltip(Tooltip.create(Component.literal((spell.school().label.equals(spell.element().label) ? spell.school().label : spell.school().label + " · " + spell.element().label)
                        + "\n" + MagicClient.spellDescription(spell) + "\n" + TechniqueProgression.forSpell(spell).objective().label)));
            }
        }
        if (castMode != null) {
            AlternateCast alternate = selected == null ? null : AlternateCast.forSpell(selected);
            boolean color = dev.maxmod.FormColors.supports(selected);
            boolean passive = selected != null && selected.toggleablePassive();
            castMode.visible = passive || color || alternate != null && (selected == Spell.INFERNAL_MANIFESTATION ? MagicClient.knows(Spell.BLACK_FLAME_ATTUNEMENT) : selected == Spell.CENTIPEDE
                    ? selected.disciplineMasteryRank(MagicClient.masteryUses(selected)) == 5 : selected == Spell.HEILIG_BOGEN || selected.masteryRank(MagicClient.masteryUses(selected)) == 3)
                    && (!selected.blackFlameAlternate() || selected == Spell.FIREBALL
                            || MagicClient.knows(Spell.BLACK_FLAME_ATTUNEMENT));
            castMode.active = castMode.visible;
            if (passive) {
                castMode.setMessage(Component.literal(MagicClient.enabledPassives.get(selected.ordinal()) ? "Passive enabled" : "Passive disabled"));
                castMode.setTooltip(Tooltip.create(Component.literal("Toggle this learned passive")));
            } else if (color) {
                castMode.setMessage(Component.literal("Color · " + dev.maxmod.FormColors.name(MagicClient.formColor(selected))));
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
        return Math.max(1, (spells.length + SPELLS_PER_PAGE - 1) / SPELLS_PER_PAGE);
    }

    private Entry addPageButton(int x, int direction, String arrow, String name) {
        return addRenderableWidget(new Entry(x, top + 6, 17, 15, Component.literal(name),
                entry -> turnPage(direction)) {
            @Override
            protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tick) {
                int y = getY();
                control(graphics, x, y, getWidth(), getHeight(), active, isHoveredOrFocused());
                graphics.centeredText(font, arrow, x + 8, y + 4, active ? GOLD : 0xff766677);
            }
        });
    }

    private boolean turnPage(int direction) {
        int next = page + direction;
        if (next < 0 || next >= pageCount()) return false;
        page = next;
        refreshRows();
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (dropdown.scroll(vertical)) return true;
        if (vertical != 0 && turnPage(vertical > 0 ? -1 : 1)) return true;
        return super.mouseScrolled(x, y, horizontal, vertical);
    }

    private void addSlots() {
        for (int i = 0; i < Spell.SLOT_COUNT; i++) {
            int slot = i;
            int x = left + 13 + i * 55;
            int y = top + 174;
            normalSlots[i]=addRenderableWidget(new Entry(x, y, 50, 24, Component.literal("Cast slot " + MagicClient.label(slot)),
                    button -> assign(slot)) {
                @Override
                protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
                    Spell bound = MagicClient.spell(slot);
                    int color = bound == null ? 0xff6a5768 : 0xff000000 | bound.color;
                    control(g, x, y, 50, 24, active, isHoveredOrFocused());
                    g.fill(x, y + 23, x + 50, y + 24, color);
                    g.text(font, font.plainSubstrByWidth(MagicClient.label(slot), 24), x + 5, y + 8, PAPER, false);
                    if (MagicClient.vowBlocks(slot)) g.text(font, "Vow", x + 25, y + 8, GOLD, false);
                    if (bound != null) g.item(MagicClient.icon(bound), x + 31, y + 4);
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
        dodgeSlot=addRenderableWidget(new Entry(left+13,top+174,270,24,Component.literal("Dodge slot"),button->{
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
        for(Entry entry:normalSlots)if(entry!=null)entry.visible=!dodge;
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
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
        matrixBackground(g, left, top, PANEL_WIDTH, PANEL_HEIGHT);
        if (search == null) g.text(font, title, left + 13, top + 10, PAPER, false);
        if (pageCount() > 1) {
            g.centeredText(font, (page + 1) + " / " + pageCount(), left + 248, top + 10, PAPER);
        }
        g.horizontalLine(left + 13, left + 282, top + 47, GOLD);
        g.horizontalLine(left + 13, left + 282, top + 150, GOLD);
        if (spells.length == 0) g.centeredText(font, query.isBlank() ? "No learned techniques here" : "No matching learned techniques",
                left + PANEL_WIDTH / 2, top + 93, 0xffbfb3c7);
        if (category == Spell.Category.CLASS && MagicClient.playerClass() != null) {
            int level = MagicClient.classLevel();
            String xp = level == dev.maxmod.PlayerClass.MAX_LEVEL ? "" :
                    " · " + MagicClient.classXp() + "/" + dev.maxmod.PlayerClass.xpNeeded(level) + " XP";
            g.text(font, MagicClient.playerClass().label + " · Lv " + level + xp, left + 13, top + 158, PAPER, false);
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
                    left + 13, top + 158, rank >= 4 ? GOLD : PAPER, false);
            if (recovery > 0 && !castMode.visible) {
                String display = String.format(java.util.Locale.ROOT, "%.1fs cooldown", recovery / 20.0);
                g.text(font, display, left + 283 - font.width(display), top + 158, 0xffc1a9b7, false);
            }
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private abstract static class Entry extends Button {
        Entry(int x, int y, int width, int height, Component name, OnPress press) {
            super(x, y, width, height, name, press, DEFAULT_NARRATION);
        }
    }
}

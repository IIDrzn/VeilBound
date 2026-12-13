package dev.maxmod.client;

import dev.maxmod.AccessoryRolls;
import dev.maxmod.AccessoryRolls.Stat;
import dev.maxmod.MatrixStorage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import dev.maxmod.MatrixStorage.Action;
import dev.maxmod.MatrixStorage.State;
import dev.maxmod.MatrixStorage.Vault;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.lwjgl.glfw.GLFW;

final class MatrixStorageScreen extends MatrixScreen {
    private static final int HEIGHT = 234;
    private static final int CELL = 18;
    private static final int COLUMNS = 9;
    private final Vault vault;
    private int left, top, page;
    private State state;
    private boolean pending;
    private Slot selected, dragging;
    private int startX, startY;
    private boolean moved;
    private Button previous, next, transfer, equipment, claimAll, refundWish, masteryCredits, superSummon;
    private Button bonusPrevious, bonusNext, previewToggle;
    private static final int BONUS_ROWS = 4;
    private boolean showModel;
    private int bonusPage;
    private List<BonusPage> bonusPages = List.of();

    private record StatEntry(Stat stat, int amount, int cap) {}
    private record BonusPage(boolean physical, List<StatEntry> entries) {}

    private enum Area { STORAGE, INVENTORY, WORN }
    private record Slot(Area area, int index) {}

    MatrixStorageScreen(MatrixNavigation navigation, MatrixNavigation.Section section, Vault vault) {
        super(navigation, section, Component.literal(section.label));
        this.vault = vault;
    }

    void open() {
        selected = dragging = null;
        send(Action.OPEN, page);
    }

    @Override protected void init() {
        super.init();
        left = contentLeft();
        top = topFor(HEIGHT);
        previous = button("‹", 228, 8, 26, () -> send(Action.OPEN, page - 1));
        next = button("›", 258, 8, 26, () -> send(Action.OPEN, page + 1));
        transfer = button("Transfer", 12, 205, 81, () -> sendFor(selected, transferAction(selected)));
        equipment = button("Equip", 97, 205, 81, () -> sendFor(selected, equipmentAction(selected)));
        equipment.visible = vault == Vault.ACCESSORIES;
        if(vault == Vault.REWARDS){
            claimAll=button("Claim All",186,76,98,()->send(Action.CLAIM_ALL,0));
            refundWish=button("Refunded wish",186,97,98,()->send(Action.REFUND_WISH,0));
            masteryCredits=button("Mastery credits",186,151,98,()->send(Action.MASTERY_CREDITS,0));
            button("Reopen wish",186,174,98,()->send(Action.REOPEN_WISH,0));
        }
        if (vault == Vault.ACCESSORIES) {
            previewToggle = addRenderableWidget(themed(Button.builder(Component.literal("3D"), ignored -> {
                showModel = !showModel;
                tick();
            }).bounds(left + 260, top + 109, 28, 17)));
            bonusPrevious = addRenderableWidget(themed(Button.builder(Component.literal("‹"), ignored -> {
                bonusPage = Math.max(0, bonusPage - 1);
                tick();
            }).bounds(left + 186, top + 190, 15, 15)));
            bonusNext = addRenderableWidget(themed(Button.builder(Component.literal("›"), ignored -> {
                bonusPage = Math.min(Math.max(0, bonusPages.size() - 1), bonusPage + 1);
                tick();
            }).bounds(left + 269, top + 190, 15, 15)));
        }
        if (vault == Vault.RELICS){
            button("Veil Archive",186,97,98,()->navigation.show(MatrixNavigation.Section.ARCHIVE));
            superSummon=button("Summon Super",186,151,98,()->send(Action.SUPER_SUMMON,0));
        }
        tick();
    }

    private Button button(String label, int x, int y, int width, Runnable task) {
        return addRenderableWidget(themed(Button.builder(Component.literal(label), ignored -> task.run())
                .bounds(left + x, top + y, width, 18)));
    }

    @Override public void tick() {
        boolean ready = ready();
        previous.active = ready && page > 0;
        next.active = ready && page + 1 < pages();
        Action primary = transferAction(selected);
        Action secondary = equipmentAction(selected);
        transfer.setMessage(Component.literal(primary == null ? (vault == Vault.REWARDS ? "Claim" : "Transfer") : switch (primary) {
            case DEPOSIT -> "Deposit";
            case WITHDRAW -> vault == Vault.REWARDS ? "Claim" : "Withdraw";
            case STOW_WORN -> "Store worn";
            default -> "Transfer";
        }));
        equipment.setMessage(Component.literal(secondary == Action.UNEQUIP ? "Unequip" : "Equip"));
        transfer.active = ready && primary != null;
        equipment.active = ready && secondary != null;
        if(claimAll!=null){claimAll.active=ready && state.count()>0;refundWish.active=ready;masteryCredits.active=ready;}
        if(superSummon!=null)superSummon.active=ready;
        if (vault == Vault.ACCESSORIES && previewToggle != null) {
            previewToggle.setMessage(Component.literal(showModel ? "Stats" : "3D"));
            boolean visible = !showModel && ready && !bonusPages.isEmpty();
            bonusPrevious.visible = bonusNext.visible = visible;
            bonusPrevious.active = visible && bonusPage > 0;
            bonusNext.active = visible && bonusPage + 1 < bonusPages.size();
        }
    }

    private boolean ready() { return state != null && !pending; }

    private int pages() {
        return state == null ? 1 : Math.max(1, Math.ceilDiv(state.count(), MatrixStorage.PAGE));
    }

    private void send(Action action, int slot) {
        pending = true;
        ClientPacketDistributor.sendToServer(new MatrixStorage.Request(vault, action, slot,
                state == null ? 0 : state.revision()));
    }

    void receive(State incoming) {
        if (incoming.vault() != vault) return;
        state = incoming;
        page = incoming.page();
        selected = dragging = null;
        pending = false;
        rebuildBonusPages();
        tick();
    }

    private void sendFor(Slot slot, Action action) {
        if (ready() && slot != null && action != null) send(action, slot.index());
    }

    private Action transferAction(Slot slot) {
        if (slot == null || item(slot).isEmpty()) return null;
        return switch (slot.area()) {
            case INVENTORY -> MatrixStorage.accepts(vault, item(slot)) ? Action.DEPOSIT : null;
            case STORAGE -> Action.WITHDRAW;
            case WORN -> Action.STOW_WORN;
        };
    }

    private Action equipmentAction(Slot slot) {
        if (slot == null || vault != Vault.ACCESSORIES || item(slot).isEmpty()) return null;
        return switch (slot.area()) {
            case STORAGE -> dev.maxmod.SlotProgression.hasFreeAccessory(minecraft.player,i->state!=null&&state.worn().get(i).isEmpty())?Action.EQUIP:null;
            case WORN -> Action.UNEQUIP;
            default -> null;
        };
    }

    private ItemStack item(Slot slot) {
        return switch (slot.area()) {
            case STORAGE -> state == null ? ItemStack.EMPTY : state.items().get(slot.index());
            case WORN -> state == null ? ItemStack.EMPTY : state.worn().get(slot.index());
            case INVENTORY -> minecraft.player == null ? ItemStack.EMPTY : minecraft.player.getInventory().getItem(slot.index());
        };
    }

    @Override public void matrixExtractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        matrixBackground(g, left, top, 296, HEIGHT);
        g.text(font, title, left + 12, top + 12, TEXT, false);
        g.text(font, vault == Vault.REWARDS ? "Unclaimed rewards" : "Stored", left + 12, top + 29, accent(), false);
        g.text(font, ready() ? page + 1 + " / " + pages() : "Loading", left + 178, top + 12, MUTED, false);
        if (ready()) {
            int count = state.count();
            String stored = count + (count == 1 ? " stack" : " stacks") + "  ·  No limit";
            g.text(font, stored, left + 186, top + 42, TEXT, false);
        }
        if (vault == Vault.RELICS) g.text(font, "Kept on death", left + 186, top + 55, MUTED, false);
        g.text(font, "Inventory", left + 12, top + 98, accent(), false);
        grid(g, Area.STORAGE, 12, 40, COLUMNS, MatrixStorage.PAGE, 0, mouseX, mouseY);
        grid(g, Area.INVENTORY, 12, 109, COLUMNS, 27, 9, mouseX, mouseY);
        grid(g, Area.INVENTORY, 12, 167, COLUMNS, 9, 0, mouseX, mouseY);
        if (vault == Vault.ACCESSORIES) {
            g.text(font, "Worn accessories", left + 186, top + 98, accent(), false);
            grid(g, Area.WORN, 186, 109, 4, 4, 0, mouseX, mouseY);
            if (showModel) {
                if (minecraft.player != null) matrixEntityPreview(g,
                        left + 189, top + 130, left + 281, top + 195, 28, 0.0625f,
                        Math.clamp(mouseX, left + 189, left + 281), Math.clamp(mouseY, top + 130, top + 195), minecraft.player);
            } else {
                drawBonuses(g, mouseX, mouseY);
            }
        } else {
            g.text(font, vault == Vault.REWARDS ? "Items stay here until" : "Stored relics must", left + 186, top + 122, MUTED, false);
            g.text(font, vault == Vault.REWARDS ? "you have room." : "be withdrawn to use.", left + 186, top + 133, MUTED, false);
        }
        g.text(font, "Drag or Shift-click", left + 186, top + 210, MUTED, false);
        if (dragging != null && moved) {
            g.nextStratum();
            g.item(item(dragging), mouseX - 8, mouseY - 8);
        }
    }

    private void rebuildBonusPages() {
        var result = new ArrayList<BonusPage>();
        if (vault == Vault.ACCESSORIES && state != null) {
            for (boolean physical : new boolean[]{true, false}) {
                var entries = new ArrayList<StatEntry>();
                for (Stat stat : Stat.values()) {
                    if (stat.physical() != physical || stat.ordinal() >= state.bonuses().size()) continue;
                    var bonus = state.bonuses().get(stat.ordinal());
                    if (bonus.amount() > 0)
                        entries.add(new StatEntry(stat, bonus.amount(), bonus.cap()));
                }
                for (int i = 0; i < entries.size(); i += BONUS_ROWS)
                    result.add(new BonusPage(physical, List.copyOf(entries.subList(i, Math.min(entries.size(), i + BONUS_ROWS)))));
            }
        }
        bonusPages = List.copyOf(result);
        bonusPage = Math.clamp(bonusPage, 0, Math.max(0, bonusPages.size() - 1));
    }

    private static String statNumber(Stat stat, int amount) {
        String number = stat.reach() ? String.format(Locale.ROOT, "%.1f", amount / 10.0) : Integer.toString(amount);
        return number + (stat.percentage ? "%" : "");
    }

    private static String shortLabel(Stat stat) {
        return switch (stat) {
            case MAX_HEALTH -> "Health";
            case MOVEMENT_SPEED -> "Move speed";
            case ATTACK_DAMAGE -> "Atk damage";
            case ATTACK_SPEED -> "Atk speed";
            case ARMOR_TOUGHNESS -> "Toughness";
            case KNOCKBACK_RESISTANCE -> "Knockback";
            case JUMP_STRENGTH -> "Jump";
            case MINING_SPEED -> "Mining";
            case COOLDOWN_REDUCTION -> "Cooldowns";
            case TECHNIQUE_DAMAGE -> "Tech damage";
            case CASTING_SPEED -> "Cast speed";
            case TECHNIQUE_DURATION -> "Tech time";
            case PROJECTILE_SPEED -> "Projectile";
            case TECHNIQUE_RANGE -> "Tech range";
            case TECHNIQUE_RADIUS -> "Tech radius";
            case TRANSFORMATION_DURATION -> "Form time";
            case HEALING_EFFECTIVENESS -> "Healing";
            case SPIRITUAL_RESISTANCE -> "Spirit resist";
            case CONSTRUCT_DURATION -> "Construct time";
            case CONSTRUCT_STRENGTH -> "Construct str";
            default -> stat.displayName;
        };
    }

    private void drawBonuses(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int x = left + 186, y = top + 130, w = 98;
        g.fill(x, y, x + w, top + 207, 0xbf101924);
        g.fill(x, y, x + w, y + 1, MatrixTheme.get().border());
        if (!ready() || bonusPages.isEmpty()) {
            g.text(font, "Current bonuses", x + 4, y + 4, accent(), false);
            g.text(font, ready() ? "No active bonuses" : "Updating...", x + 4, y + 20, MUTED, false);
            return;
        }
        var shown = bonusPages.get(bonusPage);
        g.text(font, shown.physical() ? "Physical bonuses" : "Supernatural", x + 4, y + 4,
                shown.physical() ? accent() : 0xffdfb4ff, false);
        String footer = (bonusPage + 1) + " / " + bonusPages.size();
        for (int i = 0; i < shown.entries().size(); i++) {
            var entry = shown.entries().get(i);
            Stat stat = entry.stat();
            int rowY = y + 15 + i * 11;
            int color = 0xff000000 | switch (AccessoryRolls.statColor(stat).name()) {
                case "BLACK" -> 0x000000; case "DARK_BLUE" -> 0x0000aa; case "DARK_GREEN" -> 0x00aa00;
                case "DARK_AQUA" -> 0x00aaaa; case "DARK_RED" -> 0xaa0000; case "DARK_PURPLE" -> 0xaa00aa;
                case "GOLD" -> 0xffaa00; case "GRAY" -> 0xaaaaaa; case "DARK_GRAY" -> 0x555555;
                case "BLUE" -> 0x5555ff; case "GREEN" -> 0x55ff55; case "AQUA" -> 0x55ffff;
                case "RED" -> 0xff5555; case "LIGHT_PURPLE" -> 0xff55ff; case "YELLOW" -> 0xffff55; default -> 0xffffff;
            };
            String value = (stat == Stat.COOLDOWN_REDUCTION ? "-" : "+") + statNumber(stat, entry.amount());
            int available = w - 12 - font.width(value);
            String label = shortLabel(stat);
            if (font.width(label) > available)
                label = font.plainSubstrByWidth(label, Math.max(0, available - font.width("…"))) + "…";
            g.text(font, label, x + 4, rowY, TEXT, false);
            g.text(font, value, x + w - 4 - font.width(value), rowY, color, false);
            g.fill(x + 4, rowY + 9, x + w - 4, rowY + 10, 0xff29303e);
            int bar = entry.cap() > 0 ? Math.clamp(Math.round((w - 8) * entry.amount() / (float) entry.cap()), 1, w - 8) : 0;
            if (bar > 0) g.fill(x + 4, rowY + 9, x + 4 + bar, rowY + 10, color);
            if (mouseX >= x && mouseX < x + w && mouseY >= rowY && mouseY < rowY + 11 && dragging == null) {
                footer = (entry.amount() >= entry.cap() ? "MAX " : "Cap ") + statNumber(stat, entry.cap());
            }
        }
        g.centeredText(font, font.plainSubstrByWidth(footer, 64), x + w / 2, top + 194, MUTED);
    }

    private void grid(GuiGraphicsExtractor g, Area area, int x, int y, int columns, int count, int offset,
                      int mouseX, int mouseY) {
        for (int i = 0; i < count; i++) {
            var slot = new Slot(area, offset + i);
            int sx = left + x + i % columns * CELL;
            int sy = top + y + i / columns * CELL;
            boolean hovered = mouseX >= sx && mouseX < sx + CELL && mouseY >= sy && mouseY < sy + CELL;
            g.fill(sx, sy, sx + CELL - 1, sy + CELL - 1,
                    slot.equals(selected) || hovered ? accent() : MatrixTheme.get().border());
            g.fill(sx + 1, sy + 1, sx + CELL - 1, sy + CELL - 1, 0xff151e2d);
            var stack = item(slot);
            if(area==Area.WORN&&!dev.maxmod.SlotProgression.accessoryUnlocked(minecraft.player,slot.index())){
                if(!stack.isEmpty()){g.item(stack,sx+1,sy+1);g.fill(sx+1,sy+1,sx+CELL-1,sy+CELL-1,0x99151e2d);}
                String label=switch(slot.index()){case 0->"Fe";case 1->"N";case 2->"E";default->"H";};
                g.centeredText(font,label,sx+CELL/2,sy+5,0xffd5a96e);
                if(hovered)g.text(font,dev.maxmod.SlotProgression.accessoryRequirement(slot.index()),left+186,top+130,TEXT,false);
                continue;
            }
            if (stack.isEmpty() || slot.equals(dragging) && moved) continue;
            g.item(stack, sx + 1, sy + 1);
            g.itemDecorations(font, stack, sx + 1, sy + 1);
            if (hovered && dragging == null) g.setTooltipForNextFrame(font, stack, actualMatrixX(mouseX), actualMatrixY(mouseY));
        }
    }

    private Slot slotAt(double screenX, double screenY) {
        int x = (int) screenX - left;
        int y = (int) screenY - top;
        if (x >= 12 && x < 12 + COLUMNS * CELL) {
            int column = (x - 12) / CELL;
            if (y >= 40 && y < 76) return new Slot(Area.STORAGE, (y - 40) / CELL * COLUMNS + column);
            if (y >= 109 && y < 163) return new Slot(Area.INVENTORY, 9 + (y - 109) / CELL * COLUMNS + column);
            if (y >= 167 && y < 185) return new Slot(Area.INVENTORY, column);
        }
        if (vault == Vault.ACCESSORIES && x >= 186 && x < 258 && y >= 109 && y < 127)
            return new Slot(Area.WORN, (x - 186) / CELL);
        return null;
    }

    @Override public boolean matrixMouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.matrixMouseClicked(event, doubleClick)) return true;
        var slot = slotAt(event.x(), event.y());
        if (!ready() || slot == null) return false;
        selected = slot;
        if ((event.modifiers() & GLFW.GLFW_MOD_SHIFT) != 0) {
            Action action = transferAction(slot);
            if (vault == Vault.ACCESSORIES && slot.area() == Area.INVENTORY && action == Action.DEPOSIT)
                action = Action.QUICK_EQUIP;
            sendFor(slot, action);
        } else if (event.button() == GLFW.GLFW_MOUSE_BUTTON_RIGHT)
            sendFor(slot, transferAction(slot));
        else if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && !item(slot).isEmpty()) {
            dragging = slot;
            startX = (int) event.x();
            startY = (int) event.y();
            moved = false;
        }
        tick();
        return true;
    }

    @Override public boolean matrixMouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging == null) return super.matrixMouseDragged(event, dx, dy);
        moved |= Math.abs(event.x() - startX) + Math.abs(event.y() - startY) > 4;
        return true;
    }

    @Override public boolean matrixMouseReleased(MouseButtonEvent event) {
        if (dragging == null) return super.matrixMouseReleased(event);
        var source = dragging;
        dragging = null;
        var target = slotAt(event.x(), event.y());
        if (moved && target != null && source.area() != target.area()) {
            Action action = switch (target.area()) {
                case STORAGE -> source.area() == Area.WORN ? Action.STOW_WORN : Action.DEPOSIT;
                case INVENTORY -> source.area() == Area.WORN ? Action.UNEQUIP : Action.WITHDRAW;
                case WORN -> source.area() == Area.STORAGE ? Action.EQUIP : null;
            };
            sendFor(source, action);
        }
        return true;
    }
}

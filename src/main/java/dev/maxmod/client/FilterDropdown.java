package dev.maxmod.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;

final class FilterDropdown<T> {
    private static final int ROW = 14;
    private static final int MAX_VISIBLE = 9;
    private final List<T> options = new ArrayList<>();
    private final Function<T, String> label;
    private boolean open;

    FilterDropdown(Function<T, String> label) {
        this.label = label;
    }
    private int offset, cursor, x, y, width;

    void toggle(int x, int y, int width, List<T> learned, T selected) {
        toggle(x, y, width, learned, selected, true);
    }

    void toggle(int x, int y, int width, List<T> learned, T selected, boolean includeAll) {
        if (open) { close(); return; }
        this.x = x;
        this.y = y;
        this.width = width;
        options.clear();
        if (includeAll) options.add(null);
        options.addAll(learned);
        if (selected != null && !options.contains(selected)) options.add(selected);
        cursor = Math.max(0, options.indexOf(selected));
        offset = Math.max(0, cursor - MAX_VISIBLE + 1);
        open = true;
    }

    private int visible() { return Math.min(MAX_VISIBLE, options.size()); }

    void draw(GuiGraphicsExtractor g, Font font, int mx, int my, T selected) {
        if (!open) return;
        g.nextStratum();
        g.fill(x - 1, y - 1, x + width + 1, y + visible() * ROW + 1, 0xffc39b67);
        boolean inside = mx >= x && mx < x + width && my >= y && my < y + visible() * ROW;
        for (int i = 0; i < visible(); i++) {
            int index = offset + i, top = y + i * ROW;
            T value = options.get(index);
            boolean focused = inside ? my >= top && my < top + ROW : cursor == index;
            g.fill(x, top, x + width, top + ROW, focused ? 0xff544261 : 0xff272033);
            g.text(font, font.plainSubstrByWidth(label.apply(value), width - 15), x + 7, top + 3,
                    java.util.Objects.equals(value, selected) ? 0xfff1c378 : 0xfff0ddba, false);
        }
        if (options.size() > MAX_VISIBLE) {
            int height = visible() * ROW;
            int handle = Math.max(10, height * visible() / options.size());
            int start = y + offset * (height - handle) / (options.size() - visible());
            g.fill(x + width - 3, start, x + width - 1, start + handle, 0xffc39b67);
        }
    }

    boolean isOpen() { return open; }

    void close() { open = false; }

    boolean click(double mx, double my, Consumer<T> select) {
        if (!open) return false;
        int row = (int) ((my - y) / ROW);
        if (mx >= x && mx < x + width && my >= y && row < visible()) select.accept(options.get(offset + row));
        close();
        return true;
    }

    boolean scroll(double vertical) {
        if (!open) return false;
        offset = Math.clamp(offset + (vertical > 0 ? -1 : vertical < 0 ? 1 : 0), 0, options.size() - visible());
        cursor = Math.clamp(cursor, offset, offset + visible() - 1);
        return true;
    }

    boolean key(KeyEvent event, Consumer<T> select) {
        if (!open) return false;
        switch (event.key()) {
            case GLFW.GLFW_KEY_ESCAPE -> close();
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                select.accept(options.get(cursor));
                close();
            }
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_DOWN -> {
                cursor = Math.clamp(cursor + (event.key() == GLFW.GLFW_KEY_UP ? -1 : 1), 0, options.size() - 1);
                offset = Math.clamp(offset, Math.max(0, cursor - visible() + 1), Math.min(cursor, options.size() - visible()));
            }
            default -> { return false; }
        }
        return true;
    }
}

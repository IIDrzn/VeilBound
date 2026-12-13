package dev.maxmod.client;

import dev.maxmod.MatrixRecords;
import java.util.ArrayDeque;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

final class MatrixNotifications {
    private record Notice(String heading, String detail, int priority) {}
    private static final ArrayDeque<Notice> QUEUE = new ArrayDeque<>();
    private static Notice active;
    private static long until;
    private static boolean initialized;

    private MatrixNotifications() {}

    static void clear() {
        initialized = false;
        QUEUE.clear();
        active = null;
    }

    static void update(MatrixRecords.State old, MatrixRecords.State state) {
        if(MagicClient.restricted())return;
        if (!initialized) {
            initialized = true;
            return;
        }
        var discoveries = state.discoveries().stream().filter(id -> !old.discoveries().contains(id)).toList();
        if (!discoveries.isEmpty()) {
            String detail = discoveries.size() + " new records discovered";
            if (discoveries.size() == 1) detail = MatrixRecords.archive().stream()
                    .filter(entry -> entry.id().equals(discoveries.getFirst())).findFirst()
                    .map(entry -> entry.name().getString()).orElse(detail);
            offer(new Notice("SYSTEM // ARCHIVE UPDATED", detail, 1));
        }
        for (var event : state.history().reversed()) {
            if (old.history().contains(event)) continue;
            switch (event.kind()) {
                case TECHNIQUE -> offer(new Notice("TECHNIQUE ACQUIRED", MatrixRecordsScreen.eventName(event), 2));
                case MASTERY -> offer(new Notice("MASTERY ADVANCED", MatrixRecordsScreen.eventName(event), 0));
                case TITLE -> offer(new Notice("TITLE UNLOCKED", MatrixRecordsScreen.eventName(event), 3));
                default -> { }
            }
        }
    }

    private static void offer(Notice notice) {
        if (QUEUE.contains(notice) || notice.equals(active)) return;
        if (QUEUE.size() >= 8) {
            Notice lowest = QUEUE.stream().min(java.util.Comparator.comparingInt(Notice::priority)).orElseThrow();
            if (notice.priority() <= lowest.priority()) return;
            QUEUE.remove(lowest);
        }
        QUEUE.addLast(notice);
    }

    static void draw(GuiGraphicsExtractor g, Font font) {
        if (!MatrixTheme.get().progressNotices) {
            QUEUE.clear();
            active = null;
            return;
        }
        long now = System.nanoTime();
        if (active == null || now >= until) {
            active = QUEUE.stream().max(java.util.Comparator.comparingInt(Notice::priority)).orElse(null);
            if (active == null) return;
            QUEUE.remove(active);
            until = now + 3_000_000_000L;
        }
        int x = g.guiWidth() / 2 - 95, y = 12;
        g.fill(x, y, x + 190, y + 31, MatrixTheme.get().panel());
        g.fill(x, y, x + 190, y + 1, MatrixTheme.get().border());
        g.text(font, active.heading(), x + 8, y + 5, MatrixTheme.get().accent(), true);
        g.text(font, font.plainSubstrByWidth(active.detail(), 174), x + 8, y + 17, MatrixScreen.TEXT, true);
    }
}

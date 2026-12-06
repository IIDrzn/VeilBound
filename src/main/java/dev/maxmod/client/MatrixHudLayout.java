package dev.maxmod.client;

final class MatrixHudLayout {
    enum Preset { CLASSIC, HORIZONTAL, RADIAL, TACTICAL, MINIMAL, SPLIT }
    record Point(int x, int y) {}
    static final class Settings {
        int x, y;
        int spacing = 50, size = 50, opacity = 94;
    }

    private MatrixHudLayout() {}

    static float scale(Settings settings) { return .65f + Math.clamp(settings.size, 0, 100) * .007f; }

    static Point position(Preset preset, Settings settings, int slot, int count, int width, int height, int cardWidth) {
        double spacing = .7 + Math.clamp(settings.spacing, 0, 100) * .006;
        float scale = scale(settings);
        int x, y;
        double centered = slot - (count - 1) * .5;
        switch (preset) {
            case HORIZONTAL -> {
                x = width / 2 + (int) Math.round(centered * 45 * spacing * scale) - cardWidth / 2;
                y = height - 68;
            }
            case RADIAL -> {
                double angle = centered * .52;
                x = width / 2 + (int) (Math.sin(angle) * 98 * spacing * scale) - cardWidth / 2;
                y = height - 47 - (int) (Math.cos(angle) * 49 * scale);
            }
            case SPLIT -> {
                x = slot % 2 == 0 ? 6 : width - cardWidth - 6;
                y = height / 2 + (int) Math.round((slot / 2 - 1) * 28 * spacing * scale);
            }
            default -> {
                x = width - cardWidth - 4;
                y = height - 28 - (int) Math.round((count - 1 - slot) * 23 * spacing * scale);
                if (preset == Preset.TACTICAL && x < width / 2 + 95) y -= 28;
            }
        }
        return new Point(Math.clamp(x + settings.x * width / 100, 2, Math.max(2, width - cardWidth - 2)),
                Math.clamp(y + settings.y * height / 100, 2, Math.max(2, height - Math.round(20 * scale) - 2)));
    }
}

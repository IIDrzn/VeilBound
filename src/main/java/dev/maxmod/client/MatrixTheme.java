package dev.maxmod.client;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;

final class MatrixTheme {
    private static final Gson GSON = new Gson();

    enum Palette {
        BLUE("System Blue", 0x8bdcff, 0x4b819f, 0x101c30),
        CRIMSON("Crimson", 0xff9da4, 0xb85467, 0x29121c),
        AMETHYST("Amethyst", 0xd8bdff, 0x9b71cd, 0x211731),
        EMERALD("Emerald", 0x91efbf, 0x4da785, 0x112820),
        GOLD("Gold", 0xffe0a0, 0xb19655, 0x272216),
        MONOCHROME("Monochrome", 0xe6e6ee, 0x9f9fa5, 0x1d1d21),
        AMBER("Amber", 0xffbc83, 0xb47647, 0x2d1c14),
        CUSTOM("Custom", 0x8bdcff, 0x4b819f, 0x101c30);

        final String label;
        final int primary, secondary, background;

        Palette(String label, int primary, int secondary, int background) {
            this.label = label;
            this.primary = primary;
            this.secondary = secondary;
            this.background = background;
        }
    }

    private static MatrixTheme current;
    Palette palette = Palette.BLUE;
    int primary = Palette.BLUE.primary;
    int secondary = Palette.BLUE.secondary;
    int background = Palette.BLUE.background;
    int panelOpacity = 94, borderOpacity = 100, glow = 25, dimming = 58, animation = 100;
    int vfxMotion=100, vfxFlash=100;
    boolean vfxShake=true;
    boolean shoulderCamera=true;
    boolean leftShoulder;
    boolean blur, collapseSidebar, disciplineAccents = true, progressNotices = true, archiveOpenKnowledge;
    java.util.Set<String> favorites = new java.util.HashSet<>();
    java.util.Map<String, String> pinnedTechniques = new java.util.HashMap<>();
    LockReticle.Style lockStyle = LockReticle.Style.BRACKETS;
    LockReticle.Style lockStyle(){return lockStyle==null?LockReticle.Style.BRACKETS:lockStyle;}
    MatrixHudLayout.Preset hudPreset = MatrixHudLayout.Preset.CLASSIC;
    java.util.EnumMap<MatrixHudLayout.Preset, MatrixHudLayout.Settings> hudLayouts =
            new java.util.EnumMap<>(MatrixHudLayout.Preset.class);

    MatrixHudLayout.Settings hud() {
        if (hudPreset == null) hudPreset = MatrixHudLayout.Preset.CLASSIC;
        if (hudLayouts == null) hudLayouts = new java.util.EnumMap<>(MatrixHudLayout.Preset.class);
        return hudLayouts.computeIfAbsent(hudPreset, ignored -> new MatrixHudLayout.Settings());
    }

    dev.maxmod.Spell pinned() {
        var player = Minecraft.getInstance().player;
        if (player == null) return null;
        String id = pinnedTechniques.get(pinKey(player.getStringUUID()));
        return VeilCodexScreen.catalog().stream().filter(spell -> spell.id.equals(id)).findFirst().orElse(null);
    }

    private static String pinKey(String uuid){return MagicClient.restricted()?uuid+":hr":uuid;}
    void pin(dev.maxmod.Spell spell) {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        if (spell == null) pinnedTechniques.remove(pinKey(player.getStringUUID()));
        else if(MagicClient.visibleTechnique(spell))pinnedTechniques.put(pinKey(player.getStringUUID()), spell.id);
        save();
    }

    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/veilbound-matrix.json");
    }

    static MatrixTheme get() {
        if (current == null) {
            try (var reader = Files.newBufferedReader(path())) {
                current = GSON.fromJson(reader, MatrixTheme.class);
            } catch (IOException | RuntimeException ignored) {
                current = null;
            }
            if (current == null) current = new MatrixTheme();
            if (current.palette == null) current.palette = Palette.BLUE;
        }
        return current;
    }

    static void reset() {
        current = new MatrixTheme();
        current.save();
    }

    void save() {
        try {
            Files.createDirectories(path().getParent());
            Files.writeString(path(), GSON.toJson(this));
        } catch (IOException error) {
            com.mojang.logging.LogUtils.getLogger().warn("Could not save Veil Matrix settings", error);
        }
    }

    void choose(Palette next) {
        palette = next;
        if (next != Palette.CUSTOM) {
            primary = next.primary;
            secondary = next.secondary;
            background = next.background;
        }
    }

    int accent() { return 0xff000000 | mix(primary, 0xffffff, 20); }

    int accent(int disciplineColor) { return disciplineAccents ? 0xff000000 | disciplineColor : accent(); }

    int panel() { return alpha(background, panelOpacity); }

    int border() { return alpha(secondary, borderOpacity); }

    static int alpha(int rgb, int percentage) {
        return (Math.clamp(percentage, 0, 100) * 255 / 100 << 24) | (rgb & 0xffffff);
    }

    static int mix(int from, int to, int percent) {
        int red = ((from >> 16 & 255) * (100 - percent) + (to >> 16 & 255) * percent) / 100;
        int green = ((from >> 8 & 255) * (100 - percent) + (to >> 8 & 255) * percent) / 100;
        int blue = ((from & 255) * (100 - percent) + (to & 255) * percent) / 100;
        return red << 16 | green << 8 | blue;
    }
}

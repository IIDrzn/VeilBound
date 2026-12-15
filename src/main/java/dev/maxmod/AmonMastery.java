package dev.maxmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/** Independent, death-persistent mastery by Djinn stable ID, not by weapon or item instance. */
final class AmonMastery {
    private static final String KEY = "djinn_mastery";
    static final int MAX = 250;
    private AmonMastery() {}
    private static CompoundTag root(ServerPlayer p) {
        var extras = ExtrasData.get(p);
        var root = extras.getCompoundOrEmpty(KEY);
        extras.put(KEY, root);
        return root;
    }
    private static CompoundTag record(ServerPlayer p, DjinnVessels.Djinn djinn) {
        var root = root(p);
        var record = root.getCompoundOrEmpty(djinn.id);
        root.put(djinn.id, record);
        return record;
    }
    static void discover(ServerPlayer p, DjinnVessels.Djinn djinn) {
        record(p, djinn).putBoolean("discovered", true);
    }
    static boolean discovered(ServerPlayer p, DjinnVessels.Djinn djinn) {
        return record(p, djinn).getBooleanOr("discovered", false);
    }
    static int rankFor(int credits) {
        if (credits >= 250) return 5;
        if (credits >= 120) return 4;
        if (credits >= 50) return 3;
        if (credits >= 15) return 2;
        return 1;
    }
    static int creditsFor(int rank) {
        return switch (rank) { case 1 -> 0; case 2 -> 15; case 3 -> 50; case 4 -> 120; case 5 -> 250;
            default -> throw new IllegalArgumentException("Invalid Djinn mastery rank"); };
    }
    static int credits(ServerPlayer p, DjinnVessels.Djinn djinn) {
        return Math.clamp(record(p, djinn).getIntOr("credits", 0), 0, MAX);
    }
    static int rank(ServerPlayer p, DjinnVessels.Djinn djinn) {
        return discovered(p, djinn) ? rankFor(credits(p, djinn)) : 0;
    }
    static boolean setRank(ServerPlayer p, DjinnVessels.Djinn djinn, int rank) {
        if (!p.isCreative() || !discovered(p, djinn) || rank < 1 || rank > 5) return false;
        record(p, djinn).putInt("credits", creditsFor(rank));
        return true;
    }
    /** Production callers must supply a successful qualifying outcome. Creative casts never train mastery. */
    static boolean practice(ServerPlayer p, DjinnVessels.Djinn djinn) {
        if (p.isCreative() || p.isSpectator() || !discovered(p, djinn) || DimensionalGates.simulated(p)
                || TrainingDummy.practicing(p)) return false;
        var record = record(p, djinn);
        int before = credits(p, djinn);
        long now = p.level().getServer().overworld().getGameTime();
        if (before >= MAX || now - record.getLongOr("last_practice", now - 600) < 600) return false;
        record.putLong("last_practice", now);
        record.putInt("credits", before + 1);
        return true;
    }
}

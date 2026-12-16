package dev.maxmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/** Independent, death-persistent mastery by Djinn stable ID, not by weapon or item instance. */
final class AmonMastery {
    private static final String KEY = "djinn_mastery";
    static final int MAX = DjinnRank.MAX;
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
        var entry = record(p, djinn);
        if (entry.getBooleanOr("discovered", false)) return;
        entry.putBoolean("discovered", true);
        Spellbook.sync(p);
    }
    static boolean discovered(ServerPlayer p, DjinnVessels.Djinn djinn) {
        return record(p, djinn).getBooleanOr("discovered", false);
    }
    static int credits(ServerPlayer p, DjinnVessels.Djinn djinn) {
        return Math.clamp(record(p, djinn).getIntOr("credits", 0), 0, MAX);
    }
    static int rank(ServerPlayer p, DjinnVessels.Djinn djinn) {
        return discovered(p, djinn) ? DjinnRank.rankFor(credits(p, djinn)) : 0;
    }
    /** Explicit operator unlockall: discover and perfect every registered Djinn without granting an item. */
    static void unlockAll(ServerPlayer p) {
        for (var djinn : DjinnVessels.Djinn.values()) {
            var entry = record(p,djinn);
            entry.putBoolean("discovered",true);
            entry.putInt("credits",MAX);
        }
    }

    static void setCredits(ServerPlayer p,DjinnVessels.Djinn djinn,int credits){record(p,djinn).putInt("credits",Math.clamp(credits,0,MAX));}
    static boolean setRank(ServerPlayer p, DjinnVessels.Djinn djinn, int rank) {
        if (!p.isCreative() || !discovered(p, djinn) || rank < 1 || rank > 5) return false;
        record(p, djinn).putInt("credits", DjinnRank.creditsFor(rank));
        Spellbook.sync(p);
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
        Spellbook.sync(p);
        return true;
    }
}

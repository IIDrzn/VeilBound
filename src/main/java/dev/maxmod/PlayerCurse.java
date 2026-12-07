package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;

enum PlayerCurse {
    VAMPIRE, SUKUNA;

    static boolean occupied(ServerPlayer player) {
        return BindingVow.active(player);
    }

    boolean apply(ServerPlayer player) {
        return switch (this) {
            case VAMPIRE -> VampireMagic.awaken(player);
            case SUKUNA -> CursedMagic.inflict(player);
        };
    }

    static boolean cleanse(ServerPlayer player) {
        boolean vampire = VampireMagic.cleanse(player);
        boolean sukuna = CursedMagic.owned(player);
        if (sukuna) CursedMagic.cleanse(player);
        return BindingVow.cleanse(player) || vampire || sukuna;
    }

    static void reconcile(ServerPlayer player) {
        // Independent unlocks: no destructive reconciliation of existing paths.
    }
}

package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;

/** Move and transformation title overlays are intentionally disabled.
 * Keep existing call sites compatible; ordinary UI and other game titles
 * are unaffected. */
final class AbilityTitles {
    private AbilityTitles(){}
    static void release(ServerPlayer p,Spell s){}
    static void show(ServerPlayer p,String title){}
}

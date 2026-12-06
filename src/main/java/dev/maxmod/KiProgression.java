package dev.maxmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

public final class KiProgression {
    private KiProgression() {}

    /** Shared authorization only; future Divine Ki progression must separately validate its mastery requirements. */
    public static boolean divineGuidanceAuthorized(ServerPlayer player) { return DragonWishes.authorized(player); }

    static boolean usesKiRanks(Spell spell) {
        return switch (spell) {
            case KI_BLAST, KI_FLIGHT, SOLAR_FLARE, DESTRUCTO_DISC_QUICK, SPECIAL_BEAM_CANNON,
                    SUPER_SAIYAN, ULTRA_INSTINCT, HAKAI, DIVINE_KI, GOD_SPLIT_CUT, BLACK_KAMEHAMEHA, SUPER_SAIYAN_ROSE, DIVINE_ENERGY_SCYTHE, DIVINE_RIFT -> true;
            default -> false;
        };
    }

    static boolean preparedForLegendary(ServerPlayer player) {
        return player.isCreative() || Spellbook.knows(player, Spell.LEGENDARY_SUPER_SAIYAN)
                || Spellbook.knows(player, Spell.SUPER_SAIYAN) && Spellbook.rank(player, Spell.SUPER_SAIYAN) >= 3;
    }

    static void sync(ServerPlayer player) {
        ExtrasData.get(player).remove("ki_stage");
        ExtrasData.get(player).remove("ki_control");
        if (player.isCreative() || !divineGuidanceAuthorized(player)) return;
        var book=Spellbook.data(player);
        for(Spell spell:new Spell[]{Spell.DIVINE_KI,Spell.SUPER_SAIYAN_ROSE}){
            if(!book.getBooleanOr(spell.id,false)&&DisciplineProgression.missing(player,spell)==null){
                book.putBoolean(spell.id,true);
                player.sendSystemMessage(Component.literal("Learned ").append(spell.nameText()),true);
            }
        }
    }
}

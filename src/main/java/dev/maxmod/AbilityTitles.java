package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerPlayer;

/** One short cinematic title on successful release, not on every charge tick. */
final class AbilityTitles {
    private static final Map<ServerPlayer,Long> LAST=new WeakHashMap<>();
    private AbilityTitles(){}
    static void release(ServerPlayer p,Spell s){
        String title=switch(s){
            case HEIAN_ERA -> "Heian Era — King of Curses";
            case SHRINE_DOMAIN -> HeianSupreme.active(p)?"Incomplete Malevolent Shrine":"Malevolent Shrine";
            case INFINITE_VOID -> "Infinite Void";
            case FUGA -> HeianSupreme.active(p)?"Divine Furnace":"Furnace";
            case DISMANTLE -> HeianSupreme.active(p)?"World Cutting Slash":null;
            case CLEAVE -> HeianSupreme.active(p)?"Cataclysmic Cleave":null;
            case DIVINE_RIFT -> "Divine Rift";
            case HAKAI -> "Hakai";
            case SUPER_SAIYAN_ROSE -> "Super Saiyan Rosé";
            case GUM_GEARS -> "Gear Transformation";
            case GUM_GATLING -> "Gum-Gum Gatling";
            case GUM_BAZOOKA -> "Gum-Gum Bazooka";
            case GUM_ROCKET -> "Gum-Gum Rocket";
            case SENBONZAKURA_KAGEYOSHI -> "Senbonzakura Kageyoshi";
            case BLACK_KAMEHAMEHA -> "Black Kamehameha";
            case GOD_SPLIT_CUT -> "God Split Cut";
            case FINAL_EXPLOSION -> "Final Explosion";
            case ULTRA_INSTINCT -> "Ultra Instinct";
            case SUDO_VASTO_LORDE -> "Vasto Lorde";
            case BANKAI -> "Bankai";
            case MUGETSU -> "Mugetsu";
            case VOLLSTANDIG -> "Vollständig";
            default -> null;
        };
        if(title==null)return;
        show(p,title);
    }
    static void show(ServerPlayer p,String title){
        long now=p.level().getGameTime();
        if(now-LAST.getOrDefault(p,now-40)<30)return;
        LAST.put(p,now);
        p.connection.send(new ClientboundSetTitlesAnimationPacket(3,22,8));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title)));
    }
}

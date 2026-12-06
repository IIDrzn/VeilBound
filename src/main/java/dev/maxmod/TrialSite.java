package dev.maxmod;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public enum TrialSite implements StringRepresentable {
    LANTERN_CRYPT("lantern_crypt", Spell.WAYLIGHT, MagicMobs.Kind.CINDER),
    TIDEVAULT("tidevault", Spell.WATERLUNG, MagicMobs.Kind.TIDE),
    WINDSHORN_SPIRE("windshorn_spire", Spell.FEATHERFALL, MagicMobs.Kind.GALE),
    BRIAR_ARCHIVE("briar_archive", Spell.WAYMARK, MagicMobs.Kind.RUNE),
    MENOS_FOREST("menos_forest", Spell.PESQUISA, HollowMob.Kind.GILLIAN),
    ADJUCHAS_GROUNDS("adjuchas_grounds", Spell.SONIDO, HollowMob.Kind.ADJUCHAS),
    LAS_NOCHES("las_noches", Spell.GRAN_REY_CERO, HollowMob.Kind.ESPADA),
    ELDER_SANCTUARY("elder_sanctuary", Spell.KI_FLIGHT, HollowMob.Kind.WARDEN),
    VANGUARD_LANDING("vanguard_landing", Spell.SOLAR_FLARE, HollowMob.Kind.VANGUARD),
    FRIEZA_FLAGSHIP("frieza_flagship", Spell.KAMEHAMEHA, HollowMob.Kind.COMMANDER),
    LEGENDARY_CRATER("legendary_crater", Spell.LEGENDARY_SUPER_SAIYAN, HollowMob.Kind.LEGENDARY),
    ANGEL_SANCTUM("angel_sanctum", Spell.ULTRA_INSTINCT, HollowMob.Kind.ANGEL),
    CENTIPEDE_NEST("centipede_nest", Spell.CENTIPEDE, MagicMobs.Kind.GALE),
    REISHI_CHAPEL("reishi_chapel", Spell.BLUT_VENE, MagicMobs.Kind.RUNE),
    STERNRITTER_SANCTUM("sternritter_sanctum", Spell.ANTITHESIS, MagicMobs.Kind.RUNE),
    THUNDER_SUMMIT("thunder_summit", Spell.KIRIN, MagicMobs.Kind.GALE),
    FIRE_GODS_ALTAR("fire_gods_altar", Spell.BLACK_FLAME_ATTUNEMENT, MagicMobs.Kind.CINDER),
    TEMPEST_TEMPLE("tempest_temple", Spell.TEMPEST_SOVEREIGN, MagicMobs.Kind.GALE),
    GRAVITY_SHRINE("gravity_shrine", Spell.GRAVITY_SOVEREIGN, MagicMobs.Kind.RUNE);

    final String id;
    final Spell reward;
    final MagicMobs.Kind mob;
    final HollowMob.Kind hollow;

    TrialSite(String id, Spell reward, MagicMobs.Kind mob) {
        this.id = id;
        this.reward = reward;
        this.mob = mob;
        this.hollow = null;
    }

    TrialSite(String id, Spell reward, HollowMob.Kind hollow) {
        this.id = id;
        this.reward = reward;
        this.hollow = hollow;
        this.mob = null;
    }

    static java.util.List<TrialSite> forDimension(boolean hueco) {
        return forDimension(hueco ? HuecoTravel.LEVEL : Level.OVERWORLD);
    }

    static java.util.List<TrialSite> forDimension(ResourceKey<Level> dimension) {
        return java.util.Arrays.stream(values()).filter(site -> dimension == site.dimension()).toList();
    }

    private ResourceKey<Level> dimension() {
        if (this == CENTIPEDE_NEST || this == STERNRITTER_SANCTUM || this == FIRE_GODS_ALTAR || this == GRAVITY_SHRINE) return Level.END;
        if (hollow == null) return Level.OVERWORLD;
        return hollow.namek() ? HuecoTravel.NAMEK : HuecoTravel.LEVEL;
    }

    public Component title() {
        return Component.translatable("structure.maxmod." + id);
    }

    Spell demonstration() {
        return switch (this) {
            case MENOS_FOREST, ADJUCHAS_GROUNDS -> Spell.BALA;
            case LAS_NOCHES -> Spell.CERO;
            case ELDER_SANCTUARY, VANGUARD_LANDING -> Spell.KI_BLAST;
            case FRIEZA_FLAGSHIP -> Spell.KAMEHAMEHA_QUICK;
            case LEGENDARY_CRATER -> Spell.SUPER_SAIYAN;
            case ANGEL_SANCTUM -> Spell.KI_FLIGHT;
            case CENTIPEDE_NEST -> Spell.BLOOD_TENDRILS;
            case STERNRITTER_SANCTUM -> null;
            case THUNDER_SUMMIT -> Spell.CHIDORI;
            default -> null;
        };
    }

    boolean needsPreparation() {
        return demonstration() != null || switch (this) {
            case LANTERN_CRYPT, TIDEVAULT, WINDSHORN_SPIRE, BRIAR_ARCHIVE, TEMPEST_TEMPLE -> true;
            default -> false;
        };
    }

    java.util.List<Spell> rewards() {
        return switch (this) {
            case REISHI_CHAPEL -> java.util.List.of(reward, Spell.BLUT_ARTERIE, Spell.VOLLSTANDIG);
            case STERNRITTER_SANCTUM -> java.util.List.of();
            case THUNDER_SUMMIT -> java.util.List.of(reward);
            default -> java.util.List.of(reward);
        };
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}

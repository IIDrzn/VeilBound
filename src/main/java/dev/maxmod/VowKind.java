package dev.maxmod;

/** The terms shared by the server and the binding vow menu. */
public enum VowKind {
    SHORT_TERM("Short Term", 1, 75),
    DEDICATED_STUDY("Dedicated Study", 2, 100),
    OVERCHARGE("Overcharge", 0, 150);

    public final String label;
    public final int slotsLost;
    private final int cooldownPercent;

    VowKind(String label, int slotsLost, int cooldownPercent) {
        this.label = label;
        this.slotsLost = slotsLost;
        this.cooldownPercent = cooldownPercent;
    }

    public static VowKind byIndex(int index) {
        return index >= 0 && index < values().length ? values()[index] : null;
    }

    public int cooldown(int ticks) { return (ticks * cooldownPercent + 99) / 100; }

    public boolean locks(int slot) { return slot >= Spell.SLOT_COUNT - slotsLost && slot < Spell.SLOT_COUNT; }

    public boolean allows(Spell spell) {
        if (spell == null || spell.creativeOnly()) return false;
        return switch (this) {
            case SHORT_TERM -> spell.cooldown > 0;
            case DEDICATED_STUDY -> true;
            case OVERCHARGE -> switch (spell) {
                case FIREBALL, WATER_BULLETS, STEAM_BEAM, SPIRIT_BALL, BLOOD_TENDRILS, BLOOD_BEAM,
                        GRAN_REY_CERO, BALA, CERO, CERO_DOBLE, KAMEHAMEHA, KI_BLAST, DESTRUCTO_DISC,
                        CENTIPEDE, KAMEHAMEHA_QUICK, DESTRUCTO_DISC_QUICK, DRAGON_FIST, ZOLTRAAK,
                        HAMON_OVERDRIVE, ICE_MAKE_LANCE, BLACK_FLASH, REVERSAL_RED, SPECIAL_BEAM_CANNON,
                        SENBONZAKURA_KAGEYOSHI, CRESCENT_FANG, FULLBRING_MANTLE, CROSS_FANG, FINAL_EXPLOSION,
                        RIFT_PIN, HEILIG_BOGEN, ANTITHESIS, CHIDORI, KIRIN, RAIGO, EXPLOSIVE_TOUCH -> true;
                default -> false;
            };
        };
    }
}

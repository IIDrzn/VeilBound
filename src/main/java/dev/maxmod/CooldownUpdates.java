package dev.maxmod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public final class CooldownUpdates {
    private CooldownUpdates() {}

    // Group resets include techniques outside the active preset.
    public static final StreamCodec<FriendlyByteBuf, int[]> CODEC = StreamCodec.of(
            FriendlyByteBuf::writeVarIntArray, buffer -> buffer.readVarIntArray(Spell.values().length * 2));
}

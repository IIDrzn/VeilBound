package dev.maxmod;

public interface PhasingPlayer {
    default void veilBound$phase(boolean active) { veilBound$phase(active, true); }
    void veilBound$phase(boolean active, boolean floorSupport);
    boolean veilBound$floorSupport();
}

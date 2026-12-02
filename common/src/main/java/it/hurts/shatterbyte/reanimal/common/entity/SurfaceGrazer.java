package it.hurts.shatterbyte.reanimal.common.entity;

public interface SurfaceGrazer extends SurfaceClimber {
    boolean isEating();

    void setEating(boolean eating);

    default boolean canEatBlocks() {
        return true;
    }
}

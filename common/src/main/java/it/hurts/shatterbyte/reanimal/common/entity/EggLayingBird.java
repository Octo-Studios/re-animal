package it.hurts.shatterbyte.reanimal.common.entity;

public interface EggLayingBird {
    int getEggTime();

    boolean isBaby();

    default boolean isEggTimerActive() {
        return !this.isBaby();
    }
}

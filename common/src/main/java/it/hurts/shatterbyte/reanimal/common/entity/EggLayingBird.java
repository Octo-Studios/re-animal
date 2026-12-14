package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.world.entity.animal.Animal;

public interface EggLayingBird {
    int getEggTime();

    default boolean isEggTimerActive() {
        return !((Animal) this).isBaby();
    }
}

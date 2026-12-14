package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.world.entity.LivingEntity;

public final class WalkAnimation {
    public static final float MOVEMENT_THRESHOLD = 0.015F;

    private WalkAnimation() {
    }

    public static boolean isMoving(LivingEntity entity) {
        return entity.isAlive() && !entity.isPassenger() && entity.walkAnimation.speed() >= MOVEMENT_THRESHOLD;
    }
}

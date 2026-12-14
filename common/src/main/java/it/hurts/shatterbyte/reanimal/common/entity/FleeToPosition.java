package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

public class FleeToPosition<E extends PathfinderMob> extends AnimalPanic<E> {
    private final Function<E, Vec3> position;

    public FleeToPosition(float speed, Function<PathfinderMob, TagKey<DamageType>> causes, Function<E, Vec3> position) {
        super(speed, causes);

        this.position = position;
    }

    @Override
    public Vec3 getPanicPos(E mob, ServerLevel level) {
        if (mob.isOnFire()) {
            var water = this.lookForWater(level, mob);

            if (water.isPresent())
                return Vec3.atBottomCenterOf(water.get());
        }

        return this.position.apply(mob);
    }
}

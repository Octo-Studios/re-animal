package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.animal.Animal;

import java.util.Map;

public class AnimalCourtship extends Behavior<Animal> {
    private Animal partner;
    private long spawnChildAt;

    public AnimalCourtship() {
        super(Map.of(
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT
        ), 110);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, Animal entity) {
        if (!entity.isInLove())
            return false;

        this.partner = entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get()
                .findClosest(target -> target.getType() == entity.getType() && target instanceof Animal animal && entity.canMate(animal)
                        && !animal.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING))
                .map(Animal.class::cast).orElse(null);

        return this.partner != null;
    }

    @Override
    protected void start(ServerLevel level, Animal entity, long timestamp) {
        entity.getBrain().setMemory(MemoryModuleType.BREED_TARGET, this.partner);
        this.partner.getBrain().setMemory(MemoryModuleType.BREED_TARGET, entity);

        BrainUtil.lockGazeAndWalkToEachOther(entity, this.partner);

        this.spawnChildAt = timestamp + 60 + entity.getRandom().nextInt(50);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, Animal entity, long timestamp) {
        var target = entity.getBrain().getMemory(MemoryModuleType.BREED_TARGET).orElse(null);

        if (!(target instanceof Animal animal) || animal.getType() != entity.getType())
            return false;

        this.partner = animal;

        return timestamp <= this.spawnChildAt && this.partner.isAlive() && entity.canMate(this.partner)
                && BehaviorUtils.entityIsVisible(entity.getBrain(), this.partner)
                && !entity.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING) && !this.partner.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
    }

    @Override
    protected void tick(ServerLevel level, Animal entity, long timestamp) {
        BrainUtil.lockGazeAndWalkToEachOther(entity, this.partner);

        if (timestamp >= this.spawnChildAt && entity.closerThan(this.partner, 3D)) {
            entity.spawnChildFromBreeding(level, this.partner);

            entity.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
            this.partner.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
        }
    }

    @Override
    protected void stop(ServerLevel level, Animal entity, long timestamp) {
        entity.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
        entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        entity.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);

        this.partner = null;
    }
}

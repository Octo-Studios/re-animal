package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

public class PerchOnMob extends Behavior<PerchingAnimalEntity> {
    private LivingEntity target;

    public PerchOnMob() {
        super(Map.of(
                MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT
        ), 400);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, PerchingAnimalEntity animal) {
        if (!animal.canPerch())
            return false;

        var candidates = level.getEntitiesOfClass(LivingEntity.class, animal.getBoundingBox().inflate(8D, 6D, 8D), animal::canPerchOn);

        if (candidates.isEmpty()) {
            animal.delayPerching();

            return false;
        }

        this.target = candidates.get(animal.getRandom().nextInt(candidates.size()));

        if (animal.beginPerchApproach(this.target))
            return true;

        animal.delayPerching();

        this.target = null;

        return false;
    }

    @Override
    protected void start(ServerLevel level, PerchingAnimalEntity animal, long timestamp) {
        animal.getNavigation().stop();
    }

    @Override
    protected boolean canStillUse(ServerLevel level, PerchingAnimalEntity animal, long timestamp) {
        return animal.getObservedHostId() == this.target.getId() && animal.canPerch() && animal.canPerchOn(this.target)
                && !animal.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
                && !animal.getBrain().hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                && !animal.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET)
                && (!animal.hasApprovedPerch(this.target) || this.hasClearApproach(level, animal, this.target));
    }

    @Override
    protected void tick(ServerLevel level, PerchingAnimalEntity animal, long timestamp) {
        if (!animal.hasApprovedPerch(this.target))
            return;

        var position = animal.getPerchPosition(this.target);

        var reachSquared = animal.canClingToPerch() ? Math.max(animal.getDeltaMovement().lengthSqr(), MoveControl.MIN_SPEED_SQR) : Mth.square(animal.getBbWidth());

        if (animal.position().distanceToSqr(position) <= reachSquared) {
            animal.perchOn(this.target);

            this.doStop(level, animal, timestamp);
        } else {
            var approach = this.getApproachPosition(animal, this.target, position);

            animal.getMoveControl().setWantedPosition(approach.x, approach.y, approach.z, 1D);
        }
    }

    @Override
    protected void stop(ServerLevel level, PerchingAnimalEntity animal, long timestamp) {
        if (!animal.isPerched()) {
            animal.stopObservingPerch();

            animal.getNavigation().stop();

            animal.delayPerching();
        }

        this.target = null;
    }

    private boolean hasClearApproach(ServerLevel level, PerchingAnimalEntity animal, LivingEntity host) {
        var position = animal.getPerchPosition(host);
        var approach = this.getApproachPosition(animal, host, position);

        return !level.getBlockCollisions(animal, animal.getBoundingBox().move(position.subtract(animal.position()))).iterator().hasNext()
                && this.isPathClear(level, animal, animal.getEyePosition(), approach)
                && (approach == position || this.isPathClear(level, animal, approach, position));
    }

    private Vec3 getApproachPosition(PerchingAnimalEntity animal, LivingEntity host, Vec3 perch) {
        if (!animal.canClingToPerch() && animal.getY() < perch.y) {
            var halfWidth = animal.getBbWidth() * 0.5D;
            var bounds = host.getBoundingBox();

            return new Vec3(Mth.clamp(animal.getX(), bounds.minX - halfWidth, bounds.maxX + halfWidth),
                    perch.y + halfWidth, Mth.clamp(animal.getZ(), bounds.minZ - halfWidth, bounds.maxZ + halfWidth));
        }

        var normal = animal.getPerchNormal(host);
        var offset = animal.position().subtract(perch);
        var outwardDistance = offset.dot(normal);
        var lateralDistance = offset.subtract(normal.scale(outwardDistance)).length();

        return lateralDistance <= animal.getBbWidth() ? perch : perch.add(normal.scale(animal.getBbWidth()));
    }

    private boolean isPathClear(ServerLevel level, PerchingAnimalEntity animal, Vec3 from, Vec3 to) {
        return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, animal)).getType() == HitResult.Type.MISS;
    }
}

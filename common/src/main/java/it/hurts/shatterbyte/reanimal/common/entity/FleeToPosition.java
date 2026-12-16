package it.hurts.shatterbyte.reanimal.common.entity;

import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.function.Function;

public class FleeToPosition<E extends PathfinderMob> extends Behavior<E> {
    private final float speed;
    private final Function<PathfinderMob, TagKey<DamageType>> causes;
    private final Function<E, Vec3> position;

    public FleeToPosition(float speed) {
        this(speed, mob -> ReAnimalTags.DamageTypes.PANIC_CAUSES);
    }

    public FleeToPosition(float speed, Function<PathfinderMob, TagKey<DamageType>> causes) {
        this(speed, causes, mob -> LandRandomPos.getPos(mob, 5, 4));
    }

    public FleeToPosition(float speed, Function<PathfinderMob, TagKey<DamageType>> causes, Function<E, Vec3> position) {
        super(Map.of(
                MemoryModuleType.IS_PANICKING, MemoryStatus.REGISTERED,
                MemoryModuleType.HURT_BY, MemoryStatus.REGISTERED
        ), 100, 120);

        this.speed = speed;
        this.causes = causes;
        this.position = position;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E mob) {
        var brain = mob.getBrain();

        return brain.hasMemoryValue(MemoryModuleType.IS_PANICKING)
                || brain.getMemory(MemoryModuleType.HURT_BY).filter(source -> source.is(this.causes.apply(mob))).isPresent();
    }

    @Override
    protected boolean canStillUse(ServerLevel level, E mob, long timestamp) {
        return true;
    }

    @Override
    protected void start(ServerLevel level, E mob, long timestamp) {
        mob.getBrain().setMemory(MemoryModuleType.IS_PANICKING, true);
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    @Override
    protected void stop(ServerLevel level, E mob, long timestamp) {
        mob.getBrain().eraseMemory(MemoryModuleType.IS_PANICKING);
    }

    @Override
    protected void tick(ServerLevel level, E mob, long timestamp) {
        if (!mob.getNavigation().isDone())
            return;

        var target = this.getPanicPos(mob, level);

        if (target != null)
            mob.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, this.speed, 0));
    }

    private Vec3 getPanicPos(E mob, ServerLevel level) {
        var pos = mob.blockPosition();

        if (mob.isOnFire() && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
            var wide = Mth.ceil(mob.getBbWidth()) == 2;
            var water = BlockPos.findClosestMatch(pos, 5, 1, candidate -> wide
                    ? BlockPos.squareOutSouthEast(candidate).allMatch(block -> level.getFluidState(block).is(FluidTags.WATER))
                    : level.getFluidState(candidate).is(FluidTags.WATER));

            if (water.isPresent())
                return Vec3.atBottomCenterOf(water.get());
        }

        return this.position.apply(mob);
    }
}

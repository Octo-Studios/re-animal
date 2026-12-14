package it.hurts.shatterbyte.reanimal.common.entity;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.Set;
import java.util.function.Consumer;

public class EatBlockOnSurface<E extends Animal & SurfaceGrazer> extends Behavior<E> {
    private static final UniformInt EAT_DURATION = UniformInt.of(60, 100);
    private static final UniformInt EAT_COOLDOWN = UniformInt.of(200, 400);

    private static final int SEARCH_INTERVAL = 20;

    private final TagKey<Block> foodBlocks;
    private final MemoryModuleType<?> interruptingMemory;
    private final Consumer<E> updateActivity;

    private BlockPos target;
    private Path path;

    private int eatTime;
    private int eatDuration;
    private long nextSearchTick;

    public EatBlockOnSurface(TagKey<Block> foodBlocks, MemoryModuleType<?> interruptingMemory, Consumer<E> updateActivity) {
        super(ImmutableMap.of(
                MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                interruptingMemory, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT
        ));

        this.foodBlocks = foodBlocks;
        this.interruptingMemory = interruptingMemory;
        this.updateActivity = updateActivity;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E entity) {
        if (!entity.getBrain().isActive(Activity.IDLE) || !entity.isInWater() || entity.isPassenger()
                || !entity.canEatBlocks() || level.getGameTime() < this.nextSearchTick)
            return false;

        this.nextSearchTick = level.getGameTime() + SEARCH_INTERVAL;

        var navigation = (SurfaceNavigation<?>) entity.getNavigation();
        var radius = Mth.ceil(entity.getAttributeValue(Attributes.FOLLOW_RANGE));

        for (var pos : BlockPos.withinManhattan(entity.blockPosition(), radius, radius, radius)) {
            if (!level.getBlockState(pos).is(this.foodBlocks))
                continue;

            if (isInReach(pos, entity) && navigation.hasSupport(entity.position(), entity.getClimbingSide())) {
                this.target = pos.immutable();
                this.path = null;

                return true;
            }

            var path = navigation.createSurfacePath(Set.of(pos.immutable()), 0, radius);

            if (path != null) {
                this.target = pos.immutable();
                this.path = path;

                return true;
            }
        }

        return false;
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        this.eatTime = 0;
        this.eatDuration = EAT_DURATION.sample(entity.getRandom());

        entity.setEating(true);

        this.updateActivity.accept(entity);

        entity.getNavigation().moveTo(this.path, 1D);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, E entity, long gameTime) {
        var brain = entity.getBrain();

        return entity.isEating() && this.eatTime < this.eatDuration
                && entity.isInWater() && !entity.isPassenger() && entity.canEatBlocks()
                && !brain.hasMemoryValue(this.interruptingMemory)
                && !brain.hasMemoryValue(MemoryModuleType.IS_PANICKING)
                && !brain.hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                && !brain.hasMemoryValue(MemoryModuleType.BREED_TARGET)
                && level.getBlockState(this.target).is(this.foodBlocks);
    }

    @Override
    protected boolean timedOut(long gameTime) {
        return false;
    }

    @Override
    protected void tick(ServerLevel level, E entity, long gameTime) {
        var navigation = (SurfaceNavigation<?>) entity.getNavigation();

        if (!isInReach(this.target, entity) || !navigation.hasSupport(entity.position(), entity.getClimbingSide())) {
            this.eatTime = 0;

            if (!navigation.moveTo(this.path, 1D))
                this.doStop(level, entity, gameTime);

            return;
        }

        navigation.stop();
        navigation.stopAtSurfaceTarget();

        entity.getMoveControl().operation = MoveControl.Operation.WAIT;

        if (this.eatTime % 4 == 0) {
            var state = level.getBlockState(this.target);
            var sound = state.getSoundType();

            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                    this.target.getX() + 0.5D, this.target.getY() + 0.5D, this.target.getZ() + 0.5D,
                    4, 0.2D, 0.2D, 0.2D, 0.03D);
            level.playSound(null, this.target, sound.getHitSound(), SoundSource.NEUTRAL, sound.getVolume(), sound.getPitch());
        }

        if (++this.eatTime == this.eatDuration) {
            if (level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))
                level.destroyBlock(this.target, false, entity);

            entity.playSound(SoundEvents.GENERIC_EAT, 1F, 1F);

            entity.gameEvent(GameEvent.EAT);

            entity.ate();
        }
    }

    @Override
    protected void stop(ServerLevel level, E entity, long gameTime) {
        entity.setEating(false);

        entity.getNavigation().stop();

        this.nextSearchTick = gameTime + (this.eatTime == this.eatDuration ? EAT_COOLDOWN.sample(entity.getRandom()) : SEARCH_INTERVAL);

        this.updateActivity.accept(entity);
    }

    private static boolean isInReach(BlockPos pos, Animal entity) {
        return entity.getBoundingBox().distanceToSqr(Vec3.atCenterOf(pos)) <= 0.25D;
    }
}

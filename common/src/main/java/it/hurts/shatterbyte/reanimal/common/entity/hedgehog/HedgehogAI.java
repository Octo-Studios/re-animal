package it.hurts.shatterbyte.reanimal.common.entity.hedgehog;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.common.entity.AnimalCourtship;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.FleeToPosition;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSensorTypes;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class HedgehogAI {
    static final Brain.Provider<HedgehogEntity> BRAIN_PROVIDER = Brain.provider(
            List.of(
                    MemoryModuleType.WALK_TARGET,
                    MemoryModuleType.LOOK_TARGET,
                    MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
                    MemoryModuleType.PATH,
                    MemoryModuleType.IS_PANICKING,
                    MemoryModuleType.HURT_BY,
                    MemoryModuleType.HURT_BY_ENTITY,
                    MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                    MemoryModuleType.TEMPTING_PLAYER,
                    MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
                    MemoryModuleType.IS_TEMPTED,
                    MemoryModuleType.NEAREST_VISIBLE_ADULT,
                    MemoryModuleType.BREED_TARGET,
                    MemoryModuleType.GAZE_COOLDOWN_TICKS,
                    MemoryModuleType.ATTACK_TARGET,
                    MemoryModuleType.ATTACK_COOLING_DOWN,
                    ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY
            ),
            List.of(
                    SensorType.NEAREST_LIVING_ENTITIES,
                    SensorType.HURT_BY,
                    ReAnimalSensorTypes.HEDGEHOG_TEMPTATIONS,
                    SensorType.NEAREST_ADULT,
                    ReAnimalSensorTypes.HEDGEHOG_SCARE_DETECTED
            )
    );

    static Brain<HedgehogEntity> makeBrain(Brain<HedgehogEntity> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initScaredActivity(brain);
        initFightActivity(brain);

        brain.addActivity(Activity.DIG, 0, ImmutableList.of());

        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);

        brain.useDefaultActivity();

        return brain;
    }

    private static OneShot<HedgehogEntity> startUnrolling() {
        return BehaviorBuilder.create(
                instance -> instance.group(instance.absent(ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY))
                        .apply(instance, accessor -> (level, entity, gameTime) -> entity.startUnrolling())
        );
    }

    private static void initCoreActivity(Brain<HedgehogEntity> brain) {
        brain.addActivity(
                Activity.CORE,
                0,
                ImmutableList.of(
                        new HedgehogDigging(),
                        new Swim(0.8F),
                        new HedgehogPanic(2F),
                        new LookAtTargetSink(45, 90),
                        new MoveToTargetSink() {
                            @Override
                            protected boolean checkExtraStartConditions(ServerLevel level, Mob mob) {
                                if (mob instanceof HedgehogEntity hedgehog && hedgehog.isScared())
                                    return false;

                                return super.checkExtraStartConditions(level, mob);
                            }
                        },
                        new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                        new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS),
                        startUnrolling()
                )
        );
    }

    private static void initIdleActivity(Brain<HedgehogEntity> brain) {
        brain.addActivity(
                Activity.IDLE,
                ImmutableList.of(
                        Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6F, UniformInt.of(30, 60))),
                        Pair.of(1, new AnimalCourtship()),
                        Pair.of(2, StartAttacking.create(HedgehogAI::canHunt, HedgehogAI::findNearestPrey)),
                        Pair.of(3, new HedgehogPickupItem()),
                        Pair.of(
                                4,
                                new RunOne<>(
                                        ImmutableList.of(
                                                Pair.of(new FollowTemptation(entity -> 1.25F, entity -> entity.isBaby() ? 1D : 2D), 1),
                                                Pair.of(BabyFollowAdult.create(UniformInt.of(2, 5), 1.25F), 1)
                                        )
                                )
                        ),
                        Pair.of(5, new RandomLookAround(UniformInt.of(150, 250), 30F, 0F, 0F)),
                        Pair.of(
                                6,
                                new RunOne<>(
                                        ImmutableMap.of(
                                                MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                                                MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT
                                        ),
                                        ImmutableList.of(
                                                Pair.of(RandomStroll.stroll(1F), 1),
                                                Pair.of(SetWalkTargetFromLookTarget.create(1F, 3), 1),
                                                Pair.of(new DoNothing(30, 60), 1)
                                        )
                                )
                        )
                )
        );
    }

    private static void initScaredActivity(Brain<HedgehogEntity> brain) {
        brain.addActivityWithConditions(
                Activity.PANIC,
                ImmutableList.of(Pair.of(0, new HedgehogBallUp())),
                Set.of(
                        Pair.of(ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY, MemoryStatus.VALUE_PRESENT),
                        Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT)
                )
        );
    }

    private static void initFightActivity(Brain<HedgehogEntity> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(
                Activity.FIGHT,
                10,
                ImmutableList.of(
                        StopAttackingIfTargetInvalid.create(),
                        SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.2F),
                        BehaviorBuilder.triggerIf(HedgehogAI::canHunt, MeleeAttack.create(20))
                ),
                MemoryModuleType.ATTACK_TARGET
        );
    }

    public static void updateActivity(HedgehogEntity entity) {
        var brain = entity.getBrain();

        if (brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && !canHunt(entity)) {
            brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
            brain.eraseMemory(MemoryModuleType.LOOK_TARGET);

            entity.getNavigation().stop();
        }

        brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, entity.isDigging() ? Activity.DIG : Activity.FIGHT, Activity.IDLE));
    }

    private static boolean canHunt(HedgehogEntity entity) {
        var brain = entity.getBrain();

        return !entity.isBaby() && !entity.isPassenger() && !entity.isScared() && !entity.isDigging() && !entity.isInLove()
                && !brain.hasMemoryValue(MemoryModuleType.IS_PANICKING)
                && !brain.hasMemoryValue(ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY)
                && !brain.hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER);
    }

    private static Optional<LivingEntity> findNearestPrey(HedgehogEntity entity) {
        return entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(visible -> visible.findClosest(target -> target.getType().is(ReAnimalTags.EntityTypes.HEDGEHOG_PREY)
                        && BrainUtil.canAttackPrey(entity, target)));
    }

    public static class HedgehogDigging extends Behavior<HedgehogEntity> {
        private static final int DIG_DURATION_TICKS = 80;
        private static final int DIG_TRANSITION_TICKS = 5;

        private static final UniformInt DIG_COOLDOWN = UniformInt.of(600, 1200);

        private BlockPos target;
        private Vec3 digPosition;

        private int digTicks;
        private long nextDigTick;

        public HedgehogDigging() {
            super(Map.of(
                    MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT,
                    ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT
            ), DIG_DURATION_TICKS);
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, HedgehogEntity entity) {
            if (!entity.getBrain().isActive(Activity.IDLE) || level.getGameTime() < this.nextDigTick || entity.isLeashed()
                    || !entity.onGround() || entity.isInWaterOrBubble() || entity.isInLava() || entity.isPassenger() || entity.isScared() || entity.isInLove())
                return false;

            var front = entity.position().add(new Vec3(0D, 0D, entity.getBbWidth() * 0.5D).yRot(-entity.yBodyRot * Mth.DEG_TO_RAD));

            this.target = BlockPos.containing(front.x, entity.getOnPos().getY(), front.z);

            var state = level.getBlockState(this.target);

            if (!state.is(ReAnimalTags.Blocks.HEDGEHOG_DIGGABLE))
                return false;

            this.digPosition = new Vec3(front.x, this.target.getY() + state.getCollisionShape(level, this.target).max(Direction.Axis.Y), front.z);

            return true;
        }

        @Override
        protected void start(ServerLevel level, HedgehogEntity entity, long gameTime) {
            this.digTicks = 0;

            entity.getNavigation().stop();

            entity.getMoveControl().operation = MoveControl.Operation.WAIT;

            entity.setDeltaMovement(0D, entity.getDeltaMovement().y, 0D);

            entity.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);

            entity.setYRot(entity.yBodyRot);
            entity.yHeadRot = entity.yBodyRot;

            entity.setDigging(true);

            updateActivity(entity);
        }

        @Override
        protected boolean canStillUse(ServerLevel level, HedgehogEntity entity, long gameTime) {
            var brain = entity.getBrain();

            return entity.isDigging() && entity.onGround() && !entity.isInWaterOrBubble() && !entity.isInLava() && !entity.isPassenger() && !entity.isLeashed()
                    && !entity.isScared() && !entity.isInLove()
                    && !brain.hasMemoryValue(MemoryModuleType.IS_PANICKING)
                    && !brain.hasMemoryValue(ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY)
                    && !brain.hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                    && !brain.hasMemoryValue(MemoryModuleType.BREED_TARGET)
                    && level.getBlockState(this.target).is(ReAnimalTags.Blocks.HEDGEHOG_DIGGABLE);
        }

        @Override
        protected void tick(ServerLevel level, HedgehogEntity entity, long gameTime) {
            if (++this.digTicks >= DIG_TRANSITION_TICKS && this.digTicks <= DIG_DURATION_TICKS - DIG_TRANSITION_TICKS && this.digTicks % 4 == 0)
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(this.target)),
                        this.digPosition.x, this.digPosition.y, this.digPosition.z, 4, entity.getBbWidth() * 0.2D, 0D, entity.getBbWidth() * 0.2D, 0.04D);
        }

        @Override
        protected void stop(ServerLevel level, HedgehogEntity entity, long gameTime) {
            entity.setDigging(false);

            this.nextDigTick = gameTime + DIG_COOLDOWN.sample(entity.getRandom());

            updateActivity(entity);
        }
    }

    public static class HedgehogBallUp extends Behavior<HedgehogEntity> {
        static final int BALL_UP_STAY_IN_STATE = 5 * 60 * 20;

        int nextPeekTimer = 0;
        boolean dangerWasAround;

        public HedgehogBallUp() {
            super(Map.of(), BALL_UP_STAY_IN_STATE);
        }

        protected void tick(ServerLevel level, HedgehogEntity entity, long gameTime) {
            super.tick(level, entity, gameTime);

            if (this.nextPeekTimer > 0)
                this.nextPeekTimer--;

            if (entity.getState() == HedgehogEntity.HedgehogState.ROLLING && entity.inStateTicks > (long) HedgehogEntity.HedgehogState.ROLLING.getAnimationDuration()) {
                entity.setState(HedgehogEntity.HedgehogState.SCARED);
            } else {
                var state = entity.getState();

                var dangerTicksRemaining = entity.getBrain().getTimeUntilExpiry(ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY);
                var dangerNearby = dangerTicksRemaining > 75L;

                if (dangerNearby != this.dangerWasAround)
                    this.nextPeekTimer = this.pickNextPeekTimer(entity);

                this.dangerWasAround = dangerNearby;

                if (state == HedgehogEntity.HedgehogState.SCARED) {
                    if (this.nextPeekTimer == 0 && entity.onGround() && dangerNearby) {
                        level.broadcastEntityEvent(entity, (byte) 64);

                        this.nextPeekTimer = this.pickNextPeekTimer(entity);
                    }

                    if (dangerTicksRemaining < (long) HedgehogEntity.HedgehogState.UNROLLING.getAnimationDuration())
                        entity.startUnrolling();
                } else if (state == HedgehogEntity.HedgehogState.UNROLLING && dangerTicksRemaining > (long) HedgehogEntity.HedgehogState.UNROLLING.getAnimationDuration())
                    entity.setState(HedgehogEntity.HedgehogState.SCARED);
            }
        }

        private int pickNextPeekTimer(HedgehogEntity entity) {
            return HedgehogEntity.HedgehogState.SCARED.getAnimationDuration() + entity.getRandom().nextIntBetweenInclusive(100, 400);
        }

        protected boolean checkExtraStartConditions(ServerLevel level, HedgehogEntity entity) {
            return entity.onGround() && entity.canStayRolledUp();
        }

        protected boolean canStillUse(ServerLevel level, HedgehogEntity entity, long gameTime) {
            return entity.getState().isThreatened() && entity.canStayRolledUp();
        }

        protected void start(ServerLevel level, HedgehogEntity entity, long gameTime) {
            entity.rollUp();
        }

        protected void stop(ServerLevel level, HedgehogEntity entity, long gameTime) {
            if (!entity.canStayRolledUp())
                entity.startUnrolling();
        }
    }

    public static class HedgehogPanic extends FleeToPosition<HedgehogEntity> {
        public HedgehogPanic(float speedMultiplier) {
            super(speedMultiplier, mob -> ReAnimalTags.DamageTypes.PANIC_ENVIRONMENTAL_CAUSES);
        }

        protected void start(ServerLevel level, HedgehogEntity entity, long gameTime) {
            entity.rollOut();

            super.start(level, entity, gameTime);
        }
    }

    public static class HedgehogPickupItem extends Behavior<HedgehogEntity> {
        private static final int SEARCH_RADIUS = 8;
        private static final int MAX_DURATION = 200;

        public HedgehogPickupItem() {
            super(Map.of(
                    MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED
            ), MAX_DURATION);
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, HedgehogEntity entity) {
            if (entity.isBaby())
                return false;

            if (entity.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET))
                return false;

            if (!entity.getStack().isEmpty())
                return false;

            var nearest = findNearestItem(level, entity);

            if (nearest == null)
                return false;

            entity.getBrain().setMemory(
                    MemoryModuleType.WALK_TARGET,
                    new WalkTarget(new EntityTracker(nearest, false), 1.1F, 0)
            );

            return true;
        }

        @Override
        protected boolean canStillUse(ServerLevel level, HedgehogEntity entity, long gameTime) {
            if (entity.isBaby() || !entity.getStack().isEmpty() || entity.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET))
                return false;

            var walkTargetMemory = entity.getBrain().getMemory(MemoryModuleType.WALK_TARGET);

            if (walkTargetMemory.isEmpty())
                return false;

            var tracker = walkTargetMemory.get().getTarget();

            if (tracker instanceof EntityTracker entityTracker) {
                var target = entityTracker.getEntity();

                if (!target.isAlive() || !(target instanceof ItemEntity)) {
                    entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

                    return false;
                }
            }

            return true;
        }

        @Override
        protected void tick(ServerLevel level, HedgehogEntity entity, long gameTime) {
            super.tick(level, entity, gameTime);

            var walkTargetMemory = entity.getBrain().getMemory(MemoryModuleType.WALK_TARGET);

            if (walkTargetMemory.isEmpty())
                return;

            var tracker = walkTargetMemory.get().getTarget();

            if (!(tracker instanceof EntityTracker entityTracker))
                return;

            var target = entityTracker.getEntity();

            if (!target.isAlive() || !(target instanceof ItemEntity item))
                return;

            if (entity.position().distanceTo(item.position()) <= 1.5F) {
                if (entity.getStack().isEmpty()) {
                    entity.setStack(item.getItem().copy());

                    item.discard();
                }

                entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            }
        }

        @Override
        protected void stop(ServerLevel level, HedgehogEntity entity, long gameTime) {
            entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        }

        private ItemEntity findNearestItem(ServerLevel level, HedgehogEntity entity) {
            var items = level.getEntitiesOfClass(
                    ItemEntity.class,
                    entity.getBoundingBox().inflate(SEARCH_RADIUS),
                    item -> item.isAlive()
                            && !item.getItem().isEmpty()
            );

            if (items.isEmpty())
                return null;

            var nearest = items.get(0);
            var nearestDistanceSqr = entity.distanceToSqr(nearest);

            for (var item : items) {
                var distanceSqr = entity.distanceToSqr(item);

                if (distanceSqr < nearestDistanceSqr) {
                    nearestDistanceSqr = distanceSqr;
                    nearest = item;
                }
            }

            return nearest;
        }
    }
}

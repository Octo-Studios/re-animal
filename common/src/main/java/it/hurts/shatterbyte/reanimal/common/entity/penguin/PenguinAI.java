package it.hurts.shatterbyte.reanimal.common.entity.penguin;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSensorTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;

import java.util.List;
import java.util.Set;

public class PenguinAI {
    static final Brain.Provider<PenguinEntity> BRAIN_PROVIDER = Brain.provider(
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
                    MemoryModuleType.ATTACK_TARGET
            ),
            List.of(
                    SensorType.NEAREST_LIVING_ENTITIES,
                    SensorType.HURT_BY,
                    ReAnimalSensorTypes.PENGUIN_TEMPTATIONS,
                    SensorType.NEAREST_ADULT
            )
    );

    static Brain<PenguinEntity> makeBrain(Brain<PenguinEntity> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initPanicActivity(brain);

        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);

        brain.useDefaultActivity();

        return brain;
    }

    private static void initCoreActivity(Brain<PenguinEntity> brain) {
        brain.addActivity(
                Activity.CORE,
                0,
                ImmutableList.of(
                        new Swim(0.8F) {
                            @Override
                            protected boolean checkExtraStartConditions(ServerLevel level, Mob mob) {
                                return mob.isBaby() && super.checkExtraStartConditions(level, mob);
                            }
                        },
                        new LookAtTargetSink(45, 90),
                        new MoveToTargetSink(),
                        new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                        new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS)
                )
        );
    }

    private static void initIdleActivity(Brain<PenguinEntity> brain) {
        brain.addActivity(
                Activity.IDLE,
                ImmutableList.of(
                        Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6F, UniformInt.of(30, 60))),
                        Pair.of(1, new AnimalMakeLove(ReAnimalEntities.PENGUIN, 1F, 1)),
                        Pair.of(
                                2,
                                new RunOne<>(
                                        ImmutableList.of(
                                                Pair.of(new FollowTemptation(entity -> 1.25F, entity -> entity.isBaby() ? 1D : 2D), 1),
                                                Pair.of(BabyFollowAdult.create(UniformInt.of(2, 4), 1.25F), 1)
                                        )
                                )
                        ),
                        Pair.of(3, new SwitchEnvironment()),
                        Pair.of(4, new HuntFish()),
                        Pair.of(5, new RandomLookAround(UniformInt.of(150, 250), 30F, 0F, 0F)),
                        Pair.of(
                                6,
                                new RunOne<>(
                                        ImmutableMap.of(
                                                MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                                                MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT
                                        ),
                                        ImmutableList.of(
                                                Pair.of(strollOnLand(), 1),
                                                Pair.of(BehaviorBuilder.triggerIf(penguin -> !penguin.isBaby(),
                                                        (OneShot<? super PenguinEntity>) RandomStroll.swim(1.2F)), 1),
                                                Pair.of(SetWalkTargetFromLookTarget.create(1F, 3), 1),
                                                Pair.of(new DoNothing(30, 60), 1)
                                        )
                                )
                        )
                )
        );
    }

    private static OneShot<PenguinEntity> strollOnLand() {
        return BehaviorBuilder.create(instance -> instance.group(
                instance.absent(MemoryModuleType.WALK_TARGET)
        ).apply(instance, walkTarget -> (level, penguin, gameTime) -> {
            if (penguin.isInWater())
                return false;

            var target = penguin.shoreStroll.getLandTarget(level, penguin);

            if (target == null)
                return false;

            walkTarget.set(new WalkTarget(target, 1F, 0));

            return true;
        }));
    }

    private static void initPanicActivity(Brain<PenguinEntity> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(
                Activity.PANIC,
                10,
                ImmutableList.of(
                        new AnimalPanic<>(
                                1.5F,
                                mob -> DamageTypeTags.PANIC_CAUSES
                        )
                ),
                MemoryModuleType.IS_PANICKING
        );
    }

    public static void updateActivity(PenguinEntity entity) {
        entity.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, Activity.IDLE));
    }

    public static class HuntFish extends Behavior<PenguinEntity> {
        private static final UniformInt HUNT_COOLDOWN = UniformInt.of(400, 800);

        private Entity target;

        private long nextHunt;
        private long nextAttack;

        public HuntFish() {
            super(ImmutableMap.of(
                    MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                    MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED,
                    MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT,
                    MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.REGISTERED,
                    MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT
            ), 400);
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, PenguinEntity penguin) {
            if (penguin.isBaby() || penguin.isPassenger() || penguin.hasEnvironmentTarget()
                    || penguin.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING))
                return false;

            this.target = null;

            var range = penguin.getAttributeValue(Attributes.FOLLOW_RANGE);
            var nearestDistance = range * range;

            var canHuntInWater = penguin.isInWater() || penguin.wantsToSwim();

            for (var item : level.getEntitiesOfClass(ItemEntity.class, penguin.getBoundingBox().inflate(range),
                    item -> item.isAlive() && penguin.isFood(item.getItem()) && (canHuntInWater || !item.isInWater()))) {
                var distance = penguin.distanceToSqr(item);

                if (distance <= nearestDistance) {
                    nearestDistance = distance;
                    this.target = item;
                }
            }

            if (this.target != null)
                return true;

            if (!canHuntInWater || level.getGameTime() < this.nextHunt
                    || penguin.getBrain().hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER))
                return false;

            this.target = penguin.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get()
                    .findClosest(entity -> entity instanceof AbstractFish && entity.isAlive() && entity.isInWater()).orElse(null);

            return this.target != null;
        }

        @Override
        protected void start(ServerLevel level, PenguinEntity penguin, long gameTime) {
            if (this.target instanceof AbstractFish fish)
                penguin.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, fish);

            penguin.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, 1.2F, 0));

            this.nextAttack = gameTime;
        }

        @Override
        protected boolean canStillUse(ServerLevel level, PenguinEntity penguin, long gameTime) {
            return !penguin.hasEnvironmentTarget() && this.target.isAlive()
                    && penguin.closerThan(this.target, penguin.getAttributeValue(Attributes.FOLLOW_RANGE))
                    && (penguin.isInWater() || penguin.wantsToSwim() || this.target instanceof ItemEntity && !this.target.isInWater())
                    && !penguin.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
                    && !penguin.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET)
                    && (this.target instanceof ItemEntity || this.target.isInWater()
                    && !penguin.getBrain().hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER));
        }

        @Override
        protected void tick(ServerLevel level, PenguinEntity penguin, long gameTime) {
            penguin.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(this.target, true));
            penguin.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.target, 1.2F, 0));

            if (gameTime < this.nextAttack || !penguin.getSensing().hasLineOfSight(this.target))
                return;

            if (this.target instanceof ItemEntity item) {
                if (penguin.distanceToSqr(item) > 1.5D * 1.5D)
                    return;

                var stack = item.getItem();

                if (stack.getCount() > 1)
                    item.setItem(stack.copyWithCount(stack.getCount() - 1));
                else
                    item.discard();

                penguin.playSound(SoundEvents.GENERIC_EAT, 1F, 1F);

                penguin.gameEvent(GameEvent.EAT);

                this.nextAttack = gameTime + 20;
            } else if (penguin.isInWater() && this.target instanceof AbstractFish fish && penguin.isWithinMeleeAttackRange(fish)) {
                penguin.doHurtTarget(fish);

                this.nextAttack = gameTime + 20;
            }
        }

        @Override
        protected void stop(ServerLevel level, PenguinEntity penguin, long gameTime) {
            penguin.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
            penguin.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);

            if (!penguin.hasEnvironmentTarget()) {
                penguin.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

                penguin.getNavigation().stop();
            }

            this.target = null;
            this.nextHunt = gameTime + HUNT_COOLDOWN.sample(penguin.getRandom());
        }
    }

    public static class SwitchEnvironment extends Behavior<PenguinEntity> {
        private static final int SEARCH_COOLDOWN_TICKS = 20;

        private Path path;
        private boolean toWater;
        private long nextSwitch;

        public SwitchEnvironment() {
            super(ImmutableMap.of(
                    MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                    MemoryModuleType.ATTACK_TARGET, MemoryStatus.REGISTERED,
                    MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT
            ), 400);
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, PenguinEntity penguin) {
            if (penguin.isInWater() == penguin.wantsToSwim() || penguin.isPassenger() || level.getGameTime() < this.nextSwitch
                    || penguin.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING))
                return false;

            if ((!penguin.isInWater() || penguin.isBaby()) && (penguin.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)
                    || penguin.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)))
                return false;

            this.nextSwitch = level.getGameTime() + SEARCH_COOLDOWN_TICKS;
            this.toWater = !penguin.isInWater();

            var radius = Mth.ceil(penguin.getAttributeValue(Attributes.FOLLOW_RANGE));

            for (var i = 0; i < 40; i++) {
                var x = penguin.getBlockX() + penguin.getRandom().nextInt(radius * 2 + 1) - radius;
                var z = penguin.getBlockZ() + penguin.getRandom().nextInt(radius * 2 + 1) - radius;

                var surface = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
                var water = level.getFluidState(surface).is(FluidTags.WATER);

                if (water != this.toWater || !level.getFluidState(surface.above()).isEmpty()
                        || !level.getBlockState(surface.above()).getCollisionShape(level, surface.above()).isEmpty())
                    continue;

                if (!this.toWater && !level.getBlockState(surface).isFaceSturdy(level, surface, Direction.UP))
                    continue;

                var target = this.toWater ? surface : surface.above();
                var path = penguin.getNavigation().createPath(target, 0);

                if (path != null && path.canReach()) {
                    this.path = path;

                    penguin.setEnvironmentTarget(target);

                    return true;
                }
            }

            return false;
        }

        @Override
        protected void start(ServerLevel level, PenguinEntity penguin, long gameTime) {
            penguin.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(penguin.getEnvironmentTarget(), 1.2F, 0));

            penguin.getNavigation().moveTo(this.path, 1.2D);
        }

        @Override
        protected boolean canStillUse(ServerLevel level, PenguinEntity penguin, long gameTime) {
            return penguin.isInWater() != this.toWater && penguin.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)
                    && !penguin.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
                    && !penguin.getBrain().hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                    && !penguin.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET);
        }

        @Override
        protected void stop(ServerLevel level, PenguinEntity penguin, long gameTime) {
            penguin.setEnvironmentTarget(null);

            penguin.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

            penguin.getNavigation().stop();

            this.nextSwitch = gameTime + SEARCH_COOLDOWN_TICKS;
        }
    }
}

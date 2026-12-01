package it.hurts.shatterbyte.reanimal.common.entity.hippopotamus;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.SeekShallowWater;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSensorTypes;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.util.RandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

public class HippopotamusAI {
    private static final ImmutableList<SensorType<? extends Sensor<? super HippopotamusEntity>>> SENSOR_TYPES = ImmutableList.of(
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.HURT_BY,
            ReAnimalSensorTypes.HIPPOPOTAMUS_TEMPTATIONS,
            SensorType.NEAREST_ADULT,
            SensorType.NEAREST_PLAYERS
    );

    private static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
            MemoryModuleType.IS_PANICKING,
            MemoryModuleType.HURT_BY,
            MemoryModuleType.HURT_BY_ENTITY,
            MemoryModuleType.WALK_TARGET,
            MemoryModuleType.LOOK_TARGET,
            MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
            MemoryModuleType.PATH,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            MemoryModuleType.TEMPTING_PLAYER,
            MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
            MemoryModuleType.GAZE_COOLDOWN_TICKS,
            MemoryModuleType.BREED_TARGET,
            MemoryModuleType.IS_PREGNANT,
            MemoryModuleType.NEAREST_VISIBLE_ADULT,
            MemoryModuleType.DANGER_DETECTED_RECENTLY,
            MemoryModuleType.ATTACK_TARGET,
            MemoryModuleType.ATTACK_COOLING_DOWN,
            MemoryModuleType.NEAREST_VISIBLE_PLAYER
    );

    public static final int ATTACK_ANIMATION_TICKS = 12;
    private static final int ATTACK_HIT_TICK = ATTACK_ANIMATION_TICKS - 1;
    private static final int ATTACK_COOLDOWN_TICKS = 20;

    public static Brain.Provider<HippopotamusEntity> brainProvider() {
        return BrainUtil.provider(MEMORY_TYPES, SENSOR_TYPES);
    }

    public static Brain<?> makeBrain(Brain<HippopotamusEntity> brain) {
        initCoreActivity(brain);
        initRestActivity(brain);
        initIdleActivity(brain);
        BrainUtil.addPanicActivity(brain);
        initFightActivity(brain);

        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();

        return brain;
    }

    private static void initCoreActivity(Brain<HippopotamusEntity> brain) {
        BrainUtil.<HippopotamusEntity>addActivity(brain,
                Activity.CORE,
                0,
                ImmutableList.of(
                        new HippopotamusPanic(),
                        new LayCooldownBehavior(),
                        new GiveBirthBehavior(),
                        new LookAtTargetSink(45, 90),
                        new MoveToTargetSink(600, 800),
                        new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                        new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS)
                )
        );
    }

    private static void initIdleActivity(Brain<HippopotamusEntity> brain) {
        BrainUtil.<HippopotamusEntity>addActivity(brain,
                Activity.IDLE,
                ImmutableList.of(
                        Pair.of(0, StartAttacking.create(HippopotamusAI::findNearestAttackableEntity)),
                        Pair.of(1, new LayBehavior()),
                        Pair.of(2, SetEntityLookTargetSometimes.create(net.minecraft.world.entity.EntityTypes.PLAYER, 6F, UniformInt.of(30, 60))),
                        Pair.of(3, new AnimalMakeLove(ReAnimalEntities.HIPPOPOTAMUS, 1F, 1)),
                        Pair.of(
                                4,
                                new RunOne<>(
                                        ImmutableMap.of(MemoryModuleType.IS_PREGNANT, MemoryStatus.VALUE_ABSENT),
                                        ImmutableList.of(
                                                Pair.of(new FollowTemptation(entity -> 1.25F, entity -> entity.isBaby() ? 1D : 2D), 1),
                                                Pair.of(BabyFollowAdult.create(UniformInt.of(4, 8), 1.25F), 1)
                                        )
                                )
                        ),
                        Pair.of(5, new RandomLookAround(UniformInt.of(150, 250), 30F, 0F, 0F)),
                        Pair.of(
                                6,
                                new RunOne<>(
                                        ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                                        ImmutableList.of(
                                                Pair.of(new SeekShallowWater<HippopotamusEntity>(entity -> !entity.isLaying(), 1F), 1),
                                                Pair.of(RandomStroll.stroll(1F), 1),
                                                Pair.of(SetWalkTargetFromLookTarget.create(1F, 3), 1),
                                                Pair.of(new DoNothing(30, 60), 1)
                                        )
                                )
                        )
                )
        );
    }

    private static void initRestActivity(Brain<HippopotamusEntity> brain) {
        BrainUtil.<HippopotamusEntity>addActivity(brain,
                Activity.REST,
                0,
                ImmutableList.of(new BreatheAirBehavior())
        );
    }

    private static void initFightActivity(Brain<HippopotamusEntity> brain) {
        BrainUtil.<HippopotamusEntity>addActivityAndRemoveMemoryWhenStopped(brain,
                Activity.FIGHT,
                10,
                ImmutableList.of(
                        SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1F),
                        new HippopotamusAttack(ATTACK_ANIMATION_TICKS, ATTACK_HIT_TICK, ATTACK_COOLDOWN_TICKS),
                        StopAttackingIfTargetInvalid.create()
                ),
                MemoryModuleType.ATTACK_TARGET
        );
    }

    public static void updateActivity(HippopotamusEntity entity) {
        var brain = (Brain<HippopotamusEntity>) entity.getBrain();
        var needsAir = needsAir(entity);

        if (needsAir != brain.isActive(Activity.REST))
            brain.stopAll((ServerLevel) entity.level(), entity);

        if (needsAir)
            brain.setActiveActivityIfPossible(Activity.REST);
        else
            brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, Activity.FIGHT, Activity.IDLE));
    }

    private static boolean needsAir(HippopotamusEntity entity) {
        return entity.getAirSupply() < entity.getMaxAirSupply() / 3
                || entity.getBrain().isActive(Activity.REST) && entity.getAirSupply() < entity.getMaxAirSupply();
    }

    public static Predicate<ItemStack> getTemptations() {
        return stack -> stack.is(ReAnimalTags.Items.HIPPOPOTAMUS_FOOD);
    }

    private static Optional<LivingEntity> getAttackTarget(HippopotamusEntity entity) {
        return entity.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
    }

    private static Optional<? extends LivingEntity> findNearestAttackableEntity(net.minecraft.server.level.ServerLevel level, HippopotamusEntity entity) {
        var brain = entity.getBrain();

        if (entity.isBaby() || brain.hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                || !brain.hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES))
            return Optional.empty();

        var followRange = entity.getAttributeValue(Attributes.FOLLOW_RANGE);
        var maxDistanceSq = followRange * followRange;

        var playerTarget = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER)
                .filter(target -> isValidTarget(entity, target) && target.distanceToSqr(entity) <= maxDistanceSq);

        if (playerTarget.isPresent())
            return playerTarget;

        return brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .orElse(NearestVisibleLivingEntities.empty())
                .findClosest(target -> isValidTarget(entity, target) && target.distanceToSqr(entity) <= maxDistanceSq);
    }

    public static boolean isValidTarget(HippopotamusEntity self, LivingEntity target) {
        return !self.isBaby() && !self.isPanicking() && !needsAir(self) && target.getType() != ReAnimalEntities.HIPPOPOTAMUS && !(target instanceof Monster)
                && self.level() instanceof net.minecraft.server.level.ServerLevel serverLevel && Sensor.isEntityAttackable(serverLevel, self, target) && !HippopotamusAI.isHoldingFavoriteFood(target);
    }

    public static boolean isHoldingFavoriteFood(LivingEntity target) {
        return target.getMainHandItem().is(ReAnimalTags.Items.HIPPOPOTAMUS_FOOD) || target.getOffhandItem().is(ReAnimalTags.Items.HIPPOPOTAMUS_FOOD);
    }

    private static class HippopotamusPanic extends AnimalPanic<HippopotamusEntity> {
        private HippopotamusPanic() {
            super(2.5F, mob -> mob.isBaby() ? DamageTypeTags.PANIC_CAUSES : DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES, HippopotamusPanic::getPanicPosition);
        }

        private static Vec3 getPanicPosition(HippopotamusEntity entity) {
            if (!entity.isInWater())
                return LandRandomPos.getPos(entity, 5, 4);

            return RandomPos.generateRandomPos(entity, () -> {
                var pos = entity.blockPosition().offset(RandomPos.generateRandomDirection(entity.getRandom(), 5, 4));

                return entity.getNavigation().isStableDestination(pos) && entity.level().getFluidState(pos).is(FluidTags.WATER) ? pos : null;
            });
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, HippopotamusEntity entity) {
            return !needsAir(entity) && super.checkExtraStartConditions(level, entity);
        }
    }

    private static class BreatheAirBehavior extends Behavior<HippopotamusEntity> {
        private static final int SEARCH_RADIUS = 32;
        private long nextSearchTick;

        public BreatheAirBehavior() {
            super(ImmutableMap.of());
        }

        @Override
        protected void start(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            var brain = entity.getBrain();

            brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
            brain.eraseMemory(MemoryModuleType.PATH);
            entity.getNavigation().stop();

            if (entity.getLayState() != HippopotamusEntity.LayState.STANDING)
                entity.finishGettingUp();

            this.nextSearchTick = gameTime;
        }

        @Override
        protected boolean canStillUse(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            return needsAir(entity);
        }

        @Override
        protected boolean timedOut(long gameTime) {
            return false;
        }

        @Override
        protected void tick(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            var navigation = entity.getNavigation();
            var brain = entity.getBrain();

            if (!entity.isEyeInFluid(FluidTags.WATER)) {
                navigation.stop();
                brain.eraseMemory(MemoryModuleType.WALK_TARGET);
                brain.eraseMemory(MemoryModuleType.PATH);

                return;
            }

            if (gameTime < this.nextSearchTick || !navigation.isDone())
                return;

            this.nextSearchTick = gameTime + 40;

            var origin = entity.blockPosition();
            var random = entity.getRandom();
            var targets = new HashSet<BlockPos>();

            for (var i = 0; i < 64; i++) {
                var column = origin.offset(random.nextInt(SEARCH_RADIUS * 2 + 1) - SEARCH_RADIUS, 0, random.nextInt(SEARCH_RADIUS * 2 + 1) - SEARCH_RADIUS);

                if (!level.hasChunkAt(column))
                    continue;

                var pos = level.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, column);

                if (level.getFluidState(pos.above(Mth.floor(entity.getEyeHeight()))).isEmpty() && navigation.isStableDestination(pos))
                    targets.add(pos);
            }

            var waterMalus = entity.getPathfindingMalus(PathType.WATER);

            entity.setPathfindingMalus(PathType.WATER, 0F);

            var path = navigation.createPath(targets, 0);

            entity.setPathfindingMalus(PathType.WATER, waterMalus);

            if (path != null) {
                navigation.moveTo(path, 1.5D);
                brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(path.getTarget(), 1.5F, 0));
            }
        }

        @Override
        protected void stop(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            entity.getNavigation().stop();
            entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            entity.getBrain().eraseMemory(MemoryModuleType.PATH);
        }
    }

    private static class GiveBirthBehavior extends Behavior<HippopotamusEntity> {
        private static final int MAX_BIRTH_WALK_TICKS = 400;

        private BlockPos birthPos;
        private long birthDeadline;

        public GiveBirthBehavior() {
            super(ImmutableMap.of(
                    MemoryModuleType.IS_PREGNANT, MemoryStatus.VALUE_PRESENT,
                    MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT
            ), MAX_BIRTH_WALK_TICKS);
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, HippopotamusEntity entity) {
            return !entity.isLaying() && !needsAir(entity);
        }

        @Override
        protected void start(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            this.birthPos = null;
            this.birthDeadline = gameTime + MAX_BIRTH_WALK_TICKS;

            if (!SeekShallowWater.isShallowWater(level, entity, entity.blockPosition()) && SeekShallowWater.walkToWater(level, entity, 32))
                this.birthPos = entity.getBrain().getMemory(MemoryModuleType.WALK_TARGET).get().getTarget().currentBlockPosition();
        }

        @Override
        protected boolean canStillUse(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            return entity.getBrain().hasMemoryValue(MemoryModuleType.IS_PREGNANT)
                    && !needsAir(entity)
                    && !entity.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
                    && !entity.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
        }

        @Override
        protected void tick(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            var brain = entity.getBrain();

            if (this.birthPos != null && !entity.blockPosition().equals(this.birthPos) && gameTime < this.birthDeadline
                    && brain.getMemory(MemoryModuleType.WALK_TARGET).map(target -> target.getTarget().currentBlockPosition().equals(this.birthPos)).orElse(false))
                return;

            var baby = entity.getBreedOffspring(level, entity);

            if (baby != null) {
                baby.snapTo(entity.getX(), entity.getY(), entity.getZ(), 0F, 0F);
                level.addFreshEntityWithPassengers(baby);
            }

            entity.getNavigation().stop();
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
            brain.eraseMemory(MemoryModuleType.PATH);
            brain.eraseMemory(MemoryModuleType.IS_PREGNANT);
        }
    }

    public static class LayCooldownBehavior extends Behavior<HippopotamusEntity> {
        public LayCooldownBehavior() {
            super(ImmutableMap.of(), 1200);
        }

        @Override
        protected boolean canStillUse(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            return true;
        }

        @Override
        protected void tick(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            if (entity.layCooldown > 0)
                entity.layCooldown--;
        }
    }

    public static class LayBehavior extends Behavior<HippopotamusEntity> {
        public LayBehavior() {
            super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT), 1200);
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, HippopotamusEntity entity) {
            return entity.layCooldown == 0 && entity.canStartLaying();
        }

        @Override
        protected void start(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            entity.startLayingDown();
        }

        @Override
        protected boolean canStillUse(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            return entity.getLayState() != HippopotamusEntity.LayState.STANDING;
        }

        @Override
        protected void tick(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            var brain = entity.getBrain();
            var layState = entity.getLayState();

            var shouldAbort = brain.hasMemoryValue(MemoryModuleType.IS_PANICKING)
                    || brain.hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                    || brain.hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                    || entity.isInLove()
                    || brain.hasMemoryValue(MemoryModuleType.IS_PREGNANT)
                    || entity.isInWater();

            if ((layState == HippopotamusEntity.LayState.LAYING_DOWN || layState == HippopotamusEntity.LayState.LAYING) && shouldAbort) {
                entity.startGettingUp();
                layState = entity.getLayState();
            }

            switch (layState) {
                case LAYING_DOWN -> {
                    if (--entity.layTime <= 0) {
                        entity.layTime = HippopotamusEntity.LAY_DURATION.sample(entity.getRandom());
                        entity.setLayState(HippopotamusEntity.LayState.LAYING);
                    }
                }
                case LAYING -> {
                    entity.getNavigation().stop();

                    if (--entity.layTime <= 0)
                        entity.startGettingUp();
                }
                case GETTING_UP -> {
                    if (--entity.layTime <= 0)
                        entity.finishGettingUp();
                }
                default -> {
                }
            }
        }

        @Override
        protected void stop(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            if (entity.getLayState() != HippopotamusEntity.LayState.STANDING)
                entity.finishGettingUp();
        }
    }

    private static class HippopotamusAttack extends Behavior<HippopotamusEntity> {
        private final int animationLength;
        private final int hitTick;
        private final int cooldownTicks;
        private int elapsedTicks;
        private boolean dealtDamage;

        public HippopotamusAttack(int animationLength, int hitTick, int cooldownTicks) {
            super(ImmutableMap.of(
                    MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT,
                    MemoryModuleType.ATTACK_COOLING_DOWN, MemoryStatus.REGISTERED
            ));

            this.animationLength = animationLength;
            this.hitTick = hitTick;
            this.cooldownTicks = cooldownTicks;
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, HippopotamusEntity entity) {
            return !entity.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_COOLING_DOWN)
                    && HippopotamusAI.getAttackTarget(entity).filter(entity::isWithinMeleeAttackRange).isPresent();
        }

        @Override
        protected void start(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            this.elapsedTicks = 0;
            this.dealtDamage = false;

            entity.startAttackAnimation();
        }

        @Override
        protected boolean canStillUse(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            return this.elapsedTicks < this.animationLength
                    && HippopotamusAI.getAttackTarget(entity).filter(LivingEntity::isAlive).isPresent();
        }

        @Override
        protected void tick(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            this.elapsedTicks++;

            HippopotamusAI.getAttackTarget(entity).ifPresent(target -> {
                entity.getLookControl().setLookAt(target, 30F, 30F);

                if (!this.dealtDamage && this.elapsedTicks == this.hitTick && entity.isWithinMeleeAttackRange(target)) {
                    this.dealtDamage = entity.doHurtTarget((net.minecraft.server.level.ServerLevel) entity.level(), target);

                    if (this.dealtDamage)
                        entity.playSound(ReAnimalSoundEvents.HIPPOPOTAMUS_BITE, 1F, 1F);
                }
            });
        }

        @Override
        protected void stop(ServerLevel level, HippopotamusEntity entity, long gameTime) {
            entity.setAttacking(false);

            entity.getBrain().setMemoryWithExpiry(MemoryModuleType.ATTACK_COOLING_DOWN, Boolean.TRUE, this.cooldownTicks);
        }
    }
}

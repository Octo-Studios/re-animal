package it.hurts.shatterbyte.reanimal.common.entity.vulture;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSensorTypes;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.behavior.Swim;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Set;
import java.util.function.Predicate;

public class VultureAI {
    private static final double MAX_PREY_DISTANCE_SQR = 64D * 64D;

    private static final ImmutableList<SensorType<? extends Sensor<? super VultureEntity>>> SENSOR_TYPES = ImmutableList.of(
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.HURT_BY,
            ReAnimalSensorTypes.VULTURE_TEMPTATIONS,
            SensorType.NEAREST_ADULT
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
            MemoryModuleType.NEAREST_VISIBLE_ADULT,
            MemoryModuleType.DANGER_DETECTED_RECENTLY
    );

    public static Brain.Provider<VultureEntity> brainProvider() {
        return BrainUtil.provider(MEMORY_TYPES, SENSOR_TYPES);
    }

    public static Brain<?> makeBrain(Brain<VultureEntity> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);

        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();

        return brain;
    }

    private static void initCoreActivity(Brain<VultureEntity> brain) {
        BrainUtil.<VultureEntity>addActivity(brain,
                Activity.CORE,
                0,
                ImmutableList.of(
                        new Swim<>(0.8F),
                        new LookAtTargetSink(45, 90),
                        new MoveToTargetSink(),
                        new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                        new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS)
                )
        );
    }

    private static void initIdleActivity(Brain<VultureEntity> brain) {
        BrainUtil.<VultureEntity>addActivity(brain,
                Activity.IDLE,
                ImmutableList.of(
                        Pair.of(0, SetEntityLookTargetSometimes.create(EntityTypes.PLAYER, 8F, UniformInt.of(30, 60))),
                        Pair.of(1, new AnimalMakeLove(ReAnimalEntities.VULTURE, 1F, 1)),
                        Pair.of(
                                2,
                                new RunOne<>(
                                        ImmutableList.of(
                                                Pair.of(new FollowTemptation(vulture -> 1.2F, vulture -> 1.2D), 1),
                                                Pair.of(BabyFollowAdult.create(UniformInt.of(2, 4), 1.1F), 1)
                                        )
                                )
                        ),
                        Pair.of(3, new VultureRetaliateTask()),
                        Pair.of(4, new VultureHuntWoundedTask()),
                        Pair.of(5, new VultureChaseAndAttackTask()),
                        Pair.of(6, new VultureEatGroundMeatTask()),
                        Pair.of(7, new RandomLookAround(UniformInt.of(150, 250), 30F, 0F, 0F)),
                        Pair.of(
                                8,
                                new RunOne<>(
                                        ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                                        ImmutableList.of(
                                                Pair.of(new VultureCircleTask(), 2),
                                                Pair.of(RandomStroll.stroll(1.1F), 1),
                                                Pair.of(SetWalkTargetFromLookTarget.create(1.1F, 3), 1),
                                                Pair.of(new DoNothing(80, 160), 6)
                                        )
                                )
                        )
                )
        );
    }

    public static void updateActivity(VultureEntity entity) {
        entity.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.IDLE));
    }

    public static Predicate<ItemStack> getTemptations() {
        return stack -> stack.is(ReAnimalTags.Items.VULTURE_FOOD);
    }

    private static boolean isValidPrey(VultureEntity vulture, LivingEntity prey) {
        return prey.isAlive()
                && !prey.isInvulnerable()
                && !prey.isInWater()
                && !(prey instanceof VultureEntity)
                && !(prey instanceof Player player && (player.isCreative() || player.isSpectator()))
                && vulture.distanceToSqr(prey) <= MAX_PREY_DISTANCE_SQR;
    }

    static class VultureCircleTask extends Behavior<VultureEntity> {
        private Vec3 center;
        private Vec3 landingTarget;
        private double radius;
        private double height;
        private double descentHeight;
        private double descentRadius;
        private int direction;
        private int circlingTicks;
        private boolean descending;
        private long nextStartTime;

        VultureCircleTask() {
            super(ImmutableMap.of(
                    MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.TEMPTING_PLAYER, MemoryStatus.VALUE_ABSENT,
                    MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT
            ), 2400);
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, VultureEntity entity) {
            if (entity.isBaby() || entity.isInWater() || entity.getTarget() != null
                    || !entity.getNavigation().isDone() || level.getGameTime() < nextStartTime
                    || !level.canSeeSky(entity.blockPosition()))
                return false;

            radius = 12D + entity.getRandom().nextDouble() * 8D;
            direction = entity.getRandom().nextBoolean() ? 1 : -1;

            var angle = entity.getYRot() * Mth.DEG_TO_RAD + (direction < 0 ? Math.PI : 0D);

            center = entity.position().add(-Math.cos(angle) * radius, 0D, -Math.sin(angle) * radius);

            var ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(center));

            if (!level.getFluidState(ground.below()).isEmpty())
                return false;

            landingTarget = Vec3.atBottomCenterOf(ground);
            height = Math.max(entity.getY(), ground.getY());

            for (var i = 0; i < 8; i++) {
                var sampleAngle = i * Math.PI / 4D;
                var sample = BlockPos.containing(center.x + Math.cos(sampleAngle) * radius, height, center.z + Math.sin(sampleAngle) * radius);

                height = Math.max(height, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sample).getY());
            }

            height += 12D + entity.getRandom().nextInt(7);

            return height < level.getMaxY();
        }

        @Override
        protected void start(ServerLevel level, VultureEntity entity, long gameTime) {
            circlingTicks = 600 + entity.getRandom().nextInt(401);
            descending = false;

            entity.getNavigation().stop();

            entity.getMoveControl().setWait();

            entity.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);

            entity.setCircling(true);
        }

        @Override
        protected boolean canStillUse(ServerLevel level, VultureEntity entity, long gameTime) {
            var target = entity.getTarget();

            return !entity.isBaby() && !entity.isInWater()
                    && (target == null || isValidPrey(entity, target) && entity.getY() > target.getBoundingBox().maxY + entity.getBbHeight())
                    && !entity.horizontalCollision && (!descending || !entity.onGround())
                    && !entity.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)
                    && !entity.getBrain().hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                    && !entity.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET);
        }

        @Override
        protected void tick(ServerLevel level, VultureEntity entity, long gameTime) {
            var prey = entity.getTarget();

            if (prey != null) {
                if (!descending)
                    beginDescent(entity, prey.position());
                else
                    center = prey.position();
            }

            if (!descending && prey == null && gameTime % 20L == 0L) {
                var food = level.getEntitiesOfClass(ItemEntity.class, entity.getBoundingBox().inflate(32D),
                                item -> item.onGround() && item.getItem().is(ReAnimalTags.Items.VULTURE_FOOD) && entity.hasLineOfSight(item))
                        .stream().min(Comparator.comparingDouble(entity::distanceToSqr)).orElse(null);

                if (food != null)
                    beginDescent(entity, food.position());
            }

            if (!descending && entity.getY() >= height - 2D) {
                entity.setGliding(true);

                height = Math.min(level.getMaxY() - entity.getBbHeight(), height + 0.005D);

                if (--circlingTicks <= 0)
                    beginDescent(entity, landingTarget);
            }

            if (descending) {
                height = Math.max(center.y - 0.1D, height - 0.05D);
                radius = descentHeight > center.y ? descentRadius * Math.max(0D, height - center.y) / (descentHeight - center.y) : 0D;
            }

            var angle = Math.atan2(entity.getZ() - center.z, entity.getX() - center.x) + direction * 0.25D;
            var target = new Vec3(center.x + Math.cos(angle) * radius, height, center.z + Math.sin(angle) * radius);
            var offset = target.subtract(entity.position());
            var speed = Math.min(entity.getAttributeValue(Attributes.FLYING_SPEED), offset.length());
            var motion = entity.getDeltaMovement().lerp(offset.normalize().scale(speed), 0.1D);

            entity.setDeltaMovement(motion);
            entity.setYRot((float) (Mth.atan2(motion.z, motion.x) * Mth.RAD_TO_DEG) - 90F);
            entity.yBodyRot = entity.getYRot();
        }

        private void beginDescent(VultureEntity entity, Vec3 target) {
            descending = true;
            center = target;
            height = entity.getY();
            descentHeight = height;
            descentRadius = Math.hypot(entity.getX() - center.x, entity.getZ() - center.z);

            entity.setGliding(true);
        }

        @Override
        protected void stop(ServerLevel level, VultureEntity entity, long gameTime) {
            entity.setCircling(false);
            entity.setGliding(false);

            nextStartTime = gameTime + 200 + entity.getRandom().nextInt(401);

            if (entity.getTarget() != null && !isValidPrey(entity, entity.getTarget()))
                entity.setTarget(null);

            if (!entity.onGround() && !entity.isInWater() && entity.getTarget() == null
                    && !entity.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)
                    && !entity.getBrain().hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                    && !entity.getBrain().hasMemoryValue(MemoryModuleType.BREED_TARGET)) {
                var ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, entity.blockPosition());

                entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(ground, 1F, 0));
            }
        }
    }

    static class VultureRetaliateTask extends Behavior<VultureEntity> {
        VultureRetaliateTask() {
            super(ImmutableMap.of(
                    MemoryModuleType.HURT_BY_ENTITY, MemoryStatus.VALUE_PRESENT
            ));
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, VultureEntity entity) {
            return entity.getBrain().getMemory(MemoryModuleType.HURT_BY_ENTITY)
                    .filter(attacker -> isValidPrey(entity, attacker))
                    .isPresent();
        }

        @Override
        protected void start(ServerLevel level, VultureEntity entity, long gameTime) {
            entity.getBrain().getMemory(MemoryModuleType.HURT_BY_ENTITY)
                    .filter(attacker -> isValidPrey(entity, attacker))
                    .ifPresent(entity::setTarget);

            entity.getBrain().eraseMemory(MemoryModuleType.HURT_BY_ENTITY);
            entity.getBrain().eraseMemory(MemoryModuleType.HURT_BY);
        }
    }

    static class VultureHuntWoundedTask extends Behavior<VultureEntity> {
        private static final double SEARCH_RADIUS_SQR = 16D * 16D;
        private static final double CIRCLING_SEARCH_RADIUS = 48D;

        private static final float HEALTH_RATIO_THRESHOLD = 0.25F;

        VultureHuntWoundedTask() {
            super(ImmutableMap.of(
                    MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT
            ));
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, VultureEntity entity) {
            return !entity.isBaby() && entity.getTarget() == null && level.getGameTime() % 20L == 0L;
        }

        @Override
        protected void start(ServerLevel level, VultureEntity entity, long gameTime) {
            if (entity.isCircling() && entity.isGliding()) {
                level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(CIRCLING_SEARCH_RADIUS),
                                candidate -> isWounded(entity, candidate)
                                        && entity.distanceToSqr(candidate) <= CIRCLING_SEARCH_RADIUS * CIRCLING_SEARCH_RADIUS
                                        && !candidate.isInvisible() && entity.hasLineOfSight(candidate))
                        .stream().min(Comparator.comparingDouble(entity::distanceToSqr))
                        .ifPresent(entity::setTarget);

                return;
            }

            entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                    .flatMap(visible -> visible.findClosest(candidate -> entity.distanceToSqr(candidate) <= SEARCH_RADIUS_SQR
                            && isWounded(entity, candidate)))
                    .ifPresent(entity::setTarget);
        }

        private static boolean isWounded(VultureEntity entity, LivingEntity candidate) {
            return isValidPrey(entity, candidate)
                    && candidate.getHealth() / candidate.getMaxHealth() < HEALTH_RATIO_THRESHOLD;
        }
    }

    static class VultureChaseAndAttackTask extends Behavior<VultureEntity> {
        VultureChaseAndAttackTask() {
            super(ImmutableMap.of());
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, VultureEntity entity) {
            var target = entity.getTarget();

            return !entity.isCircling() && target != null && isValidPrey(entity, target);
        }

        @Override
        protected boolean canStillUse(ServerLevel level, VultureEntity entity, long gameTime) {
            var target = entity.getTarget();

            return !entity.isCircling() && target != null && isValidPrey(entity, target);
        }

        @Override
        protected void tick(ServerLevel level, VultureEntity entity, long gameTime) {
            var target = entity.getTarget();

            if (target == null || !isValidPrey(entity, target)) {
                entity.setTarget(null);

                entity.getNavigation().stop();

                return;
            }

            entity.getNavigation().moveTo(target, 1.4D);

            if (entity.distanceToSqr(target) <= 4D && gameTime % 20L == 0L && entity.hasLineOfSight(target))
                entity.doHurtTarget(level, target);
        }

        @Override
        protected void stop(ServerLevel level, VultureEntity entity, long gameTime) {
            var target = entity.getTarget();

            if (target == null || !isValidPrey(entity, target))
                entity.setTarget(null);

            entity.getNavigation().stop();
        }
    }

    static class VultureEatGroundMeatTask extends Behavior<VultureEntity> {
        private static final double SEARCH_RADIUS = 16D;

        private ItemEntity targetItem;

        VultureEatGroundMeatTask() {
            super(ImmutableMap.of());
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, VultureEntity entity) {
            if (entity.getTarget() != null || entity.isCircling())
                return false;

            if (!entity.getNavigation().isDone())
                return false;

            var box = entity.getBoundingBox().inflate(SEARCH_RADIUS);
            var items = level.getEntitiesOfClass(ItemEntity.class, box, item -> {
                var stack = item.getItem();

                return !item.isRemoved()
                        && stack.is(ReAnimalTags.Items.VULTURE_FOOD);
            });

            if (items.isEmpty())
                return false;

            items.sort((firstItem, secondItem) -> {
                var firstDistanceSqr = entity.distanceToSqr(firstItem);
                var secondDistanceSqr = entity.distanceToSqr(secondItem);

                return Double.compare(firstDistanceSqr, secondDistanceSqr);
            });

            targetItem = items.getFirst();

            return true;
        }

        @Override
        protected boolean canStillUse(ServerLevel level, VultureEntity entity, long gameTime) {
            if (targetItem == null || targetItem.isRemoved())
                return false;

            if (entity.getTarget() != null)
                return false;

            var maxDistanceSqr = SEARCH_RADIUS * SEARCH_RADIUS;

            if (entity.distanceToSqr(targetItem) > maxDistanceSqr)
                return false;

            return true;
        }

        @Override
        protected void start(ServerLevel level, VultureEntity entity, long gameTime) {
            if (targetItem == null || targetItem.isRemoved())
                return;

            entity.getNavigation().moveTo(targetItem, 1.2D);
        }

        @Override
        protected void tick(ServerLevel level, VultureEntity entity, long gameTime) {
            if (targetItem == null || targetItem.isRemoved()) {
                entity.getNavigation().stop();

                return;
            }

            entity.getNavigation().moveTo(targetItem, 1.2D);

            var distanceSqr = entity.distanceToSqr(targetItem);

            if (distanceSqr <= 2D && entity.hasLineOfSight(targetItem)) {
                var stack = targetItem.getItem();

                if (!stack.isEmpty() && stack.is(ReAnimalTags.Items.VULTURE_FOOD)) {
                    if (stack.getCount() > 1)
                        targetItem.setItem(stack.copyWithCount(stack.getCount() - 1));
                    else
                        targetItem.discard();
                }

                entity.getNavigation().stop();

                targetItem = null;
            }
        }

        @Override
        protected void stop(ServerLevel level, VultureEntity entity, long gameTime) {
            entity.getNavigation().stop();

            targetItem = null;
        }
    }
}

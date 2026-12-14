package it.hurts.shatterbyte.reanimal.common.entity.sea_urchin;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.common.entity.EatBlockOnSurface;
import it.hurts.shatterbyte.reanimal.common.entity.ReturnToWater;
import it.hurts.shatterbyte.reanimal.common.entity.SurfaceMoveToTargetSink;
import it.hurts.shatterbyte.reanimal.common.entity.SurfaceStroll;
import it.hurts.shatterbyte.reanimal.common.entity.starfish.StarfishEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSensorTypes;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

public class SeaUrchinAI {
    static final Brain.Provider<SeaUrchinEntity> BRAIN_PROVIDER = Brain.provider(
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
                    MemoryModuleType.AVOID_TARGET
            ),
            List.of(
                    SensorType.NEAREST_LIVING_ENTITIES,
                    SensorType.HURT_BY,
                    ReAnimalSensorTypes.SEA_URCHIN_TEMPTATIONS,
                    SensorType.NEAREST_ADULT
            )
    );

    static Brain<SeaUrchinEntity> makeBrain(Brain<SeaUrchinEntity> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initAvoidActivity(brain);

        brain.addActivity(Activity.SWIM, 0, ImmutableList.of(new ReturnToWater()));
        brain.addActivity(Activity.WORK, 0, ImmutableList.of());

        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);

        brain.useDefaultActivity();

        return brain;
    }

    private static void initCoreActivity(Brain<SeaUrchinEntity> brain) {
        brain.addActivity(
                Activity.CORE,
                0,
                ImmutableList.of(
                        new EatBlockOnSurface<>(ReAnimalTags.Blocks.SEA_URCHIN_FOOD, MemoryModuleType.AVOID_TARGET, SeaUrchinAI::updateActivity),
                        new LookAtTargetSink(45, 90),
                        new SurfaceMoveToTargetSink(),
                        new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                        new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS)
                )
        );
    }

    private static void initIdleActivity(Brain<SeaUrchinEntity> brain) {
        brain.addActivity(
                Activity.IDLE,
                ImmutableList.of(
                        Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6F, UniformInt.of(30, 60))),
                        Pair.of(1, new AnimalMakeLove(ReAnimalEntities.SEA_URCHIN, 1F, 1)),
                        Pair.of(
                                2,
                                new RunOne<>(
                                        ImmutableList.of(
                                                Pair.of(new FollowTemptation(entity -> 1.25F, entity -> entity.isBaby() ? 1D : 2D), 1),
                                                Pair.of(BabyFollowAdult.create(UniformInt.of(2, 4), 1.25F), 1)
                                        )
                                )
                        ),
                        Pair.of(3, new RandomLookAround(UniformInt.of(150, 250), 30F, 0F, 0F)),
                        Pair.of(
                                4,
                                new RunOne<>(
                                        ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                                        ImmutableList.of(
                                                Pair.of(new SurfaceStroll(1F, 4), 1),
                                                Pair.of(new DoNothing(30, 60), 1)
                                        )
                                )
                        )
                )
        );
    }

    private static void initAvoidActivity(Brain<SeaUrchinEntity> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(
                Activity.AVOID,
                10,
                ImmutableList.of(fleeStarfish()),
                MemoryModuleType.AVOID_TARGET
        );
    }

    public static void updateActivity(SeaUrchinEntity entity) {
        var brain = entity.getBrain();

        brain.setMemory(MemoryModuleType.AVOID_TARGET, brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(visible -> visible.findClosest(target -> target instanceof StarfishEntity starfish && !starfish.isBaby()
                        && entity.closerThan(target, entity.getAttributeValue(Attributes.FOLLOW_RANGE)))));

        if (!ReturnToWater.activateIfStranded(entity))
            brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, Activity.AVOID, entity.isEating() ? Activity.WORK : Activity.IDLE));
    }

    private static OneShot<SeaUrchinEntity> fleeStarfish() {
        return BehaviorBuilder.create(instance -> instance.group(
                instance.present(MemoryModuleType.AVOID_TARGET),
                instance.registered(MemoryModuleType.WALK_TARGET)
        ).apply(instance, (avoidTarget, walkTarget) -> (level, entity, gameTime) -> {
            var target = instance.get(avoidTarget);

            if (entity.isPassenger() || instance.tryGet(walkTarget).filter(walk -> walk.getSpeedModifier() == 1.5F
                    && walk.getTarget().currentPosition().distanceToSqr(target.position()) > entity.distanceToSqr(target)).isPresent())
                return false;

            var navigation = (SeaUrchinNavigation) entity.getNavigation();

            walkTarget.erase();

            navigation.stop();

            var radius = Mth.ceil(entity.getAttributeValue(Attributes.FOLLOW_RANGE));
            var random = entity.getRandom();

            for (var i = 0; i < 10; i++) {
                var cell = entity.blockPosition().offset(random.nextInt(radius * 2 + 1) - radius,
                        random.nextInt(radius * 2 + 1) - radius, random.nextInt(radius * 2 + 1) - radius);

                if (cell.equals(entity.blockPosition()) || Vec3.atCenterOf(cell).distanceToSqr(target.position()) <= entity.distanceToSqr(target)
                        || navigation.getPoints(cell).isEmpty())
                    continue;

                var path = navigation.createSurfacePath(Set.of(cell), 0, radius * 2F);

                if (path != null) {
                    walkTarget.set(new WalkTarget(path.getTarget(), 1.5F, 0));

                    navigation.moveTo(path, 1.5D);

                    return true;
                }
            }

            return false;
        }));
    }
}

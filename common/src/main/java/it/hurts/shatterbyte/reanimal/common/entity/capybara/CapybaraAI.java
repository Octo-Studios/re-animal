package it.hurts.shatterbyte.reanimal.common.entity.capybara;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.common.entity.SeekShallowWater;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

import java.util.List;

public class CapybaraAI {
    static final Brain.Provider<CapybaraEntity> BRAIN_PROVIDER = Brain.provider(
            List.of(
                    SensorType.NEAREST_LIVING_ENTITIES,
                    SensorType.HURT_BY,
                    SensorType.FOOD_TEMPTATIONS,
                    SensorType.NEAREST_ADULT
            ),
            entity -> List.of(
                    initCoreActivity(),
                    initIdleActivity(),
                    initPanicActivity()
            )
    );

    private static OneShot<CapybaraEntity> rideAdult() {
        return BehaviorBuilder.create(instance -> instance.group(
                instance.present(MemoryModuleType.NEAREST_VISIBLE_ADULT),
                instance.registered(MemoryModuleType.WALK_TARGET),
                instance.registered(MemoryModuleType.LOOK_TARGET),
                instance.absent(MemoryModuleType.TEMPTING_PLAYER)
        ).apply(instance, (nearestAdult, walkTarget, lookTarget, temptingPlayer) -> (level, entity, timestamp) -> {
            if (entity.tickCount % 20 != 0 || !(instance.get(nearestAdult) instanceof CapybaraEntity adult)
                    || !entity.canRideAdult(adult) || !entity.closerThan(adult, 4D))
                return false;

            if (entity.getBoundingBox().inflate(0.25D).intersects(adult.getBoundingBox())) {
                if (!entity.startRiding(adult))
                    return false;

                entity.getNavigation().stop();

                walkTarget.erase();
                lookTarget.erase();
                entity.getBrain().eraseMemory(MemoryModuleType.PATH);
            } else {
                lookTarget.set(new EntityTracker(adult, true));
                walkTarget.set(new WalkTarget(new EntityTracker(adult, false), 1.25F, 0));
            }

            return true;
        }));
    }

    private static ActivityData<CapybaraEntity> initCoreActivity() {
        return ActivityData.create(
                Activity.CORE,
                0,
                ImmutableList.of(
                        new Swim<>(0.8F),
                        new LookAtTargetSink(45, 90),
                        new MoveToTargetSink(600, 800),
                        new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                        new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS)
                )
        );
    }

    private static ActivityData<CapybaraEntity> initIdleActivity() {
        return ActivityData.create(
                Activity.IDLE,
                ImmutableList.of(
                        Pair.of(0, SetEntityLookTargetSometimes.create(EntityTypes.PLAYER, 6F, UniformInt.of(30, 60))),
                        Pair.of(1, new AnimalMakeLove(ReAnimalEntities.CAPYBARA, 1F, 1)),
                        Pair.of(2, rideAdult()),
                        Pair.of(
                                2,
                                new RunOne<>(
                                        ImmutableList.of(
                                                Pair.of(new FollowTemptation(entity -> 1.25F, entity -> entity.isBaby() ? 1D : 2D), 1),
                                                Pair.of(BabyFollowAdult.create(UniformInt.of(3, 6), 1.25F), 1)
                                        )
                                )
                        ),
                        Pair.of(3, new RandomLookAround(UniformInt.of(150, 250), 30F, 0F, 0F)),
                        Pair.of(
                                4,
                                new RunOne<>(
                                        ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                                        ImmutableList.of(
                                                Pair.of(new SeekShallowWater<CapybaraEntity>(entity -> entity.getSitState() == CapybaraEntity.SitState.STANDING), 1),
                                                Pair.of(RandomStroll.stroll(1F), 1),
                                                Pair.of(SetWalkTargetFromLookTarget.create(1F, 3), 1),
                                                Pair.of(new DoNothing(30, 60), 1)
                                        )
                                )
                        )
                )
        );
    }

    private static ActivityData<CapybaraEntity> initPanicActivity() {
        return ActivityData.create(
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

    public static void updateActivity(CapybaraEntity entity) {
        entity.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, Activity.IDLE));
    }
}
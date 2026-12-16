package it.hurts.shatterbyte.reanimal.common.entity.pigeon;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.common.entity.AnimalCourtship;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.FleeToPosition;
import it.hurts.shatterbyte.reanimal.common.entity.PerchOnMob;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSensorTypes;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

public class PigeonAI {
    static final Brain.Provider<PigeonEntity> BRAIN_PROVIDER = Brain.provider(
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
                    MemoryModuleType.GAZE_COOLDOWN_TICKS
            ),
            List.of(
                    SensorType.NEAREST_LIVING_ENTITIES,
                    SensorType.HURT_BY,
                    ReAnimalSensorTypes.PIGEON_TEMPTATIONS,
                    SensorType.NEAREST_ADULT
            )
    );

    static Brain<PigeonEntity> makeBrain(Brain<PigeonEntity> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);

        BrainUtil.panicActivity(brain);

        brain.addActivity(Activity.AVOID, 0, ImmutableList.of());

        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);

        brain.useDefaultActivity();

        return brain;
    }

    private static void initCoreActivity(Brain<PigeonEntity> brain) {
        brain.addActivity(
                Activity.CORE,
                0,
                ImmutableList.of(
                        new Swim(0.8F),
                        new FleeToPosition<PigeonEntity>(2.5F, mob -> ReAnimalTags.DamageTypes.PANIC_CAUSES, PigeonAI::getPanicPosition),
                        new LookAtTargetSink(45, 90),
                        new MoveToTargetSink(),
                        new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                        new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS)
                )
        );
    }

    private static void initIdleActivity(Brain<PigeonEntity> brain) {
        brain.addActivity(
                Activity.IDLE,
                ImmutableList.of(
                        Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6F, UniformInt.of(30, 60))),
                        Pair.of(1, new AnimalCourtship()),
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
                                                Pair.of(new PerchOnMob(), 1),
                                                Pair.of(RandomStroll.stroll(1F), 1),
                                                Pair.of(new DoNothing(200, 400), 1)
                                        )
                                )
                        )
                )
        );
    }

    private static Vec3 getPanicPosition(PigeonEntity pigeon) {
        if (pigeon.isBaby() || pigeon.isInWater())
            return LandRandomPos.getPos(pigeon, 5, 4);

        var direction = pigeon.getViewVector(0F);

        return AirAndWaterRandomPos.getPos(pigeon, 5, 4, 0, direction.x, direction.z, (float) (Math.PI / 2));
    }

    public static void updateActivity(PigeonEntity entity) {
        entity.getBrain().setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, entity.isScared() ? Activity.AVOID : Activity.IDLE));
    }
}

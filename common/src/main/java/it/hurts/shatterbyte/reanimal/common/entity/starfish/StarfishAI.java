package it.hurts.shatterbyte.reanimal.common.entity.starfish;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.EatBlockOnSurface;
import it.hurts.shatterbyte.reanimal.common.entity.ReturnToWater;
import it.hurts.shatterbyte.reanimal.common.entity.SurfaceMoveToTargetSink;
import it.hurts.shatterbyte.reanimal.common.entity.SurfaceStroll;
import it.hurts.shatterbyte.reanimal.common.entity.sea_urchin.SeaUrchinEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSensorTypes;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.ai.behavior.BabyFollowAdult;
import net.minecraft.world.entity.ai.behavior.CountDownCooldownTicks;
import net.minecraft.world.entity.ai.behavior.DoNothing;
import net.minecraft.world.entity.ai.behavior.FollowTemptation;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MeleeAttack;
import net.minecraft.world.entity.ai.behavior.RandomLookAround;
import net.minecraft.world.entity.ai.behavior.RunOne;
import net.minecraft.world.entity.ai.behavior.SetEntityLookTargetSometimes;
import net.minecraft.world.entity.ai.behavior.SetWalkTargetFromAttackTargetIfTargetOutOfReach;
import net.minecraft.world.entity.ai.behavior.StartAttacking;
import net.minecraft.world.entity.ai.behavior.StopAttackingIfTargetInvalid;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public class StarfishAI {
    static final Brain.Provider<StarfishEntity> BRAIN_PROVIDER = Brain.provider(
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
                    MemoryModuleType.ATTACK_COOLING_DOWN
            ),
            List.of(
                    SensorType.NEAREST_LIVING_ENTITIES,
                    SensorType.HURT_BY,
                    ReAnimalSensorTypes.STARFISH_TEMPTATIONS,
                    SensorType.NEAREST_ADULT
            )
    );

    static Brain<StarfishEntity> makeBrain(Brain<StarfishEntity> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initFightActivity(brain);

        brain.addActivity(Activity.SWIM, 0, ImmutableList.of(new ReturnToWater()));
        brain.addActivity(Activity.WORK, 0, ImmutableList.of());

        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);

        brain.useDefaultActivity();

        return brain;
    }

    private static void initCoreActivity(Brain<StarfishEntity> brain) {
        brain.addActivity(
                Activity.CORE,
                0,
                ImmutableList.of(
                        StartAttacking.create(StarfishAI::canHunt, StarfishAI::findNearestPrey),
                        new EatBlockOnSurface<>(ReAnimalTags.Blocks.STARFISH_FOOD, MemoryModuleType.ATTACK_TARGET, StarfishAI::updateActivity),
                        new LookAtTargetSink(45, 90),
                        new SurfaceMoveToTargetSink(),
                        new CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
                        new CountDownCooldownTicks(MemoryModuleType.GAZE_COOLDOWN_TICKS)
                )
        );
    }

    private static void initIdleActivity(Brain<StarfishEntity> brain) {
        brain.addActivity(
                Activity.IDLE,
                ImmutableList.of(
                        Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6F, UniformInt.of(30, 60))),
                        Pair.of(1, new AnimalMakeLove(ReAnimalEntities.STARFISH, 1F, 1)),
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
                                        ImmutableMap.of(
                                                MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT,
                                                MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT
                                        ),
                                        ImmutableList.of(
                                                Pair.of(new SurfaceStroll(1F, 4), 1),
                                                Pair.of(new DoNothing(30, 60), 1)
                                        )
                                )
                        )
                )
        );
    }

    private static void initFightActivity(Brain<StarfishEntity> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(
                Activity.FIGHT,
                10,
                ImmutableList.of(
                        StopAttackingIfTargetInvalid.create(),
                        SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.2F),
                        BehaviorBuilder.triggerIf(StarfishAI::canHunt, MeleeAttack.create(20))
                ),
                MemoryModuleType.ATTACK_TARGET
        );
    }

    public static void updateActivity(StarfishEntity entity) {
        var brain = entity.getBrain();

        if (brain.getMemory(MemoryModuleType.ATTACK_TARGET)
                .filter(target -> !canHunt(entity) || !entity.closerThan(target, entity.getAttributeValue(Attributes.FOLLOW_RANGE))).isPresent()) {
            brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            brain.eraseMemory(MemoryModuleType.WALK_TARGET);
            brain.eraseMemory(MemoryModuleType.LOOK_TARGET);

            entity.getNavigation().stop();

            entity.getMoveControl().operation = MoveControl.Operation.WAIT;
        }

        if (!ReturnToWater.activateIfStranded(entity))
            brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.PANIC, Activity.FIGHT, entity.isEating() ? Activity.WORK : Activity.IDLE));
    }

    private static boolean canHunt(StarfishEntity entity) {
        var brain = entity.getBrain();

        return !entity.isBaby() && !entity.isPassenger() && entity.isInWater() && !entity.isInLove()
                && !brain.hasMemoryValue(MemoryModuleType.IS_PANICKING)
                && !brain.hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                && !brain.hasMemoryValue(MemoryModuleType.BREED_TARGET);
    }

    private static Optional<LivingEntity> findNearestPrey(StarfishEntity entity) {
        return entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(visible -> visible.findClosest(target -> target instanceof SeaUrchinEntity
                        && BrainUtil.canAttackPrey(entity, target)));
    }
}

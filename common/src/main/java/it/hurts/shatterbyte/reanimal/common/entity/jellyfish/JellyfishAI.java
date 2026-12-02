package it.hurts.shatterbyte.reanimal.common.entity.jellyfish;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.RandomLookAround;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

import java.util.Set;

public class JellyfishAI {
    static final double BREED_DISTANCE = 2D;
    private static final double FLEE_DISTANCE = 10D;

    private static final ImmutableList<SensorType<? extends Sensor<? super JellyfishEntity>>> SENSOR_TYPES = ImmutableList.of(
            SensorType.NEAREST_LIVING_ENTITIES
    );

    private static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
            MemoryModuleType.WALK_TARGET,
            MemoryModuleType.LOOK_TARGET,
            MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
            MemoryModuleType.PATH,
            MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
            MemoryModuleType.DANGER_DETECTED_RECENTLY,
            MemoryModuleType.AVOID_TARGET,
            MemoryModuleType.BREED_TARGET
    );

    public static Brain.Provider<JellyfishEntity> brainProvider() {
        return BrainUtil.provider(MEMORY_TYPES, SENSOR_TYPES);
    }

    public static Brain<?> makeBrain(Brain<JellyfishEntity> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);

        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();

        return brain;
    }

    private static void initCoreActivity(Brain<JellyfishEntity> brain) {
        BrainUtil.<JellyfishEntity>addActivity(brain,
                Activity.CORE,
                0,
                ImmutableList.of(
                        new LookAtTargetSink(45, 90),
                        new MoveToTargetSink()
                )
        );
    }

    private static void initIdleActivity(Brain<JellyfishEntity> brain) {
        BrainUtil.<JellyfishEntity>addActivity(brain,
                Activity.IDLE,
                ImmutableList.of(
                        Pair.of(1, new JellyfishBreed()),
                        Pair.of(2, flee()),
                        Pair.of(2, wander()),
                        Pair.of(3, new RandomLookAround(UniformInt.of(120, 200), 30F, 0F, 0F))
                )
        );
    }

    public static void updateAvoidTarget(JellyfishEntity jellyfish) {
        var brain = jellyfish.getBrain();
        var attacker = jellyfish.getLastHurtByMob();

        if (jellyfish.isInWater() && attacker != null && attacker.level() == jellyfish.level() && jellyfish.closerThan(attacker, FLEE_DISTANCE))
            brain.setMemory(MemoryModuleType.AVOID_TARGET, attacker);
        else if (brain.hasMemoryValue(MemoryModuleType.AVOID_TARGET)) {
            brain.eraseMemory(MemoryModuleType.AVOID_TARGET);

            jellyfish.setMovementVector(0F, 0F, 0F);
        }
    }

    private static class JellyfishBreed extends Behavior<JellyfishEntity> {
        private static final int BREED_DELAY = 60;

        private JellyfishEntity partner;
        private long breedAt;

        public JellyfishBreed() {
            super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT));
        }

        @Override
        protected boolean checkExtraStartConditions(ServerLevel level, JellyfishEntity jellyfish) {
            if (!jellyfish.isInLove() || !jellyfish.isInWater())
                return false;

            this.partner = (JellyfishEntity) jellyfish.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElseThrow()
                    .findClosest(candidate -> candidate instanceof JellyfishEntity mate && jellyfish.canMate(mate)).orElse(null);

            return this.partner != null;
        }

        @Override
        protected void start(ServerLevel level, JellyfishEntity jellyfish, long gameTime) {
            jellyfish.getBrain().setMemory(MemoryModuleType.BREED_TARGET, this.partner);

            this.breedAt = gameTime + BREED_DELAY;
        }

        @Override
        protected boolean canStillUse(ServerLevel level, JellyfishEntity jellyfish, long gameTime) {
            return this.partner.isAlive() && jellyfish.canMate(this.partner) && jellyfish.hasLineOfSight(this.partner);
        }

        @Override
        protected boolean timedOut(long gameTime) {
            return false;
        }

        @Override
        protected void tick(ServerLevel level, JellyfishEntity jellyfish, long gameTime) {
            if (gameTime >= this.breedAt && jellyfish.closerThan(this.partner, BREED_DISTANCE)) {
                jellyfish.spawnChildFromBreeding(level, this.partner);

                this.doStop(level, jellyfish, gameTime);
            }
        }

        @Override
        protected void stop(ServerLevel level, JellyfishEntity jellyfish, long gameTime) {
            jellyfish.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);

            this.partner = null;
        }
    }

    private static OneShot<JellyfishEntity> flee() {
        return BehaviorBuilder.create(instance -> instance.group(
                instance.present(MemoryModuleType.AVOID_TARGET),
                instance.absent(MemoryModuleType.BREED_TARGET)
        ).apply(instance, (avoidTarget, breedTarget) -> (level, jellyfish, gameTime) -> {
            var away = jellyfish.position().subtract(instance.get(avoidTarget).position());
            var direction = away.normalize();
            var next = BlockPos.containing(jellyfish.getBoundingBox().getCenter().add(direction));

            if (level.getBlockState(next).isAir())
                direction = direction.multiply(1D, 0D, 1D);

            var strength = (2D - Math.max(0D, away.length() - 5D) / 5D) / 25D;

            jellyfish.setMovementVector((float) (direction.x * strength), (float) (direction.y * strength), (float) (direction.z * strength));

            return true;
        }));
    }

    private static OneShot<JellyfishEntity> wander() {
        return BehaviorBuilder.create(instance -> instance.group(
                instance.absent(MemoryModuleType.AVOID_TARGET),
                instance.absent(MemoryModuleType.BREED_TARGET)
        ).apply(instance, (avoidTarget, breedTarget) -> (level, jellyfish, gameTime) -> {
            if (jellyfish.getNoActionTime() > 160)
                jellyfish.setMovementVector(0F, 0F, 0F);
            else if (!jellyfish.hasMovementVector() || !jellyfish.isInWater() || jellyfish.getRandom().nextInt(80) == 0) {
                var angle = jellyfish.getRandom().nextFloat() * (float) (Math.PI * 2);
                var x = Mth.cos(angle) * 0.08F;
                var y = -0.14F + jellyfish.getRandom().nextFloat() * 0.28F;
                var z = Mth.sin(angle) * 0.08F;

                jellyfish.setMovementVector(x, y, z);
            }

            return true;
        }));
    }
}

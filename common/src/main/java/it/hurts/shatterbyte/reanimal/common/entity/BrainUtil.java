package it.hurts.shatterbyte.reanimal.common.entity;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public class BrainUtil {
    public static <E extends LivingEntity> void addActivity(Brain<E> brain, Activity activity, int priorityStart, ImmutableList<? extends BehaviorControl<? super E>> behaviors) {
        brain.addActivity(activity, ActivityData.createPriorityPairs(priorityStart, behaviors), Set.of(), Set.of());
    }

    public static <E extends LivingEntity> void addActivity(Brain<E> brain, Activity activity, ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> behaviors) {
        brain.addActivity(activity, behaviors, Set.of(), Set.of());
    }

    public static <E extends LivingEntity> void addActivityAndRemoveMemoryWhenStopped(Brain<E> brain, Activity activity, int priorityStart, ImmutableList<? extends BehaviorControl<? super E>> behaviors, MemoryModuleType<?> memory) {
        brain.addActivity(activity, ActivityData.createPriorityPairs(priorityStart, behaviors), Set.of(Pair.of(memory, MemoryStatus.VALUE_PRESENT)), Set.of(memory));
    }

    public static void addPanicActivity(Brain<?> brain) {
        addActivityWithConditions(brain, Activity.PANIC, ImmutableList.of(), Set.of(Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_PRESENT)));
    }

    public static <E extends LivingEntity> void addActivityWithConditions(Brain<E> brain, Activity activity, ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> behaviors, Set<Pair<MemoryModuleType<?>, MemoryStatus>> conditions) {
        brain.addActivity(activity, behaviors, conditions, Set.of());
    }

    public static <E extends LivingEntity> Brain.Provider<E> provider(Collection<? extends MemoryModuleType<?>> memories, Collection<? extends SensorType<? extends Sensor<? super E>>> sensors) {
        return Brain.provider(memories, sensors, entity -> List.of());
    }
}

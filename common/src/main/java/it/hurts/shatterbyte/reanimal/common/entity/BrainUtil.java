package it.hurts.shatterbyte.reanimal.common.entity;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonDroppingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.ActivityData;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.schedule.Activity;
import org.jspecify.annotations.Nullable;

import java.util.Set;
import java.util.function.Predicate;

public class BrainUtil {
    public static @Nullable Entity findNearbyThreat(ServerLevel level, LivingEntity animal, double horizontalRange, double verticalRange, Predicate<LivingEntity> isScaredBy) {
        var bounds = animal.getBoundingBox().inflate(horizontalRange, verticalRange, horizontalRange);

        return level.getEntities(animal, bounds, entity -> entity instanceof LivingEntity living && isScaredBy.test(living)
                || entity instanceof Projectile projectile && isFlyingProjectile(projectile)).stream().findFirst().orElse(null);
    }

    public static boolean isFlyingProjectile(Projectile projectile) {
        return !(projectile instanceof PigeonDroppingEntity) && projectile.getDeltaMovement().lengthSqr() > 0D;
    }

    public static boolean canPursueTarget(ServerLevel level, LivingEntity hunter, LivingEntity target) {
        if (hunter.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target))
            return Sensor.isEntityAttackableIgnoringLineOfSight(level, hunter, target);

        return Sensor.isEntityAttackable(level, hunter, target);
    }

    public static <E extends LivingEntity> ActivityData<E> panicActivity() {
        return ActivityData.create(Activity.PANIC, ImmutableList.of(), Set.of(Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_PRESENT)));
    }
}

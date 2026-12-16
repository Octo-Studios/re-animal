package it.hurts.shatterbyte.reanimal.common.entity;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonDroppingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.schedule.Activity;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.function.Predicate;

public class BrainUtil {
    private static final double ATTACK_REACH = Math.sqrt(2.04F) - 0.6F;

    public static @Nullable Entity findNearbyThreat(ServerLevel level, LivingEntity animal, double horizontalRange, double verticalRange, Predicate<LivingEntity> isScaredBy) {
        var bounds = animal.getBoundingBox().inflate(horizontalRange, verticalRange, horizontalRange);

        return level.getEntities(animal, bounds, entity -> entity instanceof LivingEntity living && isScaredBy.test(living)
                || entity instanceof Projectile projectile && isFlyingProjectile(projectile)).stream().findFirst().orElse(null);
    }

    public static boolean isFlyingProjectile(Projectile projectile) {
        return !(projectile instanceof PigeonDroppingEntity) && projectile.getDeltaMovement().lengthSqr() > 0D;
    }

    public static boolean isWithinMeleeAttackRange(LivingEntity attacker, LivingEntity target) {
        var bounds = attacker.getBoundingBox();

        if (attacker.isPassenger()) {
            var vehicle = attacker.getVehicle().getBoundingBox();

            bounds = bounds.minmax(vehicle).setMinY(bounds.minY).setMaxY(bounds.maxY);
        }

        var hitbox = target.getBoundingBox();

        if (target.isPassenger())
            hitbox = hitbox.setMinY(Math.max(hitbox.minY, target.getY() - target.getMyRidingOffset()));

        return bounds.inflate(ATTACK_REACH, attacker instanceof HedgehogEntity ? ATTACK_REACH : 0D, ATTACK_REACH).intersects(hitbox);
    }

    public static boolean canAttackPrey(LivingEntity hunter, LivingEntity prey) {
        return hunter.distanceToSqr(prey) <= Mth.square(hunter.getAttributeValue(Attributes.FOLLOW_RANGE))
                && Sensor.isEntityAttackable(hunter, prey);
    }

    public static boolean canPursueTarget(LivingEntity hunter, LivingEntity target) {
        if (hunter.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target))
            return Sensor.isEntityAttackableIgnoringLineOfSight(hunter, target);

        return Sensor.isEntityAttackable(hunter, target);
    }

    public static void lockGazeAndWalkToEachOther(LivingEntity first, LivingEntity second) {
        BehaviorUtils.setWalkAndLookTargetMemories(first, second, 1F, 1);
        BehaviorUtils.setWalkAndLookTargetMemories(second, first, 1F, 1);
    }

    public static <E extends LivingEntity> void panicActivity(Brain<E> brain) {
        brain.addActivityWithConditions(Activity.PANIC, ImmutableList.of(), Set.of(Pair.of(MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_PRESENT)));
    }
}

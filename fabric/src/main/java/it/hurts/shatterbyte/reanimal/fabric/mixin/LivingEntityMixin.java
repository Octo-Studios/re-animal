package it.hurts.shatterbyte.reanimal.fabric.mixin;

import it.hurts.shatterbyte.reanimal.init.ReAnimalMobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @ModifyArg(method = "travel", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative(FLnet/minecraft/world/phys/Vec3;)V", ordinal = 0), index = 0)
    private float reanimal$applySwimSpeed(float speed) {
        return speed * (float) this.reanimal$getCrampsSwimMultiplier();
    }

    @ModifyArg(method = {"jumpInLiquid", "goDownInWater"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;"), index = 1)
    private double reanimal$applyVerticalSwimSpeed(double speed) {
        var entity = (LivingEntity) (Object) this;

        return entity.isInWater() ? speed * this.reanimal$getCrampsSwimMultiplier() : speed;
    }

    @Unique
    private double reanimal$getCrampsSwimMultiplier() {
        var entity = (LivingEntity) (Object) this;
        var cramps = entity.getEffect(ReAnimalMobEffects.CRAMPS);

        return cramps == null ? 1D : Math.max(0D, 1D - 0.2 * (cramps.getAmplifier() + 1));
    }
}

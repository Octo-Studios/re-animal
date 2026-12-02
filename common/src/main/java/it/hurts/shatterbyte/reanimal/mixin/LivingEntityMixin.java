package it.hurts.shatterbyte.reanimal.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.hurts.shatterbyte.reanimal.common.block.QuillPlatformDamageSource;
import it.hurts.shatterbyte.reanimal.common.effect.QuillMobEffect;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @WrapOperation(method = "die", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;dropAllDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;)V"))
    private void reanimal$creditPlatformLoot(LivingEntity target, ServerLevel level, DamageSource source, Operation<Void> original) {
        if (source instanceof QuillPlatformDamageSource platform && target instanceof Mob mob)
            source = platform.forLoot(level, mob);

        original.call(target, level, source);
    }

    @WrapOperation(method = "hurtServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;actuallyHurt(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)V"))
    private void reanimal$reflectQuillDamage(LivingEntity target, ServerLevel level, DamageSource source, float damage, Operation<Void> original) {
        var health = target.getHealth();

        original.call(target, level, source, damage);

        QuillMobEffect.onLivingHurt(level, target, source, health - target.getHealth());
    }
}

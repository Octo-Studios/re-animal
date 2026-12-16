package it.hurts.shatterbyte.reanimal.common.effect;

import it.hurts.shatterbyte.reanimal.init.ReAnimalDamageTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class CrampsMobEffect extends MobEffect {
    private static final String MOVE_SPEED_MODIFIER = "1b0b0a7b-cc31-4180-ae53-421d126d26f1";

    public CrampsMobEffect() {
        super(MobEffectCategory.HARMFUL, 0x991616);

        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, MOVE_SPEED_MODIFIER, -0.1D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level))
            return;

        var type = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ReAnimalDamageTypes.CRAMPS);

        entity.hurt(new DamageSource(type), 1 + amplifier);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        var interval = 25 >> amplifier;

        return interval == 0 || duration % interval == 0;
    }
}

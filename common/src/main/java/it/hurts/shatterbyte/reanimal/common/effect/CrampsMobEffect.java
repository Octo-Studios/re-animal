package it.hurts.shatterbyte.reanimal.common.effect;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.init.ReAnimalDamageTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class CrampsMobEffect extends MobEffect {
    private static final ResourceLocation MOVE_SPEED_MODIFIER = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "cramps_move_speed");

    public CrampsMobEffect() {
        super(MobEffectCategory.HARMFUL, 0x991616);

        this.addAttributeModifier(Attributes.MOVEMENT_SPEED, MOVE_SPEED_MODIFIER, -0.1D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!(entity.level() instanceof ServerLevel level))
            return true;

        var type = level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(ReAnimalDamageTypes.CRAMPS);

        entity.hurt(new DamageSource(type), 1 + amplifier);

        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        var interval = 25 >> amplifier;

        return interval == 0 || duration % interval == 0;
    }
}

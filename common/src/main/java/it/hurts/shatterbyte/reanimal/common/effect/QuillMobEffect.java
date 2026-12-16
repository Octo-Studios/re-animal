package it.hurts.shatterbyte.reanimal.common.effect;

import it.hurts.shatterbyte.reanimal.init.ReAnimalMobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;

public class QuillMobEffect extends MobEffect {
    public QuillMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x523d38);
    }

    public static void onLivingHurt(ServerLevel level, LivingEntity target, DamageSource source, float amount) {
        var effect = target.getEffect(ReAnimalMobEffects.QUILL);

        if (effect == null || source.is(DamageTypes.THORNS))
            return;

        var attackerEntity = source.getEntity();

        if (!(attackerEntity instanceof LivingEntity attacker))
            return;

        if (attacker == target || amount <= 0F)
            return;

        var baseMultiplier = (effect.getAmplifier() + 1) * 0.2F;
        var reflected = amount * baseMultiplier;

        var hurtTime = attacker.hurtTime;
        var totems = countTotems(attacker);

        if (!attacker.hurt(level.damageSources().thorns(target), reflected) || attacker instanceof Player)
            return;

        if (attacker.hurtTime > hurtTime && countTotems(attacker) == totems)
            attacker.level().playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.THORNS_HIT, SoundSource.HOSTILE, 1F, 1F);
    }

    private static int countTotems(LivingEntity entity) {
        var mainHand = entity.getMainHandItem();
        var offHand = entity.getOffhandItem();

        return (mainHand.is(Items.TOTEM_OF_UNDYING) ? mainHand.getCount() : 0) + (offHand.is(Items.TOTEM_OF_UNDYING) ? offHand.getCount() : 0);
    }
}
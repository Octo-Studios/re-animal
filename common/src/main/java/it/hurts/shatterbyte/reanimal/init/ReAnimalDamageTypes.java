package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.function.ToDoubleFunction;

public class ReAnimalDamageTypes {
    private static ToDoubleFunction<Player> interactionRange = player -> player.isCreative() ? 6D : 3D;

    public static final ResourceKey<DamageType> CRAMPS = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ReAnimal.MODID, "cramps"));

    public static final ResourceKey<DamageType> HEDGEHOG_SPIKES = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ReAnimal.MODID, "hedgehog_spikes"));
    public static final ResourceKey<DamageType> SEA_URCHIN_SPIKES = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ReAnimal.MODID, "sea_urchin_spikes"));
    public static final ResourceKey<DamageType> STARFISH_SPIKES = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ReAnimal.MODID, "starfish_spikes"));

    public static final ResourceKey<DamageType> JELLYFISH_STING = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ReAnimal.MODID, "jellyfish_sting"));

    public static final ResourceKey<DamageType> STARFISH_ATTACK = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ReAnimal.MODID, "starfish_attack"));

    public static DamageSource source(Entity entity, ResourceKey<DamageType> key) {
        return new DamageSource(entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key), entity);
    }

    public static void setInteractionRange(ToDoubleFunction<Player> range) {
        interactionRange = range;
    }

    public static double entityInteractionRange(Player player) {
        return interactionRange.applyAsDouble(player);
    }

    public static boolean canInteractWithEntity(Player player, Entity entity) {
        var range = entityInteractionRange(player);

        return !entity.isRemoved() && entity.getBoundingBox().distanceToSqr(player.getEyePosition()) < range * range;
    }

    @Nullable
    public static LivingEntity getUnarmedMeleeAttacker(LivingEntity target, DamageSource source) {
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || !attacker.getMainHandItem().isEmpty())
            return null;

        if (source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS)
                || source.is(DamageTypes.INDIRECT_MAGIC) || source.is(DamageTypes.SONIC_BOOM))
            return null;

        if (source.is(HEDGEHOG_SPIKES) || source.is(SEA_URCHIN_SPIKES) || source.is(STARFISH_SPIKES) || source.is(JELLYFISH_STING))
            return null;

        var inRange = attacker instanceof Mob mob ? BrainUtil.isWithinMeleeAttackRange(mob, target)
                : attacker instanceof Player player && canInteractWithEntity(player, target);

        return inRange ? attacker : null;
    }
}

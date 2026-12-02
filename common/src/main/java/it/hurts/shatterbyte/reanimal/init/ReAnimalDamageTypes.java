package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

public class ReAnimalDamageTypes {
    public static final ResourceKey<DamageType> CRAMPS = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath(ReAnimal.MODID, "cramps")
    );
    public static final ResourceKey<DamageType> HEDGEHOG_SPIKES = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath(ReAnimal.MODID, "hedgehog_spikes")
    );
    public static final ResourceKey<DamageType> SEA_URCHIN_SPIKES = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath(ReAnimal.MODID, "sea_urchin_spikes")
    );
    public static final ResourceKey<DamageType> STARFISH_SPIKES = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath(ReAnimal.MODID, "starfish_spikes")
    );
    public static final ResourceKey<DamageType> JELLYFISH_STING = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            Identifier.fromNamespaceAndPath(ReAnimal.MODID, "jellyfish_sting")
    );
    public static final ResourceKey<DamageType> STARFISH_ATTACK = ResourceKey.create(
        Registries.DAMAGE_TYPE,
        Identifier.fromNamespaceAndPath(ReAnimal.MODID, "starfish_attack")
    );

    public static DamageSource source(Entity entity, ResourceKey<DamageType> key) {
        return new DamageSource(entity.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key), entity);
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

        var inRange = attacker instanceof Mob mob ? mob.isWithinMeleeAttackRange(target)
                : attacker.getAttackRangeWith(attacker.getMainHandItem()).isInRange(attacker, target.getBoundingBox(), 0D);

        return inRange ? attacker : null;
    }
}

package it.hurts.shatterbyte.reanimal;

import it.hurts.shatterbyte.reanimal.init.*;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

import java.util.function.BiConsumer;

public class ReAnimal {
    public static final String MODID = "reanimal";

    public static void registerContent(BiConsumer<ResourceKey<? extends Registry<?>>, Runnable> registrar, ReAnimalEntities.Factory entities, ReAnimalItems.SpawnEggFactory eggs) {
        registrar.accept(Registries.MOB_EFFECT, ReAnimalMobEffects::init);
        registrar.accept(Registries.POTION, ReAnimalPotions::init);

        registrar.accept(Registries.BLOCK, ReAnimalBlocks::init);
        registrar.accept(Registries.BLOCK_ENTITY_TYPE, ReAnimalBlockEntities::init);
        registrar.accept(Registries.ENTITY_TYPE, () -> ReAnimalEntities.init(entities));
        registrar.accept(Registries.ITEM, () -> ReAnimalItems.init(eggs));
        registrar.accept(Registries.RECIPE_SERIALIZER, ReAnimalRecipes::init);

        registrar.accept(Registries.SOUND_EVENT, ReAnimalSoundEvents::init);
        registrar.accept(Registries.PARTICLE_TYPE, ReAnimalParticleTypes::init);

        registrar.accept(Registries.MEMORY_MODULE_TYPE, ReAnimalSensorTypes::initMemoryModules);
        registrar.accept(Registries.SENSOR_TYPE, ReAnimalSensorTypes::init);

        registrar.accept(Registries.CREATIVE_MODE_TAB, ReAnimalCreativeTabs::init);
    }
}

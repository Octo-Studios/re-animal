package it.hurts.shatterbyte.reanimal.neoforge.data;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.init.BiomeSpawn;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Set;

@EventBusSubscriber(modid = ReAnimal.MODID)
public class ReAnimalBiomeModifiers {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Server event) {
        var registries = new RegistrySetBuilder().add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, context -> {
            var biomes = context.lookup(Registries.BIOME);

            for (var spawn : BiomeSpawn.load()) {
                var key = ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, spawn.modifier());
                var spawner = new MobSpawnSettings.SpawnerData(spawn.entityType(), UniformInt.of(spawn.minCount(), spawn.maxCount()));

                context.register(key, BiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(biomes.getOrThrow(spawn.biomes()), new Weighted<>(spawner, spawn.weight())));
            }
        });

        event.createProvider(output -> DatapackBuiltinEntriesProvider.forWorldLayer(output, "Re:Animal biome modifiers",
                event.getWorldLookupProvider(), registries, Set.of(ReAnimal.MODID)));
    }
}

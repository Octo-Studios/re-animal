package it.hurts.shatterbyte.reanimal.forge.data;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.init.BiomeSpawn;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.data.DatapackBuiltinEntriesProvider;
import net.minecraftforge.common.world.ForgeBiomeModifiers;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Set;

@Mod.EventBusSubscriber(modid = ReAnimal.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ReAnimalBiomeModifiers {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        var registries = new RegistrySetBuilder().add(ForgeRegistries.Keys.BIOME_MODIFIERS, context -> {
            var biomes = context.lookup(Registries.BIOME);

            for (var spawn : BiomeSpawn.load()) {
                var key = ResourceKey.create(ForgeRegistries.Keys.BIOME_MODIFIERS, spawn.modifier());
                var spawner = new MobSpawnSettings.SpawnerData(spawn.entityType(), spawn.weight(), spawn.minCount(), spawn.maxCount());

                context.register(key, ForgeBiomeModifiers.AddSpawnsBiomeModifier.singleSpawn(biomes.getOrThrow(spawn.biomes()), spawner));
            }
        });

        var generator = event.getGenerator();

        generator.addProvider(event.includeServer(), new DatapackBuiltinEntriesProvider(generator.getPackOutput(), event.getLookupProvider(), registries, Set.of(ReAnimal.MODID)));
    }
}

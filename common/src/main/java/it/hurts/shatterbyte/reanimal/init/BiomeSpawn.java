package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public record BiomeSpawn(ResourceLocation modifier, TagKey<Biome> biomes, EntityType<?> entityType, int weight, int minCount, int maxCount) {
    public static List<BiomeSpawn> load() {
        try (var reader = new InputStreamReader(BiomeSpawn.class.getResourceAsStream("/reanimal/biome_spawns.json"), StandardCharsets.UTF_8)) {
            var spawns = new ArrayList<BiomeSpawn>();

            for (var entry : GsonHelper.parseArray(reader)) {
                var spawn = entry.getAsJsonObject();

                var modifier = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, GsonHelper.getAsString(spawn, "modifier"));
                var biomes = TagKey.create(Registries.BIOME, ResourceLocation.parse(GsonHelper.getAsString(spawn, "biome")));
                var entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(GsonHelper.getAsString(spawn, "entity"))).orElseThrow();

                spawns.add(new BiomeSpawn(modifier, biomes, entityType, GsonHelper.getAsInt(spawn, "weight"),
                        GsonHelper.getAsInt(spawn, "minCount"), GsonHelper.getAsInt(spawn, "maxCount")));
            }

            return spawns;
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }
}

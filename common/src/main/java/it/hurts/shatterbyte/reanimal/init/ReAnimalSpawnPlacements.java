package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.common.entity.butterfly.ButterflyEntity;
import it.hurts.shatterbyte.reanimal.common.entity.penguin.PenguinEntity;
import it.hurts.shatterbyte.reanimal.common.entity.seal.SealEntity;
import it.hurts.shatterbyte.reanimal.common.entity.vulture.VultureEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

public class ReAnimalSpawnPlacements {
    public static void registerAll(Registrar registrar) {
        registrar.register(ReAnimalEntities.HEDGEHOG, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.HEDGEHOGS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.OSTRICH, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ReAnimalSpawnPlacements::checkSavannaSpawnRules);
        registrar.register(ReAnimalEntities.KIWI, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.JUNGLE_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.PIGEON, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
        registrar.register(ReAnimalEntities.TOUCAN, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.JUNGLE_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.BUTTERFLY, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ButterflyEntity::checkButterflySpawnRules);
        registrar.register(ReAnimalEntities.VULTURE, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, VultureEntity::checkVultureSpawnRules);
        registrar.register(ReAnimalEntities.CAPYBARA, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.JUNGLE_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.RED_PANDA, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.JUNGLE_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.MEERKAT, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ReAnimalSpawnPlacements::checkSavannaSpawnRules);
        registrar.register(ReAnimalEntities.SEAL, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SealEntity::checkSealSpawnRules);
        registrar.register(ReAnimalEntities.HIPPOPOTAMUS, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.SWAMP_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.CROCODILE, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.SWAMP_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.GIRAFFE, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ReAnimalSpawnPlacements::checkSavannaSpawnRules);
        registrar.register(ReAnimalEntities.DRAGONFLY, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.SWAMP_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.PENGUIN, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PenguinEntity::checkPenguinSpawnRules);

        registrar.register(ReAnimalEntities.SEA_URCHIN, SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> true);
        registrar.register(ReAnimalEntities.STARFISH, SpawnPlacements.Type.IN_WATER, Heightmap.Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> true);
        registrar.register(ReAnimalEntities.JELLYFISH, SpawnPlacements.Type.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnType, pos, random) -> true);
    }

    public static <T extends Animal> SpawnPlacements.SpawnPredicate<T> onSurface(TagKey<Block> surface) {
        return (type, level, reason, pos, random) -> canSpawnOn(surface, level, pos);
    }

    public static boolean canSpawnOn(TagKey<Block> surface, ServerLevelAccessor level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(surface) && level.getRawBrightness(pos, 0) > 8;
    }

    public static boolean checkSavannaSpawnRules(EntityType<? extends Animal> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        var ground = level.getBlockState(pos.below());

        return ground.is(ReAnimalTags.Blocks.SAVANNA_ANIMALS_SPAWNABLE_ON) && level.getRawBrightness(pos, 0) > 8
                && (!ground.is(Blocks.STONE) || level.getBiome(pos).is(Biomes.WINDSWEPT_SAVANNA) && level.canSeeSky(pos));
    }

    @FunctionalInterface
    public interface Registrar {
        <T extends Mob> void register(EntityType<T> type, SpawnPlacements.Type placement, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate);
    }
}

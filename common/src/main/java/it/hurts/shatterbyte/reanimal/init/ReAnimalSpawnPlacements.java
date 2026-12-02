package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.common.entity.butterfly.ButterflyEntity;
import it.hurts.shatterbyte.reanimal.common.entity.penguin.PenguinEntity;
import it.hurts.shatterbyte.reanimal.common.entity.seal.SealEntity;
import it.hurts.shatterbyte.reanimal.common.entity.vulture.VultureEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

public class ReAnimalSpawnPlacements {
    public static final SpawnPlacementType ON_ICE_OR_GROUND = new SpawnPlacementType() {
        @Override
        public boolean isSpawnPositionOk(LevelReader level, BlockPos pos, EntityType<?> type) {
            if (!level.getBlockState(pos.below()).is(Blocks.ICE))
                return SpawnPlacementTypes.ON_GROUND.isSpawnPositionOk(level, pos, type);

            return type != null && level.getWorldBorder().isWithinBounds(pos) && isEmpty(level, pos, type) && isEmpty(level, pos.above(), type);
        }

        private boolean isEmpty(LevelReader level, BlockPos pos, EntityType<?> type) {
            var state = level.getBlockState(pos);

            return NaturalSpawner.isValidEmptySpawnBlock(level, pos, state, state.getFluidState(), type);
        }

        @Override
        public BlockPos adjustSpawnPosition(LevelReader level, BlockPos pos) {
            return SpawnPlacementTypes.ON_GROUND.adjustSpawnPosition(level, pos);
        }
    };

    public static void registerAll(Registrar registrar) {
        registrar.register(ReAnimalEntities.HEDGEHOG, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.HEDGEHOGS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.OSTRICH, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ReAnimalSpawnPlacements::checkSavannaSpawnRules);
        registrar.register(ReAnimalEntities.KIWI, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.JUNGLE_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.PIGEON, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
        registrar.register(ReAnimalEntities.TOUCAN, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.JUNGLE_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.BUTTERFLY, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ButterflyEntity::checkButterflySpawnRules);
        registrar.register(ReAnimalEntities.VULTURE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, VultureEntity::checkVultureSpawnRules);
        registrar.register(ReAnimalEntities.CAPYBARA, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.JUNGLE_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.RED_PANDA, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.JUNGLE_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.MEERKAT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ReAnimalSpawnPlacements::checkSavannaSpawnRules);
        registrar.register(ReAnimalEntities.SEAL, ON_ICE_OR_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, SealEntity::checkSealSpawnRules);
        registrar.register(ReAnimalEntities.HIPPOPOTAMUS, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.SWAMP_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.CROCODILE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.SWAMP_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.GIRAFFE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ReAnimalSpawnPlacements::checkSavannaSpawnRules);
        registrar.register(ReAnimalEntities.DRAGONFLY, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, onSurface(ReAnimalTags.Blocks.SWAMP_ANIMALS_SPAWNABLE_ON));
        registrar.register(ReAnimalEntities.PENGUIN, ON_ICE_OR_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PenguinEntity::checkPenguinSpawnRules);

        registrar.register(ReAnimalEntities.SEA_URCHIN, SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> true);
        registrar.register(ReAnimalEntities.STARFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.OCEAN_FLOOR, (type, level, spawnType, pos, random) -> true);
        registrar.register(ReAnimalEntities.JELLYFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (type, level, spawnType, pos, random) -> true);
    }

    public static <T extends Animal> SpawnPlacements.SpawnPredicate<T> onSurface(TagKey<Block> surface) {
        return (type, level, reason, pos, random) -> canSpawnOn(surface, level, reason, pos);
    }

    public static boolean canSpawnOn(TagKey<Block> surface, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos) {
        return level.getBlockState(pos.below()).is(surface) && hasSpawnLight(level, reason, pos);
    }

    public static boolean checkSavannaSpawnRules(EntityType<? extends Animal> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        var ground = level.getBlockState(pos.below());

        return ground.is(ReAnimalTags.Blocks.SAVANNA_ANIMALS_SPAWNABLE_ON) && hasSpawnLight(level, reason, pos)
                && (!ground.is(Blocks.STONE) || level.getBiome(pos).is(Biomes.WINDSWEPT_SAVANNA) && level.canSeeSky(pos));
    }

    private static boolean hasSpawnLight(ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos) {
        return EntitySpawnReason.ignoresLightRequirements(reason) || level.getRawBrightness(pos, 0) > 8;
    }

    @FunctionalInterface
    public interface Registrar {
        <T extends Mob> void register(EntityType<T> type, SpawnPlacementType placement, Heightmap.Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate);
    }
}

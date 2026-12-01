package it.hurts.shatterbyte.reanimal.init;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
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
}

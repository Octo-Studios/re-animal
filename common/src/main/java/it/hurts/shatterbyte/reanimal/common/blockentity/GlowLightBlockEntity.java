package it.hurts.shatterbyte.reanimal.common.blockentity;

import it.hurts.shatterbyte.reanimal.common.block.GlowLightBlock;
import it.hurts.shatterbyte.reanimal.init.ReAnimalBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class GlowLightBlockEntity extends BlockEntity {
    private int requestedLevel = -1;

    public GlowLightBlockEntity(BlockPos pos, BlockState state) {
        super(ReAnimalBlockEntities.GLOW_LIGHT, pos, state);
    }

    public void refresh(int lightLevel) {
        this.requestedLevel = Math.max(this.requestedLevel, lightLevel);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, GlowLightBlockEntity entity) {
        if (entity.requestedLevel < 0) {
            level.setBlock(pos, state.getFluidState().createLegacyBlock(), Block.UPDATE_ALL);

            return;
        }

        if (state.getValue(GlowLightBlock.LEVEL) != entity.requestedLevel)
            level.setBlock(pos, state.setValue(GlowLightBlock.LEVEL, entity.requestedLevel), Block.UPDATE_CLIENTS);

        entity.requestedLevel = -1;
    }
}

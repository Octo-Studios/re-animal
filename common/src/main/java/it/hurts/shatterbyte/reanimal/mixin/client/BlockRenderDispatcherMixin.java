package it.hurts.shatterbyte.reanimal.mixin.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.client.light.GlowTintOutput;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BlockRenderDispatcher.class)
public abstract class BlockRenderDispatcherMixin {
    @ModifyVariable(method = "renderBatched*", at = @At("HEAD"), argsOnly = true)
    private VertexConsumer reanimal$tintBlock(VertexConsumer output, BlockState state, BlockPos pos) {
        return output instanceof GlowTintOutput ? output : GlowTintOutput.terrain(output, pos);
    }

    @ModifyVariable(method = "renderLiquid", at = @At("HEAD"), argsOnly = true)
    private VertexConsumer reanimal$tintFluid(VertexConsumer output, BlockPos pos) {
        return GlowTintOutput.terrain(output, pos);
    }
}

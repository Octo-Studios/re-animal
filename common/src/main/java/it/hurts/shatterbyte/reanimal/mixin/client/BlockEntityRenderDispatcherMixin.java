package it.hurts.shatterbyte.reanimal.mixin.client;

import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import it.hurts.shatterbyte.reanimal.client.light.GlowTintOutput;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @ModifyVariable(method = "setupAndRender", at = @At("HEAD"), argsOnly = true)
    private static MultiBufferSource reanimal$tintGlowLight(MultiBufferSource source, BlockEntityRenderer<?> renderer, BlockEntity entity) {
        var pos = entity.getBlockPos();

        if (entity.getLevel() == null || !ColoredGlow.isNear(pos))
            return source;

        var light = LevelRenderer.getLightColor(entity.getLevel(), pos);

        return GlowTintOutput.wrap(source, ColoredGlow.tint(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, light));
    }
}

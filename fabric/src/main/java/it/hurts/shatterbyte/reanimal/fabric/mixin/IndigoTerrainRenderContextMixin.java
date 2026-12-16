package it.hurts.shatterbyte.reanimal.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.client.light.GlowTintOutput;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.TerrainRenderContext", remap = false)
public abstract class IndigoTerrainRenderContextMixin {
    @Unique
    private BlockPos reanimal$anchor;

    @Inject(method = "tessellateBlock", at = @At("HEAD"))
    private void reanimal$rememberOrigin(BlockState state, BlockPos pos, BakedModel model, PoseStack poseStack, CallbackInfo callback) {
        this.reanimal$anchor = pos;
    }

    @ModifyReturnValue(method = "getVertexConsumer", at = @At("RETURN"))
    private VertexConsumer reanimal$tintBlock(VertexConsumer output) {
        return GlowTintOutput.terrain(output, this.reanimal$anchor);
    }
}

package it.hurts.shatterbyte.reanimal.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.client.light.GlowTintOutput;
import net.fabricmc.fabric.impl.client.indigo.renderer.render.AbstractBlockRenderContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.TerrainRenderContext", remap = false)
public abstract class IndigoBlockRendererMixin extends AbstractBlockRenderContext {
    @ModifyReturnValue(method = "getVertexConsumer", at = @At("RETURN"))
    private VertexConsumer reanimal$tintGlowLight(VertexConsumer output) {
        return GlowTintOutput.terrain(output, this.blockInfo.blockPos);
    }
}

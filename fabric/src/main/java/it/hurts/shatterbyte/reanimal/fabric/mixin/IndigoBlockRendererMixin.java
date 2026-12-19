package it.hurts.shatterbyte.reanimal.fabric.mixin;

import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.AltModelBlockRendererImpl", remap = false)
public abstract class IndigoBlockRendererMixin {
    @Shadow
    private BlockPos pos;

    @Inject(method = "tintQuad", at = @At("TAIL"))
    private void reanimal$tintGlowLight(MutableQuadView quad, CallbackInfo callback) {
        if (!ColoredGlow.isNear(this.pos))
            return;

        for (var i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
            var tint = ColoredGlow.tint(
                    this.pos.getX() + quad.x(i),
                    this.pos.getY() + quad.y(i),
                    this.pos.getZ() + quad.z(i),
                    quad.lightmap(i)
            );

            if (tint != ColoredGlow.WHITE)
                quad.color(i, ColoredGlow.multiply(quad.color(i), tint));
        }
    }
}

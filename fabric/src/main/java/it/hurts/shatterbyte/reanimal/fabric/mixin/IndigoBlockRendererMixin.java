package it.hurts.shatterbyte.reanimal.fabric.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.QuadInstance;
import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import it.hurts.shatterbyte.reanimal.client.light.GlowTintOutput;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.fabricmc.fabric.impl.client.indigo.renderer.render.TerrainAltModelBlockRendererImpl", remap = false)
public abstract class IndigoBlockRendererMixin {
    @Shadow
    @Final
    private QuadInstance quadInstance;

    @Unique
    private BlockPos reanimal$origin;

    @Inject(method = "tesselateBlock", at = @At("HEAD"))
    private void reanimal$rememberOrigin(CallbackInfo callback, @Local(argsOnly = true) BlockPos pos) {
        this.reanimal$origin = ColoredGlow.isNear(pos) ? pos : null;
    }

    @Inject(method = "transform", at = @At("TAIL"))
    private void reanimal$tintGlowLight(MutableQuadView quad, CallbackInfoReturnable<Boolean> callback) {
        if (this.reanimal$origin == null)
            return;

        GlowTintOutput.tint(this.quadInstance, i -> ColoredGlow.tint(
                this.reanimal$origin.getX() + quad.x(i),
                this.reanimal$origin.getY() + quad.y(i),
                this.reanimal$origin.getZ() + quad.z(i),
                quad.lightmap(i)
        ));
    }
}

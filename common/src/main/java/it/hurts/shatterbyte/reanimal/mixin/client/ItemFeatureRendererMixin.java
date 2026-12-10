package it.hurts.shatterbyte.reanimal.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.feature.ItemFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemFeatureRenderer.class)
public abstract class ItemFeatureRendererMixin {
    @Inject(method = "renderItem", at = @At("HEAD"))
    private void reanimal$sampleTint(MultiBufferSource.BufferSource buffers, OutlineBufferSource outlines, SubmitNodeStorage.ItemSubmit submit, CallbackInfo callback, @Share("tint") LocalIntRef tint) {
        tint.set(ColoredGlow.tintAtPose(submit.pose(), submit.lightCoords()));
    }

    @ModifyExpressionValue(method = "renderItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/feature/ItemFeatureRenderer;getLayerColorSafe([ILnet/minecraft/client/resources/model/geometry/BakedQuad$MaterialInfo;)I"))
    private int reanimal$tintLayer(int layerColor, @Share("tint") LocalIntRef tint) {
        return ColoredGlow.apply(layerColor, tint.get());
    }
}

package it.hurts.shatterbyte.reanimal.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.QuadInstance;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import net.minecraft.client.renderer.feature.BlockFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BlockFeatureRenderer.class)
public abstract class BlockFeatureRendererMixin {
    @ModifyArg(method = "putQuad", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/QuadInstance;setColor(I)V"), index = 0)
    private static int reanimal$tintGlowLight(int color, @Local(argsOnly = true) PoseStack.Pose pose, @Local(argsOnly = true) QuadInstance quad, @Local(argsOnly = true, ordinal = 0) VertexConsumer consumer) {
        return consumer instanceof SheetedDecalTextureGenerator ? color : ColoredGlow.apply(color, ColoredGlow.tintAtPose(pose, quad.getLightCoords(0)));
    }
}

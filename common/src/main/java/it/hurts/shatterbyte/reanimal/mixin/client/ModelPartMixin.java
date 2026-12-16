package it.hurts.shatterbyte.reanimal.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.client.renderer.PerchModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ModelPart.class, priority = 999)
public abstract class ModelPartMixin {
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V", at = @At("HEAD"), cancellable = true)
    private void reanimal$capturePart(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha, CallbackInfo callback) {
        if (buffer instanceof PerchModel model) {
            model.capturePart((ModelPart) (Object) this, poseStack);

            callback.cancel();
        }
    }
}

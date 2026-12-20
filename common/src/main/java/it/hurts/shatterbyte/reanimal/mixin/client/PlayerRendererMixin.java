package it.hurts.shatterbyte.reanimal.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import it.hurts.shatterbyte.reanimal.client.light.GlowTintOutput;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @ModifyVariable(method = "renderHand", at = @At("HEAD"), argsOnly = true)
    private MultiBufferSource reanimal$tintGlowLight(MultiBufferSource source, PoseStack poseStack, MultiBufferSource buffers, int light) {
        return GlowTintOutput.wrap(source, ColoredGlow.tintAtPose(poseStack.last(), light));
    }
}

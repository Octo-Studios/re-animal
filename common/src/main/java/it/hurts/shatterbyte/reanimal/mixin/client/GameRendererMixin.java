package it.hurts.shatterbyte.reanimal.mixin.client;

import it.hurts.shatterbyte.reanimal.client.renderer.glow_stick.GlowStickRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "pick", at = @At("TAIL"))
    private void reanimal$pickAttachedGlowSticks(float partialTick, CallbackInfo callback) {
        var client = Minecraft.getInstance();
        var camera = client.getCameraEntity();

        if (camera == null || client.level == null)
            return;

        var hit = GlowStickRenderer.pickAttached(client.player, camera, partialTick, client.hitResult);

        if (hit != client.hitResult) {
            client.hitResult = hit;
            client.crosshairPickEntity = null;
        }
    }
}

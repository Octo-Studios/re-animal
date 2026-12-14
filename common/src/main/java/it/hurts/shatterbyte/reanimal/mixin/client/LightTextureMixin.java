package it.hurts.shatterbyte.reanimal.mixin.client;

import com.mojang.blaze3d.platform.NativeImage;
import it.hurts.shatterbyte.reanimal.client.light.GlowLightmap;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @Shadow
    @Final
    private NativeImage lightPixels;

    @Inject(method = "updateLightTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;upload()V"))
    private void reanimal$readLightmap(float partialTick, CallbackInfo callback) {
        GlowLightmap.update(this.lightPixels);
    }
}

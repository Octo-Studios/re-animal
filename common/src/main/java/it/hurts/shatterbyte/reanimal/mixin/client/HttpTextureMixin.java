package it.hurts.shatterbyte.reanimal.mixin.client;

import com.mojang.blaze3d.platform.NativeImage;
import it.hurts.shatterbyte.reanimal.client.renderer.PerchTexture;
import net.minecraft.client.renderer.texture.HttpTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HttpTexture.class)
public abstract class HttpTextureMixin {
    @Shadow
    @Final
    private boolean processLegacySkin;

    @Inject(method = "upload", at = @At("HEAD"))
    private void reanimal$cacheSkin(NativeImage image, CallbackInfo callback) {
        if (this.processLegacySkin)
            PerchTexture.cacheSkin((HttpTexture) (Object) this, image);
    }
}

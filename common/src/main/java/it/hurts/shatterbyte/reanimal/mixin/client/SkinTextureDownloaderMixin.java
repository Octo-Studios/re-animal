package it.hurts.shatterbyte.reanimal.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.platform.NativeImage;
import it.hurts.shatterbyte.reanimal.client.renderer.PerchTexture;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.client.renderer.texture.TextureResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SkinTextureDownloader.class)
public abstract class SkinTextureDownloaderMixin {
    @ModifyExpressionValue(method = "lambda$registerTextureInManager$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureResources;from2dImage(Ljava/util/function/Supplier;Lcom/mojang/blaze3d/platform/NativeImage;)Lnet/minecraft/client/renderer/texture/TextureResources;"))
    private TextureResources reanimal$cacheSkin(TextureResources texture, NativeImage image) {
        PerchTexture.cacheSkin(texture, image);

        return texture;
    }
}

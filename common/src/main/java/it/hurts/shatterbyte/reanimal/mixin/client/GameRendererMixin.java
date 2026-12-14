package it.hurts.shatterbyte.reanimal.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import it.hurts.shatterbyte.reanimal.client.renderer.glow_stick.GlowStickRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @ModifyReturnValue(method = "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;", at = @At("RETURN"))
    private HitResult reanimal$pickAttachedGlowSticks(HitResult hit, Entity camera, double blockRange, double entityRange, float partialTick) {
        return GlowStickRenderer.pickAttached(Minecraft.getInstance().player, camera, partialTick, hit);
    }
}

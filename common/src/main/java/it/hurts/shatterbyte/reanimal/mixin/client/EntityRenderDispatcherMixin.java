package it.hurts.shatterbyte.reanimal.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import it.hurts.shatterbyte.reanimal.client.light.GlowTintOutput;
import it.hurts.shatterbyte.reanimal.client.renderer.PerchTexture;
import it.hurts.shatterbyte.reanimal.common.entity.PerchingAnimalEntity;
import it.hurts.shatterbyte.reanimal.common.entity.glow_stick.GlowStickEntity;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import it.hurts.shatterbyte.reanimal.common.entity.jellyfish.JellyfishEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "onResourceManagerReload", at = @At("HEAD"))
    private void reanimal$clearPerchTextures(ResourceManager manager, CallbackInfo callback) {
        PerchTexture.clearResourceTextures();
    }

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void reanimal$hideFirstPersonAttachments(Entity entity, Frustum culler, double cameraX, double cameraY, double cameraZ, CallbackInfoReturnable<Boolean> callback) {
        if (!(entity instanceof PerchingAnimalEntity || entity instanceof HedgehogEntity || entity instanceof GlowStickEntity))
            return;

        var camera = Minecraft.getInstance().gameRenderer.getMainCamera();

        if (!camera.isDetached() && camera.getEntity() instanceof Player
                && (entity instanceof PerchingAnimalEntity perched && perched.getPerchHost() == camera.getEntity()
                || entity instanceof HedgehogEntity && entity.getVehicle() == camera.getEntity()
                || entity instanceof GlowStickEntity stick && stick.getAttachedEntity() == camera.getEntity()))
            callback.setReturnValue(false);
    }

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private MultiBufferSource reanimal$tintGlowLight(MultiBufferSource source, Entity entity, double x, double y, double z, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (entity instanceof GlowStickEntity || entity instanceof JellyfishEntity)
            return source;

        var pos = entity.getPosition(partialTick);

        return GlowTintOutput.wrap(source, ColoredGlow.tint(pos.x, pos.y + entity.getBbHeight() * 0.5D, pos.z, light));
    }
}

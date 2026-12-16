package it.hurts.shatterbyte.reanimal.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@Mixin(value = GeoEntityRenderer.class, remap = false)
public interface GeoEntityRendererAccessor<T extends Entity & GeoAnimatable> {
    @Invoker("applyRotations")
    void reanimal$applyRotations(T entity, PoseStack poseStack, float age, float bodyRot, float partialTick);
}

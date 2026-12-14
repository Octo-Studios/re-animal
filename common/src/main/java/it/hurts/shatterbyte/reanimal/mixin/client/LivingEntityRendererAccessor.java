package it.hurts.shatterbyte.reanimal.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererAccessor {
    @Invoker("getBob")
    float reanimal$getBob(LivingEntity entity, float partialTick);

    @Invoker("setupRotations")
    void reanimal$setupRotations(LivingEntity entity, PoseStack poseStack, float age, float bodyRot, float partialTick, float scale);

    @Invoker("scale")
    void reanimal$scale(LivingEntity entity, PoseStack poseStack, float partialTick);
}

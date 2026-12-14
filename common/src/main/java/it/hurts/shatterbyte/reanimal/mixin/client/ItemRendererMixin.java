package it.hurts.shatterbyte.reanimal.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import it.hurts.shatterbyte.reanimal.client.light.GlowTintOutput;
import it.hurts.shatterbyte.reanimal.client.model.BallItemModel;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true)
    private MultiBufferSource reanimal$tintHeldItem(MultiBufferSource source, ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack, MultiBufferSource buffers, int light) {
        return context.firstPerson() ? GlowTintOutput.wrap(source, ColoredGlow.tintAtPose(poseStack.last(), light)) : source;
    }

    @ModifyReturnValue(method = "getModel", at = @At("RETURN"))
    private BakedModel reanimal$ballModel(BakedModel model, ItemStack stack) {
        return stack.is(ReAnimalItems.BALL) ? BallItemModel.resolve(model, stack) : model;
    }
}

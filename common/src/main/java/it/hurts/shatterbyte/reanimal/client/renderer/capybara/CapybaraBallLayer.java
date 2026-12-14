package it.hurts.shatterbyte.reanimal.client.renderer.capybara;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.renderer.BoneItemLayer;
import it.hurts.shatterbyte.reanimal.common.entity.capybara.CapybaraEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;

public class CapybaraBallLayer extends BoneItemLayer<CapybaraEntity> {
    public CapybaraBallLayer(GeoRenderer<CapybaraEntity> renderer) {
        super(renderer);
    }

    @Override
    protected ItemStack getStackForBone(GeoBone bone, CapybaraEntity entity) {
        return bone.getName().equals("nose_ball") && !entity.isDeadOrDying() && !entity.getMainHandItem().isEmpty() ? entity.getMainHandItem() : null;
    }

    @Override
    protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, CapybaraEntity entity) {
        return ItemDisplayContext.NONE;
    }

    @Override
    protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, CapybaraEntity entity, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
        var scale = entity.isBaby() ? 0.15F : 0.35F;

        poseStack.scale(scale, scale, scale);

        super.renderStackForBone(poseStack, bone, stack, entity, bufferSource, partialTick, packedLight, packedOverlay);
    }
}

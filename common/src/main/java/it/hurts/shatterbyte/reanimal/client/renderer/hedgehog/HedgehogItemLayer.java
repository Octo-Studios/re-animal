package it.hurts.shatterbyte.reanimal.client.renderer.hedgehog;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.renderer.BoneItemLayer;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;

public class HedgehogItemLayer extends BoneItemLayer<HedgehogEntity> {
    public HedgehogItemLayer(GeoRenderer<HedgehogEntity> renderer) {
        super(renderer);
    }

    @Override
    protected ItemStack getStackForBone(GeoBone bone, HedgehogEntity entity) {
        return bone.getName().equals("item") && !entity.isDeadOrDying() && !entity.getStack().isEmpty() ? entity.getStack() : null;
    }

    @Override
    protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, HedgehogEntity entity) {
        return ItemDisplayContext.FIXED;
    }

    @Override
    protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, HedgehogEntity entity, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
        var scale = entity.isBaby() ? 0.25F : 0.5F;

        poseStack.scale(scale, scale, scale);

        super.renderStackForBone(poseStack, bone, stack, entity, bufferSource, partialTick, packedLight, packedOverlay);
    }
}

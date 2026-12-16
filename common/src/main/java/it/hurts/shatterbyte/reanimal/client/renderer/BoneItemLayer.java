package it.hurts.shatterbyte.reanimal.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import software.bernie.geckolib.util.RenderUtils;

public abstract class BoneItemLayer<T extends GeoAnimatable> extends BlockAndItemGeoLayer<T> {
    private BoneItem item;

    protected BoneItemLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    @Override
    public void renderForBone(PoseStack poseStack, T entity, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        var stack = this.getStackForBone(bone, entity);

        if (stack != null)
            this.item = new BoneItem(bone, stack, new Matrix4f(poseStack.last().pose()));
    }

    @Override
    public void render(PoseStack poseStack, T entity, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        var item = this.item;

        if (item == null)
            return;

        this.item = null;

        poseStack.pushPose();

        poseStack.setIdentity();
        MobPerch.applyTransform(poseStack, item.pose());
        RenderUtils.translateToPivotPoint(poseStack, item.bone());

        this.renderStackForBone(poseStack, item.bone(), item.stack(), entity, bufferSource, partialTick, packedLight, packedOverlay);

        poseStack.popPose();
    }

    private record BoneItem(GeoBone bone, ItemStack stack, Matrix4f pose) {
    }
}

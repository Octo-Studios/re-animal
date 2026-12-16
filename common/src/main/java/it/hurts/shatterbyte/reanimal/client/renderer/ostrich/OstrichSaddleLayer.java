package it.hurts.shatterbyte.reanimal.client.renderer.ostrich;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.client.model.ostrich.OstrichSaddleModel;
import it.hurts.shatterbyte.reanimal.client.renderer.MobPerch;
import it.hurts.shatterbyte.reanimal.common.entity.ostrich.OstrichEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.RenderUtils;

public class OstrichSaddleLayer extends GeoRenderLayer<OstrichEntity> {
    private final OstrichSaddleModel saddleModel = new OstrichSaddleModel();

    private Matrix4f saddlePose;

    public OstrichSaddleLayer(GeoRenderer<OstrichEntity> renderer) {
        super(renderer);
    }

    @Override
    public void renderForBone(PoseStack poseStack, OstrichEntity entity, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (!entity.isSaddled() || !bone.getName().equals("saddle"))
            return;

        poseStack.pushPose();

        RenderUtils.translateToPivotPoint(poseStack, bone);
        poseStack.translate(0F, -0.5F, 0F);

        this.saddlePose = new Matrix4f(poseStack.last().pose());

        poseStack.popPose();
    }

    @Override
    public void render(PoseStack poseStack, OstrichEntity entity, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (this.saddlePose == null)
            return;

        poseStack.pushPose();

        poseStack.setIdentity();
        MobPerch.applyTransform(poseStack, this.saddlePose);

        this.saddlePose = null;

        var model = this.saddleModel.getBakedModel(this.saddleModel.getModelResource(entity, this.renderer));

        var type = RenderType.entityCutoutNoCull(this.saddleModel.getTextureResource(entity, this.renderer));
        var vertices = bufferSource.getBuffer(type);
        var color = this.renderer.getRenderColor(entity, partialTick, packedLight);

        for (var root : model.topLevelBones())
            this.renderer.renderRecursively(poseStack, entity, root, type, bufferSource, vertices, true, partialTick, packedLight, packedOverlay, color.getRedFloat(), color.getGreenFloat(), color.getBlueFloat(), color.getAlphaFloat());

        poseStack.popPose();
    }
}

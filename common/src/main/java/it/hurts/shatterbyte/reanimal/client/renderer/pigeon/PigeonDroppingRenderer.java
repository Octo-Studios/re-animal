package it.hurts.shatterbyte.reanimal.client.renderer.pigeon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonDroppingEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

public class PigeonDroppingRenderer extends EntityRenderer<PigeonDroppingEntity> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(ReAnimal.MODID, "textures/entity/pigeon_dropping.png");
    private static final RenderType RENDER_TYPE = RenderType.entityTranslucent(TEXTURE);

    private static final float HALF_WIDTH = 0.03F;
    private static final float HALF_HEIGHT = 0.06F;

    public PigeonDroppingRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(PigeonDroppingEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(PigeonDroppingEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        var orientation = this.entityRenderDispatcher.cameraOrientation();

        poseStack.pushPose();
        poseStack.translate(0F, 0.1F, 0F);
        poseStack.mulPose(new Quaternionf(0F, orientation.y, 0F, orientation.w).normalize());

        var pose = poseStack.last();
        var buffer = bufferSource.getBuffer(RENDER_TYPE);

        vertex(buffer, pose, -HALF_WIDTH, -HALF_HEIGHT, 0F, 1F, light);
        vertex(buffer, pose, HALF_WIDTH, -HALF_HEIGHT, 1F, 1F, light);
        vertex(buffer, pose, HALF_WIDTH, HALF_HEIGHT, 1F, 0F, light);
        vertex(buffer, pose, -HALF_WIDTH, HALF_HEIGHT, 0F, 0F, light);

        poseStack.popPose();

        super.render(entity, yaw, partialTick, poseStack, bufferSource, light);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, float x, float y, float u, float v, int lightCoords) {
        buffer.vertex(pose.pose(), x, y, 0F)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(lightCoords)
                .normal(pose.normal(), 0F, 1F, 0F)
                .endVertex();
    }
}

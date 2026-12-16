package it.hurts.shatterbyte.reanimal.client.renderer.ostrich;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.ostrich.OstrichModel;
import it.hurts.shatterbyte.reanimal.common.entity.ostrich.OstrichEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class OstrichRenderer extends GeoEntityRenderer<OstrichEntity> {

    public OstrichRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new OstrichModel());

        this.addRenderLayer(new OstrichSaddleLayer(this));
    }

    @Override
    public void render(OstrichEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.5F : 0.75F;

        super.render(entity, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

}

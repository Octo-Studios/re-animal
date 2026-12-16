package it.hurts.shatterbyte.reanimal.client.renderer.giraffe;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.giraffe.GiraffeModel;
import it.hurts.shatterbyte.reanimal.common.entity.giraffe.GiraffeEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class GiraffeRenderer extends GeoEntityRenderer<GiraffeEntity> {
    public GiraffeRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new GiraffeModel());
    }

    @Override
    public void render(GiraffeEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.8F : 1F;

        super.render(entity, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

}

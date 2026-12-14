package it.hurts.shatterbyte.reanimal.client.renderer.capybara;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.capybara.CapybaraModel;
import it.hurts.shatterbyte.reanimal.client.renderer.MobPerch;
import it.hurts.shatterbyte.reanimal.common.entity.capybara.CapybaraEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CapybaraRenderer extends GeoEntityRenderer<CapybaraEntity> {
    public CapybaraRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new CapybaraModel());

        this.addRenderLayer(new CapybaraBallLayer(this));
    }

    @Override
    protected void applyRotations(CapybaraEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick, float nativeScale) {
        if (entity.isRidingAdult()) {
            var transform = MobPerch.extract(entity, partialTick);

            this.model.getBakedModel(this.model.getModelResource(entity, this));

            if (transform != null) {
                poseStack.mulPose(transform);

                return;
            }
        }

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick, nativeScale);
    }

    @Override
    protected float getShadowRadius(CapybaraEntity entity) {
        return entity.isBaby() ? 0.25F : 0.5F;
    }

}

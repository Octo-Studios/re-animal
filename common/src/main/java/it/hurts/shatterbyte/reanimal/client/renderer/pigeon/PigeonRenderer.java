package it.hurts.shatterbyte.reanimal.client.renderer.pigeon;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.pigeon.PigeonModel;
import it.hurts.shatterbyte.reanimal.client.renderer.MobPerch;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PigeonRenderer extends GeoEntityRenderer<PigeonEntity> {
    public PigeonRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new PigeonModel());
    }

    @Override
    protected float getShadowRadius(PigeonEntity entity) {
        return entity.isBaby() ? 0.175F : 0.35F;
    }

    @Override
    protected void applyRotations(PigeonEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick, float nativeScale) {
        var transform = MobPerch.extract(entity, partialTick);

        if (transform != null) {
            poseStack.mulPose(transform);

            return;
        }

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick, nativeScale);
    }

}

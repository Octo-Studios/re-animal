package it.hurts.shatterbyte.reanimal.client.renderer.hedgehog;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.hurts.shatterbyte.reanimal.client.model.hedgehog.HedgehogModel;
import it.hurts.shatterbyte.reanimal.client.renderer.MobPerch;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class HedgehogRenderer extends GeoEntityRenderer<HedgehogEntity> {
    public HedgehogRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new HedgehogModel());

        this.addRenderLayer(new HedgehogItemLayer(this));
    }

    @Override
    protected float getShadowRadius(HedgehogEntity entity) {
        var curled = entity.getState() == HedgehogEntity.HedgehogState.SCARED;

        if (entity.isBaby())
            return curled ? 0.14F : 0.175F;

        return curled ? 0.275F : 0.35F;
    }

    @Override
    protected void applyRotations(HedgehogEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick, float nativeScale) {
        var transform = entity.isOnHead() ? MobPerch.extract(entity, partialTick) : null;

        if (transform != null) {
            poseStack.mulPose(transform);
            poseStack.mulPose(Axis.YP.rotationDegrees(180F));

            return;
        }

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick, nativeScale);
    }

}

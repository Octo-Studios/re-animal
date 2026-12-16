package it.hurts.shatterbyte.reanimal.client.renderer.hedgehog;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.hurts.shatterbyte.reanimal.client.model.hedgehog.HedgehogModel;
import it.hurts.shatterbyte.reanimal.client.renderer.MobPerch;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class HedgehogRenderer extends GeoEntityRenderer<HedgehogEntity> {
    public HedgehogRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new HedgehogModel());

        this.addRenderLayer(new HedgehogItemLayer(this));
    }

    @Override
    public void render(HedgehogEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        var curled = entity.getState() == HedgehogEntity.HedgehogState.SCARED;

        this.shadowRadius = curled ? (entity.isBaby() ? 0.28F : 0.275F) : 0.35F;

        super.render(entity, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    protected void applyRotations(HedgehogEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick) {
        var transform = entity.isOnHead() ? MobPerch.extract(entity, partialTick) : null;

        if (transform != null) {
            MobPerch.applyTransform(poseStack, transform);
            poseStack.mulPose(Axis.YP.rotationDegrees(180F));

            return;
        }

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick);
    }

}

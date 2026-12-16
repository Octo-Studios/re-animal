package it.hurts.shatterbyte.reanimal.client.renderer.crocodile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.hurts.shatterbyte.reanimal.client.model.crocodile.CrocodileModel;
import it.hurts.shatterbyte.reanimal.common.entity.crocodile.CrocodileEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CrocodileRenderer extends GeoEntityRenderer<CrocodileEntity> {

    public CrocodileRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new CrocodileModel());
    }

    @Override
    public void render(CrocodileEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.5F : 0.6F;

        super.render(entity, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

    @Override
    protected void applyRotations(CrocodileEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick) {
        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick);

        if (!entity.isInWater())
            return;

        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getSwimPitch(partialTick)));
    }

}

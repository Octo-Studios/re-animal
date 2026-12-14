package it.hurts.shatterbyte.reanimal.client.renderer.crocodile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.hurts.shatterbyte.reanimal.client.model.crocodile.CrocodileModel;
import it.hurts.shatterbyte.reanimal.common.entity.crocodile.CrocodileEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CrocodileRenderer extends GeoEntityRenderer<CrocodileEntity> {

    public CrocodileRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new CrocodileModel());
    }

    @Override
    protected float getShadowRadius(CrocodileEntity entity) {
        return entity.isBaby() ? 0.25F : 0.6F;
    }

    @Override
    protected void applyRotations(CrocodileEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick, float nativeScale) {
        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick, nativeScale);

        if (!entity.isInWater())
            return;

        poseStack.mulPose(Axis.XP.rotationDegrees(entity.getSwimPitch(partialTick)));
    }

}

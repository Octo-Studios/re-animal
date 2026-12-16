package it.hurts.shatterbyte.reanimal.client.renderer.meerkat;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.meerkat.MeerkatModel;
import it.hurts.shatterbyte.reanimal.common.entity.meerkat.MeerkatEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MeerkatRenderer extends GeoEntityRenderer<MeerkatEntity> {
    public MeerkatRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new MeerkatModel());
    }

    @Override
    public void render(MeerkatEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        var standing = entity.getStandState() == MeerkatEntity.StandState.STANDING;

        if (entity.isBaby())
            this.shadowRadius = standing ? 0.3F : 0.4F;
        else
            this.shadowRadius = standing ? 0.225F : 0.35F;

        super.render(entity, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

}

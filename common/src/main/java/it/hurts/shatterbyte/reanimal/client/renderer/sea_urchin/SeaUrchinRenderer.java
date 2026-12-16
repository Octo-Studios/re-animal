package it.hurts.shatterbyte.reanimal.client.renderer.sea_urchin;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.sea_urchin.SeaUrchinModel;
import it.hurts.shatterbyte.reanimal.common.entity.sea_urchin.SeaUrchinEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class SeaUrchinRenderer extends GeoEntityRenderer<SeaUrchinEntity> {

    public SeaUrchinRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new SeaUrchinModel());

        this.shadowRadius = 0.25F;
    }

    @Override
    protected void applyRotations(SeaUrchinEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick) {
        var isBaby = entity.isBaby();
        var centerHeight = (isBaby ? 2.5D : 6D) / 16D;

        poseStack.translate(0D, centerHeight, 0D);
        poseStack.mulPose(entity.getRenderRotation(partialTick));
        poseStack.translate(0D, -centerHeight, 0D);

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick);
    }
}

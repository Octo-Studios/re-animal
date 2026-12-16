package it.hurts.shatterbyte.reanimal.client.renderer.hippopotamus;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.hippopotamus.HippopotamusModel;
import it.hurts.shatterbyte.reanimal.common.entity.hippopotamus.HippopotamusEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class HippopotamusRenderer extends GeoEntityRenderer<HippopotamusEntity> {
    public HippopotamusRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new HippopotamusModel());
    }

    @Override
    public void render(HippopotamusEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        this.shadowRadius = entity.isBaby() ? 0.7F : 1F;

        super.render(entity, yaw, partialTick, poseStack, bufferSource, packedLight);
    }

}

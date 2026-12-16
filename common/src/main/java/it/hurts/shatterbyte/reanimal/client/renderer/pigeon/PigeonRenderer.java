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

        this.shadowRadius = 0.35F;
    }

    @Override
    protected void applyRotations(PigeonEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick) {
        var transform = MobPerch.extract(entity, partialTick);

        if (transform != null) {
            MobPerch.applyTransform(poseStack, transform);

            return;
        }

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick);
    }

}

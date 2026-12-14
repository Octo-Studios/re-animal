package it.hurts.shatterbyte.reanimal.client.renderer.red_panda;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.red_panda.RedPandaModel;
import it.hurts.shatterbyte.reanimal.common.entity.red_panda.RedPandaEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RedPandaRenderer extends GeoEntityRenderer<RedPandaEntity> {

    public RedPandaRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new RedPandaModel());
    }

    @Override
    protected void applyRotations(RedPandaEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick, float nativeScale) {
        var rotation = new Quaternionf(entity.getSurfaceRotation(partialTick));
        var up = rotation.transform(new Vector3f(0F, 1F, 0F));

        var halfHeight = entity.getBbHeight() * 0.5F;
        var centerHeight = halfHeight * Math.abs(up.y) + entity.getBbWidth() * 0.5F * (1F - Math.abs(up.y));

        poseStack.translate(-up.x * halfHeight, centerHeight - up.y * halfHeight, -up.z * halfHeight);
        poseStack.mulPose(rotation.rotateY(-(180F - bodyRot) * Mth.DEG_TO_RAD));

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick, nativeScale);
    }

    @Override
    protected float getShadowRadius(RedPandaEntity entity) {
        return entity.isBaby() ? 0.25F : 0.5F;
    }

}

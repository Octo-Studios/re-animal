package it.hurts.shatterbyte.reanimal.client.renderer.starfish;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.starfish.StarfishModel;
import it.hurts.shatterbyte.reanimal.common.entity.starfish.StarfishEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.joml.Vector3f;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class StarfishRenderer extends GeoEntityRenderer<StarfishEntity> {

    public StarfishRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new StarfishModel());
    }

    @Override
    protected void applyRotations(StarfishEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick, float nativeScale) {
        var rotation = entity.getSurfaceRotation(partialTick);
        var up = rotation.transformPositiveY(new Vector3f());

        var halfHeight = entity.getBbHeight() * 0.5F / nativeScale;
        var centerHeight = halfHeight * Math.abs(up.y) + entity.getBbWidth() * 0.5F / nativeScale * (1F - Math.abs(up.y));

        poseStack.translate(-up.x * halfHeight, centerHeight - up.y * halfHeight, -up.z * halfHeight);
        poseStack.mulPose(rotation);

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick, nativeScale);
    }

    @Override
    protected float getShadowRadius(StarfishEntity entity) {
        return entity.isBaby() ? 0.125F : 0.25F;
    }
}

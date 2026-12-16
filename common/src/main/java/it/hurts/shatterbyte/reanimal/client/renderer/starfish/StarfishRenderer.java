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

        this.shadowRadius = 0.25F;
    }

    @Override
    protected void applyRotations(StarfishEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick) {
        var rotation = entity.getSurfaceRotation(partialTick);
        var up = rotation.transformPositiveY(new Vector3f());

        var halfHeight = entity.getBbHeight() * 0.5F;
        var centerHeight = halfHeight * Math.abs(up.y) + entity.getBbWidth() * 0.5F * (1F - Math.abs(up.y));

        poseStack.translate(-up.x * halfHeight, centerHeight - up.y * halfHeight, -up.z * halfHeight);
        poseStack.mulPose(rotation);

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick);
    }
}

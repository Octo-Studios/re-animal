package it.hurts.shatterbyte.reanimal.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.PerchingModel;
import it.hurts.shatterbyte.reanimal.common.entity.insect.FlyingInsectEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public abstract class InsectRenderer<T extends FlyingInsectEntity & GeoEntity> extends GeoEntityRenderer<T> {

    protected <M extends GeoModel<T> & PerchingModel> InsectRenderer(EntityRendererProvider.Context context, M model) {
        super(context, model);
    }

    @Override
    protected void applyRotations(T entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick, float nativeScale) {
        var transform = MobPerch.extract(entity, partialTick);

        if (transform != null) {
            poseStack.mulPose(transform);

            return;
        }

        var progress = entity.getRestProgress(partialTick);

        if (progress > 0F) {
            var rotation = entity.getRestRotation(partialTick);
            var up = rotation.transformPositiveY(new Vector3f());

            var halfHeight = entity.getBbHeight() * 0.5F;
            var extent = Mth.lerp(Math.abs(up.y), entity.getBbWidth() * 0.5F, halfHeight);

            var bodyYaw = (180F - bodyRot) * Mth.DEG_TO_RAD;
            var restingRotation = new Quaternionf(rotation).rotateY((180F - entity.getRestYaw(partialTick)) * Mth.DEG_TO_RAD);

            poseStack.translate(-up.x * extent * progress, (halfHeight - up.y * extent) * progress, -up.z * extent * progress);
            poseStack.mulPose(new Quaternionf().rotationY(bodyYaw).slerp(restingRotation, progress).rotateY(-bodyYaw));
        }

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick, nativeScale);
    }
}

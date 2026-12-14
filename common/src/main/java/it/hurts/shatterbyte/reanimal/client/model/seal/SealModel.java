package it.hurts.shatterbyte.reanimal.client.model.seal;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.seal.SealEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;

public class SealModel extends GeoModel<SealEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/seal.geo.json");
    private static final ResourceLocation MODEL_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/seal_baby.geo.json");

    private static final ResourceLocation TEXTURE_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/seal_adult.png");
    private static final ResourceLocation TEXTURE_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/seal_baby.png");

    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/seal.animation.json");
    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/seal_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(SealEntity entity) {
        return entity.isBaby() ? MODEL_BABY : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(SealEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE_ADULT;
    }

    @Override
    public ResourceLocation getAnimationResource(SealEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION;
    }

    @Override
    public void setCustomAnimations(SealEntity entity, long instanceId, AnimationState<SealEntity> state) {
        if (entity.isRidingAdult())
            return;

        var pitch = entity.getSwimPitch(state.getPartialTick());
        var roll = entity.getSwimRoll(state.getPartialTick()) * Mth.DEG_TO_RAD;

        this.getBone("body_1").ifPresent(body -> {
            var rotation = new Quaternionf().rotationX(pitch * Mth.DEG_TO_RAD).rotateZ(roll)
                    .rotateZYX(body.getRotZ(), body.getRotY(), body.getRotX()).getEulerAnglesZYX(new Vector3f());

            body.updateRotation(rotation.x, rotation.y, rotation.z);
        });

        if (entity.isInWater()) {
            var data = state.getData(DataTickets.ENTITY_MODEL_DATA);

            this.getBone("head").ifPresent(head -> {
                var yaw = Mth.clamp(data.netHeadYaw() * 0.5F, -25F, 25F) * Mth.DEG_TO_RAD;
                var headPitch = Mth.clamp((data.headPitch() - pitch) * 0.5F, -12F, 12F) * Mth.DEG_TO_RAD;

                head.setRotY(head.getRotY() + yaw * Mth.cos(roll) - headPitch * Mth.sin(roll));
                head.setRotX(head.getRotX() + headPitch * Mth.cos(roll) + yaw * Mth.sin(roll));
            });
        } else
            HeadTracking.apply(this, state, true);
    }
}

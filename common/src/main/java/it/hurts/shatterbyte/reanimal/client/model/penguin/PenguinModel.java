package it.hurts.shatterbyte.reanimal.client.model.penguin;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.penguin.PenguinEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class PenguinModel extends GeoModel<PenguinEntity> {
    private static final ResourceLocation MODEL_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/penguin_adult.geo.json");
    private static final ResourceLocation MODEL_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/penguin_baby.geo.json");

    private static final ResourceLocation TEXTURE_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/penguin_adult.png");
    private static final ResourceLocation TEXTURE_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/penguin_baby.png");

    private static final ResourceLocation ANIMATION_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/penguin_adult.animation.json");
    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/penguin_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(PenguinEntity entity) {
        return entity.isBaby() ? MODEL_BABY : MODEL_ADULT;
    }

    @Override
    public ResourceLocation getTextureResource(PenguinEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE_ADULT;
    }

    @Override
    public ResourceLocation getAnimationResource(PenguinEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION_ADULT;
    }

    @Override
    public void setCustomAnimations(PenguinEntity entity, long instanceId, AnimationState<PenguinEntity> state) {
        if (!entity.isSliding() && !entity.isDiving() && !entity.isInWater())
            HeadTracking.apply(this, state, true);

        this.getBone("body").ifPresent(body -> {
            body.setRotX(body.getRotX() - entity.getBodyPitch(state.getPartialTick()) * Mth.DEG_TO_RAD);

            body.resetStateChanges();
        });
    }
}

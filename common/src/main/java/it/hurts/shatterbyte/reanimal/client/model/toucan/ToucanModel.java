package it.hurts.shatterbyte.reanimal.client.model.toucan;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.toucan.ToucanEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class ToucanModel extends GeoModel<ToucanEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/toucan.geo.json");
    private static final ResourceLocation MODEL_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/toucan_baby.geo.json");

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/toucan_adult.png");
    private static final ResourceLocation TEXTURE_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/toucan_baby.png");

    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/toucan.animation.json");
    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/toucan_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(ToucanEntity entity) {
        return entity.isBaby() ? MODEL_BABY : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(ToucanEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(ToucanEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION;
    }

    @Override
    public void setCustomAnimations(ToucanEntity entity, long instanceId, AnimationState<ToucanEntity> state) {
        if (!entity.isEating() && !entity.isFlying())
            HeadTracking.apply(this, state, true);

        this.getBone("food").ifPresent(food -> food.setHidden(true));
    }
}

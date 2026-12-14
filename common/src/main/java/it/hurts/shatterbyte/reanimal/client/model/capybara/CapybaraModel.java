package it.hurts.shatterbyte.reanimal.client.model.capybara;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.capybara.CapybaraEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class CapybaraModel extends GeoModel<CapybaraEntity> {
    private static final ResourceLocation MODEL_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/capybara_adult.geo.json");
    private static final ResourceLocation MODEL_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/capybara_baby.geo.json");

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/capybara.png");
    private static final ResourceLocation TEXTURE_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/capybara_baby.png");

    private static final ResourceLocation ANIMATION_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/capybara_adult.animation.json");
    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/capybara_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(CapybaraEntity entity) {
        return entity.isBaby() ? MODEL_BABY : MODEL_ADULT;
    }

    @Override
    public ResourceLocation getTextureResource(CapybaraEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CapybaraEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION_ADULT;
    }

    @Override
    public void setCustomAnimations(CapybaraEntity entity, long instanceId, AnimationState<CapybaraEntity> state) {
        if (!entity.isRidingAdult())
            HeadTracking.apply(this, state, true);
    }
}

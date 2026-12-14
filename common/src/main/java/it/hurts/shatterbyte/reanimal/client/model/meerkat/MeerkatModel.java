package it.hurts.shatterbyte.reanimal.client.model.meerkat;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.meerkat.MeerkatEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class MeerkatModel extends GeoModel<MeerkatEntity> {
    private static final ResourceLocation MODEL_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/meerkat_baby.geo.json");
    private static final ResourceLocation MODEL_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/meerkat_adult.geo.json");

    private static final ResourceLocation TEXTURE_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/meerkat_baby.png");
    private static final ResourceLocation TEXTURE_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/meerkat_adult.png");

    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/meerkat_baby.animation.json");
    private static final ResourceLocation ANIMATION_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/meerkat_adult.animation.json");

    @Override
    public ResourceLocation getModelResource(MeerkatEntity entity) {
        return entity.isBaby() ? MODEL_BABY : MODEL_ADULT;
    }

    @Override
    public ResourceLocation getTextureResource(MeerkatEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE_ADULT;
    }

    @Override
    public ResourceLocation getAnimationResource(MeerkatEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION_ADULT;
    }

    @Override
    public void setCustomAnimations(MeerkatEntity entity, long instanceId, AnimationState<MeerkatEntity> state) {
        HeadTracking.apply(this, state, false);
    }
}

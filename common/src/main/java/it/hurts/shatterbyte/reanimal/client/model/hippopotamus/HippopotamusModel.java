package it.hurts.shatterbyte.reanimal.client.model.hippopotamus;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.hippopotamus.HippopotamusEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class HippopotamusModel extends GeoModel<HippopotamusEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/hippopotamus.geo.json");
    private static final ResourceLocation MODEL_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/hippopotamus_baby.geo.json");

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/hippopotamus.png");
    private static final ResourceLocation TEXTURE_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/hippopotamus_baby.png");

    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/hippopotamus.animation.json");
    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/hippopotamus_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(HippopotamusEntity entity) {
        return entity.isBaby() ? MODEL_BABY : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(HippopotamusEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(HippopotamusEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION;
    }

    @Override
    public void setCustomAnimations(HippopotamusEntity entity, long instanceId, AnimationState<HippopotamusEntity> state) {
        HeadTracking.apply(this, state, true);
    }
}

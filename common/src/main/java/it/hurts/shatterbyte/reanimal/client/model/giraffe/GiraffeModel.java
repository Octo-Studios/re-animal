package it.hurts.shatterbyte.reanimal.client.model.giraffe;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.giraffe.GiraffeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class GiraffeModel extends GeoModel<GiraffeEntity> {
    private static final ResourceLocation MODEL = new ResourceLocation(ReAnimal.MODID, "geo/giraffe.geo.json");
    private static final ResourceLocation MODEL_BABY = new ResourceLocation(ReAnimal.MODID, "geo/giraffe_baby.geo.json");

    private static final ResourceLocation TEXTURE = new ResourceLocation(ReAnimal.MODID, "textures/entity/giraffe.png");
    private static final ResourceLocation TEXTURE_BABY = new ResourceLocation(ReAnimal.MODID, "textures/entity/giraffe_baby.png");

    private static final ResourceLocation ANIMATION = new ResourceLocation(ReAnimal.MODID, "animations/giraffe.animation.json");
    private static final ResourceLocation ANIMATION_BABY = new ResourceLocation(ReAnimal.MODID, "animations/giraffe_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(GiraffeEntity entity) {
        return entity.isBaby() ? MODEL_BABY : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(GiraffeEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(GiraffeEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION;
    }

    @Override
    public void setCustomAnimations(GiraffeEntity entity, long instanceId, AnimationState<GiraffeEntity> state) {
        if (!entity.isGrazing() && !entity.isKicking())
            HeadTracking.apply(this, state, true);
    }
}

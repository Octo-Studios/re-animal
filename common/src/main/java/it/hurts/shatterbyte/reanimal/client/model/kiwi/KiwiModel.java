package it.hurts.shatterbyte.reanimal.client.model.kiwi;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.kiwi.KiwiEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class KiwiModel extends GeoModel<KiwiEntity> {
    private static final ResourceLocation ADULT = new ResourceLocation(ReAnimal.MODID, "geo/kiwi_adult.geo.json");
    private static final ResourceLocation BABY = new ResourceLocation(ReAnimal.MODID, "geo/kiwi_baby.geo.json");

    private static final ResourceLocation TEXTURE_ADULT = new ResourceLocation(ReAnimal.MODID, "textures/entity/kiwi_adult.png");
    private static final ResourceLocation TEXTURE_BABY = new ResourceLocation(ReAnimal.MODID, "textures/entity/kiwi_baby.png");

    private static final ResourceLocation ANIMATION_ADULT = new ResourceLocation(ReAnimal.MODID, "animations/kiwi_adult.animation.json");
    private static final ResourceLocation ANIMATION_BABY = new ResourceLocation(ReAnimal.MODID, "animations/kiwi_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(KiwiEntity entity) {
        return entity.isBaby() ? BABY : ADULT;
    }

    @Override
    public ResourceLocation getTextureResource(KiwiEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE_ADULT;
    }

    @Override
    public ResourceLocation getAnimationResource(KiwiEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION_ADULT;
    }

    @Override
    public void setCustomAnimations(KiwiEntity entity, long instanceId, AnimationState<KiwiEntity> state) {
        if (!entity.isKicking())
            HeadTracking.apply(this, state, true);
    }
}

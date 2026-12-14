package it.hurts.shatterbyte.reanimal.client.model.ostrich;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.ostrich.OstrichEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class OstrichModel extends GeoModel<OstrichEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/ostrich.geo.json");
    private static final ResourceLocation MODEL_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/ostrich_baby.geo.json");

    private static final ResourceLocation TEXTURE_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/ostrich_adult.png");
    private static final ResourceLocation TEXTURE_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/ostrich_baby.png");

    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/ostrich.animation.json");
    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/ostrich_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(OstrichEntity entity) {
        return entity.isBaby() ? MODEL_BABY : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(OstrichEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE_ADULT;
    }

    @Override
    public ResourceLocation getAnimationResource(OstrichEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION;
    }

    @Override
    public void setCustomAnimations(OstrichEntity entity, long instanceId, AnimationState<OstrichEntity> state) {
        if (!entity.isKicking() && !entity.isCourting())
            HeadTracking.apply(this, state, true);

        var neckRunWeight = entity.getNeckRunWeight(state.getPartialTick());

        if (neckRunWeight < 1F) {
            this.adjustNeck("neck", neckRunWeight);
            this.adjustNeck("neck1", neckRunWeight);
        }
    }

    private void adjustNeck(String name, float weight) {
        this.getBone(name).ifPresent(neck -> {
            neck.setRotX(neck.getRotX() * weight);

            neck.resetStateChanges();
        });
    }
}

package it.hurts.shatterbyte.reanimal.client.model.pigeon;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.model.AnimalVariantTextures;
import it.hurts.shatterbyte.reanimal.client.model.PerchingModel;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

import java.util.Set;

public class PigeonModel extends GeoModel<PigeonEntity> implements PerchingModel {
    private static final Set<String> PERCH_SUPPORT_BONES = Set.of("left_leg", "right_leg");

    private static final ResourceLocation ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/pigeon_adult.geo.json");
    private static final ResourceLocation BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/pigeon_baby.geo.json");

    private static final ResourceLocation ANIMATION_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/pigeon_adult.animation.json");
    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/pigeon_baby.animation.json");

    @Override
    public Set<String> getPerchSupportBones() {
        return PERCH_SUPPORT_BONES;
    }

    @Override
    public ResourceLocation getModelResource(PigeonEntity entity) {
        return entity.isBaby() ? BABY : ADULT;
    }

    @Override
    public ResourceLocation getTextureResource(PigeonEntity entity) {
        var baby = entity.isBaby();

        return AnimalVariantTextures.get(ReAnimalEntities.PIGEON, baby, entity.getVariant());
    }

    @Override
    public ResourceLocation getAnimationResource(PigeonEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION_ADULT;
    }

    @Override
    public void setCustomAnimations(PigeonEntity entity, long instanceId, AnimationState<PigeonEntity> state) {
        if (entity.isPerched())
            HeadTracking.reset(this, true);
        else if (!entity.isPecking())
            HeadTracking.apply(this, state, true);
    }
}

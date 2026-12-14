package it.hurts.shatterbyte.reanimal.client.model.dragonfly;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.model.AnimalVariantTextures;
import it.hurts.shatterbyte.reanimal.client.model.PerchingModel;
import it.hurts.shatterbyte.reanimal.common.entity.dragonfly.DragonflyEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

import java.util.Set;

public class DragonflyModel extends GeoModel<DragonflyEntity> implements PerchingModel {
    private static final Set<String> PERCH_SUPPORT_BONES = Set.of("legs_1", "legs_2", "legs_3");

    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/dragonfly.geo.json");
    private static final ResourceLocation BABY_MODEL = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/dragonfly_baby.geo.json");

    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/dragonfly.animation.json");

    @Override
    public Set<String> getPerchSupportBones() {
        return PERCH_SUPPORT_BONES;
    }

    @Override
    public ResourceLocation getModelResource(DragonflyEntity entity) {
        return entity.isBaby() ? BABY_MODEL : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(DragonflyEntity entity) {
        var baby = entity.isBaby();

        return AnimalVariantTextures.get(ReAnimalEntities.DRAGONFLY, baby, entity.getVariant());
    }

    @Override
    public ResourceLocation getAnimationResource(DragonflyEntity entity) {
        return ANIMATION;
    }
}

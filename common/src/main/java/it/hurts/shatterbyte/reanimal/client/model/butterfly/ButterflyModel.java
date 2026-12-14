package it.hurts.shatterbyte.reanimal.client.model.butterfly;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.model.AnimalVariantTextures;
import it.hurts.shatterbyte.reanimal.client.model.PerchingModel;
import it.hurts.shatterbyte.reanimal.common.entity.butterfly.ButterflyEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

import java.util.Set;

public class ButterflyModel extends GeoModel<ButterflyEntity> implements PerchingModel {
    private static final Set<String> PERCH_SUPPORT_BONES = Set.of("legs_1", "legs_2", "legs_3");

    private static final ResourceLocation ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/butterfly.geo.json");
    private static final ResourceLocation BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/butterfly_baby.geo.json");

    private static final ResourceLocation ANIMATION_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/butterfly.animation.json");
    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/butterfly_baby.animation.json");

    @Override
    public Set<String> getPerchSupportBones() {
        return PERCH_SUPPORT_BONES;
    }

    @Override
    public ResourceLocation getModelResource(ButterflyEntity entity) {
        return entity.isBaby() ? BABY : ADULT;
    }

    @Override
    public ResourceLocation getTextureResource(ButterflyEntity entity) {
        var baby = entity.isBaby();

        return AnimalVariantTextures.get(ReAnimalEntities.BUTTERFLY, baby, entity.getVariant());
    }

    @Override
    public ResourceLocation getAnimationResource(ButterflyEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION_ADULT;
    }
}

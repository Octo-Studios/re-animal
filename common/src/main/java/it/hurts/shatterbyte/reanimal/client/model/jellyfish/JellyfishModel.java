package it.hurts.shatterbyte.reanimal.client.model.jellyfish;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.model.AnimalVariantTextures;
import it.hurts.shatterbyte.reanimal.common.entity.jellyfish.JellyfishEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class JellyfishModel extends GeoModel<JellyfishEntity> {
    private static final ResourceLocation ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/jellyfish_adult.geo.json");
    private static final ResourceLocation BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/jellyfish_baby.geo.json");

    private static final ResourceLocation ANIMATION_ADULT = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/jellyfish_adult.animation.json");
    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/jellyfish_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(JellyfishEntity entity) {
        return entity.isBaby() ? BABY : ADULT;
    }

    @Override
    public ResourceLocation getTextureResource(JellyfishEntity entity) {
        var baby = entity.isBaby();

        return AnimalVariantTextures.get(ReAnimalEntities.JELLYFISH, baby, entity.getVariant());
    }

    @Override
    public ResourceLocation getAnimationResource(JellyfishEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION_ADULT;
    }
}

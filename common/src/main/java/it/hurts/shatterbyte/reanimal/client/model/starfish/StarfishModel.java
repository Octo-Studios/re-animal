package it.hurts.shatterbyte.reanimal.client.model.starfish;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.model.AnimalVariantTextures;
import it.hurts.shatterbyte.reanimal.common.entity.starfish.StarfishEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class StarfishModel extends GeoModel<StarfishEntity> {
    private static final ResourceLocation MODEL = new ResourceLocation(ReAnimal.MODID, "geo/starfish.geo.json");
    private static final ResourceLocation MODEL_BABY = new ResourceLocation(ReAnimal.MODID, "geo/starfish_baby.geo.json");

    private static final ResourceLocation ANIMATION = new ResourceLocation(ReAnimal.MODID, "animations/starfish.animation.json");

    @Override
    public ResourceLocation getModelResource(StarfishEntity entity) {
        return entity.isBaby() ? MODEL_BABY : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(StarfishEntity entity) {
        var baby = entity.isBaby();

        return AnimalVariantTextures.get(ReAnimalEntities.STARFISH, baby, entity.getVariant());
    }

    @Override
    public ResourceLocation getAnimationResource(StarfishEntity entity) {
        return ANIMATION;
    }
}

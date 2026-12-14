package it.hurts.shatterbyte.reanimal.client.model;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

public final class AnimalVariantTextures {
    private static final ResourceLocation[] PIGEON_ADULT = {
            ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/pigeon_adult_gray.png"),
            ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/pigeon_adult_black.png"),
            ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/pigeon_adult_brown.png"),
            ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/pigeon_adult_white.png")
    };
    private static final ResourceLocation PIGEON_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/pigeon_baby.png");

    private AnimalVariantTextures() {
    }

    public static ResourceLocation get(EntityType<?> type, boolean baby, int variant) {
        if (type == ReAnimalEntities.PIGEON)
            return baby ? PIGEON_BABY : PIGEON_ADULT[Math.floorMod(variant, PIGEON_ADULT.length)];

        var id = EntityType.getKey(type);

        return id.withPath("textures/entity/" + id.getPath() + (baby ? "_baby_" : "_") + variant + ".png");
    }
}

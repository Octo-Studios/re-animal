package it.hurts.shatterbyte.reanimal.client.compat;

import it.hurts.shatterbyte.reanimal.client.model.AnimalVariantTextures;
import it.hurts.shatterbyte.reanimal.common.entity.VariantAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonEntity;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

public final class XaeroMinimapCompat {
    private XaeroMinimapCompat() {
    }

    public static Object getAgeVariant(ResourceLocation texture, EntityRenderer<?> renderer, Entity entity) {
        var baby = entity instanceof LivingEntity living && living.isBaby();

        return getTexture(entity, baby ? "baby" : "adult");
    }

    public static Object getPigeonVariant(ResourceLocation texture, EntityRenderer<?> renderer, Entity entity) {
        if (!(entity instanceof PigeonEntity))
            return getTexture(entity, "baby");

        return getColorVariant(texture, renderer, entity);
    }

    public static Object getColorVariant(ResourceLocation texture, EntityRenderer<?> renderer, Entity entity) {
        if (entity instanceof VariantAnimal animal && entity instanceof LivingEntity living)
            return AnimalVariantTextures.get(entity.getType(), living.isBaby(), animal.getVariant());

        return getTexture(entity, "0");
    }

    private static ResourceLocation getTexture(Entity entity, String suffix) {
        var id = EntityType.getKey(entity.getType());

        return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/entity/" + id.getPath() + "_" + suffix + ".png");
    }
}

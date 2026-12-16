package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ReAnimalTags {
    public static final class DamageTypes {
        public static final TagKey<DamageType> PANIC_CAUSES = TagKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ReAnimal.MODID, "panic_causes"));
        public static final TagKey<DamageType> PANIC_ENVIRONMENTAL_CAUSES = TagKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ReAnimal.MODID, "panic_environmental_causes"));
    }

    public static final class EntityTypes {
        public static final TagKey<EntityType<?>> HEDGEHOG_PREY = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(ReAnimal.MODID, "hedgehog_prey"));
        public static final TagKey<EntityType<?>> DRAGONFLY_PREY = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(ReAnimal.MODID, "dragonfly_prey"));
    }

    public static final class Blocks {
        public static final TagKey<Block> VULTURES_SPAWNABLE_ON = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "vultures_spawnable_on"));
        public static final TagKey<Block> SWAMP_ANIMALS_SPAWNABLE_ON = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "swamp_animals_spawnable_on"));
        public static final TagKey<Block> JUNGLE_ANIMALS_SPAWNABLE_ON = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "jungle_animals_spawnable_on"));
        public static final TagKey<Block> SAVANNA_ANIMALS_SPAWNABLE_ON = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "savanna_animals_spawnable_on"));
        public static final TagKey<Block> HEDGEHOGS_SPAWNABLE_ON = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "hedgehogs_spawnable_on"));
        public static final TagKey<Block> PENGUINS_SPAWNABLE_ON = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "penguins_spawnable_on"));

        public static final TagKey<Block> RED_PANDA_CLIMBABLE = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "red_panda_climbable"));

        public static final TagKey<Block> SEA_URCHIN_FOOD = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "sea_urchin_food"));
        public static final TagKey<Block> STARFISH_FOOD = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "starfish_food"));
        public static final TagKey<Block> GIRAFFE_FOOD = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "giraffe_food"));

        public static final TagKey<Block> HEDGEHOG_DIGGABLE = TagKey.create(Registries.BLOCK, new ResourceLocation(ReAnimal.MODID, "hedgehog_diggable"));
    }

    public static final class Items {
        public static final TagKey<Item> BUTTERFLY_FOOD = Items.create("butterfly_food");
        public static final TagKey<Item> DRAGONFLY_FOOD = Items.create("dragonfly_food");
        public static final TagKey<Item> PIGEON_FOOD = Items.create("pigeon_food");
        public static final TagKey<Item> TOUCAN_FOOD = Items.create("toucan_food");
        public static final TagKey<Item> KIWI_FOOD = Items.create("kiwi_food");
        public static final TagKey<Item> OSTRICH_FOOD = Items.create("ostrich_food");
        public static final TagKey<Item> CAPYBARA_FOOD = Items.create("capybara_food");
        public static final TagKey<Item> RED_PANDA_FOOD = Items.create("red_panda_food");
        public static final TagKey<Item> MEERKAT_FOOD = Items.create("meerkat_food");
        public static final TagKey<Item> SEAL_FOOD = Items.create("seal_food");
        public static final TagKey<Item> HEDGEHOG_FOOD = Items.create("hedgehog_food");
        public static final TagKey<Item> HIPPOPOTAMUS_FOOD = Items.create("hippopotamus_food");
        public static final TagKey<Item> CROCODILE_FOOD = Items.create("crocodile_food");
        public static final TagKey<Item> GIRAFFE_FOOD = Items.create("giraffe_food");
        public static final TagKey<Item> VULTURE_FOOD = Items.create("vulture_food");
        public static final TagKey<Item> PENGUIN_FOOD = Items.create("penguin_food");
        public static final TagKey<Item> SEA_URCHIN_FOOD = Items.create("sea_urchin_food");
        public static final TagKey<Item> STARFISH_FOOD = Items.create("starfish_food");
        public static final TagKey<Item> JELLYFISH_FOOD = Items.create("jellyfish_food");

        private static TagKey<Item> create(String name) {
            return TagKey.create(Registries.ITEM, new ResourceLocation(ReAnimal.MODID, name));
        }
    }
}

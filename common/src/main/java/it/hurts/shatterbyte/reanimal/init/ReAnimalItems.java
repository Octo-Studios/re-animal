package it.hurts.shatterbyte.reanimal.init;

import dev.architectury.core.item.ArchitecturyMobBucketItem;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.kiwi.KiwiEggEntity;
import it.hurts.shatterbyte.reanimal.common.entity.penguin.PenguinEggEntity;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonEggEntity;
import it.hurts.shatterbyte.reanimal.common.entity.toucan.ToucanEggEntity;
import it.hurts.shatterbyte.reanimal.common.entity.vulture.VultureEggEntity;
import it.hurts.shatterbyte.reanimal.common.item.*;
import net.minecraft.core.Position;
import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.material.Fluids;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class ReAnimalItems {
    public static final List<Item> ALL_ITEMS = new ArrayList<>();

    public static SpawnEggItem HEDGEHOG_SPAWN_EGG;
    public static SpawnEggItem OSTRICH_SPAWN_EGG;
    public static SpawnEggItem KIWI_SPAWN_EGG;
    public static SpawnEggItem PIGEON_SPAWN_EGG;
    public static SpawnEggItem TOUCAN_SPAWN_EGG;
    public static SpawnEggItem BUTTERFLY_SPAWN_EGG;
    public static SpawnEggItem CAPYBARA_SPAWN_EGG;
    public static SpawnEggItem RED_PANDA_SPAWN_EGG;
    public static SpawnEggItem MEERKAT_SPAWN_EGG;
    public static SpawnEggItem SEAL_SPAWN_EGG;
    public static SpawnEggItem HIPPOPOTAMUS_SPAWN_EGG;
    public static SpawnEggItem CROCODILE_SPAWN_EGG;
    public static SpawnEggItem GIRAFFE_SPAWN_EGG;
    public static SpawnEggItem DRAGONFLY_SPAWN_EGG;
    public static SpawnEggItem VULTURE_SPAWN_EGG;
    public static SpawnEggItem PENGUIN_SPAWN_EGG;
    public static SpawnEggItem SEA_URCHIN_SPAWN_EGG;
    public static SpawnEggItem STARFISH_SPAWN_EGG;
    public static SpawnEggItem JELLYFISH_SPAWN_EGG;

    public static EggItem<KiwiEggEntity> KIWI_EGG;
    public static OstrichEgg OSTRICH_EGG;
    public static EggItem<PigeonEggEntity> PIGEON_EGG;
    public static EggItem<ToucanEggEntity> TOUCAN_EGG;
    public static EggItem<VultureEggEntity> VULTURE_EGG;
    public static EggItem<PenguinEggEntity> PENGUIN_EGG;
    public static BlockItem CROCODILE_EGG;

    public static Item BUTTERFLY_POLLEN;
    public static Item QUILL;
    public static BallItem BALL;
    public static QuillArrowItem QUILL_ARROW;
    public static BlockItem QUILL_PLATFORM;

    public static GlowStickItem GLOW_STICK_WHITE;
    public static GlowStickItem GLOW_STICK_ORANGE;
    public static GlowStickItem GLOW_STICK_MAGENTA;
    public static GlowStickItem GLOW_STICK_LIGHT_BLUE;
    public static GlowStickItem GLOW_STICK_YELLOW;
    public static GlowStickItem GLOW_STICK_LIME;
    public static GlowStickItem GLOW_STICK_PINK;
    public static GlowStickItem GLOW_STICK_GRAY;
    public static GlowStickItem GLOW_STICK_LIGHT_GRAY;
    public static GlowStickItem GLOW_STICK_CYAN;
    public static GlowStickItem GLOW_STICK_PURPLE;
    public static GlowStickItem GLOW_STICK_BLUE;
    public static GlowStickItem GLOW_STICK_BROWN;
    public static GlowStickItem GLOW_STICK_GREEN;
    public static GlowStickItem GLOW_STICK_RED;
    public static GlowStickItem GLOW_STICK_BLACK;

    public static GlowStickItem STICKY_GLOW_STICK_WHITE;
    public static GlowStickItem STICKY_GLOW_STICK_ORANGE;
    public static GlowStickItem STICKY_GLOW_STICK_MAGENTA;
    public static GlowStickItem STICKY_GLOW_STICK_LIGHT_BLUE;
    public static GlowStickItem STICKY_GLOW_STICK_YELLOW;
    public static GlowStickItem STICKY_GLOW_STICK_LIME;
    public static GlowStickItem STICKY_GLOW_STICK_PINK;
    public static GlowStickItem STICKY_GLOW_STICK_GRAY;
    public static GlowStickItem STICKY_GLOW_STICK_LIGHT_GRAY;
    public static GlowStickItem STICKY_GLOW_STICK_CYAN;
    public static GlowStickItem STICKY_GLOW_STICK_PURPLE;
    public static GlowStickItem STICKY_GLOW_STICK_BLUE;
    public static GlowStickItem STICKY_GLOW_STICK_BROWN;
    public static GlowStickItem STICKY_GLOW_STICK_GREEN;
    public static GlowStickItem STICKY_GLOW_STICK_RED;
    public static GlowStickItem STICKY_GLOW_STICK_BLACK;

    public static Item RAW_HEDGEHOG_MEAT;
    public static Item COOKED_HEDGEHOG_MEAT;
    public static Item RAW_CAPYBARA_MEAT;
    public static Item COOKED_CAPYBARA_MEAT;
    public static Item RAW_SEAL_MEAT;
    public static Item COOKED_SEAL_MEAT;
    public static Item RAW_OSTRICH_MEAT;
    public static Item COOKED_OSTRICH_MEAT;
    public static Item RAW_KIWI_MEAT;
    public static Item COOKED_KIWI_MEAT;
    public static Item RAW_PIGEON_MEAT;
    public static Item COOKED_PIGEON_MEAT;
    public static Item RAW_TOUCAN_MEAT;
    public static Item COOKED_TOUCAN_MEAT;
    public static Item RAW_HIPPOPOTAMUS_MEAT;
    public static Item COOKED_HIPPOPOTAMUS_MEAT;
    public static Item RAW_CROCODILE_MEAT;
    public static Item COOKED_CROCODILE_MEAT;
    public static Item RAW_GIRAFFE_MEAT;
    public static Item COOKED_GIRAFFE_MEAT;

    public static Item SEA_URCHIN_CAVIAR;
    public static Item RAW_STARFISH_CAVIAR;
    public static Item COOKED_STARFISH_CAVIAR;
    public static Item JELLYFISH_JELLY;

    public static MobBucketItem SEA_URCHIN_BUCKET;
    public static MobBucketItem STARFISH_BUCKET;
    public static MobBucketItem JELLYFISH_BUCKET;

    public static void init(SpawnEggFactory eggs) {
        HEDGEHOG_SPAWN_EGG = register("hedgehog_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.HEDGEHOG, 0xFFFFFF, 0xFFFFFF, props));
        OSTRICH_SPAWN_EGG = register("ostrich_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.OSTRICH, 0xFFFFFF, 0xFFFFFF, props));
        KIWI_SPAWN_EGG = register("kiwi_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.KIWI, 0xFFFFFF, 0xFFFFFF, props));
        PIGEON_SPAWN_EGG = register("pigeon_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.PIGEON, 0xFFFFFF, 0xFFFFFF, props));
        TOUCAN_SPAWN_EGG = register("toucan_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.TOUCAN, 0xFFFFFF, 0xFFFFFF, props));
        BUTTERFLY_SPAWN_EGG = register("butterfly_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.BUTTERFLY, 0xFFFFFF, 0xFFFFFF, props));
        CAPYBARA_SPAWN_EGG = register("capybara_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.CAPYBARA, 0xFFFFFF, 0xFFFFFF, props));
        RED_PANDA_SPAWN_EGG = register("red_panda_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.RED_PANDA, 0xFFFFFF, 0xFFFFFF, props));
        MEERKAT_SPAWN_EGG = register("meerkat_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.MEERKAT, 0xFFFFFF, 0xFFFFFF, props));
        SEAL_SPAWN_EGG = register("seal_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.SEAL, 0xFFFFFF, 0xFFFFFF, props));
        HIPPOPOTAMUS_SPAWN_EGG = register("hippopotamus_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.HIPPOPOTAMUS, 0xFFFFFF, 0xFFFFFF, props));
        CROCODILE_SPAWN_EGG = register("crocodile_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.CROCODILE, 0xFFFFFF, 0xFFFFFF, props));
        GIRAFFE_SPAWN_EGG = register("giraffe_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.GIRAFFE, 0xFFFFFF, 0xFFFFFF, props));
        DRAGONFLY_SPAWN_EGG = register("dragonfly_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.DRAGONFLY, 0xFFFFFF, 0xFFFFFF, props));
        VULTURE_SPAWN_EGG = register("vulture_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.VULTURE, 0xFFFFFF, 0xFFFFFF, props));
        PENGUIN_SPAWN_EGG = register("penguin_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.PENGUIN, 0xFFFFFF, 0xFFFFFF, props));
        SEA_URCHIN_SPAWN_EGG = register("sea_urchin_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.SEA_URCHIN, 0xFFFFFF, 0xFFFFFF, props));
        STARFISH_SPAWN_EGG = register("starfish_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.STARFISH, 0xFFFFFF, 0xFFFFFF, props));
        JELLYFISH_SPAWN_EGG = register("jellyfish_spawn_egg", props -> eggs.create(() -> ReAnimalEntities.JELLYFISH, 0xFFFFFF, 0xFFFFFF, props));

        KIWI_EGG = register("kiwi_egg", props -> new EggItem<>(props, () -> ReAnimalEntities.KIWI_EGG));
        OSTRICH_EGG = register("ostrich_egg", props -> new OstrichEgg(ReAnimalBlocks.OSTRICH_EGG, props));
        PIGEON_EGG = register("pigeon_egg", props -> new EggItem<>(props, () -> ReAnimalEntities.PIGEON_EGG));
        TOUCAN_EGG = register("toucan_egg", props -> new EggItem<>(props, () -> ReAnimalEntities.TOUCAN_EGG));
        VULTURE_EGG = register("vulture_egg", props -> new EggItem<>(props, () -> ReAnimalEntities.VULTURE_EGG));
        PENGUIN_EGG = register("penguin_egg", props -> new EggItem<>(props, () -> ReAnimalEntities.PENGUIN_EGG));
        CROCODILE_EGG = register("crocodile_egg", props -> new BlockItem(ReAnimalBlocks.CROCODILE_EGG, props));

        BUTTERFLY_POLLEN = register("butterfly_pollen", props -> new BoneMealItem(props));
        QUILL = register("quill", props -> new Item(props));
        BALL = register("ball", props -> new BallItem(props.stacksTo(16)));
        QUILL_ARROW = register("quill_arrow", props -> new QuillArrowItem(props));
        QUILL_PLATFORM = register("quill_platform", props -> new BlockItem(ReAnimalBlocks.QUILL_PLATFORM, props));

        GLOW_STICK_WHITE = register("glow_stick_white", props -> new GlowStickItem(props));
        GLOW_STICK_ORANGE = register("glow_stick_orange", props -> new GlowStickItem(props));
        GLOW_STICK_MAGENTA = register("glow_stick_magenta", props -> new GlowStickItem(props));
        GLOW_STICK_LIGHT_BLUE = register("glow_stick_light_blue", props -> new GlowStickItem(props));
        GLOW_STICK_YELLOW = register("glow_stick_yellow", props -> new GlowStickItem(props));
        GLOW_STICK_LIME = register("glow_stick_lime", props -> new GlowStickItem(props));
        GLOW_STICK_PINK = register("glow_stick_pink", props -> new GlowStickItem(props));
        GLOW_STICK_GRAY = register("glow_stick_gray", props -> new GlowStickItem(props));
        GLOW_STICK_LIGHT_GRAY = register("glow_stick_light_gray", props -> new GlowStickItem(props));
        GLOW_STICK_CYAN = register("glow_stick_cyan", props -> new GlowStickItem(props));
        GLOW_STICK_PURPLE = register("glow_stick_purple", props -> new GlowStickItem(props));
        GLOW_STICK_BLUE = register("glow_stick_blue", props -> new GlowStickItem(props));
        GLOW_STICK_BROWN = register("glow_stick_brown", props -> new GlowStickItem(props));
        GLOW_STICK_GREEN = register("glow_stick_green", props -> new GlowStickItem(props));
        GLOW_STICK_RED = register("glow_stick_red", props -> new GlowStickItem(props));
        GLOW_STICK_BLACK = register("glow_stick_black", props -> new GlowStickItem(props));

        STICKY_GLOW_STICK_WHITE = register("sticky_glow_stick_white", props -> new GlowStickItem(props, GLOW_STICK_WHITE));
        STICKY_GLOW_STICK_ORANGE = register("sticky_glow_stick_orange", props -> new GlowStickItem(props, GLOW_STICK_ORANGE));
        STICKY_GLOW_STICK_MAGENTA = register("sticky_glow_stick_magenta", props -> new GlowStickItem(props, GLOW_STICK_MAGENTA));
        STICKY_GLOW_STICK_LIGHT_BLUE = register("sticky_glow_stick_light_blue", props -> new GlowStickItem(props, GLOW_STICK_LIGHT_BLUE));
        STICKY_GLOW_STICK_YELLOW = register("sticky_glow_stick_yellow", props -> new GlowStickItem(props, GLOW_STICK_YELLOW));
        STICKY_GLOW_STICK_LIME = register("sticky_glow_stick_lime", props -> new GlowStickItem(props, GLOW_STICK_LIME));
        STICKY_GLOW_STICK_PINK = register("sticky_glow_stick_pink", props -> new GlowStickItem(props, GLOW_STICK_PINK));
        STICKY_GLOW_STICK_GRAY = register("sticky_glow_stick_gray", props -> new GlowStickItem(props, GLOW_STICK_GRAY));
        STICKY_GLOW_STICK_LIGHT_GRAY = register("sticky_glow_stick_light_gray", props -> new GlowStickItem(props, GLOW_STICK_LIGHT_GRAY));
        STICKY_GLOW_STICK_CYAN = register("sticky_glow_stick_cyan", props -> new GlowStickItem(props, GLOW_STICK_CYAN));
        STICKY_GLOW_STICK_PURPLE = register("sticky_glow_stick_purple", props -> new GlowStickItem(props, GLOW_STICK_PURPLE));
        STICKY_GLOW_STICK_BLUE = register("sticky_glow_stick_blue", props -> new GlowStickItem(props, GLOW_STICK_BLUE));
        STICKY_GLOW_STICK_BROWN = register("sticky_glow_stick_brown", props -> new GlowStickItem(props, GLOW_STICK_BROWN));
        STICKY_GLOW_STICK_GREEN = register("sticky_glow_stick_green", props -> new GlowStickItem(props, GLOW_STICK_GREEN));
        STICKY_GLOW_STICK_RED = register("sticky_glow_stick_red", props -> new GlowStickItem(props, GLOW_STICK_RED));
        STICKY_GLOW_STICK_BLACK = register("sticky_glow_stick_black", props -> new GlowStickItem(props, GLOW_STICK_BLACK));

        RAW_HEDGEHOG_MEAT = registerMeat("raw_hedgehog_meat", 3, 1.8F);
        COOKED_HEDGEHOG_MEAT = registerMeat("cooked_hedgehog_meat", 5, 6F);
        RAW_CAPYBARA_MEAT = registerMeat("raw_capybara_meat", 3, 1.8F);
        COOKED_CAPYBARA_MEAT = registerMeat("cooked_capybara_meat", 8, 12.8F);
        RAW_SEAL_MEAT = registerMeat("raw_seal_meat", 3, 1.8F);
        COOKED_SEAL_MEAT = registerMeat("cooked_seal_meat", 8, 12.8F);
        RAW_OSTRICH_MEAT = registerMeat("raw_ostrich_meat", 2, 1.2F);
        COOKED_OSTRICH_MEAT = registerMeat("cooked_ostrich_meat", 6, 7.2F);
        RAW_KIWI_MEAT = registerMeat("raw_kiwi_meat", 2, 1.8F);
        COOKED_KIWI_MEAT = registerMeat("cooked_kiwi_meat", 5, 6F);
        RAW_PIGEON_MEAT = registerMeat("raw_pigeon_meat", 2, 1F);
        COOKED_PIGEON_MEAT = registerMeat("cooked_pigeon_meat", 5, 5F);
        RAW_TOUCAN_MEAT = registerMeat("raw_toucan_meat", 2, 1F);
        COOKED_TOUCAN_MEAT = registerMeat("cooked_toucan_meat", 5, 5F);
        RAW_HIPPOPOTAMUS_MEAT = registerMeat("raw_hippopotamus_meat", 3, 1.8F);
        COOKED_HIPPOPOTAMUS_MEAT = registerMeat("cooked_hippopotamus_meat", 10, 14.8F);
        RAW_CROCODILE_MEAT = registerMeat("raw_crocodile_meat", 3, 1.8F);
        COOKED_CROCODILE_MEAT = registerMeat("cooked_crocodile_meat", 9, 12.8F);
        RAW_GIRAFFE_MEAT = registerMeat("raw_giraffe_meat", 3, 1.8F);
        COOKED_GIRAFFE_MEAT = registerMeat("cooked_giraffe_meat", 8, 12.8F);

        SEA_URCHIN_CAVIAR = register("sea_urchin_caviar", props -> new Item(props.food(foodProperties(3, 5F).build())));
        RAW_STARFISH_CAVIAR = register("raw_starfish_caviar", props -> new Item(props.food(foodProperties(3, 5F).effect(new MobEffectInstance(MobEffects.POISON, 200), 1F).build())));
        COOKED_STARFISH_CAVIAR = register("cooked_starfish_caviar", props -> new Item(props.food(foodProperties(3, 5F).build())));

        SEA_URCHIN_BUCKET = register("sea_urchin_bucket", props -> new ArchitecturyMobBucketItem(() -> ReAnimalEntities.SEA_URCHIN, () -> Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, props.stacksTo(1)));
        STARFISH_BUCKET = register("starfish_bucket", props -> new ArchitecturyMobBucketItem(() -> ReAnimalEntities.STARFISH, () -> Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, props.stacksTo(1)));
        JELLYFISH_BUCKET = register("jellyfish_bucket", props -> new ArchitecturyMobBucketItem(() -> ReAnimalEntities.JELLYFISH, () -> Fluids.WATER, () -> SoundEvents.BUCKET_EMPTY_FISH, props.stacksTo(1)));

        JELLYFISH_JELLY = register("jellyfish_jelly", props -> new Item(props.food(foodProperties(2, 0.6F).build())));

        registerDispenserBehaviors();
    }

    private static void registerDispenserBehaviors() {
        for (var item : ALL_ITEMS) {
            if (item instanceof ProjectileItem projectile)
                DispenserBlock.registerBehavior(item, new AbstractProjectileDispenseBehavior() {
                    @Override
                    protected Projectile getProjectile(Level level, Position position, ItemStack stack) {
                        return projectile.asProjectile(level, position, stack);
                    }
                });
        }

        DispenserBlock.registerBehavior(BALL, new BallDispenseItemBehavior());

        var bucketBehavior = DispenserBlock.DISPENSER_REGISTRY.get(Items.COD_BUCKET);

        DispenserBlock.registerBehavior(SEA_URCHIN_BUCKET, bucketBehavior);
        DispenserBlock.registerBehavior(STARFISH_BUCKET, bucketBehavior);
        DispenserBlock.registerBehavior(JELLYFISH_BUCKET, bucketBehavior);

        DispenserBlock.registerBehavior(BUTTERFLY_POLLEN, DispenserBlock.DISPENSER_REGISTRY.get(Items.BONE_MEAL));
    }

    private static Item registerMeat(String id, int nutrition, float saturation) {
        return register(id, props -> new Item(props.food(foodProperties(nutrition, saturation).meat().build())));
    }

    private static FoodProperties.Builder foodProperties(int nutrition, float saturation) {
        return new FoodProperties.Builder().nutrition(nutrition).saturationMod(saturation / (nutrition * 2));
    }

    private static <T extends Item> T register(String id, Function<Item.Properties, T> factory) {
        var key = ResourceKey.create(Registries.ITEM, new ResourceLocation(ReAnimal.MODID, id));
        var item = factory.apply(new Item.Properties());

        Registry.register(BuiltInRegistries.ITEM, key, item);

        ALL_ITEMS.add(item);

        return item;
    }

    @FunctionalInterface
    public interface SpawnEggFactory {
        SpawnEggItem create(Supplier<? extends EntityType<? extends Mob>> type, int background, int highlight, Item.Properties properties);
    }
}

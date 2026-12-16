package it.hurts.shatterbyte.reanimal.init;

import com.mojang.serialization.Codec;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogScareSensor;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.ai.sensing.TemptingSensor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Optional;

public class ReAnimalSensorTypes {
    public static MemoryModuleType<Boolean> DANGER_DETECTED_RECENTLY;

    public static SensorType<HedgehogScareSensor> HEDGEHOG_SCARE_DETECTED;

    public static SensorType<TemptingSensor> BUTTERFLY_TEMPTATIONS;
    public static SensorType<TemptingSensor> CAPYBARA_TEMPTATIONS;
    public static SensorType<TemptingSensor> CROCODILE_TEMPTATIONS;
    public static SensorType<TemptingSensor> DRAGONFLY_TEMPTATIONS;
    public static SensorType<TemptingSensor> GIRAFFE_TEMPTATIONS;
    public static SensorType<TemptingSensor> HEDGEHOG_TEMPTATIONS;
    public static SensorType<TemptingSensor> HIPPOPOTAMUS_TEMPTATIONS;
    public static SensorType<TemptingSensor> KIWI_TEMPTATIONS;
    public static SensorType<TemptingSensor> MEERKAT_TEMPTATIONS;
    public static SensorType<TemptingSensor> OSTRICH_TEMPTATIONS;
    public static SensorType<TemptingSensor> PENGUIN_TEMPTATIONS;
    public static SensorType<TemptingSensor> PIGEON_TEMPTATIONS;
    public static SensorType<TemptingSensor> RED_PANDA_TEMPTATIONS;
    public static SensorType<TemptingSensor> SEA_URCHIN_TEMPTATIONS;
    public static SensorType<TemptingSensor> SEAL_TEMPTATIONS;
    public static SensorType<TemptingSensor> STARFISH_TEMPTATIONS;
    public static SensorType<TemptingSensor> TOUCAN_TEMPTATIONS;
    public static SensorType<TemptingSensor> VULTURE_TEMPTATIONS;

    public static void initMemoryModules() {
        DANGER_DETECTED_RECENTLY = Registry.register(BuiltInRegistries.MEMORY_MODULE_TYPE, new ResourceLocation(ReAnimal.MODID, "danger_detected_recently"), new MemoryModuleType<>(Optional.of(Codec.BOOL)));
    }

    public static void init() {
        HEDGEHOG_SCARE_DETECTED = Registry.register(BuiltInRegistries.SENSOR_TYPE, new ResourceLocation(ReAnimal.MODID, "hedgehog_scare_detected"), new SensorType<>(HedgehogScareSensor::new));

        BUTTERFLY_TEMPTATIONS = registerTemptation("butterfly_temptations", ReAnimalTags.Items.BUTTERFLY_FOOD);
        CAPYBARA_TEMPTATIONS = registerTemptation("capybara_temptations", ReAnimalTags.Items.CAPYBARA_FOOD);
        CROCODILE_TEMPTATIONS = registerTemptation("crocodile_temptations", ReAnimalTags.Items.CROCODILE_FOOD);
        DRAGONFLY_TEMPTATIONS = registerTemptation("dragonfly_temptations", ReAnimalTags.Items.DRAGONFLY_FOOD);
        GIRAFFE_TEMPTATIONS = registerTemptation("giraffe_temptations", ReAnimalTags.Items.GIRAFFE_FOOD);
        HEDGEHOG_TEMPTATIONS = registerTemptation("hedgehog_temptations", ReAnimalTags.Items.HEDGEHOG_FOOD);
        HIPPOPOTAMUS_TEMPTATIONS = registerTemptation("hippopotamus_temptations", ReAnimalTags.Items.HIPPOPOTAMUS_FOOD);
        KIWI_TEMPTATIONS = registerTemptation("kiwi_temptations", ReAnimalTags.Items.KIWI_FOOD);
        MEERKAT_TEMPTATIONS = registerTemptation("meerkat_temptations", ReAnimalTags.Items.MEERKAT_FOOD);
        OSTRICH_TEMPTATIONS = registerTemptation("ostrich_temptations", ReAnimalTags.Items.OSTRICH_FOOD);
        PENGUIN_TEMPTATIONS = registerTemptation("penguin_temptations", ReAnimalTags.Items.PENGUIN_FOOD);
        PIGEON_TEMPTATIONS = registerTemptation("pigeon_temptations", ReAnimalTags.Items.PIGEON_FOOD);
        RED_PANDA_TEMPTATIONS = registerTemptation("red_panda_temptations", ReAnimalTags.Items.RED_PANDA_FOOD);
        SEA_URCHIN_TEMPTATIONS = registerTemptation("sea_urchin_temptations", ReAnimalTags.Items.SEA_URCHIN_FOOD);
        SEAL_TEMPTATIONS = registerTemptation("seal_temptations", ReAnimalTags.Items.SEAL_FOOD);
        STARFISH_TEMPTATIONS = registerTemptation("starfish_temptations", ReAnimalTags.Items.STARFISH_FOOD);
        TOUCAN_TEMPTATIONS = registerTemptation("toucan_temptations", ReAnimalTags.Items.TOUCAN_FOOD);
        VULTURE_TEMPTATIONS = registerTemptation("vulture_temptations", ReAnimalTags.Items.VULTURE_FOOD);
    }

    private static SensorType<TemptingSensor> registerTemptation(String name, TagKey<Item> food) {
        return Registry.register(BuiltInRegistries.SENSOR_TYPE, new ResourceLocation(ReAnimal.MODID, name), new SensorType<>(() -> new TemptingSensor(Ingredient.of(food))));
    }
}

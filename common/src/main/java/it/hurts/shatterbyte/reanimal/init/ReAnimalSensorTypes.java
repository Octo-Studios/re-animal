package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.MobSensor;
import net.minecraft.world.entity.ai.sensing.SensorType;

public class ReAnimalSensorTypes {
    public static SensorType<MobSensor<HedgehogEntity>> HEDGEHOG_SCARE_DETECTED;

    public static void init() {
        HEDGEHOG_SCARE_DETECTED = Registry.register(BuiltInRegistries.SENSOR_TYPE, Identifier.fromNamespaceAndPath(ReAnimal.MODID, "hedgehog_scare_detected"),
                new SensorType<>(() -> new MobSensor<>(5, HedgehogEntity::isScaredBy, HedgehogEntity::canStayRolledUp, MemoryModuleType.DANGER_DETECTED_RECENTLY, 80)));
    }
}

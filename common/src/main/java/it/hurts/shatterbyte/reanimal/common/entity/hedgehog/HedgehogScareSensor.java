package it.hurts.shatterbyte.reanimal.common.entity.hedgehog;

import it.hurts.shatterbyte.reanimal.init.ReAnimalSensorTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;

import java.util.Set;

public class HedgehogScareSensor extends Sensor<HedgehogEntity> {
    public HedgehogScareSensor() {
        super(5);
    }

    @Override
    protected void doTick(ServerLevel level, HedgehogEntity hedgehog) {
        var brain = hedgehog.getBrain();

        if (!hedgehog.canStayRolledUp())
            brain.eraseMemory(ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY);
        else if (brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES).filter(entities -> entities.stream().anyMatch(hedgehog::isScaredBy)).isPresent())
            brain.setMemoryWithExpiry(ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY, true, 80);
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return Set.of(MemoryModuleType.NEAREST_LIVING_ENTITIES);
    }
}

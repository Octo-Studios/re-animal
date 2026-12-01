package it.hurts.shatterbyte.reanimal.common.entity.insect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.AnimalPanic;

public class InsectPanic extends AnimalPanic<FlyingInsectEntity> {
    public InsectPanic() {
        super(2.5F, 0);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, FlyingInsectEntity insect) {
        return !insect.isSeekingShelter() && super.checkExtraStartConditions(level, insect);
    }
}

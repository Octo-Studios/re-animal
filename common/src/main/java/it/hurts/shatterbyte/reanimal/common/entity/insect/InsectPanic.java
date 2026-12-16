package it.hurts.shatterbyte.reanimal.common.entity.insect;

import it.hurts.shatterbyte.reanimal.common.entity.FleeToPosition;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;

public class InsectPanic extends FleeToPosition<FlyingInsectEntity> {
    public InsectPanic() {
        super(2.5F, mob -> ReAnimalTags.DamageTypes.PANIC_CAUSES, mob -> AirAndWaterRandomPos.getPos(mob, 5, 4, 0, mob.getViewVector(0F).x, mob.getViewVector(0F).z, (float) (Math.PI / 2)));
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, FlyingInsectEntity insect) {
        return !insect.isSeekingShelter() && super.checkExtraStartConditions(level, insect);
    }
}

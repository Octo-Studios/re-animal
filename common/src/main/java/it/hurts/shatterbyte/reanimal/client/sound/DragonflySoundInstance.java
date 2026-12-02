package it.hurts.shatterbyte.reanimal.client.sound;

import it.hurts.shatterbyte.reanimal.common.entity.dragonfly.DragonflyEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import net.minecraft.util.Mth;

public class DragonflySoundInstance extends InsectFlightSoundInstance {
    public DragonflySoundInstance(DragonflyEntity dragonfly) {
        super(dragonfly, ReAnimalSoundEvents.DRAGONFLY_LOOP, 1.2F);
    }

    @Override
    protected float getFlightPitch(float speedFactor, boolean baby) {
        return baby ? Mth.lerp(speedFactor, 1.1F, 1.5F) : Mth.lerp(speedFactor, 0.7F, 1.1F);
    }
}

package it.hurts.shatterbyte.reanimal.client.sound;

import it.hurts.shatterbyte.reanimal.common.entity.butterfly.ButterflyEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import net.minecraft.util.Mth;

public class ButterflySoundInstance extends InsectFlightSoundInstance {
    public ButterflySoundInstance(ButterflyEntity butterfly) {
        super(butterfly, ReAnimalSoundEvents.BUTTERFLY_LOOP, 0.9F);
    }

    @Override
    protected float getFlightPitch(float speedFactor, boolean baby) {
        return baby ? Mth.lerp(speedFactor, 1.3F, 1.6F) : Mth.lerp(speedFactor, 0.9F, 1.2F);
    }
}

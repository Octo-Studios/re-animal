package it.hurts.shatterbyte.reanimal.client.sound;

import it.hurts.shatterbyte.reanimal.common.entity.insect.FlyingInsectEntity;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.RandomSupport;

public abstract class InsectFlightSoundInstance extends EntityBoundSoundInstance {
    private static final float MIN_SPEED = 0.01F;
    private static final float MAX_SPEED = 0.5F;

    private final FlyingInsectEntity insect;
    private final float maxVolume;

    protected InsectFlightSoundInstance(FlyingInsectEntity insect, SoundEvent sound, float maxVolume) {
        super(sound, SoundSource.NEUTRAL, 0F, 1F, insect, RandomSupport.generateUniqueSeed());

        this.insect = insect;
        this.maxVolume = maxVolume;

        this.looping = true;
    }

    @Override
    public void tick() {
        if (!this.insect.isAlive()) {
            this.stop();

            return;
        }

        super.tick();

        var speed = (float) this.insect.getDeltaMovement().horizontalDistance();

        if (speed >= MIN_SPEED && !this.insect.onGround() && !this.insect.isResting()
                && !this.insect.isPerched() && !this.insect.isExposedToPrecipitation()) {
            var speedFactor = Mth.clampedMap(speed, MIN_SPEED, MAX_SPEED, 0F, 1F);

            this.pitch = this.getFlightPitch(speedFactor, this.insect.isBaby());
            this.volume = speedFactor * this.maxVolume;
        } else {
            this.pitch = 0F;
            this.volume = 0F;
        }
    }

    protected abstract float getFlightPitch(float speedFactor, boolean baby);

    @Override
    public boolean canStartSilent() {
        return true;
    }
}

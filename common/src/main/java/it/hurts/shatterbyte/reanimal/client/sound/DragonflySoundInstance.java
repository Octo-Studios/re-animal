package it.hurts.shatterbyte.reanimal.client.sound;

import it.hurts.shatterbyte.reanimal.common.entity.dragonfly.DragonflyEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
public class DragonflySoundInstance extends AbstractTickableSoundInstance {
    private static final float VOLUME_MAX = 1.2F;
    private static final float SPEED_MIN = 0.01F;
    private static final float SPEED_MAX = 0.5F;
    private final DragonflyEntity dragonfly;

    public DragonflySoundInstance(DragonflyEntity dragonfly) {
        super(ReAnimalSoundEvents.DRAGONFLY_LOOP, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom());
        this.dragonfly = dragonfly;
        this.x = (float) dragonfly.getX();
        this.y = (float) dragonfly.getY();
        this.z = (float) dragonfly.getZ();
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
    }

    @Override
    public void tick() {
        if (!dragonfly.isAlive() || dragonfly.isRemoved()) {
            this.stop();
            return;
        }

        this.x = (float) dragonfly.getX();
        this.y = (float) dragonfly.getY();
        this.z = (float) dragonfly.getZ();

        if (dragonfly.onGround() || dragonfly.isResting() || dragonfly.isPerched() || dragonfly.isExposedToPrecipitation()) {
            this.pitch = 0.0F;
            this.volume = 0.0F;
            return;
        }

        var speed = (float) dragonfly.getDeltaMovement().horizontalDistance();
        if (speed >= SPEED_MIN) {
            var speedFactor = Mth.clampedMap(speed, SPEED_MIN, SPEED_MAX, 0.0F, 1.0F);

            this.pitch = Mth.lerp(speedFactor, getMinPitch(), getMaxPitch());
            this.volume = speedFactor * VOLUME_MAX;
        } else {
            this.pitch = 0.0F;
            this.volume = 0.0F;
        }
    }

    private float getMinPitch() {
        return dragonfly.isBaby() ? 1.1F : 0.7F;
    }

    private float getMaxPitch() {
        return dragonfly.isBaby() ? 1.5F : 1.1F;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public boolean canPlaySound() {
        return !dragonfly.isSilent();
    }
}

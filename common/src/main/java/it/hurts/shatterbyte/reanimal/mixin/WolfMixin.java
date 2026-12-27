package it.hurts.shatterbyte.reanimal.mixin;

import it.hurts.shatterbyte.reanimal.common.entity.ball.BallEntity;
import it.hurts.shatterbyte.reanimal.common.entity.ball.BallPlay;
import it.hurts.shatterbyte.reanimal.common.entity.ball.WolfPlayWithBallGoal;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Wolf.class)
public abstract class WolfMixin extends TamableAnimal {
    @Unique
    private BallPlay reanimal$ballPlay;

    protected WolfMixin(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        if (passenger instanceof BallEntity ball && this.hasPassenger(ball)) {
            var mouth = ball.getCarriedPosition((Wolf) (Object) this, 1F);

            move.accept(ball, mouth.x, mouth.y, mouth.z);
        } else
            super.positionRider(passenger, move);
    }

    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void reanimal$addBallGoal(CallbackInfo callback) {
        var wolf = (Wolf) (Object) this;

        this.reanimal$ballPlay = new BallPlay(wolf);

        this.goalSelector.addGoal(6, new WolfPlayWithBallGoal(wolf, this.reanimal$ballPlay));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void reanimal$saveBallPlay(CompoundTag output, CallbackInfo callback) {
        if (this.reanimal$ballPlay != null)
            this.reanimal$ballPlay.save(output);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void reanimal$loadBallPlay(CompoundTag input, CallbackInfo callback) {
        if (this.reanimal$ballPlay != null)
            this.reanimal$ballPlay.load(input);
    }
}

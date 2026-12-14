package it.hurts.shatterbyte.reanimal.mixin.client;

import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import it.hurts.shatterbyte.reanimal.client.renderer.ObservedPerch;
import it.hurts.shatterbyte.reanimal.common.entity.PerchingAnimalEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void reanimal$updateColoredGlow(BooleanSupplier haveTime, CallbackInfo callback) {
        ColoredGlow.update((ClientLevel) (Object) this);
    }

    @Inject(method = "tickNonPassenger", at = @At("TAIL"))
    private void reanimal$observePerch(Entity entity, CallbackInfo callback) {
        if (entity instanceof PerchingAnimalEntity animal)
            ObservedPerch.tick(animal);
    }

    @Inject(method = "sendBlockUpdated", at = @At("HEAD"))
    private void reanimal$refloodGlow(BlockPos pos, BlockState oldState, BlockState newState, int flags, CallbackInfo callback) {
        ColoredGlow.onBlockChanged((ClientLevel) (Object) this, pos, oldState, newState);
    }
}

package it.hurts.shatterbyte.reanimal.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import it.hurts.shatterbyte.reanimal.common.entity.KnownMovement;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin implements KnownMovement {
    @Shadow
    public ServerPlayer player;

    @Unique
    private Vec3 reanimal$knownMovement = Vec3.ZERO;

    @Inject(method = "handleMovePlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;checkMovementStatistics(DDD)V"))
    private void reanimal$trackPlayerMovement(CallbackInfo callback, @Local(ordinal = 3) double x, @Local(ordinal = 4) double y, @Local(ordinal = 5) double z) {
        this.reanimal$knownMovement = this.player.position().subtract(x, y, z);
    }

    @Inject(method = "handleMoveVehicle", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;checkMovementStatistics(DDD)V"))
    private void reanimal$trackVehicleMovement(CallbackInfo callback, @Local Entity vehicle, @Local(ordinal = 0) double x, @Local(ordinal = 1) double y, @Local(ordinal = 2) double z) {
        this.reanimal$knownMovement = vehicle.position().subtract(x, y, z);
    }

    @Override
    public Vec3 reanimal$getKnownMovement() {
        return this.reanimal$knownMovement;
    }
}

package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public interface KnownMovement {
    Vec3 reanimal$getKnownMovement();

    static Vec3 of(Entity entity) {
        if (entity instanceof ServerPlayer player) {
            var vehicle = player.getVehicle();

            if (vehicle != null && vehicle.getControllingPassenger() != player)
                return of(vehicle);

            return ((KnownMovement) player.connection).reanimal$getKnownMovement();
        }

        return entity.isAlive() && entity.getControllingPassenger() instanceof Player player ? of(player) : entity.getDeltaMovement();
    }
}

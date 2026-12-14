package it.hurts.shatterbyte.reanimal.mixin;

import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = {"addPassenger", "removePassenger"}, at = @At("TAIL"))
    private void reanimal$syncPlayerPerching(Entity passenger, CallbackInfo callback) {
        if ((Object) this instanceof ServerPlayer player && passenger instanceof HedgehogEntity)
            player.connection.send(new ClientboundSetPassengersPacket(player));
    }
}

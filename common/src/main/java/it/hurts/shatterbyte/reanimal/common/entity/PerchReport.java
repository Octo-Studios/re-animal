package it.hurts.shatterbyte.reanimal.common.entity;

import dev.architectury.networking.NetworkManager;
import io.netty.buffer.Unpooled;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.joml.Vector3f;

public record PerchReport(int animalId, int hostId, int seed, Result result, Vector3f offset, Vector3f normal) {
    private static final ResourceLocation ID = new ResourceLocation(ReAnimal.MODID, "perch_report");

    public static void register() {
        NetworkManager.registerReceiver(NetworkManager.Side.C2S, ID, (buffer, context) -> {
            var report = new PerchReport(buffer.readVarInt(), buffer.readVarInt(), buffer.readInt(), buffer.readEnum(Result.class), buffer.readVector3f(), buffer.readVector3f());

            context.queue(() -> report.handle((ServerPlayer) context.getPlayer()));
        });
    }

    public void send() {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());

        buffer.writeVarInt(this.animalId);
        buffer.writeVarInt(this.hostId);
        buffer.writeInt(this.seed);
        buffer.writeEnum(this.result);
        buffer.writeVector3f(this.offset);
        buffer.writeVector3f(this.normal);

        NetworkManager.sendToServer(ID, buffer);
    }

    private void handle(ServerPlayer player) {
        if (player.level().getEntity(this.animalId) instanceof PerchingAnimalEntity animal
                && animal.getObservedHostId() == this.hostId && animal.getPerchSeed() == this.seed)
            animal.receivePerchReport(player, this);
    }

    public enum Result {
        AVAILABLE, BLOCKED, UNREADABLE
    }
}

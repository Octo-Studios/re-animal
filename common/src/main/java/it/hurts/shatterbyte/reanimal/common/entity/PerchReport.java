package it.hurts.shatterbyte.reanimal.common.entity;

import io.netty.buffer.ByteBuf;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public record PerchReport(int animalId, int hostId, int seed, Result result) implements CustomPacketPayload {
    public static final Type<PerchReport> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ReAnimal.MODID, "perch_report"));
    public static final StreamCodec<ByteBuf, PerchReport> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PerchReport::animalId,
            ByteBufCodecs.VAR_INT, PerchReport::hostId,
            ByteBufCodecs.INT, PerchReport::seed,
            ByteBufCodecs.idMapper(Result::byId, Result::ordinal), PerchReport::result,
            PerchReport::new
    );

    public void handle(ServerPlayer player) {
        if (player.level().getEntity(this.animalId) instanceof PerchingAnimalEntity animal
                && animal.getObservedHostId() == this.hostId && animal.getPerchSeed() == this.seed)
            animal.receivePerchReport(player, this.result);
    }

    @Override
    public Type<PerchReport> type() {
        return TYPE;
    }

    public enum Result {
        AVAILABLE, BLOCKED, UNREADABLE;

        private static final Result[] VALUES = values();

        static Result byId(int id) {
            return VALUES[id];
        }
    }
}

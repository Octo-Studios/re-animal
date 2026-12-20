package it.hurts.shatterbyte.reanimal.neoforge.network;

import io.netty.buffer.ByteBuf;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Optional;

public record SyncBallRecipePayload(Optional<Recipe<?>> recipe) implements CustomPacketPayload {
    public static final ResourceKey<Recipe<?>> BALL_RECIPE = ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(ReAnimal.MODID, "ball"));

    public static final Type<SyncBallRecipePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(ReAnimal.MODID, "sync_ball_recipe"));
    public static final StreamCodec<ByteBuf, SyncBallRecipePayload> STREAM_CODEC =
            ByteBufCodecs.optional(ByteBufCodecs.fromCodec(Recipe.DIRECT_CODEC, NbtAccounter::defaultQuota)).map(SyncBallRecipePayload::new, SyncBallRecipePayload::recipe);

    @Override
    public Type<SyncBallRecipePayload> type() {
        return TYPE;
    }
}

package it.hurts.shatterbyte.reanimal.fabric;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.block.QuillPlatformDamageSource;
import it.hurts.shatterbyte.reanimal.common.entity.PerchObservation;
import it.hurts.shatterbyte.reanimal.common.entity.PerchReport;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import it.hurts.shatterbyte.reanimal.common.recipe.BallRecipe;
import it.hurts.shatterbyte.reanimal.init.BiomeSpawn;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntityDataSerializers;
import it.hurts.shatterbyte.reanimal.init.ReAnimalPotions;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSpawnPlacements;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.fabricmc.fabric.api.registry.FabricPotionBrewingBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;

public class ReAnimalFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        QuillPlatformDamageSource.setLootPlayerProvider(FakePlayer::get);

        PerchObservation.setTrackingPlayers(PlayerLookup::tracking);

        PayloadTypeRegistry.serverboundPlay().register(PerchReport.TYPE, PerchReport.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PerchReport.TYPE, (report, context) -> report.handle(context.player()));

        ReAnimal.init();

        RecipeSynchronization.synchronizeRecipeSerializer(BallRecipe.SERIALIZER);

        FabricPotionBrewingBuilder.BUILD.register(ReAnimalPotions::registerBrewing);

        FabricEntityDataRegistry.register(Identifier.fromNamespaceAndPath(ReAnimal.MODID, "hedgehog_state"), ReAnimalEntityDataSerializers.HEDGEHOG_STATE);

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof Player player)
                HedgehogEntity.dropFromHead(player);
        });

        ReAnimalEntities.registerAttributes(FabricDefaultAttributeRegistry::register);

        ReAnimalSpawnPlacements.registerAll(SpawnPlacements::register);
        registerSpawns();

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide() && HedgehogEntity.tryDropFromBlock(player, hand, hitResult.getBlockPos()))
                return InteractionResult.SUCCESS_SERVER;

            return InteractionResult.PASS;
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !HedgehogEntity.tryBlockPhantomDamage(entity, source.getEntity()));
    }

    private static void registerSpawns() {
        for (var spawn : BiomeSpawn.load())
            BiomeModifications.addSpawn(BiomeSelectors.tag(spawn.biomes()), spawn.entityType().getCategory(), spawn.entityType(),
                    spawn.weight(), spawn.minCount(), spawn.maxCount());
    }
}

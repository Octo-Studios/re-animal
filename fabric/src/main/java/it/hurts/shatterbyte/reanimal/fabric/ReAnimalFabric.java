package it.hurts.shatterbyte.reanimal.fabric;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.block.QuillPlatformDamageSource;
import it.hurts.shatterbyte.reanimal.common.entity.PerchObservation;
import it.hurts.shatterbyte.reanimal.common.entity.PerchReport;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import it.hurts.shatterbyte.reanimal.init.BiomeSpawn;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalPotions;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSpawnPlacements;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.DispenserBlock;

import java.util.function.Supplier;

public class ReAnimalFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        QuillPlatformDamageSource.setLootPlayerProvider(FakePlayer::get);

        PerchObservation.setTrackingPlayers(PlayerLookup::tracking);

        ReAnimal.registerContent((key, register) -> register.run(), ReAnimalFabric::createEntityType, ReAnimalFabric::createSpawnEgg);

        PerchReport.register();
        ReAnimalPotions.registerBrewing();

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (entity instanceof Player player)
                HedgehogEntity.dropFromHead(player);
        });

        ReAnimalEntities.registerAttributes(FabricDefaultAttributeRegistry::register);

        ReAnimalSpawnPlacements.registerAll(SpawnPlacements::register);
        registerSpawns();

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (!world.isClientSide() && HedgehogEntity.tryDropFromBlock(player, hand, hitResult.getBlockPos()))
                return InteractionResult.SUCCESS;

            return InteractionResult.PASS;
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> !HedgehogEntity.tryBlockPhantomDamage(entity, source.getEntity()));
    }

    private static <T extends Entity> EntityType<T> createEntityType(ResourceLocation id, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, int range, int interval) {
        return FabricEntityTypeBuilder.create(category, factory).dimensions(EntityDimensions.scalable(width, height)).trackRangeChunks(range).trackedUpdateRate(interval).build();
    }

    private static SpawnEggItem createSpawnEgg(Supplier<? extends EntityType<? extends Mob>> type, int background, int highlight, Item.Properties props) {
        var egg = new SpawnEggItem(type.get(), background, highlight, props);

        DispenserBlock.registerBehavior(egg, DispenserBlock.DISPENSER_REGISTRY.get(Items.PIG_SPAWN_EGG));

        return egg;
    }

    private static void registerSpawns() {
        for (var spawn : BiomeSpawn.load())
            BiomeModifications.addSpawn(BiomeSelectors.tag(spawn.biomes()), spawn.entityType().getCategory(), spawn.entityType(), spawn.weight(), spawn.minCount(), spawn.maxCount());
    }
}

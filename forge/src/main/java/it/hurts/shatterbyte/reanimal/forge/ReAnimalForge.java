package it.hurts.shatterbyte.reanimal.forge;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.block.QuillPlatformDamageSource;
import it.hurts.shatterbyte.reanimal.common.entity.PerchObservation;
import it.hurts.shatterbyte.reanimal.common.entity.PerchReport;
import it.hurts.shatterbyte.reanimal.init.ReAnimalDamageTypes;
import it.hurts.shatterbyte.reanimal.init.ReAnimalMobEffects;
import it.hurts.shatterbyte.reanimal.init.ReAnimalPotions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

import java.util.List;

@Mod(ReAnimal.MODID)
public class ReAnimalForge {
    public ReAnimalForge(FMLJavaModLoadingContext context) {
        var modBus = context.getModEventBus();

        modBus.addListener(this::register);
        modBus.addListener(this::setup);

        QuillPlatformDamageSource.setLootPlayerProvider(FakePlayerFactory::get);
        ReAnimalDamageTypes.setInteractionRange(Player::getEntityReach);

        PerchObservation.setTrackingPlayers(entity -> {
            var tracked = ((ServerLevel) entity.level()).getChunkSource().chunkMap.entityMap.get(entity.getId());

            return tracked == null ? List.of() : tracked.seenBy.stream().map(ServerPlayerConnection::getPlayer).toList();
        });

        if (FMLEnvironment.dist == Dist.CLIENT)
            new ReAnimalForgeClient(modBus);
    }

    private void register(RegisterEvent event) {
        ReAnimal.registerContent((key, register) -> {
            if (event.getRegistryKey() == key)
                register.run();
        }, ReAnimalForge::createEntityType, ForgeSpawnEggItem::new);
    }

    private static <T extends Entity> EntityType<T> createEntityType(ResourceLocation id, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, int range, int interval) {
        return EntityType.Builder.of(factory, category).sized(width, height).clientTrackingRange(range).updateInterval(interval).build(id.toString());
    }

    private void setup(FMLCommonSetupEvent event) {
        PerchReport.register();

        event.enqueueWork(() -> {
            ReAnimalMobEffects.registerSwimSpeedModifier(ForgeMod.SWIM_SPEED.get());
            ReAnimalPotions.registerBrewing();
        });
    }
}

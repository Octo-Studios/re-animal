package it.hurts.shatterbyte.reanimal.neoforge;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.block.QuillPlatformDamageSource;
import it.hurts.shatterbyte.reanimal.common.entity.PerchObservation;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntityDataSerializers;
import it.hurts.shatterbyte.reanimal.init.ReAnimalMobEffects;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.concurrent.atomic.AtomicBoolean;

@Mod(ReAnimal.MODID)
public class ReAnimalNeoForge {
    public ReAnimalNeoForge(IEventBus modBus) {
        QuillPlatformDamageSource.setLootPlayerProvider(FakePlayerFactory::get);

        PerchObservation.setTrackingPlayers(entity -> ((ServerLevel) entity.level()).getChunkSource().chunkMap.getPlayersWatching(entity));

        var initialized = new AtomicBoolean();

        modBus.addListener(RegisterEvent.class, event -> {
            if (initialized.compareAndSet(false, true)) {
                ReAnimal.init();

                ReAnimalMobEffects.registerSwimSpeedModifier(NeoForgeMod.SWIM_SPEED);
            }
        });

        var serializers = DeferredRegister.<EntityDataSerializer<?>>create(NeoForgeRegistries.ENTITY_DATA_SERIALIZERS, ReAnimal.MODID);

        serializers.register("hedgehog_state", () -> ReAnimalEntityDataSerializers.HEDGEHOG_STATE);
        serializers.register(modBus);

        if (FMLEnvironment.getDist() == Dist.CLIENT)
            new ReAnimalNeoForgeClient(modBus);
    }
}

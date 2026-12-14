package it.hurts.shatterbyte.reanimal.neoforge;

import it.hurts.octostudios.octolib.module.particle.trail.EntityTrailRegistry;
import it.hurts.shatterbyte.reanimal.client.model.BallItemModel;
import it.hurts.shatterbyte.reanimal.client.particle.ImpactParticle;
import it.hurts.shatterbyte.reanimal.client.particle.PigeonSplatParticle;
import it.hurts.shatterbyte.reanimal.client.renderer.ReAnimalEntityRenderers;
import it.hurts.shatterbyte.reanimal.client.sound.ButterflySoundInstance;
import it.hurts.shatterbyte.reanimal.client.sound.DragonflySoundInstance;
import it.hurts.shatterbyte.reanimal.common.entity.ball.BallEntity;
import it.hurts.shatterbyte.reanimal.common.entity.butterfly.ButterflyEntity;
import it.hurts.shatterbyte.reanimal.common.entity.dragonfly.DragonflyEntity;
import it.hurts.shatterbyte.reanimal.common.entity.glow_stick.GlowStickEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

public class ReAnimalNeoForgeClient {
    public ReAnimalNeoForgeClient(IEventBus modBus) {
        modBus.addListener(this::registerModels);
        modBus.addListener(this::registerRenderers);
        modBus.addListener(this::registerParticleProviders);

        NeoForge.EVENT_BUS.addListener(this::onEntityJoin);
    }

    private void registerModels(ModelEvent.RegisterAdditional event) {
        BallItemModel.register(id -> event.register(ModelResourceLocation.standalone(id)), id -> Minecraft.getInstance().getModelManager().getModel(ModelResourceLocation.standalone(id)));
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ReAnimalEntityRenderers.registerAll(event::registerEntityRenderer);

        EntityTrailRegistry.registerProvider(ReAnimalEntities.GLOW_STICK, GlowStickEntity.TrailProvider::new);
        EntityTrailRegistry.registerProvider(ReAnimalEntities.BALL, BallEntity.TrailProvider::new);
    }

    private void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ReAnimalParticleTypes.PIGEON_SPLAT, PigeonSplatParticle.Provider::new);
        event.registerSpriteSet(ReAnimalParticleTypes.IMPACT, ImpactParticle.Provider::new);
    }

    private void onEntityJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()) return;

        if (event.getEntity() instanceof ButterflyEntity butterfly)
            Minecraft.getInstance().getSoundManager().queueTickingSound(new ButterflySoundInstance(butterfly));

        if (event.getEntity() instanceof DragonflyEntity dragonfly)
            Minecraft.getInstance().getSoundManager().queueTickingSound(new DragonflySoundInstance(dragonfly));
    }
}

package it.hurts.shatterbyte.reanimal.forge;

import it.hurts.octostudios.octolib.modules.particles.OctoRenderManager;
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
import it.hurts.shatterbyte.reanimal.init.ReAnimalParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

public class ReAnimalForgeClient {
    public ReAnimalForgeClient(IEventBus modBus) {
        modBus.addListener(this::registerModels);
        modBus.addListener(this::registerRenderers);
        modBus.addListener(this::registerParticleProviders);

        MinecraftForge.EVENT_BUS.addListener(this::onEntityJoin);
    }

    private void registerModels(ModelEvent.RegisterAdditional event) {
        BallItemModel.register(event::register, id -> Minecraft.getInstance().getModelManager().getModel(id));
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        ReAnimalEntityRenderers.registerAll(event::registerEntityRenderer);
    }

    private void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ReAnimalParticleTypes.PIGEON_SPLAT, PigeonSplatParticle.Provider::new);
        event.registerSpriteSet(ReAnimalParticleTypes.IMPACT, ImpactParticle.Provider::new);
    }

    private void onEntityJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide())
            return;

        var entity = event.getEntity();

        if (entity instanceof GlowStickEntity stick)
            OctoRenderManager.registerProvider(new GlowStickEntity.TrailProvider(stick));

        if (entity instanceof BallEntity ball)
            OctoRenderManager.registerProvider(new BallEntity.TrailProvider(ball));

        if (entity instanceof ButterflyEntity butterfly)
            Minecraft.getInstance().getSoundManager().queueTickingSound(new ButterflySoundInstance(butterfly));

        if (entity instanceof DragonflyEntity dragonfly)
            Minecraft.getInstance().getSoundManager().queueTickingSound(new DragonflySoundInstance(dragonfly));
    }
}

package it.hurts.shatterbyte.reanimal.fabric;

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
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;

public class ReAnimalFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLoadingPlugin.register(context -> BallItemModel.register(context::addModels, id -> Minecraft.getInstance().getModelManager().getModel(id)));

        ReAnimalEntityRenderers.registerAll(EntityRendererRegistry::register);

        ParticleFactoryRegistry.getInstance().register(ReAnimalParticleTypes.PIGEON_SPLAT, PigeonSplatParticle.Provider::new);
        ParticleFactoryRegistry.getInstance().register(ReAnimalParticleTypes.IMPACT, ImpactParticle.Provider::new);

        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof GlowStickEntity stick)
                OctoRenderManager.registerProvider(new GlowStickEntity.TrailProvider(stick));

            if (entity instanceof BallEntity ball)
                OctoRenderManager.registerProvider(new BallEntity.TrailProvider(ball));

            if (entity instanceof ButterflyEntity butterfly)
                Minecraft.getInstance().getSoundManager().queueTickingSound(new ButterflySoundInstance(butterfly));

            if (entity instanceof DragonflyEntity dragonfly)
                Minecraft.getInstance().getSoundManager().queueTickingSound(new DragonflySoundInstance(dragonfly));
        });
    }
}

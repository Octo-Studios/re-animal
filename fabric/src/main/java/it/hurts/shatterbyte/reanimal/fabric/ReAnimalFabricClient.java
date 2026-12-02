package it.hurts.shatterbyte.reanimal.fabric;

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
import it.hurts.shatterbyte.shatterlib.module.particle.trail.EntityTrailRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class ReAnimalFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ReAnimalEntityRenderers.registerAll(EntityRenderers::register);

        ParticleProviderRegistry.getInstance().register(ReAnimalParticleTypes.PIGEON_SPLAT, PigeonSplatParticle.Provider::new);
        ParticleProviderRegistry.getInstance().register(ReAnimalParticleTypes.IMPACT, ImpactParticle.Provider::new);

        EntityTrailRegistry.registerProvider(ReAnimalEntities.GLOW_STICK, GlowStickEntity.TrailProvider::new);
        EntityTrailRegistry.registerProvider(ReAnimalEntities.BALL, BallEntity.TrailProvider::new);

        ClientEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof ButterflyEntity butterfly)
                Minecraft.getInstance().getSoundManager().queueTickingSound(new ButterflySoundInstance(butterfly));

            if (entity instanceof DragonflyEntity dragonfly)
                Minecraft.getInstance().getSoundManager().queueTickingSound(new DragonflySoundInstance(dragonfly));
        });
    }
}

package it.hurts.shatterbyte.reanimal.neoforge;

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
import it.hurts.shatterbyte.reanimal.neoforge.network.SyncBallRecipePayload;
import it.hurts.shatterbyte.shatterlib.module.particle.trail.EntityTrailRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.List;

public class ReAnimalNeoForgeClient {
    private static List<RecipeHolder<CraftingRecipe>> syncedBallRecipes = List.of();

    public ReAnimalNeoForgeClient(IEventBus modBus) {
        modBus.addListener(this::registerRenderers);
        modBus.addListener(this::registerPayloadHandlers);

        NeoForge.EVENT_BUS.addListener(this::onEntityJoin);
        NeoForge.EVENT_BUS.addListener(RecipesReceivedEvent.class, event -> {
            if (event.getRecipeTypes().contains(RecipeType.CRAFTING))
                syncedBallRecipes = List.of();
        });
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> syncedBallRecipes = List.of());
    }

    public static List<RecipeHolder<CraftingRecipe>> getSyncedBallRecipes() {
        return syncedBallRecipes;
    }

    private void registerPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
        event.register(SyncBallRecipePayload.TYPE, (payload, context) -> {
            syncedBallRecipes = payload.recipe().orElse(null) instanceof CraftingRecipe recipe
                    ? List.of(new RecipeHolder<>(SyncBallRecipePayload.BALL_RECIPE, recipe)) : List.of();
        });
    }

    private void registerRenderers(RegisterEvent event) {
        if (event.getRegistryKey() == ClientRegistries.ENTITY_RENDERER) {
            ReAnimalEntityRenderers.registerAll();

            EntityTrailRegistry.registerProvider(ReAnimalEntities.GLOW_STICK, GlowStickEntity.TrailProvider::new);
            EntityTrailRegistry.registerProvider(ReAnimalEntities.BALL, BallEntity.TrailProvider::new);
        } else if (event.getRegistryKey() == ClientRegistries.PARTICLE_PROVIDER) {
            registerParticleProvider(ReAnimalParticleTypes.PIGEON_SPLAT, PigeonSplatParticle.Provider::new);
            registerParticleProvider(ReAnimalParticleTypes.IMPACT, ImpactParticle.Provider::new);
        }
    }

    private static <T extends ParticleOptions> void registerParticleProvider(ParticleType<T> type, ParticleResources.SpriteParticleRegistration<T> provider) {
        Registry.register(BuiltInClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(type), ParticleResources.instantiateSpriteParticleRegistration(type, provider));
    }

    private void onEntityJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()) return;

        if (event.getEntity() instanceof ButterflyEntity butterfly)
            Minecraft.getInstance().getSoundManager().queueTickingSound(new ButterflySoundInstance(butterfly));

        if (event.getEntity() instanceof DragonflyEntity dragonfly)
            Minecraft.getInstance().getSoundManager().queueTickingSound(new DragonflySoundInstance(dragonfly));
    }
}

package it.hurts.shatterbyte.reanimal.neoforge.events;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalPotions;
import it.hurts.shatterbyte.reanimal.neoforge.network.SyncBallRecipePayload;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ReAnimal.MODID)
public class ReAnimalNeoForgeGameEvents {
    @SubscribeEvent
    public static void onRegisterBrewing(RegisterBrewingRecipesEvent event) {
        ReAnimalPotions.registerBrewing(event.getBuilder());
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        var server = event.getPlayerList().getServer();

        server.schedule(server.wrapRunnable(() -> {
            if (event.getRecipeTypesToSend().contains(RecipeType.CRAFTING))
                return;

            var recipe = server.getRecipeManager().byKey(SyncBallRecipePayload.BALL_RECIPE);
            var payload = new SyncBallRecipePayload(recipe.map(RecipeHolder::value));

            event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, payload));
        }));
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (HedgehogEntity.tryDropFromBlock(event.getEntity(), event.getHand(), event.getPos())) {
            event.setCanceled(true);
            event.setCancellationResult((event.getEntity().level().isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME));
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player)
            HedgehogEntity.dropFromHead(player);
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity().level().isClientSide())
            return;

        if (HedgehogEntity.tryBlockPhantomDamage(event.getEntity(), event.getSource().getEntity()))
            event.setCanceled(true);
    }
}

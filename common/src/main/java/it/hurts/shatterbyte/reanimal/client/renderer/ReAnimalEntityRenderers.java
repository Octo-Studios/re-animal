package it.hurts.shatterbyte.reanimal.client.renderer;

import it.hurts.shatterbyte.reanimal.client.renderer.ball.BallRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.butterfly.ButterflyRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.capybara.CapybaraRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.crocodile.CrocodileRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.dragonfly.DragonflyRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.giraffe.GiraffeRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.glow_stick.GlowStickRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.hedgehog.HedgehogRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.hippopotamus.HippopotamusRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.jellyfish.JellyfishRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.kiwi.KiwiRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.meerkat.MeerkatRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.ostrich.OstrichRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.penguin.PenguinRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.pigeon.PigeonDroppingRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.pigeon.PigeonRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.quill_arrow.QuillArrowRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.red_panda.RedPandaRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.sea_urchin.SeaUrchinRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.seal.SealRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.starfish.StarfishRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.toucan.ToucanRenderer;
import it.hurts.shatterbyte.reanimal.client.renderer.vulture.VultureRenderer;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class ReAnimalEntityRenderers {
    private ReAnimalEntityRenderers() {
    }

    public static void registerAll() {
        register(ReAnimalEntities.HEDGEHOG, HedgehogRenderer::new);
        register(ReAnimalEntities.OSTRICH, OstrichRenderer::new);
        register(ReAnimalEntities.KIWI, KiwiRenderer::new);
        register(ReAnimalEntities.PIGEON, PigeonRenderer::new);
        register(ReAnimalEntities.TOUCAN, ToucanRenderer::new);
        register(ReAnimalEntities.BUTTERFLY, ButterflyRenderer::new);
        register(ReAnimalEntities.CAPYBARA, CapybaraRenderer::new);
        register(ReAnimalEntities.RED_PANDA, RedPandaRenderer::new);
        register(ReAnimalEntities.MEERKAT, MeerkatRenderer::new);
        register(ReAnimalEntities.SEAL, SealRenderer::new);
        register(ReAnimalEntities.HIPPOPOTAMUS, HippopotamusRenderer::new);
        register(ReAnimalEntities.CROCODILE, CrocodileRenderer::new);
        register(ReAnimalEntities.GIRAFFE, GiraffeRenderer::new);
        register(ReAnimalEntities.DRAGONFLY, DragonflyRenderer::new);
        register(ReAnimalEntities.VULTURE, VultureRenderer::new);
        register(ReAnimalEntities.PENGUIN, PenguinRenderer::new);
        register(ReAnimalEntities.SEA_URCHIN, SeaUrchinRenderer::new);
        register(ReAnimalEntities.STARFISH, StarfishRenderer::new);
        register(ReAnimalEntities.JELLYFISH, JellyfishRenderer::new);

        register(ReAnimalEntities.KIWI_EGG, ThrownItemRenderer::new);
        register(ReAnimalEntities.PIGEON_EGG, ThrownItemRenderer::new);
        register(ReAnimalEntities.TOUCAN_EGG, ThrownItemRenderer::new);
        register(ReAnimalEntities.PIGEON_DROPPING, PigeonDroppingRenderer::new);
        register(ReAnimalEntities.VULTURE_EGG, ThrownItemRenderer::new);
        register(ReAnimalEntities.PENGUIN_EGG, ThrownItemRenderer::new);
        register(ReAnimalEntities.GLOW_STICK, GlowStickRenderer::new);
        register(ReAnimalEntities.BALL, BallRenderer::new);
        register(ReAnimalEntities.QUILL_ARROW, QuillArrowRenderer::new);
    }

    private static <T extends Entity> void register(EntityType<? extends T> entityType, EntityRendererProvider<T> renderer) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(entityType), renderer);
    }
}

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
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class ReAnimalEntityRenderers {
    private ReAnimalEntityRenderers() {
    }

    public static void registerAll(Registrar registrar) {
        registrar.register(ReAnimalEntities.HEDGEHOG, HedgehogRenderer::new);
        registrar.register(ReAnimalEntities.OSTRICH, OstrichRenderer::new);
        registrar.register(ReAnimalEntities.KIWI, KiwiRenderer::new);
        registrar.register(ReAnimalEntities.PIGEON, PigeonRenderer::new);
        registrar.register(ReAnimalEntities.TOUCAN, ToucanRenderer::new);
        registrar.register(ReAnimalEntities.BUTTERFLY, ButterflyRenderer::new);
        registrar.register(ReAnimalEntities.CAPYBARA, CapybaraRenderer::new);
        registrar.register(ReAnimalEntities.RED_PANDA, RedPandaRenderer::new);
        registrar.register(ReAnimalEntities.MEERKAT, MeerkatRenderer::new);
        registrar.register(ReAnimalEntities.SEAL, SealRenderer::new);
        registrar.register(ReAnimalEntities.HIPPOPOTAMUS, HippopotamusRenderer::new);
        registrar.register(ReAnimalEntities.CROCODILE, CrocodileRenderer::new);
        registrar.register(ReAnimalEntities.GIRAFFE, GiraffeRenderer::new);
        registrar.register(ReAnimalEntities.DRAGONFLY, DragonflyRenderer::new);
        registrar.register(ReAnimalEntities.VULTURE, VultureRenderer::new);
        registrar.register(ReAnimalEntities.PENGUIN, PenguinRenderer::new);
        registrar.register(ReAnimalEntities.SEA_URCHIN, SeaUrchinRenderer::new);
        registrar.register(ReAnimalEntities.STARFISH, StarfishRenderer::new);
        registrar.register(ReAnimalEntities.JELLYFISH, JellyfishRenderer::new);

        registrar.register(ReAnimalEntities.KIWI_EGG, ThrownItemRenderer::new);
        registrar.register(ReAnimalEntities.PIGEON_EGG, ThrownItemRenderer::new);
        registrar.register(ReAnimalEntities.TOUCAN_EGG, ThrownItemRenderer::new);
        registrar.register(ReAnimalEntities.PIGEON_DROPPING, PigeonDroppingRenderer::new);
        registrar.register(ReAnimalEntities.VULTURE_EGG, ThrownItemRenderer::new);
        registrar.register(ReAnimalEntities.PENGUIN_EGG, ThrownItemRenderer::new);
        registrar.register(ReAnimalEntities.GLOW_STICK, GlowStickRenderer::new);
        registrar.register(ReAnimalEntities.BALL, BallRenderer::new);
        registrar.register(ReAnimalEntities.QUILL_ARROW, QuillArrowRenderer::new);
    }

    @FunctionalInterface
    public interface Registrar {
        <T extends Entity> void register(EntityType<? extends T> entityType, EntityRendererProvider<T> renderer);
    }
}

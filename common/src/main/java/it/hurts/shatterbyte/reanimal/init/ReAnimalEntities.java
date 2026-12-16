package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.ball.BallEntity;
import it.hurts.shatterbyte.reanimal.common.entity.butterfly.ButterflyEntity;
import it.hurts.shatterbyte.reanimal.common.entity.capybara.CapybaraEntity;
import it.hurts.shatterbyte.reanimal.common.entity.crocodile.CrocodileEntity;
import it.hurts.shatterbyte.reanimal.common.entity.dragonfly.DragonflyEntity;
import it.hurts.shatterbyte.reanimal.common.entity.giraffe.GiraffeEntity;
import it.hurts.shatterbyte.reanimal.common.entity.glow_stick.GlowStickEntity;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.QuillArrowEntity;
import it.hurts.shatterbyte.reanimal.common.entity.hippopotamus.HippopotamusEntity;
import it.hurts.shatterbyte.reanimal.common.entity.jellyfish.JellyfishEntity;
import it.hurts.shatterbyte.reanimal.common.entity.kiwi.KiwiEggEntity;
import it.hurts.shatterbyte.reanimal.common.entity.kiwi.KiwiEntity;
import it.hurts.shatterbyte.reanimal.common.entity.meerkat.MeerkatEntity;
import it.hurts.shatterbyte.reanimal.common.entity.ostrich.OstrichEntity;
import it.hurts.shatterbyte.reanimal.common.entity.penguin.PenguinEggEntity;
import it.hurts.shatterbyte.reanimal.common.entity.penguin.PenguinEntity;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonDroppingEntity;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonEggEntity;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonEntity;
import it.hurts.shatterbyte.reanimal.common.entity.red_panda.RedPandaEntity;
import it.hurts.shatterbyte.reanimal.common.entity.sea_urchin.SeaUrchinEntity;
import it.hurts.shatterbyte.reanimal.common.entity.seal.SealEntity;
import it.hurts.shatterbyte.reanimal.common.entity.starfish.StarfishEntity;
import it.hurts.shatterbyte.reanimal.common.entity.toucan.ToucanEggEntity;
import it.hurts.shatterbyte.reanimal.common.entity.toucan.ToucanEntity;
import it.hurts.shatterbyte.reanimal.common.entity.vulture.VultureEggEntity;
import it.hurts.shatterbyte.reanimal.common.entity.vulture.VultureEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import java.util.function.BiConsumer;

public class ReAnimalEntities {
    public static EntityType<HedgehogEntity> HEDGEHOG;
    public static EntityType<OstrichEntity> OSTRICH;
    public static EntityType<KiwiEntity> KIWI;
    public static EntityType<PigeonEntity> PIGEON;
    public static EntityType<ToucanEntity> TOUCAN;
    public static EntityType<ButterflyEntity> BUTTERFLY;
    public static EntityType<CapybaraEntity> CAPYBARA;
    public static EntityType<RedPandaEntity> RED_PANDA;
    public static EntityType<MeerkatEntity> MEERKAT;
    public static EntityType<SealEntity> SEAL;
    public static EntityType<HippopotamusEntity> HIPPOPOTAMUS;
    public static EntityType<CrocodileEntity> CROCODILE;
    public static EntityType<GiraffeEntity> GIRAFFE;
    public static EntityType<DragonflyEntity> DRAGONFLY;
    public static EntityType<VultureEntity> VULTURE;
    public static EntityType<PenguinEntity> PENGUIN;
    public static EntityType<SeaUrchinEntity> SEA_URCHIN;
    public static EntityType<StarfishEntity> STARFISH;
    public static EntityType<JellyfishEntity> JELLYFISH;

    public static EntityType<KiwiEggEntity> KIWI_EGG;
    public static EntityType<PigeonEggEntity> PIGEON_EGG;
    public static EntityType<ToucanEggEntity> TOUCAN_EGG;
    public static EntityType<PigeonDroppingEntity> PIGEON_DROPPING;
    public static EntityType<VultureEggEntity> VULTURE_EGG;
    public static EntityType<PenguinEggEntity> PENGUIN_EGG;

    public static EntityType<GlowStickEntity> GLOW_STICK;
    public static EntityType<BallEntity> BALL;
    public static EntityType<QuillArrowEntity> QUILL_ARROW;

    public static void init(Factory types) {
        HEDGEHOG = types.register("hedgehog", HedgehogEntity::new, MobCategory.CREATURE, 0.6F, 0.5F);
        OSTRICH = types.register("ostrich", OstrichEntity::new, MobCategory.CREATURE, 1.25F, 2.75F);
        KIWI = types.register("kiwi", KiwiEntity::new, MobCategory.CREATURE, 0.5F, 0.6F);
        PIGEON = types.register("pigeon", PigeonEntity::new, MobCategory.CREATURE, 0.5F, 0.65F);
        TOUCAN = types.register("toucan", ToucanEntity::new, MobCategory.CREATURE, 0.5F, 0.9F);
        BUTTERFLY = types.register("butterfly", ButterflyEntity::new, MobCategory.CREATURE, 0.5F, 0.45F);
        CAPYBARA = types.register("capybara", CapybaraEntity::new, MobCategory.CREATURE, 1.1F, 1F);
        RED_PANDA = types.register("red_panda", RedPandaEntity::new, MobCategory.CREATURE, 0.8F, 0.65F);
        MEERKAT = types.register("meerkat", MeerkatEntity::new, MobCategory.CREATURE, 0.6F, 0.55F);
        SEAL = types.register("seal", SealEntity::new, MobCategory.CREATURE, 1.1F, 0.9F);
        HIPPOPOTAMUS = types.register("hippopotamus", HippopotamusEntity::new, MobCategory.CREATURE, 1.5F, 1.75F);
        CROCODILE = types.register("crocodile", CrocodileEntity::new, MobCategory.CREATURE, 1.5F, 0.6F);
        GIRAFFE = types.register("giraffe", GiraffeEntity::new, MobCategory.CREATURE, 1.75F, 6F);
        DRAGONFLY = types.register("dragonfly", DragonflyEntity::new, MobCategory.CREATURE, 0.5F, 0.45F);
        VULTURE = types.register("vulture", VultureEntity::new, MobCategory.CREATURE, 0.9F, 1.75F);
        PENGUIN = types.register("penguin", PenguinEntity::new, MobCategory.CREATURE, 0.6F, 1.2F);
        SEA_URCHIN = types.register("sea_urchin", SeaUrchinEntity::new, MobCategory.WATER_CREATURE, 0.5F, 0.65F);
        STARFISH = types.register("starfish", StarfishEntity::new, MobCategory.WATER_CREATURE, 0.75F, 0.35F);
        JELLYFISH = types.register("jellyfish", JellyfishEntity::new, MobCategory.WATER_CREATURE, 1F, 1F);

        KIWI_EGG = types.register("kiwi_egg", KiwiEggEntity::new, MobCategory.MISC, 0.25F, 0.25F, 4, 10);
        PIGEON_EGG = types.register("pigeon_egg", PigeonEggEntity::new, MobCategory.MISC, 0.25F, 0.25F, 4, 10);
        TOUCAN_EGG = types.register("toucan_egg", ToucanEggEntity::new, MobCategory.MISC, 0.25F, 0.25F, 4, 10);
        PIGEON_DROPPING = types.register("pigeon_dropping", PigeonDroppingEntity::new, MobCategory.MISC, 0.2F, 0.2F, 4, 10);
        VULTURE_EGG = types.register("vulture_egg", VultureEggEntity::new, MobCategory.MISC, 0.25F, 0.25F, 4, 10);
        PENGUIN_EGG = types.register("penguin_egg", PenguinEggEntity::new, MobCategory.MISC, 0.25F, 0.25F, 4, 10);

        GLOW_STICK = types.register("glow_stick", GlowStickEntity::new, MobCategory.MISC, GlowStickEntity.SIZE, GlowStickEntity.SIZE, ChunkMap.MAX_VIEW_DISTANCE, 10);
        BALL = types.register("ball", BallEntity::new, MobCategory.MISC, 0.5F, 0.5F, 8, 2);
        QUILL_ARROW = types.register("quill_arrow", QuillArrowEntity::new, MobCategory.MISC, 0.5F, 0.5F, 4, 20);
    }

    public static void registerAttributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier> register) {
        register.accept(HEDGEHOG, HedgehogEntity.createAttributes().build());
        register.accept(OSTRICH, OstrichEntity.createAttributes().build());
        register.accept(KIWI, KiwiEntity.createAttributes().build());
        register.accept(PIGEON, PigeonEntity.createAttributes().build());
        register.accept(TOUCAN, ToucanEntity.createAttributes().build());
        register.accept(BUTTERFLY, ButterflyEntity.createAttributes().build());
        register.accept(CAPYBARA, CapybaraEntity.createAttributes().build());
        register.accept(RED_PANDA, RedPandaEntity.createAttributes().build());
        register.accept(MEERKAT, MeerkatEntity.createAttributes().build());
        register.accept(SEAL, SealEntity.createAttributes().build());
        register.accept(HIPPOPOTAMUS, HippopotamusEntity.createAttributes().build());
        register.accept(CROCODILE, CrocodileEntity.createAttributes().build());
        register.accept(GIRAFFE, GiraffeEntity.createAttributes().build());
        register.accept(DRAGONFLY, DragonflyEntity.createAttributes().build());
        register.accept(VULTURE, VultureEntity.createAttributes().build());
        register.accept(PENGUIN, PenguinEntity.createAttributes().build());
        register.accept(SEA_URCHIN, SeaUrchinEntity.createAttributes().build());
        register.accept(STARFISH, StarfishEntity.createAttributes().build());
        register.accept(JELLYFISH, JellyfishEntity.createAttributes().build());
    }

    @FunctionalInterface
    public interface Factory {
        <T extends Entity> EntityType<T> create(ResourceLocation id, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, int range, int interval);

        default <T extends Entity> EntityType<T> register(String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height) {
            return this.register(name, factory, category, width, height, 5, 3);
        }

        default <T extends Entity> EntityType<T> register(String name, EntityType.EntityFactory<T> factory, MobCategory category, float width, float height, int range, int interval) {
            var id = new ResourceLocation(ReAnimal.MODID, name);

            return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, this.create(id, factory, category, width, height, range, interval));
        }
    }
}

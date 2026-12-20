package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.block.CrocodileEggBlock;
import it.hurts.shatterbyte.reanimal.common.block.GlowLightBlock;
import it.hurts.shatterbyte.reanimal.common.block.OstrichEggBlock;
import it.hurts.shatterbyte.reanimal.common.block.QuillPlatformBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import java.util.function.Function;

public class ReAnimalBlocks {
    public static QuillPlatformBlock QUILL_PLATFORM;
    public static GlowLightBlock GLOW_LIGHT;
    public static CrocodileEggBlock CROCODILE_EGG;
    public static OstrichEggBlock OSTRICH_EGG;

    public static void init() {
        QUILL_PLATFORM = register("quill_platform", props -> new QuillPlatformBlock(
                props
                        .strength(0.3F)
                        .sound(BlockSoundSets.WOOD)
                        .noCollision()
                        .noOcclusion()));

        GLOW_LIGHT = register("glow_light", props -> new GlowLightBlock(
                props
                        .replaceable()
                        .strength(0F)
                        .lightLevel(state -> state.getValue(GlowLightBlock.LEVEL))
                        .noCollision()
                        .noOcclusion()
                        .noLootTable()));

        CROCODILE_EGG = register("crocodile_egg", props -> new CrocodileEggBlock(
                props
                        .mapColor(MapColor.SAND)
                        .forceSolidOn()
                        .strength(0.5F)
                        .sound(BlockSoundSets.METAL)
                        .randomTicks()
                        .noOcclusion()
                        .pushReaction(PushReaction.POPPED)));

        OSTRICH_EGG = register("ostrich_egg", props -> new OstrichEggBlock(
                props
                        .mapColor(MapColor.SAND)
                        .strength(0.5F)
                        .sound(BlockSoundSets.METAL)
                        .randomTicks()
                        .noOcclusion()
                        .pushReaction(PushReaction.POPPED)));
    }

    private static <T extends Block> T register(String id, Function<BlockBehaviour.Properties, T> factory) {
        var key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ReAnimal.MODID, id));
        var block = factory.apply(BlockBehaviour.Properties.of().setId(key));

        Registry.register(BuiltInRegistries.BLOCK, key, block);

        return block;
    }
}

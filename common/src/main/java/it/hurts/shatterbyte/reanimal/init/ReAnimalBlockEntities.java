package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.blockentity.GlowLightBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ReAnimalBlockEntities {
    public static BlockEntityType<GlowLightBlockEntity> GLOW_LIGHT;

    public static void init() {
        GLOW_LIGHT = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "glow_light"), BlockEntityType.Builder.of(GlowLightBlockEntity::new, ReAnimalBlocks.GLOW_LIGHT).build(null));
    }
}

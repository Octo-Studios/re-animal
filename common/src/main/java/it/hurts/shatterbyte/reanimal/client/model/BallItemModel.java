package it.hurts.shatterbyte.reanimal.client.model;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.item.BallItem;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public class BallItemModel {
    private static final Map<CustomModelData, BakedModel> MODELS = new HashMap<>();

    private static Function<ResourceLocation, BakedModel> lookup;
    private static BakedModel base;

    public static void register(Consumer<ResourceLocation> register, Function<ResourceLocation, BakedModel> lookup) {
        BallItemModel.lookup = lookup;

        for (var color : DyeColor.values())
            for (var panel = 0; panel < 4; panel++)
                register.accept(location(color, panel));
    }

    private static ResourceLocation location(DyeColor color, int panel) {
        return ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "item/ball/" + color.getName() + "_" + panel);
    }

    public static BakedModel resolve(BakedModel original, ItemStack stack) {
        if (base != original) {
            base = original;

            MODELS.clear();
        }

        return MODELS.computeIfAbsent(stack.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, BallItem.DEFAULT_MODEL_DATA), data -> {
            var quads = new ArrayList<BakedQuad>();
            var random = RandomSource.create(42L);

            for (var panel = 0; panel < 4; panel++) {
                var model = lookup.apply(location(BallItem.getColor(stack, panel), panel));

                quads.addAll(model.getQuads(null, null, random));
            }

            var culled = new EnumMap<Direction, List<BakedQuad>>(Direction.class);

            for (var direction : Direction.values())
                culled.put(direction, List.of());

            return new SimpleBakedModel(quads, culled, original.useAmbientOcclusion(), original.usesBlockLight(), original.isGui3d(), original.getParticleIcon(), original.getTransforms(), ItemOverrides.EMPTY);
        });
    }
}

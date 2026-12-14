package it.hurts.shatterbyte.reanimal.common.recipe;

import com.mojang.serialization.MapCodec;
import it.hurts.shatterbyte.reanimal.common.item.BallItem;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;

public final class BallRecipe extends ShapedRecipe {
    public static final RecipeSerializer<BallRecipe> SERIALIZER = new Serializer();

    public static final List<Integer> DYE_SLOTS = List.of(0, 2, 8, 6);

    private final ShapedRecipePattern pattern;

    private BallRecipe(ShapedRecipePattern pattern) {
        super("", CraftingBookCategory.MISC, pattern, new ItemStack(ReAnimalItems.BALL));

        this.pattern = pattern;
    }

    public static DyeColor getDye(ItemStack stack) {
        return stack.getItem() instanceof DyeItem dye ? dye.getDyeColor() : null;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.width() != this.pattern.width() || input.height() != this.pattern.height() || input.size() != 9)
            return false;

        for (var slot = 0; slot < input.size(); slot++) {
            var ingredient = this.pattern.ingredients().get(slot);
            var stack = input.getItem(slot);

            if (DYE_SLOTS.contains(slot)) {
                var color = getDye(stack);

                if (color == null || ingredient.isEmpty())
                    return false;

                if (!ingredient.test(stack) && Arrays.stream(ingredient.getItems()).noneMatch(item -> getDye(item) == color))
                    return false;
            } else if (!ingredient.test(stack))
                return false;
        }

        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return createBall(DYE_SLOTS.stream().map(slot -> getDye(input.getItem(slot))).toList());
    }

    public static ItemStack createBall(List<DyeColor> colors) {
        var ball = new ItemStack(ReAnimalItems.BALL);

        ball.set(DataComponents.CUSTOM_MODEL_DATA, BallItem.modelData(colors));

        return ball;
    }

    @Override
    public RecipeSerializer<BallRecipe> getSerializer() {
        return SERIALIZER;
    }

    private static class Serializer implements RecipeSerializer<BallRecipe> {
        private static final MapCodec<BallRecipe> CODEC = ShapedRecipePattern.MAP_CODEC.xmap(BallRecipe::new, recipe -> recipe.pattern);
        private static final StreamCodec<RegistryFriendlyByteBuf, BallRecipe> STREAM_CODEC = ShapedRecipePattern.STREAM_CODEC.map(BallRecipe::new, recipe -> recipe.pattern);

        @Override
        public MapCodec<BallRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BallRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}

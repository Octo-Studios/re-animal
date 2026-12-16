package it.hurts.shatterbyte.reanimal.common.recipe;

import com.google.gson.JsonObject;
import it.hurts.shatterbyte.reanimal.common.item.BallItem;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;

public final class BallRecipe extends ShapedRecipe {
    public static final RecipeSerializer<ShapedRecipe> SERIALIZER = new Serializer();

    public static final List<Integer> DYE_SLOTS = List.of(0, 2, 8, 6);

    private BallRecipe(ShapedRecipe recipe) {
        super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getWidth(), recipe.getHeight(), recipe.getIngredients(), recipe.getResultItem(RegistryAccess.EMPTY), recipe.showNotification());
    }

    public static DyeColor getDye(ItemStack stack) {
        return stack.getItem() instanceof DyeItem dye ? dye.getDyeColor() : null;
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        if (input.getWidth() != this.getWidth() || input.getHeight() != this.getHeight() || input.getContainerSize() != 9)
            return false;

        for (var slot = 0; slot < input.getContainerSize(); slot++) {
            var ingredient = this.getIngredients().get(slot);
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
    public ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        return createBall(DYE_SLOTS.stream().map(slot -> getDye(input.getItem(slot))).toList());
    }

    public static ItemStack createBall(List<DyeColor> colors) {
        var ball = new ItemStack(ReAnimalItems.BALL);

        BallItem.setColors(ball, colors);

        return ball;
    }

    @Override
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        return SERIALIZER;
    }

    private static class Serializer extends ShapedRecipe.Serializer {
        @Override
        public BallRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new BallRecipe(super.fromJson(id, json));
        }

        @Override
        public BallRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            return new BallRecipe(super.fromNetwork(id, buffer));
        }
    }
}

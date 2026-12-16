package it.hurts.shatterbyte.reanimal.client.compat;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.recipe.BallRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.List;

public final class BallRecipeDisplays {
    private BallRecipeDisplays() {
    }

    public static List<ShapedRecipe> createRecipes() {
        var recipes = new ArrayList<ShapedRecipe>();

        for (var color : DyeColor.values())
            recipes.add(createRecipe(color.getName(), List.of(color, color, color, color)));

        recipes.add(createRecipe("multicolor", List.of(DyeColor.RED, DyeColor.WHITE, DyeColor.YELLOW, DyeColor.BLUE)));

        return recipes;
    }

    private static ShapedRecipe createRecipe(String name, List<DyeColor> colors) {
        var ingredients = NonNullList.withSize(9, Ingredient.of(Items.LEATHER));

        ingredients.set(4, Ingredient.EMPTY);

        for (var panel = 0; panel < BallRecipe.DYE_SLOTS.size(); panel++)
            ingredients.set(BallRecipe.DYE_SLOTS.get(panel), Ingredient.of(DyeItem.byColor(colors.get(panel))));

        return new ShapedRecipe(new ResourceLocation(ReAnimal.MODID, "ball/" + name), "ball", CraftingBookCategory.MISC, 3, 3, ingredients, BallRecipe.createBall(colors), false);
    }
}

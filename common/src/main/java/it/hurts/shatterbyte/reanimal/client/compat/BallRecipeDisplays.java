package it.hurts.shatterbyte.reanimal.client.compat;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.recipe.BallRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class BallRecipeDisplays {
    private BallRecipeDisplays() {
    }

    public static List<RecipeHolder<ShapedRecipe>> createRecipes() {
        var recipes = new ArrayList<RecipeHolder<ShapedRecipe>>();

        for (var color : DyeColor.values())
            recipes.add(createRecipe(color.getName(), List.of(color, color, color, color)));

        recipes.add(createRecipe("multicolor", List.of(DyeColor.RED, DyeColor.WHITE, DyeColor.YELLOW, DyeColor.BLUE)));

        return recipes;
    }

    public static CraftingInput createInput(List<DyeColor> colors) {
        var items = new ArrayList<>(Collections.nCopies(9, new ItemStack(Items.LEATHER)));

        items.set(4, ItemStack.EMPTY);

        for (var panel = 0; panel < BallRecipe.DYE_SLOTS.size(); panel++) {
            var dye = Identifier.withDefaultNamespace(colors.get(panel).getName() + "_dye");

            items.set(BallRecipe.DYE_SLOTS.get(panel), new ItemStack(BuiltInRegistries.ITEM.getValue(dye)));
        }

        return CraftingInput.of(3, 3, items);
    }

    private static RecipeHolder<ShapedRecipe> createRecipe(String name, List<DyeColor> colors) {
        var input = createInput(colors);
        var ingredients = input.items().stream()
                .map(stack -> stack.isEmpty() ? Optional.<Ingredient>empty() : Optional.of(Ingredient.of(stack.getItem())))
                .toList();
        var recipe = new ShapedRecipe(new Recipe.CommonInfo(false), new CraftingRecipe.CraftingBookInfo(CraftingBookCategory.MISC, "ball"),
                new ShapedRecipePattern(3, 3, ingredients, Optional.empty()), ItemStackTemplate.fromNonEmptyStack(new BallRecipe().assemble(input)));

        return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, Identifier.fromNamespaceAndPath(ReAnimal.MODID, "ball/" + name)), recipe);
    }
}

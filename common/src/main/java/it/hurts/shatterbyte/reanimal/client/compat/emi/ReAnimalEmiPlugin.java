package it.hurts.shatterbyte.reanimal.client.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import it.hurts.shatterbyte.reanimal.common.recipe.BallRecipe;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.Arrays;

@EmiEntrypoint
public class ReAnimalEmiPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        for (var craftingRecipe : registry.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            if (!(craftingRecipe instanceof BallRecipe recipe))
                continue;

            registry.removeRecipes(existing -> !(existing instanceof BallEmiRecipe) && recipe.getId().equals(existing.getId()));

            var ingredients = recipe.getIngredients();

            if (ingredients.size() != 9 || recipe.isIncomplete())
                continue;

            var inputs = new ArrayList<EmiIngredient>();

            for (var slot = 0; slot < ingredients.size(); slot++) {
                var ingredient = ingredients.get(slot);

                if (!BallRecipe.DYE_SLOTS.contains(slot)) {
                    inputs.add(EmiIngredient.of(ingredient));

                    continue;
                }

                inputs.add(EmiIngredient.of(Arrays.stream(ingredient.getItems())
                        .filter(stack -> BallRecipe.getDye(stack) != null)
                        .map(EmiStack::of).toList()));
            }

            if (BallRecipe.DYE_SLOTS.stream().noneMatch(slot -> inputs.get(slot).isEmpty()))
                registry.addRecipe(new BallEmiRecipe(recipe.getId(), inputs));
        }
    }
}

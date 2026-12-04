package it.hurts.shatterbyte.reanimal.neoforge.compat;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.neoforge.ReAnimalNeoForgeClient;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import mezz.jei.api.registration.IAdvancedRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

import java.util.List;

@JeiPlugin
public class SyncedBallRecipePlugin implements IModPlugin, ISimpleRecipeManagerPlugin<RecipeHolder<CraftingRecipe>> {
    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(ReAnimal.MODID, "synced_ball_recipe");
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        registration.addSimpleRecipeManagerPlugin(RecipeTypes.CRAFTING, this);
    }

    @Override
    public boolean isHandledInput(ITypedIngredient<?> ingredient) {
        return !this.getRecipesForInput(ingredient).isEmpty();
    }

    @Override
    public boolean isHandledOutput(ITypedIngredient<?> ingredient) {
        return !this.getRecipesForOutput(ingredient).isEmpty();
    }

    @Override
    public List<RecipeHolder<CraftingRecipe>> getRecipesForInput(ITypedIngredient<?> ingredient) {
        var stack = ingredient.getItemStack().orElse(null);

        if (stack == null)
            return List.of();

        return this.getAllRecipes().stream().filter(holder -> holder.value().placementInfo().ingredients().stream()
                .anyMatch(input -> input.test(stack))).toList();
    }

    @Override
    public List<RecipeHolder<CraftingRecipe>> getRecipesForOutput(ITypedIngredient<?> ingredient) {
        var stack = ingredient.getItemStack().orElse(null);

        if (stack == null)
            return List.of();

        return this.getAllRecipes().stream().filter(holder -> holder.value().display().stream()
                .flatMap(display -> display.result().resolveForStacks(SlotDisplayContext.fromLevel(Minecraft.getInstance().level)).stream())
                .anyMatch(output -> output.is(stack.getItem()))).toList();
    }

    @Override
    public List<RecipeHolder<CraftingRecipe>> getAllRecipes() {
        return ReAnimalNeoForgeClient.getSyncedBallRecipes();
    }
}

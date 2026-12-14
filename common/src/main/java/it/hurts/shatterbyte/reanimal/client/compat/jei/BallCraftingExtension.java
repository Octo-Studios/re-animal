package it.hurts.shatterbyte.reanimal.client.compat.jei;

import it.hurts.shatterbyte.reanimal.common.item.BallItem;
import it.hurts.shatterbyte.reanimal.common.recipe.BallRecipe;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

public class BallCraftingExtension implements ICraftingCategoryExtension<BallRecipe> {
    @Override
    public int getWidth(RecipeHolder<BallRecipe> recipe) {
        return 3;
    }

    @Override
    public int getHeight(RecipeHolder<BallRecipe> recipe) {
        return 3;
    }

    @Override
    public void setRecipe(RecipeHolder<BallRecipe> recipe, IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
        var inputs = recipe.value().getIngredients().stream()
                .map(slot -> Arrays.asList(slot.getItems()))
                .toList();

        var focusedColors = focuses.getItemStackFocuses(RecipeIngredientRole.OUTPUT)
                .map(focus -> focus.getTypedValue().getIngredient())
                .filter(stack -> stack.is(ReAnimalItems.BALL))
                .filter(stack -> !stack.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, BallItem.DEFAULT_MODEL_DATA).equals(BallItem.DEFAULT_MODEL_DATA))
                .map(stack -> IntStream.range(0, 4).mapToObj(panel -> BallItem.getColor(stack, panel)).toList())
                .findFirst();

        craftingGridHelper.createAndSetInputs(builder, focusedColors.map(colors -> inputsForColors(inputs, colors)).orElse(inputs), 3, 3);
        craftingGridHelper.createAndSetOutputs(builder, List.of(new ItemStack(ReAnimalItems.BALL)));
    }

    private static List<List<ItemStack>> inputsForColors(List<List<ItemStack>> inputs, List<DyeColor> colors) {
        var exactInputs = new ArrayList<>(inputs);

        for (var panel = 0; panel < colors.size(); panel++) {
            var slot = BallRecipe.DYE_SLOTS.get(panel);
            var color = colors.get(panel);

            var dyes = inputs.get(slot).stream().filter(stack -> BallRecipe.getDye(stack) == color).toList();

            if (dyes.isEmpty())
                return inputs;

            exactInputs.set(slot, dyes);
        }

        return exactInputs;
    }

    @Override
    public void onDisplayedIngredientsUpdate(RecipeHolder<BallRecipe> recipe, List<IRecipeSlotDrawable> slots, IFocusGroup focuses) {
        var random = ThreadLocalRandom.current();
        var monochrome = random.nextBoolean();

        var preferredColor = focuses.getItemStackFocuses(RecipeIngredientRole.INPUT)
                .map(focus -> BallRecipe.getDye(focus.getTypedValue().getIngredient()))
                .filter(Objects::nonNull)
                .findFirst();

        var colors = new ArrayList<DyeColor>();

        for (var slot : BallRecipe.DYE_SLOTS) {
            var dyes = slots.get(slot).getItemStacks().filter(stack -> BallRecipe.getDye(stack) != null).toList();

            if (dyes.isEmpty())
                return;

            var dye = preferredColor.flatMap(color -> dyes.stream().filter(stack -> BallRecipe.getDye(stack) == color).findFirst())
                    .orElseGet(() -> dyes.get(random.nextInt(dyes.size())));

            colors.add(BallRecipe.getDye(dye));

            preferredColor = monochrome ? Optional.of(colors.getFirst()) : Optional.empty();

            slots.get(slot).createDisplayOverrides().addItemStack(dye);
        }

        slots.getLast().createDisplayOverrides().addItemStack(BallRecipe.createBall(colors));
    }
}

package it.hurts.shatterbyte.reanimal.client.compat.jei;

import it.hurts.shatterbyte.reanimal.client.compat.BallRecipeDisplays;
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
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

public class BallCraftingExtension implements ICraftingCategoryExtension<BallRecipe> {
    private final List<List<ItemStack>> inputs;
    private final List<ItemStack> outputs;

    public BallCraftingExtension() {
        var variants = BallRecipeDisplays.createRecipes().stream().map(RecipeHolder::value).toList();

        this.inputs = IntStream.range(0, 9)
                .mapToObj(slot -> variants.stream()
                        .flatMap(recipe -> recipe.getIngredients().get(slot).stream().flatMap(Ingredient::items))
                        .distinct()
                        .map(ItemStack::new)
                        .toList())
                .toList();
        this.outputs = variants.stream().map(recipe -> recipe.assemble(CraftingInput.EMPTY)).toList();
    }

    @Override
    public List<SlotDisplay> getIngredients(RecipeHolder<BallRecipe> recipe) {
        return this.inputs.stream().<SlotDisplay>map(stacks -> new SlotDisplay.Composite(stacks.stream()
                        .<SlotDisplay>map(stack -> new SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate.fromNonEmptyStack(stack)))
                        .toList()))
                .toList();
    }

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
        var focusedInput = focuses.getItemStackFocuses(RecipeIngredientRole.OUTPUT)
                .map(focus -> focus.getTypedValue().getIngredient())
                .filter(stack -> stack.is(ReAnimalItems.BALL))
                .map(stack -> stack.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, CustomModelData.EMPTY).strings())
                .map(names -> names.stream().map(name -> DyeColor.byName(name, null)).toList())
                .filter(colors -> colors.size() == 4 && colors.stream().allMatch(Objects::nonNull))
                .map(BallRecipeDisplays::createInput)
                .findFirst();

        if (focusedInput.isPresent()) {
            var input = focusedInput.get();
            var ingredients = input.items().stream().map(stack -> stack.isEmpty() ? List.<ItemStack>of() : List.of(stack)).toList();

            craftingGridHelper.createAndSetInputs(builder, ingredients, 3, 3);
            craftingGridHelper.createAndSetOutputs(builder, List.of(recipe.value().assemble(input)));

            return;
        }

        craftingGridHelper.createAndSetInputs(builder, this.inputs, 3, 3);
        craftingGridHelper.createAndSetOutputs(builder, this.outputs);
    }

    @Override
    public void onDisplayedIngredientsUpdate(RecipeHolder<BallRecipe> recipe, List<IRecipeSlotDrawable> slots, IFocusGroup focuses) {
        if (slots.getLast().getAllIngredientsList().size() == 1)
            return;

        var random = ThreadLocalRandom.current();
        var firstColor = focuses.getItemStackFocuses(RecipeIngredientRole.INPUT)
                .map(focus -> focus.getTypedValue().getIngredient().get(DataComponents.DYE))
                .filter(Objects::nonNull)
                .findFirst()
                .orElseGet(() -> DyeColor.VALUES.get(random.nextInt(DyeColor.VALUES.size())));

        var palette = random.nextBoolean() ? List.of(firstColor) : DyeColor.VALUES;
        var colors = new ArrayList<DyeColor>();

        colors.add(firstColor);

        while (colors.size() < 4)
            colors.add(palette.get(random.nextInt(palette.size())));

        var input = BallRecipeDisplays.createInput(colors);

        for (var slot : BallRecipe.DYE_SLOTS)
            slots.get(slot).createDisplayOverrides().add(input.getItem(slot));

        slots.getLast().createDisplayOverrides().add(recipe.value().assemble(input));
    }
}

package it.hurts.shatterbyte.reanimal.common.recipe;

import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public final class BallRecipe extends NormalCraftingRecipe {
    public static final RecipeSerializer<BallRecipe> SERIALIZER = new RecipeSerializer<>(
            ShapedRecipePattern.MAP_CODEC.xmap(BallRecipe::new, recipe -> recipe.pattern),
            ShapedRecipePattern.STREAM_CODEC.map(BallRecipe::new, recipe -> recipe.pattern));

    public static final List<Integer> DYE_SLOTS = List.of(0, 2, 8, 6);

    private final ShapedRecipePattern pattern;

    private BallRecipe(ShapedRecipePattern pattern) {
        super(new CommonInfo(true), new CraftingBookInfo(CraftingBookCategory.MISC, ""));

        this.pattern = pattern;
    }

    public List<Optional<Ingredient>> getIngredients() {
        return this.pattern.ingredients();
    }

    @Override
    protected PlacementInfo createPlacementInfo() {
        return PlacementInfo.createFromOptionals(this.pattern.ingredients());
    }

    @Override
    public List<RecipeDisplay> display() {
        var ingredients = this.pattern.ingredients().stream().map(Ingredient::optionalIngredientToDisplay).toList();

        return List.of(new ShapedCraftingRecipeDisplay(this.pattern.width(), this.pattern.height(), ingredients,
                new SlotDisplay.ItemSlotDisplay(ReAnimalItems.BALL), new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)));
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.width() != this.pattern.width() || input.height() != this.pattern.height() || input.size() != 9)
            return false;

        for (var slot = 0; slot < input.size(); slot++) {
            var ingredient = this.pattern.ingredients().get(slot);
            var stack = input.getItem(slot);

            if (DYE_SLOTS.contains(slot)) {
                var color = stack.get(DataComponents.DYE);

                if (color == null || ingredient.isEmpty())
                    return false;

                if (!ingredient.get().test(stack) && ingredient.get().items().noneMatch(item -> item.components().get(DataComponents.DYE) == color))
                    return false;
            } else if (!Ingredient.testOptionalIngredient(ingredient, stack))
                return false;
        }

        return true;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return createBall(DYE_SLOTS.stream().map(slot -> input.getItem(slot).get(DataComponents.DYE)).toList());
    }

    public static ItemStack createBall(List<DyeColor> colors) {
        var ball = new ItemStack(ReAnimalItems.BALL);

        ball.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), colors.stream().map(DyeColor::getName).toList(), List.of()));

        return ball;
    }

    @Override
    public RecipeSerializer<BallRecipe> getSerializer() {
        return SERIALIZER;
    }
}

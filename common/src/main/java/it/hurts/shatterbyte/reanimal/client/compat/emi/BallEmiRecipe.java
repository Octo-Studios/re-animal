package it.hurts.shatterbyte.reanimal.client.compat.emi;

import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.recipe.EmiCraftingRecipe;
import dev.emi.emi.api.recipe.EmiPatternCraftingRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.GeneratedSlotWidget;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import it.hurts.shatterbyte.reanimal.common.item.BallItem;
import it.hurts.shatterbyte.reanimal.common.recipe.BallRecipe;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

class BallEmiRecipe extends EmiPatternCraftingRecipe {
    BallEmiRecipe(ResourceLocation id, List<EmiIngredient> inputs) {
        super(inputs, EmiStack.of(ReAnimalItems.BALL), id, false);
    }

    @Override
    public boolean supportsRecipeTree() {
        return true;
    }

    @Override
    public SlotWidget getInputWidget(int slot, int x, int y) {
        var panel = BallRecipe.DYE_SLOTS.indexOf(slot);

        if (panel < 0)
            return new SlotWidget(this.input.get(slot), x, y);

        return new GeneratedSlotWidget(random -> this.getDyes(random).get(panel), this.unique, x, y);
    }

    @Override
    public SlotWidget getOutputWidget(int x, int y) {
        return new GeneratedSlotWidget(random -> {
            var colors = this.getDyes(random).stream().map(dye -> BallRecipe.getDye(dye.getItemStack())).toList();

            return EmiStack.of(BallRecipe.createBall(colors));
        }, this.unique, x, y);
    }

    private List<EmiStack> getDyes(Random random) {
        var monochrome = random.nextBoolean();

        var dyes = new ArrayList<EmiStack>();

        for (var slot : BallRecipe.DYE_SLOTS) {
            var choices = this.input.get(slot).getEmiStacks();

            var dye = monochrome && !dyes.isEmpty() && choices.contains(dyes.getFirst())
                    ? dyes.getFirst() : choices.get(random.nextInt(choices.size()));

            dyes.add(dye);
        }

        return dyes;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        super.addWidgets(widgets);

        var inventory = Minecraft.getInstance().player.getInventory();

        var balls = new ArrayList<EmiStack>();
        var colors = new HashSet<CustomModelData>();

        for (var slot = 0; slot < inventory.getContainerSize(); slot++) {
            var stack = inventory.getItem(slot);

            if (stack.is(ReAnimalItems.BALL) && colors.add(stack.getOrDefault(DataComponents.CUSTOM_MODEL_DATA, BallItem.DEFAULT_MODEL_DATA)))
                balls.add(EmiStack.of(stack, 1));
        }

        if (balls.isEmpty())
            return;

        var selector = widgets.add(new SlotWidget(balls.getFirst(), 62, 36) {
            private int index;

            @Override
            public EmiStack getStack() {
                return balls.get(this.index);
            }

            @Override
            public boolean mouseClicked(int mouseX, int mouseY, int button) {
                if (button == 0) {
                    displayColors(this.getStack().getItemStack());

                    return true;
                }

                if (button == 1 && balls.size() > 1) {
                    this.index = (this.index + 1) % balls.size();

                    return true;
                }

                return super.mouseClicked(mouseX, mouseY, button);
            }
        });

        selector.appendTooltip(Component.translatable("emi.reanimal.ball.copy"));

        if (balls.size() > 1)
            selector.appendTooltip(Component.translatable("emi.reanimal.ball.next"));
    }

    private void displayColors(ItemStack ball) {
        var inputs = new ArrayList<>(this.input);
        var colors = new ArrayList<DyeColor>();

        for (var panel = 0; panel < BallRecipe.DYE_SLOTS.size(); panel++) {
            var slot = BallRecipe.DYE_SLOTS.get(panel);
            var color = BallItem.getColor(ball, panel);

            var dyes = inputs.get(slot).getEmiStacks().stream().filter(dye -> BallRecipe.getDye(dye.getItemStack()) == color).toList();

            if (dyes.isEmpty())
                return;

            inputs.set(slot, EmiIngredient.of(dyes));

            colors.add(color);
        }

        EmiApi.displayRecipe(new EmiCraftingRecipe(inputs, EmiStack.of(BallRecipe.createBall(colors)), null, false));
    }
}

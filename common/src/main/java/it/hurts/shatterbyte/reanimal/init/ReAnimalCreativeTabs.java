package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;

import java.util.List;

public class ReAnimalCreativeTabs {
    public static CreativeModeTab REANIMAL_TAB;

    public static void init() {
        REANIMAL_TAB = Registry.register(
                BuiltInRegistries.CREATIVE_MODE_TAB,
                new ResourceLocation(ReAnimal.MODID, ReAnimal.MODID),
                CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                        .title(Component.translatable("itemGroup." + ReAnimal.MODID))
                        .icon(() -> ReAnimalItems.BUTTERFLY_SPAWN_EGG.getDefaultInstance())
                        .displayItems((params, output) -> {
                            output.acceptAll(ReAnimalItems.ALL_ITEMS.stream()
                                    .map(item -> item.getDefaultInstance())
                                    .toList());

                            var potionForms = List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION, Items.TIPPED_ARROW);
                            var potions = List.of(
                                    ReAnimalPotions.CRAMPS, ReAnimalPotions.LONG_CRAMPS, ReAnimalPotions.STRONG_CRAMPS,
                                    ReAnimalPotions.GLOWING, ReAnimalPotions.LONG_GLOWING,
                                    ReAnimalPotions.QUILL, ReAnimalPotions.LONG_QUILL, ReAnimalPotions.STRONG_QUILL
                            );

                            for (var form : potionForms)
                                for (var potion : potions)
                                    output.accept(PotionUtils.setPotion(new ItemStack(form), potion));
                        })
                        .build()
        );
    }
}

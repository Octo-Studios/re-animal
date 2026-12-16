package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.Potions;

public class ReAnimalPotions {
    public static Potion QUILL;
    public static Potion LONG_QUILL;
    public static Potion STRONG_QUILL;

    public static Potion CRAMPS;
    public static Potion LONG_CRAMPS;
    public static Potion STRONG_CRAMPS;

    public static Potion GLOWING;
    public static Potion LONG_GLOWING;

    public static void init() {
        QUILL = register("quill", new Potion("quill", new MobEffectInstance(ReAnimalMobEffects.QUILL, 20 * 180)));
        LONG_QUILL = register("long_quill", new Potion("long_quill", new MobEffectInstance(ReAnimalMobEffects.QUILL, 20 * 480)));
        STRONG_QUILL = register("strong_quill", new Potion("strong_quill", new MobEffectInstance(ReAnimalMobEffects.QUILL, 20 * 90, 1)));

        CRAMPS = register("cramps", new Potion("cramps", new MobEffectInstance(ReAnimalMobEffects.CRAMPS, 20 * 45)));
        LONG_CRAMPS = register("long_cramps", new Potion("long_cramps", new MobEffectInstance(ReAnimalMobEffects.CRAMPS, 20 * 90)));
        STRONG_CRAMPS = register("strong_cramps", new Potion("strong_cramps", new MobEffectInstance(ReAnimalMobEffects.CRAMPS, 432, 1)));

        GLOWING = register("glowing", new Potion("glowing", new MobEffectInstance(MobEffects.GLOWING, 20 * 180)));
        LONG_GLOWING = register("long_glowing", new Potion("long_glowing", new MobEffectInstance(MobEffects.GLOWING, 20 * 480)));
    }

    public static void registerBrewing() {
        PotionBrewing.addMix(Potions.AWKWARD, ReAnimalItems.QUILL, QUILL);
        PotionBrewing.addMix(QUILL, Items.REDSTONE, LONG_QUILL);
        PotionBrewing.addMix(QUILL, Items.GLOWSTONE_DUST, STRONG_QUILL);

        PotionBrewing.addMix(Potions.AWKWARD, ReAnimalItems.SEA_URCHIN_CAVIAR, CRAMPS);
        PotionBrewing.addMix(CRAMPS, Items.REDSTONE, LONG_CRAMPS);
        PotionBrewing.addMix(CRAMPS, Items.GLOWSTONE_DUST, STRONG_CRAMPS);

        PotionBrewing.addMix(Potions.AWKWARD, ReAnimalItems.JELLYFISH_JELLY, GLOWING);
        PotionBrewing.addMix(GLOWING, Items.REDSTONE, LONG_GLOWING);
    }

    private static Potion register(String id, Potion potion) {
        return Registry.register(BuiltInRegistries.POTION, new ResourceLocation(ReAnimal.MODID, id), potion);
    }
}

package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import net.minecraft.core.Holder;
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
    public static Holder<Potion> QUILL;
    public static Holder<Potion> LONG_QUILL;
    public static Holder<Potion> STRONG_QUILL;

    public static Holder<Potion> CRAMPS;
    public static Holder<Potion> LONG_CRAMPS;
    public static Holder<Potion> STRONG_CRAMPS;

    public static Holder<Potion> GLOWING;
    public static Holder<Potion> LONG_GLOWING;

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

    public static void registerBrewing(PotionBrewing.Builder builder) {
        builder.addMix(Potions.AWKWARD, ReAnimalItems.QUILL, QUILL);
        builder.addMix(QUILL, Items.REDSTONE, LONG_QUILL);
        builder.addMix(QUILL, Items.GLOWSTONE_DUST, STRONG_QUILL);

        builder.addMix(Potions.AWKWARD, ReAnimalItems.SEA_URCHIN_CAVIAR, CRAMPS);
        builder.addMix(CRAMPS, Items.REDSTONE, LONG_CRAMPS);
        builder.addMix(CRAMPS, Items.GLOWSTONE_DUST, STRONG_CRAMPS);

        builder.addMix(Potions.AWKWARD, ReAnimalItems.JELLYFISH_JELLY, GLOWING);
        builder.addMix(GLOWING, Items.REDSTONE, LONG_GLOWING);
    }

    private static Holder<Potion> register(String id, Potion potion) {
        return Registry.registerForHolder(BuiltInRegistries.POTION, ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, id), potion);
    }
}

package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.effect.CrampsMobEffect;
import it.hurts.shatterbyte.reanimal.common.effect.QuillMobEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class ReAnimalMobEffects {
    public static Holder<MobEffect> QUILL;
    public static Holder<MobEffect> CRAMPS;

    public static void init() {
        QUILL = register("quill", new QuillMobEffect());
        CRAMPS = register("cramps", new CrampsMobEffect());
    }

    public static void registerSwimSpeedModifier(Holder<Attribute> swimSpeed) {
        CRAMPS.value().addAttributeModifier(swimSpeed, ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "cramps_swim_speed"), -0.2D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static Holder<MobEffect> register(String id, MobEffect effect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, id), effect);
    }
}

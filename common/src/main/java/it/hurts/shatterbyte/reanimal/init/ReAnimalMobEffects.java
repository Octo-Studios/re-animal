package it.hurts.shatterbyte.reanimal.init;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.effect.CrampsMobEffect;
import it.hurts.shatterbyte.reanimal.common.effect.QuillMobEffect;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class ReAnimalMobEffects {
    public static MobEffect QUILL;
    public static MobEffect CRAMPS;

    public static void init() {
        QUILL = register("quill", new QuillMobEffect());
        CRAMPS = register("cramps", new CrampsMobEffect());
    }

    public static void registerSwimSpeedModifier(Attribute swimSpeed) {
        CRAMPS.addAttributeModifier(swimSpeed, "488631d0-9d22-4ed9-9639-2eb9d39af4ca", -0.2D, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    private static MobEffect register(String id, MobEffect effect) {
        return Registry.register(BuiltInRegistries.MOB_EFFECT, new ResourceLocation(ReAnimal.MODID, id), effect);
    }
}

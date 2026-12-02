package it.hurts.shatterbyte.reanimal.client.light;

import it.hurts.shatterbyte.reanimal.common.entity.jellyfish.JellyfishEntity;
import it.hurts.shatterbyte.reanimal.common.item.GlowStickItem;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import net.minecraft.util.ARGB;

import java.util.IdentityHashMap;
import java.util.Map;

public final class GlowColors {
    private static final int FALLBACK = 0xF2F7FF;

    private static final int[] JELLYFISH_COLORS = {0xEEEEDC, 0x71D5E1, 0xE07664, 0x79E56D, 0xEB7FC3};
    private static final int[] JELLYFISH_PULSE_COLORS = {0xA5DDEB, 0xA195EF, 0xF2C276, 0xA5F0BF, 0xAD9EEB};

    private static Map<GlowStickItem, Integer> table;

    private GlowColors() {
    }

    public static int of(GlowStickItem item) {
        if (table == null)
            table = build();

        return table.getOrDefault(item.getBase(), FALLBACK);
    }

    public static int of(JellyfishEntity entity, float partialTick) {
        return ARGB.srgbLerp(entity.getGlowPulse(partialTick),
                JELLYFISH_COLORS[entity.getVariant()], JELLYFISH_PULSE_COLORS[entity.getVariant()]) & 0xFFFFFF;
    }

    private static Map<GlowStickItem, Integer> build() {
        var glowStickColors = new IdentityHashMap<GlowStickItem, Integer>();

        glowStickColors.put(ReAnimalItems.GLOW_STICK_WHITE, 0xF2F7FF);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_ORANGE, 0xFF8A1F);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_MAGENTA, 0xE02EFF);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_LIGHT_BLUE, 0x4FC3FF);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_YELLOW, 0xFFE82E);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_LIME, 0x7CFF2E);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_PINK, 0xFF6FB5);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_GRAY, 0x9AA3A8);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_LIGHT_GRAY, 0xCDD5DA);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_CYAN, 0x1FE0E0);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_PURPLE, 0xA23BFF);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_BLUE, 0x2E4DFF);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_BROWN, 0xC27A32);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_GREEN, 0x2EE05A);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_RED, 0xFF2A2A);
        glowStickColors.put(ReAnimalItems.GLOW_STICK_BLACK, 0x6A33B8);

        return glowStickColors;
    }
}

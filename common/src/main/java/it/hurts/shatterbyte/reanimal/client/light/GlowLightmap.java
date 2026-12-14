package it.hurts.shatterbyte.reanimal.client.light;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

public final class GlowLightmap {
    private static volatile int[] colors = new int[256];

    private GlowLightmap() {
    }

    public static void update(NativeImage pixels) {
        var updatedColors = new int[256];
        var previousColors = colors;
        var backgroundChanged = false;

        for (var sky = 0; sky < 16; sky++) {
            for (var block = 0; block < 16; block++)
                updatedColors[sky * 16 + block] = FastColor.ABGR32.fromArgb32(pixels.getPixelRGBA(block, sky));

            backgroundChanged |= updatedColors[sky * 16] != previousColors[sky * 16];
        }

        colors = updatedColors;

        if (backgroundChanged)
            ColoredGlow.onLightmapChanged();
    }

    public static int tint(int lightCoords, float red, float green, float blue, float amount) {
        var snapshot = colors;

        var block = (lightCoords & 0xFF) / 16F;
        var sky = (lightCoords >> 16 & 0xFF) / 16F;

        return 0xFF000000
                | channel(snapshot, block, sky, 16, red, amount) << 16
                | channel(snapshot, block, sky, 8, green, amount) << 8
                | channel(snapshot, block, sky, 0, blue, amount);
    }

    private static int channel(int[] snapshot, float block, float sky, int shift, float tintChannel, float amount) {
        var litChannel = sample(snapshot, block, sky, shift);

        if (litChannel == 0F)
            return 255;

        var background = sample(snapshot, 0F, sky, shift);
        var contribution = Math.max(0F, 1F - background / litChannel);

        return Math.round((1F - amount * contribution * (1F - tintChannel)) * 255F);
    }

    private static float sample(int[] snapshot, float block, float sky, int shift) {
        var x = (int) block;
        var y = (int) sky;
        var nextX = Math.min(x + 1, 15);
        var nextY = Math.min(y + 1, 15);

        return Mth.lerp(sky - y,
                Mth.lerp(block - x, snapshot[y * 16 + x] >> shift & 0xFF, snapshot[y * 16 + nextX] >> shift & 0xFF),
                Mth.lerp(block - x, snapshot[nextY * 16 + x] >> shift & 0xFF, snapshot[nextY * 16 + nextX] >> shift & 0xFF));
    }
}

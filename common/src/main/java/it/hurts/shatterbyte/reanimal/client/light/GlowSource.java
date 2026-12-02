package it.hurts.shatterbyte.reanimal.client.light;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMaps;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public record GlowSource(double x, double y, double z, float red, float green, float blue, int range, Long2ByteMap reach) {
    private static final double CORNER_MARGIN = 0.01D;

    public static GlowSource at(Vec3 pos, int rgb) {
        return at(pos, rgb, GlowReach.RANGE);
    }

    public static GlowSource at(Vec3 pos, int rgb, int range) {
        return new GlowSource(
                pos.x, pos.y, pos.z,
                (rgb >> 16 & 0xFF) / 255F,
                (rgb >> 8 & 0xFF) / 255F,
                (rgb & 0xFF) / 255F,
                range,
                Long2ByteMaps.EMPTY_MAP
        );
    }

    public GlowSource reaching(Long2ByteMap reach) {
        return new GlowSource(this.x, this.y, this.z, this.red, this.green, this.blue, this.range, reach);
    }

    public int rgb() {
        return Math.round(this.red * 255F) << 16 | Math.round(this.green * 255F) << 8 | Math.round(this.blue * 255F);
    }

    public double distanceSqr(double sampleX, double sampleY, double sampleZ) {
        var deltaX = this.x - sampleX;
        var deltaY = this.y - sampleY;
        var deltaZ = this.z - sampleZ;

        return deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
    }

    public int reachAt(BlockPos pos) {
        return this.reach.get(pos.asLong());
    }

    public int reachAt(double sampleX, double sampleY, double sampleZ) {
        var maximumReach = 0;

        for (var cornerX = -1; cornerX <= 1; cornerX += 2)
            for (var cornerY = -1; cornerY <= 1; cornerY += 2)
                for (var cornerZ = -1; cornerZ <= 1; cornerZ += 2)
                    maximumReach = Math.max(maximumReach, this.reach.get(BlockPos.asLong(
                            Mth.floor(sampleX + cornerX * CORNER_MARGIN),
                            Mth.floor(sampleY + cornerY * CORNER_MARGIN),
                            Mth.floor(sampleZ + cornerZ * CORNER_MARGIN)
                    )));

        return maximumReach;
    }
}

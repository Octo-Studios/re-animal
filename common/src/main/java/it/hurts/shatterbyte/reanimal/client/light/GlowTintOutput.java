package it.hurts.shatterbyte.reanimal.client.light;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.architectury.platform.Platform;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;

public class GlowTintOutput implements VertexConsumer {
    private static final boolean SODIUM = Platform.isModLoaded("sodium");

    private final VertexConsumer output;
    private final BlockPos anchor;
    private final int tint;
    private final boolean particle;

    private int color;
    private float x;
    private float y;
    private float z;

    GlowTintOutput(VertexConsumer output, BlockPos anchor, int tint, boolean particle) {
        this.output = output;
        this.anchor = anchor;
        this.tint = tint;
        this.particle = particle;
    }

    public static VertexConsumer terrain(VertexConsumer output, BlockPos pos) {
        return ColoredGlow.isNear(pos) ? new GlowTintOutput(output, pos.immutable(), ColoredGlow.WHITE, false) : output;
    }

    public static MultiBufferSource wrap(MultiBufferSource source, int tint) {
        return tint == ColoredGlow.WHITE ? source : type -> wrap(source.getBuffer(type), tint, false);
    }

    public static VertexConsumer wrap(VertexConsumer output, int tint, boolean particle) {
        if (tint == ColoredGlow.WHITE)
            return output;

        return SODIUM ? SodiumGlowTintOutput.create(output, tint, particle) : new GlowTintOutput(output, null, tint, particle);
    }

    protected int tintColor(int color, int tint) {
        return this.particle || color >>> 24 == 0xFF ? ColoredGlow.multiply(color, tint) : color;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;

        this.output.addVertex(x, y, z);

        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        this.color = FastColor.ARGB32.color(alpha, red, green, blue);

        if (this.anchor == null)
            this.output.setColor(this.tintColor(this.color, this.tint));

        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        this.output.setUv(u, v);

        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        this.output.setUv1(u, v);

        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        if (this.anchor != null) {
            var tint = ColoredGlow.tint((this.anchor.getX() & ~15) + this.x, (this.anchor.getY() & ~15) + this.y, (this.anchor.getZ() & ~15) + this.z, u | v << 16, this.anchor);

            this.output.setColor(ColoredGlow.multiply(this.color, tint));
        }

        this.output.setUv2(u, v);

        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        this.output.setNormal(x, y, z);

        return this;
    }
}

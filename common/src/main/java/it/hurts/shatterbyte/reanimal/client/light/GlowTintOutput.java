package it.hurts.shatterbyte.reanimal.client.light;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.architectury.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;

public class GlowTintOutput implements VertexConsumer {
    private static final boolean SODIUM = Platform.isModLoaded("sodium") || Platform.isModLoaded("embeddium");

    private final VertexConsumer output;
    private final BlockPos anchor;
    private final int tint;
    private final boolean particle;

    private double x;
    private double y;
    private double z;

    private int color;
    private float u;
    private float v;
    private int overlay;
    private boolean hasOverlay;

    GlowTintOutput(VertexConsumer output, BlockPos anchor, int tint, boolean particle) {
        this.output = output;
        this.anchor = anchor;
        this.tint = tint;
        this.particle = particle;
    }

    public static VertexConsumer terrain(VertexConsumer output, BlockPos pos) {
        return !(output instanceof GlowTintOutput) && ColoredGlow.isNear(pos) ? new GlowTintOutput(output, pos.immutable(), ColoredGlow.WHITE, false) : output;
    }

    public static VertexConsumer particle(VertexConsumer output, Particle particle) {
        var center = particle.getBoundingBox().getCenter();
        var pos = BlockPos.containing(center);

        if (!ColoredGlow.isNear(pos))
            return output;

        var light = LevelRenderer.getLightColor(Minecraft.getInstance().level, pos);

        return wrap(output, ColoredGlow.tint(center.x, center.y, center.z, light), true);
    }

    public static MultiBufferSource wrap(MultiBufferSource source, int tint) {
        return tint == ColoredGlow.WHITE ? source : type -> wrap(source.getBuffer(type), tint, false);
    }

    private static VertexConsumer wrap(VertexConsumer output, int tint, boolean particle) {
        if (tint == ColoredGlow.WHITE)
            return output;

        return SODIUM ? SodiumGlowTintOutput.create(output, tint, particle) : new GlowTintOutput(output, null, tint, particle);
    }

    protected int tintColor(int color, int tint) {
        return this.particle || color >>> 24 == 0xFF ? ColoredGlow.multiply(color, tint) : color;
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;

        this.output.vertex(x, y, z);

        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        this.color = FastColor.ARGB32.color(alpha, red, green, blue);

        if (this.anchor == null)
            this.output.color(this.tintColor(this.color, this.tint));

        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        if (this.anchor == null)
            this.output.uv(u, v);
        else {
            this.u = u;
            this.v = v;
        }

        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        if (this.anchor == null)
            this.output.overlayCoords(u, v);
        else {
            this.overlay = u | v << 16;
            this.hasOverlay = true;
        }

        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        if (this.anchor != null) {
            var tint = ColoredGlow.tint((this.anchor.getX() & ~15) + this.x, (this.anchor.getY() & ~15) + this.y, (this.anchor.getZ() & ~15) + this.z, u | v << 16, this.anchor);

            this.output.color(ColoredGlow.multiply(this.color, tint));
            this.output.uv(this.u, this.v);

            if (this.hasOverlay) {
                this.output.overlayCoords(this.overlay);

                this.hasOverlay = false;
            }
        }

        this.output.uv2(u, v);

        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        this.output.normal(x, y, z);

        return this;
    }

    @Override
    public void endVertex() {
        this.output.endVertex();
    }

    @Override
    public void defaultColor(int red, int green, int blue, int alpha) {
        var color = this.tintColor(FastColor.ARGB32.color(alpha, red, green, blue), this.tint);

        this.output.defaultColor(FastColor.ARGB32.red(color), FastColor.ARGB32.green(color), FastColor.ARGB32.blue(color), alpha);
    }

    @Override
    public void unsetDefaultColor() {
        this.output.unsetDefaultColor();
    }
}

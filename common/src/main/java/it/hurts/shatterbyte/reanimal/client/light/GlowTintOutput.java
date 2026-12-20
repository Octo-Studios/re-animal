package it.hurts.shatterbyte.reanimal.client.light;

import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;

import java.util.function.IntUnaryOperator;

public final class GlowTintOutput implements BlockQuadOutput {
    private final BlockQuadOutput delegate;
    private final BlockPos origin;

    public GlowTintOutput(BlockQuadOutput delegate, BlockPos origin) {
        this.delegate = delegate;
        this.origin = origin.immutable();
    }

    @Override
    public void put(float x, float y, float z, BakedQuad quad, QuadInstance instance) {
        tint(instance, i -> {
            var corner = quad.position(i);

            return ColoredGlow.tint(
                    this.origin.getX() + corner.x(),
                    this.origin.getY() + corner.y(),
                    this.origin.getZ() + corner.z(),
                    instance.getLightCoords(i)
            );
        });

        this.delegate.put(x, y, z, quad, instance);
    }

    public static void tint(QuadInstance instance, IntUnaryOperator vertexTint) {
        var red = 0;
        var green = 0;
        var blue = 0;

        for (var i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
            var tint = vertexTint.applyAsInt(i);

            red += ARGB.red(tint);
            green += ARGB.green(tint);
            blue += ARGB.blue(tint);
        }

        var tint = ARGB.color(red / BakedQuad.VERTEX_COUNT, green / BakedQuad.VERTEX_COUNT, blue / BakedQuad.VERTEX_COUNT);

        if (tint != ColoredGlow.WHITE)
            instance.setColor(ColoredGlow.multiply(instance.getColor(), tint));
    }
}

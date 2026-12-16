package it.hurts.shatterbyte.reanimal.client.light.compat;

import it.hurts.shatterbyte.reanimal.client.light.ColoredGlow;
import me.jellysquid.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import net.minecraft.core.BlockPos;

public final class SodiumGlow {
    private SodiumGlow() {
    }

    public static BlockPos anchor(BlockPos pos) {
        return ColoredGlow.isNear(pos) ? pos.immutable() : null;
    }

    public static ChunkVertexEncoder.Vertex[] tint(ChunkVertexEncoder.Vertex[] vertices, BlockPos anchor) {
        if (anchor == null)
            return vertices;

        var x = anchor.getX() & ~15;
        var y = anchor.getY() & ~15;
        var z = anchor.getZ() & ~15;

        for (var vertex : vertices) {
            var tint = ColoredGlow.tint(x + vertex.x, y + vertex.y, z + vertex.z, vertex.light, anchor);

            if (tint != ColoredGlow.WHITE)
                vertex.color = ColoredGlow.multiplyAbgr(vertex.color, tint);
        }

        return vertices;
    }
}

package it.hurts.shatterbyte.reanimal.client.light;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.caffeinemc.mods.sodium.api.vertex.attributes.CommonVertexAttribute;
import net.caffeinemc.mods.sodium.api.vertex.attributes.common.ColorAttribute;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.caffeinemc.mods.sodium.api.vertex.format.VertexFormatDescription;
import org.lwjgl.system.MemoryStack;

final class SodiumGlowTintOutput extends GlowTintOutput implements VertexBufferWriter {
    private final VertexBufferWriter writer;
    private final int tintAbgr;

    private SodiumGlowTintOutput(VertexConsumer output, VertexBufferWriter writer, int tint, boolean particle) {
        super(output, null, tint, particle);

        this.writer = writer;
        this.tintAbgr = ColorARGB.toABGR(tint);
    }

    static VertexConsumer create(VertexConsumer output, int tint, boolean particle) {
        var writer = VertexBufferWriter.tryOf(output);

        return writer == null ? new GlowTintOutput(output, null, tint, particle) : new SodiumGlowTintOutput(output, writer, tint, particle);
    }

    @Override
    public void push(MemoryStack stack, long ptr, int count, VertexFormatDescription format) {
        if (format.containsElement(CommonVertexAttribute.COLOR)) {
            var color = ptr + format.getElementOffset(CommonVertexAttribute.COLOR);

            for (var i = 0; i < count; i++, color += format.stride())
                ColorAttribute.set(color, this.tintColor(ColorAttribute.get(color), this.tintAbgr));
        }

        this.writer.push(stack, ptr, count, format);
    }
}

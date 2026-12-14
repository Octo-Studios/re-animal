package it.hurts.shatterbyte.reanimal.client.light;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.caffeinemc.mods.sodium.api.vertex.attributes.common.ColorAttribute;
import net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter;
import net.minecraft.util.FastColor;
import org.lwjgl.system.MemoryStack;

final class SodiumGlowTintOutput extends GlowTintOutput implements VertexBufferWriter {
    private final VertexBufferWriter writer;
    private final int tintAbgr;

    private SodiumGlowTintOutput(VertexConsumer output, VertexBufferWriter writer, int tint, boolean particle) {
        super(output, null, tint, particle);

        this.writer = writer;
        this.tintAbgr = FastColor.ABGR32.fromArgb32(tint);
    }

    static VertexConsumer create(VertexConsumer output, int tint, boolean particle) {
        var writer = VertexBufferWriter.tryOf(output);

        return writer == null ? new GlowTintOutput(output, null, tint, particle) : new SodiumGlowTintOutput(output, writer, tint, particle);
    }

    @Override
    public boolean sodium$canUseIntrinsics(VertexFormat format) {
        return this.writer.sodium$canUseIntrinsics(format);
    }

    @Override
    public void sodium$push(MemoryStack stack, long ptr, int count, VertexFormat format) {
        this.tint(ptr, count, format);

        this.writer.sodium$push(stack, ptr, count, format);
    }

    public void push(MemoryStack stack, long ptr, int count, VertexFormat format) {
        this.tint(ptr, count, format);

        VertexBufferWriter.copyInto(this.writer, stack, ptr, count, format);
    }

    private void tint(long ptr, int count, VertexFormat format) {
        var offset = format.getOffset(VertexFormatElement.COLOR);

        if (offset == VertexFormat.UNKNOWN_ELEMENT)
            return;

        var color = ptr + offset;

        for (var i = 0; i < count; i++, color += format.getVertexSize())
            ColorAttribute.set(color, this.tintColor(ColorAttribute.get(color), this.tintAbgr));
    }
}

package it.hurts.shatterbyte.reanimal.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.io.IOException;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.IntPredicate;

final class PerchTexture {
    private static final Map<Object, PerchTexture> CACHE = new WeakHashMap<>();
    private static final PerchTexture SOLID = new PerchTexture(1, 1, pixel -> true);

    private final int width;
    private final int height;
    private final BitSet visible;
    private final Map<Region, List<Region>> regions = new HashMap<>();

    private PerchTexture(int width, int height, IntPredicate isVisible) {
        this.width = width;
        this.height = height;
        this.visible = new BitSet(width * height);

        for (var pixel = 0; pixel < width * height; pixel++)
            if (isVisible.test(pixel))
                this.visible.set(pixel);
    }

    static PerchTexture get(RenderType renderType, UvMapping mapping) {
        if (mapping instanceof TextureAtlasSprite sprite) {
            var contents = sprite.contents();

            return CACHE.computeIfAbsent(contents, key -> new PerchTexture(contents.width(), contents.height(),
                    pixel -> !contents.isTransparent(0, pixel % contents.width(), pixel / contents.width())));
        }

        var binding = renderType.state.textures.get("Sampler0");

        return binding == null ? SOLID : get(binding.location());
    }

    static PerchTexture get(Identifier location) {
        var minecraft = Minecraft.getInstance();
        var texture = minecraft.getTextureManager().getTexture(location);

        return CACHE.computeIfAbsent(texture.getTexture(), key -> {
            if (texture instanceof DynamicTexture dynamic && dynamic.getPixels() != null)
                return fromImage(dynamic.getPixels());

            var resource = minecraft.getResourceManager().getResource(location);

            if (resource.isPresent()) {
                try (var stream = resource.get().open(); var image = NativeImage.read(stream)) {
                    return fromImage(image);
                } catch (IOException ignored) {
                    return SOLID;
                }
            }

            return SOLID;
        });
    }

    private static PerchTexture fromImage(NativeImage image) {
        var format = image.format();

        if (!format.hasAlpha())
            return SOLID;

        var pixels = image.getPixelBytes();
        var alpha = format.alphaOffset() / Byte.SIZE;

        return new PerchTexture(image.getWidth(), image.getHeight(), pixel -> pixels.get(pixel * format.components() + alpha) != 0);
    }

    void addVisible(List<PerchModel.Face> faces, PerchModel.Face face, float u, float v, float edgeU, float edgeV, float otherU, float otherV) {
        var oppositeU = edgeU + otherU - u;
        var oppositeV = edgeV + otherV - v;
        var left = Math.min(u, oppositeU) * this.width;
        var right = Math.max(u, oppositeU) * this.width;
        var top = Math.min(v, oppositeV) * this.height;
        var bottom = Math.max(v, oppositeV) * this.height;

        if (left == right || top == bottom)
            return;

        var bounds = new Region(Mth.floor(left), Mth.floor(top), Mth.ceil(right), Mth.ceil(bottom));

        for (var region : this.regions.computeIfAbsent(bounds, this::visibleRegions)) {
            if (region.equals(bounds)) {
                faces.add(face);
                continue;
            }

            var minU = Math.max(left, region.left) / this.width;
            var maxU = Math.min(right, region.right) / this.width;
            var minV = Math.max(top, region.top) / this.height;
            var maxV = Math.min(bottom, region.bottom) / this.height;
            var alongU = edgeU != u;
            var start = alongU ? (minU - u) / (edgeU - u) : (minV - v) / (edgeV - v);
            var end = alongU ? (maxU - u) / (edgeU - u) : (maxV - v) / (edgeV - v);
            var otherStart = alongU ? (minV - v) / (otherV - v) : (minU - u) / (otherU - u);
            var otherEnd = alongU ? (maxV - v) / (otherV - v) : (maxU - u) / (otherU - u);

            faces.add(face.section(start, end, otherStart, otherEnd));
        }
    }

    private List<Region> visibleRegions(Region bounds) {
        var width = bounds.right - bounds.left;
        var height = bounds.bottom - bounds.top;
        var remaining = new BitSet(width * height);

        for (var y = 0; y < height; y++) {
            var row = Math.floorMod(bounds.top + y, this.height) * this.width;

            for (var x = 0; x < width; x++)
                if (this.visible.get(row + Math.floorMod(bounds.left + x, this.width)))
                    remaining.set(y * width + x);
        }

        var result = new ArrayList<Region>();

        for (var first = remaining.nextSetBit(0); first >= 0; first = remaining.nextSetBit(first)) {
            var x = first % width;
            var y = first / width;
            var span = Math.min(width - x, remaining.nextClearBit(first) - first);
            var row = y;

            while (row < height && remaining.nextClearBit(row * width + x) >= row * width + x + span) {
                remaining.clear(row * width + x, row * width + x + span);
                row++;
            }

            result.add(new Region(bounds.left + x, bounds.top + y, bounds.left + x + span, bounds.top + row));
        }

        return result;
    }

    private record Region(int left, int top, int right, int bottom) {

    }
}
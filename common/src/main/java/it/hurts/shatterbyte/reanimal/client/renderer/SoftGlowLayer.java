package it.hurts.shatterbyte.reanimal.client.renderer;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.light.GlowColors;
import it.hurts.shatterbyte.reanimal.common.entity.glow_stick.GlowStickEntity;
import it.hurts.shatterbyte.reanimal.common.entity.jellyfish.JellyfishEntity;
import it.hurts.shatterbyte.reanimal.common.item.GlowStickItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.RenderUtils;

import java.util.HashMap;
import java.util.Map;

public class SoftGlowLayer<T extends Entity & GeoAnimatable> extends GeoRenderLayer<T> {
    private final Glow[] glows;
    private final Glow[] babyGlows;

    private final Map<String, Matrix4f> poses = new HashMap<>();

    public SoftGlowLayer(GeoRenderer<T> renderer, Glow... glows) {
        this(renderer, glows, glows);
    }

    public SoftGlowLayer(GeoRenderer<T> renderer, Glow[] glows, Glow[] babyGlows) {
        super(renderer);

        this.glows = glows;
        this.babyGlows = babyGlows;
    }

    @Override
    public void renderForBone(PoseStack poseStack, T animatable, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (animatable.isInvisible())
            return;

        var glows = animatable instanceof JellyfishEntity jellyfish && jellyfish.isBaby() ? this.babyGlows : this.glows;

        for (var glow : glows) {
            if (!bone.getName().equals(glow.bone()))
                continue;

            poseStack.pushPose();

            RenderUtils.translateToPivotPoint(poseStack, bone);
            this.poses.put(bone.getName(), new Matrix4f(poseStack.last().pose()));

            poseStack.popPose();

            break;
        }
    }

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (this.poses.isEmpty())
            return;

        var glows = animatable instanceof JellyfishEntity jellyfish && jellyfish.isBaby() ? this.babyGlows : this.glows;

        var rgb = animatable instanceof JellyfishEntity jellyfish
                ? GlowColors.of(jellyfish, partialTick)
                : GlowColors.of((GlowStickItem) ((GlowStickEntity) animatable).getItem().getItem());
        var intensity = animatable instanceof JellyfishEntity jellyfish ? jellyfish.getGlowIntensity(partialTick) : 1F;
        var radiusScale = animatable instanceof JellyfishEntity ? 0.25F + 2F * intensity : 1F;

        var vertices = bufferSource.getBuffer(GlowRenderType.INSTANCE);
        var rotation = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation();

        var center = new Vector3f();
        var scale = new Vector3f();
        var pose = new Matrix4f();

        for (var glow : glows) {
            var matrix = this.poses.get(glow.bone());

            if (matrix == null)
                continue;

            matrix.transformPosition(0F, glow.y(), 0F, center);

            var radius = glow.radius() * matrix.getScale(scale).x * radiusScale;
            var color = Math.round(glow.opacity() * intensity * 255F) << 24 | rgb;

            pose.translation(center).rotate(rotation).scale(radius);

            vertex(vertices, pose, -1F, -1F, 0F, 1F, color);
            vertex(vertices, pose, 1F, -1F, 1F, 1F, color);
            vertex(vertices, pose, 1F, 1F, 1F, 0F, color);
            vertex(vertices, pose, -1F, 1F, 0F, 0F, color);
        }

        this.poses.clear();
    }

    private static void vertex(VertexConsumer buffer, Matrix4f pose, float x, float y, float u, float v, int color) {
        buffer.vertex(pose, x, y, 0F)
                .color(color)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(LightTexture.FULL_BRIGHT)
                .normal(0F, 0F, 1F)
                .endVertex();
    }

    private static class GlowRenderType extends RenderType {
        private static final RenderType INSTANCE = create("reanimal_soft_glow", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.QUADS, TRANSIENT_BUFFER_SIZE, false, true, CompositeState.builder()
                .setShaderState(RENDERTYPE_EYES_SHADER)
                .setTextureState(new TextureStateShard(new ResourceLocation(ReAnimal.MODID, "textures/misc/soft_glow.png"), false, false))
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                .setWriteMaskState(COLOR_WRITE)
                .createCompositeState(false));

        private GlowRenderType(String name, VertexFormat format, VertexFormat.Mode mode, int bufferSize, boolean affectsCrumbling, boolean sortOnUpload, Runnable setup, Runnable clear) {
            super(name, format, mode, bufferSize, affectsCrumbling, sortOnUpload, setup, clear);
        }
    }

    public record Glow(String bone, float y, float radius, float opacity) {
    }
}

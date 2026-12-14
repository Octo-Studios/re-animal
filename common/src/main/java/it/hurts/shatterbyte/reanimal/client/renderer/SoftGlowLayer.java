package it.hurts.shatterbyte.reanimal.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.light.GlowColors;
import it.hurts.shatterbyte.reanimal.common.entity.glow_stick.GlowStickEntity;
import it.hurts.shatterbyte.reanimal.common.entity.jellyfish.JellyfishEntity;
import it.hurts.shatterbyte.reanimal.common.item.GlowStickItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.RenderUtil;

import java.util.HashMap;
import java.util.Map;

public class SoftGlowLayer<T extends Entity & GeoAnimatable> extends GeoRenderLayer<T> {
    private static final RenderType RENDER_TYPE = RenderType.EYES.apply(ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/misc/soft_glow.png"), RenderStateShard.TRANSLUCENT_TRANSPARENCY);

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

            RenderUtil.translateToPivotPoint(poseStack, bone);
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

        var vertices = bufferSource.getBuffer(RENDER_TYPE);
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
        buffer.addVertex(pose, x, y, 0F)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0F, 0F, 1F);
    }

    public record Glow(String bone, float y, float radius, float opacity) {
    }
}

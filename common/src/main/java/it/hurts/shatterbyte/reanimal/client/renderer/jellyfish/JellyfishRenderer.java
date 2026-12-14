package it.hurts.shatterbyte.reanimal.client.renderer.jellyfish;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.hurts.shatterbyte.reanimal.client.light.GlowColors;
import it.hurts.shatterbyte.reanimal.client.model.jellyfish.JellyfishModel;
import it.hurts.shatterbyte.reanimal.client.renderer.SoftGlowLayer;
import it.hurts.shatterbyte.reanimal.common.entity.jellyfish.JellyfishEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.Color;

public class JellyfishRenderer extends GeoEntityRenderer<JellyfishEntity> {

    public JellyfishRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new JellyfishModel());

        this.addRenderLayer(new SoftGlowLayer<>(this, new SoftGlowLayer.Glow[]{
                new SoftGlowLayer.Glow("body", 0F, 1.2F, 0.44F),
                new SoftGlowLayer.Glow("body", 0F, 0.7F, 0.28F),
                new SoftGlowLayer.Glow("main_tentacles", -0.3125F, 0.55F, 0.07F),
                new SoftGlowLayer.Glow("main_tentacles", -0.4375F, 0.55F, 0.07F),
                new SoftGlowLayer.Glow("main_tentacles", -0.5625F, 0.55F, 0.07F),
                new SoftGlowLayer.Glow("main_tentacles", -0.6875F, 0.55F, 0.07F),
                new SoftGlowLayer.Glow("main_tentacles", -0.8125F, 0.55F, 0.07F),
                new SoftGlowLayer.Glow("main_tentacles", -0.9375F, 0.55F, 0.07F),
                new SoftGlowLayer.Glow("main_tentacles", -1.0625F, 0.55F, 0.07F),
                new SoftGlowLayer.Glow("main_tentacles", -1.1875F, 0.55F, 0.07F),
                new SoftGlowLayer.Glow("main_tentacles", -1.3125F, 0.55F, 0.07F)
        }, new SoftGlowLayer.Glow[]{
                new SoftGlowLayer.Glow("body", 0F, 1.2F, 0.19F),
                new SoftGlowLayer.Glow("body", 0F, 0.7F, 0.12F),
                new SoftGlowLayer.Glow("main_tentacles", -0.125F, 0.55F, 0.04F),
                new SoftGlowLayer.Glow("main_tentacles", -0.25F, 0.55F, 0.04F),
                new SoftGlowLayer.Glow("main_tentacles", -0.375F, 0.55F, 0.04F)
        }));
    }

    @Override
    protected float getShadowRadius(JellyfishEntity entity) {
        return entity.isBaby() ? 0.125F : 0.3F;
    }

    @Override
    public RenderType getRenderType(JellyfishEntity entity, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

    @Override
    protected void applyRotations(JellyfishEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick, float nativeScale) {
        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick, nativeScale);

        var landProgress = entity.getLandProgress(partialTick);

        poseStack.translate(0, Mth.lerp(landProgress, entity.isBaby() ? 0.23F : 0.5F, 0F), 0);
        poseStack.mulPose(Axis.XP.rotationDegrees((-entity.getViewXRot(partialTick) - 90F) * (1F - landProgress)));
    }

    @Override
    public Color getRenderColor(JellyfishEntity entity, float partialTick, int packedLight) {
        var color = FastColor.ARGB32.lerp(0.35F, 0xFFFFFF, GlowColors.of(entity, partialTick));
        var brightness = 0.4F + 0.6F * entity.getGlowIntensity(partialTick);

        return Color.ofARGB(super.getRenderColor(entity, partialTick, packedLight).getAlpha(), (int) (FastColor.ARGB32.red(color) * brightness), (int) (FastColor.ARGB32.green(color) * brightness), (int) (FastColor.ARGB32.blue(color) * brightness));
    }

    @Override
    public void render(JellyfishEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, yaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
    }
}

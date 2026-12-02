package it.hurts.shatterbyte.reanimal.client.renderer.jellyfish;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.math.Axis;
import it.hurts.shatterbyte.reanimal.client.light.GlowColors;
import it.hurts.shatterbyte.reanimal.client.model.jellyfish.JellyfishModel;
import it.hurts.shatterbyte.reanimal.client.renderer.SoftGlowLayer;
import it.hurts.shatterbyte.reanimal.common.entity.jellyfish.JellyfishEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;

public class JellyfishRenderer extends GeoEntityRenderer<JellyfishEntity, EntityRenderState> {
    private static final DataTicket<Float> LAND_PROGRESS = DataTicket.create("reanimal_jellyfish_land_progress", Float.class);

    public JellyfishRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new JellyfishModel());

        this.withRenderLayer(new SoftGlowLayer(this, new SoftGlowLayer.Glow[]{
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
    protected float getShadowRadius(EntityRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? 0.125F : 0.3F;
    }

    @Override
    public void extractRenderState(JellyfishEntity entity, EntityRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);

        renderState.lightCoords = LightCoordsUtil.FULL_BRIGHT;
    }

    @Override
    public void addRenderData(JellyfishEntity entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
        ((GeoRenderState) renderState).addGeckolibData(LAND_PROGRESS, entity.getLandProgress(partialTick));
    }

    @Override
    public int getRenderColor(JellyfishEntity entity, Void relatedObject, float partialTick) {
        var color = ARGB.srgbLerp(0.35F, 0xFFFFFF, GlowColors.of(entity, partialTick));

        return ARGB.color(ARGB.alpha(super.getRenderColor(entity, relatedObject, partialTick)),
                ARGB.scaleRGB(color, 0.4F + 0.6F * entity.getGlowIntensity(partialTick)));
    }

    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityTranslucent(texture);
    }

    @Override
    public void adjustRenderPose(RenderPassInfo renderPassInfo) {
        super.adjustRenderPose(renderPassInfo);

        var landProgress = (float) renderPassInfo.renderState().getGeckolibData(LAND_PROGRESS);

        if (renderPassInfo.renderState() instanceof LivingEntityRenderState livingState) {
            renderPassInfo.poseStack().translate(0, Mth.lerp(landProgress, livingState.isBaby ? 0.23F : 0.5F, 0F), 0);
            renderPassInfo.poseStack().rotateDegrees(Axis.XP, (-livingState.xRot - 90F) * (1F - landProgress));
        }
    }
}

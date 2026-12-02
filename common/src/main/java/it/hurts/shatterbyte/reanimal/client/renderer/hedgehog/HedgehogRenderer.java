package it.hurts.shatterbyte.reanimal.client.renderer.hedgehog;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import it.hurts.shatterbyte.reanimal.client.model.hedgehog.HedgehogModel;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.client.renderer.MobPerch;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.joml.Matrix4f;

public class HedgehogRenderer extends GeoEntityRenderer<HedgehogEntity, EntityRenderState> {
    public HedgehogRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new HedgehogModel());

        this.withRenderLayer(new HedgehogItemLayer(renderManager, this));
    }

    @Override
    protected float getShadowRadius(EntityRenderState renderState) {
        return renderState.shadowRadius;
    }

    @Override
    public void extractRenderState(HedgehogEntity entity, EntityRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);

        var curled = entity.getState() == HedgehogEntity.HedgehogState.SCARED;

        if (entity.isBaby())
            renderState.shadowRadius = curled ? 0.14F : 0.175F;
        else
            renderState.shadowRadius = curled ? 0.275F : 0.35F;
    }

    @Override
    public void addRenderData(HedgehogEntity entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
        var transform = entity.isOnHead() ? MobPerch.extract(entity, renderState, partialTick, (entity.isBaby() ? 3F : 5.5F) / 16F) : null;

        ((GeoRenderState) renderState).addGeckolibData(MobPerch.TRANSFORM, transform);

        HeadTracking.setMode(renderState, entity.isOnHead() ? HeadTracking.RESET : entity.isDigging() ? HeadTracking.KEEP_ANIMATION : HeadTracking.FOLLOW);
    }

    @Override
    public void preRenderPass(RenderPassInfo renderPassInfo, SubmitNodeCollector renderTasks) {
        super.preRenderPass(renderPassInfo, renderTasks);

        var transform = (Matrix4f) renderPassInfo.renderState().getGeckolibData(MobPerch.TRANSFORM);

        if (transform != null)
            renderPassInfo.poseStack().mulPose(transform);
    }

    @Override
    public void adjustRenderPose(RenderPassInfo renderPassInfo) {
        if (renderPassInfo.renderState().getGeckolibData(MobPerch.TRANSFORM) == null)
            super.adjustRenderPose(renderPassInfo);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        HeadTracking.apply(renderPassInfo, snapshots, true);
    }
}

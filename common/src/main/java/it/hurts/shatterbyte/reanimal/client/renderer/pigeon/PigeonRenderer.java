package it.hurts.shatterbyte.reanimal.client.renderer.pigeon;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import it.hurts.shatterbyte.reanimal.client.model.pigeon.PigeonModel;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.client.renderer.MobPerch;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PigeonRenderer extends GeoEntityRenderer<PigeonEntity, EntityRenderState> {
    public PigeonRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new PigeonModel());
    }

    @Override
    protected float getShadowRadius(EntityRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? 0.175F : 0.35F;
    }

    @Override
    public void addRenderData(PigeonEntity entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
        var transform = MobPerch.extract(entity, renderState, partialTick, entity.getPerchFootSpan());

        renderState.addGeckolibData(MobPerch.TRANSFORM, transform);

        HeadTracking.setMode(renderState, entity.isPerched() ? HeadTracking.RESET : entity.isPecking() ? HeadTracking.KEEP_ANIMATION : HeadTracking.FOLLOW);
    }

    @Override
    public void preRenderPass(RenderPassInfo<EntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
        super.preRenderPass(renderPassInfo, renderTasks);

        var transform = renderPassInfo.getGeckolibData(MobPerch.TRANSFORM);

        if (transform != null)
            renderPassInfo.poseStack().mulPose(transform);
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<EntityRenderState> renderPassInfo) {
        if (renderPassInfo.getGeckolibData(MobPerch.TRANSFORM) == null)
            super.adjustRenderPose(renderPassInfo);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<EntityRenderState> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        HeadTracking.apply(renderPassInfo, snapshots, true);
    }
}

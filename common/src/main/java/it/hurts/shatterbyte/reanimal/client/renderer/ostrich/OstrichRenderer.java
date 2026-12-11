package it.hurts.shatterbyte.reanimal.client.renderer.ostrich;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import it.hurts.shatterbyte.reanimal.client.model.ostrich.OstrichModel;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.ostrich.OstrichEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class OstrichRenderer extends GeoEntityRenderer<OstrichEntity, EntityRenderState> {
    private static final DataTicket<Float> NECK_RUN_WEIGHT = DataTicket.create("reanimal_ostrich_neck_run_weight", Float.class);

    public OstrichRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new OstrichModel());

        this.withRenderLayer(new OstrichSaddleLayer<>(this));
    }

    @Override
    public void addRenderData(OstrichEntity entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
        renderState.addGeckolibData(NECK_RUN_WEIGHT, entity.getNeckRunWeight(partialTick));

        HeadTracking.setMode(renderState, entity.isKicking() || entity.isCourting() ? HeadTracking.KEEP_ANIMATION : HeadTracking.FOLLOW);
    }

    @Override
    protected float getShadowRadius(EntityRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? 0.25F : 0.75F;
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<EntityRenderState> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        HeadTracking.apply(renderPassInfo, snapshots, true);

        var neckRunWeight = renderPassInfo.getGeckolibData(NECK_RUN_WEIGHT);

        if (neckRunWeight < 1F) {
            snapshots.ifPresent("neck", neck -> neck.setRotX(neck.getRotX() * neckRunWeight));
            snapshots.ifPresent("neck1", neck -> neck.setRotX(neck.getRotX() * neckRunWeight));
        }
    }
}

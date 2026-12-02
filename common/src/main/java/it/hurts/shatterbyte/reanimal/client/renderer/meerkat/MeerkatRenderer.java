package it.hurts.shatterbyte.reanimal.client.renderer.meerkat;

import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.RenderPassInfo;
import it.hurts.shatterbyte.reanimal.client.model.meerkat.MeerkatModel;
import it.hurts.shatterbyte.reanimal.client.renderer.HeadTracking;
import it.hurts.shatterbyte.reanimal.common.entity.meerkat.MeerkatEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public class MeerkatRenderer extends GeoEntityRenderer<MeerkatEntity, EntityRenderState> {
    public MeerkatRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new MeerkatModel());
    }

    @Override
    public void extractRenderState(MeerkatEntity entity, EntityRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);

        var standing = entity.getStandState() == MeerkatEntity.StandState.STANDING;

        if (entity.isBaby())
            renderState.shadowRadius = standing ? 0.15F : 0.2F;
        else
            renderState.shadowRadius = standing ? 0.225F : 0.35F;
    }

    @Override
    protected float getShadowRadius(EntityRenderState renderState) {
        return renderState.shadowRadius;
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<EntityRenderState> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        HeadTracking.apply(renderPassInfo, snapshots, false);
    }
}

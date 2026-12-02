package it.hurts.shatterbyte.reanimal.client.renderer.crocodile;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.math.Axis;
import it.hurts.shatterbyte.reanimal.client.model.crocodile.CrocodileModel;
import it.hurts.shatterbyte.reanimal.common.entity.crocodile.CrocodileEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

public class CrocodileRenderer extends GeoEntityRenderer<CrocodileEntity, EntityRenderState> {
    private static final DataTicket<Float> SWIM_PITCH = DataTicket.create("reanimal_crocodile_swim_pitch", Float.class);
    private static final DataTicket<Boolean> HEAD_TRACKING = DataTicket.create("reanimal_crocodile_head_tracking", Boolean.class);

    public CrocodileRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new CrocodileModel());
    }

    @Override
    public void extractRenderState(CrocodileEntity entity, EntityRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);

        ((GeoRenderState) renderState).addGeckolibData(SWIM_PITCH, entity.getSwimPitch(partialTick));

        ((GeoRenderState) renderState).addGeckolibData(HEAD_TRACKING, !entity.isAttacking() && !entity.isAmbushing()
                && !entity.isBasking() && !entity.isDashing() && entity.getGrabbedPrey() == null);
    }

    @Override
    protected float getShadowRadius(EntityRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? 0.25F : 0.6F;
    }

    @Override
    public void adjustRenderPose(RenderPassInfo renderPassInfo) {
        super.adjustRenderPose(renderPassInfo);

        if (!(renderPassInfo.renderState() instanceof LivingEntityRenderState livingState) || !livingState.isInWater)
            return;

        renderPassInfo.poseStack().rotateDegrees(Axis.XP, (float) renderPassInfo.renderState().getGeckolibData(SWIM_PITCH));
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);

        if (!(renderPassInfo.renderState() instanceof LivingEntityRenderState livingState)
                || !(boolean) renderPassInfo.renderState().getGeckolibData(HEAD_TRACKING))
            return;

        var pitch = livingState.isInWater ? (float) renderPassInfo.renderState().getGeckolibData(SWIM_PITCH) : 0F;

        snapshots.ifPresent("head", snapshot -> {
            snapshot.setRotY(snapshot.getRotY() - Mth.clamp(livingState.yRot * 0.5F, -20F, 20F) * Mth.DEG_TO_RAD);
            snapshot.setRotX(snapshot.getRotX() + Mth.clamp((-livingState.xRot - pitch) * 0.5F, -8F, 8F) * Mth.DEG_TO_RAD);
        });
    }
}

package it.hurts.shatterbyte.reanimal.client.renderer.sea_urchin;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.sea_urchin.SeaUrchinModel;
import it.hurts.shatterbyte.reanimal.common.entity.sea_urchin.SeaUrchinEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.joml.Quaternionf;

public class SeaUrchinRenderer extends GeoEntityRenderer<SeaUrchinEntity, EntityRenderState> {
    private static final DataTicket<Quaternionf> ROLL_ROTATION = DataTicket.create("reanimal_urchin_roll", Quaternionf.class);

    public SeaUrchinRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new SeaUrchinModel());
    }

    @Override
    public void extractRenderState(SeaUrchinEntity entity, EntityRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);

        ((GeoRenderState) renderState).addGeckolibData(ROLL_ROTATION, entity.getRenderRotation(partialTick));
    }

    @Override
    protected void applyRotations(RenderPassInfo renderPassInfo, PoseStack poseStack, float nativeScale) {
        var isBaby = renderPassInfo.renderState() instanceof LivingEntityRenderState livingState && livingState.isBaby;
        var centerHeight = (isBaby ? 2.5D : 6D) / 16D;

        poseStack.translate(0D, centerHeight, 0D);
        poseStack.rotate((Quaternionf) renderPassInfo.renderState().getGeckolibData(ROLL_ROTATION));
        poseStack.translate(0D, -centerHeight, 0D);

        super.applyRotations(renderPassInfo, poseStack, nativeScale);
    }

    @Override
    protected float getShadowRadius(EntityRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? 0.125F : 0.25F;
    }
}

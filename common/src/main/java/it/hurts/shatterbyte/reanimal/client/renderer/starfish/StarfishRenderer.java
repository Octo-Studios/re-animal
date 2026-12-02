package it.hurts.shatterbyte.reanimal.client.renderer.starfish;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.reanimal.client.model.starfish.StarfishModel;
import it.hurts.shatterbyte.reanimal.common.entity.starfish.StarfishEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class StarfishRenderer extends GeoEntityRenderer<StarfishEntity, EntityRenderState> {
    private static final DataTicket<Quaternionf> SURFACE_ROTATION = DataTicket.create("reanimal_starfish_surface_rotation", Quaternionf.class);

    public StarfishRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new StarfishModel());
    }

    @Override
    public void extractRenderState(StarfishEntity entity, EntityRenderState renderState, float partialTick) {
        super.extractRenderState(entity, renderState, partialTick);

        ((GeoRenderState) renderState).addGeckolibData(SURFACE_ROTATION, entity.getSurfaceRotation(partialTick));
    }

    @Override
    protected void applyRotations(RenderPassInfo renderPassInfo, PoseStack poseStack, float nativeScale) {
        var state = (LivingEntityRenderState) renderPassInfo.renderState();
        var rotation = ((GeoRenderState) state).getGeckolibData(SURFACE_ROTATION);
        var up = rotation.transformPositiveY(new Vector3f());
        var halfHeight = state.boundingBoxHeight * 0.5F / nativeScale;
        var centerHeight = halfHeight * Math.abs(up.y) + state.boundingBoxWidth * 0.5F / nativeScale * (1F - Math.abs(up.y));

        poseStack.translate(-up.x * halfHeight, centerHeight - up.y * halfHeight, -up.z * halfHeight);
        poseStack.rotate(rotation);

        super.applyRotations(renderPassInfo, poseStack, nativeScale);
    }

    @Override
    protected float getShadowRadius(EntityRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? 0.125F : 0.25F;
    }
}

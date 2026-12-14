package it.hurts.shatterbyte.reanimal.client.renderer.butterfly;

import it.hurts.shatterbyte.reanimal.client.model.butterfly.ButterflyModel;
import it.hurts.shatterbyte.reanimal.client.renderer.InsectRenderer;
import it.hurts.shatterbyte.reanimal.common.entity.butterfly.ButterflyEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class ButterflyRenderer extends InsectRenderer<ButterflyEntity> {
    public ButterflyRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ButterflyModel());
    }

    @Override
    protected float getShadowRadius(ButterflyEntity entity) {
        return entity.isBaby() ? 0.125F : 0.25F;
    }

    @Override
    public RenderType getRenderType(ButterflyEntity entity, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }
}

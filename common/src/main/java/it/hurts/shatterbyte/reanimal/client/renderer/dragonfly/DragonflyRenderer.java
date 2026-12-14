package it.hurts.shatterbyte.reanimal.client.renderer.dragonfly;

import it.hurts.shatterbyte.reanimal.client.model.dragonfly.DragonflyModel;
import it.hurts.shatterbyte.reanimal.client.renderer.InsectRenderer;
import it.hurts.shatterbyte.reanimal.common.entity.dragonfly.DragonflyEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class DragonflyRenderer extends InsectRenderer<DragonflyEntity> {
    public DragonflyRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new DragonflyModel());
    }

    @Override
    protected float getShadowRadius(DragonflyEntity entity) {
        return entity.isBaby() ? 0.125F : 0.25F;
    }

    @Override
    public RenderType getRenderType(DragonflyEntity entity, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }
}

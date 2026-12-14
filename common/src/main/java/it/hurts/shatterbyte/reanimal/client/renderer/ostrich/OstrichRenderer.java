package it.hurts.shatterbyte.reanimal.client.renderer.ostrich;

import it.hurts.shatterbyte.reanimal.client.model.ostrich.OstrichModel;
import it.hurts.shatterbyte.reanimal.common.entity.ostrich.OstrichEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class OstrichRenderer extends GeoEntityRenderer<OstrichEntity> {

    public OstrichRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new OstrichModel());

        this.addRenderLayer(new OstrichSaddleLayer(this));
    }

    @Override
    protected float getShadowRadius(OstrichEntity entity) {
        return entity.isBaby() ? 0.25F : 0.75F;
    }

}

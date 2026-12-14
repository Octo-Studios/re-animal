package it.hurts.shatterbyte.reanimal.client.renderer.toucan;

import it.hurts.shatterbyte.reanimal.client.model.toucan.ToucanModel;
import it.hurts.shatterbyte.reanimal.common.entity.toucan.ToucanEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ToucanRenderer extends GeoEntityRenderer<ToucanEntity> {
    public ToucanRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ToucanModel());

        this.addRenderLayer(new ToucanFoodLayer(this));
    }

    @Override
    protected float getShadowRadius(ToucanEntity entity) {
        return entity.isBaby() ? 0.175F : 0.35F;
    }
}

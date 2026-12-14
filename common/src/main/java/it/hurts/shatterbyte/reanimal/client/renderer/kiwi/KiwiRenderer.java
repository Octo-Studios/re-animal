package it.hurts.shatterbyte.reanimal.client.renderer.kiwi;

import it.hurts.shatterbyte.reanimal.client.model.kiwi.KiwiModel;
import it.hurts.shatterbyte.reanimal.common.entity.kiwi.KiwiEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class KiwiRenderer extends GeoEntityRenderer<KiwiEntity> {
    public KiwiRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new KiwiModel());
    }

    @Override
    protected float getShadowRadius(KiwiEntity entity) {
        return entity.isBaby() ? 0.175F : 0.35F;
    }

}

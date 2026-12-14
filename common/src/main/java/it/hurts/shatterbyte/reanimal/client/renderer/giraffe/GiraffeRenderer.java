package it.hurts.shatterbyte.reanimal.client.renderer.giraffe;

import it.hurts.shatterbyte.reanimal.client.model.giraffe.GiraffeModel;
import it.hurts.shatterbyte.reanimal.common.entity.giraffe.GiraffeEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class GiraffeRenderer extends GeoEntityRenderer<GiraffeEntity> {
    public GiraffeRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new GiraffeModel());
    }

    @Override
    protected float getShadowRadius(GiraffeEntity entity) {
        return entity.isBaby() ? 0.4F : 1F;
    }

}

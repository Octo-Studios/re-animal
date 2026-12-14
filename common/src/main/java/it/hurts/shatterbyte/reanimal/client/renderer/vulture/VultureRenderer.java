package it.hurts.shatterbyte.reanimal.client.renderer.vulture;

import it.hurts.shatterbyte.reanimal.client.model.vulture.VultureModel;
import it.hurts.shatterbyte.reanimal.common.entity.vulture.VultureEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class VultureRenderer extends GeoEntityRenderer<VultureEntity> {
    public VultureRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new VultureModel());
    }

    @Override
    protected float getShadowRadius(VultureEntity entity) {
        return entity.isBaby() ? 0.2F : 0.5F;
    }
}

package it.hurts.shatterbyte.reanimal.client.renderer.hippopotamus;

import it.hurts.shatterbyte.reanimal.client.model.hippopotamus.HippopotamusModel;
import it.hurts.shatterbyte.reanimal.common.entity.hippopotamus.HippopotamusEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class HippopotamusRenderer extends GeoEntityRenderer<HippopotamusEntity> {
    public HippopotamusRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new HippopotamusModel());
    }

    @Override
    protected float getShadowRadius(HippopotamusEntity entity) {
        return entity.isBaby() ? 0.35F : 1F;
    }

}

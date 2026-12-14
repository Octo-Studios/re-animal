package it.hurts.shatterbyte.reanimal.client.renderer.meerkat;

import it.hurts.shatterbyte.reanimal.client.model.meerkat.MeerkatModel;
import it.hurts.shatterbyte.reanimal.common.entity.meerkat.MeerkatEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MeerkatRenderer extends GeoEntityRenderer<MeerkatEntity> {
    public MeerkatRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new MeerkatModel());
    }

    @Override
    protected float getShadowRadius(MeerkatEntity entity) {
        var standing = entity.getStandState() == MeerkatEntity.StandState.STANDING;

        if (entity.isBaby())
            return standing ? 0.15F : 0.2F;

        return standing ? 0.225F : 0.35F;
    }

}

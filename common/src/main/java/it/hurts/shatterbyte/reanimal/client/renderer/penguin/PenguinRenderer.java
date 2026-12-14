package it.hurts.shatterbyte.reanimal.client.renderer.penguin;

import it.hurts.shatterbyte.reanimal.client.model.penguin.PenguinModel;
import it.hurts.shatterbyte.reanimal.common.entity.penguin.PenguinEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class PenguinRenderer extends GeoEntityRenderer<PenguinEntity> {

    public PenguinRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new PenguinModel());
    }

    @Override
    protected float getShadowRadius(PenguinEntity entity) {
        var sliding = entity.isSliding();

        if (entity.isBaby())
            return sliding ? 0.225F : 0.175F;

        return sliding ? 0.45F : 0.35F;
    }

}

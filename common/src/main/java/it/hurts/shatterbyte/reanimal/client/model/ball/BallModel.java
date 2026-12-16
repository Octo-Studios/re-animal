package it.hurts.shatterbyte.reanimal.client.model.ball;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.ball.BallEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BallModel extends GeoModel<BallEntity> {
    private static final ResourceLocation MODEL = new ResourceLocation(ReAnimal.MODID, "geo/ball.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(ReAnimal.MODID, "textures/item/ball/white.png");
    private static final ResourceLocation ANIMATION = new ResourceLocation(ReAnimal.MODID, "animations/ball.animation.json");

    @Override
    public ResourceLocation getModelResource(BallEntity entity) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(BallEntity entity) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(BallEntity entity) {
        return ANIMATION;
    }
}

package it.hurts.shatterbyte.reanimal.client.model.kiwi;

import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.kiwi.KiwiEntity;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class KiwiModel extends GeoModel<KiwiEntity> {
    private static final Identifier ADULT = Identifier.fromNamespaceAndPath(ReAnimal.MODID, "kiwi_adult");
    private static final Identifier BABY = Identifier.fromNamespaceAndPath(ReAnimal.MODID, "kiwi_baby");

    private static final Identifier TEXTURE_ADULT = Identifier.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/kiwi_adult.png");
    private static final Identifier TEXTURE_BABY = Identifier.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/kiwi_baby.png");

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? BABY : ADULT;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? TEXTURE_BABY : TEXTURE_ADULT;
    }

    @Override
    public Identifier getAnimationResource(KiwiEntity entity) {
        return entity.isBaby() ? BABY : ADULT;
    }
}

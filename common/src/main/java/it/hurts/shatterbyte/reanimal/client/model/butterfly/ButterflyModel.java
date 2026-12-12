package it.hurts.shatterbyte.reanimal.client.model.butterfly;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.model.AnimalVariantTextures;
import it.hurts.shatterbyte.reanimal.client.model.PerchingModel;
import it.hurts.shatterbyte.reanimal.common.entity.butterfly.ButterflyEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

import java.util.Set;

public class ButterflyModel extends GeoModel<ButterflyEntity> implements PerchingModel {
    private static final Set<String> PERCH_SUPPORT_BONES = Set.of("legs_1", "legs_2", "legs_3");

    private static final Identifier ADULT = Identifier.fromNamespaceAndPath(ReAnimal.MODID, "butterfly");
    private static final Identifier BABY = Identifier.fromNamespaceAndPath(ReAnimal.MODID, "butterfly_baby");

    private static final DataTicket<Integer> VARIANT = DataTicket.create("butterfly_variant", Integer.class);

    @Override
    public Set<String> getPerchSupportBones() {
        return PERCH_SUPPORT_BONES;
    }

    @Override
    public void addAdditionalStateData(ButterflyEntity entity, Object extraData, GeoRenderState renderState) {
        renderState.addGeckolibData(VARIANT, entity.getVariant());
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? BABY : ADULT;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        var baby = renderState instanceof LivingEntityRenderState livingState && livingState.isBaby;

        return AnimalVariantTextures.get(ReAnimalEntities.BUTTERFLY, baby, renderState.getOrDefaultGeckolibData(VARIANT, 0));
    }

    @Override
    public Identifier getAnimationResource(ButterflyEntity entity) {
        return entity.isBaby() ? BABY : ADULT;
    }
}

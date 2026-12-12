package it.hurts.shatterbyte.reanimal.client.model.pigeon;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.model.AnimalVariantTextures;
import it.hurts.shatterbyte.reanimal.client.model.PerchingModel;
import it.hurts.shatterbyte.reanimal.common.entity.pigeon.PigeonEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

import java.util.Set;

public class PigeonModel extends GeoModel<PigeonEntity> implements PerchingModel {
    private static final Set<String> PERCH_SUPPORT_BONES = Set.of("left_leg", "right_leg");

    private static final DataTicket<Integer> VARIANT = DataTicket.create("pigeon_variant", Integer.class);

    private static final Identifier ADULT = Identifier.fromNamespaceAndPath(ReAnimal.MODID, "pigeon_adult");
    private static final Identifier BABY = Identifier.fromNamespaceAndPath(ReAnimal.MODID, "pigeon_baby");

    @Override
    public Set<String> getPerchSupportBones() {
        return PERCH_SUPPORT_BONES;
    }

    @Override
    public void addAdditionalStateData(PigeonEntity entity, Object extraData, GeoRenderState renderState) {
        renderState.addGeckolibData(VARIANT, entity.getVariant());
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? BABY : ADULT;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        var baby = renderState instanceof LivingEntityRenderState livingState && livingState.isBaby;

        return AnimalVariantTextures.get(ReAnimalEntities.PIGEON, baby, renderState.getOrDefaultGeckolibData(VARIANT, 0));
    }

    @Override
    public Identifier getAnimationResource(PigeonEntity entity) {
        return entity.isBaby() ? BABY : ADULT;
    }
}

package it.hurts.shatterbyte.reanimal.client.model.dragonfly;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.model.AnimalVariantTextures;
import it.hurts.shatterbyte.reanimal.client.model.PerchingModel;
import it.hurts.shatterbyte.reanimal.common.entity.dragonfly.DragonflyEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

import java.util.Set;

public class DragonflyModel extends GeoModel<DragonflyEntity> implements PerchingModel {
    private static final Set<String> PERCH_SUPPORT_BONES = Set.of("legs_1", "legs_2", "legs_3");

    private static final Identifier MODEL = Identifier.fromNamespaceAndPath(ReAnimal.MODID, "dragonfly");
    private static final Identifier BABY_MODEL = Identifier.fromNamespaceAndPath(ReAnimal.MODID, "dragonfly_baby");

    private static final DataTicket<Integer> VARIANT = DataTicket.create("dragonfly_variant", Integer.class);

    @Override
    public Set<String> getPerchSupportBones() {
        return PERCH_SUPPORT_BONES;
    }

    @Override
    public void addAdditionalStateData(DragonflyEntity entity, Object extraData, GeoRenderState renderState) {
        renderState.addGeckolibData(VARIANT, entity.getVariant());
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? BABY_MODEL : MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        var baby = renderState instanceof LivingEntityRenderState livingState && livingState.isBaby;

        return AnimalVariantTextures.get(ReAnimalEntities.DRAGONFLY, baby, renderState.getOrDefaultGeckolibData(VARIANT, 0));
    }

    @Override
    public Identifier getAnimationResource(DragonflyEntity entity) {
        return MODEL;
    }
}

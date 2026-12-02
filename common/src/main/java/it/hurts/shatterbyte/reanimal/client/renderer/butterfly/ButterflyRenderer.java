package it.hurts.shatterbyte.reanimal.client.renderer.butterfly;

import it.hurts.shatterbyte.reanimal.client.model.butterfly.ButterflyModel;
import it.hurts.shatterbyte.reanimal.client.renderer.InsectRenderer;
import it.hurts.shatterbyte.reanimal.common.entity.butterfly.ButterflyEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class ButterflyRenderer extends InsectRenderer<ButterflyEntity> {
    public ButterflyRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ButterflyModel());
    }

    @Override
    protected float getShadowRadius(EntityRenderState renderState) {
        return renderState instanceof LivingEntityRenderState livingState && livingState.isBaby ? 0.125F : 0.25F;
    }

    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }
}

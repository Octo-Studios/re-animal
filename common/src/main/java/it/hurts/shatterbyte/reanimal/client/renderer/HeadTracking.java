package it.hurts.shatterbyte.reanimal.client.renderer;

import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public final class HeadTracking {
    private HeadTracking() {

    }

    public static void apply(GeoModel<?> model, AnimationState<?> state, boolean withPitch) {
        var data = state.getData(DataTickets.ENTITY_MODEL_DATA);

        setRotation(model, data.netHeadYaw(), data.headPitch(), withPitch);
    }

    public static void reset(GeoModel<?> model, boolean withPitch) {
        setRotation(model, 0F, 0F, withPitch);
    }

    private static void setRotation(GeoModel<?> model, float yaw, float pitch, boolean withPitch) {
        model.getBone("head").ifPresent(head -> {
            head.setRotY(yaw * Mth.DEG_TO_RAD);

            if (withPitch)
                head.setRotX(pitch * Mth.DEG_TO_RAD);

            head.resetStateChanges();
        });
    }
}

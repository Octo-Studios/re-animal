package it.hurts.shatterbyte.reanimal.client.model.crocodile;

import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.crocodile.CrocodileEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;

public class CrocodileModel extends GeoModel<CrocodileEntity> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/crocodile.geo.json");
    private static final ResourceLocation MODEL_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "geo/crocodile_baby.geo.json");

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/crocodile.png");
    private static final ResourceLocation TEXTURE_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "textures/entity/crocodile_baby.png");

    private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/crocodile.animation.json");
    private static final ResourceLocation ANIMATION_BABY = ResourceLocation.fromNamespaceAndPath(ReAnimal.MODID, "animations/crocodile_baby.animation.json");

    @Override
    public ResourceLocation getModelResource(CrocodileEntity entity) {
        return entity.isBaby() ? MODEL_BABY : MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(CrocodileEntity entity) {
        return entity.isBaby() ? TEXTURE_BABY : TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(CrocodileEntity entity) {
        return entity.isBaby() ? ANIMATION_BABY : ANIMATION;
    }

    @Override
    public void setCustomAnimations(CrocodileEntity entity, long instanceId, AnimationState<CrocodileEntity> state) {
        for (var channel : this.getAnimationProcessor().getRegisteredBones()) {
            var name = channel.getName();

            if (name.startsWith("pose_") || name.startsWith("mouth_") || name.startsWith("spin_")) {
                var bone = this.getAnimationProcessor().getBone(name.substring(name.indexOf('_') + 1));

                bone.addRotationOffsetFromBone(channel);
                bone.updatePosition(bone.getPosX() + channel.getPosX(), bone.getPosY() + channel.getPosY(), bone.getPosZ() + channel.getPosZ());

                bone.resetStateChanges();
            }
        }

        if (entity.isAttacking() || entity.isAmbushing() || entity.isBasking() || entity.isDashing() || entity.getGrabbedPrey() != null)
            return;

        var data = state.getData(DataTickets.ENTITY_MODEL_DATA);
        var pitch = entity.isInWater() ? entity.getSwimPitch(state.getPartialTick()) : 0F;

        this.getBone("head").ifPresent(head -> {
            head.setRotY(head.getRotY() + Mth.clamp(data.netHeadYaw(), -20F, 20F) * Mth.DEG_TO_RAD);
            head.setRotX(head.getRotX() + Mth.clamp((data.headPitch() - pitch) * 0.5F, -8F, 8F) * Mth.DEG_TO_RAD);

            head.resetStateChanges();
        });
    }
}

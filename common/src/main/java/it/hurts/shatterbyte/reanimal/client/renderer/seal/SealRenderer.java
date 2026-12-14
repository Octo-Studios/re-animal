package it.hurts.shatterbyte.reanimal.client.renderer.seal;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.client.model.seal.SealModel;
import it.hurts.shatterbyte.reanimal.client.renderer.MobPerch;
import it.hurts.shatterbyte.reanimal.common.entity.seal.SealEntity;
import it.hurts.shatterbyte.reanimal.common.particle.ImpactParticleOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.util.RenderUtil;

public class SealRenderer extends GeoEntityRenderer<SealEntity> {

    public SealRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new SealModel());
    }

    @Override
    protected float getShadowRadius(SealEntity entity) {
        return entity.isBaby() ? 0.25F : 0.5F;
    }

    @Override
    protected void applyRotations(SealEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick, float nativeScale) {
        if (entity.isRidingAdult()) {
            var transform = MobPerch.extract(entity, partialTick);

            this.model.getBakedModel(this.model.getModelResource(entity, this));

            if (transform != null) {
                poseStack.mulPose(transform);

                return;
            }
        }

        super.applyRotations(entity, poseStack, ageInTicks, bodyRot, partialTick, nativeScale);
    }

    @Override
    public void renderRecursively(PoseStack poseStack, SealEntity entity, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int color) {
        if (!isReRender && bone.getName().equals("left_arm") && entity.consumeSlapParticle() && !entity.isRidingAdult()) {
            poseStack.pushPose();

            RenderUtil.prepMatrixForBone(poseStack, bone);

            var offset = entity.isBaby() ? new Vector3f(3.75F, 1.15F, -2.4F) : new Vector3f(9.5F, 4.025F, -7.5F);
            var position = poseStack.last().pose().transformPosition(offset.div(16F));

            var world = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().add(new Vec3(position));

            entity.level().addParticle(new ImpactParticleOptions(entity.isBaby() ? 0.5F : 1F), world.x, world.y, world.z, 0D, 0.25D, 0D);

            poseStack.popPose();
        }

        super.renderRecursively(poseStack, entity, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, color);
    }
}

package it.hurts.shatterbyte.reanimal.client.renderer.ball;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.ReAnimal;
import it.hurts.shatterbyte.reanimal.client.model.ball.BallModel;
import it.hurts.shatterbyte.reanimal.common.entity.ball.BallEntity;
import it.hurts.shatterbyte.reanimal.common.item.BallItem;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class BallRenderer extends GeoEntityRenderer<BallEntity> {

    public BallRenderer(EntityRendererProvider.Context context) {
        super(context, new BallModel());

        this.shadowRadius = 0.2F;
    }

    @Override
    public RenderType getRenderType(BallEntity entity, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutout(texture);
    }

    @Override
    protected void applyRotations(BallEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick) {
        var squash = entity.getSquash(partialTick);

        poseStack.translate(0D, 0.25D, 0D);

        if (squash != 0F) {
            var normal = entity.getImpact().normalize();

            var axial = 1F - squash;
            var radial = 1F / (float) Math.sqrt(axial);

            var alignment = new Quaternionf().rotationTo(0F, 1F, 0F, (float) normal.x, (float) normal.y, (float) normal.z);

            poseStack.translate(-normal.x * squash * 0.25D, -normal.y * squash * 0.25D, -normal.z * squash * 0.25D);
            poseStack.mulPose(alignment);
            poseStack.scale(radial, axial, radial);
            poseStack.mulPose(alignment.conjugate());
        }

        poseStack.mulPose(entity.getRenderRotation(partialTick));
        poseStack.scale(0.75F, 0.75F, 0.75F);
    }

    @Override
    public Vec3 getRenderOffset(BallEntity entity, float partialTick) {
        if (entity.getVehicle() instanceof Wolf wolf)
            return entity.getCarriedPosition(wolf, partialTick).subtract(entity.getPosition(partialTick));

        return super.getRenderOffset(entity, partialTick);
    }

    @Override
    public void renderRecursively(PoseStack poseStack, BallEntity entity, GeoBone bone, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        if (bone.getName().startsWith("panel_")) {
            var panel = Integer.parseInt(bone.getName().substring(6));
            var dye = BallItem.getColor(entity.getItem(), panel);

            var texture = new ResourceLocation(ReAnimal.MODID, "textures/item/ball/" + dye.getName() + ".png");

            renderType = RenderType.entityCutout(texture);
            buffer = bufferSource.getBuffer(renderType);
        }

        super.renderRecursively(poseStack, entity, bone, renderType, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }
}

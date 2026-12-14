package it.hurts.shatterbyte.reanimal.client.renderer.toucan;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.hurts.shatterbyte.reanimal.client.renderer.BoneItemLayer;
import it.hurts.shatterbyte.reanimal.common.entity.toucan.ToucanEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;

public class ToucanFoodLayer extends BoneItemLayer<ToucanEntity> {
    public ToucanFoodLayer(GeoRenderer<ToucanEntity> renderer) {
        super(renderer);
    }

    @Override
    protected ItemStack getStackForBone(GeoBone bone, ToucanEntity entity) {
        return bone.getName().equals("food") && entity.isEating() && !entity.getMainHandItem().isEmpty() ? entity.getMainHandItem() : null;
    }

    @Override
    protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, ToucanEntity entity) {
        return ItemDisplayContext.NONE;
    }

    @Override
    protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, ToucanEntity entity, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
        var model = Minecraft.getInstance().getItemRenderer().getModel(stack, entity.level(), entity, entity.getId());

        var min = new Vector3f(Float.POSITIVE_INFINITY);
        var max = new Vector3f(Float.NEGATIVE_INFINITY);

        var random = RandomSource.create();

        for (var face = 0; face <= 6; face++) {
            random.setSeed(42L);

            for (var quad : model.getQuads(null, face == 6 ? null : Direction.from3DDataValue(face), random)) {
                var vertices = quad.getVertices();

                for (var i = 0; i < vertices.length; i += vertices.length / 4) {
                    var point = new Vector3f(Float.intBitsToFloat(vertices[i]), Float.intBitsToFloat(vertices[i + 1]), Float.intBitsToFloat(vertices[i + 2]));

                    min.min(point);
                    max.max(point);
                }
            }
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(90F));

        if (min.isFinite()) {
            var size = max.sub(min, new Vector3f());
            var scale = 0.25F / Math.max(size.x, Math.max(size.y, size.z));
            var center = min.add(max).mul(0.5F);

            poseStack.scale(scale, scale, scale);
            poseStack.translate(0.5F - center.x, 0.5F - center.y, 0.5F - center.z);
        }

        super.renderStackForBone(poseStack, bone, stack, entity, bufferSource, partialTick, packedLight, packedOverlay);
    }
}

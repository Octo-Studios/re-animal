package it.hurts.shatterbyte.reanimal.client.renderer.glow_stick;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.hurts.shatterbyte.reanimal.client.model.glow_stick.GlowStickModel;
import it.hurts.shatterbyte.reanimal.client.renderer.MobPerch;
import it.hurts.shatterbyte.reanimal.client.renderer.SoftGlowLayer;
import it.hurts.shatterbyte.reanimal.common.entity.glow_stick.GlowStickEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalDamageTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class GlowStickRenderer extends GeoEntityRenderer<GlowStickEntity> {
    private static final AABB PICK_BOUNDS = new AABB(-1.3D / 16D, -0.3D / 16D, -1.3D / 16D, 1.3D / 16D, 10.3D / 16D, 1.3D / 16D);

    public GlowStickRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new GlowStickModel());

        this.addRenderLayer(new SoftGlowLayer<>(this,
                new SoftGlowLayer.Glow("bb_main", 0.125F, 0.32F, 0.45F),
                new SoftGlowLayer.Glow("bb_main", 0.25F, 0.32F, 0.45F),
                new SoftGlowLayer.Glow("bb_main", 0.375F, 0.32F, 0.45F),
                new SoftGlowLayer.Glow("bb_main", 0.5F, 0.32F, 0.45F)));
    }

    @Override
    protected int getBlockLightLevel(GlowStickEntity entity, BlockPos pos) {
        return 15;
    }

    public static HitResult pickAttached(LocalPlayer player, Entity cameraEntity, float partialTick, HitResult original) {
        var client = Minecraft.getInstance();
        var range = ReAnimalDamageTypes.entityInteractionRange(player);
        var eyePosition = player.getEyePosition();

        var sticks = client.level.getEntitiesOfClass(GlowStickEntity.class, new AABB(eyePosition, eyePosition).inflate(range), stick -> ReAnimalDamageTypes.canInteractWithEntity(player, stick));

        if (sticks.isEmpty())
            return original;

        var rayStart = cameraEntity.getEyePosition(partialTick);
        var blockHit = cameraEntity.pick(range, partialTick, false);
        var rayEnd = blockHit.getLocation();

        var originalDistanceSqr = rayStart.distanceToSqr(original.getLocation());
        var closestDistanceSqr = rayStart.distanceToSqr(rayEnd);
        var result = original;

        for (var stick : sticks) {
            var host = stick.getAttachedEntity();

            if (host == null || host == player || host == cameraEntity && !client.gameRenderer.getMainCamera().isDetached())
                continue;

            var renderer = (GlowStickRenderer) client.getEntityRenderDispatcher().getRenderer(stick);
            var hit = renderer.pick(stick, rayStart, rayEnd, partialTick);

            if (hit == null)
                continue;

            var distanceSqr = rayStart.distanceToSqr(hit);

            if (distanceSqr >= closestDistanceSqr || original instanceof EntityHitResult entityHit && entityHit.getEntity() != host
                    && distanceSqr >= originalDistanceSqr)
                continue;

            closestDistanceSqr = distanceSqr;
            result = new EntityHitResult(stick, hit);
        }

        return result;
    }

    private Vec3 pick(GlowStickEntity entity, Vec3 rayStart, Vec3 rayEnd, float partialTick) {
        var state = entity.getPosition(partialTick);
        var attachment = MobPerch.extract(entity, partialTick);

        if (attachment != null && attachment.transformDirection(0F, 1F, 0F, new Vector3f()).dot(
                new Vector3f((float) (rayEnd.x - rayStart.x), (float) (rayEnd.y - rayStart.y), (float) (rayEnd.z - rayStart.z))) >= 0F)
            return null;

        var poseStack = new PoseStack();

        this.applyRotations(entity, poseStack, entity.tickCount + partialTick, 0F, partialTick);

        var inverse = new Matrix4f(poseStack.last().pose()).invert();
        var localStart = inverse.transformPosition(new Vector3f((float) (rayStart.x - state.x), (float) (rayStart.y - state.y), (float) (rayStart.z - state.z)));
        var localEnd = inverse.transformPosition(new Vector3f((float) (rayEnd.x - state.x), (float) (rayEnd.y - state.y), (float) (rayEnd.z - state.z)));

        var hit = PICK_BOUNDS.clip(new Vec3(localStart.x, localStart.y, localStart.z), new Vec3(localEnd.x, localEnd.y, localEnd.z));

        if (hit.isEmpty())
            return null;

        var point = hit.get();
        var world = poseStack.last().pose().transformPosition(new Vector3f((float) point.x, (float) point.y, (float) point.z));

        return new Vec3(state.x + world.x, state.y + world.y, state.z + world.z);
    }

    @Override
    public RenderType getRenderType(GlowStickEntity entity, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutout(texture);
    }

    @Override
    protected void applyRotations(GlowStickEntity entity, PoseStack poseStack, float ageInTicks, float bodyRot, float partialTick) {
        var attachment = MobPerch.extract(entity, partialTick);

        if (attachment != null)
            MobPerch.applyTransform(poseStack, attachment);

        var yaw = entity.getRenderYaw(partialTick);
        var tumble = entity.getRenderTumble(partialTick);
        var height = entity.getRenderHeight(partialTick);

        var direction = entity.getStuckFace();

        if (direction != null) {
            var normal = direction.getNormal();

            if (direction == Direction.DOWN)
                poseStack.translate(0F, GlowStickEntity.SIZE + 0.01F - height, 0F);
            else
                poseStack.translate(normal.getX() * height, normal.getY() * height, normal.getZ() * height);

            switch (direction) {
                case DOWN -> poseStack.mulPose(Axis.XP.rotationDegrees(180F));
                case SOUTH -> poseStack.mulPose(Axis.XP.rotationDegrees(90F));
                case NORTH -> poseStack.mulPose(Axis.XP.rotationDegrees(-90F));
                case EAST -> poseStack.mulPose(Axis.ZP.rotationDegrees(-90F));
                case WEST -> poseStack.mulPose(Axis.ZP.rotationDegrees(90F));
                default -> {
                }
            }
        } else
            poseStack.translate(0F, height, 0F);

        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(tumble));

        poseStack.translate(0F, -0.3125F, 0F);
    }
}

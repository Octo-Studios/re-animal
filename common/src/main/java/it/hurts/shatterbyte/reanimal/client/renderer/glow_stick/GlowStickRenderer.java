package it.hurts.shatterbyte.reanimal.client.renderer.glow_stick;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.hurts.shatterbyte.reanimal.client.model.glow_stick.GlowStickModel;
import it.hurts.shatterbyte.reanimal.client.renderer.MobPerch;
import it.hurts.shatterbyte.reanimal.client.renderer.SoftGlowLayer;
import it.hurts.shatterbyte.reanimal.common.entity.glow_stick.GlowStickEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class GlowStickRenderer extends GeoEntityRenderer<GlowStickEntity, EntityRenderState> {
    private static final AABB PICK_BOUNDS = new AABB(-1.3D / 16D, -0.3D / 16D, -1.3D / 16D, 1.3D / 16D, 10.3D / 16D, 1.3D / 16D);

    private static final DataTicket<Float> GLOW_YAW = DataTicket.create("reanimal_glow_yaw", Float.class);
    private static final DataTicket<Float> GLOW_HEIGHT = DataTicket.create("reanimal_glow_height", Float.class);
    private static final DataTicket<Float> GLOW_TUMBLE = DataTicket.create("reanimal_glow_tumble", Float.class);
    private static final DataTicket<Integer> GLOW_FACE = DataTicket.create("reanimal_glow_face", Integer.class);

    public GlowStickRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new GlowStickModel());

        this.withRenderLayer(new SoftGlowLayer<>(this,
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
        var range = player.entityInteractionRange();
        var eyePosition = player.getEyePosition();
        var sticks = client.level.getEntitiesOfClass(GlowStickEntity.class, new AABB(eyePosition, eyePosition).inflate(range),
                stick -> player.isWithinEntityInteractionRange(stick, 0D));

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
        var state = this.createRenderState(entity, partialTick);
        var attachment = state.getGeckolibData(MobPerch.TRANSFORM);

        if (attachment != null && attachment.transformDirection(0F, 1F, 0F, new Vector3f()).dot(
                new Vector3f((float) (rayEnd.x - rayStart.x), (float) (rayEnd.y - rayStart.y), (float) (rayEnd.z - rayStart.z))) >= 0F)
            return null;

        var poseStack = new PoseStack();
        var renderPassInfo = RenderPassInfo.create(this, state, poseStack, new CameraRenderState(), false);

        this.scaleModelForRender(renderPassInfo, 1F, 1F);
        this.adjustRenderPose(renderPassInfo);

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
    public void addRenderData(GlowStickEntity entity, Void relatedObject, EntityRenderState renderState, float partialTick) {
        renderState.addGeckolibData(GLOW_YAW, entity.getRenderYaw(partialTick));
        renderState.addGeckolibData(GLOW_HEIGHT, entity.getRenderHeight(partialTick));
        renderState.addGeckolibData(GLOW_TUMBLE, entity.getRenderTumble(partialTick));
        renderState.addGeckolibData(GLOW_FACE, entity.getStuckFace() == null ? -1 : entity.getStuckFace().get3DDataValue());
        renderState.addGeckolibData(MobPerch.TRANSFORM, MobPerch.extract(entity, renderState, partialTick));
    }

    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityCutoutCull(texture);
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<EntityRenderState> renderPassInfo) {
        var attachment = renderPassInfo.getGeckolibData(MobPerch.TRANSFORM);

        if (attachment != null)
            renderPassInfo.poseStack().mulPose(attachment);

        var yaw = renderPassInfo.getOrDefaultGeckolibData(GLOW_YAW, 0F);
        var tumble = renderPassInfo.getOrDefaultGeckolibData(GLOW_TUMBLE, 90F);
        var height = renderPassInfo.getOrDefaultGeckolibData(GLOW_HEIGHT, 0.07F);

        var face = renderPassInfo.getOrDefaultGeckolibData(GLOW_FACE, -1);

        if (face >= 0) {
            var direction = Direction.from3DDataValue(face);
            var normal = direction.getUnitVec3i();

            if (direction == Direction.DOWN)
                renderPassInfo.poseStack().translate(0F, GlowStickEntity.SIZE + 0.01F - height, 0F);
            else
                renderPassInfo.poseStack().translate(normal.getX() * height, normal.getY() * height, normal.getZ() * height);

            switch (direction) {
                case DOWN -> renderPassInfo.poseStack().mulPose(Axis.XP.rotationDegrees(180F));
                case SOUTH -> renderPassInfo.poseStack().mulPose(Axis.XP.rotationDegrees(90F));
                case NORTH -> renderPassInfo.poseStack().mulPose(Axis.XP.rotationDegrees(-90F));
                case EAST -> renderPassInfo.poseStack().mulPose(Axis.ZP.rotationDegrees(-90F));
                case WEST -> renderPassInfo.poseStack().mulPose(Axis.ZP.rotationDegrees(90F));
                default -> {
                }
            }
        } else
            renderPassInfo.poseStack().translate(0F, height, 0F);

        renderPassInfo.poseStack().mulPose(Axis.YP.rotationDegrees(yaw));
        renderPassInfo.poseStack().mulPose(Axis.XP.rotationDegrees(tumble));
        renderPassInfo.poseStack().translate(0F, -0.3125F, 0F);
    }
}

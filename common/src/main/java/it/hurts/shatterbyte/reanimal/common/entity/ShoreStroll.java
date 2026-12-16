package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ShoreStroll {
    public static final int RADIUS = 16;

    @Nullable
    private BlockPos water;
    @Nullable
    private BlockPos lastSearchOrigin;

    public void rememberWater(PathfinderMob mob) {
        if (mob.isInWater() && mob.level().getFluidState(mob.blockPosition()).is(FluidTags.WATER)) {
            this.water = mob.blockPosition();
            this.lastSearchOrigin = null;
        }
    }

    public @Nullable Vec3 getLandTarget(ServerLevel level, PathfinderMob mob) {
        var origin = mob.blockPosition();

        if (this.water != null && (distance(origin, this.water) > RADIUS || !level.getFluidState(this.water).is(FluidTags.WATER)))
            this.water = null;

        if (this.water == null && (this.lastSearchOrigin == null || !origin.closerThan(this.lastSearchOrigin, RADIUS))) {
            this.lastSearchOrigin = origin;
            this.water = findNearbyWater(level, mob);
        }

        return LandRandomPos.getPos(mob, 10, 7, pos -> this.water == null || distance(pos, this.water) <= RADIUS
                ? mob.getWalkTargetValue(pos) : Double.NEGATIVE_INFINITY);
    }

    private static @Nullable BlockPos findNearbyWater(ServerLevel level, PathfinderMob mob) {
        var origin = mob.blockPosition().below();
        for (var pos : BlockPos.withinManhattan(origin, RADIUS, RADIUS, RADIUS)) {
            if (pos.distManhattan(origin) > RADIUS)
                break;

            var state = level.getBlockState(pos);

            if (!state.getFluidState().is(FluidTags.WATER) || !state.getCollisionShape(level, pos).isEmpty())
                continue;

            var above = pos.above();
            var headroom = level.getBlockState(above);

            if (!headroom.getFluidState().isEmpty() || !headroom.getCollisionShape(level, above).isEmpty())
                continue;

            var surface = Vec3.atBottomCenterOf(above);

            if (level.clip(new ClipContext(mob.getEyePosition(), surface, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mob)).getType() == HitResult.Type.MISS)
                return pos.immutable();

            var path = mob.getNavigation().createPath(pos, 0);

            return path != null && path.canReach() ? pos.immutable() : null;
        }

        return null;
    }

    private static int distance(BlockPos pos, BlockPos water) {
        return Math.max(Math.abs(pos.getX() - water.getX()), Math.max(Math.abs(pos.getY() - water.getY()), Math.abs(pos.getZ() - water.getZ())));
    }
}

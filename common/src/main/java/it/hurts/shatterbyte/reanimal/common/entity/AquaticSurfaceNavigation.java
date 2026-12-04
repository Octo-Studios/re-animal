package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiPredicate;

public class AquaticSurfaceNavigation<E extends Mob & SurfaceClimber> extends SurfaceNavigation<E> {
    private static final double CRAWL_SPEED_MULTIPLIER = 0.04D;

    protected AquaticSurfaceNavigation(E climber, Level level, BiPredicate<BlockState, Direction> surfaces) {
        super(climber, level, surfaces, CRAWL_SPEED_MULTIPLIER);
    }

    @Override
    protected boolean canNavigate() {
        return !this.climber.isPassenger() && !this.climber.isInLava();
    }

    @Override
    protected boolean useGroundPath() {
        return false;
    }

    @Override
    protected boolean canOccupy(BlockPos pos) {
        return this.level.getFluidState(pos).is(FluidTags.WATER) || super.canOccupy(pos);
    }

    @Override
    protected boolean isClear(Vec3 from, Vec3 to, Direction side) {
        if (!this.climber.getBrain().isActive(Activity.SWIM)) {
            if (!this.hasWaterAt(to))
                return false;

            var steps = Mth.ceil(from.distanceTo(to) / GRIP_REACH);

            for (var i = 1; i < steps; i++) {
                if (!this.hasWaterAt(from.lerp(to, (double) i / steps)))
                    return false;
            }
        }

        return super.isClear(from, to, side);
    }

    boolean hasWaterAt(Vec3 position) {
        var pos = BlockPos.containing(position);
        var fluid = this.level.getFluidState(pos);

        return fluid.is(FluidTags.WATER) && position.y < pos.getY() + fluid.getHeight(this.level, pos);
    }

    void returnToWater() {
        var range = (float) this.climber.getAttributeValue(Attributes.FOLLOW_RANGE);
        var path = this.createSurfacePath(range, point -> this.hasWaterAt(point.position()));

        this.moveTo(path, 1D / CRAWL_SPEED_MULTIPLIER);
    }
}

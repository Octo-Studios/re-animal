package it.hurts.shatterbyte.reanimal.common.item;

import com.mojang.serialization.MapCodec;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

public class BallDispenseItemBehavior implements DispenseBehavior {
    public static final MapCodec<BallDispenseItemBehavior> CODEC = MapCodec.unit(new BallDispenseItemBehavior());

    @Override
    public DispenseResult execute(BlockSource source, ItemStack stack) {
        var level = source.level();
        var direction = source.state().getValue(DispenserBlock.FACING).getUnitVec3();
        var ball = ReAnimalEntities.BALL.create(level, EntitySpawnReason.DISPENSER);
        var center = source.center().add(direction.scale((1D + ball.getBbWidth()) * 0.5D));

        ball.setPos(center.subtract(0D, ball.getBbHeight() * 0.5D, 0D));
        ball.setItem(stack);
        ball.kick(direction);

        if (!level.noBlockCollision(ball, ball.getBoundingBox()) || !level.addFreshEntity(ball))
            return DispenseResult.stoppingFailure();

        stack.shrink(1);

        return DispenseResult.success(stack);
    }

    @Override
    public MapCodec<BallDispenseItemBehavior> codec() {
        return CODEC;
    }
}

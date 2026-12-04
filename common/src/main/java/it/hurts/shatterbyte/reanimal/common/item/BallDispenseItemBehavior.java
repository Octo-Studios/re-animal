package it.hurts.shatterbyte.reanimal.common.item;

import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

public class BallDispenseItemBehavior extends OptionalDispenseItemBehavior {
    @Override
    protected ItemStack execute(BlockSource source, ItemStack stack) {
        var level = source.level();
        var direction = source.state().getValue(DispenserBlock.FACING).getUnitVec3();
        var ball = ReAnimalEntities.BALL.create(level, EntitySpawnReason.DISPENSER);
        var center = source.center().add(direction.scale((1D + ball.getBbWidth()) * 0.5D));

        ball.setPos(center.subtract(0D, ball.getBbHeight() * 0.5D, 0D));
        ball.setItem(stack);
        ball.kick(direction);

        this.setSuccess(level.noBlockCollision(ball, ball.getBoundingBox()) && level.addFreshEntity(ball));

        if (this.isSuccess())
            stack.shrink(1);

        return stack;
    }
}

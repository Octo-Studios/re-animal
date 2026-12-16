package it.hurts.shatterbyte.reanimal.common.item;

import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

public class BallDispenseItemBehavior extends OptionalDispenseItemBehavior {
    @Override
    protected ItemStack execute(BlockSource source, ItemStack stack) {
        var level = source.getLevel();
        var direction = Vec3.atLowerCornerOf(source.getBlockState().getValue(DispenserBlock.FACING).getNormal());

        var ball = ReAnimalEntities.BALL.create(level);
        var center = Vec3.atCenterOf(source.getPos()).add(direction.scale((1D + ball.getBbWidth()) * 0.5D));

        ball.setPos(center.subtract(0D, ball.getBbHeight() * 0.5D, 0D));
        ball.setItem(stack);

        ball.kick(direction);

        this.setSuccess(!level.getBlockCollisions(ball, ball.getBoundingBox()).iterator().hasNext() && level.addFreshEntity(ball));

        if (this.isSuccess())
            stack.shrink(1);

        return stack;
    }
}

package it.hurts.shatterbyte.reanimal.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import it.hurts.shatterbyte.reanimal.common.entity.red_panda.RedPandaEntity;
import it.hurts.shatterbyte.reanimal.common.entity.red_panda.RedPandaNavigation;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateMixin {
    @ModifyReturnValue(method = "isValidSpawn", at = @At("RETURN"))
    private boolean reanimal$allowIceSpawn(boolean valid, BlockGetter level, BlockPos pos, EntityType<?> type) {
        return valid || (type == ReAnimalEntities.SEAL || type == ReAnimalEntities.PENGUIN) && ((BlockState) (Object) this).is(Blocks.ICE);
    }

    @Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;", at = @At("HEAD"), cancellable = true)
    private void reanimal$passThroughLeaves(BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> callback) {
        var state = (BlockState) (Object) this;

        if (context instanceof EntityCollisionContext entityContext && entityContext.getEntity() instanceof RedPandaEntity panda && state.is(BlockTags.LEAVES)) {
            var navigation = (RedPandaNavigation) panda.getNavigation();

            if (panda.isClimbing() || (navigation.isOnSurfacePath() && navigation.getMotion().y < 0D)
                    || !context.isAbove(state.getCollisionShape(level, pos), pos, false))
                callback.setReturnValue(Shapes.empty());
        }
    }
}

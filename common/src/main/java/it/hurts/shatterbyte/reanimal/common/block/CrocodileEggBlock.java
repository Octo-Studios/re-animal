package it.hurts.shatterbyte.reanimal.common.block;

import it.hurts.shatterbyte.reanimal.common.entity.crocodile.CrocodileEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalBlocks;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class CrocodileEggBlock extends Block {
    public static final int MIN_EGGS = 1;
    public static final int MAX_EGGS = 4;

    private static final VoxelShape ONE_EGG_AABB = Block.box(3D, 0D, 3D, 12D, 7D, 12D);
    private static final VoxelShape MULTIPLE_EGGS_AABB = Block.box(1D, 0D, 1D, 15D, 7D, 15D);

    public static final IntegerProperty HATCH = BlockStateProperties.HATCH;
    public static final IntegerProperty EGGS = BlockStateProperties.EGGS;

    public CrocodileEggBlock(BlockBehaviour.Properties properties) {
        super(properties);

        this.registerDefaultState(this.stateDefinition.any().setValue(HATCH, 0).setValue(EGGS, 1));
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!entity.isSteppingCarefully())
            this.destroyEgg(level, state, pos, entity, 100);

        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double fallDistance) {
        if (!(entity instanceof Zombie))
            this.destroyEgg(level, state, pos, entity, 3);

        super.fallOn(level, state, pos, entity, fallDistance);
    }

    private void destroyEgg(Level level, BlockState state, BlockPos pos, Entity entity, int chance) {
        if (level instanceof ServerLevel serverLevel && this.canDestroyEgg(serverLevel, entity)) {
            if (level.getRandom().nextInt(chance) == 0 && state.is(ReAnimalBlocks.CROCODILE_EGG))
                this.decreaseEggs(level, pos, state);
        }
    }

    private void decreaseEggs(Level level, BlockPos pos, BlockState state) {
        level.playSound(null, pos, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7F, 0.9F + level.getRandom().nextFloat() * 0.2F);

        var eggCount = state.getValue(EGGS).intValue();

        if (eggCount <= 1) {
            level.destroyBlock(pos, false);
        } else {
            level.setBlock(pos, state.setValue(EGGS, eggCount - 1), 2);

            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
            level.levelEvent(2001, pos, Block.getId(state));
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (this.shouldUpdateHatchLevel(level)) {
            var hatchStage = state.getValue(HATCH).intValue();

            if (hatchStage < 2) {
                level.playSound(null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);

                level.setBlock(pos, state.setValue(HATCH, hatchStage + 1), 2);

                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
            } else {
                level.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);

                level.removeBlock(pos, false);

                level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));

                for (var eggIndex = 0; eggIndex < state.getValue(EGGS); eggIndex++) {
                    level.levelEvent(2001, pos, Block.getId(state));

                    var crocodile = ReAnimalEntities.CROCODILE.create(level, EntitySpawnReason.BREEDING);

                    if (crocodile != null) {
                        crocodile.setBaby(true);
                        crocodile.snapTo(pos.getX() + 0.3 + eggIndex * 0.2, pos.getY(), pos.getZ() + 0.3, 0F, 0F);

                        level.addFreshEntity(crocodile);
                    }
                }
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        if (!level.isClientSide())
            level.levelEvent(2012, pos, 15);
    }

    private boolean shouldUpdateHatchLevel(Level level) {
        var time = level.getOverworldClockTime() % 24000L;

        return time > 22300L && time < 23000L || level.getRandom().nextInt(500) == 0;
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack stack) {
        super.playerDestroy(level, player, pos, state, blockEntity, stack);

        this.decreaseEggs(level, pos, state);
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return !context.isSecondaryUseActive() && context.getItemInHand().is(this.asItem()) && state.getValue(EGGS) < 4
                || super.canBeReplaced(state, context);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = context.getLevel().getBlockState(context.getClickedPos());

        return state.is(this)
                ? state.setValue(EGGS, Math.min(4, state.getValue(EGGS) + 1))
                : super.getStateForPlacement(context);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(EGGS) > 1 ? MULTIPLE_EGGS_AABB : ONE_EGG_AABB;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HATCH, EGGS);
    }

    private boolean canDestroyEgg(ServerLevel level, Entity entity) {
        if (entity instanceof CrocodileEntity || entity instanceof Bat)
            return false;

        if (!(entity instanceof LivingEntity))
            return false;

        return entity instanceof Player || level.getGameRules().get(GameRules.MOB_GRIEFING);
    }
}

package it.hurts.shatterbyte.reanimal.common.item;

import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.function.Supplier;

public class EggItem<T extends ThrowableItemProjectile> extends net.minecraft.world.item.EggItem implements ProjectileItem {
    private final Supplier<EntityType<T>> projectileType;

    public EggItem(Properties properties, Supplier<EntityType<T>> projectileType) {
        super(properties);

        this.projectileType = projectileType;
    }

    private T createEgg(Level level, Position position, ItemStack stack) {
        var egg = this.projectileType.get().create(level);

        egg.setItem(stack);
        egg.setPos(position.x(), position.y(), position.z());

        return egg;
    }

    private T createThrownEgg(ServerLevel level, LivingEntity owner, ItemStack stack) {
        var egg = this.createEgg(level, owner.getEyePosition(), stack);

        egg.setOwner(owner);

        return egg;
    }

    @Override
    public T asProjectile(Level level, Position position, ItemStack stack) {
        return this.createEgg(level, position, stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EGG_THROW, SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));

        if (level instanceof ServerLevel serverLevel) {
            var egg = this.createThrownEgg(serverLevel, player, stack);

            egg.shootFromRotation(player, player.getXRot(), player.getYRot(), 0F, 1.5F, 1F);

            serverLevel.addFreshEntity(egg);
        }

        player.awardStat(Stats.ITEM_USED.get(this));

        if (!player.getAbilities().instabuild)
            stack.shrink(1);

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
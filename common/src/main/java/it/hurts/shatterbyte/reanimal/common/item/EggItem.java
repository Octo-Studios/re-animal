package it.hurts.shatterbyte.reanimal.common.item;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EggItem<T extends ThrowableItemProjectile> extends net.minecraft.world.item.EggItem {
    private final EntityType<T> projectileType;

    public EggItem(Properties properties, EntityType<T> projectileType) {
        super(properties.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));

        this.projectileType = projectileType;
    }

    private T createEgg(Level level, Position position, ItemStack stack) {
        var egg = this.projectileType.create(level, EntitySpawnReason.TRIGGERED);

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
    public T asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        return this.createEgg(level, position, stack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.EGG_THROW, SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));

        if (level instanceof ServerLevel serverLevel)
            Projectile.spawnProjectileFromRotation(this::createThrownEgg, serverLevel, stack, player, 0F, PROJECTILE_SHOOT_POWER, 1F);

        player.awardStat(Stats.ITEM_USED.get(this));

        stack.consume(1, player);

        return InteractionResult.SUCCESS;
    }
}

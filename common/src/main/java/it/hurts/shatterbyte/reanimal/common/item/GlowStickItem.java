package it.hurts.shatterbyte.reanimal.common.item;

import it.hurts.shatterbyte.reanimal.common.entity.glow_stick.GlowStickEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;

public class GlowStickItem extends Item implements ProjectileItem {
    private final GlowStickItem base;

    public GlowStickItem(Properties properties) {
        this(properties, null);
    }

    public GlowStickItem(Properties properties, GlowStickItem base) {
        super(properties.dispensed(DispenseBehaviorIds.DEFAULT_PROJECTILE));

        this.base = base;
    }

    public boolean isSticky() {
        return this.base != null;
    }

    public GlowStickItem getBase() {
        return this.base == null ? this : this.base;
    }

    private GlowStickEntity createGlowStick(Level level, Position position, ItemStack stack) {
        var glowStick = ReAnimalEntities.GLOW_STICK.create(level, EntitySpawnReason.TRIGGERED);

        glowStick.setItem(stack);
        glowStick.setPos(position.x(), position.y(), position.z());

        return glowStick;
    }

    @Override
    public GlowStickEntity asProjectile(Level level, Position position, ItemStack stack, Direction direction) {
        return this.createGlowStick(level, position, stack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 0.9F + level.getRandom().nextFloat() * 0.2F);

        if (!level.isClientSide()) {
            var glowStick = this.createGlowStick(level, player.getEyePosition(), stack);

            glowStick.setOwner(player);
            glowStick.shootFromRotation(player, player.getXRot(), player.getYRot(), 0F, 1F, 0.8F);

            level.addFreshEntity(glowStick);
        }

        player.awardStat(Stats.ITEM_USED.get(this));

        stack.consume(1, player);

        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);

        if (!(entity instanceof Player player))
            return;

        var isHeld = player.getMainHandItem() == stack || player.getOffhandItem() == stack;

        if (!isHeld)
            return;

        GlowStickEntity.tryPlaceGlowLight(level, player.blockPosition());
    }
}

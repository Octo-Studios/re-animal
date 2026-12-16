package it.hurts.shatterbyte.reanimal.common.item;

import net.minecraft.core.Position;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface ProjectileItem {
    Projectile asProjectile(Level level, Position position, ItemStack stack);
}

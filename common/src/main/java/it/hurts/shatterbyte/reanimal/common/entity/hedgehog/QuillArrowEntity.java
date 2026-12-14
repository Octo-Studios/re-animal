package it.hurts.shatterbyte.reanimal.common.entity.hedgehog;

import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class QuillArrowEntity extends AbstractArrow {
    public QuillArrowEntity(EntityType<QuillArrowEntity> entityType, Level level) {
        super(entityType, level);
    }

    public QuillArrowEntity(Level level, double x, double y, double z, ItemStack pickup, ItemStack weapon) {
        super(ReAnimalEntities.QUILL_ARROW, x, y, z, level, pickup, weapon);
    }

    public QuillArrowEntity(Level level, LivingEntity owner, ItemStack pickup, ItemStack weapon) {
        super(ReAnimalEntities.QUILL_ARROW, owner, level, pickup, weapon);
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ReAnimalItems.QUILL_ARROW);
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);

        if (this.level() instanceof ServerLevel level) {
            if (this.getPierceLevel() > 0 && this.piercingIgnoreEntityIds.size() <= this.getPierceLevel())
                return;

            var hit = result.getLocation();

            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(ReAnimalItems.QUILL_ARROW)), hit.x, hit.y, hit.z, 8, 0, 0, 0, 0.04);

            this.discard();
        }
    }

    @Override
    public void tick() {
        if (!this.inGround && !this.isNoGravity()) {
            var motion = this.getDeltaMovement()
                    .scale(0.92D)
                    .add(0D, -0.03D, 0D);

            this.setDeltaMovement(motion);
        }

        super.tick();
    }
}

package it.hurts.shatterbyte.reanimal.common.entity.dragonfly;

import com.mojang.serialization.Dynamic;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.VariantAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import it.hurts.shatterbyte.reanimal.common.entity.insect.FlyingInsectEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class DragonflyEntity extends FlyingInsectEntity implements GeoEntity, VariantAnimal {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.dragonfly.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.dragonfly.walk");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("animation.dragonfly.fly");

    private static final int VARIANTS = 5;

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(DragonflyEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private boolean scared;

    @Override
    public int getVariant() {
        return this.getEntityData().get(VARIANT);
    }

    @Override
    public void setVariant(int variant) {
        this.getEntityData().set(VARIANT, Mth.clamp(variant, 0, VARIANTS - 1));
    }

    public DragonflyEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);

        this.setNoGravity(true);

        if (!level.isClientSide())
            this.setVariant(this.getRandom().nextInt(VARIANTS));
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier, DamageSource damageSource) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        this.resetFallDistance();
    }

    @Override
    protected void customServerAiStep() {
        var serverLevel = (ServerLevel) this.level();

        if (this.updateShelterNavigation(serverLevel))
            DragonflyAI.updateActivity(this);

        if (!this.isExposedToPrecipitation())
            this.tickScared(serverLevel);

        if (!this.isPerched()) {
            this.getBrain().tick(serverLevel, this);

            DragonflyAI.updateActivity(this);
        }

        super.customServerAiStep();
    }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return BrainUtil.isWithinMeleeAttackRange(this, target);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(VARIANT, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("variant", this.getVariant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.setVariant(tag.contains("variant") ? tag.getInt("variant") : this.getVariant());
    }

    @Override
    protected Brain.Provider<DragonflyEntity> brainProvider() {
        return DragonflyAI.BRAIN_PROVIDER;
    }

    @Override
    protected Brain<DragonflyEntity> makeBrain(Dynamic<?> dynamic) {
        return DragonflyAI.makeBrain(this.brainProvider().makeBrain(dynamic));
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<DragonflyEntity> getBrain() {
        return (Brain<DragonflyEntity>) super.getBrain();
    }

    @Override
    protected void stopBrainTasks(ServerLevel level) {
        this.getBrain().stopAll(level, this);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.DRAGONFLY_FOOD);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ReAnimalSoundEvents.DRAGONFLY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ReAnimalSoundEvents.DRAGONFLY_DEATH;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ReAnimalEntities.DRAGONFLY.create(level);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::mainPredicate));
    }

    private void tickScared(ServerLevel level) {
        var threat = BrainUtil.findNearbyThreat(level, this, 5D, 2D, this::isScaredBy);

        this.scared = threat != null;

        if (!this.scared || this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING))
            return;

        this.stopResting();

        if (this.getNavigation().isDone()) {
            var flightDirection = this.getDeltaMovement().multiply(1, 0, 1).normalize();
            var awayFromThreat = this.position().subtract(threat.position()).multiply(1D, 0D, 1D).normalize();

            if (flightDirection.dot(awayFromThreat) < 0D)
                flightDirection = flightDirection.scale(-1D);

            flightDirection = awayFromThreat.scale(0.5D).add(flightDirection.scale(0.5D)).normalize();

            var center = this.position().add(flightDirection.scale(16));
            var ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(center));
            var target = Vec3.atCenterOf(ground);

            this.getNavigation().moveTo(target.x, target.y, target.z, 1D);
        }
    }

    public boolean isScared() {
        return this.scared;
    }

    public boolean isScaredBy(LivingEntity entity) {
        if (!this.getBoundingBox().inflate(5F, 2F, 5F).intersects(entity.getBoundingBox()))
            return false;
        else if (entity instanceof Frog || entity instanceof HedgehogEntity)
            return true;
        else if (this.getLastHurtByMob() == entity)
            return true;
        else if (entity instanceof Player player)
            return !player.isSpectator() && player != this.getLeashHolder() && (player.isSprinting() || player.isPassenger());
        else
            return false;
    }

    private PlayState mainPredicate(AnimationState<DragonflyEntity> state) {
        var controller = state.getController();
        var entity = state.getAnimatable();

        if (entity.isResting() || entity.isExposedToPrecipitation())
            controller.setAnimation(entity.isCrawling() ? WALK : IDLE);
        else if (!entity.isPerched() && (state.isMoving() || !entity.onGround()))
            controller.setAnimation(FLY);
        else
            controller.setAnimation(IDLE);

        return PlayState.CONTINUE;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 2D)
                .add(Attributes.ATTACK_DAMAGE, 2D)
                .add(Attributes.MOVEMENT_SPEED, 0.16D)
                .add(Attributes.FLYING_SPEED, 0.4D)
                .add(Attributes.FOLLOW_RANGE, 8D);
    }
}

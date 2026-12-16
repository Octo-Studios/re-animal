package it.hurts.shatterbyte.reanimal.common.entity.kiwi;

import com.mojang.serialization.Dynamic;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.EggLayingBird;
import it.hurts.shatterbyte.reanimal.common.entity.WalkAnimation;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Comparator;

public class KiwiEntity extends Animal implements GeoEntity, EggLayingBird {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.kiwi.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.kiwi.walk");
    private static final RawAnimation KICK = RawAnimation.begin().then("animation.kiwi.kick", LoopType.PLAY_ONCE);

    private static final RawAnimation BABY_IDLE = RawAnimation.begin().thenLoop("animation.kiwi_baby.idle");
    private static final RawAnimation BABY_WALK = RawAnimation.begin().thenLoop("animation.kiwi_baby.walk");

    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.28F, 0.4F);

    private static final int KICK_DURATION_TICKS = 16;
    private static final int KICK_JUMP_TICK = 2;
    private static final int KICK_HIT_TICK = 7;
    private static final int KICK_COOLDOWN_TICKS = 40;

    private static final EntityDataAccessor<Boolean> KICKING = SynchedEntityData.defineId(KiwiEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private LivingEntity kickTarget;
    private int kickTicks;
    private int nextKickTick;
    private float kickYaw;

    private int eggTime = this.random.nextInt(6000) + 6000;

    public KiwiEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);

        this.getNavigation().setCanFloat(true);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.isBaby() ? BABY_DIMENSIONS : super.getDimensions(pose);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        this.tickEggLaying();

        if (this.isKicking()) {
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
        }
    }

    @Override
    protected void customServerAiStep() {
        var serverLevel = (ServerLevel) this.level();

        ((Brain<KiwiEntity>) this.getBrain()).tick(serverLevel, this);

        KiwiAI.updateActivity(this);

        this.tickKick(serverLevel);

        super.customServerAiStep();
    }

    private void tickKick(ServerLevel level) {
        if (this.kickTicks == 0) {
            if (!this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING) || this.tickCount < this.nextKickTick || this.isBaby() || this.isVehicle() || this.isPassenger() || !this.onGround())
                return;

            var attacker = this.getLastHurtByMob();

            this.kickTarget = level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1D, 0D, 1D), target ->
                            (target instanceof Player player ? !player.isCreative() : target == attacker)
                                    && this.canAttack(target) && !this.isAlliedTo(target)
                                    && this.isWithinMeleeAttackRange(target) && this.hasLineOfSight(target))
                    .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);

            if (this.kickTarget == null)
                return;

            this.kickTicks = KICK_DURATION_TICKS + 1;
            this.nextKickTick = this.tickCount + KICK_COOLDOWN_TICKS;

            this.entityData.set(KICKING, true);

            this.triggerAnim("kick", "kick");
        }

        this.kickYaw = (float) Mth.atan2(this.getX() - this.kickTarget.getX(), this.kickTarget.getZ() - this.getZ()) * Mth.RAD_TO_DEG;

        this.setYRot(this.kickYaw);

        this.getLookControl().setLookAt(this.kickTarget, 180F, 45F);

        --this.kickTicks;

        if (this.kickTicks == KICK_DURATION_TICKS - KICK_JUMP_TICK) {
            this.jumpFromGround();
            this.setDeltaMovement(0D, this.getDeltaMovement().y * 1.1D, 0D);
        }

        if (this.kickTicks == KICK_DURATION_TICKS - KICK_HIT_TICK) {
            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 1.4F);

            if (this.canAttack(this.kickTarget) && this.isWithinMeleeAttackRange(this.kickTarget) && this.hasLineOfSight(this.kickTarget)
                    && this.doHurtTarget(this.kickTarget))
                this.playSound(SoundEvents.PLAYER_ATTACK_STRONG, 0.6F, 1.4F);
        }

        if (this.kickTicks == 0) {
            this.entityData.set(KICKING, false);

            this.kickTarget = null;
        }
    }

    public boolean isKicking() {
        return this.entityData.get(KICKING);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isKicking()) {
            this.setYRot(this.kickYaw);

            if (this.hurtTime == 0)
                this.setDeltaMovement(0D, this.getDeltaMovement().y, 0D);

            super.travel(Vec3.ZERO);

            return;
        }

        super.travel(travelVector);
    }

    @Override
    protected Brain.Provider<KiwiEntity> brainProvider() {
        return KiwiAI.BRAIN_PROVIDER;
    }

    @Override
    protected Brain<KiwiEntity> makeBrain(Dynamic<?> dynamic) {
        return KiwiAI.makeBrain(this.brainProvider().makeBrain(dynamic));
    }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return BrainUtil.isWithinMeleeAttackRange(this, target);
    }

    @Override
    protected boolean shouldStayCloseToLeashHolder() {
        return !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(KICKING, false);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.KIWI_FOOD);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ReAnimalSoundEvents.KIWI_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ReAnimalSoundEvents.KIWI_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ReAnimalSoundEvents.KIWI_DEATH;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        var baby = ReAnimalEntities.KIWI.create(level);

        if (baby != null)
            baby.setBaby(true);

        return baby;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("eggTime", this.eggTime);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.eggTime = tag.contains("eggTime") ? tag.getInt("eggTime") : this.random.nextInt(6000) + 6000;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel))
            return false;

        var result = super.hurt(source, amount);

        if (result) {
            this.getBrain().setMemory(MemoryModuleType.IS_PANICKING, true);

            KiwiAI.updateActivity(this);
        }

        return result;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::mainPredicate));

        controllers.add(new AnimationController<>(this, "kick", 0, state -> PlayState.STOP)
                .triggerableAnim("kick", KICK));
    }

    private PlayState mainPredicate(AnimationState<KiwiEntity> state) {
        var controller = state.getController();
        var entity = state.getAnimatable();

        if (entity.isKicking())
            return PlayState.STOP;

        if (WalkAnimation.isMoving(entity))
            controller.setAnimation(entity.isBaby() ? BABY_WALK : WALK);
        else
            controller.setAnimation(entity.isBaby() ? BABY_IDLE : IDLE);

        return PlayState.CONTINUE;
    }

    @Override
    public int getEggTime() {
        return this.eggTime;
    }

    private void tickEggLaying() {
        if (this.level().isClientSide() || !this.isEggTimerActive())
            return;

        if (--this.eggTime > 0)
            return;

        this.playSound(SoundEvents.CHICKEN_EGG, 1F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1F);

        this.spawnAtLocation(ReAnimalItems.KIWI_EGG);

        this.gameEvent(GameEvent.ENTITY_PLACE, this);

        this.eggTime = this.random.nextInt(6000) + 6000;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.ATTACK_DAMAGE, 3D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.25D)
                .add(Attributes.FOLLOW_RANGE, 8D);
    }
}

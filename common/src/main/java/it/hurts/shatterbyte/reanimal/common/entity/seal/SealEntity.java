package it.hurts.shatterbyte.reanimal.common.entity.seal;

import com.mojang.serialization.Dynamic;
import it.hurts.shatterbyte.reanimal.common.entity.ShoreStroll;
import it.hurts.shatterbyte.reanimal.common.entity.WalkAnimation;
import it.hurts.shatterbyte.reanimal.common.entity.ball.BallEntity;
import it.hurts.shatterbyte.reanimal.common.entity.ball.BallPlay;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.PolarBear;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.IntFunction;

public class SealEntity extends TamableAnimal implements GeoEntity {
    private boolean slapParticle;

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.seal.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.seal.walk");
    private static final RawAnimation SWIM = RawAnimation.begin().thenLoop("animation.seal.swim");
    private static final RawAnimation SWIM_IDLE = RawAnimation.begin().thenLoop("animation.seal.swim_idle");
    private static final RawAnimation LAYING = RawAnimation.begin().then("animation.seal.laying", LoopType.PLAY_ONCE);
    private static final RawAnimation LAY = RawAnimation.begin().thenLoop("animation.seal.lay");
    private static final RawAnimation LAY_SLAP = RawAnimation.begin().thenLoop("animation.seal.lay_slap");
    private static final RawAnimation GETTING_UP = RawAnimation.begin().then("animation.seal.getting_up", LoopType.PLAY_ONCE);

    private static final RawAnimation BABY_IDLE = RawAnimation.begin().thenLoop("animation.seal_baby.idle");
    private static final RawAnimation BABY_WALK = RawAnimation.begin().thenLoop("animation.seal_baby.walk");
    private static final RawAnimation BABY_SWIM = RawAnimation.begin().thenLoop("animation.seal_baby.swim");
    private static final RawAnimation BABY_SWIM_IDLE = RawAnimation.begin().thenLoop("animation.seal_baby.swim_idle");
    private static final RawAnimation BABY_LAYING = RawAnimation.begin().then("animation.seal_baby.laying", LoopType.PLAY_ONCE);
    private static final RawAnimation BABY_LAY = RawAnimation.begin().thenLoop("animation.seal_baby.lay");
    private static final RawAnimation BABY_LAY_SLAP = RawAnimation.begin().thenLoop("animation.seal_baby.lay_slap");
    private static final RawAnimation BABY_GETTING_UP = RawAnimation.begin().then("animation.seal_baby.getting_up", LoopType.PLAY_ONCE);

    private static final EntityDataAccessor<Integer> LAY_STATE = SynchedEntityData.defineId(SealEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SWIM_ROLL = SynchedEntityData.defineId(SealEntity.class, EntityDataSerializers.FLOAT);

    private static final int LAY_TRANSITION_TICKS = 14;

    private static final int SWIM_ROLL_DURATION = 40;
    private static final int SWIM_BACKSTROKE_DURATION = 100;
    private static final int SWIM_BACKSTROKE_TRANSITION = 20;

    private static final UniformInt SWIM_ROLL_COOLDOWN = UniformInt.of(160, 320);

    public static final UniformInt LAY_DURATION = UniformInt.of(400, 800);
    private static final UniformInt LAY_COOLDOWN = UniformInt.of(200, 400);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public int layTime;
    public int layCooldown;

    @Nullable
    private BlockPos environmentTarget;

    private final BallPlay ballPlay = new BallPlay(this);

    final ShoreStroll shoreStroll = new ShoreStroll();

    private float swimPitch;
    private float previousSwimPitch;

    private float swimRoll;
    private float previousSwimRoll;

    private int swimRollType;
    private int swimRollTime;
    private int swimRollCooldown;

    private int dismountDelay;

    public SealEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);

        this.setMaxUpStep(1.1F);

        this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.4F, 1F, false) {
            private float movementPitch;

            @Override
            public void tick() {
                if (this.mob.isInWater())
                    this.mob.setXRot(this.movementPitch);

                super.tick();

                this.movementPitch = this.mob.isInWater() ? this.mob.getXRot() : 0F;
            }
        };
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.navigation = new AmphibiousPathNavigation(this, level);

        this.setPathfindingMalus(BlockPathTypes.WATER, 0F);

        this.swimRollCooldown = SWIM_ROLL_COOLDOWN.sample(this.random);
    }

    public void setEnvironmentTarget(@Nullable BlockPos pos) {
        this.environmentTarget = pos;
    }

    @Nullable
    public BlockPos getEnvironmentTarget() {
        return this.environmentTarget;
    }

    public boolean hasEnvironmentTarget() {
        return this.environmentTarget != null;
    }

    public void clearEnvironmentTarget() {
        this.environmentTarget = null;
    }

    public boolean isAtEnvironmentTarget() {
        if (this.environmentTarget == null)
            return false;

        return this.blockPosition().closerThan(this.environmentTarget, 2F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);

        if (LAY_STATE.equals(accessor))
            this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(1F, this.getLayState() == LayState.LAYING ? 1.33F : 1F);
    }

    @Override
    protected void customServerAiStep() {
        var serverLevel = (ServerLevel) this.level();

        this.ballPlay.tick();

        this.shoreStroll.rememberWater(this);

        if (this.tickCount % 20 == 0) {
            this.checkForThreats();

            if (!this.isPlayingWithBall() && this.isTame() && !this.isInLove())
                this.ballPlay.findBall(ball -> true);
        }

        SealAI.updateActivity(this);

        this.getBrain().tick(serverLevel, this);

        super.customServerAiStep();
    }

    public BallPlay getBallPlay() {
        return this.ballPlay;
    }

    @Nullable
    public BallEntity getPlayBall() {
        return this.ballPlay.getBall();
    }

    public void startPlayingWithBall(BallEntity ball) {
        this.ballPlay.start(ball);
    }

    public void stopPlayingWithBall() {
        this.ballPlay.stop();
    }

    public boolean isPlayingWithBall() {
        return this.isTame() && !this.isInLove() && this.ballPlay.isPlaying();
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.level().isClientSide()) {
            this.previousSwimPitch = this.swimPitch;

            var movement = this.getDeltaMovement();
            var maxPitch = this.isEyeInFluid(FluidTags.WATER) ? 35F : 12F;
            var targetPitch = this.isInWater()
                    ? Mth.clamp((float) Mth.atan2(movement.y, movement.horizontalDistance()) * Mth.RAD_TO_DEG, -maxPitch, maxPitch)
                    * (float) Math.min(movement.length() / this.getAttributeValue(Attributes.MOVEMENT_SPEED), 1D)
                    : 0F;

            this.swimPitch = Mth.lerp(0.15F, this.swimPitch, targetPitch);
        }

        if (this.isLaying()) {
            this.setXRot(0);
            this.xRotO = 0;

            this.yHeadRot = this.yBodyRot;
            this.yHeadRotO = this.yBodyRotO;
        }

        if (!this.level().isClientSide() && this.isLaying())
            this.getNavigation().stop();
    }

    public float getSwimPitch(float partialTick) {
        return Mth.lerp(partialTick, this.previousSwimPitch, this.swimPitch);
    }

    public float getSwimRoll(float partialTick) {
        return Mth.rotLerp(partialTick, this.previousSwimRoll, this.swimRoll);
    }

    private void updateSwimRoll() {
        if (this.swimRollCooldown > 0)
            this.swimRollCooldown--;

        if (!this.isAlive() || !this.isInWater() || this.isPassenger() || this.isVehicle() || this.hurtTime > 0
                || this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)) {
            if (this.swimRollType != 0)
                this.swimRollCooldown = SWIM_ROLL_COOLDOWN.sample(this.random);

            this.swimRollType = 0;

            this.entityData.set(SWIM_ROLL, 0F);

            return;
        }

        if (this.swimRollType == 0) {
            if (this.swimRollCooldown > 0 || !this.isEyeInFluid(FluidTags.WATER) || this.getNavigation().isDone()
                    || !this.level().getFluidState(this.blockPosition().below()).is(FluidTags.WATER))
                return;

            this.swimRollType = (this.random.nextInt(2) + 1) * (this.random.nextBoolean() ? 1 : -1);
            this.swimRollTime = 0;
        }

        this.swimRollTime++;

        var backstroke = Math.abs(this.swimRollType) == 2;
        var duration = backstroke ? SWIM_BACKSTROKE_DURATION : SWIM_ROLL_DURATION;
        var roll = backstroke
                ? 180F * (Mth.smoothstep(Mth.clamp((float) this.swimRollTime / SWIM_BACKSTROKE_TRANSITION, 0F, 1F))
                + Mth.smoothstep(Mth.clamp((float) (this.swimRollTime - duration + SWIM_BACKSTROKE_TRANSITION) / SWIM_BACKSTROKE_TRANSITION, 0F, 1F)))
                : 360F * Mth.smoothstep((float) this.swimRollTime / duration);

        if (this.swimRollTime >= duration) {
            this.swimRollType = 0;
            this.swimRollCooldown = SWIM_ROLL_COOLDOWN.sample(this.random);

            this.entityData.set(SWIM_ROLL, 0F);
        } else
            this.entityData.set(SWIM_ROLL, (float) roll * Math.signum(this.swimRollType));
    }

    @Override
    protected Brain.Provider<SealEntity> brainProvider() {
        return SealAI.BRAIN_PROVIDER;
    }

    @Override
    protected Brain<SealEntity> makeBrain(Dynamic<?> dynamic) {
        return SealAI.makeBrain(this.brainProvider().makeBrain(dynamic));
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<SealEntity> getBrain() {
        return (Brain<SealEntity>) super.getBrain();
    }

    public boolean canRideAdult(SealEntity adult) {
        return this.isBaby() && this.isInWater() && !this.isLeashed() && !this.isPassenger() && !this.isVehicle()
                && this.boardingCooldown == 0 && this.hurtTime == 0 && !this.isLaying() && this.swimRollType == 0
                && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
                && adult.isInWater() && adult.canCarryBaby() && !adult.isVehicle();
    }

    private boolean canCarryBaby() {
        return !this.isBaby() && this.isAlive() && !this.isPassenger()
                && this.hurtTime == 0 && !this.isLaying() && this.swimRollType == 0
                && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
    }

    @Override
    public LivingEntity getControllingPassenger() {
        return this.getFirstPassenger() instanceof SealEntity ? null : super.getControllingPassenger();
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.getBbHeight();
    }

    @Override
    public double getMyRidingOffset() {
        return this.isRidingAdult() ? 0D : super.getMyRidingOffset();
    }

    public boolean isRidingAdult() {
        return this.getVehicle() instanceof SealEntity;
    }

    @Override
    protected boolean isImmobile() {
        return this.isRidingAdult() || super.isImmobile();
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.previousSwimRoll = this.swimRoll;

            var targetRoll = this.isInWater() && !this.isPassenger()
                    ? this.entityData.get(SWIM_ROLL) - Mth.clamp(Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO) * 3F, -20F, 20F)
                    : 0F;

            this.swimRoll = Mth.wrapDegrees(Mth.rotLerp(0.2F, this.swimRoll, targetRoll));
        } else
            this.updateSwimRoll();

        if (!this.level().isClientSide() && this.getVehicle() instanceof SealEntity adult) {
            if (!this.isBaby() || this.hurtTime > 0 || this.isLaying()
                    || this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING) || !adult.canCarryBaby())
                this.stopRiding();
            else if (adult.isInWater())
                this.dismountDelay = 0;
            else if (this.dismountDelay == 0)
                this.dismountDelay = this.random.nextIntBetweenInclusive(20, 100);
            else if (--this.dismountDelay == 0)
                this.stopRiding();
        } else
            this.dismountDelay = 0;
    }

    @Override
    public void rideTick() {
        super.rideTick();

        if (this.getVehicle() instanceof SealEntity adult) {
            this.setYRot(adult.yBodyRot);
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
            this.setXRot(0F);
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.SEAL_FOOD);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        var level = this.level();
        var held = player.getItemInHand(hand);

        if (this.isFood(held)) {
            if (!this.isTame()) {
                if (!level.isClientSide()) {
                    if (!player.getAbilities().instabuild)
                        held.shrink(1);

                    if (this.random.nextInt(3) == 0) {
                        this.tame(player);

                        level.broadcastEntityEvent(this, (byte) 7);
                    } else
                        level.broadcastEntityEvent(this, (byte) 6);
                }

                return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
            }

            if (this.isOwnedBy(player) && this.getHealth() < this.getMaxHealth()) {
                if (!level.isClientSide()) {
                    if (!player.getAbilities().instabuild)
                        held.shrink(1);

                    this.heal(2F);
                }

                return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
            }
        }

        if (held.is(ReAnimalItems.BALL) && this.isTame()) {
            if (!level.isClientSide())
                this.ballPlay.giveBall(player, hand);

            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isBaby() ? ReAnimalSoundEvents.SEAL_IDLE_BABY : ReAnimalSoundEvents.SEAL_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ReAnimalSoundEvents.SEAL_HURT_BABY : ReAnimalSoundEvents.SEAL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isBaby() ? ReAnimalSoundEvents.SEAL_DEATH_BABY : ReAnimalSoundEvents.SEAL_DEATH;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        var baby = ReAnimalEntities.SEAL.create(level);

        if (baby != null)
            baby.setBaby(true);

        return baby;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel))
            return false;

        var result = super.hurt(source, amount);

        if (result) {
            this.getBrain().setMemory(MemoryModuleType.IS_PANICKING, true);

            SealAI.updateActivity(this);
        }

        return result;
    }

    private void checkForThreats() {
        if (this.level().isClientSide())
            return;

        var polarBear = this.level().getEntitiesOfClass(PolarBear.class, this.getBoundingBox().inflate(12D, 6D, 12D)).stream().findFirst().orElse(null);

        if (polarBear != null) {
            this.getBrain().setMemory(MemoryModuleType.IS_PANICKING, true);

            if (this.isLaying() && this.getLayState() != LayState.GETTING_UP)
                this.startGettingUp();
        }
    }

    @Override
    public void updateSwimming() {
        this.setSwimming(this.isEffectiveAi() && this.isInWater());
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater() && this.isSwimming()) {
            var swimSpeed = (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.25F;
            var target = this.getNavigation().getTargetPos();
            var leavingWater = this.getNavigation().isInProgress() && target != null
                    && target.getY() > this.getY() && !this.level().getFluidState(target).is(FluidTags.WATER);

            this.moveRelative(swimSpeed, travelVector);

            if (this.isPlayingWithBall() && !leavingWater)
                this.setDeltaMovement(this.getDeltaMovement().x,
                        Math.min(this.getDeltaMovement().y, Math.max(0D, this.getFluidHeight(FluidTags.WATER) - this.getBbHeight() * 0.5D)),
                        this.getDeltaMovement().z);

            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));

            if (this.horizontalCollision && leavingWater)
                this.setDeltaMovement(this.getDeltaMovement().x, 0.3D, this.getDeltaMovement().z);
        } else
            super.travel(travelVector);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", this::mainPredicate)
                .setSoundKeyframeHandler(event -> this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), ReAnimalSoundEvents.SEAL_SLAP, this.getSoundSource(), 1F, 1F, false))
                .setParticleKeyframeHandler(event -> this.slapParticle = true));
    }

    private PlayState mainPredicate(AnimationState<SealEntity> state) {
        var controller = state.getController();
        var entity = state.getAnimatable();

        var baby = entity.isBaby();
        var idle = baby ? BABY_IDLE : IDLE;

        if (this.isRidingAdult())
            controller.setAnimation(idle);
        else switch (this.getLayState()) {
            case LAYING_DOWN -> controller.setAnimation(baby ? BABY_LAYING : LAYING);
            case LAYING -> {
                if (entity.level().getNearestPlayer(this, 3) != null)
                    controller.setAnimation(baby ? BABY_LAY_SLAP : LAY_SLAP);
                else
                    controller.setAnimation(baby ? BABY_LAY : LAY);
            }
            case GETTING_UP -> controller.setAnimation(baby ? BABY_GETTING_UP : GETTING_UP);
            case STANDING -> {
                var moving = WalkAnimation.isMoving(entity);

                if (this.isInWater())
                    controller.setAnimation(moving ? (baby ? BABY_SWIM : SWIM) : (baby ? BABY_SWIM_IDLE : SWIM_IDLE));
                else
                    controller.setAnimation(moving ? (baby ? BABY_WALK : WALK) : idle);
            }
        }

        controller.transitionLength(controller.getAnimationState() == AnimationController.State.TRANSITIONING ? 5 : 0);

        return PlayState.CONTINUE;
    }

    public static boolean checkSealSpawnRules(EntityType<SealEntity> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        var below = pos.below();

        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP) && level.getFluidState(pos).isEmpty();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FOLLOW_RANGE, 16D)
                .add(Attributes.ATTACK_DAMAGE, 4D);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(LAY_STATE, LayState.STANDING.getId());
        this.entityData.define(SWIM_ROLL, 0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("LayState", this.entityData.get(LAY_STATE));
        tag.putInt("LayTime", this.layTime);
        tag.putInt("LayCooldown", this.layCooldown);

        this.ballPlay.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.setLayState(LayState.byId(tag.getInt("LayState")));

        this.layTime = tag.getInt("LayTime");

        this.layCooldown = tag.getInt("LayCooldown");

        this.ballPlay.load(tag);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (SealEntity.this.isLaying())
                    return;

                super.clientTick();
            }
        };
    }

    public boolean isLaying() {
        var state = this.getLayState();

        return state == LayState.LAYING_DOWN || state == LayState.LAYING || state == LayState.GETTING_UP;
    }

    public LayState getLayState() {
        return LayState.byId(this.entityData.get(LAY_STATE));
    }

    public void setLayState(LayState state) {
        this.entityData.set(LAY_STATE, state.getId());
    }

    @Override
    protected boolean shouldStayCloseToLeashHolder() {
        return !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING) && !this.isLaying();
    }

    @Override
    protected void onLeashDistance(float distance) {
        if (distance <= 6F || distance > 10F)
            return;

        if (this.isLaying() && this.getLayState() != LayState.GETTING_UP)
            this.startGettingUp();
    }

    public boolean canStartLaying() {
        return !this.isVehicle()
                && !this.isLeashed()
                && !this.isInWater()
                && !this.getNavigation().isInProgress()
                && this.getDeltaMovement().horizontalDistanceSqr() < 0.0001D
                && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
                && !this.getBrain().hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                && this.random.nextInt(600) == 0;
    }

    public void startLayingDown() {
        this.getNavigation().stop();

        this.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

        this.setLayState(LayState.LAYING_DOWN);

        this.layTime = LAY_TRANSITION_TICKS;
    }

    public void startGettingUp() {
        this.setLayState(LayState.GETTING_UP);

        this.layTime = LAY_TRANSITION_TICKS;
    }

    public void finishGettingUp() {
        this.setLayState(LayState.STANDING);

        this.layCooldown = LAY_COOLDOWN.sample(this.random);
    }

    public enum LayState {
        STANDING(0),
        LAYING_DOWN(1),
        LAYING(2),
        GETTING_UP(3);

        private static final IntFunction<LayState> BY_ID = ByIdMap.continuous(LayState::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

        private final int id;

        LayState(int id) {
            this.id = id;
        }

        public int getId() { return this.id; }

        public static LayState byId(int id) {
            return BY_ID.apply(id);
        }
    }

    public boolean consumeSlapParticle() {
        var slap = this.slapParticle;

        this.slapParticle = false;

        return slap;
    }
}

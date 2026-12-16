package it.hurts.shatterbyte.reanimal.common.entity.pigeon;

import com.mojang.serialization.Dynamic;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.EggLayingBird;
import it.hurts.shatterbyte.reanimal.common.entity.PerchingAnimalEntity;
import it.hurts.shatterbyte.reanimal.common.entity.VariantAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.WalkAnimation;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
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

public class PigeonEntity extends PerchingAnimalEntity implements GeoEntity, VariantAnimal, EggLayingBird {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.pigeon.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.pigeon.walk");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("animation.pigeon.fly");

    private static final RawAnimation BABY_IDLE = RawAnimation.begin().thenLoop("animation.pigeon_baby.idle");
    private static final RawAnimation BABY_WALK = RawAnimation.begin().thenLoop("animation.pigeon_baby.walk");
    private static final RawAnimation BABY_PECK = RawAnimation.begin().thenLoop("animation.pigeon_baby.peck");

    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.28F, 0.4F);

    public static final int VARIANTS = 4;

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SCARED = SynchedEntityData.defineId(PigeonEntity.class, EntityDataSerializers.BOOLEAN);

    private static final int DROPPING_INTERVAL_MIN = 400;
    private static final int DROPPING_INTERVAL_MAX = 800;

    private static final RawAnimation PECK = RawAnimation.begin().thenLoop("animation.pigeon.peck");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int scaredTicks;

    private boolean wasInWater;

    private int peckTicks;
    private int peckCooldown;

    private int eggTime = this.random.nextInt(6000) + 6000;

    private int droppingTicks = DROPPING_INTERVAL_MIN + this.random.nextInt(DROPPING_INTERVAL_MAX - DROPPING_INTERVAL_MIN);

    public PigeonEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);

        this.setMaxUpStep(1.1F);

        this.updateMoveControl();

        if (!level.isClientSide())
            this.setVariant(this.getRandom().nextInt(VARIANTS));
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.isBaby() ? BABY_DIMENSIONS : super.getDimensions(pose);
    }

    @Override
    public int getVariant() {
        return this.getEntityData().get(VARIANT);
    }

    @Override
    public void setVariant(int variant) {
        this.getEntityData().set(VARIANT, Mth.clamp(variant, 0, VARIANTS - 1));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(VARIANT, 0);
        this.entityData.define(SCARED, false);
    }

    public boolean isPecking() {
        return peckTicks > 0;
    }

    public boolean isScared() {
        return this.getEntityData().get(SCARED);
    }

    private void scare(int ticks) {
        this.scaredTicks = ticks;

        this.getEntityData().set(SCARED, true);
    }

    @Override
    public boolean canPerch() {
        return super.canPerch() && !this.isScared();
    }

    @Override
    protected boolean canStayPerched(LivingEntity host) {
        return super.canStayPerched(host) && !this.isScared();
    }

    @Override
    protected void onPerchTakeoff() {
        this.scare(40);

        this.playSound(ReAnimalSoundEvents.PIGEON_TAKEOFF, 1F, 1F);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        var navigation = new FlyingPathNavigation(this, level);

        navigation.setCanOpenDoors(false);
        navigation.setCanFloat(true);

        return navigation;
    }

    @Override
    protected void customServerAiStep() {
        var serverLevel = (ServerLevel) this.level();

        if (this.wasInWater != this.isInWater()) {
            this.wasInWater = this.isInWater();
            this.updateMoveControl();
        }

        this.tickScared(serverLevel);

        if (!this.isPerched()) {
            PigeonAI.updateActivity(this);

            this.getBrain().tick(serverLevel, this);
        }

        super.customServerAiStep();
    }

    @Override
    public void aiStep() {
        var wasOnGround = this.onGround() && !this.isPerched();

        super.aiStep();

        if (!this.level().isClientSide() && wasOnGround && !this.onGround() && this.isScared() && !this.isBaby())
            this.playSound(ReAnimalSoundEvents.PIGEON_TAKEOFF, 1F, 1F);

        if (!this.onGround() && !this.isPerched()) {
            var motion = this.getDeltaMovement();

            if (motion.y < -0.1D)
                this.setDeltaMovement(motion.x, -0.1D, motion.z);
        }

        if (!this.level().isClientSide() && !this.onGround() && !this.isPerched() && !this.isInWater() && --this.droppingTicks <= 0) {
            this.droppingTicks = DROPPING_INTERVAL_MIN + this.random.nextInt(DROPPING_INTERVAL_MAX - DROPPING_INTERVAL_MIN);

            var dropping = ReAnimalEntities.PIGEON_DROPPING.create(this.level());

            if (dropping == null)
                return;

            var behind = Vec3.directionFromRotation(0F, this.yBodyRot).scale(-0.3D);

            dropping.setPos(this.getX() + behind.x, this.getY() + 0.1D, this.getZ() + behind.z);
            dropping.setDeltaMovement(Vec3.ZERO);
            dropping.setOwner(this);

            this.level().addFreshEntity(dropping);
        }

        if (this.isPecking()) {
            var bodyYaw = this.getYRot();

            this.yBodyRot = bodyYaw;
            this.yHeadRot = bodyYaw;

            this.setXRot(0F);
        }

        if (this.level().isClientSide()) {
            if (this.onGround() && !this.isPerched() && !this.isScared() && this.getDeltaMovement().horizontalDistanceSqr() < 0.0001D) {
                if (peckTicks > 0)
                    peckTicks--;
                else if (peckCooldown > 0)
                    peckCooldown--;
                else {
                    if (this.random.nextInt(120) == 0) {
                        peckTicks = 60;
                        peckCooldown = 40 + this.random.nextInt(60);
                    }
                }
            } else
                peckTicks = 0;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("eggTime", this.eggTime);
        tag.putInt("variant", this.getVariant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.eggTime = tag.contains("eggTime") ? tag.getInt("eggTime") : this.random.nextInt(6000) + 6000;

        this.setVariant(tag.contains("variant") ? tag.getInt("variant") : this.getVariant());

        this.updateMoveControl();
    }

    @Override
    public void tick() {
        super.tick();

        var level = this.level();

        if (level.isClientSide())
            return;

        this.tickEggLaying();

        if (this.scaredTicks > 0 && --this.scaredTicks == 0)
            this.getEntityData().set(SCARED, false);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (PigeonEntity.this.isPecking())
                    return;

                super.clientTick();
            }
        };
    }

    private void tickScared(ServerLevel level) {
        var threat = BrainUtil.findNearbyThreat(level, this, 7D, 3D, this::isScaredBy);

        if (threat == null)
            return;

        if (!this.isScared() && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING))
            this.getBrain().stopAll(level, this);

        this.scare(100);

        if (!this.isPerched() && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING) && this.getNavigation().isDone()) {
            var flightDirection = this.getDeltaMovement().multiply(1, 0, 1).normalize();
            var awayFromThreat = this.position().subtract(threat.position()).multiply(1D, 0D, 1D).normalize();

            if (flightDirection.dot(awayFromThreat) < 0D)
                flightDirection = flightDirection.scale(-1D);

            flightDirection = awayFromThreat.scale(0.5D).add(flightDirection.scale(0.5D)).normalize();

            var center = this.position().add(flightDirection.scale(16));
            var ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(center));
            var target = Vec3.atCenterOf(ground);

            this.getNavigation().moveTo(target.x, target.y, target.z, 1D);

            this.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, 1F, 0));
        }
    }

    public void updateMoveControl() {
        if (this.isBaby() || this.isInWater()) {
            this.moveControl = new MoveControl(this);
            this.navigation = new GroundPathNavigation(this, this.level());
        } else {
            this.moveControl = new FlyingMoveControl(this, 10, false);
            this.navigation = new FlyingPathNavigation(this, this.level());
        }

        this.setNoGravity(false);
        this.setYya(0F);
        this.setZza(0F);
        this.setXRot(0F);

        this.getNavigation().setCanFloat(true);
    }

    @Override
    public void setAge(int age) {
        var wasBaby = this.isBaby();

        super.setAge(age);

        if (wasBaby != this.isBaby())
            this.updateMoveControl();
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
    protected Brain.Provider<PigeonEntity> brainProvider() {
        return PigeonAI.BRAIN_PROVIDER;
    }

    @Override
    protected Brain<PigeonEntity> makeBrain(Dynamic<?> dynamic) {
        return PigeonAI.makeBrain(this.brainProvider().makeBrain(dynamic));
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<PigeonEntity> getBrain() {
        return (Brain<PigeonEntity>) super.getBrain();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.PIGEON_FOOD);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (!this.onGround() && !this.isPerched())
            return null;

        return this.isBaby() ? ReAnimalSoundEvents.PIGEON_IDLE_BABY : ReAnimalSoundEvents.PIGEON_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ReAnimalSoundEvents.PIGEON_HURT_BABY : ReAnimalSoundEvents.PIGEON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isBaby() ? ReAnimalSoundEvents.PIGEON_DEATH_BABY : ReAnimalSoundEvents.PIGEON_DEATH;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        var baby = ReAnimalEntities.PIGEON.create(level);

        if (baby != null) {
            baby.setBaby(true);
            baby.updateMoveControl();
        }

        return baby;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::mainPredicate));
    }

    public boolean isScaredBy(LivingEntity entity) {
        if (!this.getBoundingBox().inflate(7F, 3F, 7F).intersects(entity.getBoundingBox()))
            return false;
        else if (this.getLastHurtByMob() == entity)
            return true;
        else if (entity instanceof Mob mob)
            return mob.getTarget() == this;
        else if (entity instanceof Player player)
            return !player.isSpectator() && player != this.getLeashHolder() && (player.isSprinting() || player.isPassenger());
        else
            return false;
    }

    private PlayState mainPredicate(AnimationState<PigeonEntity> state) {
        var controller = state.getController();
        var entity = state.getAnimatable();

        var baby = entity.isBaby();

        if (entity.isPerched())
            controller.setAnimation(baby ? BABY_IDLE : IDLE);
        else if (!entity.onGround() && !baby)
            controller.setAnimation(FLY);
        else if (entity.onGround() && WalkAnimation.isMoving(entity))
            controller.setAnimation(baby ? BABY_WALK : WALK);
        else if (entity.isPecking())
            controller.setAnimation(baby ? BABY_PECK : PECK);
        else
            controller.setAnimation(baby ? BABY_IDLE : IDLE);

        return PlayState.CONTINUE;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FLYING_SPEED, 0.5D)
                .add(Attributes.FOLLOW_RANGE, 16D);
    }

    @Override
    public int getEggTime() {
        return this.eggTime;
    }

    private void tickEggLaying() {
        if (this.level().isClientSide() || !this.isEggTimerActive())
            return;

        this.eggTime = Math.max(0, this.eggTime - 1);

        if (this.eggTime > 0 || (!this.onGround() && !this.isPerched()))
            return;

        this.playSound(SoundEvents.CHICKEN_EGG, 1F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1F);

        this.spawnAtLocation(ReAnimalItems.PIGEON_EGG);

        this.gameEvent(GameEvent.ENTITY_PLACE, this);

        this.eggTime = this.random.nextInt(6000) + 6000;
    }
}

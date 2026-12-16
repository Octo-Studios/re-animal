package it.hurts.shatterbyte.reanimal.common.entity.vulture;

import com.mojang.serialization.Dynamic;
import it.hurts.shatterbyte.reanimal.common.entity.EggLayingBird;
import it.hurts.shatterbyte.reanimal.common.entity.WalkAnimation;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSpawnPlacements;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class VultureEntity extends Animal implements GeoEntity, EggLayingBird {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.vulture.idle");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("animation.vulture.fly");
    private static final RawAnimation GLIDE = RawAnimation.begin().thenLoop("animation.vulture.gliding");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.vulture.walk");

    private static final RawAnimation BABY_IDLE = RawAnimation.begin().thenLoop("animation.vulture_baby.idle");
    private static final RawAnimation BABY_WALK = RawAnimation.begin().thenLoop("animation.vulture_baby.walk");
    private static final RawAnimation BABY_FLUTTER = RawAnimation.begin().thenLoop("animation.vulture_baby.flutter");

    private static final EntityDataAccessor<Boolean> CIRCLING = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> GLIDING = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int eggTime = this.random.nextInt(6000) + 6000;

    private boolean wasInWater;

    private float bank;
    private float previousBank;

    public VultureEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);

        this.updateMoveControl();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return this.isBaby()
                ? EntityDimensions.scalable(0.36F, 0.61F)
                : super.getDimensions(pose);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        return this.isBaby() ? 0.56F : super.getStandingEyeHeight(pose, dimensions);
    }

    @Override
    public void aiStep() {
        super.aiStep();

        this.tickEggLaying();

        if (this.level().isClientSide()) {
            this.previousBank = this.bank;
            this.bank = Mth.lerp(0.15F, this.bank, this.isGliding() && !this.onGround()
                    ? Mth.clamp(Mth.wrapDegrees(this.getYRot() - this.yRotO) * -6F, -25F, 25F)
                    : 0F);
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(CIRCLING, false);
        this.entityData.define(GLIDING, false);
    }

    public boolean isCircling() {
        return this.getEntityData().get(CIRCLING);
    }

    public void setCircling(boolean circling) {
        this.getEntityData().set(CIRCLING, circling);
    }

    public boolean isGliding() {
        return this.getEntityData().get(GLIDING);
    }

    public void setGliding(boolean gliding) {
        this.getEntityData().set(GLIDING, gliding);
    }

    public float getBank(float partialTick) {
        return Mth.lerp(partialTick, this.previousBank, this.bank);
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isCircling() && this.isControlledByLocalInstance())
            this.move(MoverType.SELF, this.getDeltaMovement());
        else
            super.travel(input);
    }

    @Override
    protected void customServerAiStep() {
        var serverLevel = (ServerLevel) this.level();

        if (this.wasInWater != this.isInWater()) {
            this.wasInWater = this.isInWater();
            this.updateMoveControl();
        }

        ((Brain<VultureEntity>) this.getBrain()).tick(serverLevel, this);

        VultureAI.updateActivity(this);

        super.customServerAiStep();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("eggTime", this.eggTime);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.eggTime = tag.contains("eggTime") ? tag.getInt("eggTime") : this.eggTime;

        this.updateMoveControl();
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
    protected Brain.Provider<VultureEntity> brainProvider() {
        return VultureAI.BRAIN_PROVIDER;
    }

    @Override
    protected Brain<VultureEntity> makeBrain(Dynamic<?> dynamic) {
        return VultureAI.makeBrain(this.brainProvider().makeBrain(dynamic));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.VULTURE_FOOD);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ReAnimalSoundEvents.VULTURE_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ReAnimalSoundEvents.VULTURE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ReAnimalSoundEvents.VULTURE_DEATH;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        var baby = ReAnimalEntities.VULTURE.create(level);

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
    public int getEggTime() {
        return this.eggTime;
    }

    private void tickEggLaying() {
        if (this.level().isClientSide() || !this.isEggTimerActive())
            return;

        this.eggTime = Math.max(0, this.eggTime - 1);

        if (this.eggTime > 0 || !this.onGround())
            return;

        this.playSound(SoundEvents.CHICKEN_EGG, 1F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1F);

        this.spawnAtLocation(ReAnimalItems.VULTURE_EGG);

        this.gameEvent(GameEvent.ENTITY_PLACE, this);

        this.eggTime = this.random.nextInt(6000) + 6000;
    }

    private PlayState mainPredicate(AnimationState<VultureEntity> state) {
        var controller = state.getController();
        var entity = state.getAnimatable();

        if (entity.isBaby()) {
            if (!entity.onGround())
                controller.setAnimation(BABY_FLUTTER);
            else
                controller.setAnimation(WalkAnimation.isMoving(entity) ? BABY_WALK : BABY_IDLE);
        } else if (!entity.onGround())
            controller.setAnimation(entity.isGliding() ? GLIDE : FLY);
        else
            controller.setAnimation(WalkAnimation.isMoving(entity) ? WALK : IDLE);

        return PlayState.CONTINUE;
    }

    public static boolean checkVultureSpawnRules(EntityType<VultureEntity> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return ReAnimalSpawnPlacements.canSpawnOn(ReAnimalTags.Blocks.VULTURES_SPAWNABLE_ON, level, pos);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10D)
                .add(Attributes.MOVEMENT_SPEED, 0.17D)
                .add(Attributes.FLYING_SPEED, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 16D)
                .add(Attributes.ATTACK_DAMAGE, 3D);
    }
}

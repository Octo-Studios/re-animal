package it.hurts.shatterbyte.reanimal.common.entity.hippopotamus;

import com.mojang.serialization.Dynamic;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.WalkAnimation;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Unit;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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

import java.util.function.IntFunction;

public class HippopotamusEntity extends Animal implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.hippopotamus.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.hippopotamus.walk");
    private static final RawAnimation LAYING = RawAnimation.begin().then("animation.hippopotamus.laying", LoopType.PLAY_ONCE);
    private static final RawAnimation IDLE_LAY = RawAnimation.begin().thenLoop("animation.hippopotamus.idle_lay");
    private static final RawAnimation GETTING_UP = RawAnimation.begin().then("animation.hippopotamus.getting_up", LoopType.PLAY_ONCE);

    private static final RawAnimation BABY_IDLE = RawAnimation.begin().thenLoop("animation.hippopotamus_baby.idle");
    private static final RawAnimation BABY_WALK = RawAnimation.begin().thenLoop("animation.hippopotamus_baby.walk");
    private static final RawAnimation BABY_LAYING = RawAnimation.begin().then("animation.hippopotamus_baby.laying", LoopType.PLAY_ONCE);
    private static final RawAnimation BABY_IDLE_LAY = RawAnimation.begin().thenLoop("animation.hippopotamus_baby.idle_lay");
    private static final RawAnimation BABY_GETTING_UP = RawAnimation.begin().then("animation.hippopotamus_baby.getting_up", LoopType.PLAY_ONCE);

    private static final RawAnimation ATTACK_1 = RawAnimation.begin().then("animation.hippopotamus.attack_1", LoopType.PLAY_ONCE);
    private static final RawAnimation ATTACK_2 = RawAnimation.begin().then("animation.hippopotamus.attack_2", LoopType.PLAY_ONCE);

    private static final RawAnimation[] ATTACKS = new RawAnimation[]{ATTACK_1, ATTACK_2};

    private static final EntityDataAccessor<Boolean> ATTACKING = SynchedEntityData.defineId(HippopotamusEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> LAY_STATE = SynchedEntityData.defineId(HippopotamusEntity.class, EntityDataSerializers.INT);

    private static final int LAY_TRANSITION_TICKS = 15;

    public static final UniformInt LAY_DURATION = UniformInt.of(200, 400);
    private static final UniformInt LAY_COOLDOWN = UniformInt.of(200, 400);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int attackAnimationTicks;

    public int layTime;
    public int layCooldown;

    public HippopotamusEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);

        this.setMaxUpStep(1.1F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);

        if (LAY_STATE.equals(accessor))
            this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        var dimensions = this.isBaby()
                ? EntityDimensions.scalable(0.45F, 0.6F)
                : super.getDimensions(pose);

        return dimensions.scale(1F, this.getLayState() == LayState.LAYING ? 0.72F : 1F);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions dimensions) {
        if (this.isBaby())
            return 0.55F * (this.getLayState() == LayState.LAYING ? 0.72F : 1F);

        return super.getStandingEyeHeight(pose, dimensions);
    }

    @Override
    public void travel(Vec3 input) {
        super.travel(this.isInWater() && !this.onGround() ? Vec3.ZERO : input);
    }

    @Override
    public int getMaxAirSupply() {
        return 6000;
    }

    public boolean isAttacking() {
        return this.entityData.get(ATTACKING);
    }

    public void setAttacking(boolean attacking) {
        this.entityData.set(ATTACKING, attacking);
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

    public void startAttackAnimation() {
        this.attackAnimationTicks = HippopotamusAI.ATTACK_ANIMATION_TICKS;

        this.setAttacking(true);
    }

    @Override
    protected boolean shouldStayCloseToLeashHolder() {
        return !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING) && !this.isLaying() && !this.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET);
    }

    @Override
    protected void customServerAiStep() {
        var serverLevel = (ServerLevel) this.level();

        var brain = this.getBrain();
        var lastAttacker = this.getLastHurtByMob();

        if (lastAttacker != null && HippopotamusAI.isValidTarget(this, lastAttacker))
            brain.setMemory(MemoryModuleType.ATTACK_TARGET, lastAttacker);

        brain.getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent(target -> {
            if (!HippopotamusAI.isValidTarget(this, target) || HippopotamusAI.isHoldingFavoriteFood(target)) {
                brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
                brain.eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
            }
        });

        brain.tick(serverLevel, this);

        HippopotamusAI.updateActivity(this);

        super.customServerAiStep();
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.isLaying()) {
            this.setXRot(0);
            this.xRotO = 0;

            this.yHeadRot = this.yBodyRot;
            this.yHeadRotO = this.yBodyRotO;
        }

        if (!this.level().isClientSide() && this.attackAnimationTicks > 0) {
            this.attackAnimationTicks--;

            if (this.attackAnimationTicks == 0 && this.isAttacking())
                this.setAttacking(false);
        }

        if (!this.level().isClientSide() && this.isLaying())
            this.getNavigation().stop();
    }

    @Override
    protected Brain.Provider<HippopotamusEntity> brainProvider() {
        return HippopotamusAI.BRAIN_PROVIDER;
    }

    @Override
    protected Brain<HippopotamusEntity> makeBrain(Dynamic<?> dynamic) {
        return HippopotamusAI.makeBrain(this.brainProvider().makeBrain(dynamic));
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<HippopotamusEntity> getBrain() {
        return (Brain<HippopotamusEntity>) super.getBrain();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.HIPPOPOTAMUS_FOOD);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ReAnimalSoundEvents.HIPPOPOTAMUS_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ReAnimalSoundEvents.HIPPOPOTAMUS_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ReAnimalSoundEvents.HIPPOPOTAMUS_DEATH;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        var directEntity = source.getDirectEntity();

        if (directEntity instanceof AbstractArrow && source.is(DamageTypeTags.IS_PROJECTILE))
            return true;

        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return BrainUtil.isWithinMeleeAttackRange(this, target);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(ATTACKING, false);
        this.entityData.define(LAY_STATE, LayState.STANDING.getId());
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        var baby = ReAnimalEntities.HIPPOPOTAMUS.create(level);

        if (baby != null)
            baby.setBaby(true);

        return baby;
    }

    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal partner) {
        this.finalizeSpawnChildFromBreeding(level, partner, null);

        this.getBrain().setMemory(MemoryModuleType.IS_PREGNANT, Unit.INSTANCE);
    }

    @Override
    public boolean canFallInLove() {
        return super.canFallInLove() && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PREGNANT);
    }

    boolean canBite(LivingEntity target) {
        return this.isWithinMeleeAttackRange(target) && this.hasLineOfSight(target);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        return !this.isBaby() && super.doHurtTarget(target);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::mainPredicate));
        controllers.add(new AnimationController<>(this, "attack", 5, this::attackPredicate));
    }

    private PlayState mainPredicate(AnimationState<HippopotamusEntity> state) {
        var controller = state.getController();

        var baby = this.isBaby();

        switch (this.getLayState()) {
            case LAYING_DOWN -> controller.setAnimation(baby ? BABY_LAYING : LAYING);
            case LAYING -> controller.setAnimation(baby ? BABY_IDLE_LAY : IDLE_LAY);
            case GETTING_UP -> controller.setAnimation(baby ? BABY_GETTING_UP : GETTING_UP);
            case STANDING -> {
                if (WalkAnimation.isMoving(this))
                    controller.setAnimation(baby ? BABY_WALK : WALK);
                else
                    controller.setAnimation(baby ? BABY_IDLE : IDLE);
            }
        }

        return PlayState.CONTINUE;
    }

    private PlayState attackPredicate(AnimationState<HippopotamusEntity> state) {
        if (this.isBaby())
            return PlayState.STOP;

        var controller = state.getController();

        if (this.isAttacking()) {
            this.setAttacking(false);

            controller.forceAnimationReset();
            controller.setAnimation(Util.getRandom(ATTACKS, this.getRandom()));
        }

        return PlayState.CONTINUE;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FOLLOW_RANGE, 16D)
                .add(Attributes.ATTACK_DAMAGE, 10D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("LayState", this.entityData.get(LAY_STATE));
        tag.putInt("LayTime", this.layTime);
        tag.putInt("LayCooldown", this.layCooldown);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.setLayState(LayState.byId(tag.getInt("LayState")));

        this.layTime = tag.getInt("LayTime");

        this.layCooldown = tag.getInt("LayCooldown");
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (HippopotamusEntity.this.isLaying())
                    return;

                super.clientTick();
            }
        };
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
                && !this.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
                && !this.getBrain().hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER)
                && !this.isInLove()
                && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PREGNANT)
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
}

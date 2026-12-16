package it.hurts.shatterbyte.reanimal.common.entity.meerkat;

import com.mojang.serialization.Dynamic;
import it.hurts.shatterbyte.reanimal.common.entity.WalkAnimation;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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

public class MeerkatEntity extends Animal implements GeoEntity {
    private static final RawAnimation ADULT_IDLE = RawAnimation.begin().thenLoop("animation.meerkat.idle");
    private static final RawAnimation ADULT_WALK = RawAnimation.begin().thenLoop("animation.meerkat.walk");
    private static final RawAnimation ADULT_ASCEND = RawAnimation.begin().then("animation.meerkat.ascend", LoopType.PLAY_ONCE);
    private static final RawAnimation ADULT_STANDING = RawAnimation.begin().thenLoop("animation.meerkat.standing");
    private static final RawAnimation ADULT_DESCEND = RawAnimation.begin().then("animation.meerkat.descend", LoopType.PLAY_ONCE);

    private static final RawAnimation BABY_IDLE = RawAnimation.begin().thenLoop("animation.meerkat_baby.idle");
    private static final RawAnimation BABY_WALK = RawAnimation.begin().thenLoop("animation.meerkat_baby.walk");
    private static final RawAnimation BABY_ASCEND = RawAnimation.begin().then("animation.meerkat_baby.ascend", LoopType.PLAY_ONCE);
    private static final RawAnimation BABY_STANDING = RawAnimation.begin().thenLoop("animation.meerkat_baby.standing");
    private static final RawAnimation BABY_DESCEND = RawAnimation.begin().then("animation.meerkat_baby.descend", LoopType.PLAY_ONCE);

    private static final EntityDataAccessor<Integer> STAND_STATE = SynchedEntityData.defineId(MeerkatEntity.class, EntityDataSerializers.INT);

    private static final int STAND_TRANSITION_TICKS = 10;
    private static final double STAND_PLAYER_RADIUS = 6D;
    private static final int STAND_DURATION_MIN = 60;
    private static final int STAND_DURATION_MAX = 160;
    private static final int STAND_COOLDOWN_MIN = 200;
    private static final int STAND_COOLDOWN_MAX = 600;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int standTransitionTicks;
    private int standTicks;
    private int standCooldownTicks;

    public MeerkatEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);

        this.getNavigation().setCanFloat(true);

        this.standCooldownTicks = Mth.randomBetweenInclusive(this.random, STAND_COOLDOWN_MIN, STAND_COOLDOWN_MAX);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);

        if (STAND_STATE.equals(accessor))
            this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(1F, this.getStandState() == StandState.STANDING ? 1.5F : 1F);
    }

    @Override
    protected void customServerAiStep() {
        var serverLevel = (ServerLevel) this.level();

        var level = this.level();

        ((Brain<MeerkatEntity>) this.getBrain()).tick(serverLevel, this);

        MeerkatAI.updateActivity(this);

        super.customServerAiStep();
    }

    @Override
    protected Brain.Provider<MeerkatEntity> brainProvider() {
        return MeerkatAI.BRAIN_PROVIDER;
    }

    @Override
    protected Brain<MeerkatEntity> makeBrain(Dynamic<?> dynamic) {
        return MeerkatAI.makeBrain(this.brainProvider().makeBrain(dynamic));
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (this.level() instanceof ServerLevel level)
            this.tickStanding(level);

        if (this.getStandState() != StandState.ON_ALL_FOURS) {
            this.setJumping(false);

            this.zza = 0F;
            this.xxa = 0F;

            if (this.onGround())
                this.setDeltaMovement(0D, this.getDeltaMovement().y, 0D);
        }
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.MEERKAT_FOOD);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ReAnimalSoundEvents.MEERKAT_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ReAnimalSoundEvents.MEERKAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ReAnimalSoundEvents.MEERKAT_DEATH;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        var baby = ReAnimalEntities.MEERKAT.create(level);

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
            if (this.getStandState() != StandState.ON_ALL_FOURS) {
                this.setStandState(StandState.DESCENDING);
                this.standTransitionTicks = STAND_TRANSITION_TICKS;
            }

            this.getBrain().setMemory(MemoryModuleType.IS_PANICKING, true);

            MeerkatAI.updateActivity(this);
        }

        return result;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    protected boolean shouldStayCloseToLeashHolder() {
        return !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(STAND_STATE, StandState.ON_ALL_FOURS.getId());
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::mainPredicate));
    }

    private PlayState mainPredicate(AnimationState<MeerkatEntity> state) {
        var controller = state.getController();

        var idle = this.isBaby() ? BABY_IDLE : ADULT_IDLE;
        var walk = this.isBaby() ? BABY_WALK : ADULT_WALK;

        var ascend = this.isBaby() ? BABY_ASCEND : ADULT_ASCEND;
        var standing = this.isBaby() ? BABY_STANDING : ADULT_STANDING;
        var descend = this.isBaby() ? BABY_DESCEND : ADULT_DESCEND;

        switch (this.getStandState()) {
            case ASCENDING -> controller.setAnimation(ascend);
            case STANDING -> controller.setAnimation(standing);
            case DESCENDING -> controller.setAnimation(descend);
            case ON_ALL_FOURS -> {
                if (WalkAnimation.isMoving(this))
                    controller.setAnimation(walk);
                else
                    controller.setAnimation(idle);
            }
        }

        return PlayState.CONTINUE;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FOLLOW_RANGE, 8D);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("StandState", this.entityData.get(STAND_STATE));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.setStandState(StandState.byId(tag.getInt("StandState")));
    }

    private boolean shouldStand() {
        if (this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING) || !this.onGround() || this.isInWater() || this.isLeashed()) {
            this.standTicks = 0;

            return false;
        }

        if (this.standTicks > 0) {
            this.standTicks--;

            if (this.standTicks == 0)
                this.standCooldownTicks = Mth.randomBetweenInclusive(this.random, STAND_COOLDOWN_MIN, STAND_COOLDOWN_MAX);

            return this.standTicks > 0;
        }

        if (this.standCooldownTicks > 0) {
            this.standCooldownTicks--;

            return false;
        }

        if (this.getStandState() != StandState.ON_ALL_FOURS)
            return false;

        this.standTicks = Mth.randomBetweenInclusive(this.random, STAND_DURATION_MIN, STAND_DURATION_MAX);

        return true;
    }

    private void tickStanding(ServerLevel level) {
        this.updateStandState(this.shouldStand());

        if (this.getStandState() == StandState.ON_ALL_FOURS)
            return;

        this.getNavigation().stop();

        var brain = this.getBrain();

        brain.eraseMemory(MemoryModuleType.WALK_TARGET);

        var targetPlayer = level.getNearestPlayer(this, STAND_PLAYER_RADIUS);

        if (targetPlayer != null) {
            brain.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(targetPlayer, true));

            this.getLookControl().setLookAt(targetPlayer, 8F, 0F);
        } else
            brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
    }

    public StandState getStandState() {
        return StandState.byId(this.entityData.get(STAND_STATE));
    }

    public void setStandState(StandState state) {
        this.entityData.set(STAND_STATE, state.getId());
    }

    private void updateStandState(boolean shouldStand) {
        var standState = this.getStandState();

        if (shouldStand) {
            if (standState == StandState.ON_ALL_FOURS || standState == StandState.DESCENDING) {
                this.setStandState(StandState.ASCENDING);
                this.standTransitionTicks = STAND_TRANSITION_TICKS;
            }
        } else if (standState == StandState.STANDING || standState == StandState.ASCENDING) {
            this.setStandState(StandState.DESCENDING);
            this.standTransitionTicks = STAND_TRANSITION_TICKS;
        }

        standState = this.getStandState();

        if (standState == StandState.ASCENDING || standState == StandState.DESCENDING) {
            if (this.standTransitionTicks > 0)
                this.standTransitionTicks--;

            if (this.standTransitionTicks == 0) {
                if (standState == StandState.ASCENDING)
                    this.setStandState(StandState.STANDING);
                else
                    this.setStandState(StandState.ON_ALL_FOURS);
            }
        }
    }

    public enum StandState {
        ON_ALL_FOURS(0),
        ASCENDING(1),
        STANDING(2),
        DESCENDING(3);

        private static final IntFunction<StandState> BY_ID = ByIdMap.continuous(StandState::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

        private final int id;

        StandState(int id) {
            this.id = id;
        }

        public int getId() { return this.id; }

        public static StandState byId(int id) {
            return BY_ID.apply(id);
        }
    }
}

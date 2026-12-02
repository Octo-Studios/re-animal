package it.hurts.shatterbyte.reanimal.common.entity.capybara;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.*;
import com.geckolib.animation.object.LoopType;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.Vec3;

import java.util.function.IntFunction;

public class CapybaraEntity extends TamableAnimal implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.capybara.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.capybara.walk");
    private static final RawAnimation IDLE_SIT = RawAnimation.begin().thenLoop("animation.capybara.idle_sit");
    private static final RawAnimation SIT_DOWN = RawAnimation.begin().then("animation.capybara.sitting", LoopType.PLAY_ONCE).thenLoop("animation.capybara.idle_sit");
    private static final RawAnimation GETTING_UP = RawAnimation.begin().then("animation.capybara.getting_up", LoopType.PLAY_ONCE);
    private static final RawAnimation BABY_IDLE = RawAnimation.begin().thenLoop("animation.capybara_baby.idle");
    private static final RawAnimation BABY_WALK = RawAnimation.begin().thenLoop("animation.capybara_baby.walk");
    private static final RawAnimation BABY_IDLE_SIT = RawAnimation.begin().thenLoop("animation.capybara_baby.idle_sit");
    private static final RawAnimation BABY_SIT_DOWN = RawAnimation.begin().then("animation.capybara_baby.sitting", LoopType.PLAY_ONCE).thenLoop("animation.capybara_baby.idle_sit");
    private static final RawAnimation BABY_GETTING_UP = RawAnimation.begin().then("animation.capybara_baby.getting_up", LoopType.PLAY_ONCE);

    private static final EntityDataAccessor<Integer> SIT_STATE = SynchedEntityData.defineId(CapybaraEntity.class, EntityDataSerializers.INT);

    private static final int SIT_TRANSITION_TICKS = 10;
    private static final int STAND_TRANSITION_TICKS = 5;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int sitTransitionTicks;
    private int dismountDelay;

    public CapybaraEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);

        this.getNavigation().setCanFloat(true);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);

        if (SIT_STATE.equals(accessor))
            this.refreshDimensions();
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        return super.getDefaultDimensions(pose).scale(1F, this.getSitState() == SitState.SITTING ? 1.1F : 1F);
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        ((Brain<CapybaraEntity>) this.getBrain()).tick(serverLevel, this);

        CapybaraAI.updateActivity(this);

        super.customServerAiStep(serverLevel);
    }

    @Override
    protected Brain<CapybaraEntity> makeBrain(Brain.Packed packed) {
        return CapybaraAI.BRAIN_PROVIDER.makeBrain(this, packed);
    }

    public boolean canRideAdult(CapybaraEntity adult) {
        return this.isBaby() && this.isInWater() && !this.isPassenger() && !this.isVehicle()
                && this.boardingCooldown == 0 && this.hurtTime == 0 && this.getSitState() == SitState.STANDING
                && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
                && adult.isInWater() && adult.canCarryBaby() && !adult.isVehicle();
    }

    private boolean canCarryBaby() {
        return !this.isBaby() && this.isAlive() && !this.isPassenger()
                && this.hurtTime == 0 && this.getSitState() == SitState.STANDING
                && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
    }

    @Override
    public boolean canControlVehicle() {
        return false;
    }

    @Override
    protected boolean isImmobile() {
        return this.getVehicle() instanceof CapybaraEntity || super.isImmobile();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return passenger instanceof CapybaraEntity ? new Vec3(0D, 15.5D / 16D, 0D)
                : super.getPassengerAttachmentPoint(passenger, dimensions, scale);
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide() && this.getVehicle() instanceof CapybaraEntity adult) {
            if (!this.isBaby() || this.hurtTime > 0 || this.getSitState() != SitState.STANDING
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

        if (this.getVehicle() instanceof CapybaraEntity adult) {
            this.setYRot(adult.yBodyRot);
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
            this.setXRot(0F);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide())
            this.tickSitTransition();

        if (this.getSitState() != SitState.STANDING) {
            if (!this.level().isClientSide()) {
                this.getNavigation().stop();

                this.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            }

            this.setJumping(false);

            this.zza = 0F;
            this.xxa = 0F;

            if (this.onGround())
                this.setDeltaMovement(0D, this.getDeltaMovement().y, 0D);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        var level = this.level();
        var held = player.getItemInHand(hand);
        var ball = this.getMainHandItem();

        if (!ball.isEmpty()) {
            if (!level.isClientSide()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);

                if (!player.addItem(ball))
                    this.spawnAtLocation((ServerLevel) level, ball);
            }

            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        var data = held.get(DataComponents.CUSTOM_MODEL_DATA);

        if (held.is(ReAnimalItems.BALL) && data != null && data.strings().size() == 4
                && data.strings().stream().allMatch(color -> color.equals(DyeColor.ORANGE.getName()))) {
            if (!level.isClientSide()) {
                this.setItemSlot(EquipmentSlot.MAINHAND, held.copyWithCount(1));
                this.setGuaranteedDrop(EquipmentSlot.MAINHAND);

                if (!player.getAbilities().instabuild)
                    held.shrink(1);
            }

            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        if (this.isFood(held)) {
            if (!this.isTame()) {
                if (!level.isClientSide()) {
                    if (!player.getAbilities().instabuild)
                        held.shrink(1);

                    if (this.random.nextInt(3) == 0) {
                        this.tame(player);

                        this.setTarget(null);

                        this.getNavigation().stop();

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

            return super.mobInteract(player, hand);
        }

        if (hand == InteractionHand.MAIN_HAND && this.isTame() && this.isOwnedBy(player)) {
            if (level.isClientSide())
                this.setSitState(this.isSittingDownOrSitting() ? SitState.GETTING_UP : SitState.SITTING_DOWN);
            else
                this.toggleSitting();

            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    public void toggleSitting() {
        this.setSitting(!this.isSittingDownOrSitting());
    }

    private boolean isSittingDownOrSitting() {
        return this.getSitState() == SitState.SITTING_DOWN || this.getSitState() == SitState.SITTING;
    }

    private void setSitting(boolean sitting) {
        this.setOrderedToSit(sitting);
        this.setInSittingPose(sitting);
        this.setSitState(sitting ? SitState.SITTING_DOWN : SitState.GETTING_UP);

        this.sitTransitionTicks = SIT_TRANSITION_TICKS;

        this.getNavigation().stop();

        this.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    private void tickSitTransition() {
        var state = this.getSitState();

        if (state != SitState.SITTING_DOWN && state != SitState.GETTING_UP)
            return;

        if (this.sitTransitionTicks > 0)
            this.sitTransitionTicks--;

        if (this.sitTransitionTicks > 0)
            return;

        this.setSitState(state == SitState.SITTING_DOWN ? SitState.SITTING : SitState.STANDING);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.CAPYBARA_FOOD);
    }

    @Override
    public boolean canMate(Animal other) {
        return !this.isOrderedToSit() && super.canMate(other);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ReAnimalSoundEvents.CAPYBARA_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ReAnimalSoundEvents.CAPYBARA_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ReAnimalSoundEvents.CAPYBARA_DEATH;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        var baby = ReAnimalEntities.CAPYBARA.create(level, EntitySpawnReason.BREEDING);

        if (baby != null) {
            baby.setBaby(true);

            var thisOwnerRef = this.isTame() ? this.getOwnerReference() : null;
            var otherOwnerRef = partner instanceof CapybaraEntity other && other.isTame() ? other.getOwnerReference() : null;

            var ownerRef = thisOwnerRef;

            if (thisOwnerRef != null && otherOwnerRef != null)
                ownerRef = thisOwnerRef.getUUID().equals(otherOwnerRef.getUUID()) || this.random.nextBoolean() ? thisOwnerRef : otherOwnerRef;
            else if (ownerRef == null)
                ownerRef = otherOwnerRef;

            if (ownerRef != null) {
                baby.setOwnerReference(ownerRef);
                baby.setTame(true, true);
            }
        }

        return baby;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        var result = super.hurtServer(level, source, amount);

        if (result && !this.isOrderedToSit()) {
            this.getBrain().setMemory(MemoryModuleType.IS_PANICKING, true);

            CapybaraAI.updateActivity(this);
        }

        return result;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);

        builder.define(SIT_STATE, SitState.STANDING.getId());
    }

    @Override
    public void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);

        this.setSitState(this.isOrderedToSit() ? SitState.SITTING : SitState.STANDING);
    }

    public SitState getSitState() {
        return SitState.byId(this.getEntityData().get(SIT_STATE));
    }

    public void setSitState(SitState state) {
        this.getEntityData().set(SIT_STATE, state.getId());
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("main", 5, this::mainPredicate));
    }

    private PlayState mainPredicate(AnimationTest<CapybaraEntity> state) {
        var controller = state.controller();
        var baby = this.isBaby();
        var sitDown = baby ? BABY_SIT_DOWN : SIT_DOWN;
        var idleSit = baby ? BABY_IDLE_SIT : IDLE_SIT;

        controller.setTransitionTicks(this.getSitState() == SitState.STANDING ? STAND_TRANSITION_TICKS : 0);

        if (this.getVehicle() instanceof CapybaraEntity) {
            controller.setAnimation(idleSit);

            return PlayState.CONTINUE;
        }

        switch (this.getSitState()) {
            case SITTING_DOWN -> controller.setAnimation(sitDown);
            case SITTING -> controller.setAnimation(controller.getCurrentRawAnimation() == sitDown ? sitDown : idleSit);
            case GETTING_UP -> controller.setAnimation(baby ? BABY_GETTING_UP : GETTING_UP);
            case STANDING -> {
                if (state.isMoving())
                    controller.setAnimation(baby ? BABY_WALK : WALK);
                else
                    controller.setAnimation(baby ? BABY_IDLE : IDLE);
            }
        }

        return PlayState.CONTINUE;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.TEMPT_RANGE, 10D)
                .add(Attributes.MAX_HEALTH, 20D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FOLLOW_RANGE, 8D);
    }

    public enum SitState {
        STANDING(0),
        SITTING_DOWN(1),
        SITTING(2),
        GETTING_UP(3);

        private static final IntFunction<SitState> BY_ID = ByIdMap.continuous(SitState::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

        private final int id;

        SitState(int id) {
            this.id = id;
        }

        public int getId() { return this.id; }

        public static SitState byId(int id) {
            return BY_ID.apply(id);
        }
    }
}

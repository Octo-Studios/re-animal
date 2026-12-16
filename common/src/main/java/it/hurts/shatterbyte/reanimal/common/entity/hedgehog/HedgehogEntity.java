package it.hurts.shatterbyte.reanimal.common.entity.hedgehog;

import com.mojang.serialization.Dynamic;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.PerchingAnimalEntity;
import it.hurts.shatterbyte.reanimal.common.entity.WalkAnimation;
import it.hurts.shatterbyte.reanimal.init.ReAnimalDamageTypes;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSensorTypes;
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
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.IntFunction;

public class HedgehogEntity extends TamableAnimal implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.hedgehog.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.hedgehog.walk");
    private static final RawAnimation DIG = RawAnimation.begin().thenPlayAndHold("animation.hedgehog.dig");
    private static final RawAnimation ROLL = RawAnimation.begin().thenPlayAndHold("animation.hedgehog.roll");
    private static final RawAnimation UNROLL = RawAnimation.begin().thenPlayAndHold("animation.hedgehog.unroll");
    private static final RawAnimation SCARED = RawAnimation.begin().thenLoop("animation.hedgehog.scared");

    private static final RawAnimation BABY_IDLE = RawAnimation.begin().thenLoop("animation.hedgehog_baby.idle");
    private static final RawAnimation BABY_WALK = RawAnimation.begin().thenLoop("animation.hedgehog_baby.walk");
    private static final RawAnimation BABY_DIG = RawAnimation.begin().thenPlayAndHold("animation.hedgehog_baby.dig");
    private static final RawAnimation BABY_ROLL = RawAnimation.begin().thenPlayAndHold("animation.hedgehog_baby.roll");
    private static final RawAnimation BABY_UNROLL = RawAnimation.begin().thenPlayAndHold("animation.hedgehog_baby.unroll");
    private static final RawAnimation BABY_SCARED = RawAnimation.begin().thenLoop("animation.hedgehog_baby.scared");

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(HedgehogEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> STACK = SynchedEntityData.defineId(HedgehogEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> DIGGING = SynchedEntityData.defineId(HedgehogEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDimensions BABY_DIMENSIONS = EntityDimensions.scalable(0.35F, 0.33F);
    private static final EntityDimensions BABY_CURLED_DIMENSIONS = EntityDimensions.scalable(0.25F, 0.26F);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public long inStateTicks = 0L;

    public HedgehogState getState() {
        return HedgehogState.BY_ID.apply(this.getEntityData().get(STATE));
    }

    public void setState(HedgehogState state) {
        this.getEntityData().set(STATE, state.getId());
    }

    public ItemStack getStack() {
        return this.getEntityData().get(STACK);
    }

    public void setStack(ItemStack stack) {
        this.getEntityData().set(STACK, stack);
    }

    public boolean isDigging() {
        return this.getEntityData().get(DIGGING);
    }

    public void setDigging(boolean digging) {
        this.getEntityData().set(DIGGING, digging);
    }

    public boolean isScared() {
        return this.getState() != HedgehogState.IDLE;
    }

    public HedgehogEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);

        this.getNavigation().setCanFloat(true);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        if (this.isBaby())
            return this.getState() == HedgehogState.SCARED ? BABY_CURLED_DIMENSIONS : BABY_DIMENSIONS;

        return super.getDimensions(pose).scale(this.getState() == HedgehogState.SCARED ? 0.8F : 1F, 1F);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        var level = this.level();
        var held = player.getItemInHand(hand);
        var owner = this.getOwner();
        var back = this.getStack();

        if (this.isTame() && this.isOwnedBy(player) && player.isShiftKeyDown() && held.isEmpty()
                && !this.isPassenger() && !this.isVehicle() && !player.isPassenger() && !PerchingAnimalEntity.isPerchOccupied(player)) {
            if (!level.isClientSide() && this.startRiding(player, true)) {
                if (this.isScared())
                    this.rollOut();

                this.getNavigation().stop();

                this.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                this.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
                this.getBrain().eraseMemory(MemoryModuleType.PATH);

                this.setDeltaMovement(Vec3.ZERO);
                this.setPos(player.getX(), player.getBoundingBox().maxY, player.getZ());
            }

            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        if (!back.isEmpty()) {
            if (player.isShiftKeyDown())
                return super.mobInteract(player, hand);

            if (!level.isClientSide()) {
                var toGive = back.copy();

                this.setStack(ItemStack.EMPTY);

                if (!player.addItem(toGive))
                    this.spawnAtLocation(toGive);
            }

            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        if (!held.isEmpty()) {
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

                if (owner == player && this.getHealth() < this.getMaxHealth()) {
                    if (!level.isClientSide()) {
                        if (!player.getAbilities().instabuild)
                            held.shrink(1);

                        this.heal(2F);
                    }

                    return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
                }

                var result = super.mobInteract(player, hand);

                if (result.consumesAction())
                    return result;
            }

            if (!level.isClientSide()) {
                this.setStack(held.copy());

                if (!player.getAbilities().instabuild)
                    held.shrink(held.getCount());
            }

            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void tick() {
        super.tick();

        if (!(this.level() instanceof ServerLevel level))
            return;

        if (this.getVehicle() instanceof Player player && player.isPassenger())
            dropFromHead(player);

        ++this.inStateTicks;

        if (!this.isBaby()) {
            var targets = level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox(), (candidate) -> !(candidate instanceof HedgehogEntity));
            var owner = this.getOwner();

            var damagedSomeone = false;

            for (var target : targets) {
                if (target == owner)
                    continue;

                var damaged = target.hurt(ReAnimalDamageTypes.source(this, ReAnimalDamageTypes.HEDGEHOG_SPIKES), this.getState() == HedgehogState.SCARED ? 5 : 1);

                damagedSomeone = damagedSomeone || damaged && !target.getType().is(ReAnimalTags.EntityTypes.HEDGEHOG_PREY);
            }

            if (damagedSomeone)
                this.getBrain().setMemoryWithExpiry(ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY, true, 80);
        }

        if (this.getState() == HedgehogState.UNROLLING) {
            if (this.inStateTicks == HedgehogState.UNROLLING.getAnimationDuration() - 10)
                this.playSound(ReAnimalSoundEvents.HEDGEHOG_UNROLL, 1F, 1F);
            else if (this.inStateTicks >= HedgehogState.UNROLLING.getAnimationDuration())
                this.rollOut();
        }
    }

    @Override
    protected void customServerAiStep() {
        var serverLevel = (ServerLevel) this.level();

        if (this.isOnHead())
            this.setDigging(false);
        else {
            if (this.canStayRolledUp() && !serverLevel.getEntitiesOfClass(Projectile.class, this.getScareBounds(), BrainUtil::isFlyingProjectile).isEmpty())
                this.getBrain().setMemoryWithExpiry(ReAnimalSensorTypes.DANGER_DETECTED_RECENTLY, true, 80);

            ((Brain<HedgehogEntity>) this.getBrain()).tick(serverLevel, this);

            HedgehogAI.updateActivity(this);
        }

        super.customServerAiStep();
    }

    public boolean isOnHead() {
        return this.getVehicle() instanceof Player;
    }

    @Override
    public void rideTick() {
        super.rideTick();

        if (this.getVehicle() instanceof Player player) {
            this.setPos(player.getX(), player.getBoundingBox().maxY, player.getZ());
            this.setYRot(player.yBodyRot);
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
            this.setXRot(0F);
        }
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isOnHead())
            this.setDeltaMovement(Vec3.ZERO);
        else
            super.travel(input);
    }

    @Override
    public boolean isPushable() {
        return !this.isOnHead() && super.isPushable();
    }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return BrainUtil.isWithinMeleeAttackRange(this, target);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel))
            return false;

        var result = super.hurt(source, amount);

        if (result) {
            var attacker = ReAnimalDamageTypes.getUnarmedMeleeAttacker(this, source);

            if (attacker != null)
                attacker.hurt(ReAnimalDamageTypes.source(this, ReAnimalDamageTypes.HEDGEHOG_SPIKES), 1F);
        }

        return result;
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
                if (HedgehogEntity.this.isScared() || HedgehogEntity.this.isDigging())
                    return;

                super.clientTick();
            }
        };
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();

        var stack = this.getStack();

        if (!stack.isEmpty()) {
            this.spawnAtLocation(stack);

            this.setStack(ItemStack.EMPTY);
        }
    }

    @Override
    public boolean shouldBeSaved() {
        if (this.isOnHead()) {
            var reason = this.getRemovalReason();

            return reason == null || reason.shouldSave();
        }

        return super.shouldBeSaved();
    }

    @Override
    public boolean save(CompoundTag output) {
        return this.isOnHead() ? super.saveAsPassenger(output) : super.save(output);
    }

    @Override
    public boolean saveAsPassenger(CompoundTag output) {
        return !this.isOnHead() && super.saveAsPassenger(output);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putString("state", this.getState().getName());

        var stack = this.getStack();

        if (!stack.isEmpty())
            tag.put("stack", stack.save(new CompoundTag()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.setState(HedgehogState.fromName(tag.getString("state")));

        this.setStack(ItemStack.of(tag.getCompound("stack")));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
        if (STATE.equals(data))
            this.inStateTicks = 0L;

        super.onSyncedDataUpdated(data);

        if (STATE.equals(data))
            this.refreshDimensions();
    }

    @Override
    protected Brain.Provider<HedgehogEntity> brainProvider() {
        return HedgehogAI.BRAIN_PROVIDER;
    }

    @Override
    protected Brain<HedgehogEntity> makeBrain(Dynamic<?> dynamic) {
        return HedgehogAI.makeBrain(this.brainProvider().makeBrain(dynamic));
    }

    @Override
    protected boolean shouldStayCloseToLeashHolder() {
        return !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(STATE, HedgehogState.IDLE.getId());
        this.entityData.define(STACK, ItemStack.EMPTY);
        this.entityData.define(DIGGING, false);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.HEDGEHOG_FOOD);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isScared())
            return null;

        return ReAnimalSoundEvents.HEDGEHOG_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ReAnimalSoundEvents.HEDGEHOG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ReAnimalSoundEvents.HEDGEHOG_DEATH;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        var baby = ReAnimalEntities.HEDGEHOG.create(level);

        if (baby != null) {
            baby.setBaby(true);

            var thisOwnerRef = this.isTame() ? this.getOwnerUUID() : null;
            var otherOwnerRef = partner instanceof HedgehogEntity other && other.isTame() ? other.getOwnerUUID() : null;

            var ownerRef = thisOwnerRef;

            if (thisOwnerRef != null && otherOwnerRef != null)
                ownerRef = thisOwnerRef.equals(otherOwnerRef) || this.random.nextBoolean() ? thisOwnerRef : otherOwnerRef;
            else if (ownerRef == null)
                ownerRef = otherOwnerRef;

            if (ownerRef != null) {
                baby.setOwnerUUID(ownerRef);
                baby.setTame(true);
            }
        }

        return baby;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 0, this::mainPredicate));
    }

    private PlayState mainPredicate(AnimationState<HedgehogEntity> state) {
        var controller = state.getController();

        var baby = this.isBaby();
        var hedgehogState = this.getState();

        if (hedgehogState != HedgehogState.IDLE) {
            switch (hedgehogState) {
                case ROLLING -> controller.setAnimation(baby ? BABY_ROLL : ROLL);
                case SCARED -> controller.setAnimation(baby ? BABY_SCARED : SCARED);
                case UNROLLING -> controller.setAnimation(baby ? BABY_UNROLL : UNROLL);
            }

            return PlayState.CONTINUE;
        }

        if (this.isDigging())
            controller.setAnimation(baby ? BABY_DIG : DIG);
        else if (WalkAnimation.isMoving(this))
            controller.setAnimation(baby ? BABY_WALK : WALK);
        else
            controller.setAnimation(baby ? BABY_IDLE : IDLE);

        return PlayState.CONTINUE;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FOLLOW_RANGE, 8D)
                .add(Attributes.ATTACK_DAMAGE, 2D);
    }

    public boolean canStayRolledUp() {
        return !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING) && !this.isInWaterOrBubble() && !this.isInLava() && !this.isLeashed() && !this.isPassenger() && !this.isVehicle();
    }

    private AABB getScareBounds() {
        return this.getBoundingBox().inflate(5D, 2D, 5D);
    }

    public boolean isScaredBy(LivingEntity entity) {
        if (!this.getScareBounds().intersects(entity.getBoundingBox()))
            return false;
        else if (entity.getMobType() == MobType.UNDEAD)
            return true;
        else if (this.getLastHurtByMob() == entity)
            return this.isBaby() || !entity.getType().is(ReAnimalTags.EntityTypes.HEDGEHOG_PREY);
        else if (entity instanceof Player player) {
            if (player.isSpectator())
                return false;

            if (this.isTame() && this.isOwnedBy(player))
                return false;

            return player.isSprinting() || player.isPassenger();
        }
        else
            return false;
    }

    public void rollUp() {
        if (this.isScared())
            return;

        this.getNavigation().stop();

        this.setXxa(0F);
        this.setYya(0F);
        this.setSpeed(0F);

        this.resetLove();

        this.gameEvent(GameEvent.ENTITY_SHAKE);

        this.playSound(ReAnimalSoundEvents.HEDGEHOG_ROLL, this.getSoundVolume(), this.getVoicePitch());

        this.setState(HedgehogState.ROLLING);
    }

    boolean startUnrolling() {
        var state = this.getState();

        if (state != HedgehogState.ROLLING && state != HedgehogState.SCARED)
            return false;

        if (state == HedgehogState.ROLLING && this.inStateTicks < state.getAnimationDuration())
            return false;

        this.setState(HedgehogState.UNROLLING);

        return true;
    }

    public void rollOut() {
        if (!this.isScared())
            return;

        this.gameEvent(GameEvent.ENTITY_SHAKE);

        this.setState(HedgehogState.IDLE);
    }

    private static @Nullable HedgehogEntity getOnHead(Player player) {
        for (var passenger : player.getPassengers()) {
            if (passenger instanceof HedgehogEntity hedgehog)
                return hedgehog;
        }

        return null;
    }

    public static boolean tryDropFromBlock(Player player, InteractionHand hand, BlockPos pos) {
        if (!player.isShiftKeyDown())
            return false;

        if (hand != InteractionHand.MAIN_HAND)
            return false;

        if (!player.getItemInHand(hand).isEmpty())
            return false;

        var hedgehog = getOnHead(player);

        if (hedgehog == null)
            return false;

        if (!(player.level() instanceof ServerLevel level))
            return true;

        hedgehog.removeVehicle();

        var state = level.getBlockState(pos);
        var topY = pos.getY() + state.getCollisionShape(level, pos).max(Direction.Axis.Y);

        if (topY <= pos.getY())
            topY = pos.getY() + 1D;

        hedgehog.absMoveTo(pos.getX() + 0.5D, topY, pos.getZ() + 0.5D, player.getYRot(), hedgehog.getXRot());
        hedgehog.setDeltaMovement(Vec3.ZERO);

        if (!level.noCollision(hedgehog, hedgehog.getBoundingBox())) {
            var fallback = player.blockPosition().above();

            hedgehog.absMoveTo(fallback.getX() + 0.5D, fallback.getY(), fallback.getZ() + 0.5D, player.getYRot(), hedgehog.getXRot());
        }

        return true;
    }

    public static void dropFromHead(Player player) {
        var hedgehog = getOnHead(player);

        if (hedgehog == null || player.level().isClientSide())
            return;

        hedgehog.removeVehicle();

        hedgehog.absMoveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0F);
    }

    public static boolean tryBlockPhantomDamage(Entity target, Entity attacker) {
        if (!(target instanceof Player player))
            return false;

        if (!(attacker instanceof Phantom phantom) || !(phantom.level() instanceof ServerLevel))
            return false;

        if (!phantom.isAlive())
            return false;

        if (getOnHead(player) == null)
            return false;

        phantom.hurt(player.damageSources().thorns(player), 5F);

        return true;
    }

    public enum HedgehogState implements StringRepresentable {
        IDLE("idle", false, 0, 0),
        ROLLING("rolling", true, 23, 1),
        SCARED("scared", true, 50, 2),
        UNROLLING("unrolling", true, 23, 3);

        private static final IntFunction<HedgehogState> BY_ID = ByIdMap.continuous(HedgehogState::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);

        private static final StringRepresentable.EnumCodec<HedgehogState> CODEC = StringRepresentable.fromEnum(HedgehogState::values);

        private final String name;
        private final boolean isThreatened;
        private final int animationDuration;
        private final int id;

        HedgehogState(String name, boolean isThreatened, int animationDuration, int id) {
            this.name = name;
            this.isThreatened = isThreatened;
            this.animationDuration = animationDuration;
            this.id = id;
        }

        public String getName() { return this.name; }

        public boolean isThreatened() { return this.isThreatened; }

        public int getAnimationDuration() { return this.animationDuration; }

        public int getId() { return this.id; }

        public static HedgehogState fromName(String name) {
            return CODEC.byName(name, IDLE);
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}

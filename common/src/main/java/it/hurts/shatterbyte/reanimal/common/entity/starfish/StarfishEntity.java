package it.hurts.shatterbyte.reanimal.common.entity.starfish;

import com.mojang.serialization.Dynamic;
import it.hurts.shatterbyte.reanimal.common.entity.AnimalBucketData;
import it.hurts.shatterbyte.reanimal.common.entity.BodyBounds;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.SurfaceGrazer;
import it.hurts.shatterbyte.reanimal.common.entity.VariantAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.sea_urchin.SeaUrchinEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalDamageTypes;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import it.hurts.shatterbyte.reanimal.init.ReAnimalMobEffects;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class StarfishEntity extends Animal implements GeoEntity, SurfaceGrazer, Bucketable, VariantAnimal {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.starfish.idle");
    private static final RawAnimation WOBBLE = RawAnimation.begin().thenLoop("animation.starfish.idle");

    private static final int VARIANTS = 5;

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(StarfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Direction> CLIMBING_SIDE = SynchedEntityData.defineId(StarfishEntity.class, EntityDataSerializers.DIRECTION);
    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(StarfishEntity.class, EntityDataSerializers.BOOLEAN);

    private final Quaternionf surfaceRotation = new Quaternionf();
    private final Quaternionf previousSurfaceRotation = new Quaternionf();

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private boolean eating;

    public StarfishEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);

        this.setMaxUpStep(1.1F);

        this.setPathfindingMalus(BlockPathTypes.WATER, 0F);
        this.setPathfindingMalus(BlockPathTypes.WATER_BORDER, 16F);

        if (!level.isClientSide())
            this.setVariant(this.getRandom().nextInt(VARIANTS));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);

        if (CLIMBING_SIDE.equals(accessor))
            this.setBoundingBox(this.makeBoundingBox());
    }

    @Override
    protected AABB makeBoundingBox() {
        return this.getSurfaceBounds(super.makeBoundingBox(), this.getClimbingSide());
    }

    @Override
    public AABB getSurfaceBounds(AABB bounds, Direction side) {
        return BodyBounds.onSurface(bounds, side);
    }

    @Override
    public boolean isInWall() {
        return this.getClimbingSide().getAxis().isHorizontal() ? BodyBounds.isInWall(this) : super.isInWall();
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new StarfishNavigation(this, level);
    }

    @Override
    public boolean isEating() {
        return this.eating;
    }

    @Override
    public void setEating(boolean eating) {
        this.eating = eating;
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
    public Direction getClimbingSide() {
        return this.entityData.get(CLIMBING_SIDE);
    }

    @Override
    public void setClimbingSide(Direction side, Vec3 movement) {
        this.entityData.set(CLIMBING_SIDE, side);
    }

    public Quaternionf getSurfaceRotation(float partialTick) {
        return new Quaternionf(this.previousSurfaceRotation).slerp(this.surfaceRotation, partialTick);
    }

    @Override
    protected void customServerAiStep() {
        var serverLevel = (ServerLevel) this.level();

        ((Brain<StarfishEntity>) this.getBrain()).tick(serverLevel, this);

        StarfishAI.updateActivity(this);

        super.customServerAiStep();
    }

    @Override
    public void tick() {
        this.previousSurfaceRotation.set(this.surfaceRotation);

        super.tick();

        this.surfaceRotation.slerp(this.getClimbingSide().getOpposite().getRotation(), 0.25F);

        if (!(this.level() instanceof ServerLevel level))
            return;

        if (!this.isBaby()) {
            var targets = level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox(),
                    candidate -> !(candidate instanceof StarfishEntity) && !(candidate instanceof SeaUrchinEntity));

            for (var target : targets)
                if (target.hurt(ReAnimalDamageTypes.source(this, ReAnimalDamageTypes.STARFISH_SPIKES), 5F))
                    target.addEffect(new MobEffectInstance(ReAnimalMobEffects.CRAMPS, 200, 0));
        }
    }

    @Override
    public void baseTick() {
        var air = this.getAirSupply();

        super.baseTick();

        if (this.level() instanceof ServerLevel level && !this.isNoAi())
            this.handleAirSupply(level, air);
    }

    protected void handleAirSupply(ServerLevel level, int airSupply) {
        if (this.isAlive() && !this.isInWater()) {
            this.setAirSupply(airSupply - 1);

            if (this.getAirSupply() == -20) {
                this.setAirSupply(0);

                this.hurt(this.damageSources().dryOut(), 2F);
            }
        } else {
            this.setAirSupply(this.getMaxAirSupply());
        }
    }

    public DamageSource createDamageSource() {
        return ReAnimalDamageTypes.source(this, ReAnimalDamageTypes.STARFISH_ATTACK);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel))
            return false;

        if (source.is(ReAnimalDamageTypes.SEA_URCHIN_SPIKES) || source.is(ReAnimalDamageTypes.STARFISH_SPIKES))
            return false;

        var result = super.hurt(source, amount);

        if (result) {
            var attacker = ReAnimalDamageTypes.getUnarmedMeleeAttacker(this, source);

            if (attacker != null && attacker.hurt(ReAnimalDamageTypes.source(this, ReAnimalDamageTypes.STARFISH_SPIKES), 3F))
                attacker.addEffect(new MobEffectInstance(ReAnimalMobEffects.CRAMPS, 100, 0));
        }

        return result;
    }

    @Override
    public void knockback(double power, double x, double z) {
        var previousMovement = this.getDeltaMovement();

        super.knockback(power, x, z);

        if (!this.level().isClientSide() && !this.getDeltaMovement().equals(previousMovement)) {
            this.setEating(false);

            this.getNavigation().stop();
        }
    }

    @Override
    protected void onLeashDistance(float distance) {
        if (distance <= 6F || distance > 10F)
            return;

        this.setEating(false);

        ((StarfishNavigation) this.getNavigation()).onElasticLeashPull();
    }

    @Override
    public void travel(Vec3 vec) {
        var navigation = (StarfishNavigation) this.getNavigation();
        var side = this.getClimbingSide();
        var followingPath = navigation.isOnSurfacePath();

        if (this.isEffectiveAi() && !this.isNoAi() && this.isAlive() && !this.isPassenger() && !this.isInLava() && !navigation.isPulledByLeash()
                && (followingPath || side != Direction.DOWN && navigation.hasSupport(this.position(), side))) {
            var crawlMovement = followingPath ? navigation.getMotion() : navigation.adjustSurfaceMovement(this.position(), Vec3.ZERO, side);

            this.move(MoverType.SELF, this.getDeltaMovement().add(crawlMovement));
            this.setDeltaMovement(this.getDeltaMovement().scale(this.isInWater() ? this.getWaterSlowDown() : 0.98F));

            this.setOnGround(side == Direction.DOWN && navigation.hasSupport(this.position(), side));
            this.resetFallDistance();
        } else {
            if (!this.level().isClientSide() && side != Direction.DOWN
                    && (side == Direction.UP || this.level().noCollision(this, super.makeBoundingBox())))
                this.setClimbingSide(Direction.DOWN, Vec3.ZERO);

            super.travel(vec);
        }
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
            }
        };
    }

    @Override
    public void jumpFromGround() {

    }

    @Override
    public void setJumping(boolean jumping) {
        super.setJumping(false);
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType type) {
        return true;
    }

    @Override
    protected Brain.Provider<StarfishEntity> brainProvider() {
        return StarfishAI.BRAIN_PROVIDER;
    }

    @Override
    protected Brain<StarfishEntity> makeBrain(Dynamic<?> dynamic) {
        return StarfishAI.makeBrain(this.brainProvider().makeBrain(dynamic));
    }

    @Override
    public MobType getMobType() {
        return MobType.WATER;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity target) {
        return BrainUtil.isWithinMeleeAttackRange(this, target);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(VARIANT, 0);
        this.entityData.define(CLIMBING_SIDE, Direction.DOWN);
        this.entityData.define(FROM_BUCKET, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("variant", this.getVariant());
        tag.putInt("ClimbingSide", this.getClimbingSide().get3DDataValue());
        tag.putBoolean("FromBucket", this.fromBucket());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.setVariant(tag.contains("variant") ? tag.getInt("variant") : this.getVariant());
        this.setClimbingSide(Direction.from3DDataValue(tag.contains("ClimbingSide") ? tag.getInt("ClimbingSide") : Direction.DOWN.get3DDataValue()), Vec3.ZERO);
        this.setFromBucket(tag.getBoolean("FromBucket"));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElseGet(() -> super.mobInteract(player, hand));
    }

    @Override
    public boolean fromBucket() {
        return this.getEntityData().get(FROM_BUCKET);
    }

    @Override
    public void setFromBucket(boolean fromBucket) {
        this.getEntityData().set(FROM_BUCKET, fromBucket);
    }

    @Override
    public void saveToBucketTag(ItemStack bucket) {
        AnimalBucketData.save(this, bucket, this.getVariant());
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        AnimalBucketData.load(this, tag, this::setVariant);
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(ReAnimalItems.STARFISH_BUCKET);
    }

    @Override
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.fromBucket();
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.STARFISH_FOOD);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ReAnimalSoundEvents.STARFISH_IDLE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ReAnimalSoundEvents.STARFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ReAnimalSoundEvents.STARFISH_DEATH;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        var baby = ReAnimalEntities.STARFISH.create(level);

        if (baby != null)
            baby.setBaby(true);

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

    private PlayState mainPredicate(AnimationState<StarfishEntity> state) {
        var controller = state.getController();
        var entity = state.getAnimatable();

        if (!entity.onGround() || entity.walkAnimation.isMoving())
            controller.setAnimation(WOBBLE);
        else
            controller.setAnimation(IDLE);

        return PlayState.CONTINUE;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4D)
                .add(Attributes.MOVEMENT_SPEED, 0.025D)
                .add(Attributes.ATTACK_DAMAGE, 2D)
                .add(Attributes.FOLLOW_RANGE, 4D);
    }
}

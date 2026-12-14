package it.hurts.shatterbyte.reanimal.common.entity.ball;

import it.hurts.octostudios.octolib.module.particle.trail.EntityTrailProvider;
import it.hurts.shatterbyte.reanimal.common.particle.ImpactParticleOptions;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.UUID;

public class BallEntity extends Entity implements ItemSupplier, GeoEntity {
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(BallEntity.class, EntityDataSerializers.ITEM_STACK);

    private static final EntityDataAccessor<Vector3f> IMPACT = SynchedEntityData.defineId(BallEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> IMPACT_ID = SynchedEntityData.defineId(BallEntity.class, EntityDataSerializers.INT);

    private static final double GRAVITY = 0.04D;
    private static final double AIR_DRAG = 0.99D;
    private static final double BOUNCE_DAMPING = 0.55D;
    private static final double GROUND_BOUNCE_DAMPING = 0.75D;
    private static final double FOOT_KICK_SPEED = 0.28D;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int lerpSteps;

    private double lerpX;
    private double lerpY;
    private double lerpZ;

    private float lerpYRot;
    private float lerpXRot;

    private final Quaternionf rotation = new Quaternionf();
    private final Quaternionf previousRotation = new Quaternionf();
    private Vec3 previousPosition = Vec3.ZERO;

    private int impactAge = 10;
    private int footKickCooldown;

    @Nullable
    private UUID thrower;
    @Nullable
    private Mob playingAnimal;

    private int returnTicks;
    private long lastThrownAt;
    public int playHits;

    public BallEntity(EntityType<? extends BallEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public float maxUpStep() {
        return 0.5F;
    }

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }

    @Override
    protected SoundEvent getSwimSplashSound() {
        return ReAnimalSoundEvents.BALL_SPLASH;
    }

    @Override
    protected SoundEvent getSwimHighSpeedSplashSound() {
        return ReAnimalSoundEvents.BALL_SPLASH;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            if (this.lerpSteps > 0)
                this.lerpPositionAndRotationStep(this.lerpSteps--, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);

            this.previousRotation.set(this.rotation);

            var movement = this.position().subtract(this.previousPosition);
            var horizontal = movement.horizontalDistance();

            if (this.getVehicle() instanceof Wolf wolf)
                this.rotation.rotationYXZ(-wolf.getViewYRot(1F) * Mth.DEG_TO_RAD, wolf.getViewXRot(1F) * Mth.DEG_TO_RAD, 0F);
            else if (this.tickCount > 1 && horizontal > 0D) {
                var angle = (float) Math.min(horizontal / (this.getBbWidth() * 0.5D), Mth.PI * 0.25F);

                this.rotation.premul(new Quaternionf().rotationAxis(angle, (float) (movement.z / horizontal), 0F, (float) (-movement.x / horizontal))).normalize();
            }

            this.previousPosition = this.position();
            this.impactAge++;

            return;
        }

        if (this.isPassenger())
            return;

        if (this.footKickCooldown > 0)
            this.footKickCooldown--;

        var movement = this.getDeltaMovement();

        if (this.isInWater())
            movement = new Vec3(movement.x * 0.97D, movement.y * 0.8D + (this.getFluidHeight(FluidTags.WATER) - this.getBbHeight() * 0.5D) * 0.08D, movement.z * 0.97D);
        else
            movement = movement.add(0D, -GRAVITY, 0D);

        var start = this.position();

        this.setDeltaMovement(movement);
        this.move(MoverType.SELF, movement);

        if (!this.bounceOffEntities(start, movement)) {
            var collided = this.getDeltaMovement();
            var hitX = this.horizontalCollision && collided.x == 0D;
            var hitZ = this.horizontalCollision && collided.z == 0D;
            var bounceY = this.verticalCollision && Math.abs(movement.y) > GRAVITY * 2D;

            var friction = this.onGround() && !bounceY ? 0.94D : AIR_DRAG;

            this.setDeltaMovement(
                    hitX ? -movement.x * BOUNCE_DAMPING : movement.x * friction,
                    this.verticalCollision ? (bounceY ? -movement.y * (movement.y < 0D ? GROUND_BOUNCE_DAMPING : BOUNCE_DAMPING) : 0D) : movement.y,
                    hitZ ? -movement.z * BOUNCE_DAMPING : movement.z * friction
            );

            if (hitX || bounceY || hitZ) {
                var impulse = new Vec3(hitX ? -movement.x : 0D, bounceY ? -movement.y : 0D, hitZ ? -movement.z : 0D);

                this.impact(impulse);

                this.playSound(ReAnimalSoundEvents.BALL_BOUNCE, (float) Math.min(impulse.length(), 1D), 1F);
            }
        }

        if (this.returnTicks > 0)
            this.returnTicks--;
    }

    private boolean bounceOffEntities(Vec3 start, Vec3 movement) {
        var traveled = this.position().subtract(start);
        var distanceSqr = traveled.lengthSqr();
        var velocity = this.onGround() && traveled.y == 0D ? movement.multiply(1D, 0D, 1D) : movement;
        var center = start.add(0D, this.getBbHeight() * 0.5D, 0D);

        Entity hitEntity = null;
        Vec3 hitNormal = null;
        var hitTime = 1D;

        for (var entity : this.level().getEntities(this, this.getBoundingBox().expandTowards(start.subtract(this.position())),
                entity -> entity.isAlive() && !entity.isSpectator() && !entity.noPhysics && entity != this.playingAnimal
                        && (entity instanceof BallEntity && !entity.isPassenger() || entity instanceof LivingEntity && !(entity instanceof Player)))) {
            var time = 0D;
            Vec3 normal;

            if (entity instanceof BallEntity ball) {
                var offset = start.subtract(ball.position());
                var radius = (this.getBbWidth() + ball.getBbWidth()) * 0.5D;
                var separation = offset.lengthSqr() - radius * radius;

                if (separation > 0D) {
                    var projection = offset.dot(traveled);
                    var discriminant = projection * projection - distanceSqr * separation;

                    if (projection >= 0D || discriminant < 0D)
                        continue;

                    time = (-projection - Math.sqrt(discriminant)) / distanceSqr;
                }

                normal = offset.add(traveled.scale(time)).normalize();
            } else {
                var body = entity.getBoundingBox();
                var bounds = body.inflate(this.getBbWidth() * 0.5D, this.getBbHeight() * 0.5D, this.getBbWidth() * 0.5D);

                if (bounds.contains(center)) {
                    normal = center.subtract(new Vec3(Mth.clamp(center.x, body.minX, body.maxX), Mth.clamp(center.y, body.minY, body.maxY),
                            Mth.clamp(center.z, body.minZ, body.maxZ))).normalize();

                    if (normal.lengthSqr() == 0D)
                        normal = start.subtract(entity.position()).multiply(1D, 0D, 1D).normalize();
                } else {
                    var hit = AABB.clip(List.of(bounds), center, center.add(traveled), BlockPos.ZERO);

                    if (hit == null)
                        continue;

                    time = hit.getLocation().subtract(center).dot(traveled) / distanceSqr;
                    normal = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
                }
            }

            if (time > hitTime || velocity.subtract(entity.getKnownMovement()).dot(normal) >= 0D)
                continue;

            hitEntity = entity;
            hitNormal = normal;
            hitTime = time;
        }

        if (hitEntity == null)
            return false;

        this.setPos(start.add(traveled.scale(hitTime)));
        this.bounceOff(hitEntity, hitNormal, velocity, hitEntity.getKnownMovement().subtract(velocity).dot(hitNormal));

        return true;
    }

    private void bounceOff(Entity entity, Vec3 normal, Vec3 movement, double approachSpeed) {
        var impulse = normal.scale(approachSpeed * (1D + BOUNCE_DAMPING) * (entity instanceof BallEntity ? 0.5D : 1D));

        this.setDeltaMovement(movement.add(impulse));
        this.markHurt();

        this.impact(impulse);

        if (entity instanceof BallEntity ball) {
            ball.setDeltaMovement(ball.getDeltaMovement().subtract(impulse));
            ball.markHurt();

            ball.impact(impulse.reverse());
        }
    }

    public void kick(Vec3 movement) {
        this.stopRiding();

        this.setDeltaMovement(movement);
        this.markHurt();

        this.footKickCooldown = 8;

        if (this.tickCount > 0) {
            this.impact(movement);

            this.playSound(ReAnimalSoundEvents.BALL_BOUNCE, (float) Math.min(movement.length(), 1D), 1F);
        }
    }

    private void impact(Vec3 impulse) {
        var speed = impulse.length();

        if (speed <= GRAVITY * 2D)
            return;

        this.entityData.set(IMPACT, impulse.normalize().scale(Math.min(speed, 1D)).toVector3f());
        this.entityData.set(IMPACT_ID, this.entityData.get(IMPACT_ID) + 1);

        this.markHurt();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);

        if (IMPACT_ID.equals(key) && this.level().isClientSide() && this.tickCount > 0) {
            this.impactAge = 0;

            var impulse = this.getImpact();
            var contact = this.position().add(0D, this.getBbHeight() * 0.5D, 0D).subtract(impulse.normalize().scale(this.getBbWidth() * 0.45D));

            this.level().addParticle(new ImpactParticleOptions(1F), contact.x, contact.y, contact.z, impulse.x, impulse.y, impulse.z);
        }
    }

    public Quaternionf getRenderRotation(float partialTick) {
        if (this.getVehicle() instanceof Wolf wolf)
            return new Quaternionf().rotationYXZ(-wolf.getViewYRot(partialTick) * Mth.DEG_TO_RAD, wolf.getViewXRot(partialTick) * Mth.DEG_TO_RAD, 0F);

        return new Quaternionf(this.previousRotation).slerp(this.rotation, partialTick);
    }

    public Vec3 getCarriedPosition(Wolf wolf, float partialTick) {
        var head = new Vec3(wolf.isBaby() ? 0D : 1D / 16D, (wolf.isBaby() ? 5.75D : 10.5D) / 16D, (wolf.isBaby() ? 4D : 7D) / 16D)
                .scale(wolf.getScale()).yRot(-Mth.rotLerp(partialTick, wolf.yBodyRotO, wolf.yBodyRot) * Mth.DEG_TO_RAD);
        var mouth = new Vec3(wolf.isBaby() ? 0D : -1D / 16D, -(wolf.isBaby() ? 0.75D : 1.5D) / 16D, 5D / 16D)
                .scale(wolf.getScale()).add(0D, 0D, this.getBbWidth() * 0.3D)
                .xRot(-wolf.getViewXRot(partialTick) * Mth.DEG_TO_RAD).yRot(-wolf.getViewYRot(partialTick) * Mth.DEG_TO_RAD);

        return wolf.getPosition(partialTick).add(head).add(mouth).add(0D, -this.getBbHeight() * 0.5D, 0D);
    }

    @Override
    public void stopRiding() {
        var vehicle = this.getVehicle();

        super.stopRiding();

        if (vehicle instanceof Wolf wolf && this.level() instanceof ServerLevel level && !this.isRemoved()) {
            var origin = wolf.position();
            var bounds = this.getDimensions(this.getPose()).makeBoundingBox(origin);

            if (!level.noBlockCollision(this, bounds)) {
                var center = bounds.getCenter();
                var freeCenter = level.findFreePosition(this, Shapes.create(bounds), center, this.getBbWidth(), this.getBbHeight(), this.getBbWidth());

                origin = origin.add(freeCenter.orElse(center).subtract(center));
            }

            var toMouth = this.getCarriedPosition(wolf, 1F).subtract(origin);
            var movement = Entity.collideBoundingBox(this, toMouth, this.getDimensions(this.getPose()).makeBoundingBox(origin), level, List.of());

            this.setPos(origin.add(movement));
        }
    }

    public Vec3 getImpact() {
        return new Vec3(this.entityData.get(IMPACT));
    }

    public float getSquash(float partialTick) {
        var time = Math.max(0F, this.impactAge - 1F + partialTick);

        return time < 10F ? (float) (this.getImpact().length() * 0.34D * Math.exp(-time * 0.35D) * Math.cos(time * 0.7D)) : 0F;
    }

    public void setThrower(Player player) {
        this.thrower = player.getUUID();

        this.playHits = 0;
        this.returnTicks = 0;
        this.lastThrownAt = this.level().getGameTime();
    }

    boolean isAvailableFor(Mob mob) {
        return (!this.isPassenger() || this.getVehicle() == mob) && (this.playingAnimal == null || !this.playingAnimal.isAlive() || this.playingAnimal == mob);
    }

    void setPlayingAnimal(@Nullable Mob mob) {
        this.playingAnimal = mob;
    }

    @Nullable
    public Player getThrower() {
        return this.thrower == null ? null : this.level().getPlayerByUUID(this.thrower);
    }

    public long getLastThrownAt() {
        return this.lastThrownAt;
    }

    public boolean isReturning() {
        return this.returnTicks > 0;
    }

    public void returnTo(Player player) {
        var flightTicks = 20 + Mth.ceil(this.distanceTo(player) * 0.5D);
        var target = player.position().add(player.getKnownMovement().multiply(1D, 0D, 1D).scale(flightTicks))
                .add(0D, player.getBbHeight() * 0.5D - this.getBbHeight() * 0.5D, 0D);
        var delta = target.subtract(this.position());
        var horizontalDrag = (1D - Math.pow(AIR_DRAG, flightTicks)) / (1D - AIR_DRAG);
        var movement = new Vec3(delta.x / horizontalDrag, delta.y / flightTicks + GRAVITY * (flightTicks + 1) * 0.5D, delta.z / horizontalDrag);

        if (this.isInWater())
            movement = new Vec3(movement.x / 0.97D,
                    (movement.y - GRAVITY - (this.getFluidHeight(FluidTags.WATER) - this.getBbHeight() * 0.5D) * 0.08D) / 0.8D,
                    movement.z / 0.97D);

        this.kick(movement);

        this.returnTicks = 100;
        this.playHits = 0;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return !this.isPassenger();
    }

    @Override
    public void playerTouch(Player player) {
        if (this.getBoundingBox().intersects(player.getBoundingBox().expandTowards(player.getKnownMovement().multiply(1D, 0D, 1D))))
            this.push(player);
    }

    @Override
    public void push(Entity entity) {
        if (this.level().isClientSide() || this.isPassenger() || entity == this.playingAnimal || !(entity instanceof LivingEntity)
                || !entity.isAlive() || entity.isSpectator() || entity.noPhysics)
            return;

        if (entity instanceof Player && (this.footKickCooldown > 0 || this.getY() > entity.getY() + this.getBbHeight() * 0.5D))
            return;

        var direction = this.position().subtract(entity.position()).multiply(1D, 0D, 1D).normalize();
        var movement = this.getDeltaMovement();
        var entityMovement = entity.getKnownMovement();
        var approachSpeed = entityMovement.subtract(movement).dot(direction);

        if (approachSpeed <= 0D)
            return;

        if (entity instanceof Player player) {
            this.setThrower(player);

            this.kick(direction.scale(FOOT_KICK_SPEED + Math.max(0D, entityMovement.dot(direction))).add(0D, movement.y, 0D));
        } else
            this.bounceOff(entity, direction, movement, approachSpeed);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel))
            return false;

        if (source.getEntity() instanceof Player player) {
            this.setThrower(player);

            this.kick(player.getLookAngle().scale(0.7D).add(0D, 0.18D, 0D));

            return true;
        }

        return false;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!this.level().isClientSide() && player.getInventory().add(this.getItem().copy()))
            this.discard();

        return InteractionResult.SUCCESS;
    }

    @Override
    public ItemStack getItem() {
        return this.entityData.get(ITEM);
    }

    public void setItem(ItemStack stack) {
        this.entityData.set(ITEM, stack.copyWithCount(1));
    }

    @Override
    public ItemStack getPickResult() {
        return this.getItem().copy();
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.lerpX = x;
        this.lerpY = y;
        this.lerpZ = z;

        this.lerpYRot = yRot;
        this.lerpXRot = xRot;

        this.lerpSteps = steps;
    }

    @Override
    public double lerpTargetX() {
        return this.lerpSteps > 0 ? this.lerpX : this.getX();
    }

    @Override
    public double lerpTargetY() {
        return this.lerpSteps > 0 ? this.lerpY : this.getY();
    }

    @Override
    public double lerpTargetZ() {
        return this.lerpSteps > 0 ? this.lerpZ : this.getZ();
    }

    @Override
    public float lerpTargetYRot() {
        return this.lerpSteps > 0 ? this.lerpYRot : this.getYRot();
    }

    @Override
    public float lerpTargetXRot() {
        return this.lerpSteps > 0 ? this.lerpXRot : this.getXRot();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ITEM, new ItemStack(ReAnimalItems.BALL));

        builder.define(IMPACT, new Vector3f());
        builder.define(IMPACT_ID, 0);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setItem(ItemStack.parse(this.registryAccess(), tag.getCompound("Item")).orElseGet(() -> new ItemStack(ReAnimalItems.BALL)));

        this.thrower = tag.hasUUID("Thrower") ? tag.getUUID("Thrower") : null;

        this.playHits = tag.getInt("PlayHits");
        this.returnTicks = tag.getInt("ReturnTicks");
        this.lastThrownAt = tag.getLong("LastThrownAt");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.put("Item", this.getItem().save(this.registryAccess()));

        if (this.thrower != null)
            tag.putUUID("Thrower", this.thrower);

        tag.putInt("PlayHits", this.playHits);
        tag.putInt("ReturnTicks", this.returnTicks);
        tag.putLong("LastThrownAt", this.lastThrownAt);
    }

    public static class TrailProvider extends EntityTrailProvider<BallEntity> {
        public TrailProvider(BallEntity entity) {
            super(entity);
        }

        @Override
        public Vec3 getTrailPosition(float partialTick) {
            return this.entity.getPosition(partialTick).add(0D, this.entity.getBbHeight() * 0.5D, 0D);
        }

        @Override
        public boolean isTrailGrowing() {
            return !this.entity.isPassenger() && this.entity.tickCount > 1 && this.entity.getDeltaMovement().lengthSqr() > 0.12D * 0.12D;
        }

        @Override
        public int getTrailMaxLength() {
            return 4;
        }

        @Override
        public int getTrailFadeInColor() {
            return 0x55FFFFFF;
        }

        @Override
        public int getTrailFadeOutColor() {
            return 0x00FFFFFF;
        }

        @Override
        public double getTrailScale() {
            return 0.1D;
        }
    }
}

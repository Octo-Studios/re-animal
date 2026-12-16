package it.hurts.shatterbyte.reanimal.common.entity.insect;

import it.hurts.shatterbyte.reanimal.common.entity.PerchingAnimalEntity;
import it.hurts.shatterbyte.reanimal.common.entity.SurfaceClimber;
import it.hurts.shatterbyte.reanimal.common.entity.WalkAnimation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

public abstract class FlyingInsectEntity extends PerchingAnimalEntity implements SurfaceClimber {
    private static final EntityDataAccessor<Integer> RESTING_FACE = SynchedEntityData.defineId(FlyingInsectEntity.class, EntityDataSerializers.INT);

    private static final int REST_TRANSITION_TICKS = 10;

    private static final double FLIGHT_ACCELERATION = 0.02D;
    private static final double FLIGHT_DRAG = 0.91D;

    private final InsectSurfaceNavigation surfaceNavigation;

    private final Quaternionf previousRestRotation = new Quaternionf();
    private final Quaternionf restRotation = new Quaternionf();

    private boolean seekingShelter;
    private int shelterSearchTicks;

    private int nextLandingTick;
    private Vec3 takeoffTarget;

    private Direction renderRestingFace = Direction.UP;
    private float previousRestProgress;
    private float restProgress;

    private float previousRestYaw;
    private float restYaw;
    private float restTargetYaw;

    protected FlyingInsectEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);

        this.surfaceNavigation = new InsectSurfaceNavigation(this, level);
        this.moveControl = new FlyingMoveControl(this, 10, true) {
            @Override
            public void tick() {
                var insect = FlyingInsectEntity.this;

                if (insect.seekingShelter || insect.isResting() || insect.isPerched() || insect.surfaceNavigation.isPulledByLeash())
                    return;

                var moving = this.hasWanted();

                super.tick();

                if (moving) {
                    var offset = new Vec3(this.wantedX, this.wantedY, this.wantedZ).subtract(insect.position());
                    var distance = offset.length();
                    var acceleration = insect.getSpeed() * FLIGHT_ACCELERATION;
                    var speed = acceleration / (1D - FLIGHT_DRAG);
                    var desiredMovement = distance < MIN_SPEED ? Vec3.ZERO : offset.scale(Math.min(speed, distance) / distance);

                    var steering = desiredMovement.subtract(insect.getDeltaMovement());
                    var steeringLength = steering.length();
                    var maxSteering = insect.hurtTime > 0 ? acceleration : speed;

                    insect.setYya(0F);
                    insect.setZza(0F);

                    if (steeringLength > maxSteering)
                        insect.addDeltaMovement(steering.scale(maxSteering / steeringLength));
                    else
                        insect.setDeltaMovement(desiredMovement);
                } else if (insect.level().isRaining() && !insect.isExposedToPrecipitation()
                        && !insect.hasDryPath(insect.position(), insect.position().add(insect.getDeltaMovement())))
                    insect.stopFlightForShelter();
            }
        };
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        var navigation = new InsectNavigation(this, level);

        navigation.setCanFloat(true);

        return navigation;
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(RESTING_FACE, -1);
    }

    public Direction getRestingFace() {
        var face = this.getEntityData().get(RESTING_FACE);

        return face < 0 ? null : Direction.from3DDataValue(face);
    }

    public boolean isResting() {
        return this.getEntityData().get(RESTING_FACE) >= 0;
    }

    @Override
    public Direction getClimbingSide() {
        var face = this.getRestingFace();

        return face == null ? Direction.DOWN : face.getOpposite();
    }

    @Override
    public void setClimbingSide(Direction side, Vec3 movement) {
        var face = side.getOpposite();

        if (face != this.getRestingFace()) {
            this.getEntityData().set(RESTING_FACE, face.get3DDataValue());

            this.setOnGround(side == Direction.DOWN);
            this.setNoGravity(true);
        }
    }

    InsectSurfaceNavigation getSurfaceNavigation() {
        return this.surfaceNavigation;
    }

    public boolean isExposedToPrecipitation() {
        return hasPrecipitationAt(this.level(), this.blockPosition());
    }

    public static boolean hasPrecipitationAt(Level level, BlockPos pos) {
        return level.isRaining() && level.canSeeSky(pos) && level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY()
                && level.getBiome(pos).value().getPrecipitationAt(pos) != Biome.Precipitation.NONE;
    }

    boolean isSeekingShelter() {
        return this.seekingShelter;
    }

    void stopFlightForShelter() {
        if (this.hurtTime == 0)
            this.setDeltaMovement(Vec3.ZERO);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos) {
        return hasPrecipitationAt(this.level(), pos) ? Float.NEGATIVE_INFINITY : super.getWalkTargetValue(pos);
    }

    boolean hasDryPath(Vec3 from, Vec3 target) {
        var level = this.level();

        return !level.isRaining() || !hasPrecipitationAt(level, BlockPos.containing(target))
                && BlockGetter.traverseBlocks(from, target, level,
                        (world, pos) -> hasPrecipitationAt(world, pos) ? false : null, world -> true);
    }

    public boolean canFlyDirectlyTo(Vec3 target) {
        return this.hasDryPath(this.position(), target)
                && this.level().noCollision(this, this.getBoundingBox().expandTowards(target.subtract(this.position())));
    }

    protected abstract void stopBrainTasks(ServerLevel level);

    protected boolean updateShelterNavigation(ServerLevel level) {
        var exposed = this.isExposedToPrecipitation();

        if (exposed == this.seekingShelter)
            return false;

        this.seekingShelter = exposed;

        this.stopBrainTasks(level);

        this.stopResting();

        this.getNavigation().stop();

        this.getMoveControl().operation = MoveControl.Operation.WAIT;

        var brain = this.getBrain();

        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
        brain.eraseMemory(MemoryModuleType.PATH);
        brain.eraseMemory(MemoryModuleType.BREED_TARGET);

        this.setYya(0F);
        this.setZza(0F);
        this.stopFlightForShelter();
        this.setNoGravity(!exposed);

        this.shelterSearchTicks = 0;

        if (exposed)
            this.takeoffTarget = null;

        return true;
    }

    private void tickShelterSearch() {
        if (this.shelterSearchTicks > 0)
            --this.shelterSearchTicks;

        if (!this.isResting() && !this.onGround())
            return;

        if (this.surfaceNavigation.isDone() && this.shelterSearchTicks == 0) {
            this.shelterSearchTicks = 20;

            if (!this.surfaceNavigation.seekShelter())
                this.surfaceNavigation.stroll();
        }

        this.tickSurfaceNavigation();
    }

    @Override
    public boolean canPerch() {
        return super.canPerch() && this.canLand() && !this.isResting();
    }

    @Override
    public boolean canPerchOn(LivingEntity host) {
        return super.canPerchOn(host) && (!this.level().isRaining() || !this.hasApprovedPerch(host) || this.hasDryPath(this.position(), this.getPerchPosition(host)));
    }

    @Override
    public boolean canClingToPerch() {
        return true;
    }

    @Override
    protected void onPerchTakeoff() {
        this.delayLanding();
    }

    public float getRestProgress(float partialTick) {
        return Mth.lerp(partialTick, this.previousRestProgress, this.restProgress);
    }

    public float getRestYaw(float partialTick) {
        return Mth.rotLerp(partialTick, this.previousRestYaw, this.restYaw);
    }

    public Quaternionf getRestRotation(float partialTick) {
        return new Quaternionf(this.previousRestRotation).slerp(this.restRotation, partialTick);
    }

    protected boolean isCrawling() {
        return (this.isResting() || this.onGround()) && this.walkAnimation.speed() >= WalkAnimation.MOVEMENT_THRESHOLD;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.onGround() && !this.isNoGravity()) {
            var movement = this.getDeltaMovement();

            if (movement.y < 0D)
                this.setDeltaMovement(movement.multiply(1D, 0.6D, 1D));
        }

        if (this.level().isClientSide()) {
            this.previousRestProgress = this.restProgress;
            this.previousRestYaw = this.restYaw;
            this.previousRestRotation.set(this.restRotation);

            var face = this.getRestingFace();

            if (face != null) {
                var rotation = face.getRotation();
                var movement = this.position().subtract(this.xo, this.yo, this.zo).with(face.getAxis(), 0D);
                var moving = movement.lengthSqr() > 0D;

                if (!moving && face == Direction.UP)
                    this.restTargetYaw = this.yHeadRot;
                else if (moving || this.restProgress == 0F || face != this.renderRestingFace) {
                    var facing = moving ? movement : Vec3.directionFromRotation(this.getXRot(), this.yBodyRot);
                    var look = rotation.transformInverse(facing.toVector3f());

                    this.restTargetYaw = (float) Mth.atan2(-look.x, look.z) * Mth.RAD_TO_DEG;
                }

                if (this.restProgress == 0F) {
                    this.restRotation.set(rotation);
                    this.previousRestRotation.set(rotation);
                } else
                    this.restRotation.slerp(rotation, 0.25F);

                this.renderRestingFace = face;
                this.restYaw = Mth.approachDegrees(this.restYaw, this.restTargetYaw, this.getHeadRotSpeed());
                this.restProgress = Math.min(1F, this.restProgress + 1F / REST_TRANSITION_TICKS);
            } else {
                this.restProgress = Math.max(0F, this.restProgress - 1F / REST_TRANSITION_TICKS);

                if (this.restProgress == 0F)
                    this.restYaw = this.yBodyRot;
            }
        }
    }

    boolean canLand() {
        return !this.isExposedToPrecipitation() && this.tickCount >= this.nextLandingTick && !this.surfaceNavigation.isPulledByLeash()
                && this.hurtTime == 0 && !this.isInWater() && !this.isPassenger()
                && !this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
                && !this.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
                && !this.getBrain().hasMemoryValue(MemoryModuleType.TEMPTING_PLAYER);
    }

    @Nullable Vec3 getRestingPosition(BlockPos pos, Direction face) {
        var level = this.level();
        var state = level.getBlockState(pos);
        var shape = state.getCollisionShape(level, pos);

        if (this.getType().isBlockDangerous(state) || shape.isEmpty() || face != Direction.UP && !Block.isFaceFull(shape, face))
            return null;

        var adjacent = pos.relative(face);
        var space = level.getBlockState(adjacent);

        if (!space.getFluidState().isEmpty() || !space.getCollisionShape(level, adjacent).isEmpty())
            return null;

        var center = Vec3.atCenterOf(pos);

        if (face == Direction.UP) {
            var target = center.with(Direction.Axis.Y, pos.getY() + shape.max(Direction.Axis.Y));

            return level.getFluidState(BlockPos.containing(target)).isEmpty() && this.surfaceNavigation.canRest(target) ? target : null;
        }

        var halfHeight = this.getBbHeight() * 0.5D;
        var extent = face == Direction.DOWN ? halfHeight : this.getBbWidth() * 0.5D;

        return center.add(Vec3.atLowerCornerOf(face.getNormal()).scale(0.5D + extent)).subtract(0D, halfHeight, 0D);
    }

    void delayLanding() {
        this.nextLandingTick = this.tickCount + 100 + this.random.nextInt(100);
    }

    void restOn(Direction face, Vec3 position) {
        this.getEntityData().set(RESTING_FACE, face.get3DDataValue());

        this.setPos(position);
        this.setDeltaMovement(Vec3.ZERO);
        this.setNoGravity(true);
        this.setOnGround(face == Direction.UP);

        this.setSpeed(0F);
        this.setYya(0F);
        this.setZza(0F);
        this.setXRot(0F);

        this.getNavigation().stop();

        this.getMoveControl().operation = MoveControl.Operation.WAIT;
    }

    public void stopResting() {
        if (this.isPerched())
            this.leavePerch();

        var face = this.getRestingFace();

        if (face != null) {
            this.surfaceNavigation.stop();

            this.getEntityData().set(RESTING_FACE, -1);

            if (this.seekingShelter)
                this.setNoGravity(false);
            else
                this.takeoffTarget = this.position().add(Vec3.atLowerCornerOf(face.getNormal()).scale(this.getBbWidth()));
        }

        this.delayLanding();
    }

    @Override
    protected void onLeashDistance(float distance) {
        if (distance <= 6F || distance > 10F)
            return;

        this.surfaceNavigation.onElasticLeashPull();

        if (this.isResting())
            this.stopResting();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();

        if (this.surfaceNavigation.isPulledByLeash())
            return;

        if (this.seekingShelter) {
            this.tickShelterSearch();

            return;
        }

        if (this.takeoffTarget != null) {
            if (!this.getNavigation().isDone() || this.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)
                    || this.position().distanceToSqr(this.takeoffTarget) <= Math.max(this.getDeltaMovement().lengthSqr(), MoveControl.MIN_SPEED_SQR)
                    || !this.canFlyDirectlyTo(this.takeoffTarget))
                this.takeoffTarget = null;
            else
                this.getMoveControl().setWantedPosition(this.takeoffTarget.x, this.takeoffTarget.y, this.takeoffTarget.z, 1D);
        }

        if (!this.isResting())
            return;

        if (!this.canLand() || this.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET)) {
            this.stopResting();

            return;
        }

        this.tickSurfaceNavigation();
    }

    private void tickSurfaceNavigation() {
        this.surfaceNavigation.tick();

        if (this.isResting() && this.surfaceNavigation.isDone() && !this.surfaceNavigation.hasSupport(this.position(), this.getClimbingSide()))
            this.stopResting();
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isResting()) {
            var movement = this.isEffectiveAi() ? this.surfaceNavigation.getMotion() : Vec3.ZERO;

            this.setDeltaMovement(movement);

            if (movement.lengthSqr() > 0D) {
                this.move(MoverType.SELF, movement);
                this.setOnGround(this.getClimbingSide() == Direction.DOWN);
                this.resetFallDistance();
            }

            this.calculateEntityAnimation(true);
        } else
            super.travel(input);
    }

    @Override
    protected void doPush(Entity entity) {
        if (entity.getId() != this.getObservedHostId())
            super.doPush(entity);
    }

    @Override
    public void push(Entity entity) {
        if (entity.getId() != this.getObservedHostId())
            super.push(entity);
    }

    @Override
    public boolean isPushable() {
        return !this.isResting() && super.isPushable();
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!(this.level() instanceof ServerLevel))
            return false;

        var hurt = super.hurt(source, amount);

        if (hurt)
            this.stopResting();

        return hurt;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);

        output.putInt("RestingFace", this.getEntityData().get(RESTING_FACE));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);

        this.getEntityData().set(RESTING_FACE, input.contains("RestingFace") ? input.getInt("RestingFace") : -1);
    }
}

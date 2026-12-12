package it.hurts.shatterbyte.reanimal.common.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public abstract class PerchingAnimalEntity extends Animal {
    public static final float MAX_PERCH_TILT = 45F;

    private static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> PERCH_HOST = SynchedEntityData.defineId(PerchingAnimalEntity.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    private static final EntityDataAccessor<Integer> PERCH_SEED = SynchedEntityData.defineId(PerchingAnimalEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3fc> PERCH_OFFSET = SynchedEntityData.defineId(PerchingAnimalEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3fc> PERCH_NORMAL = SynchedEntityData.defineId(PerchingAnimalEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> OBSERVED_HOST = SynchedEntityData.defineId(PerchingAnimalEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PERCH_OBSERVER = SynchedEntityData.defineId(PerchingAnimalEntity.class, EntityDataSerializers.INT);

    private static final double MAX_PERCH_SPEED = 0.3D;
    private static final double MAX_PERCH_VERTICAL_SPEED = 0.2D;
    private static final float MAX_PERCH_TURN = 35F;

    private PerchObservation observation;

    private int perchCooldown;
    private int perchTicks;
    private boolean restoreRidingPerch;

    protected PerchingAnimalEntity(EntityType<? extends Animal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);

        builder.define(PERCH_HOST, Optional.empty());
        builder.define(PERCH_SEED, 0);
        builder.define(PERCH_OFFSET, new Vector3f());
        builder.define(PERCH_NORMAL, new Vector3f(0F, 1F, 0F));
        builder.define(OBSERVED_HOST, -1);
        builder.define(PERCH_OBSERVER, -1);
    }

    public int getObservedHostId() {
        return this.getEntityData().get(OBSERVED_HOST);
    }

    public int getPerchObserverId() {
        return this.getEntityData().get(PERCH_OBSERVER);
    }

    void setPerchObserver(@Nullable ServerPlayer observer) {
        this.getEntityData().set(PERCH_OBSERVER, observer == null ? -1 : observer.getId());
    }

    void receivePerchReport(ServerPlayer player, PerchReport report) {
        if (this.observation != null)
            this.observation.report(this, player, report);
    }

    boolean beginPerchApproach(LivingEntity host) {
        this.getEntityData().set(PERCH_SEED, this.random.nextInt());

        this.observePerch(host);

        if (this.observation.tick(this, this.level().getGameTime()))
            return true;

        this.stopObservingPerch();

        return false;
    }

    private void observePerch(LivingEntity host) {
        this.observation = new PerchObservation(host);

        this.getEntityData().set(OBSERVED_HOST, host.getId());
    }

    void stopObservingPerch() {
        this.observation = null;

        this.getEntityData().set(OBSERVED_HOST, -1);

        this.setPerchObserver(null);
    }

    protected boolean hasApprovedPerch(LivingEntity host) {
        return this.observation != null && this.observation.host == host && this.observation.approved();
    }

    public int getPerchSeed() {
        return this.getEntityData().get(PERCH_SEED);
    }

    public boolean isPerched() {
        return this.getEntityData().get(PERCH_HOST).isPresent();
    }

    @Nullable
    public LivingEntity getPerchHost() {
        var host = this.getEntityData().get(PERCH_HOST).orElse(null);

        return host != null && this.level().getEntity(host.getUUID()) instanceof LivingEntity living ? living : null;
    }

    public boolean canPerch() {
        return !this.isBaby() && !this.isLeashed() && !this.isPerched() && !this.isPassenger() && !this.isVehicle() && this.hurtTime == 0
                && !this.isInWater() && !this.isInLove() && this.perchCooldown == 0 && getPerchedAnimals(this).isEmpty();
    }

    public boolean canPerchOn(LivingEntity host) {
        return this.canStayPerched(host);
    }

    public static boolean isPerchOccupied(LivingEntity host) {
        return host.isVehicle() || !getPerchedAnimals(host).isEmpty();
    }

    public static List<PerchingAnimalEntity> getPerchedAnimals(LivingEntity host) {
        return host.level().getEntitiesOfClass(PerchingAnimalEntity.class, getPerchBounds(host), animal -> animal.getPerchHost() == host);
    }

    private static AABB getPerchBounds(LivingEntity host) {
        return host.getBoundingBox().inflate(host.getBbWidth() + MAX_PERCH_SPEED, host.getBbHeight(), host.getBbWidth() + MAX_PERCH_SPEED);
    }

    protected boolean canStayPerched(LivingEntity host) {
        return (host instanceof Mob || host instanceof Player) && !host.isSpectator() && !host.isPassenger()
                && !(host instanceof PerchingAnimalEntity animal && animal.isPerched())
                && host.getBbWidth() > this.getBbWidth() && host.getBbHeight() > this.getBbHeight()
                && host.isAlive() && !host.isInWater() && !host.isOnFire() && !(host instanceof Mob mob && mob.getTarget() != null)
                && host.hurtTime == 0 && !host.isSwinging() && !this.isTooRestlessToPerchOn(host)
                && this.hurtTime == 0 && !this.isBaby() && !this.isLeashed() && !this.isInLove();
    }

    public boolean canClingToPerch() {
        return false;
    }

    public Vec3 getPerchContact(LivingEntity host) {
        return new Vec3(host.getX(), host.getBoundingBox().maxY, host.getZ())
                .add(new Vec3(this.getEntityData().get(PERCH_OFFSET)).yRot(-host.yBodyRot * Mth.DEG_TO_RAD));
    }

    public Vec3 getPerchNormal(LivingEntity host) {
        return new Vec3(this.getEntityData().get(PERCH_NORMAL)).yRot(-host.yBodyRot * Mth.DEG_TO_RAD);
    }

    public Vec3 getPerchPosition(LivingEntity host) {
        var normal = this.getPerchNormal(host);

        return this.getPerchContact(host).add(this.perchBodyOffset(normal));
    }

    private Vec3 perchBodyOffset(Vec3 normal) {
        var halfHeight = this.getBbHeight() * 0.5D;
        var radius = (Math.abs(normal.x) + Math.abs(normal.z)) * this.getBbWidth() * 0.5D + Math.abs(normal.y) * halfHeight;

        return normal.scale(radius).subtract(0D, halfHeight, 0D);
    }

    boolean acceptPerchSurface(LivingEntity host, Vector3fc offset, Vector3fc normal) {
        if (!offset.isFinite() || !normal.isFinite() || !Mth.equal(normal.lengthSquared(), 1F))
            return false;

        if (!this.canClingToPerch() && normal.y() < Mth.cos(MAX_PERCH_TILT * Mth.DEG_TO_RAD))
            return false;

        var worldNormal = new Vec3(normal).yRot(-host.yBodyRot * Mth.DEG_TO_RAD);
        var contact = host.position().add(new Vec3(offset).yRot(-host.yBodyRot * Mth.DEG_TO_RAD));
        var position = contact.add(this.perchBodyOffset(worldNormal));

        if (!this.isPerchSpaceFree(host, position))
            return false;

        this.getEntityData().set(PERCH_OFFSET, new Vector3f(offset).sub(0F, host.getBbHeight(), 0F));
        this.getEntityData().set(PERCH_NORMAL, new Vector3f(normal));

        return true;
    }

    private boolean isPerchSpaceFree(LivingEntity host, Vec3 position) {
        var bounds = this.getBoundingBox().move(position.subtract(this.position()));

        if (!getPerchBounds(host).contains(position) || !this.level().noBlockCollision(this, bounds))
            return false;

        for (var passenger : host.getPassengers())
            if (passenger.getBoundingBox().intersects(bounds))
                return false;

        for (var other : getPerchedAnimals(host))
            if (other != this && other.getBoundingBox().intersects(bounds))
                return false;

        return true;
    }

    public void perchOn(LivingEntity host) {
        if (!this.canPerch() || !this.hasApprovedPerch(host) || !this.isPerchSpaceFree(host, this.getPerchPosition(host)))
            return;

        this.getEntityData().set(PERCH_HOST, Optional.of(EntityReference.of(host)));

        this.perchTicks = 400 + this.random.nextInt(400);

        this.getNavigation().stop();

        this.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        this.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        this.getBrain().eraseMemory(MemoryModuleType.PATH);

        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(this.getPerchPosition(host));
    }

    public void delayPerching() {
        this.perchCooldown = 200 + this.random.nextInt(200);
    }

    private boolean isTooRestlessToPerchOn(LivingEntity host) {
        var movement = host.position().subtract(host.xo, host.yo, host.zo);

        return host.isSprinting() || host.isSleeping() || host.isFallFlying() || host.isVisuallySwimming() || host.isAutoSpinAttack()
                || !this.canClingToPerch() && Math.abs(host.getXRot()) > MAX_PERCH_TILT
                || movement.horizontalDistanceSqr() > MAX_PERCH_SPEED * MAX_PERCH_SPEED
                || host.getKnownMovement().horizontalDistanceSqr() > MAX_PERCH_SPEED * MAX_PERCH_SPEED
                || Math.abs(movement.y) > MAX_PERCH_VERTICAL_SPEED
                || Math.abs(host.getKnownMovement().y) > MAX_PERCH_VERTICAL_SPEED
                || Math.abs(Mth.wrapDegrees(host.yBodyRot - host.yBodyRotO)) > MAX_PERCH_TURN
                || Math.abs(Mth.wrapDegrees(host.yHeadRot - host.yHeadRotO)) > MAX_PERCH_TURN;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide() && this.perchCooldown > 0)
            --this.perchCooldown;

        if (this.restoreRidingPerch) {
            this.restoreRidingPerch = false;

            if (this.getVehicle() instanceof LivingEntity host) {
                this.removeVehicle();

                this.getEntityData().set(PERCH_HOST, Optional.of(EntityReference.of(host)));

                this.perchTicks = 400 + this.random.nextInt(400);
            }
        }

        var host = this.getPerchHost();

        if (!this.level().isClientSide()) {
            if (this.observation == null && host != null)
                this.observePerch(host);

            if (this.observation != null && !this.observation.tick(this, this.level().getGameTime())) {
                if (this.isPerched())
                    this.leavePerch();
                else
                    this.stopObservingPerch();
            }
        }

        if (!this.isPerched())
            return;

        if (!this.level().isClientSide() && (host == null || !this.canStayPerched(host) || --this.perchTicks <= 0
                || !this.level().noBlockCollision(this, this.getBoundingBox().move(this.getPerchPosition(host).subtract(this.position())))
                || !getPerchBounds(host).intersects(this.getBoundingBox()))) {
            this.leavePerch();
        } else if (host != null) {
            this.setDeltaMovement(Vec3.ZERO);
            this.resetFallDistance();
            this.setPos(this.getPerchPosition(host));
            this.setYRot(host.yBodyRot);
            this.yBodyRot = this.getYRot();
            this.yHeadRot = this.getYRot();
            this.setXRot(0F);
        }
    }

    protected void leavePerch() {
        var away = Vec3.directionFromRotation(0F, this.yBodyRot + (this.random.nextBoolean() ? 90F : -90F));
        var host = this.getPerchHost();
        var target = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(this.position().add(away.scale(6D))));

        if (this.canClingToPerch() && host != null) {
            var outward = this.getPerchNormal(host).scale(this.getBbWidth());

            if (this.level().noBlockCollision(this, this.getBoundingBox().expandTowards(outward)))
                this.setDeltaMovement(outward);
        }

        this.getEntityData().set(PERCH_HOST, Optional.empty());

        this.stopObservingPerch();

        this.delayPerching();

        this.getNavigation().moveTo(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, 1D);

        this.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, 1F, 0));

        this.onPerchTakeoff();
    }

    protected abstract void onPerchTakeoff();

    @Override
    public boolean startRiding(Entity vehicle, boolean force, boolean sendEventAndTriggers) {
        if (!super.startRiding(vehicle, force, sendEventAndTriggers))
            return false;

        if (!this.level().isClientSide() && this.isPerched()) {
            this.getEntityData().set(PERCH_HOST, Optional.empty());

            this.stopObservingPerch();

            this.delayPerching();
        }

        return true;
    }

    @Override
    public void travel(Vec3 input) {
        if (this.isPerched())
            this.setDeltaMovement(Vec3.ZERO);
        else
            super.travel(input);
    }

    @Override
    public boolean isPushable() {
        return !this.isPerched() && super.isPushable();
    }

    @Override
    protected void pushEntities() {
        if (!this.isPerched())
            super.pushEntities();
    }

    @Override
    public void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.putInt("perch_seed", this.getPerchSeed());
        this.getEntityData().get(PERCH_HOST).ifPresent(host -> {
            host.store(output, "perch_host");

            output.putInt("perch_ticks", this.perchTicks);

            var offset = this.getEntityData().get(PERCH_OFFSET);

            output.store("perch_offset", Vec3.CODEC, new Vec3(offset));
            output.store("perch_normal", Vec3.CODEC, new Vec3(this.getEntityData().get(PERCH_NORMAL)));
        });
    }

    @Override
    public void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);

        this.getEntityData().set(PERCH_SEED, input.getIntOr("perch_seed", 0));
        this.getEntityData().set(PERCH_HOST, input.read("perch_host", EntityReference.<LivingEntity>codec()));
        this.perchTicks = input.getIntOr("perch_ticks", 0);

        var offset = input.read("perch_offset", Vec3.CODEC);

        offset.ifPresent(pos -> this.getEntityData().set(PERCH_OFFSET, new Vector3f((float) pos.x, (float) pos.y, (float) pos.z)));

        input.read("perch_normal", Vec3.CODEC).ifPresent(normal -> this.getEntityData().set(PERCH_NORMAL, normal.toVector3f()));

        this.restoreRidingPerch = !this.isPerched() && offset.isPresent() && (this.getPerchSeed() != 0 || !offset.get().equals(Vec3.ZERO));
    }
}

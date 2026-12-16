package it.hurts.shatterbyte.reanimal.common.entity.glow_stick;

import it.hurts.shatterbyte.reanimal.common.block.GlowLightBlock;
import it.hurts.shatterbyte.reanimal.common.blockentity.GlowLightBlockEntity;
import it.hurts.shatterbyte.reanimal.common.item.GlowStickItem;
import it.hurts.shatterbyte.reanimal.common.particle.ImpactParticleOptions;
import it.hurts.shatterbyte.reanimal.init.ReAnimalBlocks;
import it.hurts.shatterbyte.reanimal.init.ReAnimalItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

public class GlowStickEntity extends ThrowableItemProjectile implements GeoEntity {
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.glow_stick.idle");

    private static final double BOUNCE_DAMPING = 0.7D;
    private static final double BOUNCE_Y_CUTOFF = 0.18D;

    public static final float SIZE = 0.4F;

    private static final int MAX_LIFETIME = 6000;

    private static final float ENTITY_HIT_MARGIN = 0.3F;
    private static final UniformInt ATTACH_DURATION = UniformInt.of(600, 1200);
    private static final int DETACH_COOLDOWN = 20;

    private static final float STUCK_RENDER_HEIGHT = 0.085F;

    private static final EntityDataAccessor<Float> RENDER_YAW = SynchedEntityData.defineId(GlowStickEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> RENDER_TUMBLE = SynchedEntityData.defineId(GlowStickEntity.class, EntityDataSerializers.FLOAT);

    private static final EntityDataAccessor<Boolean> SETTLED = SynchedEntityData.defineId(GlowStickEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> STUCK_FACE = SynchedEntityData.defineId(GlowStickEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Integer> ATTACHED_ENTITY = SynchedEntityData.defineId(GlowStickEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> ATTACHED_OFFSET = SynchedEntityData.defineId(GlowStickEntity.class, EntityDataSerializers.VECTOR3);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private float renderYaw;
    private float renderYawO;
    private float renderTumble;
    private float renderTumbleO;
    private float renderHeight = 0.07F;
    private float renderHeightO = 0.07F;

    private float tumbleSpeed;
    private int restTicks;

    private int lifetimeTicks;
    private boolean stuckRendered;

    private UUID attachedTo;
    private int attachedTicks;
    private int attachmentCooldown;

    public GlowStickEntity(EntityType<? extends GlowStickEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(RENDER_YAW, 0F);
        this.entityData.define(RENDER_TUMBLE, 90F);

        this.entityData.define(SETTLED, false);
        this.entityData.define(STUCK_FACE, -1);

        this.entityData.define(ATTACHED_ENTITY, -1);
        this.entityData.define(ATTACHED_OFFSET, new Vector3f());
    }

    @Override
    protected Item getDefaultItem() {
        return ReAnimalItems.GLOW_STICK_WHITE;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);

        if (this.isSticky() && result.getEntity() instanceof LivingEntity host && host.isAlive()) {
            if (!this.level().isClientSide()) {
                var start = this.position();
                var hit = host.getBoundingBox().inflate(ENTITY_HIT_MARGIN).clip(start, start.add(this.getDeltaMovement()));

                this.stickTo(host, hit.orElse(result.getLocation()));
            }

            return;
        }

        if (this.level() instanceof ServerLevel)
            result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 0F);
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return this.attachmentCooldown == 0 && super.canHitEntity(entity);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (this.isSticky()) {
            this.stickTo(result);

            return;
        }

        var motion = this.getDeltaMovement();
        var hitPos = result.getLocation();
        var normal = Vec3.atLowerCornerOf(result.getDirection().getNormal());

        this.spawnImpactParticle(hitPos, normal, motion);

        var bounce = motion.subtract(normal.scale(2D * motion.dot(normal))).scale(BOUNCE_DAMPING);

        if (result.getDirection().getAxis() == Direction.Axis.Y && Math.abs(bounce.y) < BOUNCE_Y_CUTOFF)
            bounce = new Vec3(bounce.x, 0D, bounce.z);

        var pos = new Vec3(hitPos.x + normal.x * 0.01D, hitPos.y + normal.y * 0.01D, hitPos.z + normal.z * 0.01D);

        for (var i = 0; i < 2 && bounce.lengthSqr() > 1.0E-8D; i++) {
            var hit = this.level().clip(new ClipContext(pos, pos.add(bounce), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));

            if (hit.getType() != HitResult.Type.BLOCK)
                break;

            var hitLocation = hit.getLocation();

            if (hitLocation.distanceToSqr(pos) < 1.0E-10D)
                break;

            var hitNormal = Vec3.atLowerCornerOf(hit.getDirection().getNormal());

            this.spawnImpactParticle(hitLocation, hitNormal, bounce);

            bounce = bounce.subtract(hitNormal.scale(2D * bounce.dot(hitNormal))).scale(BOUNCE_DAMPING);

            if (hit.getDirection().getAxis() == Direction.Axis.Y && Math.abs(bounce.y) < BOUNCE_Y_CUTOFF)
                bounce = new Vec3(bounce.x, 0D, bounce.z);

            pos = new Vec3(
                    hitLocation.x + hitNormal.x * 0.01D,
                    hitLocation.y + hitNormal.y * 0.01D,
                    hitLocation.z + hitNormal.z * 0.01D
            );
        }

        this.setPos(pos.x, pos.y, pos.z);
        this.setDeltaMovement(bounce);
    }

    private void spawnImpactParticle(Vec3 position, Vec3 normal, Vec3 motion) {
        var speed = -motion.dot(normal);

        if (this.level() instanceof ServerLevel level && speed > this.getGravity() * 2D) {
            var impulse = normal.scale(Math.min(speed, 1D));
            var contact = position.add(normal.scale(0.01D));

            level.sendParticles(new ImpactParticleOptions(1F), contact.x, contact.y, contact.z, 0, impulse.x, impulse.y, impulse.z, 1D);
        }
    }

    private boolean isSticky() {
        return this.getItem().getItem() instanceof GlowStickItem glowStick && glowStick.isSticky();
    }

    public Direction getStuckFace() {
        var face = this.getEntityData().get(STUCK_FACE);

        return face < 0 ? null : Direction.from3DDataValue(face);
    }

    @Override
    public boolean isPushedByFluid() {
        return this.getStuckFace() == null;
    }

    public LivingEntity getAttachedEntity() {
        if (!this.level().isClientSide())
            return ((ServerLevel) this.level()).getEntity(this.attachedTo) instanceof LivingEntity living ? living : null;

        return this.level().getEntity(this.getEntityData().get(ATTACHED_ENTITY)) instanceof LivingEntity host ? host : null;
    }

    private boolean isAttached() {
        return this.attachedTo != null || this.getEntityData().get(ATTACHED_ENTITY) >= 0;
    }

    public Vec3 getAttachedOffset(LivingEntity host, float bodyRot) {
        var offset = this.getEntityData().get(ATTACHED_OFFSET);

        return new Vec3(offset.x() * host.getBbWidth(), offset.y() * host.getBbHeight(), offset.z() * host.getBbWidth()).yRot(-bodyRot * Mth.DEG_TO_RAD);
    }

    private void stickTo(LivingEntity host, Vec3 hitPosition) {
        var offset = hitPosition.subtract(host.position()).yRot(host.yBodyRot * Mth.DEG_TO_RAD);

        this.attachedTo = host.getUUID();
        this.attachedTicks = ATTACH_DURATION.sample(this.random);

        this.getEntityData().set(ATTACHED_ENTITY, host.getId());
        this.getEntityData().set(STUCK_FACE, -1);
        this.getEntityData().set(ATTACHED_OFFSET, new Vector3f((float) (offset.x / host.getBbWidth()), (float) (offset.y / host.getBbHeight()), (float) (offset.z / host.getBbWidth())));
        this.getEntityData().set(RENDER_YAW, this.random.nextFloat() * 360F);
        this.getEntityData().set(SETTLED, false);

        this.setDeltaMovement(Vec3.ZERO);
        this.setNoGravity(true);
    }

    private void tickAttached() {
        var host = this.getAttachedEntity();

        if (!this.level().isClientSide() && (host == null || !host.isAlive() || host.level() != this.level() || --this.attachedTicks <= 0)) {
            this.attachedTo = null;

            this.getEntityData().set(ATTACHED_ENTITY, -1);

            this.setNoGravity(false);

            this.attachmentCooldown = DETACH_COOLDOWN;

            this.setDeltaMovement(host == null ? Vec3.ZERO : host.getDeltaMovement());

            return;
        }

        if (host != null) {
            this.getEntityData().set(ATTACHED_ENTITY, host.getId());

            this.setPos(host.position().add(this.getAttachedOffset(host, host.yBodyRot)));
        }

        this.renderYaw = this.getEntityData().get(RENDER_YAW);
        this.renderYawO = this.renderYaw;
        this.renderTumble = 90F;
        this.renderTumbleO = 90F;
        this.renderHeight = STUCK_RENDER_HEIGHT;
        this.renderHeightO = STUCK_RENDER_HEIGHT;

        tryPlaceGlowLight(this.level(), this.blockPosition());

        if (!this.level().isClientSide() && this.lifetimeTicks > MAX_LIFETIME)
            this.expireToItem();
    }

    private void stickTo(BlockHitResult result) {
        var face = result.getDirection();
        var normal = Vec3.atLowerCornerOf(face.getNormal());
        var hitPos = result.getLocation();
        var y = face == Direction.DOWN ? hitPos.y - this.getBbHeight() - 0.01D : hitPos.y + normal.y * 0.01D;

        this.setPos(hitPos.x + normal.x * 0.01D, y, hitPos.z + normal.z * 0.01D);
        this.setDeltaMovement(Vec3.ZERO);
        this.setNoGravity(true);

        if (!this.level().isClientSide()) {
            this.getEntityData().set(RENDER_YAW, this.random.nextFloat() * 360F);
            this.getEntityData().set(STUCK_FACE, face.get3DDataValue());
        }
    }

    @Override
    public Vec3 getLightProbePosition(float partialTickTime) {
        var face = this.getStuckFace();

        if (face == null)
            return super.getLightProbePosition(partialTickTime);

        var normal = Vec3.atLowerCornerOf(face.getNormal());
        var base = face == Direction.DOWN ? this.position().add(0D, this.getBbHeight(), 0D) : this.position();

        return base.add(normal.scale(STUCK_RENDER_HEIGHT));
    }

    private boolean isSupported(Direction face) {
        var pos = face == Direction.DOWN ? this.position().add(0D, this.getBbHeight(), 0D) : this.position();
        var normal = Vec3.atLowerCornerOf(face.getNormal());
        var box = new AABB(pos.x - 0.03D, pos.y - 0.03D, pos.z - 0.03D, pos.x + 0.03D, pos.y + 0.03D, pos.z + 0.03D).expandTowards(-normal.x * 0.05D, -normal.y * 0.05D, -normal.z * 0.05D);

        return this.level().getBlockCollisions(this, box).iterator().hasNext();
    }

    private void tickStuck(Direction face) {
        this.renderYawO = this.renderYaw;
        this.renderTumbleO = this.renderTumble;
        this.renderHeightO = this.renderHeight;

        this.renderTumble = 90F;
        this.renderTumbleO = 90F;

        if (!this.stuckRendered) {
            this.renderYaw = this.getEntityData().get(RENDER_YAW);
            this.renderYawO = this.renderYaw;
            this.renderHeight = STUCK_RENDER_HEIGHT;
            this.renderHeightO = STUCK_RENDER_HEIGHT;
            this.stuckRendered = true;
        }

        if (this.tickCount > 1)
            tryPlaceGlowLight(this.level(), BlockPos.containing(this.position()));

        if (this.level().isClientSide())
            return;

        if (this.tickCount % 5 == 0 && !this.isSupported(face)) {
            this.getEntityData().set(STUCK_FACE, -1);
            this.getEntityData().set(SETTLED, false);

            this.setNoGravity(false);
            this.restTicks = 0;
        }

        if (this.lifetimeTicks > MAX_LIFETIME)
            this.expireToItem();
    }

    @Override
    public void tick() {
        if (!this.level().isClientSide())
            this.lifetimeTicks++;

        if (this.isAttached()) {
            this.baseTick();

            this.tickAttached();

            return;
        }

        super.tick();

        if (this.isAttached()) {
            this.tickAttached();

            return;
        }

        if (this.attachmentCooldown > 0)
            this.attachmentCooldown--;

        var stuckFace = this.getStuckFace();

        if (stuckFace != null) {
            this.tickStuck(stuckFace);

            return;
        }

        this.stuckRendered = false;

        if (this.tickCount > 20)
            for (var entity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox()))
                this.setDeltaMovement(this.position().subtract(entity.position()).normalize().multiply(0.35F, 0F, 0.35F).add(0F, 0.2F, 0F));

        this.renderYawO = this.renderYaw;
        this.renderTumbleO = this.renderTumble;
        this.renderHeightO = this.renderHeight;

        var motion = this.getDeltaMovement();

        if (this.tickCount > 1)
            tryPlaceGlowLight(this.level(), BlockPos.containing(this.position()));

        var horSqr = motion.x * motion.x + motion.z * motion.z;
        var grounded = this.isGrounded();

        var tumbleRad = this.renderTumble * Mth.DEG_TO_RAD;
        var targetHeight = grounded
                ? 0.3125F * Math.abs(Mth.cos(tumbleRad)) + 0.07F * Math.abs(Mth.sin(tumbleRad))
                : 0.15F;

        this.renderHeight = Mth.lerp(0.3F, this.renderHeight, targetHeight);

        if (this.getEntityData().get(SETTLED)) {
            if (!this.level().isClientSide() && (horSqr > 0.0025D || !grounded || motion.y > 0.05D)) {
                this.getEntityData().set(SETTLED, false);

                this.restTicks = 0;
            } else {
                this.renderYaw = Mth.rotLerp(0.3F, this.renderYaw, this.getEntityData().get(RENDER_YAW));
                this.renderTumble = Mth.lerp(0.3F, this.renderTumble, this.getEntityData().get(RENDER_TUMBLE));
                this.tumbleSpeed = 0F;
            }
        }

        if (!this.getEntityData().get(SETTLED)) {
            if (horSqr > 4.0E-4D) {
                var targetYaw = (float) (Mth.atan2(motion.x, motion.z) * (180F / (float) Math.PI));

                this.renderYaw = Mth.rotLerp(grounded ? 0.15F : 0.3F, this.renderYaw, targetYaw);
            }

            if (!grounded) {
                var targetSpin = Mth.clamp((float) motion.length() * 130F, 10F, 40F);

                this.tumbleSpeed = Mth.lerp(0.25F, this.tumbleSpeed, targetSpin);
                this.renderTumble += this.tumbleSpeed;
            } else {
                this.tumbleSpeed *= 0.7F;
                this.renderTumble += this.tumbleSpeed;

                var flat = Math.round((this.renderTumble - 90F) / 180F) * 180F + 90F;

                this.renderTumble = Mth.lerp(this.tumbleSpeed < 3F ? 0.3F : 0.08F, this.renderTumble, flat);

                if (horSqr < 4.0E-4D && Math.abs(this.renderTumble - flat) < 1.5F)
                    this.restTicks++;
                else
                    this.restTicks = 0;

                if (!this.level().isClientSide() && this.restTicks > 5) {
                    this.renderTumble = flat;

                    this.getEntityData().set(RENDER_YAW, this.renderYaw);
                    this.getEntityData().set(RENDER_TUMBLE, flat);
                    this.getEntityData().set(SETTLED, true);
                }
            }

            if (this.renderTumble > 1800F) {
                this.renderTumble -= 1800F;
                this.renderTumbleO -= 1800F;
            }
        }

        if (!this.level().isClientSide() && this.lifetimeTicks > MAX_LIFETIME)
            this.expireToItem();
    }

    private boolean isGrounded() {
        var pos = this.position();
        var box = new AABB(pos.x - 0.05D, pos.y - 0.06D, pos.z - 0.05D, pos.x + 0.05D, pos.y + 0.01D, pos.z + 0.05D);

        return this.level().getBlockCollisions(this, box).iterator().hasNext();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putFloat("renderYaw", this.renderYaw);
        tag.putFloat("renderTumble", this.renderTumble);

        tag.putInt("lifetimeTicks", this.lifetimeTicks);
        tag.putBoolean("settled", this.getEntityData().get(SETTLED));
        tag.putInt("stuckFace", this.getEntityData().get(STUCK_FACE));

        if (this.attachedTo != null)
            tag.putUUID("attachedTo", this.attachedTo);

        tag.putInt("attachedTicks", this.attachedTicks);

        var offset = this.getEntityData().get(ATTACHED_OFFSET);

        tag.put("attachedOffset", Vec3.CODEC.encodeStart(NbtOps.INSTANCE, new Vec3(offset.x(), offset.y(), offset.z())).result().orElseThrow());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.renderYaw = tag.getFloat("renderYaw");
        this.renderTumble = tag.contains("renderTumble") ? tag.getFloat("renderTumble") : 90F;

        this.lifetimeTicks = tag.getInt("lifetimeTicks");

        this.renderYawO = this.renderYaw;
        this.renderTumbleO = this.renderTumble;

        var flat = Math.round((this.renderTumble - 90F) / 180F) * 180F + 90F;

        this.getEntityData().set(RENDER_YAW, this.renderYaw);
        this.getEntityData().set(RENDER_TUMBLE, flat);

        this.getEntityData().set(SETTLED, tag.getBoolean("settled"));
        this.getEntityData().set(STUCK_FACE, tag.contains("stuckFace") ? tag.getInt("stuckFace") : -1);

        this.attachedTo = tag.hasUUID("attachedTo") ? tag.getUUID("attachedTo") : null;
        this.attachedTicks = tag.getInt("attachedTicks");

        Vec3.CODEC.parse(NbtOps.INSTANCE, tag.get("attachedOffset")).result().ifPresent(offset -> this.getEntityData().set(ATTACHED_OFFSET, new Vector3f((float) offset.x, (float) offset.y, (float) offset.z)));

        if (this.getStuckFace() != null || this.isAttached())
            this.setNoGravity(true);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);

        if (this.tickCount == 0 && this.level().isClientSide() && this.getEntityData().get(SETTLED)) {
            this.renderYaw = this.getEntityData().get(RENDER_YAW);
            this.renderTumble = this.getEntityData().get(RENDER_TUMBLE);
            this.renderYawO = this.renderYaw;
            this.renderTumbleO = this.renderTumble;
        }
    }

    public static void tryPlaceGlowLight(Level level, BlockPos basePos) {
        tryPlaceGlowLight(level, basePos, 15);
    }

    public static void tryPlaceGlowLight(Level level, BlockPos basePos, int lightLevel) {
        if (level.isClientSide())
            return;

        var pos = findLightPos(level, basePos);

        if (pos == null)
            return;

        var state = level.getBlockState(pos);

        if (!state.is(ReAnimalBlocks.GLOW_LIGHT)) {
            var glowState = ReAnimalBlocks.GLOW_LIGHT.defaultBlockState().setValue(GlowLightBlock.LEVEL, lightLevel);
            var fluid = state.getFluidState();

            if (fluid.isEmpty())
                level.setBlockAndUpdate(pos, glowState);
            else
                ReAnimalBlocks.GLOW_LIGHT.placeLiquid(level, pos, glowState, fluid);
        }

        if (level.getBlockEntity(pos) instanceof GlowLightBlockEntity glowLight)
            glowLight.refresh(lightLevel);
    }

    @Nullable
    public static BlockPos findLightPos(Level level, BlockPos base) {
        var candidates = new BlockPos[]{
                base,
                base.above(),
                base.below(),
                base.north(),
                base.south(),
                base.east(),
                base.west()
        };

        for (var pos : candidates)
            if (level.getBlockState(pos).is(ReAnimalBlocks.GLOW_LIGHT))
                return pos;

        for (var pos : candidates) {
            if (canPlaceLightAt(level, pos))
                return pos;
        }

        return null;
    }

    private static boolean canPlaceLightAt(Level level, BlockPos pos) {
        var state = level.getBlockState(pos);

        if (state.isAir())
            return true;

        var fluid = state.getFluidState();

        return !fluid.isEmpty() && state == fluid.createLegacyBlock() && ReAnimalBlocks.GLOW_LIGHT.canWaterlog(level, pos, fluid.getType());
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.getAttachedEntity() == player)
            return InteractionResult.PASS;

        if (this.isAttached() || this.tickCount > 20) {
            if (this.level().isClientSide())
                return InteractionResult.SUCCESS;

            if (player.getInventory().add(this.getItem().copy())) {
                this.discard();

                return InteractionResult.CONSUME;
            }
        }

        return InteractionResult.PASS;
    }

    @Override
    public boolean isPickable() {
        return !this.isAttached();
    }

    @Override
    public float getPickRadius() {
        return 0F;
    }

    private void expireToItem() {
        if (!this.level().isClientSide())
            this.spawnAtLocation(this.getItem().copy());

        this.discard();
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 0, this::mainPredicate));
    }

    private PlayState mainPredicate(AnimationState<GlowStickEntity> state) {
        state.getController().setAnimation(IDLE);

        return PlayState.CONTINUE;
    }

    public float getRenderYaw(float partialTick) {
        return Mth.rotLerp(partialTick, this.renderYawO, this.renderYaw);
    }

    public float getRenderHeight(float partialTick) {
        return Mth.lerp(partialTick, this.renderHeightO, this.renderHeight);
    }

    public float getRenderTumble(float partialTick) {
        return Mth.lerp(partialTick, this.renderTumbleO, this.renderTumble);
    }

    public record TrailProvider(GlowStickEntity entity) implements it.hurts.octostudios.octolib.modules.particles.trail.TrailProvider {

        private static int toColorWithAlpha(int alpha, int rgb) {
            return (alpha << 24) | (rgb & 0xFFFFFF);
        }

        private static int getBaseColor(Item item) {
            if (item instanceof GlowStickItem glowStick)
                item = glowStick.getBase();

            return getGlowStickBaseColor(item);
        }

        private static int getGlowStickBaseColor(Item item) {
            if (item == ReAnimalItems.GLOW_STICK_WHITE)
                return 0xFFFFFF;

            if (item == ReAnimalItems.GLOW_STICK_ORANGE)
                return 0xFFA500;

            if (item == ReAnimalItems.GLOW_STICK_MAGENTA)
                return 0xFF00FF;

            if (item == ReAnimalItems.GLOW_STICK_LIGHT_BLUE)
                return 0x55FFFF;

            if (item == ReAnimalItems.GLOW_STICK_YELLOW)
                return 0xFFFF55;

            if (item == ReAnimalItems.GLOW_STICK_LIME)
                return 0x55FF55;

            if (item == ReAnimalItems.GLOW_STICK_PINK)
                return 0xFF55FF;

            if (item == ReAnimalItems.GLOW_STICK_GRAY)
                return 0x555555;

            if (item == ReAnimalItems.GLOW_STICK_LIGHT_GRAY)
                return 0xAAAAAA;

            if (item == ReAnimalItems.GLOW_STICK_CYAN)
                return 0x00AAAA;

            if (item == ReAnimalItems.GLOW_STICK_PURPLE)
                return 0xAA00AA;

            if (item == ReAnimalItems.GLOW_STICK_BLUE)
                return 0x5555FF;

            if (item == ReAnimalItems.GLOW_STICK_BROWN)
                return 0xAA5500;

            if (item == ReAnimalItems.GLOW_STICK_GREEN)
                return 0x00AA00;

            if (item == ReAnimalItems.GLOW_STICK_RED)
                return 0xFF0000;

            if (item == ReAnimalItems.GLOW_STICK_BLACK)
                return 0x000000;

            return 0xFFFFFF;
        }

        private static int getTailColor(Item item) {
            if (item instanceof GlowStickItem glowStick)
                item = glowStick.getBase();

            if (item == ReAnimalItems.GLOW_STICK_WHITE)
                return 0x66E0FF;

            if (item == ReAnimalItems.GLOW_STICK_ORANGE)
                return 0xFF6B2A;

            if (item == ReAnimalItems.GLOW_STICK_MAGENTA)
                return 0xFF7FB8;

            if (item == ReAnimalItems.GLOW_STICK_LIGHT_BLUE)
                return 0x66FFC9;

            if (item == ReAnimalItems.GLOW_STICK_YELLOW)
                return 0xFF9A2E;

            if (item == ReAnimalItems.GLOW_STICK_LIME)
                return 0x55FF7A;

            if (item == ReAnimalItems.GLOW_STICK_PINK)
                return 0xFF66B3;

            if (item == ReAnimalItems.GLOW_STICK_GRAY)
                return 0xDADADA;

            if (item == ReAnimalItems.GLOW_STICK_LIGHT_GRAY)
                return 0xFFFFFF;

            if (item == ReAnimalItems.GLOW_STICK_CYAN)
                return 0x66E0FF;

            if (item == ReAnimalItems.GLOW_STICK_PURPLE)
                return 0xFF66D6;

            if (item == ReAnimalItems.GLOW_STICK_BLUE)
                return 0x66FFE6;

            if (item == ReAnimalItems.GLOW_STICK_BROWN)
                return 0xFF9A2E;

            if (item == ReAnimalItems.GLOW_STICK_GREEN)
                return 0x7CFF4A;

            if (item == ReAnimalItems.GLOW_STICK_RED)
                return 0xFF9A2E;

            if (item == ReAnimalItems.GLOW_STICK_BLACK)
                return 0x5B2A90;

            return 0x66E0FF;
        }

        private int getFadeInColorForItem() {
            var item = this.entity.getItem().getItem();

            return toColorWithAlpha(0xFF, getBaseColor(item));
        }

        private int getFadeOutColorForItem() {
            var item = this.entity.getItem().getItem();

            return toColorWithAlpha(0x80, getTailColor(item));
        }

        @Override
        public Vec3 getTrailPosition(float partialTicks) {
            return this.entity.getPosition(partialTicks).add(0F, 0.15F, 0F);
        }

        @Override
        public int getTrailUpdateFrequency() {
            return 1;
        }

        @Override
        public boolean isTrailAlive() {
            return this.entity.isAlive();
        }

        @Override
        public boolean isTrailGrowing() {
            return this.entity.tickCount > 1 && !this.entity.isAttached();
        }

        @Override
        public int getTrailMaxLength() {
            return 5;
        }

        @Override
        public int getTrailFadeInColor() {
            return getFadeInColorForItem();
        }

        @Override
        public int getTrailFadeOutColor() {
            return getFadeOutColorForItem();
        }

        @Override
        public double getTrailScale() {
            return 0.1F;
        }
    }
}

package it.hurts.shatterbyte.reanimal.common.entity.butterfly;

import com.mojang.serialization.Dynamic;
import it.hurts.shatterbyte.reanimal.common.entity.BrainUtil;
import it.hurts.shatterbyte.reanimal.common.entity.VariantAnimal;
import it.hurts.shatterbyte.reanimal.common.entity.hedgehog.HedgehogEntity;
import it.hurts.shatterbyte.reanimal.common.entity.insect.FlyingInsectEntity;
import it.hurts.shatterbyte.reanimal.init.ReAnimalEntities;
import it.hurts.shatterbyte.reanimal.init.ReAnimalSoundEvents;
import it.hurts.shatterbyte.reanimal.init.ReAnimalTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ButterflyEntity extends FlyingInsectEntity implements GeoEntity, VariantAnimal {
    private static final int WATER_DAMAGE_DELAY = 100;
    private static final int WATER_DAMAGE_INTERVAL = 20;

    private static final TagKey<Biome> IS_SNOWY = TagKey.create(Registries.BIOME, new ResourceLocation("c", "is_snowy"));
    private static final TagKey<Biome> IS_DESERT = TagKey.create(Registries.BIOME, new ResourceLocation("c", "is_desert"));
    private static final TagKey<Biome> IS_SWAMP = TagKey.create(Registries.BIOME, new ResourceLocation("c", "is_swamp"));

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("animation.butterfly.idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.butterfly.walk");
    private static final RawAnimation FLY = RawAnimation.begin().thenLoop("animation.butterfly.fly");

    private static final RawAnimation BABY_IDLE = RawAnimation.begin().thenLoop("animation.butterfly_baby.idle");
    private static final RawAnimation BABY_WALK = RawAnimation.begin().thenLoop("animation.butterfly_baby.walk");
    private static final RawAnimation BABY_FLY = RawAnimation.begin().thenLoop("animation.butterfly_baby.fly");

    private static final int VARIANTS = 5;

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(ButterflyEntity.class, EntityDataSerializers.INT);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int ticksInWater;

    private boolean hoveringNearFlower;

    @Override
    public int getVariant() {
        return this.getEntityData().get(VARIANT);
    }

    @Override
    public void setVariant(int variant) {
        this.getEntityData().set(VARIANT, Mth.clamp(variant, 0, VARIANTS - 1));
    }

    public void setHoveringNearFlower(boolean hoveringNearFlower) {
        this.hoveringNearFlower = hoveringNearFlower;
    }

    public ButterflyEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);

        this.setMaxUpStep(1.1F);

        this.lookControl = new LookControl(this) {
            @Override
            public void tick() {
                super.tick();

                if (ButterflyEntity.this.hoveringNearFlower) {
                    ButterflyEntity.this.setYRot(ButterflyEntity.this.yHeadRot);
                    ButterflyEntity.this.yBodyRot = ButterflyEntity.this.yHeadRot;
                }
            }
        };

        if (!level.isClientSide())
            this.setVariant(this.getRandom().nextInt(VARIANTS));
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
    protected void customServerAiStep() {
        var serverLevel = (ServerLevel) this.level();

        if (this.isInWater()) {
            ++this.ticksInWater;

            if (this.ticksInWater >= WATER_DAMAGE_DELAY) {
                this.hurt(this.damageSources().drown(), 1F);

                this.ticksInWater -= WATER_DAMAGE_INTERVAL;
            }
        } else if (this.ticksInWater > 0)
            --this.ticksInWater;

        if (this.updateShelterNavigation(serverLevel))
            ButterflyAI.updateActivity(this);

        if (!this.isExposedToPrecipitation())
            this.tickScared(serverLevel);

        if (!this.isPerched()) {
            this.getBrain().tick(serverLevel, this);

            ButterflyAI.updateActivity(this);
        }

        super.customServerAiStep();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();

        this.entityData.define(VARIANT, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("variant", this.getVariant());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        this.setVariant(tag.contains("variant") ? tag.getInt("variant") : this.getVariant());
    }

    @Override
    protected Brain.Provider<ButterflyEntity> brainProvider() {
        return ButterflyAI.BRAIN_PROVIDER;
    }

    @Override
    protected Brain<ButterflyEntity> makeBrain(Dynamic<?> dynamic) {
        return ButterflyAI.makeBrain(this.brainProvider().makeBrain(dynamic));
    }

    @Override
    @SuppressWarnings("unchecked")
    public Brain<ButterflyEntity> getBrain() {
        return (Brain<ButterflyEntity>) super.getBrain();
    }

    @Override
    protected void stopBrainTasks(ServerLevel level) {
        this.getBrain().stopAll(level, this);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ReAnimalTags.Items.BUTTERFLY_FOOD);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ReAnimalSoundEvents.BUTTERFLY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ReAnimalSoundEvents.BUTTERFLY_DEATH;
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return ReAnimalEntities.BUTTERFLY.create(level);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 5, this::mainPredicate));
    }

    private void tickScared(ServerLevel level) {
        var threat = BrainUtil.findNearbyThreat(level, this, 5D, 2D, this::isScaredBy);

        if (threat == null || this.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING))
            return;

        this.stopResting();

        if (this.getNavigation().isDone()) {
            var flightDirection = this.getDeltaMovement().multiply(1, 0, 1).normalize();
            var awayFromThreat = this.position().subtract(threat.position()).multiply(1D, 0D, 1D).normalize();

            if (flightDirection.dot(awayFromThreat) < 0D)
                flightDirection = flightDirection.scale(-1D);

            flightDirection = awayFromThreat.scale(0.5D).add(flightDirection.scale(0.5D)).normalize();

            var center = this.position().add(flightDirection.scale(16));
            var ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(center));
            var target = Vec3.atCenterOf(ground);

            this.getNavigation().moveTo(target.x, target.y, target.z, 1D);
        }
    }

    public boolean isScaredBy(LivingEntity entity) {
        if (!this.getBoundingBox().inflate(5F, 2F, 5F).intersects(entity.getBoundingBox()))
            return false;
        else if (entity instanceof Frog || entity instanceof HedgehogEntity)
            return true;
        else if (this.getLastHurtByMob() == entity)
            return true;
        else if (entity instanceof Player player)
            return !player.isSpectator() && player != this.getLeashHolder() && (player.isSprinting() || player.isPassenger());
        else
            return false;
    }

    private PlayState mainPredicate(AnimationState<ButterflyEntity> state) {
        var controller = state.getController();
        var entity = state.getAnimatable();

        var baby = entity.isBaby();
        var idle = baby ? BABY_IDLE : IDLE;

        if (entity.isResting() || entity.isExposedToPrecipitation())
            controller.setAnimation(entity.isCrawling() ? (baby ? BABY_WALK : WALK) : idle);
        else if (!entity.isPerched() && (state.isMoving() || !entity.onGround()))
            controller.setAnimation(baby ? BABY_FLY : FLY);
        else
            controller.setAnimation(idle);

        return PlayState.CONTINUE;
    }

    public static boolean checkButterflySpawnRules(EntityType<ButterflyEntity> type, ServerLevelAccessor level, MobSpawnType reason, BlockPos pos, RandomSource random) {
        var biome = level.getBiome(pos);

        if (biome.is(IS_SNOWY) || biome.is(IS_DESERT) || biome.is(IS_SWAMP))
            return false;

        return Animal.checkAnimalSpawnRules(type, level, reason, pos, random);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 2D)
                .add(Attributes.MOVEMENT_SPEED, 0.16D)
                .add(Attributes.FLYING_SPEED, 0.16D)
                .add(Attributes.FOLLOW_RANGE, 8D);
    }
}

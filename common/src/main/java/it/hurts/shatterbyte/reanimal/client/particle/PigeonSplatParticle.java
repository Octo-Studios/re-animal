package it.hurts.shatterbyte.reanimal.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import org.joml.Quaternionf;

public class PigeonSplatParticle extends TextureSheetParticle {
    private static final float FADE_START = 0.75F;

    private final ClipContext supportCheck;
    private BlockPos supportPos;
    private BlockState supportState;

    public PigeonSplatParticle(ClientLevel level, double x, double y, double z, TextureAtlasSprite sprite) {
        super(level, x, y, z);

        this.setSprite(sprite);

        var position = new Vec3(x, y, z);

        this.supportCheck = new ClipContext(position, position.subtract(0D, 1D, 0D), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, new EntityCollisionContext(false, y, ItemStack.EMPTY, fluid -> false, null) {});

        this.lifetime = 2400 + this.random.nextInt(1200);
        this.gravity = 0F;
        this.hasPhysics = false;

        this.xd = 0D;
        this.yd = 0D;
        this.zd = 0D;

        this.quadSize = 0.1F + this.random.nextFloat() * 0.08F;
        this.roll = this.random.nextFloat() * Mth.TWO_PI;
        this.oRoll = this.roll;
    }

    @Override
    public void tick() {
        super.tick();

        if (this.supportPos != null && this.level.getBlockState(this.supportPos) == this.supportState)
            return;

        var hit = this.level.clip(this.supportCheck);

        if (hit.getType() == HitResult.Type.MISS || hit.isInside() || this.y > hit.getLocation().y + 1D / 16D) {
            this.remove();

            return;
        }

        this.supportPos = hit.getBlockPos();
        this.supportState = this.level.getBlockState(this.supportPos);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTickTime) {
        var progress = (this.age + partialTickTime) / this.lifetime;

        this.alpha = 1F - Mth.clamp((progress - FADE_START) / (1F - FADE_START), 0F, 1F);

        var rotation = new Quaternionf();

        rotation.rotationX(-Mth.HALF_PI);
        rotation.rotateZ(this.roll);

        this.renderRotatedQuad(buffer, camera, rotation, partialTickTime);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux) {
            return new PigeonSplatParticle(level, x, y, z, this.sprites.get(level.random));
        }
    }
}

package it.hurts.shatterbyte.reanimal.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import it.hurts.shatterbyte.reanimal.common.particle.ImpactParticleOptions;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class ImpactParticle extends TextureSheetParticle {
    private static final float PIXEL_SIZE = 1F / 16F;

    private final Vec3 normal;
    private final Quaternionf orientation;
    private final Quaternionf backOrientation;

    private final float strength;
    private final float sizeScale;

    public ImpactParticle(ClientLevel level, double x, double y, double z, Vec3 impulse, TextureAtlasSprite sprite, float sizeScale) {
        super(level, x, y, z);

        this.setSprite(sprite);

        var direction = impulse.normalize();

        this.normal = direction.equals(Vec3.ZERO) ? Vec3.atLowerCornerOf(Direction.UP.getNormal()) : direction;
        this.orientation = new Quaternionf().rotationTo(0F, 0F, 1F, (float) this.normal.x, (float) this.normal.y, (float) this.normal.z);
        this.backOrientation = new Quaternionf(this.orientation).rotateY((float) Math.PI);

        this.strength = (float) Math.min(impulse.length(), 1D);
        this.sizeScale = sizeScale;
        this.quadSize = (this.radius(1F) + 0.5F) * PIXEL_SIZE * Mth.SQRT_OF_TWO;

        this.lifetime = 10;
        this.hasPhysics = false;
    }

    private int radius(float progress) {
        return Math.max(1, Math.round((2F + progress * (5F + this.strength * 4F)) * this.sizeScale));
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        var progress = Math.min(1F, (this.age + partialTick) / this.lifetime);

        var radius = this.radius(progress);
        var innerRadiusSqr = radius * (radius - 1);
        var outerRadiusSqr = radius * (radius + 1);

        var remaining = 1F - progress;
        var alpha = remaining * remaining * (0.4F + this.strength * 0.4F);

        var light = this.getLightColor(partialTick);
        var u = this.sprite.getU(0.5F);
        var v = this.sprite.getV(0.5F);

        var toCamera = camera.getPosition().subtract(this.x, this.y, this.z);
        var facing = this.normal.dot(toCamera) < 0D ? this.backOrientation : this.orientation;

        var pose = new Matrix4f().translation((float) -toCamera.x, (float) -toCamera.y, (float) -toCamera.z).rotate(facing).scale(PIXEL_SIZE);

        for (var y = -radius; y <= radius; y++) {
            for (var x = -radius; x <= radius; x++) {
                var distanceSqr = x * x + y * y;

                if (distanceSqr <= innerRadiusSqr || distanceSqr > outerRadiusSqr)
                    continue;

                buffer.addVertex(pose, x + 0.5F, y - 0.5F, 0F).setUv(u, v).setColor(1F, 1F, 1F, alpha).setLight(light);
                buffer.addVertex(pose, x + 0.5F, y + 0.5F, 0F).setUv(u, v).setColor(1F, 1F, 1F, alpha).setLight(light);
                buffer.addVertex(pose, x - 0.5F, y + 0.5F, 0F).setUv(u, v).setColor(1F, 1F, 1F, alpha).setLight(light);
                buffer.addVertex(pose, x - 0.5F, y - 0.5F, 0F).setUv(u, v).setColor(1F, 1F, 1F, alpha).setLight(light);
            }
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<ImpactParticleOptions> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(ImpactParticleOptions options, ClientLevel level, double x, double y, double z, double impulseX, double impulseY, double impulseZ) {
            return new ImpactParticle(level, x, y, z, new Vec3(impulseX, impulseY, impulseZ), this.sprites.get(level.random), options.getScale());
        }
    }
}

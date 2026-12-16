package it.hurts.shatterbyte.reanimal.common.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import it.hurts.shatterbyte.reanimal.init.ReAnimalParticleTypes;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;

public class ImpactParticleOptions implements ParticleOptions {
    public static final Codec<ImpactParticleOptions> CODEC = Codec.floatRange(0.01F, 4F).optionalFieldOf("scale", 1F)
            .xmap(ImpactParticleOptions::new, ImpactParticleOptions::getScale).codec();

    public static final Deserializer<ImpactParticleOptions> DESERIALIZER = new Deserializer<>() {
        @Override
        public ImpactParticleOptions fromCommand(ParticleType<ImpactParticleOptions> type, StringReader reader) throws CommandSyntaxException {
            if (!reader.canRead())
                return new ImpactParticleOptions(1F);

            reader.expect(' ');

            return new ImpactParticleOptions(reader.readFloat());
        }

        @Override
        public ImpactParticleOptions fromNetwork(ParticleType<ImpactParticleOptions> type, FriendlyByteBuf buffer) {
            return new ImpactParticleOptions(buffer.readFloat());
        }
    };

    private final float scale;

    public ImpactParticleOptions(float scale) {
        this.scale = Mth.clamp(scale, 0.01F, 4F);
    }

    public float getScale() {
        return this.scale;
    }

    @Override
    public ParticleType<ImpactParticleOptions> getType() {
        return ReAnimalParticleTypes.IMPACT;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.scale);
    }

    @Override
    public String writeToString() {
        return BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()) + " " + this.scale;
    }
}

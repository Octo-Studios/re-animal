package it.hurts.shatterbyte.reanimal.mixin.sodium;

import it.hurts.shatterbyte.reanimal.client.light.compat.SodiumGlow;
import me.jellysquid.mods.sodium.client.render.chunk.compile.ChunkBuildBuffers;
import me.jellysquid.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import me.jellysquid.mods.sodium.client.world.WorldSlice;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.FluidRenderer", remap = false)
public abstract class SodiumFluidRendererMixin {
    @Unique
    private BlockPos reanimal$anchor;

    @Inject(method = "render", at = @At("HEAD"))
    private void reanimal$rememberOrigin(WorldSlice slice, FluidState fluidState, BlockPos pos, BlockPos origin, ChunkBuildBuffers buffers, CallbackInfo callback) {
        this.reanimal$anchor = SodiumGlow.anchor(pos);
    }

    @ModifyArg(method = "writeQuad", at = @At(value = "INVOKE", target = "Lme/jellysquid/mods/sodium/client/render/chunk/vertex/builder/ChunkMeshBufferBuilder;push([Lme/jellysquid/mods/sodium/client/render/chunk/vertex/format/ChunkVertexEncoder$Vertex;Lme/jellysquid/mods/sodium/client/render/chunk/terrain/material/Material;)V"), index = 0)
    private ChunkVertexEncoder.Vertex[] reanimal$tintGlowLight(ChunkVertexEncoder.Vertex[] vertices) {
        return SodiumGlow.tint(vertices, this.reanimal$anchor);
    }
}

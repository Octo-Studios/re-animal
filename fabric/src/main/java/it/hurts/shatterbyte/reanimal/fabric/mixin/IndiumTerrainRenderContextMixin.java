package it.hurts.shatterbyte.reanimal.fabric.mixin;

import it.hurts.shatterbyte.reanimal.client.light.compat.SodiumGlow;
import me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderContext;
import me.jellysquid.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "link.infra.indium.renderer.render.TerrainRenderContext", remap = false)
public abstract class IndiumTerrainRenderContextMixin {
    @Unique
    private BlockPos reanimal$anchor;

    @Inject(method = "tessellateBlock", at = @At("HEAD"))
    private void reanimal$rememberOrigin(BlockRenderContext context, CallbackInfo callback) {
        this.reanimal$anchor = SodiumGlow.anchor(context.pos());
    }

    @ModifyArg(method = "bufferQuad", at = @At(value = "INVOKE", target = "Lme/jellysquid/mods/sodium/client/render/chunk/vertex/builder/ChunkMeshBufferBuilder;push([Lme/jellysquid/mods/sodium/client/render/chunk/vertex/format/ChunkVertexEncoder$Vertex;Lme/jellysquid/mods/sodium/client/render/chunk/terrain/material/Material;)V"), index = 0)
    private ChunkVertexEncoder.Vertex[] reanimal$tintGlowLight(ChunkVertexEncoder.Vertex[] vertices) {
        return SodiumGlow.tint(vertices, this.reanimal$anchor);
    }
}

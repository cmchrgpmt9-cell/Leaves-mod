package com.leaves.mixin;

import me.jellysquid.mods.sodium.client.render.chunk.format.ModelVertexSink;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "me.jellysquid.mods.sodium.client.render.pipeline.FluidRenderer", remap = false)
public class FluidMixin {
    @Unique private boolean leaves$water;

    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, remap = false)
    private FluidState leaves$check(FluidState state) {
        leaves$water = state.getType() == Fluids.WATER || state.getType() == Fluids.FLOWING_WATER;
        return state;
    }

    @Redirect(method = "flushQuad", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lme/jellysquid/mods/sodium/client/render/chunk/format/ModelVertexSink;writeQuad(FFFIFFI)V"))
    private void leaves$mark(ModelVertexSink sink, float x, float y, float z, int color, float u, float v, int light) {
        if (leaves$water && y - (float) Math.floor(y) > 0.5f) {
            color = (color & 0x00FFFFFF) | (251 << 24);
        }
        sink.writeQuad(x, y, z, color, u, v, light);
    }
}

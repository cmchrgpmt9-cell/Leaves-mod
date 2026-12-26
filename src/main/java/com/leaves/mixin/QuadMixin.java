package com.leaves.mixin;

import me.jellysquid.mods.sodium.client.render.chunk.format.ModelVertexSink;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.LilyPadBlock;
import net.minecraft.block.SugarCaneBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockDisplayReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = "me.jellysquid.mods.sodium.client.render.pipeline.BlockRenderer", remap = false)
public class QuadMixin {
    @Redirect(method = "renderQuad", remap = false, at = @At(value = "INVOKE", remap = false,
            target = "Lme/jellysquid/mods/sodium/client/render/chunk/format/ModelVertexSink;writeQuad(FFFIFFI)V"))
    private void leaves$mark(ModelVertexSink sink, float x, float y, float z, int color, float u, float v, int light,
                             IBlockDisplayReader world, BlockState state, BlockPos pos) {
        Block block = state.getBlock();
        int code = 0;
        if (block instanceof LeavesBlock || block instanceof VineBlock || block instanceof SugarCaneBlock) {
            code = 1;
        } else if (block instanceof LilyPadBlock) {
            code = 5;
        } else if (block instanceof BushBlock) {
            boolean top = y > 0.5f;
            if (block instanceof DoublePlantBlock) {
                boolean upper = state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER;
                if (upper) code = top ? 2 : 3;
                else if (top) code = 3;
            } else if (top) {
                code = 2;
            }
        }
        if (code != 0) color = (color & 0x00FFFFFF) | ((255 - code) << 24);
        sink.writeQuad(x, y, z, color, u, v, light);
    }
}

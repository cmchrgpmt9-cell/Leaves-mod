package com.leaves.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.shader.ChunkRenderShaderBackend", remap = false)
public class TimeMixin {
    @Inject(method = "begin", at = @At("RETURN"), remap = false)
    private void leaves$time(MatrixStack matrices, CallbackInfo ci) {
        int program = GL20.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        float time = (System.currentTimeMillis() % 3600000L) / 1000.0f;
        float wind = 1.0f;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            wind += 0.5f * mc.level.getRainLevel(1.0f) + 0.6f * mc.level.getThunderLevel(1.0f);
        }
        GL20.glUniform1f(GL20.glGetUniformLocation(program, "u_Time"), time);
        GL20.glUniform1f(GL20.glGetUniformLocation(program, "u_Wind"), wind);
    }
}

package com.leaves.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.shader.ChunkRenderShaderBackend", remap = false)
public class TimeMixin {
    @Unique private boolean leaves$on = true, leaves$held;
    @Unique private float leaves$wet;
    @Unique private long leaves$last;

    @Inject(method = "begin", at = @At("RETURN"), remap = false)
    private void leaves$update(MatrixStack matrices, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        float step = Math.min((now - leaves$last) / 1000.0f, 1.0f);
        leaves$last = now;
        float time = (now % 3600000L) / 1000.0f;

        boolean down = GLFW.glfwGetKey(GLFW.glfwGetCurrentContext(), GLFW.GLFW_KEY_K) == GLFW.GLFW_PRESS;
        if (down && !leaves$held && mc.screen == null) leaves$on = !leaves$on;
        leaves$held = down;

        float rain = 0, thunder = 0, night = 0, dusk = 0;
        if (mc.level != null && mc.level.dimensionType().hasSkyLight()) {
            rain = mc.level.getRainLevel(1.0f);
            thunder = mc.level.getThunderLevel(1.0f);
            float sun = (float) Math.sin((mc.level.getDayTime() % 24000L) / 24000.0 * Math.PI * 2);
            night = Math.max(0, Math.min(1, -sun * 3));
            dusk = Math.max(0, 1 - Math.abs(sun) * 3);
        }
        leaves$wet += (rain - leaves$wet) * step * 0.15f;
        float wind = 0.9f + 0.25f * (float) (Math.sin(time * 0.21f) * Math.sin(time * 0.077f))
                + 0.5f * rain + 0.8f * thunder + 0.15f * dusk - 0.2f * night;

        int p = GL20.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        GL20.glUniform1f(GL20.glGetUniformLocation(p, "u_Time"), time);
        GL20.glUniform1f(GL20.glGetUniformLocation(p, "u_Wind"), wind);
        GL20.glUniform1f(GL20.glGetUniformLocation(p, "u_Rain"), leaves$wet);
        GL20.glUniform1f(GL20.glGetUniformLocation(p, "u_Night"), night);
        GL20.glUniform1f(GL20.glGetUniformLocation(p, "u_Dusk"), dusk);
        GL20.glUniform1f(GL20.glGetUniformLocation(p, "u_On"), leaves$on ? 1.0f : 0.0f);
    }
}

package com.leaves.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "me.jellysquid.mods.sodium.client.gl.shader.ShaderLoader", remap = false)
public class ShaderMixin {
    @Inject(method = "getShaderSource", at = @At("RETURN"), cancellable = true, remap = false)
    private static void leaves$wind(String path, CallbackInfoReturnable<String> cir) {
        if (!path.endsWith("chunk_gl20.v.glsl")) return;
        String src = cir.getReturnValue();
        src = src.replace("void main() {",
                "uniform float u_Time;\n"
              + "uniform float u_Wind;\n"
              + "void main() {");
        src = src.replace("vec3 pos = (a_Pos * u_ModelScale) + d_ModelOffset.xyz;",
                "vec3 local = a_Pos * u_ModelScale;\n"
              + "    vec3 pos = local + d_ModelOffset.xyz;\n"
              + "    float code = floor((1.0 - a_Color.a) * 255.0 + 0.5);\n"
              + "    if (code > 0.5 && code < 3.5) {\n"
              + "        float k = 0.3926991;\n"
              + "        float dist = length(pos.xz);\n"
              + "        float fade = 1.0 - 0.5 * smoothstep(72.0, 88.0, dist) - 0.45 * smoothstep(104.0, 120.0, dist);\n"
              + "        float phase = (local.x + local.z * 2.0 + local.y) * k;\n"
              + "        float gust = 0.7 + 0.3 * sin(u_Time * 0.6 + (local.x - local.z) * k);\n"
              + "        float speed = code < 1.5 ? 1.3 : 2.2;\n"
              + "        float size = code < 1.5 ? 0.04 : (code < 2.5 ? 0.11 : 0.055);\n"
              + "        float amp = size * gust * fade * u_Wind;\n"
              + "        pos.x += sin(u_Time * speed + phase) * amp;\n"
              + "        pos.z += cos(u_Time * speed * 0.8 + phase * 2.0) * amp * 0.7;\n"
              + "        if (code < 1.5) pos.y += sin(u_Time * 1.7 + phase * 3.0) * amp * 0.4;\n"
              + "    }");
        src = src.replace("v_Color = a_Color;",
                "v_Color = a_Color;\n"
              + "    if (code > 0.5 && code < 3.5) v_Color.a = 1.0;");
        cir.setReturnValue(src);
    }
}

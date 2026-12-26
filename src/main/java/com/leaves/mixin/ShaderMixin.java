package com.leaves.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "me.jellysquid.mods.sodium.client.gl.shader.ShaderLoader", remap = false)
public class ShaderMixin {
    @Inject(method = "getShaderSource", at = @At("RETURN"), cancellable = true, remap = false)
    private static void leaves$wind(String path, CallbackInfoReturnable<String> cir) {
        if (path.endsWith("chunk_gl20.f.glsl")) {
            String line = "vec4 diffuseColor = sampleBlockTex * sampleLightTex * v_Color;";
            cir.setReturnValue(cir.getReturnValue().replace(line, line + "\n"
                    + "    float torch = v_LightCoord.x * v_LightCoord.x * (1.0 - 0.6 * v_LightCoord.y);\n"
                    + "    diffuseColor.rgb *= mix(vec3(1.0), vec3(1.2, 1.0, 0.75), torch);\n"
                    + "    float lum = dot(diffuseColor.rgb, vec3(0.299, 0.587, 0.114));\n"
                    + "    diffuseColor.rgb = mix(vec3(lum), diffuseColor.rgb, 1.2);\n"
                    + "    diffuseColor.rgb = (diffuseColor.rgb - 0.5) * 1.06 + 0.5;"));
            return;
        }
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
              + "    float shine = 0.0;\n"
              + "    float crest = 0.0;\n"
              + "    if (code > 0.5 && code < 4.5) {\n"
              + "        float d2 = dot(pos.xz, pos.xz);\n"
              + "        vec2 p = vec2((local.x * 2.0 + local.z) * 0.0625 - u_Time * 0.25,\n"
              + "                      (local.x * 3.0 + local.z * 5.0 + local.y * 2.0) * 0.0625 + u_Time * 0.4);\n"
              + "        vec2 s = abs(fract(p) * 2.0 - 1.0);\n"
              + "        s = s * s * (3.0 - 2.0 * s);\n"
              + "        float near = clamp((4096.0 - d2) / 1792.0, 0.0, 1.0);\n"
              + "        if (code > 3.5) {\n"
              + "            pos.y += (s.x + s.y - 1.6) * 0.05 * u_Wind * near;\n"
              + "            float f = 1.0 - clamp(abs(pos.y) / max(length(pos), 0.001), 0.0, 1.0);\n"
              + "            shine = f * f;\n"
              + "            crest = s.x * s.y * s.x * near;\n"
              + "        } else if (d2 < 4096.0) {\n"
              + "            float size = code < 1.5 ? 0.04 : (code < 2.5 ? 0.12 : 0.06);\n"
              + "            float amp = size * u_Wind * near;\n"
              + "            pos.x += amp * (s.x + s.y * 0.5 - 0.25);\n"
              + "            pos.z += amp * (s.x * 0.5 - s.y * 0.7 + 0.35);\n"
              + "        }\n"
              + "    }");
        src = src.replace("v_Color = a_Color;",
                "v_Color = a_Color;\n"
              + "    if (code > 0.5 && code < 4.5) v_Color.a = 1.0;\n"
              + "    v_Color.rgb = mix(v_Color.rgb, vec3(0.85, 0.95, 1.0), shine * 0.6);\n"
              + "    v_Color.rgb += vec3(0.25, 0.2, 0.12) * crest * shine;\n"
              + "    v_Color.rgb *= vec3(1.08, 1.0, 0.88);");
        cir.setReturnValue(src);
    }
}

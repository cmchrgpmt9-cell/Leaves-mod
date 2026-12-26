package com.leaves.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "me.jellysquid.mods.sodium.client.gl.shader.ShaderLoader", remap = false)
public class ShaderMixin {
    @Inject(method = "getShaderSource", at = @At("RETURN"), cancellable = true, remap = false)
    private static void leaves$patch(String path, CallbackInfoReturnable<String> cir) {
        String src = cir.getReturnValue();
        if (path.endsWith("chunk_gl20.f.glsl")) {
            String line = "vec4 diffuseColor = sampleBlockTex * sampleLightTex * v_Color;";
            src = src.replace("void main() {",
                    "varying vec3 v_Pos;\n"
                  + "uniform float u_Rain;\n"
                  + "uniform float u_Night;\n"
                  + "uniform float u_Dusk;\n"
                  + "uniform float u_On;\n"
                  + "void main() {");
            src = src.replace(line, line + "\n"
                  + "    if (u_On > 0.5) {\n"
                  + "        float open = smoothstep(0.8, 0.92, v_LightCoord.y);\n"
                  + "        float torch = v_LightCoord.x * v_LightCoord.x * (1.0 - 0.6 * open * (1.0 - u_Night));\n"
                  + "        vec3 c = diffuseColor.rgb;\n"
                  + "        c *= mix(vec3(1.0), vec3(1.15, 0.95, 0.8), u_Dusk * open);\n"
                  + "        c *= mix(vec3(1.0), vec3(0.82, 0.9, 1.15), u_Night * open * (1.0 - torch));\n"
                  + "        c *= mix(vec3(1.0), vec3(1.2, 1.0, 0.75), torch);\n"
                  + "        float lum = dot(c, vec3(0.299, 0.587, 0.114));\n"
                  + "        c = mix(vec3(lum), c, 1.2 - 0.3 * u_Rain);\n"
                  + "        c = (c - 0.5) * 1.06 + 0.5;\n"
                  + "        vec3 skyc = mix(vec3(0.6, 0.72, 0.9), vec3(1.0, 0.6, 0.35), u_Dusk);\n"
                  + "        skyc = mix(skyc, vec3(0.55, 0.58, 0.62), u_Rain);\n"
                  + "        skyc = mix(skyc, vec3(0.08, 0.1, 0.18), u_Night);\n"
                  + "        float len = max(length(v_Pos), 0.001);\n"
                  + "        float wet = u_Rain * open;\n"
                  + "        if (wet > 0.01) {\n"
                  + "            vec3 n = normalize(cross(dFdx(v_Pos), dFdy(v_Pos)));\n"
                  + "            float up = step(0.9, abs(n.y)) * step(v_Pos.y, 0.0);\n"
                  + "            float f = 1.0 - clamp(-v_Pos.y / len, 0.0, 1.0);\n"
                  + "            c *= 1.0 - 0.22 * wet;\n"
                  + "            c = mix(c, skyc, up * wet * (0.08 + 0.55 * f * f * f));\n"
                  + "        }\n"
                  + "        float haze = smoothstep(32.0, 112.0, len) * (0.08 + 0.3 * u_Rain + 0.15 * u_Dusk);\n"
                  + "        diffuseColor.rgb = mix(c, skyc, haze * open);\n"
                  + "    }");
            cir.setReturnValue(src);
            return;
        }
        if (!path.endsWith("chunk_gl20.v.glsl")) return;
        src = src.replace("void main() {",
                "varying vec3 v_Pos;\n"
              + "uniform float u_Time;\n"
              + "uniform float u_Wind;\n"
              + "uniform float u_Night;\n"
              + "uniform float u_Dusk;\n"
              + "uniform float u_Rain;\n"
              + "uniform float u_On;\n"
              + "void main() {");
        src = src.replace("vec3 pos = (a_Pos * u_ModelScale) + d_ModelOffset.xyz;",
                "vec3 local = a_Pos * u_ModelScale;\n"
              + "    vec3 pos = local + d_ModelOffset.xyz;\n"
              + "    float code = floor((1.0 - a_Color.a) * 255.0 + 0.5);\n"
              + "    float shine = 0.0;\n"
              + "    float crest = 0.0;\n"
              + "    if (u_On > 0.5 && code > 0.5 && code < 5.5) {\n"
              + "        float d2 = dot(pos.xz, pos.xz);\n"
              + "        vec2 p = vec2((local.x * 2.0 + local.z) * 0.0625 - u_Time * 0.25,\n"
              + "                      (local.x * 3.0 + local.z * 5.0 + local.y * 2.0) * 0.0625 + u_Time * 0.4);\n"
              + "        vec2 s = abs(fract(p) * 2.0 - 1.0);\n"
              + "        s = s * s * (3.0 - 2.0 * s);\n"
              + "        float near = clamp((4096.0 - d2) / 1792.0, 0.0, 1.0);\n"
              + "        if (code > 3.5) {\n"
              + "            pos.y += (s.x + s.y - 1.6) * 0.05 * u_Wind * near;\n"
              + "            if (code < 4.5) {\n"
              + "                float f = 1.0 - clamp(abs(pos.y) / max(length(pos), 0.001), 0.0, 1.0);\n"
              + "                shine = f * f;\n"
              + "                crest = s.x * s.y * s.x * near;\n"
              + "            }\n"
              + "        } else if (d2 < 4096.0) {\n"
              + "            float size = code < 1.5 ? 0.04 : (code < 2.5 ? 0.12 : 0.06);\n"
              + "            float amp = size * u_Wind * near;\n"
              + "            pos.x += amp * (s.x + s.y * 0.5 - 0.25);\n"
              + "            pos.z += amp * (s.x * 0.5 - s.y * 0.7 + 0.35);\n"
              + "        }\n"
              + "    }\n"
              + "    v_Pos = pos;");
        src = src.replace("v_Color = a_Color;",
                "v_Color = a_Color;\n"
              + "    if (code > 0.5 && code < 5.5) v_Color.a = 1.0;\n"
              + "    if (u_On > 0.5) {\n"
              + "        vec3 wc = mix(vec3(0.85, 0.95, 1.0), vec3(1.0, 0.65, 0.4), u_Dusk);\n"
              + "        wc = mix(wc, vec3(0.45, 0.5, 0.6), max(u_Rain, u_Night));\n"
              + "        v_Color.rgb = mix(v_Color.rgb, wc, shine * 0.6);\n"
              + "        v_Color.rgb += vec3(0.25, 0.2, 0.12) * crest * shine * (1.0 - u_Rain) * (1.0 - u_Night);\n"
              + "        v_Color.rgb *= vec3(1.06, 1.0, 0.91);\n"
              + "    }");
        cir.setReturnValue(src);
    }
}

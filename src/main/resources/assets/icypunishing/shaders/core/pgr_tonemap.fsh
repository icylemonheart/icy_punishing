#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
uniform sampler2D Sampler4;
uniform vec2 OutSize;
uniform vec4 LightPosWS;
uniform vec4 LightColor;
uniform float LightRadius;
uniform vec4 DepthParams;
uniform vec4 CamBasisR;
uniform vec4 CamBasisU;
uniform vec4 CamBasisF;
uniform float BloomStrength;
uniform float Exposure;
uniform float RadialBlur;
uniform float RadialBlurRadius;
uniform float RadialBlurNoise;
uniform float Gray;
uniform float Vignette;
uniform float Contrast;
uniform float Saturation;
uniform vec4 DarkenColor;
uniform float SlashAlpha;
uniform float SlashProgress;
uniform float SlashAngle;

in vec2 texCoord;
out vec4 fragColor;

// 官方 ACES Filmic 色调映射（Stephen Hill 拟合：sRGB → ACES AP1 → RRT+ODT → sRGB）
const mat3 ACES_INPUT = mat3(
    vec3(0.59719, 0.07600, 0.02840),
    vec3(0.35458, 0.90834, 0.13383),
    vec3(0.04823, 0.01566, 0.83777));
const mat3 ACES_OUTPUT = mat3(
    vec3(1.60475, -0.10208, -0.00327),
    vec3(-0.53108, 1.10813, -0.07276),
    vec3(-0.07367, -0.00605, 1.07602));

vec3 rrtAndOdtFit(vec3 v) {
    vec3 a = v * (v + 0.0245786) - 0.000090537;
    vec3 b = v * (0.983729 * v + 0.4329510) + 0.238081;
    return a / b;
}

vec3 acesFilmic(vec3 color) {
    vec3 lin = pow(max(color, 0.0), vec3(2.2));
    lin = ACES_INPUT * lin;
    lin = rrtAndOdtFit(lin);
    lin = ACES_OUTPUT * lin;
    return pow(clamp(lin, 0.0, 1.0), vec3(1.0 / 2.2));
}

void main() {
    vec2 uv = texCoord;
    vec2 sceneUv = uv + texture(Sampler3, uv).xy;
    vec3 scene;
    if (RadialBlur > 0.001) {
        vec2 dir = (sceneUv - 0.5) * RadialBlurRadius * RadialBlur;
        vec3 sum = vec3(0.0);
        float wsum = 0.0;
        for (int i = 0; i < 8; i++) {
            float f = float(i) / 7.0;
            float w = 1.0 - f * 0.6;
            vec2 suv = sceneUv - dir * f;
            sum += texture(Sampler0, suv).rgb * w;
            wsum += w;
        }
        scene = sum / wsum;
    } else {
        scene = texture(Sampler0, sceneUv).rgb;
    }
    float lum = dot(scene, vec3(0.299, 0.587, 0.114));
    scene = mix(scene, vec3(lum), clamp(Gray, 0.0, 1.0));
    scene = mix(scene, DarkenColor.rgb, clamp(DarkenColor.a, 0.0, 1.0));
    scene = mix(vec3(dot(scene, vec3(0.299, 0.587, 0.114))), scene, Saturation);
    scene = max((scene - 0.5) * Contrast + 0.5, 0.0);
    if (LightPosWS.w > 0.001) {
        float depth = texture(Sampler4, uv).r;
        float ndcZ = depth * 2.0 - 1.0;
        float zn = DepthParams.x;
        float zf = DepthParams.y;
        float eye = (2.0 * zn * zf) / max(zf + zn - ndcZ * (zf - zn), 1e-4);
        vec2 ndc = uv * 2.0 - 1.0;
        vec3 dir = CamBasisF.xyz + CamBasisR.xyz * (ndc.x * CamBasisR.w) + CamBasisU.xyz * (ndc.y * CamBasisU.w);
        vec3 rel = dir * eye;
        float ld = length(rel - LightPosWS.xyz);
        float att = clamp(1.0 - ld / max(LightRadius, 1e-3), 0.0, 1.0);
        att = att * att;
        float k = att * LightPosWS.w;
        // 官方点光默认强度就是 10~12，旧公式 scene*(k*2.2) 会把 7 格半径内的地面整体提亮二十多倍染成大片橙白（光晕元凶）；
        // 改为饱和曲线：强度 12 时场景仅提亮约 2 倍，强度 1~3 的瞬闪仍保留大部分冲击力
        float gain = 2.4 * k / (k + 3.0);
        scene += scene * LightColor.rgb * gain + LightColor.rgb * (k * 0.025);
    }
    if (Vignette > 0.001) {
        vec2 vd = (uv - 0.5) * vec2(OutSize.x / max(OutSize.y, 1.0), 1.0);
        float vig = smoothstep(0.35, 0.85, length(vd));
        scene *= 1.0 - Vignette * vig;
    }

    vec4 pgr = texture(Sampler1, uv);
    float a = clamp(pgr.a, 0.0, 1.0);
    vec3 bloom = texture(Sampler2, uv).rgb;
    vec3 hdr = pgr.rgb * Exposure + bloom * BloomStrength;
    // 合成前 HDR 软压缩：多个发射器/粒子加色叠加会把同一像素累积到数十倍 HDR（单材质的 HdrCeil 管不到累积），
    // 这里在 ACES 之前再做一次保色相的软上限（渐近 2.2），避免大面积叠加后整屏发白、把 Bloom 能量再顶爆
    float hdrPeak = max(hdr.r, max(hdr.g, hdr.b));
    if (hdrPeak > 1.0) {
        const float TM_SPAN = 1.2;
        hdr *= (1.0 + TM_SPAN * (hdrPeak - 1.0) / (hdrPeak - 1.0 + TM_SPAN)) / hdrPeak;
    }
    vec3 mapped = acesFilmic(hdr);
    vec3 outc = scene * (1.0 - a) + mapped;
    if (SlashAlpha > 0.001) {
        // 屏幕斩：沿斜线快速扫过的白热刀锋 + 红色辉光（时序/时长沿用 r2_attack51pingmu 的 0.42s）
        float aspect = OutSize.x / max(OutSize.y, 1.0);
        vec2 q = (uv - 0.5) * vec2(aspect, 1.0);
        float ca = cos(SlashAngle), sa = sin(SlashAngle);
        float across = q.x * (-sa) + q.y * ca;
        float along = q.x * ca + q.y * sa;
        float sweep = mix(-0.85, 0.85, SlashProgress);
        float behind = smoothstep(sweep + 0.05, sweep - 0.12, along);
        float fade = smoothstep(1.05, 0.30, abs(along));
        float core = exp(-abs(across) * 320.0);
        float glow = exp(-abs(across) * 18.0);
        float m = behind * fade * SlashAlpha;
        vec3 slashCol = vec3(1.0, 0.30, 0.18) * glow * 0.85 + vec3(1.0, 0.93, 0.88) * core * 1.9;
        outc = clamp(outc + slashCol * m, 0.0, 1.0);
    }
    fragColor = vec4(outc, 1.0);
}

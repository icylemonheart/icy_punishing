#version 150

uniform sampler2D Sampler0; // _MainTex
uniform sampler2D Sampler1; // _MaskTex
uniform sampler2D Sampler2; // _DissolutionTex
uniform sampler2D Sampler3; // _FlowTex
uniform sampler2D Sampler4; // scene depth
uniform sampler2D Sampler5; // _SecondTex

uniform mat4 ProjMat;

uniform vec4 TintColor;       // _TintColor * _MainTexColor
uniform float Brite;          // _EffectBrightness (* GPU intensity)
uniform vec3 BrightRGB;       // _EffectBrightnessR/G/B
uniform vec4 AddExposure;     // _AdditionalExposure, _AdditionalExposureR/G/B（x<=0 表示未开启）
uniform vec4 AddGrade;        // _AdditionalExposureSaturation/Contrast/ContrastPivot, ColorCorrectLocal
uniform vec3 ThemeTint;       // 主题染色（官方大量白色遮罩贴图/材质靠运行时主题色着色）
uniform float HdrCeil;        // 高光软压缩上限（<=1 关闭）
uniform float CustomAlpha;    // _CustomAlpha

uniform vec4 MainST;          // _MainTex_ST (+ clip / UV controller)
uniform vec4 MainRot;         // _MainRotationParams
uniform vec4 MaskST;          // _MaskTex_ST
uniform vec4 MaskRot;         // _MaskRotationParams
uniform vec4 DissST;          // _DissolutionTex_ST
uniform vec4 DissRot;         // _DissolutionRotationParams
uniform vec4 FlowST;          // _FlowTex_ST
uniform vec4 FlowSpeed;       // _FlowSpeed * time
uniform float FlowIntensity;
uniform float FlowMul;        // IF_MainTexFlowMap * _FlowIntensityToMultiMap.x

uniform vec4 AlphaSel;        // _MainTexAlphaSelectorParams
uniform vec4 Remap;           // _MainTexRemap
uniform float DissolveSoftness;
uniform vec4 DissColor;       // _DissolutionColor (rgb, strength)
uniform float DepthFadeDistance;
uniform float DissThr;        // clip 驱动的 _DissolutionThreshold（<0 用顶点 alpha）

uniform float UseDissolve;
uniform float UseMask;
uniform float UseFlow;
uniform float UseSecond;
uniform float UseMainTex;
uniform float UseVertexAlpha;
uniform float UseVertexRGB;
uniform vec4 RimColor;
uniform float RimRange;
uniform float RimSharpness;
uniform float RimInverse;
uniform float RimUseAdvance;
uniform float UseRim;
uniform float DotMode;
uniform float HardDot;

in vec2 texCoord0;
in vec4 vertexColor;
in vec3 vViewDir;
in vec3 vNormalView;

out vec4 fragColor;

float linearDepth(float d, float zNear, float zFar) {
    float z = d * 2.0 - 1.0;
    return (2.0 * zNear * zFar) / (zFar + zNear - z * (zFar - zNear));
}

/** 对应官方顶点着色器：uv * ST，再按 _MainTex_ST 的多重旋转参数旋转。 */
vec2 rotUv(vec2 uv, vec4 rot) {
    return vec2(uv.x * rot.x + uv.y * rot.y, uv.x * rot.z + uv.y * rot.w);
}

void main() {
    vec2 uv = texCoord0;

    if (UseFlow > 0.5) {
        vec2 base = uv * FlowST.xy + FlowST.zw;
        vec2 f1 = base + FlowSpeed.xy;
        vec2 f2 = base + FlowSpeed.zw;
        vec2 flow = texture(Sampler3, f1).xy + texture(Sampler3, f2).xy - 1.0;
        uv += flow * FlowIntensity * FlowMul;
    }

    vec2 mainUv = rotUv(uv * MainST.xy + MainST.zw, MainRot);

    vec4 tex;
    if (UseMainTex > 0.5) {
        tex = texture(Sampler0, mainUv);
    } else if (HardDot > 0.5) {
        // 点云「纯色」粒子的实心圆点：圆外裁掉，圆内为纯色（不能带径向渐变，否则覆盖混合下重叠处会出现明暗斑驳）
        float rr = length(texCoord0 - vec2(0.5)) * 2.0;
        if (rr > 1.0) {
            discard;
        }
        tex = vec4(1.0, 1.0, 1.0, 1.0);
    } else if (DotMode > 0.5) {
        float rr = length(texCoord0 - vec2(0.5)) * 2.0;
        float aa = clamp(1.0 - rr, 0.0, 1.0);
        aa = aa * aa * (3.0 - 2.0 * aa);
        tex = vec4(1.0, 1.0, 1.0, aa);
    } else {
        tex = vec4(1.0);
    }

    if (UseSecond > 0.5) {
        // _SECOND_TEX：叠加第二层贴图（天雷引/地裂等双层流光），并集叠加
        vec4 tex2 = texture(Sampler5, mainUv);
        tex.rgb = max(tex.rgb, tex2.rgb);
        tex.a = 1.0 - (1.0 - tex.a) * (1.0 - tex2.a);
    }

    vec3 rgb = tex.rgb;
    if (Remap.z > 0.001) {
        vec3 remapped = exp2(log2(max(rgb * Remap.y, vec3(1e-5))) * Remap.x);
        remapped = min(remapped, vec3(1.0));
        rgb = mix(rgb, remapped, Remap.z);
    }

    float texAlpha = clamp(dot(vec4(rgb, tex.a), AlphaSel), 0.0, 1.0);
    vec4 col = vec4(rgb, texAlpha) * TintColor;

    float vAlpha = mix(1.0, vertexColor.a, UseVertexAlpha);
    vec3 vRgb = mix(vec3(1.0), vertexColor.rgb, UseVertexRGB);

    // 溶解：阈值 T（clip 驱动，1 → 0）从"完全显现"过渡到"完全溶解消失"。
    // 官方材质里未做动画的网格（如 Daoguang10122）静态 T=1.0 应当完全显现，
    // 因此以 (1 - T) 为遮罩阈值：dv > 1 - T 的区域保留，dv 越高的区域越晚被抹除，
    // DissolveSoftness 为过渡带宽度；T=0 时所有 dv<=1 的区域完全消失，避免残留斑驳色块。
    // DissThr < 0 表示不做溶解（粒子发射器仅按顶点 alpha 平滑淡出，避免被遮罩撕成碎斑）。
    float dissolveF = 0.0;
    float edgeGlow = 0.0;
    if (UseDissolve > 0.5 && DissThr >= 0.0) {
        float soft = max(DissolveSoftness, 0.02);
        float dv = texture(Sampler2, rotUv(uv * DissST.xy + DissST.zw, DissRot)).x;
        float vis = clamp((dv - (1.0 - DissThr)) / soft, 0.0, 1.0);
        vis = vis * vis * (3.0 - 2.0 * vis);
        dissolveF = 1.0 - vis;
        edgeGlow = vis * (1.0 - vis) * 4.0;
    }

    vec3 base = col.rgb * ThemeTint * Brite * vRgb;
    vec3 outRgb = base;
    if (UseRim > 0.5) {
        float ndotv = dot(normalize(vViewDir), normalize(vNormalView));
        float a = min(ndotv, 0.98);
        float f0 = max(1.0 - abs(ndotv), 0.0);
        float rim = (RimInverse > 0.5) ? (1.0 - f0) : f0;
        float s = clamp(1.0 - RimSharpness, 0.0, 1.0);
        float span = s + 1.0;
        float low = RimRange * span - s;
        float span2 = max(RimRange * span - low, 1e-4);
        rim = clamp((rim - low) / span2, 0.0, 1.0);
        rim = rim * rim * (3.0 - 2.0 * rim);
        if (RimUseAdvance < 0.5) {
            float r = max(RimRange - abs(a), 0.0);
            float b = 1.0 - a;
            rim = r * r * (b - r * r) + r * r;
        }
        outRgb = mix(outRgb, RimColor.rgb * Brite, rim);
    }
    if (UseDissolve > 0.5 && DissColor.a > 0.001) {
        outRgb = mix(outRgb, DissColor.rgb * Brite, clamp(edgeGlow * DissColor.a, 0.0, 1.0));
    }
    outRgb *= BrightRGB;

    // 官方材质后处理参数：局部曝光（RGB 分通道）→ 饱和度 → 对比度（轴心可调），作用于 HDR 输出，交给 ACES 收尾
    if (AddExposure.x > 0.001) {
        outRgb *= AddExposure.x * AddExposure.yzw;
        if (AddGrade.w > 0.5) {
            float lum = dot(outRgb, vec3(0.2126, 0.7152, 0.0722));
            outRgb = max(mix(vec3(lum), outRgb, AddGrade.x), 0.0);
            outRgb = max((outRgb - AddGrade.z) * AddGrade.y + AddGrade.z, 0.0);
        }
    }

    // 高光软压缩：把 _EffectBrightness / _AdditionalExposure 产生的超大 HDR 值平滑压到 HdrCeil 以内（保持色相），
    // 避免大面积材质整片发白以及 Bloom 能量爆炸造成光污染
    if (HdrCeil > 1.001) {
        float peak = max(outRgb.r, max(outRgb.g, outRgb.b));
        if (peak > 1.0) {
            float span = max(HdrCeil - 1.0, 0.05);
            outRgb *= (1.0 + span * (peak - 1.0) / (peak - 1.0 + span)) / peak;
        }
    }

    // 顶点 alpha 始终参与透明度（粒子生命周期淡出）；溶解只额外乘 (1 - dissolveF)
    float alpha = col.a * vAlpha;
    if (UseMask > 0.5) {
        float m = texture(Sampler1, rotUv(uv * MaskST.xy + MaskST.zw, MaskRot)).x;
        alpha *= m;
    }
    if (UseDissolve > 0.5 && DissThr >= 0.0) {
        alpha *= (1.0 - dissolveF);
    }
    alpha = clamp(alpha * 1.871 * CustomAlpha, 0.0, 1.0);

    if (DepthFadeDistance > 0.001) {
        vec2 screenUv = gl_FragCoord.xy / vec2(textureSize(Sampler4, 0));
        float sceneD = texture(Sampler4, screenUv).r;
        if (sceneD < 0.999999) {
            float zNear = ProjMat[2].w / (ProjMat[2].z - 1.0);
            float zFar = ProjMat[2].w / (ProjMat[2].z + 1.0);
            float sceneZ = linearDepth(sceneD, zNear, zFar);
            float fragZ = linearDepth(gl_FragCoord.z, zNear, zFar);
            alpha *= clamp((sceneZ - fragZ) / DepthFadeDistance, 0.0, 1.0);
        }
    }

    if (alpha <= 0.001) {
        discard;
    }

    outRgb = clamp(outRgb, 0.0, 500.0);
    fragColor = vec4(outRgb, alpha);
}

#version 150

uniform sampler2D Sampler0;
uniform vec2 OutSize;
uniform float FirstPass;
uniform float Threshold;
uniform float Knee;

in vec2 texCoord;
out vec4 fragColor;

/** 首级降采样时做带软膝的亮部提取（官方 Bloom 预过滤）：阈值附近平滑过渡，避免闪烁。 */
vec3 prefilter(vec3 c) {
    // 先限幅：极端 HDR 像素（单材质 50 级亮度、多发射器叠加可达数百）不能按原始能量灌进 Bloom 链，
    // 否则大面积叠加后整屏泛白成光污染；2.0 限幅后越过阈值 1.0 的提取能量峰值约 1.0
    float peak = max(c.r, max(c.g, c.b));
    c *= min(1.0, 2.0 / max(peak, 1e-4));
    float br = max(c.r, max(c.g, c.b));
    float soft = clamp(br - Threshold + Knee, 0.0, 2.0 * Knee);
    soft = soft * soft / (4.0 * Knee + 1e-4);
    float contrib = max(soft, br - Threshold) / max(br, 1e-4);
    return c * max(contrib, 0.0);
}

vec3 tap(vec2 uv) {
    vec3 c = texture(Sampler0, uv).rgb;
    if (FirstPass > 0.5) {
        c = prefilter(c);
    }
    return c;
}

void main() {
    // 输入尺寸是输出的 2 倍，偏移按输入像素计（±2 输入像素 = ±1 输出像素）
    vec2 texel = 0.5 / OutSize;
    vec3 a = tap(texCoord + texel * vec2(-2.0, -2.0));
    vec3 b = tap(texCoord + texel * vec2(0.0, -2.0));
    vec3 c = tap(texCoord + texel * vec2(2.0, -2.0));
    vec3 d = tap(texCoord + texel * vec2(-2.0, 0.0));
    vec3 e = tap(texCoord);
    vec3 f = tap(texCoord + texel * vec2(2.0, 0.0));
    vec3 g = tap(texCoord + texel * vec2(-2.0, 2.0));
    vec3 h = tap(texCoord + texel * vec2(0.0, 2.0));
    vec3 i = tap(texCoord + texel * vec2(2.0, 2.0));
    vec3 j = tap(texCoord + texel * vec2(-1.0, -1.0));
    vec3 k = tap(texCoord + texel * vec2(1.0, -1.0));
    vec3 l = tap(texCoord + texel * vec2(-1.0, 1.0));
    vec3 m = tap(texCoord + texel * vec2(1.0, 1.0));
    // COD 13 抽头降采样：中心 + 内圈 4 + 边 4 + 角 4
    vec3 result = e * 0.125
            + (j + k + l + m) * 0.125
            + (b + d + f + h) * 0.0625
            + (a + c + g + i) * 0.03125;
    fragColor = vec4(result, 1.0);
}

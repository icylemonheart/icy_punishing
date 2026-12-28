#version 150

uniform sampler2D Sampler0;
uniform vec4 NoiseST;
uniform vec4 NoiseRot;
uniform float DistortRate;
uniform vec2 DistortXY;
uniform float HeatForce;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

/** 按官方 xcharacter_distortion 片元公式：noise 取正偏差 → HeatForce + DistortionXY - 0.5 → × 顶点 alpha × Rate。 */
void main() {
    vec2 uv = texCoord0 * NoiseST.xy + NoiseST.zw;
    uv = vec2(uv.x * NoiseRot.x + uv.y * NoiseRot.y, uv.x * NoiseRot.z + uv.y * NoiseRot.w);
    vec2 n = texture(Sampler0, uv).rg - 0.5;
    n = clamp(n, 0.0, 1.0);
    n = n * HeatForce + DistortXY - 0.5;
    float k = vertexColor.a * DistortRate;
    vec2 off = n * k * 0.08;
    if (abs(off.x) < 1e-6 && abs(off.y) < 1e-6) {
        discard;
    }
    fragColor = vec4(off, 0.0, 0.0);
}

#version 150

uniform sampler2D Sampler0;
uniform vec2 OutSize;
uniform float Weight;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    // 源尺寸是输出的一半：1 源像素 = 2/OutSize
    vec2 texel = 2.0 / OutSize;
    vec3 c = texture(Sampler0, texCoord).rgb * 4.0;
    c += texture(Sampler0, texCoord + vec2(-texel.x, 0.0)).rgb * 2.0;
    c += texture(Sampler0, texCoord + vec2(texel.x, 0.0)).rgb * 2.0;
    c += texture(Sampler0, texCoord + vec2(0.0, -texel.y)).rgb * 2.0;
    c += texture(Sampler0, texCoord + vec2(0.0, texel.y)).rgb * 2.0;
    c += texture(Sampler0, texCoord + vec2(-texel.x, -texel.y)).rgb;
    c += texture(Sampler0, texCoord + vec2(texel.x, -texel.y)).rgb;
    c += texture(Sampler0, texCoord + vec2(-texel.x, texel.y)).rgb;
    c += texture(Sampler0, texCoord + vec2(texel.x, texel.y)).rgb;
    // 9 抽头帐篷滤波升采样；Weight 控制逐级能量衰减（越宽的光晕权重越低）
    fragColor = vec4(c * (0.0625 * Weight), 1.0);
}

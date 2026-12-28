#version 150

in vec3 Position;
in vec2 UV0;

uniform vec2 OutSize;

out vec2 texCoord;

void main() {
    // 全屏四边形直接用像素坐标，避免改世界渲染的投影/视图矩阵
    vec2 ndc = Position.xy / OutSize * 2.0 - 1.0;
    gl_Position = vec4(ndc, 0.0, 1.0);
    texCoord = UV0;
}

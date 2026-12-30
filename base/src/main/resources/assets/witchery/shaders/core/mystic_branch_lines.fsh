#version 150

uniform vec4 ColorModulator;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    fragColor = (vertexColor * ColorModulator) + abs(texCoord0.t - 0.5) * 0.2;
}

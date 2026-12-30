#version 150

in vec2 texCoord;

out vec4 fragColor;

uniform sampler2D DiffuseSampler;

uniform float Intensity;

void main() {
    fragColor = vec4(texture(DiffuseSampler, vec2(1 - texCoord.x, texCoord.y)).rgb, 1.0);
}

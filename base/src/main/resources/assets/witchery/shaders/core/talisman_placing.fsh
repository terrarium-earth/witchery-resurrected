#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

uniform float Correctness;

in float vertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec4 uv = texture(Sampler0, texCoord0);
    vec3 tint = mix(vec3(1, 0.5, 0.5), vec3(0.5, 1, 0.5), Correctness);
    uv.rgb *= tint;
    uv.a *= 0.5;

    vec4 modifiedColor = uv * vertexColor * ColorModulator * 0.8;

    fragColor = linear_fog(modifiedColor, vertexDistance, FogStart, FogEnd, FogColor);
}

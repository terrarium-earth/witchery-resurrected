#version 150

in vec2 texCoord;

out vec4 fragColor;

uniform sampler2D DiffuseSampler;

uniform float Intensity;

void main() {
    vec4 defaultColor = texture(DiffuseSampler, texCoord);

    // This is a color matrix stolen from https://github.com/DaltonLens/DaltonLens-Python/blob/master/daltonlens/simulate.py#L383C90-L383C119
    vec3 red = vec3(0.367322, 0.860646, -0.227968);
    vec3 green = vec3(0.280085, 0.672501, 0.047413);
    vec3 blue = vec3(-0.011820, 0.042940, 0.968881);

    vec3 newColor = vec3(dot(defaultColor.rgb, red), dot(defaultColor.rgb, green), dot(defaultColor.rgb, blue));
    fragColor = vec4(mix(defaultColor.rgb, newColor, Intensity), 1.0);
}

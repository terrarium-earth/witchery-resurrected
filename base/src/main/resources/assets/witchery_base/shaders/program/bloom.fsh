#version 150

const int RADIUS = 7;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

uniform sampler2D DiffuseSampler;
uniform sampler2D LightSourceSampler;
uniform sampler2D LightSourceDepthSampler;

const vec2 lightTexel = vec2(1 / 1280.0, 1 / 720.0) * 3;

void main() {
    vec3 blur = vec3(0);

    int samples = RADIUS * 2 + 1;
    int offset = samples / 2;
    int maxBound = samples * samples;

    vec2 texel = lightTexel;// / ((depth + 1.0) * 5);

    for (int i = 0; i < samples * samples; ++i) {
        int section = i / samples;
        int x = i - samples * section - offset;
        int z = section - offset;
        blur += texture(LightSourceSampler, texCoord + vec2(x, z) * texel).rgb;
    }

    blur /= maxBound;

    fragColor = vec4(texture(DiffuseSampler, texCoord).rgb + blur, 1);
}

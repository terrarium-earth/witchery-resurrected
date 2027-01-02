#version 150

#define RADIUS 65
#define HALF_PI 1.570796327

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

uniform sampler2D DiffuseSampler;

uniform float WitcheryCrystalTicks;
uniform vec2 InSize;

float atan2(in float y, in float x){
    return x == 0.0 ? sign(y) * HALF_PI : atan(y, x);
}

void main() {
    vec2 uv = texCoord - 0.5;
    vec3 blur = vec3(0.0);
    vec2 position = InSize.x > InSize.y ? vec2(InSize.x / InSize.y * uv.x, uv.y) : vec2(uv.x, InSize.y / InSize.x * uv.y);
    float distance = length(position);

    float time = (40 - WitcheryCrystalTicks);
    float distortion = time / 20.0 * 0.7;
    float angle = atan2(position.y, position.x) - HALF_PI;
    vec2 direction = vec2(cos(angle), sin(angle));
    for (int r = -RADIUS; r <= RADIUS; r += 1) {
        blur += texture(DiffuseSampler, texCoord + oneTexel * (r * distance * distance * distortion) * direction).rgb;
    }
    vec3 color = blur / (RADIUS * 2.0 + 1.0);
    float lightDistance = clamp(1 - length(texCoord - vec2(0.2, 0.8)), 0.75, 2);
    color *= lightDistance * 1.1;
    fragColor = vec4(color, 1.0);
}

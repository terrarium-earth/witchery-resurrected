#version 150

uniform float Charges;
uniform sampler2D Sampler0;

in vec2 texCoord0;

out vec4 fragColor;

vec3 hsv2rgb(vec3 c) {
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

void main() {
    vec4 color = texture(Sampler0, texCoord0);
    float gray = length(color.rgb);

    float pixel = texCoord0.y * 1.25 - 0.15625;

    if (Charges > pixel) {
        fragColor = vec4(hsv2rgb(vec3(pixel * 0.5, 1, gray)), color.a);
    } else {
        fragColor = vec4(gray, gray, gray, color.a);
    }
}

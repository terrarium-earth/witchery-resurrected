#version 150

uniform float LayerCenter;

in float depth;
in vec4 color;

out vec4 fragColor;

void main() {
    if (depth > LayerCenter) {
        discard;
    }

    float sign = float(gl_FrontFacing) * 2.0 - 1.0;
    fragColor = vec4(color.rgb * sign, sign);
}

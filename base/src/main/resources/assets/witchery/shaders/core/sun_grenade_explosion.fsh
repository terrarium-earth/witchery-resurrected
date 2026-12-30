#version 150

uniform vec4 ColorModulator;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    if (length(texCoord0 - 0.5) > 0.5) {
        discard;
    }

    fragColor = vertexColor * ColorModulator;
}

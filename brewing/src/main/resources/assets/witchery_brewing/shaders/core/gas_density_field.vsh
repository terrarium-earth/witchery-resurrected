#version 150

in vec3 Position;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

out float depth;
out vec4 color;

void main() {
    vec4 vertexPos = ModelViewMat * vec4(Position, 1.0);

    gl_Position = ProjMat * vertexPos;

    depth = -vertexPos.z;
    color = Color;
}

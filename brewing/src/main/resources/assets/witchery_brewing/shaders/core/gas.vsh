#version 150

#moj_import <light.glsl>
#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;
uniform int FogShape;

uniform vec3 CameraPosition;

out vec3 worldPosition;
out vec3 normal;
out float vertexDistance;
out vec4 vertexColor;
out vec4 lightMapColor;
out vec2 vertexMask;

void main() {
    vec3 pos = Position + ChunkOffset;
    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);
    worldPosition = pos + CameraPosition;
    normal = Normal;

    vertexDistance = fog_distance(pos, FogShape);
    vertexColor = Color;
    lightMapColor = texelFetch(Sampler2, UV2 / 16, 0);
    vertexMask = UV0;
}

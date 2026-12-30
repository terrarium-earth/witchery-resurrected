#version 150

#moj_import <light.glsl>
#moj_import<fog.glsl>

const int MAX_ITERS = 8;
const int STEPS = 20;
const float ALLOWED_DISTANCE = 1.5;

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;

uniform float GameTime;

uniform vec3 CameraPosition;

in vec3 worldPosition;
in vec3 normal;
in float vertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec2 vertexMask;

out vec4 fragColor;

vec4 castRay(vec3 stepDirection, vec3 blockPosition, vec3 positions[27], int positionCount) {
    float highestDensity = 0.0;
    vec3 densityPoint = CameraPosition;

    float initialDistance = distance(CameraPosition, positions, positionCount);
    float stepDistance = initialDistance - ALLOWED_DISTANCE;

    for(int i = 0; i < 64; ++i) {
        vec3 point = CameraPosition + stepDirection * stepDistance;
        float length = distance(point, positions, positionCount);

        if (stepDistance > 50.0) {
            break;
        }

        float pointDensity = calculateDensity(point, blockPosition, length);
        //float pointDensity = noiseDensity(point);

        if (pointDensity > highestDensity) {
            highestDensity = pointDensity;
            densityPoint = point;
        }

        if (highestDensity > 1.0) {
            break;
        }

        stepDistance += 0.1;
    }

    return vec4(densityPoint, highestDensity);
}

void main() {
    vec4 color = vertexColor * ColorModulator;

    vec3 pixelPosition = worldPosition;
    //vec3 pixelPosition = (vec3(ivec3(worldPosition * 16.0)) + 0.5) * 0.0625;
    vec3 stepDirection = normalize(pixelPosition - CameraPosition);
    float sideLength = 1.5;
    //float sideLength = 1.0;
    vec3 blockPosition = floor(worldPosition - normal * sideLength * 0.5) + vec3(0.5);


}

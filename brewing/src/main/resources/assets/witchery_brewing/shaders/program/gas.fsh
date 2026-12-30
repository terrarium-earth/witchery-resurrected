#version 150

const int STEPS = 20;
const float ALLOWED_DISTANCE = 1.5;

uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;
uniform sampler3D DensityFieldSampler;

uniform mat4 WorldProjMat;
uniform mat4 WorldModelViewMat;
uniform vec3 CameraPosition;

uniform float FarPlane;
uniform vec2 OutSize;

uniform float GameTime;

in vec2 texCoord;

out vec4 fragColor;

vec3 rgb2hsv(vec3 c)
{
    vec4 K = vec4(0.0, -1.0 / 3.0, 2.0 / 3.0, -1.0);
    vec4 p = mix(vec4(c.bg, K.wz), vec4(c.gb, K.xy), step(c.b, c.g));
    vec4 q = mix(vec4(p.xyw, c.r), vec4(c.r, p.yzx), step(p.x, c.r));

    float d = q.x - min(q.w, q.y);
    float e = 1.0e-10;
    return vec3(abs(q.z + (q.w - q.y) / (6.0 * d + e)), d / (q.x + e), q.x);
}

vec3 hsv2rgb(vec3 c)
{
    vec4 K = vec4(1.0, 2.0 / 3.0, 1.0 / 3.0, 3.0);
    vec3 p = abs(fract(c.xxx + K.xyz) * 6.0 - K.www);
    return c.z * mix(K.xxx, clamp(p - K.xxx, 0.0, 1.0), c.y);
}

float mod289(float x){return x - floor(x * (1.0 / 289.0)) * 289.0;}
vec4 mod289(vec4 x){return x - floor(x * (1.0 / 289.0)) * 289.0;}
vec4 perm(vec4 x){return mod289(((x * 34.0) + 1.0) * x);}

float noise(vec3 p){
    vec3 a = floor(p);
    vec3 d = p - a;
    d = d * d * (3.0 - 2.0 * d);

    vec4 b = a.xxyy + vec4(0.0, 1.0, 0.0, 1.0);
    vec4 k1 = perm(b.xyxy);
    vec4 k2 = perm(k1.xyxy + b.zzww);

    vec4 c = k2 + a.zzzz;
    vec4 k3 = perm(c);
    vec4 k4 = perm(c + 1.0);

    vec4 o1 = fract(k3 * (1.0 / 41.0));
    vec4 o2 = fract(k4 * (1.0 / 41.0));

    vec4 o3 = o2 * d.z + o1 * (1.0 - d.z);
    vec2 o4 = o3.yw * d.x + o3.xz * (1.0 - d.x);

    return o4.y * d.y + o4.x * (1.0 - d.y);
}

float noiseDensity(vec3 point) {
    float time = GameTime * 125.0;
    float zOffset = sin(time * 2.0);
    vec3 timeOffset = vec3(time, -time * 2.5, zOffset * zOffset * zOffset * time * 0.1);

    float roughness = noise(point + timeOffset * 0.3);

    return roughness * roughness;
}

float linearlizeDepth(float depth) {
    float nearPlane = 0.05;

    return (nearPlane * FarPlane * 2.0) / (FarPlane + nearPlane - (depth * 2.0 - 1.0) * (FarPlane - nearPlane));
}

float calculateDensity(vec3 point, float intensity) {
    float noiseFactor = noiseDensity(point) * 1.5;

    float pointDensity = noiseFactor * intensity;

    return pointDensity;
}

float logBase(float product, float base) {
    return log2(product) / log2(base);
}

vec4 samplePointDensity(vec3 point, float lod) {
    float nearPlane = 0.01;

    float depthScale = FarPlane / nearPlane;
    vec4 viewSpacePos = WorldModelViewMat * vec4(point - CameraPosition, 1.0);
    vec4 clipSpacePos = WorldProjMat * viewSpacePos;
    vec2 uv = (clipSpacePos.xy / clipSpacePos.w) * 0.5 + 0.5;
    float uvz = logBase(-viewSpacePos.z / nearPlane, depthScale);

    return textureLod(DensityFieldSampler, vec3(uv, uvz), lod);
}

vec4 castRay(vec3 stepDirection) {
    float highestDensity = 0.0;
    vec3 densityPoint = CameraPosition;

    float stepDistance = 0.0;
    float coarseStep = 3.0;
    vec3 startPoint = CameraPosition;
    bool found = false;

/*    for (int i = 0; i < 20; ++i) {
        startPoint = CameraPosition + stepDirection * stepDistance;

        float intensity = samplePointDensity(startPoint, coarseStep).a;

        if (intensity <= 0.0) {
            stepDistance += coarseStep;
            continue;
        }

        int direction = -1;

        do {
            coarseStep *= 0.5;
            startPoint += coarseStep * direction;

            float newIntensity = samplePointDensity(startPoint, coarseStep).a;

            if (newIntensity <= 0.0) {
                direction *= -1;
            }
        } while (coarseStep > 0.5);

        found = true;
    }

    if (!found) {
        return vec4(CameraPosition, 0.0);
    }

    stepDistance = length((startPoint - CameraPosition) / stepDirection);*/

    while (stepDistance < 3) {
        vec3 point = CameraPosition + stepDirection * stepDistance;

        float distanceFactor = samplePointDensity(point, 2.0).a;
        //float pointDensity = distanceFactor;
        float pointDensity = calculateDensity(point, distanceFactor);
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
    mat4 invProjMat = inverse(WorldProjMat);
    mat4 invModelViewMat = inverse(WorldModelViewMat);

    vec4 pixelColor = texture(DiffuseSampler, texCoord);

    vec3 absoluteRayDirection = vec3(texCoord * 2.0 - 1.0, 1.0);
    vec4 viewSpacePos = invProjMat * vec4(absoluteRayDirection, 1.0);

    viewSpacePos /= viewSpacePos.w;
    vec4 worldRay = invModelViewMat * viewSpacePos;

    vec3 stepDirection = normalize(worldRay.xyz);

    vec4 color = vec4(vec3(0.0), 1.0);

    vec4 rayHit = castRay(stepDirection);
    float highestDensity = rayHit.w;
    vec3 densityPoint = rayHit.xyz;

    fragColor = vec4(pixelColor.rgb + vec3(highestDensity) * 0.2, pixelColor.a);
    return;

    float shadeDensity = noiseDensity(densityPoint);

    //color = minecraft_mix_light(Light0_Direction, Light1_Direction, densityNormal, color);

    //color.rgb = vec3(1.0);
    vec3 hsv = rgb2hsv(color.rgb);
    const float hueShiftRange = 0.1;
    float hueShift = shadeDensity < 0.5 ? (shadeDensity * 4 - 3) * hueShiftRange : shadeDensity * hueShiftRange * -2.0;
    float valueShift = shadeDensity * 0.1;

    //color.rgb = hsv2rgb(vec3(fract(hsv.x + hueShift), hsv.y, hsv.z + valueShift));
    //color.rgb *= highestDensity;
    color.a = min(0.8, highestDensity);
    //color = vec4(vec3(shadeDensity), highestDensity);

    // TODO When this is more separated, store the lightmap color value alongside the source positions
    //color *= lightMapColor;

    // TODO Calculate at point position
    //fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
    fragColor = pixelColor * (1 - color.a) + (color * color.a);
}

#version 150

uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec2 oneTexel;

out vec4 fragColor;

const int samples = 50;
const float sigma = float(samples) * .25;

float gaussian(vec2 i) {
    return exp(-.5* dot(i/=sigma, i)) / (6.28 * sigma*sigma);
}

vec4 blurredColor(vec2 uv) {
    vec4 col = vec4(0.0);
    float accum = 0.0;
    float weight;
    vec2 offset;

    for (int x = -samples / 2; x < samples / 2; ++x) {
        for (int y = -samples / 2; y < samples / 2; ++y) {
            offset = vec2(x, y);
            weight = gaussian(offset);
            col += texture(Sampler0, uv + oneTexel * 0.1 * offset) * weight;
            accum += weight;
        }
    }

    return col / accum;
}

// The MIT License
// Copyright © 2013 Inigo Quilez
// Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions: The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software. THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
// https://www.youtube.com/c/InigoQuilez
// https://iquilezles.org
vec2 grad( ivec2 z )  // replace this anything that returns a random vector
{
    // 2D to 1D  (feel free to replace by some other)
    int n = z.x+z.y*11111;

    // Hugo Elias hash (feel free to replace by another one)
    n = (n<<13)^n;
    n = (n*(n*n*15731+789221)+1376312589)>>16;

    // Perlin style vectors
    n &= 7;
    vec2 gr = vec2(n&1,n>>1)*2.0-1.0;
    return ( n>=6 ) ? vec2(0.0,gr.x) :
    ( n>=4 ) ? vec2(gr.x,0.0) :
    gr;
}

float noise(vec2 p)
{
    ivec2 i = ivec2(floor(p));
    vec2 f =       fract(p);

    vec2 u = f*f*(3.0-2.0*f);// feel free to replace by a quintic smoothstep instead
    return mix(mix(dot(grad(i+ivec2(0, 0)), f-vec2(0.0, 0.0)), dot(grad(i+ivec2(1, 0)), f-vec2(1.0, 0.0)), u.x), mix(dot(grad(i+ivec2(0, 1)), f-vec2(0.0, 1.0)), dot(grad(i+ivec2(1, 1)), f-vec2(1.0, 1.0)), u.x), u.y);
}

void main() {
    vec2 sc = oneTexel * 0.3;
    float neighborAlpha = min(
    min(
    min(
    blurredColor(texCoord0 + sc * vec2(1.0, 0.0)).a,
    blurredColor(texCoord0 + sc * vec2(0.0, 1.0)).a
    ),
    blurredColor(texCoord0 + sc * vec2(-1.0, 0.0)).a
    ),
    blurredColor(texCoord0 + sc * vec2(0.0, -1.0)).a
    );

    vec4 color = blurredColor(texCoord0);

    vec3 lineColor = vec3(0.32, 0.12, 0.2);

    if (color.a > 0.1) {
        if (neighborAlpha < 0.1) {
            fragColor = vec4(lineColor, 1.0);
        } else {
            float lineDistance = 0.1;
            float lineWidth = 0.3;

            float scale = oneTexel.y / oneTexel.x;
            float scaledLineDistance = (oneTexel.x + oneTexel.y * scale) * lineDistance;
            float brightness = length(color.rgb) * 0.577350269;
            float t = texCoord0.x + texCoord0.y * scale;
            float clamped = mod(t, scaledLineDistance);
            float centered = abs(clamped - scaledLineDistance * 0.5) * 2.0;
            float v = centered / scaledLineDistance;
            v = 1 - v;
            // v = pow(v, 1.2);
            // v = smoothstep(0.1, 1.0, v);
            // v *= v;
            // brightness *= 0.5;
            // brightness = pow(brightness, 2.0);
            float noiseValue = noise(texCoord0 * 7.5) * 2.0 - 1.0;
            fragColor = vec4(vec3(brightness), color.a);
            brightness *= 0.25;
            v -= brightness;
            v = step(1 - lineWidth, v);
            // v += noiseValue * 0.6;

            // fragColor = mix(vec4(vec3(1.0), 1.0), vec4(lineColor, 1.0), v);
        }
    } else {
        fragColor = vec4(0.0);
    }
}

#version 330

#moj_import <minecraft:globals.glsl>

uniform sampler2D InSampler;
layout(std140) uniform SamplerInfo { vec2 OutSize; vec2 InSize; };
layout(std140) uniform CentipedeConfig { float Intensity; };
in vec2 texCoord;
out vec4 fragColor;

float grain(vec2 pixel, float frame) {
    return fract(sin(dot(pixel + vec2(frame * 1.71, frame * 2.13), vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    vec3 scene = texture(InSampler, texCoord).rgb;
    float gray = dot(scene, vec3(0.2126, 0.7152, 0.0722));
    float rim = smoothstep(0.34, 0.73, length((texCoord - 0.5) * vec2(1.16, 1.0)));
    float noise = grain(floor(texCoord * InSize * 0.79), floor(GameTime * 24000.0)) - 0.5;
    float stripe = sin(texCoord.y * InSize.y * 1.04) * 0.014;
    float value = (gray - 0.5) * 1.19 + 0.51 + noise * (0.16 + rim * 0.09) + stripe;
    vec3 processed = vec3(value) * (1.0 - 0.52 * rim) + vec3(0.073, 0.005, 0.027) * rim;
    fragColor = vec4(mix(scene, clamp(processed, 0.0, 1.0), Intensity), 1.0);
}

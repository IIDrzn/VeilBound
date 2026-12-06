#version 330

uniform sampler2D InSampler;
layout(std140) uniform AwakeningConfig { vec4 Grade; };
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec2 shift = texCoord - 0.5;
    float edge = smoothstep(0.23, 0.73, length(shift));
    vec2 split = shift * Grade.y * (0.3 + edge);
    vec3 original = texture(InSampler, texCoord).rgb;
    vec3 scene = vec3(texture(InSampler, texCoord + split).r, original.g,
        texture(InSampler, texCoord - split).b);
    float gray = dot(scene, vec3(0.25, 0.63, 0.12));
    vec3 held = mix(scene, vec3(gray), 0.62) * vec3(0.68, 0.89, 0.93);
    held = mix(held, vec3(gray * 0.76, gray * 0.26, gray * 0.39), Grade.z);
    held *= 1.0 - edge * (0.28 + Grade.z * 0.35);
    if (Grade.w < 0.0) {
        vec3 negative = (1.0 - clamp(scene, 0.0, 1.0)) * vec3(0.81, 0.96, 1.0);
        held = mix(held, negative * (1.0 - edge * 0.13), -Grade.w);
    } else {
        held = mix(held, vec3(0.84, 0.53, 1.0) * (1.12 - gray * 0.43), Grade.w);
    }
    fragColor = vec4(mix(original, held, Grade.x), 1.0);
}


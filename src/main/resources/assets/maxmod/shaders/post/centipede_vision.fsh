#version 330

uniform sampler2D InSampler;
layout(std140) uniform SamplerInfo { vec2 OutSize; vec2 InSize; };
layout(std140) uniform CentipedeConfig { float Intensity; };
in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec3 scene = texture(InSampler, texCoord).rgb;
    float severity = clamp(Intensity, 0.0, 1.0);
    vec2 p = (texCoord - 0.5) * vec2(1.16, 1.0);
    float rim = smoothstep(0.32, 0.78, length(p));
    float gray = dot(scene, vec3(0.2126, 0.7152, 0.0722));
    // Static, peripheral effects: no strobe, camera shake or loss of central visibility.
    float edge = rim * severity;
    float angle = atan(p.y, p.x + 0.00001);
    float pattern = 0.5 + 0.5 * cos(angle * 12.0 + length(p) * 31.0);
    vec3 result = mix(scene, vec3(gray), severity * (0.12 + 0.30 * rim));
    result *= 1.0 - edge * 0.24;
    result += vec3(0.22, 0.012, 0.035) * edge * (0.45 + 0.25 * pattern * severity);
    fragColor = vec4(clamp(result, 0.0, 1.0), 1.0);
}

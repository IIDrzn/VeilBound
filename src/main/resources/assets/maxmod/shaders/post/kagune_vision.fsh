#version 330
uniform sampler2D InSampler;
layout(std140) uniform SamplerInfo { vec2 OutSize; vec2 InSize; };
layout(std140) uniform KaguneConfig { float Intensity; float Anatomy; };
in vec2 texCoord;
out vec4 fragColor;
void main() {
    vec3 scene = texture(InSampler, texCoord).rgb;
    float s = clamp(Intensity, 0.0, 1.0);
    vec2 p = (texCoord - .5) * vec2(1.16, 1.0);
    float r = length(p);
    float a = atan(p.y, p.x + .00001);
    float rim = smoothstep(.34, .78, r);
    float gray = dot(scene, vec3(.2126,.7152,.0722));
    float pattern = 1.0;
    vec3 tint = vec3(.21,.014,.04);
    float desat = .22;
    if (Anatomy < 1.5) { pattern = .8; desat = .10; }
    else if (Anatomy < 2.5) { pattern = .65 + .35*cos(4.*a + 12.*r); desat = .18; }
    else if (Anatomy < 3.5) { pattern = .5 + .5*cos(7.*a + 20.*r); rim *= .75 + .25*sin(a); desat = .28; }
    else if (Anatomy < 4.5) { pattern = .5 + .5*cos(12.*a + 30.*r); desat = .33; }
    else { pattern = .5 + .5*cos(16.*a + 36.*r); tint=vec3(.26,.008,.055); desat=.38; }
    float edge = rim*s;
    vec3 result = mix(scene,vec3(gray),s*desat*(.2+.8*rim));
    result *= 1.-edge*.23;
    result += tint*edge*(.45+.35*pattern*s);
    fragColor=vec4(clamp(result,0.,1.),1.);
}

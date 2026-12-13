#version 330
uniform sampler2D InSampler;
in vec2 texCoord;
out vec4 fragColor;
void main(){
    vec3 c=texture(InSampler,texCoord).rgb;
    float lum=dot(c,vec3(.2126,.7152,.0722));
    float chroma=max(max(c.r,c.g),c.b)-min(min(c.r,c.g),c.b);
    float preserve=smoothstep(.1,.55,chroma);
    vec3 grade=mix(c,vec3(lum),.68*(1.-preserve));
    float edge=smoothstep(.30,.72,length(texCoord-.5));
    fragColor=vec4(clamp(grade*(1.-edge*.12),0.,1.),1.);
}

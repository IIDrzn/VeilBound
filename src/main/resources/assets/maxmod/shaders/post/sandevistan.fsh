#version 330
uniform sampler2D InSampler;
in vec2 texCoord;
out vec4 fragColor;
void main(){
    vec3 src=texture(InSampler,texCoord).rgb;
    float gray=dot(src,vec3(.2126,.7152,.0722));
    float blue=smoothstep(.07,.28,src.b-src.r) * smoothstep(.12,.48,src.b) * smoothstep(-.18,.06,src.b-src.g);
    vec3 grade=mix(src,vec3(gray*.37,gray*1.16,gray*.48),.70);
    float edge=smoothstep(.28,.72,length(texCoord-.5));
    grade*=1.-.17*edge;
    fragColor=vec4(clamp(mix(grade,src,blue*.94),0.,1.),1.);
}

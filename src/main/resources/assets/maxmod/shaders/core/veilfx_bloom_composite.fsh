#version 330
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
in vec2 texCoord;
out vec4 fragColor;
void main(){
    vec3 halo=texture(Sampler0,texCoord).rgb*.65+texture(Sampler1,texCoord).rgb*.35;
    // Compress the isolated HDR contribution; leave the existing scene untouched by this shader.
    vec3 glow=1.0-exp(-max(halo,vec3(0.0)));
    fragColor=vec4(glow,1.0);
}

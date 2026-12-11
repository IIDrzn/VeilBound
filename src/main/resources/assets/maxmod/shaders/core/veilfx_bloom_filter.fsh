#version 330
uniform sampler2D Sampler0;
in vec2 texCoord;
out vec4 fragColor;
void main(){
    vec2 pixel=1.0/vec2(textureSize(Sampler0,0));
    vec3 value=vec3(0.0);
#ifdef VEILFX_DOWNSAMPLE
    value=texture(Sampler0,texCoord).rgb*.4;
    for(int x=-1;x<=1;x+=2)for(int y=-1;y<=1;y+=2)
        value+=texture(Sampler0,texCoord+vec2(x,y)*pixel).rgb*.15;
#else
#ifdef VEILFX_HORIZONTAL
    vec2 axis=vec2(pixel.x,0.0);
#else
    vec2 axis=vec2(0.0,pixel.y);
#endif
    value=texture(Sampler0,texCoord).rgb*.227027;
    value+=(texture(Sampler0,texCoord+axis*1.384615).rgb+texture(Sampler0,texCoord-axis*1.384615).rgb)*.316216;
    value+=(texture(Sampler0,texCoord+axis*3.230769).rgb+texture(Sampler0,texCoord-axis*3.230769).rgb)*.070270;
#endif
    fragColor=vec4(value,1.0);
}

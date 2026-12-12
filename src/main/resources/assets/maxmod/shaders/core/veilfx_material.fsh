#version 330
#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
in vec3 viewPosition;
in vec2 surfaceUV;
in vec4 surfaceColor;
flat in ivec2 materialParams;
flat in ivec2 bloomParams;
in float sphericalVertexDistance;
in float cylindricalVertexDistance;
out vec4 fragColor;

// Estimate UV displacement for a layer behind the surface using the projected eye ray.
// Interior samples wrap independently; the original atlas silhouette never shifts.
vec2 rayTravel(vec2 uv){
    vec3 dx=dFdx(viewPosition),dy=dFdy(viewPosition);
    vec2 ux=dFdx(uv),uy=dFdy(uv);
    vec3 area=cross(dx,dy);
    float area2=dot(area,area);
    if(area2<1e-20||dot(viewPosition,viewPosition)<1e-12)return vec2(0);
    vec3 n=area*inversesqrt(area2);
    vec3 ray=normalize(viewPosition);
    if(dot(n,ray)>0)n=-n;
    vec3 travel=ray/max(-dot(n,ray),.32)+n;
    return clamp((ux*dot(cross(travel,dy),area)+uy*dot(cross(dx,travel),area))/area2,vec2(-2),vec2(2));
}
void main(){
    vec4 mask=texture(Sampler0,surfaceUV);
    float emission=float(materialParams.x)/256.0;
    float parallax=float(materialParams.y&127)/127.0;
    float distortion=float((materialParams.y>>7)&127)/127.0;
    float clock=GameTime*120.0;
    vec2 uv=surfaceUV*4.0;
    vec2 shift=rayTravel(uv)*parallax*.09;
    vec2 warp=vec2(sin(uv.y*9.0+clock),cos(uv.x*7.0-clock*.8))*distortion*.13;
    float interior=0.0;
    for(int i=0;i<3;i++){
        float d=float(i+1);
        vec2 sampleUV=uv*(1.0+d*.38)+shift*d+warp*d*.5+vec2(.11,-.18)*clock*(.6+d*.3);
        interior+=smoothstep(.24,.9,texture(Sampler1,fract(sampleUV)).r)*(.48-.08*d);
    }
    float detail=mix(1.0,.48+interior*.9,max(parallax,distortion));
    vec3 pigment=mask.rgb*surfaceColor.rgb;
    float luminous=1.0-exp(-emission*.65);
    vec3 rgb=pigment*detail;
#ifdef VEILFX_DARK_NON_ADDITIVE
    // Preserve dark material between luminous filaments rather than adding light everywhere.
    rgb=mix(pigment*.18,rgb,clamp(interior*.9+luminous*.35,0.0,1.0));
#endif
    rgb=mix(rgb,pigment, luminous*.65);
    float alpha=mask.a*surfaceColor.a;
    if(alpha<.004)discard;
    vec4 color=vec4(rgb,alpha)*ColorModulator;
#ifdef VEILFX_EMISSION
    float strength=float(bloomParams.x)/256.0;
    float radius=float(bloomParams.y)/256.0;
    float wide=smoothstep(4.0,24.0,radius);
#ifdef VEILFX_WIDE_EMISSION
    strength*=wide;
#else
    strength*=1.0-wide;
#endif
    float filament=mix(1.0,smoothstep(.22,.8,interior),max(parallax,distortion));
#ifdef VEILFX_DARK_NON_ADDITIVE
    filament*=smoothstep(.35,.85,interior);
#endif
    // The scene's original alpha discard and pigment select the emission. Black areas stay black.
    float visibility=1.0-smoothstep(FogRenderDistanceStart,max(FogRenderDistanceStart+.001,FogRenderDistanceEnd),sphericalVertexDistance);
    fragColor=vec4(rgb*emission*strength*filament*visibility,alpha*ColorModulator.a);
#else
    fragColor=apply_fog(color,sphericalVertexDistance,cylindricalVertexDistance,
        FogEnvironmentalStart,FogEnvironmentalEnd,FogRenderDistanceStart,FogRenderDistanceEnd,FogColor);
#endif
}

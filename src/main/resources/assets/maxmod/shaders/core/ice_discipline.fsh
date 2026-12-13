#version 330
#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
in vec3 viewPosition;
in vec4 portalProjection;
in vec2 surfaceUV;
in vec4 surfaceColor;
in float sphericalVertexDistance;
in float cylindricalVertexDistance;
#ifdef ICE_AUTHORED
flat in vec3 authoredShaderTint;
#endif
#ifdef VEILFX_LEGACY_EMISSION
flat in float legacyEmissionMultiplier;
#endif
out vec4 fragColor;
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
float facets(vec2 uv){
    vec2 cell=floor(uv),f=fract(uv);
    float a=9.0,b=9.0;
    for(int y=-1;y<=1;y++)for(int x=-1;x<=1;x++){
        vec2 off=vec2(x,y),p=cell+off;
        vec2 seed=off+vec2(hash(p),hash(p+31.7))-f;
        float d=dot(seed,seed);
        if(d<a){b=a;a=d;}else b=min(b,d);
    }
    return 1.0-smoothstep(.025,.15,b-a);
}
void main(){
    vec2 uv=surfaceUV;
    vec3 dir=normalize(viewPosition);
    float t=GameTime*6.2831853;
    vec2 parallax=dir.xy*.16;
    float veins=facets(uv*vec2(6.0,3.0)+parallax*.18);
    float inner=facets(uv*vec2(9.0,4.0)-parallax*1.3+3.2);
    float rim=pow(1.0-clamp(abs(dir.z),0.0,1.0),2.0);
    float sheen=.5+.5*sin(uv.y*8.0+dir.x*2.0+t*.22);
    vec3 core=surfaceColor.rgb*vec3(.43,.67,.82);
    vec3 rgb=mix(core,vec3(.78,.93,1.0),clamp(.24+veins*.38+inner*.10+rim*.18+sheen*.10,0.0,1.0));
    vec3 glow=vec3(.38,.75,1.0);
    #ifdef ICE_AUTHORED
    if(authoredShaderTint.x>=0.0){
        float peak=max(rgb.r,max(rgb.g,rgb.b));
        rgb=mix(authoredShaderTint*peak,vec3(peak),clamp(veins*.16,0.0,.16));
        glow=authoredShaderTint;
    }
    #endif
    #ifdef ICE_EMISSION
    float energy=surfaceColor.a*veins*veins*.42*float(ICE_EMISSION_STRENGTH);
    #ifdef VEILFX_LEGACY_EMISSION
    energy*=legacyEmissionMultiplier;
    #endif
    fragColor=vec4(glow*energy*2.6,clamp(energy,0.0,1.0))*ColorModulator;
    #else
    fragColor=vec4(rgb,surfaceColor.a*(.88+.12*veins))*ColorModulator;
    #endif
}

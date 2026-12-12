#version 330
#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
in vec3 viewPosition;
in vec4 portalProjection;
in vec2 surfaceUV;
in vec4 surfaceColor;
in float sphericalVertexDistance;
in float cylindricalVertexDistance;
out vec4 fragColor;
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
float noise(vec2 p){
    vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);
    return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);
}
void main(){
    vec3 dx=dFdx(viewPosition),dy=dFdy(viewPosition),area=cross(dx,dy);
    float areaSq=dot(area,area);
    vec2 parallax=vec2(0.0);
    if(areaSq>1e-14){
        vec3 n=normalize(area),ray=normalize(viewPosition);
        if(dot(n,ray)>0.0)n=-n;
        vec3 travel=ray/max(-dot(n,ray),.35)+n;
        parallax=clamp((dFdx(surfaceUV)*dot(cross(travel,dy),area)+dFdy(surfaceUV)*dot(cross(dx,travel),area))/areaSq,vec2(-.35),vec2(.35));
    }
    float t=GameTime*420.0;
    vec2 p=surfaceUV+parallax*.22;
    float depth=noise(p*7.0+parallax*.8),fine=noise(p*19.0+parallax*1.6);
    vec3 rgb;float alpha=surfaceColor.a;
#if defined(CELESTIAL_FORGE)
    float fissure=pow(1.0-abs(sin(depth*12.0+fine*3.0+t*.45)),6.0);
    rgb=mix(vec3(.16,.035,.012),vec3(1.0,.69,.20),smoothstep(.08,.72,fissure+.20*depth));
    alpha*=.45+.55*max(fissure,depth);
#elif defined(CELESTIAL_GLACIER)
    float facet=pow(1.0-abs(sin(p.x*13.0+depth*3.0)),6.0);
    rgb=mix(vec3(.12,.39,.58),vec3(.78,.98,1.0),clamp(facet*.65+fine*.48,0.0,1.0));
    alpha*=.55+.45*facet;
#elif defined(CELESTIAL_ROOT)
    float veins=pow(1.0-abs(sin(p.x*12.0+sin(p.y*9.0+depth*4.0)*1.6)),5.0);
    rgb=mix(vec3(.09,.23,.07),vec3(.68,.93,.35),clamp(veins*.73+depth*.33,0.0,1.0));
    alpha*=.7+.3*veins;
#elif defined(CELESTIAL_RELAY)
    float grid=max(pow(abs(sin(p.x*12.0)),18.0),pow(abs(sin(p.y*8.0)),18.0));
    float sweep=.5+.5*sin(p.y*8.0-t*2.0);
    rgb=mix(vec3(.035,.17,.22),vec3(.55,1.0,.91),grid*(.4+.6*sweep));
    alpha*=.35+.65*grid;
#else
    float filament=pow(max(0.0,sin(p.y*9.0+p.x*18.0-depth*4.0-t)),7.0);
    rgb=mix(vec3(.26,.20,.48),vec3(1.0,.92,.65),clamp(filament*.8+fine*.32,0.0,1.0));
    alpha*=.5+.5*filament;
#endif
    fragColor=apply_fog(vec4(rgb,alpha)*ColorModulator,sphericalVertexDistance,cylindricalVertexDistance,
        FogEnvironmentalStart,FogEnvironmentalEnd,FogRenderDistanceStart,FogRenderDistanceEnd,FogColor);
}

#version 330
#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
in vec3 viewPosition;
in vec4 portalProjection;
in vec2 surfaceUV;
in vec4 surfaceColor;
#ifdef VEILFX_LEGACY_EMISSION
flat in float legacyEmissionMultiplier;
#endif
out vec4 fragColor;
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
void main(){
    vec2 p=surfaceUV*2.0-1.0;
    vec3 dir=normalize(viewPosition);
    float t=GameTime*6.2831853;
    vec2 q=p+dir.xy*.13;
    float r=length(q),a=atan(q.y,q.x);
    float filament=pow(max(0.0,.5+.5*sin(17.0*r-5.0*a+sin(a*6.0+t)*.6-t*2.0)),11.0);
    vec2 stars=q*24.0+vec2(t*.15,-t*.09);
    float star=step(.965,hash(floor(stars)))*(1.0-smoothstep(.025,.13,length(fract(stars)-.5)));
    float edge=smoothstep(.79,1.03,length(p));
    float bright=smoothstep(.22,.55,max(surfaceColor.r,surfaceColor.b));
    float line=clamp(edge*.8+filament*.45,0.0,1.0)*bright;
    vec3 rgb=mix(vec3(.015,.012,.042),surfaceColor.rgb,clamp(.18+line,0.0,1.0))+vec3(.23,.19,.45)*star;
    #ifdef SPATIAL_EMISSION
    float energy=surfaceColor.a*(line*line*.85+star*.28);
    #ifdef VEILFX_LEGACY_EMISSION
    energy*=legacyEmissionMultiplier;
    #endif
    fragColor=vec4(vec3(.43,.36,1.0)*energy*2.1,clamp(energy,0.0,1.0))*ColorModulator;
    #else
    fragColor=vec4(rgb,surfaceColor.a)*ColorModulator;
    #endif
}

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
    float filament=pow(max(0.0,.5+.5*sin(9.0*r-3.0*a+sin(a*5.0+t)*.3-t*.6)),18.0);
    vec2 stars=q*24.0+vec2(t*.15,-t*.09);
    float star=step(.965,hash(floor(stars)))*(1.0-smoothstep(.025,.13,length(fract(stars)-.5)));
    float bright=smoothstep(.34,.65,max(surfaceColor.r,surfaceColor.b));
    float stripEdge=pow(clamp(1.0-abs(surfaceUV.y*2.0-1.0),0.0,1.0),2.4);
    float line=bright*stripEdge*(.70+.30*sin(surfaceUV.x*37.699+t*.6));
    float depthCloud=.5+.5*sin(q.x*7.0+sin(q.y*5.0)+t*.18);
    vec3 interior=vec3(.008,.006,.023)+surfaceColor.rgb*(.10+.12*depthCloud)+vec3(.20,.15,.38)*star+vec3(.05,.035,.12)*filament;
    vec3 rgb=mix(interior,surfaceColor.rgb*(.36+.64*line),bright);
    #ifdef SPATIAL_EMISSION
    float energy=surfaceColor.a*(line*line*.72+star*.17*(1.0-bright));
    #ifdef VEILFX_LEGACY_EMISSION
    energy*=legacyEmissionMultiplier;
    #endif
    fragColor=vec4(vec3(.43,.36,1.0)*energy*2.1,clamp(energy,0.0,1.0))*ColorModulator;
    #else
    fragColor=vec4(rgb,surfaceColor.a)*ColorModulator;
    #endif
}

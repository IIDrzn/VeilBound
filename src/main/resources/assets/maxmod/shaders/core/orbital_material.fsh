#version 330
#moj_import <minecraft:globals.glsl>
in vec3 orbitalNormal;
in vec3 orbitalRay;
flat in vec3 solarDirection;
flat in int materialId;
out vec4 fragColor;

// Seamless, object-space 3D value noise. No latitude UV seams or imported art.
float hash3(vec3 p){p=fract(p*.1031);p+=dot(p,p.yzx+33.33);return fract((p.x+p.y)*p.z);}
float noise3(vec3 p){
    vec3 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);
    return mix(mix(mix(hash3(i),hash3(i+vec3(1,0,0)),f.x),mix(hash3(i+vec3(0,1,0)),hash3(i+vec3(1,1,0)),f.x),f.y),
               mix(mix(hash3(i+vec3(0,0,1)),hash3(i+vec3(1,0,1)),f.x),mix(hash3(i+vec3(0,1,1)),hash3(i+vec3(1,1,1)),f.x),f.y),f.z);
}
float fbm(vec3 p){float s=0.0,a=.54;for(int i=0;i<4;i++){s+=noise3(p)*a;p=p*2.03+vec3(17.0,7.3,13.1);a*=.48;}return s;}
vec3 rgb(float r,float g,float b){return vec3(r,g,b)/255.0;}
void main(){
    vec3 n=normalize(orbitalNormal),ray=normalize(orbitalRay),sun=normalize(solarDirection);
    float facing=clamp(-dot(n,ray),0.0,1.0),day=max(dot(n,sun),0.0);
    // Tangential eye-ray offset samples interior strata at different depths.
    vec3 travel=ray-n*dot(ray,n);
    travel=travel*.036/max(facing,.24);
    float phase=GameTime*80.0;
    float land=fbm(n*5.8),detail=fbm(n*28.0);
    float strata=fbm((n+travel*.7)*19.0),deep=fbm((n+travel*2.1)*12.0);
    vec3 base,emission=vec3(0.0),rim=rgb(124,172,220);
    if(materialId==0){
        float cell=fbm((n+travel)*46.0+vec3(phase*.17,0,0));
        float filament=pow(max(0.0,sin(strata*24.0+deep*6.0+phase*.42)),12.0);
        base=mix(rgb(189,49,7),rgb(255,244,188),smoothstep(.20,.75,cell+.13*filament));
#ifdef ORBITAL_EMISSION
        fragColor=vec4(base*(1.25+2.15*facing)*(.7+.3*filament),1.0);
#else
        fragColor=vec4(base*(.60+.40*facing),1.0);
#endif
        return;
    }
    if(materialId==1){
        base=mix(rgb(19,63,119),rgb(57,101,51),smoothstep(.44,.49,land));
        base=mix(base,rgb(151,145,87),smoothstep(.60,.70,land)*.7);
        base=mix(base,rgb(226,239,244),smoothstep(.83,.93,abs(n.y)+detail*.08));
        float cloud=fbm((n+travel*1.7)*10.5+vec3(phase*.012,0,0));
        base=mix(base,rgb(226,236,248),smoothstep(.51,.70,cloud)*.82);rim=rgb(94,167,255);
    }else if(materialId==2){
        float crack=pow(1.0-abs(sin(deep*26.0+strata*3.7)),11.0);
        base=mix(rgb(45,25,26),rgb(133,69,43),detail);
        emission=mix(rgb(220,38,4),rgb(255,193,57),.5+.5*sin(phase*.65+deep*9.0))*crack*.89;
        rim=rgb(224,99,51);
    }else if(materialId==3){
        float crystal=pow(1.0-abs(sin(strata*21.0+deep*7.0)),6.0);
        base=mix(rgb(36,73,120),rgb(209,242,249),clamp(abs(n.y)*.45+land*.65+crystal*.34,0.0,1.0));rim=rgb(126,214,244);
    }else if(materialId==4){
        base=mix(rgb(20,70,83),mix(rgb(26,70,39),rgb(131,179,79),detail),smoothstep(.39,.46,land));
        base=mix(base,rgb(180,211,179),smoothstep(.57,.76,fbm((n+travel)*9.0+vec3(phase*.008,0,0)))*.65);rim=rgb(113,194,139);
    }else if(materialId==5){
        float lon=atan(n.z,n.x);
        float grid=max(pow(abs(sin(n.y*34.0)),24.0),pow(abs(sin(lon*20.0)),24.0));
        base=mix(rgb(36,44,59),rgb(115,131,146),detail);
        base=mix(base,rgb(14,24,37),grid*.83);
        emission=rgb(255,187,86)*grid*pow(max(0.0,sin(lon*60.0+n.y*21.0-phase*.4)),7.0)*.74;
        rim=rgb(144,174,183);
    }else if(materialId==6){
        float bands=.5+.5*sin(n.y*20.0+deep*5.0+phase*.15);
        base=mix(rgb(92,78,126),rgb(215,195,232),bands);
        emission=rgb(255,225,158)*smoothstep(.63,.83,strata)*.42;rim=rgb(203,179,248);
    }else{
        base=mix(rgb(29,91,94),mix(rgb(42,107,80),rgb(135,202,128),detail),smoothstep(.40,.47,land));
        base=mix(base,rgb(215,239,185),smoothstep(.58,.75,fbm((n+travel)*11.0+vec3(phase*.01,0,0)))*.65);rim=rgb(125,218,165);
    }
    float light=.075+.925*pow(day,.75);
    float horizon=pow(1.0-facing,5.0)*(.04+.24*day);
    // Emissive color survives the dark side. This LDR sky pass is not HDR bloom.
#ifdef ORBITAL_EMISSION
    fragColor=vec4(emission*1.65,1.0);
#else
    fragColor=vec4(clamp(mix(base*light+emission,rim,horizon),0.0,1.0),1.0);
#endif
}

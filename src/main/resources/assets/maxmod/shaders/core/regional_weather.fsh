#version 330
#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
in vec3 viewPosition;
in vec4 portalProjection;
in vec2 surfaceUV;
in vec4 surfaceColor;
in float sphericalVertexDistance;
in float cylindricalVertexDistance;
out vec4 fragColor;

const float TAU=6.28318530718;
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
float noise(vec2 p){
    vec2 i=floor(p),f=fract(p); f=f*f*(3.0-2.0*f);
    return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);
}
float fbm(vec2 p){
    return .57*noise(p)+.29*noise(p*2.03+13.7)+.14*noise(p*4.11-7.2);
}
float line(float d,float width){return 1.0-smoothstep(width*.35,width,abs(d));}
float square(float x){return x*x;}
float ribbon(float e,float center,float width){return exp(-square((e-center)/width));}
float ridge(float v,float power){return pow(max(0.0,1.0-abs(sin(v))),power);}
vec2 orbit(float t){return vec2(cos(t),sin(t));}
vec3 accentFor(int k){
    if(k==0)return vec3(.84,.47,.51);
    if(k==1)return vec3(.78,.94,1.0);
    if(k==2)return vec3(.71,.61,.83);
    if(k==3)return vec3(.66,.65,.94);
    if(k==4)return vec3(.92,.98,1.0);
    if(k==5)return vec3(1.0,.78,.46);
    if(k==6)return vec3(.97,.82,.46);
    if(k==7)return vec3(.78,.67,.96);
    if(k==8)return vec3(.71,.87,.82);
    if(k==9)return vec3(.88,.85,.80);
    if(k==10)return vec3(1.0,.91,.73);
    if(k==11)return vec3(.88,.67,.51);
    if(k==12)return vec3(.97,.73,.54);
    if(k==13)return vec3(.88,.69,.89);
    if(k==14)return vec3(.67,.88,.83);
    return vec3(.78,.71,1.0);
}
void main(){
    int k=int(floor(surfaceUV.x*.5+.001));
    float a=fract(surfaceUV.x*.5)*2.0*TAU;
    float e=clamp(surfaceUV.y,0.0,1.0);
    // All moving coordinates close after a GameTime cycle. Noise uses circular
    // coordinates, not an unwrapped azimuth, so the dome has no hard UV seam.
    float t=GameTime*TAU;
    vec2 p=orbit(a);
    vec2 drift=orbit(t*4.0);
    vec2 q=p*(3.4+e*2.8)+vec2(e*7.0,-e*3.0);
    float n=fbm(q+drift*.8);
    float fine=noise(q*3.3+orbit(t*7.0)*1.2);
    float haze=0.0,core=0.0;
    if(k==0){ // Blood Moon: layered crimson overcast and asymmetric lunar aureole.
        float low=ribbon(e,.22+.06*sin(a*3.0+t*2.0),.24);
        haze=smoothstep(.26,.72,n)*low+.26*ribbon(e,.60,.23)*n;
        float moon=length(vec2(2.4*sin((a-1.1)*.5),e-.64));
        core=ribbon(moon,.13,.035)*.55*smoothstep(.18,.55,n);
    }else if(k==1){ // Spiritual Storm: drifting spectral streams, narrow luminous strands.
        float center=.48+.16*sin(a*2.0+t*3.0)+.07*sin(a*5.0-t*2.0);
        haze=ribbon(e,center,.20)*(.25+.75*n);
        core=ribbon(e,center,.11)*ridge(a*11.0+e*18.0+n*4.0+t*5.0,4.0);
    }else if(k==2){ // Cursed Eclipse: occluding disk surrounded by a ragged violet corona.
        float d=length(vec2(2.5*sin((a-2.1)*.5),(e-.68)*1.25));
        float rad=.19+.014*sin(a*14.0+t*2.0)+.015*(fine-.5);
        haze=(1.0-smoothstep(rad-.045,rad+.025,d))*.85+.25*ribbon(d,rad,.13);
        core=ribbon(d,rad,.028)*(.35+.65*n);
    }else if(k==3){ // Spatial Storm: split, twisting rift ribbons with a soft distorted wake.
        float center=.48+.19*sin(a*3.0+t*3.0)+.045*sin(a*8.0-t*2.0);
        haze=ribbon(e,center,.19)*(.3+.7*n);
        core=max(line(e-center,.018),line(e-center-.065-.026*sin(a*5.0),.012)*.72);
        core*=.42+.58*smoothstep(.20,.65,n);
    }else if(k==4){ // Glacial Front: broad wind-driven sheets with crystalline edges.
        float wind=e*26.0+sin(a*4.0+t*4.0)*2.4+n*4.0;
        haze=smoothstep(.29,.67,n)*(.35+.65*ridge(wind,2.0));
        core=ridge(wind+.25,9.0)*smoothstep(.4,.75,fine)*ribbon(e,.35,.32);
    }else if(k==5){ // Solar Flare: coronal streamers bending away from a fixed sector.
        float fan=pow(max(0.0,cos(a-.8)),2.0);
        float arc=e*19.0+2.0*sin(a*3.0+t*3.0)-t*4.0;
        haze=fan*ribbon(e,.52,.40)*(.4+.6*n);
        core=fan*ridge(arc,5.0)*(.4+.6*fine);
    }else if(k==6){ // Thunder Surge: stable cloud banks with slow branching electric veins.
        float bank=ribbon(e,.33+.10*sin(a*3.0+t*2.0),.26);
        float vein=e-.37-.11*sin(a*5.0+t*2.0)-.055*sin(a*17.0+n*2.0);
        haze=bank*smoothstep(.23,.66,n);
        core=max(line(vein,.014),line(vein+.07*sin(a*7.0),.009)*.7);
        core*=bank*smoothstep(.35,.7,n);
    }else if(k==7){ // Gravity Storm: spaced lens-like rings with curved interference.
        float rings=e*30.0+sin(a*2.0+t*2.0)*3.0;
        haze=ridge(rings,1.8)*(.25+.5*n);
        core=ridge(rings,11.0)*ribbon(e,.60,.35);
    }else if(k==8){ // Temporal Anomaly: staggered segmented arcs and faint secondary ticks.
        float rings=e*25.0+sin(a*2.0)*1.1-t*2.0;
        float ticks=smoothstep(.16,.65,cos(a*18.0)*.5+.5);
        haze=ridge(rings,2.0)*(.26+.4*ticks);
        core=ridge(rings,10.0)*ticks*(.55+.45*n);
    }else if(k==9){ // Hollow Night: smoky low canopy punctuated by pale spectral wisps.
        haze=smoothstep(.21,.68,n)*ribbon(e,.31,.33);
        core=ridge(a*7.0-e*17.0+n*4.0+t*3.0,5.0)*ribbon(e,.44,.19)*.37;
    }else if(k==10){ // Divine Aurora: wide gold-edged purple curtains.
        float center=.54+.13*sin(a*3.0+t*2.0)+.055*sin(a*7.0-t*3.0);
        float folds=.35+.65*ridge(a*13.0+sin(e*8.0+t*2.0),3.0);
        haze=ribbon(e,center,.22)*folds;
        core=(line(e-center+.07,.023)+.6*line(e-center-.065,.018))*folds;
    }else if(k==11){ // Ashfall: low opaque-looking dusty banks, sparse warm embers.
        haze=smoothstep(.21,.68,n)*ribbon(e,.17,.23);
        core=smoothstep(.81,.94,fine)*ribbon(e,.17,.17)*.35;
    }else if(k==12){ // Meteor Shower: isolated trails, rather than a repeated full-sky grid.
        haze=.18*ribbon(e,.58,.40)*n;
        for(int i=0;i<5;i++){
            float j=float(i),az=j*1.25663706+.21*sin(j*17.0);
            float da=atan(sin(a-az),cos(a-az));
            float phase=fract(t/TAU*3.0+j*.382);
            float travel=mix(.78,.24,phase);
            float visibility=smoothstep(0.0,.15,phase)*(1.0-smoothstep(.78,1.0,phase));
            float head=travel+.25*da;
            float along=e-head;
            float trail=exp(-square((da+.38*along)/.025));
            float life=smoothstep(-.01,.018,along)*(1.0-smoothstep(.08,.24,along))*visibility;
            core=max(core,trail*life);
            haze=max(haze,.25*exp(-square((da+.38*along)/.06))*life);
        }
    }else if(k==13){ // Veil Collapse: sparse fractured lattice with dark intervening clouds.
        float warp=n*3.0+sin(a*3.0+t*2.0);
        float lattice=max(ridge(a*7.0+e*21.0+warp,11.0),ridge(a*7.0-e*19.0-warp,12.0));
        haze=ribbon(e,.53,.33)*smoothstep(.27,.7,n);
        core=lattice*smoothstep(.34,.69,n)*ribbon(e,.55,.33);
    }else if(k==14){ // Cosmic Aurora: broad turquoise curtains with indigo secondary band.
        float center=.56+.16*sin(a*2.0+t*2.0)+.07*sin(a*6.0-t*2.0);
        float folds=.28+.72*ridge(a*9.0+e*10.0+t*3.0,2.5);
        haze=ribbon(e,center,.23)*folds+.28*ribbon(e,center-.19,.10);
        core=line(e-center,.035)*folds+.35*line(e-center-.17,.025);
    }else{ // Dimensional Fracture: several irregular, staggered crystalline seams.
        float center=.57+.20*sin(a*4.0+t*2.0)+.045*sin(a*19.0);
        float mask=smoothstep(.31,.62,n);
        haze=ribbon(e,center,.13)*mask;
        core=max(line(e-center,.016),line(e-center+.12+.045*sin(a*9.0),.012)*.6)*mask;
    }
    float edge=smoothstep(.025,.17,e)*(1.0-smoothstep(.86,1.0,e));
    haze=clamp(haze,0.0,1.0); core=clamp(core,0.0,1.0);
    vec3 base=surfaceColor.rgb, accent=accentFor(k);
    // Separate colored atmospheric density from unlit highlights; no global flash.
    vec3 body=mix(base*.42,base,clamp(n+.15,0.0,1.0));
    vec3 rgb=mix(body,accent,core/(haze+core+.08));
    float alpha=clamp(.73*haze+.85*core,0.0,1.0)*surfaceColor.a*edge;
    #ifdef WEATHER_EMISSION
    // Only luminous event highlights enter the separate floating-point target.
    // Dust, shadow and overcast density never contribute emission.
    float energy=core*surfaceColor.a*edge*float(WEATHER_EMISSION_STRENGTH);
    if(k==0||k==2||k==9||k==11)energy*=.18;
    fragColor=vec4(accent*energy*4.0,clamp(energy,0.0,1.0))*ColorModulator;
    #else
    fragColor=vec4(rgb,alpha)*ColorModulator;
    #endif
}

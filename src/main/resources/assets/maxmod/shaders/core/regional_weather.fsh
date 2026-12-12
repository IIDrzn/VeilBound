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
float hash(vec2 p){return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);}
float noise(vec2 p){
    vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);
    return mix(mix(hash(i),hash(i+vec2(1,0)),f.x),mix(hash(i+vec2(0,1)),hash(i+vec2(1,1)),f.x),f.y);
}
float ridge(float v,float power){return pow(max(0.0,1.0-abs(sin(v))),power);}
void main(){
    int kind=int(floor(surfaceUV.x*.5+.001));
    float a=mod(surfaceUV.x,2.0)*6.2831853,e=surfaceUV.y;
    float t=GameTime*48.0;
    vec2 p=vec2(cos(a),sin(a))*4.0;
    float cloud=noise(p+vec2(e*4.0,t*.06))*.65+noise(p*2.3+vec2(t*.09,-e*8.0))*.35;
    float band=exp(-pow((e-.50-.10*sin(a*3.0+t*.16))*8.0,2.0));
    float shape=0.0,bright=0.0;
    if(kind==0){ // Blood Moon: slow red cloud strata and a low lunar halo.
        shape=smoothstep(.31,.67,cloud)*(.65+.35*exp(-pow((e-.35)*3.5,2.0)));bright=band*.3;
    }else if(kind==1){ // Spiritual Storm: flowing spectral filaments.
        shape=band*(.35+.65*ridge(a*13.0+e*22.0-cloud*5.0+t*.4,4.0));bright=shape;
    }else if(kind==2){ // Cursed Eclipse: shaded ring, never a flash.
        float d=length(vec2(sin(a*.5)*2.2,(e-.68)*3.8));shape=exp(-pow((d-.38)*6.5,2.0))+.25*cloud;bright=shape*.25;
    }else if(kind==3){ // Spatial Storm: warped parallel rift ribbons.
        shape=ridge(a*5.0+e*11.0+sin(a*3.0+t*.15)*2.0+cloud*2.0,9.0)*band;bright=shape;
    }else if(kind==4){ // Glacial Front: icy wind sheets.
        shape=smoothstep(.38,.72,cloud)*(.3+.7*ridge(e*24.0+a*3.0+t*.24,3.0));bright=shape*.6;
    }else if(kind==5){ // Solar Flare: expanding warm coronal bands.
        shape=ridge(e*16.0+sin(a*4.0+t*.13)*1.5-t*.28,5.0)*(.35+.65*cloud);bright=shape;
    }else if(kind==6){ // Thunder Surge: static branching cloud veins; no lightning flashes.
        shape=.35*cloud+.65*ridge(a*12.0+e*19.0+noise(p*4.0+e*7.0)*4.0,12.0)*band;bright=shape*.6;
    }else if(kind==7){ // Gravity Storm: curved concentric waves.
        shape=ridge(e*34.0+sin(a*2.0+t*.12)*3.0,7.0)*(.3+.7*cloud);bright=shape*.5;
    }else if(kind==8){ // Temporal Anomaly: repeating clock-like arc segments.
        shape=ridge(e*28.0-t*.12,8.0)*smoothstep(.2,.65,cos(a*18.0)*.5+.5);bright=shape*.75;
    }else if(kind==9){ // Hollow Night: drifting dark strands.
        shape=smoothstep(.28,.68,cloud)*(.55+.45*ridge(a*8.0-e*15.0+t*.14,4.0));bright=.2*shape;
    }else if(kind==10){ // Divine Aurora: luminous layered ribbons.
        shape=band*(.4+.6*ridge(a*12.0+sin(e*7.0+t*.13),4.0));bright=shape;
    }else if(kind==11){ // Ashfall: low dusty striations.
        shape=smoothstep(.25,.65,cloud)*exp(-pow((e-.25)*2.8,2.0));bright=.15*shape;
    }else if(kind==12){ // Meteor Shower: slow diagonal streaks, not actual impacts.
        shape=ridge(a*19.0-e*38.0-t*.38,15.0)*smoothstep(.53,.78,noise(vec2(a*7.0,e*5.0+t*.08)));bright=shape;
    }else if(kind==13){ // Veil Collapse: broken lattice.
        shape=max(ridge(a*8.0+e*20.0+cloud*4.0,12.0),ridge(a*8.0-e*19.0-cloud*3.0,13.0))*band;bright=shape*.7;
    }else if(kind==14){ // Cosmic Aurora: broad green/blue bands.
        shape=band*(.45+.55*ridge(a*8.0+e*8.0+t*.18,3.0));bright=shape;
    }else{ // Dimensional Fracture: staggered crystalline cracks.
        shape=ridge(a*9.0+e*14.0+noise(p*4.0+e*5.0)*7.0,12.0)*(.35+.65*band);bright=shape;
    }
    float edge=smoothstep(.02,.18,e)*(1.0-smoothstep(.93,1.0,e));
    vec3 base=surfaceColor.rgb;
    vec3 rgb=mix(base*.57,mix(base,vec3(.93,.94,1.0),.55),clamp(bright,0.0,1.0));
    // Blended local geometry rather than a fullscreen effect. No flashes or hard cuts.
    fragColor=vec4(rgb,clamp(shape,0.0,1.0)*surfaceColor.a*edge)*ColorModulator;
}

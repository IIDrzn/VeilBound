#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:globals.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;

in vec3 viewPosition;
in vec4 portalProjection;
in vec2 surfaceUV;
in vec4 surfaceColor;
#ifdef VEILFX_LEGACY_EMISSION
flat in float legacyEmissionMultiplier;
#endif
#if defined(FUGA_FLAME) || defined(HEIAN_CRIMSON) || defined(FIRE_PLUME)
flat in vec3 authoredShaderTint;
#endif
in float sphericalVertexDistance;
in float cylindricalVertexDistance;
out vec4 fragColor;

// Follow the eye ray through a plane parallel to the surface. Derivatives map
// a displacement in view space back into the material's continuous UV space.
vec2 rayTravel(vec2 materialUV) {
    vec3 dx = dFdx(viewPosition);
    vec3 dy = dFdy(viewPosition);
    vec2 ux = dFdx(materialUV);
    vec2 uy = dFdy(materialUV);
    vec3 area = cross(dx, dy);
    float areaSquared = dot(area, area);
    if (areaSquared < 1e-20) return vec2(0.0);
    vec3 normal = area * inversesqrt(areaSquared);
    vec3 ray = normalize(viewPosition);
    if (dot(normal, ray) > 0.0) normal = -normal;
    vec3 travel = ray / max(-dot(normal, ray), 0.34) + normal;
    return clamp((ux * dot(cross(travel, dy), area) + uy * dot(cross(dx, travel), area)) / areaSquared,
            vec2(-4.0), vec2(4.0));
}

float portalLayers(vec2 projected, vec2 travel, vec2 materialUV) {
    float light = 0.0;
    for (int i = 0; i < 5; ++i) {
        float layer = float(i);
        float angle = layer * 2.399963;
        float depth = (layer + 1.0) * (layer + 1.0) / 25.0;
        mat2 turn = mat2(cos(angle), sin(angle), -sin(angle), cos(angle));
#ifdef DIVERGENT_FIST
        // Azimuth wraps once around the fist, so both sides of the seam sample the same field.
        float azimuth = materialUV.x * 6.283185;
        vec2 wrap = vec2(sin(azimuth), cos(azimuth)) * 0.16 + vec2(0.0, materialUV.y * 0.30);
        vec2 uv = turn * (wrap + projected * (1.7 + layer * 0.48) + travel * depth * 0.44);
        uv += vec2(-0.31 - layer * 0.19, 0.24 + layer * 0.14) * GameTime * 80.0;
        float strand = smoothstep(0.52, 0.95, texture(Sampler1, uv).r);
        light += strand * (0.60 - layer * 0.065);
#else
        vec2 uv = turn * (materialUV * 0.27 + projected * (2.1 + layer * 1.35)
                + travel * depth * 3.8);
        uv += vec2(0.04 + layer * 0.034, -0.08 - layer * 0.038) * GameTime * 80.0;
        float point = smoothstep(0.11, 0.64, texture(Sampler1, uv).b);
        light += point * (0.48 - layer * 0.056);
#endif
    }
    return light;
}

#ifdef DIVERGENT_FIST
vec4 fistFlame(vec2 projected) {
    const vec3 ink = vec3(0.009, 0.010, 0.021);
    // The detached meshes reserve negative V and sample the same flame as the hands.
    bool detached = surfaceUV.y < 0.0;
    float v = detached ? 0.91 - 0.36 * (-1.0 - surfaceUV.y) : surfaceUV.y;
    vec2 materialUV = vec2(surfaceUV.x, v);
    float underside = clamp((v - 1.0) * 4.0, 0.0, 1.0);
    vec4 mask = texture(Sampler0, vec2(materialUV.x, min(v, 0.94)));
    float depth = portalLayers(projected, rayTravel(materialUV) * (1.0 - 0.60 * underside), materialUV);
    if (mask.a < 0.025) discard;
    float inkEdge = smoothstep(0.25, 0.68, mask.r);
    float bottom = mix(inkEdge, 1.0, underside);
    float wave = max(mask.g * 0.80, mask.b * 0.54);
    float glow = smoothstep(0.28, 0.98, wave + depth * 0.60) * bottom;
    glow = mix(glow, glow * 0.65 + 0.21, underside);
    vec3 fire = mix(surfaceColor.rgb * 0.40, mix(surfaceColor.rgb, vec3(1.0), depth * 0.39), glow);
    bool crimson = surfaceColor.r > surfaceColor.b * 1.5;
#ifdef VEILFX_LEGACY_EMISSION
    // Select the original shader's luminous filaments, not its ink or body.
    vec3 emissionTint=crimson?vec3(.93,.19,.32):surfaceColor.rgb;
    return vec4(emissionTint*smoothstep(.36,.91,glow)*1.5,mask.a*surfaceColor.a);
#endif
    if (crimson) {
        vec3 core = vec3(.031, .012, .022);
        vec3 dark = vec3(.24, .021, .075);
        vec3 red = vec3(.62, .071, .20);
        vec3 highlight = vec3(.93, .19, .32);
        float filament = smoothstep(.70, .98, glow);
        vec3 energy = mix(dark, red, smoothstep(.22, .83, glow));
        energy = mix(energy, highlight, filament * .57);
        return vec4(mix(core, energy, glow), mask.a * surfaceColor.a);
    }
    return vec4(mix(ink, fire, glow), mask.a * surfaceColor.a);
}
#endif

#ifdef ENERGY_FLOW
vec4 flowingEnergy(vec2 projected) {
    // Beam cores use a separate UV band to stay solid under the moving shells.
    if (surfaceUV.x >= 2.0) return surfaceColor;
    vec2 travel = rayTravel(surfaceUV);
    float streaks = 0.0;
    float clock = GameTime * 140.0;
    for (int i = 0; i < 3; ++i) {
        float band = float(i);
        vec2 shift = travel * (0.035 + band * band * 0.052) + projected * (0.15 + band * 0.21);
        vec2 uv = vec2((surfaceUV.x + shift.x) * (3.0 + band),
                (surfaceUV.y + shift.y) * (0.78 + band * 0.41) - clock * (0.7 + band * 0.4));
        uv.x += 0.16 * sin(uv.y * 4.8 + band * 4.0);
        streaks += smoothstep(0.45, 0.83, texture(Sampler1, uv).r) * (0.49 - 0.09 * band);
    }
    float grain = texture(Sampler0, surfaceUV + vec2(0.0, -clock * 0.27)).r;
    vec3 rgb = surfaceColor.rgb * (0.42 + 0.40 * grain + 0.65 * streaks);
    // Dark materials retain a black body, with their colored channels carrying the current.
    return vec4(rgb, surfaceColor.a * (0.48 + 0.50 * streaks));
}
#endif

#ifdef RIFT_DEPTH
vec4 riftDepth(vec2 projected) {
    vec2 travel = rayTravel(surfaceUV);
    vec2 centered = 2.0 * surfaceUV - 1.0;
    float depth = portalLayers(projected, travel, surfaceUV);
    float radius = length(centered);
    float angle = atan(centered.y, centered.x + 0.0001);
    float swirl = 0.5 + 0.5 * sin(angle * 4.0 + radius * 14.0 - GameTime * 1900.0);
    vec2 warped = centered * (0.88 + radius * radius * 0.38) + travel * 0.055;
    float cloud = texture(Sampler0, warped * 0.73 + vec2(GameTime * 44.0, -GameTime * 28.0)).r;
    float strength = 0.22 + cloud * 0.36 + depth * 2.4 + pow(swirl, 5.0) * 0.18;
    return vec4(vec3(0.010, 0.008, 0.019) + surfaceColor.rgb * strength, surfaceColor.a);
}
#endif

#if defined(DIVINE_CURRENT) || defined(DIVINE_RIFT) || defined(HAKAI_DEPTH) || defined(GATE_APERTURE) || defined(DIVINE_WEAPON) || defined(BLACK_KI_BASE)
// Five separate animated depth samples; normalized explicit UVs for primary
// surfaces, vertex color encodes dark body / intermediate / bright edge roles.
vec4 divineDepth(vec2 projected) {
    bool aperture = surfaceUV.x >= 8.0;
    vec2 uv = aperture ? vec2(surfaceUV.x - 8.0, surfaceUV.y) : surfaceUV;
    vec2 ray = rayTravel(uv);
    float clock = GameTime * 150.0;
    vec2 q = uv;
#ifdef GATE_APERTURE
    if (aperture) {
        vec2 p = (uv - 0.5) * 2.0;
        float r = length(p);
        float a = atan(p.y, p.x + .0001) / 6.283185;
        q = vec2(a + r * .20, r * .75);
    }
#endif
    float deep = texture(Sampler0, fract(q * vec2(1.17, .83) + ray * .23 + vec2(clock * .031, -clock * .047))).r;
    float inner = texture(Sampler1, fract(q * vec2(2.07, 1.23) + ray * .16 + vec2(-clock * .13, clock * .21))).r;
    float middle = texture(Sampler1, fract(q * vec2(3.13, 1.51) + ray * .09 + vec2(clock * .17, -clock * .38))).g;
    float structural = texture(Sampler1, fract(vec2(q.x * 4.1 + .13 * sin(q.y * 8.0 - clock), q.y * 2.6 - clock * .72) + ray * .047)).r;
    float flecks = texture(Sampler0, fract(q * vec2(5.7, 3.6) + ray * .018 + vec2(-clock * .36, clock * .54))).b;
    float field = smoothstep(.21, .86, deep * .53 + inner * .45 + middle * .32);
    float veins = smoothstep(.54, .90, structural * .72 + middle * .33 + flecks * .16);
    float sparks = smoothstep(.72, .96, flecks) * smoothstep(.38, .8, inner);
    float role = clamp(max(surfaceColor.r, max(surfaceColor.g, surfaceColor.b)),0.0,1.0);
    vec3 ink = vec3(.025,.010,.039);
    vec3 pigment = vec3(.46,.075,.28);
    vec3 peak = vec3(1.0,.60,.82);
    float alpha = surfaceColor.a;
#ifdef BLACK_KI_BASE
    ink = vec3(.012,.008,.047);
    pigment = vec3(.22,.16,.63);
    peak = vec3(.83,.84,1.0);
#elif defined(HAKAI_DEPTH)
    ink = vec3(.014,.005,.034);
    pigment = vec3(.32,.09,.62);
    peak = vec3(.83,.53,1.0);
#elif defined(DIVINE_RIFT)
    ink = vec3(.015,.005,.027);
    pigment = vec3(.32,.045,.26);
    peak = vec3(1.0,.52,.81);
#elif defined(GATE_APERTURE)
    ink = vec3(.008,.014,.031);
    pigment = max(surfaceColor.rgb, vec3(.13,.23,.42));
    peak = mix(pigment,vec3(.85,.96,1.0),.67);
    if (aperture) {
        float radius = length((uv - .5) * 2.0);
        float rim = smoothstep(.76,.99,radius);
        float funnel = smoothstep(.10,.95,radius);
        vec3 depthColor = ink + pigment * field * (.15 + .42 * funnel)
                + pigment * veins * (.18 + rim * .45);
        depthColor = mix(depthColor,peak,clamp(veins * rim * .70 + sparks * .14,0.0,.85));
        return vec4(depthColor, .96);
    }
#endif
    vec3 body = mix(ink,pigment,field * (.34 + role * .39));
    vec3 rgb = mix(body,peak,clamp(veins * (.28 + role * .53) + sparks * .12,0.0,.93));
    // Dark portions stay dark; luminous channels are independently selected.
    rgb = mix(rgb, surfaceColor.rgb, smoothstep(.78,.99,role) * (.32 + veins * .38));
#ifdef DIVINE_WEAPON
    alpha = 1.0;
#else
    alpha *= .72 + .28 * max(field,veins);
#endif
    return vec4(rgb,alpha);
}
#endif

#ifdef VANILLA_WATER
vec4 waterSprite(sampler2D sprite, float ticksPerFrame) {
    ivec2 sheet = textureSize(sprite, 0);
    int size = sheet.x;
    int frames = max(1, sheet.y / size);
    int frame = int(mod(floor(GameTime * 24000.0 / ticksPerFrame + .01), float(frames)));
    ivec2 pixel = ivec2(fract(surfaceUV) * float(size));
    return texelFetch(sprite, pixel + ivec2(0, frame * size), 0);
}
#endif

#ifdef ROSE_FLAME
// Hybrid aura: four UV domains share one depth-tested, nonadditive pipeline.
// 0: connected upright flame artwork; 2: horizontal pressure field;
// 4: volumetric ribbons; 6: subtle model-attached rim accents.
float roseHash(vec2 p) {
    return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);
}
float roseNoise(vec2 p) {
    vec2 i=floor(p),f=fract(p);
    f=f*f*(3.0-2.0*f);
    return mix(mix(roseHash(i),roseHash(i+vec2(1,0)),f.x),
               mix(roseHash(i+vec2(0,1)),roseHash(i+vec2(1,1)),f.x),f.y);
}
float roseTurbulence(vec2 p) {
    return roseNoise(p)*.55+roseNoise(p*2.13+vec2(4.1,9.2))*.30
         +roseNoise(p*4.31-vec2(1.6,3.8))*.15;
}
// Classic SSJ art: an open golden pressure rim with upward-swept, independently
// flickering pointed tongues. The UV rectangle is never itself visible.
float saiyanTongue(vec2 p, vec2 root, vec2 tip, float w, float aa) {
    vec2 axis=tip-root;
    float t=dot(p-root,axis)/max(dot(axis,axis),.0001);
    float across=abs(axis.x*(p.y-root.y)-axis.y*(p.x-root.x))/max(length(axis),.001);
    float width=w*pow(clamp(1.0-t,0.0,1.12),.86);
    return (1.0-smoothstep(max(0.0,width-aa),width+aa,across))
         *smoothstep(-.12,.06,t)*(1.0-smoothstep(.96,1.015,t));
}
vec4 saiyanSprite(vec2 uv,float mode,float clock) {
    vec2 p=vec2(uv.x*2.0-1.0,uv.y);
    vec2 travel=rayTravel(uv);
    // Two independently advected depth layers, confined to the energy itself.
    float flow=roseTurbulence(vec2(p.x*7.0,p.y*7.4-clock*1.3)+travel*.035);
    float filament=roseTurbulence(vec2(p.x*19.0,p.y*5.6-clock*2.5)+travel*.095);
    float grain=texture(Sampler1,fract(vec2(p.x*1.8,p.y*1.2-clock*.55)+travel*.13)).r;
    float hot=smoothstep(.39,.86,flow*.46+filament*.39+grain*.15);
    vec3 gold=vec3(1.0,.83,.035),lemon=vec3(1.0,.98,.23),whiteGold=vec3(1.0,1.0,.76);
    float coverage=0.0,core=0.0;
    if(mode<.5){
        // Continuous rounded body with swept, ragged flame perimeter. Use
        // one signed silhouette rather than overlapping isolated triangles.
        float y=p.y,x=abs(p.x);
        float signX=p.x<0.0?-1.0:1.0;
        float aa=max(.004,fwidth(p.x));
        float phase=y*6.0-clock*.56+signX*.31+.16*flow;
        float wave=fract(phase);
        float tooth=pow(max(0.0,1.0-abs(wave-.72)*1.38),3.2);
        float bodyWidth=mix(.33,.68,smoothstep(.025,.23,y));
        bodyWidth*=1.0-.76*smoothstep(.48,1.0,y);
        float outer=bodyWidth+(.10+.11*tooth)*sin(y*3.14159)+.045*(flow-.5);
        float crest=.97-.55*pow(x,.86)+.042*sin(p.x*29.0+clock*1.7)+.025*(filament-.5);
        float d=min(outer-x,(crest-y)*1.25);
        float body=smoothstep(-aa-.012,.065+aa,d)*smoothstep(.005,.075,y);
        float glow=smoothstep(-.115,-.025,d)*(1.0-body)*.24;
        float rim=1.0-smoothstep(.015,.24,max(0.0,d));
        float inner=smoothstep(.035,.33,d);
        coverage=max(glow,body*mix(.88,.25+.13*hot,inner));
        core=body*rim*(.36+.45*hot);
        // Directional streaks flow inside the connected mass, never as solid
        // needles. Keep broad hazy roots and a clear player silhouette.
        float channels=pow(clamp(.5+.5*sin(p.x*31.0+sin(y*8.0-clock*.8)*1.3+flow*2.5),0.0,1.0),6.0);
        core=max(core,body*channels*hot*(.30+.30*rim));
    }else if(mode<1.5){
        vec2 q=uv*2.0-1.0;
        float r=length(q),a=atan(q.y,q.x+.0001);
        float edge=.75+.038*sin(a*11.0-clock*3.1)+.028*sin(a*17.0+clock*2.4);
        coverage=(1.0-smoothstep(.045,.19,abs(r-edge)))*(.43+.37*hot);
        core=(1.0-smoothstep(.012,.067,abs(r-edge)))*.7;
    }else{
        // Genuine spatial current ribbons; suppress their front-facing body
        // coverage and fade the narrow roots and needle tips.
        float x=abs(uv.x*2.0-1.0);
        float mask=(1.0-smoothstep(.20,.99,x))*smoothstep(0.0,.09,uv.y)*(1.0-smoothstep(.92,1.0,uv.y));
        coverage=mask*(.34+.53*hot);
        core=mask*(1.0-smoothstep(.06,.38,x))*.70;
    }
    vec3 color=mix(gold,lemon,smoothstep(.15,.85,hot+core*.55));
    color=mix(color,whiteGold,pow(core*hot,2.0)*.64);
    float border=min(min(uv.x,1.0-uv.x),min(uv.y,1.0-uv.y));
    float alpha=coverage*(.79+.21*hot)*surfaceColor.a*smoothstep(.002,.015,border);
    if(alpha<.012)discard;
    return vec4(color,clamp(alpha,0.0,1.0));
}
vec4 roseSprite() {
    float profile=floor(surfaceUV.x/8.0);
    float localX=surfaceUV.x-profile*8.0;
    float mode=floor(localX/2.0);
    vec2 uv=vec2(localX-mode*2.0,surfaceUV.y);
    float clock=GameTime*1200.0;
    if(profile==1.0){vec4 result=saiyanSprite(uv,mode,clock);result.rgb*=surfaceColor.rgb;return result;}
    vec2 p=vec2(uv.x*2.0-1.0,uv.y);
    // Multiscale upward advection; silhouette and core move at different speeds.
    float n=roseTurbulence(vec2(p.x*4.2,p.y*5.4-clock*1.05));
    float detail=roseTurbulence(vec2(p.x*10.5,p.y*8.0-clock*1.8));
    float fine=texture(Sampler1,fract(vec2(p.x*1.65,p.y*1.3-clock*.38))).r;
    vec3 violet=vec3(.29,.045,.82),hotViolet=vec3(.65,.27,1.0);
    vec3 crimson=vec3(.52,.008,.11),magenta=vec3(.86,.022,.35);
    vec3 whiteRose=vec3(1.0,.79,.96);
    vec3 darkBase=vec3(.19,.004,.048),flare=vec3(1.0,.20,.53);
    if(profile==1.0 || profile==45.0) {
        darkBase=vec3(.72,.44,.025);crimson=vec3(.95,.70,.045);magenta=vec3(1.0,.87,.16);
        violet=vec3(1.0,.91,.38);hotViolet=vec3(1.0,.99,.79);whiteRose=vec3(1.0,1.0,.96);flare=vec3(1.0,.97,.48);
    } else if(profile==2.0) {
        darkBase=vec3(.025,.16,.008);crimson=vec3(.15,.49,.015);magenta=vec3(.44,.91,.045);
        violet=vec3(.28,.75,.04);hotViolet=vec3(.80,1.0,.32);whiteRose=vec3(.98,1.0,.80);flare=vec3(.73,1.0,.18);
    } else if(profile==3.0) {
        darkBase=vec3(.055,.08,.22);crimson=vec3(.14,.27,.52);magenta=vec3(.35,.62,.85);
        violet=vec3(.48,.71,.92);hotViolet=vec3(.78,.93,1.0);whiteRose=vec3(.96,1.0,1.0);flare=vec3(.70,.91,1.0);
    }
    vec3 color=vec3(0.0);
    float alpha=0.0;
    if(profile>=4.0 && profile!=45.0){
        float shape=profile-4.0;
        vec2 q=uv*2.0-1.0;
        float r=length(q),theta=atan(q.y,q.x+.0001);
        vec3 tint=surfaceColor.rgb;
        float flicker=roseTurbulence(q*5.5+vec2(clock*.23,-clock*.42));
        if(shape<.5){ // Black Flash: dark fractured rays with crimson rims.
            float rays=0.0,hot=0.0;
            for(int i=0;i<9;i++){
                float seed=float(i)*2.399963;
                vec2 dir=vec2(cos(seed),sin(seed));
                float along=dot(q,dir),across=dot(q,vec2(-dir.y,dir.x));
                float bend=.075*sin(along*25.0+seed)+.035*sin(along*56.0-seed);
                float tip=.57+.35*roseHash(vec2(float(i),3.0));
                float span=smoothstep(.04,.12,along)*(1.0-smoothstep(tip-.10,tip,along));
                float w=.065*max(.12,1.0-along/tip);
                float d=abs(across-bend);
                rays=max(rays,(1.0-smoothstep(w,w+.025,d))*span);
                hot=max(hot,(1.0-smoothstep(.008,.026,abs(d-w)))*span);
            }
            color=mix(vec3(.009,.003,.012),vec3(.96,.018,.075),hot);
            color=mix(color,vec3(1.0,.50,.53),pow(hot,6.0)*flicker*.66);
            alpha=max((1.0-smoothstep(.10,.27,r))*.90,max(rays,hot*.95));
        } else if(shape>=41.5){ // Round pressure front or dense circular sun
            if(shape<42.5){
                float contour=.82+.007*sin(theta*11.0+clock*2.0);
                float rim=1.0-smoothstep(.018,.115,abs(r-contour));
                float second=1.0-smoothstep(.014,.060,abs(r-(contour-.14)));
                color=mix(tint,vec3(1.0,.98,.87),pow(rim,4.0)*.82);
                alpha=max(rim*(.74+.26*flicker),second*.26);
            }else{
                float contour=.84+.005*sin(theta*7.0+clock*2.4);
                float edgeAA=max(.003,fwidth(r));
                float body=1.0-smoothstep(contour-edgeAA,contour+edgeAA,r);
                float interior=1.0-smoothstep(.12,.82,r);
                bool dark=tint.b>tint.r;
                float current=roseTurbulence(q*7.2+vec2(clock*.28,-clock*.54));
                color=mix(dark?vec3(.10,.018,.23):vec3(.95,.22,.025),tint,.35+.65*current);
                color=mix(color,dark?vec3(.92,.73,1.0):vec3(1.0,1.0,.76),interior*.91);
                alpha=body;
            }
        } else if(shape>=22.5){ // Dedicated elemental/spiritual animated art domains
            float longitudinal=uv.y;
            float across=abs(q.x);
            float flow=roseTurbulence(vec2(q.x*4.8,uv.y*7.4-clock*2.1));
            if(shape<23.5){ // Wind gust: layered sweeping curved pressure strokes
                float bend=r+.12*sin(theta*3.0+clock*2.1);
                float front=1.0-smoothstep(.018,.14,abs(bend-.66));
                float secondary=1.0-smoothstep(.012,.09,abs(bend-.40));
                float cut=smoothstep(.14,.72,.5+.5*sin(theta*2.0+clock*.55));
                color=mix(tint*.40,vec3(.94,1.0,1.0),flow);
                alpha=max(front,secondary*.65)*cut;
            }else if(shape<24.5){ // Lightning: bright broken central channel and unequal forks
                float z=.20*sin(uv.y*35.0+clock*7.0)+.10*sin(uv.y*79.0-clock*4.1);
                float d=abs(q.x-z);
                float core=1.0-smoothstep(.018,.095,d);
                float halo=1.0-smoothstep(.07,.30,d);
                float branch=0.0;
                for(int i=0;i<4;i++){
                    float a=.17+float(i)*.20;
                    float t=(uv.y-a)/.26;
                    float gate=smoothstep(0.0,.12,t)*(1.0-smoothstep(.8,1.0,t));
                    float side=mod(float(i),2.0)*2.0-1.0;
                    branch=max(branch,(1.0-smoothstep(.018,.075,abs(q.x-z-side*clamp(t,0.0,1.0)*.65)))*gate);
                }
                color=mix(tint*.48,vec3(.95,.99,1.0),max(core,branch*.65));
                alpha=max(core,max(halo*.64,branch*.91))*smoothstep(0.0,.03,uv.y)*(1.0-smoothstep(.95,1.0,uv.y));
            }else if(shape<25.5){ // Fire mass: irregular tongues with dense animated interior
                float contour=.70+.11*sin(theta*5.0+flow*4.0)+.06*sin(theta*11.0-clock*4.1);
                float body=1.0-smoothstep(contour-.035,contour+.09,r);
                float inner=1.0-smoothstep(.10,.62,r);
                float hot=smoothstep(.38,.80,flow);
                bool dark=tint.b>tint.r;
                color=mix(dark?vec3(.055,.008,.10):vec3(.39,.028,.005),tint,.38+.62*hot);
                color=mix(color,dark?vec3(.86,.61,1.0):vec3(1.0,.93,.55),inner*.85+pow(hot,6.0)*.12);
                alpha=body*(.81+.19*hot);
            }else if(shape<26.5){ // Blood beam: dense wine-red body, narrow pale filaments
                float edge=.70+.08*sin(uv.y*42.0-clock*5.0+flow);
                float core=1.0-smoothstep(.04,.26,abs(q.x-.14*sin(uv.y*29.0-clock*3.0)));
                color=mix(vec3(.10,.006,.034),tint,.30+.70*flow);
                color=mix(color,vec3(1.0,.67,.74),core*.83);
                alpha=(1.0-smoothstep(edge-.03,edge+.06,across))*smoothstep(0.0,.04,uv.y)*(1.0-smoothstep(.94,1.0,uv.y));
            }else if(shape<27.5){ // Compressed air: transparent curved internal bands, not a solid sphere
                float contour=1.0-smoothstep(.78,.95,r);
                float bands=1.0-smoothstep(.13,.41,abs(sin(q.y*12.0+q.x*q.x*5.0-clock*3.1+flow*1.3)));
                color=mix(tint*.43,vec3(.94,1.0,1.0),bands);
                alpha=contour*max(bands*.77,(1.0-smoothstep(.03,.13,abs(r-.76)))*.52);
            }else if(shape<28.5){ // Storm core: dark blue pressure with interior lightning
                float body=1.0-smoothstep(.77,.92,r);
                float arc=1.0-smoothstep(.035,.14,abs(sin(theta*4.0+r*12.0+flow*3.0-clock*2.9)));
                float center=1.0-smoothstep(.07,.46,r);
                color=mix(vec3(.023,.035,.15),tint,flow*.52);
                color=mix(color,vec3(.91,.98,1.0),max(arc*.84,center));
                alpha=body*(.82+.18*arc);
            }else if(shape<29.5){ // Thin spiritual bolt / arrow: controlled continuous core
                float core=1.0-smoothstep(.06,.31,across);
                float edge=1.0-smoothstep(.56,.91,across);
                color=mix(tint*.45,tint,flow);color=mix(color,vec3(.94,1.0,1.0),core);
                alpha=edge*smoothstep(0.0,.06,uv.y)*(1.0-smoothstep(.91,1.0,uv.y));
            }else if(shape<30.5){ // Compact round projectile: no star rays
                float body=1.0-smoothstep(.79,.84,r),core=1.0-smoothstep(.14,.74,r);
                color=mix(tint*.67,tint,flow);color=mix(color,vec3(1.0,.96,.97),core*.92);
                alpha=body;
            }else if(shape<31.5){ // Wind column: broad helical strokes with open air between them
                float band=abs(sin(uv.y*26.0+q.x*4.3-clock*3.4+flow*.65));
                float layer=1.0-smoothstep(.14,.53,band);
                float edge=1.0-smoothstep(.72,.99,across);
                color=mix(tint*.53,vec3(.95,1.0,1.0),layer*.84);
                alpha=edge*layer*(.63+.37*flow)*smoothstep(0.0,.035,uv.y)*(1.0-smoothstep(.94,1.0,uv.y));
            }else if(shape<32.5){ // Fire column: upward-advection flame shape
                float width=.67+.14*sin(uv.y*24.0-clock*4.0)+.13*(flow-.5);
                float body=1.0-smoothstep(width-.055,width+.09,across);
                float hot=1.0-smoothstep(.09,.60,across)*(.62+.38*flow);
                bool dark=tint.b>tint.r;
                color=mix(dark?vec3(.045,.008,.075):vec3(.36,.026,.006),tint,.42+.58*flow);
                color=mix(color,dark?vec3(.90,.72,1.0):vec3(1.0,.94,.61),hot*.88);
                alpha=body*smoothstep(0.0,.04,uv.y)*(1.0-smoothstep(.91,1.0,uv.y));
            }else if(shape<33.5){ // Actual planar shock front, open center
                float wave=.79+.045*sin(theta*13.0+clock*3.8)+.025*sin(theta*29.0-clock*3.0);
                float edge=1.0-smoothstep(.015,.11,abs(r-wave));
                color=mix(tint,vec3(1.0,.97,1.0),pow(edge,4.0)*.75);
                alpha=edge*(.54+.46*flow);
            }else if(shape<34.5){ // Steam: broken soft pressure clouds with translucent interior
                float contour=.73+.13*sin(theta*5.0+flow*4.0);
                float body=1.0-smoothstep(contour-.16,contour+.13,r);
                color=mix(tint*.65,vec3(.98,1.0,1.0),flow);
                alpha=body*smoothstep(.15,.78,flow)*.79;
            }else if(shape<36.5){ // Blue attraction and Red repulsion: opposite animated flow
                bool blue=shape<35.5;
                float direction=blue?1.0:-1.0;
                float body=1.0-smoothstep(.72,.85,r);
                float twist=theta*4.0+direction*r*12.0+clock*direction*4.5;
                float channel=pow(.5+.5*sin(twist+flow*2.1),5.0);
                float core=1.0-smoothstep(.12,.58,r);
                float ring=1.0-smoothstep(.025,.12,abs(r-.67));
                color=mix(blue?vec3(.014,.045,.25):vec3(.30,.005,.028),tint,flow*.64+channel*.36);
                color=mix(color,vec3(.97,.98,1.0),core*.91+ring*channel*.07);
                alpha=max(body*(.84+.16*channel),ring*.70);
            }else if(shape<37.5){ // Longitudinal speed strokes: no solid ribbon
                float lanes=pow(.5+.5*sin(q.x*25.0+flow*2.0),10.0);
                float lengthMask=smoothstep(.0,.09,uv.y)*(1.0-smoothstep(.78,1.0,uv.y));
                color=mix(tint*.36,vec3(.95,1.0,1.0),lanes);
                alpha=lanes*lengthMask*(1.0-smoothstep(.7,.98,across))*(.42+.58*flow);
            }else if(shape<38.5){ // Healing: gentle interwoven upward currents
                float path=abs(q.x-.32*sin(uv.y*12.0-clock*2.0));
                float curl=1.0-smoothstep(.02,.13,path);
                float other=1.0-smoothstep(.02,.14,abs(q.x+.32*sin(uv.y*12.0-clock*2.0)));
                float mask=1.0-smoothstep(.72,.95,r);
                color=mix(tint*.62,vec3(.93,1.0,.97),max(curl,other));
                alpha=mask*max(curl,other)*(.48+.52*flow);
            }else if(shape<39.5){ // Expanding explosion front: transparent interior
                float contour=.82+.045*sin(theta*17.0+clock*1.5);
                float rim=1.0-smoothstep(.025,.15,abs(r-contour));
                float arcs=pow(.5+.5*sin(theta*9.0+flow*2.0),3.0);
                color=mix(tint*.55,vec3(1.0,.98,.83),rim*(.65+.35*arcs));
                alpha=rim*(.56+.44*flow);
            }else{ // Dark Getsuga: opaque ink body and disciplined luminous rim
                float edge=.79+.065*sin(uv.y*38.0-clock*3.8);
                float silhouette=(1.0-smoothstep(edge-.035,edge+.035,across))*pow(max(0.0,sin(uv.y*3.14159265)),.32);
                float rim=1.0-smoothstep(.035,.14,abs(across-edge+.08));
                color=mix(vec3(.008,.006,.016),tint,clamp(rim*.96+flow*.09,0.0,1.0));
                color=mix(color,vec3(.98,.97,1.0),pow(rim,7.0)*.30);
                alpha=silhouette;
            }
        } else if(shape>=16.5){ // Artwork-first melee and heavy impact profiles
            // Each authored silhouette is a short burst, not a sustained aura.
            bool cursed=shape>=17.5&&shape<18.5;
            bool divergent=shape<17.5;
            bool hamon=shape>=18.5&&shape<19.5;
            bool spirit=shape>=19.5&&shape<20.5;
            bool gold=shape>=20.5&&shape<21.5;
            float rays=0.0,edges=0.0;
            int count=divergent?7:cursed?5:hamon?7:spirit?11:gold?14:9;
            for(int i=0;i<14;i++){
                if(i>=count)break;
                float k=float(i),seed=k*2.399963;
                float a=seed+(cursed?.24:.11)*sin(k*4.1);
                if(divergent||cursed)a=(k-float(count-1)*.5)*.57+.22*sin(k*3.7);
                vec2 dir=vec2(cos(a),sin(a));
                float along=dot(q,dir),across=dot(q,vec2(-dir.y,dir.x));
                float reach=.53+.39*roseHash(vec2(k,shape));
                if(divergent||cursed)reach*=.74+.26*cos(a);
                float u=clamp(along/reach,0.0,1.0);
                float bend=(cursed?.13:.075)*sin(u*6.1+seed)*u
                           +(cursed?.052:.024)*sin(u*17.0+clock*3.0+seed);
                float width=(cursed?.22:divergent?.16:hamon?.055:.083)*pow(max(0.0,1.0-u),.75);
                float span=smoothstep(.04,.18,along)*(1.0-smoothstep(.90,1.0,u));
                float d=abs(across-bend);
                rays=max(rays,(1.0-smoothstep(width*.75,width+.019,d))*span);
                edges=max(edges,(1.0-smoothstep(.012,.035,abs(d-width*.72)))*span);
            }
            float lobe=.34+.07*sin(theta*7.0)+.045*(flicker-.5);
            float mass=1.0-smoothstep(lobe-.04,lobe+.065,r);
            float arcR=hamon?.61:spirit?.78:gold?.72:.66;
            float arc=(1.0-smoothstep(.018,.064,abs(r-arcR-.05*sin(theta*5.0+clock*.8))))
                     *smoothstep(.20,.72,.5+.5*sin(theta*(hamon?3.0:5.0)+1.1));
            float streak=smoothstep(.38,.86,flicker);
            if(divergent||cursed){
                // Dense near-black pressure core; bright blue for delayed
                // divergence, crimson for immediate cursed reinforcement.
                vec3 dark=cursed?vec3(.028,.004,.011):vec3(.009,.021,.055);
                color=mix(dark,tint,clamp(edges*.88+arc*.68+streak*.18,0.0,1.0));
                color=mix(color,cursed?vec3(1.0,.48,.58):vec3(.75,.92,1.0),
                          pow(edges,5.0)*.66+pow(arc,5.0)*.32);
                float sweep=1.0-smoothstep(.06,.20,abs(length(vec2(q.x*.86,q.y*1.25))-.57-.08*sin(theta*3.0)));
                float wake=sweep*smoothstep(-.72,.55,q.x)*smoothstep(.19,.76,streak);
                color=mix(color,tint,wake*.68);
                alpha=max(mass*.82,max(rays,max(wake*.68,arc*.34)));
                alpha*=.78+.22*streak;
            }else{
                // Hamon: gold arcs; spiritual impact: pale cyan pressure;
                // Bankai: incandescent gold fragments; explosive touch:
                // compact magenta/orange blast rather than a plain ring.
                vec3 dark=hamon?vec3(.30,.13,.009):spirit?vec3(.025,.18,.24):
                          gold?vec3(.34,.105,.008):vec3(.26,.018,.085);
                float center=1.0-smoothstep(.05,.31,r);
                color=mix(dark,tint,.32+.68*streak);
                color=mix(color,vec3(1.0,.96,.83),clamp(center*.83+pow(edges,4.0)*.71+arc*.64,0.0,1.0));
                alpha=max(mass*(hamon?.58:.88),max(rays*.90,arc*.87));
            }
        } else if(shape>15.5){ // Kamehameha: compact, round, concentrated energy
            float radius=.82;
            float contour=radius+.010*sin(theta*5.0+clock*3.5)+.007*sin(theta*11.0-clock*4.8);
            float aa=max(fwidth(r),.003);
            float silhouette=1.0-smoothstep(contour-aa,contour+aa,r);
            float inner=1.0-smoothstep(.25,.76,r);
            // Moving internal currents stay inside the circular boundary.
            float current=roseTurbulence(q*5.0+vec2(clock*.50,-clock*.82));
            float flow=pow(.5+.5*sin(r*14.0+current*4.0-clock*2.2),5.0);
            vec3 blue=mix(vec3(.075,.36,.98),vec3(.32,.75,1.0),current);
            color=mix(blue,vec3(.96,.99,1.0),inner*.99);
            color=mix(color,vec3(.76,.94,1.0),flow*.30*smoothstep(.30,.65,r));
            float rim=(1.0-smoothstep(.012,.065,abs(r-.765)));
            color=mix(color,vec3(.61,.88,1.0),rim*.52);
            alpha=silhouette;
        } else if(shape<1.5 || (shape>=10.5&&shape<13.5)){ // primary charged energy artwork
            bool purple=shape>=10.5&&shape<11.5,spirit=shape>=11.5&&shape<12.5,cero=shape>=12.5;
            float turn=theta+clock*(cero?3.8:purple?2.5:1.8);
            float flow=roseTurbulence(vec2(turn*2.3,r*7.4-clock*2.3));
            float boundary=.67+.11*sin(turn*(cero?7.0:5.0))+.08*(flicker-.5);
            float silhouette=1.0-smoothstep(boundary-.045,boundary+.075,r);
            float body=1.0-smoothstep(.16,.61,r);
            float channel=pow(.5+.5*sin(turn*3.0+r*18.0+flow*3.4),4.0);
            float rays=pow(.5+.5*sin(turn*(spirit?13.0:8.0)+r*8.0),10.0)*smoothstep(.49,.67,r)*(1.0-smoothstep(.83,.98,r));
            vec3 dark=purple?vec3(.025,.002,.075):tint*.18;
            vec3 plasma=mix(dark,tint,.35+.65*flow);
            vec3 core=purple?mix(dark,tint,channel*.58):mix(tint,vec3(1.0),body*.93+channel*.07);
            color=mix(plasma,core,.42+.58*body);
            color=mix(color,vec3(1.0,.96,1.0),channel*(purple?.34:.72)*smoothstep(.12,.6,r));
            if(spirit)color=mix(color,vec3(.84,.98,1.0),body*.74);
            alpha=max(silhouette*(purple?.91:.98),rays*.80);
        } else if(shape<2.5 || shape>14.5){ // complete impact burst, branching outward fronts
            bool purple=shape>14.5;
            float jag=.69+.12*sin(theta*9.0+clock*.7)+.09*sin(theta*17.0);
            float mass=1.0-smoothstep(jag-.08,jag+.10,r);
            float front=1.0-smoothstep(.03,.15,abs(r-jag*.84));
            float splinters=pow(max(0.0,.5+.5*sin(theta*13.0+flicker*2.5)),8.0);
            float streak=splinters*smoothstep(.13,.35,r)*(1.0-smoothstep(.77,.99,r));
            float turbulence=smoothstep(.24,.78,flicker);
            vec3 base=mix(tint*.12,tint,turbulence);
            color=mix(base,vec3(1.0,.94,1.0),pow(front,4.0)*.81+pow(1.0-smoothstep(.0,.48,r),3.0)*.17);
            if(purple)color=mix(vec3(.045,.005,.12),color,.30+.70*max(front,turbulence));
            alpha=max(mass*(.62+.31*turbulence),streak*.87);
        } else if(shape<3.5){ // longitudinal beam artwork: actual core and jagged edge
            float across=abs(q.x);
            float edge=.78+.10*sin(uv.y*51.0-clock*8.2)+.09*(flicker-.5);
            float mass=1.0-smoothstep(edge-.035,edge+.10,across);
            float core=1.0-smoothstep(.22,.63,across);
            float flow=smoothstep(.29,.80,flicker);
            color=mix(tint*.30,tint,.44+.56*flow);
            color=mix(color,vec3(1.0,.98,1.0),core*.96);
            alpha=mass*(.90+.10*flow)*smoothstep(.0,.035,uv.y)*(1.0-smoothstep(.96,1.0,uv.y));
        } else if(shape<4.5){ // filled crescent blade: crisp edge and dark trailing body
            float across=abs(q.x);
            float edge=.78+.12*sin(uv.y*33.0-clock*5.2);
            float mask=(1.0-smoothstep(edge-.06,edge+.06,across))*pow(max(0.0,sin(uv.y*3.14159265)),.30);
            float flow=smoothstep(.27,.86,flicker);
            float core=1.0-smoothstep(.14,.53,across);
            color=mix(tint*.16,tint,.45+.55*flow);
            color=mix(color,vec3(1.0,.95,1.0),core*.83+pow(flow,6.0)*.12);
            alpha=mask*(.87+.13*flow);
        } else if(shape<5.5){ // rotating serrated disk, not a spherical glow
            float turn=theta-clock*4.2;
            float tooth=.85+.075*pow(abs(sin(turn*12.0)),4.0);
            float face=1.0-smoothstep(tooth-.025,tooth+.015,r);
            float spiral=.5+.5*sin(turn*5.0-r*24.0);
            float edge=smoothstep(.62,.80,r);
            color=mix(vec3(1.0,.95,.57),vec3(1.0,.46,.035),edge*.84);
            color=mix(color,vec3(1.0,1.0,.92),pow(spiral,5.0)*.68);
            alpha=face;
        } else if(shape<6.5){ // concentrated Special Beam Cannon charge
            float arms=pow(.5+.5*sin(theta*2.0+r*12.0-clock*6.0),9.0);
            float core=1.0-smoothstep(.11,.44,r);
            color=mix(vec3(.60,.13,.98),vec3(1.0,.94,.47),core);
            color=mix(color,vec3(1.0,1.0,.91),pow(core,4.0));
            alpha=max(core,arms*smoothstep(.18,.36,r)*(1.0-smoothstep(.77,.96,r)));
        } else if(shape<7.5){ // Cross Fang charging, intersecting blade light
            float d=min(abs(q.x+q.y),abs(q.x-q.y));
            float cross=1.0-smoothstep(.05,.18,d);
            float core=1.0-smoothstep(.09,.32,r);
            color=mix(tint*.23,tint,cross);color=mix(color,vec3(.94,1.0,.98),core);
            alpha=max(core,cross*(1.0-smoothstep(.64,.94,r)));
        } else if(shape<8.5){ // spatial displacement: stretched torn silhouette
            float x=abs(q.x+.14*sin(q.y*13.0-clock*5.0));
            float shards=pow(.5+.5*sin(q.y*41.0+clock*4.5+flicker*4.0),8.0);
            float mass=(1.0-smoothstep(.12,.49,x))*(1.0-smoothstep(.63,.98,abs(q.y)));
            color=mix(tint*.08,tint,shards);color=mix(color,vec3(1.0),pow(shards,6.0)*.68);
            alpha=mass*(.32+.68*shards);
        } else if(shape<9.5){ // narrow, directional Dismantle scoring art
            float d=abs(q.x+.06*sin(q.y*21.0));
            float blade=1.0-smoothstep(.045,.30,d);
            color=mix(vec3(.09,.015,.04),tint,blade);
            color=mix(color,vec3(1.0,.96,.96),pow(blade,5.0)*.88);
            alpha=(1.0-smoothstep(.10,.67,d))*pow(max(0.0,1.0-abs(q.y)),.36);
        } else if(shape<10.5){ // Hakai: fractured dark center, eroding violet perimeter
            float boundary=.61+.11*sin(theta*7.0-clock*3.0)+.09*(flicker-.5);
            float mass=1.0-smoothstep(boundary-.05,boundary+.07,r);
            float erode=smoothstep(.30,.74,flicker);
            float edge=1.0-smoothstep(.03,.19,abs(r-boundary));
            color=mix(vec3(.012,.002,.037),tint,edge*.86+erode*.12);
            color=mix(color,vec3(.92,.75,1.0),pow(edge,5.0)*erode*.65);
            alpha=max(mass*(.67+.33*erode),edge*.68);
        } else if(shape<11.5){ // reserved depth artwork fallback
            color=tint;alpha=0.0;
        } else { // Special Beam Cannon release: white-gold central ray with violet helix
            float across=abs(q.x);
            float core=1.0-smoothstep(.09,.29,across);
            float spiral=abs(q.x-.62*sin(uv.y*56.0-clock*8.0));
            float coil=1.0-smoothstep(.05,.20,spiral);
            color=mix(vec3(.67,.20,1.0),vec3(1.0,.86,.29),core);
            color=mix(color,vec3(1.0,1.0,.89),pow(core,4.0));
            alpha=max(core,coil*.95)*smoothstep(.0,.025,uv.y)*(1.0-smoothstep(.97,1.0,uv.y));
        }
        float border=min(min(uv.x,1.0-uv.x),min(uv.y,1.0-uv.y));
        alpha*=smoothstep(.004,.025,border)*surfaceColor.a;
        if(alpha<.012)discard;
        return vec4(color,clamp(alpha,0.0,1.0));
    }
    if(mode<.5) {
        float y=p.y;
        float aa=max(fwidth(p.x)*1.3,.003);
        // A connected broad flame mass, not eleven isolated stalks. The crown
        // height varies laterally and the sides have independently rising lobes.
        // Tight at the feet, fullest around the torso, then an increasingly
        // narrow flame peak. Turbulence remains but side lobes are restrained.
        float envelope=mix(.49,.84,smoothstep(.0,.36,y))
                     * (1.0-.86*smoothstep(.43,1.0,y));
        float sideWaves=(.062*sin(y*23.0-clock*4.0+sign(p.x)*2.1)
                       +.045*sin(y*43.0-clock*6.7+sign(p.x)*1.3))
                       *(1.0-.64*smoothstep(.65,1.0,y));
        float width=max(.055,envelope+sideWaves+(n-.5)*.19*(1.0-.50*y));
        float crest=.98-.42*pow(abs(p.x),.85)+.050*sin(p.x*19.0+clock*3.4)
                    +.035*sin(p.x*31.0-clock*4.6)+(detail-.5)*.09;
        if(profile==1.0 || profile==45.0){
            // Tall sharp upward tongues: irregular pointed side lobes and
            // separate peaks, instead of Rosé's single cone contour.
            float power=profile==45.0?1.0:0.0;
            float saw=pow(1.0-abs(2.0*fract(y*5.4+sign(p.x)*.27-clock*.43)-1.0),.67);
            width=.40+.26*sin(y*3.14159)+.26*saw+.09*(n-.5);
            width*=1.0-.56*smoothstep(.78,1.0,y);
            float teeth=pow(1.0-abs(2.0*fract(p.x*3.8+clock*.13)-1.0),.62);
            crest=.75+.19*teeth+.06*(detail-.5)-.13*abs(p.x)+.045*power;
        }else if(profile==2.0){
            width=min(.91,width*1.12+.10*sin(y*14.0-clock*3.6));
            crest=.93-.29*abs(p.x)+.08*sin(p.x*13.0+clock*3.0);
        }else if(profile==3.0){
            width=.58+.17*sin(y*3.14159)+.12*sin(y*12.0-clock*1.8+sign(p.x)*2.2)+(n-.5)*.16;
            width*=1.0-.63*smoothstep(.57,1.0,y);
            crest=.87-.28*abs(p.x)+.075*sin(p.x*11.0-clock*1.5);
        }
        float d=min(width-abs(p.x),crest-y);
        float silhouette=smoothstep(-aa,.050+aa,d)*smoothstep(0.0,.055,y);
        // Keep the red outer flame and intense inner violet pressure visually
        // distinct, as in the supplied Rosé reference. Center stays translucent.
        float edge=1.0-smoothstep(.035,.29,d);
        float core=smoothstep(.04,.40,d);
        float flow=smoothstep(.33,.80,n*.62+detail*.38);
        float streak=smoothstep(.57,.88,detail*.7+fine*.3);
        vec3 outer=mix(darkBase,crimson,.38+.62*flow);
        outer=mix(outer,magenta,smoothstep(.36,.88,n)*.82);
        vec3 interior=mix(violet,hotViolet,flow);
        color=mix(outer,interior,core);
        color=mix(color,flare,streak*(edge*.56+core*.22));
        color=mix(color,whiteRose,pow(streak,5.0)*(.18+.44*core));
        float bodyClear=mix(.52,1.0,smoothstep(.14,.63,abs(p.x)));
        alpha=silhouette*bodyClear*(.64+.30*flow);
        if(profile==3.0)alpha*=.53+.38*flow;
        if(profile==1.0||profile==45.0){
            float innerLight=smoothstep(.025,.34,d);
            color=mix(color,whiteRose,innerLight*(.72+.23*flow));
            alpha=silhouette*mix(.42,1.0,smoothstep(.12,.56,abs(p.x)))*(.82+.18*flow);
        }
    } else if(mode<1.5) {
        vec2 q=uv*2.0-1.0;
        float r=length(q);
        float a=atan(q.y,q.x+.0001);
        float swirl=roseTurbulence(vec2(a*1.8+r*6.0-clock*.65,r*5.4-clock*.42));
        float boundary=.78+.09*sin(a*7.0-clock*3.0)+.06*sin(a*13.0+clock*2.2);
        float field=(1.0-smoothstep(boundary-.14,boundary+.09,r))*smoothstep(.12,.48,r);
        float hot=smoothstep(.45,.82,swirl);
        color=mix(violet,magenta,smoothstep(.53,.86,r));
        color=mix(color,hotViolet,hot*.55);
        color=mix(color,whiteRose,pow(hot,5.0)*.62);
        alpha=field*(.34+.60*swirl);
    } else if(mode<2.5) {
        // Real world-space ribbons. Rounded cross-section mask and tapered ends.
        float across=abs(uv.x*2.0-1.0);
        float taper=sin(clamp(uv.y,0.0,1.0)*3.14159265);
        float mask=(1.0-smoothstep(.30,.98,across))*pow(max(0.0,taper),.65);
        float channel=smoothstep(.37,.84,detail*.67+fine*.33);
        color=mix(violet,magenta,smoothstep(.2,.94,across));
        color=mix(color,hotViolet,channel*.72);
        color=mix(color,whiteRose,pow(channel,4.0)*(1.0-across)*.82);
        alpha=mask*(.50+.46*channel);
    } else {
        // Expanded model-part surface: only moving narrow rim accents, not a
        // translucent replacement skin. Faces are otherwise fully discarded.
        float edge=min(min(uv.x,1.0-uv.x),min(uv.y,1.0-uv.y));
        float band=smoothstep(.009,.030,edge)*(1.0-smoothstep(.055,.14,edge));
        float pulse=smoothstep(.27,.83,n*.55+detail*.45);
        color=mix(violet,hotViolet,pulse);
        color=mix(color,whiteRose,pow(pulse,5.0)*.82);
        alpha=band*(.22+.55*pulse);
    }
    float border=min(min(uv.x,1.0-uv.x),min(uv.y,1.0-uv.y));
    alpha*=surfaceColor.a*smoothstep(.004,.024,border);
    if(alpha<.012)discard;
    return vec4(color*(profile<4.0?surfaceColor.rgb:vec3(1.0)),clamp(alpha,0.0,1.0));
}
#endif

#ifdef CURSED_AURA
// Procedural animated billboard artwork. No static texture frame or line mesh.
// A continuously advected multiscale noise field forms the black ink contour
// and the translucent cyan/crimson pressure inside it.
float curseAuraHash(vec2 p){
    return fract(sin(dot(p,vec2(127.1,311.7)))*43758.5453);
}
float curseAuraNoise(vec2 p){
    vec2 i=floor(p),f=fract(p);f=f*f*(3.0-2.0*f);
    return mix(mix(curseAuraHash(i),curseAuraHash(i+vec2(1,0)),f.x),
               mix(curseAuraHash(i+vec2(0,1)),curseAuraHash(i+vec2(1,1)),f.x),f.y);
}
float curseAuraField(vec2 p){
    return .57*curseAuraNoise(p)+.28*curseAuraNoise(p*2.17+vec2(3.4,9.1))
         +.15*curseAuraNoise(p*4.31-vec2(7.2,1.8));
}
vec4 cursedAuraSprite(){
    vec2 uv=surfaceUV;
    float seed=surfaceColor.b*31.0;
    float clock=GameTime*1800.0;
    bool red=surfaceColor.r>.5, scrap=surfaceColor.g>.5;
    vec2 p=vec2(uv.x*2.0-1.0,uv.y);
    float broad=curseAuraField(vec2(p.x*3.5+seed,p.y*5.4-clock*.85));
    float ragged=curseAuraField(vec2(p.x*16.0+seed,p.y*18.0-clock*1.7));
    float fine=curseAuraField(vec2(p.x*43.0-seed,p.y*41.0-clock*2.2));
    float field=texture(Sampler1,fract(vec2(p.x*1.8+seed,p.y*2.0-clock*.25))).r;
    vec2 parallax=rayTravel(uv)*.045;
    float depth=curseAuraField(vec2((p.x+parallax.x)*5.0+seed,(p.y+parallax.y)*7.0-clock*1.2));
    float silhouette;
    if(scrap){
        vec2 q=(uv-.5)*2.0;
        silhouette=1.0-length(q)*1.18+(ragged-.5)*.58+(fine-.5)*.13;
    }else{
        // Wide shoulder/torso envelope, rounded lower edge and irregular flame crest.
        float taper=pow(max(0.0,sin(3.14159265*clamp((p.y+.02)/1.05,0.0,1.0))),.40);
        float width=.77*taper*(.94+.12*sin(p.y*9.0+seed))+(broad-.5)*.34;
        float sway=(broad-.5)*.24+.06*sin(p.y*8.0-clock+seed);
        silhouette=width-abs(p.x+sway)+(ragged-.5)*.14+(fine-.5)*.055;
        silhouette=min(silhouette,min(p.y-.02,.985-p.y)*3.0);
    }
    float aa=max(.009,fwidth(silhouette)*1.2);
    float mask=smoothstep(-aa,aa,silhouette);
    float edgeWidth=scrap?.19:.065+.025*ragged;
    float ink=1.0-smoothstep(edgeWidth,edgeWidth+.025,silhouette);
    float luminousBand=smoothstep(edgeWidth*.7,edgeWidth+.055,silhouette)
                    *(1.0-smoothstep(edgeWidth+.065,edgeWidth+.23,silhouette));
    float currents=smoothstep(.30,.82,broad*.36+depth*.34+field*.30);
    vec3 pigment=red?vec3(.84,.014,.055):vec3(.025,.56,.78);
    vec3 bright=red?vec3(1.0,.14,.25):vec3(.32,.97,1.0);
    vec3 dark=red?vec3(.20,.005,.018):vec3(.006,.07,.12);
    vec3 inkColor=vec3(.005,.007,.012);
    vec3 rgb=mix(dark,pigment,.42+.58*currents);
    rgb=mix(rgb,bright,luminousBand*.90+pow(currents,4.0)*.10);
    rgb=mix(rgb,inkColor,ink*.99);
    float alpha=mask*surfaceColor.a*mix(.24+.34*currents,.94, max(ink,luminousBand*.88));
    if(scrap)alpha=mask*surfaceColor.a*mix(.78,.98,ink);
    if(alpha<.012)discard;
    return vec4(rgb,clamp(alpha,0.0,1.0));
}
#endif

void main() {
    vec2 projected = portalProjection.xy / max(portalProjection.w, 0.001) - vec2(0.5);
#ifdef VEILFX_TINT_EMISSION
    // Opted-in unlit surfaces: preserve the original texture alpha and tint.
    vec4 texel=texture(Sampler0,surfaceUV);
    vec4 color=texel*surfaceColor;
#elif defined(CURSED_AURA)
    vec4 color = cursedAuraSprite();
#elif defined(GARGANTA_TEAR)
    vec2 uv=surfaceUV,ray=rayTravel(uv);
    float clock=GameTime*85.;
    float depth=0.;
    for(int i=0;i<5;i++){float d=float(i);vec2 q=uv*(2.+d*.6)+ray*(.025+.035*d*d)+projected*.18+vec2(clock*.025,-clock*.04);depth+=texture(Sampler1,fract(q)).r*(.32-.04*d);}
    vec3 ink=vec3(.003,.002,.006)+vec3(.028,.018,.038)*smoothstep(.3,.94,depth);
    vec4 color=vec4(ink,surfaceColor.a);
#elif defined(GRAN_REY_CHARGE)
    vec2 uv=surfaceUV,ray=rayTravel(uv);
    float clock=GameTime*160.0;
    float plasma=0.0;
    for(int i=0;i<5;i++){
        float d=float(i);
        vec2 q=uv*vec2(2.5+d*.5,2.1+d*.41)+ray*(.02+.025*d*d)+projected*.1;
        q+=vec2(clock*(.19+.05*d),-clock*(.11+.04*d));
        q.x+=.19*sin(q.y*5.0+clock*.35);
        plasma+=texture(Sampler1,fract(q)).r*(.34-.035*d);
    }
    float arcs=smoothstep(.45,.79,plasma);
    float grain=texture(Sampler0,fract(uv*1.6+ray*.11+vec2(clock*.1,-clock*.08))).r;
    vec3 pigment=surfaceColor.rgb;
    float intensity=max(pigment.r,pigment.g);
    vec3 energy=mix(pigment*.68,mix(pigment,vec3(.82,1.,1.),.35),.55*arcs+.2*grain);
    energy=mix(energy,pigment,smoothstep(.8,.98,intensity)*.75);
    vec4 color=vec4(clamp(energy,0.,1.),surfaceColor.a);
#elif defined(FULLBRING_INK) || defined(FULLBRING_ROBE)
    // Separate dark ink, scarlet, emerald and gold roles. Explicit geometry supplies
    // the silhouette; five advected, view-dependent samples supply interior depth.
    vec2 uv=surfaceUV, ray=rayTravel(uv);
    float clock=GameTime*180.0;
    float field=0.0;
    for(int i=0;i<5;i++){
        float d=float(i);
        vec2 q=uv*vec2(1.9+d*.76,1.1+d*.52)+ray*(.025+d*d*.026)+projected*.12;
        q+=vec2(-clock*(.06+d*.043),clock*(.19+d*.071));
        q.x+=.13*sin(q.y*5.0+clock*.38+d*2.0);
        field+=texture(Sampler1,fract(q)).r*(.36-d*.05);
    }
    float vein=smoothstep(.49,.87,field);
    float grain=texture(Sampler0,fract(uv*1.3+ray*.11-vec2(clock*.07,clock*.14))).r;
    vec3 pigment=surfaceColor.rgb;
    float chroma=max(pigment.r,max(pigment.g,pigment.b))-min(pigment.r,min(pigment.g,pigment.b));
    float brightness=max(pigment.r,max(pigment.g,pigment.b));
    vec3 ink=vec3(.005,.004,.009)+vec3(.022,.009,.016)*(grain*.6+field*.4);
#ifdef FULLBRING_ROBE
    vec3 plane = cross(dFdx(viewPosition), dFdy(viewPosition));
    vec3 normal = plane / max(length(plane), 0.00001);
    float folded = abs(dot(normal, vec3(.35, .84, .41)));
    vec3 clothTone = (ink + pigment * .40) * (.73 + .27 * folded);
    vec3 edging = mix(pigment * .77, pigment, .36 + .32 * grain);
    vec3 colorRole = mix(clothTone, edging, smoothstep(.21, .62, brightness));
#else
    vec3 colorRole=brightness<.19?ink:mix(pigment*.46,pigment, .52+.48*vein);
    if(chroma<.11&&brightness>.65)colorRole=mix(pigment*.79,pigment,grain);
    else if(brightness>.36)colorRole=mix(colorRole,mix(pigment,vec3(1.0),.24),vein*.52);
#endif
    vec4 color=vec4(clamp(colorRole,0.0,1.0),surfaceColor.a);
#elif defined(HEIAN_CRIMSON)
    vec2 uv=surfaceUV;
    vec2 ray=rayTravel(uv);
    float clock=GameTime*240.0;
    float depth=0.0;
    for(int i=0;i<4;i++){
        float d=float(i);
        vec2 q=uv*vec2(5.0+d*2.0,1.6+d*.9)+ray*(.025+d*.05);
        q.y-=clock*(.85+d*.21);
        q.x+=.17*sin(q.y*4.0+clock*.36+d);
        depth+=texture(Sampler1,fract(q)).r*(.40-d*.075);
    }
    float vein=smoothstep(.44,.78,depth);
    float ink=smoothstep(.18,.40,depth);
    float cap=smoothstep(0.0,.06,uv.y)*(1.0-smoothstep(.94,1.0,uv.y));
    vec3 crimson=mix(vec3(.055,.002,.009),vec3(.92,.008,.058),ink);
    crimson+=vec3(.75,.055,.086)*vein;
    vec4 color=vec4(min(crimson,vec3(1.0)),surfaceColor.a*cap*(.28+.72*ink));
#elif defined(SUSANOO_CHAKRA)
    // UV domains: 0 skeletal/armor shell, 2 eye emission, 4 mantle,
    // 6 deep sockets and 8 translucent internal chakra shell.
    float role=floor(surfaceUV.x*.5);
    vec2 uv=vec2(surfaceUV.x-role*2.0,surfaceUV.y);
    vec2 ray=rayTravel(uv);
    float clock=GameTime*870.0;
    vec3 pigment=surfaceColor.rgb;
    float grain=texture(Sampler0,fract(uv*vec2(1.5,1.1)+vec2(.0,-clock*.34))).r;
    float depth=0.0;
    for(int i=0;i<4;i++){
        float d=float(i);
        vec2 q=uv*vec2(1.1+d*.32,1.0+d*.41)+ray*(.035+d*.07);
        q.x+=.13*sin(q.y*8.0-clock*.37+d*1.7);
        q.y-=clock*(.48+d*.19);
        depth+=texture(Sampler1,fract(q)).r*(.32-d*.040);
    }
    vec3 n=cross(dFdx(viewPosition),dFdy(viewPosition));
    float facing=abs(dot(n/max(length(n),1e-7),normalize(viewPosition)));
    float rim=pow(clamp(1.0-facing,0.0,1.0),2.1);
    float vein=smoothstep(.40,.83,depth);
    vec3 dark=pigment*.19;
    vec3 bright=mix(pigment,vec3(.92,.80,1.0),.34);
    vec3 rgb=mix(dark,pigment,.38+.35*grain)+bright*(.25*vein+.43*rim);
    float alpha=surfaceColor.a*(.58+.27*vein+.15*rim);
    if(role==1.0){
        // Hot, nearly white golden cores; no dark material noise over eyes.
        rgb=mix(vec3(1.0,.83,.20),vec3(1.0,1.0,.86),.88+.12*vein);
        alpha=surfaceColor.a;
    }else if(role==2.0){
        // Soft continuous flame mantle; animated ragged edge and open center.
        vec2 p=vec2(uv.x*2.0-1.0,uv.y);
        float wave=sin(p.y*27.0-clock*2.1+p.x*6.0);
        float width=(.60+.22*sin(p.y*3.14159))*(1.0-.76*smoothstep(.66,1.0,p.y));
        width+=.10*wave+.07*(grain-.5);
        float crest=.94-.42*abs(p.x)+.09*sin(p.x*19.0+clock*1.3);
        float sd=min(width-abs(p.x),crest-p.y);
        float mask=smoothstep(-.045,.10,sd)*smoothstep(.005,.06,p.y);
        float edge=1.0-smoothstep(.01,.24,sd);
        rgb=mix(pigment*.28,bright,.26+.45*vein+.22*edge);
        alpha=surfaceColor.a*mask*(.11+.30*edge+.22*vein);
    }else if(role==3.0){
        rgb=vec3(.012,.008,.024)+pigment*(.035+.045*grain);
        alpha=surfaceColor.a;
    }else if(role==4.0){
        rgb=mix(dark,bright,.22+.58*vein+.18*rim);
        alpha=surfaceColor.a*(.05+.15*vein+.20*rim);
    }else if(role==5.0){
        // Face and helmet are denser than the torso. Keep their silhouette
        // readable while still using the animated chakra material.
        rgb=mix(pigment*.25,pigment,.53+.27*grain)+bright*(.30*vein+.42*rim);
        alpha=surfaceColor.a*(.86+.09*vein+.05*rim);
    }
    if(alpha<.01)discard;
    vec4 color=vec4(clamp(rgb,vec3(0),vec3(1)),clamp(alpha,0.0,1.0));
#elif defined(ROSE_FLAME)
    vec4 color = roseSprite();
#elif defined(DIVERGENT_FIST)
    vec4 color = fistFlame(projected);
#elif defined(DIVINE_CURRENT) || defined(DIVINE_RIFT) || defined(HAKAI_DEPTH) || defined(GATE_APERTURE) || defined(DIVINE_WEAPON) || defined(BLACK_KI_BASE)
    vec4 color = divineDepth(projected);
#elif defined(MUGETSU_WAVE)
    vec2 travel = rayTravel(surfaceUV);
    float phase = GameTime * 195.0;
    vec2 flow = surfaceUV + vec2(-phase * .66, phase * .17);
    float shell = texture(Sampler0, fract(flow + travel * .045)).r;
    vec2 interior = vec2(flow.x * .71 + flow.y * .29, flow.y * 1.67 - flow.x * .16);
    float current = texture(Sampler1, fract(interior + travel * .16 + projected * .23)).r;
    float slip = texture(Sampler1, fract(vec2(-flow.y, flow.x) * 1.36 + travel * .31 - phase * .11)).g;
    float vein = smoothstep(.39, .90, current * .73 + slip * .52);
    float silverRole = smoothstep(.19, .78, surfaceColor.r);
    vec3 mantle = mix(vec3(.012, .012, .027), vec3(.107, .106, .16), (shell * .52 + vein * .29));
    vec3 silver = mix(vec3(.20, .22, .28), vec3(.87, .88, .95), vein);
    vec4 color = vec4(mix(mantle, silver, silverRole), surfaceColor.a * mix(.94, .48 + vein * .51, silverRole));
#elif defined(MUGETSU_FIRE)
    float phase = GameTime * 428.0;
    float turn = surfaceUV.x * 6.283185;
    float height = surfaceUV.y;
    vec2 view = rayTravel(surfaceUV);
    vec2 flow = vec2(cos(turn), sin(turn)) * .27 + vec2(height * .48 + sin(height * 12.0 - phase) * .16,
            -height * .78 + phase * .44);
    float mantle = texture(Sampler0, fract(flow + view * .035)).r;
    float veins = texture(Sampler1, fract(flow * vec2(1.62, 1.05) + view * .146
            + projected * .47 + vec2(phase * -.17, 0.0))).r;
    float filaments = texture(Sampler1, fract(flow * 2.12 + view * .26 - vec2(0.0, phase * .32))).g;
    float density = smoothstep(.11 + height * .16, .61 + height * .14, mantle * .74 + veins * .33);
    float spine = smoothstep(.67, .91, veins * .58 + filaments * .66) * density;
    float edge = smoothstep(.47, .86, mantle) * (1.0 - height * .54);
    // Mugetsu is flowing black fire, not luminous silver lightning.
    vec3 ink = vec3(.005, .005, .009);
    vec3 body = mix(ink, vec3(.026, .030, .048), edge * .65);
    vec3 tone = mix(body, vec3(.08, .10, .15), spine * .35);
    float breakup = 1.0 - smoothstep(.79, 1.0, height + .032 * sin(turn * 3.0 - phase));
    vec4 color = vec4(tone, surfaceColor.a * breakup * (.70 + .30*density));
#elif defined(FIRE_CURRENT) || defined(FIRE_PLUME) || defined(FUGA_FLAME)
    vec2 travel = rayTravel(surfaceUV);
    float phase = GameTime * 350.0;
    float tongues = 0.0;
    for (int i = 0; i < 3; ++i) {
        float band = float(i);
        vec2 uv = (surfaceUV + travel * (0.024 + band * 0.043))
                * vec2(1.04 + band * 0.27, 0.64 + band * 0.33);
        uv.x += (0.12 + band * 0.039) * sin(surfaceUV.y * (6.0 + band) - phase + band * 2.1);
        uv.y -= phase * (0.44 + band * 0.17);
        float field = i == 0 ? texture(Sampler0, fract(uv)).r : texture(Sampler1, fract(uv)).r;
        tongues += smoothstep(0.28, 0.85, field) * (0.57 - band * 0.12);
    }
    #if defined(FIRE_PLUME) || defined(FUGA_FLAME)
    for (int i = 0; i < 2; ++i) {
        float depth = float(i);
        vec2 uv = surfaceUV * vec2(1.45 + depth * 0.5, 1.08 + depth * 0.21)
                + travel * (0.075 + depth * 0.11) + projected * (0.31 + 0.49 * depth);
        uv.x += 0.23 * sin(surfaceUV.y * 8.0 - phase * 1.12 + depth * 3.0);
        uv.y -= phase * (0.91 + depth * 0.35);
        tongues += smoothstep(0.45, 0.91, texture(Sampler0, fract(uv)).r) * (0.4 - depth * 0.12);
    }
    #endif
    vec3 base = surfaceColor.rgb;
    bool blackFlame = base.b > base.r * 1.15;
    vec3 hot = blackFlame ? mix(base, vec3(0.72, 0.38, 1.0), 0.36)
                         : mix(base, vec3(1.0, 0.84, 0.67), 0.49);
    vec4 color = vec4(mix(base * 0.39, hot, smoothstep(0.17, 1.03, tongues)),
            surfaceColor.a * (0.45 + 0.55 * smoothstep(0.18, 0.78, tongues)));
#if defined(FIRE_PLUME) || defined(FUGA_FLAME)
    float rise = surfaceUV.y;
    float breakup = smoothstep(0.08 + rise * 0.32, 0.70, tongues);
    color.a *= (1.0 - smoothstep(0.58, 1.0, rise)) * breakup;
#endif
#ifdef FUGA_FLAME
    vec2 veinUV = vec2(surfaceUV.x * 1.18 + 0.19 * sin(rise * 11.0 - phase * 1.7), rise * 0.76 - phase * 1.06);
    float outer = texture(Sampler0, fract(veinUV + travel * 0.045)).r;
    float inner = texture(Sampler1, fract(veinUV * vec2(1.72, 1.52) + travel * 0.18 + projected * 0.31)).r;
    float vein = smoothstep(0.53, 0.84, outer * 0.69 + inner * 0.46);
    float ash = smoothstep(0.22, 0.59, outer);
    vec3 body = blackFlame ? vec3(0.022, 0.008, 0.038) : vec3(0.35, 0.033, 0.008);
    vec3 emission = blackFlame ? vec3(0.73, 0.47, 1.0) : vec3(1.0, 0.82, 0.30);
    color.rgb = mix(body, base, ash) * (0.66 + tongues * 0.31);
    color.rgb = mix(color.rgb, emission, vein * 0.94);
    color.a *= 0.38 + 0.62 * max(vein, ash);
#endif
#elif defined(MAGMA_CURRENT)
    vec3 magma = texture(Sampler0, surfaceUV).rgb;
    float heat = texture(Sampler1, surfaceUV * 0.94 + vec2(0.0, -GameTime * 19.0)).r;
    vec4 color = vec4(magma * (0.91 + 0.44 * heat) * (0.65 + 0.35 * max(surfaceColor.r, 0.4)), surfaceColor.a);
#elif defined(VANILLA_WATER)
    // White geometry uses flowing water. The Oceanic Path marks its surface for still water.
    bool still = surfaceColor.r > .99 && surfaceColor.g < .01;
    vec4 flow = still ? waterSprite(Sampler0, 2.0) : waterSprite(Sampler1, 1.0);
    // Vanilla water uses a grayscale sprite multiplied by the water tint.
    vec4 color = vec4(flow.rgb * vec3(63.0, 118.0, 228.0) / 255.0, flow.a * surfaceColor.a);
#elif defined(STEAM_VAPOR)
    vec2 ray = rayTravel(surfaceUV);
    float time = GameTime * 300.0;
    float vapor = 0.0;
    for (int layer = 0; layer < 3; ++layer) {
        float depth = float(layer);
        vec2 uv = surfaceUV * vec2(0.85 + depth * 0.5, 1.4 + depth * 0.5);
        uv += ray * (0.045 + depth * 0.083);
        uv.x -= time * (0.22 + .14 * depth);
        uv.y += sin(uv.x * 5.0 + time + depth * 2.0) * .15;
        vapor += smoothstep(.26, .81, (layer == 0 ? texture(Sampler0, fract(uv)).r : texture(Sampler1, fract(uv)).r)) * (.51 - .11 * depth);
    }
    vec4 color = vec4(mix(vec3(.81,.83,.85), vec3(1.), vapor), surfaceColor.a * (.19 + vapor * .67));
#elif defined(WIND_PRESSURE)
    vec2 ray = rayTravel(surfaceUV);
    float clock = GameTime * 430.0;
    float depth = 0.0;
    for (int i = 0; i < 3; ++i) {
        float band = float(i);
        vec2 uv = (surfaceUV + ray * (0.035 + 0.065 * band))
                * vec2(1.8 + band * 0.61, 1.0 + band * 0.37);
        uv.x -= clock * (0.42 + band * 0.21);
        uv.y += sin(uv.x * 4.0 - band * 2.1 + clock) * (0.08 + band * 0.024);
        depth += smoothstep(0.37, 0.79, texture(Sampler1, fract(uv)).r) * (0.51 - band * 0.10);
    }
    float haze = texture(Sampler0, fract(surfaceUV * vec2(1.1, 0.65) + ray * 0.03)).r;
    vec3 base = surfaceColor.rgb * (0.45 + haze * 0.22 + depth * 0.40);
    vec3 light = mix(base, vec3(0.91, 0.99, 1.0), smoothstep(0.48, 0.92, depth) * 0.45);
    vec4 color = vec4(light, surfaceColor.a * (0.18 + haze * 0.16 + depth * 0.47));
#elif defined(CLOSED_DOMAIN)
    bool floorSurface = surfaceUV.y >= 4.0;
    bool interior = surfaceUV.y >= 2.0;
    vec2 uv = vec2(surfaceUV.x, surfaceUV.y - (floorSurface ? 4.0 : interior ? 2.0 : 0.0));
    bool shrine = surfaceColor.r > surfaceColor.b;
    vec2 ray = rayTravel(uv);
    float clock = GameTime * 90.0;
    float deep = texture(Sampler0, fract(uv * vec2(3.0, 1.1) + ray * .19 + vec2(clock * .12, 0))).r;
    float mid = texture(Sampler1, fract(uv * vec2(2.0, 1.75) + ray * .085 + vec2(-clock * .33, clock * .10))).r;
    float line = texture(Sampler1, fract(uv * vec2(3.0, 2.1) + ray * .035 + vec2(clock * .62, -clock * .22))).r;
    float poleBlend = smoothstep(0.0, .06, min(uv.y, 1.0 - uv.y));
    deep = mix(.46, deep, poleBlend);
    mid = mix(.41, mid, poleBlend);
    line *= poleBlend;
    vec3 rgb;
    if (floorSurface) {
        vec2 flow = uv * vec2(19., 14.) + ray * .10;
        float drift = sin(flow.x + sin(flow.y * .82 - clock * .14) * 1.6 + clock * .22);
        float swell = sin(flow.y * .58 + flow.x * .44 - clock * .18);
        float mist = smoothstep(-.4, 1.5, drift * .66 + swell * .56);
        if (shrine) {
            rgb = vec3(.034,.002,.004) + vec3(.34,.018,.025) * mist;
            float fissure=pow(max(0.,sin(flow.x*.57+flow.y*.83+mid*5.)),24.);
            rgb += vec3(.48,.025,.032)*fissure*(.25+.75*line);
        } else {
            // Restore original blue-green floor, retaining the current opaque pass.
            rgb = vec3(.011,.047,.074) + vec3(.026,.14,.20) * mist;
        }
    } else if (interior && shrine) {
        float sky = 1.0 - smoothstep(.47, .55, uv.y);
        float storm = smoothstep(.30, .77, deep * .73 + mid * .49);
        float redVeins = smoothstep(.55, .83, line * .72 + deep * .31);
        rgb = vec3(.032,.003,.005);
        rgb += sky * (vec3(.38,.018,.046) * storm + vec3(.39,.045,.043) * redVeins * storm);
        float horizon = exp(-pow((uv.y - .57) * 5.9, 2.0));
        float mist = .25 + .75 * smoothstep(.17,.80,mid * .7 + deep * .5);
        rgb += vec3(.36,.018,.026) * horizon * mist * (1. - sky);
        rgb += vec3(.62,.026,.035) * pow(line, 6.) * horizon * (1. - sky);
    } else if (interior) {
        float longitude = fract(uv.x - .25 + .5) - .5;
        vec2 celestial = vec2(longitude * 6.28318 * cos((uv.y - .5) * 3.14159), (uv.y - .41) * 3.14159);
        float radial = length(celestial);
        float turn = atan(celestial.y, celestial.x);
        float gas = smoothstep(.29,.83, deep * .70 + mid * .40);
        float band = exp(-pow((celestial.y - .20 * sin(celestial.x * 2.1)) * 7.0, 2.0));
        rgb = vec3(.012,.016,.051) + vec3(.16,.11,.33) * gas * .32;
        rgb += vec3(.26,.48,.72) * gas * band * (.31 + line * .69);
        float sweep = .81 + .19 * sin(turn * 3.0 + clock * .67 + mid * 3.0);
        float whiteRim = exp(-pow((radial - .27) * 34.0, 2.0));
        float blueHalo = exp(-pow((radial - .31) * 12.0, 2.0));
        float goldRim = exp(-pow((radial - .36) * 46.0, 2.0));
        rgb += sweep * (vec3(.81,.93,1.0) * whiteRim + vec3(.20,.47,.78) * blueHalo * .63
                + vec3(.86,.69,.39) * goldRim * .44);
        rgb = mix(vec3(.002,.003,.009), rgb, smoothstep(.207,.226,radial));
    } else {
        vec3 base = shrine ? vec3(.035,.008,.016) : vec3(.012,.016,.043);
        vec3 current = shrine ? vec3(.28,.026,.050) : vec3(.114,.089,.32);
        vec3 rim = shrine ? vec3(.80,.12,.16) : vec3(.32,.65,.88);
        float flow = smoothstep(.32,.81,deep * .67 + mid * .43);
        float orbit = exp(-pow((uv.y - .47 - .16 * sin(uv.x * 6.28318 + clock * .24)) * 14., 2.));
        float seam = smoothstep(.68,.92,line) * (.28 + .72 * orbit);
        rgb = base + current * flow * .64 + rim * seam * .35;
    }
    vec4 color = vec4(rgb, surfaceColor.a);
#elif defined(KAGUNE_EVOLVED_DEPTH)
    // Atlas-local relief traversal: never sample adjacent tiles at grazing angles.
    vec2 atlas=vec2(4.0,2.0);
    vec2 tile=floor(clamp(surfaceUV,vec2(.0001),vec2(.9999))*atlas);
    vec2 uv=fract(surfaceUV*atlas);
    vec2 ray=clamp(rayTravel(surfaceUV*atlas),vec2(-2.0),vec2(2.0));
    vec2 offset=ray*.095;
    vec2 q=uv;
    float depth=0.;
    for(int i=0;i<10;i++){
        vec2 sampleUV=(tile+clamp(q,vec2(.035),vec2(.965)))/atlas;
        vec3 m=texture(Sampler0,sampleUV).rgb;
        float height=clamp(max(m.r,m.b)*1.35+.15,0.,1.);
        if(depth>=1.-height)break;
        q-=offset*.10;depth+=.10;
    }
    vec2 sampleUV=(tile+clamp(q,vec2(.035),vec2(.965)))/atlas;
    vec3 albedo=texture(Sampler0,sampleUV).rgb*surfaceColor.rgb;
    float relief=texture(Sampler0,(tile+clamp(q+vec2(.042,-.035),vec2(.035),vec2(.965)))/atlas).r-
                 texture(Sampler0,(tile+clamp(q-vec2(.042,-.035),vec2(.035),vec2(.965)))/atlas).r;
    vec3 normal=normalize(cross(dFdx(viewPosition),dFdy(viewPosition)));
    float shade=.60+.40*abs(dot(normal,normalize(vec3(.45,.75,.48))));
    float cavity=texture(Sampler1,fract(q*1.8+ray*.08+vec2(0.,-GameTime*42.))).r;
    vec3 pigment=albedo*clamp(shade+.72*relief-.21*depth,.43,1.22);
    pigment+=vec3(.12,.012,.033)*smoothstep(.53,.88,cavity)*smoothstep(.08,.27,albedo.r)*.35;
    vec4 color=vec4(clamp(pigment,0.,1.),1.);
#elif defined(KAGUNE_FLESH) || defined(KAGUNE_CHITIN) || defined(KAGUNE_MASK)
    // Continuous surface coordinates, with wrapped azimuth and independently moving subsurface layers.
    vec2 uv = surfaceUV;
#ifdef KAGUNE_FLESH
    // The native flesh map carries authored albedo. Imported maps retain their scalar grain controls.
    bool fiberArt = uv.y >= 128.0;
    if (fiberArt) uv.y -= 128.0;
#endif
    float emissionGain = 1.0;
#ifndef KAGUNE_MASK
    float band = floor((uv.x + .001) * .5);
    uv.x -= band * 2.0;
    emissionGain = clamp(band / 16.0, 0.0, 2.0);
#endif
    float clock = GameTime * 120.0;
    float az = uv.x * 6.2831853;
    float strain = surfaceColor.a;
    vec2 ray = rayTravel(uv);
    vec3 baseTint = surfaceColor.rgb;
    float rib = .5 + .5*cos(uv.y*6.2831853);
    vec2 reliefUV=uv;
    float depthStep=0.;
    for(int i=0;i<8;i++){
        float h=texture(Sampler0,fract(reliefUV)).r;
        if(depthStep>=1.-clamp(h*1.25+.08,0.,1.))break;
        reliefUV-=ray*.013;depthStep+=.125;
    }
    vec3 map = texture(Sampler0,fract(reliefUV)).rgb;
    float grain = map.r;
    float depthField = 0.;
    for (int i=0; i<6; i++) {
        float d=float(i);
        vec2 q=vec2(sin(az + d*.52)*.42 + cos(az)*.16,uv.y*.36-d*.19-clock*(.12+d*.035));
        q += ray*(.035+.045*d);
        depthField += smoothstep(.48,.91,texture(Sampler1,fract(q)).r)*(.40-d*.065);
    }
    float path = abs(sin(az*2.0 + .65*sin(uv.y*2.4-clock*.23) + strain*.3*cos(uv.y*5.0)));
    float channel = (1.-smoothstep(.07,.28,path))*smoothstep(.16,.62,depthField)*(.55+.45*map.g);
    float facing = .55+.45*cos(az-.7);
    vec3 pigment;
    vec3 luminous = mix(vec3(.68,.018,.073),vec3(1.,.17,.30),strain)*channel*(.32+.75*strain)*emissionGain;
#ifdef KAGUNE_CHITIN
    float crest = smoothstep(.20,.85,rib);
    pigment = baseTint*(.24+.42*crest+.28*grain)*(.70+.30*facing)*(.80+.20*map.b);
    luminous *= (1.-smoothstep(.18,.48,rib))*.95;
#elif defined(KAGUNE_MASK)
    pigment = baseTint*(.68+.22*grain+.10*facing);
    luminous = vec3(0.);
#else
    if (fiberArt) {
        vec3 tint = clamp(baseTint / vec3(.69,.19,.28), vec3(0.04), vec3(2.1));
        float fold = .74 + .25 * pow(max(0.0, cos(az * 3.0 + uv.y * .62)), 2.0);
        pigment = map * tint * fold * (.78 + .22 * facing);
        luminous *= .52 + .40 * smoothstep(.19,.68,map.r);
    } else {
        pigment = baseTint*(.43+.20*grain+.30*facing);
        pigment += baseTint*.15*pow(max(0.,cos(az*3.+uv.y*.55)),6.);
    }
#endif
    pigment*=.84+.16*(1.-depthStep);
#ifdef VEILFX_LEGACY_EMISSION
    vec4 color=vec4(luminous,1.);
#else
    vec4 color=vec4(clamp(pigment+luminous,0.,1.),1.);
#endif
#elif defined(BLOOD_CURRENT)
    vec2 ray = rayTravel(surfaceUV);
    float clock = GameTime * 430.0;
    vec2 skinUV = surfaceUV * vec2(1.13, .86);
    vec4 skin = texture(Sampler0, fract(skinUV));
    float grain = skin.r;
    float channels = 0.0;
    for (int layer = 0; layer < 3; layer++) {
        float depth = float(layer);
        vec2 uv = skinUV * vec2(1.15 + depth * .54, .72 + depth * .29);
        uv += ray * (.04 + depth * .065);
        uv.y -= clock * (.82 + depth * .32);
        uv.x += sin(uv.y * 5.0 + depth * 2.4) * .16;
        channels += smoothstep(.52, .88, texture(Sampler1, fract(uv)).r) * (.55 - .11 * depth);
    }
    bool texturedTendril = min(surfaceColor.r, min(surfaceColor.g, surfaceColor.b)) > .99;
    vec3 pigment = texturedTendril ? skin.rgb : surfaceColor.rgb;
    vec3 tissue = pigment * (.46 + .37 * grain);
    vec3 current = mix(vec3(.48, .018, .075), pigment, .53);
    vec3 emission = current * smoothstep(.27, .76, channels) * .78;
    vec4 color = vec4(min(vec3(1.0), tissue + emission),
            surfaceColor.a * (.84 + .16 * grain) * (texturedTendril ? skin.a : 1.0));
#elif defined(ENERGY_FLOW)
    vec4 color = flowingEnergy(projected);
#elif defined(RIFT_DEPTH)
    vec4 color = riftDepth(projected);
#else
    vec2 travel = rayTravel(surfaceUV);
    float depth = portalLayers(projected, travel, surfaceUV);
    vec4 surface = texture(Sampler0, surfaceUV);
#ifdef VEIL_VOID
    vec4 color = vec4(vec3(0.016, 0.012, 0.032) + vec3(0.19, 0.29, 0.60) * depth
            + vec3(0.056, 0.067, 0.12) * surface.a, 1.0);
#else
    float angleGlow = clamp(length(travel) * 0.13, 0.0, 0.22);
    vec3 tint = mix(vec3(0.30, 0.54, 0.76), vec3(0.72, 0.91, 1.0), min(1.0, depth * 0.8));
    vec4 color = vec4(tint + angleGlow, min(0.39, 0.025 + 0.42 * surface.a + 0.36 * depth + angleGlow * 0.19));
#endif
#endif
#if defined(FUGA_FLAME) || defined(HEIAN_CRIMSON) || defined(FIRE_PLUME)
    // An explicitly authored hue recolors the animated light field, while retaining the original dark body.
    // Inherited colors follow the original shader exactly.
    if(authoredShaderTint.x>=0.0){
        float luminance=max(color.r,max(color.g,color.b));
        color.rgb=mix(authoredShaderTint*luminance,vec3(luminance),smoothstep(.84,1.0,luminance)*.18);
    }
#endif
 #ifdef VEILFX_LEGACY_EMISSION
    float visibility=1.0-smoothstep(FogRenderDistanceStart,max(FogRenderDistanceStart+.001,FogRenderDistanceEnd),sphericalVertexDistance);
#if defined(ROSE_FLAME) || defined(CURSED_AURA) || defined(VEILFX_TINT_EMISSION)
    float peak=max(color.r,max(color.g,color.b));
    // Extraction is explicitly restricted to opted-in aura draw calls.
    color.rgb*=smoothstep(.38,.94,peak)*1.1;
#elif defined(FUGA_FLAME) || defined(HEIAN_CRIMSON) || defined(FIRE_PLUME)
    // Extra authored furnace bloom extracts hot currents, not the dark flame mass.
    float peak=max(color.r,max(color.g,color.b));
    color.rgb*=smoothstep(.48,.94,peak);
#endif
    if(color.a<.004||legacyEmissionMultiplier<=0.0)discard;
    fragColor=vec4(max(color.rgb,vec3(0))*visibility*VEILFX_LEGACY_STRENGTH*legacyEmissionMultiplier,color.a)*ColorModulator;
#else
    fragColor = apply_fog(color * ColorModulator, sphericalVertexDistance, cylindricalVertexDistance,
            FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
#endif
}

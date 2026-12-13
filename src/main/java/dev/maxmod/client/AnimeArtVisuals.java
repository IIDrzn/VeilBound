package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MagicNetwork;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

/** Primary anime artwork for energy effects. Legacy spatial geometry supports the art. */
final class AnimeArtVisuals {
    private static final Vec3 UP=new Vec3(0,1,0);
    private static final float FLASH=32, CHARGE=40, IMPACT=48, BEAM=56, SLASH=64,
            DISC=72, SPECIAL=80, CROSS=88, WARP=96, CUT=104, DESTRUCTION=112, PURPLE=120, SPIRIT=128, CERO_ORB=136, PIERCE=144, PURPLE_IMPACT=152, KI_CHARGE_ART=160,
            DIVERGENCE=168, CURSED_STRIKE=176, HAMON_IMPACT=184, SPIRIT_BURST=192, GOLD_IMPACT=200, TOUCH_IMPACT=208, WIND_ART=216, ELECTRIC_ART=224, FIRE_ART=232, BLOOD_ART=240,
            WIND_ORB=248, STORM_ART=256, BOLT_ART=264, PLASMA_ART=272, WIND_COLUMN=280, FIRE_COLUMN=288, WAVE_ART=296, STEAM_ART=304, ATTRACTION=312, REPULSION=320, SPEED_ART=328, HEAL_ART=336, EXPLOSION_FRONT=344, DARK_CRESCENT=352, FINAL_AURA=360, ROUND_PRESSURE=368, NOVA_SUN=376;
    private AnimeArtVisuals(){}
    private static int tint(int rgb,double a){return ((int)(255*Math.clamp(a,0,1))<<24)|(rgb&0xffffff);}
    private static double clamp(double n,double a,double b){return Math.clamp(n,a,b);}
    private static boolean supports(MagicNetwork.Effect e){
        return switch(e){
            case SAIYAN_AURA,SAIYAN_CHARGE,LEGENDARY_AURA,LEGENDARY_RISE,INSTINCT_AURA,INSTINCT_RISE,
                BLACK_FLASH_BURST,KI_CHARGE,SPIRIT_ORB,CERO_CHARGE,SPECIAL_CHARGE,
                DISK_CHARGE,HOLLOW_PURPLE_CHARGE,CROSS_CHARGE,
                KI_BEAM,SWEEP_BEAM,CERO,CERO_DOBLE,GRAN_CERO,SPECIAL_BEAM,KI_DISK,
                HAKAI_IMPACT,PROJECTILE_CONTACT,HOLLOW_PURPLE_IMPACT,DISMANTLE_IMPACT,
                CURSED_SWAP,TRANSMISSION_ECHO,GETSUGA_ARC,GOD_SPLIT,
                FINAL_EXPLOSION_CHARGE,WIND_PRESSURE_SPHERE,WIND_GUST,WIND_UPDRAFT,
                CHIDORI_THRUST,LIGHTNING_FLIGHT,RAIGO_ORB,RAIGO_FALL,RAIGO_WAVE,
                FIREBALL_SHELL,ELEMENTAL_ORB,ELEMENTAL_BURST,FUGA_IMPACT,FUGA_ARROW,
                KI_BLAST,BALA,BLOOD_BEAM,ZOLTRAAK_BOLT,QUINCY_ARROW,
                GRAVITY_TETHER,CLEAVE_CONTACT,STEAM_CLOUD,STEAM_PRESSURE,
                BLUE_ORB,REVERSAL_WAVE,PURPLE_FLIGHT,BANKAI_GOLD_SHOT,BANKAI_CRIMSON_BEAM,
                CRESCENT_FANG,CROSS_FANG,CURSED_SLASH,GETSUGA_WAVE,FINAL_EXPLOSION_WAVE,
                FLASH,SONIDO,REISHI_STEP,BRINGER_LIGHT,REVERSE_HEAL,FIST_PULSE,BADGE_PARRY,BOSS_NOVA,SUSANOO_SLAM,EARTH_BURST -> true;
            default -> false;
        };
    }
    // Scale all vertices (including originally opaque cores) in legacy energy
    // geometry. Do not alter lifecycle time, geometry extent or gameplay state.
    static float supportWeight(MagicNetwork.Effect e){
        return switch(e){
            case KI_CHARGE,SPIRIT_ORB,CERO_CHARGE,SPECIAL_CHARGE,DISK_CHARGE,KI_DISK,
                 HOLLOW_PURPLE_CHARGE,CROSS_CHARGE -> .30f;
            case GRAN_CHARGE -> 1;
            case KI_BEAM,SWEEP_BEAM,CERO,CERO_DOBLE,GRAN_CERO,SPECIAL_BEAM -> .32f;
            case HAKAI_IMPACT,PROJECTILE_CONTACT,HOLLOW_PURPLE_IMPACT,DISMANTLE_IMPACT,
                 CURSED_SWAP,TRANSMISSION_ECHO,GETSUGA_ARC,GOD_SPLIT -> .30f;
            default -> 1;
        };
    }
    static boolean adaptiveBeam(MagicNetwork.Effect e){
        return switch(e){
            case KI_BEAM,SWEEP_BEAM,CERO,CERO_DOBLE,GRAN_CERO,SPECIAL_BEAM,BLOOD_BEAM -> true;
            default -> false;
        };
    }
    static boolean adaptivePlane(MagicNetwork.Effect e){
        return e==MagicNetwork.Effect.GETSUGA_ARC||e==MagicNetwork.Effect.GOD_SPLIT
                ||e==MagicNetwork.Effect.DISK_CHARGE||e==MagicNetwork.Effect.KI_DISK;
    }
    static boolean adaptive(MagicNetwork.Effect e){return adaptiveBeam(e)||adaptivePlane(e);}
    static double beamReach(MagicNetwork.Effect e,float scale,float age){
        return switch(e){
            case CERO -> scale==-6?clamp((age+1)/5d,0,1):kiBeamReach(age);
            case CERO_DOBLE -> scale!=0?1:kiBeamReach(age);
            case GRAN_CERO -> clamp(.18+age/4d,0,1);
            case SPECIAL_BEAM -> clamp((age+1)/4d,0,1);
            case BLOOD_BEAM -> clamp(.35+age/1.6,0,1);
            default -> kiBeamReach(age);
        };
    }
    static double kiBeamReach(float age){
        return clamp(.15+age*.48,0,1);
    }
    /** Camera-relative endpoints of the visible beam. Zero degrees is along
     * either end of the axis; 90 is broadside. Both passes share this weight. */
    static float beamVolumeWeight(Vec3 start,Vec3 tip){
        Vec3 delta=tip.subtract(start);
        if(delta.lengthSqr()<1e-8)return 1;
        Vec3 midpoint=start.lerp(tip,.5);
        // A camera exactly at the midpoint or inside the axis has no stable
        // sprite basis. Use volume at that singularity.
        if(midpoint.lengthSqr()<1e-8)return 1;
        double sine=delta.normalize().cross(midpoint.normalize()).length();
        double x=clamp((sine-Math.sin(Math.toRadians(15)))/
                (Math.sin(Math.toRadians(45))-Math.sin(Math.toRadians(15))),0,1);
        return (float)(1-x*x*(3-2*x));
    }
    // The face normal is the actual world-space shape orientation. Near an
    // edge-on view, restore the mesh rather than turn the strike toward camera.
    static float planeVolumeWeight(Vec3 center,Vec3 normal){
        if(center.lengthSqr()<1e-8||normal.lengthSqr()<1e-8)return 1;
        double facing=Math.abs(normal.normalize().dot(center.normalize()));
        double x=clamp((facing-Math.sin(Math.toRadians(12)))/
                (Math.sin(Math.toRadians(42))-Math.sin(Math.toRadians(12))),0,1);
        return (float)(1-x*x*(3-2*x));
    }
    static Vec3 diskCenter(MagicNetwork.Effect e,Vec3 start,Vec3 end,float fade){
        return e==MagicNetwork.Effect.DISK_CHARGE?start:start.lerp(end,clamp((1-fade)*7,0,1));
    }
    static Vec3 slashAxis(Vec3 forward,boolean god){
        Vec3 side=UP.cross(forward).normalize();
        if(side.lengthSqr()<.1)side=new Vec3(1,0,0);
        Vec3 up=forward.cross(side).normalize();
        return side.scale(god?.82:.77).add(up.scale(god?.57:.64)).normalize();
    }
    static Vec3 slashCenter(Vec3 start,Vec3 end,float age,boolean god){
        return start.lerp(end,clamp((age+1)/(god?6d:8d),0,1));
    }
    static float supportWeight(MagicNetwork.Visual visual,Vec3 start,Vec3 end,float age,float fade){
        var e=visual.effect();
        if(e==MagicNetwork.Effect.CERO&&visual.origin().transformedPointBlank())return 1;
        if(visual.origin().transformedGran()&&(e==MagicNetwork.Effect.GRAN_CERO||e==MagicNetwork.Effect.GRAN_CHARGE))return 1;
        if(visual.origin().transformedDoble()&&(e==MagicNetwork.Effect.CERO_DOBLE||e==MagicNetwork.Effect.CERO_CHARGE))return 1;
        if(e==MagicNetwork.Effect.BALA && (visual.origin()==MagicNetwork.VisualOrigin.BALA_INCOMPLETE
                || visual.origin()==MagicNetwork.VisualOrigin.BALA_REBIRTH||visual.origin()==MagicNetwork.VisualOrigin.BALA_STORM)) return 1;
         if(adaptiveBeam(e))return beamVolumeWeight(start,start.lerp(end,beamReach(e,visual.scale(),age)));
        if(e==MagicNetwork.Effect.KI_DISK||e==MagicNetwork.Effect.DISK_CHARGE)
            return planeVolumeWeight(diskCenter(e,start,end,fade),UP);
        if(e==MagicNetwork.Effect.GETSUGA_ARC||e==MagicNetwork.Effect.GOD_SPLIT){
            boolean god=e==MagicNetwork.Effect.GOD_SPLIT;
            Vec3 forward=end.subtract(start).normalize();
            return planeVolumeWeight(slashCenter(start,end,age,god),forward.cross(slashAxis(forward,god)));
        }
        if(e==MagicNetwork.Effect.BANKAI_CRIMSON_BEAM)return visual.scale()<.5?.25f:beamVolumeWeight(start,end);
        if(e==MagicNetwork.Effect.GETSUGA_WAVE){
            var wave=waveShape(visual,start,end,age);
            return planeVolumeWeight(wave.center(),wave.forward().cross(wave.axis()));
        }
        if(e==MagicNetwork.Effect.CRESCENT_FANG){
            Vec3 dir=end.subtract(start).normalize(),right=side(dir),up=dir.cross(right).normalize();
            Vec3 axis=right.scale((1+age*.055)*visual.scale()).add(up.scale(.46*visual.scale())).normalize();
            return planeVolumeWeight(start.lerp(end,clamp((age+1)/6d,0,1)),dir.cross(axis));
        }
        if(e==MagicNetwork.Effect.ELEMENTAL_ORB&&visual.scale()>0&&visual.scale()<=1)return 1;
        if(e==MagicNetwork.Effect.ELEMENTAL_ORB&&Math.abs(visual.scale())==4)return .10f;
        if(e==MagicNetwork.Effect.WIND_UPDRAFT){
            Vec3 tip=windTip(visual,start,end);
            return beamVolumeWeight(start,tip);
        }
        if(e==MagicNetwork.Effect.HEIAN_SLASH||e==MagicNetwork.Effect.HEIAN_CLEAVE||e==MagicNetwork.Effect.HEIAN_FURNACE_CHARGE||e==MagicNetwork.Effect.HEIAN_FURNACE_SHOT||e==MagicNetwork.Effect.HEIAN_FURNACE_IMPACT)return 1;
        if(e==MagicNetwork.Effect.FUGA_IMPACT)
            return .20f+.80f*beamVolumeWeight(start,start.add(0,Math.max(.2,31*clamp(age/13d,0,1)),0));
        return switch(e){
            case FINAL_EXPLOSION_CHARGE -> .12f;
            case PURPLE_FLIGHT -> 1f;
            case KI_BLAST,BALA,FIREBALL_SHELL,ELEMENTAL_ORB,BLUE_ORB,REVERSAL_WAVE -> .12f;
            case CROSS_FANG,CURSED_SLASH,FLASH,SONIDO,REISHI_STEP,BRINGER_LIGHT,REVERSE_HEAL,FIST_PULSE,BADGE_PARRY,BANKAI_GOLD_SHOT -> .22f;
            case FINAL_EXPLOSION_WAVE,BOSS_NOVA,SUSANOO_SLAM,EARTH_BURST -> .38f;
            case WIND_PRESSURE_SPHERE,WIND_GUST,RAIGO_ORB,RAIGO_FALL,RAIGO_WAVE,ELEMENTAL_BURST,STEAM_CLOUD,STEAM_PRESSURE -> .23f;
            case ZOLTRAAK_BOLT -> 1;
            case CHIDORI_THRUST,LIGHTNING_FLIGHT,QUINCY_ARROW,GRAVITY_TETHER,FUGA_ARROW,CLEAVE_CONTACT -> .25f;
            default -> supportWeight(e);
        };
    }
    private record Wave(Vec3 center,Vec3 forward,Vec3 axis,double height,double depth,double width,int rgb,boolean dark){}
    private static Wave waveShape(MagicNetwork.Visual v,Vec3 start,Vec3 end,float age){
        float profile=v.scale();boolean full=profile>=1000;
        int band=(int)((profile-(full?1000:0))/100);
        boolean encoded=band>=1&&band<=3,dangai=encoded?band==3:profile< -8;
        boolean bankai=encoded?band==2:profile<0&&!dangai;
        double scale=clamp(encoded?profile-(full?1000:0)-band*100:dangai?-profile-8:profile< -4?-profile-4:Math.abs(profile),.5,7.5);
        Vec3 forward=end.subtract(start).normalize(),right=side(forward),up=forward.cross(right).normalize();
        double t=clamp((age+1)/(full?20d:12d),0,1);
        double growth=full?.65+.35*clamp((age+1)/4d,0,1):.83+.17*t;
        double h=2.65*scale*growth;
        Vec3 axis=full?up.scale(.97).add(right.scale(.24)).normalize():up.scale(.78).add(right.scale(.63)).normalize();
        Vec3 center=start.lerp(end,t).add(up.scale(full?h*.77:0));
        return new Wave(center,forward,axis,h,h*(full?.43:.37),h*(full?.37:.30),dangai?0xd4d9ed:bankai?0xe21d39:0x81caff,dangai||bankai);
    }
    private static Vec3 windTip(MagicNetwork.Visual v,Vec3 start,Vec3 end){
        double height=Math.max(.4,start.distanceTo(end));
        return v.scale()<0&&v.effect()!=MagicNetwork.Effect.MEGA_WIND_CHARGE?end:start.add(0,height,0);
    }
    // Shared lifecycle and scale; used by legacy material passes without
    // changing the age or feeding weighted opacity into travel calculations.
    static SpellMaterials.Surface supportSurface(SpellMaterials.Surface s,Vec3 camera){
        var v=s.effect();float w=supportWeight(v,v.start().subtract(camera),v.end().subtract(camera),s.age(),s.opacity());
        return new SpellMaterials.Surface(v,s.age(),s.opacity()*w);
    }
    static void submit(SubmitNodeCollector collector,PoseStack stack,Vec3 camera,List<SpellMaterials.Surface> all){
        var selected=all.stream().filter(s->supports(s.effect().effect())&&s.opacity()>0).toList();
        if(selected.isEmpty())return;
        SpellGeometry.submit(collector,stack,PortalMaterials.ROSE_FLAME,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);
            for(var s:selected)draw(out,camera,s);
        });
        if(dev.maxmod.client.veilfx.VeilFxBloom.legacyRequested()){
            var auras=selected.stream().filter(s->switch(s.effect().effect()){
                case SAIYAN_AURA,SAIYAN_CHARGE,LEGENDARY_AURA,INSTINCT_AURA->true;
                default->false;
            }).toList();
            if(!auras.isEmpty()&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
                SpellGeometry.submitEmission(collector,stack,PortalMaterials.auraEmission(),(pose,vertices)->{
                    var out=new SpellSurfaces.Writer(pose,vertices,0);
                    for(var s:auras)draw(out,camera,s);
                });
        }
    }
    private static void quad(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,float domain){
        out.vertex(a,color,domain,0);out.vertex(b,color,domain+1,0);out.vertex(c,color,domain+1,1);out.vertex(d,color,domain,1);
    }
    private static Vec3 side(Vec3 v){Vec3 s=UP.cross(v).normalize();return s.lengthSqr()<.001?new Vec3(1,0,0):s;}
    private static void billboard(SpellSurfaces.Writer out,Vec3 center,double radius,int color,float domain){
        Vec3 n=center.scale(-1).normalize();if(n.lengthSqr()<.001)return;
        Vec3 x=side(n).scale(radius),y=n.cross(x.normalize()).scale(radius);
        quad(out,center.subtract(x).subtract(y),center.add(x).subtract(y),center.add(x).add(y),center.subtract(x).add(y),color,domain);
    }
    private static void plane(SpellSurfaces.Writer out,Vec3 center,Vec3 x,Vec3 y,int color,float domain){
        quad(out,center.subtract(x).subtract(y),center.add(x).subtract(y),center.add(x).add(y),center.subtract(x).add(y),color,domain);
    }
    private static void beam(SpellSurfaces.Writer out,Vec3 start,Vec3 end,double width,int color,boolean cone,float domain){
        Vec3 axis=end.subtract(start).normalize();if(axis.lengthSqr()<.001)return;
        Vec3 view=start.lerp(end,.5).scale(-1).normalize(),across=axis.cross(view);
        double projected=across.length();
        if(projected<.08){
            // The observer is looking along the actual beam. A luminous cap
            // and the original volumetric core prevent edge-on disappearance.
            billboard(out,end,width*1.24,color,domain==PIERCE?SPECIAL:CHARGE);
            return;
        }
        across=across.normalize();
        // The primary continuous art follows the beam axis and its real taper.
        // Segment UVs preserve a single longitudinal texture, not separate tiles.
        for(int i=0;i<24;i++)for(int k=0;k<4;k++){
            double t=(i+(k>=2?1:0))/24d;
            boolean right=k==1||k==2;
            double cap=Math.sqrt(Math.max(.015,1-Math.pow(Math.max(0,(t-.90)/.10),2)));
            double r=cone?SpellVisuals.granRadius(width,t):width*(.42+.58*Math.min(1,t*4))*cap;
            Vec3 p=start.lerp(end,t).add(across.scale((right?1:-1)*r*1.36));
            out.vertex(p,color,domain+(right?1:0),(float)t);
        }
    }
    private static void slash(SpellSurfaces.Writer out,Vec3 center,Vec3 forward,Vec3 axis,double length,double bend,double width,int color){
        Vec3 normal=forward.cross(axis).normalize();
        // One authored surface in the true slash plane. The existing physical
        // slash takes over edge-on, not another camera-facing duplicate.
        {
            int rgba=color;
            Vec3 edgeAxis=forward;
            for(int i=0;i<32;i++)for(int k=0;k<4;k++){
                double t=(i+(k>=2?1:0))/32d,x=t*2-1;
                boolean edge=k==1||k==2;
                Vec3 p=center.add(axis.scale(x*length)).subtract(forward.scale(x*x*length*bend))
                    .add(edgeAxis.scale((edge?1:-1)*width*Math.pow(Math.max(.01,1-x*x),.65)));
                out.vertex(p,rgba,SLASH+(edge?1:0),(float)t);
            }
        }
    }
    private static void sheet(SpellSurfaces.Writer out,Vec3 start,Vec3 end,double root,double tip,int color,float domain){
        Vec3 axis=end.subtract(start).normalize(),view=start.lerp(end,.5).scale(-1).normalize();
        Vec3 across=axis.cross(view).normalize();
        if(axis.lengthSqr()<.001||across.lengthSqr()<.001)return;
        quad(out,start.subtract(across.scale(root)),start.add(across.scale(root)),
            end.add(across.scale(tip)),end.subtract(across.scale(tip)),color,domain);
    }
    record Cut(Vec3 at,Vec3 axis,Vec3 cross,double length,double width,float opacity){}
    static List<Cut> curseCuts(MagicNetwork.Visual v,Vec3 start,Vec3 end,float age,float fade){
        Vec3 dir=end.subtract(start).normalize(),right=side(dir),up=dir.cross(right).normalize();
        if(up.lengthSqr()<.001)return List.of();
        boolean cleave=v.effect()==MagicNetwork.Effect.CLEAVE_CONTACT;
        long seed=31L*v.start().hashCode()+v.end().hashCode()*131L+v.source();
        java.util.Random rng=new java.util.Random(seed);
        int variant=rng.nextInt(4),count=cleave?3+variant:1+(variant==3?2:variant%2);
        double size=Math.max(.15,Math.abs(v.scale()));
        Vec3 base=start.subtract(dir.scale(cleave?.22:.42));
        var result=new java.util.ArrayList<Cut>();
        double baseAngle=-.68+rng.nextDouble()*1.36;
        for(int i=0;i<count;i++){
            double angle=baseAngle+(cleave&&i%2==1?Math.PI*.52:0)+(rng.nextDouble()-.5)*.36;
            Vec3 axis=right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle))).normalize(),cross=dir.cross(axis).normalize();
            double offset=(i-(count-1)*.5)*size*(cleave?.27:.35);
            double len=size*(i==0?1.05:.53+rng.nextDouble()*.43);
            double width=(cleave?.085:.12)*(.75+rng.nextDouble()*.65);
            float f=fade*(float)clamp((age+1-i*.65)/1.4,0,1);
            double vertical=(rng.nextDouble()-.5)*size*.22;
            if(f>.002f)result.add(new Cut(base.add(cross.scale(offset)).add(up.scale(vertical)),axis,cross,len,width,f));
        }
        return result;
    }
    private static void straightCut(SpellSurfaces.Writer out,Vec3 center,Vec3 axis,Vec3 up,double length,double width,int color){
        plane(out,center,up.scale(width),axis.scale(length),color,CUT);
    }
    private static void draw(SpellSurfaces.Writer out,Vec3 camera,SpellMaterials.Surface s){
        var v=s.effect();Vec3 start=v.start().subtract(camera),end=v.end().subtract(camera);
        out.moveStyle(v,start);
        VeilFxNativeDraw.pass(out,v,start,end,s.age(),dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ART,()->drawArt(out,camera,s));
    }
    private static void drawArt(SpellSurfaces.Writer out,Vec3 camera,SpellMaterials.Surface s){
        var v=s.effect();Vec3 start=v.start().subtract(camera),end=v.end().subtract(camera);
        if(start.lengthSqr()>150*150&&end.lengthSqr()>150*150)return;
        float age=s.age(),fade=s.opacity(),scale=v.scale();
        double distance=start.distanceTo(end),size=Math.max(.15,Math.abs(scale));
        switch(v.effect()){
            case SAIYAN_AURA,SAIYAN_CHARGE -> {
                double strength=v.effect()==MagicNetwork.Effect.SAIYAN_AURA?1:clamp(scale,.1,2);
                RoseAuraVisuals.authoredSaiyan(out,v,start,age,Math.min(1,fade*1.8f),SpellVisuals.auraSize(v),strength);
            }
            case LEGENDARY_AURA,LEGENDARY_RISE -> {
                boolean entry=v.effect()==MagicNetwork.Effect.LEGENDARY_RISE;
                double stage=clamp(entry?.42+Math.min(1,age/75d)*1.08:.76+scale*.086,.3,4);
                RoseAuraVisuals.authoredProfile(out,v,start,age,entry?(float)Math.min(.78,.13+age*.009):Math.min(1,fade*1.8f),
                    SpellVisuals.auraSize(v),stage*1.23,stage*2.96,stage*1.18,16);
            }
            case INSTINCT_AURA,INSTINCT_RISE -> {
                boolean entry=v.effect()==MagicNetwork.Effect.INSTINCT_RISE;
                RoseAuraVisuals.authoredProfile(out,v,start,age,Math.min(.86f,fade*1.5f),entry?.58+.42*Math.min(1,age/46d):1,
                    1.00,2.70,.94,24);
            }
            case WIND_UPDRAFT -> {
                Vec3 tip=windTip(v,start,end);double r=v.effect()==MagicNetwork.Effect.MEGA_WIND_CHARGE?.6+4*size:size;
                float art=1-supportWeight(v,start,end,age,fade);
                boolean narrow=scale<0||v.effect()==MagicNetwork.Effect.WIND_UPDRAFT;
                if(art>.002f)sheet(out,start,tip,r*(narrow?.82:.20),r*1.10,tint(0xb3e9e2,fade*art),WIND_COLUMN);
            }
            case WIND_PRESSURE_SPHERE -> billboard(out,start,size*1.20,tint(0xc2f1eb,fade*.94),WIND_ORB);
            case WIND_GUST -> {
                double t=clamp((age+1)/11d,0,1);Vec3 at=start.lerp(end,t);
                billboard(out,at,Math.max(.15,size*(.26+t*.85)),tint(0xc3f5e9,fade*.86),WIND_ART);
            }
            case STEAM_CLOUD,STEAM_PRESSURE -> billboard(out,start,Math.max(.25,size)*1.16,tint(0xdcecf2,fade*.78),STEAM_ART);
            case CHIDORI_THRUST -> {
                sheet(out,start,end,size*.45,size*.27,tint(0x80acff,fade),ELECTRIC_ART);
                if(scale>1)billboard(out,end,size*.83,tint(0x83a6ff,fade),STORM_ART);
            }
            case LIGHTNING_FLIGHT -> {
                Vec3 head=start.lerp(end,Math.min(1,age)),dir=end.subtract(start).normalize();
                billboard(out,head,size*.91,tint(0x9ed5ff,fade),STORM_ART);
                sheet(out,head.subtract(dir.scale(size*4)),head,size*.44,size*.82,tint(0x729bff,fade),ELECTRIC_ART);
            }
            case RAIGO_ORB,RAIGO_FALL -> {
                Vec3 at=v.effect()==MagicNetwork.Effect.RAIGO_ORB?start:start.lerp(end,Math.pow(clamp(age/14d,0,1),1.45));
                billboard(out,at,size*1.25,tint(0x829fff,fade),STORM_ART);
            }
            case RAIGO_WAVE -> {
                double r=Math.max(.1,Math.min(size,1+age/3d));
                plane(out,start.add(0,.25,0),new Vec3(r*1.14,0,0),new Vec3(0,0,r*1.14),tint(0xa4baff,fade),WAVE_ART);
            }
            case FIREBALL_SHELL,ELEMENTAL_ORB -> {
                if(v.effect()==MagicNetwork.Effect.ELEMENTAL_ORB&&scale>0&&scale<=1)return;
                Vec3 at=v.effect()==MagicNetwork.Effect.FIREBALL_SHELL?start.lerp(end,Math.min(1,age)):start;
                double r=v.effect()==MagicNetwork.Effect.FIREBALL_SHELL?Math.max(.4,size)*.64:Math.max(.1,distance)*1.25;
                boolean nova=v.effect()==MagicNetwork.Effect.ELEMENTAL_ORB&&Math.abs(scale)==4;
                billboard(out,at,nova?Math.max(.1,distance)*1.18:r,
                    tint(scale<0?0xa15cea:scale==3?0xf14a20:0xff852d,fade),nova?NOVA_SUN:FIRE_ART);
            }
            case ELEMENTAL_BURST -> {
                double r=size*clamp((age+1)/28d,.07,1);
                billboard(out,start.add(0,r*.12,0),r*1.14,tint(scale<0?0xaa70ee:0xff782e,fade),FIRE_ART);
            }
            case FUGA_ARROW -> {
                Vec3 dir=end.subtract(start).normalize();
                sheet(out,end.subtract(dir.scale(3.7)),end,.95,.78,tint(scale<0?0xa36cf5:0xff7828,fade),FIRE_COLUMN);
                billboard(out,end,1.02,tint(scale<0?0x9a52f2:0xffac35,fade),FIRE_ART);
            }
            case FUGA_IMPACT -> {
                double rise=clamp(age/13d,0,1),r=clamp(age/37d,0,1)*size;
                float art=1-supportWeight(v,start,end,age,fade);
                if(art>.002f)sheet(out,start,start.add(0,Math.max(.2,rise*31),0),.80+r*.22,.25+r*.12,
                    tint(scale<0?0x9f5df4:0xff6520,fade*art),FIRE_COLUMN);
                if(r>.1)plane(out,start.add(0,.12,0),new Vec3(r*1.08,0,0),new Vec3(0,0,r*1.08),
                    tint(scale<0?0xa76af0:0xff9b3f,fade*.70),WAVE_ART);
            }
            case KI_BLAST,BALA -> {
                boolean bala=v.effect()==MagicNetwork.Effect.BALA;
                if(bala && (v.origin()==MagicNetwork.VisualOrigin.BALA_INCOMPLETE || v.origin()==MagicNetwork.VisualOrigin.BALA_REBIRTH||v.origin()==MagicNetwork.VisualOrigin.BALA_STORM)) break;
                double t=bala?(v.source()==-1?clamp(age/4d,0,1):clamp((1-fade)*8,0,1)):clamp(age*.23,0,1);
                double r=bala?(scale<=0?.23:scale):.24;
                billboard(out,start.lerp(end,t),r*1.21,tint(bala?0xff354c:0x59afff,fade),PLASMA_ART);
            }
            case BLOOD_BEAM -> {
                float art=1-supportWeight(v,start,end,age,fade);
                double r=.23*(.55+Math.min(1,fade*1.65)*.45);
                if(art>.002f)sheet(out,start,start.lerp(end,beamReach(v.effect(),scale,age)),r*1.26,r*.82,
                    tint(0xb91847,fade*art),BLOOD_ART);
            }
            case ZOLTRAAK_BOLT -> {
                if(scale>=0)sheet(out,start,end,.24,.19,tint(0x8adfff,fade*.32f),BOLT_ART);
            }
            case QUINCY_ARROW,GRAVITY_TETHER -> {
                boolean arrow=v.effect()==MagicNetwork.Effect.QUINCY_ARROW,gravity=v.effect()==MagicNetwork.Effect.GRAVITY_TETHER;
                Vec3 a=arrow?start.lerp(end,Math.max(0,(age-4)/11d)):start;
                Vec3 b=arrow?start.lerp(end,Math.min(1,(age+1)/4d)):end;
                double r=arrow?.13*Math.max(.4,size):gravity?.18:.12;
                sheet(out,a,b,r,r*.55,tint(gravity?0xa985ff:0x8adfff,fade),gravity?ELECTRIC_ART:BOLT_ART);
            }
            case CLEAVE_CONTACT -> {
                for(Cut cut:curseCuts(v,start,end,age,fade))straightCut(out,cut.at(),cut.axis(),cut.cross(),
                    cut.length(),cut.width(),tint(0xff8297,cut.opacity()));
            }
            case BLUE_ORB -> billboard(out,start,Math.max(.35,size)*1.27,tint(0x4aaaff,fade),ATTRACTION);
            case REVERSAL_WAVE -> {
                if(age<dev.maxmod.Spell.RED_ORB_FLIGHT){
                    double t=clamp((age-1.8)/4d,0,1);
                    Vec3 dir=end.subtract(start).normalize();
                    Vec3 at=start.lerp(end,.075).add(side(dir).scale(.20*(1-t))).lerp(end,t);
                    billboard(out,at,(.19+Math.min(age,1.8)*.11)*1.52,tint(0xff354e,fade),REPULSION);
                }else if(scale>=0){
                    billboard(out,end,(.5+(age-dev.maxmod.Spell.RED_ORB_FLIGHT)*.185)*1.12,tint(0xff4760,fade),ROUND_PRESSURE);
                }
            }
            case PURPLE_FLIGHT -> {
                Vec3 at=end;
                billboard(out,at,1.07,tint(0xa971ff,fade*.50f),PURPLE);
                sheet(out,start,at,.13,.31,tint(0x9d5dff,fade*.48f),SPEED_ART);
            }
            case BANKAI_GOLD_SHOT -> {
                Vec3 dir=end.subtract(start).normalize();
                sheet(out,end.subtract(dir.scale(3.3)),end,.39,.60,tint(0xffc65b,fade),BOLT_ART);
            }
            case BANKAI_CRIMSON_BEAM -> {
                if(scale<.5){billboard(out,start,1.42,tint(0xff536e,fade),ROUND_PRESSURE);return;}
                float art=1-supportWeight(v,start,end,age,fade);
                if(art>.002f)sheet(out,start,end,.78*scale,.59*scale,tint(0xe62d4f,fade*art),BLOOD_ART);
            }
            case CRESCENT_FANG -> {
                Vec3 dir=end.subtract(start).normalize(),right=side(dir),up=dir.cross(right).normalize();
                Vec3 extent=right.scale((1+age*.055)*scale).add(up.scale(.46*scale));
                double len=extent.length();float art=1-supportWeight(v,start,end,age,fade);
                if(art>.002f&&len>.001)slash(out,start.lerp(end,clamp((age+1)/6d,0,1)),dir,extent.normalize(),len,
                    .9*scale/len,.28*Math.abs(scale),tint(0x72efc8,fade*art));
            }
            case CROSS_FANG -> {
                Vec3 dir=end.subtract(start).normalize(),right=side(dir),up=dir.cross(right).normalize();
                double ease=1-Math.pow(1-clamp((age+1)/10d,0,1),2),r=1.65+ease*2.38;
                Vec3 at=start.lerp(end,ease);
                if(up.lengthSqr()>.001)plane(out,at,right.scale(r*1.10),up.scale(r*1.10),tint(0x83ffdc,fade),CROSS);
            }
            case CURSED_SLASH -> {
                Vec3 dir=end.subtract(start).normalize(),right=side(dir),up=dir.cross(right).normalize();
                Vec3 axis=right.add(up.scale(.54)).normalize();
                if(up.lengthSqr()>.001)straightCut(out,start.lerp(end,clamp((age+1)/5d,0,1)),axis,dir.cross(axis),
                    size*(.48+Math.min(5,age)*.055),.16,tint(0xff8297,fade));
            }
            case GETSUGA_WAVE -> {
                var wave=waveShape(v,start,end,age);
                float art=1-supportWeight(v,start,end,age,fade);
                if(art>.002f){
                    // Same encoded form, scale, travel and raised full-wave
                    // center as the volumetric fallback. Continuous curved face.
                    for(int i=0;i<48;i++)for(int k=0;k<4;k++){
                        double t=(i+(k>=2?1:0))/48d,x=t*2-1;
                        double taper=Math.pow(Math.max(.001,1-x*x),.58);
                        boolean edge=k==1||k==2;
                        Vec3 p=wave.center().add(wave.axis().scale(x*wave.height()))
                            .subtract(wave.forward().scale(wave.height()*.64*x*x+wave.depth()*taper))
                            .add(wave.forward().scale((edge?1:-1)*wave.width()*taper));
                        out.vertex(p,tint(wave.rgb(),fade*art),(wave.dark()?DARK_CRESCENT:SLASH)+(edge?1:0),(float)t);
                    }
                }
            }
            case FLASH,SONIDO,REISHI_STEP,BRINGER_LIGHT -> {
                int rgb=switch(v.effect()){
                    case SONIDO -> 0xcad1d9;case REISHI_STEP -> 0x8ce5ff;case BRINGER_LIGHT -> 0x81f8d8;
                    default -> scale<0?0xc7c2e1:0xe9f9ff;
                };
                sheet(out,start.add(0,.65,0),end.add(0,.65,0),.49,.27,tint(rgb,fade),SPEED_ART);
            }
            case REVERSE_HEAL -> {
                double p=clamp(age/(scale>1?14d:7d),0,1);
                Vec3 at=scale<0?start.add(0,.8,0):start.lerp(end,p);
                billboard(out,at,(scale<0?.76:.42)+.22*Math.sin(Math.PI*p),tint(0xbaffea,fade),HEAL_ART);
            }
            case FIST_PULSE,BADGE_PARRY -> {
                boolean badge=v.effect()==MagicNetwork.Effect.BADGE_PARRY;
                Vec3 dir=end.subtract(start).normalize();
                Vec3 at=badge?start.add(dir.scale(.78)):start;
                double r=badge?.53+age*(scale>.5?.083:.024):size*(.35+age*.11);
                billboard(out,at,r*1.24,tint(badge?0x8af3dc:0xace7ff,fade),WIND_ART);
            }
            case FINAL_EXPLOSION_CHARGE -> {
                double p=clamp(scale,0,1),body=SpellVisuals.auraSize(v);
                RoseAuraVisuals.worldProfile(out,start,age,Math.min(1,fade*1.7f),body,
                    1.13+1.22*p,3.35+4.7*p,1.35+2.2*p,FINAL_AURA);
                for(int i=0;i<3;i++){
                    double phase=(age*.074+i/3d)%1,rad=(1.5+p*3.4)*body*(.37+.75*phase);
                    plane(out,start.add(0,.08+phase*.8*p,0),new Vec3(rad*1.12,0,0),new Vec3(0,0,rad*1.12),
                        tint(0xffd46b,fade*Math.sin(Math.PI*phase)*(.35+.55*p)),ROUND_PRESSURE);
                }
            }
            case FINAL_EXPLOSION_WAVE -> {
                double r=Math.min(size,1+age/dev.maxmod.Spell.FINAL_EXPLOSION_RING_TICKS);
                float f=(float)(1-clamp((age-size*dev.maxmod.Spell.FINAL_EXPLOSION_RING_TICKS)/28d,0,1));
                if(r>.1){
                    billboard(out,start,r*1.14,tint(0xffd66c,f),ROUND_PRESSURE);
                    for(int i=0;i<3;i++){
                        double wave=Math.min(size,1+Math.max(0,age-i*7)/dev.maxmod.Spell.FINAL_EXPLOSION_RING_TICKS);
                        if(age>=i*7)plane(out,start.add(0,.12+i*.10,0),new Vec3(wave*1.12,0,0),new Vec3(0,0,wave*1.12),
                            tint(i==0?0xfff3b4:0xffbf53,f*(.87-i*.20)),ROUND_PRESSURE);
                    }
                }
                if(age<9)billboard(out,start,Math.min(r,2.7+age*.21)*1.18,tint(0xffe69b,1-age/9d),NOVA_SUN);
            }
            case BOSS_NOVA,SUSANOO_SLAM,EARTH_BURST -> {
                boolean boss=v.effect()==MagicNetwork.Effect.BOSS_NOVA,earth=v.effect()==MagicNetwork.Effect.EARTH_BURST;
                double r=boss?size*Math.min(1,.28+age/8d):earth?size*clamp((age+1)/28d,0,1):.25+clamp(age/15d,0,1)*4.6;
                int rgb=boss?(scale>0?0xffbd58:0xe74eff):earth?0xd2af87:dev.maxmod.FormColors.rgb(Math.round(scale),0xb28cf0);
                plane(out,start.add(0,.10,0),new Vec3(r*1.14,0,0),new Vec3(0,0,r*1.14),tint(rgb,fade),WAVE_ART);
            }
            case BLACK_FLASH_BURST -> billboard(out,start,.72+Math.min(age,12)*.13,
                    tint(0xff3045,fade*dev.maxmod.CurseBalance.flashIntensity()*(1-clamp(age/21d,0,1)*.60)),FLASH);
            case KI_CHARGE,SPIRIT_ORB,CERO_CHARGE,GRAN_CHARGE,SPECIAL_CHARGE,DISK_CHARGE,KI_DISK,HOLLOW_PURPLE_CHARGE,CROSS_CHARGE -> {
                if(v.effect()==MagicNetwork.Effect.GRAN_CHARGE&&v.origin().transformedGran())break;
                if(v.effect()==MagicNetwork.Effect.CERO_CHARGE&&v.origin().transformedDoble())break;
                Vec3 forward=end.subtract(start).normalize(),right=side(forward),up=forward.cross(right).normalize();
                if(v.effect()==MagicNetwork.Effect.HOLLOW_PURPLE_CHARGE){
                    // Preserve separate Blue/Red and the authored merge timing.
                    boolean direct=scale==dev.maxmod.Spell.DIRECT_PURPLE_RADIUS;
                    boolean nuke=scale>dev.maxmod.Spell.HOLLOW_PURPLE_RADIUS;
                    if(!direct&&age<dev.maxmod.Spell.RED_ORB_FLIGHT)return;
                    double p=direct?clamp(age/dev.maxmod.Spell.DIRECT_PURPLE_WINDUP,0,1):
                        clamp((age-dev.maxmod.Spell.RED_ORB_FLIGHT)/(double)((nuke?dev.maxmod.Spell.HOLLOW_NUKE_WINDUP:dev.maxmod.Spell.HOLLOW_PURPLE_WINDUP)-dev.maxmod.Spell.RED_ORB_FLIGHT),0,1);
                    double join=direct?clamp((p-.15)/.60,0,1):p; if(direct)join=join*join*(3-2*join);
                    Vec3 axis=direct?right:right.scale(Math.cos(p*Math.TAU+.55)).add(up.scale(Math.sin(p*Math.TAU+.55)));
                    double orbit=direct?1.12*(1-join)+.045:(nuke?8:4.6)*Math.pow(1-p,1.1);
                    double separate=direct?1-join:1-p*.65;
                    if(separate>.03){
                        Vec3 blue=start.add(axis.scale(orbit)),red=start.subtract(axis.scale(orbit));
                        if(direct){blue=blue.add(up.scale(.18*(1-join)));red=red.subtract(up.scale(.18*(1-join)));}
                        billboard(out,blue,.43,tint(0x489aff,fade*separate),CHARGE);
                        billboard(out,red,.43,tint(0xff3155,fade*separate),CHARGE);
                    }
                    double core=direct?.13+.74*join:.32+(nuke?4.56:2.28)*p;
                    billboard(out,start,core*1.48,tint(0xab64ff,fade*(direct?.55+.45*join:1)),PURPLE);
                    return;
                }
                if(v.effect()==MagicNetwork.Effect.DISK_CHARGE||v.effect()==MagicNetwork.Effect.KI_DISK){
                    // Keep the disk in its real horizontal plane, not a camera-facing sphere.
                    Vec3 at=diskCenter(v.effect(),start,end,fade);
                    float art=1-supportWeight(v,start,end,age,fade);
                    if(art<=.002f)return;
                    double r=Math.max(.23,scale)*1.14;
                    double lift=at.y>0?-.027:.027;
                    plane(out,at.add(0,lift,0),new Vec3(r,0,0),new Vec3(0,0,r),tint(0xffce49,fade*art),DISC);
                    return;
                }
                int rgb=switch(v.effect()){
                    case CERO_CHARGE -> scale==1?0xffa044:0xff3652;
                    case GRAN_CHARGE -> 0x59caff; case CROSS_CHARGE -> 0x84ffdb;
                    case SPECIAL_CHARGE -> 0xffdc92;default -> 0x87cdff;
                };
                double r=switch(v.effect()){
                    case SPECIAL_CHARGE -> Math.max(.16,.14+scale*.28)*1.65;
                    case CROSS_CHARGE -> Math.max(.22,.22+scale*.66)*1.20;
                    case GRAN_CHARGE -> Math.max(.13,distance)*1.70;
                    default -> Math.max(.12,distance)*1.43;
                };
                float domain=switch(v.effect()){
                    case SPIRIT_ORB -> SPIRIT;case CERO_CHARGE,GRAN_CHARGE -> CERO_ORB;
                    case SPECIAL_CHARGE -> SPECIAL;case CROSS_CHARGE -> CROSS;default -> CHARGE;
                };
                Vec3 at=v.effect()==MagicNetwork.Effect.CROSS_CHARGE?start.add(forward.scale(.85)):start;
                if(v.effect()==MagicNetwork.Effect.KI_CHARGE){
                    // Artwork stays round and sits on the near side of the small supporting core.
                    // No external rays, and no competing orbit meshes.
                    double radius=Math.max(.07,distance);
                    Vec3 toward=start.scale(-1).normalize();
                    billboard(out,start.add(toward.scale(radius*.30)),radius*1.21,
                            tint(0x489fff,fade),KI_CHARGE_ART);
                    return;
                }
                billboard(out,at,clamp(r,.16,10),tint(rgb,fade*.98),domain);
            }
            case KI_BEAM,SWEEP_BEAM,CERO,CERO_DOBLE,GRAN_CERO,SPECIAL_BEAM -> {
                boolean ki=v.effect()==MagicNetwork.Effect.KI_BEAM||v.effect()==MagicNetwork.Effect.SWEEP_BEAM;
                boolean gran=v.effect()==MagicNetwork.Effect.GRAN_CERO,dual=v.effect()==MagicNetwork.Effect.CERO_DOBLE;
                boolean special=v.effect()==MagicNetwork.Effect.SPECIAL_BEAM;
                double reach=beamReach(v.effect(),scale,age);
                double r=gran?(.35+(Math.max(.35,scale)-.35)*reach):ki?(scale>0?scale:1.12):special?.57:v.effect()==MagicNetwork.Effect.CERO&&scale==-6?.17:.58*Math.max(1,size);
                int rgb=gran?0x54c5ff:ki?0x81afff:special?0xffc24e:dual&&scale>=0?0xffa02d:0xff364f;
                Vec3 tip=start.lerp(end,reach);
                float art=1-supportWeight(v,start,end,age,fade);
                // Every migrated beam now uses the same angle-dependent
                // complementary artwork/volume weights, not a fixed overlay.
                if(art>.002f)beam(out,start,tip,r*(gran?1:Math.sqrt(fade)),tint(rgb,fade*art),gran,special?PIERCE:BEAM);
            }
            case HAKAI_IMPACT,PROJECTILE_CONTACT,HOLLOW_PURPLE_IMPACT,DISMANTLE_IMPACT,CURSED_SWAP,TRANSMISSION_ECHO -> {
                Vec3 forward=end.subtract(start).normalize(),right=side(forward),up=forward.cross(right).normalize();
                if(v.effect()==MagicNetwork.Effect.DISMANTLE_IMPACT){
                    for(Cut cut:curseCuts(v,start,end,age,fade))straightCut(out,cut.at(),cut.axis(),cut.cross(),
                        cut.length(),cut.width(),tint(0xff9da8,cut.opacity()));
                    return;
                }
                int rgb=switch(v.effect()){
                    case HAKAI_IMPACT -> 0xb46cff;case HOLLOW_PURPLE_IMPACT -> 0xab70ff;
                    case DISMANTLE_IMPACT -> 0xff8b9f;case CURSED_SWAP -> 0xab92ff;
                    case TRANSMISSION_ECHO -> 0xffedbf;default -> scale<0?0xd9edf0:0xb8a7ff;
                };
                double r=switch(v.effect()){
                    case HAKAI_IMPACT -> .66+Math.min(age/28d,1)*1.45;
                    case HOLLOW_PURPLE_IMPACT -> size*(.11+.89*(1-Math.pow(1-clamp(age/(scale<0?24d:31d),0,1),2.4)));
                    case PROJECTILE_CONTACT -> size*(.38+clamp(age/18d,0,1));
                    case CURSED_SWAP -> scale<0?.16+.88*(1-clamp(age/8d,0,1)):.16+.94*clamp(age/8d,0,1);
                    default -> .54+Math.min(age,10)*.045;
                };
                float domain=switch(v.effect()){
                    case HAKAI_IMPACT -> DESTRUCTION;case HOLLOW_PURPLE_IMPACT -> PURPLE_IMPACT;
                    case CURSED_SWAP,TRANSMISSION_ECHO -> WARP;default -> IMPACT;
                };
                billboard(out,start,clamp(r,.20,32),tint(rgb,fade*.98),domain);
            }
            case GETSUGA_ARC,GOD_SPLIT -> {
                Vec3 forward=end.subtract(start).normalize();if(forward.lengthSqr()<.001)return;
                Vec3 side=side(forward),up=forward.cross(side).normalize();
                boolean god=v.effect()==MagicNetwork.Effect.GOD_SPLIT;
                double travel=Math.min(1,(age+1)/(god?6d:8d));
                Vec3 axis=slashAxis(forward,god);
                float art=1-supportWeight(v,start,end,age,fade);
                if(art<=.002f)return;
                double power=scale==0?1:scale< -4?-scale-4:scale<= -3?-scale-2:Math.abs(scale);
                double length=god?Math.min(2.4,distance*.45)*Math.max(.8,scale):(1.14+travel*.5)*power;
                int rgb=god?0xf65fa7:scale< -4?0xd9dbea:scale<0?0xf24468:0x83cbff;
                slash(out,slashCenter(start,end,age,god),forward,axis,length,god?.92:1.42,
                    god?length*.23:.32*Math.max(.5,power),tint(rgb,fade*art));
            }
            default -> {}
        }
    }
}

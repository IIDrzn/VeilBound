package dev.maxmod;

import java.util.List;
import java.util.Locale;
import java.util.Random;

/** Pure deterministic regional schedule. Uses game time, never wall clock or chunk loads. */
public final class WeatherCycle {
    private WeatherCycle(){}
    public static final int REGION=1024;
    public static final long WINDOW=72000, FORMATION=1200, PEAK=4800, DISSIPATION=1200, DURATION=FORMATION+PEAK+DISSIPATION;
    public enum Phase { CLEAR, FORMATION, PEAK, DISSIPATION }
    public enum Kind {
        BLOOD_MOON("Blood Moon",0x982b43,0xd67883,"overworld"),
        SPIRITUAL_STORM("Spiritual Storm",0x78b5d9,0xc6efff,"overworld","namek","verdantis"),
        CURSED_ECLIPSE("Cursed Eclipse",0x694080,0xb49bd4,"overworld"),
        SPATIAL_STORM("Spatial Storm",0x5369a5,0xaaa5ef,"overworld","space"),
        GLACIAL_FRONT("Glacial Front",0x7bbddd,0xebfaff,"overworld","cryonis"),
        SOLAR_FLARE("Solar Flare",0xe5762c,0xffc875,"space","pyron"),
        THUNDER_SURGE("Thunder Surge",0x697a9e,0xf7d276,"overworld","mechanos"),
        GRAVITY_STORM("Gravity Storm",0x665a89,0xc8aaf4,"space","mechanos","overworld"),
        TEMPORAL_ANOMALY("Temporal Anomaly",0x709e99,0xb6ddd0,"overworld","aetherion"),
        HOLLOW_NIGHT("Hollow Night",0x6c718c,0xe0d9cc,"overworld","hueco_mundo"),
        DIVINE_AURORA("Divine Aurora",0x9886bc,0xffe8bb,"aetherion","overworld","verdantis"),
        ASHFALL("Ashfall",0x87665b,0xe0aa83,"pyron","overworld"),
        METEOR_SHOWER("Meteor Shower",0x647587,0xf7bb89,"space","overworld"),
        VEIL_COLLAPSE("Veil Collapse",0x634974,0xe0b0e3,"overworld"),
        COSMIC_AURORA("Cosmic Aurora",0x468c94,0xace0d3,"space"),
        DIMENSIONAL_FRACTURE("Dimensional Fracture",0x6856a0,0xc6b4ff,"space");
        public final String label;public final int color,accent;
        private final List<String> dimensions;
        Kind(String label,int color,int accent,String...dimensions){this.label=label;this.color=color;this.accent=accent;this.dimensions=List.of(dimensions);}
        public String id(){return name().toLowerCase(Locale.ROOT);}
        public boolean supports(String dimension){return dimensions.contains(dimension);}
    }
    public record Region(int x,int z){
        public static Region at(int x,int z){return new Region(Math.floorDiv(x,REGION),Math.floorDiv(z,REGION));}
        public int centerX(){return x*REGION+REGION/2;}
        public int centerZ(){return z*REGION+REGION/2;}
        public double edge(double px,double pz){
            double d=Math.min(REGION/2.0-Math.abs(px-centerX()),REGION/2.0-Math.abs(pz-centerZ()));
            return Math.clamp(d/96.0,0,1);
        }
    }
    public record Event(Kind kind,long start,long end,Region region,boolean preview){
        public Phase phase(long now){
            if(now<start||now>=end)return Phase.CLEAR;
            long elapsed=now-start;
            return elapsed<FORMATION?Phase.FORMATION:now>=end-DISSIPATION?Phase.DISSIPATION:Phase.PEAK;
        }
        public double strength(long now){
            return switch(phase(now)){case CLEAR->0;case FORMATION->(now-start)/(double)FORMATION;case PEAK->1;case DISSIPATION->(end-now)/(double)DISSIPATION;};
        }
    }
    public static Event scheduled(long seed,String dimension,Region region,long now){
        if(now<0)return null;
        long window=Math.floorDiv(now,WINDOW);
        var rng=new Random(seed^((long)dimension.hashCode()*0x9e3779b97f4a7c15L)^((long)region.x()*341873128712L)^((long)region.z()*132897987541L)^(window*0xbf58476d1ce4e5b9L));
        // Conservative provisional frequency; one bounded event per three-day window.
        if(rng.nextInt(3)!=0)return null;
        var eligible=java.util.Arrays.stream(Kind.values()).filter(k->k.supports(dimension)).toList();
        if(eligible.isEmpty())return null;
        long start=window*WINDOW+rng.nextLong(WINDOW-DURATION+1);
        return new Event(eligible.get(rng.nextInt(eligible.size())),start,start+DURATION,region,false);
    }
    public static Event current(long seed,String dim,Region region,long now){
        Event e=scheduled(seed,dim,region,now);
        return e!=null&&e.phase(now)!=Phase.CLEAR?e:null;
    }
}

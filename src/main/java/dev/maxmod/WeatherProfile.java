package dev.maxmod;

/** Conservative, provisional exposure values; no technique power or cooldown changes. */
public record WeatherProfile(double move,double mining,double gravity,double fall,double luck,String sample,String description) {
    public static final WeatherProfile CLEAR=new WeatherProfile(0,0,0,0,0,"","Clear");
    public static WeatherProfile of(WeatherCycle.Kind kind){
        return switch(kind){
            case BLOOD_MOON->new WeatherProfile(0,0,0,0,.25,"redstone","Crimson resonance improves exploration luck");
            case SPIRITUAL_STORM->new WeatherProfile(.04,0,0,0,0,"glowstone_dust","Spectral currents aid movement");
            case CURSED_ECLIPSE->new WeatherProfile(0,-.08,0,0,0,"amethyst_shard","Cursed atmosphere slows mining");
            case SPATIAL_STORM->new WeatherProfile(.04,0,0,-.08,0,"ender_pearl","Spatial currents cushion falls");
            case GLACIAL_FRONT->new WeatherProfile(-.08,0,0,0,0,"snowball","Frost slows exposed travel");
            case SOLAR_FLARE->new WeatherProfile(0,-.08,0,0,0,"glowstone_dust","Solar activity slows mining");
            case THUNDER_SURGE->new WeatherProfile(0,.06,0,0,0,"copper_ingot","Electrical currents aid mining");
            case GRAVITY_STORM->new WeatherProfile(0,0,.10,0,0,"iron_ingot","Heavier gravity on grounded players");
            case TEMPORAL_ANOMALY->new WeatherProfile(-.04,.06,0,0,0,"redstone","Altered movement and mining pace");
            case HOLLOW_NIGHT->new WeatherProfile(0,0,0,0,.25,"bone","Hollow resonance improves exploration luck");
            case DIVINE_AURORA->new WeatherProfile(.04,0,0,-.10,.25,"amethyst_shard","Celestial currents cushion falls");
            case ASHFALL->new WeatherProfile(0,-.08,0,0,0,"charcoal","Exposed ash slows mining");
            case METEOR_SHOWER->new WeatherProfile(0,.08,0,0,0,"iron_ingot","Mineral currents aid mining");
            case VEIL_COLLAPSE->new WeatherProfile(-.05,-.05,0,0,0,"amethyst_shard","Turbulent atmosphere; Matrix remains available");
            case COSMIC_AURORA->new WeatherProfile(0,0,0,0,.35,"glowstone_dust","Cosmic currents improve exploration luck");
            case DIMENSIONAL_FRACTURE->new WeatherProfile(0,.04,0,0,.15,"quartz","Dimensional residue aids mining");
        };
    }
}

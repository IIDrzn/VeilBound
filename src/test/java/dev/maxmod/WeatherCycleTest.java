package dev.maxmod;

public final class WeatherCycleTest {
    public static void main(String[] args){
        var r=WeatherCycle.Region.at(-1,-1025);
        require(r.x()==-1&&r.z()==-2,"negative region");
        require(r.edge(r.centerX(),r.centerZ())==1&&r.edge(-1024,-2048)==0,"edge fade");
        var e=new WeatherCycle.Event(WeatherCycle.Kind.ASHFALL,100,100+WeatherCycle.DURATION,r,false);
        require(e.phase(99)==WeatherCycle.Phase.CLEAR,"before");
        require(e.phase(100)==WeatherCycle.Phase.FORMATION&&e.strength(100)==0,"formation");
        require(e.phase(100+WeatherCycle.FORMATION)==WeatherCycle.Phase.PEAK&&e.strength(100+WeatherCycle.FORMATION)==1,"peak");
        require(e.phase(e.end()-1)==WeatherCycle.Phase.DISSIPATION&&e.strength(e.end()-1)<.01,"dissipation");
        require(e.phase(e.end())==WeatherCycle.Phase.CLEAR,"end");
        int active=0;
        for(String dim:new String[]{"overworld","space","cryonis","pyron","aetherion","mechanos","verdantis","namek","hueco_mundo","kamui"}){
            for(int i=0;i<300;i++){
                long now=i*WeatherCycle.WINDOW;var a=WeatherCycle.scheduled(112L,dim,r,now);
                require(java.util.Objects.equals(a,WeatherCycle.scheduled(112L,dim,r,now+1)),"stable window");
                if(a==null)continue;active++;
                require(a.kind().supports(dim)&&a.start()>=now&&a.end()<=now+WeatherCycle.WINDOW,"valid schedule");
                require(a.equals(WeatherCycle.current(112L,dim,r,a.start()+1)),"current event");
                require(WeatherCycle.current(112L,dim,r,a.end()-1).equals(a),"last active");
            }
        }
        require(active>0,"nonempty schedule");require(WeatherCycle.scheduled(1L,"kamui",r,0)==null,"private realm excluded");
        for(var kind:WeatherCycle.Kind.values()){
            var p=WeatherProfile.of(kind);
            require(Math.abs(p.move())<=.10&&Math.abs(p.mining())<=.10&&Math.abs(p.gravity())<=.10&&Math.abs(p.fall())<=.10&&p.luck()>=0&&p.luck()<=.35,"bounded exposure");
            require(!p.sample().isBlank()&&!p.description().isBlank(),"sample profile");
        }
        // Shader material indices are persistent across the Java/GLSL boundary.
        String order="BLOOD_MOON SPIRITUAL_STORM CURSED_ECLIPSE SPATIAL_STORM GLACIAL_FRONT SOLAR_FLARE THUNDER_SURGE GRAVITY_STORM TEMPORAL_ANOMALY HOLLOW_NIGHT DIVINE_AURORA ASHFALL METEOR_SHOWER VEIL_COLLAPSE COSMIC_AURORA DIMENSIONAL_FRACTURE";
        require(String.join(" ",java.util.Arrays.stream(WeatherCycle.Kind.values()).map(Enum::name).toList()).equals(order),"stable atmospheric shader index");
        var fade=new WeatherVisualTransition();
        fade.accept(WeatherCycle.Kind.ASHFALL,1);
        require(fade.kind()==WeatherCycle.Kind.ASHFALL&&fade.interpolated(1)==0,"new event starts transparent");
        for(int i=0;i<60;i++)fade.tick();
        require(fade.interpolated(1)>.99,"formation reaches strength");
        fade.accept(WeatherCycle.Kind.DIVINE_AURORA,.8f);
        fade.tick();
        require(fade.kind()==WeatherCycle.Kind.ASHFALL&&fade.interpolated(1)<.9,"outgoing material fades");
        for(int i=0;i<50;i++){fade.accept(WeatherCycle.Kind.DIVINE_AURORA,.8f);fade.tick();}
        require(fade.kind()==WeatherCycle.Kind.DIVINE_AURORA&&fade.interpolated(1)>.7&&fade.interpolated(1)<=.8f,"repeated updates preserve transition");
        fade.accept(null,0);
        for(int i=0;i<60;i++)fade.tick();
        require(fade.kind()==null&&fade.interpolated(1)==0,"expired status clears");
        fade.accept(WeatherCycle.Kind.SOLAR_FLARE,Float.NaN);fade.tick();
        require(fade.interpolated(1)==0,"invalid strength is harmless");
        fade.reset();
        require(fade.kind()==null&&fade.interpolated(1)==0,"world change resets visuals");
        System.out.println("WeatherCycleTest passed: regional boundaries, deterministic windows, lifecycle, visual fades and dimension eligibility");
    }
    private static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);}
}

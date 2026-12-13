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
        System.out.println("WeatherCycleTest passed: regional boundaries, deterministic windows, lifecycle and dimension eligibility");
    }
    private static void require(boolean ok,String message){if(!ok)throw new AssertionError(message);}
}

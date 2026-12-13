package dev.maxmod;
public final class ShrineVisualStageTest {
    public static void main(String[] args){
        if(ShrineVisualStage.gatherScale(false,false)!=-1||ShrineVisualStage.supremeGather(-1)||!ShrineVisualStage.supremeGather(-2)||!ShrineVisualStage.openGather(-3)||ShrineVisualStage.openGather(-2))throw new AssertionError("gather variant");
        for(int ticks=5;ticks<=200;ticks++){
            if(ShrineVisualStage.gatherVisibleTicks(ticks,-2)!=Math.ceil(Math.max(1,ticks*.31)))throw new AssertionError("gather visual lifetime");
            double normal=ShrineVisualStage.formation(ticks,false),open=ShrineVisualStage.formation(ticks,true);
            if(ShrineVisualStage.openFormation(normal)||!ShrineVisualStage.openFormation(open)
                ||ShrineVisualStage.formationDuration(open)!=ticks||ShrineVisualStage.formationDuration(normal)!=ticks)
                throw new AssertionError("formation "+ticks);
        }
        for(double stage:new double[]{1,1.125,1.25,1.375,1.4375})
            if(!ShrineVisualStage.closedActive(stage))throw new AssertionError("closed "+stage);
        for(double stage:new double[]{0,2,5,40.25,-30})
            if(ShrineVisualStage.closedActive(stage))throw new AssertionError("not closed "+stage);
        if(!ShrineVisualStage.supremeOffset(6.4,0)||ShrineVisualStage.supremeOffset(3.2,0))
            throw new AssertionError("offset");
    }
}

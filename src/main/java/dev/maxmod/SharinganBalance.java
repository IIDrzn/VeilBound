package dev.maxmod;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Stage profiles preserve a single Susanoo spell identity. No new energy pool. */
final class SharinganBalance {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static final ModConfigSpec.IntValue M2 = B.defineInRange("kamuiM2Seconds",300,1,86400);
    private static final ModConfigSpec.IntValue M3 = B.defineInRange("kamuiM3Seconds",900,2,86400);
    private static final ModConfigSpec.IntValue M4 = B.defineInRange("kamuiM4Seconds",1800,3,86400);
    private static final ModConfigSpec.IntValue M5 = B.defineInRange("kamuiM5Seconds",3600,4,86400);
    private static final ModConfigSpec.DoubleValue[] DEFENSE = new ModConfigSpec.DoubleValue[5], REACH = new ModConfigSpec.DoubleValue[5], DAMAGE = new ModConfigSpec.DoubleValue[5], SPEED = new ModConfigSpec.DoubleValue[5];
    private static final ModConfigSpec.IntValue[] HEALTH = new ModConfigSpec.IntValue[4];
    private static final ModConfigSpec.IntValue NPC_INTERVAL;
    private static final ModConfigSpec.DoubleValue NPC_DAMAGE;
    static final ModConfigSpec SPEC;
    static {
        double[] defense={.25,.40,.50,.65,.80}, reach={3,5,7,9,16}, damage={1,1.5,2,2.5,4}, speed={1,1,.95,.90,.80};
        for(int i=0;i<5;i++) {
            B.push("stage"+(i+1));
            DEFENSE[i]=B.comment("Legacy generic defense key; FormBalance owns the baseline defense profile.").defineInRange("damageReduction",defense[i],0,.95);
            REACH[i]=B.defineInRange("attackReach",reach[i],1,32);
            DAMAGE[i]=B.defineInRange("attackMultiplier",damage[i],0,10);
            SPEED[i]=B.comment("Legacy generic movement key; FormBalance owns baseline mobility.").defineInRange("groundSpeedMultiplier",speed[i],.1,2);
            B.pop();
        }
        int[] health={24,85,145,220};
        for(int i=0;i<4;i++) HEALTH[i]=B.defineInRange("ninjaHealth"+i,health[i],1,2048);
        NPC_INTERVAL=B.defineInRange("ninjaCastIntervalTicks",100,20,1200);
        NPC_DAMAGE=B.defineInRange("ninjaBaseDamage",6.0,0,50);
        SPEC=B.build();
    }
    static TechniqueProgression.Milestones kamuiRanks(){
        if(!SPEC.isLoaded()) return new TechniqueProgression.Milestones(300,900,1800,3600,20);
        int a=M2.get(), b=Math.max(a+1,M3.get()), c=Math.max(b+1,M4.get());
        return new TechniqueProgression.Milestones(a,b,c,Math.max(c+1,M5.get()),20);
    }
    static double defense(int stage){return DEFENSE[Math.clamp(stage,1,5)-1].get();}
    static double reach(int stage){return REACH[Math.clamp(stage,1,5)-1].get();}
    static double damage(int stage){return DAMAGE[Math.clamp(stage,1,5)-1].get();}
    static double speed(int stage){return SPEED[Math.clamp(stage,1,5)-1].get();}
    static int health(int stage){return SPEC.isLoaded()?HEALTH[Math.clamp(stage,0,3)].get():24;}
    static int interval(){return NPC_INTERVAL.get();}
    static float npcDamage(){return NPC_DAMAGE.get().floatValue();}
    private SharinganBalance(){}
}

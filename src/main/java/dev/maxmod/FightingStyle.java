package dev.maxmod;

/** Stable persisted IDs; normal and alternate clip slots are fixed for saves/network. */
public enum FightingStyle {
    UNARMED("unarmed","Unarmed",0xff9ed8ff,3),
    CURSED_ENERGY("cursed_energy","Cursed Energy",0xffbb91ff,5),
    GHOUL("ghoul","Ghoul",0xffee607f,4),
    SWORDSMANSHIP("swordsmanship","Swordsmanship",0xffe4bc78,5);
    public final String id,label;
    public final int color;
    private final int normal;
    FightingStyle(String id,String label,int color,int normal){this.id=id;this.label=label;this.color=color;this.normal=normal;}
    public int normalSteps(){return normal;}
    public int steps(){return normal+6;}
    public int recovery(int step){return CombatClips.get(this,step).ticks();}
    public int recovery(int step,int level){return Math.max(4,(int)Math.ceil(recovery(step)*(1-CombatMastery.reduction(level))));}
    public float multiplier(int step){return CombatClips.get(this,step).damage();}
    public boolean kick(int step){return this==CURSED_ENERGY&&(step>=1&&step<=3||step==normal+1||step==normal+2);}
    public boolean sword(){return this==SWORDSMANSHIP;}
    public boolean finalStep(int step){return step==normal-1||step==normal+3||step==normal+4;}
    public static FightingStyle byId(String id){for(var style:values())if(style.id.equals(id))return style;return null;}
}

package dev.maxmod;

/** Stable style and clip IDs; route ordering and timing come from JSON. */
public enum FightingStyle {
    UNARMED("unarmed","Unarmed",0xff9ed8ff),
    CURSED_ENERGY("cursed_energy","Cursed Energy",0xffbb91ff),
    GHOUL("ghoul","Ghoul",0xffee607f),
    SWORDSMANSHIP("swordsmanship","Swordsmanship",0xffe4bc78);
    public final String id,label;
    public final int color;
    FightingStyle(String id,String label,int color){this.id=id;this.label=label;this.color=color;}
    public int normalSteps(){return CombatClips.normal(this).length;}
    public int steps(){return CombatClips.count(this);}
    public int normalAt(int i){var slots=CombatClips.normal(this);return slots[Math.clamp(i,0,slots.length-1)];}
    public int normalIndex(int step){var slots=CombatClips.normal(this);for(int i=0;i<slots.length;i++)if(slots[i]==step)return i;return -1;}
    public int route(String route){return CombatClips.route(this,route);}
    public int recovery(int step){return CombatClips.get(this,step).ticks();}
    public int recovery(int step,int level){return Math.max(4,(int)Math.ceil(recovery(step)*(1-CombatMastery.reduction(level))));}
    public float multiplier(int step){return CombatClips.get(this,step).damage();}
    public boolean kick(int step){return CombatClips.get(this,step).kick();}
    public boolean sword(){return this==SWORDSMANSHIP;}
    public boolean finalStep(int step){String route=CombatClips.get(this,step).route();return step==normalAt(normalSteps()-1)||route.equals("alternate_finisher")||route.equals("signature")||route.equals("air_finish");}
    public static FightingStyle byId(String id){for(var style:values())if(style.id.equals(id))return style;return null;}
}

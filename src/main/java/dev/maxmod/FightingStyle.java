package dev.maxmod;

/** Stable persisted IDs; acquisition/mastery can be added independently later. */
public enum FightingStyle {
    UNARMED("unarmed","Unarmed",0xff9ed8ff, new int[]{10,10,14},new float[]{1.0f,1.0f,1.25f}),
    CURSED_ENERGY("cursed_energy","Cursed Energy",0xffbb91ff,new int[]{10,10,10,11,14},new float[]{.85f,1.0f,1.05f,1.15f,1.50f}),
    GHOUL("ghoul","Ghoul",0xffee607f,new int[]{10,10,12,15},new float[]{.95f,1.05f,1.15f,1.45f});
    public final String id,label;
    public final int color;
    private final int[] recovery;
    private final float[] damage;
    FightingStyle(String id,String label,int color,int[] recovery,float[] damage){
        this.id=id;this.label=label;this.color=color;this.recovery=recovery;this.damage=damage;
    }
    public int steps(){return recovery.length;}
    public int recovery(int step){return recovery[Math.clamp(step,0,steps()-1)];}
    public float multiplier(int step){return damage[Math.clamp(step,0,steps()-1)];}
    public boolean kick(int step){return this==CURSED_ENERGY&&step>=1&&step<=3;}
    public static FightingStyle byId(String id){
        for(var style:values())if(style.id.equals(id))return style;
        return null;
    }
}

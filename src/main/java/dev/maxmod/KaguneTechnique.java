package dev.maxmod;
/** Stable form-specific variants of three existing technique IDs. */
public enum KaguneTechnique {
    SINGLE(KaguneForm.BLOOD,1,1,"Single Tendril","Tendril Spring","Piercing Lash","Sixfold Lash",1.15,0.36,3.8,6,4,"Spring with one tendril","Focused piercing strike","Six successive lashes"),
    FOUR(KaguneForm.BLOOD,3,4,"Four Tendrils","Fourfold Vault","Fourfold Convergence","Eightfold Rush",1.35,0.48,4.4,8,4,"Four-limb directional vault","Converge and launch","Eight independent strikes"),
    LARGE(KaguneForm.BLOOD,4,4,"Four Large Tendrils","Impact Vault","Subterranean Convergence","Fourfold Cataclysm",1.65,0.73,5.2,5,6,"Heavy vault and impact","Four pillars lift the target","Heavy slams and combined finisher"),
    FRAYED(KaguneForm.BLOOD,8,6,"Six Frayed Tendrils","Frayed Spider Step","Frayed Restraint","Frayed Storm",1.85,0.42,5.8,12,3,"Rapid multidirectional evasion","Six-limb convergence","Twelve erratic sweep pulses"),
    CENTIPEDE_I(KaguneForm.CENTIPEDE,1,1,"Centipede I","Coiled Pounce","Centipede Pierce","Triple Sweep",1.52,0.78,4.9,3,7,"Coiled tail pounce","Segmented tail thrust","Three successive sweeps"),
    CENTIPEDE_II(KaguneForm.CENTIPEDE,2,2,"Centipede II","Twin Pounce","Twin Convergence","Twin Tail Cataclysm",1.78,0.85,5.5,5,5,"Twin tail propulsion","Two tails converge and launch","Alternating tails and twin slam"),
    CENTIPEDE_III(KaguneForm.CENTIPEDE,3,6,"Centipede III","Kakuja Traversal","Kakuja Capture","Kakuja Onslaught",1.95,0.63,6,9,4,"Six-limb traversal dodge","Tendril restraint and tail convergence","Interleaved tendril and tail attacks"),
    CLAW(KaguneForm.REFINED_CLAW,1,1,"Refined Claw","Claw Propulsion","Crushing Grasp","Claw Demolition",1.7,0.65,5.3,3,7,"Directional claw propulsion","Capture, lift and release","Left sweep, right sweep and slam"),
    REFINED(KaguneForm.REFINED_TENDRIL,1,4,"Refined Tendrils","Surface Traversal","Subterranean Pierce","Kagune Forest",1.65,0.55,5.7,8,3,"Pull toward a nearby surface","Tunneling ground spike","Sequential targeted pillars"),
    MULTI(KaguneForm.DRAGON_GUARD,1,6,"Multi Sword","Blade Propulsion","Sixfold Convergence","Blade Dominion",1.8,0.38,5.8,12,3,"Six blades propel the avatar","Six blades converge","Successive ranged blade waves"),
    SWORD(KaguneForm.DRAGON_BLADE,1,1,"Sword Form","Piercing Advance","Dragon Thrust","Dragon Severance",2.15,0.16,6.4,4,8,"Rapid lateral-blade advance","Wind up and advance into thrust","Four-phase sword combination");
    public final KaguneForm shape;
    public final int stage,limbs,pulses,interval;
    public final String formName;
    public final double speed,lift,probe;
    private final String[] names,descriptions;
    KaguneTechnique(KaguneForm shape,int stage,int limbs,String formName,String vault,String impale,String barrage,
        double speed,double lift,double probe,int pulses,int interval,String vd,String id,String bd){
        this.shape=shape;this.stage=stage;this.limbs=limbs;this.formName=formName;this.speed=speed;this.lift=lift;this.probe=probe;
        this.pulses=pulses;this.interval=interval;names=new String[]{vault,impale,barrage};descriptions=new String[]{vd,id,bd};
    }
    public static KaguneTechnique of(KaguneForm shape,int stage){for(var v:values())if(v.shape==shape&&v.stage==stage)return v;return null;}
    public static int slot(Spell spell){return spell==Spell.KAGUNE_VAULT?0:spell==Spell.KAGUNE_IMPALE?1:spell==Spell.KAGUNE_BARRAGE?2:-1;}
    public String name(Spell spell){int s=slot(spell);return s<0?formName:names[s];}
    public String description(Spell spell){int s=slot(spell);return s<0?formName:descriptions[s];}
    public int duration(int slot){return slot==0?12:slot==1?24:Math.max(18,(pulses-1)*interval+12);}
    public float visualScale(Spell spell){return -100-ordinal()*3-slot(spell);}
    public float visualScale(Spell spell,boolean enhanced){return enhanced&&(this==CLAW||this==REFINED)?-200-(this==CLAW?0:3)-slot(spell):visualScale(spell);}
    public record Visual(KaguneTechnique variant,int slot,boolean enhanced){
        public Visual(KaguneTechnique v,int slot){this(v,slot,false);}
        public int duration(){return variant.duration(slot)+(enhanced&&slot==2?(variant==CLAW?3:4)*variant.interval:0);}
    }
    public static Visual visual(float scale){if(!Float.isFinite(scale)||scale!=Math.rint(scale))return null;int code=(int)(-scale)-100;
        int enhancedCode=(int)(-scale)-200;
        if(enhancedCode>=0&&enhancedCode<6)return new Visual(enhancedCode<3?CLAW:REFINED,enhancedCode%3,true);
        return code>=0&&code<values().length*3?new Visual(values()[code/3],code%3):null;}
}

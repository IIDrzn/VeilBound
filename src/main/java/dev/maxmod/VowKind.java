package dev.maxmod;

/** Keep original ordinals for saved vows and record history. */
public enum VowKind {
    SHORT_TERM("Short Term", "Selected technique: 25% shorter recovery.", "Receive 25% more damage.", true,75),
    DEDICATED_STUDY("Dedicated Study", "Selected technique: double mastery credits.", "Selected technique deals 50% less damage. Earned mastery is permanent.",true,100),
    OVERCHARGE("Overcharge","Selected technique: 30% more base damage.","50% longer recovery.",true,150),
    GLASS_CANNON("Glass Cannon","25% more technique damage.","Receive 25% more damage.",false,100),
    RAPID_CASTING("Rapid Casting","20% shorter charge time.","15% less technique damage.",false,100),
    FOCUSED_POWER("Focused Power","30% more technique damage.","40% smaller technique radius.",false,100),
    WIDESPREAD_DESTRUCTION("Widespread Destruction","50% larger technique radius.","25% less technique damage.",false,100),
    LAST_STAND("Last Stand","30% more technique damage below 30% health.","25% less healing received.",false,100),
    UNARMED_RESOLVE("Unarmed Resolve","35% more unarmed melee damage.","No weapon attack benefits.",false,100),
    SPIRITUAL_DEVOTION("Spiritual Devotion","25% longer transformation duration.","50% longer transformation recovery.",false,100),
    REVEALING_HAND("Revealing One's Hand","15% more technique damage against opponents locking onto you.","Their lock reveals your equipped techniques and recovery.",false,100),
    UNTOUCHABLE("Untouchable","One bonus dodge and 20% shorter dodge recovery.","Cannot block.",false,100),
    SINGLE_OPPORTUNITY("Single Opportunity","Selected technique: 60% more base damage.","Triple recovery.",true,300),
    HEAVENLY_RESTRICTION("Heavenly Restriction","Exclusive physical techniques and mastery.","All other techniques are inaccessible until severance.",false,100);
    public final String label, benefit, cost;
    public final boolean targeted;
    public final int slotsLost=0;
    private final int cooldownPercent;
    VowKind(String label,String benefit,String cost,boolean targeted,int cooldownPercent){this.label=label;this.benefit=benefit;this.cost=cost;this.targeted=targeted;this.cooldownPercent=cooldownPercent;}
    public static VowKind byIndex(int index){return index>=0&&index<values().length?values()[index]:null;}
    public int cooldown(int ticks){return (int)Math.min(Integer.MAX_VALUE,((long)ticks*cooldownPercent+99)/100);}
    public boolean locks(int slot){return false;}
    public boolean allows(Spell spell){
        if(spell==null||spell.creativeOnly()||spell.retired())return false;
        if(!targeted)return true;
        boolean ordinary=spell.category==Spell.Category.COMBAT;
        if(this==DEDICATED_STUDY)return ordinary;
        return ordinary&&spell.cooldown>0&&spell!=Spell.GUM_PISTOL&&spell!=Spell.GUM_GATLING&&spell!=Spell.GUM_BAZOOKA&&spell!=Spell.GUM_ROCKET;
    }
}

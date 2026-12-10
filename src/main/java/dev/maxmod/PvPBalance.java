package dev.maxmod;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Direct-hit scaling. Repeating attacks retain conservative legacy per-event limits
 * until their specific cast lifecycles have total-budget accounting. */
public final class PvPBalance {
    private PvPBalance() {}
    public static float directBudget(Spell.Tier tier) {
        return switch (tier) {
            case D -> 3;
            case C -> 4;
            case B -> 6;
            case A -> 8;
            case S -> 10;
            case SS -> 14;
            case SSS -> 18;
        };
    }
    /** A token belongs to one actual attack activation, including all its delayed impacts. */
    public static final class Cast {
        private final float budget;
        private final java.util.Map<java.util.UUID,Float> spent=new java.util.HashMap<>();
        public Cast(Spell spell){this(spell.tier);}
        public Cast(Spell.Tier tier){budget=directBudget(tier);}
        public float allow(Entity target,float amount){
            if(!(target instanceof Player))return amount;
            return Math.max(0,Math.min(amount,budget-spent.getOrDefault(target.getUUID(),0f)));
        }
        public void landed(Entity target,float amount){
            if(target instanceof Player)spent.merge(target.getUUID(),amount,Float::sum);
        }
        public boolean hit(net.minecraft.server.level.ServerLevel level,net.minecraft.world.entity.LivingEntity target,net.minecraft.world.damagesource.DamageSource source,float amount){
            float accepted=allow(target,amount);
            if(accepted<=0||!target.hurtServer(level,source,accepted))return false;
            landed(target,accepted);return true;
        }
    }

    static float damage(Spell spell, Spell.Tier effective, float raw, Entity target) {
        float scaled = raw * TechniqueBalance.rawScale(spell.id) * effective.power;
        if (!(target instanceof Player)) return scaled;
        if (TechniqueBalance.singleImpact(spell.id))
            return Math.min(directBudget(effective), scaled * .45f);
        return Math.min(effective.pvpLimit, scaled);
    }
}

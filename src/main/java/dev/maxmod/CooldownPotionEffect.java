package dev.maxmod;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.InstantaneousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;

final class CooldownPotionEffect extends InstantaneousMobEffect {
    CooldownPotionEffect(){super(MobEffectCategory.BENEFICIAL,0x9e8cff);}
    private static void refresh(LivingEntity entity){
        if(entity instanceof ServerPlayer player&&!player.isSpectator()&&player.isAlive()&&!DimensionalGates.simulated(player))
            MagicCasting.potionCooldowns(player);
    }
    @Override public boolean applyEffectTick(ServerLevel level,LivingEntity entity,int amplifier){
        refresh(entity);return true;
    }
    @Override public void applyInstantaneousEffect(ServerLevel level,Entity source,Entity owner,LivingEntity entity,int amplifier,double scale){
        // Only a self-consumed potion refreshes recovery; no splash/cloud reset loop.
        if((source==null||source==entity)&&(owner==null||owner==entity))refresh(entity);
    }
    static void brewing(RegisterBrewingRecipesEvent event){
        event.getBuilder().addMix(Potions.AWKWARD,Items.NETHER_STAR,MaxMod.COOLDOWN_POTION);
        event.getBuilder().addMix(Potions.AWKWARD,net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(MaxMod.id("spirit_gem")),MaxMod.SPIRITUAL_RESISTANCE_POTION);
        event.getBuilder().addMix(Potions.AWKWARD,net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(MaxMod.id("wind_gem")),MaxMod.SWIFT_CASTING_POTION);
    }
}

package dev.maxmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Survival-friendly access to the same server-authoritative weather commands. */
final class WeatherJournalItem extends Item {
    WeatherJournalItem(Properties properties){super(properties);}
    @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
        if(!(player instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        p.getCooldowns().addCooldown(p.getItemInHand(hand),40);
        if(p.isShiftKeyDown()){
            p.sendSystemMessage(Component.literal(WeatherResearch.interact(p,true)),false);
            return InteractionResult.CONSUME;
        }
        var other=hand==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND;
        if(p.getItemInHand(other).is(Items.COMPASS)){
            for(String line:SupernaturalWeather.survey(p))p.sendSystemMessage(Component.literal(line),false);
            return InteractionResult.CONSUME;
        }
        p.sendSystemMessage(Component.literal(SupernaturalWeather.report(p)),false);
        p.sendSystemMessage(Component.literal(SupernaturalWeather.forecast(p)),false);
        p.sendSystemMessage(Component.literal(WeatherResearch.interact(p,false)),false);
        p.sendSystemMessage(Component.literal("Sneak-use to observe. Use with compass in the other hand to survey nearby regions."),false);
        return InteractionResult.CONSUME;
    }
}

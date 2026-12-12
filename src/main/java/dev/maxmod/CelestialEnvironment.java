package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Player-local planetary environment modifiers, independent of combat and accessory affix IDs. */
@EventBusSubscriber(modid=MaxMod.ID)
final class CelestialEnvironment {
    private CelestialEnvironment(){}
    static String description(String planet){
        return switch(planet){
            case "pyron" -> "1.15g | exposed heat drains food";
            case "cryonis" -> "0.80g | exposed cold reduces movement";
            case "verdantis" -> "0.95g | breathable temperate atmosphere";
            case "mechanos" -> "1.25g | exposed industrial haze reduces mining speed";
            case "aetherion" -> "0.65g | thin high-altitude air reduces sprint endurance";
            case "space" -> "Ki-supported orbital travel | no additional oxygen requirement";
            default -> "Normal gravity";
        };
    }
    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        String planet="";
        if(p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&p.level().dimension().identifier().getNamespace().equals(MaxMod.ID))planet=p.level().dimension().identifier().getPath();
        boolean celestial=switch(planet){case "pyron","cryonis","verdantis","mechanos","aetherion"->true;default->false;};
        double gravity=switch(planet){case "pyron"->.15;case "cryonis"->-.20;case "verdantis"->-.05;case "mechanos"->.25;case "aetherion"->-.35;default->0;};
        var suit=planet.isEmpty()?null:CelestialArmor.equipped(p);
        boolean divine=suit==CelestialArmor.Set.CELESTIAL;
        boolean neutron=planet.equals("mechanos")&&suit==CelestialArmor.Set.NEUTRON;
        boolean voidwalker=suit==CelestialArmor.Set.VOIDWALKER;
        if(Accessories.wearing(p,Accessories.GRAVITY_STABILIZER)||divine||neutron||voidwalker)gravity=0;
        boolean open=celestial&&p.level().canSeeSky(p.blockPosition());
        boolean hot=planet.equals("pyron")&&open&&!p.isInWater()&&!Accessories.wearing(p,Accessories.SOLAR_WARD)&&!divine&&suit!=CelestialArmor.Set.SOLAR_FORGED;
        boolean cold=planet.equals("cryonis")&&open&&!Accessories.wearing(p,Accessories.CRYO_SEAL)&&!divine&&suit!=CelestialArmor.Set.CRYOGENIC;
        // Continuous, deterministic local atmosphere; supernatural weather is a separate phase.
        boolean haze=planet.equals("mechanos")&&open&&!neutron&&!divine;
        boolean thin=planet.equals("aetherion")&&open&&p.getY()>150&&!divine&&!voidwalker;
        if(hot&&p.tickCount%100==0)p.causeFoodExhaustion(.4f);
        if(thin&&p.isSprinting()&&p.tickCount%100==0)p.causeFoodExhaustion(.25f);
        if(p.tickCount%100==0&&(hot||cold||haze||thin)){
            String warning=hot?"Pyron | exposed heat":cold?"Cryonis | exposed cold":haze?"Mechanos | industrial haze":"Aetherion | thin highland atmosphere";
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal(warning+" — shelter or protective equipment mitigates exposure."),true);
        }
        double move=cold?-.12:planet.equals("verdantis")&&(Accessories.wearing(p,Accessories.VERDANT_CHARM)||suit==CelestialArmor.Set.BIO_ORGANIC)?.10:0;
        double mining=haze?-.12:planet.equals("space")?(Accessories.wearing(p,Accessories.METEOR_PROSPECTOR)?.20:suit==CelestialArmor.Set.METEORITE?.15:0):0;
        double knockback=planet.equals("mechanos")&&(Accessories.wearing(p,Accessories.NEUTRON_BRACE)||neutron)?.15:0;
        double luck=planet.equals("aetherion")&&(Accessories.wearing(p,Accessories.ASTRAL_LENS)||divine)?1:0;
        double fall=celestial&&(Accessories.wearing(p,Accessories.VOID_ANCHOR)||voidwalker)?-.30:0;
        modifier(p.getAttribute(Attributes.GRAVITY),"gravity",gravity,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(p.getAttribute(Attributes.MOVEMENT_SPEED),"movement",move,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(p.getAttribute(Attributes.BLOCK_BREAK_SPEED),"mining",mining,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(p.getAttribute(Attributes.KNOCKBACK_RESISTANCE),"knockback",knockback,AttributeModifier.Operation.ADD_VALUE);
        modifier(p.getAttribute(Attributes.LUCK),"luck",luck,AttributeModifier.Operation.ADD_VALUE);
        modifier(p.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER),"fall",fall,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }
    private static void modifier(AttributeInstance attr,String key,double value,AttributeModifier.Operation op){
        if(attr==null)return;
        var id=MaxMod.id("celestial_environment_"+key);
        var prior=attr.getModifier(id);
        if(prior==null&&value==0||prior!=null&&prior.amount()==value&&prior.operation()==op)return;
        attr.removeModifier(id);
        if(value!=0)attr.addTransientModifier(new AttributeModifier(id,value,op));
    }
}

package dev.maxmod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A persistent personal discovery ledger and fixed orbital chart. No collectible tracking. */
final class CelestialAtlasItem extends Item {
    CelestialAtlasItem(Properties p){super(p);}
    @Override public InteractionResult use(Level level,Player player,InteractionHand hand){
        if(!(player instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        p.getCooldowns().addCooldown(p.getItemInHand(hand),40);
        if(p.isShiftKeyDown()&&level.dimension()==SpacePlanets.LEVEL){
            var tag=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,MaxMod.id("orbital_sites"));
            var found=p.level().findNearestMapStructure(tag,p.blockPosition(),48,false);
            p.getCooldowns().addCooldown(p.getItemInHand(hand),200);
            p.sendSystemMessage(Component.literal(found==null?"No orbital site in survey range.":"Nearest orbital site | X "+found.getX()+" Y "+found.getY()+" Z "+found.getZ()+" | Fly there directly."),false);
            return InteractionResult.CONSUME;
        }
        p.sendSystemMessage(Component.literal(SupernaturalWeather.report(p)),false);
        p.sendSystemMessage(Component.literal("Use a Weather Journal for regional forecasts, surveys and field observations."),false);
        var region=CelestialContracts.local(p);
        if(p.isShiftKeyDown()&&region!=null){CelestialContracts.interact(p,region);return InteractionResult.CONSUME;}
        if(region!=null&&p.getItemInHand(hand==InteractionHand.MAIN_HAND?InteractionHand.OFF_HAND:InteractionHand.MAIN_HAND).is(net.minecraft.world.item.Items.COMPASS)){
            var tag=net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE,MaxMod.id(region.id()+"_settlements"));
            var found=p.level().findNearestMapStructure(tag,p.blockPosition(),32,false);
            p.getCooldowns().addCooldown(p.getItemInHand(hand),200);
            p.sendSystemMessage(Component.literal(found==null?"No local settlement found within survey range.":"Nearest "+region.culture()+" settlement | X "+found.getX()+" Z "+found.getZ()),false);
            return InteractionResult.CONSUME;
        }
        if(region!=null){CelestialContracts.report(p,region);p.sendSystemMessage(Component.literal("Sneak-use Atlas to accept or claim a contract. Hold a compass in the other hand and use Atlas to locate a settlement."),false);}
        var landings=ExtrasData.get(p).getCompoundOrEmpty("celestial_landings");
        int count=0;for(var body:CelestialBodies.ALL)if(landings.contains(body.id()))count++;
        p.sendSystemMessage(Component.literal("Celestial Atlas | "+count+"/"+CelestialBodies.ALL.size()+" planets landed"),false);
        for(var body:CelestialBodies.ALL){
            var record=landings.getCompoundOrEmpty(body.id());
            String status=landings.contains(body.id())?"Landed | surface X "+Math.round(record.getDoubleOr("x",0))+" Z "+Math.round(record.getDoubleOr("z",0)):"Unvisited";
            String distance=level.dimension()==SpacePlanets.LEVEL?" | "+Math.round(body.center().subtract(p.position()).horizontalDistance())+" blocks":"";
            p.sendSystemMessage(Component.literal(body.name()+" | orbit X "+body.x()+" Z "+body.z()+distance+" | "+status+" | "+CelestialEnvironment.description(body.id())),false);
        }
        p.sendSystemMessage(Component.literal("Sun | orbit X 0 Z 0 | non-landable star"),false);
        if(level.dimension()==SpacePlanets.LEVEL)p.sendSystemMessage(Component.literal("Sneak-use Atlas in Space to survey nearby orbital structures."),false);
        p.sendSystemMessage(Component.literal("Use Starfinder to select a destination. Fly directly into its globe to land; sprint to cruise."),false);
        return InteractionResult.CONSUME;
    }
}

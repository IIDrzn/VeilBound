package dev.maxmod;

import java.util.UUID;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** The only starter reward is Matrix authorization; no spells, mastery, loot or currency. */
final class StarterQuest {
    private static final String KEY = "starter_awakening";
    static final int DORMANT=0, PENDING=1, ACTIVE=2, COOLDOWN=3, UNLOCKED=4;
    private static final int RETRY_TICKS=5*60*20;
    private static final String OWNER="veil_echo_owner";
    private StarterQuest() {}

    private static CompoundTag state(ServerPlayer player) {
        var extras=ExtrasData.get(player);
        var state=extras.getCompoundOrEmpty(KEY);
        extras.put(KEY,state);
        return state;
    }
    private static int phase(ServerPlayer p){return state(p).getIntOr("phase",DORMANT);}
    static boolean allowed(ServerPlayer p){return phase(p)==UNLOCKED;}
    static boolean curseAccess(ServerPlayer p){
        if(p.isCreative()||allowed(p))return true;
        message(p,"curse_locked");return false;
    }
    private static long now(ServerPlayer p){return p.level().getServer().overworld().getGameTime();}
    private static void message(ServerPlayer p,String key,Object... args){p.sendSystemMessage(Component.translatable("message.maxmod.starter."+key,args),true);}
    private static int remaining(ServerPlayer p){return (int)Math.max(0,Math.min(RETRY_TICKS,state(p).getLongOr("retry_at",0)-now(p)));}
    static void sync(ServerPlayer p){PacketDistributor.sendToPlayer(p,new MagicNetwork.StarterStatus(phase(p),remaining(p),state(p).getBooleanOr("earned",false)));}

    // Called before Spellbook's normal login migration stamps a new player with progression_version.
    static void login(ServerPlayer p,CompoundTag book){
        var s=state(p);
        if(!s.contains("phase")){
            boolean legacy=book.getIntOr("progression_version",0)>0 || book.getBooleanOr("shikai_unlocked",false);
            for(Spell spell:Spell.values()) if(book.getBooleanOr(spell.id,false)){legacy=true;break;}
            if(book.getCompoundOrEmpty("soul_reaper").getBooleanOr("shikai_unlocked",false))legacy=true;
            s.putInt("phase",legacy?UNLOCKED:DORMANT);
        }
        // A crash/restart never awards a victory or creates two valid encounter entities.
        if(phase(p)==ACTIVE){clearEcho(p);s.putInt("phase",PENDING);}
        if(phase(p)==COOLDOWN&&remaining(p)==0){s.putInt("phase",PENDING);s.remove("retry_at");}
        sync(p);
    }

    private static boolean canDiscover(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isCreative()&&phase(p)==DORMANT;}
    private static boolean ore(BlockState block){
        if(block.is(Blocks.IRON_ORE)||block.is(Blocks.DEEPSLATE_IRON_ORE))return true;
        var id=BuiltInRegistries.BLOCK.getKey(block.getBlock());
        return id.getNamespace().equals(MaxMod.ID)&&(id.getPath().endsWith("_gem_ore")||id.getPath().equals("mana_ore")||id.getPath().equals("darkness_ore"));
    }
    private static void discover(ServerPlayer p,String trigger){
        if(!canDiscover(p))return;
        var s=state(p);s.putString("trigger",trigger);s.putInt("phase",PENDING);
        message(p,"discovery");sync(p);
    }
    static void mined(BlockDropsEvent e){
        if(e.getBreaker() instanceof ServerPlayer p&&canDiscover(p)&&ore(e.getState()))discover(p,"ore");
    }
    private static void scan(ServerPlayer p){
        var level=p.level();
        var eye=p.getEyePosition();
        var hit=level.clip(new ClipContext(eye,eye.add(p.getLookAngle().scale(5)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,p));
        if(hit.getType()==HitResult.Type.BLOCK&&ore(level.getBlockState(hit.getBlockPos()))){discover(p,"ore");return;}
        for(int slot=0;slot<p.getInventory().getContainerSize();slot++){
            var stack=p.getInventory().getItem(slot);if(stack.isEmpty())continue;
            var id=BuiltInRegistries.ITEM.getKey(stack.getItem());
            if(id.getNamespace().equals(MaxMod.ID)&&id.getPath().endsWith("_gem")){discover(p,"gem");return;}
        }
        // Only a valid generated structure bounding box counts, not proximity to a random block or an unloaded locate result.
        var pos=p.blockPosition();
        var structures=level.structureManager();
        for(var structure:structures.getAllStructuresAt(pos).keySet()){
            if(structures.getStructureAt(pos,structure).isValid()){discover(p,"structure");return;}
        }
    }
    static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator()||p.tickCount%20!=0)return;
        switch(phase(p)){
            case DORMANT -> {if(canDiscover(p))scan(p);}
            case PENDING -> {
                if(!p.isCreative())spawn(p);
                else if(state(p).getBooleanOr("test",false))spawn(p);
            }
            case ACTIVE -> {
                var echo=find(p);
                if(echo==null||echo.level()!=p.level()||!echo.isAlive()||echo.distanceToSqr(p)>32*32)requeue(p);
            }
            case COOLDOWN -> {
                if(remaining(p)==0){var s=state(p);s.remove("retry_at");s.putInt("phase",PENDING);message(p,"ready");sync(p);}
                else if(p.tickCount%100==0)sync(p);
            }
            default -> {}
        }
    }
    private static VeilEcho find(ServerPlayer p){
        String id=state(p).getStringOr("entity","");if(id.isEmpty())return null;
        try{UUID uuid=UUID.fromString(id);for(ServerLevel l:p.level().getServer().getAllLevels())if(l.getEntity(uuid) instanceof VeilEcho echo)return echo;}
        catch(IllegalArgumentException ignored){}return null;
    }
    static ServerPlayer owner(VeilEcho echo){
        if(!(echo.level() instanceof ServerLevel l))return null;
        try{
            var p=l.getServer().getPlayerList().getPlayer(UUID.fromString(echo.getPersistentData().getStringOr(OWNER,"")));
            if(p!=null&&p.isAlive()&&p.level()==l&&phase(p)==ACTIVE&&state(p).getStringOr("entity","").equals(echo.getStringUUID()))return p;
        }catch(IllegalArgumentException ignored){}return null;
    }
    private static void clearEcho(ServerPlayer p){
        var echo=find(p);state(p).remove("entity");if(echo!=null)echo.discard();
    }
    private static void requeue(ServerPlayer p){clearEcho(p);state(p).putInt("phase",PENDING);sync(p);}
    private static boolean spawn(ServerPlayer p){
        var l=p.level();
        if(phase(p)!=PENDING||!p.isAlive()||p.isSpectator())return false;
        if(l.getDifficulty()==Difficulty.PEACEFUL){if(p.tickCount%100==0)message(p,"peaceful");return false;}
        if(!p.onGround()||p.isPassenger()||CurtainVeils.noMagic(p))return false;
        var echo=MaxMod.VEIL_ECHO.get().create(l,EntitySpawnReason.TRIGGERED);if(echo==null)return false;
        boolean placed=false;
        outer:for(int distance:new int[]{4,3,5,2})for(int pass=0;pass<8;pass++)for(int dy:new int[]{0,1,-1}){
            Vec3 point=p.position().add(Vec3.directionFromRotation(0,p.getYRot()+pass*45).scale(distance));
            BlockPos feet=BlockPos.containing(point).offset(0,dy,0);
            if(!l.isInWorldBounds(feet.above())||!l.hasChunkAt(feet)||!l.mayInteract(p,feet)||!l.getWorldBorder().isWithinBounds(feet)
                    ||!l.getFluidState(feet).isEmpty()||!l.getBlockState(feet.below()).isFaceSturdy(l,feet.below(),Direction.UP)
                    ||CurtainVeils.deniesMovement(l,p.position(),point)||CurtainVeils.noMagic(l,point))continue;
            echo.snapTo(feet.getX()+.5,feet.getY(),feet.getZ()+.5,p.getYRot()+180,0);
            if(l.noCollision(echo)&&p.hasLineOfSight(echo)){placed=true;break outer;}
        }
        if(!placed){echo.discard();if(p.tickCount%100==0)message(p,"space");return false;}
        echo.getPersistentData().putString(OWNER,p.getStringUUID());echo.setPersistenceRequired();
        echo.setCustomNameVisible(true);
        var s=state(p);s.putString("entity",echo.getStringUUID());s.putInt("phase",ACTIVE);
        if(!l.addFreshEntity(echo)){echo.discard();s.remove("entity");s.putInt("phase",PENDING);return false;}
        MagicNetwork.effect(l,MagicNetwork.Effect.PHASE_SWIRL,echo.position().add(0,.9,0),echo.position().add(p.getLookAngle()).add(0,.9,0),echo.getId(),-.65f);
        message(p,"encounter");sync(p);return true;
    }
    static void protect(LivingIncomingDamageEvent e){
        if(e.getSource().getEntity() instanceof VeilEcho echo&&owner(echo)!=e.getEntity()){e.setCanceled(true);return;}
        if(e.getEntity() instanceof VeilEcho echo){
            var p=owner(echo);if(p==null||e.getSource().getEntity()!=p||echo.tickCount<24)e.setCanceled(true);
        }
    }
    static void target(LivingChangeTargetEvent e){if(e.getEntity() instanceof VeilEcho echo&&e.getNewAboutToBeSetTarget()!=null&&e.getNewAboutToBeSetTarget()!=owner(echo))e.setCanceled(true);}
    static void death(LivingDeathEvent e){
        if(e.isCanceled())return;
        if(e.getEntity() instanceof VeilEcho echo){
            var p=owner(echo);if(p!=null&&e.getSource().getEntity()==p){
                var s=state(p);s.remove("entity");s.remove("retry_at");s.remove("test");s.putBoolean("earned",true);s.putInt("phase",UNLOCKED);
                MagicNetwork.effect(p,MagicNetwork.Effect.ZANPAKUTO_MEDITATION,p.position(),p.position().add(0,1,0),1);
                message(p,"complete");sync(p);MatrixRecords.starterAwakened(p);Spellbook.sync(p);
            }
        }else if(e.getEntity() instanceof ServerPlayer p&&phase(p)==ACTIVE){
            clearEcho(p);var s=state(p);s.putInt("phase",COOLDOWN);s.putLong("retry_at",now(p)+RETRY_TICKS);message(p,"defeat");sync(p);
        }
    }
    static void drops(LivingDropsEvent e){if(e.getEntity() instanceof VeilEcho)e.setCanceled(true);}
    static void xp(LivingExperienceDropEvent e){if(e.getEntity() instanceof VeilEcho)e.setDroppedExperience(0);}
    static void loaded(EntityJoinLevelEvent e){if(!e.getLevel().isClientSide()&&e.loadedFromDisk()&&e.getEntity() instanceof VeilEcho)e.getEntity().discard();}
    static void logout(PlayerEvent.PlayerLoggedOutEvent e){if(e.getEntity() instanceof ServerPlayer p&&phase(p)==ACTIVE){clearEcho(p);state(p).putInt("phase",PENDING);}}
    static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent e){if(e.getEntity() instanceof ServerPlayer p){if(phase(p)==ACTIVE)requeue(p);else sync(p);}}
    static void respawn(PlayerEvent.PlayerRespawnEvent e){if(e.getEntity() instanceof ServerPlayer p)sync(p);}
    static void cloneState(PlayerEvent.Clone e){
        if(e.getOriginal() instanceof ServerPlayer old&&e.getEntity() instanceof ServerPlayer p){
            // Explicitly preserve independent authorization/retry even when another handler resets technique data.
            ExtrasData.get(p).put(KEY,state(old).copy());
            if(phase(p)==ACTIVE){state(p).remove("entity");state(p).putInt("phase",COOLDOWN);state(p).putLong("retry_at",now(old)+RETRY_TICKS);}
        }
    }
    static void developerUnlock(ServerPlayer p){clearEcho(p);var s=state(p);s.putInt("phase",UNLOCKED);s.remove("retry_at");s.remove("test");sync(p);}
    static LiteralArgumentBuilder<CommandSourceStack> commands(){
        return Commands.literal("starter")
                .then(Commands.literal("status").executes(c->{var p=c.getSource().getPlayerOrException();
                    c.getSource().sendSuccess(()->Component.literal("Starter: "+new String[]{"DISCOVER","PENDING","ACTIVE","COOLDOWN","UNLOCKED"}[Math.clamp(phase(p),0,4)]+" | Retry: "+((remaining(p)+19)/20)+"s | Trigger: "+state(p).getStringOr("trigger","none")),false);return 1;}))
                .then(Commands.literal("test").requires(s->Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(c->{var p=c.getSource().getPlayerOrException();clearEcho(p);var s=state(p);s.putBoolean("test",true);s.putBoolean("earned",false);s.putInt("phase",PENDING);s.putString("trigger","developer");s.remove("retry_at");sync(p);spawn(p);return 1;}))
                .then(Commands.literal("reset").requires(s->Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(c->{var p=c.getSource().getPlayerOrException();clearEcho(p);ExtrasData.get(p).remove(KEY);state(p).putInt("phase",DORMANT);sync(p);message(p,"reset");return 1;}))
                .then(Commands.literal("retry").requires(s->Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(c->{var p=c.getSource().getPlayerOrException();if(phase(p)!=COOLDOWN)return 0;state(p).remove("retry_at");state(p).putInt("phase",PENDING);sync(p);spawn(p);return 1;}))
                .then(Commands.literal("unlock").requires(s->Commands.LEVEL_GAMEMASTERS.check(s.permissions())).executes(c->{developerUnlock(c.getSource().getPlayerOrException());return 1;}));
    }
}

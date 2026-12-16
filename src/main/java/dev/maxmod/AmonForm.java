package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Partial (S) and full (SS) stages of one Djinn form. Creative rehearsal only. */
public final class AmonForm {
    private record State(ServerLevel level, long start, long end, int stage,long visualStart) {}
    private static final Map<ServerPlayer,State> FORMS=new WeakHashMap<>();
    private static final String FLIGHT_GRANT="amon_temporary_flight";
    private AmonForm() {}
    private static void flight(ServerPlayer p,boolean full){
        var abilities=p.getAbilities();var extras=ExtrasData.get(p);
        if(full&&!p.isCreative()&&!p.isSpectator()){
            if(!abilities.mayfly){extras.putBoolean(FLIGHT_GRANT,true);abilities.mayfly=true;p.onUpdateAbilities();}
        }else if(extras.getBooleanOr(FLIGHT_GRANT,false)){
            extras.remove(FLIGHT_GRANT);
            if(!p.isCreative()&&!p.isSpectator()){abilities.mayfly=false;abilities.flying=false;p.resetFallDistance();p.onUpdateAbilities();}
        }
    }
    private static boolean eligible(ServerPlayer p) {
        return AmonWeaponEquip.active(p) && CombatControls.valid(p)
                && !BankaiRelics.active(p) && !HollowRebirth.active(p) && !HollowRebirth.entering(p)
                && !AscendedMagic.entering(p) && !Dangai.transforming(p)
                && !TrueVastoLorde.entering(p) && !HeianSupreme.entering(p)
                && !TemporalMagic.frozen(p);
    }
    static int stage(ServerPlayer p) {
        var s=FORMS.get(p);
        return s!=null && s.level==p.level() && p.level().getGameTime()<s.end && eligible(p)?s.stage:0;
    }
    static boolean toggle(ServerPlayer p, int requested) {
        var old=FORMS.get(p);
        if(old!=null && old.stage==requested){end(p);return true;}
        int rank=AmonMastery.rank(p,DjinnVessels.Djinn.AMON);
        if(!eligible(p)||rank<(requested==2?5:4))return false;
        var other=FormRuntime.active(p);
        if(other!=null && other.spell()!=Spell.DJINN_EQUIP_AMON)return false;
        if(old!=null){
            if(stage(p)==0){end(p);return false;}
            // No extra duration or recovery reset from changing stage.
            FORMS.put(p,new State(old.level,old.start,old.end,requested,p.level().getGameTime()));
        }else{
            if(FormRecovery.remaining(p,Spell.DJINN_EQUIP_AMON)>0)return false;
            long now=p.level().getGameTime();
            int duration=Spellbook.duration(p,Spell.DJINN_EQUIP_AMON,1500);
            FORMS.put(p,new State(p.level(),now,now+duration,requested,now));
            FormRecovery.reserve(p,Spell.DJINN_EQUIP_AMON);
        }
        flight(p,requested==2);
        publish(p);
        return true;
    }
    static void end(ServerPlayer p) {
        flight(p,false);
        if(FORMS.remove(p)==null)return;
        AmonCombat.cancelExtreme(p);
        MagicCasting.formEnded(p,Spell.DJINN_EQUIP_AMON);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new Visual(p.getId(),0,0,0,-1));
    }
    static void tick(PlayerTickEvent.Post event) {
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        var s=FORMS.get(p);
        if(s==null){flight(p,false);return;}
        var active=FormRuntime.active(p);
        if(stage(p)==0 || active==null || active.spell()!=Spell.DJINN_EQUIP_AMON
                || AmonMastery.rank(p,DjinnVessels.Djinn.AMON)<(s.stage==2?5:4)){
            end(p);return;
        }
        flight(p,s.stage==2);
        if(p.tickCount%5==0)publish(p);
    }
    private static void publish(ServerPlayer p){
        var s=FORMS.get(p);
        if(s==null)return;
        long now=p.level().getGameTime();
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new Visual(p.getId(),s.stage,
                (int)Math.clamp(now-s.visualStart,0,Integer.MAX_VALUE),AmonWeaponEquip.heat(p),AmonCombat.extremeAge(p)));
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer p)end(p);}
    public record Visual(int entity,int stage,int age,int heat,int extremeAge) implements CustomPacketPayload {
        static final Type<Visual> TYPE=new Type<>(MaxMod.id("amon_form_visual"));
        static final StreamCodec<RegistryFriendlyByteBuf,Visual> CODEC=StreamCodec.of(
                (b,v)->b.writeVarInt(v.entity).writeVarInt(v.stage).writeVarInt(v.age).writeVarInt(v.heat).writeVarInt(v.extremeAge),
                b->new Visual(b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt()));
        @Override public Type<Visual> type(){return TYPE;}
    }
    static void publishCombat(ServerPlayer p){
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new CombatVisual(p.getId(),AmonCombat.sustainedMode(p),AmonCombat.sustainedAge(p),AmonCombat.swingAge(p)));
    }
    public record CombatVisual(int entity,int mode,int age,int swingAge) implements CustomPacketPayload {
        static final Type<CombatVisual> TYPE=new Type<>(MaxMod.id("amon_combat_visual"));
        static final StreamCodec<RegistryFriendlyByteBuf,CombatVisual> CODEC=StreamCodec.of(
            (b,v)->b.writeVarInt(v.entity).writeVarInt(v.mode).writeVarInt(v.age).writeVarInt(v.swingAge),
            b->new CombatVisual(b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt()));
        @Override public Type<CombatVisual> type(){return TYPE;}
    }
    static void register(PayloadRegistrar registrar){
        registrar.playToClient(CombatVisual.TYPE,CombatVisual.CODEC,(v,c)->{
            if(FMLEnvironment.getDist().isClient())dev.maxmod.client.AmonFormLayer.receiveCombat(v);
        });
        registrar.playToClient(Visual.TYPE,Visual.CODEC,(v,c)->{
            if(FMLEnvironment.getDist().isClient())dev.maxmod.client.AmonFormLayer.receive(v);
        });
    }
}

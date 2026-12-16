package dev.maxmod;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Dedicated Amon visual events; gameplay remains authoritative in AmonCombat. */
public final class AmonVisualNetwork {
    public static final int FLAME=0, VORTEX=1, ABSORB=2, WARD=3, EXTREME=4, EQUIP=5, WARD_IMPACT=6, PHOENIX=7, WALL=8,
            SAIQA_FLAME=9, ROYAL_FLAME=10, PARTIAL_FLAME=11, FULL_FLAME=12;
    private AmonVisualNetwork(){}
    public record Visual(int kind,int source,Vec3 start,Vec3 end,float width,int heat) implements CustomPacketPayload {
        static final Type<Visual> TYPE=new Type<>(MaxMod.id("amon_visual"));
        static final StreamCodec<RegistryFriendlyByteBuf,Visual> CODEC=StreamCodec.of((b,v)->{
            b.writeVarInt(v.kind);b.writeVarInt(v.source);
            write(b,v.start);write(b,v.end);b.writeFloat(v.width);b.writeVarInt(v.heat);
        },b->new Visual(b.readVarInt(),b.readVarInt(),read(b),read(b),b.readFloat(),b.readVarInt()));
        @Override public Type<Visual> type(){return TYPE;}
    }
    private static void write(RegistryFriendlyByteBuf b,Vec3 v){b.writeDouble(v.x);b.writeDouble(v.y);b.writeDouble(v.z);}
    private static Vec3 read(RegistryFriendlyByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
    static void send(ServerPlayer p,int kind,Vec3 start,Vec3 end,double width){
        // Resolve the contextual presentation on the authoritative equipment stage.
        int visual=kind==FLAME?switch(AmonEquipCycle.active(p)){
            case 1 -> SAIQA_FLAME;case 2 -> ROYAL_FLAME;
            case 3 -> PARTIAL_FLAME;case 4 -> FULL_FLAME;default -> FLAME;
        }:kind;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new Visual(visual,p.getId(),start,end,(float)Math.clamp(width,0,12),AmonWeaponEquip.heat(p)));
    }
    static void register(PayloadRegistrar registrar){
        registrar.playToClient(Visual.TYPE,Visual.CODEC,(v,c)->{
            if(FMLEnvironment.getDist().isClient())dev.maxmod.client.AmonVisuals.receive(v);
        });
    }
}

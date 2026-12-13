package dev.maxmod;

import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.network.PacketDistributor;

/** Cosmetic server-to-client protocol; never accepts gameplay inputs. */
public final class VeilFxNetwork {
    private VeilFxNetwork(){}
    public enum Action { START, UPDATE, STOP }
    private static final Pattern ID=Pattern.compile("[a-z0-9_.-]+:[a-z0-9/._-]+");
    public record Event(Action action,UUID instance,String graph,String dimension,UUID owner,UUID target,
                        Vec3 position,long seed,long tick) implements CustomPacketPayload {
        public static final Type<Event> TYPE=new Type<>(MaxMod.id("veilfx_event"));
        public static final StreamCodec<FriendlyByteBuf,Event> CODEC=StreamCodec.of((b,e)->{
            b.writeEnum(e.action);b.writeUUID(e.instance);b.writeUtf(e.graph,256);b.writeUtf(e.dimension,256);
            writeUuid(b,e.owner);writeUuid(b,e.target);Vec3.STREAM_CODEC.encode(b,e.position);
            b.writeLong(e.seed);b.writeLong(e.tick);
        },b->new Event(b.readEnum(Action.class),b.readUUID(),b.readUtf(256),b.readUtf(256),
                readUuid(b),readUuid(b),Vec3.STREAM_CODEC.decode(b),b.readLong(),b.readLong()));
        public Event {
            Objects.requireNonNull(action);Objects.requireNonNull(instance);Objects.requireNonNull(position);
            validateId(dimension);
            if(action==Action.START)validateId(graph);
            else if(!graph.isEmpty())throw new IllegalArgumentException("Unexpected graph on non-start event");
            if(tick<0||!Double.isFinite(position.x)||!Double.isFinite(position.y)||!Double.isFinite(position.z)
                    ||Math.abs(position.x)>32000000||Math.abs(position.y)>32000000||Math.abs(position.z)>32000000)
                throw new IllegalArgumentException("Invalid VeilFX event coordinates or clock");
        }
        @Override public Type<Event> type(){return TYPE;}
    }
    private static void validateId(String id){
        if(id==null||id.length()>256||!ID.matcher(id).matches())throw new IllegalArgumentException("Invalid VeilFX resource");
        for(String part:id.substring(id.indexOf(':')+1).split("/",-1))
            if(part.isEmpty()||part.equals(".")||part.equals(".."))throw new IllegalArgumentException("Invalid VeilFX resource path");
    }
    private static void writeUuid(FriendlyByteBuf b,UUID id){b.writeBoolean(id!=null);if(id!=null)b.writeUUID(id);}
    private static UUID readUuid(FriendlyByteBuf b){return b.readBoolean()?b.readUUID():null;}
    /** Cosmetic charge emission; dedicated servers retain vanilla particle packets. */
    public record FireballParticles(Vec3 focus,float progress) implements CustomPacketPayload {
        public static final Type<FireballParticles> TYPE=new Type<>(MaxMod.id("veilfx_fireball_particles"));
        public static final StreamCodec<FriendlyByteBuf,FireballParticles> CODEC=StreamCodec.of((b,e)->{
            Vec3.STREAM_CODEC.encode(b,e.focus);b.writeFloat(e.progress);
        },b->new FireballParticles(Vec3.STREAM_CODEC.decode(b),b.readFloat()));
        public FireballParticles{
            Objects.requireNonNull(focus);
            if(!Double.isFinite(focus.x)||!Double.isFinite(focus.y)||!Double.isFinite(focus.z)
                    ||Math.abs(focus.x)>32000000||Math.abs(focus.y)>32000000||Math.abs(focus.z)>32000000
                    ||!Float.isFinite(progress)||progress<0||progress>1)throw new IllegalArgumentException("Invalid cosmetic particle emission");
        }
        @Override public Type<FireballParticles> type(){return TYPE;}
    }
    static boolean fireballParticles(net.minecraft.server.level.ServerLevel level,Vec3 at,float progress){
        if(level.getServer().isDedicatedServer())return false;
        PacketDistributor.sendToPlayersNear(level,null,at.x,at.y,at.z,32,new FireballParticles(at,progress));
        return true;
    }
    static void register(PayloadRegistrar registrar){
        registrar.playToClient(FireballParticles.TYPE,FireballParticles.CODEC,(event,context)->{
            if(FMLEnvironment.getDist().isClient())dev.maxmod.client.veilfx.VeilFxNativeParticles.receive(event);
        });
        registrar.optional().playToClient(Event.TYPE,Event.CODEC,(event,context)->{
            if(FMLEnvironment.getDist().isClient())dev.maxmod.client.veilfx.VeilFxClient.receive(event);
        });
    }
    /** Only send to clients that negotiated the optional channel; existing Visual messages remain independent. */
    public static boolean send(ServerPlayer player,Event event){
        if(!player.level().dimension().identifier().toString().equals(event.dimension())
                ||!player.connection.hasChannel(Event.TYPE.id()))return false;
        PacketDistributor.sendToPlayer(player,event);return true;
    }
}

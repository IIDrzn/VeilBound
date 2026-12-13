package dev.maxmod;

import dev.maxmod.client.MagicClient;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class MatrixLoadouts {
    private static final int LIMIT = 16;
    public static final int NAME_LENGTH = 24;

    private MatrixLoadouts() {}

    public enum Operation { OPEN, CREATE, RENAME, UPDATE, DUPLICATE, DELETE, APPLY }

    public record Action(Operation operation, int id, String name, boolean includePassives, boolean restricted) implements CustomPacketPayload {
        public Action(Operation operation,int id,String name,boolean includePassives){this(operation,id,name,includePassives,false);}
        private static final Type<Action> TYPE = new Type<>(MaxMod.id("matrix_loadout_action"));
        private static final StreamCodec<FriendlyByteBuf, Action> CODEC = StreamCodec.of(
                (buffer, action) -> buffer.writeEnum(action.operation).writeVarInt(action.id).writeUtf(action.name, NAME_LENGTH)
                        .writeBoolean(action.includePassives).writeBoolean(action.restricted),
                buffer -> new Action(buffer.readEnum(Operation.class), buffer.readVarInt(), buffer.readUtf(NAME_LENGTH), buffer.readBoolean(),buffer.readBoolean()));
        @Override public Type<Action> type() { return TYPE; }
    }

    public record Slot(String technique, boolean alternate) {
        public Spell spell() {
            for (Spell spell : Spell.values()) if (spell.id.equals(technique)) return spell;
            return null;
        }
    }

    public record Loadout(int id, String name, List<Slot> slots, int unavailable, int passives, boolean unavailablePassive) {}

    public record State(List<Loadout> loadouts,boolean restricted) implements CustomPacketPayload {
        public State(List<Loadout> loadouts){this(loadouts,false);}
        private static final Type<State> TYPE = new Type<>(MaxMod.id("matrix_loadout_state"));
        private static final StreamCodec<FriendlyByteBuf, State> CODEC = StreamCodec.of((buffer, state) -> {
            buffer.writeBoolean(state.restricted).writeVarInt(state.loadouts.size());
            for (var loadout : state.loadouts) {
                buffer.writeVarInt(loadout.id).writeUtf(loadout.name, NAME_LENGTH).writeVarInt(loadout.unavailable);
                for (var slot : loadout.slots) buffer.writeUtf(slot.technique, 96).writeBoolean(slot.alternate);
                buffer.writeVarInt(loadout.passives).writeBoolean(loadout.unavailablePassive);
            }
        }, buffer -> {
            boolean restricted=buffer.readBoolean();
            int count = buffer.readVarInt();
            if (count < 0 || count > LIMIT) throw new io.netty.handler.codec.DecoderException("Invalid Matrix loadout count");
            List<Loadout> entries = new ArrayList<>(count);
            for (int index = 0; index < count; index++) {
                int id = buffer.readVarInt();
                String name = buffer.readUtf(NAME_LENGTH);
                int unavailable = buffer.readVarInt();
                List<Slot> slots = new ArrayList<>(Spell.SLOT_COUNT);
                for (int slot = 0; slot < Spell.SLOT_COUNT; slot++)
                    slots.add(new Slot(buffer.readUtf(96), buffer.readBoolean()));
                entries.add(new Loadout(id, name, List.copyOf(slots), unavailable, buffer.readVarInt(), buffer.readBoolean()));
            }
            return new State(List.copyOf(entries),restricted);
        });
        @Override public Type<State> type() { return TYPE; }
    }

    static void register(PayloadRegistrar registrar) {
        registrar.playToServer(Action.TYPE, Action.CODEC, (action, context) -> {
            if (context.player() instanceof ServerPlayer player && StarterQuest.allowed(player)) handle(player, action);
        });
        registrar.playToClient(State.TYPE, State.CODEC, (state, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(state);
        });
    }

    private static void handle(ServerPlayer player, Action action) {
        if(action.restricted!=HeavenlyRestriction.active(player))return;
        CompoundTag store = Spellbook.savedLoadouts(player);
        if (action.operation != Operation.OPEN) {
            if (!player.isAlive() || player.isSpectator() || TemporalMagic.locked(player)) return;
            int id = action.id;
            String key = Integer.toString(id);
            boolean exists = id >= 0 && id < LIMIT && store.contains(key);
            CompoundTag selected = store.getCompoundOrEmpty(key);
            String name = action.name.strip();
            boolean validName = !name.isEmpty() && name.chars().noneMatch(c -> Character.isISOControl(c) || c == 0xa7);
            switch (action.operation) {
                case CREATE, DUPLICATE -> {
                    if (!validName || action.operation == Operation.DUPLICATE && !exists) break;
                    for (int free = 0; free < LIMIT; free++) {
                        String target = Integer.toString(free);
                        if (store.contains(target)) continue;
                        CompoundTag copy = action.operation == Operation.CREATE
                                ? Spellbook.snapshotLoadout(player, action.includePassives) : selected.copy();
                        copy.putString("name", name);
                        store.put(target, copy);
                        break;
                    }
                }
                case RENAME -> { if (exists && validName) selected.putString("name", name); }
                case UPDATE -> {
                    if (!exists) break;
                    CompoundTag copy = Spellbook.snapshotLoadout(player, action.includePassives);
                    copy.putString("name", selected.getStringOr("name", "Loadout"));
                    store.put(key, copy);
                }
                case DELETE -> { if (exists) store.remove(key); }
                case APPLY -> {
                    if (exists && !Spellbook.applyLoadout(player, slots(selected), selected.getCompoundOrEmpty("passives")))
                        player.sendSystemMessage(Component.literal("This loadout has unavailable techniques or conflicts with the active Binding Vow."), true);
                }
                case OPEN -> { }
            }
        }
        List<Loadout> entries = new ArrayList<>();
        for (int id = 0; id < LIMIT; id++) {
            String key = Integer.toString(id);
            if (!store.contains(key)) continue;
            var data = store.getCompoundOrEmpty(key);
            List<Slot> slots = slots(data);
            var passives = data.getCompoundOrEmpty("passives");
            entries.add(new Loadout(id, data.getStringOr("name", "Loadout"), slots, Spellbook.unavailableLoadoutSlots(player, slots),
                    passives.size(), !Spellbook.validLoadoutPassives(player, passives)));
        }
        PacketDistributor.sendToPlayer(player, new State(List.copyOf(entries),HeavenlyRestriction.active(player)));
    }

    private static List<Slot> slots(CompoundTag data) {
        List<Slot> slots = new ArrayList<>(Spell.SLOT_COUNT);
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++)
            slots.add(new Slot(data.getStringOr("slot" + slot, ""), data.getBooleanOr("alternate" + slot, false)));
        return List.copyOf(slots);
    }
}

package dev.maxmod;

import dev.maxmod.client.MagicClient;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class MatrixRecords {
    private static final int HISTORY_LIMIT = 48;
    private static final String KEY = "matrix_records";
    private static final List<String> MATERIALS = List.of("fire_gem", "water_gem", "wind_gem", "earth_gem",
            "spirit_gem", "darkness_gem", "blood_gem", "mana_gem", "ki_crystal", "storm_shard", "tide_pearl");
    private static final List<String> ARTIFACTS = List.of("garganta_seal", "namek_capsule", "lost_badge",
            "black_flame_totem", "replay_crystal", "ritual_journal", "quincy_cross", "cursed_finger",
            "vampire_mask", "quincy_pendant", "disgraced_mark", "afterimage_anklet", "speedster_ring");

    public enum Kind { TECHNIQUE, MASTERY, TRIAL, RITUAL, VOW, DISCOVERY, TITLE }
    public record Entry(Kind kind, String key, int value, long when) {}
    public record ArchiveEntry(String id, String category, Component name, String hint) {}
    public record Title(String id, String name, String requirement, int color) {}

    public static final List<Title> TITLES = List.of(
            new Title("initiate", "Veil Initiate", "Learn your first technique.", 0xffc4ccd6),
            new Title("ember", "Ember Initiate", "Learn your first Fire technique.", 0xfff1a65b),
            new Title("infernal", "Infernal Monarch", "Obtain Black Flame.", 0xffc78df6),
            new Title("archer", "Divine Archer", "Learn Vollständig.", 0xff8bdcff),
            new Title("legendary", "Legendary Warrior", "Learn Legendary Super Saiyan.", 0xffedcc74),
            new Title("instinct", "Beyond Instinct", "Learn Ultra Instinct.", 0xffedf4ff));

    private MatrixRecords() {}

    public static List<ArchiveEntry> archive() { return Catalog.ARCHIVE; }

    private static final class Catalog {
        static final List<ArchiveEntry> ARCHIVE = createCatalog();
    }

    private static List<ArchiveEntry> createCatalog() {
        var entries = new ArrayList<ArchiveEntry>();
        for (String path : MATERIALS) entries.add(item(path, "Materials"));
        for (String path : ARTIFACTS) entries.add(item(path, "Artifacts"));
        for(String prefix:List.of("earth","namek","super"))for(int star=1;star<=7;star++)entries.add(item(prefix+"_dragon_ball_"+star,"Artifacts"));
        entries.add(item("space_gateway","Artifacts"));
        entries.add(item("ss_gate_key","Artifacts"));
        entries.add(new ArchiveEntry("dragon/namekian_village","Structures",Component.literal("Namekian Village"),"Discover a ball in a generated Namekian village."));
        for(var dragon:DragonWishes.Dragon.values())entries.add(new ArchiveEntry("dragon/"+dragon.name().toLowerCase(java.util.Locale.ROOT),"Phenomena",Component.literal(dragon.title),"Summon and receive a legitimate wish."));
        for(var wish:DragonWishes.Wish.values())entries.add(new ArchiveEntry("wish/"+wish.id(),"Phenomena",Component.literal(wish.title),wish.detail));
        entries.add(new ArchiveEntry("starter/awakening", "Phenomena", Component.literal("Veil Awakening"), "Discover iron ore, a magic gem or a generated structure. Defeat the Veil Echo to awaken the Matrix."));
        entries.add(new ArchiveEntry("dimension/hueco_mundo", "Dimensions", Component.literal("Hueco Mundo"), "Enter this realm."));
        entries.add(new ArchiveEntry("dimension/namek", "Dimensions", Component.literal("Namek"), "Enter this realm."));
        entries.add(new ArchiveEntry("zanpakuto/final_getsuga", "Phenomena", Component.literal("Final Getsuga Tenshō"),
                "Defeat the Combined Zanpakutō Spirit."));
        entries.add(new ArchiveEntry("zanpakuto/dangai", "Phenomena", Component.literal("Dangai"),
                "Activate the awakening with Tensa Zangetsu."));
        entries.add(new ArchiveEntry("zanpakuto/mugetsu", "Phenomena", Component.literal("Mugetsu"),
                "Complete a Mugetsu release."));
        entries.add(new ArchiveEntry("zanpakuto/restoration", "Phenomena", Component.literal("Complete Spiritual Restoration"),
                "Complete the Mantle Trial."));
        for (TrialSite site : TrialSite.values())
            entries.add(new ArchiveEntry("trial/" + site.id, "Structures", site.title(), "Complete the associated trial."));
        for (var ritual : RitualDiscovery.values())
            entries.add(new ArchiveEntry("ritual/" + ritual.name().toLowerCase(java.util.Locale.ROOT), "Phenomena",
                    ritual.nameText(), "Discover this ritual by performing it."));
        BuiltInRegistries.ENTITY_TYPE.entrySet().stream().sorted(java.util.Comparator.comparing(entry -> entry.getKey().identifier().toString()))
                .filter(entry -> entry.getKey().identifier().getNamespace().equals(MaxMod.ID))
                .filter(entry -> !List.of("training_dummy", "shadow_clone").contains(entry.getKey().identifier().getPath()))
                .forEach(entry -> entries.add(new ArchiveEntry("entity/" + entry.getKey().identifier().getPath(),
                        "Entities", entry.getValue().getDescription(), "Defeat this creature in an encounter.")));
        return List.copyOf(entries);
    }

    private static ArchiveEntry item(String path, String category) {
        return new ArchiveEntry("item/" + path, category, Component.translatable("item.maxmod." + path),
                path.equals("disgraced_mark") ? "Equip to upgrade Divergent Fist into Cursed Fist: immediate melee reinforcement with a 35% larger cursed-energy bonus." : "Carry this item to identify it.");
    }

    public record State(List<String> discoveries, List<String> titles, String equipped, boolean suffix, List<Entry> history)
            implements CustomPacketPayload {
        static final Type<State> TYPE = new Type<>(MaxMod.id("matrix_records"));
        static final StreamCodec<FriendlyByteBuf, State> CODEC = StreamCodec.of((b, state) -> {
            writeStrings(b, state.discoveries);
            writeStrings(b, state.titles);
            b.writeUtf(state.equipped, 96).writeBoolean(state.suffix).writeVarInt(state.history.size());
            for (Entry entry : state.history)
                b.writeEnum(entry.kind).writeUtf(entry.key, 96).writeVarInt(entry.value).writeLong(entry.when);
        }, b -> {
            var discoveries = readStrings(b, 512);
            var titles = readStrings(b, 64);
            String equipped = b.readUtf(96);
            boolean suffix = b.readBoolean();
            int count = count(b, HISTORY_LIMIT);
            var history = new ArrayList<Entry>(count);
            for (int i = 0; i < count; i++) history.add(new Entry(b.readEnum(Kind.class), b.readUtf(96), b.readVarInt(), b.readLong()));
            return new State(discoveries, titles, equipped, suffix, List.copyOf(history));
        });
        @Override public Type<State> type() { return TYPE; }
    }

    record TitleChoice(String id, boolean suffix) implements CustomPacketPayload {
        static final Type<TitleChoice> TYPE = new Type<>(MaxMod.id("matrix_title"));
        static final StreamCodec<FriendlyByteBuf, TitleChoice> CODEC = StreamCodec.of(
                (b, value) -> b.writeUtf(value.id, 96).writeBoolean(value.suffix),
                b -> new TitleChoice(b.readUtf(96), b.readBoolean()));
        @Override public Type<TitleChoice> type() { return TYPE; }
    }

    public static CustomPacketPayload titleChoice(String id, boolean suffix) { return new TitleChoice(id, suffix); }

    private static void writeStrings(FriendlyByteBuf b, List<String> ids) {
        b.writeVarInt(ids.size());
        for (String id : ids) b.writeUtf(id, 96);
    }

    private static List<String> readStrings(FriendlyByteBuf b, int max) {
        int size = count(b, max);
        var ids = new ArrayList<String>(size);
        for (int i = 0; i < size; i++) ids.add(b.readUtf(96));
        return List.copyOf(ids);
    }

    private static int count(FriendlyByteBuf b, int max) {
        int value = b.readVarInt();
        if (value < 0 || value > max) throw new io.netty.handler.codec.DecoderException("Invalid Veil Matrix record count");
        return value;
    }

    static void register(PayloadRegistrar registrar) {
        registrar.playToClient(State.TYPE, State.CODEC, (state, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(state);
        });
        registrar.playToServer(TitleChoice.TYPE, TitleChoice.CODEC, (choice, context) -> {
            if (context.player() instanceof ServerPlayer player && StarterQuest.allowed(player)) equip(player, choice.id, choice.suffix);
        });
    }

    static boolean equip(ServerPlayer player, String id, boolean suffix) {
        if (!player.isAlive() || player.isSpectator()) return false;
        var data = data(player);
        if (!id.isEmpty() && (!data.getCompoundOrEmpty("titles").getBooleanOr(id, false)
                || TITLES.stream().noneMatch(title -> title.id.equals(id)))) return false;
        data.putString("equipped", id);
        data.putBoolean("suffix", suffix);
        player.refreshTabListName();
        send(player, data);
        return true;
    }

    static void tabTitle(net.neoforged.neoforge.event.entity.player.PlayerEvent.TabListNameFormat event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var data = data(player);
        String id = data.getStringOr("equipped", "");
        if (id.isEmpty()) return;
        var title = TITLES.stream().filter(value -> value.id.equals(id)).findFirst().orElse(null);
        if (title == null) return;
        Component base = event.getDisplayName();
        if (base == null) base = net.minecraft.world.scores.PlayerTeam.formatNameForTeam(player.getTeam(), player.getName());
        var decoration = Component.literal("[" + title.name + "]").withColor(title.color & 0xffffff);
        event.setDisplayName(data.getBooleanOr("suffix", false) ? Component.empty().append(base).append(" ").append(decoration)
                : Component.empty().append(decoration).append(" ").append(base));
    }

    private static CompoundTag data(ServerPlayer player) {
        var extras = ExtrasData.get(player);
        var data = extras.getCompoundOrEmpty(KEY);
        extras.put(KEY, data);
        return data;
    }

    private static void add(CompoundTag data, Kind kind, String key, int value) {
        int head = data.getIntOr("head", 0);
        var event = new CompoundTag();
        event.putString("kind", kind.name());
        event.putString("key", key);
        event.putInt("value", value);
        event.putLong("when", System.currentTimeMillis());
        data.put("event" + head, event);
        data.putInt("head", (head + 1) % HISTORY_LIMIT);
    }

    private static boolean discover(CompoundTag data, String id, boolean quiet) {
        var known = data.getCompoundOrEmpty("archive");
        if (known.getBooleanOr(id, false)) return false;
        known.putBoolean(id, true);
        data.put("archive", known);
        if (!quiet) add(data, Kind.DISCOVERY, id, 0);
        return true;
    }

    static void event(ServerPlayer player, Kind kind, String key, int value) {
        if (player.isCreative() || player.isSpectator()) return;
        var data = data(player);
        add(data, kind, key, value);
        send(player, data);
    }

    static void zanpakutoDiscovery(ServerPlayer player, String path) {
        if (player.isCreative() || player.isSpectator()) return;
        var data = data(player);
        if (discover(data, "zanpakuto/" + path, false)) send(player, data);
    }

    static void progression(ServerPlayer player, BitSet learned, int[] mastery) {
        var data = data(player);
        boolean baseline = data.getIntOr("version", 0) == 0;
        boolean changed = baseline;
        if (!player.isCreative() && !player.isSpectator()) {
            var seen = data.getCompoundOrEmpty("techniques");
            boolean hasFire = false, hasAny = false;
            for (int bit = learned.nextSetBit(0); bit >= 0; bit = learned.nextSetBit(bit + 1)) {
                Spell spell = Spell.byIndex(bit);
                if (spell == null || spell.creativeOnly() || spell.category == Spell.Category.CLASS || spell.retired()) continue;
                hasAny = true;
                hasFire |= spell.school() == Spell.School.FIRE;
                int rank = spell.disciplineMasteryRank(mastery[bit]);
                int before = seen.getIntOr(spell.id, 0);
                if (rank <= before) continue;
                if (!baseline) {
                    add(data, before == 0 ? Kind.TECHNIQUE : Kind.MASTERY, spell.id, rank);
                    changed = true;
                }
                seen.putInt(spell.id, rank);
            }
            data.put("techniques", seen);
            boolean[] qualified = {hasAny, hasFire, learned.get(Spell.BLACK_FLAME_ATTUNEMENT.ordinal()),
                    learned.get(Spell.VOLLSTANDIG.ordinal()), learned.get(Spell.LEGENDARY_SUPER_SAIYAN.ordinal()),
                    learned.get(Spell.ULTRA_INSTINCT.ordinal())};
            var titles = data.getCompoundOrEmpty("titles");
            for (int index = 0; index < qualified.length; index++) {
                String id = TITLES.get(index).id;
                if (!qualified[index] || titles.getBooleanOr(id, false)) continue;
                titles.putBoolean(id, true);
                if (!baseline) add(data, Kind.TITLE, id, 0);
                changed = true;
            }
            data.put("titles", titles);
            for (var site : TrialSite.values())
                if (Spellbook.hasClaimedTrial(player, site)) changed |= discover(data, "trial/" + site.id, baseline);
            int rituals = RitualDiscovery.discoveries(player);
            for (var ritual : RitualDiscovery.values())
                if (ritual.discovered(rituals))
                    changed |= discover(data, "ritual/" + ritual.name().toLowerCase(java.util.Locale.ROOT), baseline);
        }
        data.putInt("version", 1);
        if (changed) send(player, data);
    }

    static void login(ServerPlayer player) { send(player, data(player)); }

    static void dragonDiscovery(ServerPlayer player,DragonWishes.Dragon dragon,int star){
        if(player.isCreative()||player.isSpectator())return;var d=data(player);
        boolean changed=discover(d,"item/"+(dragon==DragonWishes.Dragon.EARTH?"earth":dragon==DragonWishes.Dragon.SUPER?"super":"namek")+"_dragon_ball_"+star,false);
        if(dragon==DragonWishes.Dragon.NAMEK)changed|=discover(d,"dragon/namekian_village",false);if(changed)send(player,d);
    }
    static void dragonWish(ServerPlayer player,DragonWishes.Wish wish,DragonWishes.Dragon dragon){
        if(player.isCreative()||player.isSpectator())return;var d=data(player);boolean changed=discover(d,"dragon/"+dragon.name().toLowerCase(java.util.Locale.ROOT),false);
        changed|=discover(d,"wish/"+wish.id(),false);if(wish==DragonWishes.Wish.DIMENSIONAL_ASCENSION)changed|=discover(d,"item/ss_gate_key",false);if(changed)send(player,d);
    }
    static void starterAwakened(ServerPlayer player){
        if(player.isCreative()||player.isSpectator())return;
        var d=data(player);if(discover(d,"starter/awakening",false))send(player,d);
    }

    static void observe(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isCreative() || player.isSpectator()
                || !player.isAlive() || player.tickCount % 20 != 0) return;
        var data = data(player);
        boolean changed = false;
        if (player.level().dimension() == HuecoTravel.LEVEL) changed |= discover(data, "dimension/hueco_mundo", false);
        if (player.level().dimension() == HuecoTravel.NAMEK) changed |= discover(data, "dimension/namek", false);
        for (int slot = 0; slot < player.getInventory().getContainerSize() + Accessories.COUNT; slot++) {
            int inventory = player.getInventory().getContainerSize();
            var stack = slot < inventory ? player.getInventory().getItem(slot) : Accessories.pouch(player).getItem(slot - inventory);
            if (stack.isEmpty()) continue;
            var item = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (item.getNamespace().equals(MaxMod.ID) && (MATERIALS.contains(item.getPath()) || ARTIFACTS.contains(item.getPath())))
                changed |= discover(data, "item/" + item.getPath(), false);
        }
        if (changed) send(player, data);
    }

    static void encounter(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || player.isCreative() || player.isSpectator()) return;
        var type = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType());
        if (!type.getNamespace().equals(MaxMod.ID)) return;
        String id = "entity/" + type.getPath();
        if (archive().stream().noneMatch(entry -> entry.id.equals(id))) return;
        var data = data(player);
        if (discover(data, id, false)) send(player, data);
    }

    static boolean discovered(ServerPlayer p,String id){return data(p).getCompoundOrEmpty("archive").getBooleanOr(id,false);}
    static State snapshot(ServerPlayer player) { return snapshot(data(player)); }

    private static State snapshot(CompoundTag data) {
        var known = data.getCompoundOrEmpty("archive");
        var discoveries = archive().stream().map(ArchiveEntry::id).filter(id -> known.getBooleanOr(id, false)).toList();
        var owned = data.getCompoundOrEmpty("titles");
        var titles = TITLES.stream().map(Title::id).filter(id -> owned.getBooleanOr(id, false)).toList();
        var history = new ArrayList<Entry>();
        int head = data.getIntOr("head", 0);
        for (int offset = 1; offset <= HISTORY_LIMIT; offset++) {
            var event = data.getCompoundOrEmpty("event" + Math.floorMod(head - offset, HISTORY_LIMIT));
            String kind = event.getStringOr("kind", "");
            for (Kind value : Kind.values()) if (value.name().equals(kind))
                history.add(new Entry(value, event.getStringOr("key", ""), event.getIntOr("value", 0), event.getLongOr("when", 0)));
        }
        return new State(discoveries, titles, data.getStringOr("equipped", ""),
                data.getBooleanOr("suffix", false), List.copyOf(history));
    }

    private static void send(ServerPlayer player, CompoundTag data) { PacketDistributor.sendToPlayer(player, snapshot(data)); }
}

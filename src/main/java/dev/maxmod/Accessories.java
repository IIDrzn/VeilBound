package dev.maxmod;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@EventBusSubscriber(modid = MaxMod.ID)
public final class Accessories {
    public static final int FIRST_SLOT = 46;
    public static final int COUNT = 4;
    public static final int INVENTORY_STRIP_WIDTH = 25;
    public static final int MARK = 1, PENDANT = 2, ANKLET = 4, SPEEDSTER = 8;
    public static final int GALE_BRACER = 1 << 4;
    public static final int DRAGON_EARRING = 1 << 5;
    public static final int HALO = 1 << 6;
    public static final int TEMPORAL_CHARM = 1 << 7;
    public static final int SHRINE_TAG = 1 << 8;
    public static final int PUPPET_RING = 1 << 9;
    public static final int SOVEREIGN_HORN = 1 << 10;
    public static final int LOTUS_ANKLET = 1 << 11;
    public static final int MONOCLE = 1 << 12;
    public static final int MOONWALK_SASH = 1 << 13;
    public static final int BLOOD_CHOKER = 1 << 14;
    public static final int CINDER_EMBLEM = 1 << 15;
    public static final int ONI_BEADS = 1 << 16;
    public static final int IRON_ARMLET = 1 << 17;
    public static final int SHADOW_KNOT = 1 << 18;
    public static final int DIVINE_EARRINGS = 1 << 19;
    public static final int MONARCH_CREST = 1 << 20;
    public static final int SPIRIT_GOURD = 1 << 21;
    public static final int SOLAR_WARD=1 << 22;
    public static final int CRYO_SEAL=1 << 23;
    public static final int VERDANT_CHARM=1 << 24;
    public static final int GRAVITY_STABILIZER=1 << 25;
    public static final int METEOR_PROSPECTOR=1 << 26;
    public static final int NEUTRON_BRACE=1 << 27;
    public static final int ASTRAL_LENS=1 << 28;
    public static final int VOID_ANCHOR=1 << 29;
    public static final int SANDEVISTAN=1 << 30;
    public static final int PENDANT_BOW_SLOT = -2;
    static final DeferredRegister<AttachmentType<?>> TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MaxMod.ID);
    private static final java.util.function.Supplier<AttachmentType<Pouch>> POUCH =
            TYPES.register("accessories", () -> AttachmentType.serializable(holder -> new Pouch((Player) holder)).copyOnDeath().build());
    private static final java.util.function.Supplier<AttachmentType<Integer>> WORN =
            TYPES.register("accessory_appearance", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());

    private static final java.util.function.Supplier<AttachmentType<Integer>> SANDE_STATE =
            TYPES.register("sandevistan_active", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());
    public static boolean sandevistanActive(Player player){return player.getData(SANDE_STATE)!=0;}
    static void syncSandevistan(ServerPlayer player,boolean active){int value=active?1:0;if(player.getData(SANDE_STATE)!=value)player.setData(SANDE_STATE,value);}

    private static final java.util.function.Supplier<AttachmentType<Integer>> SPEEDSTER_STATE =
            TYPES.register("speedster_state",()->AttachmentType.builder(()->0).sync(ByteBufCodecs.VAR_INT).build());
    private static final java.util.function.Supplier<AttachmentType<Integer>> SPEEDFORCE =
            TYPES.register("speedforce",()->AttachmentType.builder(()->0).sync(ByteBufCodecs.VAR_INT).build());
    public static int speedforce(Player p){return p.getData(SPEEDFORCE);}
    static void syncSpeedforce(ServerPlayer p,int charge){if(p.getData(SPEEDFORCE)!=charge)p.setData(SPEEDFORCE,charge);}
    public static int speedsterFlags(Player p){return p.getData(SPEEDSTER_STATE)>>>24;}
    public static int speedsterColor(Player p){return p.getData(SPEEDSTER_STATE)&0xffffff;}
    static void syncSpeedster(ServerPlayer p,int flags,int color){int state=(flags<<24)|(color&0xffffff);if(p.getData(SPEEDSTER_STATE)!=state)p.setData(SPEEDSTER_STATE,state);}

    private static final java.util.function.Supplier<AttachmentType<Integer>> SLOT_PROGRESS =
            TYPES.register("slot_progress", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());
    static int syncedSlotMask(Player player){return player.getData(SLOT_PROGRESS);}
    static void syncSlotMask(ServerPlayer player,int mask){if(player.getData(SLOT_PROGRESS)!=mask)player.setData(SLOT_PROGRESS,mask);}

    private static final java.util.function.Supplier<AttachmentType<Integer>> BONUSES =
            TYPES.register("accessory_bonuses", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());

    private static final java.util.function.Supplier<AttachmentType<Integer>> WINDUP =
            TYPES.register("accessory_windup", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());

    static void syncWindup(ServerPlayer player, Spell spell, int actualTicks) {
        int packed = spell == null ? 0 : ((spell.ordinal() + 1) << 12) | Math.clamp(actualTicks, 1, 4095);
        if (player.getData(WINDUP) != packed) player.setData(WINDUP, packed);
    }
    public static int displayedCastTime(Player player, Spell spell, int ticks) {
        int scaled = displayedCastTime(player, ticks);
        int packed = player.getData(WINDUP);
        return scaled <= 0 || (packed >> 12) != spell.ordinal() + 1 ? scaled : packed & 4095;
    }

    static void syncBonuses(ServerPlayer player, int[] totals) {
        int packed = totals[AccessoryRolls.Stat.CASTING_SPEED.ordinal()]
                | totals[AccessoryRolls.Stat.TECHNIQUE_DURATION.ordinal()] << 7
                | totals[AccessoryRolls.Stat.TRANSFORMATION_DURATION.ordinal()] << 14;
        if (player.getData(BONUSES) != packed) player.setData(BONUSES, packed);
    }
    public static int displayedCastTime(Player player, int ticks) {
        return ticks <= 0 ? ticks : Math.max(1, Math.round(ticks / (1f + (player.getData(BONUSES) & 127) / 100f)));
    }
    public static int displayedDuration(Player player, Spell spell, int ticks) {
        if (spell == Spell.MUGETSU || spell == Spell.HOLLOW_REBIRTH || spell == Spell.HOLLOW_REHEARSAL
                || spell.category == Spell.Category.CLASS || ClosedDomains.isDomain(spell)) return ticks;
        int bonus = player.getData(BONUSES) >> (spell.category == Spell.Category.FORMS ? 14 : 7) & 127;
        return ticks <= 0 ? ticks : Math.max(1, Math.round(ticks * (1f + bonus / 100f)));
    }

    private Accessories() {}

    public static Pouch pouch(Player player) { return player.getData(POUCH); }
    public static boolean wearing(Player player, int kind) {
        if(player instanceof ServerPlayer server&&HeavenlyRestriction.active(server))return false;
        int flags = player instanceof ServerPlayer ? pouch(player).flags() : player.getData(WORN);
        return (flags & kind) == kind;
    }

    public static int wornKinds(Player player) {
        return Integer.bitCount(player instanceof ServerPlayer ? pouch(player).flags() : player.getData(WORN));
    }
    public static boolean isSlot(int index) { return index >= FIRST_SLOT && index < FIRST_SLOT + COUNT; }
    public static boolean accepts(ItemStack stack) { return kind(stack) != 0; }

    private static int kind(ItemStack stack) {
        if (stack.is(MaxMod.DISGRACED_MARK.get())) return MARK;
        if (stack.is(MaxMod.QUINCY_PENDANT.get())) return PENDANT;
        if (stack.is(MaxMod.AFTERIMAGE_ANKLET.get())) return ANKLET;
        if (stack.is(MaxMod.SPEEDSTER_RING.get())) return SPEEDSTER;
        if (stack.is(MaxMod.GALE_BRACER.get())) return GALE_BRACER;
        if (stack.is(MaxMod.DRAGON_EARRING.get())) return DRAGON_EARRING;
        if (stack.is(MaxMod.HALO.get())) return HALO;
        if (stack.is(MaxMod.TEMPORAL_CHARM.get())) return TEMPORAL_CHARM;
        if (stack.is(MaxMod.SHRINE_TAG.get())) return SHRINE_TAG;
        if (stack.is(MaxMod.PUPPET_RING.get())) return PUPPET_RING;
        if (stack.is(MaxMod.SOVEREIGN_HORN.get())) return SOVEREIGN_HORN;
        if (stack.is(MaxMod.LOTUS_ANKLET.get())) return LOTUS_ANKLET;
        if (stack.is(MaxMod.MONOCLE.get())) return MONOCLE;
        if (stack.is(MaxMod.MOONWALK_SASH.get())) return MOONWALK_SASH;
        if (stack.is(MaxMod.BLOOD_CHOKER.get())) return BLOOD_CHOKER;
        if (stack.is(MaxMod.CINDER_EMBLEM.get())) return CINDER_EMBLEM;
        if (stack.is(MaxMod.ONI_BEADS.get())) return ONI_BEADS;
        if (stack.is(MaxMod.IRON_ARMLET.get())) return IRON_ARMLET;
        if (stack.is(MaxMod.SHADOW_KNOT.get())) return SHADOW_KNOT;
        if (stack.is(MaxMod.DIVINE_EARRINGS.get())) return DIVINE_EARRINGS;
        if (stack.is(MaxMod.MONARCH_CREST.get())) return MONARCH_CREST;
        if (stack.is(MaxMod.SPIRIT_GOURD.get())) return SPIRIT_GOURD;
        if(stack.is(MaxMod.SOLAR_WARD.get()))return SOLAR_WARD;
        if(stack.is(MaxMod.CRYO_SEAL.get()))return CRYO_SEAL;
        if(stack.is(MaxMod.VERDANT_CHARM.get()))return VERDANT_CHARM;
        if(stack.is(MaxMod.GRAVITY_STABILIZER.get()))return GRAVITY_STABILIZER;
        if(stack.is(MaxMod.METEOR_PROSPECTOR.get()))return METEOR_PROSPECTOR;
        if(stack.is(MaxMod.NEUTRON_BRACE.get()))return NEUTRON_BRACE;
        if(stack.is(MaxMod.ASTRAL_LENS.get()))return ASTRAL_LENS;
        if(stack.is(MaxMod.VOID_ANCHOR.get()))return VOID_ANCHOR;
        if(stack.is(MaxMod.SANDEVISTAN.get()))return SANDEVISTAN;
        return 0;
    }

    public static Slot slot(Player player, int index) {
        return new Slot(pouch(player), index, 181, index == COUNT - 1 ? 142 : 84 + index * 18) {
            @Override public boolean mayPlace(ItemStack stack) { return SlotProgression.accessoryUnlocked(player,index)&&accepts(stack); }
            @Override public int getMaxStackSize() { return 1; }
            @Override public net.minecraft.resources.Identifier getNoItemIcon() {
                return MaxMod.id("container/slot/accessory");
            }
        };
    }

    /** Worn equipment is persistent; the POUCH attachment copies on every death.
     * Do not remove or toss its contents during vanilla death-loot processing.
     * Retain this entry point for the existing AccessoryDeathMixin. */
    public static void drop(Player player, net.minecraft.server.level.ServerLevel level) {
        // Intentionally retained: independent of keepInventory.
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player){SlotProgression.updateAccessories(player);pouch(player).setChanged();}
    }

    @SubscribeEvent
    public static void dimensionChanged(PlayerEvent.PlayerChangedDimensionEvent event) {
        if(event.getEntity() instanceof ServerPlayer player)SlotProgression.updateAccessories(player);
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player){SlotProgression.updateAccessories(player);pouch(player).setChanged();}
    }

 
  
@SubscribeEvent
public static void rollAccessories(
        net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event
) {
    if (!(event.getEntity() instanceof ServerPlayer player)) {
        return;
    }

    SlotProgression.updateAccessories(player);
    var inventory = player.getInventory();

    for (int i = 0; i < inventory.getContainerSize(); i++) {

        ItemStack stack = inventory.getItem(i);

        if (AccessoryRolls.ensureRoll(player, stack)) {
            inventory.setChanged();
        }
    }

    AccessoryRolls.refresh(player);
}
  

@SubscribeEvent
public static void describe(
        net.neoforged.neoforge.event.entity.player.ItemTooltipEvent event
) {
    var stack = event.getItemStack();

    if(AccessoryRolls.armor(stack)||AccessoryRolls.weapon(stack)){
        AccessoryRolls.appendTooltip(stack,event.getToolTip());
        if(CelestialArmor.kind(stack)!=null)event.getToolTip().add(net.minecraft.network.chat.Component.translatable(stack.getItem().getDescriptionId()+".hint").withStyle(net.minecraft.ChatFormatting.GRAY));
        return;
    }
    if (!accepts(stack)) {
        var id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if(id!=null&&(id.getNamespace().equals("maxmod")||id.getNamespace().equals("veil"))){
            String path=id.getPath();
            if(java.util.Set.of("delvers_compass","starfinder","asauchi","garganta_seal","namek_capsule","space_gateway","ss_gate_key","gum_gum_fruit","training_dummy","reveal_test_dummy","replay_crystal","ritual_journal","uchiha_eye","black_flame_totem","magic_iron","magic_netherite","unstable_netherite","soul_steel","magic_chalk","ritual_seal","magic_sensor","magic_relay","magic_redstone_torch","empowered_torch","mana_infused_furnace","storage_seal","irrigation_seal","growth_lantern","animal_call","magic_glowing_berries","magic_leaves","binding_covenant","vow_severance_seal").contains(path))
                event.getToolTip().add(net.minecraft.network.chat.Component.translatable("item.maxmod."+path+".hint").withStyle(net.minecraft.ChatFormatting.GRAY));
            else if(stack.getItem() instanceof BankaiMedallionItem medallion)
                event.getToolTip().add(net.minecraft.network.chat.Component.translatable(medallion.kind()==null?"item.maxmod.medallion_empty.hint":"item.maxmod.medallion_bound.hint").withStyle(net.minecraft.ChatFormatting.GRAY));
        }
        return;
    }

    event.getToolTip().add(
        net.minecraft.network.chat.Component.empty()
    );

    event.getToolTip().add(
        net.minecraft.network.chat.Component.literal("◆ UNIQUE EFFECT")
            .withStyle(
                net.minecraft.ChatFormatting.GOLD,
                net.minecraft.ChatFormatting.BOLD
            )
    );

    event.getToolTip().add(
        net.minecraft.network.chat.Component.translatable(
            stack.getItem().getDescriptionId() + ".hint"
        ).withStyle(net.minecraft.ChatFormatting.GRAY)
    );

    AccessoryRolls.appendTooltip(stack, event.getToolTip());
}



    public static final class Pouch extends SimpleContainer implements ValueIOSerializable {
        private final Player owner;
        private Pouch(Player owner) { super(COUNT); this.owner = owner; }

        int flags() {
            int flags = 0;
            for(int i=0;i<COUNT;i++)if(SlotProgression.accessoryUnlocked(owner,i))flags|=kind(getItem(i));
            return flags;
        }

        @Override public void setChanged() {
    super.setChanged();
    if (owner instanceof ServerPlayer player) {

        AccessoryRolls.refresh(player);

        int flags = flags();
        int previous = player.getData(WORN);
                if (previous == flags) return;
                player.setData(WORN, flags);
                if ((flags & PENDANT) != 0 && (previous & PENDANT) == 0 && !player.isSpectator()) {
                    if (Spellbook.learn(player, Spell.HEILIG_BOGEN))
                        player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                                "message.maxmod.learned", Spell.HEILIG_BOGEN.nameText()), true);
                }
                if ((previous & SPEEDSTER) != 0 && (flags & SPEEDSTER) == 0) CombatControls.clearRingReserve(player);
            }
        }

        @Override public void serialize(ValueOutput output) { ContainerHelper.saveAllItems(output, getItems()); }
        @Override public void deserialize(ValueInput input) { ContainerHelper.loadAllItems(input, getItems()); }
    }
}

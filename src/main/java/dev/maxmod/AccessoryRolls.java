
package dev.maxmod;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;

public final class AccessoryRolls {

    private static final String RARITY_KEY =
            "maxmod_accessory_rarity";

    private static final String VERSION_KEY =
            "maxmod_accessory_version";

    private static final int VERSION = 2;
    private static final String SMITHING_PENDING="veil_smithing_pending", RANK_UPGRADED="veil_rank_upgraded";
    public static final int REINFORCE=1, UPGRADE=2, REROLL=3;
    /** Pure result-preview operation. Random rolls occur only after the material is consumed. */
    public static ItemStack smithingPreview(ItemStack base,int operation){
        if(!rollable(base)||base.getCount()!=1)return ItemStack.EMPTY;
        var data=tag(base);
        if(data.getIntOr(SMITHING_PENDING,0)!=0)return ItemStack.EMPTY;
        boolean rolled=hasRoll(data);
        if(operation==REINFORCE){
            if(rolled||!(armor(base)||weapon(base)))return ItemStack.EMPTY;
        }else if(operation==UPGRADE){
            if(!rolled||data.getBooleanOr(RANK_UPGRADED,false)||rarity(data)==Rarity.MYTHIC_PLUS)return ItemStack.EMPTY;
        }else if(operation==REROLL){
            if(!rolled)return ItemStack.EMPTY;
        }else return ItemStack.EMPTY;
        ItemStack result=base.copy();
        CustomData.update(DataComponents.CUSTOM_DATA,result,t->t.putInt(SMITHING_PENDING,operation));
        return result;
    }

    private AccessoryRolls() {}

    private static final EquipmentSlot[] ARMOR_SLOTS={EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
    public static boolean armor(ItemStack stack){
        if(stack.isEmpty()||Accessories.accepts(stack))return false;
        var equip=stack.get(DataComponents.EQUIPPABLE);
        if(equip==null||!Arrays.asList(ARMOR_SLOTS).contains(equip.slot()))return false;
        if(stack.is(ItemTags.HEAD_ARMOR)||stack.is(ItemTags.CHEST_ARMOR)||stack.is(ItemTags.LEG_ARMOR)||stack.is(ItemTags.FOOT_ARMOR))return true;
        var mods=stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        return mods!=null&&mods.modifiers().stream().anyMatch(e->e.attribute().equals(Attributes.ARMOR)||e.attribute().equals(Attributes.ARMOR_TOUGHNESS));
    }
    public static boolean weapon(ItemStack stack){
        if(stack.isEmpty()||Accessories.accepts(stack)||armor(stack))return false;
        if(stack.is(ItemTags.SWORDS)||stack.is(ItemTags.AXES))return true;
        var item=stack.getItem();
        if(item instanceof net.minecraft.world.item.BowItem||item instanceof net.minecraft.world.item.CrossbowItem
                ||item instanceof net.minecraft.world.item.TridentItem||item instanceof net.minecraft.world.item.MaceItem)return true;
        if(stack.is(ItemTags.PICKAXES)||stack.is(ItemTags.SHOVELS)||stack.is(ItemTags.HOES))return false;
        var mods=stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        return mods!=null&&mods.modifiers().stream().anyMatch(e->e.attribute().equals(Attributes.ATTACK_DAMAGE));
    }
    private static boolean rollable(ItemStack stack){return Accessories.accepts(stack)||armor(stack)||weapon(stack);}

    // =========================
    // RARITY
    // =========================

    public enum Rarity {

        COMMON("Common", ChatFormatting.GRAY, 55.0, 1, 1),
        UNCOMMON("Uncommon", ChatFormatting.GREEN, 25.0, 1, 2),
        RARE("Rare", ChatFormatting.BLUE, 12.0, 2, 2),
        EPIC("Epic", ChatFormatting.LIGHT_PURPLE, 5.5, 2, 3),
        LEGENDARY("Legendary", ChatFormatting.GOLD, 2.0, 3, 4),
        MYTHIC("Mythic", ChatFormatting.RED, 0.5, 4, 5),
        MYTHIC_PLUS("Mythic Plus", ChatFormatting.RED, 0, 4, 5);

        public final String name;
        public final ChatFormatting color;
        public final double chance;
        public final int minStats;
        public final int maxStats;

        Rarity(
                String name,
                ChatFormatting color,
                double chance,
                int minStats,
                int maxStats
        ) {
            this.name = name;
            this.color = color;
            this.chance = chance;
            this.minStats = minStats;
            this.maxStats = maxStats;
        }
    }

    // =========================
    // ATTRIBUTE DEFINITIONS
    // =========================

    public enum Stat {
        MAX_HEALTH(
            "health", "Max Health", false,
            new int[]{1, 2, 3, 4, 6, 8},
            new int[]{2, 4, 6, 8, 10, 14},
            56
        ),

        MOVEMENT_SPEED(
            "movement_speed", "Movement Speed", true,
            new int[]{2, 3, 5, 8, 12, 18},
            new int[]{4, 7, 10, 15, 20, 25},
            60
        ),

        ATTACK_DAMAGE(
            "attack_damage", "Attack Damage", false,
            new int[]{1, 1, 1, 2, 3, 4},
            new int[]{1, 2, 3, 3, 4, 5},
            20
        ),

        ATTACK_SPEED(
            "attack_speed", "Attack Speed", true,
            new int[]{2, 3, 5, 8, 12, 18},
            new int[]{4, 7, 10, 15, 20, 25},
            60
        ),

        ARMOR(
            "armor", "Armor", false,
            new int[]{1, 1, 2, 2, 3, 4},
            new int[]{1, 2, 3, 4, 5, 6},
            24
        ),

        
        KNOCKBACK_RESISTANCE(
            "knockback_resistance", "Knockback Resistance", true,
            new int[]{2, 3, 5, 8, 12, 18},
            new int[]{4, 7, 10, 15, 20, 25},
            60
        ),

        
        COOLDOWN_REDUCTION(
    "cooldown_reduction", "Technique Cooldowns", true,
    new int[]{2, 4, 6, 10, 15, 20},
    new int[]{4, 7, 10, 15, 25, 30},
    50
),

TECHNIQUE_DAMAGE(
    "technique_damage", "Technique Damage", true,
    new int[]{2, 3, 5, 8, 12, 18},
    new int[]{3, 6, 10, 15, 20, 25},
    60
),

        ARMOR_TOUGHNESS("armor_toughness", "Armor Toughness", false, new int[]{1, 1, 2, 2, 3, 4}, new int[]{1, 2, 3, 3, 4, 6}, 16),
        JUMP_STRENGTH("jump_strength", "Jump Strength", true, new int[]{2, 3, 5, 8, 12, 18}, new int[]{4, 7, 10, 15, 20, 25}, 50),
        MINING_SPEED("mining_speed", "Mining Speed", true, new int[]{3, 5, 8, 10, 15, 20}, new int[]{5, 8, 12, 18, 25, 35}, 75),
        BLOCK_REACH("block_reach", "Block Reach", false, new int[]{1, 2, 3, 4, 5, 8}, new int[]{2, 3, 5, 6, 8, 12}, 20),
        ENTITY_REACH("entity_reach", "Entity Reach", false, new int[]{1, 1, 2, 3, 4, 6}, new int[]{2, 3, 4, 5, 6, 10}, 15),
        LUCK("luck", "Luck", false, new int[]{1, 1, 2, 2, 3, 4}, new int[]{1, 2, 3, 4, 4, 5}, 15),
        CASTING_SPEED("casting_speed", "Casting Speed", true, new int[]{2, 3, 5, 8, 10, 15}, new int[]{3, 5, 8, 12, 16, 20}, 40),
        TECHNIQUE_DURATION("technique_duration", "Technique Duration", true, new int[]{2, 4, 6, 10, 15, 20}, new int[]{4, 7, 10, 15, 20, 25}, 40),
        PROJECTILE_SPEED("projectile_speed", "Projectile Speed", true, new int[]{5, 8, 10, 15, 20, 25}, new int[]{8, 12, 16, 20, 25, 30}, 60),
        TECHNIQUE_RANGE("technique_range", "Technique Range", true, new int[]{2, 3, 5, 8, 12, 18}, new int[]{4, 7, 10, 15, 20, 25}, 40),
        TECHNIQUE_RADIUS("technique_radius", "Technique Radius", true, new int[]{2, 3, 5, 8, 10, 15}, new int[]{3, 5, 8, 12, 15, 20}, 35),
        TRANSFORMATION_DURATION("transformation_duration", "Transformation Duration", true, new int[]{2, 3, 5, 8, 10, 15}, new int[]{3, 5, 8, 12, 15, 20}, 30),
        HEALING_EFFECTIVENESS("healing_effectiveness", "Healing Effectiveness", true, new int[]{2, 3, 5, 8, 10, 15}, new int[]{3, 5, 8, 12, 16, 20}, 50),
        SPIRITUAL_RESISTANCE("spiritual_resistance", "Spiritual Resistance", true, new int[]{2, 3, 5, 8, 10, 15}, new int[]{3, 5, 8, 12, 16, 20}, 35),
        CONSTRUCT_DURATION("construct_duration", "Construct Duration", true, new int[]{3, 5, 8, 10, 15, 20}, new int[]{5, 8, 12, 18, 25, 30}, 50),
        CONSTRUCT_STRENGTH("construct_strength", "Construct Strength", true, new int[]{2, 3, 5, 8, 12, 18}, new int[]{4, 7, 10, 15, 20, 25}, 50);
        public final String key, displayName;
        public final boolean percentage;
        public final int[] minimum, maximum;
        public final int cap;
        Stat(String key, String displayName, boolean percentage, int[] minimum, int[] maximum, int cap) {
            this.key = key; this.displayName = displayName; this.percentage = percentage;
            this.minimum = minimum; this.maximum = maximum; this.cap = cap;
        }
        public String dataKey() { return "maxmod_accessory_" + key; }
        public int min(Rarity rarity) { return minimum[Math.min(rarity.ordinal(),minimum.length-1)]+(rarity==Rarity.MYTHIC_PLUS?1:0); }
        public int max(Rarity rarity) { return maximum[Math.min(rarity.ordinal(),maximum.length-1)]+(rarity==Rarity.MYTHIC_PLUS?1:0); }
        public boolean reach() { return this == BLOCK_REACH || this == ENTITY_REACH; }
        public boolean physical() { return switch (this) {
            case MAX_HEALTH, MOVEMENT_SPEED, ATTACK_DAMAGE, ATTACK_SPEED, ARMOR, KNOCKBACK_RESISTANCE,
                 ARMOR_TOUGHNESS, JUMP_STRENGTH, MINING_SPEED, BLOCK_REACH, ENTITY_REACH, LUCK -> true;
            default -> false;
        }; }
    }

    private static net.minecraft.nbt.CompoundTag tag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new net.minecraft.nbt.CompoundTag() : data.copyTag();
    }
    private static boolean hasRoll(net.minecraft.nbt.CompoundTag tag) {
        return tag.getIntOr(VERSION_KEY, 0) >= VERSION && tag.contains(RARITY_KEY);
    }
    public static boolean hasRoll(ItemStack stack) { return hasRoll(tag(stack)); }
    private static Rarity rarity(net.minecraft.nbt.CompoundTag tag) {
        try { return Rarity.valueOf(tag.getStringOr(RARITY_KEY, "COMMON")); }
        catch (IllegalArgumentException ex) { return Rarity.COMMON; }
    }
    public static Rarity rarity(ItemStack stack) { return rarity(tag(stack)); }
    private static int value(net.minecraft.nbt.CompoundTag tag, Stat stat) {
        // Rolls are immutable; new configuration ranges only affect future generation.
        return Math.clamp(tag.getIntOr(stat.dataKey(), 0), 0, 1000);
    }
    public static int value(ItemStack stack, Stat stat) { return value(tag(stack), stat); }
    public static int health(ItemStack stack) { return value(stack, Stat.MAX_HEALTH); }
    private static Rarity rollRarity(ServerPlayer player) {
        double sum = 0;
        for (Rarity candidate : Rarity.values()) if(candidate!=Rarity.MYTHIC_PLUS)sum += AccessoryBalance.weight(candidate);
        if (sum <= 0) return Rarity.COMMON;
        double roll = player.getRandom().nextDouble() * sum;
        for (Rarity candidate : Rarity.values()) {
            if(candidate==Rarity.MYTHIC_PLUS)continue;
            roll -= AccessoryBalance.weight(candidate);
            if (roll < 0) return candidate;
        }
        return Rarity.COMMON;
    }
    private static boolean colorName(ItemStack stack, Rarity rarity) {
        Component name = Component.translatable(stack.getItem().getDescriptionId()).withStyle(rarity.color);
        if (name.equals(stack.get(DataComponents.ITEM_NAME))) return false;
        // ITEM_NAME is the default name; an anvil CUSTOM_NAME is untouched.
        stack.set(DataComponents.ITEM_NAME, name);
        return true;
    }
    private static java.util.Set<Stat> preferred(ItemStack stack) {
        if(weapon(stack))return java.util.Set.of(Stat.ATTACK_DAMAGE,Stat.ATTACK_SPEED,Stat.TECHNIQUE_DAMAGE,Stat.TECHNIQUE_RANGE);
        if (stack.is(MaxMod.DISGRACED_MARK.get())) return java.util.Set.of(Stat.ATTACK_DAMAGE, Stat.ATTACK_SPEED, Stat.TECHNIQUE_DAMAGE, Stat.SPIRITUAL_RESISTANCE);
        if (stack.is(MaxMod.GALE_BRACER.get())) return java.util.Set.of(Stat.MOVEMENT_SPEED, Stat.JUMP_STRENGTH, Stat.COOLDOWN_REDUCTION);
        if (stack.is(MaxMod.DRAGON_EARRING.get())) return java.util.Set.of(Stat.TECHNIQUE_DAMAGE, Stat.ATTACK_DAMAGE, Stat.PROJECTILE_SPEED);
        if (stack.is(MaxMod.HALO.get())) return java.util.Set.of(Stat.ARMOR, Stat.SPIRITUAL_RESISTANCE, Stat.MAX_HEALTH);
        if (stack.is(MaxMod.TEMPORAL_CHARM.get())) return java.util.Set.of(Stat.COOLDOWN_REDUCTION, Stat.CASTING_SPEED, Stat.TECHNIQUE_DURATION);
        if (stack.is(MaxMod.SHRINE_TAG.get())) return java.util.Set.of(Stat.TECHNIQUE_DURATION, Stat.TECHNIQUE_RADIUS, Stat.SPIRITUAL_RESISTANCE);
        if (stack.is(MaxMod.PUPPET_RING.get())) return java.util.Set.of(Stat.CONSTRUCT_DURATION, Stat.CONSTRUCT_STRENGTH, Stat.TECHNIQUE_RANGE);
        if (stack.is(MaxMod.SOVEREIGN_HORN.get())) return java.util.Set.of(Stat.TRANSFORMATION_DURATION, Stat.TECHNIQUE_DAMAGE, Stat.SPIRITUAL_RESISTANCE);
        if (stack.is(MaxMod.LOTUS_ANKLET.get())) return java.util.Set.of(Stat.HEALING_EFFECTIVENESS, Stat.TECHNIQUE_DURATION, Stat.COOLDOWN_REDUCTION);
        if (stack.is(MaxMod.MONOCLE.get())) return java.util.Set.of(Stat.LUCK, Stat.TECHNIQUE_RANGE, Stat.CASTING_SPEED);
        if (stack.is(MaxMod.MOONWALK_SASH.get())) return java.util.Set.of(Stat.MOVEMENT_SPEED, Stat.JUMP_STRENGTH, Stat.TECHNIQUE_DURATION);
        if (stack.is(MaxMod.BLOOD_CHOKER.get())) return java.util.Set.of(Stat.TECHNIQUE_DAMAGE, Stat.HEALING_EFFECTIVENESS, Stat.TECHNIQUE_DURATION);
        if (stack.is(MaxMod.CINDER_EMBLEM.get())) return java.util.Set.of(Stat.TECHNIQUE_DAMAGE, Stat.TECHNIQUE_DURATION, Stat.TECHNIQUE_RADIUS);
        if (stack.is(MaxMod.ONI_BEADS.get())) return java.util.Set.of(Stat.KNOCKBACK_RESISTANCE, Stat.SPIRITUAL_RESISTANCE, Stat.ARMOR_TOUGHNESS);
        if (stack.is(MaxMod.IRON_ARMLET.get())) return java.util.Set.of(Stat.ARMOR, Stat.ARMOR_TOUGHNESS, Stat.MAX_HEALTH);
        if (stack.is(MaxMod.SHADOW_KNOT.get())) return java.util.Set.of(Stat.CONSTRUCT_DURATION, Stat.CONSTRUCT_STRENGTH, Stat.COOLDOWN_REDUCTION);
        if (stack.is(MaxMod.DIVINE_EARRINGS.get())) return java.util.Set.of(Stat.TRANSFORMATION_DURATION, Stat.CASTING_SPEED, Stat.TECHNIQUE_DAMAGE);
        if (stack.is(MaxMod.MONARCH_CREST.get())) return java.util.Set.of(Stat.TRANSFORMATION_DURATION, Stat.MAX_HEALTH, Stat.SPIRITUAL_RESISTANCE);
        if (stack.is(MaxMod.SPIRIT_GOURD.get())) return java.util.Set.of(Stat.HEALING_EFFECTIVENESS, Stat.MAX_HEALTH, Stat.SPIRITUAL_RESISTANCE);
        if(stack.is(MaxMod.SOLAR_WARD.get()))return java.util.Set.of(Stat.ARMOR,Stat.SPIRITUAL_RESISTANCE,Stat.MAX_HEALTH);
        if(stack.is(MaxMod.CRYO_SEAL.get()))return java.util.Set.of(Stat.MOVEMENT_SPEED,Stat.SPIRITUAL_RESISTANCE,Stat.ARMOR_TOUGHNESS);
        if(stack.is(MaxMod.VERDANT_CHARM.get()))return java.util.Set.of(Stat.MOVEMENT_SPEED,Stat.HEALING_EFFECTIVENESS,Stat.JUMP_STRENGTH);
        if(stack.is(MaxMod.GRAVITY_STABILIZER.get()))return java.util.Set.of(Stat.KNOCKBACK_RESISTANCE,Stat.JUMP_STRENGTH,Stat.MOVEMENT_SPEED);
        if(stack.is(MaxMod.METEOR_PROSPECTOR.get()))return java.util.Set.of(Stat.MINING_SPEED,Stat.LUCK,Stat.BLOCK_REACH);
        if(stack.is(MaxMod.NEUTRON_BRACE.get()))return java.util.Set.of(Stat.KNOCKBACK_RESISTANCE,Stat.ARMOR,Stat.ARMOR_TOUGHNESS);
        if(stack.is(MaxMod.ASTRAL_LENS.get()))return java.util.Set.of(Stat.LUCK,Stat.TECHNIQUE_RANGE,Stat.SPIRITUAL_RESISTANCE);
        if(stack.is(MaxMod.VOID_ANCHOR.get()))return java.util.Set.of(Stat.MAX_HEALTH,Stat.ARMOR_TOUGHNESS,Stat.KNOCKBACK_RESISTANCE);
        if(stack.is(MaxMod.SANDEVISTAN.get()))return java.util.Set.of(Stat.MOVEMENT_SPEED,Stat.MAX_HEALTH,Stat.CASTING_SPEED);
        return java.util.Set.of();
    }
    private static Stat weightedStat(ServerPlayer player, ItemStack stack, List<Stat> available) {
        var preferred = preferred(stack);
        int weight = AccessoryBalance.preferredWeight();
        int sum = 0;
        for (Stat stat : available) sum += preferred.contains(stat) ? weight : 1;
        int pick = player.getRandom().nextInt(sum);
        for (int i = 0; i < available.size(); i++) {
            pick -= preferred.contains(available.get(i)) ? weight : 1;
            if (pick < 0) return available.remove(i);
        }
        throw new IllegalStateException("Empty accessory roll selection");
    }
    public static boolean ensureRoll(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty() || !rollable(stack)) return false;
        var old = tag(stack);
        int operation=old.getIntOr(SMITHING_PENDING,0);
        boolean rolledBefore=hasRoll(old);
        boolean legacy=old.contains(RARITY_KEY)&&old.contains(Stat.MAX_HEALTH.dataKey());
        if(operation==0&&rolledBefore)return colorName(stack,rarity(old));
        // Only accessories auto-roll. Previously rolled armor/weapons remain intact.
        if(operation==0&&!legacy&&!Accessories.accepts(stack))return false;
        if(operation==REINFORCE&&rolledBefore||operation==UPGRADE&&(!rolledBefore||old.getBooleanOr(RANK_UPGRADED,false)||rarity(old)==Rarity.MYTHIC_PLUS)
                ||operation==REROLL&&!rolledBefore||operation<0||operation>REROLL){
            CustomData.update(DataComponents.CUSTOM_DATA,stack,t->t.remove(SMITHING_PENDING));return true;
        }
        Rarity prior=rarity(old);
        Rarity selected=operation==UPGRADE?Rarity.values()[prior.ordinal()+1]:
                operation==REROLL||legacy?prior:rollRarity(player);
        int count=selected.minStats+player.getRandom().nextInt(selected.maxStats-selected.minStats+1);
        boolean armor=armor(stack);
        var available=new ArrayList<>(Arrays.asList(Stat.values()));
        var rolled=new EnumMap<Stat,Integer>(Stat.class);
        if(operation==UPGRADE){
            for(Stat stat:Stat.values()){
                int amount=value(old,stat);if(amount<=0)continue;
                int min=AccessoryBalance.min(stat,selected),max=AccessoryBalance.max(stat,selected);
                if(armor){min=Math.max(1,(min+1)/2);max=Math.max(1,(max+1)/2);}
                int upgraded=selected==Rarity.MYTHIC_PLUS?amount+1:Math.max(amount,Math.min(max,Math.max(min,amount+1)));
                rolled.put(stat,Math.min(1000,upgraded));available.remove(stat);
            }
            count=Math.max(rolled.size(),selected.minStats);
        }else if(operation==0&&legacy&&value(old,Stat.MAX_HEALTH)>0){
            rolled.put(Stat.MAX_HEALTH,value(old,Stat.MAX_HEALTH));available.remove(Stat.MAX_HEALTH);
        }
        while(rolled.size()<count&&!available.isEmpty()){
            Stat stat=weightedStat(player,stack,available);
            int min=AccessoryBalance.min(stat,selected),max=AccessoryBalance.max(stat,selected);
            int amount=min+player.getRandom().nextInt(max-min+1);
            rolled.put(stat,armor?Math.max(1,(amount+1)/2):amount);
        }
        CustomData.update(DataComponents.CUSTOM_DATA,stack,data->{
            data.remove(SMITHING_PENDING);
            data.putInt(VERSION_KEY,VERSION);
            data.putString(RARITY_KEY,selected.name());
            if(operation==UPGRADE)data.putBoolean(RANK_UPGRADED,true);
            for(Stat stat:Stat.values())data.putInt(stat.dataKey(),rolled.getOrDefault(stat,0));
        });
        colorName(stack,selected);return true;
    }
    public static void appendTooltip(ItemStack stack, List<Component> tooltip) {
        if (!rollable(stack)) return;
        String type=armor(stack)?"Armor":weapon(stack)?"Weapon":"Accessory";
        var data = tag(stack);
        int operation=data.getIntOr(SMITHING_PENDING,0);
        if(operation!=0){
            tooltip.add(Component.literal(switch(operation){case REINFORCE->"Magic reinforcement — roll on claim";case UPGRADE->"Rarity upgrade — one rank on claim";default->"Stat reroll — same rarity on claim";}).withStyle(ChatFormatting.AQUA));
            return;
        }
        if (!hasRoll(data)) {
            tooltip.add(Component.literal("◆ Unrolled "+type).withStyle(ChatFormatting.DARK_GRAY));
            return;
        }
        Rarity rarity = rarity(data);
        if (!tooltip.isEmpty()) tooltip.set(0, tooltip.get(0).copy().withStyle(rarity.color));
        tooltip.add(Component.empty());
        tooltip.add(Component.literal("✦ " + rarity.name.toUpperCase(java.util.Locale.ROOT) + " "+type.toUpperCase(java.util.Locale.ROOT)+" ✦")
                .withStyle(rarity.color, ChatFormatting.BOLD));
        tooltip.add(Component.literal("────────────────").withStyle(ChatFormatting.DARK_GRAY));
        if(data.getBooleanOr(RANK_UPGRADED,false))tooltip.add(Component.literal("Rarity upgrade used").withStyle(ChatFormatting.GOLD));
        if(weapon(stack))tooltip.add(Component.literal("Rolled bonuses active in main hand only").withStyle(ChatFormatting.GRAY));
        for (boolean physical : new boolean[]{true, false}) {
            boolean heading = false;
            for (Stat stat : Stat.values()) {
                int amount = value(data, stat);
                if (amount <= 0 || stat.physical() != physical) continue;
                if (!heading) {
                    tooltip.add(Component.literal(physical ? "Physical Attributes" : "Supernatural Attributes")
                            .withStyle(physical ? ChatFormatting.GRAY : ChatFormatting.LIGHT_PURPLE, ChatFormatting.ITALIC));
                    heading = true;
                }
                tooltip.add(statLine(stat, amount));
            }
        }
        tooltip.add(Component.literal("────────────────").withStyle(ChatFormatting.DARK_GRAY));
    }
    private static Component statLine(Stat stat, int amount) {
        String sign = stat == Stat.COOLDOWN_REDUCTION ? "-" : "+";
        String number = stat.reach() ? String.format(java.util.Locale.ROOT, "%.1f", amount / 10.0) : Integer.toString(amount);
        String symbol = switch (stat) {
            case MAX_HEALTH, HEALING_EFFECTIVENESS -> "♥";
            case MOVEMENT_SPEED, ATTACK_SPEED, CASTING_SPEED, PROJECTILE_SPEED -> "»";
            case TECHNIQUE_DAMAGE, TECHNIQUE_RADIUS, TECHNIQUE_RANGE -> "✦";
            default -> "◆";
        };
        return Component.literal(symbol + " " + sign + number + (stat.percentage ? "%" : "") + " " + stat.displayName)
                .withStyle(statColor(stat));
    }
    public static ChatFormatting statColor(Stat stat) {
        return switch (stat) {
            case MAX_HEALTH, HEALING_EFFECTIVENESS -> ChatFormatting.GREEN;
            case MOVEMENT_SPEED, JUMP_STRENGTH, PROJECTILE_SPEED, CASTING_SPEED -> ChatFormatting.AQUA;
            case ATTACK_DAMAGE -> ChatFormatting.RED;
            case ATTACK_SPEED, MINING_SPEED, LUCK -> ChatFormatting.YELLOW;
            case ARMOR, ARMOR_TOUGHNESS -> ChatFormatting.BLUE;
            case KNOCKBACK_RESISTANCE, SPIRITUAL_RESISTANCE -> ChatFormatting.DARK_AQUA;
            case COOLDOWN_REDUCTION, TECHNIQUE_DURATION, TRANSFORMATION_DURATION -> ChatFormatting.LIGHT_PURPLE;
            case TECHNIQUE_DAMAGE, CONSTRUCT_STRENGTH -> ChatFormatting.GOLD;
            default -> ChatFormatting.WHITE;
        };
    }
    private static int[] totals(ServerPlayer player, boolean roll) {
        int[] totals = new int[Stat.values().length];
        if (player.isSpectator()) return totals;
        var counted = new HashSet<Item>();
        for (int i = 0; i < Accessories.COUNT; i++) {
            if(!SlotProgression.accessoryUnlocked(player,i))continue;
            ItemStack stack = Accessories.pouch(player).getItem(i);
            if (!Accessories.accepts(stack)) continue;
            if (roll) ensureRoll(player, stack);
            var data = tag(stack);
            if (!hasRoll(data) || !counted.add(stack.getItem())) continue;
            for (Stat stat : Stat.values()) totals[stat.ordinal()] += value(data, stat);
        }
        for(EquipmentSlot slot:ARMOR_SLOTS){
            ItemStack stack=player.getItemBySlot(slot);
            if(!armor(stack)||stack.get(DataComponents.EQUIPPABLE).slot()!=slot)continue;
            if(roll&&ensureRoll(player,stack))player.getInventory().setChanged();
            var data=tag(stack);
            if(!hasRoll(data))continue;
            for(Stat stat:Stat.values())totals[stat.ordinal()]+=value(data,stat);
        }
        ItemStack held=player.getMainHandItem();
        if(weapon(held)){
            if(roll&&ensureRoll(player,held))player.getInventory().setChanged();
            var data=tag(held);
            if(hasRoll(data))for(Stat stat:Stat.values())totals[stat.ordinal()]+=value(data,stat);
        }
        for (Stat stat : Stat.values()) totals[stat.ordinal()] = Math.min(totals[stat.ordinal()], AccessoryBalance.cap(stat));
        return totals;
    }
    public static int total(ServerPlayer player, Stat stat) {
        if (player.isSpectator()) return 0;
        int total = 0;
        var counted = new HashSet<Item>();
        for (int i = 0; i < Accessories.COUNT; i++) {
            if(!SlotProgression.accessoryUnlocked(player,i))continue;
            var stack = Accessories.pouch(player).getItem(i);
            if (!Accessories.accepts(stack)) continue;
            var data = tag(stack);
            if (hasRoll(data) && counted.add(stack.getItem())) total += value(data, stat);
        }
        for(EquipmentSlot slot:ARMOR_SLOTS){
            ItemStack stack=player.getItemBySlot(slot);
            if(!armor(stack)||stack.get(DataComponents.EQUIPPABLE).slot()!=slot)continue;
            var data=tag(stack);if(hasRoll(data))total+=value(data,stat);
        }
        ItemStack held=player.getMainHandItem();
        if(weapon(held)){var data=tag(held);if(hasRoll(data))total+=value(data,stat);}
        return Math.min(total, AccessoryBalance.cap(stat));
    }
    public static float multiplier(ServerPlayer player, Stat stat) { return 1f + total(player, stat) / 100f; }
    public static float techniqueDamageMultiplier(ServerPlayer player) { return multiplier(player, Stat.TECHNIQUE_DAMAGE); }
    public static int reduceCooldown(ServerPlayer player, int ticks) {
        return ticks <= 0 ? ticks : Math.max(1, Math.round(ticks * (1f - total(player, Stat.COOLDOWN_REDUCTION) / 100f)));
    }
    public static int castTime(ServerPlayer player, int ticks) { return ticks <= 0 ? ticks : BindingVow.charge(player, Math.max(1, Math.round(ticks / (multiplier(player, Stat.CASTING_SPEED) * (player.hasEffect(MaxMod.SWIFT_CASTING_EFFECT)?1.15f+.10f*player.getEffect(MaxMod.SWIFT_CASTING_EFFECT).getAmplifier():1f))))); }
    public static int extend(ServerPlayer player, Stat stat, int ticks) { return ticks <= 0 ? ticks : Math.max(1, Math.round(ticks * multiplier(player, stat) * (stat==Stat.TRANSFORMATION_DURATION&&BindingVow.has(player,VowKind.SPIRITUAL_DEVOTION)?1.25f:1f))); }
    public static double range(ServerPlayer player, double distance) { return distance * multiplier(player, Stat.TECHNIQUE_RANGE) * FormRuntime.coverage(player); }
    public static double radius(ServerPlayer player, double distance) { return BindingVow.radius(player,distance * multiplier(player, Stat.TECHNIQUE_RADIUS) * FormRuntime.coverage(player)); }
    public static int projectileLife(ServerPlayer player, int ticks) {
        return ticks <= 0 ? ticks : Math.max(1, Math.round(ticks * multiplier(player, Stat.TECHNIQUE_RANGE) / multiplier(player, Stat.PROJECTILE_SPEED)));
    }
    public static float heal(ServerPlayer player, float amount) { return amount * multiplier(player, Stat.HEALING_EFFECTIVENESS); }
    public static void refresh(ServerPlayer player) {
        int[] totals = totals(player, true);
        for (Stat stat : Stat.values()) if (stat.physical()) apply(player, stat, totals[stat.ordinal()]);
        Accessories.syncBonuses(player, totals);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }
    private static void apply(ServerPlayer player, Stat stat, int amount) {
        var attribute = player.getAttribute(switch (stat) {
            case MAX_HEALTH -> Attributes.MAX_HEALTH;
            case MOVEMENT_SPEED -> Attributes.MOVEMENT_SPEED;
            case ATTACK_DAMAGE -> Attributes.ATTACK_DAMAGE;
            case ATTACK_SPEED -> Attributes.ATTACK_SPEED;
            case ARMOR -> Attributes.ARMOR;
            case KNOCKBACK_RESISTANCE -> Attributes.KNOCKBACK_RESISTANCE;
            case ARMOR_TOUGHNESS -> Attributes.ARMOR_TOUGHNESS;
            case JUMP_STRENGTH -> Attributes.JUMP_STRENGTH;
            case MINING_SPEED -> Attributes.BLOCK_BREAK_SPEED;
            case BLOCK_REACH -> Attributes.BLOCK_INTERACTION_RANGE;
            case ENTITY_REACH -> Attributes.ENTITY_INTERACTION_RANGE;
            case LUCK -> Attributes.LUCK;
            default -> throw new IllegalArgumentException("Not a native attribute: " + stat);
        });
        if (attribute == null) return;
        var id = MaxMod.id("accessory_bonus_" + stat.key);
        double modifierAmount = stat.reach() ? amount / 10.0 : stat.percentage ? amount / 100.0 : amount;
        var operation = switch (stat) {
            case MOVEMENT_SPEED, ATTACK_SPEED, JUMP_STRENGTH, MINING_SPEED -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
            default -> AttributeModifier.Operation.ADD_VALUE;
        };
        var previous = attribute.getModifier(id);
        if (previous != null && previous.amount() == modifierAmount && previous.operation() == operation) return;
        if (previous == null && amount == 0) return;
        attribute.removeModifier(id);
        if (amount > 0) attribute.addTransientModifier(new AttributeModifier(id, modifierAmount, operation));
    }
}

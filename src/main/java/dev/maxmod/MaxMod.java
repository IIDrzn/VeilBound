package dev.maxmod;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(MaxMod.ID)
public final class MaxMod {
    static net.minecraft.world.phys.Vec3 rgbVector(int rgb) {
        return new net.minecraft.world.phys.Vec3((rgb >> 16 & 255) / 255.0, (rgb >> 8 & 255) / 255.0, (rgb & 255) / 255.0);
    }

    public static final String ID = "maxmod";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final java.util.List<DeferredItem<DragonBallItem>> DRAGON_BALLS = new java.util.ArrayList<>();
    static final DeferredItem<SpaceGatewayItem> SPACE_GATEWAY=ITEMS.registerItem("space_gateway",SpaceGatewayItem::new,p->p.stacksTo(1));
    private static final java.util.List<DeferredItem<Item>> SUPER_DRAGON_BALLS=new java.util.ArrayList<>();
    static Item superBall(int star){return SUPER_DRAGON_BALLS.get(star-1).get();}
    static {for(int i=1;i<=7;i++)SUPER_DRAGON_BALLS.add(ITEMS.registerSimpleItem("super_dragon_ball_"+i,p->p.stacksTo(1)));}
    static final DeferredItem<DragonGateKeyItem> SS_GATE_KEY = ITEMS.registerItem("ss_gate_key", DragonGateKeyItem::new, p -> p.stacksTo(1));
    static Item dragonBall(DragonWishes.Dragon dragon,int star){return DRAGON_BALLS.get(dragon.ordinal()*7+star-1).get();}
    static {
        for(var dragon:java.util.List.of(DragonWishes.Dragon.EARTH,DragonWishes.Dragon.NAMEK))for(int i=1;i<=7;i++){
            final int star=i;String name=(dragon==DragonWishes.Dragon.EARTH?"earth":"namek")+"_dragon_ball_"+star;
            DRAGON_BALLS.add(ITEMS.registerItem(name,p->new DragonBallItem(p,dragon,star),p->p.stacksTo(1)));
        }
    }
    private static final DeferredItem<LostBadgeItem> LOST_BADGE = ITEMS.register("lost_badge",
            () -> new LostBadgeItem(new Item.Properties().stacksTo(1)
                    .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id("lost_badge")))));
    private static final DeferredRegister<net.minecraft.world.inventory.MenuType<?>> MENUS=DeferredRegister.create(Registries.MENU,ID);
    public static final java.util.function.Supplier<net.minecraft.world.inventory.MenuType<ManaFurnaceMenu>> MANA_FURNACE_MENU=MENUS.register("mana_infused_furnace",()->new net.minecraft.world.inventory.MenuType<>(ManaFurnaceMenu::new,net.minecraft.world.flag.FeatureFlags.DEFAULT_FLAGS));
    private static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.MOB_EFFECT, ID);
    private static final DeferredRegister<net.minecraft.world.item.alchemy.Potion> POTIONS =
            DeferredRegister.create(Registries.POTION, ID);
    static final Holder<MobEffect> COOLDOWN_REFRESH = EFFECTS.register("cooldown_refresh",CooldownPotionEffect::new);
    static final Holder<net.minecraft.world.item.alchemy.Potion> COOLDOWN_POTION = POTIONS.register("cooldown", () ->
            new net.minecraft.world.item.alchemy.Potion("cooldown",new net.minecraft.world.effect.MobEffectInstance(COOLDOWN_REFRESH,1)));
    static final Holder<MobEffect> SPIRITUAL_RESISTANCE_EFFECT=EFFECTS.register("spiritual_resistance",()->new MagicEffect(0x69b9ce));
    static final Holder<MobEffect> SWIFT_CASTING_EFFECT=EFFECTS.register("swift_casting",()->new MagicEffect(0xe8ba6b));
    static final Holder<net.minecraft.world.item.alchemy.Potion> SPIRITUAL_RESISTANCE_POTION=POTIONS.register("spiritual_resistance",()->new net.minecraft.world.item.alchemy.Potion("spiritual_resistance",new net.minecraft.world.effect.MobEffectInstance(SPIRITUAL_RESISTANCE_EFFECT,2400)));
    static final Holder<net.minecraft.world.item.alchemy.Potion> SWIFT_CASTING_POTION=POTIONS.register("swift_casting",()->new net.minecraft.world.item.alchemy.Potion("swift_casting",new net.minecraft.world.effect.MobEffectInstance(SWIFT_CASTING_EFFECT,2400)));
    public static final Holder<MobEffect> LAVA_WALKING =
            EFFECTS.register("lava_walking", () -> new MagicEffect(0xff572d));
    public static final Holder<MobEffect> FLOWING_SCALES_EFFECT=EFFECTS.register("flowing_red_scales",()->new MagicEffect(0xd83755));
    public static final Holder<MobEffect> HARDENED_BLOOD_EFFECT=EFFECTS.register("hardened_blood",()->new MagicEffect(0xb52548));
    public static final Holder<MobEffect> BLOOD_COATED_EFFECT=EFFECTS.register("blood_coated",()->new MobEffect(MobEffectCategory.HARMFUL,0xa82b48){});
    static final Holder<MobEffect> BLACK_FLAME_BURNING = EFFECTS.register("black_flame_burning",
            () -> new MobEffect(net.minecraft.world.effect.MobEffectCategory.HARMFUL, 0x803aba) {});
    static final Holder<MobEffect> SHOCK = EFFECTS.register("shock",
            () -> new MobEffect(MobEffectCategory.HARMFUL, 0x83d1ff) {}
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("shock"), -.15,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    public static final Holder<MobEffect> WATER_WALKING =
            EFFECTS.register("water_walking", () -> new MagicEffect(0x53c7eb));
    public static final Holder<MobEffect> AIR_WALKING =
            EFFECTS.register("air_walking", () -> new MagicEffect(0xc0eee5));
    public static final Holder<MobEffect> WIND_SILENCE =
            EFFECTS.register("wind_silence", () -> new MagicEffect(0xb7cbda));
    public static final Holder<MobEffect> REVERSED_GRAVITY =
            EFFECTS.register("reversed_gravity", () -> new MagicEffect(0xa98aff));
    static final Holder<MobEffect> BLACK_FLASH_FOCUS =
            EFFECTS.register("black_flash_focus", () -> new MagicEffect(0xd73951)
                    .addAttributeModifier(Attributes.MOVEMENT_SPEED, id("black_flash_focus"), .08,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_DAMAGE, id("black_flash_focus"), .08,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                    .addAttributeModifier(Attributes.ATTACK_SPEED, id("black_flash_focus"), .08,
                            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, "veil");
    public static final java.util.function.Supplier<EntityType<VeilEcho>> VEIL_ECHO =
            ENTITIES.register("veil_echo", () -> EntityType.Builder.of(VeilEcho::new, MobCategory.MONSTER)
                    .sized(.60f,1.95f).noLootTable().clientTrackingRange(8).build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE,entityId("veil_echo"))));
    public static final java.util.function.Supplier<EntityType<ParallaxKeeper>> PARALLAX_KEEPER =
            ENTITIES.register("parallax_keeper", () -> EntityType.Builder.of(ParallaxKeeper::new, MobCategory.MONSTER)
                    .sized(.8f, 2.55f).fireImmune().clientTrackingRange(10).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, entityId("parallax_keeper"))));
    public static final java.util.function.Supplier<EntityType<GravityGuardian>> GRAVITY_GUARDIAN =
            ENTITIES.register("gravity_guardian", () -> EntityType.Builder.of(GravityGuardian::new, MobCategory.MONSTER)
                    .sized(.8f,2.55f).noLootTable().clientTrackingRange(10).build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE,entityId("gravity_guardian"))));
    public static final java.util.function.Supplier<EntityType<ShadowClone>> SHADOW_CLONE =
            ENTITIES.register("shadow_clone", () -> EntityType.Builder.of(ShadowClone::new, MobCategory.MISC)
                    .sized(.6f, 1.8f).clientTrackingRange(8).build(net.minecraft.resources.ResourceKey.create(
                            net.minecraft.core.registries.Registries.ENTITY_TYPE, entityId("shadow_clone"))));
    public static final java.util.function.Supplier<EntityType<TempestAvatar>> TEMPEST_AVATAR =
            ENTITIES.register("tempest_avatar", () -> EntityType.Builder.of(TempestAvatar::new, MobCategory.MONSTER)
                    .sized(.8f, 2.55f).noLootTable().clientTrackingRange(10)
                    .build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
                            entityId("tempest_avatar"))));
    public static final java.util.function.Supplier<EntityType<StormGuardian>> STORM_GUARDIAN =
            ENTITIES.register("storm_guardian", () -> EntityType.Builder.of(StormGuardian::new, MobCategory.MONSTER)
                    .sized(.76f, 2.42f).noLootTable().clientTrackingRange(10)
                    .build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
                            entityId("storm_guardian"))));
    public static final java.util.function.Supplier<EntityType<CentipedeSpawn>> CENTIPEDE_SPAWN =
            ENTITIES.register("centipede_spawn", () -> EntityType.Builder.of(CentipedeSpawn::new, MobCategory.MONSTER)
                    .sized(1.4f, .95f).noLootTable().clientTrackingRange(10)
                    .build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
                            entityId("centipede_spawn"))));
    public static final java.util.function.Supplier<EntityType<FlameAvatarMob>> FLAME_AVATAR =
            ENTITIES.register("flame_avatar", () -> EntityType.Builder.of(FlameAvatarMob::new, MobCategory.MONSTER)
                    .sized(.8f, 2.55f).fireImmune().noLootTable().clientTrackingRange(10)
                    .build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
                            entityId("flame_avatar"))));
    public static final java.util.function.Supplier<EntityType<TrainingDummy>> TRAINING_DUMMY =
            ENTITIES.register("training_dummy", () -> EntityType.Builder.of(TrainingDummy::new, MobCategory.MISC)
                    .sized(.62f, 1.82f).fireImmune().noLootTable().clientTrackingRange(8).build(net.minecraft.resources.ResourceKey.create(
                            net.minecraft.core.registries.Registries.ENTITY_TYPE, entityId("training_dummy"))));
    public static final java.util.function.Supplier<EntityType<ZangetsuSpirit>> ZANGETSU =
            ENTITIES.register("zangetsu_spirit", () -> EntityType.Builder.of(ZangetsuSpirit::new, MobCategory.MONSTER)
                    .sized(.70f, 2.20f).noLootTable().clientTrackingRange(9)
                    .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, entityId("zangetsu_spirit"))));
    public static final java.util.function.Supplier<EntityType<ZangetsuSpirit>> INNER_HOLLOW =
            ENTITIES.register("inner_hollow", () -> EntityType.Builder.of(ZangetsuSpirit::new, MobCategory.MONSTER)
                    .sized(.72f, 2).noLootTable().clientTrackingRange(9)
                    .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, entityId("inner_hollow"))));
    public static final java.util.function.Supplier<EntityType<ZangetsuSpirit>> COMBINED_ZANPAKUTO_SPIRIT =
            ENTITIES.register("combined_zanpakuto_spirit", () -> EntityType.Builder.of(ZangetsuSpirit::new, MobCategory.MONSTER)
                    .sized(.75f, 2.15f).noLootTable().clientTrackingRange(9)
                    .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, entityId("combined_zanpakuto_spirit"))));
    public static final java.util.function.Supplier<EntityType<QuincyAscendant>> QUINCY_ASCENDANT =
            ENTITIES.register("quincy_ascendant", () -> EntityType.Builder.of(QuincyAscendant::new, MobCategory.MONSTER)
                    .sized(.66f, 2.02f).noLootTable().clientTrackingRange(10)
                    .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, entityId("quincy_ascendant"))));
    public static final java.util.function.Supplier<EntityType<RogueNinja>> ROGUE_NINJA =
            ENTITIES.register("rogue_ninja", () -> EntityType.Builder.of(RogueNinja::new, MobCategory.MONSTER)
                    .sized(.6f, 1.95f).noLootTable().clientTrackingRange(10)
                    .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, entityId("rogue_ninja"))));
    private static final Map<BankaiRelics.Kind, java.util.function.Supplier<EntityType<BankaiCaptain>>> BANKAI_CAPTAINS =
            new EnumMap<>(BankaiRelics.Kind.class);
    public static EntityType<BankaiCaptain> bankaiCaptainType(BankaiRelics.Kind kind) { return BANKAI_CAPTAINS.get(kind).get(); }
    static final Map<BankaiRelics.Kind, DeferredItem<BankaiMedallionItem>> BANKAI_MEDALLIONS = new EnumMap<>(BankaiRelics.Kind.class);
    static final DeferredItem<BankaiMedallionItem> EMPTY_MEDALLION = ITEMS.registerItem("empty_wandenreich_medallion",
            props -> new BankaiMedallionItem(props, null), props -> props.stacksTo(1));
    static final Map<HollowMob.Kind, java.util.function.Supplier<EntityType<HollowMob>>> HOLLOWS =
            new EnumMap<>(HollowMob.Kind.class);
    static final Map<HollowMob.Kind, DeferredItem<Item>> HOLLOW_DROPS = new EnumMap<>(HollowMob.Kind.class);
    private static final DeferredRegister<StructureType<?>> STRUCTURES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.STRUCTURE_TYPE, ID);
    static final java.util.function.Supplier<StructureType<OrbitalStructure>> ORBITAL_STATION=STRUCTURES.register("orbital_station",()->()->OrbitalStructure.STATION_CODEC);
    static final java.util.function.Supplier<StructureType<OrbitalStructure>> ORBITAL_SATELLITE=STRUCTURES.register("orbital_satellite",()->()->OrbitalStructure.SATELLITE_CODEC);
    static final java.util.function.Supplier<StructureType<OrbitalStructure>> ORBITAL_RUIN=STRUCTURES.register("orbital_ruin",()->()->OrbitalStructure.RUIN_CODEC);
    static final java.util.function.Supplier<StructureType<ObservatoryStructure>> OBSERVATORY_STRUCTURE =
            STRUCTURES.register("shattered_observatory", () -> () -> ObservatoryStructure.CODEC);
    static final java.util.function.Supplier<StructureType<GravityShrineStructure>> GRAVITY_SHRINE_STRUCTURE =
            STRUCTURES.register("gravity_shrine", () -> () -> GravityShrineStructure.CODEC);
    private static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(net.minecraft.core.registries.Registries.SOUND_EVENT, ID);
    static final java.util.function.Supplier<SoundEvent> KAGUNE_MANIFEST_SOUND = SOUNDS.register("kagune_manifest",()->SoundEvent.createVariableRangeEvent(id("kagune_manifest")));
    static final java.util.function.Supplier<SoundEvent> KAGUNE_SHELL_SOUND = SOUNDS.register("kagune_shell",()->SoundEvent.createVariableRangeEvent(id("kagune_shell")));
    static final java.util.function.Supplier<SoundEvent> KAGUNE_RETRACT_SOUND = SOUNDS.register("kagune_retract",()->SoundEvent.createVariableRangeEvent(id("kagune_retract")));
    static final java.util.function.Supplier<SoundEvent> FLASH_STEP_SOUND =
            SOUNDS.register("flash_step", () -> SoundEvent.createVariableRangeEvent(id("flash_step")));
    static final java.util.function.Supplier<SoundEvent> SONIDO_SOUND =
            SOUNDS.register("sonido", () -> SoundEvent.createVariableRangeEvent(id("sonido")));
    static final java.util.function.Supplier<SoundEvent> CERO_CHARGE_SOUND =
            SOUNDS.register("cero_charge", () -> SoundEvent.createVariableRangeEvent(id("cero_charge")));
    static final java.util.function.Supplier<SoundEvent> CERO_RELEASE_SOUND =
            SOUNDS.register("cero_release", () -> SoundEvent.createVariableRangeEvent(id("cero_release")));
    static final java.util.function.Supplier<SoundEvent> MUGETSU_SOUND =
            SOUNDS.register("mugetsu", () -> SoundEvent.createVariableRangeEvent(id("mugetsu")));
    static final java.util.function.Supplier<SoundEvent> BLACK_FLASH_SOUND =
            SOUNDS.register("black_flash", () -> SoundEvent.createVariableRangeEvent(id("black_flash")));
    static final Holder<SoundEvent> TIME_STOP_BEGIN =
            SOUNDS.register("time_stop_begin", () -> SoundEvent.createVariableRangeEvent(id("time_stop_begin")));
    static final Holder<SoundEvent> TIME_STOP_END =
            SOUNDS.register("time_stop_end", () -> SoundEvent.createVariableRangeEvent(id("time_stop_end")));
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(net.minecraft.core.registries.Registries.BLOCK_ENTITY_TYPE, ID);
    private static final Map<CurtainVeils.Rule, DeferredBlock<CurtainStakeBlock>> CURTAIN_STAKES = new EnumMap<>(CurtainVeils.Rule.class);
    private static final List<DeferredBlock<Block>> CREATIVE_BLOCKS = new ArrayList<>();
    private static final List<DeferredItem<? extends Item>> SPELL_SCROLLS = new ArrayList<>();
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    private static final class MagicEffect extends MobEffect {
        MagicEffect(int color) { super(MobEffectCategory.BENEFICIAL, color); }
    }
    private static final List<DeferredItem<? extends Item>> MATERIALS = new ArrayList<>();
    static final Map<String,DeferredBlock<Block>> CELESTIAL_ORES=new java.util.LinkedHashMap<>();
    private static final List<DeferredItem<Item>> CELESTIAL_ARMOR=CelestialArmor.register(ITEMS);
    static final DeferredItem<BloodGemItem> BLOOD_GEM = ITEMS.register("blood_gem", () -> new BloodGemItem(
            new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id("blood_gem")))
                    .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(0).saturationModifier(0).alwaysEdible().build())));
    static final DeferredItem<HolyWaterItem> HOLY_WATER = ITEMS.register("holy_water", () -> new HolyWaterItem(
            new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id("holy_water")))
                    .stacksTo(16).component(net.minecraft.core.component.DataComponents.CONSUMABLE,
                            net.minecraft.world.item.component.Consumables.DEFAULT_DRINK)
                    .usingConvertsTo(net.minecraft.world.item.Items.GLASS_BOTTLE)));
    static final DeferredItem<Item> VAMPIRE_MASK = ITEMS.registerSimpleItem("vampire_mask",
            () -> new Item.Properties().stacksTo(1).equippable(net.minecraft.world.entity.EquipmentSlot.HEAD));
    static final DeferredItem<TrainingDummyItem> TRAINING_DUMMY_ITEM = ITEMS.registerItem("training_dummy", TrainingDummyItem::new);
    static final DeferredItem<TrainingDummyItem> REVEAL_TEST_DUMMY_ITEM = ITEMS.registerItem("reveal_test_dummy", p->new TrainingDummyItem(p,true));
    static final DeferredItem<VowContractItem> BINDING_COVENANT=ITEMS.registerItem("binding_covenant",p->new VowContractItem(p,false),p->p.stacksTo(16));
    static final DeferredItem<VowContractItem> VOW_SEVERANCE_SEAL=ITEMS.registerItem("vow_severance_seal",p->new VowContractItem(p,true),p->p.stacksTo(16));
    static final DeferredItem<RitualJournalItem> RITUAL_JOURNAL = ITEMS.registerItem("ritual_journal", RitualJournalItem::new,
            properties -> properties.stacksTo(1));
    static final DeferredItem<ReplayCrystalItem> REPLAY_CRYSTAL = ITEMS.registerItem("replay_crystal", ReplayCrystalItem::new,
            properties -> properties.stacksTo(1));
    static final DeferredItem<AttunementItem> UCHIHA_EYE = ITEMS.registerItem("uchiha_eye",
            properties -> new AttunementItem(properties, true));
    static final DeferredItem<AttunementItem> BLACK_FLAME_TOTEM = ITEMS.registerItem("black_flame_totem",
            properties -> new AttunementItem(properties, false), properties -> properties.stacksTo(1));
    static final DeferredItem<Item> DARKNESS_GEM = ITEMS.registerSimpleItem("darkness_gem");
    static final DeferredItem<Item> QUINCY_CROSS = ITEMS.registerSimpleItem("quincy_cross");
    static final DeferredItem<AsauchiItem> ASAUCHI = ITEMS.registerItem("asauchi", AsauchiItem::new,
            props -> props.sword(net.minecraft.world.item.ToolMaterial.IRON, 3, -2.4f)
                    .component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE));
    // Separate actual sword item types for Weapon Equip; never offered as ordinary creative inventory items.
    static final DeferredItem<Item> AMON_MELTING = ITEMS.registerSimpleItem("amon_melting", props -> props
            .sword(net.minecraft.world.item.ToolMaterial.NETHERITE, 5, -2.8f)
            .component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE));
    static final DeferredItem<Item> AMON_ROYAL = ITEMS.registerSimpleItem("amon_royal", props -> props
            .sword(net.minecraft.world.item.ToolMaterial.NETHERITE, 3, -1.8f)
            .component(net.minecraft.core.component.DataComponents.UNBREAKABLE, net.minecraft.util.Unit.INSTANCE));
    public static final DeferredItem<Item> DISGRACED_MARK = ITEMS.registerSimpleItem("disgraced_mark", props -> props.stacksTo(1));
    public static final DeferredItem<Item> QUINCY_PENDANT = ITEMS.registerSimpleItem("quincy_pendant", props -> props.stacksTo(1));
    public static final DeferredItem<Item> AFTERIMAGE_ANKLET = ITEMS.registerSimpleItem("afterimage_anklet", props -> props.stacksTo(1));
    public static final DeferredItem<Item> SPEEDSTER_RING = ITEMS.registerSimpleItem("speedster_ring", props -> props.stacksTo(1));
    public static final DeferredItem<Item> GALE_BRACER = ITEMS.registerSimpleItem("gale_step_bracer", props -> props.stacksTo(1));
    public static final DeferredItem<Item> DRAGON_EARRING = ITEMS.registerSimpleItem("dragon_fang_earring", props -> props.stacksTo(1));
    public static final DeferredItem<Item> HALO = ITEMS.registerSimpleItem("celestial_halo_fragment", props -> props.stacksTo(1));
    public static final DeferredItem<Item> TEMPORAL_CHARM = ITEMS.registerSimpleItem("temporal_charm", props -> props.stacksTo(1));
    public static final DeferredItem<Item> SHRINE_TAG = ITEMS.registerSimpleItem("shrine_seal_tag", props -> props.stacksTo(1));
    public static final DeferredItem<Item> PUPPET_RING = ITEMS.registerSimpleItem("puppeteer_thread_ring", props -> props.stacksTo(1));
    public static final DeferredItem<Item> SOVEREIGN_HORN = ITEMS.registerSimpleItem("sovereign_horn_fragment", props -> props.stacksTo(1));
    public static final DeferredItem<Item> LOTUS_ANKLET = ITEMS.registerSimpleItem("lotus_seal_anklet", props -> props.stacksTo(1));
    public static final DeferredItem<Item> MONOCLE = ITEMS.registerSimpleItem("archive_monocle", props -> props.stacksTo(1));
    public static final DeferredItem<Item> MOONWALK_SASH = ITEMS.registerSimpleItem("moonwalk_sash", props -> props.stacksTo(1));
    public static final DeferredItem<Item> BLOOD_CHOKER = ITEMS.registerSimpleItem("blood_crest_choker", props -> props.stacksTo(1));
    public static final DeferredItem<Item> CINDER_EMBLEM = ITEMS.registerSimpleItem("cinder_emblem", props -> props.stacksTo(1));
    public static final DeferredItem<Item> ONI_BEADS = ITEMS.registerSimpleItem("oni_ward_beads", props -> props.stacksTo(1));
    public static final DeferredItem<Item> IRON_ARMLET = ITEMS.registerSimpleItem("iron_vow_armlet", props -> props.stacksTo(1));
    public static final DeferredItem<Item> SHADOW_KNOT = ITEMS.registerSimpleItem("shadow_knot", props -> props.stacksTo(1));
    public static final DeferredItem<Item> DIVINE_EARRINGS = ITEMS.registerSimpleItem("divine_earrings", props -> props.stacksTo(1));
    public static final DeferredItem<Item> MONARCH_CREST = ITEMS.registerSimpleItem("monarchs_crest", props -> props.stacksTo(1));
    public static final DeferredItem<Item> SPIRIT_GOURD = ITEMS.registerSimpleItem("spirit_gourd_charm", props -> props.stacksTo(1));
    public static final DeferredItem<Item> SOLAR_WARD=ITEMS.registerSimpleItem("solar_ward",props->props.stacksTo(1));
    public static final DeferredItem<Item> CRYO_SEAL=ITEMS.registerSimpleItem("cryo_seal",props->props.stacksTo(1));
    public static final DeferredItem<Item> VERDANT_CHARM=ITEMS.registerSimpleItem("verdant_charm",props->props.stacksTo(1));
    public static final DeferredItem<Item> GRAVITY_STABILIZER=ITEMS.registerSimpleItem("gravity_stabilizer",props->props.stacksTo(1));
    public static final DeferredItem<Item> METEOR_PROSPECTOR=ITEMS.registerSimpleItem("meteor_prospector",props->props.stacksTo(1));
    public static final DeferredItem<Item> NEUTRON_BRACE=ITEMS.registerSimpleItem("neutron_brace",props->props.stacksTo(1));
    public static final DeferredItem<Item> ASTRAL_LENS=ITEMS.registerSimpleItem("astral_lens",props->props.stacksTo(1));
    public static final DeferredItem<Item> VOID_ANCHOR=ITEMS.registerSimpleItem("void_anchor",props->props.stacksTo(1));
    public static final DeferredItem<Item> SANDEVISTAN=ITEMS.registerSimpleItem("sandevistan",props->props.stacksTo(1));
    static final DeferredItem<Item> STORM_SHARD = ITEMS.registerSimpleItem("storm_shard");
    static final DeferredBlock<Block> MANA_ORE = BLOCKS.registerSimpleBlock("mana_ore",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE));
    static final DeferredItem<Item> MANA_GEM = ITEMS.registerSimpleItem("mana_gem");
    static final DeferredItem<Item> SOUL_STEEL = ITEMS.registerSimpleItem("soul_steel");
    static final DeferredItem<Item> MAGIC_NETHERITE = ITEMS.registerSimpleItem("magic_netherite");
    static final DeferredItem<Item> UNSTABLE_NETHERITE = ITEMS.registerSimpleItem("unstable_netherite");
    static final DeferredItem<Item> MAGIC_IRON = ITEMS.registerSimpleItem("magic_iron");
    static final DeferredItem<GumGumFruitItem> GUM_GUM_FRUIT = ITEMS.register("gum_gum_fruit",
            () -> new GumGumFruitItem(new Item.Properties()
                    .setId(net.minecraft.resources.ResourceKey.create(Registries.ITEM,id("gum_gum_fruit")))
                    .stacksTo(1).food(new net.minecraft.world.food.FoodProperties.Builder()
                            .nutrition(4).saturationModifier(.3f).alwaysEdible().build())));
    static final DeferredItem<CursedFingerItem> CURSED_FINGER = ITEMS.register("cursed_finger",
            () -> new CursedFingerItem(new Item.Properties()
                    .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id("cursed_finger")))
                    .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(.25f).alwaysEdible().build())));
    static final DeferredBlock<Block> ONE_WAY_GLASS=BLOCKS.register("one_way_glass",()->new SurvivalUtilityBlocks.OneWayGlass(BlockBehaviour.Properties.of().setId(ResourceKeyForBlock("one_way_glass")).strength(.3f).sound(net.minecraft.world.level.block.SoundType.GLASS).noOcclusion()));
    static final DeferredBlock<Block> CAMOUFLAGE_GLASS=BLOCKS.register("camouflage_glass",()->new SurvivalUtilityBlocks.OneWayGlass(BlockBehaviour.Properties.of().setId(ResourceKeyForBlock("camouflage_glass")).strength(.3f).sound(net.minecraft.world.level.block.SoundType.GLASS).noOcclusion()));
    static final DeferredBlock<Block> STORAGE_SEAL=BLOCKS.register("storage_seal",()->new SurvivalUtilityBlocks.StorageSeal(BlockBehaviour.Properties.of().setId(ResourceKeyForBlock("storage_seal")).strength(.2f).noCollision().noOcclusion().lightLevel(s->3)));
    static final DeferredBlock<Block> ANIMAL_CALL=BLOCKS.register("animal_call",()->new SurvivalUtilityBlocks.AnimalCall(BlockBehaviour.Properties.of().setId(ResourceKeyForBlock("animal_call")).strength(1.5f).sound(net.minecraft.world.level.block.SoundType.WOOD)));
    static final DeferredBlock<Block> IRRIGATION_SEAL=BLOCKS.register("irrigation_seal",()->new SurvivalUtilityBlocks.IrrigationSeal(BlockBehaviour.Properties.of().setId(ResourceKeyForBlock("irrigation_seal")).strength(.2f).noCollision().noOcclusion().lightLevel(s->3)));
    static final DeferredBlock<Block> GROWTH_LANTERN=BLOCKS.register("growth_lantern",()->new SurvivalUtilityBlocks.GrowthLantern(BlockBehaviour.Properties.of().setId(ResourceKeyForBlock("growth_lantern")).strength(1.5f).noOcclusion().sound(net.minecraft.world.level.block.SoundType.METAL).lightLevel(s->15)));
    static final DeferredBlock<Block> MAGIC_RELAY=BLOCKS.register("magic_relay",()->new MagicUtilityBlocks.Relay(BlockBehaviour.Properties.of().setId(ResourceKeyForBlock("magic_relay")).strength(2f).lightLevel(s->s.getValue(MagicUtilityBlocks.POWERED)?12:3)));
    static final DeferredBlock<Block> MAGIC_SENSOR=BLOCKS.register("magic_sensor",()->new MagicUtilityBlocks.Sensor(BlockBehaviour.Properties.of().setId(ResourceKeyForBlock("magic_sensor")).strength(1.5f).sound(net.minecraft.world.level.block.SoundType.SCULK_SENSOR).noOcclusion().lightLevel(s->s.getValue(MagicUtilityBlocks.POWERED)?5:0)));
    static final DeferredBlock<Block> EMPOWERED_TORCH=BLOCKS.register("empowered_torch",()->new MagicUtilityBlocks.EmpoweredTorch(BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH).setId(ResourceKeyForBlock("empowered_torch")).lightLevel(s->15)));
    static final DeferredBlock<Block> MAGIC_REDSTONE_TORCH=BLOCKS.register("magic_redstone_torch",()->new MagicUtilityBlocks.SignalTorch(BlockBehaviour.Properties.of().setId(ResourceKeyForBlock("magic_redstone_torch")).instabreak().noCollision().noOcclusion().sound(net.minecraft.world.level.block.SoundType.WOOD).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).lightLevel(s->s.getValue(MagicUtilityBlocks.POWERED)?10:0)));
    static final DeferredBlock<Block> MANA_INFUSED_FURNACE=BLOCKS.register("mana_infused_furnace",()->new ManaFurnaceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.FURNACE).setId(ResourceKeyForBlock("mana_infused_furnace"))));
    static final java.util.function.Supplier<BlockEntityType<ManaFurnaceBlock.Furnace>> MANA_FURNACE_ENTITY=BLOCK_ENTITIES.register("mana_infused_furnace",()->new BlockEntityType<>(ManaFurnaceBlock.Furnace::new,MANA_INFUSED_FURNACE.get()));
    private static net.minecraft.resources.ResourceKey<Block> ResourceKeyForBlock(String id){return net.minecraft.resources.ResourceKey.create(Registries.BLOCK,MaxMod.id(id));}
    static final DeferredBlock<RitualChalkBlock> MAGIC_CHALK = BLOCKS.register("magic_chalk", RitualChalkBlock::new);
    static final java.util.function.Supplier<BlockEntityType<RitualChalkBlock.Mark>> CHALK_MARK =
            BLOCK_ENTITIES.register("chalk_mark", () -> new BlockEntityType<>(RitualChalkBlock.Mark::new, MAGIC_CHALK.get()));
    static final DeferredBlock<GuidingLightBlock> GUIDING_LIGHT_BLOCK = BLOCKS.register("guiding_light", GuidingLightBlock::new);
    static final DeferredBlock<RitualSealBlock> RITUAL_SEAL = BLOCKS.register("ritual_seal", RitualSealBlock::new);
    static final java.util.function.Supplier<BlockEntityType<RitualSealBlock.Seal>> RITUAL_SEAL_ENTITY =
            BLOCK_ENTITIES.register("ritual_seal", () -> new BlockEntityType<>(RitualSealBlock.Seal::new, RITUAL_SEAL.get()));
    static final DeferredBlock<Block> PALE_SANDSTONE = BLOCKS.registerSimpleBlock("pale_sandstone",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE));
    private static final DeferredBlock<Block> PALE_SAND = BLOCKS.registerSimpleBlock("pale_sand",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.SAND));
    static final DeferredBlock<GargantaGateBlock> GARGANTA_GATE = BLOCKS.register("garganta_gate", () -> new GargantaGateBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRYING_OBSIDIAN).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id("garganta_gate")))
                    .strength(5, 3_600_000).lightLevel(state -> 8).noCollision().noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK), false));
    static final DeferredBlock<GargantaGateBlock> NAMEK_POD = BLOCKS.register("namek_pod", () -> new GargantaGateBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id("namek_pod")))
                    .strength(5, 3_600_000).lightLevel(state -> 13).noOcclusion()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK), true));
    static final DeferredBlock<net.minecraft.world.level.block.RotatedPillarBlock> MAGIC_LOG=BLOCKS.register("magic_log",()->new net.minecraft.world.level.block.RotatedPillarBlock(
        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).setId(ResourceKey.create(Registries.BLOCK,id("magic_log")))));
    static final DeferredBlock<net.minecraft.world.level.block.TintedParticleLeavesBlock> MAGIC_LEAVES=BLOCKS.register("magic_leaves",()->new net.minecraft.world.level.block.TintedParticleLeavesBlock(.025f,
        BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).setId(ResourceKey.create(Registries.BLOCK,id("magic_leaves"))).lightLevel(state->5)));
    static final DeferredBlock<Block> MAGIC_PLANKS=BLOCKS.registerSimpleBlock("magic_planks",()->BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS));
    static final DeferredBlock<MagicBerryBush> MAGIC_BERRY_BUSH=BLOCKS.register("magic_berry_bush",MagicBerryBush::new);
    static final DeferredItem<net.minecraft.world.item.BlockItem> MAGIC_GLOWING_BERRIES=ITEMS.registerItem("magic_glowing_berries",
        props->new net.minecraft.world.item.BlockItem(MAGIC_BERRY_BUSH.get(),props),
        props->props.food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(3).saturationModifier(.35f).build()));
    static final DeferredBlock<Block> NAMEK_TURF = BLOCKS.registerSimpleBlock("namek_turf",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT));
    static final DeferredBlock<Block> NAMEK_STONE = BLOCKS.registerSimpleBlock("namek_stone",
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));
    private static final DeferredItem<GargantaSealItem> GARGANTA_SEAL = ITEMS.register("garganta_seal",
            () -> new GargantaSealItem(GARGANTA_GATE.get(), new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id("garganta_seal"))).stacksTo(16), false));
    private static final DeferredItem<GargantaSealItem> NAMEK_CAPSULE = ITEMS.register("namek_capsule",
            () -> new GargantaSealItem(NAMEK_POD.get(), new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id("namek_capsule"))).stacksTo(16), true));
    static final DeferredItem<WeatherJournalItem> WEATHER_JOURNAL=ITEMS.registerItem("weather_journal",WeatherJournalItem::new,p->p.stacksTo(1));
    static final DeferredItem<CelestialAtlasItem> CELESTIAL_ATLAS=ITEMS.registerItem("celestial_atlas",CelestialAtlasItem::new,p->p.stacksTo(1));
    private static final DeferredItem<StarfinderItem> STARFINDER =
            ITEMS.register("starfinder", () -> new StarfinderItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id("starfinder"))).stacksTo(1)));
    private static final DeferredItem<DelversCompassItem> DELVERS_COMPASS =
            ITEMS.register("delvers_compass", () -> new DelversCompassItem(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id("delvers_compass"))).stacksTo(1)));
    static final Map<MagicMobs.Kind, DeferredItem<Item>> MOB_DROPS = new EnumMap<>(MagicMobs.Kind.class);
    static final DeferredBlock<PlacedDragonBall> PLACED_DRAGON_BALL=BLOCKS.register("placed_dragon_ball",()->new PlacedDragonBall(
            BlockBehaviour.Properties.ofFullCopy(Blocks.REINFORCED_DEEPSLATE).setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK,id("placed_dragon_ball")))
                .strength(-1,3600000).noOcclusion().noLootTable().lightLevel(s->8)));
    static final java.util.function.Supplier<BlockEntityType<PlacedDragonBall.Ball>> PLACED_DRAGON_BALL_ENTITY=
            BLOCK_ENTITIES.register("placed_dragon_ball",()->new BlockEntityType<>(PlacedDragonBall.Ball::new,PLACED_DRAGON_BALL.get()));
    static final DeferredBlock<BankaiAnchorBlock> BANKAI_ANCHOR = BLOCKS.register("bankai_anchor", () -> new BankaiAnchorBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.REINFORCED_DEEPSLATE).setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK,id("bankai_anchor")))
                    .strength(-1,3_600_000).noLootTable().lightLevel(state -> 7)));
    static final java.util.function.Supplier<BlockEntityType<BankaiAnchorBlock.Anchor>> BANKAI_ANCHOR_ENTITY =
            BLOCK_ENTITIES.register("bankai_anchor", () -> new BlockEntityType<>(BankaiAnchorBlock.Anchor::new,BANKAI_ANCHOR.get()));
    static final DeferredBlock<TrialAltarBlock> TRIAL_ALTAR = BLOCKS.register("trial_altar", () -> new TrialAltarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REINFORCED_DEEPSLATE).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id("trial_altar")))
                    .strength(-1, 3_600_000).noLootTable().lightLevel(state ->
                            state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT) ? 15 : 8)));
    static final java.util.function.Supplier<BlockEntityType<TrialAltar>> TRIAL_ALTAR_ENTITY =
            BLOCK_ENTITIES.register("trial_altar", () -> new BlockEntityType<>(
                    TrialAltar::new, TRIAL_ALTAR.get()));
    static final DeferredBlock<ObservatoryBlock> OBSERVATORY_CORE = BLOCKS.register("observatory_core", () -> new ObservatoryBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REINFORCED_DEEPSLATE).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id("observatory_core")))
                    .strength(-1, 3_600_000).noLootTable().lightLevel(state -> state.getValue(ObservatoryBlock.LIT) ? 15 : 9)));
    static final java.util.function.Supplier<BlockEntityType<ObservatoryCore>> OBSERVATORY_CORE_ENTITY =
            BLOCK_ENTITIES.register("observatory_core", () -> new BlockEntityType<>(
                    ObservatoryCore::new, OBSERVATORY_CORE.get()));
    static final DeferredBlock<FracturedTerrain> FRACTURED_TERRAIN =
            BLOCKS.register("fractured_terrain", FracturedTerrain::new);
    static final DeferredBlock<FracturedTerrain> SUMMONED_STONE = BLOCKS.register("summoned_stone",
            () -> new FracturedTerrain("summoned_stone", FracturedTerrain.Kind.STONE));
    static final DeferredBlock<FracturedTerrain> REPEL_RUBBLE = BLOCKS.register("repel_rubble",
            () -> new FracturedTerrain("repel_rubble", FracturedTerrain.Kind.RUBBLE));
    static final DeferredBlock<FracturedTerrain> DOMAIN_VOID = BLOCKS.register("domain_void",
            () -> new FracturedTerrain("domain_void", FracturedTerrain.Kind.DOMAIN_VOID));
    static final DeferredBlock<FracturedTerrain> DOMAIN_FLOOR = BLOCKS.register("domain_floor",
            () -> new FracturedTerrain("domain_floor", FracturedTerrain.Kind.DOMAIN_FLOOR));
    public static final DeferredBlock<? extends Block> MOLTEN_TERRAIN = BLOCKS.register("molten_terrain",
            () -> new FracturedTerrain("molten_terrain", FracturedTerrain.Kind.MOLTEN));
    static final DeferredBlock<FracturedTerrain> SUMMONED_WATER = BLOCKS.register("summoned_water",
            () -> new FracturedTerrain("summoned_water", FracturedTerrain.Kind.WATER));
    static final java.util.function.Supplier<BlockEntityType<FracturedTerrain.Snapshot>> TERRAIN_SNAPSHOT =
            BLOCK_ENTITIES.register("terrain_snapshot", () -> new BlockEntityType<>(
                    FracturedTerrain.Snapshot::new, FRACTURED_TERRAIN.get(), SUMMONED_STONE.get(),
                    MOLTEN_TERRAIN.get(), SUMMONED_WATER.get(), REPEL_RUBBLE.get(), DOMAIN_VOID.get(), DOMAIN_FLOOR.get()));
    static final DeferredBlock<Block> SUMMONED_MUD = BLOCKS.register("summoned_mud", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.MUD).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, id("summoned_mud"))).strength(-1, 3600000).noLootTable()) {
                @Override
                protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
                    level.removeBlock(pos, false);
                }
            });

    static final DeferredBlock<net.minecraft.world.level.block.StairBlock> SUMMONED_MUD_STEP =
            BLOCKS.register("summoned_mud_step", () -> new net.minecraft.world.level.block.StairBlock(
                    Blocks.MUD.defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.MUD)
                    .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                            id("summoned_mud_step"))).strength(-1, 3600000).noLootTable()) {
                @Override
                protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
                    level.removeBlock(pos, false);
                }
            });

    static final DeferredBlock<net.minecraft.world.level.block.SlabBlock> SUMMONED_MUD_SLAB =
            BLOCKS.register("summoned_mud_slab", () -> new net.minecraft.world.level.block.SlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_SLAB)
                    .setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK,
                            id("summoned_mud_slab"))).strength(-1, 3600000).noLootTable()) {
                @Override
                protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
                    level.removeBlock(pos, false);
                }
            });

    private static final DeferredItem<net.minecraft.world.item.BlockItem> CHALK_ITEM = ITEMS.registerSimpleBlockItem(MAGIC_CHALK);

    static {
        MATERIALS.add(BLOOD_GEM);
        MATERIALS.add(DARKNESS_GEM);
        MATERIALS.add(STORM_SHARD);
        MATERIALS.add(MANA_GEM);
        MATERIALS.add(SOUL_STEEL);
        MATERIALS.add(MAGIC_NETHERITE);
        MATERIALS.add(UNSTABLE_NETHERITE);
        MATERIALS.add(MAGIC_IRON);
        MATERIALS.add(BINDING_COVENANT);
        MATERIALS.add(VOW_SEVERANCE_SEAL);
        for(DeferredBlock<Block> block:java.util.List.of(MAGIC_SENSOR,EMPOWERED_TORCH,MAGIC_REDSTONE_TORCH,MANA_INFUSED_FURNACE,ONE_WAY_GLASS,CAMOUFLAGE_GLASS,STORAGE_SEAL,ANIMAL_CALL,IRRIGATION_SEAL,GROWTH_LANTERN,MAGIC_RELAY)){
            CREATIVE_BLOCKS.add(block);ITEMS.registerSimpleBlockItem(block);
        }
        CREATIVE_BLOCKS.add(MANA_ORE);
        ITEMS.registerSimpleBlockItem(MANA_ORE);
        CREATIVE_BLOCKS.add(PALE_SAND);
        CREATIVE_BLOCKS.add(PALE_SANDSTONE);
        ITEMS.registerSimpleBlockItem(PALE_SAND);
        ITEMS.registerSimpleBlockItem(PALE_SANDSTONE);
        ITEMS.registerSimpleBlockItem(MAGIC_LOG);
        ITEMS.registerSimpleBlockItem(MAGIC_LEAVES);
        ITEMS.registerSimpleBlockItem(MAGIC_PLANKS);
        CREATIVE_BLOCKS.add(MAGIC_PLANKS);
        MATERIALS.add(MAGIC_GLOWING_BERRIES);
        CREATIVE_BLOCKS.add(NAMEK_TURF);
        CREATIVE_BLOCKS.add(NAMEK_STONE);
        ITEMS.registerSimpleBlockItem(NAMEK_TURF);
        ITEMS.registerSimpleBlockItem(NAMEK_STONE);
        for (BankaiRelics.Kind kind : BankaiRelics.Kind.values()) {
            BANKAI_CAPTAINS.put(kind, ENTITIES.register(kind.captainId(), () -> EntityType.Builder.<BankaiCaptain>of(
                    (type, level) -> new BankaiCaptain(type, level, kind), MobCategory.MONSTER)
                    .sized(.66f, 1.95f).noLootTable().clientTrackingRange(10)
                    .build(net.minecraft.resources.ResourceKey.create(Registries.ENTITY_TYPE, entityId(kind.captainId())))));
            BANKAI_MEDALLIONS.put(kind, ITEMS.registerItem(kind.itemId(),
                    props -> new BankaiMedallionItem(props, kind), props -> props.stacksTo(1)));
        }
        PlanetCreature.register(ENTITIES);
        CelestialEnvoy.register(ENTITIES);
        for (HollowMob.Kind kind : HollowMob.Kind.values()) {
            HOLLOWS.put(kind, ENTITIES.register(kind.id, () -> EntityType.Builder.<HollowMob>of(HollowMob::new, MobCategory.MONSTER)
                    .sized(kind.width, kind.height).clientTrackingRange(10).build(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, entityId(kind.id)))));
            var item = ITEMS.registerSimpleItem(kind.drop);
            HOLLOW_DROPS.put(kind, item);
            MATERIALS.add(item);
        }
        for (MagicMobs.Kind kind : MagicMobs.Kind.values()) {
            var item = ITEMS.registerSimpleItem(kind.drop);
            MOB_DROPS.put(kind, item);
            MATERIALS.add(item);
        }
        registerCelestialOre("meteoric_iron","meteoric_iron_ore");
        registerCelestialOre("starsteel","starsteel_ore");
        registerCelestialOre("solarite","solarite_ore");
        registerCelestialOre("infernal_titanium","infernal_titanium_ore");
        registerCelestialOre("cryosteel","cryosteel_ore");
        registerCelestialOre("astral_quartz","astral_quartz_ore");
        registerCelestialOre("voidstone","voidstone_ore");
        registerCelestialOre("living_alloy","living_alloy_ore");
        registerCelestialOre("neutron_alloy","neutron_alloy_ore");
        registerCelestialOre("divine_fragment","divine_ore");
        registerGem("fire", Blocks.IRON_ORE);
        registerGem("water", Blocks.IRON_ORE);
        registerGem("wind", Blocks.DEEPSLATE_IRON_ORE);
        registerGem("earth", Blocks.DEEPSLATE_IRON_ORE);
        registerGem("lava", Blocks.IRON_ORE);
        registerGem("thunder", Blocks.IRON_ORE);
        registerGem("spirit", Blocks.NETHER_GOLD_ORE);
        registerGem("wither", Blocks.NETHER_GOLD_ORE);
        var darkness = BLOCKS.registerSimpleBlock("darkness_ore", () -> BlockBehaviour.Properties.ofFullCopy(Blocks.END_STONE));
        CREATIVE_BLOCKS.add(darkness);
        ITEMS.registerSimpleBlockItem(darkness);
        for (Spell spell : Spell.values()) {
            if (spell.hasScroll() || spell.hasTechniqueFragment()) SPELL_SCROLLS.add(ITEMS.register(spell.id + "_spell", () -> new SpellItem(spell)));
        }

        for (CurtainVeils.Rule rule : CurtainVeils.Rule.values()) {
            String name = "curtain_stakes_" + rule.id;
            var stake = BLOCKS.register(name, () -> new CurtainStakeBlock(BlockBehaviour.Properties.of()
                    .setId(net.minecraft.resources.ResourceKey.create(Registries.BLOCK, id(name)))
                    .strength(.8f).noOcclusion().sound(net.minecraft.world.level.block.SoundType.WOOD), rule));
            CURTAIN_STAKES.put(rule, stake);
            ITEMS.registerSimpleBlockItem(stake);
        }
        CREATIVE_TABS.register("spell_scrolls", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.maxmod.spell_scrolls"))
                .icon(() -> new ItemStack(SPELL_SCROLLS.getFirst().get()))
                .withSearchBar()
                .displayItems((parameters, output) -> SPELL_SCROLLS.stream().map(DeferredItem::get).filter(item -> !(item instanceof SpellItem scroll) || (scroll.spell.hasTechniqueFragment() && (!scroll.spell.fragmentFromMastery() && scroll.spell.hasScroll() && !scroll.spell.masteryOnlyFragment()))).forEach(output::accept))
                .build());
        CREATIVE_TABS.register("materials", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.maxmod.materials"))
                .icon(() -> new ItemStack(MANA_GEM.get()))
                .withTabsBefore(id("spell_scrolls"))
                .displayItems((parameters, output) -> MATERIALS.forEach(item -> output.accept(item.get())))
                .build());
        CREATIVE_TABS.register("relics_and_tools", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.maxmod.relics_and_tools"))
                .icon(() -> new ItemStack(DELVERS_COMPASS.get()))
                .withTabsBefore(id("materials"))
                .displayItems((parameters, output) -> {
                    output.accept(DELVERS_COMPASS.get());
                    output.accept(STARFINDER.get());
                    output.accept(CELESTIAL_ATLAS.get());
                    output.accept(WEATHER_JOURNAL.get());
                    CELESTIAL_ARMOR.forEach(item->output.accept(item.get()));
                    output.accept(CHALK_ITEM.get());
                    output.accept(GARGANTA_SEAL.get());
                    output.accept(NAMEK_CAPSULE.get());
                    DRAGON_BALLS.forEach(ball -> output.accept(ball.get()));
                    output.accept(SS_GATE_KEY.get());
                    output.accept(SPACE_GATEWAY.get());
                    output.accept(LOST_BADGE.get());
                    output.accept(ASAUCHI.get());
                    output.accept(QUINCY_CROSS.get());
                    output.accept(EMPTY_MEDALLION.get());
                    BANKAI_MEDALLIONS.values().forEach(item -> output.accept(item.get()));
                    output.accept(DISGRACED_MARK.get());
                    output.accept(QUINCY_PENDANT.get());
                    output.accept(AFTERIMAGE_ANKLET.get());
                    output.accept(SPEEDSTER_RING.get());
                    output.accept(GALE_BRACER.get());
                    output.accept(DRAGON_EARRING.get());
                    output.accept(HALO.get());
                    output.accept(TEMPORAL_CHARM.get());
                    output.accept(SHRINE_TAG.get());
                    output.accept(PUPPET_RING.get());
                    output.accept(SOVEREIGN_HORN.get());
                    output.accept(LOTUS_ANKLET.get());
                    output.accept(MONOCLE.get());
                    output.accept(MOONWALK_SASH.get());
                    output.accept(BLOOD_CHOKER.get());
                    output.accept(CINDER_EMBLEM.get());
                    output.accept(ONI_BEADS.get());
                    output.accept(IRON_ARMLET.get());
                    output.accept(SHADOW_KNOT.get());
                    output.accept(DIVINE_EARRINGS.get());
                    output.accept(MONARCH_CREST.get());
                    output.accept(SPIRIT_GOURD.get());
                    output.accept(SOLAR_WARD.get());
                    output.accept(CRYO_SEAL.get());
                    output.accept(VERDANT_CHARM.get());
                    output.accept(GRAVITY_STABILIZER.get());
                    output.accept(METEOR_PROSPECTOR.get());
                    output.accept(NEUTRON_BRACE.get());
                    output.accept(ASTRAL_LENS.get());
                    output.accept(VOID_ANCHOR.get());
                    output.accept(SANDEVISTAN.get());
                    output.accept(VAMPIRE_MASK.get());
                    output.accept(CURSED_FINGER.get());
                    output.accept(GUM_GUM_FRUIT.get());
                    output.accept(TRAINING_DUMMY_ITEM.get());
                    output.accept(REVEAL_TEST_DUMMY_ITEM.get());
                    output.accept(REPLAY_CRYSTAL.get());
                    output.accept(RITUAL_JOURNAL.get());
                    output.accept(UCHIHA_EYE.get());
                    output.accept(BLACK_FLAME_TOTEM.get());
                    CURTAIN_STAKES.values().forEach(stake -> output.accept(stake.get()));
                }).build());
        CREATIVE_TABS.register("world_blocks", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.maxmod.world_blocks"))
                .icon(() -> new ItemStack(MANA_ORE.get()))
                .withTabsBefore(id("relics_and_tools"))
                .displayItems((parameters, output) -> CREATIVE_BLOCKS.forEach(block -> output.accept(block.get())))
                .build());
    }

    private static void registerCelestialOre(String material,String oreId){
        var ore=BLOCKS.registerSimpleBlock(oreId,()->BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE));
        CELESTIAL_ORES.put(oreId,ore);CREATIVE_BLOCKS.add(ore);ITEMS.registerSimpleBlockItem(ore);
        MATERIALS.add(ITEMS.registerSimpleItem(material));
    }
    private static void registerGem(String name, Block base) {
        var ore = BLOCKS.registerSimpleBlock(name + "_gem_ore", () -> BlockBehaviour.Properties.ofFullCopy(base));
        CREATIVE_BLOCKS.add(ore);
        ITEMS.registerSimpleBlockItem(ore);
        MATERIALS.add(ITEMS.registerSimpleItem(name + "_gem"));
    }

    public MaxMod(IEventBus bus, net.neoforged.fml.ModContainer container) {
        if(net.neoforged.fml.ModList.get().isLoaded("terrablender"))bus.addListener(MagicForestRegion::setup);
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, AccessoryBalance.SPEC, "veilbound-accessories.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, CombatInteractionBalance.SPEC, "veilbound-combat-interactions.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, GateBalance.SPEC, "veilbound-gates.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, FireBalance.SPEC, "veilbound-fire.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, WaterBalance.SPEC, "veilbound-water.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, EarthBalance.SPEC, "veilbound-earth.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, LightningBalance.SPEC, "veilbound-lightning.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, LightningBalance.VISUALS, "veilbound-lightning-visuals.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, BloodVitality.SPEC, "veilbound-blood.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, ClosedDomains.SPEC, "veilbound-domains.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, CurseBalance.SPEC, "veilbound-curse.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, HollowBalance.SPEC, "veilbound-hollow.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, QuincyTemple.SPEC, "veilbound-quincy.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, SharinganBalance.SPEC, "veilbound-sharingan.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, GravityShrine.SPEC, "veilbound-gravity.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, KiProfiles.SPEC, "veilbound-ki.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, HollowBalance.VISUALS, "veilbound-hollow-visuals.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, CurseBalance.VISUALS, "veilbound-curse-visuals.toml");
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, BloodVitality.VISUALS, "veilbound-blood-visuals.toml");
        for(var register:java.util.List.<DeferredRegister<?>>of(BLOCKS,ITEMS,EFFECTS,ENTITIES,STRUCTURES,SOUNDS,BLOCK_ENTITIES,CREATIVE_TABS,Accessories.TYPES,MatrixStorage.TYPES,AmonWeaponEquip.TYPES)){
            for(var entry:register.getEntries()){
                var original=entry.getId();
                String alias=original.getNamespace().equals("veil")?ID:"veil";
                register.addAlias(Identifier.fromNamespaceAndPath(alias,original.getPath()),original);
            }
        }
        BLOCKS.register(bus);
        ITEMS.register(bus);
        Accessories.TYPES.register(bus);
        MatrixStorage.TYPES.register(bus);
        AmonWeaponEquip.TYPES.register(bus);
        CREATIVE_TABS.register(bus);
        EFFECTS.register(bus);
        POTIONS.register(bus);
        MENUS.register(bus);
        NeoForge.EVENT_BUS.addListener(CooldownPotionEffect::brewing);
        SOUNDS.register(bus);
        ENTITIES.register(bus);
        STRUCTURES.register(bus);
        BLOCK_ENTITIES.register(bus);
        bus.addListener(MagicNetwork::register);
        bus.addListener(MaxMod::attributes);
        bus.addListener(MaxMod::placements);
        NeoForge.EVENT_BUS.addListener(Spellbook::login);
        NeoForge.EVENT_BUS.addListener(StarterQuest::tick);
        NeoForge.EVENT_BUS.addListener(DragonWishes::tick);
        NeoForge.EVENT_BUS.addListener(SpacePlanets::tick);
        NeoForge.EVENT_BUS.addListener(DragonWishes::cloneState);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, StarterQuest::mined);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, StarterQuest::protect);
        NeoForge.EVENT_BUS.addListener(StarterQuest::target);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, StarterQuest::death);
        NeoForge.EVENT_BUS.addListener(StarterQuest::drops);
        NeoForge.EVENT_BUS.addListener(StarterQuest::xp);
        NeoForge.EVENT_BUS.addListener(StarterQuest::loaded);
        NeoForge.EVENT_BUS.addListener(StarterQuest::logout);
        NeoForge.EVENT_BUS.addListener(StarterQuest::changedDimension);
        NeoForge.EVENT_BUS.addListener(StarterQuest::respawn);
        NeoForge.EVENT_BUS.addListener(StarterQuest::cloneState);
        NeoForge.EVENT_BUS.addListener(Dangai::startTracking);
        NeoForge.EVENT_BUS.addListener(DangaiPreview::logout);
        NeoForge.EVENT_BUS.addListener(MatrixRecords::observe);
        NeoForge.EVENT_BUS.addListener(MatrixRecords::tabTitle);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, MatrixRecords::encounter);
        NeoForge.EVENT_BUS.addListener(Spellbook::respawn);
        NeoForge.EVENT_BUS.addListener(Spellbook::cloneLifeState);
        NeoForge.EVENT_BUS.addListener(SoulReaperAwakening::crafted);
        NeoForge.EVENT_BUS.addListener(SoulReaperAwakening::attack);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, SoulReaperAwakening::defeated);
        NeoForge.EVENT_BUS.addListener(SoulReaperAwakening::sense);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, SoulReaperTraining::blocked);
        NeoForge.EVENT_BUS.addListener(SoulReaperTraining::protect);
        NeoForge.EVENT_BUS.addListener(SoulReaperTraining::target);
        NeoForge.EVENT_BUS.addListener(SoulReaperTraining::drops);
        NeoForge.EVENT_BUS.addListener(SoulReaperTraining::experience);
        NeoForge.EVENT_BUS.addListener(SoulReaperTraining::loaded);
        NeoForge.EVENT_BUS.addListener(SoulReaperTraining::tick);
        NeoForge.EVENT_BUS.addListener(SoulReaperTraining::logout);
        NeoForge.EVENT_BUS.addListener(SoulReaperMeditation::tick);
        NeoForge.EVENT_BUS.addListener(SoulReaperMeditation::logout);
        NeoForge.EVENT_BUS.addListener(SoulReaperMeditation::damaged);
        NeoForge.EVENT_BUS.addListener(SoulReaperMeditation::protectBreak);
        NeoForge.EVENT_BUS.addListener(SoulReaperMeditation::protectPlace);
        NeoForge.EVENT_BUS.addListener(SoulReaperShikai::logout);
        NeoForge.EVENT_BUS.addListener(SoulReaperShikai::melee);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, SoulReaperShikai::defeated);
        NeoForge.EVENT_BUS.addListener(MagicCommands::register);
        NeoForge.EVENT_BUS.addListener(MagicCasting::tick);
        NeoForge.EVENT_BUS.addListener(BankaiRelics::logout);
        NeoForge.EVENT_BUS.addListener(DjinnVessels::tooltip);
        NeoForge.EVENT_BUS.addListener(AmonWeaponEquip::tick);
        NeoForge.EVENT_BUS.addListener(AmonCombat::tick);
        NeoForge.EVENT_BUS.addListener(AmonForm::tick);
        NeoForge.EVENT_BUS.addListener(AmonForm::logout);
        NeoForge.EVENT_BUS.addListener(AmonBarrier::defend);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,AmonCombat::absorbIncoming);
        NeoForge.EVENT_BUS.addListener(AmonBarrier::intercept);
        NeoForge.EVENT_BUS.addListener(AmonBarrier::projectileTravel);
        NeoForge.EVENT_BUS.addListener(AmonWeaponEquip::bladeHit);
        NeoForge.EVENT_BUS.addListener(AmonCombat::clear);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, AmonWeaponEquip::attack);
        NeoForge.EVENT_BUS.addListener(BankaiRelics::defend);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, BankaiRelics::melee);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, CurtainVeils::damage);
        NeoForge.EVENT_BUS.addListener(CurtainVeils::teleport);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, WindMomentum::teleported);
        NeoForge.EVENT_BUS.addListener(CurtainVeils::travel);
        NeoForge.EVENT_BUS.addListener(CurtainVeils::mobMoved);
        NeoForge.EVENT_BUS.addListener(ShadowMagic::mobTarget);
        NeoForge.EVENT_BUS.addListener(CurtainVeils::spawning);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGH, GravityMagic::projectileImpact);
        NeoForge.EVENT_BUS.addListener(GravityMagic::projectileTick);
        NeoForge.EVENT_BUS.addListener(GravityMagic::restoreProjectile);
        NeoForge.EVENT_BUS.addListener(GravityMagic::slap);
        NeoForge.EVENT_BUS.addListener(GravityMagic::track);
        NeoForge.EVENT_BUS.addListener(CajaPrison::returnCaptive);
        NeoForge.EVENT_BUS.addListener(TerrainDebris::tick);
        NeoForge.EVENT_BUS.addListener(EyeMagic::spawnNinja);
        NeoForge.EVENT_BUS.addListener(EyeMagic::ninjaLoot);
        NeoForge.EVENT_BUS.addListener(EyeMagic::defend);
        NeoForge.EVENT_BUS.addListener(EyeMagic::track);
        NeoForge.EVENT_BUS.addListener(EyeMagic::logout);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,
                (net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) -> {
                    if (event.getEntity() instanceof ServerPlayer player) MagicCasting.transferSession(player);
                });
        NeoForge.EVENT_BUS.addListener(EyeMagic::dimensionChanged);
        NeoForge.EVENT_BUS.addListener(EyeMagic::protectEncounter);
        NeoForge.EVENT_BUS.addListener(EyeMagic::lockEncounterTarget);
        NeoForge.EVENT_BUS.addListener(ElementalMagic::defend);
        NeoForge.EVENT_BUS.addListener(FireProgression::defend);
        NeoForge.EVENT_BUS.addListener(OriginPath::defend);
        NeoForge.EVENT_BUS.addListener(OriginPath::mine);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,FormRuntime::nativePower);
        NeoForge.EVENT_BUS.addListener(FormRuntime::defend);
        NeoForge.EVENT_BUS.addListener(FormRecovery::logout);
        NeoForge.EVENT_BUS.addListener(WindPassives::defend);
        NeoForge.EVENT_BUS.addListener(EarthProgression::defend);
        NeoForge.EVENT_BUS.addListener(LightningTechniques::punch);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,BloodResonance::reinforce);
        NeoForge.EVENT_BUS.addListener(BloodResonance::landed);
        NeoForge.EVENT_BUS.addListener(FullbringManifest::landed);
        NeoForge.EVENT_BUS.addListener(FlowingScales::landed);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, EarthProgression::mined);
        NeoForge.EVENT_BUS.addListener(PrimordialTide::defend);
        NeoForge.EVENT_BUS.addListener(FireAvatar::summons);
        NeoForge.EVENT_BUS.addListener(FireAvatar::summonDrops);
        NeoForge.EVENT_BUS.addListener(FireAvatar::summonExperience);
        NeoForge.EVENT_BUS.addListener(FireAvatar::summonHit);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, CurtainVeils::projectileImpact);
        NeoForge.EVENT_BUS.addListener(CurtainVeils::dimensionChanged);
        NeoForge.EVENT_BUS.addListener(ReverseTechnique::damaged);
        NeoForge.EVENT_BUS.addListener(RitualSpells::logout);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,CursedMagic::melee);
        NeoForge.EVENT_BUS.addListener(HeianSynergy::landed);
        NeoForge.EVENT_BUS.addListener(CursedMagic::blockCleave);
        NeoForge.EVENT_BUS.addListener(CursedMagic::logout);
        NeoForge.EVENT_BUS.addListener(CursedMagic::loot);
        NeoForge.EVENT_BUS.addListener(GumGumProgression::loot);
        NeoForge.EVENT_BUS.addListener(GumGumProgression::damage);
        NeoForge.EVENT_BUS.addListener(GumGumProgression::tracking);
        NeoForge.EVENT_BUS.addListener(GumGumProgression::logout);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, QuincyMagic::guard);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, SparringCurtain::limitDamage);
        NeoForge.EVENT_BUS.addListener(QuincyMagic::damaged);
        NeoForge.EVENT_BUS.addListener(StormMagic::damaged);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, StormMagic::lightning);
        NeoForge.EVENT_BUS.addListener(StormMagic::lightningEnded);
        NeoForge.EVENT_BUS.addListener(StormMagic::logout);
        NeoForge.EVENT_BUS.addListener(QuincyMagic::logout);
        NeoForge.EVENT_BUS.addListener(Ransotengai::tick);
        NeoForge.EVENT_BUS.addListener(Ransotengai::teleported);
        if (PlayerClass.ENABLED) {
            NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, ClassProgress::onKill);
            NeoForge.EVENT_BUS.addListener(ClassSkills::damage);
            NeoForge.EVENT_BUS.addListener(ClassSkills::landed);
            NeoForge.EVENT_BUS.addListener(ClassSkills::fall);
            NeoForge.EVENT_BUS.addListener(ClassSkills::visibility);
            NeoForge.EVENT_BUS.addListener(ClassSkills::knockback);
            NeoForge.EVENT_BUS.addListener(ClassSkills::logout);
            NeoForge.EVENT_BUS.addListener(ClassWards::applicable);
        }
        NeoForge.EVENT_BUS.addListener(VampireMagic::maskDamage);
        NeoForge.EVENT_BUS.addListener(VampireMagic::drops);
        NeoForge.EVENT_BUS.addListener(VampireMagic::killed);
        NeoForge.EVENT_BUS.addListener(VampireMagic::freeze);
        NeoForge.EVENT_BUS.addListener(VampireMagic::logout);
        NeoForge.EVENT_BUS.addListener(AscendedMagic::incoming);
        NeoForge.EVENT_BUS.addListener(AscendedMagic::combat);
        NeoForge.EVENT_BUS.addListener(AscendedMagic::logout);
        NeoForge.EVENT_BUS.addListener(ExplosiveTouch::hit);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) ShadowMagic.clear(player);
        });
        NeoForge.EVENT_BUS.addListener(BloodMagic::villagerDrops);
        NeoForge.EVENT_BUS.addListener(BloodMagic::strike);
        NeoForge.EVENT_BUS.addListener(BloodMagic::damage);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,CombatControls::damage);
        NeoForge.EVENT_BUS.addListener(CombatControls::logout);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,HeavenlyPhysiology::damage);
        NeoForge.EVENT_BUS.addListener(HeavenlyPhysiology::logout);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,HeavenlyReflexes::damage);
        NeoForge.EVENT_BUS.addListener(HeavenlyReflexes::logout);
        NeoForge.EVENT_BUS.addListener(HeavenlyMotion::logout);
        NeoForge.EVENT_BUS.addListener(HeavenlySupreme::logout);
        NeoForge.EVENT_BUS.addListener(CombatControls::startTracking);
        NeoForge.EVENT_BUS.addListener(BloodMagic::tendrilMelee);
        NeoForge.EVENT_BUS.addListener(BloodMagic::safeLanding);
        NeoForge.EVENT_BUS.addListener(KiMagic::landing);
        NeoForge.EVENT_BUS.addListener(BloodMagic::startTracking);
        NeoForge.EVENT_BUS.addListener(BloodMagic::logout);
        NeoForge.EVENT_BUS.addListener(MasteredMagic::logout);
        NeoForge.EVENT_BUS.addListener(HollowMagic::logout);
        NeoForge.EVENT_BUS.addListener(SaiyanMagic::logout);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, SaiyanMagic::witnessPetDeath);
        NeoForge.EVENT_BUS.addListener(TargetLock::logout);
        NeoForge.EVENT_BUS.addListener(ObservatoryCore::protect);
        NeoForge.EVENT_BUS.addListener(ObservatoryCore::defeated);
        NeoForge.EVENT_BUS.addListener(UtilityMagic::playerDamage);
        NeoForge.EVENT_BUS.addListener(ExpansionMagic::damageTaken);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, DivineCombat::melee);
        NeoForge.EVENT_BUS.addListener(DivineCombat::incoming);
        NeoForge.EVENT_BUS.addListener(DivineCombat::logout);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, CombatControls::attack);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, FightingStyles::gate);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, CombatMelee::attack);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, FightingStyles::accepted);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, FightingStyles::damage);
        NeoForge.EVENT_BUS.addListener(FightingStyles::landed);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,CombatFlow::ordinaryHit);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST,CombatFlow::incoming);
        NeoForge.EVENT_BUS.addListener(BindingVow::damage);
        NeoForge.EVENT_BUS.addListener(BindingVow::heal);
        NeoForge.EVENT_BUS.addListener(BindingVow::shield);
        NeoForge.EVENT_BUS.addListener(BindingVow::villager);
        NeoForge.EVENT_BUS.addListener(FightingStyles::logout);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, ExpansionMagic::trackMelee);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, ExpansionMagic::reinforceMelee);
        NeoForge.EVENT_BUS.addListener(ExpansionMagic::landedMelee);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, AnimeMagic::trackMelee);
        NeoForge.EVENT_BUS.addListener(AnimeMagic::landedMelee);
        NeoForge.EVENT_BUS.addListener(ClosedDomains::attack);
        NeoForge.EVENT_BUS.addListener(ClosedDomains::projectileSpawn);
        NeoForge.EVENT_BUS.addListener(ClosedDomains::startItemUse);
        NeoForge.EVENT_BUS.addListener(BloodMagic::startFood);
        NeoForge.EVENT_BUS.addListener(ClosedDomains::damage);
        NeoForge.EVENT_BUS.addListener(EndVoidDiscovery::voidDamage);
        NeoForge.EVENT_BUS.addListener(ClosedDomains::teleport);
        NeoForge.EVENT_BUS.addListener(ClosedDomains::travel);
        NeoForge.EVENT_BUS.addListener(ClosedDomains::moved);
        NeoForge.EVENT_BUS.addListener(ClosedDomains::logout);
        NeoForge.EVENT_BUS.addListener(ClosedDomains::changedDimension);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, ClosedDomains::died);
        NeoForge.EVENT_BUS.addListener(ClosedDomains::unload);
        NeoForge.EVENT_BUS.addListener(CombatClashes::unload);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::interact);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::protect);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::contributed);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,DimensionalGates::death);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::drops);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::experience);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::protectBreak);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::protectPlace);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::travel);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::teleport);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::unload);
        NeoForge.EVENT_BUS.addListener(DimensionalGates::orphan);
        NeoForge.EVENT_BUS.addListener(AnimeMagic::logout);
        NeoForge.EVENT_BUS.addListener(ExpansionMagic::shieldDamage);
        NeoForge.EVENT_BUS.addListener(ExpansionMagic::logout);
        NeoForge.EVENT_BUS.addListener(MagicMobs::naturalSpawn);
        NeoForge.EVENT_BUS.addListener(MagicMobs::aura);
        NeoForge.EVENT_BUS.addListener(MagicMobs::attack);
        NeoForge.EVENT_BUS.addListener(MagicMobs::drops);
        NeoForge.EVENT_BUS.addListener(TrialAltar::protect);
        NeoForge.EVENT_BUS.addListener(TrialAltar::death);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST,CelestialContracts::death);
        NeoForge.EVENT_BUS.addListener(TrialAltar::contributionDamage);
        NeoForge.EVENT_BUS.addListener(TrialAltar::discardOrphan);
        NeoForge.EVENT_BUS.addListener(HuecoTravel::protectReturn);
        NeoForge.EVENT_BUS.addListener(HuecoMagic::guard);
        NeoForge.EVENT_BUS.addListener(HuecoMagic::softenKnockback);
        NeoForge.EVENT_BUS.addListener(Fullbring::protectTrial);
        NeoForge.EVENT_BUS.addListener(Fullbring::trialDeath);
        NeoForge.EVENT_BUS.addListener(Fullbring::lockTarget);
        NeoForge.EVENT_BUS.addListener(Fullbring::noDrops);
        NeoForge.EVENT_BUS.addListener(Fullbring::noExperience);
        NeoForge.EVENT_BUS.addListener(Fullbring::discardOrphan);
        NeoForge.EVENT_BUS.addListener(Fullbring::logout);
        NeoForge.EVENT_BUS.addListener(FinalExplosion::logout);
        NeoForge.EVENT_BUS.addListener(FinalExplosion::landing);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, HollowRebirth::onDeath);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, EyeMagic::encounterDeath);
        NeoForge.EVENT_BUS.addListener(HollowRebirth::preventDamage);
        NeoForge.EVENT_BUS.addListener(HollowRebirth::melee);
        NeoForge.EVENT_BUS.addListener(HollowReiatsu::landed);
        NeoForge.EVENT_BUS.addListener(HollowReiatsu::landing);
        NeoForge.EVENT_BUS.addListener(HollowRebirth::logout);
        NeoForge.EVENT_BUS.addListener(HollowRebirth::startTracking);
        NeoForge.EVENT_BUS.addListener(TrueVastoLorde::startTracking);
        NeoForge.EVENT_BUS.addListener(TrueVastoLorde::logout);
        NeoForge.EVENT_BUS.addListener(HollowMagic::startTracking);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) -> {
                    if (event.getEntity() instanceof ServerPlayer player) MagicCasting.transferDimension(player);
                    TemporalMagic.sync(event.getEntity());
                });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) ->
                TemporalMagic.sync(event.getEntity()));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) ->
                TemporalMagic.sync(event.getEntity()));

    }

    public static Identifier entityId(String path){return Identifier.fromNamespaceAndPath("veil",path);}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        for(var kind:CelestialEnvoy.Kind.values())event.put(CelestialEnvoy.type(kind),CelestialEnvoy.attributes().build());
        for(var kind:PlanetCreature.Kind.values())event.put(PlanetCreature.type(kind),PlanetCreature.attributes(kind).build());
        event.put(VEIL_ECHO.get(), VeilEcho.attributes().build());
        event.put(SHADOW_CLONE.get(), ShadowClone.attributes().build());
        event.put(FLAME_AVATAR.get(), FlameAvatarMob.attributes().build());
        event.put(TEMPEST_AVATAR.get(), TempestAvatar.attributes().build());
        event.put(STORM_GUARDIAN.get(), StormGuardian.attributes().build());
        event.put(CENTIPEDE_SPAWN.get(), CentipedeSpawn.attributes().build());
        event.put(TRAINING_DUMMY.get(), TrainingDummy.attributes().build());
        event.put(ZANGETSU.get(), ZangetsuSpirit.attributes().build());
        event.put(INNER_HOLLOW.get(), ZangetsuSpirit.attributes().build());
        event.put(QUINCY_ASCENDANT.get(), QuincyAscendant.attributes().build());
        event.put(ROGUE_NINJA.get(), RogueNinja.attributes().build());
        for (BankaiRelics.Kind kind : BankaiRelics.Kind.values())
            event.put(bankaiCaptainType(kind), BankaiCaptain.attributes(kind).build());
        event.put(COMBINED_ZANPAKUTO_SPIRIT.get(), ZangetsuSpirit.attributes()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 600)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, .92).build());
        event.put(PARALLAX_KEEPER.get(), ParallaxKeeper.attributes().build());
        event.put(GRAVITY_GUARDIAN.get(),GravityGuardian.attributes().build());
        for (HollowMob.Kind kind : HollowMob.Kind.values()) event.put(hollowType(kind), HollowMob.attributes(kind).build());
    }

    public static EntityType<HollowMob> hollowType(HollowMob.Kind kind) {
        return HOLLOWS.get(kind).get();
    }

    private static void placements(RegisterSpawnPlacementsEvent event) {
        for(var kind:PlanetCreature.Kind.values())event.register(PlanetCreature.type(kind),SpawnPlacementTypes.ON_GROUND,Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,PlanetCreature::naturalSpawn,RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(hollowType(HollowMob.Kind.MASKED), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, HollowMob::naturalSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(hollowType(HollowMob.Kind.SCOUT), SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, HollowMob::naturalSpawn, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private static final class SpellItem extends Item {
        private final Spell spell;

        private SpellItem(Spell spell) {
            super(new Properties().stacksTo(16).setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id(spell.id + "_spell"))));
            this.spell = spell;
        }

        @Override
        public Component getName(ItemStack stack) {
            return Component.literal(spell.school().label + " · ")
                    .append(Component.translatable("item.maxmod.technique_fragment", spell.nameText()));
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer serverPlayer) {
                if (spell == Spell.SENBONZAKURA_KAGEYOSHI) {
                    serverPlayer.sendSystemMessage(Component.literal("Senbonzakura is captured using a Wandenreich Medallion."), true);
                    return InteractionResult.FAIL;
                }
                if (spell.fragmentFromMastery()) {
                    serverPlayer.sendSystemMessage(Spellbook.knows(serverPlayer,spell)
                            ? Component.translatable("message.maxmod.already_learned",spell.nameText())
                            : Component.literal("Complete the mastery requirements in the Veil Codex. This technique unlocks automatically; no fragment is required."),true);
                    return InteractionResult.FAIL;
                }
                if (!spell.hasScroll() || spell.masteryOnlyFragment()) {
                    serverPlayer.sendSystemMessage(Component.literal("This fragment represents a technique acquired through its existing discipline-specific progression. It cannot bypass that requirement."), true);
                    return InteractionResult.FAIL;
                }
                if (spell.creativeOnly() && !serverPlayer.isCreative()) return InteractionResult.FAIL;
                if (!serverPlayer.isCreative() && QuincyMagic.usesRanks(spell)) {
                    serverPlayer.sendSystemMessage(Component.literal("Learn Quincy techniques through the Pendant, Reishi Temple, or mastery progression."), true);
                    return InteractionResult.FAIL;
                }
                if (spell.fullbringRequirement() > Spellbook.fullbringStage(serverPlayer) && !serverPlayer.isCreative()) {
                    serverPlayer.sendSystemMessage(Component.translatable("message.maxmod.fullbring.scroll_locked"), true);
                    return InteractionResult.FAIL;
                }
                Component prerequisite = DisciplineProgression.missing(serverPlayer, spell);
                if (prerequisite != null) {
                    serverPlayer.sendSystemMessage(prerequisite, true);
                    return InteractionResult.FAIL;
                }
                if (!Spellbook.learn(serverPlayer, spell)) {
                    serverPlayer.sendSystemMessage(Component.translatable("message.maxmod.already_learned", spell.nameText()), true);
                    return InteractionResult.FAIL;
                }
                stack.shrink(1);
                serverPlayer.sendSystemMessage(Component.translatable("message.maxmod.learned", spell.nameText())
                        .withStyle(ChatFormatting.GOLD), true);
                player.playSound(net.minecraft.sounds.SoundEvents.ENCHANTMENT_TABLE_USE, 0.8f, 1.3f);
            }
            return InteractionResult.SUCCESS;
        }
    }
}


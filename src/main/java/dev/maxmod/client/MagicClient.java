package dev.maxmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.maxmod.MagicNetwork;
import dev.maxmod.MaxMod;
import dev.maxmod.Accessories;
import dev.maxmod.Spell;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class MagicClient {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(MaxMod.id("magic"));
    private static final KeyMapping BOOK = key("spellbook", GLFW.GLFW_KEY_B);
    private static final KeyMapping LOCK = key("lock_target", GLFW.GLFW_KEY_Z);
    private static final KeyMapping DODGE = key("dodge",GLFW.GLFW_KEY_LEFT_ALT);
    private static final KeyMapping BLOCK = key("block",GLFW.GLFW_KEY_H);
    private static final KeyMapping FREE_CAMERA = key("debug_free_camera",GLFW.GLFW_KEY_F8);
    private static final KeyMapping VEILFX_STUDIO = key("veilfx_studio",GLFW.GLFW_KEY_F9);
    private static int dodgeChoice=-1;
    private static boolean dodgeAlternate,dodgeHeld,blockSent;
    private static long blockRefresh;
    private static final KeyMapping PENDANT_BOW = key("pendant_bow", GLFW.GLFW_KEY_U);
    private static final KeyMapping BANKAI_ALTERNATE = key("bankai_alternate", GLFW.GLFW_KEY_UNKNOWN);
    static final KeyMapping[] KEYS = {
            key("cast_1", GLFW.GLFW_KEY_C), key("cast_2", GLFW.GLFW_KEY_V),
            key("cast_3", GLFW.GLFW_KEY_G), key("cast_4", GLFW.GLFW_KEY_R),
            key("cast_5", GLFW.GLFW_KEY_X)
    };

    private static final Map<Integer, Pose> POSES = new HashMap<>();
    private static final Map<Integer, TendrilPose> TENDRILS = new HashMap<>();
    private static final Map<Integer,Integer> KAGUNE_RESOURCE=new HashMap<>();
    public static int kaguneResource(int owner){return KAGUNE_RESOURCE.getOrDefault(owner,0);}
    private static final Map<Integer, TendrilPose> RETRACTING_TENDRILS = new HashMap<>();
    private static final boolean[] CAST_HELD = new boolean[Spell.SLOT_COUNT];
    private static final boolean[] FULLBRING_BLAST_HELD=new boolean[Spell.SLOT_COUNT];
    private static boolean badgeGuardSent;
    private static final long[] READY_AT = new long[Spell.values().length];
    private static int bowSlot = -1;
    private static KeyMapping pendantInput;
    private static boolean pendantUseHeld;
    private static int healingSlot = -1;
    private static int amonAbsorptionSlot = -1;
    private static Spell favored;
    private static dev.maxmod.VowKind vowKind;
    private static MagicNetwork.VowReveal revealedVow;
    private static long revealReceived;
    public static void receive(MagicNetwork.VowReveal value){revealedVow=value;var level=Minecraft.getInstance().level;revealReceived=level==null?0:level.getGameTime();}
    private static long vollstandigUntil;
    private static final java.util.Set<Integer> BLUT_RED = new java.util.HashSet<>();
    private static final java.util.Map<Integer, Long> BLUT_VEINS = new java.util.HashMap<>();
    private static long curseUntil;
    private static boolean cleave;
    private static int[] mastery = new int[0];
    static int fireStage;
    static float fireHeat;
    static boolean blackFireProfile;
    private static MagicNetwork.FireStatus fireStatus;
    private static MagicNetwork.BloodStatus bloodStatus;
    private static long voidStarted, voidUntil;
    static int waterStage;
    static MagicNetwork.SharinganStatus sharinganStatus = new MagicNetwork.SharinganStatus(0,0,0,false);
    static int completedTrials, ritualDiscoveries;
    static dev.maxmod.MatrixLoadouts.State savedLoadouts = new dev.maxmod.MatrixLoadouts.State(java.util.List.of());
    private static final dev.maxmod.MatrixRecords.State EMPTY_RECORDS =
            new dev.maxmod.MatrixRecords.State(java.util.List.of(), java.util.List.of(), "", false, java.util.List.of());
    static dev.maxmod.MatrixRecords.State records = EMPTY_RECORDS;

    public static void receive(dev.maxmod.MatrixRecords.State state) {
        updateLevel(Minecraft.getInstance());
        MatrixNotifications.update(records, state);
        records = state;
    }

    public static void receive(dev.maxmod.MatrixLoadouts.State state) { if(state.restricted()==restricted())savedLoadouts = state; }
    static int[] disciplineStages = new int[0];
    private static int alternates;
    private static boolean sealed;
    private static final Map<Integer, Long> MANTLES = new HashMap<>();
    private static final Map<Integer, Long> MANTLE_STARTS=new HashMap<>();
    private static boolean blackFlashArmed;
    private static ClientLevel currentLevel;
    private static BitSet learned = new BitSet();
    static final BitSet enabledPassives = new BitSet();
    private static int playerClass = -2;
    private static int classLevel;
    private static int classXp;
    private static int[] slots = {-1, -1, -1, -1, -1};
    private static int targetId = -1;
    private static boolean lockHeld;
    private static boolean jumpHeld;
    private static boolean guardSent;
    private static long refreshGuardAt;
    private static boolean mugetsuSpent;
    private static long dangaiEnds;
    private static boolean mugetsuReleasing;
    private static boolean dangaiRestorationPending;
    private static boolean twinAnchor;
    private static long hollowUntil;
    private static final Map<Integer, Long> SAIYAN = new HashMap<>();
    private static boolean divergentFist;
    private static long flightUntil;
    private static final Map<Integer,MagicNetwork.FlightState> FLIGHT_STATES=new HashMap<>();
    private static int flightKeys;
    private static long flightLiftEnd;
    public static int flightKeys(int id){var game=Minecraft.getInstance();var s=flightState(id);return game.player!=null&&game.player.getId()==id?flightKeys:s==null?0:s.keys();}
    public static void receive(MagicNetwork.FlightState state){
        if(state.active())FLIGHT_STATES.put(state.entity(),state);else FLIGHT_STATES.remove(state.entity());
        var game=Minecraft.getInstance();
        if(game.player!=null&&game.level!=null&&state.entity()==game.player.getId()){
            flightLiftEnd=state.active()?game.level.getGameTime()+state.takeoff():0;
        }
    }
    public static MagicNetwork.FlightState flightState(int entity){return FLIGHT_STATES.get(entity);}
    public static Vec3 flightVelocity(net.minecraft.client.player.LocalPlayer p){
        var state=flightState(p.getId());
        if(state==null)return p.getDeltaMovement();
        int remaining=(int)(flightLiftEnd-p.level().getGameTime());
        if(remaining>0)return new Vec3(0,dev.maxmod.FlightMotion.lift(Math.max(0,12-remaining)),0);
        var target=lockedTarget(Minecraft.getInstance());
        Vec3 direction=target==null?null:target.getBoundingBox().getCenter().add(0,target.getBbHeight()*.22,0).subtract(p.getEyePosition());
        return dev.maxmod.FlightMotion.step(p.getDeltaMovement(),p.getLookAngle(),p.getYRot(),direction,flightKeys,state.overdrive());
    }
    private static boolean noCooldowns;
    private record MaskState(int rank,long start,long until,boolean removing){}
    private record PrimalFacing(float oldYaw, float oldPitch, float yaw, float pitch, long at) {}
    private static PrimalFacing primalFacing;
    private static final Map<Integer, MaskState> HOLLOW_MASKS = new HashMap<>();
    private record HierroState(long at, long until, boolean landed) {}
    private static final Map<Integer, HierroState> HIERRO = new HashMap<>();
    private static final Map<Integer, MagicNetwork.Rebirth> REBIRTHS = new HashMap<>();
    private static long worldStoppedUntil;
    private static boolean timeLocked;
    private static boolean susanoo;
    private static final java.util.Map<Integer, Vec3> GRAVITY_AXES = new java.util.HashMap<>();
    private static final java.util.Map<Integer, Long> DIVERGENT_ARMS = new java.util.HashMap<>();
    private record ShieldVisual(long end, boolean dark) {}
    private static final Map<Integer, ShieldVisual> FLAME_SHIELDS = new HashMap<>();
    private static final Map<Integer, ShieldVisual> INFERNAL_FORMS = new HashMap<>();
    private static Vec3 stasisCenter = Vec3.ZERO;
    private static int stasisHalf;
    private static int[] movingInStasis = new int[0];
    private static net.minecraft.client.CameraType oldRebirthCamera;
    private static int preset;
    private static int[] sensedIds = new int[0];
    private static int physicalCount;
    private static long physicalUntil,absoluteUntil;
    public static void receive(MagicNetwork.PhysicalForm status){
        var game=Minecraft.getInstance();updateLevel(game);
        absoluteUntil=game.level==null||status.ticks()<=0?0:game.level.getGameTime()+status.ticks();
    }
    static int absoluteTicks(){
        var game=Minecraft.getInstance();
        return !restricted()||game.level==null?0:(int)Math.clamp(absoluteUntil-game.level.getGameTime(),0,600);
    }
    static int physicalStage(){
        return dev.maxmod.HeavenlyRestriction.stageFor(restricted(),m->knows(m.spell())&&m.spell().disciplineMasteryRank(masteryUses(m.spell()))>=m.rank());
    }
    static int physicalThreats(long now){
        return restricted()&&physicalStage()>=3&&now<physicalUntil?physicalCount:0;
    }
    private static long sensedUntil;
    private static int[] spiritualIds = new int[0];
    private static long spiritualUntil;
    private static int[] tracedIds = new int[0];
    private static long tracedUntil;

    private MagicClient() {}

    public record Pose(Spell spell, long start, MagicNetwork.CastPhase phase) {
        int duration() {
            if(phase==MagicNetwork.CastPhase.CHARGE){
                switch(spell){case KAGUNE_IMPALE:return 60;case POINT_BLANK_CERO:return 38;case FLAME_FIST:return 22;case METEOR_COMBINATION:return 34;case FLASH_STEP_ASSAULT:return 22;default:break;}
            }
            if (phase == MagicNetwork.CastPhase.CHARGE || phase == MagicNetwork.CastPhase.CHANNEL) return Integer.MAX_VALUE;
            return switch (spell) {
                case STEAM_SPLIT -> dev.maxmod.SteamTechniques.rotationTicks() + 3;
                case STEAM_BEAM -> 35;
                case DECAY_GRASP -> 31;
                case BLOOD_BEAM -> Spell.BLOOD_BEAM_WINDUP + 8;
            case SPEED_BARRAGE -> 44;
            case SPEED_DODGE -> 12;
            case LIGHTNING_THROW -> 18;
            case VORTEX -> 36;
            case FLASH_TIME -> 18;
            case TORNADO_SUMMON -> 24;
            case INFINITE_MASS_PUNCH -> 42;
            case GOD_OF_SPEED -> 32;
                case SPATIAL_FOLD -> 18;
                case RIFT_ANCHOR,RIFT_GATE -> 28;
                case SPATIAL_SHEAR -> 20;
                case HR_PRESSURE_STRIKE,HR_BURST_STEP,HR_IRON_STANCE -> 14;
                case HR_SKYBREAK -> 26;
                case HR_RISING_IMPACT,HR_COUNTER_STANCE -> 16;
                case HR_AIR_CANNON,HR_METEOR_CRASH -> 22;
                case HR_FLASH_ASSAULT,HR_WALL_KICK -> 14;
                case HR_GROUND_RUPTURE -> 26;
                case HR_LIMIT_BREAK -> 20;
                case HR_ABSOLUTE_PHYSIQUE -> 36;
                case FROST_NOVA,FROST_WARD -> 22;
                case GLACIAL_SURGE -> 28;
                case WHITEOUT -> 40;
                case GARGANTA_ECHO -> 24;
                case HOLLOWFICATION -> 28;
                case SUDO_VASTO_LORDE -> SUDO_REVEAL_TICKS;
                case FULLBRING_MANTLE -> Spell.FULLBRING_SUMMON_TICKS;
                case FULLBRING_CLAD -> 30;
                case CROSS_FANG, ENERGY_BARRAGE -> 16;
                case MUGETSU -> switch (phase) {
                    case DANGAI_RISE -> Spell.DANGAI_AWAKEN_TICKS;
                    case DANGAI_PREVIEW -> 100;
                    case START -> Spell.MUGETSU_TRANSFORM_TICKS + 2;
                    default -> Spell.MUGETSU_DISSIPATION_TICKS;
                };
                case FINAL_EXPLOSION -> phase == MagicNetwork.CastPhase.START ? Spell.FINAL_EXPLOSION_WINDUP + 6 : 25;
                case CHIDORI -> phase == MagicNetwork.CastPhase.START ? Spell.CHIDORI_WINDUP + 9 : 16;
                case RAIGO -> phase == MagicNetwork.CastPhase.START ? Spell.RAIGO_WINDUP + 2 : 20;
                case CERO -> 24;
                case CERO_DOBLE -> 38;
                case GRAN_REY_CERO -> phase == MagicNetwork.CastPhase.CHARGE || phase == MagicNetwork.CastPhase.START ? Spell.GRAN_REY_WINDUP * 3 + 20 : 34;
                case KAMEHAMEHA, BLACK_KAMEHAMEHA -> 38;
                case CENTIPEDE -> Spell.CENTIPEDE_ENTRY_TICKS + 5;
                case DIVINE_ENERGY_SCYTHE -> phase==MagicNetwork.CastPhase.SLAM?14:10;
                case SOLAR_FLARE -> 10;
                case DRAGON_FIST -> phase == MagicNetwork.CastPhase.START ? Spell.DRAGON_FIST_WINDUP + 3 : 18;
                case SPECIAL_BEAM_CANNON -> phase == MagicNetwork.CastPhase.START ? Spell.SPECIAL_BEAM_WINDUP + 3 : 15;
                case SENBONZAKURA_KAGEYOSHI -> phase == MagicNetwork.CastPhase.START ? Spell.SENBONZAKURA_WINDUP + 3 : 18;
                default -> 20;
            };
        }
    }

    record TendrilPose(long until, boolean guarding, long guardChanged, MagicNetwork.TendrilMotion motion,
                      long motionAt, int limb, float reach, long formedAt, boolean alternate, boolean striding,
                      boolean climbing, dev.maxmod.KaguneForm shape, int stage, int sanity, int priorStage, long stageAt,
                      int anatomy, int mentalDrain, float previousDrain, long drainAt) {
        int centipedeCount() { return evolved() ? Math.min(2, stage) : dev.maxmod.KaguneAnatomy.centipedes(anatomy); }
        int limbCount() { return shape == dev.maxmod.KaguneForm.BLOOD ? dev.maxmod.KaguneForm.bloodLimbCount(stage) : dev.maxmod.KaguneAnatomy.limbs(anatomy); }
        float drain(long now, float partial) { return Mth.lerp(Mth.clamp((now - drainAt + partial) / 20f, 0, 1), previousDrain, mentalDrain) / 100f; }
        // Legacy Studio anatomy identities are independent of live stance selection.
        TendrilPose(long until, boolean guarding, long guardChanged, MagicNetwork.TendrilMotion motion,
                    long motionAt, int limb, float reach, boolean evolved, long formedAt, boolean alternate,
                    boolean striding, boolean climbing, boolean water, int anatomy, int mentalDrain, float previousDrain, long drainAt) {
            this(until, guarding, guardChanged, motion, motionAt, limb, reach, formedAt, alternate, striding, climbing,
                    previewShape(anatomy, evolved, water), previewStage(anatomy, evolved, water), 100 - mentalDrain,
                    0, formedAt, anatomy, mentalDrain, previousDrain, drainAt);
        }
        private static dev.maxmod.KaguneForm previewShape(int anatomy, boolean evolved, boolean water) {
            if (water) return dev.maxmod.KaguneForm.WATER;
            if (anatomy >= 3 && anatomy <= 5) return dev.maxmod.KaguneForm.CENTIPEDE;
            return switch (anatomy) {
                case 6 -> dev.maxmod.KaguneForm.REFINED_CLAW;
                case 7 -> dev.maxmod.KaguneForm.DRAGON_GUARD;
                case 8 -> dev.maxmod.KaguneForm.DRAGON_BLADE;
                default -> dev.maxmod.KaguneForm.BLOOD;
            };
        }
        private static int previewStage(int anatomy, boolean evolved, boolean water) {
            return evolved && anatomy <= 5 ? Math.clamp(anatomy - 2, 1, 3)
                    : water ? 4 : anatomy <= 2 ? (anatomy == 1 ? 1 : 3) : 1;
        }
        boolean evolved() { return shape == dev.maxmod.KaguneForm.CENTIPEDE; }
        boolean water() { return shape == dev.maxmod.KaguneForm.WATER; }
        Spell spell() {
            return switch (shape) {
                case CENTIPEDE -> Spell.CENTIPEDE;
                case REFINED_CLAW, REFINED_TENDRIL -> Spell.REFINED_KAGUNE;
                case DRAGON_GUARD, DRAGON_BLADE, DRAGON_BURROW -> Spell.KAGUNE_DRAGON;
                case WATER -> Spell.WATER_TENTACLES;
                default -> Spell.BLOOD_TENDRILS;
            };
        }
        float guardBlend(long now, float partialTick) {
            float f = Mth.clamp((now - guardChanged + partialTick) / 4, 0, 1);
            return guarding ? f : 1 - f;
        }
    }

    @SubscribeEvent
    public static void registerCamouflageModels(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult event){CamouflageGlassModels.bake(event);}
    @SubscribeEvent
    public static void registerManaFurnaceScreen(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event){
        event.register(MaxMod.MANA_FURNACE_MENU.get(),net.minecraft.client.gui.screens.inventory.FurnaceScreen::new);
    }

    private static boolean specialAttackHeld;
    private static MagicNetwork.Control specialAttack(Minecraft game){
        if(game.player==null||game.level==null)return null;
        int id=game.player.getId();
        if(AmonFormLayer.specialMelee(id))return MagicNetwork.Control.AMON_SWING;
        if(BankaiRelicLayer.active(id)&&dev.maxmod.BankaiMedallionItem.sustained(game.player.getMainHandItem()))return MagicNetwork.Control.BANKAI_SWING;
        if(susanoo)return MagicNetwork.Control.SUSANOO_SWING;
        if(TENDRILS.get(id)!=null)return MagicNetwork.Control.LASH;
        if(game.player.getMainHandItem().isEmpty()&&DivineScytheLayer.active(id))return MagicNetwork.Control.SCYTHE_SWING;
        return null;
    }
    /** True for forms that replace native attacks, not forms that augment native weapon hits. */
    public static boolean interceptFormUpswing(){
        var game=Minecraft.getInstance();
        if(DebugFreeCamera.active())return true;
        var route=specialAttack(game);
        if(route==null)return false;
        if(!specialAttackHeld&&game.options.keyAttack.isDown()&&game.gui.screen()==null
                &&game.isWindowActive()&&game.player.isAlive()&&!game.player.isSpectator()
                &&starterUnlocked()&&!motionLocked()&&!hitstunned(game.player.getId())&&!BLOCK.isDown()){
            specialAttackHeld=true;send(route);
        }
        return true;
    }
    // Better Combat can consume the vanilla interaction callback. Poll a physical
    // press as a fallback, sharing the latch with the event to avoid duplicate input.
    private static void tickSpecialAttack(Minecraft game){
        if(!game.options.keyAttack.isDown()){specialAttackHeld=false;return;}
        if(specialAttackHeld)return;
        specialAttackHeld=true;
        if(game.gui.screen()!=null||!game.isWindowActive()||game.player.isSpectator()||!game.player.isAlive()
            ||!starterUnlocked()||motionLocked()||hitstunned(game.player.getId())||BLOCK.isDown())return;
        var route=specialAttack(game);if(route!=null)send(route);
    }
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void tendrilAttack(InputEvent.InteractionKeyMappingTriggered event) {
        if (DebugFreeCamera.active() || motionLocked()) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        Minecraft game = Minecraft.getInstance();
        if (game.player == null || game.level == null || game.player.isSpectator()) return;
        if(event.isUseItem()&&game.level.dimension()==dev.maxmod.SpacePlanets.LEVEL&&event.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND&&game.player.getMainHandItem().isEmpty()){
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.PlanetClick());event.setCanceled(true);event.setSwingHand(true);return;
        }
        if(event.isUseItem()&&event.getHand()==net.minecraft.world.InteractionHand.MAIN_HAND
                &&trueVasto(game.player.getId(),game.level.getGameTime())&&trueVastoEntryAge(game.player.getId(),game.level.getGameTime(),0)<0
                &&game.player.getMainHandItem().isEmpty()&&game.player.getOffhandItem().isEmpty()&&!game.player.isShiftKeyDown()
                &&!(game.hitResult instanceof net.minecraft.world.phys.BlockHitResult&&game.hitResult.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK)){
            if(!BLOCK.isDown()&&!hitstunned(game.player.getId()))send(MagicNetwork.Control.HORN_CERO);
            event.setCanceled(true);event.setSwingHand(false);return;
        }
        var kagune = TENDRILS.get(game.player.getId());
        if (event.isUseItem() && kagune != null && kagune.shape().usesSecondary()
                && game.player.getMainHandItem().isEmpty()) {
            if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND && !BLOCK.isDown()
                    && !hitstunned(game.player.getId())) send(MagicNetwork.Control.KAGUNE_SECONDARY);
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if(event.isAttack()&&BLOCK.isDown()&&!(heian(game.player.getId())>=2&&game.player.getMainHandItem().isEmpty()&&game.player.getOffhandItem().isEmpty())){event.setCanceled(true);event.setSwingHand(false);return;}
        if(event.isAttack()){
            var route=specialAttack(game);
            if(route!=null){
                if(!specialAttackHeld&&!hitstunned(game.player.getId())){
                    specialAttackHeld=true;send(route);
                }
                event.setCanceled(true);event.setSwingHand(false);return;
            }
        }
        if (instinct && event.isUseItem() && !game.player.isShiftKeyDown()) {
            if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND) send(MagicNetwork.Control.INSTINCT_STEP);
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (event.isUseItem() && event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                && game.player.getMainHandItem().isEmpty() && game.hitResult instanceof net.minecraft.world.phys.EntityHitResult hit
                && hit.getEntity() instanceof net.minecraft.world.entity.LivingEntity) {
            for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
                if (spell(slot) == Spell.KAMUI) {
                    send(MagicNetwork.Control.KAMUI_TARGET);
                    event.setCanceled(true);
                    event.setSwingHand(false);
                    return;
                }
            }
        }
        if (event.isUseItem() && bowSlot == Accessories.PENDANT_BOW_SLOT) {
            event.setCanceled(true);
            event.setSwingHand(false);
            return;
        }
        if (!event.isAttack()) return;
        if ((game.level.getGameTime() < hollowUntil || mantle(game.player.getId(), game.level.getGameTime()))
                && game.player.getMainHandItem().is(net.minecraft.tags.ItemTags.SWORDS)) {
            send(MagicNetwork.Control.SWORD_SWING);
        }

    }

    @SubscribeEvent
    public static void rootBeam(MovementInputUpdateEvent event) {
        if(DebugFreeCamera.active()&&event.getEntity()==Minecraft.getInstance().player){
            var input=event.getInput();
            ((dev.maxmod.mixin.ClientInputAccessor)input).maxmod$setMoveVector(net.minecraft.world.phys.Vec2.ZERO);
            input.keyPresses=new net.minecraft.world.entity.player.Input(false,false,false,false,false,false,false);
            return;
        }
        Pose pose = pose(event.getEntity().getId());
        boolean beam = pose != null && pose.spell() == Spell.BLOOD_BEAM
                && (pose.phase() == MagicNetwork.CastPhase.CHANNEL || pose.phase() == MagicNetwork.CastPhase.START);
        beam |= pose != null && (pose.spell().kamehameha() || pose.spell() == Spell.CERO_DOBLE)
                && pose.phase() == MagicNetwork.CastPhase.CHANNEL;
        beam |= pose != null && (pose.spell() == Spell.LEGENDARY_SUPER_SAIYAN || pose.spell() == Spell.ULTRA_INSTINCT)
                && pose.phase() == MagicNetwork.CastPhase.CHARGE;
        beam |= pose != null && pose.spell() == Spell.VOLLSTANDIG && pose.phase() == MagicNetwork.CastPhase.CHARGE;
        beam |= event.getEntity().level().getGameTime() < chargeLockUntil;
        boolean kneeling = event.getEntity().onGround() && centipedeKneel(event.getEntity().getId(),
                event.getEntity().level().getGameTime()) > .04;
        var input = event.getInput();
        if (!beam && !kneeling && !motionLocked() && !hitstunned(event.getEntity().getId()) && event.getEntity().level().getGameTime() >= voidUntil) {
            var game=Minecraft.getInstance();
            // Align once BEFORE vanilla movement consumes yaw. A/D then use
            // vanilla tangential movement naturally; no second input remapping.
            if(event.getEntity()==game.player&&ownsLockLook())faceLockedTarget(game);
            if(event.getEntity()==game.player&&flightState(game.player.getId())!=null){
                var keys=input.keyPresses;
                flightKeys=(keys.forward()?1:0)|(keys.backward()?2:0)|(keys.left()?4:0)|(keys.right()?8:0)
                        |(keys.jump()?16:0)|(keys.shift()?32:0)|(keys.sprint()?64:0);
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.FlightInput(flightKeys));
            }
            return;
        }
        ((dev.maxmod.mixin.ClientInputAccessor) input).maxmod$setMoveVector(net.minecraft.world.phys.Vec2.ZERO);
        var keys = input.keyPresses;
        if(flightState(event.getEntity().getId())!=null){
            flightKeys=0;
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.FlightInput(0));
        }
        input.keyPresses = new net.minecraft.world.entity.player.Input(false, false, false, false, false, keys.shift(), false);
    }

    private static KeyMapping key(String id, int code) {
        return new KeyMapping("key.maxmod." + id, InputConstants.Type.KEYSYM, code, CATEGORY);
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(BOOK);
        event.register(LOCK);
        event.register(DODGE);
        event.register(BLOCK);
        event.register(FREE_CAMERA);
        event.register(VEILFX_STUDIO);
        event.register(PENDANT_BOW);
        event.register(BANKAI_ALTERNATE);
        for (KeyMapping key : KEYS) event.register(key);
    }

    @SubscribeEvent
    public static void registerHud(RegisterGuiLayersEvent event) {
        event.registerAboveAll(MaxMod.id("spells"), (graphics, delta) -> drawHud(graphics));
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft game = Minecraft.getInstance();
        updateLevel(game);
        DebugFreeCamera.validate(game);
        if(consumePress(FREE_CAMERA)&&game.gui.screen()==null&&game.isWindowActive())DebugFreeCamera.toggle(game);
        if(consumePress(VEILFX_STUDIO)
                &&game.gui.screen()==null&&game.isWindowActive())dev.maxmod.client.veilfx.VeilFxMoveStudioScreen.open();
        updateClashCamera(game);
        SpellVisuals.summonWeather(game);
        if (game.player == null || game.level == null) {specialAttackHeld=false;return;}
        if(!DebugFreeCamera.active())tickSpecialAttack(game);else specialAttackHeld=false;
        if (dev.maxmod.PlayerClass.ENABLED && playerClass == -1 && game.player.isAlive() && !game.player.isSpectator()
                && (game.gui.screen() == null || game.gui.screen() instanceof SpellbookScreen)) {
            game.setScreenAndShow(new ClassScreen(null));
        } else if (playerClass >= 0 && game.gui.screen() instanceof ClassScreen screen && screen.choosing()) {
            game.setScreenAndShow(null);
        }
        long now = game.level.getGameTime();
        tickDefense(game,now);
        CAJA_BOUNDS.values().removeIf(expiry -> expiry <= now);
        HIERRO.values().removeIf(state -> state.until() <= now);
        HOLLOW_MASKS.values().removeIf(state -> state.until() <= now);
        if (consumePress(BANKAI_ALTERNATE) && game.gui.screen() == null && BankaiRelicLayer.active(game.player.getId()))
            send(MagicNetwork.Control.BANKAI_ALTERNATE);
        if(amonAbsorptionSlot>=0){
            boolean held=KEYS[amonAbsorptionSlot].isDown()&&spell(amonAbsorptionSlot)==Spell.AMON_THERMAL_ABSORPTION&&game.gui.screen()==null&&game.isWindowActive()&&!motionLocked();
            if(!held||now%5==0)net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(amonAbsorptionSlot,held?-7:-8));
            if(!held)amonAbsorptionSlot=-1;
        }
        if (healingSlot >= 0 && (!KEYS[healingSlot].isDown() || game.gui.screen() != null || !game.isWindowActive())) {
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(healingSlot, -5));
            healingSlot = -1;
        }
        if (bowSlot >= 0 && (!KEYS[bowSlot].isDown() || game.gui.screen() != null || !game.isWindowActive())) {
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(bowSlot, -4));
            bowSlot = -1;
        }
        if (!game.options.keyUse.isDown()) pendantUseHeld = false;
        if (bowSlot == Accessories.PENDANT_BOW_SLOT && (!pendantInput.isDown() || game.gui.screen() != null
                || !game.isWindowActive() || !game.player.getMainHandItem().isEmpty()))
            releasePendant();
        COMBAT_REACTIONS.entrySet().removeIf(e->now>=e.getValue().start()+e.getValue().ticks()||game.level.getEntity(e.getKey())==null);
        STYLE_ANIMATIONS.entrySet().removeIf(entry->now>entry.getValue().start()+entry.getValue().ticks()+3
                ||game.level.getEntity(entry.getKey())==null);
        GUARDS.entrySet().removeIf(entry->entry.getValue().blend(now)<=0&&now>entry.getValue().changed()+5
                ||game.level.getEntity(entry.getKey())==null&&now>entry.getValue().expires()+5);
        CLASH_POSES.entrySet().removeIf(entry -> now < entry.getValue().received() || now - entry.getValue().received() > 12
                || !(game.level.getEntity(entry.getKey()) instanceof net.minecraft.world.entity.player.Player p) || !p.isAlive());
        POSES.entrySet().removeIf(entry -> now - entry.getValue().start >= entry.getValue().duration()
                || game.level.getEntity(entry.getKey()) == null);
        TENDRILS.values().removeIf(pose -> now >= pose.until());
        KAGUNE_RESOURCE.keySet().removeIf(id->!TENDRILS.containsKey(id));
        RETRACTING_TENDRILS.values().removeIf(pose -> now >= pose.until());
        BLUT_VEINS.values().removeIf(end -> now >= end);
        DIVERGENT_ARMS.values().removeIf(end -> now >= end);
        FLAME_SHIELDS.values().removeIf(shield -> now >= shield.end());
        INFERNAL_FORMS.values().removeIf(form -> now >= form.end());
        SAIYAN.values().removeIf(end -> now >= end);
        MANTLES.values().removeIf(end -> now >= end);
        MANTLE_STARTS.keySet().retainAll(MANTLES.keySet());
        REBIRTHS.values().removeIf(form -> now >= form.expires());
        var cast = pose(game.player.getId());
        boolean berserk = cast != null && cast.spell() == Spell.LEGENDARY_SUPER_SAIYAN
                && cast.phase() == MagicNetwork.CastPhase.CHARGE;
        moveRebirthCamera(game, rebirthRemaining(game.player.getId(), now) > 0 || berserk);
        if(clashStatus!=null&&now-clashReceived>=0&&now-clashReceived<=12){
            game.player.setDeltaMovement(Vec3.ZERO);
            if(game.gui.screen()==null&&game.isWindowActive())for(int i=0;i<KEYS.length;i++){
                if(consumePress(KEYS[i])&&!CAST_HELD[i])net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(i,-2));
                CAST_HELD[i]=KEYS[i].isDown();
            }
            return;
        }
        if (motionLocked()) {
            boolean primalControl = rebirthDriving(game.player.getId(), now);
            if (!primalControl) game.player.setDeltaMovement(Vec3.ZERO);
            for (int i = 0; i < KEYS.length; i++) {
                boolean pressed = consumePress(KEYS[i]);
                Spell bound = spell(i);
                boolean cancelRehearsal = primalControl && game.player.isCreative() && bound == Spell.HOLLOW_REHEARSAL;
                boolean cancelTime = timeLocked() && (bound == Spell.THE_WORLD || bound == Spell.TIME_STOP_CONDENSED);
                if (pressed && !CAST_HELD[i] && (cancelRehearsal || cancelTime))
                    net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(i, -2));
                CAST_HELD[i] = KEYS[i].isDown();
            }
            consumePress(LOCK);
            consumePress(PENDANT_BOW);
            return;
        }
        if (!starterUnlocked()) {
            if(game.gui.screen() instanceof MatrixScreen || game.gui.screen() instanceof FireFormPreviewScreen)game.setScreenAndShow(null);
            consumePress(BOOK);consumePress(LOCK);consumePress(PENDANT_BOW);
            for(int i=0;i<KEYS.length;i++){consumePress(KEYS[i]);CAST_HELD[i]=KEYS[i].isDown();}
            return;
        }
        if(!DebugFreeCamera.active())tickTendrilInput(game, now);
        if (game.gui.screen() != null || !game.isWindowActive()) {
            lockHeld = LOCK.isDown();
            for (int i = 0; i < KEYS.length; i++) CAST_HELD[i] = KEYS[i].isDown();
            return;
        }
        if (consumePress(LOCK) && !lockHeld) send(MagicNetwork.Control.LOCK);
        lockHeld = LOCK.isDown();
        if (consumePress(PENDANT_BOW) && bowSlot == -1) startPendant(PENDANT_BOW);
        if (BOOK.consumeClick()) {
            MatrixNavigation.open(MatrixNavigation.Section.TECHNIQUES);
            return;
        }
        for (int i = 0; i < KEYS.length; i++) {
            if(FULLBRING_BLAST_HELD[i]&&(!KEYS[i].isDown()||spell(i)!=Spell.CRESCENT_FANG)){
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(i,-6));FULLBRING_BLAST_HELD[i]=false;
            }
            if (consumePress(KEYS[i]) && !CAST_HELD[i] && spell(i) != null && spell(i)!=Spell.BADGE_GUARD) {
                // Freecam movement keys must not change the player's cast direction.
                int controls = DebugFreeCamera.active()?0:(game.options.keyUp.isDown() ? 1 : 0) | (game.options.keyDown.isDown() ? 2 : 0)
                        | (game.options.keyLeft.isDown() ? 4 : 0) | (game.options.keyRight.isDown() ? 8 : 0) | (game.player.isShiftKeyDown() ? 16 : 0);
                net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(i, -2, controls));
                if(spell(i)==Spell.CRESCENT_FANG){FULLBRING_BLAST_HELD[i]=KEYS[i].isDown();if(!FULLBRING_BLAST_HELD[i])net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(i,-6));}
                if(spell(i)==Spell.AMON_THERMAL_ABSORPTION){amonAbsorptionSlot=i;if(!KEYS[i].isDown()){net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(i,-8));amonAbsorptionSlot=-1;}}
                if (spell(i) == Spell.REVERSE_CURSED_TECHNIQUE) healingSlot = i;
                if (spell(i) == Spell.HEILIG_BOGEN && !alternate(i) && bowSlot != Accessories.PENDANT_BOW_SLOT) {
                    bowSlot = i;
                    if (!KEYS[i].isDown()) {
                        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(i, -4));
                        bowSlot = -1;
                    }
                }
            }
            CAST_HELD[i] = KEYS[i].isDown();
        }
        if (!DebugFreeCamera.active() && now % 3 == 0 && game.options.keyJump.isDown()) {
            for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
                if (spell(slot) == Spell.STONE_WALK || spell(slot) == Spell.ROTATE_GRAVITY || spell(slot) == Spell.WATER_PILLAR) {
                    net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.RiseInput(true));
                    break;
                }
            }
        }
    }

    private static void tickDefense(Minecraft game,long now){
        boolean active=game.gui.screen()==null&&game.isWindowActive()&&game.player.isAlive()
            &&!game.player.isSpectator()&&!motionLocked()&&!DebugFreeCamera.active();
        boolean pressed=consumePress(DODGE);
        boolean badge=false;
        if(active)for(int i=0;i<KEYS.length;i++)if(spell(i)==Spell.BADGE_GUARD&&KEYS[i].isDown()){badge=true;break;}
        boolean guard=active&&(BLOCK.isDown()||badge);
        if(pressed&&!dodgeHeld&&active){
            if(blockSent)sendDefense(MagicNetwork.DefenseAction.RELEASE,0,0);
            blockSent=false;
            int controls=(game.options.keyUp.isDown()?1:0)|(game.options.keyDown.isDown()?2:0)
                |(game.options.keyLeft.isDown()?4:0)|(game.options.keyRight.isDown()?8:0)|(game.options.keyJump.isDown()?16:0)|(game.options.keyShift.isDown()?32:0);
            sendDefense(MagicNetwork.DefenseAction.DODGE,0,controls);
        }else if(guard!=blockSent||badge!=badgeGuardSent||guard&&now>=blockRefresh){
            sendDefense(guard?MagicNetwork.DefenseAction.GUARD:MagicNetwork.DefenseAction.RELEASE,badge?1:0,0);
            badgeGuardSent=badge;blockSent=guard;blockRefresh=now+5;
        }
        dodgeHeld=DODGE.isDown();
    }
    private static void sendDefense(MagicNetwork.DefenseAction action,int value,int controls){
        if(Minecraft.getInstance().getConnection()!=null)
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.DefenseInput(action,value,controls));
    }
    public static void receive(MagicNetwork.DodgeSelection choice){
        updateLevel(Minecraft.getInstance());
        dodgeChoice=choice.spell();dodgeAlternate=choice.alternate();
    }
    static Spell dodgeSpell(){Spell spell=Spell.byIndex(dodgeChoice);return spell!=null&&knows(spell)?spell:null;}
    static boolean dodgeAlternate(){return dodgeAlternate;}
    static String dodgeLabel(){return DODGE.getTranslatedKeyMessage().getString();}
    static boolean isDodgeKey(net.minecraft.client.input.KeyEvent event){return DODGE.matches(event);}
    static void chooseDodge(Spell spell,boolean alternate){
        sendDefense(MagicNetwork.DefenseAction.SELECT,spell==null?-1:spell.ordinal(),alternate?1:0);
    }
    private static boolean consumePress(KeyMapping key) {
        boolean pressed = false;
        while (key.consumeClick()) pressed = true;
        return pressed;
    }

    private static void tickTendrilInput(Minecraft game, long now) {
        boolean active = TENDRILS.containsKey(game.player.getId()) && game.player.isAlive();
        boolean controls = active && game.gui.screen() == null && game.isWindowActive();
        boolean jumping = game.options.keyJump.isDown();
        boolean wingControls = now < vollstandigUntil && game.gui.screen() == null && game.isWindowActive();
        boolean batControls = vampireBlood >= 0 && game.gui.screen() == null && game.isWindowActive()
                && !game.player.isSpectator();
        boolean bat = BATS.getOrDefault(game.player.getId(), -1L) > now;
        boolean exitBat = batControls && bat && jumping && game.options.keyShift.isDown();
        if (exitBat && !exitBatHeld) send(MagicNetwork.Control.EXIT_BAT);
        else if (!bat && jumping && !jumpHeld && !DODGE.isDown()
                && ((!game.player.onGround() && (batControls || wingControls))
                    || controls && TENDRILS.get(game.player.getId()).shape().spaceSpring(
                        TENDRILS.get(game.player.getId()).stage(),game.player.onGround())))
            send(MagicNetwork.Control.JUMP);
        exitBatHeld = exitBat;
        jumpHeld = jumping;
        boolean guarding = controls && (BLOCK.isDown() || TENDRILS.get(game.player.getId()).water() && game.options.keyUse.isDown());
        if (guarding != guardSent || guarding && now >= refreshGuardAt) {
            send(guarding ? MagicNetwork.Control.GUARD : MagicNetwork.Control.LOWER_GUARD);
            guardSent = guarding;
            refreshGuardAt = now + 8;
        }
    }

    public static void tryPendantBow(Minecraft game) {
        var player = game.player;
        if (player == null || game.level == null || game.gameMode == null || game.gameMode.isDestroying()
                || player.isHandsBusy() || player.isUsingItem() || player.isSpectator()
                || bowSlot != -1 || pendantUseHeld || !player.getMainHandItem().isEmpty() || player.isShiftKeyDown()
                || !Accessories.wearing(player, Accessories.PENDANT)) return;
        pendantUseHeld = true;
        startPendant(game.options.keyUse);
    }

    private static void startPendant(KeyMapping key) {
        bowSlot = Accessories.PENDANT_BOW_SLOT;
        pendantInput = key;
        send(MagicNetwork.Control.PENDANT_DRAW);
        if (!key.isDown()) releasePendant();
    }

    private static void releasePendant() {
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
                new MagicNetwork.Input(Accessories.PENDANT_BOW_SLOT, -4));
        bowSlot = -1;
        pendantInput = null;
    }

    private static void send(MagicNetwork.Control control) {
        if (Minecraft.getInstance().getConnection() != null) {
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.CombatInput(control));
        }
    }

    private static LivingEntity lockedTarget(Minecraft game) {
        return game.level != null && game.level.getEntity(targetId) instanceof LivingEntity target && target.isAlive() ? target : null;
    }

    /** Let target lock own the look axes, instead of fighting mouse input each tick. */
    public static boolean ownsLockLook(){
        var game=Minecraft.getInstance();
        var cast=game.player==null?null:pose(game.player.getId());
        boolean freeAim=cast!=null&&cast.spell()==Spell.KAGUNE_IMPALE&&cast.phase()==MagicNetwork.CastPhase.CHARGE;
        return !DebugFreeCamera.active()&&!freeAim&&game.level!=null&&game.player!=null&&game.player.isAlive()&&game.gui.screen()==null
                &&game.isWindowActive()&&!game.player.isSpectator()&&!game.player.isSleeping()
                &&!game.player.isPassenger()&&!game.player.isFallFlying()&&!motionLocked()
                &&starterUnlocked()&&previousClashCamera==null
                &&(clashStatus==null||game.level.getGameTime()-clashReceived>12)
                &&lockedTarget(game)!=null;
    }
    public record LockLook(float yaw,float pitch) {}
    private static LivingEntity renderedLockTarget;
    private static net.minecraft.client.player.LocalPlayer renderedLockPlayer;
    private static long lockAcquiredNanos;
    private static float lockInitialYawOffset,lockInitialPitchOffset;

    public static void clearRenderedLock(){
        renderedLockTarget=null;renderedLockPlayer=null;lockAcquiredNanos=0;
        lockInitialYawOffset=lockInitialPitchOffset=0;
    }

    private static LockLook lockAim(Minecraft game,LivingEntity target,float partial,Vec3 origin){
        // Use the same entity interpolation as the world renderer and the
        // actual camera origin (including the vanilla eye-height interpolation).
        Vec3 aim=target.getBoundingBox().getCenter()
                .add(target.getPosition(partial).subtract(target.position()))
                .add(0,target.getBbHeight()*.22,0).subtract(origin);
        aim=dev.maxmod.RotatedGravity.toLocal(aim,((dev.maxmod.RotatedGravity)game.player).veilBound$gravityAxis());
        float yaw=aim.horizontalDistance()<1e-5?game.player.getYRot():(float)LockLookSmoothing.yaw(aim.x,aim.z);
        float pitch=aim.lengthSqr()<1e-8?game.player.getXRot():
                (float)-Math.toDegrees(Math.atan2(aim.y,aim.horizontalDistance()));
        return new LockLook(yaw,pitch);
    }

    /** Exact geometric tracking after a one-time acquisition blend. */
    public static LockLook renderLockedLook(float partial,Vec3 origin,float vanillaYaw,float vanillaPitch){
        var game=Minecraft.getInstance();
        if(!ownsLockLook()){clearRenderedLock();return null;}
        LivingEntity target=lockedTarget(game);
        LockLook aim=lockAim(game,target,partial,origin);
        long now=System.nanoTime();
        if(renderedLockPlayer!=game.player||renderedLockTarget!=target){
            renderedLockPlayer=game.player;renderedLockTarget=target;lockAcquiredNanos=now;
            lockInitialYawOffset=(float)LockLookSmoothing.wrap(vanillaYaw-aim.yaw());
            lockInitialPitchOffset=vanillaPitch-aim.pitch();
        }
        double remaining=LockLookSmoothing.acquisitionRemaining((now-lockAcquiredNanos)*1e-9,.18);
        // No previous-frame angle, velocity, lead or dead zone. A stationary
        // target remains at one screen direction during every orbit frame.
        return new LockLook(aim.yaw()+(float)(lockInitialYawOffset*remaining),
                Mth.clamp(aim.pitch()+(float)(lockInitialPitchOffset*remaining),-90f,90f));
    }

    private static void faceLockedTarget(Minecraft game) {
        if(!ownsLockLook())return;
        LivingEntity target=lockedTarget(game);
        LockLook aim=lockAim(game,target,1f,game.player.getEyePosition());
        game.player.setYRot(game.player.getYRot()+Mth.wrapDegrees(aim.yaw()-game.player.getYRot()));
        game.player.setXRot(Mth.clamp(aim.pitch(),-90f,90f));
        if(flightState(game.player.getId())!=null){game.player.setYHeadRot(game.player.getYRot());game.player.setYBodyRot(game.player.getYRot());}
    }

    private static dev.maxmod.FightingStyle fightingStyle=dev.maxmod.FightingStyle.UNARMED;
    private static final int[] STYLE_XP=new int[dev.maxmod.FightingStyle.values().length];
    static int styleXp(dev.maxmod.FightingStyle style){return STYLE_XP[style.ordinal()];}
    static int styleLevel(dev.maxmod.FightingStyle style){return styleXp(style)/10;}
    private record StyleAnimation(dev.maxmod.FightingStyle style,int step,double start,int ticks,double canceled,float entryWeight){}
    private static final Map<Integer,StyleAnimation> STYLE_ANIMATIONS=new HashMap<>();
    public record StylePose(dev.maxmod.FightingStyle style,int step,float progress,float weight){}
    private static int nativeGroundHits,nativeAirHits=-1;
    public static void receive(MagicNetwork.NativeComboState value){
        updateLevel(Minecraft.getInstance());
        nativeGroundHits=Math.clamp(value.groundHits(),0,3);
        nativeAirHits=Math.clamp(value.airHits(),-1,2);
    }
    public static int nativeGroundHits(){return nativeGroundHits;}
    public static int nativeAirHits(){return nativeAirHits;}
    private record Reaction(int kind,long start,int ticks){}
    private static final Map<Integer,Reaction> COMBAT_REACTIONS=new HashMap<>();
    public static void receive(MagicNetwork.CombatReaction value){
        var game=Minecraft.getInstance();updateLevel(game);if(game.level==null)return;
        if(value.kind()<=0||value.kind()>6||value.ticks()<=0){COMBAT_REACTIONS.remove(value.entityId());return;}
        if(value.ticks()>44)return;
        COMBAT_REACTIONS.put(value.entityId(),new Reaction(value.kind(),game.level.getGameTime(),value.ticks()));
        STYLE_ANIMATIONS.remove(value.entityId());
    }
    public static float reactionWeight(int id,float partial){
        var level=Minecraft.getInstance().level;var r=COMBAT_REACTIONS.get(id);if(level==null||r==null)return 0;
        float age=level.getGameTime()-r.start()+partial;
        if(age>=r.ticks()){COMBAT_REACTIONS.remove(id);return 0;}
        return Mth.clamp(Math.min((age+1)/2,(r.ticks()-age)/2),0,1);
    }
    public static boolean hitstunned(int id){
        var level=Minecraft.getInstance().level;var r=COMBAT_REACTIONS.get(id);
        return level!=null&&r!=null&&level.getGameTime()<r.start()+r.ticks();
    }
    public static int reactionKind(int id){var r=COMBAT_REACTIONS.get(id);return r==null?0:r.kind();}
    static dev.maxmod.FightingStyle fightingStyle(){return fightingStyle;}
    static void chooseStyle(dev.maxmod.FightingStyle style){
        if(Minecraft.getInstance().getConnection()!=null)
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.StyleChoice(style.id));
    }
    public static void receive(MagicNetwork.StyleSelection choice){
        updateLevel(Minecraft.getInstance());
        var style=dev.maxmod.FightingStyle.byId(choice.id());
        if(style!=null)fightingStyle=style;
        int[] xp={choice.unarmed(),choice.cursed(),choice.ghoul(),choice.sword()};
        for(int i=0;i<STYLE_XP.length;i++)STYLE_XP[i]=Math.clamp(xp[i],0,1000);
    }
    public static void receive(MagicNetwork.StyleStrike strike){
        if(dev.maxmod.CombatMode.STYLES_VAULTED)return;
        var game=Minecraft.getInstance();updateLevel(game);if(game.level==null)return;
        double now=game.level.getGameTime()+game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var old=STYLE_ANIMATIONS.get(strike.entityId());
        if(strike.ticks()==0){
            if(old!=null&&old.canceled()<0)STYLE_ANIMATIONS.put(strike.entityId(),
                    new StyleAnimation(old.style(),old.step(),old.start(),old.ticks(),now,old.entryWeight()));
            return;
        }
        var style=dev.maxmod.FightingStyle.byId(strike.id());
        if(style!=null&&strike.step()>=0&&strike.step()<style.steps()&&strike.ticks()>0&&strike.ticks()<=40){
            boolean linked=old!=null&&old.style()==style
                    &&old.canceled()<0&&!style.finalStep(old.step())
                    &&now>=old.start()+1&&now<=old.start()+old.ticks()+3;
            float entry=linked?styleWeight(old,now):0;
            STYLE_ANIMATIONS.put(strike.entityId(),new StyleAnimation(style,strike.step(),now,strike.ticks(),-1,entry));
        }
    }
    private static float styleWeight(StyleAnimation pose,double now){
        double sample=pose.canceled()>=0?Math.min(now,pose.canceled()):now;
        double age=sample-pose.start();
        float weight;
        {
            float entry=pose.entryWeight();
            float enterT=Mth.clamp((float)age/2,0,1);
            float enter=Mth.lerp(enterT*enterT*(3-2*enterT),entry,1);
            // Linked clips share a stance at their endpoints. Hold it across
            // packet boundaries, then release over two ticks if no link arrives.
            double tail=!pose.style().finalStep(pose.step())?pose.ticks()+3:pose.ticks();
            float exit=Mth.clamp((float)(tail-age)/2,0,1);
            weight=enter*exit*exit*(3-2*exit);
        }
        if(pose.canceled()>=0){
            float release=Mth.clamp((float)(1-(now-pose.canceled())/2),0,1);
            weight*=release*release*(3-2*release);
        }
        return weight;
    }
    public static StylePose stylePose(int id,float partial){
        if(dev.maxmod.CombatMode.STYLES_VAULTED)return null;
        var level=Minecraft.getInstance().level;
        var pose=STYLE_ANIMATIONS.get(id);
        if(level==null||pose==null)return null;
        double now=level.getGameTime()+partial;
        double sample=pose.canceled()>=0?Math.min(now,pose.canceled()):now;
        float progress=Mth.clamp((float)((sample-pose.start())/pose.ticks()),0,1);
        boolean hold=!pose.style().finalStep(pose.step());
        if(now>=pose.start()+pose.ticks()+(hold?3:0)||pose.canceled()>=0&&now-pose.canceled()>=2){
            STYLE_ANIMATIONS.remove(id);return null;
        }
        return new StylePose(pose.style(),pose.step(),progress,styleWeight(pose,now));
    }

    private record Dodge(long start, float side) {}
    public record DirectionalDodge(int spell,float forward,float right,float progress,float weight){}
    private record DodgeMotion(int spell,float worldX,float worldZ,double start,int ticks){}
    private static final java.util.Map<Integer,DodgeMotion> DODGE_MOTIONS=new java.util.HashMap<>();
    public static void receive(MagicNetwork.DodgeMotion packet){
        var game=Minecraft.getInstance();updateLevel(game);if(game.level==null||packet.ticks()<1||packet.ticks()>20)return;
        if(!Float.isFinite(packet.worldX())||!Float.isFinite(packet.worldZ()))return;
        double now=game.level.getGameTime()+game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        DODGE_MOTIONS.put(packet.entityId(),new DodgeMotion(packet.spell(),Math.clamp(packet.worldX(),-1,1),Math.clamp(packet.worldZ(),-1,1),now,packet.ticks()));
        STYLE_ANIMATIONS.remove(packet.entityId());
    }
    public static DirectionalDodge directionalDodge(int id,float partial){
        var level=Minecraft.getInstance().level;var d=DODGE_MOTIONS.get(id);if(level==null||d==null)return null;
        float t=(float)((level.getGameTime()+partial-d.start())/d.ticks());
        if(t>=1){DODGE_MOTIONS.remove(id);return null;}
        t=Math.clamp(t,0,1);float in=Math.clamp(t/.20f,0,1),out=Math.clamp((1-t)/.35f,0,1);
        float w=in*in*(3-2*in)*out*out*(3-2*out);
        // Project confirmed movement onto the rendered body, not the camera/head.
        var entity=level.getEntity(id);
        if(!(entity instanceof LivingEntity body))return null;
        float yaw=Mth.rotLerp(partial,body.yBodyRotO,body.yBodyRot);
        Vec3 forward=Vec3.directionFromRotation(0,yaw),right=new Vec3(-forward.z,0,forward.x);
        Vec3 world=new Vec3(d.worldX(),0,d.worldZ());
        return new DirectionalDodge(d.spell(),(float)world.dot(forward),(float)world.dot(right),t,w);
    }
    private static final java.util.Map<Integer, Dodge> DODGES = new java.util.HashMap<>();
    private record Guard(float from,double changed,long expires,boolean raised){
        float blend(double now){
            double t=Math.clamp((now-changed)/(raised?3.0:3.6),0,1);
            float weight=(float)(t*t*(3-2*t));
            float value=Mth.lerp(weight,from,raised?1f:0f);
            if(raised&&now>expires){
                double fade=Math.clamp((now-expires)/3.6,0,1);
                value*=(float)(1-fade*fade*(3-2*fade));
            }
            return value;
        }
    }
    private static final java.util.Map<Integer,Guard> GUARDS=new java.util.HashMap<>();
    public static float guardBlend(int id,float partial){
        var level=Minecraft.getInstance().level;Guard guard=GUARDS.get(id);
        return level==null||guard==null?0:guard.blend(level.getGameTime()+partial);
    }
    public static void receive(MagicNetwork.GuardState packet){
        var game=Minecraft.getInstance();updateLevel(game);if(game.level==null)return;
        long tick=game.level.getGameTime();
        double now=tick+game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Guard old=GUARDS.get(packet.entityId());
        boolean raised=packet.ticks()>0;
        if(old!=null&&old.raised()==raised&&(!raised||old.expires()>now)){
            if(raised)GUARDS.put(packet.entityId(),new Guard(old.from(),old.changed(),tick+packet.ticks(),true));
            return;
        }
        GUARDS.put(packet.entityId(),new Guard(old==null?0:old.blend(now),now,tick+packet.ticks(),raised));
    }
    private static final java.util.Map<Integer, Long> BATS = new java.util.HashMap<>();
    private static final java.util.Map<Integer, Long> SHADOWS = new java.util.HashMap<>();
    private static final java.util.Map<Integer, Long> SHADOW_ENTRY = new java.util.HashMap<>();
    private static final java.util.Map<Integer, Long> CAJA_BOUNDS = new java.util.HashMap<>();
    private static final net.minecraft.util.context.ContextKey<Boolean> CAJA_CUBE =
            new net.minecraft.util.context.ContextKey<>(MaxMod.id("caja_cube"));
    private static long glareAt = Long.MIN_VALUE;

    public static float shadowSink(int id, float partial) {
        var level = Minecraft.getInstance().level;
        Long since = SHADOW_ENTRY.get(id);
        return level == null || since == null ? 0 : Mth.clamp((level.getGameTime() - since + partial) / 9f, 0, 1);
    }
    private static int vampireBlood = -1;
    private static boolean instinct, legendary;
    private static boolean exitBatHeld;

    public static void receive(MagicNetwork.VampireStatus status) {
        updateLevel(Minecraft.getInstance());
        vampireBlood = status.blood();
    }

    public static float dodge(int id, float partial) {
        var level = Minecraft.getInstance().level;
        var dodge = DODGES.get(id);
        if (level == null || dodge == null) return 0;
        float elapsed = level.getGameTime() - dodge.start() + partial;
        if (elapsed >= 10) { DODGES.remove(id); return 0; }
        float amount = Mth.clamp(elapsed < 3.5f ? elapsed / 3.5f : (10 - elapsed) / 6.5f, 0, 1);
        return amount * amount * (3 - 2 * amount) * dodge.side();
    }

    @SubscribeEvent
    public static void hideBodies(net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre<?> event) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        int id = event.getRenderState().id;
        long now = level.getGameTime();
        if (kaguneBurrowHidesAvatar(id, now, event.getRenderState().partialTick)) {
            event.setCanceled(true);
            return;
        }
        Long entry = SHADOW_ENTRY.get(id);
        boolean sinking = entry != null && now - entry < 9;
        if (BATS.getOrDefault(id, -1L) > now || !sinking && SHADOWS.getOrDefault(id, -1L) > now)
            event.setCanceled(true);
        if (sinking) {
            event.getRenderState().isInvisible = false;
            event.getRenderState().isInvisibleToPlayer = false;
        }
        // Clear the extracted hand render state, not the actual inventory. The
        // state is rebuilt on the next frame, so expiry and cancel restore it.
        if (level.getEntity(id) instanceof net.minecraft.world.entity.player.Player caster) {
            boolean rightMain=caster.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT;
            if (BankaiRelicLayer.hideBankaiItem(id,caster.getMainHandItem())) {
                if (rightMain) event.getRenderState().rightHandItemState.clear();
                else event.getRenderState().leftHandItemState.clear();
            }
            if (BankaiRelicLayer.hideBankaiItem(id,caster.getOffhandItem())) {
                if (rightMain) event.getRenderState().leftHandItemState.clear();
                else event.getRenderState().rightHandItemState.clear();
            }
        }
        var state = event.getRenderState();
        var local = Minecraft.getInstance().player;
        if (local != null && id == local.getId() && rebirthDriving(id, now) && primalFacing != null
                && now - primalFacing.at() < 12) {
            float t = Math.clamp((now - primalFacing.at() + state.partialTick) / 4, 0, 1);
            state.bodyRot = Mth.rotLerp(t, primalFacing.oldYaw(), primalFacing.yaw());
            state.yRot = 0;
            state.xRot = Mth.lerp(t, primalFacing.oldPitch(), primalFacing.pitch());
        }
        boolean incompleteVasto = incompleteVasto(id);
        if (!incompleteVasto) VastoBodyVisuals.fitAvatarState(state, vastoBodyReveal(id, now, state.partialTick));
        if (!incompleteVasto && vastoHeadReveal(id, now, state.partialTick) > 0) {
            state.showHat = false;
            state.headEquipment = ItemStack.EMPTY;
            state.headItem.clear();
            state.wornHeadType = null;
            state.wornHeadProfile = null;
        } else if (level.getEntity(id) instanceof LivingEntity wearer
                && wearer.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(
                        BuiltInRegistries.ITEM.getValue(MaxMod.id("vampire_mask")))) event.getRenderState().headItem.clear();
    }

    @SubscribeEvent
    public static void registerCajaModel(net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new com.google.common.reflect.TypeToken<net.minecraft.client.renderer.entity.LivingEntityRenderer<
                LivingEntity, net.minecraft.client.renderer.entity.state.LivingEntityRenderState, ?>>() {},
                (entity, state) -> state.setRenderData(CAJA_CUBE,
                        CAJA_BOUNDS.getOrDefault(entity.getId(), -1L) > entity.level().getGameTime() ? Boolean.TRUE : null));
    }

    @SubscribeEvent
    public static void hideCajaModel(net.neoforged.neoforge.client.event.RenderLivingEvent.Pre<?, ?, ?> event) {
        if (Boolean.TRUE.equals(event.getRenderState().getRenderData(CAJA_CUBE))) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void bloodHud(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event) {
        var game = Minecraft.getInstance();
        if (game.gameMode == null || !game.gameMode.canHurtPlayer() || game.gui.hud.isHidden()) return;
        if (restricted()||vampireBlood < 0 || !event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.FOOD_LEVEL)) return;
        event.setCanceled(true);
        var graphics = event.getGuiGraphics();
        int x = graphics.guiWidth() / 2 + 90, y = graphics.guiHeight() - 39;
        for (int i = 0; i < 10; i++) {
            int left = x - i * 8 - 7;
            graphics.fill(left, y, left + 7, y + 7, 0xff2e1421);
            graphics.fill(left + 1, y + 1, left + 6, y + 6, 0xff54233f);
            int fill = Math.clamp(vampireBlood - i * 2, 0, 2);
            if (fill > 0) {
                graphics.fill(left + 6 - fill * 2, y + 2, left + 6, y + 6, 0xffd22649);
                graphics.fill(left + 6 - fill * 2, y + 2, left + 6, y + 3, 0xffff7e85);
            }
        }
    }

    public static void receive(dev.maxmod.MatrixStorage.State state) {
        if (Minecraft.getInstance().gui.screen() instanceof MatrixStorageScreen screen) screen.receive(state);
    }

    static MagicNetwork.BalanceFormStatus balanceForm=new MagicNetwork.BalanceFormStatus(-1,0,0);
    public static void receive(MagicNetwork.BalanceFormStatus status){var game=Minecraft.getInstance();updateLevel(game);if(game.level!=null)balanceForm=status;}
    private static final Map<Integer,MagicNetwork.GumStatus> GUM_STATUS=new HashMap<>();
    public static void receive(MagicNetwork.GumStatus value){var game=Minecraft.getInstance();updateLevel(game);if(game.level!=null)GUM_STATUS.put(value.entityId(),value);}
    static int gumGear(int entity){var status=GUM_STATUS.get(entity);return status==null?1:Math.clamp(status.gear(),1,4);}
    static int gumUnlocked(){var status=localGum();return status==null?1:Math.clamp(status.unlocked(),1,4);}
    static int remainingCooldown(Spell spell){var level=Minecraft.getInstance().level;return level==null?0:(int)Math.clamp(READY_AT[spell.ordinal()]-level.getGameTime(),0,Integer.MAX_VALUE);}
    private static MagicNetwork.GumStatus localGum(){var p=Minecraft.getInstance().player;return p==null?null:GUM_STATUS.get(p.getId());}
    private record HeianFrame(float phase,long until){}
    private static final Map<Integer,HeianFrame> HEIAN=new HashMap<>();
    private record HeianAction(int step,long start){}
    private static final Map<Integer,HeianAction> HEIAN_ACTIONS=new HashMap<>();
    static int heianAction(int id){var level=Minecraft.getInstance().level;var a=HEIAN_ACTIONS.get(id);return level==null||a==null||level.getGameTime()-a.start()>=12||heian(id)<2?0:a.step();}
    static float heianActionWeight(int id,float partial){var level=Minecraft.getInstance().level;var a=HEIAN_ACTIONS.get(id);if(level==null||a==null||heianAction(id)==0)return 0;float t=Math.clamp((level.getGameTime()-a.start()+partial)/12f,0,1);return (float)Math.sin(Math.PI*t);}
    public static float heian(int id){var level=Minecraft.getInstance().level;var f=HEIAN.get(id);return level==null||f==null||level.getGameTime()>=f.until()?0:f.phase();}
    private static void updateLevel(Minecraft game) {
        if (game.level == currentLevel) return;
        revealedVow=null;
        GUM_STATUS.clear();HEIAN.clear();HEIAN_ACTIONS.clear();balanceForm=new MagicNetwork.BalanceFormStatus(-1,0,0);
        if (game.level == null) {
            starter=new MagicNetwork.StarterStatus(-1,0,false);
            chosenOrigin=-2;
            CurtainRenderer.clear();
            GargantaRenderer.clear();
        }
        if (game.level == null || currentLevel == null) {
            dodgeChoice=-1;dodgeAlternate=false;blockSent=false;dodgeHeld=false;blockRefresh=0;
            favored = null;
            vowKind = null;
            vampireBlood = -1;
            learned.clear();
            enabledPassives.clear();
            playerClass = -2;
            classLevel = 0;
            classXp = 0;
            Arrays.fill(slots, -1);
            Arrays.fill(READY_AT, 0);
            mastery = new int[0];
            fireStage = 0;
            fireHeat = 0;
            bloodStatus = null;
            voidStarted = voidUntil = 0;
            blackFireProfile = false;
            fireStatus = null;
            waterStage = 0;
            sharinganStatus = new MagicNetwork.SharinganStatus(0,0,0,false);
            completedTrials = ritualDiscoveries = 0;
            savedLoadouts = new dev.maxmod.MatrixLoadouts.State(java.util.List.of());
            records = EMPTY_RECORDS;
            MatrixNotifications.clear();
            disciplineStages = new int[0];
            alternates = 0;
            amonStart=1;
            sealed = false;
            mugetsuSpent = false;
            dangaiEnds = 0;
            mugetsuReleasing = false;
            dangaiRestorationPending = false;
            twinAnchor = false;
            noCooldowns = false;
            preset = 0;
        }
        DODGES.clear();DODGE_MOTIONS.clear();
        STYLE_ANIMATIONS.clear();COMBAT_REACTIONS.clear();nativeGroundHits=0;nativeAirHits=-1;
        if(game.level==null||currentLevel==null){fightingStyle=dev.maxmod.FightingStyle.UNARMED;java.util.Arrays.fill(STYLE_XP,0);}
        GUARDS.clear();
        clearRenderedLock();
        BATS.clear();
        SHADOWS.clear();
        SHADOW_ENTRY.clear();
        CAJA_BOUNDS.clear();
        glareAt = Long.MIN_VALUE;
        instinct = false; legendary = false;
        POSES.clear();
        CLASH_POSES.clear();
        TENDRILS.clear();KAGUNE_RESOURCE.clear();
        RETRACTING_TENDRILS.clear();
        SAIYAN.clear();
        MANTLES.clear();MANTLE_STARTS.clear();
        MANTLES.clear();
        REBIRTHS.clear();
        moveRebirthCamera(game, false);
        movingInStasis = new int[0];
        worldStoppedUntil = 0;
        timeLocked = false;
        susanoo = false;
        GRAVITY_AXES.clear();
        FORM_COLORS.clear();
        DIVERGENT_ARMS.clear();
        FLAME_SHIELDS.clear();
        INFERNAL_FORMS.clear();
        divergentFist = false;
        HOLLOW_MASKS.clear();
        HIERRO.clear();
        primalFacing = null;
        hollowUntil = 0;
        flightUntil = 0;
        FLIGHT_STATES.clear();flightKeys=0;flightLiftEnd=0;
        blackFlashArmed = false;
        sensedUntil = 0;
        spiritualUntil = 0;
        tracedUntil = 0;
        physicalCount=0;physicalUntil=0;absoluteUntil=0;
        SpellVisuals.clear();
        DivineScytheLayer.clear();
        FullbringManifestLayer.clear();
        Arrays.fill(CAST_HELD, false);Arrays.fill(FULLBRING_BLAST_HELD,false);badgeGuardSent=false;amonAbsorptionSlot=-1;
        bowSlot = -1;
        pendantInput = null;
        pendantUseHeld = false;
        healingSlot = -1;
        vollstandigUntil = 0;
        BLUT_VEINS.clear();
        chargeLockUntil = 0;
        clashStatus=null;
        RansotengaiLayer.clear();
        BLUT_RED.clear();
        curseUntil = 0;
        cleave = false;
        targetId = -1;
        lockHeld = false;
        guardSent = false;
        jumpHeld = false;
        currentLevel = game.level;
    }

    public static void receive(MagicNetwork.Stasis status) {
        var game = Minecraft.getInstance();
        updateLevel(game);
        worldStoppedUntil = status.until();
        timeLocked = status.locked();
        stasisCenter = status.center();
        stasisHalf = status.half();
        movingInStasis = status.moving();
        if (timeLocked && game.gui.screen() instanceof MatrixScreen) game.setScreenAndShow(null);
    }

    public static void receive(MagicNetwork.PhaseStatus status) {
        var game = Minecraft.getInstance();
        updateLevel(game);
        susanoo = status.susanoo();
        if (game.player != null) ((dev.maxmod.PhasingPlayer) game.player).veilBound$phase(status.phasing(), status.floorSupport());
    }

    private static final java.util.Map<Spell, Integer> FORM_COLORS = new java.util.EnumMap<>(Spell.class);
    public static void receive(MagicNetwork.FormColor packet) {
        updateLevel(Minecraft.getInstance());
        Spell spell = Spell.byIndex(packet.spell());
        if (dev.maxmod.FormColors.supports(spell)) FORM_COLORS.put(spell, packet.color());
    }

    private static int amonStart=1;
    public static void receive(dev.maxmod.AmonEquipCycle.Preference packet){updateLevel(Minecraft.getInstance());amonStart=packet.stage();}
    static int amonStart(){return dev.maxmod.AmonEquipCycle.starting(amonStart,Spell.DJINN_EQUIP_AMON.disciplineMasteryRank(masteryUses(Spell.DJINN_EQUIP_AMON)));}
    static void cycleAmonStart(){
        if(!knows(Spell.DJINN_EQUIP_AMON))return;
        int max=dev.maxmod.AmonEquipCycle.highest(Spell.DJINN_EQUIP_AMON.disciplineMasteryRank(masteryUses(Spell.DJINN_EQUIP_AMON)));
        if(max<1)return;
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new dev.maxmod.AmonEquipCycle.PreferenceChoice(amonStart()%max+1));
    }
    public static int speedsterPaletteIndex(){return formColor(Spell.SPEED_BARRAGE);}
    static int formColor(Spell spell) { return FORM_COLORS.getOrDefault(spell, 0); }

    static void cycleFormColor(Spell spell) {
        int color = dev.maxmod.FormColors.next(spell,formColor(spell));
        FORM_COLORS.put(spell, color);
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.FormColorChoice(spell.ordinal(), color));
    }

    public static void receive(MagicNetwork.GravityAxis status) {
        var game = Minecraft.getInstance();
        updateLevel(game);
        if (status.axis().y < -.9) GRAVITY_AXES.remove(status.entity());
        else GRAVITY_AXES.put(status.entity(), status.axis());
        if (game.level != null && game.level.getEntity(status.entity()) instanceof net.minecraft.world.entity.player.Player player)
            ((dev.maxmod.RotatedGravity) player).veilBound$gravityAxis(GRAVITY_AXES.get(status.entity()));
    }

    public static Vec3 gravityAxis(int player) { return GRAVITY_AXES.get(player); }

    public record ActiveClashPose(int kind, Spell spell, Vec3 focus, long began, long received) {}
    private static final Map<Integer,ActiveClashPose> CLASH_POSES = new HashMap<>();
    public static void receive(MagicNetwork.ClashPose status){
        Minecraft game=Minecraft.getInstance();
        updateLevel(game);
        if(status.kind()==0 || game.level==null){CLASH_POSES.remove(status.entityId());return;}
        long now=game.level.getGameTime();
        Spell spell=Spell.byIndex(status.spell());
        var previous=CLASH_POSES.get(status.entityId());
        long began=previous!=null && previous.kind()==status.kind() && previous.spell()==spell
                && now>=previous.received() && now-previous.received()<=12 ? previous.began():now;
        CLASH_POSES.put(status.entityId(),new ActiveClashPose(status.kind(),spell,status.focus(),began,now));
    }
    public static ActiveClashPose clashPose(int entityId){
        Minecraft game=Minecraft.getInstance();
        var pose=CLASH_POSES.get(entityId);
        if(pose==null || game.level==null || game.level.getGameTime()<pose.received()
                || game.level.getGameTime()-pose.received()>12) return null;
        if(!(game.level.getEntity(entityId) instanceof net.minecraft.world.entity.player.Player p) || !p.isAlive()) return null;
        return pose;
    }
    private static MagicNetwork.ClashStatus clashStatus;
    private static long clashReceived;
    private static net.minecraft.client.CameraType previousClashCamera;
    private static long orbitStart;
    private static void updateClashCamera(Minecraft game){
        if(DebugFreeCamera.active()){previousClashCamera=null;return;}
        boolean active=clashStatus!=null&&game.level!=null&&game.player!=null&&game.player.isAlive()
            && clashStatus.kind()==2 && game.level.getGameTime()-clashReceived>=0 && game.level.getGameTime()-clashReceived<=12;
        if(active&&previousClashCamera==null){
            previousClashCamera=game.options.getCameraType();orbitStart=game.level.getGameTime();
            game.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
        } else if(!active&&previousClashCamera!=null){
            if(game.options.getCameraType()==net.minecraft.client.CameraType.THIRD_PERSON_BACK)game.options.setCameraType(previousClashCamera);
            previousClashCamera=null;
        }
    }
    public record Orbit(Vec3 focus,Vec3 position,float yaw,float pitch){}
    public static Orbit clashOrbit(float partial){
        Minecraft game=Minecraft.getInstance();
        if(previousClashCamera==null||clashStatus==null||game.level==null||game.player==null||!game.player.isAlive()
           ||game.options.getCameraType()!=net.minecraft.client.CameraType.THIRD_PERSON_BACK
           ||game.level.getGameTime()-clashReceived>12||clashStatus.kind()!=2)return null;
        Vec3 focus=clashStatus.focus();
        double radius=Math.clamp(game.player.position().distanceTo(focus)+5,9,25);
        double angle=(game.level.getGameTime()-orbitStart+partial)*.037+Math.PI*.5;
        Vec3 desired=focus.add(Math.cos(angle)*radius,Math.max(3,radius*.32),Math.sin(angle)*radius);
        var hit=game.level.clip(new net.minecraft.world.level.ClipContext(focus,desired,
            net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,game.player));
        if(hit.getType()!=net.minecraft.world.phys.HitResult.Type.MISS)
            desired=hit.getLocation().subtract(desired.subtract(focus).normalize().scale(.4));
        if(desired.distanceToSqr(focus)<1)return null;
        Vec3 aim=focus.subtract(desired);
        float yaw=(float)Math.toDegrees(Math.atan2(-aim.x,aim.z));
        float pitch=(float)-Math.toDegrees(Math.atan2(aim.y,Math.hypot(aim.x,aim.z)));
        return new Orbit(focus,desired,yaw,pitch);
    }
    public static void receive(MagicNetwork.ClashStatus status){
        var level=Minecraft.getInstance().level;
        clashStatus=status.kind()==0||level==null?null:status;
        clashReceived=level==null?0:level.getGameTime();
    }
    private static void clashHud(GuiGraphicsExtractor g,Minecraft game){
        if(clashStatus==null||game.level==null)return;
        long elapsed=game.level.getGameTime()-clashReceived;
        if(elapsed>12||elapsed<0){clashStatus=null;return;}
        ClashHud.draw(g,game,clashStatus,elapsed);
    }
    private static long chargeLockUntil;
    public static void receive(MagicNetwork.ChargeLock status) {
        var level = Minecraft.getInstance().level;
        chargeLockUntil = level == null || status.ticks() <= 0 ? 0 : level.getGameTime() + Math.min(12,status.ticks());
    }

    public static void receive(MagicNetwork.CooldownClock status) {
        var game = Minecraft.getInstance();
        updateLevel(game);
        if (game.level == null) return;
        long now = game.level.getGameTime();
        int[] slots = status.slots();
        for (int i = 0; i + 1 < slots.length; i += 2) {
            Spell spell = Spell.byIndex(slots[i]);
            if (spell != null) READY_AT[spell.ordinal()] = now + slots[i + 1];
        }
    }

    public static void receive(MagicNetwork.Rebirth status) {
        updateLevel(Minecraft.getInstance());
        if (status.expires() == 0) REBIRTHS.remove(status.entityId());
        else REBIRTHS.put(status.entityId(), status);
    }

    public static double stasisRemaining() {
        var game = Minecraft.getInstance();
        return game.level == null ? 0 : Math.max(0, worldStoppedUntil - game.level.getGameTime());
    }

    public static boolean timeLocked() { return timeLocked && stasisRemaining() > 0; }

    static boolean seesStasis() {
        var player = Minecraft.getInstance().player;
        return player != null && dev.maxmod.TemporalMagic.inBox(stasisCenter, player.position(), stasisHalf);
    }

    static int stasisDuration() { return stasisHalf == 5 ? 200 : dev.maxmod.TemporalMagic.DURATION; }
    static boolean fullTimeStop() { return stasisHalf == dev.maxmod.TemporalMagic.HALF_WIDTH; }

    public static boolean pauseEntity(net.minecraft.world.entity.Entity entity) {
        var game = Minecraft.getInstance();
        return entity != game.player && (stasisRemaining() > 0 && dev.maxmod.TemporalMagic.inBox(stasisCenter, entity.position(), stasisHalf)
                && Arrays.binarySearch(movingInStasis, entity.getId()) < 0
                || game.level != null && SpellVisuals.borrowed(entity, game.level.getGameTime()));
    }

    private static void moveRebirthCamera(Minecraft game, boolean entering) {
        if(DebugFreeCamera.active()){oldRebirthCamera=null;return;}
        if (entering && oldRebirthCamera == null && game.options.getCameraType().isFirstPerson()) {
            oldRebirthCamera = game.options.getCameraType();
            game.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
        } else if (!entering && oldRebirthCamera != null) {
            if (game.options.getCameraType() == net.minecraft.client.CameraType.THIRD_PERSON_FRONT)
                game.options.setCameraType(oldRebirthCamera);
            oldRebirthCamera = null;
        }
    }

    public static boolean motionLocked() {
        var game = Minecraft.getInstance();
        Pose cast = game.player == null ? null : pose(game.player.getId());
        return timeLocked() || game.player != null && game.level != null
                && (rebirthRemaining(game.player.getId(), game.level.getGameTime()) > 0
                || rebirthDriving(game.player.getId(), game.level.getGameTime()) || game.level.getGameTime() < curseUntil
                || cast != null && (cast.spell() == Spell.FUGA || cast.spell() == Spell.HOLLOW_PURPLE)
                && cast.phase() == MagicNetwork.CastPhase.CHARGE);
    }

    static boolean blutRed(int entity) { return BLUT_RED.contains(entity); }

    static boolean blutVeins(int entityId, long now) { return BLUT_VEINS.getOrDefault(entityId, 0L) > now; }

    public static long rebirthRemaining(int entityId, long now) {
        var form = REBIRTHS.get(entityId);
        return form == null || form.supreme() ? 0 : Math.max(0, form.riseAt() - now);
    }

    private static boolean rebirthDriving(int entityId, long now) {
        var form = REBIRTHS.get(entityId);
        return form != null && !form.sudo() && !form.supreme() && now >= form.riseAt() && now < form.expires();
    }

    public static float rebirthLean(int entityId, long now) {
        long left = rebirthRemaining(entityId, now);
        if (left <= 0) return 0;
        double age = dev.maxmod.HollowRebirth.ENTRY_TICKS - left;
        return (float) (Math.min(age / 6, 1) * Math.min(left / 14.0, 1));
    }

    static boolean reborn(int entityId, long now) {
        var form = REBIRTHS.get(entityId);
        return form != null && !form.sudo() && !form.supreme() && vastoAppearance(entityId, now);
    }

    static boolean vastoAppearance(int entityId, long now) {
        var form = REBIRTHS.get(entityId);
        return supremePreviewAge(entityId)>=0||form != null && now >= form.riseAt() - (form.supreme()?dev.maxmod.HollowAnatomy.SUPREME_ENTRY_TICKS:14) && now < form.expires();
    }

    static boolean trueVasto(int entityId,long now){var form=REBIRTHS.get(entityId);return supremePreviewAge(entityId)>=0||form!=null&&form.supreme()&&now<form.expires();}
    public static float trueVastoEntryAge(int entityId,long now,float partial){
        var form=REBIRTHS.get(entityId);if(form==null||!form.supreme()||now>=form.expires())return -1;
        float age=now-form.riseAt()+dev.maxmod.HollowAnatomy.SUPREME_ENTRY_TICKS+partial;
        return age>=0&&age<dev.maxmod.HollowAnatomy.SUPREME_ENTRY_TICKS+dev.maxmod.HollowAnatomy.SUPREME_SETTLE_TICKS?age:-1;
    }
    private static float supremePreviewAge(int entityId){
        var p=dev.maxmod.client.veilfx.VeilFxPhaseProjects.previewForOwner(entityId);if(p==null)return -1;
        return switch(p.phase()){case TRUE_VASTO_CONVERGENCE->p.age();case ABSOLUTE_RISE->dev.maxmod.HollowAnatomy.SUPREME_ENTRY_TICKS+p.age();case TRUE_VASTO_AURA->dev.maxmod.HollowAnatomy.SUPREME_ENTRY_TICKS+dev.maxmod.HollowAnatomy.SUPREME_SETTLE_TICKS;default->-1;};
    }
    public static final int SUDO_REVEAL_TICKS = 23;
    public static final int SUDO_MASK_REVEAL_TICK = 9;

    public static float sudoRevealAge(int entityId, long now, float partialTick) {
        var form = REBIRTHS.get(entityId);
        if (form == null || !form.sudo() || now >= form.expires()) return -1;
        float age = now - form.riseAt() + partialTick;
        return age >= 0 && age < SUDO_REVEAL_TICKS ? age : -1;
    }

    private static dev.maxmod.client.veilfx.VeilFxPhaseProjects.Draft sudoRevealPreview(int entityId) {
        var preview = dev.maxmod.client.veilfx.VeilFxPhaseProjects.previewForOwner(entityId);
        return preview != null && preview.phase() == dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase.SUDO_RISE
                ? preview : null;
    }

    private static float vastoReveal(int entityId, long now, float partialTick, int from, int to) {
        var preview = sudoRevealPreview(entityId);
        if (preview != null) return Mth.clamp((preview.age() - from) / (to - from), 0, 1);
        float supremePreview=supremePreviewAge(entityId);
        if(supremePreview>=0)return from==0?dev.maxmod.HollowAnatomy.supremeBody(supremePreview):dev.maxmod.HollowAnatomy.supremeHead(supremePreview);
        if (!vastoAppearance(entityId, now)) return 0;
        var form = REBIRTHS.get(entityId);
        if(form.supreme()){
            float age=now-form.riseAt()+dev.maxmod.HollowAnatomy.SUPREME_ENTRY_TICKS+partialTick;
            return from==0?dev.maxmod.HollowAnatomy.supremeBody(age):dev.maxmod.HollowAnatomy.supremeHead(age);
        }
        return form.sudo() ? Mth.clamp((now - form.riseAt() + partialTick - from) / (to - from), 0, 1) : 1;
    }

    static float vastoBodyReveal(int entityId, long now, float partialTick) {
        return vastoReveal(entityId, now, partialTick, 0, 15);
    }

    static float vastoHeadReveal(int entityId, long now, float partialTick) {
        return vastoReveal(entityId, now, partialTick, SUDO_MASK_REVEAL_TICK, 16);
    }

    static boolean incompleteVasto(int entityId) {
        if (sudoRevealPreview(entityId) != null) return true;
        if(supremePreviewAge(entityId)>=0)return false;
        var form = REBIRTHS.get(entityId);
        return form != null && form.sudo();
    }

    public static boolean hasRebirthTorso(int entityId, long tick, float partial) {
        return !incompleteVasto(entityId) && vastoBodyReveal(entityId, tick, partial) >= .12f;
    }

    public static void receive(MagicNetwork.SharinganStatus status) {
        updateLevel(Minecraft.getInstance());
        sharinganStatus = status;
    }

    public static void receive(MagicNetwork.WaterStatus status) {
        updateLevel(Minecraft.getInstance());
        waterStage = status.stage();
    }


    public static void receive(MagicNetwork.FireStatus status) {
        updateLevel(Minecraft.getInstance());
        fireStage = status.stage();
        fireHeat = status.heat();
        blackFireProfile = status.black();
        fireStatus = status;
    }

    public static void receive(MagicNetwork.BloodStatus status) { bloodStatus = status; }

    public static void receive(MagicNetwork.VoidStatus status) {
        var game = Minecraft.getInstance();
        updateLevel(game);
        if (game.level == null) return;
        long now = game.level.getGameTime();
        if (status.ticks() > 0) {
            voidStarted = now;
            voidUntil = now + status.ticks();
        } else if (voidUntil > now) voidUntil = now;
    }

    static String bloodVitalityLabel() {
        if (bloodStatus == null || bloodStatus.points() < 0) return null;
        return bloodStatus.exempt() ? "Vitality costs waived" : "Vitality " + bloodStatus.points() + "/" + bloodStatus.max();
    }

    static String fireCostLabel(int rank, boolean black) {
        double base = fireStatus == null ? black ? 20 : 10 : black ? fireStatus.blackCost() : fireStatus.ordinaryCost();
        double discount = fireStatus == null ? .05 : fireStatus.masteryDiscount();
        return formatHeat(base * (1 - discount * (rank - 1)));
    }

    static String heatLabel() {
        return formatHeat(fireHeat);
    }

    private static String formatHeat(double amount) {
        long tenths = Math.round(amount * 10);
        return Long.toString(tenths / 10) + (tenths % 10 == 0 ? "" : "." + tenths % 10);
    }

    static int chosenOrigin=-2;
    public static void receive(MagicNetwork.OriginStatus status){
        updateLevel(Minecraft.getInstance());
        boolean previouslyChosen=dev.maxmod.OriginPath.byIndex(chosenOrigin)!=null;
        chosenOrigin=status.chosen()>=-1&&status.chosen()<dev.maxmod.OriginPath.values().length?status.chosen():-2;
        if(previouslyChosen!=(dev.maxmod.OriginPath.byIndex(chosenOrigin)!=null)
                && Minecraft.getInstance().gui.screen() instanceof MatrixScreen matrix
                && !(matrix instanceof MatrixOriginScreen))matrix.refreshOriginNavigation();
    }
    private static MagicNetwork.StarterStatus starter = new MagicNetwork.StarterStatus(-1,0,false);
    static boolean starterUnlocked(){return starter.phase()==4;}
    static boolean starterEarned(){return starter.earned();}
    public static void receive(MagicNetwork.StarterStatus status){
        starter=status;
        var game=Minecraft.getInstance();
        if(!starterUnlocked() && (game.gui.screen() instanceof MatrixScreen || game.gui.screen() instanceof FireFormPreviewScreen))game.setScreenAndShow(null);
    }
    public static void receive(MagicNetwork.Book book) {
        var game = Minecraft.getInstance();
        updateLevel(game);
        learned = book.learned();
        enabledPassives.clear();
        enabledPassives.or(book.enabledPassives());
        favored = Spell.byIndex(book.favored());
        boolean priorRestriction=restricted();
        vowKind = dev.maxmod.VowKind.byIndex(book.vowKind());
        if(priorRestriction!=restricted()){
            physicalCount=0;physicalUntil=0;absoluteUntil=0;sensedUntil=0;spiritualUntil=0;tracedUntil=0;
            savedLoadouts=new dev.maxmod.MatrixLoadouts.State(java.util.List.of(),restricted());
            MatrixNotifications.clear();
            if(game.gui.screen() instanceof MatrixScreen)game.setScreenAndShow(null);
        }
        slots = book.slots();
        mugetsuSpent = book.mugetsuSpent();
        var level = game.level;
        dangaiEnds = level == null || book.dangaiTicks() == 0 ? 0 : level.getGameTime() + Math.abs(book.dangaiTicks());
        mugetsuReleasing = book.dangaiTicks() < 0;
        dangaiRestorationPending = book.dangaiRestorationPending();
        if (mugetsuReleasing && level != null && game.player != null) {
            long start = dangaiEnds - Spell.MUGETSU_TRANSFORM_TICKS;
            POSES.put(game.player.getId(), new Pose(Spell.MUGETSU, start, MagicNetwork.CastPhase.START));
        }
        twinAnchor = book.twinAnchor();
        preset = book.preset();
        noCooldowns = book.noCooldowns();
        mastery = book.mastery();
        completedTrials = book.trials();
        disciplineStages = book.disciplineStages();
        ritualDiscoveries = book.rituals();
        alternates = book.alternates();
        sealed = book.sealed();
        playerClass = book.playerClass();
        classLevel = book.classLevel();
        classXp = book.classXp();
    }

    static String dangaiStatus() {
        var game = Minecraft.getInstance();
        long ticks = game.level == null ? 0 : dangaiEnds - game.level.getGameTime();
        if (ticks > 0) return mugetsuReleasing ? "Final Getsuga Tenshō" : "Release Mugetsu · " + (ticks + 19) / 20 + "s";
        if (dangaiRestorationPending) return "Complete Spiritual Restoration to unlock reuse";
        if (mugetsuSpent && !noCooldowns) return "Unavailable until next life";
        return "Activate Dangai with Tensa Zangetsu";
    }

    static dev.maxmod.PlayerClass playerClass() { return dev.maxmod.PlayerClass.byIndex(playerClass); }
    static int classLevel() { return classLevel; }
    static int classXp() { return classXp; }

    public static void receive(MagicNetwork.ClassRecovery recovery) {
        var level = Minecraft.getInstance().level;
        Spell spell = Spell.byIndex(recovery.spell());
        if (level != null && spell != null && spell.category == Spell.Category.CLASS)
            READY_AT[spell.ordinal()] = level.getGameTime() + recovery.ticks();
    }

    static int masteryUses(Spell spell) {
        return spell.ordinal() < mastery.length ? mastery[spell.ordinal()] : 0;
    }

    static boolean sealed() {
        var player = Minecraft.getInstance().player;
        return sealed && player != null && !player.isCreative();
    }

    static float mantleAge(int entity,long now,float partial){return Math.max(0,now-MANTLE_STARTS.getOrDefault(entity,now-Spell.FULLBRING_SUMMON_TICKS)+partial);}
    static boolean mantle(int entity, long now) {
        return MANTLES.getOrDefault(entity, 0L) > now;
    }

    public static float mantleAssembly(int entity, long now, float partial) {
        return Mth.clamp(mantleAge(entity, now, partial) / Spell.FULLBRING_SUMMON_TICKS, 0, 1);
    }

    static Spell favored() { return favored; }

    static boolean hasOtherCurse() { return knows(Spell.CLEAVE) || knows(Spell.BLOOD_SUCK); }

    static dev.maxmod.VowKind vowKind() { return vowKind; }
    static boolean restricted(){return vowKind==dev.maxmod.VowKind.HEAVENLY_RESTRICTION;}
    static boolean visibleTechnique(Spell s){return dev.maxmod.HeavenlyRestriction.permits(restricted(),s);}

    static boolean vowBlocks(int slot) { return vowKind != null && vowKind.locks(slot); }

    static int cooldown(Spell spell) {
        if (spell == Spell.INFERNAL_MANIFESTATION || spell == Spell.BLACK_INFERNAL_MANIFESTATION) return 3600;
        var timing=dev.maxmod.FormBalance.timing(spell);
        int ticks = timing==null?spell.cooldownAt(spell.recoveryRank(masteryUses(spell))):timing.recoveryTicks(spell.disciplineMasteryRank(masteryUses(spell)));
        return vowCooldown(spell, ticks);
    }

    private static int duration(Spell spell, int base) {
        var timing=dev.maxmod.FormBalance.timing(spell);
        int ticks = timing!=null?timing.durationTicks(spell.disciplineMasteryRank(masteryUses(spell))):spell == Spell.VOLLSTANDIG
                ? Math.round(base * (1f + .15f * (spell.disciplineMasteryRank(masteryUses(spell)) - 1)))
                : dev.maxmod.KiProfiles.isForm(spell) ? dev.maxmod.KiProfiles.duration(spell.disciplineMasteryRank(masteryUses(spell)),base) : spell.durationAt(base, spell.masteryRank(masteryUses(spell)));
        var player = Minecraft.getInstance().player;
        return player == null ? ticks : dev.maxmod.Accessories.displayedDuration(player, spell, ticks);
    }

    static boolean hasTwinAnchor() {
        return twinAnchor;
    }

    private static int vowCooldown(Spell spell, int ticks) {
        return favored == spell && vowKind != null ? vowKind.cooldown(ticks) : ticks;
    }

    public static void receive(MagicNetwork.Cast cast) {
        Minecraft game = Minecraft.getInstance();
        updateLevel(game);
        if (cast.phase() == MagicNetwork.CastPhase.RESET || cast.phase() == MagicNetwork.CastPhase.RESPAWN) {
            Arrays.fill(READY_AT, 0);
            if(game.player!=null&&game.player.getId()==cast.entityId())absoluteUntil=0;
            blackFlashArmed = false;
            if (cast.phase() == MagicNetwork.CastPhase.RESPAWN) {
                POSES.remove(cast.entityId());
                GRAVITY_AXES.remove(cast.entityId());
                DIVERGENT_ARMS.remove(cast.entityId());
                TENDRILS.remove(cast.entityId());
                RETRACTING_TENDRILS.remove(cast.entityId());
                SAIYAN.remove(cast.entityId());
                MANTLES.remove(cast.entityId());
                SpellVisuals.stopFullbringSummon(cast.entityId());
                divergentFist = false;
                HOLLOW_MASKS.remove(cast.entityId());
                hollowUntil = 0;
                flightUntil = 0;
                FLIGHT_STATES.remove(cast.entityId());flightKeys=0;
                vollstandigUntil = 0;
                instinct = false; legendary = false;
                sensedUntil = 0;
                spiritualUntil = 0;
                tracedUntil = 0;
                guardSent = false;
                jumpHeld = false;
                targetId = -1;
                SpellVisuals.stopBeam(cast.entityId());
            }
            return;
        }
        Spell spell = Spell.byIndex(cast.spell());
        if (game.level == null || spell == null) return;
        long now = game.level.getGameTime();
        boolean self = game.player != null && cast.entityId() == game.player.getId();
        // Negative elapsed is a state-only dimension transfer snapshot, not a new cast.
        if (cast.phase() == MagicNetwork.CastPhase.START && cast.elapsed() < 0
                && (spell == Spell.SUPER_SAIYAN || spell == Spell.DIVERGENT_FIST
                    || spell == Spell.LEGENDARY_SUPER_SAIYAN || spell == Spell.ULTRA_INSTINCT
                    || spell == Spell.HOLLOWFICATION || spell == Spell.FULLBRING_MANTLE
                    || spell == Spell.VOLLSTANDIG || spell == Spell.CLEAVE || spell == Spell.KI_FLIGHT)) {
            if (spell == Spell.SUPER_SAIYAN) SAIYAN.put(cast.entityId(), now - (long)cast.elapsed());
            if (spell == Spell.FULLBRING_MANTLE) MANTLES.put(cast.entityId(), now - (long)cast.elapsed());
            if (self) {
                if (spell == Spell.VOLLSTANDIG) vollstandigUntil = now - (long)cast.elapsed();
                if (spell == Spell.CLEAVE) cleave = true;
                if (spell == Spell.KI_FLIGHT) flightUntil = now - (long)cast.elapsed();
                if (spell == Spell.HOLLOWFICATION) hollowUntil = now - (long)cast.elapsed();
                if (spell == Spell.DIVERGENT_FIST) divergentFist = true;
                if (spell == Spell.LEGENDARY_SUPER_SAIYAN) legendary = true;
                if (spell == Spell.ULTRA_INSTINCT) instinct = true;
            }
            return;
        }
        if(spell==Spell.DIVINE_ENERGY_SCYTHE&&(cast.phase()==MagicNetwork.CastPhase.START||cast.phase()==MagicNetwork.CastPhase.RELEASE||cast.phase()==MagicNetwork.CastPhase.SLAM)){
            POSES.put(cast.entityId(),new Pose(spell,now,cast.phase()));return;
        }
        if (spell != Spell.DISMANTLE && spell != Spell.SHADOW_SNEAK && spell != Spell.CLEAVE
                && spell != Spell.FULLBRING_MANTLE && spell != Spell.SUDO_VASTO_LORDE
                && (cast.phase() == MagicNetwork.CastPhase.START || cast.phase() == MagicNetwork.CastPhase.CHARGE)
                && game.level.getEntity(cast.entityId()) instanceof net.minecraft.world.entity.LivingEntity caster) {
            Vec3 point = caster.position().add(0, .055, 0);
            SpellVisuals.add(new MagicNetwork.Visual(MagicNetwork.Effect.CAST_INLAY, point, point.add(0, 1, 0),
                    cast.entityId(), spell.ordinal()), now);
        }
        if (cast.phase() == MagicNetwork.CastPhase.BLUT_COOLDOWN) {
            if (self) {
                long ready = now + Math.max(cooldown(Spell.BLUT_VENE), cooldown(Spell.BLUT_ARTERIE));
                READY_AT[Spell.BLUT_VENE.ordinal()] = ready;
                READY_AT[Spell.BLUT_ARTERIE.ordinal()] = ready;
            }
            return;
        }
        if (spell == Spell.LEGENDARY_SUPER_SAIYAN && self) {
            if (cast.phase() == MagicNetwork.CastPhase.START) legendary = true;
            else if (cast.phase() == MagicNetwork.CastPhase.CANCEL) legendary = false;
        }
        if (spell == Spell.ULTRA_INSTINCT && self) {
            if (cast.phase() == MagicNetwork.CastPhase.START) instinct = true;
            else if (cast.phase() == MagicNetwork.CastPhase.CANCEL) instinct = false;
        }
        if (spell == Spell.VOLLSTANDIG && self) {
            if (cast.phase() == MagicNetwork.CastPhase.START) vollstandigUntil = now + duration(spell, Spell.VOLLSTANDIG_DURATION);
            else if (cast.phase() == MagicNetwork.CastPhase.CANCEL) vollstandigUntil = 0;
        }
        if (spell == Spell.CLEAVE && self) {
            cleave = cast.phase() == MagicNetwork.CastPhase.START;
        }
        if (cast.phase() == MagicNetwork.CastPhase.CANCEL || cast.phase() == MagicNetwork.CastPhase.RELEASE)
            SpellVisuals.stopNewCharge(cast.entityId(), spell);
        if (cast.phase() == MagicNetwork.CastPhase.COMBO_COOLDOWN || cast.phase() == MagicNetwork.CastPhase.NUKE_COOLDOWN) {
            int recovery = vowCooldown(spell, Spell.HOLLOW_PURPLE_COOLDOWN * (cast.phase() == MagicNetwork.CastPhase.NUKE_COOLDOWN ? 2 : 1));
            if (self) READY_AT[spell.ordinal()] = Math.max(READY_AT[spell.ordinal()], now + recovery);
            return;
        }
        if (cast.phase() == MagicNetwork.CastPhase.RECOVERY) {
            if (self) {
                READY_AT[spell.ordinal()] = now + cooldown(spell);
                if (spell == Spell.BLACK_FLASH) blackFlashArmed = false;
            }
            return;
        }
        if (self && spell == Spell.BLACK_FLASH && spell.masteryRank(masteryUses(spell)) == 3) {
            blackFlashArmed = cast.phase() == MagicNetwork.CastPhase.START;
            return;
        }
        if (spell == Spell.FULLBRING_MANTLE) {
            if (cast.phase() == MagicNetwork.CastPhase.START) {
                MANTLES.put(cast.entityId(), now + (self ? duration(spell, Spell.FULLBRING_DURATION) : 12));
                MANTLE_STARTS.putIfAbsent(cast.entityId(),now);
            } else {
                MANTLES.remove(cast.entityId());
                MANTLE_STARTS.remove(cast.entityId());
                SpellVisuals.stopFullbringSummon(cast.entityId());
                if (self) READY_AT[spell.ordinal()] = now + cooldown(spell);
            }
            return;
        }
        if (spell == Spell.DIVERGENT_FIST) {
            if (self) divergentFist = cast.phase() == MagicNetwork.CastPhase.START;
            if (cast.phase() == MagicNetwork.CastPhase.CANCEL) DIVERGENT_ARMS.remove(cast.entityId());
        }
        if ((spell.chargeTicks() > 0 || spell == Spell.GRAN_REY_CERO || spell.kamehameha() || spell.destructoDisc()
                || spell == Spell.SPECIAL_BEAM_CANNON || spell == Spell.SENBONZAKURA_KAGEYOSHI || spell == Spell.CROSS_FANG
                || spell == Spell.ENERGY_BARRAGE
                || spell == Spell.FULLBRING_GETSUGA
                || spell == Spell.FINAL_EXPLOSION)
                && (cast.phase() == MagicNetwork.CastPhase.RELEASE || cast.phase() == MagicNetwork.CastPhase.CANCEL
                        || (spell.kamehameha() || spell == Spell.CERO_DOBLE) && cast.phase() == MagicNetwork.CastPhase.CHANNEL))
            SpellVisuals.stopCharge(cast.entityId(), spell);
        if (spell == Spell.HOLLOWFICATION) {
            if(cast.phase()!=MagicNetwork.CastPhase.START)removeHollowMask(cast.entityId(), now);
            if (self) {
                hollowUntil = cast.phase() == MagicNetwork.CastPhase.START ? now + duration(spell, Spell.HOLLOW_DURATION) : 0;
                if (hollowUntil == 0) READY_AT[spell.ordinal()] = now + cooldown(spell);
            }
            if (cast.phase() == MagicNetwork.CastPhase.START) POSES.put(cast.entityId(), new Pose(spell, now, cast.phase()));
            else POSES.computeIfPresent(cast.entityId(), (id, pose) -> pose.spell() == spell ? null : pose);
            return;
        }
        if (spell == Spell.SUPER_SAIYAN) {
            if (cast.phase() == MagicNetwork.CastPhase.CHARGE) {
                POSES.put(cast.entityId(), new Pose(spell, now, cast.phase()));
            } else if (cast.phase() == MagicNetwork.CastPhase.START) {
                SpellVisuals.stopSaiyanCharge(cast.entityId());
                SAIYAN.put(cast.entityId(), now + (self ? saiyanDuration() : Spell.SAIYAN_DURATION));
                POSES.put(cast.entityId(), new Pose(spell, now, cast.phase()));
            } else if (cast.phase() == MagicNetwork.CastPhase.CANCEL) {
                boolean wasActive = SAIYAN.containsKey(cast.entityId());
                SAIYAN.remove(cast.entityId());
                POSES.computeIfPresent(cast.entityId(), (id, pose) -> pose.spell() == spell ? null : pose);
                SpellVisuals.stopSaiyan(cast.entityId());
                if (self && wasActive) READY_AT[spell.ordinal()] = now + cooldown(spell);
            }
            return;
        }
        if (self && spell == Spell.KI_FLIGHT) {
            flightUntil = cast.phase() == MagicNetwork.CastPhase.START ? now + flightDuration() : 0;
            if (flightUntil == 0) READY_AT[spell.ordinal()] = now + cooldown(spell);
        }
        if ((spell==Spell.HAKAI||spell==Spell.GOD_SPLIT_CUT||spell==Spell.BLACK_KAMEHAMEHA||spell==Spell.DIVINE_RIFT)
                &&(cast.phase()==MagicNetwork.CastPhase.CANCEL||cast.phase()==MagicNetwork.CastPhase.RELEASE)){
            SpellVisuals.stopCharge(cast.entityId(),spell);
            if(self&&cast.phase()==MagicNetwork.CastPhase.RELEASE)READY_AT[spell.ordinal()]=now+cooldown(spell);
        }
        if (cast.phase() == MagicNetwork.CastPhase.CANCEL) {
            POSES.computeIfPresent(cast.entityId(), (id, pose) -> pose.spell() == spell ? null : pose);
            if (spell == Spell.BLOOD_BEAM) {
                SpellVisuals.stopBeam(cast.entityId());
                if (self) READY_AT[spell.ordinal()] = now + cooldown(spell);
            }
            return;
        }
        POSES.put(cast.entityId(), new Pose(spell, now - Math.clamp(cast.elapsed(), 0, Spell.MUGETSU_TRANSFORM_TICKS), cast.phase()));
        if (spell == Spell.SUDO_VASTO_LORDE && cast.phase() == MagicNetwork.CastPhase.CHARGE
                && game.level.getEntity(cast.entityId()) instanceof LivingEntity wearer) {
            var feet = wearer.position();
            SpellVisuals.stopNewCharge(cast.entityId(), spell);
            SpellVisuals.add(new MagicNetwork.Visual(MagicNetwork.Effect.REBIRTH_RITUAL,
                    feet, feet.add(0, wearer.getBbHeight() * .70, 0), cast.entityId(), -1), now);
        }
        if ((cast.phase() == MagicNetwork.CastPhase.START && spell != Spell.BLOOD_BEAM
                || cast.phase() == MagicNetwork.CastPhase.CHARGE && (spell == Spell.SUPER_NOVA || spell == Spell.ROCK_THROW
                        || spell == Spell.LAVA_THROW || spell == Spell.FUGA)
                || (spell.kamehameha() || spell == Spell.CERO_DOBLE) && cast.phase() == MagicNetwork.CastPhase.CHANNEL
                || cast.phase() == MagicNetwork.CastPhase.RELEASE
                && (spell.chargeTicks() > 0 || spell.kamehameha() || spell.destructoDisc()))
                && self) {
            if (spell != Spell.CENTIPEDE && spell != Spell.KI_FLIGHT && spell != Spell.BLOOD_TENDRILS
                    && spell != Spell.WATER_TENTACLES)
                READY_AT[spell.ordinal()] = Math.max(READY_AT[spell.ordinal()], now + cooldown(spell));
        }
    }

    public static void receive(MagicNetwork.LockedTarget target) {
        if(targetId!=target.entityId())clearRenderedLock();
        targetId = target.entityId();
    }

    public static void receive(MagicNetwork.Tendrils form) {
        Minecraft game = Minecraft.getInstance();
        updateLevel(game);
        if (game.level == null) return;
        long now = game.level.getGameTime();
        if (form.ticksLeft() <= 0) {
            KAGUNE_RESOURCE.remove(form.entityId());
            TendrilPose old = TENDRILS.remove(form.entityId());
            if (old != null && !old.water() && old.shape() != dev.maxmod.KaguneForm.DRAGON_BURROW) RETRACTING_TENDRILS.put(form.entityId(),
                    new TendrilPose(now + 12, false, now - 4, MagicNetwork.TendrilMotion.NONE, now,
                            -1, 0, old.formedAt(), old.alternate(), false, false, old.shape(), old.stage(), old.sanity(),
                            old.stage(), now, old.anatomy(), old.mentalDrain(), old.drain(now, 0) * 100, now));
            if (game.player != null && game.player.getId() == form.entityId() && old != null) {
                Spell spell = old.spell();
                READY_AT[spell.ordinal()] = Math.max(READY_AT[spell.ordinal()], now + cooldown(spell));
            }
            return;
        }
        KAGUNE_RESOURCE.put(form.entityId(),form.resource());
        RETRACTING_TENDRILS.remove(form.entityId());
        TendrilPose old = TENDRILS.get(form.entityId());
        long guardChanged = old == null ? now - 4 : old.guarding() == form.guarding() ? old.guardChanged() : now;
        boolean sameShape = old != null && old.shape() == form.shape();
        boolean refinedSwitch=old!=null&&!sameShape&&(old.shape().refined()&&form.shape().refined()||old.shape().dragon()&&form.shape().dragon()&&form.motion()==MagicNetwork.TendrilMotion.REFINE_MORPH);
        boolean sameStage = sameShape && old.stage() == form.stage();
        boolean sameMotion = sameShape && (form.motion() == MagicNetwork.TendrilMotion.NONE || form.motion() == MagicNetwork.TendrilMotion.MANIFEST && old.stage() != form.stage() && now-old.motionAt()<17);
        boolean local = game.player != null && game.player.getId() == form.entityId();
        Spell spell = form.evolved() ? Spell.CENTIPEDE : form.water() ? Spell.WATER_TENTACLES : Spell.BLOOD_TENDRILS;
        long start = form.water() ? (old == null ? now - Math.max(0, (local ? duration(spell, Spell.TENDRIL_DURATION) : Spell.TENDRIL_DURATION) - form.ticksLeft()) : old.formedAt()) : now - Math.max(0, form.age());
        boolean sameDrain = old != null && old.mentalDrain() == form.mentalDrain();
        TENDRILS.put(form.entityId(), new TendrilPose(now + form.ticksLeft(), form.guarding(), guardChanged,
                sameMotion ? old.motion() : form.motion(), sameMotion ? old.motionAt() : now,
                sameMotion ? old.limb() : form.limb(), sameMotion ? old.reach() : form.reach(), start,
                form.alternate(), form.striding(), form.climbing(), form.shape(), form.stage(), form.sanity(),
                sameStage ? old.priorStage() : sameShape ? old.stage() : 0, sameStage||refinedSwitch ? old.stageAt() : now, form.anatomy(), form.mentalDrain(),
                sameDrain ? old.previousDrain() : old == null ? form.mentalDrain() : old.drain(now, 0) * 100,
                sameDrain ? old.drainAt() : now));
    }

    public static void receive(MagicNetwork.DomainFrame frame) {
        var game = Minecraft.getInstance();
        updateLevel(game);
        if (game.level != null) SpellVisuals.add(frame.visual(), game.level.getGameTime(), frame.age());
    }

    public static void receive(MagicNetwork.Visual visual) {
        var client = Minecraft.getInstance();
        updateLevel(client);
        if (client.level == null) return;
        long clock = client.level.getGameTime();
        dev.maxmod.client.veilfx.VeilFxPhaseProjects.observe(visual,clock);
        if (visual.effect() == MagicNetwork.Effect.DIVERGENT_HANDS) {
            DIVERGENT_ARMS.put(visual.source(), clock + 12);
            return;
        }
        int source = visual.source();
        if(visual.effect()==MagicNetwork.Effect.HEIAN_STATE){
            if(visual.scale()>=3&&visual.scale()<=7){HEIAN_ACTIONS.entrySet().removeIf(e->clock-e.getValue().start()>=12);HEIAN_ACTIONS.put(source,new HeianAction((int)visual.scale()-2,clock));return;}
            if(visual.scale()<=0){HEIAN.remove(source);HEIAN_ACTIONS.remove(source);SpellVisuals.endHeian(source);}
            else{
                HEIAN.put(source,new HeianFrame(visual.scale(),clock+16));
                SpellVisuals.add(new MagicNetwork.Visual(MagicNetwork.Effect.HEIAN_AURA,visual.start(),visual.end(),source,visual.scale()),clock);
            }
            return;
        }
        if(visual.effect()==MagicNetwork.Effect.DIVINE_SCYTHE){DivineScytheLayer.update(source,clock,visual.scale());return;}
        switch (visual.effect()) {
            case INFERNAL_BODY -> {
                if (visual.scale() == 0) {
                    INFERNAL_FORMS.remove(source);
                    SpellVisuals.endInfernal(source);
                    return;
                }
                if (client.level.getEntity(source) instanceof net.minecraft.world.entity.player.Player)
                    INFERNAL_FORMS.put(source, new ShieldVisual(clock + 12, visual.scale() < 0));
            }
            case ELEMENTAL_AURA -> {
                if (client.level.getEntity(source) instanceof net.minecraft.world.entity.player.Player) {
                    FLAME_SHIELDS.put(source, new ShieldVisual(clock + 9, visual.scale() < 0));
                    return;
                }
            }
            case INSTINCT_DODGE -> DODGES.put(source, new Dodge(clock, Math.signum(visual.scale())));
            case VAMPIRE_BAT -> BATS.put(source, clock + 12);
            case VAMPIRE_BAT_END -> BATS.remove(source);
            case SHADOW_SINK -> { SHADOW_ENTRY.put(source, clock); return; }
            case SHADOW_HIDE -> { SHADOWS.put(source, clock + 15); return; }
            case SHADOW_SHOW -> { SHADOWS.remove(source); SHADOW_ENTRY.remove(source); return; }
            case CAJA_BIND -> {
                if (source >= 0) CAJA_BOUNDS.put(source, clock + 14);
            }
            case KI_FLARE -> {
                if (client.player != null && !client.options.hideLightningFlash().get()) {
                    var eye = client.player.getEyePosition();
                    var direction = visual.start().add(0, 1.45, 0).subtract(eye);
                    if (source == client.player.getId() || direction.lengthSqr() < 100
                            && client.player.getLookAngle().dot(direction.normalize()) > .15
                            && client.level.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(direction),
                                    net.minecraft.world.level.ClipContext.Block.COLLIDER,
                                    net.minecraft.world.level.ClipContext.Fluid.NONE, client.player)).getType()
                                    == net.minecraft.world.phys.HitResult.Type.MISS)
                        glareAt = clock;
                }
                return;
            }
            default -> { }
        }
        var game = Minecraft.getInstance();
        updateLevel(game);
        if (visual.effect() == MagicNetwork.Effect.RANSOTENGAI_THREADS) {
            if (game.level != null) RansotengaiLayer.receive(visual.source(), game.level.getGameTime(), visual.scale());
            return;
        }
        if (visual.effect() == MagicNetwork.Effect.CURSE_WARNING && game.player != null && game.level != null
                && game.player.getId() == visual.source()) curseUntil = game.level.getGameTime() + 38;
        if (visual.effect() == MagicNetwork.Effect.BLUT_VEINS && Minecraft.getInstance().level != null) {
            if (visual.scale() < 0) BLUT_RED.add(visual.source()); else BLUT_RED.remove(visual.source());
            if (visual.scale() != 0) BLUT_VEINS.put(visual.source(), Minecraft.getInstance().level.getGameTime() + 12);
            else BLUT_VEINS.remove(visual.source());
            return;
        }
        if (game.level != null) {
            long now = game.level.getGameTime();
            if(visual.effect()==MagicNetwork.Effect.FULLBRING_MANIFEST&&visual.source()>=0){FullbringManifestLayer.update(visual.source(),now,Math.round(visual.scale()));return;}
            if (visual.effect() == MagicNetwork.Effect.FULLBRING_ARMOR && visual.source() >= 0) {
                MANTLES.merge(visual.source(), now + 12, Math::max);
                MANTLE_STARTS.putIfAbsent(visual.source(),now-Math.max(0,Math.round(visual.scale())-1));
                return;
            }
            if(visual.effect()==MagicNetwork.Effect.HOLLOW_AURA&&visual.source()>=0){
                int rank=Math.round(visual.scale());
                if(rank==0)removeHollowMask(visual.source(),now);
                else HOLLOW_MASKS.compute(visual.source(),(id,old)->new MaskState(Math.clamp(Math.abs(rank),1,5),
                        rank<0?now:old==null||old.removing()?now-30:old.start(),now+20,false));
                return;
            }
            if (visual.effect() == MagicNetwork.Effect.HOLLOW_WARD && visual.source() >= 0) {
                if (visual.scale() > 0) HIERRO.put(visual.source(), new HierroState(now, now + (long)visual.scale(),false));
                else if (visual.scale() == -1) HIERRO.put(visual.source(), new HierroState(now,now+8,true));
                else if (visual.scale() == -2) HIERRO.remove(visual.source());
            }
            if (visual.effect() == MagicNetwork.Effect.HOLLOW_PRIMAL_AIM) {
                if (game.player != null && game.player.getId() == visual.source() && rebirthDriving(visual.source(), now)) {
                    Vec3 aim = visual.end().subtract(visual.start()).normalize();
                    if (aim.lengthSqr() > .5) {
                        float yaw = (float) Math.toDegrees(Math.atan2(-aim.x, aim.z));
                        float pitch = (float) -Math.toDegrees(Math.atan2(aim.y, aim.horizontalDistance()));
                        var previous = primalFacing;
                        primalFacing = new PrimalFacing(previous == null ? yaw : previous.yaw(),
                                previous == null ? pitch : previous.pitch(), yaw, pitch, now);
                    }
                }
                return;
            }
            if (visual.effect() == MagicNetwork.Effect.SAIYAN_AURA && visual.source() >= 0)
                SAIYAN.merge(visual.source(), now + 13, Math::max);
            SpellVisuals.add(visual, now);
        }
    }

    public static boolean divergentArms(int entity) {
        var level = Minecraft.getInstance().level;
        return level != null && DIVERGENT_ARMS.getOrDefault(entity, 0L) > level.getGameTime();
    }

    static boolean hollowMask(int entity,long now){return hollowMaskRank(entity,now)>0;}
    static float hierro(int entity, long now, float partial) {
        var state = HIERRO.get(entity);
        if (state == null) return 0;
        if (now >= state.until()) { HIERRO.remove(entity); return 0; }
        float age = now - state.at() + partial;
        if (state.landed()) return Math.max(0, 1 - age / 8);
        return .64f * KaguneMotion.ease(age / 4) * KaguneMotion.ease((state.until() - now - partial) / 6);
    }
    static int hollowMaskRank(int entity,long now){
        MaskState state=HOLLOW_MASKS.get(entity);
        if(state==null)return 0;
        if(state.until()<=now){HOLLOW_MASKS.remove(entity);return 0;}
        return state.rank();
    }
    static float hollowMaskAge(int entity,long now){
        MaskState state=HOLLOW_MASKS.get(entity);return state==null?30:now-state.start();
    }
    static boolean sheddingHollowMask(int entity,long now) {
        var state = HOLLOW_MASKS.get(entity);
        return state != null && state.removing() && state.until() > now;
    }
    private static void removeHollowMask(int entity, long now) {
        HOLLOW_MASKS.computeIfPresent(entity, (id, state) -> state.removing() ? state : new MaskState(state.rank(),now,now+12,true));
    }

    public static float centipedeKneel(int entity, float gameTimeOffset) {
        TendrilPose form = tendrils(entity);
        var game = Minecraft.getInstance();
        if (form == null || !form.evolved() || game.level == null) return 0;
        return kneel(game.level.getGameTime() - form.formedAt + gameTimeOffset);
    }

    private static float centipedeKneel(int entity, long now) {
        TendrilPose form = TENDRILS.get(entity); // Preview must never affect real movement locking.
        return form == null || !form.evolved() ? 0 : kneel(now - form.formedAt);
    }

    private static float kneel(float age) {
        return Mth.clamp(age / 7, 0, 1) * (1 - Mth.clamp((age - 20) / 10, 0, 1));
    }

    public static int kaguneAnatomy(int entity) {
        TendrilPose form = tendrils(entity);
        if (form == null) form = retractingTendrils(entity);
        return form == null || form.water() ? 0 : form.anatomy();
    }

    public static float kaguneSummon(int entity, float partial) {
        var level = Minecraft.getInstance().level;
        TendrilPose form = tendrils(entity);
        if (level == null || form == null || form.water()) return 0;
        float age = level.getGameTime() - form.formedAt() + partial;
        return KaguneMotion.poseWeight(form.anatomy(),age,false);
    }

    public static float combinedCentipedeAge(int entity, float partial) {
        var level = Minecraft.getInstance().level;
        TendrilPose form = tendrils(entity);
        if (level == null || form == null || !form.evolved() || form.stage() != 3) return -1;
        if (form.priorStage() == 0 && KagunePreviewScreen.current(entity) == null) return -1;
        float age = level.getGameTime() - form.stageAt() + partial;
        return age >= 0 && age < KaguneMotion.COMBINED_REVEAL_TICKS ? age : -1;
    }

    public static float kaguneRetract(int entity, float partial) {
        var level = Minecraft.getInstance().level;
        TendrilPose form = retractingTendrils(entity);
        if (level == null || form == null) return 0;
        float age = 12 - (form.until() - level.getGameTime() - partial);
        return KaguneMotion.poseWeight(form.anatomy(),age,true);
    }

    public static float kaguneDrain(int entity, float partial) {
        var level = Minecraft.getInstance().level;
        TendrilPose form = tendrils(entity);
        if(form==null)form=retractingTendrils(entity);
        return level == null || form == null || form.water() ? 0 : form.drain(level.getGameTime(), partial);
    }

    static float centipedeVision(int entity, long now, float partial) {
        TendrilPose form = tendrils(entity);
        float fade=1;
        if(form==null){form=retractingTendrils(entity);if(form!=null)fade=KaguneMotion.ease((form.until()-now-partial)/12f);}
        if (form == null || form.water() || KagunePreviewScreen.current(entity) == null) return 0;
        var profile=KaguneProfiles.render(entity,form.anatomy());
        float severity = profile.strain(form.drain(now, partial));
        return Mth.clamp((severity - .12f) / .88f, 0, 1) * fade * profile.vision() * dev.maxmod.KaguneAnatomy.vision(form.anatomy())
                * dev.maxmod.BloodVitality.overlayIntensity();
    }

    private static boolean saiyanActive(int entity, long now) {
        return SAIYAN.getOrDefault(entity, 0L) > now;
    }

    public static float kaguneAge(int id,float partial,boolean retract){
        var level=Minecraft.getInstance().level;
        var f=retract?retractingTendrils(id):tendrils(id);
        return level==null||f==null?0:retract?12-(f.until()-level.getGameTime()-partial):level.getGameTime()-f.formedAt()+partial;
    }
    public static float kaguneGuard(int id,float partial){
        var level=Minecraft.getInstance().level;var f=tendrils(id);
        return level==null||f==null||f.water()?0:f.guardBlend(level.getGameTime(),partial);
    }
    public static float kaguneStrike(int id,float partial){
        var level=Minecraft.getInstance().level;var f=tendrils(id);
        if(level==null||f==null||f.water()||f.motion()==MagicNetwork.TendrilMotion.NONE||f.motion()==MagicNetwork.TendrilMotion.JUMP||f.motion()==MagicNetwork.TendrilMotion.MANIFEST)return 0;
        float t=Math.clamp((level.getGameTime()-f.motionAt()+partial)/17f,0,1);
        return (float)Math.sin(Math.PI*t);
    }
    public static boolean kaguneSwordIsThrust(int id) {
        var f = tendrils(id);
        return f != null && f.motion() == MagicNetwork.TendrilMotion.PIERCER;
    }
    public static float kaguneSwordThrust(int id, float partial) {
        var level = Minecraft.getInstance().level;
        var form = tendrils(id);
        if (level == null || form == null || form.shape() != dev.maxmod.KaguneForm.DRAGON_BLADE) return -1;
        if (form.motion() != MagicNetwork.TendrilMotion.PIERCER && form.motion() != MagicNetwork.TendrilMotion.SWIPE && form.motion()!=MagicNetwork.TendrilMotion.STRIKE) return -1;
        int duration = form.motion() == MagicNetwork.TendrilMotion.SWIPE && form.limb() != -2 ? KaguneMotion.SWORD_SWING_TICKS : KaguneMotion.SWORD_THRUST_TICKS;
        float progress = (level.getGameTime() - form.motionAt() + partial) / duration;
        return progress >= 0 && progress <= 1 ? progress : -1;
    }
    public record KagunePoseSample(int stage,KaguneProfiles.PosePhase phase,double normalized){}
    public static KagunePoseSample kagunePoseSample(int id,float partial,float speed){
        var preview=KagunePreviewScreen.current(id);
        if(preview!=null)return new KagunePoseSample(kaguneAnatomy(id),preview.posePhase(),preview.normalized());
        var level=Minecraft.getInstance().level;if(level==null)return null;
        long now=level.getGameTime();
        var f=TENDRILS.get(id);var ending=RETRACTING_TENDRILS.get(id);
        int stage=f!=null&&!f.water()?f.anatomy():2;
        var dodge=directionalDodge(id,partial);
        if(dodge!=null&&dodge.spell()==Spell.KAGUNE_VAULT.ordinal())
            return new KagunePoseSample(stage,KaguneProfiles.PosePhase.VAULT,dodge.progress());
        var cast=pose(id);
        if(cast!=null&&cast.spell()==Spell.KAGUNE_IMPALE)
            return new KagunePoseSample(stage,KaguneProfiles.PosePhase.IMPALE,Math.clamp((now-cast.start()+partial)/20d,0,1));
        if(f==null){
            if(ending==null||ending.water()||ending.until()<=now)return null;
            return new KagunePoseSample(ending.anatomy(),KaguneProfiles.PosePhase.RETRACT,Math.clamp((12-(ending.until()-now-partial))/12d,0,1));
        }
        if(f.water())return null;
        double age=now-f.formedAt()+partial, duration=KaguneMotion.duration(f.anatomy());
        if (f.evolved() && f.stage() == 3 && f.priorStage() > 0) {
            double combined = now - f.stageAt() + partial;
            if (combined >= 0 && combined < KaguneMotion.COMBINED_REVEAL_TICKS)
                return new KagunePoseSample(f.anatomy(), KaguneProfiles.PosePhase.SUMMON, combined / duration);
        }
        if(age<duration)return new KagunePoseSample(f.anatomy(),KaguneProfiles.PosePhase.SUMMON,Math.clamp(age/duration,0,1));
        float bladeThrust = kaguneSwordThrust(id, partial);
        if (bladeThrust >= 0) return new KagunePoseSample(f.anatomy(), KaguneProfiles.PosePhase.STRIKE, bladeThrust);
        double motionAge=now-f.motionAt()+partial;
        int motionDuration=switch(f.motion()){case STRIKE -> 12; case BARRAGE -> 6; case SWIPE, SLAM, PILLAR, PIERCER -> 17;default->0;};
        if(motionDuration>0&&motionAge>=0&&motionAge<motionDuration)
            return new KagunePoseSample(f.anatomy(),KaguneProfiles.PosePhase.STRIKE,motionAge/motionDuration);
        if(f.guardBlend(now,partial)>.01)return new KagunePoseSample(f.anatomy(),KaguneProfiles.PosePhase.GUARD,f.guardBlend(now,partial));
        return new KagunePoseSample(f.anatomy(),speed>.08f||f.striding()||f.climbing()?KaguneProfiles.PosePhase.MOVE:KaguneProfiles.PosePhase.IDLE,((now%40)+partial)/40d);
    }
    static TendrilPose tendrils(int id) {
        var preview=KagunePreviewScreen.current(id);
        if(preview!=null)return preview.sample(false);
        var draft=dev.maxmod.client.veilfx.VeilFxPhaseProjects.previewForOwner(id);
        var level=Minecraft.getInstance().level;
        if(draft!=null&&level!=null&&draft.phase().effect==MagicNetwork.Effect.KAGUNE_GROUND){
            var sample=dev.maxmod.KaguneTechnique.visual(draft.phase().sampleScale);
            if(sample!=null){
                var v=sample.variant();long now=level.getGameTime();int age=(int)draft.age();
                int pulse=age/Math.max(1,v.interval);
                int limb=sample.slot()==1?-2:pulse%v.limbs;
                var motion=sample.slot()==0?MagicNetwork.TendrilMotion.POUNCE:sample.slot()==1?MagicNetwork.TendrilMotion.PIERCER:
                    v==dev.maxmod.KaguneTechnique.SWORD||v.shape==dev.maxmod.KaguneForm.CENTIPEDE||v==dev.maxmod.KaguneTechnique.CLAW?MagicNetwork.TendrilMotion.SWIPE:MagicNetwork.TendrilMotion.BARRAGE;
                if(sample.slot()==2&&v==dev.maxmod.KaguneTechnique.CLAW){motion=MagicNetwork.TendrilMotion.CLAW_COMBO;limb=pulse%3==2?3:pulse%3;}
                boolean burrow=sample.slot()==1&&v==dev.maxmod.KaguneTechnique.LARGE||sample.slot()==2&&v==dev.maxmod.KaguneTechnique.REFINED;
                if(burrow){motion=MagicNetwork.TendrilMotion.PILLAR;limb=-sample.duration();}
                long at=now-(sample.slot()==2&&!burrow?age%v.interval:age);
                int sanity=switch(v){case SINGLE,CENTIPEDE_I->100;case FOUR->75;case LARGE->50;case CENTIPEDE_II->60;case CENTIPEDE_III->25;case FRAYED->0;default->100;};
                return new TendrilPose(now+100,false,now-5,motion,at,limb,6,now-100,v==dev.maxmod.KaguneTechnique.CENTIPEDE_III,false,false,v.shape,v.stage,sanity,v.stage,now-100,v.shape.legacyAnatomy(v.stage),100-sanity,100-sanity,now);
            }
        }
        return TENDRILS.get(id);
    }

    static TendrilPose retractingTendrils(int id) {
        var preview=KagunePreviewScreen.current(id);
        return preview==null?RETRACTING_TENDRILS.get(id):preview.sample(true);
    }

    static boolean kaguneBurrowHidesAvatar(int id, long now, float partial) {
        if (KagunePreviewScreen.current(id) != null || dev.maxmod.client.veilfx.VeilFxStudioStage.active()) return false;
        var form = tendrils(id);
        if (form == null || form.shape() != dev.maxmod.KaguneForm.DRAGON_BURROW) return false;
        float age = SpellVisuals.kaguneDragonAge(id, now, partial);
        return age >= KaguneVisuals.BURROW_LAUNCH && age < KaguneVisuals.BURROW_EXIT;
    }

    public static void receive(MagicNetwork.Sensed sensed) {
        var game = Minecraft.getInstance();
        updateLevel(game);
        if (game.level == null) return;
        long until = game.level.getGameTime() + 32;
        if(restricted()&&sensed.channel()!=MagicNetwork.Sense.PHYSICAL)return;
        if(!restricted()&&sensed.channel()==MagicNetwork.Sense.PHYSICAL)return;
        switch (sensed.channel()) {
            case PHYSICAL -> {
                physicalCount=Math.min(10,sensed.entities().length);
                physicalUntil=until;
            }
            case SPIRITUAL -> {
                spiritualIds = sensed.entities();
                spiritualUntil = until;
            }
            case PESQUISA -> {
                sensedIds = sensed.entities();
                sensedUntil = until;
            }
            case TRACE -> {
                tracedIds = sensed.entities();
                tracedUntil = until;
            }
        }
    }

    static int[] sensed(long time) {
        if(restricted())return null;
        int[] area = time < sensedUntil && sensedIds.length != 0 ? sensedIds : null;
        int[] trace = time < tracedUntil && tracedIds.length != 0 ? tracedIds : null;
        if (area == null) return trace;
        if (trace == null || java.util.Arrays.stream(area).anyMatch(id -> id == trace[0])) return area;
        int[] combined = java.util.Arrays.copyOf(area, area.length + 1);
        combined[area.length] = trace[0];
        return combined;
    }

    static int[] spiritualSight(long time) {
        return !restricted() && !sealed() && time < spiritualUntil && spiritualIds.length != 0 ? spiritualIds : null;
    }

    public static Pose pose(int id) {
        return POSES.get(id);
    }

    public static int flameShield(int id) {
        ShieldVisual shield = FLAME_SHIELDS.get(id);
        return shield == null ? 0 : shield.dark() ? -1 : 1;
    }

    public static int infernalForm(int id) {
        ShieldVisual form = INFERNAL_FORMS.get(id);
        return form == null ? 0 : form.dark() ? -1 : 1;
    }

    static boolean knows(Spell spell) {
        return visibleTechnique(spell)&&learned.get(spell.ordinal()) && (!spell.creativeOnly()
                || Minecraft.getInstance().player != null && Minecraft.getInstance().player.isCreative());
    }

    static boolean abilitySlotUnlocked(int slot){return dev.maxmod.SlotProgression.abilityUnlocked(Minecraft.getInstance().player,slot);}
    static Spell spell(int slot) {
        if(!abilitySlotUnlocked(slot))return null;
        Spell spell = Spell.byIndex(slots[slot]);
        return spell != null && knows(spell) ? spell : null;
    }

    private static int flightDuration() {
        for (int slot = 0; slot < slots.length; slot++) {
            if (spell(slot) == Spell.KI_FLIGHT && alternate(slot)) return 160;
        }
        return duration(Spell.KI_FLIGHT, Spell.KI_FLIGHT_TICKS);
    }

    private static int saiyanDuration() {
        return duration(Spell.SUPER_SAIYAN, Spell.SAIYAN_DURATION);
    }

    static boolean alternate(int slot) { return (alternates & (1 << slot)) != 0; }

    static void bind(int slot, Spell spell) { bind(slot, spell, false); }

    static void bind(int slot, Spell spell, boolean alternate) {
        if(!abilitySlotUnlocked(slot))return;
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
                new MagicNetwork.Input(slot, spell == null ? -1 : spell.ordinal(), alternate ? 1 : 0));
    }

    static int preset() { return preset; }

    static void activatePreset(int index) {
        net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new MagicNetwork.Input(index, -3));
    }

    static String label(int slot) {
        return KEYS[slot].getTranslatedKeyMessage().getString();
    }

    static boolean isBookKey(net.minecraft.client.input.KeyEvent event) {
        return BOOK.matches(event);
    }

    /** Shared physical fragment artwork for live HUD, Matrix presets, saved loadouts and Codex. The fallback is display-only for legacy/relic models. */
    static ItemStack icon(Spell spell) {
        var model=MaxMod.id(spell.id+"_spell");
        var fragment=BuiltInRegistries.ITEM.getValue(model);
        ItemStack icon=new ItemStack(fragment==net.minecraft.world.item.Items.AIR?net.minecraft.world.item.Items.PAPER:fragment);
        icon.set(net.minecraft.core.component.DataComponents.ITEM_MODEL,model);
        return icon;
    }

    static net.minecraft.network.chat.Component spellName(Spell spell) {
        var local=Minecraft.getInstance().player;
        var kagune=local==null?null:tendrils(local.getId());
        var variant=kagune==null?null:dev.maxmod.KaguneTechnique.of(kagune.shape(),kagune.stage());
        if(variant!=null&&dev.maxmod.KaguneTechnique.slot(spell)>=0)return net.minecraft.network.chat.Component.literal(variant.shape.refined()&&kaguneResource(local.getId())==4?dev.maxmod.KaguneMastery.enhanced(variant,spell):variant.name(spell));
        if(local!=null&&heian(local.getId())>=2){String name=switch(spell){case DISMANTLE->"World Cutting Slash";case CLEAVE->"Cataclysmic Cleave";case FUGA->"Divine Furnace";case SHRINE_DOMAIN->"Incomplete Malevolent Shrine";default->null;};if(name!=null)return net.minecraft.network.chat.Component.literal(name);}
        if(spell.gumGum()){
            var status=localGum();int g=status==null?1:Math.clamp(status.gear(),1,4);
            String label= switch(spell){
                case GUM_PISTOL -> new String[]{"Gum-Gum Pistol","Jet Stamp","Giant Pistol","Kong Gun"}[g-1];
                case GUM_GATLING -> new String[]{"Gum-Gum Gatling","Jet Gatling","Giant Gatling","Kong Organ"}[g-1];
                case GUM_BAZOOKA -> new String[]{"Gum-Gum Bazooka","Jet Bazooka","Giant Axe","King Kong Gun"}[g-1];
                case GUM_ROCKET -> new String[]{"Gum-Gum Rocket","Jet Rocket","Giant Rocket","Bound Rocket"}[g-1];
                case RUBBER_REBOUND -> new String[]{"Rubber Rebound","Jet Rebound","Giant Rebound","Bound Rebound"}[g-1];
                case GUM_GEARS -> "Gum-Gum · Gear "+g;
                default -> "Rubber Physiology";
            };return net.minecraft.network.chat.Component.literal(label);
        }
        var player = Minecraft.getInstance().player;
        return spell == Spell.DIVERGENT_FIST && player != null && Accessories.wearing(player, Accessories.MARK)
                ? net.minecraft.network.chat.Component.literal("Cursed Fist") : spell.nameText();
    }

    static String spellDescription(Spell spell) {
        var local=Minecraft.getInstance().player;
        var kagune=local==null?null:tendrils(local.getId());
        var variant=kagune==null?null:dev.maxmod.KaguneTechnique.of(kagune.shape(),kagune.stage());
        if(variant!=null&&dev.maxmod.KaguneTechnique.slot(spell)>=0)return variant.description(spell)+(variant.shape.refined()&&kaguneResource(local.getId())==4?" · Enhanced; consumes four Refinement segments.":"");
        if(spell.gumGum()){
            var status=localGum();int n=status==null?0:status.training(),unlocked=status==null?0:status.unlocked();
            if(spell==Spell.GUM_GEARS)return spell.description+" | Gear "+unlocked+" unlocked. Gear Third: form M2 (15); Fourth: form M3 (50). Train with your highest unlocked gear against hostile mobs.";
            return spell.description;
        }
        var player = Minecraft.getInstance().player;
        return spell == Spell.DIVERGENT_FIST && player != null && Accessories.wearing(player, Accessories.MARK)
                ? "Reinforce melee hits immediately with 35% more cursed-energy bonus damage."
                : spell.description;
    }

    private static void drawHud(GuiGraphicsExtractor graphics) {
        Minecraft game = Minecraft.getInstance();
        if (game.level == null || game.player == null || game.gui.hud.isHidden() || game.gui.screen() != null || !starterUnlocked()) return;
        if (voidUntil > 0) drawVoidFragments(graphics, game, game.level.getGameTime());
        Pose pose = pose(game.player.getId());
        if (!restricted()&&pose != null && pose.spell() == Spell.MUGETSU
                && pose.phase() != MagicNetwork.CastPhase.DANGAI_RISE && pose.phase() != MagicNetwork.CastPhase.DANGAI_PREVIEW)
            drawMugetsuFrame(graphics, pose, game.level.getGameTime());
        if (!restricted()&&pose != null && pose.spell() == Spell.CENTIPEDE && pose.phase() == MagicNetwork.CastPhase.START
                && game.options.screenEffectScale().get() > 0 && dev.maxmod.BloodVitality.overlayIntensity() > 0)
            drawCentipedeFrame(graphics, pose, game.level.getGameTime());
        if (glareAt != Long.MIN_VALUE && game.level.getGameTime() - glareAt < 10) {
            int opacity = (int) (246 * (1 - Mth.clamp((game.level.getGameTime() - glareAt) / 10f, 0, 1)));
            var mixed=dev.maxmod.client.veilfx.VeilFxCinematics.mix(java.util.List.of(new dev.maxmod.client.veilfx.VeilFxCinematics.Cue(50,0,0,0xffffff,opacity/255d)),MatrixVfxScreen.controls());
            if(mixed.argb()!=0)graphics.fill(0,0,graphics.guiWidth(),graphics.guiHeight(),mixed.argb());
        }
        if (!restricted()&&pose != null && pose.spell() == Spell.LEGENDARY_SUPER_SAIYAN && pose.phase() == MagicNetwork.CastPhase.CHARGE) {
            int time = (int) (game.level.getGameTime() - pose.start());
            int border = (int) (Math.min(graphics.guiHeight() * .075, 2 + time * .55));
            graphics.fill(0, 0, graphics.guiWidth(), border, 0xff10170c);
            graphics.fill(0, graphics.guiHeight() - border, graphics.guiWidth(), graphics.guiHeight(), 0xff10170c);
        }
        if(!restricted()&&(dev.maxmod.Accessories.speedsterFlags(game.player)&2)!=0){
            int charge=Math.clamp(dev.maxmod.Accessories.speedforce(game.player),0,dev.maxmod.Speedster.MAX_SPEEDFORCE);
            int tier=dev.maxmod.Speedster.speedforceTier(charge),rgb=dev.maxmod.Accessories.speedsterColor(game.player);
            int accent=0xff000000|rgb,cx=graphics.guiWidth()/2,w=150,y=48,x=cx-w/2;
            graphics.fill(x-4,y-3,x+w+4,y+26,0xd9131824);
            graphics.centeredText(game.font, tier==5?"SPEEDFORCE · SS READY":"SPEEDFORCE · "+tier+"/5",cx,y,accent);
            for(int i=0;i<5;i++){
                int left=x+i*30,fill=Math.clamp(charge-i*dev.maxmod.Speedster.TICKS_PER_TIER,0,dev.maxmod.Speedster.TICKS_PER_TIER);
                graphics.fill(left,y+12,left+27,y+18,0xff343d50);
                if(fill>0)graphics.fill(left,y+12,left+27*fill/dev.maxmod.Speedster.TICKS_PER_TIER,y+18,accent);
            }
            graphics.centeredText(game.font,String.format(java.util.Locale.ROOT,"×%.2f RUN SPEED",dev.maxmod.Speedster.speedforceMultiplier(tier)),cx,y+20,0xffe0e5ec);
        }
        drawLock(graphics, game);
        int absolute=absoluteTicks();
        if(absolute>0){
            String label="ABSOLUTE PHYSIQUE  ·  "+((absolute+19)/20)+"s";
            int w=Math.max(140,game.font.width(label)+16),cx=graphics.guiWidth()/2,y=48;
            graphics.fill(cx-w/2,y,cx+w/2,y+19,0xd9192027);
            graphics.centeredText(game.font,label,cx,y+4,0xffe0e5e8);
            graphics.fill(cx-w/2+4,y+15,cx+w/2-4,y+17,0xff3a4147);
            graphics.fill(cx-w/2+4,y+15,cx-w/2+4+(w-8)*absolute/600,y+17,0xffd7dce1);
        }
        int threats=physicalThreats(game.level.getGameTime());
        if(threats>0&&!game.player.isSpectator()){
            String notice="Heightened senses: "+(threats==10?"10+":threats)+" nearby";
            int w=game.font.width(notice)+10;
            int x=8,y=graphics.guiHeight()/2+42;
            graphics.fill(x,y,x+w,y+15,0xbc151b20);
            graphics.fill(x,y,x+2,y+15,0xffbac4ca);
            graphics.text(game.font,notice,x+5,y+4,0xffe0e5e8,false);
        }
        clashHud(graphics,game);
        MatrixNotifications.draw(graphics, game.font);
        if(!restricted()&&instinct){
            int cx=graphics.guiWidth()/2, y=48;
            String name="ULTRA INSTINCT · ACTIVE";
            int w=game.font.width(name)+16;
            graphics.fill(cx-w/2,y,cx+w/2,y+15,0xd91a2439);
            graphics.fill(cx-w/2,y,cx+w/2,y+1,0xffa2dbff);
            graphics.centeredText(game.font,name,cx,y+4,0xffe4f7ff);
        }
        var hud = MatrixTheme.get();
        var settings = hud.hud();
        int count = 0;
        for (int i = 0; i < slots.length; i++) if (spell(i) != null) count++;
        if (!restricted()&&fireStage > 0) {
            int width = graphics.guiWidth(), height = graphics.guiHeight();
            int x = Math.max(8, width / 2 - 174);
            int top = x + 68 >= width / 2 - 92 ? height - 71 : height - 16;
            int visual = 0;
            float scale = MatrixHudLayout.scale(settings);
            for (int i = 0; i < slots.length; i++) {
                if (spell(i) == null) continue;
                int card = hud.hudPreset == MatrixHudLayout.Preset.TACTICAL ? 134 : Math.max(30, game.font.width(label(i)) + 24);
                int cardWidth = Math.round(card * scale), cardHeight = Math.round(24 * scale);
                var point = MatrixHudLayout.position(hud.hudPreset, settings, visual++, count, width, height, cardWidth);
                if (x < point.x() + cardWidth && point.x() < x + 68 && top < point.y() + cardHeight && point.y() < top + 13) {
                    top = Math.max(12, point.y() - 15);
                    i = -1;
                    visual = 0;
                    if (top == 12) break;
                }
            }
            graphics.fill(x, top + 9, x + 65, top + 12, 0xd92c1718);
            int capacity = fireStatus == null ? 100 : fireStatus.capacity();
            if (fireHeat > 0 && capacity > 0) graphics.fill(x, top + 9, x + Math.clamp(Math.round(fireHeat * 65 / capacity), 1, 65),
                    top + 12, blackFireProfile ? 0xffb36aff : 0xffff7139);
            graphics.text(game.font, "Heat " + heatLabel(), x, top - 1, blackFireProfile ? 0xffe0c1ff : 0xffffd0a6, false);
        }
        boolean testing = noCooldowns && game.player.isCreative();
        int visualSlot = count - 1;
        for (int i = slots.length - 1; i >= 0; i--) {
            Spell spell = spell(i);
            if (spell == null) continue;
            int accent = 0xff000000 | spell.color;
            long remaining = testing ? 0 : Math.max(0, READY_AT[spell.ordinal()] - game.level.getGameTime());
            String label = label(i);
            long dangaiLeft = dangaiEnds - game.level.getGameTime();
            if (spell == Spell.MUGETSU && dangaiLeft > 0) label += mugetsuReleasing
                    ? " · Mugetsu" : " · Dangai " + (dangaiLeft + 19) / 20 + "s";
            int width = hud.hudPreset == MatrixHudLayout.Preset.TACTICAL ? 134 : Math.max(30, game.font.width(label) + 24);
            float scale = MatrixHudLayout.scale(settings);
            var point = MatrixHudLayout.position(hud.hudPreset, settings, visualSlot--, count,
                    graphics.guiWidth(), graphics.guiHeight(), Math.round(width * scale));
            graphics.pose().pushMatrix().translate(point.x(), point.y()).scale(scale);
            int x = 0, y = 0, left = width - 20;
            drawHudSlot(graphics, game.font, hud.hudPreset, settings, spell, label, width, remaining);
            TendrilPose form = tendrils(game.player.getId());
            if (sealed() || spell == Spell.MUGETSU && (mugetsuSpent || dangaiRestorationPending) && dangaiLeft <= 0 && !testing) {
                graphics.fill(left + 1, y + 1, left + 19, y + 19, 0x8f110e1b);
            } else if (spell == Spell.FULLBRING_MANTLE && mantle(game.player.getId(), game.level.getGameTime())) {
                long ticks = MANTLES.get(game.player.getId()) - game.level.getGameTime();
                int total = duration(spell, Spell.FULLBRING_DURATION);
                int progress = (int) (width * Math.min(ticks, total) / total);
                graphics.fill(x, y + 18, x + progress, y + 20, accent);
            } else if (spell == Spell.HOLLOWFICATION && hollowUntil > game.level.getGameTime()) {
                int progress = (int) (width * (hollowUntil - game.level.getGameTime()) / duration(spell, Spell.HOLLOW_DURATION));
                graphics.fill(x, y + 18, x + progress, y + 20, accent);
            } else if (spell == Spell.SUPER_SAIYAN && saiyanActive(game.player.getId(), game.level.getGameTime())) {
                long ticks = SAIYAN.get(game.player.getId()) - game.level.getGameTime();
                int total = saiyanDuration();
                int progress = (int) (width * Math.min(ticks, total) / total);
                graphics.fill(x, y + 18, x + progress, y + 20, accent);
            } else if (spell == Spell.ULTRA_INSTINCT && instinct) {
                graphics.fill(x, y + 18, x + width, y + 20, 0xffd5efff);
            } else if (spell == Spell.LEGENDARY_SUPER_SAIYAN && legendary) {
                graphics.fill(x, y + 18, x + width, y + 20, 0xffc8ff66);
            } else if (spell == Spell.KI_FLIGHT && flightUntil > game.level.getGameTime()) {
                int progress = (int) (width * Math.min(flightDuration(), flightUntil - game.level.getGameTime()) / Math.max(1,flightDuration()));
                graphics.fill(x, y + 18, x + progress, y + 20, accent);
            } else if (spell == Spell.VOLLSTANDIG && vollstandigUntil > game.level.getGameTime()) {
                int progress = (int) (width * (vollstandigUntil - game.level.getGameTime()) / duration(spell, Spell.VOLLSTANDIG_DURATION));
                graphics.fill(x, y + 18, x + progress, y + 20, accent);
            } else if (pose != null && pose.spell() == spell && (spell == Spell.HEILIG_BOGEN && pose.phase() == MagicNetwork.CastPhase.CHARGE
                    || spell == Spell.FULL_POWER_GETSUGA && pose.phase() == MagicNetwork.CastPhase.CHARGE
                    || (spell == Spell.CHIDORI || spell == Spell.RAIGO) && pose.phase() == MagicNetwork.CastPhase.START)) {
                int total = switch (spell) {
                    case HEILIG_BOGEN -> dev.maxmod.Accessories.displayedCastTime(game.player, spell, Spell.HEILIG_BOGEN_DRAW);
                    case FULL_POWER_GETSUGA -> dev.maxmod.Accessories.displayedCastTime(game.player, spell, 40);
                    case CHIDORI -> dev.maxmod.Accessories.displayedCastTime(game.player, spell, Spell.CHIDORI_WINDUP);
                    default -> Spell.RAIGO_WINDUP;
                };
                long elapsed = Math.clamp(game.level.getGameTime() - pose.start(), 0, total);
                graphics.fill(x, y + 18, x + (int) (width * elapsed / total), y + 20, accent);
            } else if (spell == Spell.BLOOD_BEAM && pose != null && pose.spell() == spell) {
                int windup = dev.maxmod.Accessories.displayedCastTime(game.player, spell, Spell.BLOOD_BEAM_WINDUP);
                int progress = pose.phase() == MagicNetwork.CastPhase.CHANNEL ? width : (int) (width * Math.min(
                        windup, game.level.getGameTime() - pose.start()) / windup);
                graphics.fill(x, y + 18, x + progress, y + 20, accent);
            } else if (form != null && spell == form.spell()) {
                long ticks = Math.max(0, form.until() - game.level.getGameTime());
                int total = Math.max(1, duration(spell, Spell.TENDRIL_DURATION));
                int progress = (int) (width * Math.min(ticks, total) / total);
                graphics.fill(x, y + 18, x + progress, y + 20, accent);
            } else if (spell.chargeTicks() > 0 && pose != null && pose.spell() == spell && pose.phase() == MagicNetwork.CastPhase.CHARGE) {
                long elapsed = Math.max(0, game.level.getGameTime() - pose.start());
                int charge = dev.maxmod.Accessories.displayedCastTime(game.player, dev.maxmod.KiProfiles.chargeTime(instinct ? dev.maxmod.KiProfiles.Profile.INSTINCT : legendary ? dev.maxmod.KiProfiles.Profile.LEGENDARY : saiyanActive(game.player.getId(),game.level.getGameTime()) ? dev.maxmod.KiProfiles.Profile.SUPER : dev.maxmod.KiProfiles.Profile.NORMAL, spell.chargeTicks()));
                int progress = (int) (width * Math.min(elapsed, charge) / charge);
                graphics.fill(x, y + 18, x + progress, y + 20, accent);
            } else if (spell == Spell.DIVERGENT_FIST && divergentFist) {
                graphics.fill(x, y + 18, x + width, y + 20, accent);
            } else if (spell == Spell.CLEAVE && cleave) {
                graphics.fill(x, y + 18, x + width, y + 20, accent);
            } else if (spell == Spell.BLACK_FLASH && blackFlashArmed) {
                graphics.fill(x, y + 18, x + width, y + 20, 0xffffd4a4);
            } else if (spell == Spell.FINAL_EXPLOSION && pose != null && pose.spell() == spell
                    && pose.phase() == MagicNetwork.CastPhase.START) {
                long charging = Mth.clamp(game.level.getGameTime() - pose.start(), 0, Spell.FINAL_EXPLOSION_WINDUP);
                graphics.fill(x, y + 18, x + (int) (width * charging / Spell.FINAL_EXPLOSION_WINDUP), y + 20, accent);
            } else if (remaining > 0 && cooldown(spell) > 0) {
                int recovery = cooldown(spell);
                int progress = (int) (width * Math.min(remaining, recovery) / recovery);
                graphics.fill(left + 20 - progress, y + 18, left + 20, y + 20, accent);
            }
            graphics.pose().popMatrix();
        }
    }

    private static void drawVoidFragments(GuiGraphicsExtractor g, Minecraft game, long now) {
        float scale = game.options.screenEffectScale().get().floatValue();
        float fade = Math.min(Math.clamp((now - voidStarted) / 8f, 0, 1),
                Math.clamp((voidUntil + 12 - now) / 12f, 0, 1)) * scale;
        if (fade <= 0) return;
        String[] fragments = {"∞", "0 1 0", "∴", "…", "∑", "1 4 1", "∥", "∆"};
        int width = g.guiWidth(), height = g.guiHeight();
        for (int i = 0; i < (scale < .5f ? 20 : 42); i++) {
            int plane = i % 3;
            int seed = (i + 1) * 0x45d9f3b;
            int x = Math.floorMod(seed, Math.max(1, width - 18));
            int y = Math.floorMod((seed >>> 11) + (scale < .5f ? 0 : (int) now * (plane + 1)), Math.max(1, height - 25));
            if (Math.abs(x - width / 2) < 25 && Math.abs(y - height / 2) < 20) continue;
            int alpha = (int) (fade * (57 + 21 * plane));
            int glyph = Math.floorMod(seed + (scale < .5f ? 0 : (int) (now + i) / (5 + plane)), fragments.length);
            g.text(game.font, fragments[glyph], x, y, alpha << 24 | 0xbab0ff, false);
        }
    }

    static void drawPreviewSlot(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, int index, Spell spell,
            int count, int width, int height) {
        var theme = MatrixTheme.get();
        var settings = theme.hud();
        String label = label(index);
        int cardWidth = theme.hudPreset == MatrixHudLayout.Preset.TACTICAL ? 134 : Math.max(30, font.width(label) + 24);
        float scale = MatrixHudLayout.scale(settings);
        var point = MatrixHudLayout.position(theme.hudPreset, settings, index, count, width, height, Math.round(cardWidth * scale));
        g.pose().pushMatrix().translate(point.x(), point.y()).scale(scale);
        drawHudSlot(g, font, theme.hudPreset, settings, spell, label, cardWidth, index == 0 ? 64 : 0);
        if (index == 0) g.fill(cardWidth / 2, 18, cardWidth, 20, 0xff000000 | spell.color);
        g.pose().popMatrix();
    }

    private static void drawHudSlot(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, MatrixHudLayout.Preset preset,
            MatrixHudLayout.Settings settings, Spell spell, String label, int width, long remaining) {
        int accent = 0xff000000 | spell.color;
        int panel = MatrixTheme.alpha(0x22172f, settings.opacity);
        g.fill(2, 0, width - 2, 20, panel);
        if (preset != MatrixHudLayout.Preset.MINIMAL) {
            g.fill(0, 2, 2, 18, panel);
            g.fill(width - 2, 2, width, 18, panel);
            g.fill(3, 1, width - 3, 2, 0xffa28364);
        }
        g.fill(1, 3, 2, 17, accent);
        g.text(font, label, 4, 6, 0xfff4e7cf, false);
        g.item(icon(spell), width - 18, 2);
        if (preset == MatrixHudLayout.Preset.TACTICAL) {
            int textX = Math.max(26, font.width(label) + 8);
            g.text(font, font.plainSubstrByWidth(spellName(spell).getString(), 112 - textX), textX, 2, 0xffeff2f8, false);
            String status = remaining == 0 ? "Ready" : ((remaining + 19) / 20) + "s";
            g.text(font, status, textX, 11, accent, false);
        }
    }

    private static void drawCentipedeFrame(GuiGraphicsExtractor graphics, Pose pose, long now) {
        float elapsed = now - pose.start();
        float focus = Mth.clamp(elapsed / 9, 0, 1) * (1 - Mth.clamp((elapsed - 22) / 12, 0, 1));
        int rows = (int) (graphics.guiHeight() * .15 * focus);
        int color = (int) (110 * focus * Minecraft.getInstance().options.screenEffectScale().get().floatValue()
                * dev.maxmod.BloodVitality.overlayIntensity()) << 24 | 0x220612;
        graphics.fillGradient(0, 0, graphics.guiWidth(), rows, color, 0x00220612);
        graphics.fillGradient(0, graphics.guiHeight() - rows, graphics.guiWidth(), graphics.guiHeight(), 0x00220612, color);
    }

    private static void drawMugetsuFrame(GuiGraphicsExtractor graphics, Pose pose, long now) {
        long elapsed = Math.max(0, now - pose.start());
        boolean fired = pose.phase() == MagicNetwork.CastPhase.RELEASE;
        float focus = fired ? 1 - Mth.clamp(elapsed / 38f, 0, 1) : Mth.clamp(elapsed / 28f, 0, 1) * 0.85f;
        int height = (int) (graphics.guiHeight() * 0.22 * focus);
        int alpha = (int) (0xe0 * focus) << 24;
        graphics.fillGradient(0, 0, graphics.guiWidth(), height, alpha | 0x100a17, 0x00100a17);
        graphics.fillGradient(0, graphics.guiHeight() - height, graphics.guiWidth(), graphics.guiHeight(),
                0x00100a17, alpha | 0x100a17);
    }

    private record LockCamera(Vec3 origin,float yaw,float pitch,float partial){}
    private static LockCamera lockCamera;
    public static void captureLockCamera(Vec3 origin,float yaw,float pitch,float partial){
        lockCamera=new LockCamera(origin,yaw,pitch,partial);
    }
    private static int[] projectLockTarget(Minecraft game,LivingEntity target,int width,int height){
        var c=lockCamera;if(c==null)return null;
        Vec3 at=target.getBoundingBox().getCenter().add(target.getPosition(c.partial()).subtract(target.position()));
        Vec3 relative=at.subtract(c.origin());
        Vec3 forward=Vec3.directionFromRotation(c.pitch(),c.yaw());
        Vec3 right=Vec3.directionFromRotation(0,c.yaw()+90);
        Vec3 up=right.cross(forward).normalize();
        double depth=relative.dot(forward);
        if(depth<=.05)return null;
        double focal=height*.5/Math.tan(Math.toRadians(game.options.fov().get()*.5));
        double x=width*.5+relative.dot(right)*focal/depth;
        double y=height*.5-relative.dot(up)*focal/depth;
        if(x<0||x>=width||y<0||y>=height)return null;
        return new int[]{(int)Math.round(x),(int)Math.round(y)};
    }

    private static void drawLock(GuiGraphicsExtractor graphics, Minecraft game) {
        LivingEntity target = lockedTarget(game);
        if (target == null) return;
        if(revealedVow!=null&&revealedVow.entity()==target.getId()&&game.level.getGameTime()-revealReceived<30&&revealedVow.entries().length>0){
            int[] entries=revealedVow.entries();int left=8,top=28,w=Math.min(172,graphics.guiWidth()/2);
            graphics.fill(left,top,left+w,top+17+entries.length/2*11,0xc0191525);
            graphics.text(game.font,"Revealing One's Hand",left+4,top+4,0xffe9c98b,false);
            for(int i=0;i<entries.length/2;i++){
                Spell spell=Spell.byIndex(entries[2*i]);if(spell==null)continue;
                int remaining=Math.max(0,entries[2*i+1]-(int)Math.max(0,game.level.getGameTime()-revealReceived));
                String cd=remaining==0?"Ready":String.format(java.util.Locale.ROOT,"%.1fs",remaining/20f);
                graphics.text(game.font,game.font.plainSubstrByWidth(spell.nameText().getString(),w-game.font.width(cd)-12),left+4,top+15+i*11,0xffe0edf9,false);
                graphics.text(game.font,cd,left+w-4-game.font.width(cd),top+15+i*11,0xffe9c98b,false);
            }
        }
        var projected=projectLockTarget(game,target,graphics.guiWidth(),graphics.guiHeight());
        if(projected==null)return;
        int x=projected[0],y=projected[1];
        float health=target.getHealth(),maximum=Math.max(1,target.getMaxHealth());
        LockReticle.draw(graphics,game.font,x,y,MatrixTheme.get().lockStyle(),target.getDisplayName(),
                Mth.clamp(health/maximum,0f,1f),(int)Math.ceil(health),(int)Math.ceil(maximum));
        if (game.player != null && Accessories.wearing(game.player, Accessories.MONOCLE)) {
            String scan = "Armor " + target.getArmorValue() + "  |  "
                    + String.format(java.util.Locale.ROOT, "%.1f m", game.player.distanceTo(target));
            graphics.centeredText(game.font, scan, x, y + 48, 0xffabefff);
        }
    }
}

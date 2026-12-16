package dev.maxmod;

import dev.maxmod.client.MagicClient;
import java.util.BitSet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class MagicNetwork {
    private MagicNetwork() {}
    private static final java.util.Map<ServerPlayer, CastInputs> CAST_INPUTS = new java.util.WeakHashMap<>();

    static final class CastInputs {
        private long tick = Long.MIN_VALUE;
        private int slots;

        boolean accept(long now, int slot) {
            if (slot < 0 || slot >= Spell.SLOT_COUNT) return false;
            if (tick != now) {
                tick = now;
                slots = 0;
            }
            int bit = 1 << slot;
            if ((slots & bit) != 0) return false;
            slots |= bit;
            return true;
        }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("132");
        registrar.playToServer(FlightInput.TYPE,FlightInput.CODEC,(input,context)->{
            if(context.player() instanceof ServerPlayer p)KiMagic.controls(p,input.keys());
        });
        registrar.playToClient(FlightState.TYPE,FlightState.CODEC,(state,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(state);
        });
        VeilFxNetwork.register(registrar);
        MatrixStorage.register(registrar);
        registrar.playToServer(PlanetClick.TYPE,PlanetClick.CODEC,(click,context)->{if(context.player() instanceof ServerPlayer p)SpacePlanets.collect(p);});
        BankaiRelics.register(registrar);
        AmonForm.register(registrar);
        AmonEquipCycle.register(registrar);
        AmonVisualNetwork.register(registrar);
        MatrixLoadouts.register(registrar);
        MatrixRecords.register(registrar);
        registrar.playToClient(RegionalWeather.TYPE,RegionalWeather.CODEC,(status,context)->{
            if(FMLEnvironment.getDist().isClient())dev.maxmod.client.RegionalWeatherVisual.receive(status);
        });
        registrar.playToClient(WishMenu.TYPE, WishMenu.CODEC, (menu, context) -> {
            if (FMLEnvironment.getDist().isClient()) dev.maxmod.client.DragonWishScreen.open(menu);
        });
        registrar.playToServer(WishChoice.TYPE, WishChoice.CODEC, (choice, context) -> {
            if (context.player() instanceof ServerPlayer player) DragonWishes.choose(player,choice.nonce(),choice.wish(),choice.technique());
        });
        registrar.playToClient(OriginStatus.TYPE,OriginStatus.CODEC,(status,context)->{if(FMLEnvironment.getDist().isClient())MagicClient.receive(status);});
        registrar.playToServer(OriginChoice.TYPE,OriginChoice.CODEC,(choice,context)->{if(context.player() instanceof ServerPlayer p)OriginPath.choose(p,choice.index());});
        registrar.playToClient(StarterStatus.TYPE,StarterStatus.CODEC,(status,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(status);
        });
        registrar.playToServer(FlameChoice.TYPE, FlameChoice.CODEC, (choice, context) -> {
            if (context.player() instanceof ServerPlayer player && StarterQuest.allowed(player)&&!HeavenlyRestriction.active(player)) FireProgression.selectFlame(player, choice.black());
        });
        registrar.playToServer(PassiveChoice.TYPE, PassiveChoice.CODEC, (choice, context) -> {
            if (context.player() instanceof ServerPlayer player && StarterQuest.allowed(player))
                Spellbook.setPassive(player, Spell.byIndex(choice.spell()), choice.enabled());
        });
        registrar.playToClient(SharinganStatus.TYPE, SharinganStatus.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(WaterStatus.TYPE, WaterStatus.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(BloodStatus.TYPE, BloodStatus.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(VoidStatus.TYPE, VoidStatus.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(FireStatus.TYPE, FireStatus.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToServer(FormColorChoice.TYPE, FormColorChoice.CODEC, (choice, context) -> {
            if (context.player() instanceof ServerPlayer player && StarterQuest.allowed(player)&&!HeavenlyRestriction.active(player)) FormColors.choose(player, choice.spell(), choice.color());
        });
        registrar.playToClient(FormColor.TYPE, FormColor.CODEC, (choice, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(choice);
        });
        if (PlayerClass.ENABLED) {
            registrar.playToServer(ClassChoice.TYPE, ClassChoice.CODEC, (choice, context) -> {
                if (context.player() instanceof ServerPlayer player&&!HeavenlyRestriction.active(player)) ClassProgress.choose(player, choice.index());
            });
            registrar.playToClient(ClassRecovery.TYPE, ClassRecovery.CODEC, (recovery, context) -> {
                if (FMLEnvironment.getDist().isClient()) MagicClient.receive(recovery);
            });
        }
        registrar.playToServer(VowChoice.TYPE, VowChoice.CODEC, (choice, context) -> {
            if (context.player() instanceof ServerPlayer player && StarterQuest.allowed(player)) BindingVow.choose(player, choice.kind(), choice.spell());
        });
        registrar.playToClient(VowReveal.TYPE,VowReveal.CODEC,(reveal,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(reveal);
        });
        registrar.playToClient(VowOffers.TYPE,VowOffers.CODEC,(offer,context)->{
            if(FMLEnvironment.getDist().isClient())dev.maxmod.client.VowOfferScreen.open(offer);
        });
        registrar.playToClient(Curtains.TYPE, Curtains.CODEC, (curtains, context) -> {
            if (FMLEnvironment.getDist().isClient()) dev.maxmod.client.CurtainRenderer.receive(curtains);
        });
        registrar.playToClient(Journal.TYPE, Journal.CODEC, (journal, context) -> {
            if (FMLEnvironment.getDist().isClient()) dev.maxmod.client.RitualJournalScreen.open(journal.discoveries());
        });
        registrar.playToServer(StyleChoice.TYPE,StyleChoice.CODEC,(choice,context)->{
            if(context.player() instanceof ServerPlayer p&&!HeavenlyRestriction.active(p))FightingStyles.select(p,choice.id());
        });
        registrar.playToClient(StyleSelection.TYPE,StyleSelection.CODEC,(choice,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(choice);
        });
        registrar.playToClient(StyleStrike.TYPE,StyleStrike.CODEC,(strike,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(strike);
        });
        registrar.playToClient(NativeComboState.TYPE,NativeComboState.CODEC,(combo,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(combo);
        });
        registrar.playToClient(CombatReaction.TYPE,CombatReaction.CODEC,(reaction,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(reaction);
        });
        registrar.playToServer(DefenseInput.TYPE,DefenseInput.CODEC,(input,context)->{
            if(context.player() instanceof ServerPlayer player && !HollowRebirth.controls(player))CombatControls.input(player,input);
        });
        registrar.playToClient(BalanceFormStatus.TYPE,BalanceFormStatus.CODEC,(status,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(status);
        });
        registrar.playToClient(GumStatus.TYPE,GumStatus.CODEC,(status,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(status);
        });
        registrar.playToClient(DodgeMotion.TYPE,DodgeMotion.CODEC,(motion,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(motion);
        });
        registrar.playToClient(GuardState.TYPE,GuardState.CODEC,(guard,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(guard);
        });
        registrar.playToClient(DodgeSelection.TYPE,DodgeSelection.CODEC,(choice,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(choice);
        });
        registrar.playToServer(Input.TYPE, Input.CODEC, (input, context) -> {
            if((input.spell==-7||input.spell==-8)&&context.player() instanceof ServerPlayer p){AmonCombat.absorptionInput(p,input.slot,input.spell==-7);return;}
            if (context.player() instanceof ServerPlayer player && StarterQuest.allowed(player)
                    && (!ClosedDomains.locked(player) || input.spell != -5 && input.spell != -4)
                    && (!TemporalMagic.locked(player) || input.spell == -2 || input.spell == -5 || input.spell == -4)) {
                if (HollowRebirth.controls(player)) {
                    if (input.spell == -2) HollowRebirth.cancelRehearsal(player, input.slot);
                    if (input.spell == -2 || input.spell == -4 || input.spell == -5 || input.spell == -6) return;
                }
                if (CombatClashes.busy(player) && input.spell != -2) return;
                if(HeavenlyRestriction.active(player)&&(input.spell==-4||input.spell==-5||input.spell==-6))return;
                if (input.spell == -2) {
                    long tick = player.level().getServer().overworld().getGameTime();
                    if (CAST_INPUTS.computeIfAbsent(player, ignored -> new CastInputs()).accept(tick, input.slot))
                        MagicCasting.cast(player, input.slot, input.controls);
                }
                else if (input.spell == -5) ReverseTechnique.release(player, input.slot);
                else if (input.spell == -4) QuincyMagic.releaseSlot(player, input.slot);
                else if (input.spell == -6) MagicCasting.releaseFullbringBlast(player, input.slot);
                else if (input.spell == -3) Spellbook.activate(player, input.slot);
                else Spellbook.bind(player, input.slot, input.spell, input.controls == 1);
            }
        });
        registrar.playToClient(VampireStatus.TYPE, VampireStatus.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(Stasis.TYPE, Stasis.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(Rebirth.TYPE, Rebirth.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(Book.TYPE, Book.CODEC, (book, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(book);
        });
        registrar.playToClient(Cast.TYPE, Cast.CODEC, (cast, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(cast);
        });
        registrar.playToServer(CombatInput.TYPE, CombatInput.CODEC, (input, context) -> {
            if (!(context.player() instanceof ServerPlayer player) || !StarterQuest.allowed(player)) return;
            if (HollowRebirth.controls(player)) return;
            if(HeavenlyRestriction.active(player))return;
            if (CombatClashes.busy(player)) return;
            if(AmonCombat.extremeBusy(player)&&input.control()!=Control.AMON_SWING&&input.control()!=Control.LOCK)return;
            if (ClosedDomains.locked(player) || ClosedDomains.forming(player)) return;
            if (input.control() == Control.PENDANT_DRAW) {
                QuincyMagic.drawPendant(player);
                return;
            }
            if (Fullbring.sealed(player) || TemporalMagic.locked(player)) return;
            if (GravityMagic.infinity(player) && input.control() != Control.LOCK) return;
            if (input.control() != Control.LOCK && input.control() != Control.EXIT_BAT && CurtainVeils.noMagic(player)) return;
            if(switch(input.control()){
                case BANKAI_SWING,SUSANOO_SWING,VASTO_SWING,VASTO_CERO,LASH,SWORD_SWING,SCYTHE_SWING,KAGUNE_SECONDARY,HORN_CERO,AMON_SWING -> true;
                default -> false;
            }&&(!CombatControls.valid(player)||CombatControls.guarding(player)||MeleeTechniques.busy(player)||!MagicCasting.relicAvailable(player)))return;
            switch (input.control()) {
                case SCYTHE_SWING -> DivineCombat.swing(player);
                case BANKAI_SWING -> BankaiRelics.swing(player);
                case BANKAI_ALTERNATE -> BankaiRelics.alternate(player);
                case KAMUI_TARGET -> EyeMagic.sendTarget(player);
                case SUSANOO_SWING -> EyeMagic.swing(player);
                case AMON_SWING -> AmonCombat.swing(player);
                case EXIT_BAT -> VampireMagic.land(player);
                case INSTINCT_STEP -> AscendedMagic.stepBehind(player);
                case VASTO_SWING, VASTO_CERO -> { } // Reserved legacy input ordinals.
                case LOCK -> TargetLock.toggle(player);
                case JUMP -> {
                    if (!VampireMagic.batJump(player)) {
                        BloodMagic.jump(player);
                        QuincyMagic.boost(player);
                    }
                }
                case GUARD -> BloodMagic.guard(player, true);
                case LOWER_GUARD -> BloodMagic.guard(player, false);
                case LASH -> BloodMagic.lash(player);
                case KAGUNE_SECONDARY -> BloodMagic.secondary(player);
                case HORN_CERO -> MagicCasting.hornCero(player);
                case SWORD_SWING -> {
                    HollowMagic.swing(player);
                    Fullbring.swing(player);
                }
            }
        });
        registrar.playToClient(LockedTarget.TYPE, LockedTarget.CODEC, (target, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(target);
        });
        registrar.playToClient(Tendrils.TYPE, Tendrils.CODEC, (form, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(form);
        });
        registrar.playToClient(DomainFrame.TYPE, DomainFrame.CODEC, (frame, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(frame);
        });
        registrar.playToClient(Visual.TYPE, Visual.CODEC, (effect, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(effect);
        });
        registrar.playToClient(ReplayVisual.TYPE, ReplayVisual.CODEC, (frame, context) -> {
            if (FMLEnvironment.getDist().isClient()) dev.maxmod.client.SpellVisuals.replay(frame.visual());
        });
        registrar.playToClient(PhaseStatus.TYPE, PhaseStatus.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(GravityAxis.TYPE, GravityAxis.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(CooldownClock.TYPE, CooldownClock.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(ClashStatus.TYPE,ClashStatus.CODEC,(status,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(status);
        });
        registrar.playToClient(ClashPose.TYPE, ClashPose.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToClient(PhysicalForm.TYPE,PhysicalForm.CODEC,(status,context)->{
            if(FMLEnvironment.getDist().isClient())MagicClient.receive(status);
        });
        registrar.playToClient(ChargeLock.TYPE, ChargeLock.CODEC, (status, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(status);
        });
        registrar.playToServer(RiseInput.TYPE, RiseInput.CODEC, (input, context) -> {
            if (context.player() instanceof ServerPlayer player && StarterQuest.allowed(player)
                    && (Spellbook.equipped(player, Spell.STONE_WALK) || Spellbook.equipped(player, Spell.ROTATE_GRAVITY)
                            || Spellbook.equipped(player, Spell.WATER_PILLAR)))
                GravityMagic.input(player, input.jump());
        });
        registrar.playToClient(Sensed.TYPE, Sensed.CODEC, (sensed, context) -> {
            if (FMLEnvironment.getDist().isClient()) MagicClient.receive(sensed);
        });
    }

    static void effect(ServerPlayer player, Effect effect, Vec3 start, Vec3 end) {
        sendEffect(player.level(), new Visual(effect, start, end, player.getId()));
    }

    static void sense(ServerPlayer player, int[] entities) {
        PacketDistributor.sendToPlayer(player, new Sensed(entities, Sense.PESQUISA));
    }

    static void spiritualSight(ServerPlayer player, int[] entities) {
        PacketDistributor.sendToPlayer(player, new Sensed(entities, Sense.SPIRITUAL));
    }

    static void physicalSense(ServerPlayer player,int[] entities){
        PacketDistributor.sendToPlayer(player,new Sensed(entities,Sense.PHYSICAL));
    }

    static void traceSight(ServerPlayer player, int[] entities) {
        PacketDistributor.sendToPlayer(player, new Sensed(entities, Sense.TRACE));
    }

    static void effect(ServerLevel level, Effect effect, Vec3 start, Vec3 end) {
        sendEffect(level, new Visual(effect, start, end, -1));
    }

    static void effect(ServerPlayer player, Effect effect, Vec3 start, Vec3 end, float scale) {
        if(HeavenlySupreme.active(player)&&HeavenlySupreme.amplified(effect)){
            sendEffect(player.level(),new Visual(effect,start,end,player.getId(),scale*1.9f,VisualOrigin.HR_ABSOLUTE,-1));
        }else sendEffect(player.level(),new Visual(effect,start,end,player.getId(),scale));
    }

    static void effect(ServerLevel level, Effect effect, Vec3 start, Vec3 end, int source, float scale) {
        sendEffect(level, new Visual(effect, start, end, source, scale));
    }

    static void studioEffect(ServerPlayer player, Effect effect, Vec3 start, Vec3 end, float scale, VisualOrigin origin, float progress) {
        studioEffect(player.level(),effect,start,end,player.getId(),scale,origin,progress);
    }
    static void studioEffect(ServerLevel level, Effect effect, Vec3 start, Vec3 end, int source, float scale, VisualOrigin origin, float progress) {
        sendEffect(level,new Visual(effect,start,end,source,scale,origin,progress));
    }
    static void spiritOrb(ServerLevel level, int visualId, Vec3 center, double radius) {
        sendEffect(level, new Visual(Effect.SPIRIT_ORB, center, center.add(radius, 0, 0), visualId));
    }
    static void studioSpiritOrb(ServerLevel level,int visualId,Vec3 center,double radius,VisualOrigin origin,float progress){
        studioEffect(level,Effect.SPIRIT_ORB,center,center.add(radius,0,0),visualId,0,origin,progress);
    }

    static void domainVisual(ServerLevel level, Vec3 center, Vec3 stage, int castId, float radius, int age) {
        double range = radius == 0 ? 171 : 96 + Math.abs(radius) * 1.16;
        PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, range,
                new DomainFrame(new Visual(Effect.CLOSED_DOMAIN, center, stage, castId, radius), age));
    }

    public record DomainFrame(Visual visual, int age) implements CustomPacketPayload {
        static final Type<DomainFrame> TYPE = MagicNetwork.type("domain_frame");
        static final StreamCodec<FriendlyByteBuf, DomainFrame> CODEC = StreamCodec.of((buffer, frame) -> {
            Visual.CODEC.encode(buffer, frame.visual);
            buffer.writeVarInt(frame.age);
        }, buffer -> new DomainFrame(Visual.CODEC.decode(buffer), buffer.readVarInt()));

        @Override public Type<DomainFrame> type() { return TYPE; }
    }

    private static void sendEffect(ServerLevel level, Visual visual) {
        if (visual.source() >= 0 && !(visual.effect()==Effect.BLOOD_RESONANCE&&visual.scale()>=0)
                && level.getEntity(visual.source()) instanceof ServerPlayer player) SpellReplay.note(player, visual);
        Vec3 middle = visual.start().lerp(visual.end(), 0.5);
        PacketDistributor.sendToPlayersNear(level, null, middle.x, middle.y, middle.z, 96,
                visual);
        // The owner may now control a Dominion node beyond ordinary effect broadcast distance.
        if(visual.effect()==Effect.KAGUNE_GROUND&&visual.source()>=0
                &&level.getEntity(visual.source()) instanceof ServerPlayer owner
                &&owner.position().distanceToSqr(middle)>=96*96){
            var shape=BloodMagic.shape(owner);
            if(shape!=null&&shape.dragon())PacketDistributor.sendToPlayer(owner,visual);
        }
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String id) {
        return new CustomPacketPayload.Type<>(MaxMod.id(id));
    }

    public record Input(int slot, int spell, int controls) implements CustomPacketPayload {
        public Input(int slot, int spell) {
            this(slot, spell, 0);
        }

        static final Type<Input> TYPE = MagicNetwork.type("input");
        static final StreamCodec<FriendlyByteBuf, Input> CODEC = StreamCodec.of(
                (buffer, input) -> buffer.writeByte(input.slot).writeVarInt(input.spell).writeByte(input.controls),
                buffer -> new Input(buffer.readByte(), buffer.readVarInt(), buffer.readUnsignedByte() & 31));

        @Override public Type<Input> type() { return TYPE; }
    }

    public record ClassChoice(int index) implements CustomPacketPayload {
        static final Type<ClassChoice> TYPE = MagicNetwork.type("class_choice");
        static final StreamCodec<FriendlyByteBuf, ClassChoice> CODEC =
                StreamCodec.of((buf, choice) -> buf.writeByte(choice.index), buf -> new ClassChoice(buf.readByte()));

        @Override public Type<ClassChoice> type() { return TYPE; }
    }

    public record ClassRecovery(int spell, int ticks) implements CustomPacketPayload {
        static final Type<ClassRecovery> TYPE = MagicNetwork.type("class_recovery");
        static final StreamCodec<FriendlyByteBuf, ClassRecovery> CODEC = StreamCodec.of(
                (buf, recovery) -> buf.writeVarInt(recovery.spell).writeVarInt(recovery.ticks),
                buf -> new ClassRecovery(buf.readVarInt(), buf.readVarInt()));

        @Override public Type<ClassRecovery> type() { return TYPE; }
    }

    public record Book(BitSet learned, int[] slots, boolean mugetsuSpent, boolean twinAnchor, int preset,
                       boolean noCooldowns, int[] mastery, boolean sealed, int alternates,
                       int playerClass, int classLevel, int classXp, int favored, int vowKind,
                       String primary, String secondary, int trials, int rituals, int[] disciplineStages,
                       BitSet enabledPassives, int dangaiTicks, boolean dangaiRestorationPending) implements CustomPacketPayload {
        static final Type<Book> TYPE = MagicNetwork.type("book");
        static final StreamCodec<FriendlyByteBuf, Book> CODEC = StreamCodec.of((buffer, book) -> {
            buffer.writeByteArray(book.learned.toByteArray());
            for (int slot : book.slots) buffer.writeVarInt(slot);
            buffer.writeBoolean(book.mugetsuSpent);
            buffer.writeBoolean(book.twinAnchor);
            buffer.writeByte(book.preset);
            buffer.writeBoolean(book.noCooldowns);
            buffer.writeVarIntArray(book.mastery);
            buffer.writeBoolean(book.sealed);
            buffer.writeByte(book.alternates);
            buffer.writeByte(book.playerClass).writeByte(book.classLevel).writeVarInt(book.classXp).writeVarInt(book.favored).writeByte(book.vowKind);
            buffer.writeUtf(book.primary, 32).writeUtf(book.secondary, 32).writeVarInt(book.trials).writeVarInt(book.rituals);
            buffer.writeVarIntArray(book.disciplineStages);
            buffer.writeByteArray(book.enabledPassives.toByteArray());
            buffer.writeVarInt(book.dangaiTicks);
            buffer.writeBoolean(book.dangaiRestorationPending);
        }, buffer -> {
            BitSet learned = BitSet.valueOf(buffer.readByteArray((Spell.values().length + 7) / 8));
            int[] slots = new int[Spell.SLOT_COUNT];
            for (int i = 0; i < slots.length; i++) slots[i] = buffer.readVarInt();
            return new Book(learned, slots, buffer.readBoolean(), buffer.readBoolean(), buffer.readUnsignedByte(),
                    buffer.readBoolean(), buffer.readVarIntArray(Spell.values().length), buffer.readBoolean(), buffer.readUnsignedByte(),
                    buffer.readByte(), buffer.readUnsignedByte(), buffer.readVarInt(), buffer.readVarInt(), buffer.readByte(),
                    buffer.readUtf(32), buffer.readUtf(32), buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarIntArray(DisciplineStages.PATHS.size()),
                    BitSet.valueOf(buffer.readByteArray((Spell.values().length + 7) / 8)), buffer.readVarInt(), buffer.readBoolean());
        });

        @Override public Type<Book> type() { return TYPE; }
    }

    public record PassiveChoice(int spell, boolean enabled) implements CustomPacketPayload {
        static final Type<PassiveChoice> TYPE = MagicNetwork.type("passive_choice");
        static final StreamCodec<FriendlyByteBuf, PassiveChoice> CODEC = StreamCodec.of(
                (buf, choice) -> buf.writeVarInt(choice.spell).writeBoolean(choice.enabled),
                buf -> new PassiveChoice(buf.readVarInt(), buf.readBoolean()));
        @Override public Type<PassiveChoice> type() { return TYPE; }
    }

    public record VoidStatus(int ticks) implements CustomPacketPayload {
        static final Type<VoidStatus> TYPE = MagicNetwork.type("void_status");
        static final StreamCodec<FriendlyByteBuf, VoidStatus> CODEC = StreamCodec.of(
                (buffer, status) -> buffer.writeVarInt(status.ticks), buffer -> new VoidStatus(buffer.readVarInt()));
        @Override public Type<VoidStatus> type() { return TYPE; }
    }

    public record BloodStatus(int points, int max, boolean exempt) implements CustomPacketPayload {
        static final Type<BloodStatus> TYPE = MagicNetwork.type("blood_status");
        static final StreamCodec<FriendlyByteBuf, BloodStatus> CODEC = StreamCodec.of(
                (buffer, status) -> buffer.writeByte(status.points).writeByte(status.max).writeBoolean(status.exempt),
                buffer -> new BloodStatus(buffer.readByte(), buffer.readUnsignedByte(), buffer.readBoolean()));
        @Override public Type<BloodStatus> type() { return TYPE; }
    }

    public record SharinganStatus(int unlocked, int active, int pending, boolean encounterActive) implements CustomPacketPayload {
        static final Type<SharinganStatus> TYPE = MagicNetwork.type("sharingan_status");
        static final StreamCodec<FriendlyByteBuf, SharinganStatus> CODEC = StreamCodec.of(
                (buffer, status) -> buffer.writeByte(status.unlocked).writeByte(status.active).writeByte(status.pending).writeBoolean(status.encounterActive),
                buffer -> new SharinganStatus(buffer.readUnsignedByte(), buffer.readUnsignedByte(), buffer.readUnsignedByte(), buffer.readBoolean()));
        @Override public Type<SharinganStatus> type() { return TYPE; }
    }

    public record WaterStatus(int stage) implements CustomPacketPayload {
        static final Type<WaterStatus> TYPE = MagicNetwork.type("water_status");
        static final StreamCodec<FriendlyByteBuf, WaterStatus> CODEC = StreamCodec.of(
                (buffer, status) -> buffer.writeByte(status.stage), buffer -> new WaterStatus(buffer.readUnsignedByte()));
        @Override public Type<WaterStatus> type() { return TYPE; }
    }


    public record FlameChoice(boolean black) implements CustomPacketPayload {
        static final Type<FlameChoice> TYPE = MagicNetwork.type("flame_choice");
        static final StreamCodec<FriendlyByteBuf, FlameChoice> CODEC = StreamCodec.of(
                (buffer, choice) -> buffer.writeBoolean(choice.black), buffer -> new FlameChoice(buffer.readBoolean()));
        @Override public Type<FlameChoice> type() { return TYPE; }
    }

    public record FireStatus(int stage, float heat, boolean black, int capacity, float ordinaryCost, float blackCost,
                             float masteryDiscount) implements CustomPacketPayload {
        static final Type<FireStatus> TYPE = MagicNetwork.type("fire_status");
        static final StreamCodec<FriendlyByteBuf, FireStatus> CODEC = StreamCodec.of(
                (buffer, status) -> buffer.writeByte(status.stage).writeFloat(status.heat).writeBoolean(status.black)
                        .writeVarInt(status.capacity).writeFloat(status.ordinaryCost).writeFloat(status.blackCost)
                        .writeFloat(status.masteryDiscount),
                buffer -> new FireStatus(buffer.readUnsignedByte(), buffer.readFloat(), buffer.readBoolean(),
                        buffer.readVarInt(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat()));
        @Override public Type<FireStatus> type() { return TYPE; }
    }

    public record FormColorChoice(int spell, int color) implements CustomPacketPayload {
        static final Type<FormColorChoice> TYPE = MagicNetwork.type("form_color_choice");
        static final StreamCodec<FriendlyByteBuf, FormColorChoice> CODEC = StreamCodec.of(
                (buf, value) -> { buf.writeVarInt(value.spell()); buf.writeVarInt(value.color()); },
                buf -> new FormColorChoice(buf.readVarInt(), buf.readVarInt()));
        @Override public Type<FormColorChoice> type() { return TYPE; }
    }

    public record FormColor(int spell, int color) implements CustomPacketPayload {
        static final Type<FormColor> TYPE = MagicNetwork.type("form_color");
        static final StreamCodec<FriendlyByteBuf, FormColor> CODEC = StreamCodec.of(
                (buf, value) -> { buf.writeVarInt(value.spell()); buf.writeVarInt(value.color()); },
                buf -> new FormColor(buf.readVarInt(), buf.readVarInt()));
        @Override public Type<FormColor> type() { return TYPE; }
    }

    public record VowReveal(int entity,int[] entries) implements CustomPacketPayload {
        static final Type<VowReveal> TYPE=MagicNetwork.type("vow_reveal");
        static final StreamCodec<FriendlyByteBuf,VowReveal> CODEC=StreamCodec.of((b,v)->{b.writeVarInt(v.entity);b.writeVarIntArray(v.entries);},b->new VowReveal(b.readVarInt(),b.readVarIntArray(2*(Spell.SLOT_COUNT+1))));
        @Override public Type<VowReveal> type(){return TYPE;}
    }
    public record VowOffers(int nonce,int[] entries) implements CustomPacketPayload {
        static final Type<VowOffers> TYPE=MagicNetwork.type("vow_offers");
        static final StreamCodec<FriendlyByteBuf,VowOffers> CODEC=StreamCodec.of((b,v)->{b.writeVarInt(v.nonce);b.writeVarIntArray(v.entries);},b->new VowOffers(b.readVarInt(),b.readVarIntArray(10)));
        @Override public Type<VowOffers> type(){return TYPE;}
    }

    public record VowChoice(int kind, int spell) implements CustomPacketPayload {
        static final Type<VowChoice> TYPE = MagicNetwork.type("vow_choice");
        static final StreamCodec<FriendlyByteBuf, VowChoice> CODEC =
                StreamCodec.of((buffer, value) -> buffer.writeByte(value.kind).writeVarInt(value.spell), buffer -> new VowChoice(buffer.readUnsignedByte(), buffer.readVarInt()));

        @Override public Type<VowChoice> type() { return TYPE; }
    }

    public record Curtain(CurtainShape shape, int flags) {
        public boolean contains(Vec3 point) {
            return shape.contains(point);
        }

        public boolean opaque() { return (flags & CurtainVeils.Rule.NO_VIEW.bit()) != 0; }
    }

    public record Journal(int discoveries) implements CustomPacketPayload {
        static final Type<Journal> TYPE = MagicNetwork.type("ritual_journal");
        static final StreamCodec<FriendlyByteBuf, Journal> CODEC =
                StreamCodec.of((buffer, journal) -> buffer.writeVarInt(journal.discoveries),
                        buffer -> new Journal(buffer.readVarInt()));
        @Override public Type<Journal> type() { return TYPE; }
    }

    public record Curtains(net.minecraft.resources.Identifier dimension, java.util.List<Curtain> walls) implements CustomPacketPayload {
        static final Type<Curtains> TYPE = MagicNetwork.type("curtains");
        static final StreamCodec<FriendlyByteBuf, Curtains> CODEC = StreamCodec.of((buffer, state) -> {
            buffer.writeIdentifier(state.dimension);
            buffer.writeVarInt(state.walls.size());
            for (Curtain wall : state.walls) {
                for (var corner : wall.shape.corners()) buffer.writeBlockPos(corner);
                buffer.writeVarInt(wall.flags);
            }
        }, buffer -> {
            var dimension = buffer.readIdentifier();
            int count = buffer.readVarInt();
            if (count < 0 || count > CurtainVeils.LIMIT) throw new io.netty.handler.codec.DecoderException("Invalid curtain count");
            java.util.List<Curtain> walls = new java.util.ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                var corners = java.util.List.of(buffer.readBlockPos(), buffer.readBlockPos(), buffer.readBlockPos(), buffer.readBlockPos());
                walls.add(new Curtain(new CurtainShape(corners), buffer.readVarInt()));
            }
            return new Curtains(dimension, java.util.List.copyOf(walls));
        });

        @Override public Type<Curtains> type() { return TYPE; }
    }

    public record Stasis(long until, boolean locked, int[] moving, Vec3 center, int half) implements CustomPacketPayload {
        public Stasis(long until, boolean locked, int[] moving) { this(until, locked, moving, Vec3.ZERO, 0); }
        static final Type<Stasis> TYPE = MagicNetwork.type("stasis");
        static final StreamCodec<FriendlyByteBuf, Stasis> CODEC = StreamCodec.of(
                (buf, status) -> {
                    buf.writeVarLong(status.until).writeBoolean(status.locked).writeVarIntArray(status.moving);
                    Vec3.STREAM_CODEC.encode(buf, status.center);
                    buf.writeVarInt(status.half);
                },
                buf -> new Stasis(buf.readVarLong(), buf.readBoolean(), buf.readVarIntArray(), Vec3.STREAM_CODEC.decode(buf),
                        buf.readVarInt()));
        @Override public Type<Stasis> type() { return TYPE; }
    }

    public record Rebirth(int entityId, long riseAt, long expires, boolean sudo, boolean brokenMask,boolean supreme) implements CustomPacketPayload {
        public Rebirth(int entityId,long riseAt,long expires,boolean sudo,boolean brokenMask){this(entityId,riseAt,expires,sudo,brokenMask,false);}
        public Rebirth(int entityId, long riseAt, long expires) { this(entityId, riseAt, expires, false, false,false); }
        static final Type<Rebirth> TYPE = MagicNetwork.type("rebirth");
        static final StreamCodec<FriendlyByteBuf, Rebirth> CODEC = StreamCodec.of(
                (buf, status) -> buf.writeVarInt(status.entityId).writeVarLong(status.riseAt).writeVarLong(status.expires)
                        .writeBoolean(status.sudo).writeBoolean(status.brokenMask).writeBoolean(status.supreme),
                buf -> new Rebirth(buf.readVarInt(), buf.readVarLong(), buf.readVarLong(), buf.readBoolean(), buf.readBoolean(),buf.readBoolean()));
        @Override public Type<Rebirth> type() { return TYPE; }
    }

    public enum CastPhase { START, CHARGE, RELEASE, CANCEL, CHANNEL, RESET, RESPAWN, COMBO_COOLDOWN, RECOVERY, NUKE_COOLDOWN,
        BLUT_COOLDOWN, SLAM, DANGAI_RISE, DANGAI_PREVIEW }

    public record Cast(int entityId, int spell, CastPhase phase, int elapsed) implements CustomPacketPayload {
        public Cast(int entityId, int spell, CastPhase phase) { this(entityId, spell, phase, 0); }
        static final Type<Cast> TYPE = MagicNetwork.type("cast");
        static final StreamCodec<FriendlyByteBuf, Cast> CODEC = StreamCodec.of(
                (buffer, cast) -> buffer.writeVarInt(cast.entityId).writeVarInt(cast.spell).writeEnum(cast.phase).writeVarInt(cast.elapsed),
                buffer -> new Cast(buffer.readVarInt(), buffer.readVarInt(), buffer.readEnum(CastPhase.class), buffer.readVarInt()));

        @Override public Type<Cast> type() { return TYPE; }
    }

    public enum Control { LOCK, JUMP, GUARD, LOWER_GUARD, LASH, SWORD_SWING, VASTO_SWING, VASTO_CERO, INSTINCT_STEP, EXIT_BAT,
        KAMUI_TARGET, SUSANOO_SWING, PENDANT_DRAW, BANKAI_SWING, BANKAI_ALTERNATE, SCYTHE_SWING, KAGUNE_SECONDARY, HORN_CERO, AMON_SWING }

    public record PhaseStatus(boolean phasing, boolean susanoo, boolean floorSupport) implements CustomPacketPayload {
        public PhaseStatus(boolean phasing) { this(phasing, false, true); }
        public PhaseStatus(boolean phasing, boolean susanoo) { this(phasing, susanoo, true); }
        static final Type<PhaseStatus> TYPE = MagicNetwork.type("phase_status");
        static final StreamCodec<FriendlyByteBuf, PhaseStatus> CODEC = StreamCodec.of(
                (buf, status) -> buf.writeBoolean(status.phasing).writeBoolean(status.susanoo).writeBoolean(status.floorSupport),
                buf -> new PhaseStatus(buf.readBoolean(), buf.readBoolean(), buf.readBoolean()));
        @Override public Type<PhaseStatus> type() { return TYPE; }
    }

    public record FlightInput(int keys) implements CustomPacketPayload {
        static final Type<FlightInput> TYPE=MagicNetwork.type("flight_input");
        static final StreamCodec<FriendlyByteBuf,FlightInput> CODEC=StreamCodec.of(
                (b,s)->b.writeByte(s.keys),b->new FlightInput(b.readUnsignedByte()));
        @Override public Type<FlightInput> type(){return TYPE;}
    }
    public record FlightState(int entity,boolean active,boolean overdrive,int target,int takeoff,int keys) implements CustomPacketPayload {
        static final Type<FlightState> TYPE=MagicNetwork.type("flight_state");
        static final StreamCodec<FriendlyByteBuf,FlightState> CODEC=StreamCodec.of(
                (b,s)->b.writeVarInt(s.entity).writeBoolean(s.active).writeBoolean(s.overdrive).writeVarInt(s.target).writeByte(s.takeoff).writeByte(s.keys),
                b->new FlightState(b.readVarInt(),b.readBoolean(),b.readBoolean(),b.readVarInt(),b.readUnsignedByte(),b.readUnsignedByte()));
        @Override public Type<FlightState> type(){return TYPE;}
    }

    public record RiseInput(boolean jump) implements CustomPacketPayload {
        static final Type<RiseInput> TYPE = MagicNetwork.type("rise_input");
        static final StreamCodec<FriendlyByteBuf, RiseInput> CODEC = StreamCodec.of(
                (buf, input) -> buf.writeBoolean(input.jump), buf -> new RiseInput(buf.readBoolean()));
        @Override public Type<RiseInput> type() { return TYPE; }
    }

    public record GravityAxis(int entity, Vec3 axis) implements CustomPacketPayload {
        static final Type<GravityAxis> TYPE = MagicNetwork.type("gravity_axis");
        static final StreamCodec<FriendlyByteBuf, GravityAxis> CODEC = StreamCodec.of(
                (buf, status) -> { buf.writeVarInt(status.entity); Vec3.STREAM_CODEC.encode(buf, status.axis); },
                buf -> new GravityAxis(buf.readVarInt(), Vec3.STREAM_CODEC.decode(buf)));
        @Override public Type<GravityAxis> type() { return TYPE; }
    }

    public record CooldownClock(int[] slots) implements CustomPacketPayload {
        static final Type<CooldownClock> TYPE = MagicNetwork.type("cooldown_clock");
        static final StreamCodec<FriendlyByteBuf, CooldownClock> CODEC =
                CooldownUpdates.CODEC.map(CooldownClock::new, CooldownClock::slots);
        @Override public Type<CooldownClock> type() { return TYPE; }
    }

    public record ClashStatus(int kind,int advantage,int ticks,int phase,int reinforcements,int window,Vec3 focus,int ownColor,int enemyColor) implements CustomPacketPayload {
        static final Type<ClashStatus> TYPE=MagicNetwork.type("clash_status");
        static final StreamCodec<FriendlyByteBuf,ClashStatus> CODEC=StreamCodec.of((b,s)->{
            b.writeVarInt(s.kind);b.writeInt(s.advantage);b.writeVarInt(s.ticks);b.writeVarInt(s.phase);b.writeVarInt(s.reinforcements);b.writeVarInt(s.window);Vec3.STREAM_CODEC.encode(b,s.focus);b.writeInt(s.ownColor);b.writeInt(s.enemyColor);
        },b->new ClashStatus(b.readVarInt(),b.readInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt(),Vec3.STREAM_CODEC.decode(b),b.readInt(),b.readInt()));
        @Override public Type<ClashStatus> type(){return TYPE;}
    }
    /** Independent of short-lived native casting animations; kind 0 ends the pose. */
    public record ClashPose(int entityId, int kind, int spell, Vec3 focus) implements CustomPacketPayload {
        static final Type<ClashPose> TYPE = MagicNetwork.type("clash_pose");
        static final StreamCodec<FriendlyByteBuf, ClashPose> CODEC = StreamCodec.of((b,s) -> {
            b.writeVarInt(s.entityId).writeVarInt(s.kind).writeVarInt(s.spell);
            Vec3.STREAM_CODEC.encode(b,s.focus);
        }, b -> new ClashPose(b.readVarInt(),b.readVarInt(),b.readVarInt(),Vec3.STREAM_CODEC.decode(b)));
        @Override public Type<ClashPose> type() { return TYPE; }
    }
    public record RegionalWeather(String dimension,String kind,float strength,int mode) implements CustomPacketPayload {
        static final Type<RegionalWeather> TYPE=MagicNetwork.type("regional_weather");
        static final StreamCodec<FriendlyByteBuf,RegionalWeather> CODEC=StreamCodec.of(
            (b,s)->b.writeUtf(s.dimension(),128).writeUtf(s.kind(),48).writeFloat(s.strength()).writeByte(s.mode()),
            b->new RegionalWeather(b.readUtf(128),b.readUtf(48),b.readFloat(),b.readUnsignedByte()));
        @Override public Type<RegionalWeather> type(){return TYPE;}
    }
    public record OriginStatus(int chosen) implements CustomPacketPayload {
        static final Type<OriginStatus> TYPE=MagicNetwork.type("origin_status");
        static final StreamCodec<FriendlyByteBuf,OriginStatus> CODEC=StreamCodec.of((b,s)->b.writeVarInt(s.chosen),b->new OriginStatus(b.readVarInt()));
        @Override public Type<OriginStatus> type(){return TYPE;}
    }
    public record OriginChoice(int index) implements CustomPacketPayload {
        static final Type<OriginChoice> TYPE=MagicNetwork.type("origin_choice");
        static final StreamCodec<FriendlyByteBuf,OriginChoice> CODEC=StreamCodec.of((b,s)->b.writeVarInt(s.index),b->new OriginChoice(b.readVarInt()));
        @Override public Type<OriginChoice> type(){return TYPE;}
    }
    public record StarterStatus(int phase,int retryTicks,boolean earned) implements CustomPacketPayload {
        static final Type<StarterStatus> TYPE=MagicNetwork.type("starter_status");
        static final StreamCodec<FriendlyByteBuf,StarterStatus> CODEC=StreamCodec.of(
                (b,s)->b.writeVarInt(s.phase()).writeVarInt(s.retryTicks()).writeBoolean(s.earned()),
                b->new StarterStatus(b.readVarInt(),b.readVarInt(),b.readBoolean()));
        @Override public Type<StarterStatus> type(){return TYPE;}
    }
    static void physicalForm(ServerPlayer p,int ticks){
        PacketDistributor.sendToPlayer(p,new PhysicalForm(Math.clamp(ticks,0,600)));
    }
    public record PhysicalForm(int ticks) implements CustomPacketPayload {
        static final Type<PhysicalForm> TYPE=MagicNetwork.type("physical_form");
        static final StreamCodec<FriendlyByteBuf,PhysicalForm> CODEC=StreamCodec.of(
            (b,v)->b.writeVarInt(v.ticks()),b->new PhysicalForm(Math.clamp(b.readVarInt(),0,600)));
        @Override public Type<PhysicalForm> type(){return TYPE;}
    }
    public record ChargeLock(int ticks) implements CustomPacketPayload {
        static final Type<ChargeLock> TYPE = MagicNetwork.type("charge_lock");
        static final StreamCodec<FriendlyByteBuf, ChargeLock> CODEC = StreamCodec.of(
                (buf, status) -> buf.writeVarInt(status.ticks()), buf -> new ChargeLock(buf.readVarInt()));
        @Override public Type<ChargeLock> type() { return TYPE; }
    }

    public enum Sense { PESQUISA, SPIRITUAL, TRACE, PHYSICAL }

    public record Sensed(int[] entities, Sense channel) implements CustomPacketPayload {
        static final Type<Sensed> TYPE = MagicNetwork.type("sensed");
        static final StreamCodec<FriendlyByteBuf, Sensed> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeEnum(payload.channel).writeVarIntArray(payload.entities),
                buffer -> {
                    var channel = buffer.readEnum(Sense.class);
                    return new Sensed(buffer.readVarIntArray(channel == Sense.PESQUISA ? 65536 : 10), channel);
                });
        @Override public Type<Sensed> type() { return TYPE; }
    }

    public record StyleChoice(String id) implements CustomPacketPayload {
        static final Type<StyleChoice> TYPE=MagicNetwork.type("style_choice");
        static final StreamCodec<FriendlyByteBuf,StyleChoice> CODEC=StreamCodec.of(
            (b,p)->b.writeUtf(p.id,32),b->new StyleChoice(b.readUtf(32)));
        @Override public Type<StyleChoice> type(){return TYPE;}
    }
    public record StyleSelection(String id,int unarmed,int cursed,int ghoul,int sword) implements CustomPacketPayload {
        static final Type<StyleSelection> TYPE=MagicNetwork.type("style_selection");
        static final StreamCodec<FriendlyByteBuf,StyleSelection> CODEC=StreamCodec.of(
            (b,p)->b.writeUtf(p.id,32).writeVarInt(p.unarmed).writeVarInt(p.cursed).writeVarInt(p.ghoul).writeVarInt(p.sword),
             b->new StyleSelection(b.readUtf(32),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt()));
        @Override public Type<StyleSelection> type(){return TYPE;}
    }
    public record StyleStrike(int entityId,String id,int step,int ticks) implements CustomPacketPayload {
        static final Type<StyleStrike> TYPE=MagicNetwork.type("style_strike");
        static final StreamCodec<FriendlyByteBuf,StyleStrike> CODEC=StreamCodec.of(
            (b,p)->b.writeVarInt(p.entityId).writeUtf(p.id,32).writeVarInt(p.step).writeVarInt(p.ticks),
            b->new StyleStrike(b.readVarInt(),b.readUtf(32),b.readVarInt(),b.readVarInt()));
        @Override public Type<StyleStrike> type(){return TYPE;}
    }

    public record NativeComboState(int groundHits,int airHits) implements CustomPacketPayload {
        static final Type<NativeComboState> TYPE=MagicNetwork.type("native_combo_state");
        static final StreamCodec<FriendlyByteBuf,NativeComboState> CODEC=StreamCodec.of(
            (b,p)->b.writeVarInt(p.groundHits).writeVarInt(p.airHits),
            b->new NativeComboState(b.readVarInt(),b.readVarInt()));
        @Override public Type<NativeComboState> type(){return TYPE;}
    }

    public record CombatReaction(int entityId,int kind,int ticks) implements CustomPacketPayload {
        static final Type<CombatReaction> TYPE=MagicNetwork.type("combat_reaction");
        static final StreamCodec<FriendlyByteBuf,CombatReaction> CODEC=StreamCodec.of(
            (b,p)->b.writeVarInt(p.entityId).writeVarInt(p.kind).writeVarInt(p.ticks),
            b->new CombatReaction(b.readVarInt(),b.readVarInt(),b.readVarInt()));
        @Override public Type<CombatReaction> type(){return TYPE;}
    }
    public enum DefenseAction { DODGE, GUARD, RELEASE, SELECT }
    public record DefenseInput(DefenseAction action,int value,int controls) implements CustomPacketPayload {
        static final Type<DefenseInput> TYPE=MagicNetwork.type("defense_input");
        static final StreamCodec<FriendlyByteBuf,DefenseInput> CODEC=StreamCodec.of(
            (buf,input)->buf.writeEnum(input.action).writeVarInt(input.value).writeByte(input.controls),
            buf->new DefenseInput(buf.readEnum(DefenseAction.class),buf.readVarInt(),buf.readUnsignedByte()&63));
        @Override public Type<DefenseInput> type(){return TYPE;}
    }
    public record BalanceFormStatus(int spell,int stage,int mastery) implements CustomPacketPayload {
        static final Type<BalanceFormStatus> TYPE=MagicNetwork.type("balance_form_status");
        static final StreamCodec<FriendlyByteBuf,BalanceFormStatus> CODEC=StreamCodec.of(
            (b,p)->b.writeVarInt(p.spell).writeVarInt(p.stage).writeVarInt(p.mastery),
            b->new BalanceFormStatus(b.readVarInt(),b.readVarInt(),b.readVarInt()));
        @Override public Type<BalanceFormStatus> type(){return TYPE;}
    }
    public record GumStatus(int entityId,int unlocked,int gear,int training) implements CustomPacketPayload {
        static final Type<GumStatus> TYPE=MagicNetwork.type("gum_status");
        static final StreamCodec<FriendlyByteBuf,GumStatus> CODEC=StreamCodec.of(
            (b,p)->b.writeVarInt(p.entityId).writeVarInt(p.unlocked).writeVarInt(p.gear).writeVarInt(p.training),
            b->new GumStatus(b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readVarInt()));
        @Override public Type<GumStatus> type(){return TYPE;}
    }
    public record DodgeMotion(int entityId,int spell,float worldX,float worldZ,int ticks) implements CustomPacketPayload {
        static final Type<DodgeMotion> TYPE=MagicNetwork.type("dodge_motion");
        static final StreamCodec<FriendlyByteBuf,DodgeMotion> CODEC=StreamCodec.of(
            (b,p)->b.writeVarInt(p.entityId).writeVarInt(p.spell).writeFloat(p.worldX).writeFloat(p.worldZ).writeVarInt(p.ticks),
            b->new DodgeMotion(b.readVarInt(),b.readVarInt(),b.readFloat(),b.readFloat(),b.readVarInt()));
        @Override public Type<DodgeMotion> type(){return TYPE;}
    }
    public record GuardState(int entityId,int ticks) implements CustomPacketPayload {
        static final Type<GuardState> TYPE=MagicNetwork.type("guard_state");
        static final StreamCodec<FriendlyByteBuf,GuardState> CODEC=StreamCodec.of(
            (buf,state)->buf.writeVarInt(state.entityId).writeVarInt(state.ticks),
            buf->new GuardState(buf.readVarInt(),buf.readVarInt()));
        @Override public Type<GuardState> type(){return TYPE;}
    }
    public record DodgeSelection(int spell,boolean alternate) implements CustomPacketPayload {
        static final Type<DodgeSelection> TYPE=MagicNetwork.type("dodge_selection");
        static final StreamCodec<FriendlyByteBuf,DodgeSelection> CODEC=StreamCodec.of(
            (buf,choice)->buf.writeVarInt(choice.spell).writeBoolean(choice.alternate),
            buf->new DodgeSelection(buf.readVarInt(),buf.readBoolean()));
        @Override public Type<DodgeSelection> type(){return TYPE;}
    }
    public record CombatInput(Control control) implements CustomPacketPayload {
        static final Type<CombatInput> TYPE = MagicNetwork.type("combat_input");
        static final StreamCodec<FriendlyByteBuf, CombatInput> CODEC = StreamCodec.of(
                (buffer, input) -> buffer.writeEnum(input.control),
                buffer -> new CombatInput(buffer.readEnum(Control.class)));

        @Override public Type<CombatInput> type() { return TYPE; }
    }

    public record LockedTarget(int entityId) implements CustomPacketPayload {
        static final Type<LockedTarget> TYPE = MagicNetwork.type("locked_target");
        static final StreamCodec<FriendlyByteBuf, LockedTarget> CODEC = StreamCodec.of(
                (buffer, target) -> buffer.writeVarInt(target.entityId),
                buffer -> new LockedTarget(buffer.readVarInt()));

        @Override public Type<LockedTarget> type() { return TYPE; }
    }

    public enum TendrilMotion { NONE, STRIKE, JUMP, SWIPE, SLAM, BARRAGE, POUNCE, MANIFEST, PILLAR, PIERCER, GRAB, BLADE_SHOT, INSTABILITY, CLAW_COMBO, REFINED_WHIP, REFINE_MORPH, REFINE_CONVERGE }

    public record Tendrils(int entityId, int ticksLeft, boolean guarding, TendrilMotion motion, int limb,
                           float reach, boolean evolved, boolean alternate, boolean striding, boolean climbing,
                           boolean water, KaguneForm shape, int stage, int sanity, int age,int resource)
            implements CustomPacketPayload {
        public Tendrils {
            stage = Math.clamp(stage, 1, 8);
            sanity = Math.clamp(sanity, 0, KaguneForm.MAX_SANITY);
            age = Math.max(0, age);
            resource=Math.clamp(resource,0,shape.refined()?KaguneMastery.REFINEMENT_MAX:shape.dragon()?KaguneMastery.NODE_MAX:0);
        }
        public Tendrils(int entityId,int ticksLeft,boolean guarding,TendrilMotion motion,int limb,float reach,boolean evolved,boolean alternate,boolean striding,boolean climbing,boolean water,KaguneForm shape,int stage,int sanity,int age){this(entityId,ticksLeft,guarding,motion,limb,reach,evolved,alternate,striding,climbing,water,shape,stage,sanity,age,0);}
        public int anatomy() { return shape.legacyAnatomy(stage); }
        public int mentalDrain() { return KaguneForm.MAX_SANITY - sanity; }
        static final Type<Tendrils> TYPE = MagicNetwork.type("tendrils");
        static final StreamCodec<FriendlyByteBuf, Tendrils> CODEC = StreamCodec.of(
                (buffer, state) -> buffer.writeVarInt(state.entityId).writeVarInt(state.ticksLeft)
                        .writeBoolean(state.guarding).writeEnum(state.motion).writeVarInt(state.limb).writeFloat(state.reach)
                        .writeBoolean(state.evolved).writeBoolean(state.alternate).writeBoolean(state.striding).writeBoolean(state.climbing)
                        .writeBoolean(state.water).writeEnum(state.shape).writeByte(state.stage).writeByte(state.sanity).writeVarInt(state.age).writeByte(state.resource),
                buffer -> new Tendrils(buffer.readVarInt(), buffer.readVarInt(),
                        buffer.readBoolean(), buffer.readEnum(TendrilMotion.class), buffer.readVarInt(), buffer.readFloat(),
                        buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean(),
                        buffer.readEnum(KaguneForm.class), buffer.readUnsignedByte(), buffer.readUnsignedByte(), buffer.readVarInt(),buffer.readUnsignedByte()));

        @Override public Type<Tendrils> type() { return TYPE; }
    }

    public enum Effect { FLASH, BLOOD_BEAM, STEAM, LASH, MUGETSU, SPIRIT_ORB, MUGETSU_CHARGE, HOLLOW_SLASH, HOLLOW_AURA, BLACK_WHIP,
        SONIDO, BALA, CERO, GRAN_CERO, HOLLOW_SLASH_LEFT, HOLLOW_ENTRY, CERO_DOBLE, CERO_CHARGE, GRAN_CHARGE,
        KI_BEAM, KI_DISK, KI_BLAST, KI_FLARE, KI_AURA, KI_CHARGE, CAJA_BIND, HOLLOW_WARD, DECAY_GRIP,
        BLOOD_ENTRY, SPIRIT_IMPACT, CENTIPEDE_SLAM, CENTIPEDE_ENTRY, DISK_CHARGE, SAIYAN_AURA,
        BLUE_ORB, BLUE_END, DANKU_WALL, DRAGON_CHARGE, DRAGON_STRIKE, FIST_PULSE, WATER_CAGE, SWAP_DECOY,
        SAIYAN_CHARGE, DIVERGENT_HIT, ZOLTRAAK_BOLT, ICE_LANCE, ICE_PIN, HAINAWA_ROPE, HAMON_SPARK,
        REVERSAL_WAVE, BLACK_FLASH_BURST, SPECIAL_CHARGE, SPECIAL_BEAM, PETAL_CHARGE, PETAL_WARNING, PETAL_SWEEP,
        HOLLOW_PURPLE_IMPACT, HOLLOW_PURPLE_CHARGE, HAMON_PUNCH, BRINGER_LIGHT, BADGE_PARRY, CRESCENT_FANG,
        FULLBRING_ARMOR, CROSS_CHARGE, CROSS_FANG, FINAL_EXPLOSION_CHARGE, FINAL_EXPLOSION_WAVE,
        WORLD_STOP, WORLD_RESUME, LEGACY_REMOVED_VISUAL, REBIRTH_RITUAL, REBIRTH_RISE, REBIRTH_AURA, BLACK_HORIZON, SWEEP_BEAM, AFTERSTEP_MARK, AFTERSTEP_END, BORROWED_SECONDS, VASTO_SHOCK, VASTO_CERO, BOSS_WARNING, BOSS_NOVA,
        QUINCY_BOW, QUINCY_ARROW, QUINCY_RAIN, REISHI_STEP, QUINCY_BLUT, VOLLSTANDIG_WINGS, QUINCY_MARK,
        CHIDORI_CHARGE, CHIDORI_THRUST, STORM_TARGET, KIRIN_DESCENT, RAIGO_ORB, RAIGO_FALL, RAIGO_WAVE,
        RITUAL_FLASH, GUIDING_ORB, GUIDING_ORB_END, QUINCY_ASCENSION, QUINCY_RISE, BLUT_VEINS,
        CURSED_SLASH, CURSE_TAKEOVER, CURSE_WARNING, VAMPIRE_AWAKEN, VAMPIRE_DRAIN, VAMPIRE_ICE,
        VAMPIRE_BAT, VAMPIRE_BAT_END, LEGENDARY_RISE, INSTINCT_RISE, ASCENDED_BREAK, LEGENDARY_AURA,
        INSTINCT_AURA, INSTINCT_DODGE, INSTINCT_STEP, TOUCH_BLAST, SHADOW_HIDE, SHADOW_SHOW, CLEAVE_CONTACT, DISMANTLE_IMPACT,
        REPLAY_SHOT, REPLAY_PULSE, FLAME_SLASH, FLAME_CONE, ELEMENTAL_ORB, ELEMENTAL_BURST, ELEMENTAL_AURA,
        GRAVITY_HALO, GRAVITY_TETHER, SUSANOO, DIVERGENT_HANDS, TIDAL_WALL, TIME_FIELD, BLOOD_ARC, CAST_INLAY,
        GRAVITY_DEBRIS, EARTH_BURST, FLAME_TRAIL, FUGA_CHARGE, FUGA_ARROW, FUGA_IMPACT, SUSANOO_SLAM, RIFT_SPIKE, PHASE_SWIRL, PETAL_CYCLONE, SHADOW_SINK, WIND_GUST, WIND_FUNNEL, WIND_BARRIER, WIND_STEP, WIND_FISTS, WIND_FISTS_END, WIND_HEAD, MEGA_WIND_CHARGE, CRIMSON_ORB, CRIMSON_RESTRAINT, TRANSMISSION_ECHO, FIREBALL_SHELL, FIRE_BODY, INFERNAL_SHIELD, INFERNAL_BODY, NOVA_RING, BLACK_BURN, FIRE_PALM_RING, BLACK_FLAME_FIELD, FIRE_CRESCENT, FIRE_AVATAR_RISE, WIND_PRESSURE_SPHERE, JET_STREAM_CURRENT, JET_STREAM_END, WIND_UPDRAFT, WATER_DRAW, STEAM_CLOUD, STEAM_PRESSURE, OCEANIC_PATH, TIDE_TRANSITION, TIDE_BODY, OCEAN_COLLAPSE_WATER, OCEAN_COLLAPSE_VAPOR, METAL_SWORD, LIGHTNING_FLIGHT, THUNDER_BODY, LIGHTNING_HANDS, THUNDER_RISE, LIGHTNING_CLOAK_TRAIL, CRIMSON_BLOOM_FIELD, CENTIPEDE_NEST_RIBS, CLOSED_DOMAIN, INFINITY_INTERCEPT, PURPLE_FLIGHT, CURSED_SWAP, REVERSE_HEAL, DOMAIN_GATHER, ZANPAKUTO_AWAKENING, ZANPAKUTO_MEDITATION, GETSUGA_ARC, BANKAI_RELEASE, RANSOTENGAI_THREADS, BANKAI_GOLD_SHOT, BANKAI_DRAGON, BANKAI_GOLD_IMPACT, BANKAI_ICE_FIELD, BANKAI_CRIMSON_BEAM, GETSUGA_WAVE, GRAVITY_SOVEREIGN_FIELD, PROJECTILE_CONTACT, CLASH_LINK, CLASH_CORE, GATE_PORTAL, DRAGON_WISH, DRAGON_SUMMON, SUPER_PLANET, DIVINE_CHARGE, HAKAI_IMPACT, GOD_SPLIT, BLACK_KI_BEAM, ROSE_AURA, DIVINE_SCYTHE, DIVINE_RIFT_FIELD, STYLE_CURSED_CONTACT, STYLE_GHOUL_CONTACT, STYLE_UNARMED_CONTACT, STYLE_SWORD_CONTACT, COMBAT_LAUNCH, COMBAT_PURSUIT, COMBAT_SLAM, DODGE_KAGUNE, DODGE_CURSED_AURA, GUM_LIMB, HEIAN_STATE, HEIAN_RISE, HEIAN_AURA, HEIAN_SLASH, HEIAN_CLEAVE, HEIAN_FURNACE_CHARGE, HEIAN_FURNACE_SHOT, HEIAN_FURNACE_IMPACT, TRANSMUTATION_CIRCLE, BLOOD_RESONANCE, FULLBRING_SUMMON, FULLBRING_BLADE_PROJECTILE, FULLBRING_GUARD, FULLBRING_MANIFEST, FULLBRING_BLADE_EDGE, FULLBRING_GOLD, FULLBRING_KICK, FULLBRING_STEP, FULLBRING_CROSS_FLIGHT, FULLBRING_CROSS_CHARGE, FULLBRING_IMPACT, FULLBRING_GOLD_CHARGE, VASTO_CERO_CHARGE, CELESTIAL_FORGE_RING, CELESTIAL_GLACIER_CORRIDOR, CELESTIAL_ROOT_BLOOM, CELESTIAL_RELAY_CROSS, CELESTIAL_ASTRAL_SPOKE, FROST_NOVA, FROST_WARD, GLACIAL_SURGE, WHITEOUT, HR_PRESSURE, HR_STEP, HR_BRACE, HR_SHOCKWAVE, SPATIAL_FOLD, SPATIAL_ANCHOR, SPATIAL_SHEAR, SPATIAL_GATE, HR_RISING, HR_CANNON, HR_COUNTER, HR_FLASH, HR_METEOR_DIVE, HR_METEOR_IMPACT, HR_WALL, HR_RUPTURE, HR_LIMIT, HR_ABSOLUTE_RISE, HR_ABSOLUTE_STEP, SPEEDSTER_ARC, KAGUNE_MANIFEST, KAGUNE_GROUND, HOLLOW_PRESSURE, HOLLOW_MELEE, HOLLOW_PRIMAL_AIM }

    public record PlanetClick() implements CustomPacketPayload {
        static final Type<PlanetClick> TYPE=MagicNetwork.type("super_ball_click");
        static final StreamCodec<FriendlyByteBuf,PlanetClick> CODEC=StreamCodec.of((b,v)->{},b->new PlanetClick());
        @Override public Type<PlanetClick> type(){return TYPE;}
    }
    public record WishMenu(String nonce,int dragon,int left,int mask,boolean test,int[] techniques) implements CustomPacketPayload {
        static final Type<WishMenu> TYPE=MagicNetwork.type("dragon_wish_menu");
        static final StreamCodec<FriendlyByteBuf,WishMenu> CODEC=StreamCodec.of((b,m)->{b.writeUtf(m.nonce,64);b.writeVarInt(m.dragon);b.writeVarInt(m.left);b.writeVarInt(m.mask);b.writeBoolean(m.test);b.writeVarIntArray(m.techniques);},b->new WishMenu(b.readUtf(64),b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readBoolean(),b.readVarIntArray(512)));
        @Override public Type<WishMenu> type(){return TYPE;}
    }
    public record WishChoice(String nonce,int wish,int technique) implements CustomPacketPayload {
        static final Type<WishChoice> TYPE=MagicNetwork.type("dragon_wish_choice");
        static final StreamCodec<FriendlyByteBuf,WishChoice> CODEC=StreamCodec.of((b,m)->{b.writeUtf(m.nonce,64);b.writeVarInt(m.wish);b.writeVarInt(m.technique);},b->new WishChoice(b.readUtf(64),b.readVarInt(),b.readVarInt()));
        @Override public Type<WishChoice> type(){return TYPE;}
    }

    public record ReplayVisual(Visual visual) implements CustomPacketPayload {
        static final Type<ReplayVisual> TYPE = MagicNetwork.type("replay_visual");
        static final StreamCodec<FriendlyByteBuf, ReplayVisual> CODEC =
                StreamCodec.of((buffer, frame) -> Visual.CODEC.encode(buffer, frame.visual),
                        buffer -> new ReplayVisual(Visual.CODEC.decode(buffer)));
        @Override public Type<ReplayVisual> type() { return TYPE; }
    }

    public record VampireStatus(int blood) implements CustomPacketPayload {
        static final Type<VampireStatus> TYPE = MagicNetwork.type("vampire_status");
        static final StreamCodec<FriendlyByteBuf, VampireStatus> CODEC =
                StreamCodec.of((buffer, status) -> buffer.writeByte(status.blood), buffer -> new VampireStatus(buffer.readByte()));
        @Override public Type<VampireStatus> type() { return TYPE; }
    }

    /** Cosmetic provenance supplied by the actual emitting cast, never inferred from radius or entity ID. Append only. */
    public enum VisualOrigin { NONE, KAMEHAMEHA, KAMEHAMEHA_QUICK, DESTRUCTO_DISC, DESTRUCTO_DISC_QUICK, CERO, CERO_DOBLE, SPIRIT_CHARGE, SPIRIT_FLIGHT, TORNADO, TRI_TORNADO, MEGA_TORNADO, COLLAPSE_AFTERMATH, AIR_WALK, WIND_STEP, AIR_FIST_CONTACT, AIR_BARRIER_CONTACT, ATMOSPHERIC_COLLAPSE, COLLAPSE_ECHO, TEMPEST_SECONDARY, SOUNDWAVE_DISRUPTION, JET_STREAM_TRAIL, SPATIAL_FOLD, RIFT_GATE_ARRIVAL, RIFT_GATE_OPEN, STEAM_SPLIT, PRESSURE_RELEASE, OCEAN_GATHER, OCEAN_COMPRESS, OCEAN_RELEASE, OCEAN_AFTERMATH, OCEAN_CLOUD, OCEAN_VAPOR_CLOUD, STEAM_SPLIT_OPPOSITE, STEAM_SPLIT_CROSS_A, STEAM_SPLIT_CROSS_B, TIDAL_WAVE_ORDINARY, TIDAL_WAVE_LIQUID, TIDAL_WAVE_VAPOR, WATERLUNG_TRAIL, OCEAN_PATH_DRAW, OCEAN_PATH_LIQUID, OCEAN_PATH_VAPOR, WATER_PILLAR_SECONDARY, WATER_PILLAR_CLOUD, FIREBALL_BLACK_CHARGE, FIREBALL_IMPACT, ROCK_THROW_IMPACT, LAVA_THROW_IMPACT, EARTH_CARVE_OPEN, LAVA_CARVE_OPEN, EARTH_PRISON_OPEN, LAVA_PRISON_OPEN, LAVA_FLOOR_OPEN, VOLCANIC_FLOOR_OPEN, LAVA_THROW_CHARGE, LAVA_THROW_TRAVEL, NOVA_CHARGE, NOVA_FLIGHT, NOVA_IMPACT, NOVA_RING, HR_ABSOLUTE, SPEED_BARRAGE_COATING, SPEED_BARRAGE_CONTACT, SPEED_DODGE_TRAIL, SPEED_THROW_FLIGHT, SPEED_VORTEX_CURRENT, SPEED_FLASH_AURA, SPEED_TORNADO_CIRCUIT, SPEED_TORNADO_FUNNEL, SPEED_MASS_CIRCUIT, SPEED_MASS_RETURN, SPEED_MASS_CONTACT, SPEED_GOD_AURA, SPEED_GOD_TRAIL, BALA_INCOMPLETE, BALA_REBIRTH, GRAN_INCOMPLETE, GRAN_REBIRTH, DOBLE_INCOMPLETE, DOBLE_REBIRTH, POINT_BLANK_INCOMPLETE, POINT_BLANK_REBIRTH, HIERRO_PLATE_ORDINARY, HIERRO_PLATE_INCOMPLETE, HIERRO_PLATE_REBIRTH, GARGANTA_OPEN, GARGANTA_STABLE, GARGANTA_CLOSE, BALA_STORM, CERO_OSCURAS, GRAN_SUPREME, DOBLE_SUPREME, POINT_BLANK_SUPREME, HIERRO_PLATE_SUPREME, CAJA_SUPREME, RUPTURE_OPEN, RUPTURE_STABLE, RUPTURE_CLOSE, HORN_CERO;
        public boolean hierroPlate(){return this==HIERRO_PLATE_ORDINARY||this==HIERRO_PLATE_INCOMPLETE||this==HIERRO_PLATE_REBIRTH||this==HIERRO_PLATE_SUPREME;}
        public boolean rupture(){return this==RUPTURE_OPEN||this==RUPTURE_STABLE||this==RUPTURE_CLOSE;}
        public boolean garganta(){return this==GARGANTA_OPEN||this==GARGANTA_STABLE||this==GARGANTA_CLOSE||rupture();}
        public boolean transformedPointBlank(){return this==POINT_BLANK_INCOMPLETE||this==POINT_BLANK_REBIRTH||this==POINT_BLANK_SUPREME;}
        public boolean transformedDoble(){return this==DOBLE_INCOMPLETE||this==DOBLE_REBIRTH||this==DOBLE_SUPREME;}
        public double dobleChargeScale(){return this==DOBLE_SUPREME?1.65:this==DOBLE_REBIRTH?1.45:this==DOBLE_INCOMPLETE?1.20:1;}
        public boolean transformedGran(){return this==GRAN_INCOMPLETE||this==GRAN_REBIRTH||this==GRAN_SUPREME;}
        public double granChargeScale(){return this==GRAN_SUPREME?1.8:this==GRAN_REBIRTH?1.55:this==GRAN_INCOMPLETE?1.25:1;}
        public static float sanitizeProgress(float value){return Float.isFinite(value)&&value>=0&&value<=1?value:-1;}
    }
    public record Visual(Effect effect, Vec3 start, Vec3 end, int source, float scale, VisualOrigin origin, float studioProgress) implements CustomPacketPayload {
        public Visual{
            java.util.Objects.requireNonNull(origin);
            studioProgress=VisualOrigin.sanitizeProgress(studioProgress);
        }
        public Visual(Effect effect, Vec3 start, Vec3 end, int source,float scale){
            this(effect,start,end,source,scale,VisualOrigin.NONE,-1);
        }
        public Visual(Effect effect, Vec3 start, Vec3 end, int source) {
            this(effect, start, end, source, 0);
        }
        public Visual withStudioOrigin(VisualOrigin tag,float progress){
            return new Visual(effect,start,end,source,scale,tag,progress);
        }
        static final Type<Visual> TYPE = MagicNetwork.type("visual");
        static final StreamCodec<FriendlyByteBuf, Visual> CODEC = StreamCodec.of((buffer, visual) -> {
            buffer.writeEnum(visual.effect);
            Vec3.STREAM_CODEC.encode(buffer, visual.start);
            Vec3.STREAM_CODEC.encode(buffer, visual.end);
            buffer.writeVarInt(visual.source);
            buffer.writeFloat(visual.scale);
            buffer.writeEnum(visual.origin);
            buffer.writeFloat(visual.studioProgress);
        }, buffer -> new Visual(buffer.readEnum(Effect.class), Vec3.STREAM_CODEC.decode(buffer), Vec3.STREAM_CODEC.decode(buffer), buffer.readVarInt(), buffer.readFloat(),buffer.readEnum(VisualOrigin.class),buffer.readFloat()));

        @Override public Type<Visual> type() { return TYPE; }
    }
}

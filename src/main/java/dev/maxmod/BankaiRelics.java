package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** One validated registry, with player-owned mastery and cooldowns independent of item copies. */
public final class BankaiRelics {
    public enum Kind implements net.minecraft.util.StringRepresentable {
        SENBONZAKURA("senbonzakura", "Senbonzakura Kageyoshi", "cherry_blossom_estate", 300, 0xf59bd2, Spell.HEILIG_BOGEN, 1, 0, 720),
        ZABIMARU("zabimaru", "Hihiō Zabimaru", "serpent_shrine", 400, 0xc83755, Spell.BLUT_ARTERIE, 3, 900, 2400),
        RAIKOBEN("raikoben", "Jakuhō Raikōben", "silent_pavilion", 350, 0xffcf64, Spell.HEILIG_BOGEN, 3, 0, 2400),
        HYORINMARU("hyorinmaru", "Daiguren Hyōrinmaru", "frozen_citadel", 500, 0x9deaff, Spell.RANSOTENGAI, 4, 1200, 3600);
        public final String id, label, structure;
        public final int health, color, requiredRank, duration, cooldown;
        public final Spell prerequisite;
        Kind(String id, String label, String structure, int health, int color, Spell prerequisite, int requiredRank, int duration, int cooldown) {
            this.id=id; this.label=label; this.structure=structure; this.health=health; this.color=color;
            this.prerequisite=prerequisite; this.requiredRank=requiredRank; this.duration=duration; this.cooldown=cooldown;
        }
        @Override public String getSerializedName() { return id; }
        public boolean sustained() { return duration > 0; }
        public String itemId() { return id + "_medallion"; }
        public String captainId() { return id + "_captain"; }
        int[] thresholds() { return this == RAIKOBEN ? new int[]{0,5,15,30,60} : new int[]{0,15,50,120,250}; }
    }
    private static final Map<ServerPlayer, Active> ACTIVE = new WeakHashMap<>();
    private static final Map<ServerPlayer, Shot> SHOTS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Pending> PENDING = new WeakHashMap<>();
    private static final Map<ServerPlayer, SerpentAttack> SERPENT = new WeakHashMap<>();
    private record SerpentAttack(ServerLevel level, boolean sweep, int rank, long began, int duration,
                                 Vec3 origin, Vec3 target, Vec3 facing, double radius,
                                 java.util.Set<Integer> hit, boolean credited) {}
    private static final Map<ServerPlayer, Long> SENBON_ACTIVE = new WeakHashMap<>();
    private static final net.minecraft.resources.Identifier SPEED = MaxMod.id("stolen_bankai_speed");
    private static final net.minecraft.resources.Identifier CHARGE_SPEED = MaxMod.id("stolen_bankai_charge_speed");
    private record Flight(boolean mayFly, boolean flying, float speed) {}
    private record Active(Kind kind, ServerLevel level, long ends, int rank, Flight flight) {}
    private record Pending(Kind kind, ServerLevel level, long due, int rank, Vec3 start, Vec3 end) {}
    private record Shot(Kind kind, ServerLevel level, int rank, Vec3 at, Vec3 direction, double remaining, CombatInteractions.Budget contact) {}
    private BankaiRelics() {}
    private static CompoundTag data(ServerPlayer player) { return ExtrasData.get(player); }
    private static long now(ServerPlayer player) { return player.level().getServer().overworld().getGameTime(); }
    static ItemStack item(Kind kind) { return new ItemStack(MaxMod.BANKAI_MEDALLIONS.get(kind).get()); }
    private static Kind held(ServerPlayer player) {
        return player.getMainHandItem().getItem() instanceof BankaiMedallionItem medallion ? medallion.kind() : null;
    }
    static int rank(ServerPlayer player, Kind kind) {
        int count = kind == Kind.SENBONZAKURA ? Spellbook.masteryCredits(player, Spell.SENBONZAKURA_KAGEYOSHI)
                : data(player).getIntOr("bankai_mastery_"+kind.id,0);
        if (kind == Kind.SENBONZAKURA) return Spell.SENBONZAKURA_KAGEYOSHI.disciplineMasteryRank(count);
        int rank=1; for(int threshold:kind.thresholds()) if (count>=threshold) rank++; return Math.min(5,rank-1);
    }
    private static void credit(ServerPlayer player, Kind kind) {
        if(DimensionalGates.simulated(player))return;
        if (player.isCreative() || player.isSpectator() || TrainingDummy.practicing(player)) return;
        if (kind == Kind.SENBONZAKURA) { Spellbook.practice(player,Spell.SENBONZAKURA_KAGEYOSHI); return; }
        var data=data(player); String key="bankai_mastery_"+kind.id;
        int value=data.getIntOr(key,0); int maximum=kind.thresholds()[4];
        if (value>=maximum) return;
        int before=rank(player,kind);
        data.putInt(key,Math.min(maximum,value+EquipmentEnchantments.mastery(player,key,1)));
        if(rank(player,kind)>before) tell(player,kind.label+" reached M"+rank(player,kind)+".");
    }
    static boolean practicingSenbon(ServerPlayer player) {
        return SENBON_ACTIVE.getOrDefault(player,0L)>now(player);
    }
    private static boolean ready(ServerPlayer player, Kind kind, String ability) {
        return Spellbook.noCooldowns(player) || data(player).getLongOr("bankai_ready_"+kind.id+ability,0)<=now(player);
    }
    private static void recover(ServerPlayer player, Kind kind, String ability, int ticks) {
        data(player).putLong("bankai_ready_"+kind.id+ability,now(player)+ticks);
    }
    private static void tell(ServerPlayer player,String text) { player.sendSystemMessage(Component.literal(text),true); }
    static boolean capture(ServerPlayer player, BankaiCaptain target, InteractionHand hand) {
        if (!player.getItemInHand(hand).is(MaxMod.EMPTY_MEDALLION.get())) return false;
        Kind kind=target.kind();
        if (hand != InteractionHand.MAIN_HAND || player.isSpectator() || !player.isAlive() || !target.isAlive()
                || target.depleted() || player.distanceToSqr(target)>36 || !player.hasLineOfSight(target)
                || TemporalMagic.locked(player) || Fullbring.sealed(player) || CurtainVeils.noMagic(player)
                || target.getHealth()>=target.getMaxHealth()*.5f) {
            tell(player,"Capture requires an undepleted living captain below half health, within reach."); return true;
        }
        if (!Spellbook.knows(player,Spell.HEILIG_BOGEN) || QuincyMagic.rank(player,kind.prerequisite)<kind.requiredRank) {
            tell(player,"Requires Heilig Bogen and "+kind.prerequisite.nameText().getString()+" M"+kind.requiredRank+"."); return true;
        }
        // The held medallion is a non-stackable item: commit its replacement before depleting the NPC.
        player.setItemInHand(hand,item(kind));
        target.deplete();
        data(player).putBoolean("bankai_captured_"+kind.id,true);
        Vec3 center=target.getBoundingBox().getCenter();
        MagicNetwork.effect(player,MagicNetwork.Effect.QUINCY_MARK,player.getEyePosition(),center,.9f);
        MagicNetwork.effect(player,MagicNetwork.Effect.BANKAI_RELEASE,center,center.add(0,2,0),kind.color);
        tell(player,"Captured "+kind.label+". The captain is permanently spiritually depleted.");
        return true;
    }
    private static boolean compatible(ServerPlayer player) {
        return !HeavenlyRestriction.active(player)&&player.isAlive() && !player.isSpectator() && !player.isSleeping() && !player.isPassenger()
                && !Fullbring.sealed(player) && !TemporalMagic.locked(player) && !CurtainVeils.noMagic(player)
                && !ClosedDomains.locked(player) && !ClosedDomains.forming(player) && !GravityMagic.infinity(player)
                && !HollowMagic.active(player) && !HollowRebirth.active(player) && !HollowRebirth.entering(player)
                && !Dangai.active(player) && !Dangai.transforming(player) && !SoulReaperShikai.bankai(player)
                && !SaiyanMagic.active(player) && !AscendedMagic.active(player,Spell.ULTRA_INSTINCT) && !AscendedMagic.active(player,Spell.LEGENDARY_SUPER_SAIYAN)
                && !DisciplineAwakening.active(player,Spell.JET_STREAM) && !DisciplineAwakening.active(player,Spell.PRIMORDIAL_TIDE) && !AscendedMagic.entering(player) && !VampireMagic.bat(player)
                && !BloodMagic.active(player) && !Fullbring.active(player) && FireProgression.form(player)==null;
    }
    static void setMastery(ServerPlayer player,Kind kind,int rank) {
        clear(player);
        if(kind==Kind.SENBONZAKURA) Spellbook.setSenbonRelicMastery(player,rank);
        else data(player).putInt("bankai_mastery_"+kind.id,kind.thresholds()[rank-1]);
    }
    static void resetCooldowns(ServerPlayer player) {
        clear(player);
        resetRecoveryOnly(player);
    }
    static void resetRecoveryOnly(ServerPlayer player){
        for(Kind kind:Kind.values()) for(String key:new String[]{"","_strike","_sweep","_beam","_blade","_ryusenka","_dragon","_pillars"})
            data(player).remove("bankai_ready_"+kind.id+key);
    }
    static void clear(ServerPlayer player) { end(player); SHOTS.remove(player); if(SENBON_ACTIVE.remove(player)!=null) form(player,Kind.SENBONZAKURA,0); }
    static boolean busy(ServerPlayer player) { return PENDING.containsKey(player) || SERPENT.containsKey(player); }
    static boolean active(ServerPlayer player) { return ACTIVE.containsKey(player); }
    static void use(ServerPlayer player,Kind kind) {
        if (held(player)!=kind || !compatible(player)) return;
        Active active=ACTIVE.get(player);
        if (active!=null) {
            if (active.kind()!=kind) { end(player); return; }
            if (!player.isShiftKeyDown()) { end(player); return; }
            if (PENDING.containsKey(player) || SERPENT.containsKey(player)) return;
            special(player,active); return;
        }
        if (PENDING.containsKey(player) || SHOTS.containsKey(player) || !MagicCasting.relicAvailable(player) || !ready(player,kind,"")) {
            tell(player,"Bankai is recovering or another cast is active."); return;
        }
        int rank=rank(player,kind);
        if (kind == Kind.SENBONZAKURA) {
            recover(player,kind,"",Spellbook.cooldown(player,Spell.SENBONZAKURA_KAGEYOSHI));
            SENBON_ACTIVE.put(player,now(player)+100);
            form(player,kind,100);
            AnimeMagic.release(player,Spell.SENBONZAKURA_KAGEYOSHI,false);
            MagicCasting.playPose(player,Spell.SENBONZAKURA_KAGEYOSHI,MagicNetwork.CastPhase.RELEASE);
        } else if (kind == Kind.RAIKOBEN) {
            int cooldown=new int[]{120,115,110,100,90}[rank-1]*20;
            recover(player,kind,"",cooldown);
            Vec3 start=player.getEyePosition(), end=AdvancedMagic.traceAttack(player,start,start.add(TargetLock.aim(player,start).scale(AccessoryRolls.range(player,64))));
            int windup=AccessoryRolls.castTime(player,60);
            PENDING.put(player,new Pending(kind,player.level(),player.level().getGameTime()+windup,rank,start,end));
            modifier(player,CHARGE_SPEED,-.85);
            motion(player,3,windup,end,0);
        } else {
            EyeMagic.endForm(player);
            recover(player,kind,"",BindingVow.formRecovery(player,kind.cooldown));
            int duration=Math.round(kind.duration*(1+.15f*(rank-1)));
            duration=AccessoryRolls.extend(player,AccessoryRolls.Stat.TRANSFORMATION_DURATION,duration);
            Flight flight=null;
            if (kind==Kind.HYORINMARU) {
                KiMagic.endFlight(player);
                var abilities=player.getAbilities(); flight=new Flight(abilities.mayfly,abilities.flying,abilities.getFlyingSpeed());
                data(player).putBoolean("bankai_flight_recovery",true);
                data(player).putBoolean("bankai_old_mayfly",flight.mayFly());
                data(player).putBoolean("bankai_old_flying",flight.flying());
                data(player).putFloat("bankai_old_flyspeed",flight.speed());
                abilities.mayfly=true; abilities.setFlyingSpeed(rank>=2?.0625f:.05f); player.onUpdateAbilities();
            }
            ACTIVE.put(player,new Active(kind,player.level(),player.level().getGameTime()+duration,rank,flight));
            modifier(player,SPEED,kind==Kind.ZABIMARU?-.10:.20);
            form(player,kind,duration);
            AbilityTitles.show(player,kind.label);
            MagicNetwork.effect(player,MagicNetwork.Effect.BANKAI_RELEASE,player.position(),player.position().add(0,2,0),kind.color);
        }
        tell(player,kind.label+" · M"+rank);
    }
    static void swing(ServerPlayer player) {
        Active active=ACTIVE.get(player);
        if (active==null || held(player)!=active.kind() || !compatible(player) || PENDING.containsKey(player) || SERPENT.containsKey(player)) return;
        boolean shift=player.isShiftKeyDown(); Kind kind=active.kind(); int rank=active.rank();
        if (kind==Kind.ZABIMARU) {
            if (!ready(player,kind,shift?"_sweep":"_strike")) return;
            recover(player,kind,shift?"_sweep":"_strike",shift?80:24);
            Vec3 start=player.getEyePosition().add(0,-.25,0);
            Vec3 facing=Vec3.directionFromRotation(0,player.getYRot());
            double reach=AccessoryRolls.range(player,rank>=4?20:rank>=2?16:14);
            double radius=AccessoryRolls.radius(player,8);
            Vec3 end=AdvancedMagic.traceAttack(player,start,start.add(TargetLock.aim(player,start).scale(reach)));
            int duration=shift?28:22;
            SERPENT.put(player,new SerpentAttack(player.level(),shift,rank,player.level().getGameTime(),duration,
                    start,end,facing,radius,new java.util.HashSet<>(),false));
            motion(player,shift?1:0,duration,shift?start.add(facing.scale(radius)):end,shift?(rank==5?360:180):0);
        } else {
            if (shift && rank<3) { tell(player,"Ryūsenka requires M3."); return; }
            String key=shift?"_ryusenka":"_blade";
            if(!ready(player,kind,key)) return;
            recover(player,kind,key,shift?160:12);
            Vec3 start=player.getEyePosition(), end=AdvancedMagic.traceAttack(player,start,start.add(TargetLock.aim(player,start).scale(shift?6:3.5)));
            float power=shift?36+rank*3:(float)(player.getAttributeValue(Attributes.ATTACK_DAMAGE)*1.5+12+rank*2);
            CombatClashes.submit(player,null,CombatInteractions.Delivery.MELEE,CombatInteractions.Material.ICE,start,end,shift?1:.45,power,!shift,()->{
                if(ACTIVE.get(player)!=active||held(player)!=kind||!compatible(player))return;
                Vec3 stop=AdvancedMagic.traceAttack(player,start,end);
                boolean landed=line(player,start,stop,shift?1:.45,power,shift?40:60);
                MagicNetwork.effect(player,shift?MagicNetwork.Effect.BANKAI_ICE_FIELD:MagicNetwork.Effect.ICE_LANCE,
                    shift?stop:start,shift?stop.add(0,2,0):stop,shift?2.8f:1.4f);
                motion(player,4,12,stop,shift?1:0);if(landed)credit(player,kind);
            });
        }
    }
    private static void special(ServerPlayer player,Active active) {
        Kind kind=active.kind(); int rank=active.rank();
        Vec3 start=player.getEyePosition();
        if (kind==Kind.ZABIMARU) {
            if(rank<3) { tell(player,"Hikotsu Taihō requires M3."); return; }
            if(!ready(player,kind,"_beam")) return;
            recover(player,kind,"_beam",300);
            Vec3 dir=TargetLock.aim(player,start);
            Vec3 head=AdvancedMagic.traceAttack(player,start,start.add(dir.scale(4)).add(0,.9,0));
            Vec3 end=AdvancedMagic.traceAttack(player,head,head.add(dir.scale(AccessoryRolls.range(player,28))));
            int windup=AccessoryRolls.castTime(player,30);
            PENDING.put(player,new Pending(kind,player.level(),player.level().getGameTime()+windup,rank,head,end));
            motion(player,2,windup+18,head,windup);
        } else {
            boolean pillars=data(player).getBooleanOr("bankai_pillar_mode",false)&&rank>=5;
            if(!pillars && SHOTS.containsKey(player)) return;
            String key=pillars?"_pillars":"_dragon";
            if(!ready(player,kind,key)) return;
            recover(player,kind,key,pillars?600:240);
            double range=AccessoryRolls.range(player,32);
            Vec3 end=AdvancedMagic.traceAttack(player,start,start.add(TargetLock.aim(player,start).scale(range)));
            if(!pillars) { launch(player,kind,rank,start,TargetLock.aim(player,start),range); return; }
            // Stop at the first valid entity, not beyond the selected target.
            var hit=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(player.level(),player,start,end,
                    new AABB(start,end).inflate(2),e->e instanceof LivingEntity living&&AdvancedMagic.canHit(player,living),.6f);
            if(hit!=null) end=hit.getLocation();
            double radius=AccessoryRolls.radius(player,pillars?8:rank>=4?7.5:5);
            if(area(player,end,radius,pillars?65:42,pillars?100:60,null)) credit(player,kind);
            MagicNetwork.effect(player,MagicNetwork.Effect.ICE_LANCE,start,end,pillars?2.5f:rank>=4?1.5f:1f);
            MagicNetwork.effect(player,MagicNetwork.Effect.BANKAI_ICE_FIELD,end,end.add(0,3,0),(float)radius);
        }
    }
    static void alternate(ServerPlayer player) {
        Active active=ACTIVE.get(player);
        if(active==null||active.kind()!=Kind.HYORINMARU||held(player)!=active.kind()||!compatible(player)||active.rank()<5) return;
        boolean next=!data(player).getBooleanOr("bankai_pillar_mode",false);
        data(player).putBoolean("bankai_pillar_mode",next);
        tell(player,next?"Sennen Hyōrō selected":"Ice Dragon selected");
    }
    private static boolean damage(ServerPlayer player,LivingEntity target,float strength,Vec3 origin,int freeze) {
        if(!AdvancedMagic.canHit(player,target)||!player.hasLineOfSight(target)||ExpansionMagic.shielded(player.level(),player,origin,target)) return false;
        float amount=strength*AccessoryRolls.techniqueDamageMultiplier(player);
        if(target instanceof ServerPlayer) amount=Math.min(amount,16);
        boolean landed=target.hurtServer(player.level(),AdvancedMagic.damage(player.level(),HuecoMagic.CERO_DAMAGE,player,origin),amount);
        if(landed&&freeze>0) {
            // High-health bosses and players receive ordinary slowing rather than a movement lock.
            boolean ordinary=target instanceof Enemy && target.getMaxHealth()<100;
            AccessoryEffects.protectedEffect(target,new MobEffectInstance(MobEffects.SLOWNESS,freeze,ordinary&&freeze!=60?8:1),player);
        }
        return landed&&target instanceof Enemy;
    }
    private static boolean line(ServerPlayer player,Vec3 start,Vec3 end,double width,float amount,int freeze) {
        boolean landed=false;
        for(LivingEntity target:player.level().getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(width),e->AdvancedMagic.canHit(player,e))) {
            var box=target.getBoundingBox().inflate(width);
            if(box.contains(start)||box.clip(start,end).isPresent()) landed|=damage(player,target,amount,start,freeze);
        }
        return landed;
    }
    private static boolean area(ServerPlayer player,Vec3 center,double radius,float amount,int freeze,Vec3 facing) {
        boolean landed=false;
        for(LivingEntity target:player.level().getEntitiesOfClass(LivingEntity.class,new AABB(center,center).inflate(radius),e->AdvancedMagic.canHit(player,e))) {
            Vec3 delta=target.getBoundingBox().getCenter().subtract(center);
            if(delta.lengthSqr()>radius*radius||facing!=null&&delta.multiply(1,0,1).dot(facing.multiply(1,0,1))<0) continue;
            if(AdvancedMagic.traceAttack(player,center,target.getBoundingBox().getCenter()).distanceToSqr(target.getBoundingBox().getCenter())>.2) continue;
            landed|=damage(player,target,amount,center,freeze);
        }
        return landed;
    }
    private static void launch(ServerPlayer player,Kind kind,int rank,Vec3 at,Vec3 direction,double range) {
        if(direction.lengthSqr()<.0001) return;
        SHOTS.put(player,new Shot(kind,player.level(),rank,at,direction.normalize(),range,
                CombatInteractions.relicBudget(player, shotDamage(kind, rank), rank)));
    }
    private static float shotDamage(Kind kind, int rank) {
        return kind == Kind.RAIKOBEN ? new int[]{80,85,90,100,120}[rank-1] : 42+rank*3;
    }

    private static double shotSpeed(ServerPlayer player, Shot shot) {
        return Math.min(shot.remaining(), (shot.kind() == Kind.RAIKOBEN ? 2.0 : 1.4)
                * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.PROJECTILE_SPEED));
    }

    static void collectContacts(ServerLevel level, java.util.List<CombatInteractions.Contact> contacts) {
        for (ServerPlayer player : level.players()) {
            Shot shot = SHOTS.get(player);
            if (shot == null || shot.level() != level || !compatible(player) || shot.remaining() <= 0) continue;
            boolean gold = shot.kind() == Kind.RAIKOBEN;
            float radius = gold ? .65f : .9f;
            Vec3 velocity = shot.direction().scale(shotSpeed(player, shot));
            CombatInteractions.register(contacts, shot, shot.contact(), player,
                    gold ? CombatInteractions.GOLD_RELIC : CombatInteractions.ICE_RELIC, shot.at(), velocity, radius,
                    () -> CombatInteractions.travelLimit(player, shot.at(), velocity, radius, 1.2,
                            entity -> entity instanceof LivingEntity living && AdvancedMagic.canHit(player, living)));
        }
    }

    static void consumeContacts(ServerLevel level, java.util.Set<Object> consumed) {
        for (ServerPlayer player : level.players()) {
            Shot shot = SHOTS.get(player);
            if (shot != null && shot.level() == level && consumed.contains(shot)) SHOTS.remove(player);
        }
    }

    static void tickShots(ServerLevel level) {
        for (ServerPlayer player : level.players()) tickShot(player);
    }

    private static void tickShot(ServerPlayer player) {
        Shot shot=SHOTS.get(player); if(shot==null)return;
        if(shot.contact()!=null&&shot.contact().cancelled){SHOTS.remove(player);return;}
        if(shot.contact()!=null&&shot.contact().held)return;
        if(shot.level()!=player.level()||!compatible(player)){SHOTS.remove(player);return;}
        boolean gold=shot.kind()==Kind.RAIKOBEN;
        double speed=shotSpeed(player,shot);
        Vec3 start=shot.at(),desired=start.add(shot.direction().scale(speed));
        Vec3 end=AdvancedMagic.traceAttack(player,start,desired);
        boolean stop=end.distanceToSqr(desired)>.0001;
        var hit=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(player.level(),player,start,end,
                new AABB(start,end).inflate(1.2),e->e instanceof LivingEntity living&&AdvancedMagic.canHit(player,living),gold?.65f:.9f);
        if(hit!=null){end=hit.getLocation();stop=true;}
        int rank=shot.rank();
        MagicNetwork.effect(player,gold?MagicNetwork.Effect.BANKAI_GOLD_SHOT:MagicNetwork.Effect.BANKAI_DRAGON,start,end,gold?1f:rank>=4?1.5f:1f);
        if(stop||shot.remaining()<=speed){
            SHOTS.remove(player);
            Vec3 center=hit==null&&stop?end.subtract(shot.direction().scale(.12)):end;
            double radius=AccessoryRolls.radius(player,gold?new int[]{8,8,10,10,12}[rank-1]:rank>=4?7.5:5);
            float amount=shotDamage(shot.kind(),rank);
            if(area(player,center,radius,amount,gold?0:60,null))credit(player,shot.kind());
            MagicNetwork.effect(player,gold?MagicNetwork.Effect.BANKAI_GOLD_IMPACT:MagicNetwork.Effect.BANKAI_ICE_FIELD,center,center.add(0,3,0),(float)radius);
        }else SHOTS.put(player,new Shot(shot.kind(),shot.level(),rank,end,shot.direction(),shot.remaining()-speed,shot.contact()));
    }
    static void dimensionTransfer(ServerPlayer player) {
        if(SENBON_ACTIVE.remove(player)!=null)form(player,Kind.SENBONZAKURA,0);
        transfer(player);
    }

    static void transfer(ServerPlayer player) {
        Active old = ACTIVE.get(player);
        if (old != null && old.level() != player.level()) {
            cancelPending(player);
            if (SERPENT.remove(player) != null) motion(player,-1,0,Vec3.ZERO,0);
            long remaining = old.ends() - old.level().getGameTime();
            // Space owns its own flight grant; do not nest a relic flight grant there.
            if (remaining <= 0 || held(player) != old.kind() || !compatible(player)
                    || (old.flight() != null && (player.level().dimension() == SpacePlanets.LEVEL
                        || old.level().dimension() == SpacePlanets.LEVEL))) {
                if(old.flight()!=null && player.level().dimension()==SpacePlanets.LEVEL){
                    Flight flight=old.flight();
                    SpacePlanets.correctReturnFlight(player,flight.mayFly(),flight.flying(),flight.speed());
                }
                end(player);
            }
            else {
                ACTIVE.put(player, new Active(old.kind(), player.level(),
                        player.level().getGameTime() + remaining, old.rank(), old.flight()));
                form(player, old.kind(), (int)remaining);
            }
        }
        Pending pending = PENDING.get(player);
        if (pending != null && pending.level() != player.level()) cancelPending(player);
        Shot shot = SHOTS.get(player);
        if (shot != null && shot.level() != player.level()) SHOTS.remove(player);
        // Senbonzakura's lanes are world-bound even though its recovery uses the global clock.
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        tickSerpent(player);
        long tick=player.level().getGameTime();
        Active active=ACTIVE.get(player);
        if(active!=null) {
            if(active.level()!=player.level()||held(player)!=active.kind()||tick>=active.ends()||!compatible(player)) end(player);
            else if(tick%5==0) form(player,active.kind(),(int)(active.ends()-tick));
        }
        Long senbonEnd=SENBON_ACTIVE.get(player);
        if(senbonEnd!=null){
            long remaining=senbonEnd-now(player);
            if(remaining<=0||!player.isAlive()||player.isSpectator()){
                SENBON_ACTIVE.remove(player);form(player,Kind.SENBONZAKURA,0);
            }else if(tick%5==0) form(player,Kind.SENBONZAKURA,(int)remaining);
        }
        Pending pending=PENDING.get(player);
        if(pending==null) return;
        if(pending.level()!=player.level()||held(player)!=pending.kind()||!compatible(player)||pending.kind().sustained()&&!ACTIVE.containsKey(player)) {
            cancelPending(player); return;
        }
        if(tick<pending.due()) { if(!ChargeAnchor.hold(player,pending))cancelPending(player); return; }
        PENDING.remove(player); removeModifier(player,CHARGE_SPEED);
        Vec3 eye=player.getEyePosition();
        if(pending.kind()==Kind.RAIKOBEN) {
            Vec3 direction=pending.end().subtract(pending.start()).normalize();
            Vec3 start=eye;
            motion(player,5,12,pending.end(),0);
            AbilityTitles.show(player,pending.kind().label);
            launch(player,pending.kind(),pending.rank(),start,direction,AccessoryRolls.range(player,64));
            MagicNetwork.effect(player,MagicNetwork.Effect.BANKAI_GOLD_IMPACT,start,start.add(0,1,0),2.4f);
        } else {
            Vec3 start=AdvancedMagic.traceAttack(player,eye,pending.start());
            double radius=AccessoryRolls.radius(player,pending.rank()==5?1.5:1);
            float power=48+pending.rank()*4;
            var releasedForm=ACTIVE.get(player);
            CombatClashes.submit(player,null,CombatInteractions.Delivery.BEAM,CombatInteractions.Material.SPIRIT,start,pending.end(),radius,
                    (float)CombatInteractions.relicBudget(player,power,pending.rank()).remaining,true,()->{
                if(releasedForm==null||ACTIVE.get(player)!=releasedForm||held(player)!=pending.kind()||!compatible(player))return;
                Vec3 end=AdvancedMagic.traceAttack(player,start,pending.end());
                if(line(player,start,end,radius,power,0))credit(player,pending.kind());
                MagicNetwork.effect(player,MagicNetwork.Effect.BANKAI_CRIMSON_BEAM,start,end,pending.rank()==5?1.5f:1f);
            });
        }
    }
    private static void tickSerpent(ServerPlayer player) {
        SerpentAttack a=SERPENT.get(player); if(a==null)return;
        if(a.level()!=player.level()||!ACTIVE.containsKey(player)||player.level().getGameTime()>=ACTIVE.get(player).ends()||held(player)!=Kind.ZABIMARU||!compatible(player)) {
            SERPENT.remove(player); motion(player,-1,0,Vec3.ZERO,0); return;
        }
        int age=(int)(player.level().getGameTime()-a.began());
        if(age>=a.duration()){SERPENT.remove(player);return;}
        boolean landed=false;
        if(!a.sweep()&&age==8){
            Vec3 start=player.getEyePosition().add(0,-.25,0);
            Vec3 end=AdvancedMagic.traceAttack(player,start,a.target());
            landed=line(player,start,end,AccessoryRolls.radius(player,1.25),24+a.rank()*3,0);
            MagicNetwork.effect(player,MagicNetwork.Effect.BANKAI_CRIMSON_BEAM,end,end.add(0,1.2,0),.35f);
        } else if(a.sweep()&&age>=4&&age<=22){
            double arc=a.rank()==5?Math.TAU:Math.PI;
            double angle=-arc/2+arc*(age-4)/18d;
            Vec3 front=a.facing(); Vec3 side=front.cross(new Vec3(0,1,0));
            Vec3 direction=front.scale(Math.cos(angle)).add(side.scale(Math.sin(angle)));
            Vec3 center=player.position().add(0,.9,0);
            for(LivingEntity target:player.level().getEntitiesOfClass(LivingEntity.class,new AABB(center,center).inflate(a.radius()),e->AdvancedMagic.canHit(player,e))){
                Vec3 delta=target.getBoundingBox().getCenter().subtract(center);
                if(delta.lengthSqr()>a.radius()*a.radius()||a.hit().contains(target.getId()))continue;
                Vec3 flat=delta.multiply(1,0,1).normalize();
                if(flat.lengthSqr()>.001&&flat.dot(direction)<Math.cos(arc/18+.22))continue;
                if(AdvancedMagic.traceAttack(player,center,target.getBoundingBox().getCenter()).distanceToSqr(target.getBoundingBox().getCenter())>.2)continue;
                a.hit().add(target.getId()); landed|=damage(player,target,20+a.rank()*3,center,0);
            }
        }
        if(landed&&!a.credited()){
            credit(player,Kind.ZABIMARU);
            SERPENT.put(player,new SerpentAttack(a.level(),a.sweep(),a.rank(),a.began(),a.duration(),a.origin(),a.target(),a.facing(),a.radius(),a.hit(),true));
        }
    }
    private static void motion(ServerPlayer player,int mode,int ticks,Vec3 target,float parameter){
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,new Motion(player.getId(),mode,ticks,target,parameter));
    }
    public record Motion(int entity,int mode,int ticks,Vec3 target,float parameter) implements CustomPacketPayload {
        static final Type<Motion> TYPE=new Type<>(MaxMod.id("bankai_relic_motion"));
        static final StreamCodec<RegistryFriendlyByteBuf,Motion> CODEC=StreamCodec.of((b,v)->{
            b.writeVarInt(v.entity);b.writeVarInt(v.mode);b.writeVarInt(v.ticks);
            b.writeDouble(v.target.x);b.writeDouble(v.target.y);b.writeDouble(v.target.z);b.writeFloat(v.parameter);
        },b->new Motion(b.readVarInt(),b.readVarInt(),b.readVarInt(),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),b.readFloat()));
        @Override public Type<Motion> type(){return TYPE;}
    }
    private static void modifier(ServerPlayer player,net.minecraft.resources.Identifier id,double value) {
        var attr=player.getAttribute(Attributes.MOVEMENT_SPEED);
        if(attr!=null) attr.addOrUpdateTransientModifier(new AttributeModifier(id,value,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    private static void removeModifier(ServerPlayer player,net.minecraft.resources.Identifier id) {
        var attr=player.getAttribute(Attributes.MOVEMENT_SPEED); if(attr!=null) attr.removeModifier(id);
    }
    private static void cancelPending(ServerPlayer player) {
        if(PENDING.remove(player)!=null) motion(player,-1,0,Vec3.ZERO,0);
        removeModifier(player,CHARGE_SPEED);
    }
    static void end(ServerPlayer player) {
        Active active=ACTIVE.remove(player); cancelPending(player);
        if(SERPENT.remove(player)!=null) motion(player,-1,0,Vec3.ZERO,0);
        if(active==null) return;
        motion(player,-1,0,Vec3.ZERO,0);
        removeModifier(player,SPEED);
        if(active.flight()!=null) {
            Flight flight=active.flight(); var abilities=player.getAbilities();
            abilities.mayfly=flight.mayFly()||player.isCreative()||player.isSpectator();
            abilities.flying=abilities.mayfly&&flight.flying(); abilities.setFlyingSpeed(flight.speed()); player.onUpdateAbilities();
            player.fallDistance=0;
            data(player).remove("bankai_flight_recovery");
        }
        form(player,active.kind(),0);
    }
    static void defend(LivingIncomingDamageEvent event) {
        if(event.getEntity() instanceof ServerPlayer player) {
            Active active=ACTIVE.get(player);
            if(active!=null&&active.kind()==Kind.HYORINMARU&&compatible(player)) event.setAmount(event.getAmount()*.85f);
        }
    }
    static void melee(AttackEntityEvent event) {
        if(!event.isCanceled()&&event.getEntity() instanceof ServerPlayer player&&ACTIVE.containsKey(player)&&held(player)!=null){
            event.setCanceled(true);
            if(CombatControls.valid(player)&&!CombatControls.guarding(player)&&!MeleeTechniques.busy(player))swing(player);
        }
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if(event.getEntity() instanceof ServerPlayer player) clear(player);
    }
    static void recoverLogin(ServerPlayer player) {
        if(!data(player).getBooleanOr("bankai_flight_recovery",false)) return;
        data(player).remove("bankai_flight_recovery"); var abilities=player.getAbilities();
        abilities.mayfly=data(player).getBooleanOr("bankai_old_mayfly",false)||player.isCreative()||player.isSpectator(); abilities.flying=abilities.mayfly&&(data(player).getBooleanOr("bankai_old_flying",false)||player.isSpectator());
        abilities.setFlyingSpeed(data(player).getFloatOr("bankai_old_flyspeed",.05f)); player.onUpdateAbilities();
    }
    private static void form(ServerPlayer player,Kind kind,int ticks) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player,new Form(player.getId(),kind.ordinal(),ticks,kind==Kind.HYORINMARU&&ticks>0&&player.getAbilities().flying));
    }
    public record Form(int entity,int kind,int ticks,boolean flying) implements CustomPacketPayload {
        public Form(int entity,int kind,int ticks){this(entity,kind,ticks,false);}
        static final Type<Form> TYPE=new Type<>(MaxMod.id("bankai_relic_form"));
        static final StreamCodec<RegistryFriendlyByteBuf,Form> CODEC=StreamCodec.of((b,v)->b.writeVarInt(v.entity).writeVarInt(v.kind).writeVarInt(v.ticks).writeBoolean(v.flying),
                b->new Form(b.readVarInt(),b.readVarInt(),b.readVarInt(),b.readBoolean()));
        @Override public Type<Form> type(){return TYPE;}
    }
    static void register(PayloadRegistrar registrar) {
        registrar.playToClient(Motion.TYPE,Motion.CODEC,(motion,context)->{
            if(FMLEnvironment.getDist().isClient()) dev.maxmod.client.BankaiRelicLayer.receive(motion);
        });
        registrar.playToClient(Form.TYPE,Form.CODEC,(form,context)->{
            if(FMLEnvironment.getDist().isClient()) dev.maxmod.client.BankaiRelicLayer.receive(form);
        });
    }
}

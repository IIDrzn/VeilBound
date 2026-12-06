package dev.maxmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class TrialAltar extends BlockEntity {
    static final String OWNER = "MaxModTrialAltar";
    private static final String STORM_GUARDIAN = "VeilBoundStormGuardian";
    private static final String STORM_EXPOSED = "VeilBoundStormExposed";
    private static final Map<ServerPlayer, Preparation> PENDING_TECHNIQUE = new WeakHashMap<>();
    private record Preparation(ServerLevel level, BlockPos altar, TrialSite site) {}

    static boolean trialMob(LivingEntity entity) {
        return entity.getPersistentData().contains(OWNER);
    }
    private final Map<UUID, BlockPos> wave = new LinkedHashMap<>();
    private final Set<UUID> party = new HashSet<>();
    private final Set<UUID> contributors = new HashSet<>();
    private final Set<UUID> earned = new HashSet<>();
    private final Set<UUID> prepared = new HashSet<>();
    private final Map<UUID, Vec3> waterStarts = new HashMap<>();
    private static final String ANGEL_ATTEMPT = "MaxModAngelAttempt";
    private long angelDay = -1;
    private long emptySince = -1;
    private long fireRetryAt, tempestRetryAt;
    private final Map<UUID, Integer> tempestNodes = new HashMap<>();
    private int missingChecks;
    private boolean openingWave;
    private int quincyStage;
    private int gravityWave;
    private long gravityNextAt,gravityRetryAt;
    private final Set<UUID> quincyOffensiveEarned = new HashSet<>();
    private final Set<UUID> quincyAscensionEarned = new HashSet<>();
    private long quincyRetryAt;

    TrialAltar(BlockPos pos, BlockState state) {
        super(MaxMod.TRIAL_ALTAR_ENTITY.get(), pos, state);
    }

    void use(ServerPlayer player) {
        if (!(level instanceof ServerLevel server) || !inside(player)) return;
        TrialSite site = site();
        if (site == TrialSite.REISHI_CHAPEL) {
            UUID id = player.getUUID();
            int stage = QuincyTemple.stage(player);
            if (stage == 0) {
                message(player, "replay_clear");
                return;
            }
            Component unavailable = QuincyTemple.requirement(player, stage);
            if (unavailable != null) {
                player.sendSystemMessage(unavailable, true);
                return;
            }
            boolean claimed = switch (stage) {
                case 1 -> earned.remove(id);
                case 2 -> quincyOffensiveEarned.remove(id);
                default -> quincyAscensionEarned.remove(id);
            };
            if (claimed) {
                Spellbook.claimTrial(player, site);
                QuincyTemple.reward(player, stage);
                setChanged();
                return;
            }
            if (!wave.isEmpty() && quincyStage != stage) {
                player.sendSystemMessage(Component.literal("A different Quincy trial is already underway here."), true);
                return;
            }
            if (wave.isEmpty()) {
                long retry = quincyRetryAt - server.getGameTime();
                if (retry > 0) {
                    player.sendSystemMessage(Component.translatable("message.maxmod.trial.quincy_retry", (retry + 19) / 20), true);
                    return;
                }
                quincyStage = stage;
            }
        }
        if (site == TrialSite.CENTIPEDE_NEST && !Spellbook.knows(player, Spell.CENTIPEDE)
                && !Spellbook.knows(player, Spell.BLOOD_TENDRILS)) {
            message(player, "blood_required");
            return;
        }
        Component missing = trialRequirement(player, site);
        if (missing != null) {
            player.sendSystemMessage(missing, true);
            return;
        }
        if (site != TrialSite.REISHI_CHAPEL && earned.remove(player.getUUID())) {
            boolean clearedBefore = Spellbook.hasClaimedTrial(player, site);
            Spellbook.claimTrial(player, site);
            var accessory = switch (site) {
                case WINDSHORN_SPIRE, TEMPEST_TEMPLE -> MaxMod.GALE_BRACER;
                case FRIEZA_FLAGSHIP -> MaxMod.DRAGON_EARRING;
                case ANGEL_SANCTUM -> MaxMod.HALO;
                case LAS_NOCHES -> MaxMod.SOVEREIGN_HORN;
                case BRIAR_ARCHIVE -> MaxMod.MONOCLE;
                case CENTIPEDE_NEST -> MaxMod.BLOOD_CHOKER;
                case FIRE_GODS_ALTAR -> MaxMod.CINDER_EMBLEM;
                case ADJUCHAS_GROUNDS -> MaxMod.ONI_BEADS;
                case LEGENDARY_CRATER -> MaxMod.DIVINE_EARRINGS;
                case STERNRITTER_SANCTUM -> MaxMod.MONARCH_CREST;
                case ELDER_SANCTUARY -> MaxMod.SPIRIT_GOURD;
                default -> null;
            };
            if (accessory != null) {
                var rewardStack = new ItemStack(accessory.get());
                AccessoryRolls.ensureRoll(player, rewardStack);
                MatrixStorage.reward(player,rewardStack);
            }
            if (site == TrialSite.STERNRITTER_SANCTUM) {
                Spellbook.sync(player);
                message(player, "replay_clear");
                setChanged();
                return;
            }
            if (site == TrialSite.TEMPEST_TEMPLE) {
                Spellbook.sync(player);
                player.sendSystemMessage(Component.literal("Tempest Sovereign unlocked."), true);
                setChanged();
                return;
            }
            if (site == TrialSite.FIRE_GODS_ALTAR) {
                if (!clearedBefore) {
                    ElementalMagic.attune(player);
                    MatrixStorage.reward(player,new ItemStack(MaxMod.BLACK_FLAME_TOTEM.get()));
                    message(player, "black_flame_unlocked");
                } else message(player, "replay_clear");
                Spellbook.sync(player);
                setChanged();
                return;
            }
            if (site == TrialSite.LEGENDARY_CRATER) {
                if (!clearedBefore) {
                    MatrixStorage.reward(player,new ItemStack(MaxMod.HOLLOW_DROPS.get(site.hollow).get()));
                    message(player, "legendary_gem");
                } else message(player, "replay_clear");
                Spellbook.sync(player);
                setChanged();
                return;
            }
            boolean learned = false;
            for (Spell reward : site.rewards()) {
                if (Spellbook.hasClaimedTrialReward(player, site, reward, clearedBefore && site != TrialSite.STERNRITTER_SANCTUM)) continue;
                if (site == TrialSite.THUNDER_SUMMIT) {
                    Component locked = DisciplineProgression.missing(player, reward);
                    if (locked != null) {
                        player.sendSystemMessage(locked, true);
                        continue;
                    }
                    // The advanced reward is earned on a later clear.
                    if (learned) break;
                }
                if (!Spellbook.learn(player, reward)) continue;
                Spellbook.recordTrialReward(player, site, reward);
                learned = true;
                player.sendSystemMessage(Component.translatable("message.maxmod.trial.reward", reward.nameText()),
                        site.rewards().size() == 1);
            }
            if (!learned) message(player, "replay_clear");
            if (!learned) Spellbook.sync(player);
            if (learned) player.level().playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, .8f, 1.1f);
            setChanged();
            return;
        }
        if(site==TrialSite.GRAVITY_SHRINE){
            if(gravityNextAt>0){if(!join(player,site,0))return;player.sendSystemMessage(Component.literal("Gravity Shrine: next wave approaching."),true);return;}
            if(wave.isEmpty()&&server.getGameTime()<gravityRetryAt){player.sendSystemMessage(Component.literal("Gravity Shrine is recovering."),true);return;}
        }
        if (!player.isCreative() && !alreadyCompleted(player, site) && !prepare(player, site)) return;
        long day = Math.floorDiv(server.getOverworldClockTime(), 24000);
        if (!wave.isEmpty()) {
            if (!join(player, site, day)) return;
            message(player, "active", wave.size());
            return;
        }
        if (site == TrialSite.ANGEL_SANCTUM && (angelDay == day || angelAttempt(player, day))) {
            message(player, "angel_daily");
            return;
        }
        if (site == TrialSite.FIRE_GODS_ALTAR && server.getGameTime() < fireRetryAt) {
            player.sendSystemMessage(Component.translatable("message.maxmod.fire.avatar_retry",
                    (fireRetryAt - server.getGameTime() + 19) / 20), true);
            return;
        }
        if (site == TrialSite.TEMPEST_TEMPLE && (!server.isThundering() || server.getGameTime() < tempestRetryAt)) {
            player.sendSystemMessage(Component.literal("The Tempest Temple requires an active thunderstorm and a ready altar."), true);
            return;
        }
        if (server.getDifficulty() == Difficulty.PEACEFUL) {
            message(player, "peaceful");
            return;
        }

        if(site==TrialSite.GRAVITY_SHRINE)gravityWave=1;
        boolean opensWithGuards = site == TrialSite.LAS_NOCHES || site == TrialSite.FRIEZA_FLAGSHIP;
        if (!spawnWave(server, site, opensWithGuards, Spellbook.knows(player, Spell.KIRIN))) {
            message(player, "space");
            return;
        }
        openingWave = opensWithGuards;
        if (site == TrialSite.ANGEL_SANCTUM) angelDay = day;
        join(player, site, day);
        emptySince = -1;
        missingChecks = 0;
        light(server, false);
        setChanged();
        server.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, .8f, 1.15f);
        message(player, opensWithGuards ? "opening_wave" : "active", wave.size());
        if (site == TrialSite.THUNDER_SUMMIT) message(player, "storm_guardian");
    }

    private boolean spawnWave(ServerLevel server, TrialSite site, boolean guards, boolean advancedStorm) {
        if(site==TrialSite.GRAVITY_SHRINE)return spawnGravityWave(server);
        Direction forward = getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        Direction side = forward.getClockWise();
        List<BlockPos> spawn = List.of(worldPosition.relative(forward, 4).relative(side, 3),
                worldPosition.relative(forward, 4).relative(side.getOpposite(), 3), worldPosition.relative(forward, 7));
        if (guards) {
            spawn = spawn.subList(0, 2);
        } else if (site == TrialSite.TEMPEST_TEMPLE || site == TrialSite.FIRE_GODS_ALTAR
                || site == TrialSite.REISHI_CHAPEL && quincyStage == 3 || site.hollow != null
                && site.hollow != HollowMob.Kind.GILLIAN && site.hollow != HollowMob.Kind.WARDEN) {
            spawn = List.of(spawn.getLast());
        }
        List<Mob> spawned = new ArrayList<>(spawn.size());
        for (int index = 0; index < spawn.size(); index++) {
            BlockPos spot = spawn.get(index);
            Mob mob = site == TrialSite.REISHI_CHAPEL && quincyStage == 3
                    ? MaxMod.QUINCY_ASCENDANT.get().create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED)
                    : site == TrialSite.TEMPEST_TEMPLE
                    ? MaxMod.TEMPEST_AVATAR.get().create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED)
                    : site == TrialSite.FIRE_GODS_ALTAR
                    ? MaxMod.FLAME_AVATAR.get().create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED)
                    : site == TrialSite.THUNDER_SUMMIT && index == spawn.size() - 1
                    ? MaxMod.STORM_GUARDIAN.get().create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED)
                    : site == TrialSite.CENTIPEDE_NEST && index == spawn.size() - 1
                    ? MaxMod.CENTIPEDE_SPAWN.get().create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED)
                    : site.hollow == null ? site.mob.type.create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED)
                    : MaxMod.hollowType(!guards && index == spawn.size() - 1 ? site.hollow
                            : site.hollow.namek() ? HollowMob.Kind.SCOUT : HollowMob.Kind.MASKED).create(server, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if (mob == null || !server.hasChunkAt(spot)) {
                discard(spawned);
                return false;
            }
            move(mob, spot);
            if (!server.noCollision(mob, mob.getBoundingBox())) {
                discard(spawned);
                return false;
            }
            if (site == TrialSite.REISHI_CHAPEL) {
                if (!(mob instanceof QuincyAscendant)) QuincyTemple.prepare(mob, quincyStage, index);
            }
            else if (site == TrialSite.FIRE_GODS_ALTAR) FireAvatar.prepare(mob);
            else if (site != TrialSite.TEMPEST_TEMPLE && site.mob != null && !(mob instanceof StormGuardian)
                    && !(mob instanceof CentipedeSpawn))
                MagicMobs.enhance(mob, site.mob);
            if (site.mob == MagicMobs.Kind.RUNE && site != TrialSite.REISHI_CHAPEL)
                mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            if (site == TrialSite.STERNRITTER_SANCTUM || site == TrialSite.THUNDER_SUMMIT && index == spawn.size() - 1) {
                var health = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
                if (health != null) health.setBaseValue(site == TrialSite.STERNRITTER_SANCTUM ? 96 : 150);
                mob.setHealth(mob.getMaxHealth());
            }
            if (site == TrialSite.THUNDER_SUMMIT && index == spawn.size() - 1)
                mob.getPersistentData().putBoolean(STORM_GUARDIAN, true);
            mob.setPersistenceRequired();
            mob.getPersistentData().putLong(OWNER, worldPosition.asLong());
            if (!server.addFreshEntity(mob)) {
                mob.discard();
                discard(spawned);
                return false;
            }
            if (site == TrialSite.FIRE_GODS_ALTAR) FireAvatar.arrival(server, mob, Vec3.atCenterOf(worldPosition).add(0, .30, 0));
            spawned.add(mob);
            wave.put(mob.getUUID(), spot);
        }
        return true;
    }

    private boolean spawnGravityWave(ServerLevel server){
        int count=GravityShrine.count(gravityWave);
        List<Mob> spawned=new ArrayList<>();
        for(int i=0;i<count;i++){
            double angle=i*Math.TAU/count;
            BlockPos spot=worldPosition.offset((int)Math.round(Math.cos(angle)*8),0,(int)Math.round(Math.sin(angle)*8));
            var mob=MaxMod.GRAVITY_GUARDIAN.get().create(server,net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            if(mob==null||!server.hasChunkAt(spot)){discard(spawned);return false;}
            move(mob,spot);
            if(!server.noCollision(mob,mob.getBoundingBox())){discard(spawned);return false;}
            mob.setHealth(mob.getMaxHealth());
            mob.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.STONE_SWORD));
            mob.setPersistenceRequired();mob.getPersistentData().putLong(OWNER,worldPosition.asLong());
            if(!server.addFreshEntity(mob)){mob.discard();discard(spawned);return false;}
            spawned.add(mob);wave.put(mob.getUUID(),spot);
        }
        return true;
    }
    private boolean alreadyCompleted(ServerPlayer player, TrialSite site) {
        if (Spellbook.hasClaimedTrial(player, site)) return true;
        return switch (site) {
            case LANTERN_CRYPT, TIDEVAULT, WINDSHORN_SPIRE, STERNRITTER_SANCTUM -> false;
            default -> Spellbook.knows(player, site.reward);
        };
    }

    private boolean prepare(ServerPlayer player, TrialSite site) {
        if (prepared.contains(player.getUUID())) return true;
        switch (site) {
            case LANTERN_CRYPT -> {
                Direction front = getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
                BlockPos passage = worldPosition.relative(front.getOpposite(), 4);
                if (player.level().getBrightness(net.minecraft.world.level.LightLayer.BLOCK, passage) >= 11) {
                    finishPreparation(player);
                    return true;
                }
                message(player, "light_passage");
            }
            case TIDEVAULT -> {
                waterStarts.putIfAbsent(player.getUUID(), null);
                message(player, "cross_pool");
            }
            case TEMPEST_TEMPLE -> {
                PENDING_TECHNIQUE.put(player, new Preparation(player.level(), worldPosition, site));
                tempestHint(player);
            }
            case WINDSHORN_SPIRE, BRIAR_ARCHIVE -> {
                PENDING_TECHNIQUE.put(player, new Preparation(player.level(), worldPosition, site));
                message(player, site == TrialSite.WINDSHORN_SPIRE ? "launch_updraft" : "raise_wall");
            }
            default -> {
                Spell demonstration = site.demonstration();
                if (demonstration == null) return true;
                PENDING_TECHNIQUE.put(player, new Preparation(player.level(), worldPosition, site));
                message(player, "demonstrate", demonstration.nameText(),
                        TechniqueProgression.forSpell(demonstration).objective().label);
            }
        }
        return false;
    }

    private void finishPreparation(ServerPlayer player) {
        if (prepared.add(player.getUUID())) {
            setChanged();
            message(player, "prepared");
        }
    }

    static void technique(ServerPlayer player, TrialSite site) {
        if (player.isSpectator() || player.isCreative()) return;
        Preparation entry = PENDING_TECHNIQUE.get(player);
        if (entry == null || entry.site != site || entry.level != player.level() || !entry.level.hasChunkAt(entry.altar)
                || !(entry.level.getBlockEntity(entry.altar) instanceof TrialAltar altar) || altar.site() != site
                || !altar.inside(player)) return;
        PENDING_TECHNIQUE.remove(player);
        altar.finishPreparation(player);
    }

    private static final List<Spell> TEMPEST_SEQUENCE = List.of(Spell.AIR_WALK, Spell.AIR_GUST,
            Spell.UPDRAFT, Spell.AIR_BARRIER, Spell.AIR_VORTEX);

    private BlockPos tempestSeal(int step) {
        Direction front = getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
        Direction side = front.getClockWise();
        return switch (step) {
            case 0 -> worldPosition.relative(front.getOpposite(), 10).above(3);
            case 1 -> worldPosition.relative(side, 7).relative(front, 4);
            case 2 -> worldPosition.relative(side.getOpposite(), 7).relative(front, 4);
            case 3 -> worldPosition.relative(side, 6).relative(front, 8);
            default -> worldPosition.relative(side.getOpposite(), 6).relative(front, 8);
        };
    }

    private void tempestHint(ServerPlayer player) {
        int step = tempestNodes.getOrDefault(player.getUUID(), 0);
        BlockPos seal = tempestSeal(step);
        player.sendSystemMessage(Component.literal("Tempest seal at " + seal.toShortString() + " · Cast ")
                .append(TEMPEST_SEQUENCE.get(step).nameText()), true);
    }

    static boolean tempestUse(ServerPlayer player, Spell spell) {
        Preparation entry = PENDING_TECHNIQUE.get(player);
        if (entry == null || entry.site != TrialSite.TEMPEST_TEMPLE || player.level() != entry.level
                || !entry.level.hasChunkAt(entry.altar)
                || !(entry.level.getBlockEntity(entry.altar) instanceof TrialAltar altar)) return false;
        int step = altar.tempestNodes.getOrDefault(player.getUUID(), 0);
        if (spell != TEMPEST_SEQUENCE.get(step) || !player.blockPosition().closerThan(altar.tempestSeal(step), 3)) return false;
        if (step + 1 == TEMPEST_SEQUENCE.size()) {
            altar.tempestNodes.remove(player.getUUID());
            PENDING_TECHNIQUE.remove(player);
            altar.finishPreparation(player);
        } else {
            altar.tempestNodes.put(player.getUUID(), step + 1);
            altar.tempestHint(player);
        }
        return true;
    }

    static void qualifyingUse(ServerPlayer player, Spell spell) {
        Preparation entry = PENDING_TECHNIQUE.get(player);
        if (entry != null && entry.site.demonstration() == spell) technique(player, entry.site);
    }

    static void tick(Level level, BlockPos pos, BlockState state, TrialAltar altar) {
        if (!(level instanceof ServerLevel server)) return;
        long now = server.getGameTime();
        if(altar.site()==TrialSite.GRAVITY_SHRINE){
            for(ServerPlayer player:server.players())if(altar.inside(player))GravityShrine.seen(player,pos);
            if(altar.gravityWave>0&&now%10==0)MagicNetwork.effect(server,MagicNetwork.Effect.GRAVITY_HALO,
                    Vec3.atCenterOf(pos),Vec3.atCenterOf(pos).add(0,1,0),-1,-(3+altar.gravityWave));
            if(!altar.wave.isEmpty()){
                var participants=server.players().stream().filter(altar::inside).filter(player->altar.party.contains(player.getUUID())).toList();
                for(UUID id:altar.wave.keySet())if(server.getEntity(id) instanceof GravityGuardian guardian)guardian.fight(server,participants,now,altar.gravityWave);
            }
            if(altar.gravityNextAt>0&&now>=altar.gravityNextAt){
                boolean nearby=server.players().stream().anyMatch(p->altar.inside(p)&&altar.party.contains(p.getUUID()));
                if(!nearby){if(now-altar.gravityNextAt>=1200)altar.reset(server);return;}
                altar.gravityNextAt=0;altar.gravityWave++;
                if(!altar.spawnGravityWave(server))altar.reset(server);
                else for(ServerPlayer player:server.players())if(altar.inside(player)&&altar.party.contains(player.getUUID()))
                    player.sendSystemMessage(Component.literal("Gravity Shrine wave "+altar.gravityWave+" / 5"),true);
                altar.setChanged();
            }
        }
        if (!altar.wave.isEmpty() && altar.site() == TrialSite.REISHI_CHAPEL && altar.quincyStage == 3) {
            var participants = server.players().stream().filter(altar::inside)
                    .filter(player -> altar.party.contains(player.getUUID())).toList();
            for (UUID id : altar.wave.keySet())
                if (server.getEntity(id) instanceof QuincyAscendant boss) boss.fight(server, participants, now);
        }
        if (now % 10 != 0) return;
        if (!altar.waterStarts.isEmpty()) {
            for (var it = altar.waterStarts.entrySet().iterator(); it.hasNext();) {
                var entry = it.next();
                ServerPlayer player = server.getServer().getPlayerList().getPlayer(entry.getKey());
                if (player == null || !altar.inside(player)) {
                    it.remove();
                } else if (!player.isInWater()) {
                    entry.setValue(null);
                } else if (entry.getValue() == null) {
                    entry.setValue(player.position());
                } else if (entry.getValue().distanceToSqr(player.position()) >= 16) {
                    altar.finishPreparation(player);
                    it.remove();
                }
            }
        }
        if (altar.wave.isEmpty() || server.getGameTime() % 20 != 0) return;
        var nearby = server.players().stream().filter(altar::inside).filter(player -> altar.party.contains(player.getUUID())).toList();
        if (!nearby.isEmpty() && altar.site() == TrialSite.CENTIPEDE_NEST) {
            Vec3 center = Vec3.atBottomCenterOf(pos).add(0, .14, 0);
            MagicNetwork.effect(server, MagicNetwork.Effect.CENTIPEDE_NEST_RIBS,
                    center, center.add(0, 1, 0), -1, 1);
        }
        if (nearby.isEmpty()) {
            if (altar.emptySince < 0) altar.emptySince = now;
        } else {
            altar.emptySince = -1;
        }
        if (server.getDifficulty() == Difficulty.PEACEFUL || altar.emptySince >= 0 && now - altar.emptySince >= 1200) {
            altar.reset(server);
            return;
        }
        boolean missing = false;
        for (var entry : altar.wave.entrySet()) {
            if (server.getEntity(entry.getKey()) instanceof Mob mob) {
                if (!altar.inside(mob) || mob.getY() < pos.getY() - 3) move(mob, entry.getValue());
                if (mob.getTarget() == null || !altar.inside(mob.getTarget())) {
                    mob.setTarget(nearby.stream().min(java.util.Comparator.comparingDouble(mob::distanceToSqr)).orElse(null));
                }
                if (altar.site() == TrialSite.FIRE_GODS_ALTAR) FireAvatar.tick(server, mob, nearby, now);
                if (mob.getPersistentData().getBooleanOr(STORM_GUARDIAN, false))
                    StormGuardian.fight(server, mob, nearby, now);
                if (mob instanceof TempestAvatar avatar) avatar.fight(server, nearby, now);
                if (mob instanceof CentipedeSpawn spawn) spawn.fight(server, nearby, now);
                if (altar.site() == TrialSite.REISHI_CHAPEL && altar.quincyStage < 3)
                    QuincyTemple.tick(server, mob, nearby, now);
            } else if (server.hasChunkAt(entry.getValue()) && !nearby.isEmpty()) {
                missing = true;
            }
        }
        altar.missingChecks = missing ? altar.missingChecks + 1 : 0;
        if (altar.missingChecks >= 12) {
            altar.reset(server);
            nearby.forEach(player -> message(player, "reset"));
        }
    }

    static void protect(LivingIncomingDamageEvent event) {
        if (!event.getEntity().getPersistentData().contains(OWNER)) return;
        TrialAltar altar = find(event.getEntity());
        if (altar == null || !altar.wave.containsKey(event.getEntity().getUUID())
                || !(event.getSource().getEntity() instanceof ServerPlayer attacker) || !altar.inside(attacker)) {
            event.setCanceled(true);
            return;
        }
        if (!altar.join(attacker, altar.getBlockState().getValue(TrialAltarBlock.SITE),
                Math.floorDiv(attacker.level().getOverworldClockTime(), 24000))) {
            event.setCanceled(true);
            return;
        }
        var data = event.getEntity().getPersistentData();
        if (event.getEntity() instanceof CentipedeSpawn spawn) spawn.damaged(attacker.level().getGameTime());
        if (altar.site() == TrialSite.FIRE_GODS_ALTAR) FireAvatar.defend(event);
        if (altar.site() == TrialSite.REISHI_CHAPEL && event.getEntity() instanceof Mob mob)
            event.setAmount(event.getAmount() * QuincyTemple.mitigation(mob, attacker.level().getGameTime()));
        if (data.getBooleanOr(STORM_GUARDIAN, false)
                && data.getLongOr(STORM_EXPOSED, 0) <= attacker.level().getGameTime())
            event.setAmount(event.getAmount() * .30f);
    }

    static boolean combatParticipant(Mob mob,ServerPlayer p){var altar=find(mob);return altar!=null&&altar.wave.containsKey(mob.getUUID())&&altar.inside(p)&&altar.party.contains(p.getUUID());}
    static List<ServerPlayer> fireParty(ServerLevel level, Mob avatar) {
        TrialAltar altar = find(avatar);
        if (altar == null || altar.site() != TrialSite.FIRE_GODS_ALTAR || !altar.wave.containsKey(avatar.getUUID()))
            return List.of();
        return level.players().stream().filter(altar::inside).filter(player -> altar.party.contains(player.getUUID())).toList();
    }

    static void exposeStormGuardian(ServerPlayer caster, LivingEntity target) {
        var data = target.getPersistentData();
        if (!data.getBooleanOr(STORM_GUARDIAN, false)) return;
        TrialAltar altar = find(target);
        if (altar == null || !altar.inside(caster) || trialRequirement(caster, TrialSite.THUNDER_SUMMIT) != null) return;
        long now = caster.level().getGameTime();
        if (data.getLongOr(STORM_EXPOSED, 0) <= now) message(caster, "storm_exposed");
        data.putLong(STORM_EXPOSED, now + 160);
    }

    static void death(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        TrialAltar altar = find(event.getEntity());
        if (altar == null || !(altar.level instanceof ServerLevel level)
                || altar.wave.remove(event.getEntity().getUUID()) == null) return;
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && altar.party.contains(attacker.getUUID()))
            altar.contributors.add(attacker.getUUID());
        if(altar.wave.isEmpty()&&altar.site()==TrialSite.GRAVITY_SHRINE&&altar.gravityWave<5){
            altar.gravityNextAt=level.getGameTime()+GravityShrine.interval();altar.setChanged();return;
        }
        if (altar.wave.isEmpty() && altar.openingWave) {
            altar.openingWave = false;
            boolean spawned = altar.spawnWave(level, altar.site(), false, false);
            for (ServerPlayer player : level.players()) {
                if (altar.inside(player) && altar.party.contains(player.getUUID()))
                    message(player, spawned ? "boss_wave" : "space");
            }
            if (!spawned) altar.reset(level);
            altar.setChanged();
            return;
        }
        if (altar.wave.isEmpty()) {
            var eligible = altar.contributors;
            if (altar.site() == TrialSite.REISHI_CHAPEL && altar.quincyStage == 3) altar.quincyAscensionEarned.addAll(eligible);
            else if (altar.site() == TrialSite.REISHI_CHAPEL && altar.quincyStage == 2) altar.quincyOffensiveEarned.addAll(eligible);
            else altar.earned.addAll(eligible);
            for (ServerPlayer player : level.players()) {
                if (altar.inside(player) && altar.party.contains(player.getUUID())) {
                    if (eligible.contains(player.getUUID())) {
                        message(player, "claim");
                        ClassProgress.award(player, 175);
                    } else message(player, "contribute");
                }
            }
            altar.party.clear();
            altar.contributors.clear();
            if(altar.site()==TrialSite.GRAVITY_SHRINE){altar.gravityWave=0;altar.gravityNextAt=0;}
            altar.light(level, true);
        } else {
            for (ServerPlayer player : level.players()) {
                if (altar.inside(player) && altar.party.contains(player.getUUID())) message(player, "active", altar.wave.size());
            }
        }
        altar.setChanged();
    }

    static void contributionDamage(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() > 0 && event.getSource().getEntity() instanceof ServerPlayer player)
            contribute(player, event.getEntity());
    }

    static void contribute(ServerPlayer player, LivingEntity enemy) {
        TrialAltar altar = find(enemy);
        if (altar == null || !altar.wave.containsKey(enemy.getUUID()) || !altar.inside(player)) return;
        if (!altar.party.contains(player.getUUID())) return;
        if (altar.contributors.add(player.getUUID())) altar.setChanged();
    }

    static void discardOrphan(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.tickCount % 40 != 0
                || !(mob.level() instanceof ServerLevel level) || !mob.getPersistentData().contains(OWNER)) return;
        BlockPos origin = BlockPos.of(mob.getPersistentData().getLongOr(OWNER, 0L));
        if (!level.hasChunkAt(origin)) return;
        TrialAltar altar = find(mob);
        if (mob.isAlive() && (altar == null || !altar.wave.containsKey(mob.getUUID()))) mob.discard();
    }

    private static TrialAltar find(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level) || !entity.getPersistentData().contains(OWNER)) return null;
        BlockPos owner = BlockPos.of(entity.getPersistentData().getLongOr(OWNER, 0L));
        return level.hasChunkAt(owner) && level.getBlockEntity(owner) instanceof TrialAltar altar ? altar : null;
    }

    private boolean inside(LivingEntity entity) {
        return entity.level() == level && entity.isAlive() && !entity.isSpectator()
                && entity.position().subtract(Vec3.atCenterOf(worldPosition)).horizontalDistanceSqr() <= 12 * 12
                && Math.abs(entity.getY() - worldPosition.getY()) < 7;
    }

    private TrialSite site() {
        return getBlockState().getValue(TrialAltarBlock.SITE);
    }

    private void light(ServerLevel server, boolean completed) {
        server.setBlock(worldPosition, getBlockState().setValue(BlockStateProperties.LIT, completed), Block.UPDATE_CLIENTS);
    }

    private void reset(ServerLevel server) {
        if(site()==TrialSite.GRAVITY_SHRINE){gravityWave=0;gravityNextAt=0;gravityRetryAt=server.getGameTime()+GravityShrine.retry();}
        if (!wave.isEmpty() && site() == TrialSite.REISHI_CHAPEL) quincyRetryAt = server.getGameTime() + QuincyTemple.retryTicks();
        if (!wave.isEmpty() && site() == TrialSite.TEMPEST_TEMPLE) tempestRetryAt = server.getGameTime() + 1200;
        if (!wave.isEmpty() && site() == TrialSite.FIRE_GODS_ALTAR)
            fireRetryAt = server.getGameTime() + FireBalance.AVATAR_RETRY.get() * 20L;
        for (UUID uuid : wave.keySet()) {
            if (server.getEntity(uuid) instanceof Mob mob) mob.discard();
        }
        wave.clear();
        party.clear();
        contributors.clear();
        openingWave = false;
        missingChecks = 0;
        emptySince = -1;
        setChanged();
    }

    private static boolean angelAttempt(ServerPlayer player, long day) {
        return player.getPersistentData().getCompoundOrEmpty("PlayerPersisted").getLongOr(ANGEL_ATTEMPT, -1) == day;
    }

    private boolean join(ServerPlayer player, TrialSite site, long day) {
        if (site == TrialSite.REISHI_CHAPEL && QuincyTemple.stage(player) != quincyStage) return false;
        if (trialRequirement(player, site) != null) return false;
        if (!player.isCreative() && !alreadyCompleted(player, site) && site.needsPreparation()
                && !prepared.contains(player.getUUID())) return false;
        if (party.contains(player.getUUID())) return true;
        if (site == TrialSite.ANGEL_SANCTUM) {
            if (angelAttempt(player, day)) {
                message(player, "angel_daily");
                return false;
            }
            var saved = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
            saved.putLong(ANGEL_ATTEMPT, day);
            player.getPersistentData().put("PlayerPersisted", saved);
        }
        party.add(player.getUUID());
        setChanged();
        return true;
    }

    private static Component trialRequirement(ServerPlayer player, TrialSite site) {
        if (site == TrialSite.FIRE_GODS_ALTAR && !player.isCreative()) {
            if (player.level().dimension() != net.minecraft.world.level.Level.END)
                return Component.translatable("message.maxmod.fire.end_only");
            if (FireProgression.mastered(player, 3) < FireProgression.FIRE_MOVES.size())
                return Component.translatable("message.maxmod.fire.avatar_mastery");
        }
        return switch (site) {
            case REISHI_CHAPEL -> QuincyTemple.requirement(player, QuincyTemple.stage(player));
            case GRAVITY_SHRINE -> GravityShrine.requirement(player);
            case ELDER_SANCTUARY, VANGUARD_LANDING, FRIEZA_FLAGSHIP, ANGEL_SANCTUM -> DisciplineProgression.missing(player, site.reward);
            case LEGENDARY_CRATER -> KiProgression.preparedForLegendary(player) ? null
                    : Component.translatable("message.maxmod.ki.legendary_required");
            case TEMPEST_TEMPLE -> player.isCreative() || Spellbook.knows(player, Spell.JET_STREAM)
                    && WindPassives.mastered(player, 4) >= 7
                    && WindProgression.rank(player, Spell.AERODYNAMIC) == 5
                    && WindProgression.rank(player, Spell.FEATHER_BODY) == 5 ? null
                    : Component.literal("Requires Jet Stream, seven active Wind techniques at M4, Aerodynamic M5, and Feather Body M5.");
            case THUNDER_SUMMIT -> DisciplineProgression.missing(player, Spell.KIRIN);
            case STERNRITTER_SANCTUM -> null;
            case CENTIPEDE_NEST -> DisciplineProgression.missing(player, Spell.CENTIPEDE);
            case ADJUCHAS_GROUNDS, LAS_NOCHES -> DisciplineProgression.missing(player, site.reward);
            default -> null;
        };
    }

    private void discard(List<Mob> spawned) {
        spawned.forEach(Mob::discard);
        wave.clear();
    }

    private static void move(Mob mob, BlockPos pos) {
        mob.snapTo(pos.getX() + .5, pos.getY(), pos.getZ() + .5, mob.getYRot(), 0);
        mob.setDeltaMovement(Vec3.ZERO);
        mob.resetFallDistance();
    }

    @Override
    protected void saveAdditional(net.minecraft.world.level.storage.ValueOutput output) {
        super.saveAdditional(output);
        var enemies = output.list("wave", CompoundTag.CODEC);
        wave.forEach((uuid, spot) -> {
            CompoundTag entry = new CompoundTag();
            entry.store("id", UUIDUtil.CODEC, uuid);
            entry.putLong("spot", spot.asLong());
            enemies.add(entry);
        });
        output.putInt("gravity_wave",gravityWave);output.putLong("gravity_next_at",gravityNextAt);output.putLong("gravity_retry_at",gravityRetryAt);
        output.putLong("angel_day", angelDay);
        output.putLong("fire_retry_at", fireRetryAt);
        output.putLong("tempest_retry_at", tempestRetryAt);
        output.putBoolean("opening_wave", openingWave);
        output.putInt("quincy_stage", quincyStage);
        output.putLong("quincy_retry_at", quincyRetryAt);
        savePlayers(output.list("quincy_ascension_earned", CompoundTag.CODEC), quincyAscensionEarned);
        savePlayers(output.list("quincy_offensive_earned", CompoundTag.CODEC), quincyOffensiveEarned);
        output.putBoolean("all_participation_tracked", true);
        savePlayers(output.list("party", CompoundTag.CODEC), party);
        savePlayers(output.list("contributors", CompoundTag.CODEC), contributors);
        savePlayers(output.list("prepared", CompoundTag.CODEC), prepared);
        savePlayers(output.list("earned", CompoundTag.CODEC), earned);
    }

    @Override
    protected void loadAdditional(net.minecraft.world.level.storage.ValueInput input) {
        super.loadAdditional(input);
        wave.clear();
        for (CompoundTag entry : input.listOrEmpty("wave", CompoundTag.CODEC)) {
            entry.read("id", UUIDUtil.CODEC).ifPresent(uuid -> wave.put(uuid, BlockPos.of(entry.getLongOr("spot", 0L))));
        }
        gravityWave=input.getIntOr("gravity_wave",0);gravityNextAt=input.getLongOr("gravity_next_at",0);gravityRetryAt=input.getLongOr("gravity_retry_at",0);
        angelDay = input.getLongOr("angel_day", -1);
        fireRetryAt = input.getLongOr("fire_retry_at", 0);
        tempestRetryAt = input.getLongOr("tempest_retry_at", 0);
        openingWave = !wave.isEmpty() && input.getBooleanOr("opening_wave", false);
        quincyStage = input.getIntOr("quincy_stage", 1);
        quincyRetryAt = input.getLongOr("quincy_retry_at", 0);
        loadPlayers(input, "quincy_ascension_earned", quincyAscensionEarned);
        loadPlayers(input, "quincy_offensive_earned", quincyOffensiveEarned);
        loadPlayers(input, "party", party);
        loadPlayers(input, "contributors", contributors);
        loadPlayers(input, "prepared", prepared);
        boolean tracked = input.getBooleanOr("all_participation_tracked", false)
                || site().hollow != null && site().hollow.namek() && input.getBooleanOr("participation_tracked", false);
        if (!tracked && !wave.isEmpty()) contributors.addAll(party);
        loadPlayers(input, "earned", earned);
    }

    private static void savePlayers(net.minecraft.world.level.storage.ValueOutput.TypedOutputList<CompoundTag> list,
                                    Set<UUID> players) {
        for (UUID player : players) {
            CompoundTag entry = new CompoundTag();
            entry.store("id", UUIDUtil.CODEC, player);
            list.add(entry);
        }
    }

    private static void loadPlayers(net.minecraft.world.level.storage.ValueInput input, String key, Set<UUID> target) {
        target.clear();
        for (CompoundTag entry : input.listOrEmpty(key, CompoundTag.CODEC)) {
            entry.read("id", UUIDUtil.CODEC).ifPresent(target::add);
        }
    }

    private static void message(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(Component.translatable("message.maxmod.trial." + key, args), true);
    }
}

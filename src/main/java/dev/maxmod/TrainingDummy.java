package dev.maxmod;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public final class TrainingDummy extends PathfinderMob implements Enemy {
    private static final Map<ServerPlayer, Practice> PRACTICE = new WeakHashMap<>();
    private static final int COMBO_WINDOW = 40;
    private UUID owner;
    private String revealLoadout="";
    private long revealStarted;

    private static final class Practice {
        UUID target;
        UUID lastTarget;
        ServerLevel level;
        long lastHit = Long.MIN_VALUE;
        int hits;
        float total;
    }

    TrainingDummy(EntityType<? extends TrainingDummy> type, Level level) {
        super(type, level);
        // No goals: stationary by choice, but keep normal gravity and travel physics.
        setNoAi(false);
        setPersistenceRequired();
    }

    @Override protected void registerGoals() { /* inert training target; no walking or attacking goals */ }

    static AttributeSupplier.Builder attributes() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 1024).add(Attributes.KNOCKBACK_RESISTANCE, 0);
    }

    void assign(ServerPlayer player) { owner = player.getUUID(); }

    /** Test-only mode: no real casting, unlocks, or player vow mutation. */
    void enableRevealTest(ServerLevel level){
        var rng=new java.util.Random(getRandom().nextLong());
        var pool=new java.util.ArrayList<Spell>();
        var dodges=new java.util.ArrayList<Spell>();
        for(Spell spell:Spell.values()){
            if(spell.retired()||spell.creativeOnly()||spell.cooldown<=0)continue;
            if(spell.movementDash())dodges.add(spell);
            else if(spell.category==Spell.Category.COMBAT||spell.category==Spell.Category.ULTIMATES
                    ||spell.category==Spell.Category.UTILITY||spell.category==Spell.Category.FORMS)pool.add(spell);
        }
        java.util.Collections.shuffle(pool,rng);
        java.util.Collections.shuffle(dodges,rng);
        var chosen=new java.util.ArrayList<>(pool.subList(0,Math.min(Spell.SLOT_COUNT,pool.size())));
        if(!dodges.isEmpty())chosen.add(dodges.getFirst());
        revealLoadout=chosen.stream().map(spell->spell.id).collect(java.util.stream.Collectors.joining(","));
        revealStarted=level.getGameTime();
        setCustomName(Component.translatable("entity.maxmod.reveal_test_dummy"));
        setCustomNameVisible(true);
    }

    boolean revealTest(){return !revealLoadout.isEmpty();}

    /** Same ordinal/remaining-ticks pairs as real Revealing One's Hand holders.
     * The dummy cycles through mock cooldown and ready periods without casting.
     */
    int[] revealEntries(long now){
        if(!revealTest())return new int[0];
        var result=new java.util.ArrayList<Integer>();
        long elapsed=Math.max(0,now-revealStarted);
        for(String id:revealLoadout.split(",")){
            if(result.size()>=2*(Spell.SLOT_COUNT+1))break;
            Spell spell=null;
            for(Spell candidate:Spell.values())if(candidate.id.equals(id)){spell=candidate;break;}
            if(spell==null||spell.retired()||spell.cooldown<=0)continue;
            int slot=result.size()/2;
            long duration=spell.cooldown;
            long cycle=duration+80;
            long offset=slot%3==0?duration:slot%3==1?0:duration/2;
            long phase=(elapsed+offset)%cycle;
            int remaining=(int)Math.max(0,duration-phase);
            result.add(spell.ordinal());result.add(remaining);
        }
        return result.stream().mapToInt(Integer::intValue).toArray();
    }

    static boolean practicing(ServerPlayer player) {
        var state = PRACTICE.get(player);
        if (state == null || player.level() != state.level) {
            PRACTICE.remove(player);
            return false;
        }
        if (state.level.getGameTime() == state.lastHit) return true;
        if (state.target != null && state.level.getEntity(state.target) instanceof TrainingDummy target
                && target.isAlive() && player.isAlive() && target.distanceToSqr(player) <= 18 * 18) return true;
        state.target = null;
        return false;
    }

    private static Practice state(ServerPlayer player) {
        var old = PRACTICE.get(player);
        if (old != null && old.level == player.level()) return old;
        var practice = new Practice();
        practice.level = player.level();
        PRACTICE.put(player, practice);
        return practice;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (isRemoved() || !Float.isFinite(amount) || amount <= 0
                || !(source.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return false;
        var practice = state(player);
        long now = level.getGameTime();
        long previousHit = practice.lastHit;
        practice.lastHit = now;
        invulnerableTime = 0;
        if (getHealth() < getMaxHealth()) setHealth(getMaxHealth());
        float before = getHealth();
        boolean landed = super.hurtServer(level, source, Math.min(amount, getMaxHealth() - 1));
        float damage = before - getHealth();
        setHealth(getMaxHealth());
        if (!landed) {
            practice.lastHit = previousHit;
            return false;
        }
        if (!getUUID().equals(practice.lastTarget) || now - previousHit > COMBO_WINDOW) {
            practice.hits = 0;
            practice.total = 0;
        }
        practice.lastTarget = getUUID();
        practice.total += damage;
        practice.hits++;
        player.sendSystemMessage(Component.translatable("message.maxmod.dummy.hit", decimal(damage),
                practice.hits, decimal(practice.total)), true);
        level.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1.25, getZ(), 7, .22, .23, .22, .12);
        return true;
    }

    private static String decimal(float amount) { return String.format(Locale.ROOT, "%.1f", amount); }

    @Override protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer server) {
            if (server.isShiftKeyDown()) {
                if (server.mayBuild() && level().mayInteract(server, blockPosition())
                        && (server.isCreative() || server.getUUID().equals(owner))) {
                    var item = new ItemStack(revealTest()?MaxMod.REVEAL_TEST_DUMMY_ITEM.get():MaxMod.TRAINING_DUMMY_ITEM.get());
                    if (!server.addItem(item)) server.drop(item, false);
                    discard();
                }
            } else {
                var practice = state(server);
                boolean start = !getUUID().equals(practice.target);
                practice.target = start ? getUUID() : null;
                server.sendSystemMessage(Component.translatable(start ? "message.maxmod.dummy.start" : "message.maxmod.dummy.stop"));
                MagicCasting.reportCooldowns(server);
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Override public boolean isPushable() { return true; }
    @Override public boolean isIgnoringBlockTriggers() { return true; }

    @Override protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (owner != null) output.store("DummyOwner", UUIDUtil.CODEC, owner);
        if(revealTest()){output.putString("RevealLoadout",revealLoadout);output.putLong("RevealStarted",revealStarted);}
    }

    @Override protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        owner = input.read("DummyOwner", UUIDUtil.CODEC).orElse(null);
        revealLoadout=input.getStringOr("RevealLoadout","");
        revealStarted=input.getLongOr("RevealStarted",0);
        // Migrate existing placed dummies as well as newly spawned ones.
        setNoAi(false);
        var resistance=getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if(resistance!=null&&Math.abs(resistance.getBaseValue()-.65)<.0001)resistance.setBaseValue(0);
    }
}

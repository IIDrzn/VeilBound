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
                    var item = new ItemStack(MaxMod.TRAINING_DUMMY_ITEM.get());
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
    }

    @Override protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        owner = input.read("DummyOwner", UUIDUtil.CODEC).orElse(null);
        // Migrate existing placed dummies as well as newly spawned ones.
        setNoAi(false);
        var resistance=getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if(resistance!=null&&Math.abs(resistance.getBaseValue()-.65)<.0001)resistance.setBaseValue(0);
    }
}

package dev.maxmod;

import java.util.List;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

final class ChalkRitual {
    private static final List<BlockPos> RING = perimeter(1);
    private static final List<BlockPos> LARGE_RING = perimeter(2);

    private ChalkRitual() {}

    private enum Effect { SCROLL, HARVEST, RAIN, SENTRY, WAYSTONE, HOLY_WATER }
    private record Offering(Effect effect, Spell spell, BlockState block, ItemEntity item) {}

    private static List<BlockPos> perimeter(int radius) {
        List<BlockPos> marks = new ArrayList<>();
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (Math.max(Math.abs(x), Math.abs(z)) == radius) marks.add(new BlockPos(x, 0, z));
            }
        }
        return List.copyOf(marks);
    }

    /** Visual role 0 = ordinary chalk; 1..8 = 3x3; 9..24 = 5x5.
     * This uses exactly the same ownership and support predicate as activation.
     * Largest valid layout wins; stable perimeter order resolves overlaps. */
    static int visualSegment(ServerLevel level,BlockPos pos,java.util.UUID owner){
        if(owner==null)return 0;
        for(int radius=2;radius>=1;radius--){
            var offsets=radius==1?RING:LARGE_RING;
            for(int i=0;i<offsets.size();i++){
                BlockPos offset=offsets.get(i);
                BlockPos center=pos.offset(-offset.getX(),0,-offset.getZ());
                if(!level.hasChunksAt(center.offset(-radius,0,-radius),center.offset(radius,0,radius)))continue;
                if(sameCircle(level,offsets.stream().map(center::offset).toList(),owner))
                    return (radius==1?1:9)+i;
            }
        }
        return 0;
    }

    /** Returns true when a complete circle should keep waiting for an offering. */
    static boolean tryCircle(ServerLevel level, BlockPos center) {
        return tryCircle(level, center, 1);
    }

    static boolean tryCircle(ServerLevel level,BlockPos center,int radius){
        return tryCircle(level,center,radius,false);
    }

    /** Manual activation uses the largest valid owner-matched ring touching the clicked chalk. */
    static boolean activate(ServerPlayer player,BlockPos mark){
        if(HeavenlyRestriction.active(player))return false;
        var level=player.level();
        if(BindingVow.pending(player)&&BindingVow.open(player))return true;
        for(int radius=2;radius>=1;radius--){
            var offsets=radius==1?RING:LARGE_RING;
            for(BlockPos offset:offsets){
                BlockPos center=mark.offset(-offset.getX(),0,-offset.getZ());
                if(!level.hasChunksAt(center.offset(-radius,0,-radius),center.offset(radius,0,radius)))continue;
                if(!sameCircle(level,offsets.stream().map(center::offset).toList(),player.getUUID()))continue;
                if(offering(level,player,center,radius)==null){
                    player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Completed transmutation circle. Place a matching offering in its center."),true);
                }else tryCircle(level,center,radius,true);
                return true;
            }
        }
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Complete a same-owner transmutation circle first."),true);
        return false;
    }

    /** A covenant may only be activated inside an owned, supported, complete chalk perimeter. */
    static boolean covenantCircle(ServerPlayer p){
        if(!p.mayBuild())return false;
        ServerLevel level=p.level();BlockPos feet=p.blockPosition();
        for(int radius:new int[]{2,1})for(int dy=-1;dy<=0;dy++)for(int x=1-radius;x<radius;x++)for(int z=1-radius;z<radius;z++){
            BlockPos center=feet.offset(x,dy,z);
            if(!level.hasChunksAt(center.offset(-radius,0,-radius),center.offset(radius,0,radius)))continue;
            var ring=(radius==1?RING:LARGE_RING).stream().map(center::offset).toList();
            if(sameCircle(level,ring,p.getUUID())&&allowed(level,p,center)&&ring.stream().allMatch(pos->allowed(level,p,pos)))return true;
        }
        return false;
    }

    static boolean validLargeCircle(ServerLevel level,BlockPos center,java.util.UUID owner){
        return owner!=null&&sameCircle(level,LARGE_RING.stream().map(center::offset).toList(),owner);
    }

    static boolean tryCircle(ServerLevel level, BlockPos center, int radius, boolean manual) {
        var ring = (radius == 1 ? RING : LARGE_RING).stream().map(center::offset).toList();
        if (!(level.getBlockEntity(ring.getFirst()) instanceof RitualChalkBlock.Mark corner) || corner.owner == null)
            return false;
        if (!sameCircle(level, ring, corner.owner)) return false;
        // Migrate existing complete circles in old saves; only changed states are sent.
        for(BlockPos mark:ring)if(level.getBlockState(mark).getValue(RitualChalkBlock.CIRCLE_SEGMENT)==0)
            RitualChalkBlock.refreshVisual(level,mark);
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(corner.owner);
        Vec3 at = Vec3.atBottomCenterOf(center);
        if (owner == null || HeavenlyRestriction.active(owner)||owner.level() != level || !owner.isAlive() || owner.isSpectator()
                || !owner.mayBuild() || owner.distanceToSqr(at) > 10 * 10) return true;

        Offering offering = offering(level, owner, center, radius);
        if (offering == null) return true;
        boolean reusable=offering.effect()==Effect.HARVEST||offering.effect()==Effect.RAIN;
        if(reusable&&!manual)return true;
        if (!allowed(level, owner, center) || ring.stream().anyMatch(pos -> !allowed(level, owner, pos))) return true;
        if (!sameCircle(level, ring, owner.getUUID()) || !present(level, center, offering)) return true;

        if(reusable){
            // Reserve the offering first; restore it if no useful transmutation can be performed.
            if(offering.effect()==Effect.RAIN&&(corner.rainUntil>level.getGameTime()||!RitualEffects.canRain(owner,center))){
                owner.sendSystemMessage(net.minecraft.network.chat.Component.literal("Raincaller is already active or has no eligible farmland."),true);
                return true;
            }
            if(!level.setBlockAndUpdate(center,Blocks.AIR.defaultBlockState()))return true;
            boolean success=offering.effect()==Effect.HARVEST?RitualEffects.harvest(owner,center)>0:RitualEffects.rain(owner,center,corner);
            if(!success){
                if(level.getBlockState(center).isAir())level.setBlockAndUpdate(center,offering.block());
                owner.sendSystemMessage(net.minecraft.network.chat.Component.literal("No eligible crops or farmland. Offering preserved."),true);
                return true;
            }
            discovery(offering).record(owner);
            MagicNetwork.effect(owner,MagicNetwork.Effect.TRANSMUTATION_CIRCLE,at.add(0,.06,0),at.add(0,1,0),radius+.35f);
            level.playSound(null,center,SoundEvents.AMETHYST_BLOCK_RESONATE,SoundSource.BLOCKS,1.1f,.85f);
            return true; // Perimeter remains available for the next offering.
        }

        ItemEntity result = null;
        if (offering.effect() == Effect.SCROLL || offering.effect() == Effect.HOLY_WATER) {
            ItemStack output = offering.effect() == Effect.HOLY_WATER ? new ItemStack(MaxMod.HOLY_WATER.get())
                    : new ItemStack(BuiltInRegistries.ITEM.getValue(MaxMod.id(offering.spell().id + "_spell")));
            result = new ItemEntity(level, at.x, at.y + .25, at.z, output);
            result.setDeltaMovement(0, .12, 0);
            result.setDefaultPickUpDelay();
            if (!level.addFreshEntity(result)) return true;
            if (!sameCircle(level, ring, owner.getUUID()) || !present(level, center, offering)) {
                result.discard();
                return true;
            }
        } else if (offering.effect() == Effect.SENTRY || offering.effect() == Effect.WAYSTONE) {
            if (!RitualSealBlock.create(owner, center, offering.effect() == Effect.WAYSTONE)) return true;
        }

        if (offering.item() == null) {
            // removeBlock preserves a block's fluid state, so remove a source explicitly.
            if (!level.setBlockAndUpdate(center, Blocks.AIR.defaultBlockState())) {
                if (result != null) result.discard();
                return true;
            }
        } else {
            offering.item().getItem().shrink(1);
            if (offering.item().getItem().isEmpty()) offering.item().discard();
        }
        for (BlockPos mark : ring) level.removeBlock(mark, false);
        discovery(offering).record(owner);
        MagicNetwork.effect(owner, MagicNetwork.Effect.RITUAL_FLASH, at.add(0, .15, 0), at.add(0, 9, 0));
        level.playSound(null, center, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, .9f, 1.12f);
        level.playSound(null, center, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.25f, .81f);
        return false;
    }

    private static RitualDiscovery discovery(Offering offering) {
        return switch (offering.effect()) {
            case HARVEST -> RitualDiscovery.HARVEST;
            case RAIN -> RitualDiscovery.RAIN;
            case SENTRY -> RitualDiscovery.SENTRY;
            case WAYSTONE -> RitualDiscovery.WAYSTONE;
            case HOLY_WATER -> RitualDiscovery.HOLY_WATER;
            case SCROLL -> switch (offering.spell()) {
                case LAVA_SUMMON -> RitualDiscovery.LAVA;
                case WATER_SUMMON -> RitualDiscovery.WATER;
                case GUIDING_LIGHT -> RitualDiscovery.LIGHT;
                case TILL_THE_WORLD -> RitualDiscovery.TILL;
                default -> throw new IllegalStateException("Untracked chalk ritual " + offering.spell());
            };
        };
    }

    private static boolean sameCircle(ServerLevel level, List<BlockPos> marks, java.util.UUID owner) {
        return marks.stream().allMatch(pos -> level.getBlockEntity(pos) instanceof RitualChalkBlock.Mark mark
                && owner.equals(mark.owner) && level.getBlockState(pos).canSurvive(level, pos));
    }

    private static boolean allowed(ServerLevel level, ServerPlayer player, BlockPos pos) {
        return level.getWorldBorder().isWithinBounds(pos) && level.mayInteract(player, pos)
                && !NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, level.getBlockState(pos), player)).isCanceled();
    }

    private static boolean present(ServerLevel level, BlockPos center, Offering offering) {
        return level.getBlockState(center) == offering.block()
                && (offering.item() == null || offering.item().isAlive() && kind(offering.item().getItem()) == offering.effect()
                && new AABB(center).inflate(0, .08, 0).contains(offering.item().position()));
    }

    private static Offering offering(ServerLevel level, ServerPlayer player, BlockPos center, int radius) {
        BlockState state = level.getBlockState(center);
        if (radius == 2) {
            if (state.is(Blocks.WATER) && state.getFluidState().isSource()) return new Offering(Effect.RAIN, null, state, null);
            return null;
        }
        if (state.is(Blocks.LAVA) && state.getFluidState().isSource()) return new Offering(Effect.SCROLL, Spell.LAVA_SUMMON, state, null);
        if (state.is(Blocks.WATER) && state.getFluidState().isSource()) return new Offering(Effect.SCROLL, Spell.WATER_SUMMON, state, null);
        if (state.is(Blocks.TORCH)) return new Offering(Effect.SCROLL, Spell.GUIDING_LIGHT, state, null);
        if (state.is(Blocks.HAY_BLOCK)) return new Offering(Effect.HARVEST, null, state, null);
        if (!state.isAir()) return null;
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(center).inflate(0, .08, 0),
                entity -> entity.isAlive() && kind(entity.getItem()) != null
                        && (entity.getOwner() == null || entity.getOwner() == player))) {
            if (!new AABB(center).inflate(0, .08, 0).contains(item.position())) continue;
            Effect effect = kind(item.getItem());
            return new Offering(effect, effect == Effect.SCROLL ? Spell.TILL_THE_WORLD : null, state, item);
        }
        return null;
    }

    private static Effect kind(ItemStack item) {
        if (item.is(ItemTags.HOES)) return Effect.SCROLL;
        if (item.is(Items.AMETHYST_SHARD)) return Effect.SENTRY;
        if (item.is(Items.COMPASS)) return Effect.WAYSTONE;
        return null;
    }
}

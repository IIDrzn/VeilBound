package dev.maxmod;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Peaceful, persistent settlement envoy. Trades are explicit held-item exchanges. */
public final class CelestialEnvoy extends PathfinderMob {
    public enum Kind {
        PYRON("pyron_envoy","cinder_seer"),CRYONIS("cryonis_envoy","crystal_weaver"),
        VERDANTIS("verdantis_envoy","spore_caller"),MECHANOS("mechanos_envoy","relay_drone"),AETHERION("aetherion_envoy","radiant_oracle");
        public final String id,skin;
        Kind(String id,String skin){this.id=id;this.skin=skin;}
    }
    private static final Map<Kind,Supplier<EntityType<CelestialEnvoy>>> TYPES=new EnumMap<>(Kind.class);
    static void register(DeferredRegister<EntityType<?>> registry){
        for(var k:Kind.values())TYPES.put(k,registry.register(k.id,()->{
            var b=EntityType.Builder.<CelestialEnvoy>of((type,level)->new CelestialEnvoy(type,level,k),MobCategory.CREATURE).sized(.65f,1.95f).noLootTable().clientTrackingRange(10);
            if(k==Kind.PYRON)b.fireImmune();
            return b.build(ResourceKey.create(Registries.ENTITY_TYPE,MaxMod.entityId(k.id)));
        }));
    }
    public static EntityType<CelestialEnvoy> type(Kind k){return TYPES.get(k).get();}
    static AttributeSupplier.Builder attributes(){return createMobAttributes().add(Attributes.MAX_HEALTH,40).add(Attributes.MOVEMENT_SPEED,.23).add(Attributes.KNOCKBACK_RESISTANCE,.6);}
    private final Kind kind;
    private long nextPatrol;
    private long lastInteraction;
    public CelestialEnvoy(EntityType<? extends PathfinderMob> type,Level level,Kind k){super(type,level);kind=k;setPersistenceRequired();}
    public Kind kind(){return kind;}
    @Override protected void registerGoals(){goalSelector.addGoal(0,new LookAtPlayerGoal(this,Player.class,8));goalSelector.addGoal(1,new RandomLookAroundGoal(this));}
    @Override public void aiStep(){
        super.aiStep();
        if(!(level() instanceof net.minecraft.server.level.ServerLevel server)||!isAlive()||isNoAi())return;
        var data=getPersistentData();
        if(!data.contains("celestial_home"))data.putLong("celestial_home",blockPosition().asLong());
        var home=net.minecraft.core.BlockPos.of(data.getLongOr("celestial_home",blockPosition().asLong()));
        long now=server.getGameTime();
        // Remain within the settlement and available while a player is interacting.
        if(now-lastInteraction<100){getNavigation().stop();return;}
        if(now<nextPatrol)return;
        nextPatrol=now+120+getRandom().nextInt(100);
        if(blockPosition().distSqr(home)>64){getNavigation().moveTo(home.getX()+.5,home.getY(),home.getZ()+.5,.75);return;}
        if(!getNavigation().isDone())return;
        for(int i=0;i<6;i++){
            var at=home.offset(getRandom().nextInt(9)-4,0,getRandom().nextInt(9)-4);
            if(!server.hasChunkAt(at)||!server.getBlockState(at).isAir()||!server.getBlockState(at.above()).isAir()||
                !server.getFluidState(at).isEmpty()||!server.getBlockState(at.below()).isFaceSturdy(server,at.below(),net.minecraft.core.Direction.UP))continue;
            if(getNavigation().moveTo(at.getX()+.5,at.getY(),at.getZ()+.5,.65))break;
        }
    }
    @Override protected InteractionResult mobInteract(Player player,InteractionHand hand){
        if(!(player instanceof ServerPlayer p))return InteractionResult.SUCCESS;
        if(hand!=InteractionHand.MAIN_HAND||p.isSpectator())return InteractionResult.FAIL;
        lastInteraction=p.level().getGameTime();getNavigation().stop();getLookControl().setLookAt(p,30,30);
        var r=CelestialContracts.REGIONS[kind.ordinal()];
        if(CelestialContracts.local(p)!=r){p.sendSystemMessage(Component.literal("This envoy is away from their homeworld."),false);return InteractionResult.CONSUME;}
        if(p.getItemInHand(hand).is(MaxMod.WEATHER_JOURNAL.get())){
            p.sendSystemMessage(Component.literal(SupernaturalWeather.report(p)),false);
            p.sendSystemMessage(Component.literal(SupernaturalWeather.forecast(p)),false);
            p.sendSystemMessage(Component.literal("Take three observations in a natural peak. Use your journal while sneaking outdoors to record one."),false);
            return InteractionResult.CONSUME;
        }
        if(p.isShiftKeyDown()||p.getItemInHand(hand).is(MaxMod.CELESTIAL_ATLAS.get())){CelestialContracts.interact(p,r);return InteractionResult.CONSUME;}
        ItemStack payment=p.getItemInHand(hand);ItemStack result=ItemStack.EMPTY;int cost=0;
        boolean purchase=payment.is(Items.EMERALD);
        if(purchase){cost=CelestialContracts.purchaseCost(p,r);result=CelestialContracts.material(r.material(),1);}
        else if(payment.is(CelestialContracts.material(r.material(),1).getItem())){cost=3;result=new ItemStack(Items.EMERALD,2);}
        if(cost>0&&!result.isEmpty()){
            if(payment.getCount()<cost){p.sendSystemMessage(Component.literal("Trade requires "+cost+" held items."),false);return InteractionResult.CONSUME;}
            if(p.isCreative()){p.sendSystemMessage(Component.literal("Trading is available in survival."),false);return InteractionResult.CONSUME;}
            if(purchase&&!CelestialContracts.spendStock(p,r)){p.sendSystemMessage(Component.literal("Local daily supply exhausted. Return next Minecraft day."),false);return InteractionResult.CONSUME;}
            payment.shrink(cost);
            if(!p.addItem(result))p.drop(result,false);
            p.sendSystemMessage(Component.literal("Trade completed."),true);return InteractionResult.CONSUME;
        }
        p.sendSystemMessage(Component.literal(r.culture()+": "+r.greeting()),false);
        p.sendSystemMessage(Component.literal("Standing: "+CelestialContracts.standing(p,r)+" | Today's supply: "+CelestialContracts.stock(p,r)+"/8"),false);
        p.sendSystemMessage(Component.literal("Trade: hold "+CelestialContracts.purchaseCost(p,r)+" emeralds for 1 "+r.material()+", or 3 "+r.material()+" for 2 emeralds. Sneak-use or hold a Celestial Atlas for contracts."),false);
        p.sendSystemMessage(Component.literal(SupernaturalWeather.report(p)),false);
        CelestialContracts.report(p,r);return InteractionResult.CONSUME;
    }
}

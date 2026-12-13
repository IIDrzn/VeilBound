package dev.maxmod;

import java.util.*;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server-authoritative numbered sets, discovery ledger, wish reservations and permanent authorizations. */
public final class DragonWishes {
    private DragonWishes() {}
    public enum Dragon { EARTH("Shenron",1), NAMEK("Porunga",3), SUPER("Super Shenron",1); public final String title; final int wishes; Dragon(String t,int w){title=t;wishes=w;} }
    public enum Wish {
        FORTUNE("Fortune","Receive 8 diamonds, 16 gold and 32 emeralds."),
        MASTERY("Mastery","Advance one eligible learned technique by one mastery rank."),
        RESTORATION("Restoration","Fully restore durability on your carried equipment."),
        SPIRITUAL_POTENTIAL("Spiritual Potential","Permanent supernatural passive: +10% technique damage."),
        DIVINE_GUIDANCE("Divine Guidance","Permanent Divine Ki authorization. Shenron only."),
        DIMENSIONAL_ASCENSION("Dimensional Ascension","Receive a single-use SS-rank Gate Key."),
        DIVINE_KNOWLEDGE("Divine Knowledge","Unlock Hakai, an exclusive SS-tier destruction technique."),
        TREASURE("Treasure","Receive an eligible rare Artifact reward."),
        SUPREME_FORTUNE("Supreme Fortune","Receive 80 diamonds, 160 gold and 320 emeralds."),
        SUPREME_MASTERY("Supreme Mastery","Receive ten selectable mastery rank credits in Rewards."),
        SUPREME_TREASURE("Supreme Treasure","Receive ten eligible rare Artifact rewards."),
        DIMENSIONAL_DOMINION("Dimensional Dominion","Receive ten authentic SS Gate Keys."),
        HEIAN_ASCENSION("Heian Era Sukuna","Permanently unlock the Heian Era Supreme form after perfecting Shrine techniques."),
        KAGUNE_ASCENSION("Kakuja Dragon", "Permanently unlock the Dragon Supreme form after mastering Refined Kagune."),
        TRUE_VASTO_ASCENSION("True Vasto Lorde","Permanently unlock perfected Hollow power after mastering six Hollow techniques.");
        public final String title,detail; Wish(String t,String d){title=t;detail=d;}
        String id(){return name().toLowerCase(Locale.ROOT);}
    }
    private static final String TOKEN="veil_dragon_token";
    private static final String GUIDANCE="divine_guidance_authorized";
    private static final String POTENTIAL="dragon_spiritual_potential";
    private static final String KNOWLEDGE="dragon_divine_knowledge";
    private static final int WISH_TICKS=20*60*5;
    private static final SavedDataType<Ledger> STORE=new SavedDataType<>(MaxMod.id("dragon_wishes"),Ledger::new,CompoundTag.CODEC.xmap(Ledger::load,Ledger::save));
    private static final class Ledger extends SavedData {
        CompoundTag claims=new CompoundTag(),tokens=new CompoundTag(),sessions=new CompoundTag(),grants=new CompoundTag();
        static Ledger load(CompoundTag t){var d=new Ledger();d.claims=t.getCompoundOrEmpty("claims");d.tokens=t.getCompoundOrEmpty("tokens");d.sessions=t.getCompoundOrEmpty("sessions");d.grants=t.getCompoundOrEmpty("grants");return d;}
        CompoundTag save(){var t=new CompoundTag();t.put("claims",claims);t.put("tokens",tokens);t.put("sessions",sessions);t.put("grants",grants);return t;}
    }
    private static Ledger data(ServerPlayer p){return p.level().getServer().overworld().getDataStorage().computeIfAbsent(STORE);}
    private static long now(ServerPlayer p){return p.level().getServer().overworld().getGameTime();}
    private static String pid(ServerPlayer p){return p.getUUID().toString();}
    private static String dim(ServerPlayer p){return p.level().dimension().identifier().toString();}
    private static void tell(ServerPlayer p,String s){p.sendSystemMessage(Component.literal(s),false);}
    private static boolean live(ServerPlayer p){return p.isAlive()&&!p.isSpectator()&&!p.isPassenger()&&!p.isSleeping()&&!DimensionalGates.simulated(p)&&!ClosedDomains.locked(p)&&!TemporalMagic.locked(p)&&!CombatClashes.busy(p)&&!CurtainVeils.noMagic(p);}
    private static boolean dev(CommandSourceStack s){return s.getEntity() instanceof ServerPlayer p&&p.isCreative()&&Commands.LEVEL_GAMEMASTERS.check(s.permissions());}
    private static boolean granted(ServerPlayer p,String key){return ExtrasData.get(p).getBooleanOr(key,false)||data(p).grants.getBooleanOr(pid(p)+"/"+key,false);}
    static boolean authorized(ServerPlayer p){return granted(p,GUIDANCE);}
    static boolean potential(ServerPlayer p){return ExtrasData.get(p).getBooleanOr(POTENTIAL,false);}
    static boolean knowledge(ServerPlayer p){return false;}
    static boolean hakai(ServerPlayer p){return granted(p,"super_hakai");}
    private static boolean grant(ServerPlayer p,String key){var d=data(p);String record=pid(p)+"/"+key;if(ExtrasData.get(p).getBooleanOr(key,false)||d.grants.getBooleanOr(record,false))return false;d.grants.putBoolean(record,true);d.setDirty();ExtrasData.get(p).putBoolean(key,true);Spellbook.sync(p);return true;}
    static void cloneState(PlayerEvent.Clone e){if(e.getOriginal() instanceof ServerPlayer old&&e.getEntity() instanceof ServerPlayer p)for(String key:List.of(GUIDANCE,POTENTIAL,"super_hakai"))if(ExtrasData.get(old).getBooleanOr(key,false))ExtrasData.get(p).putBoolean(key,true);}
    private static ItemStack issue(Ledger d,ItemStack stack,String kind){String token=UUID.randomUUID().toString();d.tokens.putString(token,kind);d.setDirty();CustomData.update(DataComponents.CUSTOM_DATA,stack,t->t.putString(TOKEN,token));return stack;}
    private static String token(ItemStack stack){return stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).copyTag().getStringOr(TOKEN,"");}
    private static String ballKind(Dragon dragon,int star){return dragon.name()+"/"+star;}
    private static boolean valid(Ledger d,ItemStack stack,String kind){String t=token(stack);return !t.isEmpty()&&kind.equals(d.tokens.getStringOr(t,""));}
    private static void give(ServerPlayer p,ItemStack s){p.getInventory().placeItemBackInInventory(s);}
    private static int earthStar(String id){if(id.startsWith("shipwreck"))return 1;if(id.startsWith("mineshaft"))return 3;return switch(id){case "desert_pyramid"->2;case "jungle_pyramid"->4;case "pillager_outpost"->5;case "ancient_city"->6;case "mansion"->7;default->0;};}
    // One ball per actual generated structure start; no location tracking or radar.
    private static int discover(ServerPlayer p,boolean announce){
        if(!live(p)||p.isCreative()||!StarterQuest.allowed(p))return 0;
        var l=p.level();boolean earth=l.dimension()==Level.OVERWORLD,namek=l.dimension()==HuecoTravel.NAMEK;if(!earth&&!namek)return 0;
        var registry=l.registryAccess().lookupOrThrow(Registries.STRUCTURE);var manager=l.structureManager();var pos=p.blockPosition();var d=data(p);
        for(var structure:manager.getAllStructuresAt(pos).keySet()){
            var id=registry.getKey(structure);if(id==null)continue;
            int star=earth&&id.getNamespace().equals("minecraft")?earthStar(id.getPath()):0;
            if(namek&&id.equals(MaxMod.id("namekian_village")))star=-1;
            if(star==0)continue;var start=manager.getStructureAt(pos,structure);if(!start.isValid()||!start.getBoundingBox().isInside(pos))continue;
            var b=start.getBoundingBox();String claim=pid(p)+"/"+dim(p)+"/"+id+"/"+b.minX()+"/"+b.minZ();if(d.claims.getBooleanOr(claim,false))continue;
            if(star==-1)star=1+Math.floorMod(Objects.hash(b.minX(),b.minZ()),7);
            Dragon dragon=earth?Dragon.EARTH:Dragon.NAMEK;
            d.claims.putBoolean(claim,true);d.setDirty();MatrixStorage.reward(p,issue(d,new ItemStack(MaxMod.dragonBall(dragon,star)),ballKind(dragon,star)));
            MatrixRecords.dragonDiscovery(p,dragon,star);
            tell(p,"You discovered the "+star+"-star "+(earth?"Earth":"Namekian")+" Dragon Ball!");return 1;
        }
        if(announce)tell(p,"No unclaimed Dragon Ball at this generated structure.");return 0;
    }
    private static CompoundTag session(ServerPlayer p){return data(p).sessions.getCompoundOrEmpty(pid(p));}
    private static boolean active(CompoundTag s){return s.getIntOr("left",0)>0;}
    private static Vec3 origin(CompoundTag s){return new Vec3(s.getDoubleOr("x",0),s.getDoubleOr("y",0),s.getDoubleOr("z",0));}
    private static boolean reachable(ServerPlayer p,CompoundTag s){return active(s)&&s.getLongOr("ready",0)<=now(p)&&s.getLongOr("expires",0)>now(p)&&dim(p).equals(s.getStringOr("dimension",""))&&p.position().distanceToSqr(origin(s))<=32*32&&live(p)&&p.isCreative()==s.getBooleanOr("test",false);}
    private static void visual(ServerPlayer p,CompoundTag s,boolean finish){if(s.getBooleanOr("mastery_claim",false)||s.getBooleanOr("refund",false))return;Vec3 at=origin(s);int dragon=s.getIntOr("dragon",0);var v=new MagicNetwork.Visual(MagicNetwork.Effect.DRAGON_WISH,at,at.add(0,1,0),p.getId(),finish?0:dragon+1);if(dragon==2)PacketDistributor.sendToPlayersNear(p.level(),null,at.x,at.y,at.z,512,v);else MagicNetwork.effect(p.level(),v.effect(),v.start(),v.end(),v.source(),v.scale());}
    private static void finish(ServerPlayer p,CompoundTag s){if(dim(p).equals(s.getStringOr("dimension","")))visual(p,s,true);data(p).sessions.remove(pid(p));data(p).setDirty();}
    static void tick(PlayerTickEvent.Post e){if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%5!=0)return;var d=data(p);var s=session(p);if(active(s)){if(s.getLongOr("expires",0)<=now(p)){finish(p,s);tell(p,"The dragon has departed.");}else if(dim(p).equals(s.getStringOr("dimension",""))&&p.position().distanceToSqr(origin(s))<=32*32){
            long age=now(p)-s.getLongOr("began",now(p));if(s.getLongOr("ready",0)>now(p)){
                Vec3 at=origin(s);PacketDistributor.sendToPlayersNear(p.level(),null,at.x,at.y,at.z,160,new MagicNetwork.Visual(MagicNetwork.Effect.DRAGON_SUMMON,at,at.add(0,240,0),p.getId(),age));
                if(age>=140&&p.tickCount%20==0)visual(p,s,false);
            }else if(reachable(p,s)){if(p.tickCount%20==0)visual(p,s,false);if(!s.getBooleanOr("opened",false)&&s.getLongOr("ready",0)>0){s.putBoolean("opened",true);d.sessions.put(pid(p),s);d.setDirty();open(p);}}
        }}if(p.tickCount%40==0){boolean restored=false; migrateInspection(p);for(String key:List.of(GUIDANCE,POTENTIAL))if(d.grants.getBooleanOr(pid(p)+"/"+key,false)&&!ExtrasData.get(p).getBooleanOr(key,false)){ExtrasData.get(p).putBoolean(key,true);restored=true;}if(restored)Spellbook.sync(p);discover(p,false);}}
    private static boolean realm(ServerPlayer p,Dragon dragon){return p.level().dimension()==(dragon==Dragon.EARTH?Level.OVERWORLD:HuecoTravel.NAMEK);}
    private static int[] slots(ServerPlayer p,Dragon dragon,boolean test){var d=data(p);int[] found=new int[7];Arrays.fill(found,-1);for(int i=0;i<p.getInventory().getContainerSize();i++){
        var stack=p.getInventory().getItem(i);if(!(stack.getItem() instanceof DragonBallItem ball)||ball.dragon!=dragon)continue;
        if(test||valid(d,stack,ballKind(dragon,ball.star)))found[ball.star-1]=i;
        }return found;}
    static boolean place(ServerPlayer p,BlockPos pos,ItemStack held,DragonBallItem ball){
        if(!live(p)||!p.mayBuild()||!p.level().mayInteract(p,pos)||!p.level().isInWorldBounds(pos)||!p.level().getWorldBorder().isWithinBounds(pos)||!p.level().getBlockState(pos).isAir())return false;
        if(!p.isCreative()&&!valid(data(p),held,ballKind(ball.dragon,ball.star))){tell(p,"This is not an authentic Dragon Ball.");return false;}
        var state=MaxMod.PLACED_DRAGON_BALL.get().defaultBlockState().setValue(PlacedDragonBall.NAMEK,ball.dragon==Dragon.NAMEK).setValue(PlacedDragonBall.STAR,ball.star);
        if(!p.level().setBlock(pos,state,3))return false;
        if(!(p.level().getBlockEntity(pos) instanceof PlacedDragonBall.Ball placed)){p.level().removeBlock(pos,false);return false;}
        placed.stack=held.copyWithCount(1);placed.setChanged();held.shrink(1);p.getInventory().setChanged();return true;
    }
    static boolean pickup(ServerPlayer p,BlockPos pos){
        if(!live(p)||!p.mayBuild()||!p.level().mayInteract(p,pos)||!(p.level().getBlockEntity(pos) instanceof PlacedDragonBall.Ball b)||b.stack.isEmpty())return false;
        var stack=b.stack.copy();if(!MatrixStorage.returnToInventory(p.getInventory(),stack)){tell(p,"Make room in your inventory first.");return false;}
        b.stack=ItemStack.EMPTY;b.setChanged();p.level().removeBlock(pos,false);return true;
    }
    static boolean summonPlaced(ServerPlayer p,BlockPos pos){
        if(!live(p)||(!p.isCreative()&&!StarterQuest.allowed(p))||!p.mayBuild()||!p.level().mayInteract(p,pos))return false;
        var old=session(p);if(active(old)&&old.getLongOr("expires",0)>now(p)){if(reachable(p,old))open(p);else tell(p,"A summoning or wish session is already active.");return false;}
        var level=p.level();if(!(level.getBlockEntity(pos) instanceof PlacedDragonBall.Ball first)||!(first.stack.getItem() instanceof DragonBallItem ball))return false;
        var dragon=ball.dragon;boolean test=p.isCreative();if(!test&&!realm(p,dragon)){tell(p,"Summon this dragon in its home dimension.");return false;}
        var seen=new LinkedHashSet<BlockPos>();var pending=new ArrayDeque<BlockPos>();pending.add(pos);var tokens=new HashSet<String>();int stars=0;Vec3 center=Vec3.ZERO;var d=data(p);
        while(!pending.isEmpty()){
            var at=pending.remove();if(seen.contains(at)||!(level.getBlockEntity(at) instanceof PlacedDragonBall.Ball placed))continue;
            if(!level.mayInteract(p,at)||!(placed.stack.getItem() instanceof DragonBallItem next)||next.dragon!=dragon||(stars&(1<<(next.star-1)))!=0||!test&&(!valid(d,placed.stack,ballKind(dragon,next.star))||!tokens.add(token(placed.stack)))){tell(p,"The touching set must contain exactly seven different authentic stars of one type.");return false;}
            stars|=1<<(next.star-1);seen.add(at);center=center.add(Vec3.atCenterOf(at));
            for(var direction:net.minecraft.core.Direction.values())pending.add(at.relative(direction));
        }
        if(stars!=127||seen.size()!=7){tell(p,"Place all seven different balls touching face-to-face, then right-click.");return false;}
        center=center.scale(1d/7);if(!start(p,dragon,test,center,220))return false;
        for(var at:seen){if(level.getBlockEntity(at) instanceof PlacedDragonBall.Ball placed){if(!test)d.tokens.remove(token(placed.stack));placed.stack=ItemStack.EMPTY;placed.setChanged();}level.removeBlock(at,false);}d.setDirty();return true;
    }
    static boolean summon(ServerPlayer p,Dragon dragon,boolean preview){
        if(!p.isCreative()||!preview||!live(p)){tell(p,"Place all seven touching balls to summon in Survival.");return false;}
        return start(p,dragon,true,p.position().add(Vec3.directionFromRotation(0,p.getYRot()).scale(9)),220);
    }
    private static boolean start(ServerPlayer p,Dragon dragon,boolean test,Vec3 at,int cinematic){
        var d=data(p);var old=session(p);if(active(old)&&old.getLongOr("expires",0)>now(p))return false;
        var s=new CompoundTag();s.putString("nonce",UUID.randomUUID().toString());s.putInt("dragon",dragon.ordinal());s.putInt("left",dragon.wishes);s.putInt("used",0);s.putBoolean("test",test);s.putString("dimension",dim(p));s.putDouble("x",at.x);s.putDouble("y",at.y);s.putDouble("z",at.z);s.putLong("began",now(p));s.putLong("ready",now(p)+cinematic);s.putLong("expires",now(p)+cinematic+WISH_TICKS);d.sessions.put(pid(p),s);d.setDirty();tell(p,"The Dragon Balls are resonating...");return true;
    }
    private static boolean masteryEligible(ServerPlayer p,Spell spell){if(spell==null||spell.retired()||spell.creativeOnly()||spell.passive()||spell.category==Spell.Category.CLASS||spell.category==Spell.Category.FORMS||spell==Spell.KAMUI||spell==Spell.SUSANO_FORM||spell==Spell.MUGETSU||!Spellbook.knows(p,spell))return false;int credits=Spellbook.masteryCredits(p,spell);return spell.disciplineMasteryRank(credits)<5&&credits<EyeMagic.masteryCap(p,spell);}
    private static boolean damaged(ServerPlayer p){for(int i=0;i<p.getInventory().getContainerSize();i++)if(p.getInventory().getItem(i).getDamageValue()>0)return true;return false;}
    private static boolean available(ServerPlayer p,CompoundTag s,Wish w){
        if(HeavenlyRestriction.active(p)&&(w==Wish.DIVINE_KNOWLEDGE||w==Wish.HEIAN_ASCENSION||w==Wish.SPIRITUAL_POTENTIAL||w==Wish.DIVINE_GUIDANCE))return false;
        boolean test=s.getBooleanOr("test",false),sup=s.getIntOr("dragon",0)==Dragon.SUPER.ordinal();
        if(s.getBooleanOr("mastery_claim",false))return w==Wish.MASTERY&&Arrays.stream(Spell.values()).anyMatch(x->masteryEligible(p,x));
        if(w==Wish.DIVINE_KNOWLEDGE)return sup&&(test||!Spellbook.knows(p,Spell.HAKAI));
        if(w==Wish.HEIAN_ASCENSION)return sup&&(test||HeianSupreme.eligible(p));
        if(w==Wish.TRUE_VASTO_ASCENSION)return sup&&TrueVastoLorde.survivalReady()&&TrueVastoLorde.eligible(p);
        if (w == Wish.KAGUNE_ASCENSION)
            return sup && (test || !Spellbook.knows(p, Spell.KAGUNE_DRAGON)
                    && WaterProgression.rank(p, Spell.REFINED_KAGUNE) == 5);
        boolean supreme=w.ordinal()>=Wish.SUPREME_FORTUNE.ordinal();if(sup!=supreme)return false;
        if((s.getIntOr("used",0)&(1<<w.ordinal()))!=0)return false;
        if(w==Wish.DIVINE_GUIDANCE&&s.getIntOr("dragon",0)!=Dragon.EARTH.ordinal())return false;
        if(test)return true;
        return switch(w){case MASTERY->Arrays.stream(Spell.values()).anyMatch(x->masteryEligible(p,x));case RESTORATION->damaged(p);case SPIRITUAL_POTENTIAL->!granted(p,POTENTIAL);case DIVINE_GUIDANCE->!authorized(p);case DIVINE_KNOWLEDGE->false;default->true;};
    }
    private static boolean isOneTime(Wish w){return w==Wish.SPIRITUAL_POTENTIAL||w==Wish.DIVINE_GUIDANCE||w==Wish.DIVINE_KNOWLEDGE;}
    private static int open(ServerPlayer p){var s=session(p);if(!reachable(p,s)){tell(p,"No reachable dragon. Summon one or return to its location.");return 0;}int mask=0;for(Wish w:Wish.values())if(available(p,s,w))mask|=1<<w.ordinal();int[] eligible=Arrays.stream(Spell.values()).filter(x->masteryEligible(p,x)).mapToInt(Spell::ordinal).toArray();PacketDistributor.sendToPlayer(p,new MagicNetwork.WishMenu(s.getStringOr("nonce",""),s.getIntOr("dragon",0),s.getIntOr("left",0),mask,s.getBooleanOr("test",false),eligible));return 1;}
    static void choose(ServerPlayer p,String nonce,int wish,int technique){var d=data(p);var s=session(p);if(!reachable(p,s)||!nonce.equals(s.getStringOr("nonce",""))||wish<0||wish>=Wish.values().length)return;Wish w=Wish.values()[wish];if(!available(p,s,w)){tell(p,"That wish is not available.");open(p);return;}boolean test=s.getBooleanOr("test",false);Spell spell=Spell.byIndex(technique);if(w==Wish.MASTERY&&!test&&!masteryEligible(p,spell)){tell(p,"Choose an eligible technique.");open(p);return;}
        // Reserve the wish before applying its reward; stale duplicate packets cannot spend again.
        s.putString("nonce",UUID.randomUUID().toString());s.putInt("left",s.getIntOr("left",1)-1);s.putInt("used",s.getIntOr("used",0)|(1<<wish));d.sessions.put(pid(p),s);d.setDirty();
        if(!test){switch(w){
            case SUPREME_FORTUNE->{MatrixStorage.reward(p,new ItemStack(Items.DIAMOND,80));MatrixStorage.reward(p,new ItemStack(Items.GOLD_INGOT,160));MatrixStorage.reward(p,new ItemStack(Items.EMERALD,320));}
            case SUPREME_MASTERY->{String key=pid(p)+"/supreme_mastery_credits";d.grants.putInt(key,d.grants.getIntOr(key,0)+10);d.setDirty();tell(p,"Ten mastery credits are available in Matrix > Rewards.");}
            case SUPREME_TREASURE->{for(int i=0;i<10;i++)MatrixStorage.reward(p,DimensionalGates.treasure(p));}
            case DIMENSIONAL_DOMINION->{for(int i=0;i<10;i++)MatrixStorage.reward(p,issue(d,new ItemStack(MaxMod.SS_GATE_KEY.get()),"SS_KEY"));}
            case FORTUNE->{MatrixStorage.reward(p,new ItemStack(Items.DIAMOND,8));MatrixStorage.reward(p,new ItemStack(Items.GOLD_INGOT,16));MatrixStorage.reward(p,new ItemStack(Items.EMERALD,32));}
            case MASTERY->{if(Spellbook.adjustMastery(p,spell,1,true)&&s.getBooleanOr("mastery_claim",false)){String key=pid(p)+"/supreme_mastery_credits";d.grants.putInt(key,Math.max(0,d.grants.getIntOr(key,0)-1));d.setDirty();}}
            case RESTORATION->{for(int i=0;i<p.getInventory().getContainerSize();i++){var stack=p.getInventory().getItem(i);if(stack.getDamageValue()>0)stack.setDamageValue(0);}}
            case SPIRITUAL_POTENTIAL->grant(p,POTENTIAL);
            case DIVINE_GUIDANCE->grant(p,GUIDANCE);
            case DIVINE_KNOWLEDGE->grant(p,"super_hakai");
            case HEIAN_ASCENSION->HeianSupreme.grant(p);
            case TRUE_VASTO_ASCENSION->TrueVastoLorde.grant(p);
            case KAGUNE_ASCENSION -> {
                Spellbook.data(p).putBoolean(Spell.KAGUNE_DRAGON.id, true);
                Spellbook.sync(p);
            }
            case TREASURE->MatrixStorage.reward(p,DimensionalGates.treasure(p));
            case DIMENSIONAL_ASCENSION->MatrixStorage.reward(p,issue(d,new ItemStack(MaxMod.SS_GATE_KEY.get()),"SS_KEY"));
        }}
        if(!test&&s.getBooleanOr("refund",false)){d.grants.putBoolean(pid(p)+"/inspection_refund_spent",true);d.setDirty();}
        if(!test&&!s.getBooleanOr("mastery_claim",false))MatrixRecords.dragonWish(p,w,Dragon.values()[s.getIntOr("dragon",0)]);
        tell(p,(test?"Simulated wish: ":"Wish granted: ")+w.title+". Remaining: "+s.getIntOr("left",0));
        if(active(s)&&(!s.getBooleanOr("mastery_claim",false)||Arrays.stream(Spell.values()).anyMatch(x->masteryEligible(p,x))))open(p);else finish(p,s);
    }
    private static void migrateInspection(ServerPlayer p){
        var d=data(p);String old=pid(p)+"/"+KNOWLEDGE;
        if(d.grants.getBooleanOr(old,false)&&!d.grants.getBooleanOr(pid(p)+"/inspection_refund",false)){
            d.grants.putBoolean(pid(p)+"/inspection_refund",true);d.setDirty();
            ExtrasData.get(p).remove(KNOWLEDGE);Spellbook.forget(p,List.of(Spell.DIVINE_KNOWLEDGE));
            tell(p,"Your retired Divine Knowledge wish has been refunded. Open Matrix > Rewards.");
        }
    }
    static boolean refund(ServerPlayer p){
        if(p.isCreative()||!live(p))return false;migrateInspection(p);var d=data(p);
        if(!d.grants.getBooleanOr(pid(p)+"/inspection_refund",false)||d.grants.getBooleanOr(pid(p)+"/inspection_refund_spent",false)){tell(p,"No refunded wish available.");return false;}
        var old=session(p);if(active(old)&&old.getLongOr("expires",0)>now(p)){if(reachable(p,old))open(p);return false;}
        var s=new CompoundTag();s.putString("nonce",UUID.randomUUID().toString());s.putInt("dragon",0);s.putInt("left",1);s.putBoolean("refund",true);s.putString("dimension",dim(p));var at=p.position();s.putDouble("x",at.x);s.putDouble("y",at.y);s.putDouble("z",at.z);s.putLong("expires",now(p)+WISH_TICKS);d.sessions.put(pid(p),s);d.setDirty();open(p);return true;
    }
    static boolean summonSuper(ServerPlayer p){
        if(p.level().dimension()!=SpacePlanets.LEVEL||!live(p)||p.isCreative()){tell(p,"Summon Super Shenron from the Relic Vault while in Space.");return false;}
        var old=session(p);if(active(old)&&old.getLongOr("expires",0)>now(p)){if(reachable(p,old))open(p);return false;}
        if(MatrixStorage.nextSuperBall(p)!=0){tell(p,"Collect all seven Super Dragon Balls first.");return false;}
        if(!start(p,Dragon.SUPER,false,p.position().add(Vec3.directionFromRotation(0,p.getYRot()).scale(24)),220))return false;
        return MatrixStorage.consumeSuperBalls(p);
    }
    static boolean claimMastery(ServerPlayer p){
        if(p.isCreative()||!live(p))return false;var d=data(p);int count=d.grants.getIntOr(pid(p)+"/supreme_mastery_credits",0);
        if(count<=0||Arrays.stream(Spell.values()).noneMatch(x->masteryEligible(p,x))){tell(p,count<=0?"No mastery credits available.":"No eligible learned technique. Credits are saved.");return false;}
        var old=session(p);if(active(old)&&old.getLongOr("expires",0)>now(p)){if(reachable(p,old))open(p);return false;}
        var s=new CompoundTag();s.putString("nonce",UUID.randomUUID().toString());s.putInt("dragon",Dragon.SUPER.ordinal());s.putInt("left",count);s.putBoolean("mastery_claim",true);s.putString("dimension",dim(p));var at=p.position();s.putDouble("x",at.x);s.putDouble("y",at.y);s.putDouble("z",at.z);s.putLong("expires",now(p)+WISH_TICKS);d.sessions.put(pid(p),s);d.setDirty();open(p);return true;
    }
    static boolean reopen(ServerPlayer p){return open(p)>0;}
    static boolean gateKey(ServerPlayer p,ItemStack stack){if(!live(p)||p.isCreative()||!valid(data(p),stack,"SS_KEY")){tell(p,"This key is not an authentic survival wish reward.");return false;}if(!DimensionalGates.wishGate(p))return false;data(p).tokens.remove(token(stack));data(p).setDirty();stack.shrink(1);p.getInventory().setChanged();return true;}
    static boolean examine(ServerPlayer p){Vec3 eye=p.getEyePosition(),end=AdvancedMagic.traceAttack(p,eye,eye.add(p.getLookAngle().scale(24+4*(Spell.DIVINE_KNOWLEDGE.disciplineMasteryRank(Spellbook.masteryCredits(p,Spell.DIVINE_KNOWLEDGE))-1))));LivingEntity nearest=null;double best=Double.MAX_VALUE;for(var e:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(eye,end).inflate(1),e->e!=p&&e.isAlive()&&p.hasLineOfSight(e))){var hit=e.getBoundingBox().inflate(.15).clip(eye,end);if(hit.isPresent()&&eye.distanceToSqr(hit.get())<best){nearest=e;best=eye.distanceToSqr(hit.get());}}if(nearest==null){tell(p,"Aim Divine Knowledge at a visible creature.");return false;}tell(p,nearest.getName().getString()+" · Health "+Math.round(nearest.getHealth())+" / "+Math.round(nearest.getMaxHealth())+" · Armor "+nearest.getArmorValue());MagicNetwork.effect(p,MagicNetwork.Effect.RITUAL_FLASH,nearest.position(),nearest.position().add(0,1,0));return true;}
    static LiteralArgumentBuilder<CommandSourceStack> commands(){var root=Commands.literal("dragonballs");root.then(Commands.literal("guide").executes(c->{var p=c.getSource().getPlayerOrException();tell(p,"Earth stars: 1 Shipwreck · 2 Desert Pyramid · 3 Mineshaft · 4 Jungle Temple · 5 Pillager Outpost · 6 Ancient City · 7 Woodland Mansion. Namekian stars: explore generated Namekian villages. Place seven touching balls. Right-click with empty hand to summon; sneak-right-click to pick up.");return 1;}));root.then(Commands.literal("search").executes(c->discover(c.getSource().getPlayerOrException(),true)));root.then(Commands.literal("wishes").executes(c->open(c.getSource().getPlayerOrException())));root.then(Commands.literal("status").executes(c->{var p=c.getSource().getPlayerOrException();var s=session(p);tell(p,"Shenron/Porunga: "+s.getIntOr("left",0)+" wishes remaining · Divine Guidance: "+authorized(p)+" · Spiritual Potential: "+potential(p)+" · Divine Knowledge: "+knowledge(p));for(Dragon g:List.of(Dragon.EARTH,Dragon.NAMEK))tell(p,g.title+" authentic stars: "+Arrays.toString(Arrays.stream(slots(p,g,false)).map(i->i>=0?1:0).toArray()));tell(p,"Super Dragon Balls: "+(MatrixStorage.nextSuperBall(p)==0?7:MatrixStorage.nextSuperBall(p)-1)+"/7");return 1;}));
        var test=Commands.literal("test").requires(DragonWishes::dev);for(Dragon dragon:Dragon.values())test.then(Commands.literal(dragon.name().toLowerCase(Locale.ROOT)).executes(c->{var p=c.getSource().getPlayerOrException();var s=session(p);if(active(s)&&s.getBooleanOr("test",false))finish(p,s);return summon(p,dragon,true)?1:0;}));root.then(test);
        root.then(Commands.literal("authorize").requires(DragonWishes::dev).executes(c->{var p=c.getSource().getPlayerOrException();return grant(p,GUIDANCE)?1:0;}));return root;}
}

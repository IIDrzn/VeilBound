package dev.maxmod;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Origin is a one-time head start, never a discipline or race gate. */
public enum OriginPath {
    FIRE("fire","Fire",Spell.FIREBALL,Spell.EMBER_INSTINCT),
    WATER("water","Water",Spell.WATER_BULLETS,Spell.TIDAL_INSTINCT),
    EARTH("earth","Earth",Spell.MUD_WALL,Spell.STONE_INSTINCT),
    WIND("wind","Wind",Spell.AIR_GUST,Spell.BREEZE_INSTINCT),
    LIGHTNING("lightning","Lightning",Spell.LIGHTNING_BOLT,Spell.SPARK_INSTINCT);

    public final String id,label;
    public final Spell starter,passive;
    OriginPath(String id,String label,Spell starter,Spell passive){this.id=id;this.label=label;this.starter=starter;this.passive=passive;}
    public static final int QUEST_CREDITS=15;
    private static final String KEY="chosen_origin";
    public static boolean isPassive(Spell s){return s!=null&&switch(s){case EMBER_INSTINCT,TIDAL_INSTINCT,STONE_INSTINCT,BREEZE_INSTINCT,SPARK_INSTINCT->true;default->false;};}
    /** Unknown client state also opens the selection page, where confirmation waits for synchronization. */
    public static boolean promptOnOpen(boolean matrixUnlocked,boolean restricted,int chosen){return matrixUnlocked&&!restricted&&byIndex(chosen)==null;}
    public static OriginPath byIndex(int i){return i>=0&&i<values().length?values()[i]:null;}
    public static OriginPath selected(CompoundTag book){String id=book.getStringOr(KEY,"");for(var path:values())if(path.id.equals(id))return path;return null;}
    static boolean choose(ServerPlayer p,int index){
        OriginPath path=byIndex(index);var book=Spellbook.data(p);
        if(path==null||selected(book)!=null||!StarterQuest.allowed(p)||HeavenlyRestriction.active(p)||!p.isAlive()||p.isSpectator()
            ||Fullbring.sealed(p)||TemporalMagic.locked(p)||UtilityMagic.combatTagged(p)||CurtainVeils.noMagic(p)||DimensionalGates.simulated(p)){
            p.sendSystemMessage(Component.literal("Origin selection unavailable: already chosen, Matrix locked, or current state prevents selection."),true);sync(p);return false;
        }
        book.putString(KEY,path.id);boolean newSpell=!Spellbook.knows(p,path.starter);
        book.putBoolean(path.starter.id,true);book.putBoolean(path.passive.id,true);
        if(newSpell)DisciplineProgression.learned(p,path.starter);
        Spellbook.bindStarterIfEmpty(p,path.starter);
        p.sendSystemMessage(Component.literal("Origin: "+path.label+" · "+path.starter.nameText().getString()+" and "+path.passive.nameText().getString()+" learned. All other origins' rewards remain obtainable."),true);
        Spellbook.sync(p);return true;
    }
    static void sync(ServerPlayer p){
        var origin=selected(Spellbook.data(p));
        PacketDistributor.sendToPlayer(p,new MagicNetwork.OriginStatus(origin==null?-1:origin.ordinal()));
    }
    static void rewardQuests(ServerPlayer p,CompoundTag book){
        if(!StarterQuest.allowed(p)||HeavenlyRestriction.active(p)||p.isCreative()||p.isSpectator()||DimensionalGates.simulated(p))return;
        for(var path:values()){
            if(book.getBooleanOr(path.passive.id,false))continue;
            var requirements=TechniqueProgression.forSpell(path.passive).requirements();
            if(requirements.isEmpty()||!requirements.stream().allMatch(r->Spellbook.knows(p,r.spell())&&Spellbook.masteryCredits(p,r.spell())>=r.credits()))continue;
            book.putBoolean(path.passive.id,true);
            p.sendSystemMessage(Component.literal("Origin quest complete · "+path.passive.nameText().getString()+" learned."),true);
        }
    }
    private static boolean enabled(ServerPlayer p,Spell s){return StarterQuest.allowed(p)&&!Fullbring.sealed(p)&&!CurtainVeils.noMagic(p)&&Spellbook.passiveEnabled(p,s);}
    static void defend(LivingIncomingDamageEvent event){
        if(event.isCanceled()||event.getAmount()<=0||!(event.getEntity() instanceof ServerPlayer p))return;
        var source=event.getSource();float factor=1;
        if(source.is(DamageTypeTags.IS_FIRE)&&enabled(p,Spell.EMBER_INSTINCT))factor=.95f;
        else if(source.is(DamageTypes.DROWN)&&enabled(p,Spell.TIDAL_INSTINCT))factor=.90f;
        else if(source.is(DamageTypes.FALL)&&enabled(p,Spell.BREEZE_INSTINCT))factor=.90f;
        else if(source.is(DamageTypes.LIGHTNING_BOLT)&&enabled(p,Spell.SPARK_INSTINCT))factor=.90f;
        if(factor<1)event.setAmount(event.getAmount()*factor);
    }
    static void mine(PlayerEvent.BreakSpeed event){
        if(!(event.getEntity() instanceof ServerPlayer p)||!p.getMainHandItem().is(ItemTags.PICKAXES)||!enabled(p,Spell.STONE_INSTINCT))return;
        if(event.getState().is(BlockTags.MINEABLE_WITH_PICKAXE))event.setNewSpeed(event.getNewSpeed()*1.05f);
    }
    static LiteralArgumentBuilder<CommandSourceStack> commands(){
        var root=Commands.literal("origin").executes(ctx->{
            var p=ctx.getSource().getPlayerOrException();var chosen=selected(Spellbook.data(p));
            ctx.getSource().sendSuccess(()->Component.literal("Origin: "+(chosen==null?"unselected":chosen.label)+". Choose once in the Matrix or /veil origin choose <origin>."),false);
            for(var path:values())ctx.getSource().sendSuccess(()->Component.literal(path.label+" · "+path.starter.nameText().getString()+" · "+path.passive.nameText().getString()+" · quest "+Math.min(QUEST_CREDITS,Spellbook.masteryCredits(p,path.starter))+"/"+QUEST_CREDITS+(Spellbook.knows(p,path.passive)?" [claimed]":"")),false);
            return 1;
        });
        var choice=Commands.literal("choose");
        for(var path:values())choice.then(Commands.literal(path.id).executes(ctx->{
            if(!choose(ctx.getSource().getPlayerOrException(),path.ordinal())){ctx.getSource().sendFailure(Component.literal("Origin already selected, Matrix locked, or current state prevents selection."));return 0;}return 1;
        }));
        return root.then(choice);
    }
}

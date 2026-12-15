package dev.maxmod;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** Runtime side of shared form profiles. At most one generic stat profile per player. */
final class FormRuntime {
    private static final net.minecraft.resources.Identifier MOD = MaxMod.id("form_balance_stats");
    private FormRuntime() {}
    private record Published(net.minecraft.server.level.ServerLevel level,long tick,MagicNetwork.BalanceFormStatus status){}
    private static final java.util.Map<ServerPlayer,Published> PUBLISHED=new java.util.WeakHashMap<>();
    private static void publish(ServerPlayer p,Active active){
        long now=p.level().getGameTime();
        var status=active==null?new MagicNetwork.BalanceFormStatus(-1,0,0):new MagicNetwork.BalanceFormStatus(active.spell().ordinal(),active.stage(),active.spell().disciplineMasteryRank(Spellbook.masteryCredits(p,active.spell())));
        var last=PUBLISHED.get(p);
        if(last!=null&&last.level()==p.level()&&last.status().equals(status)&&(active==null||now-last.tick()<20))return;
        PUBLISHED.put(p,new Published(p.level(),now,status));
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,status);
    }
    record Active(Spell spell, int stage, FormBalance.Stats stats) {}
    static Active active(ServerPlayer p) {
        if (!p.isAlive() || p.isSpectator() || Fullbring.sealed(p) || CurtainVeils.noMagic(p)) return null;
        Spell form = null; int stage = 1;
        if (TrueVastoLorde.active(p)) form=Spell.TRUE_VASTO_LORDE;
        else if (HeianSupreme.active(p)) form = Spell.HEIAN_ERA;
        else if (HollowRebirth.active(p) && !HollowRebirth.entering(p)) form = Spell.HOLLOW_REBIRTH;
        else if (Dangai.active(p)) form = Spell.MUGETSU;
        else if (EyeMagic.activeStage(p)>0) {form=Spell.SUSANO_FORM;stage=EyeMagic.activeStage(p);}
        else if (DivineCombat.rose(p)) form = Spell.SUPER_SAIYAN_ROSE;
        else if (AscendedMagic.risen(p,Spell.ULTRA_INSTINCT)) form = Spell.ULTRA_INSTINCT;
        else if (AscendedMagic.risen(p,Spell.LEGENDARY_SUPER_SAIYAN)) form = Spell.LEGENDARY_SUPER_SAIYAN;
        else if (FireProgression.form(p)!=null) form=FireProgression.form(p);
        else if (DisciplineAwakening.active(p,Spell.FLOWING_RED_SCALES)) {form=Spell.FLOWING_RED_SCALES;stage=FlowingScales.stage(p);}
        else if (DisciplineAwakening.active(p,Spell.PRIMORDIAL_TIDE)) {form=Spell.PRIMORDIAL_TIDE;stage=PrimordialTide.profile(p)==PrimordialTide.Profile.VAPOR?2:1;}
        else if (DisciplineAwakening.active(p,Spell.JET_STREAM)) form=Spell.JET_STREAM;
        else if (DisciplineAwakening.active(p,Spell.THUNDER_ASCENSION)) form=Spell.THUNDER_ASCENSION;
        else if (DisciplineAwakening.active(p,Spell.GOD_OF_SPEED)) form=Spell.GOD_OF_SPEED;
        else if (DisciplineAwakening.active(p,Spell.GRAVITY_SOVEREIGN)) form=Spell.GRAVITY_SOVEREIGN;
        else if (QuincyMagic.vollstandigActive(p)) form=Spell.VOLLSTANDIG;
        else if (SoulReaperShikai.bankai(p)) form=Spell.BANKAI;
        else if (HollowMagic.sudo(p)) form=Spell.SUDO_VASTO_LORDE;
        else if (HollowMagic.active(p)) form=Spell.HOLLOWFICATION;
        else if (Fullbring.active(p)) form=Spell.FULLBRING_MANTLE;
        else if (FullbringManifest.clad(p)) form=Spell.FULLBRING_CLAD;
        else if (BloodMagic.activeSpell(p)!=null) {
            form = BloodMagic.activeSpell(p);
            var shape = BloodMagic.shape(p);
            if (shape == KaguneForm.REFINED_TENDRIL || shape == KaguneForm.DRAGON_BLADE) stage = 2;
        }
        else if (GumGumProgression.gear(p)>1) {form=Spell.GUM_GEARS;stage=GumGumProgression.gear(p);}
        else if (SaiyanMagic.active(p)) form=Spell.SUPER_SAIYAN;
        if (form==null && AmonForm.stage(p)>0) {form=Spell.DJINN_EQUIP_AMON;stage=AmonForm.stage(p);}
        if (form==null) return null;
        var profile=FormBalance.profile(form,stage);
        return profile==null?null:new Active(form,stage,profile.stats(form.disciplineMasteryRank(Spellbook.masteryCredits(p,form))));
    }
    static float techniquePower(ServerPlayer p, Spell spell, Entity target) {
        if (spell.category==Spell.Category.CLASS || spell==Spell.HAKAI) return 1;
        var a=active(p);
        return a==null?1:a.spell()==Spell.FLOWING_RED_SCALES?(spell.school()==Spell.School.BLOOD?1+FlowingScales.bloodPower(p)*(target instanceof Player?.5f:1):1):(float)FormBalance.power(a.stats(),target instanceof Player);
    }
    static int cooldown(ServerPlayer p, Spell spell, int ticks) {
        if(ticks<=0||spell.category==Spell.Category.FORMS||spell.category==Spell.Category.CLASS
                ||spell.movementDash()||spell.passive()||ClosedDomains.isDomain(spell))return ticks;
        var a=active(p);
        return a==null||a.spell()==Spell.FLOWING_RED_SCALES?ticks:Math.max(1,(int)Math.ceil(ticks*FormBalance.efficiency(a.stats())));
    }
    static double coverage(ServerPlayer p) {
        var a=active(p);
        return a==null||a.spell()==Spell.FLOWING_RED_SCALES?1:FormBalance.coverage(a.stats());
    }
    static void tick(ServerPlayer p) {
        var a=active(p);
        publish(p,a);
        if(a==null){clear(p);return;}
        FormRecovery.reserve(p,a.spell());
        boolean scales=a.spell()==Spell.FLOWING_RED_SCALES;
        modifier(p,Attributes.MOVEMENT_SPEED,scales?FlowingScales.speed(p):FormBalance.mobility(a.stats()));
        modifier(p,Attributes.ATTACK_DAMAGE,scales?FlowingScales.melee(p):FormBalance.power(a.stats(),false)-1);
        modifier(p,Attributes.ATTACK_SPEED,scales?FlowingScales.attackSpeed(p):0);
    }
    private static void modifier(ServerPlayer p, Holder<Attribute> type, double amount) {
        var attr=p.getAttribute(type);if(attr==null)return;
        var existing=attr.getModifier(MOD);
        if(amount==0){if(existing!=null)attr.removeModifier(MOD);return;}
        if(existing==null||Math.abs(existing.amount()-amount)>.000001)
            attr.addOrUpdateTransientModifier(new AttributeModifier(MOD,amount,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    static void clear(ServerPlayer p) {
        for(var type:java.util.List.of(Attributes.MOVEMENT_SPEED,Attributes.ATTACK_DAMAGE,Attributes.ATTACK_SPEED)){
            var attr=p.getAttribute(type);if(attr!=null&&attr.getModifier(MOD)!=null)attr.removeModifier(MOD);
        }
    }
    static void nativePower(LivingIncomingDamageEvent event) {
        // Native player melee already includes the PvE attack attribute. Correct only
        // that contribution for PvP, leaving technique damage on its own path.
        if (!event.isCanceled() && event.getEntity() instanceof Player
                && event.getSource().getEntity() instanceof ServerPlayer attacker
                && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) {
            var attr=attacker.getAttribute(Attributes.ATTACK_DAMAGE);
            var applied=attr==null?null:attr.getModifier(MOD);
            if(applied!=null && applied.amount()>0)
                event.setAmount(event.getAmount()*(float)((1+applied.amount()/2)/(1+applied.amount())));
        }
    }
    static void defend(LivingIncomingDamageEvent event) {
        if(!(event.getEntity() instanceof ServerPlayer p)||event.isCanceled()||event.getAmount()<=0
                ||event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        var a=active(p);
        if(a!=null)event.setAmount(event.getAmount()*(a.spell()==Spell.FLOWING_RED_SCALES?1-FlowingScales.defense(p):(float)FormBalance.defense(a.stats())));
    }
}

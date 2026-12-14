package dev.maxmod.client.veilfx;

import dev.maxmod.KaguneForm;
import dev.maxmod.MagicNetwork;
import dev.maxmod.Spell;
import dev.maxmod.TechniqueProgression;
import dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase;
import java.util.List;
import java.util.UUID;

import static dev.maxmod.client.veilfx.VeilFxGraph.*;

/** Run main with assertions implemented as explicit checks; no test library needed. */
public final class VeilFxFoundationTest {
    private static final String WORLD = "minecraft:overworld";
    private static final Curve ONE = Curve.constant(1);
    private static final Material MAT = new Material("maxmod:test", Blend.ALPHA, 1, 1, 2, true, false);

    private static Node node(String id, String parent, int particles) {
        return new Node(id, parent, Renderer.SPRITE, Attachment.ENTITY, Orientation.ADAPTIVE,
                MAT, ONE, ONE, ONE, ONE, ONE, 8, 0.5, particles);
    }
    private static VeilFxGraph graph(boolean looping, int particles) {
        return new VeilFxGraph("maxmod:test", 1, 20, looping, List.of(node("core", null, particles)));
    }
    private static void check(boolean success, String label) {
        if (!success) throw new AssertionError(label);
    }
    private static void invalid(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected validation failure");
    }
    private static VeilFxRuntime.Start start(UUID id, long tick) {
        return new VeilFxRuntime.Start(id, "maxmod:test", WORLD, null, null,
                new VeilFxRuntime.Position(1, 2, 3), 123L, tick);
    }

    private static void checkIceDiscipline(){
        var spells=new Spell[]{Spell.FROST_NOVA,Spell.FROST_WARD,Spell.GLACIAL_SURGE,Spell.WHITEOUT};
        check(Spell.FROST_NOVA.ordinal()==Spell.ENERGY_BARRAGE.ordinal()+1,"ice spell ordinals appended");
        check(MagicNetwork.Effect.FROST_NOVA.ordinal()==MagicNetwork.Effect.CELESTIAL_ASTRAL_SPOKE.ordinal()+1,"ice visual ordinals appended");
        check(Spell.ICE_MAKE_LANCE.hasScroll()&&dev.maxmod.TechniqueProgression.forSpell(Spell.ICE_MAKE_LANCE).requirements().isEmpty(),"independent existing lance fragment");
        for(Spell s:spells){
            check(s.school()==Spell.School.ICE&&dev.maxmod.TechniqueProgression.discipline(s).equals("Ice"),"independent ice Matrix discipline");
            check(!s.hasScroll()&&!dev.maxmod.TechniqueProgression.forSpell(s).requirements().isEmpty(),"mastery-only ice acquisition");
            check(s.disciplineMasteryRank(15)==2&&s.disciplineMasteryRank(250)==5,"ice standard ranks");
        }
        check(dev.maxmod.DisciplineStages.PATHS.stream().anyMatch(p->p.discipline().equals("Ice")&&p.milestones().size()==5),"five ice discipline stages");
        check(dev.maxmod.TechniqueBalance.singleImpact("whiteout")&&dev.maxmod.PvPBalance.directBudget(Spell.WHITEOUT.tier)==10,"whiteout bounded direct PvP");
        for(var phase:List.of(Phase.FROST_NOVA_RELEASE,Phase.FROST_WARD_FIELD,Phase.GLACIAL_SURGE_RELEASE,Phase.WHITEOUT_RELEASE)){
            check(VeilFxPhaseProjects.motionForCast(phase.spell,MagicNetwork.CastPhase.START,null)==phase,"native ice activation motion "+phase);
            check(VeilFxPhaseProjects.motionForCast(phase.spell,MagicNetwork.CastPhase.CHARGE,null)==null,"instant ice cast has no fabricated charge "+phase);
            check(VeilFxPhaseProjects.hasNativeMotion(phase),"ice native preview pose "+phase);
        }
        check(VeilFxPhaseProjects.nativeCastPhase(Phase.ICE_LANCE_PIN)==null,"target pin is not caster motion");
        check(dev.maxmod.CombatClassification.delivery(Spell.FROST_WARD)==dev.maxmod.CombatClassification.Delivery.DEFENSE,"ward defense classification");
        check(dev.maxmod.CombatClassification.role(Spell.WHITEOUT)==dev.maxmod.CombatClassification.Role.BURST,"whiteout burst classification");
    }

    private static void checkHeavenlyRestriction(){
        var techniques=List.of(Spell.HR_PRESSURE_STRIKE,Spell.HR_BURST_STEP,Spell.HR_IRON_STANCE,Spell.HR_SKYBREAK,Spell.HR_RISING_IMPACT,Spell.HR_AIR_CANNON,Spell.HR_COUNTER_STANCE,Spell.HR_FLASH_ASSAULT,Spell.HR_METEOR_CRASH,Spell.HR_WALL_KICK,Spell.HR_GROUND_RUPTURE,Spell.HR_LIMIT_BREAK,Spell.HR_ABSOLUTE_PHYSIQUE);
        check(Spell.HR_PRESSURE_STRIKE.ordinal()==Spell.WHITEOUT.ordinal()+1,"restriction techniques append after Ice");
        check(MagicNetwork.Effect.HR_PRESSURE.ordinal()==MagicNetwork.Effect.WHITEOUT.ordinal()+1,"restriction effect IDs append after Ice");
        check(dev.maxmod.VowKind.HEAVENLY_RESTRICTION.ordinal()==dev.maxmod.VowKind.SINGLE_OPPORTUNITY.ordinal()+1,"existing covenant ordinals preserved");
        check(!dev.maxmod.HeavenlyRestriction.permits(true,null)&&!dev.maxmod.HeavenlyRestriction.permits(false,null),"null is never a technique");
        for(Spell s:Spell.values()){
            check(dev.maxmod.HeavenlyRestriction.permits(true,s)==techniques.contains(s),"exclusive restricted eligibility "+s);
            check(dev.maxmod.HeavenlyRestriction.permits(false,s)!=techniques.contains(s),"restored ordinary eligibility "+s);
        }
        check(!dev.maxmod.HeavenlyRestriction.loadoutKey(true).equals(dev.maxmod.HeavenlyRestriction.loadoutKey(false)),"independent persistent loadout keys");
        for(Spell s:techniques){
            check(!s.hasScroll()&&s.school()==Spell.School.HEAVENLY_RESTRICTION&&s.element()==Spell.Element.PHYSICAL,"physical covenant-only acquisition "+s);
            check(s.disciplineMasteryRank(15)==2&&s.disciplineMasteryRank(250)==5,"standard mastery "+s);
        }
        for(var phase:List.of(Phase.HR_PRESSURE_RELEASE,Phase.HR_STEP_RELEASE,Phase.HR_BRACE_RELEASE,Phase.HR_SKYBREAK_RELEASE,Phase.HR_RISING_RELEASE,Phase.HR_CANNON_RELEASE,Phase.HR_COUNTER_RELEASE,Phase.HR_FLASH_RELEASE,Phase.HR_METEOR_DIVE,Phase.HR_WALL_RELEASE,Phase.HR_RUPTURE_RELEASE,Phase.HR_LIMIT_RELEASE,Phase.HR_ABSOLUTE_RISE)){
            check(VeilFxPhaseProjects.motionForCast(phase.spell,MagicNetwork.CastPhase.START,null)==phase,"exclusive physical cast pose "+phase);
            check(VeilFxPhaseProjects.motionForCast(phase.spell,MagicNetwork.CastPhase.CHARGE,null)==null,"no fabricated magical charge "+phase);
        }
        check(dev.maxmod.DisciplineStages.PATHS.stream().anyMatch(p->p.discipline().equals("Heavenly Restriction")&&p.milestones().size()==5&&p.milestones().get(4).spell()==Spell.HR_SKYBREAK&&p.milestones().get(4).rank()==5),"physical path");
        check(dev.maxmod.TechniqueProgression.forSpell(Spell.HR_SKYBREAK).requirements().size()==3,"ultimate requires physical mastery");
        check(Spell.HR_ABSOLUTE_PHYSIQUE.tier==Spell.Tier.SSS&&Spell.HR_ABSOLUTE_PHYSIQUE.category==Spell.Category.FORMS,"SSS covenant transformation");
        check(Spell.HR_ABSOLUTE_PHYSIQUE.ordinal()==Spell.HR_LIMIT_BREAK.ordinal()+1,"SSS form appended");
        check(dev.maxmod.HeavenlyRestriction.stageFor(false,m->true)==0,"inactive physical stage");
        check(dev.maxmod.HeavenlyRestriction.stageFor(true,m->false)==1,"base physical stage");
        check(dev.maxmod.HeavenlyRestriction.stageFor(true,m->m.spell()!=Spell.HR_IRON_STANCE)==2,"physical milestones contiguous");
        check(dev.maxmod.HeavenlyRestriction.stageFor(true,m->true)==5,"perfected physical stage");
        check(dev.maxmod.HeavenlyRestriction.senseRange(2)==0&&dev.maxmod.HeavenlyRestriction.senseRange(3)==10&&dev.maxmod.HeavenlyRestriction.senseRange(5)==18,"bounded sense progression");
        check(MagicNetwork.Sense.PHYSICAL.ordinal()==MagicNetwork.Sense.TRACE.ordinal()+1,"physical sense channel appended");
        check(Spell.HR_RISING_IMPACT.ordinal()==Spell.SPARK_INSTINCT.ordinal()+1&&Spell.HR_FLASH_ASSAULT.ordinal()==Spell.HR_COUNTER_STANCE.ordinal()+1,"expanded roster preserves old IDs");
        check(MagicNetwork.Effect.HR_FLASH.ordinal()==MagicNetwork.Effect.HR_COUNTER.ordinal()+1,"new visual IDs append");
        check(Spell.HR_BURST_STEP.advancedDodge()&&Spell.HR_BURST_STEP.category==Spell.Category.DODGE&&Spell.HR_BURST_STEP.cooldown==32,"Burst Step remains an actual short-recovery dodge");
        check(VeilFxPhaseProjects.motionForCast(Spell.HR_METEOR_CRASH,MagicNetwork.CastPhase.RELEASE,null)==Phase.HR_METEOR_LANDING,"Meteor separate landing motion");
        for(Spell s:techniques)if(s!=Spell.HR_PRESSURE_STRIKE)check(!dev.maxmod.TechniqueProgression.forSpell(s).requirements().isEmpty(),"mastery prerequisite "+s);
    }

    private static void checkSpatialAnchorBank(){
        var book=new net.minecraft.nbt.CompoundTag();
        var old=new net.minecraft.nbt.CompoundTag();old.putString("dimension","minecraft:nether");old.putLong("feet",123L);book.put("spatial_anchor",old);
        var bank=dev.maxmod.SpatialAnchorBank.open(book);
        check(bank.getCompoundOrEmpty("0").getLongOr("feet",0)==123L,"legacy spatial anchor migrates exactly");
        var second=new net.minecraft.nbt.CompoundTag();second.putString("dimension","minecraft:overworld");second.putLong("feet",456L);bank.put("1",second);
        bank.remove("0");
        check(!dev.maxmod.SpatialAnchorBank.open(book).contains("0"),"legacy anchor cannot reappear after migration");
        check(dev.maxmod.SpatialAnchorBank.open(book).getCompoundOrEmpty("1").getLongOr("feet",0)==456L,"independent second anchor persists");
        book.putInt("spatial_selected",99);check(dev.maxmod.SpatialAnchorBank.selected(book)==2,"selected slot clamps");
        book.putInt("spatial_selected",-1);check(dev.maxmod.SpatialAnchorBank.selected(book)==0,"negative slot clamps");
        var center=new net.minecraft.world.phys.Vec3(4,64,8);var forward=new net.minecraft.world.phys.Vec3(0,0,1);
        check(dev.maxmod.SpatialAnchorBank.apertureContains(center,forward,center.add(.5,0,.4)),"inside aperture");
        check(!dev.maxmod.SpatialAnchorBank.apertureContains(center,forward,center.add(.8,0,0)),"side outside portal");
        check(!dev.maxmod.SpatialAnchorBank.apertureContains(center,forward,center.add(0,0,.8)),"front outside portal");
        check(!dev.maxmod.SpatialAnchorBank.apertureContains(center,forward,center.add(0,.5,0)),"wrong floor outside portal");
        check(!dev.maxmod.SpatialAnchorBank.apertureContains(center,net.minecraft.world.phys.Vec3.ZERO,center),"invalid direction");
        check(Spell.SPATIAL_FOLD.ordinal()==Spell.HR_SKYBREAK.ordinal()+1,"Spatial spell IDs append");
        check(Spell.SPATIAL_FOLD.hasScroll()&&!Spell.RIFT_GATE.hasScroll(),"crafted entry and mastery-only gate");
        check(dev.maxmod.TechniqueProgression.forSpell(Spell.RIFT_GATE).requirements().size()==3,"gate mastery prerequisites");
    }

    private static void checkOrigins(){
        var book=new net.minecraft.nbt.CompoundTag();
        check(dev.maxmod.OriginPath.selected(book)==null,"existing save starts without forced origin");
        check(dev.maxmod.OriginPath.values().length==5,"five modest starting options");
        var starters=new java.util.HashSet<Spell>();var passives=new java.util.HashSet<Spell>();
        for(var path:dev.maxmod.OriginPath.values()){
            check(starters.add(path.starter)&&passives.add(path.passive),"unique starter and passive "+path);
            check(path.starter.hasScroll()&&!path.starter.passive()&&!path.starter.retired(),"starter stays independently learnable "+path);
            check(path.passive.tier==Spell.Tier.D&&path.passive.toggleablePassive()&&!path.passive.hasScroll(),"modest fixed toggleable passive "+path);
            check(dev.maxmod.OriginPath.isPassive(path.passive)&&!dev.maxmod.OriginPath.isPassive(path.starter),"passive registry "+path);
            var progression=dev.maxmod.TechniqueProgression.forSpell(path.passive);
            check(progression.objective()==dev.maxmod.TechniqueProgression.Objective.DISCOVER&&progression.requirements().size()==1,"origin-independent quest "+path);
            check(progression.requirements().getFirst().spell()==path.starter&&progression.requirements().getFirst().credits()==dev.maxmod.OriginPath.QUEST_CREDITS,"quest reward threshold "+path);
            book.putString("chosen_origin",path.id);check(dev.maxmod.OriginPath.selected(book)==path,"stable persisted origin ID "+path);
        }
        check(dev.maxmod.OriginPath.byIndex(-1)==null&&dev.maxmod.OriginPath.byIndex(5)==null,"invalid origin packets");
        check(dev.maxmod.OriginPath.promptOnOpen(true,false,-1),"unselected player starts at Origin screen");
        check(dev.maxmod.OriginPath.promptOnOpen(true,false,-2),"unsynchronized client starts at safe Origin screen");
        check(!dev.maxmod.OriginPath.promptOnOpen(false,false,-1),"locked Matrix does not open Origin screen");
        check(!dev.maxmod.OriginPath.promptOnOpen(true,true,-1),"restricted Matrix never exposes origins");
        for(var path:dev.maxmod.OriginPath.values())check(!dev.maxmod.OriginPath.promptOnOpen(true,false,path.ordinal()),"confirmed origin never prompts again");
        check(Spell.EMBER_INSTINCT.ordinal()==Spell.RIFT_GATE.ordinal()+1,"append-only origins");
        book.putString("chosen_origin","invalid");check(dev.maxmod.OriginPath.selected(book)==null,"unknown origin does not crash");
    }

    public static void main(String[] args) {
        checkOrigins();
        checkSpatialAnchorBank();
        checkHeavenlyRestriction();
        checkIceDiscipline();
        checkVastoPhases();
        checkKaguneProfiles();
        check(VeilFxPhaseProjects.motionForCast(Spell.FUGA,MagicNetwork.CastPhase.CHARGE,Phase.FUGA_BLACK_CHARGE)==Phase.FUGA_BLACK_CHARGE,"black variant cast motion");
        check(VeilFxPhaseProjects.motionForCast(Spell.FUGA,MagicNetwork.CastPhase.CHARGE,null)==null,"no guessed variant motion");
        check(VeilFxPhaseProjects.motionForCast(Spell.FUGA,MagicNetwork.CastPhase.CHARGE,Phase.HAKAI_IMPACT)==null,"unrelated impact cannot select cast motion");
        check(VeilFxPhaseProjects.motionForCast(Spell.RAIGO,MagicNetwork.CastPhase.START,null)==Phase.RAIGO_CHARGE,"unique native charge motion");
        var oldBundle=new com.google.gson.JsonArray();oldBundle.add("FIST_DELAYED");
        check(VeilFxMoveBundle.listedPhases(Spell.DIVERGENT_FIST,oldBundle).equals(List.of(Phase.FIST_DELAYED)),"old partial move bundle preserves newer phases");
        invalid(()->VeilFxMoveBundle.listedPhases(Spell.BALA,oldBundle));
        oldBundle.add("FIST_DELAYED");invalid(()->VeilFxMoveBundle.listedPhases(Spell.DIVERGENT_FIST,oldBundle));
        try{var budget=new VeilFxMoveBundle.ExportBudget();for(int i=0;i<20;i++)budget.accept(2*1024*1024);try{budget.accept(1);throw new AssertionError("Expected total export budget rejection");}catch(java.io.IOException expected){}}
        catch(java.io.IOException ex){throw new AssertionError(ex);}
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.FUGA_CHARGE,-.4f)==Phase.FUGA_BLACK_CHARGE,"black charge phase identity");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.HEIAN_FURNACE_SHOT,3)==Phase.HEIAN_FUGA_TRAVEL,"Heian projectile identity");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.GOD_SPLIT,1.5f)==Phase.GOD_SPLIT_ROSE,"Rose crescent identity");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.BLUE_ORB,-4.2f)==Phase.BLUE_ORBIT&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.BLUE_ORB,4.2f)==Phase.BLUE_ORBIT,"orbit interpolation keeps phase identity");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.REVERSAL_WAVE,-5)==null,"unmapped alternate red effect not conflated");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PURPLE_IMPACT,-8)==Phase.PURPLE_DIRECT_IMPACT&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PURPLE_IMPACT,36)==Phase.PURPLE_NUKE_IMPACT,"purple variants retain separate tracks");
        var storeEntries=java.util.Map.of(Phase.FIST_DELAYED,new VeilFxWorkspaceStore.Entry(VeilFxPhaseProjects.empty(Phase.FIST_DELAYED),new VeilFxMoveProfiles.Style(1.4,1,.5)),
            Phase.SPECIAL_CHARGE,new VeilFxWorkspaceStore.Entry(VeilFxPhaseProjects.empty(Phase.SPECIAL_CHARGE),VeilFxMoveProfiles.Style.DEFAULT));
        check(VeilFxWorkspaceStore.decode(VeilFxWorkspaceStore.encode(storeEntries)).equals(storeEntries),"atomic workspace graph and style roundtrip");
        invalid(()->VeilFxWorkspaceStore.decode("{\"schema\":99,\"phases\":{}}"));
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.CERO,-6)==Phase.CERO_POINT_BLANK&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.CERO,1)==Phase.CERO_RELEASE,"separate Cero beam and point-blank visual");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.CERO_DOBLE,0)==Phase.DOBLE_RELEASE&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.CERO_DOBLE,-.5f)==Phase.DOBLE_RED&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.CERO_DOBLE,.5f)==Phase.DOBLE_ORANGE,"signed dual Cero visual profiles");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.CERO_CHARGE,1)==null&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.KI_CHARGE,1)==null,"shared charge visuals not attributed without cast evidence");
        for(var p:List.of(Phase.CERO_RELEASE,Phase.CERO_POINT_BLANK,Phase.DOBLE_RELEASE,Phase.DOBLE_RED,Phase.DOBLE_ORANGE,Phase.DRAGON_CHARGE,Phase.DRAGON_STRIKE)){
            var defaults=VeilFxPhaseProjects.empty(p).graph();
            check(VeilFxNativeImpactLayers.supports(p,Renderer.NATIVE_PASS_PROCEDURAL_DETAIL),"procedural detail exists "+p);
            var detail=defaults.nodes().stream().filter(n->n.renderer()==Renderer.NATIVE_PASS_PROCEDURAL_DETAIL).findFirst().orElseThrow();
            var solo=VeilFxGraphEdits.isolate(defaults,detail.id());
            check(solo.nodes().stream().filter(n->n.enabled()&&n.renderer().nativePass()).count()==1,"isolated procedural detail "+p);
            check(!VeilFxNativeImpactLayers.unmodified(solo,p),"detail solo routes to native adapter "+p);
            check(VeilFxNativeImpactLayers.add(defaults,Renderer.NATIVE_PASS_PROCEDURAL_DETAIL).nodes().size()==defaults.nodes().size()+1,"duplicate detail supported "+p);
        }
        check(!VeilFxNativeImpactLayers.supports(Phase.DOBLE_RED,Renderer.NATIVE_PASS_SPATIAL)&&!VeilFxNativeImpactLayers.supports(Phase.DOBLE_ORANGE,Renderer.NATIVE_PASS_SPATIAL),"sustained dual beams do not expose absent rings");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.KI_BEAM,1,MagicNetwork.VisualOrigin.CERO)==null,"reject mismatched visual provenance");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.KI_BEAM,1,MagicNetwork.VisualOrigin.KAMEHAMEHA)==Phase.KAME_RELEASE&&VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.KI_BEAM,1,MagicNetwork.VisualOrigin.KAMEHAMEHA_QUICK)==Phase.QUICK_KAME_RELEASE,"identical radius does not conflate Ki beam variants");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.SPIRIT_ORB,0,MagicNetwork.VisualOrigin.SPIRIT_CHARGE)==Phase.SPIRIT_CHARGE&&VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.SPIRIT_ORB,0,MagicNetwork.VisualOrigin.SPIRIT_FLIGHT)==Phase.SPIRIT_FLIGHT,"Spirit Ball provenance independent of synthetic entity ID");
        check(MagicNetwork.VisualOrigin.sanitizeProgress(Float.NaN)==-1&&VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.KI_CHARGE,1,MagicNetwork.VisualOrigin.KAMEHAMEHA,Float.NaN,Phase.KAME_CHARGE,12)==12,"invalid progress falls back to original clock");
        for(float radius:new float[]{.5f,1.7f,7.5f,10f}){
            check(VeilFxMoveProfiles.getsugaPhase(100+radius)==Phase.GETSUGA_SHIKAI&&VeilFxMoveProfiles.getsugaPhase(200+radius)==Phase.GETSUGA_BANKAI&&VeilFxMoveProfiles.getsugaPhase(300+radius)==Phase.GETSUGA_DANGAI,"Getsuga forms independent of size");
            check(VeilFxMoveProfiles.getsugaPhase(1100+radius)==Phase.FULL_GETSUGA_SHIKAI&&VeilFxMoveProfiles.getsugaPhase(1200+radius)==Phase.FULL_GETSUGA_BANKAI&&VeilFxMoveProfiles.getsugaPhase(1300+radius)==Phase.FULL_GETSUGA_DANGAI,"full-power Getsuga form bands");
        }
        for(float invalidProfile:new float[]{0,1,-9,100,400,1000,1400,Float.NaN,Float.POSITIVE_INFINITY})
            check(VeilFxMoveProfiles.getsugaPhase(invalidProfile)==null,"unencoded or invalid Getsuga profile remains original");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.QUINCY_ARROW,.65f)==Phase.QUINCY_ARROW_LIGHT&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.QUINCY_ARROW,1.2f)==Phase.QUINCY_ARROW_HEAVY&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.QUINCY_ARROW,1)==null,"explicit arrow variants");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.REVERSE_HEAL,-.7f)==Phase.REVERSE_SELF&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.REVERSE_HEAL,.7f)==Phase.REVERSE_LINK&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.REVERSE_HEAL,1.4f)==Phase.REVERSE_PULSE&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.REVERSE_HEAL,0)==null,"explicit reverse healing variants");
        var barrierGraph=VeilFxPhaseProjects.empty(Phase.DANKU_BARRIER).graph();
        check(barrierGraph.looping()&&Math.abs(barrierGraph.normalizedAge(65)-barrierGraph.normalizedAge(5))<1e-8,"sustained barrier authored timeline loops beyond first refresh cycle");
        for(var p:List.of(Phase.GETSUGA_SHIKAI,Phase.GETSUGA_BANKAI,Phase.GETSUGA_DANGAI,Phase.FULL_GETSUGA_SHIKAI,Phase.FULL_GETSUGA_BANKAI,Phase.FULL_GETSUGA_DANGAI,Phase.QUINCY_ARROW_LIGHT,Phase.QUINCY_ARROW_HEAVY,Phase.REISHI_GLIDE,Phase.DANKU_BARRIER,Phase.CHIDORI_CONTACT,Phase.REVERSE_PULSE)){
            var originalGraph=VeilFxPhaseProjects.empty(p).graph();
            for(var part:originalGraph.nodes().stream().filter(n->n.renderer().nativePass()).toList()){
                var solo=VeilFxGraphEdits.isolate(originalGraph,part.id());
                check(solo.nodes().stream().filter(n->n.enabled()&&n.renderer().nativePass()).count()==1&&!VeilFxNativeImpactLayers.unmodified(solo,p),"native component isolated "+p+" "+part.id());
            }
        }
        var heldPhases=List.of(Phase.CHIDORI_HAND,Phase.CHIDORI_AWAKENED_HAND,Phase.BOW_DRAW,Phase.BOW_BLUT_DRAW,Phase.BOW_ASCENDED_DRAW,Phase.BOW_ASCENDED_BLUT_DRAW);
        for(var p:heldPhases){
            check(VeilFxMoveProfiles.heldPhase(p.effect,p.sampleScale)==p&&VeilFxNativeImpactLayers.held(p),"held phase route "+p);
            var heldProject=VeilFxPhaseProjects.empty(p);var heldGraph=heldProject.graph();
            VeilFxPhaseProjects.validateStructure(p,heldProject);
            check(VeilFxNativeImpactLayers.unmodified(heldGraph,p),"held defaults "+p);
            check(VeilFxPhaseProjects.decode(p,VeilFxPhaseProjects.encode(p,heldProject)).equals(heldProject),"held roundtrip "+p);
            check(VeilFxMoveProfiles.heldProgress(p.effect,p.sampleScale,.37f)==.37f,"held authoritative charge clock "+p);
            check(VeilFxPhaseProjects.motionForCast(p.spell,VeilFxPhaseProjects.nativeCastPhase(p),null)==null,"held cast variant requires evidence "+p);
            check(VeilFxPhaseProjects.motionForCast(p.spell,VeilFxPhaseProjects.nativeCastPhase(p),p)==p,"held cast variant motion "+p);
            for(var part:heldGraph.nodes().stream().filter(n->n.renderer().nativeHeld()).toList()){
                check(part.attachment()==VeilFxNativeImpactLayers.heldAttachment(p),"held correct grip "+p);
                var solo=VeilFxGraphEdits.isolate(heldGraph,part.id());
                check(solo.nodes().stream().filter(n->n.enabled()&&n.renderer().nativeHeld()).count()==1,"held solo "+part.id());
                var duplicate=VeilFxNativeImpactLayers.add(heldGraph,part.renderer(),part.attachment());
                VeilFxPhaseProjects.validateStructure(p,new VeilFxPhaseProjects.Project(duplicate,heldProject.animation(),true));
            }
            var heldPart=heldGraph.nodes().get(1);
            var wrongHand=VeilFxNativeImpactLayers.heldAttachment(p)==Attachment.MAIN_HAND?Attachment.OFF_HAND:Attachment.MAIN_HAND;
            var wrong=new Node("wrong_hand",null,heldPart.renderer(),wrongHand,Orientation.FIXED,null,Curve.constant(1),Curve.constant(1),Curve.constant(1),Curve.constant(1),Curve.constant(1),1,0,0);
            check(!VeilFxPhaseProjects.supportsAttachment(p,wrong),"reject wrong native grip "+p);
        }
        check(VeilFxMoveProfiles.heldPhase(MagicNetwork.Effect.CHIDORI_CHARGE,-.16f)==Phase.CHIDORI_AWAKENED_HAND&&VeilFxMoveProfiles.heldPhase(MagicNetwork.Effect.CHIDORI_CHARGE,.9f)==Phase.CHIDORI_HAND,"Chidori awakened flag independent of radius");
        check(VeilFxMoveProfiles.heldPhase(MagicNetwork.Effect.QUINCY_BOW,-2.2f)==Phase.BOW_ASCENDED_BLUT_DRAW&&VeilFxMoveProfiles.heldPhase(MagicNetwork.Effect.QUINCY_BOW,.2f)==Phase.BOW_DRAW,"bow draw form and Blut independent");
        check(Math.abs(VeilFxMoveProfiles.heldProgress(MagicNetwork.Effect.QUINCY_BOW,-2.7f,-1)-.5f)<1e-5,"legacy bow progress fallback");
        check(!VeilFxNativeImpactLayers.supports(Phase.FIST_COATING,Renderer.NATIVE_HELD_CORE)&&!VeilFxNativeImpactLayers.supports(Phase.CHIDORI_HAND,Renderer.NATIVE_HELD_ACCENT),"no cross-family or absent held primitive");
        check(VeilFxPhaseProjects.motionForCast(dev.maxmod.Spell.CHIDORI,MagicNetwork.CastPhase.RELEASE,null)==null&&VeilFxPhaseProjects.motionForCast(dev.maxmod.Spell.CHIDORI,MagicNetwork.CastPhase.RELEASE,Phase.CHIDORI_CONTACT)==Phase.CHIDORI_CONTACT,"only actual Chidori contact selects release motion");
        for(var icePhase:List.of(Phase.ICE_LANCE_FLIGHT,Phase.ICE_LANCE_PIN,Phase.FROST_NOVA_RELEASE,Phase.FROST_WARD_FIELD,Phase.GLACIAL_SURGE_RELEASE,Phase.WHITEOUT_RELEASE)){
            check(VeilFxNativeImpactLayers.ice(icePhase)&&VeilFxMoveProfiles.phase(icePhase.effect,icePhase.sampleScale)==icePhase,"independent ice phase "+icePhase);
            var iceProject=VeilFxPhaseProjects.empty(icePhase);
            var iceGraph=iceProject.graph();
            VeilFxPhaseProjects.validateStructure(icePhase,iceProject);
            check(VeilFxNativeImpactLayers.unmodified(iceGraph,icePhase),"untouched crystal geometry "+icePhase);
            check(iceGraph.nodes().size()==(icePhase==Phase.WHITEOUT_RELEASE?4:3),"actual ice subgroups "+icePhase);
            for(int i=1;i<iceGraph.nodes().size();i++){
                var part=iceGraph.nodes().get(i);
                check(VeilFxNativeImpactLayers.iceEmission(icePhase,part.renderer())&&!VeilFxNativeImpactLayers.extraBloom(icePhase,part.renderer()),"ice edits existing selective emission, not a duplicate additive pass");
                var edited=VeilFxGraphEdits.putKey(iceGraph,i,VeilFxGraphEdits.Channel.EMISSIVITY,.5,0);
                check(edited.nodes().get(i).emissiveMultiplier().sample(.5)==0&&!VeilFxNativeImpactLayers.unmodified(edited,icePhase),"ice emission can be disabled independently");
                var changedIce=new VeilFxPhaseProjects.Project(edited,iceProject.animation(),true);
                check(VeilFxPhaseProjects.decode(icePhase,VeilFxPhaseProjects.encode(icePhase,changedIce)).equals(changedIce),"ice emission roundtrip "+icePhase);
            }
        }
        for(var fireballPhase:List.of(Phase.FIREBALL_FLIGHT,Phase.BLACK_FIREBALL_FLIGHT)){
            var fireball=VeilFxPhaseProjects.empty(fireballPhase);
            VeilFxPhaseProjects.validateStructure(fireballPhase,fireball);
            check(fireball.graph().nodes().size()==(fireballPhase==Phase.FIREBALL_FLIGHT?7:5),"fireball original geometry plus applicable native particles");
            check(VeilFxNativeImpactLayers.unmodified(fireball.graph(),fireballPhase),"fireball inherited geometry");
            for(float size:new float[]{.4f,1,1.7f,4.5f}){
                float signed=Math.copySign(size,fireballPhase.sampleScale);
                check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.FIREBALL_SHELL,signed)==fireballPhase,"fireball variant independent of projectile size");
                check(Math.abs(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.FIREBALL_SHELL,signed,MagicNetwork.VisualOrigin.NONE,.75f,fireballPhase,1)-33)<1e-8,"fireball life clock not packet age");
                check(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.FIREBALL_SHELL,-signed,MagicNetwork.VisualOrigin.NONE,.75f,fireballPhase,1)==1,"fireball progress requires matching form");
                check(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.FIREBALL_SHELL,signed,MagicNetwork.VisualOrigin.NONE,-1,fireballPhase,1)==1,"legacy fireball packet age");
                check(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.FIREBALL_SHELL,signed,MagicNetwork.VisualOrigin.NONE,1,fireballPhase,0)<fireballPhase.duration,"fireball final normalized sample bounded");
            }
            check(VeilFxNativeImpactLayers.extraBloom(fireballPhase,Renderer.NATIVE_PASS_SHADER),"fireball flame material supports extra HDR");
            var isolated=VeilFxGraphEdits.isolate(fireball.graph(),"flame_material");
            check(isolated.nodes().stream().filter(n->n.renderer().nativePass()&&n.enabled()).count()==1,"fireball flame material isolation");
            check(VeilFxPhaseProjects.decode(fireballPhase,VeilFxPhaseProjects.encode(fireballPhase,fireball)).equals(fireball),"fireball graph roundtrip");
        }
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.FIREBALL_SHELL,0)==null&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.FIREBALL_SHELL,Float.NaN)==null,"invalid fireball scale stays unbound");
        for(var airPhase:List.of(Phase.HR_PRESSURE_RELEASE,Phase.HR_STEP_RELEASE,Phase.HR_BRACE_RELEASE,Phase.HR_SKYBREAK_RELEASE,Phase.HR_RISING_RELEASE,Phase.HR_CANNON_RELEASE,Phase.HR_COUNTER_RELEASE,Phase.HR_FLASH_RELEASE,Phase.HR_METEOR_DIVE,Phase.HR_WALL_RELEASE,Phase.HR_RUPTURE_RELEASE,Phase.HR_LIMIT_RELEASE,Phase.HR_METEOR_LANDING,Phase.HR_ABSOLUTE_RISE,Phase.HR_ABSOLUTE_STEP)){
            var air=VeilFxPhaseProjects.empty(airPhase);
            check(VeilFxMoveProfiles.phase(airPhase.effect,airPhase.sampleScale)==airPhase,"air phase identity "+airPhase);
            check(VeilFxNativeImpactLayers.unmodified(air.graph(),airPhase),"air original geometry "+airPhase);
            var nativeAir=air.graph().nodes().stream().filter(n->n.renderer().nativePass()).toList();
            check(nativeAir.size()==(airPhase==Phase.HR_BRACE_RELEASE?1:2),"air component count "+airPhase);
            for(var part:nativeAir){
                check(!VeilFxNativeImpactLayers.extraBloom(airPhase,part.renderer()),"air does not expose native HDR "+airPhase);
                if(nativeAir.size()>1){
                    var solo=VeilFxGraphEdits.isolate(air.graph(),part.id());
                    check(solo.nodes().stream().filter(n->n.enabled()&&n.renderer().nativePass()).count()==1,"independent air component "+part.id());
                }
            }
            check(VeilFxPhaseProjects.decode(airPhase,VeilFxPhaseProjects.encode(airPhase,air)).equals(air),"air project roundtrip "+airPhase);
        }
        for(var phase:List.of(Phase.HR_SSS_PRESSURE_RELEASE,Phase.HR_SSS_STEP_RELEASE,Phase.HR_SSS_BRACE_RELEASE,Phase.HR_SSS_SKYBREAK_RELEASE,Phase.HR_SSS_RISING_RELEASE,Phase.HR_SSS_CANNON_RELEASE,Phase.HR_SSS_COUNTER_RELEASE,Phase.HR_SSS_FLASH_RELEASE,Phase.HR_SSS_METEOR_DIVE,Phase.HR_SSS_METEOR_LANDING,Phase.HR_SSS_WALL_RELEASE,Phase.HR_SSS_RUPTURE_RELEASE)){
            var normal=VeilFxMoveProfiles.phase(phase.effect,phase.sampleScale);
            check(normal!=null&&normal!=phase&&normal.spell==phase.spell,"SSS appearance stays separate from normal "+phase);
            check(VeilFxMoveProfiles.origin(phase)==MagicNetwork.VisualOrigin.HR_ABSOLUTE,"SSS preview provenance "+phase);
            check(VeilFxMoveProfiles.taggedPhase(phase.effect,phase.sampleScale,MagicNetwork.VisualOrigin.HR_ABSOLUTE)==phase,"SSS live provenance "+phase);
            check(VeilFxPhaseProjects.motionForCast(phase.spell,VeilFxPhaseProjects.nativeCastPhase(phase),phase)==phase,"SSS observed cast motion "+phase);
            check(VeilFxPhaseProjects.motionForCast(phase.spell,VeilFxPhaseProjects.nativeCastPhase(phase),null)==normal,"untagged cast retains normal motion "+phase);
            var project=VeilFxPhaseProjects.empty(phase);
            var parts=project.graph().nodes().stream().filter(n->n.renderer().nativePass()).toList();
            check(parts.size()==3&&parts.stream().anyMatch(n->n.renderer()==Renderer.NATIVE_PASS_ACCENT),"SSS extra shell has separate layer "+phase);
            for(var part:parts){
                check(!VeilFxNativeImpactLayers.extraBloom(phase,part.renderer()),"SSS air has no emission");
                check(VeilFxGraphEdits.isolate(project.graph(),part.id()).nodes().stream().filter(n->n.enabled()&&n.renderer().nativePass()).count()==1,"SSS layer isolation");
            }
            check(VeilFxPhaseProjects.decode(phase,VeilFxPhaseProjects.encode(phase,project)).equals(project),"SSS independent project roundtrip "+phase);
        }
        for(var windPhase:List.of(Phase.AIR_BARRIER_FRONT,Phase.AIR_BARRIER_SHELL,Phase.AIR_VORTEX_HEAD,Phase.MEGA_TORNADO_CHARGE)){
            var windProject=VeilFxPhaseProjects.empty(windPhase);
            var windGraph=windProject.graph();
            check(VeilFxMoveProfiles.phase(windPhase.effect,windPhase.sampleScale)==windPhase,"wind phase dispatch "+windPhase);
            check(VeilFxNativeImpactLayers.unmodified(windGraph,windPhase),"wind inherited geometry "+windPhase);
            check(windGraph.nodes().stream().filter(n->n.renderer().nativePass()).count()==3,"two original wind components plus material "+windPhase);
            for(var part:windGraph.nodes().stream().filter(n->n.renderer().nativePass()).toList()){
                var solo=VeilFxGraphEdits.isolate(windGraph,part.id());
                check(!VeilFxNativeImpactLayers.unmodified(solo,windPhase),"wind component independent "+part.id());
                check(solo.nodes().stream().filter(n->n.enabled()&&n.renderer().nativePass()).count()==1,"wind solo "+part.id());
            }
            check(VeilFxPhaseProjects.decode(windPhase,VeilFxPhaseProjects.encode(windPhase,windProject)).equals(windProject),"wind project roundtrip "+windPhase);
            if(windPhase!=Phase.MEGA_TORNADO_CHARGE)
                check(windGraph.looping()&&Math.abs(windGraph.normalizedAge(65)-windGraph.normalizedAge(5))<1e-8,"persistent wind authoring loop "+windPhase);
        }
        for(float size:new float[]{.1f,.6f,1,4}){
            check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.WIND_BARRIER,size)==Phase.AIR_BARRIER_FRONT&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.WIND_BARRIER,-size)==Phase.AIR_BARRIER_SHELL,"wind barrier sign not size");
        }
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.WIND_BARRIER,0)==null&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.WIND_HEAD,1)==null&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.MEGA_WIND_CHARGE,Float.NaN)==null,"invalid wind variants stay original");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.WIND_FUNNEL,5)==null&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.WIND_GUST,1)==null&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.WIND_STEP,1)==null,"shared wind emissions not guessed");
        check(Math.abs(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.MEGA_WIND_CHARGE,.75f,MagicNetwork.VisualOrigin.NONE,-1,Phase.MEGA_TORNADO_CHARGE,2)-45)<1e-8,"mega wind uses authoritative charge fraction");
        check(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.MEGA_WIND_CHARGE,1,MagicNetwork.VisualOrigin.NONE,-1,Phase.MEGA_TORNADO_CHARGE,2)<60,"mega wind endpoint bounded");
        var funnelPhases=List.of(Phase.TORNADO_TRAVEL,Phase.TRI_TORNADO_TRAVEL,Phase.MEGA_TORNADO_TRAVEL,Phase.COLLAPSE_FUNNEL);
        for(var funnelPhase:funnelPhases){
            var tag=VeilFxMoveProfiles.origin(funnelPhase);
            for(float size:new float[]{.5f,2,8.4f,33,45})
                check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.WIND_FUNNEL,size,tag)==funnelPhase,"funnel identity independent of awakened/accessory size "+funnelPhase);
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.WIND_GUST,1,tag)==null,"reject mismatched wind provenance");
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.WIND_FUNNEL,Float.NaN,tag)==null,"reject invalid funnel size");
            check(Math.abs(VeilFxMoveProfiles.authoredAge(funnelPhase.effect,2,tag,.75f,funnelPhase,1)-funnelPhase.duration*.75)<1e-8,"actual funnel lifetime clock "+funnelPhase);
            check(VeilFxMoveProfiles.authoredAge(funnelPhase.effect,2,tag,1,funnelPhase,0)<funnelPhase.duration,"bounded funnel final frame");
        }
        for(var contact:List.of(Phase.AIR_FIST_IMPACT,Phase.AIR_BARRIER_IMPACT,Phase.AIR_WALK_RING,Phase.WIND_STEP_RING)){
            var tag=VeilFxMoveProfiles.origin(contact);
            check(VeilFxMoveProfiles.taggedPhase(contact.effect,1,tag)==contact,"shared wind contact/step identity "+contact);
            var graph=VeilFxPhaseProjects.empty(contact).graph();
            long count=graph.nodes().stream().filter(n->n.renderer().nativePass()).count();
            check(count==(contact.effect==MagicNetwork.Effect.WIND_GUST?4:2),"contact and foot ring native group count");
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.WIND_FUNNEL,1,tag)==null,"contact cannot drive funnel");
        }
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.WIND_FUNNEL,1,MagicNetwork.VisualOrigin.NONE)==null,"legacy wind remains unbound");
        for(var pressurePhase:List.of(Phase.COLLAPSE_CHARGE,Phase.COLLAPSE_BURST,Phase.COLLAPSE_ECHO,Phase.TEMPEST_SECONDARY,Phase.SOUNDWAVE_PULSE)){
            var tag=VeilFxMoveProfiles.origin(pressurePhase);
            var graph=VeilFxPhaseProjects.empty(pressurePhase).graph();
            check(VeilFxMoveProfiles.taggedPhase(pressurePhase.effect,pressurePhase.sampleScale,tag)==pressurePhase,"pressure provenance "+pressurePhase);
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.WIND_FUNNEL,1,tag)==null,"pressure cannot affect funnel");
            check(VeilFxMoveProfiles.taggedPhase(pressurePhase.effect,0,tag)==null,"zero pressure is not a phase");
            check(graph.nodes().stream().filter(n->n.renderer().nativePass()).count()==5,"three native pressure bands plus art and material");
            for(var part:graph.nodes().stream().filter(n->n.renderer().nativePass()).toList()){
                var solo=VeilFxGraphEdits.isolate(graph,part.id());
                check(!VeilFxNativeImpactLayers.unmodified(solo,pressurePhase),"pressure band solo "+part.id());
            }
        }
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.WIND_PRESSURE_SPHERE,1)==null,"untagged pressure remains original");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.WIND_PRESSURE_SPHERE,-1,MagicNetwork.VisualOrigin.TEMPEST_SECONDARY)==null,"invalid secondary sign");
        check(Math.abs(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.WIND_PRESSURE_SPHERE,-8,MagicNetwork.VisualOrigin.ATMOSPHERIC_COLLAPSE,.5f,Phase.COLLAPSE_CHARGE,1)-35)<1e-8,"collapse charge uses actual phase clock");
        check(Math.abs(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.WIND_PRESSURE_SPHERE,8,MagicNetwork.VisualOrigin.ATMOSPHERIC_COLLAPSE,.5f,Phase.COLLAPSE_BURST,1)-10)<1e-8,"collapse burst uses actual phase clock");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.JET_STREAM_CURRENT,2)==Phase.JET_STREAM_STANDARD&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.JET_STREAM_CURRENT,-2)==Phase.JET_STREAM_ADVANCED,"Jet Stream form selection by sign");
        check(VeilFxPhaseProjects.empty(Phase.JET_STREAM_STANDARD).graph().nodes().stream().filter(n->n.renderer().nativePass()).count()==1,"standard current has one native layer");
        check(VeilFxPhaseProjects.empty(Phase.JET_STREAM_ADVANCED).graph().nodes().stream().filter(n->n.renderer().nativePass()).count()==2,"advanced current has two native layers");
        check(VeilFxNativeImpactLayers.defaults(Phase.UPDRAFT_COLUMN).size()==2&&VeilFxNativeImpactLayers.supports(Phase.UPDRAFT_COLUMN,Renderer.NATIVE_PASS_ART)&&VeilFxNativeImpactLayers.windMaterial(Phase.UPDRAFT_COLUMN),"Updraft binds artwork and actual wind material");
        for(var spatialPhase:List.of(Phase.SPATIAL_FOLD_APERTURES,Phase.RIFT_ANCHOR_MARK,Phase.SPATIAL_SHEAR_RELEASE,Phase.RIFT_GATE_OPEN,Phase.RIFT_GATE_ARRIVAL)){
            var project=VeilFxPhaseProjects.empty(spatialPhase);
            var graph=project.graph();
            int expected=switch(spatialPhase){case RIFT_GATE_OPEN,SPATIAL_SHEAR_RELEASE->3;case RIFT_GATE_ARRIVAL->1;default->2;};
            check(graph.nodes().stream().filter(n->n.renderer().nativePass()).count()==expected,"spatial native component count "+spatialPhase);
            check(VeilFxNativeImpactLayers.unmodified(graph,spatialPhase),"spatial original route "+spatialPhase);
            for(var part:graph.nodes().stream().filter(n->n.renderer().nativePass()).toList()){
                check(VeilFxNativeImpactLayers.spatialEmission(spatialPhase,part.renderer()),"spatial material emission "+part.id());
                if(expected>1)check(!VeilFxNativeImpactLayers.unmodified(VeilFxGraphEdits.isolate(graph,part.id()),spatialPhase),"spatial native solo "+part.id());
            }
            check(VeilFxPhaseProjects.decode(spatialPhase,VeilFxPhaseProjects.encode(spatialPhase,project)).equals(project),"spatial project roundtrip");
        }
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.SPATIAL_FOLD,1,MagicNetwork.VisualOrigin.SPATIAL_FOLD)==Phase.SPATIAL_FOLD_APERTURES&&VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.SPATIAL_FOLD,1,MagicNetwork.VisualOrigin.RIFT_GATE_ARRIVAL)==Phase.RIFT_GATE_ARRIVAL,"fold and arrival have independent provenance");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.SPATIAL_FOLD,1)==null&&VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.SPATIAL_GATE,0,MagicNetwork.VisualOrigin.RIFT_GATE_OPEN)==null,"legacy fold and gate stop remain unbound");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.SPATIAL_GATE,1,MagicNetwork.VisualOrigin.RIFT_GATE_ARRIVAL)==null,"reject mismatched spatial provenance");
        check(Math.abs(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.SPATIAL_GATE,1,MagicNetwork.VisualOrigin.RIFT_GATE_OPEN,.75f,Phase.RIFT_GATE_OPEN,0)-90)<1e-8,"gate timeline follows actual six second lifetime");
        var frostWardGraph=VeilFxPhaseProjects.empty(Phase.FROST_WARD_FIELD).graph();
        check(frostWardGraph.looping()&&Math.abs(frostWardGraph.normalizedAge(65)-frostWardGraph.normalizedAge(5))<1e-8,"persistent ward authoring loops across repeated packets");
        check(!VeilFxNativeImpactLayers.iceEmission(Phase.FROST_NOVA_RELEASE,Renderer.NATIVE_PASS_ACCENT)&&!VeilFxNativeImpactLayers.iceEmission(Phase.FIST_COATING,Renderer.NATIVE_HAND_WRAP),"ice bloom controls limited to emitted groups");
        for(Phase phase:Phase.values())if(VeilFxNativeImpactLayers.passes(phase)){
            var origin=VeilFxMoveProfiles.origin(phase);
            if(phase.effect==MagicNetwork.Effect.CLOSED_DOMAIN){
                for(double height:new double[]{-63.1,0.9,64.9,319.9}){
                    double stage=height+VeilFxMoveProfiles.shrineSampleStage(phase)-height;
                    check(VeilFxMoveProfiles.shrinePhase(phase.sampleScale,stage,0,-6.4)==phase,"full Shrine stage mapping "+phase);
                }
                check(VeilFxMoveProfiles.shrinePhase(phase.sampleScale,1,0,-3.2)==null,"ordinary Shrine stays unbound");
                check(VeilFxMoveProfiles.shrinePhase(-phase.sampleScale,2,0,-6.4)==null,"Infinite Void stays unbound");
                check(VeilFxMoveProfiles.shrinePhase(0,2,0,-6.4)==null,"stop frame stays unbound");
            }else check((origin==MagicNetwork.VisualOrigin.NONE?VeilFxMoveProfiles.phase(phase.effect,phase.sampleScale):VeilFxMoveProfiles.taggedPhase(phase.effect,phase.sampleScale,origin))==phase,"distinct native pass mapping "+phase);
            if(origin!=MagicNetwork.VisualOrigin.NONE){
                if(VeilFxMoveProfiles.heavenlySupreme(phase)){
                    var ordinary=VeilFxMoveProfiles.phase(phase.effect,phase.sampleScale);
                    check(ordinary!=null&&ordinary!=phase&&ordinary.spell==phase.spell,"untagged physical effect selects ordinary counterpart "+phase);
                    check(VeilFxMoveProfiles.taggedPhase(phase.effect,Float.NaN,origin)==null,"invalid SSS scale");
                    check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM,phase.sampleScale,origin)==null,"unrelated effect cannot select SSS phase");
                }else if(origin==MagicNetwork.VisualOrigin.BALA_INCOMPLETE||origin==MagicNetwork.VisualOrigin.BALA_REBIRTH||origin==MagicNetwork.VisualOrigin.BALA_STORM
                        ||origin.transformedGran()||origin.transformedDoble()&&phase.effect==MagicNetwork.Effect.CERO_DOBLE){
                    Phase ordinary=switch(phase.effect){
                        case BALA->Phase.BALA_FLIGHT;
                        case GRAN_CHARGE->Phase.GRAN_CHARGE;
                        case GRAN_CERO->Phase.GRAN_RELEASE;
                        case CERO_DOBLE->phase.sampleScale<0?Phase.DOBLE_RED:Phase.DOBLE_ORANGE;
                        default->throw new AssertionError("Unexpected Hollow fallback "+phase);
                    };
                    check(VeilFxMoveProfiles.phase(phase.effect,phase.sampleScale)==ordinary,
                            "Untagged Hollow effect retains exact ordinary phase "+phase);
                }else if(origin==MagicNetwork.VisualOrigin.CAJA_SUPREME){
                    check(VeilFxMoveProfiles.phase(phase.effect,phase.sampleScale)==Phase.CAJA_HOLLOW_BIND,"Ordinary Caja remains unmodified");
                }else if(origin==MagicNetwork.VisualOrigin.CERO_OSCURAS){
                    check(VeilFxMoveProfiles.phase(phase.effect,phase.sampleScale)==(phase==Phase.OSCURAS_CHARGE?Phase.SUDO_CERO_CHARGE:Phase.SUDO_CERO_RELEASE),"Oscuras remains distinct from untagged Incomplete Cero");
                }else check(VeilFxMoveProfiles.phase(phase.effect,phase.sampleScale)==null,"untagged shared effect remains unbound "+phase);
                check(Math.abs(VeilFxMoveProfiles.authoredAge(phase.effect,phase.sampleScale,origin,.25f,phase,0)-phase.duration*.25)<1e-8,"tagged authored clock "+phase);
            }
            var p=VeilFxPhaseProjects.empty(phase);
            check(VeilFxNativeImpactLayers.unmodified(p.graph(),phase),"pass defaults "+phase);
            check(VeilFxPhaseProjects.decode(phase,VeilFxPhaseProjects.encode(phase,p)).equals(p),"pass project roundtrip "+phase);
        }
        var front=dev.maxmod.GranReyPose.leg(true,1);
        var rear=dev.maxmod.GranReyPose.leg(false,1);
        var knee=front.point(new net.minecraft.world.phys.Vec3(0,.375,0));
        var foot=front.point(new net.minecraft.world.phys.Vec3(0,.75,0));
        check(knee.z<-.30&&foot.y-knee.y>.36,"Gran Rey front knee raised, shin vertical");
        var rearKnee=rear.point(new net.minecraft.world.phys.Vec3(0,.375,0));
        var rearFoot=rear.point(new net.minecraft.world.phys.Vec3(0,.75,0));
        check(rearKnee.y>.34&&rearFoot.z-rearKnee.z>.36,"Gran Rey rear knee down, shin folded back");
        check(dev.maxmod.GranReyPose.drop(0)==0&&dev.maxmod.GranReyPose.drop(1)>.20,"Kneeling root height from virtual foot clearance");
        for(var phase:List.of(Phase.RUPTURE_OPEN,Phase.RUPTURE_STABLE,Phase.RUPTURE_CLOSE)){
            var origin=VeilFxMoveProfiles.origin(phase);
            check(origin.rupture()&&origin.garganta()&&VeilFxMoveProfiles.taggedPhase(phase.effect,1,origin)==phase,"Independent Spatial Rupture provenance");
            check(VeilFxMoveProfiles.taggedPhase(phase.effect,0,origin)==null&&VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.CERO,1,origin)==null,"Reject unrelated or invalid rupture payload");
            check(VeilFxNativeImpactLayers.defaults(phase).size()==3,"Rupture has separate depth, folds and luminous seam");
        }
        check(VeilFxNativeImpactLayers.splitMask(15)==7&&VeilFxNativeImpactLayers.splitMask(1)==7&&VeilFxNativeImpactLayers.splitMask(2)==1&&VeilFxNativeImpactLayers.splitMask(4)==2&&VeilFxNativeImpactLayers.splitMask(8)==4,"aggregate and isolated primitive masks");
        for(var splitPhase:Phase.values())if(VeilFxNativeImpactLayers.splitSpatial(splitPhase)){
            var current=VeilFxPhaseProjects.empty(splitPhase);
            var graph=current.graph();
            var parts=graph.nodes().stream().filter(n->n.renderer()==Renderer.NATIVE_PASS_CORE||n.renderer()==Renderer.NATIVE_PASS_PROCEDURAL_DETAIL||n.renderer()==Renderer.NATIVE_PASS_ACCENT).toList();
            check(parts.size()>=2&&graph.nodes().stream().noneMatch(n->n.renderer()==Renderer.NATIVE_PASS_SPATIAL),"new projects expose actual parts "+splitPhase);
            var combined=graph;
            for(int i=combined.nodes().size()-1;i>=0;i--)if(parts.contains(combined.nodes().get(i)))combined=VeilFxGraphEdits.removeNode(combined,i);
            combined=VeilFxNativeImpactLayers.add(combined,Renderer.NATIVE_PASS_SPATIAL);
            int at=combined.nodes().size()-1;
            check(VeilFxNativeImpactLayers.unmodified(VeilFxGraphEdits.reorder(combined,at,1),splitPhase),"untouched legacy aggregate retains original draw route "+splitPhase);
            combined=VeilFxGraphEdits.rename(combined,at,"custom_original");
            combined=VeilFxGraphEdits.putKey(combined,at,VeilFxGraphEdits.Channel.OPACITY,.4,.35);
            combined=VeilFxGraphEdits.putKey(combined,at,VeilFxGraphEdits.Channel.YAW,.8,42);
            var hiddenNodes=new java.util.ArrayList<>(combined.nodes());
            var before=hiddenNodes.get(at);
            hiddenNodes.set(at,before.withNativeLook(before.nativeLook().with(0,0x8844ff)).withEnabled(false));
            combined=new VeilFxGraph(combined.id(),combined.schemaVersion(),combined.durationTicks(),combined.looping(),hiddenNodes);
            var original=combined.nodes().get(at);
            var combinedProject=new VeilFxPhaseProjects.Project(combined,current.animation(),false);
            var legacyJson=com.google.gson.JsonParser.parseString(VeilFxPhaseProjects.encode(splitPhase,combinedProject)).getAsJsonObject();
            legacyJson.addProperty("schema",6);
            var decoded=VeilFxPhaseProjects.decode(splitPhase,legacyJson.toString());
            VeilFxPhaseProjects.validateStructure(splitPhase,decoded);
            check(decoded.equals(combinedProject),"schema 6 aggregate remains intact "+splitPhase);
            var separated=VeilFxNativeImpactLayers.splitCombined(decoded.graph(),splitPhase,at);
            check(separated.nodes().size()==combined.nodes().size()+parts.size()-1,"split count "+splitPhase);
            check(separated.nodes().get(at).id().equals("custom_original"),"preserve authored ID");
            for(int i=0;i<parts.size();i++){
                var n=separated.nodes().get(at+i);
                check(n.renderer()==parts.get(i).renderer()&&n.opacity().equals(original.opacity())&&n.spatialCurves().equals(original.spatialCurves())&&n.nativeLook().equals(original.nativeLook())&&n.window().equals(original.window())&&n.enabled()==original.enabled(),"inherit original channels "+splitPhase);
            }
            var converted=new VeilFxPhaseProjects.Project(separated,current.animation(),false);
            VeilFxPhaseProjects.validateStructure(splitPhase,converted);
            check(VeilFxPhaseProjects.decode(splitPhase,VeilFxPhaseProjects.encode(splitPhase,converted)).equals(converted),"split project roundtrip "+splitPhase);
            var deleted=new VeilFxPhaseProjects.Project(VeilFxGraphEdits.removeNode(decoded.graph(),at),current.animation(),false);
            check(VeilFxPhaseProjects.decode(splitPhase,VeilFxPhaseProjects.encode(splitPhase,deleted)).equals(deleted),"deleted original stays deleted "+splitPhase);
        }
        var saturated=VeilFxPhaseProjects.empty(Phase.GRAN_CHARGE).graph();
        saturated=VeilFxNativeImpactLayers.add(saturated,Renderer.NATIVE_PASS_SPATIAL);
        while(saturated.nodes().stream().filter(n->n.renderer().nativeImpact()).count()<VeilFxNativeImpactLayers.MAX_LAYERS)saturated=VeilFxNativeImpactLayers.add(saturated,Renderer.NATIVE_PASS_CORE);
        final var fullNative=saturated;
        invalid(()->VeilFxNativeImpactLayers.splitCombined(fullNative,Phase.GRAN_CHARGE,4));
        for(Phase phase:Phase.values())if(VeilFxNativeImpactLayers.vasto(phase)){
            var project=VeilFxPhaseProjects.empty(phase);var graph=project.graph();
            check(VeilFxNativeImpactLayers.unmodified(graph,phase),"native Vasto defaults "+phase);
            check(graph.nodes().size()==1+VeilFxNativeImpactLayers.defaults(phase).size(),"Vasto native layer count");
            check(VeilFxPhaseProjects.decode(phase,VeilFxPhaseProjects.encode(phase,project)).equals(project),"Vasto v6 roundtrip");
            var edited=VeilFxGraphEdits.putKey(graph,1,VeilFxGraphEdits.Channel.OPACITY,.5,0);
            check(!VeilFxNativeImpactLayers.unmodified(edited,phase),"Vasto edited adapter");
        }
        check(VeilFxPoseClip.Joint.vanilla().length==6&&VeilFxPoseClip.Joint.heianArms().length==4,"Heian additional joints isolated from vanilla rig");
        var heianBase=VeilFxPhaseProjects.empty(Phase.HEIAN_MANTLE);
        var heianClip=heianBase.animation().put(new VeilFxPoseClip.Key(VeilFxPoseClip.Joint.HEIAN_RIGHT_SHOULDER,VeilFxPoseClip.Axis.PITCH,0,20))
                .put(new VeilFxPoseClip.Key(VeilFxPoseClip.Joint.HEIAN_RIGHT_ELBOW,VeilFxPoseClip.Axis.ROLL,1,-15));
        var heianProject=new VeilFxPhaseProjects.Project(heianBase.graph(),heianClip,true);
        VeilFxPhaseProjects.validateStructure(Phase.HEIAN_MANTLE,heianProject);
        check(VeilFxPhaseProjects.decode(Phase.HEIAN_MANTLE,VeilFxPhaseProjects.encode(Phase.HEIAN_MANTLE,heianProject)).equals(heianProject),"Heian additional joint project roundtrip");
        check(heianClip.sampler().resolve(VeilFxPoseClip.Joint.HEIAN_RIGHT_SHOULDER,VeilFxPoseClip.Axis.PITCH,.5,10)==30,"Heian shoulder additive motion");
        invalid(()->VeilFxPhaseProjects.validateStructure(Phase.FIST_DELAYED,new VeilFxPhaseProjects.Project(VeilFxPhaseProjects.empty(Phase.FIST_DELAYED).graph(),heianClip,true)));
        for(var shaderPhase:Phase.values())if(VeilFxNativeImpactLayers.shaderPass(shaderPhase)){
            var freshShader=VeilFxPhaseProjects.empty(shaderPhase);
            var graphShader=freshShader.graph();
            int shaderIndex=-1;for(int i=0;i<graphShader.nodes().size();i++)if(graphShader.nodes().get(i).renderer()==Renderer.NATIVE_PASS_SHADER){shaderIndex=i;break;}
            check(shaderIndex>=0,"shader exists in "+shaderPhase);
            var shaderNode=graphShader.nodes().get(shaderIndex);
            check(shaderNode.renderer()==Renderer.NATIVE_PASS_SHADER,"native shader layer in "+shaderPhase);
            check(VeilFxNativeImpactLayers.extraBloomStrength(shaderNode,.5)==0,"unmodified shader adds no emission");
            var boostGraph=VeilFxGraphEdits.setCurveValue(graphShader,shaderIndex,VeilFxGraphEdits.Channel.EMISSIVITY,4);
            var boostNode=boostGraph.nodes().get(shaderIndex);
            check(VeilFxNativeImpactLayers.extraBloomStrength(boostNode,.5)==3,"authored glow is additive over inherited baseline");
            check(VeilFxNativeImpactLayers.extraBloomStrength(boostNode.withEnabled(false),.5)==0,"hidden shader has no extra emission");
            var beforeShader=VeilFxGraphEdits.removeNode(graphShader,shaderIndex);
            var oldProject=new VeilFxPhaseProjects.Project(beforeShader,freshShader.animation(),false);
            var schema7=com.google.gson.JsonParser.parseString(VeilFxPhaseProjects.encode(shaderPhase,oldProject)).getAsJsonObject();
            schema7.addProperty("schema",7);
            var upgraded=VeilFxPhaseProjects.decode(shaderPhase,schema7.toString());
            VeilFxPhaseProjects.validateStructure(shaderPhase,upgraded);
            check(upgraded.graph().equals(graphShader)&&!upgraded.originalVisible(),"implicit material restored in legacy project without changing original visibility "+shaderPhase);
            check(VeilFxPhaseProjects.decode(shaderPhase,VeilFxPhaseProjects.encode(shaderPhase,oldProject)).equals(oldProject),"schema 8 shader deletion remains deleted");
            var noSpatial=beforeShader;
            for(int i=noSpatial.nodes().size()-1;i>=0;i--)
                if(noSpatial.nodes().get(i).renderer()==Renderer.NATIVE_PASS_SPATIAL)
                    noSpatial=VeilFxGraphEdits.removeNode(noSpatial,i);
            var restored=VeilFxNativeImpactLayers.migrateShader(noSpatial,shaderPhase);
            check(restored.nodes().stream().noneMatch(n->n.renderer()==Renderer.NATIVE_PASS_SPATIAL),"shader migration does not restore deleted spatial nodes");
        }
        var windHandProject=VeilFxPhaseProjects.empty(Phase.AIR_FIST_COATING);
        var windHandGraph=windHandProject.graph();
        check(VeilFxNativeImpactLayers.windHand(Phase.AIR_FIST_COATING)&&!VeilFxNativeImpactLayers.hand(Phase.AIR_FIST_COATING),"Air Fist does not select Divergent Fist renderer");
        check(windHandGraph.looping()&&VeilFxNativeImpactLayers.unmodified(windHandGraph,Phase.AIR_FIST_COATING),"Air Fist original currents loop");
        check(windHandGraph.nodes().stream().filter(n->n.renderer().nativeHand()).count()==4,"Air Fist two currents per hand");
        for(var part:windHandGraph.nodes().stream().filter(n->n.renderer().nativeHand()).toList()){
            check(VeilFxPhaseProjects.supportsAttachment(Phase.AIR_FIST_COATING,part),"Air Fist accepts its native hand anchors");
            var isolated=VeilFxGraphEdits.isolate(windHandGraph,part.id());
            check(isolated.nodes().stream().filter(n->n.enabled()&&n.renderer().nativeHand()).count()==1&&!VeilFxNativeImpactLayers.unmodified(isolated,Phase.AIR_FIST_COATING),"Air Fist independent current");
        }
        VeilFxPhaseProjects.validateStructure(Phase.AIR_FIST_COATING,windHandProject);
        check(VeilFxPhaseProjects.decode(Phase.AIR_FIST_COATING,VeilFxPhaseProjects.encode(Phase.AIR_FIST_COATING,windHandProject)).equals(windHandProject),"Air Fist project roundtrip");
        for(var limbPhase:List.of(Phase.JET_STREAM_LIMBS,Phase.JET_STREAM_STORM_LIMBS)){
            var project=VeilFxPhaseProjects.empty(limbPhase);
            var graph=project.graph();
            int expected=limbPhase==Phase.JET_STREAM_STORM_LIMBS?3:2;
            check(graph.looping()&&VeilFxNativeImpactLayers.unmodified(graph,limbPhase),"Jet limb current baseline");
            for(var attachment:List.of(Attachment.RIGHT_ARM,Attachment.LEFT_ARM,Attachment.RIGHT_LEG,Attachment.LEFT_LEG)){
                var parts=graph.nodes().stream().filter(n->n.renderer().nativeLimb()&&n.attachment()==attachment).toList();
                check(parts.size()==expected,"Jet currents per posed limb "+attachment);
                for(var part:parts){
                    check(VeilFxPhaseProjects.supportsAttachment(limbPhase,part)&&!VeilFxPhaseProjects.supportsAttachment(Phase.AIR_FIST_COATING,part),"limb current phase and attachment isolation");
                    var solo=VeilFxGraphEdits.isolate(graph,part.id());
                    check(!VeilFxNativeImpactLayers.unmodified(solo,limbPhase)&&solo.nodes().stream().filter(n->n.enabled()&&n.renderer().nativeLimb()).count()==1,"limb solo");
                }
                var restored=VeilFxNativeImpactLayers.add(graph,Renderer.NATIVE_LIMB_PRIMARY,attachment);
                check(restored.nodes().size()==graph.nodes().size()+1,"restore native limb component");
            }
            check(VeilFxNativeImpactLayers.supports(limbPhase,Renderer.NATIVE_LIMB_STORM)==(expected==3),"storm current only on Tempest");
            VeilFxPhaseProjects.validateStructure(limbPhase,project);
            check(VeilFxPhaseProjects.decode(limbPhase,VeilFxPhaseProjects.encode(limbPhase,project)).equals(project),"limb project roundtrip");
        }
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.JET_STREAM_CURRENT,1)==Phase.JET_STREAM_STANDARD&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.JET_STREAM_CURRENT,-1)==Phase.JET_STREAM_ADVANCED,"world current dispatch independent of limb tracks");
        var castOnlyPhases=List.of(Phase.AIR_GUST_CAST,Phase.AIR_VORTEX_CAST,Phase.TORNADO_CAST,Phase.TRI_TORNADO_CAST,Phase.MEGA_TORNADO_CAST,Phase.UPDRAFT_CAST,Phase.RIFT_ANCHOR_CAST,Phase.RIFT_GATE_CAST);
        for(var cast:castOnlyPhases){
            var project=VeilFxPhaseProjects.empty(cast);
            check(VeilFxMoveProfiles.castOnly(cast)&&VeilFxPhaseProjects.hasNativeMotion(cast),"native cast-only track "+cast);
            check(VeilFxPhaseProjects.motionForCast(cast.spell,MagicNetwork.CastPhase.START,null)==cast,"cast-only track uses actual start pose "+cast);
            check(VeilFxPhaseProjects.motionForCast(cast.spell,MagicNetwork.CastPhase.CHARGE,null)==null,"no fabricated charge pose "+cast);
            check(VeilFxMoveProfiles.phase(cast.effect,cast.sampleScale)!=cast,"visual packets never select cast-only track");
            check(project.graph().nodes().size()==1&&!project.graph().looping(),"cast-only track has no invented native VFX");
            check(cast.duration==(cast==Phase.RIFT_ANCHOR_CAST||cast==Phase.RIFT_GATE_CAST?28:17),"actual model cast animation duration");
            VeilFxPhaseProjects.validateStructure(cast,project);
            check(VeilFxPhaseProjects.decode(cast,VeilFxPhaseProjects.encode(cast,project)).equals(project),"cast-only project roundtrip");
        }
        check(VeilFxPhaseProjects.motionForCast(Spell.SPATIAL_FOLD,MagicNetwork.CastPhase.START,null)==Phase.SPATIAL_FOLD_APERTURES,"native fold motion");
        check(VeilFxPhaseProjects.motionForCast(Spell.SPATIAL_SHEAR,MagicNetwork.CastPhase.START,null)==Phase.SPATIAL_SHEAR_RELEASE,"native shear motion");
        check(VeilFxPhaseProjects.nativeCastPhase(Phase.RIFT_GATE_ARRIVAL)==null&&VeilFxPhaseProjects.nativeCastPhase(Phase.RIFT_GATE_OPEN)==null,"arrival and long gate visual do not replay opening pose");
        check(VeilFxPhaseProjects.nativeCastPhase(Phase.MEGA_TORNADO_CHARGE)==null&&VeilFxPhaseProjects.nativeCastPhase(Phase.TORNADO_TRAVEL)==null,"long funnel effects remain separate from initial cast motion");
        for(var water:List.of(Phase.TIDAL_WAVE_ORDINARY,Phase.TIDAL_WAVE_LIQUID,Phase.TIDAL_WAVE_VAPOR,Phase.WATERLUNG_TRAIL,Phase.OCEAN_PATH_DRAW,Phase.OCEAN_PATH_LIQUID,Phase.OCEAN_PATH_VAPOR,Phase.WATER_PILLAR_SECONDARY,Phase.WATER_PILLAR_CLOUD)){
            var origin=VeilFxMoveProfiles.origin(water);
            check(VeilFxMoveProfiles.taggedPhase(water.effect,water.sampleScale,origin)==water,"water producer identity "+water);
            check(VeilFxMoveProfiles.taggedPhase(water.effect,Float.NaN,origin)==null,"invalid water scale");
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM,water.sampleScale,origin)==null,"mismatched water tag");
            check(VeilFxMoveProfiles.phase(water.effect,water.sampleScale)==null,"untagged shared water effects unchanged");
            var project=VeilFxPhaseProjects.empty(water);
            var material=water==Phase.WATER_PILLAR_CLOUD?Renderer.NATIVE_PASS_STEAM_MATERIAL:Renderer.NATIVE_PASS_WATER_MATERIAL;
            check(VeilFxNativeImpactLayers.supports(water,material),"actual water material");
            check(VeilFxNativeImpactLayers.unmodified(project.graph(),water),"native water unchanged");
            check(VeilFxPhaseProjects.decode(water,VeilFxPhaseProjects.encode(water,project)).equals(project),"water roundtrip");
        }
        check(VeilFxMoveProfiles.platformAge(150,300,60)==30,"configured platform lifetime clock");
        check(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.TIDAL_WALL,6,MagicNetwork.VisualOrigin.TIDAL_WAVE_LIQUID,.5f,Phase.TIDAL_WAVE_LIQUID,0)==14.5,"normalized tidal travel");
        for(var fire:List.of(Phase.FIREBALL_BLACK_CHARGE,Phase.FIREBALL_IMPACT,Phase.BLACK_FIREBALL_IMPACT)){
            var origin=VeilFxMoveProfiles.origin(fire);
            check(VeilFxMoveProfiles.taggedPhase(fire.effect,fire.sampleScale,origin)==fire,"actual Fireball charge/impact identity");
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM,fire.sampleScale,origin)==null,"unrelated Fireball origin rejected");
            check(VeilFxMoveProfiles.phase(fire.effect,fire.sampleScale)==null,"untagged shared fire effects unchanged");
            var project=VeilFxPhaseProjects.empty(fire);
            check(VeilFxNativeImpactLayers.unmodified(project.graph(),fire),"original fireball phase layers");
            check(VeilFxNativeImpactLayers.supports(fire,Renderer.NATIVE_PASS_SHADER),"native flame material");
            check(VeilFxNativeImpactLayers.defaults(fire).size()==(fire==Phase.FIREBALL_BLACK_CHARGE?1:6),"actual native phase count");
            check(VeilFxPhaseProjects.decode(fire,VeilFxPhaseProjects.encode(fire,project)).equals(project),"fireball charge/impact roundtrip");
        }
        check(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.BLACK_BURN,-.85f,MagicNetwork.VisualOrigin.FIREBALL_BLACK_CHARGE,.5f,Phase.FIREBALL_BLACK_CHARGE,0)==12,"normalized black charge");
        for(var terrain:List.of(Phase.ROCK_THROW_IMPACT,Phase.LAVA_THROW_IMPACT,Phase.EARTH_CARVE_OPEN,Phase.LAVA_CARVE_OPEN,Phase.EARTH_PRISON_OPEN,Phase.LAVA_PRISON_OPEN,Phase.LAVA_FLOOR_OPEN,Phase.VOLCANIC_FLOOR_OPEN,Phase.LAVA_THROW_CHARGE,Phase.LAVA_THROW_TRAVEL)){
            var origin=VeilFxMoveProfiles.origin(terrain);
            check(VeilFxMoveProfiles.taggedPhase(terrain.effect,terrain.sampleScale,origin)==terrain,"actual terrain producer identity");
            check(VeilFxMoveProfiles.taggedPhase(terrain.effect,Float.NaN,origin)==null,"invalid terrain scale");
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM,terrain.sampleScale,origin)==null,"unrelated terrain origin rejected");
            check(VeilFxMoveProfiles.phase(terrain.effect,terrain.sampleScale)==null,"untagged shared terrain effect unchanged");
            var project=VeilFxPhaseProjects.empty(terrain);
            check(VeilFxNativeImpactLayers.unmodified(project.graph(),terrain),"original terrain layers");
            check(VeilFxNativeImpactLayers.defaults(terrain).size()==(terrain.effect==MagicNetwork.Effect.ELEMENTAL_BURST?4:3),"actual terrain component count");
            check(VeilFxPhaseProjects.decode(terrain,VeilFxPhaseProjects.encode(terrain,project)).equals(project),"terrain roundtrip");
        }
        for(var nova:List.of(Phase.NOVA_CHARGE,Phase.NOVA_BLACK_CHARGE,Phase.NOVA_FLIGHT,Phase.NOVA_BLACK_FLIGHT,Phase.NOVA_IMPACT,Phase.NOVA_BLACK_IMPACT,Phase.NOVA_AWAKENED_RING,Phase.NOVA_BLACK_RING)){
            var origin=VeilFxMoveProfiles.origin(nova);
            check(VeilFxMoveProfiles.taggedPhase(nova.effect,nova.sampleScale,origin)==nova,"actual Nova phase identity");
            check(VeilFxMoveProfiles.taggedPhase(nova.effect,Float.NaN,origin)==null,"invalid Nova scale");
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM,nova.sampleScale,origin)==null,"unrelated Nova origin rejected");
            check(VeilFxMoveProfiles.phase(nova.effect,nova.sampleScale)==null,"untagged Nova effect unchanged");
            var project=VeilFxPhaseProjects.empty(nova);
            check(VeilFxNativeImpactLayers.unmodified(project.graph(),nova),"original Nova layers");
            check(VeilFxNativeImpactLayers.defaults(nova).size()==(nova.effect==MagicNetwork.Effect.ELEMENTAL_BURST?4:2),"actual Nova component count");
            check(VeilFxPhaseProjects.decode(nova,VeilFxPhaseProjects.encode(nova,project)).equals(project),"Nova roundtrip");
        }
        for(var motion:List.of(Phase.FIREBALL_CHARGE_POSE,Phase.FIREBALL_RELEASE_POSE,Phase.NOVA_RELEASE_POSE)){
            check(VeilFxMoveProfiles.castOnly(motion),"motion-only phase");
            check(VeilFxPhaseProjects.motionForCast(motion.spell,VeilFxPhaseProjects.nativeCastPhase(motion),null)==motion,"actual cast phase identity");
            check(VeilFxPhaseProjects.empty(motion).graph().nodes().size()==(motion==Phase.FIREBALL_CHARGE_POSE?3:1),"motion exposes only actual native particle groups");
        }
        check(VeilFxPhaseProjects.motionForCast(Spell.SUPER_NOVA,MagicNetwork.CastPhase.CHARGE,Phase.NOVA_BLACK_CHARGE)==Phase.NOVA_BLACK_CHARGE,"black Nova charge pose identity");
        check(VeilFxPhaseProjects.motionForCast(Spell.SUPER_NOVA,MagicNetwork.CastPhase.CHARGE,null)==null,"Nova charge never guesses form");
        var chargeParticles=VeilFxPhaseProjects.empty(Phase.FIREBALL_CHARGE_POSE);
        var bursts=VeilFxNativeParticles.bursts(chargeParticles,.5);
        check(bursts.size()==2&&bursts.get(0).count()==4&&bursts.get(1).count()==3,"original Fireball particle counts");
        check(bursts.get(0).x()==.14&&bursts.get(1).x()==.10&&bursts.get(1).size()==1.2f,"original Fireball particle spread and dust size");
        var muted=VeilFxPhaseProjects.withGraph(chargeParticles,VeilFxGraphEdits.removeNode(chargeParticles.graph(),1));
        check(VeilFxNativeParticles.bursts(muted,.5).size()==1&&VeilFxNativeParticles.bursts(muted,.5).getFirst().dust(),"flame deletion independent of dust");
        var oldCharge=VeilFxPhaseProjects.withGraph(muted,VeilFxGraphEdits.removeNode(muted.graph(),1));
        var oldJson=com.google.gson.JsonParser.parseString(VeilFxPhaseProjects.encode(Phase.FIREBALL_CHARGE_POSE,oldCharge)).getAsJsonObject();oldJson.addProperty("schema",9);
        check(VeilFxPhaseProjects.decode(Phase.FIREBALL_CHARGE_POSE,oldJson.toString()).equals(chargeParticles),"schema 9 charge restores previously implicit particles");
        check(VeilFxPhaseProjects.decode(Phase.FIREBALL_CHARGE_POSE,VeilFxPhaseProjects.encode(Phase.FIREBALL_CHARGE_POSE,muted)).equals(muted),"schema 10 particle deletion survives");
        check(VeilFxNativeParticles.preview(chargeParticles,12).graph().nodes().stream().filter(n->n.renderer()==Renderer.EMITTER).count()==2,"bounded preview uses both layers");
        for(var particlePhase:List.of(Phase.FIREBALL_FLIGHT,Phase.FIREBALL_IMPACT,Phase.BLACK_FIREBALL_IMPACT)){
            var project=VeilFxPhaseProjects.empty(particlePhase);
            var original=VeilFxNativeParticles.bursts(project,particlePhase,0);
            check(original.size()==2,"actual Fireball particle groups "+particlePhase);
            if(particlePhase==Phase.FIREBALL_FLIGHT){
                check(original.stream().mapToInt(VeilFxNativeParticles.Burst::count).sum()==4,"flight per sample count");
                check(original.stream().anyMatch(b->b.dust()&&b.size()==1.45f&&b.x()==.16),"original flight dust");
            }else{
                check(original.getFirst().ring()&&original.getFirst().count()==18&&original.getFirst().size()==1.1f,"original impact dust ring");
                check(original.getLast().count()==9&&original.getLast().x()==.24,"original impact burst");
                check(original.getLast().renderer()==(particlePhase==Phase.BLACK_FIREBALL_IMPACT?Renderer.NATIVE_PASS_PARTICLE_SOUL_FLAME:Renderer.NATIVE_PASS_PARTICLE_LAVA),"impact particle variant");
            }
            var graph=project.graph();
            for(int i=graph.nodes().size()-1;i>=0;i--)if(graph.nodes().get(i).renderer().nativeParticle())graph=VeilFxGraphEdits.removeNode(graph,i);
            var old=VeilFxPhaseProjects.withGraph(project,graph);
            var oldSchema=com.google.gson.JsonParser.parseString(VeilFxPhaseProjects.encode(particlePhase,old)).getAsJsonObject();oldSchema.addProperty("schema",10);
            check(VeilFxPhaseProjects.decode(particlePhase,oldSchema.toString()).equals(project),"schema 10 restores implicit particles");
            check(VeilFxPhaseProjects.decode(particlePhase,VeilFxPhaseProjects.encode(particlePhase,old)).equals(old),"schema 11 particle deletion persists");
            check(VeilFxNativeParticles.bursts(old,particlePhase,0).isEmpty(),"deleted native particles do not spawn");
        }
        check(VeilFxNativeParticles.bursts(VeilFxPhaseProjects.empty(Phase.BLACK_FIREBALL_FLIGHT),Phase.BLACK_FIREBALL_FLIGHT,0).isEmpty(),"black flight never invents particles");
        for(var cloud:List.of(Phase.STEAM_VEIL_ORDINARY,Phase.STEAM_VEIL_LIQUID,Phase.STEAM_VEIL_VAPOR)){
            var project=VeilFxPhaseProjects.empty(cloud);
            check(VeilFxMoveProfiles.particleOnly(cloud)&&VeilFxMoveProfiles.phase(cloud.effect,cloud.sampleScale)==null,"cloud particle-only, no synthetic visual");
            var b=VeilFxNativeParticles.bursts(project,cloud,.5,5).getFirst();
            check(b.count()==90&&Math.abs(b.x()-2.2)<1e-8&&b.y()==1&&b.z()==b.x(),"original Steam Veil cloud count and spread");
            check(VeilFxNativeParticles.bursts(project,cloud,0,0).getFirst().count()==1,"cloud minimum preserved");
            check(VeilFxNativeParticles.preview(project,cloud,60,5)!=null,"bounded cloud preview");
            check(VeilFxPhaseProjects.decode(cloud,VeilFxPhaseProjects.encode(cloud,project)).equals(project),"cloud roundtrip");
        }
        for(var drops:List.of(Phase.OCEAN_ORDINARY_GATHER,Phase.OCEAN_ORDINARY_COMPRESS,Phase.OCEAN_ORDINARY_RELEASE,Phase.OCEAN_LIQUID_GATHER,Phase.OCEAN_LIQUID_COMPRESS,Phase.OCEAN_LIQUID_RELEASE,Phase.OCEAN_LIQUID_AFTERMATH)){
            var project=VeilFxPhaseProjects.empty(drops);
            var b=VeilFxNativeParticles.bursts(project,drops,.5,8).getFirst();
            check(b.count()==2&&b.x()==.22&&b.y()==.21&&b.z()==.22,"original falling water per sample");
            var old=VeilFxPhaseProjects.withGraph(project,VeilFxGraphEdits.removeNode(project.graph(),2));
            var schema11=com.google.gson.JsonParser.parseString(VeilFxPhaseProjects.encode(drops,old)).getAsJsonObject();schema11.addProperty("schema",11);
            check(VeilFxPhaseProjects.decode(drops,schema11.toString()).equals(project),"schema 11 restores falling water");
            check(VeilFxPhaseProjects.decode(drops,VeilFxPhaseProjects.encode(drops,old)).equals(old),"schema 12 preserves deleted falling water");
        }
        check(!VeilFxNativeImpactLayers.supports(Phase.OCEAN_VAPOR_GATHER,Renderer.NATIVE_PASS_PARTICLE_FALLING_WATER),"vapor never adds liquid particles");
        for(var waterParticle:List.of(Phase.TIDAL_WAVE_ORDINARY,Phase.TIDAL_WAVE_LIQUID,Phase.TIDAL_WAVE_VAPOR,Phase.OCEAN_PATH_DRAW,Phase.OCEAN_PATH_EXPIRY,Phase.WATER_PILLAR_SPRAY,Phase.WATER_PILLAR_DROPS)){
            var project=VeilFxPhaseProjects.empty(waterParticle);
            var b=VeilFxNativeParticles.bursts(project,waterParticle,0,5).getFirst();
            boolean tidal=VeilFxNativeParticles.tidal(waterParticle);
            int count=tidal?2:waterParticle==Phase.OCEAN_PATH_EXPIRY?3:waterParticle==Phase.WATER_PILLAR_DROPS?7:8;
            double spread=tidal?.19:waterParticle==Phase.OCEAN_PATH_EXPIRY?.37:waterParticle==Phase.WATER_PILLAR_DROPS?.78:waterParticle==Phase.WATER_PILLAR_SPRAY?.8:.75;
            check(b.count()==count&&b.x()==spread&&b.z()==spread,"actual water particle count and spread "+waterParticle);
            check(VeilFxNativeParticles.phase(dev.maxmod.VeilFxNetwork.ParticlePhase.valueOf(waterParticle.name()))==waterParticle,"actual producer identity");
            var g=project.graph();int last=g.nodes().size()-1;
            var old=VeilFxPhaseProjects.withGraph(project,VeilFxGraphEdits.removeNode(g,last));
            var schema12=com.google.gson.JsonParser.parseString(VeilFxPhaseProjects.encode(waterParticle,old)).getAsJsonObject();schema12.addProperty("schema",12);
            check(VeilFxPhaseProjects.decode(waterParticle,schema12.toString()).equals(project),"schema 12 particle migration "+waterParticle);
            check(VeilFxPhaseProjects.decode(waterParticle,VeilFxPhaseProjects.encode(waterParticle,old)).equals(old),"schema 13 preserves deletion");
            check(VeilFxNativeParticles.bursts(old,waterParticle,0,5).isEmpty(),"deleted water particles suppressed");
        }
        var oceanPhases=List.of(Phase.OCEAN_ORDINARY_GATHER,Phase.OCEAN_ORDINARY_COMPRESS,Phase.OCEAN_ORDINARY_RELEASE,Phase.OCEAN_LIQUID_GATHER,Phase.OCEAN_LIQUID_COMPRESS,Phase.OCEAN_LIQUID_RELEASE,Phase.OCEAN_LIQUID_AFTERMATH,Phase.OCEAN_VAPOR_GATHER,Phase.OCEAN_VAPOR_COMPRESS,Phase.OCEAN_VAPOR_RELEASE);
        for(var ocean:oceanPhases){
            var origin=VeilFxMoveProfiles.origin(ocean);
            var graph=VeilFxPhaseProjects.empty(ocean).graph();
            var renderer=ocean.effect==MagicNetwork.Effect.OCEAN_COLLAPSE_VAPOR?Renderer.NATIVE_PASS_STEAM_MATERIAL:Renderer.NATIVE_PASS_WATER_MATERIAL;
            for(float size:new float[]{.1f,3,45}){
                float scale=Math.copySign(size,ocean.sampleScale);
                check(VeilFxMoveProfiles.taggedPhase(ocean.effect,scale,origin)==ocean,"ocean form and stage independent of size "+ocean);
            }
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM,0,origin)==null,"reject mismatched ocean packet");
            check(VeilFxNativeImpactLayers.defaults(ocean).size()==(VeilFxNativeParticles.oceanDrops(ocean)?2:1)&&VeilFxNativeImpactLayers.supports(ocean,renderer),"actual ocean material and drops "+ocean);
            var removed=VeilFxGraphEdits.removeNode(graph,1);
            check(!VeilFxNativeImpactLayers.unmodified(removed,ocean),"material deletion uses authored draw");
            var restoredOcean=VeilFxNativeImpactLayers.add(removed,renderer);
            if(VeilFxNativeParticles.oceanDrops(ocean))restoredOcean=VeilFxGraphEdits.reorder(restoredOcean,restoredOcean.nodes().size()-1,1);
            check(VeilFxNativeImpactLayers.unmodified(restoredOcean,ocean),"restore original ocean material");
        }
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.OCEAN_COLLAPSE_VAPOR,-1,MagicNetwork.VisualOrigin.OCEAN_GATHER)==null,"invalid vapor sign");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.OCEAN_COLLAPSE_VAPOR,1,MagicNetwork.VisualOrigin.OCEAN_AFTERMATH)==null,"vapor has cloud not liquid aftermath");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.OCEAN_COLLAPSE_WATER,0,MagicNetwork.VisualOrigin.OCEAN_AFTERMATH)==Phase.OCEAN_LIQUID_AFTERMATH,"last liquid aftermath packet remains attributed");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM_CLOUD,0,MagicNetwork.VisualOrigin.OCEAN_CLOUD)==Phase.OCEAN_AFTER_CLOUD,"last aftermath cloud remains attributed");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM,0,MagicNetwork.VisualOrigin.STEAM_SPLIT)==Phase.STEAM_SPLIT_STREAM,"original zero-scale steam stream");
        for(var stream:List.of(Phase.STEAM_SPLIT_OPPOSITE,Phase.STEAM_SPLIT_CROSS_A,Phase.STEAM_SPLIT_CROSS_B)){
            var origin=VeilFxMoveProfiles.origin(stream);
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM,0,origin)==stream,"independent steam stream identity");
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM,1,origin)==null,"nonzero stream scale rejected");
            check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM_CLOUD,0,origin)==null,"unrelated steam effect rejected");
            check(VeilFxMoveProfiles.inheritedPhase(stream)==Phase.STEAM_SPLIT_STREAM,"shared legacy stream fallback");
            var original=VeilFxPhaseProjects.empty(Phase.STEAM_SPLIT_STREAM);
            var inherited=VeilFxPhaseProjects.inheritProject(stream,original);
            VeilFxPhaseProjects.validateStructure(stream,inherited);
            check(inherited.graph().nodes().equals(original.graph().nodes()),"legacy material retained");
            check(VeilFxMoveProfiles.authoredAge(MagicNetwork.Effect.STEAM,0,origin,.5f,stream,0)==20,"normalized stream clock");
            var removed=VeilFxGraphEdits.removeNode(inherited.graph(),1);
            check(original.graph().nodes().size()==2&&removed.nodes().size()==1,"editing one stream does not mutate primary graph");
        }
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM_CLOUD,0,MagicNetwork.VisualOrigin.OCEAN_VAPOR_CLOUD)==Phase.OCEAN_VAPOR_AFTER_CLOUD,"zero-radius vapor cloud retains identity");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM_CLOUD,7,MagicNetwork.VisualOrigin.OCEAN_VAPOR_CLOUD)==Phase.OCEAN_VAPOR_AFTER_CLOUD,"vapor identity is independent of radius");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.STEAM,7,MagicNetwork.VisualOrigin.OCEAN_VAPOR_CLOUD)==null,"vapor cloud rejects mismatched effect");
        check(VeilFxMoveProfiles.origin(Phase.OCEAN_VAPOR_AFTER_CLOUD)==MagicNetwork.VisualOrigin.OCEAN_VAPOR_CLOUD,"vapor preview origin");
        var inheritedCloud=VeilFxPhaseProjects.inheritProject(Phase.OCEAN_VAPOR_AFTER_CLOUD,VeilFxPhaseProjects.empty(Phase.OCEAN_AFTER_CLOUD));
        VeilFxPhaseProjects.validateStructure(Phase.OCEAN_VAPOR_AFTER_CLOUD,inheritedCloud);
        check(inheritedCloud.graph().nodes().equals(VeilFxPhaseProjects.empty(Phase.OCEAN_AFTER_CLOUD).graph().nodes()),"legacy cloud nodes survive inheritance");
        for(var pressure:List.of(Phase.PRESSURE_CONTRACTION,Phase.PRESSURE_EXPANSION,Phase.OCEAN_AFTER_CLOUD,Phase.OCEAN_VAPOR_AFTER_CLOUD)){
            var graph=VeilFxPhaseProjects.empty(pressure).graph();
            check(VeilFxNativeImpactLayers.defaults(pressure).size()==2,"steam material plus existing artwork");
            for(var part:VeilFxNativeImpactLayers.defaults(pressure)){
                var isolated=VeilFxGraphEdits.isolate(graph,part.id());
                check(!VeilFxNativeImpactLayers.unmodified(isolated,pressure),"independent steam artwork and material");
                check(isolated.nodes().stream().filter(n->n.enabled()&&n.renderer().nativePass()).count()==1,"steam solo");
                check(!VeilFxNativeImpactLayers.extraBloom(pressure,part.renderer()),"no invented native HDR");
            }
        }
        int speedArcs=0,speedPoses=0;
        for(var phase:Phase.values())if(phase.spell.school()==Spell.School.SPEEDSTER){
            if(VeilFxMoveProfiles.castOnly(phase)){
                speedPoses++;
                check(VeilFxPhaseProjects.motionForCast(phase.spell,MagicNetwork.CastPhase.START,null)==phase,"Speedster native animation route "+phase);
                check(VeilFxPhaseProjects.empty(phase).graph().nodes().size()==1,"no invented native cast-only visual");
            }else{
                speedArcs++;
                var tag=VeilFxMoveProfiles.origin(phase);
                for(int color=1;color<=9;color++)check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.SPEEDSTER_ARC,color,tag)==phase,"Speedster palette does not change phase "+phase);
                check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.SPEEDSTER_ARC,10,tag)==null,"reject invalid palette");
                check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.SPEEDSTER_ARC,Float.NaN,tag)==null,"reject invalid palette");
                check(VeilFxNativeImpactLayers.supports(phase,Renderer.NATIVE_PASS_SPATIAL),"actual lightning geometry");
            }
        }
        check(speedArcs==13&&speedPoses==8,"Speedster native authoring coverage");
        int palette=0;var colors=new java.util.HashSet<Integer>();
        for(int i=0;i<9;i++){colors.add(dev.maxmod.FormColors.speedRgb(palette));palette=dev.maxmod.FormColors.next(Spell.SPEED_BARRAGE,palette);}
        check(colors.size()==9&&palette==0,"persistent shared palette cycle");
        var speedForm=dev.maxmod.FormBalance.profile(Spell.GOD_OF_SPEED,1);
        check(speedForm.tier()==Spell.Tier.SS&&speedForm.stats(1).mobility()==17&&speedForm.stats(5).mobility()==18,"God of Speed pure mobility");
        check(speedForm.stats(1).total()==17&&speedForm.stats(5).total()==18,"no points allocated outside mobility");
        int windMaterialCount=0;
        for(var windMaterialPhase:Phase.values())if(VeilFxNativeImpactLayers.windMaterial(windMaterialPhase)){
            windMaterialCount++;
            var freshWind=VeilFxPhaseProjects.empty(windMaterialPhase);var graphWind=freshWind.graph();
            int index=graphWind.nodes().size()-1;var material=graphWind.nodes().get(index);
            check(material.renderer()==Renderer.NATIVE_PASS_WIND_MATERIAL,"wind material in "+windMaterialPhase);
            check(VeilFxNativeImpactLayers.supports(windMaterialPhase,material.renderer())&&!VeilFxNativeImpactLayers.extraBloom(windMaterialPhase,material.renderer()),"wind native material has no HDR claim");
            var solo=VeilFxGraphEdits.isolate(graphWind,material.id());
            check(!VeilFxNativeImpactLayers.unmodified(solo,windMaterialPhase)&&solo.nodes().stream().filter(n->n.enabled()&&n.renderer().nativePass()).count()==1,"wind material isolation");
            var removed=VeilFxGraphEdits.removeNode(graphWind,index);
            var oldWind=new VeilFxPhaseProjects.Project(removed,freshWind.animation(),false);
            var schema8=com.google.gson.JsonParser.parseString(VeilFxPhaseProjects.encode(windMaterialPhase,oldWind)).getAsJsonObject();
            schema8.addProperty("schema",8);
            var upgraded=VeilFxPhaseProjects.decode(windMaterialPhase,schema8.toString());
            VeilFxPhaseProjects.validateStructure(windMaterialPhase,upgraded);
            check(upgraded.graph().equals(graphWind)&&!upgraded.originalVisible(),"schema 8 restores formerly implicit wind material only");
            check(VeilFxPhaseProjects.decode(windMaterialPhase,VeilFxPhaseProjects.encode(windMaterialPhase,oldWind)).equals(oldWind),"schema 9 preserves deliberate wind deletion");
        }
        check(windMaterialCount==19,"wind material coverage");
        var depthPhase=Phase.KAME_RELEASE;
        check(VeilFxNativeImpactLayers.extraBloom(depthPhase,Renderer.NATIVE_PASS_DEPTH)&&!VeilFxNativeImpactLayers.extraBloom(depthPhase,Renderer.NATIVE_PASS_ART),"only implemented native material routes expose extra glow");
        int overlayProbe=VeilFxLegacyEmission.overlay(0x000a0000,3.25);
        check(VeilFxLegacyEmission.shaderTint(overlayProbe,-1)==overlayProbe&&VeilFxLegacyEmission.decodedTint(overlayProbe)==-1,"inherited shader tint leaves legacy overlay unchanged");
        int tintedOverlay=VeilFxLegacyEmission.shaderTint(overlayProbe,0x00ff00);
        check(VeilFxLegacyEmission.decodedTint(tintedOverlay)==0x00ff00&&VeilFxLegacyEmission.decode(tintedOverlay&0xffff)==3.25,"shader tint and HDR multiplier coexist");
        check(VeilFxLegacyEmission.decodedTint(VeilFxLegacyEmission.shaderTint(overlayProbe,0))==0,"explicit black not confused with inherited tint");
        check(VeilFxLegacyEmission.encode(1)==0&&VeilFxLegacyEmission.decode(0)==1,"legacy emission sentinel preserves defaults");
        check(VeilFxLegacyEmission.encode(0)==1&&VeilFxLegacyEmission.decode(1)==0,"zero emission disables only emission");
        check(VeilFxLegacyEmission.decode(VeilFxLegacyEmission.encode(3.5))==3.5,"native HDR multiplier roundtrip");
        check((VeilFxLegacyEmission.overlay(0x000a0000,2)&0xffff0000)==0x000a0000,"emission packing preserves overlay high word");
        var depthKey=new VeilFxMaterials.Key("maxmod:test",Blend.ALPHA,false,false,false,true);
        var emissionKey=depthKey.emissionKey(true);
        check(emissionKey.emission()&&emissionKey.wide()&&!emissionKey.depthTest()&&!emissionKey.depthWrite(),"emission preserves depth test but not scene depth write");
        for(Phase auraPhase:List.of(Phase.SSJ,Phase.SSJ_CHARGE,Phase.LSSJ,Phase.INSTINCT,Phase.ROSE)){
            var auraProject=VeilFxPhaseProjects.empty(auraPhase);var auraGraph=auraProject.graph();
            check(auraGraph.nodes().size()==(VeilFxNativeImpactLayers.saiyan(auraPhase)?2:4),"actual aura defaults "+auraPhase);
            check(VeilFxNativeImpactLayers.unmodified(auraGraph,auraPhase),"aura defaults use original route");
            check(VeilFxPhaseProjects.decode(auraPhase,VeilFxPhaseProjects.encode(auraPhase,auraProject)).equals(auraProject),"aura v5 roundtrip");
            var auraEdited=VeilFxGraphEdits.putKey(auraGraph,1,VeilFxGraphEdits.Channel.WIDTH,.5,2);
            check(!VeilFxNativeImpactLayers.unmodified(auraEdited,auraPhase),"authored aura route");
        }
        for(Phase handPhase:List.of(Phase.FIST_STARTUP,Phase.FIST_COATING)){
            var handProject=VeilFxPhaseProjects.empty(handPhase);var handGraph=handProject.graph();
            check(handGraph.nodes().size()==5&&VeilFxNativeImpactLayers.unmodified(handGraph,handPhase),"native hands default graph "+handPhase);
            check(handGraph.nodes().stream().filter(n->n.renderer().nativeHand()&&n.attachment()==Attachment.MAIN_HAND).count()==2,"main hand wrap and wisps");
            check(VeilFxPhaseProjects.decode(handPhase,VeilFxPhaseProjects.encode(handPhase,handProject)).equals(handProject),"hand layer project roundtrip");
            var newHand=VeilFxNativeImpactLayers.add(handGraph,Renderer.NATIVE_HAND_WISPS,Attachment.OFF_HAND);
            check(newHand.nodes().getLast().attachment()==Attachment.OFF_HAND&&!VeilFxNativeImpactLayers.unmodified(newHand,handPhase),"native hand addition");
        }
        var isolationBase=new VeilFxGraph("maxmod:test",1,20,false,List.of(
            new Node("group",null,Renderer.TRANSFORM,Attachment.ENTITY,Orientation.FIXED,null,ONE,ONE,ONE,ONE,ONE,1,0,0).withEnabled(false),
            node("wanted","group",0),node("hidden_child","group",0).withEnabled(false),node("other",null,0)));
        var isolated=VeilFxGraphEdits.isolate(isolationBase,"wanted");
        check(isolated.nodes().get(0).enabled()&&isolated.nodes().get(1).enabled(),"solo reveals selected layer and its ancestors");
        check(!isolated.nodes().get(2).enabled()&&!isolated.nodes().get(3).enabled(),"solo hides sibling and unrelated layer");
        check(!isolationBase.nodes().get(0).enabled()&&isolationBase.nodes().get(3).enabled(),"solo preserves source graph");
        var isolatedGroup=VeilFxGraphEdits.isolate(isolationBase,"group");
        check(isolatedGroup.nodes().get(0).enabled()&&isolatedGroup.nodes().get(1).enabled()&&!isolatedGroup.nodes().get(2).enabled(),"group solo respects child visibility");
        invalid(()->VeilFxGraphEdits.isolate(isolationBase,"missing"));
        var nativeSolo=VeilFxPhaseProjects.empty(Phase.FIST_DELAYED).graph();
        var nativeId=nativeSolo.nodes().get(1).id();
        var isolatedNative=VeilFxGraphEdits.isolate(nativeSolo,nativeId);
        check(isolatedNative.nodes().stream().filter(n->n.renderer().nativeImpact()&&n.enabled()).count()==1,"one native primitive in solo graph");
        check(!VeilFxNativeImpactLayers.unmodified(isolatedNative,Phase.FIST_DELAYED),"native solo uses editable renderer path");
        invalid(()->VeilFxGraphEdits.isolate(nativeSolo,"root"));
        var reusable=VeilFxGraphEdits.preset(isolationBase,"group");
        check(reusable.nodes().size()==3&&reusable.nodes().stream().noneMatch(n->n.id().equals("other")),"preset captures selected subtree only");
        check(VeilFxJson.decode(VeilFxJson.encode(reusable)).equals(reusable),"preset graph roundtrip");
        var detached=VeilFxGraphEdits.preset(isolationBase,"wanted");
        check(detached.nodes().size()==1&&detached.nodes().getFirst().parent()==null,"preset detaches external parent");
        var mergedPreset=VeilFxGraphEdits.appendPreset(isolationBase,reusable);
        check(mergedPreset.nodes().size()==7&&mergedPreset.nodes().subList(0,4).equals(isolationBase.nodes()),"preset preserves existing graph");
        var addedGroup=mergedPreset.nodes().get(4);
        check(!addedGroup.id().equals("group")&&mergedPreset.nodes().get(5).parent().equals(addedGroup.id()),"preset collision remaps internal references");
        check(!addedGroup.enabled()&&!mergedPreset.nodes().get(6).enabled(),"preset preserves authored visibility");
        var targetPhase=VeilFxPhaseProjects.empty(Phase.FIST_COATING).graph();
        var reused=VeilFxGraphEdits.appendPreset(targetPhase,detached);
        check(reused.durationTicks()==targetPhase.durationTicks()&&reused.looping()==targetPhase.looping(),"preset uses target phase clock");
        invalid(()->VeilFxGraphEdits.preset(nativeSolo,nativeId));
        invalid(()->VeilFxGraphEdits.preset(nativeSolo,"root"));
        var pj=VeilFxPoseClip.Joint.RIGHT_ARM;var pa=VeilFxPoseClip.Axis.PITCH;var py=VeilFxPoseClip.Axis.YAW;
        var poseOps=VeilFxPoseClip.EMPTY.putAll(List.of(new VeilFxPoseClip.Key(pj,pa,0,10,true),new VeilFxPoseClip.Key(pj,pa,1,50,true),new VeilFxPoseClip.Key(pj,py,0,5)));
        var axisMoved=poseOps.moveAxis(pj,pa,0,.25);
        check(axisMoved.keys().stream().anyMatch(k->k.axis()==py&&k.time()==0),"axis retiming preserves sibling axis");
        invalid(()->poseOps.moveAxis(pj,pa,0,1));
        check(poseOps.removeFrame(0).keys().size()==1&&poseOps.resetAxis(pj,pa).keys().size()==1,"whole pose deletion and axis reset");
        var poseSampler=poseOps.sampler();
        for(double t:new double[]{0,.1,.5,.9,1})for(var j:VeilFxPoseClip.Joint.values())for(var axis:VeilFxPoseClip.Axis.values())
            check(Math.abs(poseSampler.resolve(j,axis,t,12)-poseOps.resolve(j,axis,t,12))<1e-8,"compiled pose sampling parity");
        var poseMany=new java.util.ArrayList<VeilFxPoseClip.Key>();for(var j:VeilFxPoseClip.Joint.vanilla())for(var axis:VeilFxPoseClip.Axis.values())for(int i=0;i<40;i++)poseMany.add(new VeilFxPoseClip.Key(j,axis,i/39d,0,true));
        var largePose=new VeilFxPoseClip(poseMany);var poseProject=VeilFxPhaseProjects.empty(Phase.FIST_STARTUP);
        var largeProject=new VeilFxPhaseProjects.Project(poseProject.graph(),largePose,true);
        check(VeilFxPhaseProjects.decode(Phase.FIST_STARTUP,VeilFxPhaseProjects.encode(Phase.FIST_STARTUP,largeProject)).equals(largeProject),"large authored clip roundtrip");
        var supremeKeys=new java.util.ArrayList<VeilFxPoseClip.Key>();
        for(var j:VeilFxPoseClip.Joint.values())for(var a:VeilFxPoseClip.Axis.values())for(int i=0;i<40;i++)
            supremeKeys.add(new VeilFxPoseClip.Key(j,a,i/39d,0,true));
        var supremeClip=new VeilFxPoseClip(supremeKeys);
        check(supremeClip.keys().size()==2400,"ten-joint dense capture budget");
        for(var phase:List.of(Phase.HEIAN_INCARNATION,Phase.HEIAN_MANTLE,Phase.HEIAN_FUGA_CHARGE,Phase.HEIAN_FUGA_BLACK_CHARGE,Phase.HEIAN_SHRINE_FORM,Phase.HEIAN_SHRINE_OPEN_FORM)){
            var authored=new VeilFxPhaseProjects.Project(VeilFxPhaseProjects.empty(phase).graph(),supremeClip,true);
            VeilFxPhaseProjects.validateStructure(phase,authored);
            check(VeilFxPhaseProjects.decode(phase,VeilFxPhaseProjects.encode(phase,authored)).equals(authored),"dense Heian rig roundtrip "+phase);
        }
        invalid(()->VeilFxPhaseProjects.validateStructure(Phase.FIST_STARTUP,new VeilFxPhaseProjects.Project(poseProject.graph(),supremeClip,true)));
        var zoom=VeilFxTimelineRange.FULL.zoom(.5,.5);
        check(Math.abs(zoom.start()-.25)<1e-8&&Math.abs(zoom.end()-.75)<1e-8&&Math.abs(zoom.time(zoom.fraction(.6))-.6)<1e-8,"timeline zoom mapping");
        check(Math.abs(zoom.pan(100).end()-1)<1e-8&&Math.abs(zoom.pan(-100).start())<1e-8,"timeline pan clamped");
        check(zoom.zoom(.5,100).equals(VeilFxTimelineRange.FULL),"timeline zoom out restores full range");
        var groupHistory=new VeilFxEditHistory<>("start");groupHistory.begin();groupHistory.record("drag1");groupHistory.record("drag2");groupHistory.end();
        check(groupHistory.undo().equals("start")&&groupHistory.redo().equals("drag2"),"one history step for slider gesture");
        groupHistory.undo();groupHistory.begin();groupHistory.record("temporary");groupHistory.record("start");groupHistory.end();
        check(groupHistory.canRedo()&&groupHistory.redo().equals("drag2"),"no-op gesture keeps redo");
        var curveBase=VeilFxGraphEdits.putKey(graph(false,0),0,VeilFxGraphEdits.Channel.X,.5,2);
        var curveChanged=VeilFxGraphEdits.editKey(curveBase,0,VeilFxGraphEdits.Channel.X,.5,.8,-3);
        check(curveChanged.nodes().getFirst().spatialCurve(SpatialAxis.X).keys().equals(List.of(new Key(0,0),new Key(.8,-3))),"two-dimensional curve drag");
        invalid(()->VeilFxGraphEdits.editKey(curveBase,0,VeilFxGraphEdits.Channel.X,.5,0,2));
        check(VeilFxGraphEdits.pasteCurve(graph(false,0),0,VeilFxGraphEdits.Channel.X,curveChanged.nodes().getFirst().spatialCurve(SpatialAxis.X)).equals(curveChanged),"paste complete track");
        var spatialBase=graph(false,0);
        var spatialGraph=VeilFxGraphEdits.putKey(spatialBase,0,VeilFxGraphEdits.Channel.X,1,-2);
        spatialGraph=VeilFxGraphEdits.putKey(spatialGraph,0,VeilFxGraphEdits.Channel.YAW,1,90);
        var spatialHalf=spatialGraph.nodes().getFirst().spatialAt(.5);
        check(spatialHalf.x()==-1&&spatialHalf.yaw()==45,"signed position and rotation curves");
        check(VeilFxJson.decode(VeilFxJson.encode(spatialGraph)).equals(spatialGraph),"spatial curves roundtrip");
        check(VeilFxGraphEdits.duplicate(spatialGraph,0).nodes().getLast().spatialCurves().equals(spatialGraph.nodes().getFirst().spatialCurves()),"duplicate preserves spatial tracks");
        var spatialEval=VeilFxEvaluator.evaluate(spatialGraph,spatialGraph.durationTicks()*.5);
        var spatialPlaced=VeilFxTransforms.place(spatialEval,attachment->VeilFxTransforms.Pose.at(VeilFxTransforms.V.ZERO));
        check(Math.abs(spatialPlaced.getFirst().pose().origin().x()+1)<1e-8,"production transform uses sampled spatial track");
        var spatialNative=VeilFxGraphEdits.putKey(VeilFxPhaseProjects.empty(Phase.FIST_DELAYED).graph(),1,VeilFxGraphEdits.Channel.ROLL,1,90);
        check(!VeilFxNativeImpactLayers.unmodified(spatialNative),"native transform animation invokes layer adapter");
        var pickRay=VeilFxViewportMath.ray(VeilFxTransforms.V.X,VeilFxTransforms.V.Y,VeilFxTransforms.V.Z,90,800,600,400,300);
        check(pickRay.equals(VeilFxTransforms.V.Z),"center picking ray");
        var hitA=new VeilFxTransforms.V(-1,-1,4);var hitB=new VeilFxTransforms.V(1,-1,4);var hitC=new VeilFxTransforms.V(0,1,4);
        check(Math.abs(VeilFxViewportMath.hit(pickRay,hitA,hitB,hitC)-4)<1e-8,"triangle pick depth");
        check(Double.isInfinite(VeilFxViewportMath.hit(VeilFxTransforms.V.X,hitA,hitB,hitC)),"triangle pick miss");
        var originalGroupGraph=graph(false,0);var groupedGraph=VeilFxGraphEdits.group(originalGroupGraph,0);
        check(groupedGraph.nodes().size()==2&&groupedGraph.nodes().get(1).parent().equals(groupedGraph.nodes().getFirst().id()),"group preserves original layer");
        var groupPlaced=VeilFxTransforms.place(VeilFxEvaluator.evaluate(groupedGraph,0),attachment->VeilFxTransforms.Pose.at(VeilFxTransforms.V.ZERO));
        check(groupPlaced.getLast().pose().origin().equals(VeilFxTransforms.V.ZERO),"identity group preserves anchor");
        var groupNodes=new java.util.ArrayList<>(groupedGraph.nodes());groupNodes.set(0,groupNodes.get(0).withEnabled(false));
        var hiddenGroup=new VeilFxGraph(groupedGraph.id(),1,20,false,groupNodes);
        check(!VeilFxEvaluator.evaluate(hiddenGroup,0).getLast().drawable()&&hiddenGroup.nodes().getLast().opacity().equals(ONE),"hidden group preserves child opacity curve");
        check(VeilFxJson.decode(VeilFxJson.encode(hiddenGroup)).equals(hiddenGroup),"visibility persists roundtrip");
        check(VeilFxGraphEdits.reparent(groupedGraph,1,null).nodes().getLast().parent()==null,"detach group");
        invalid(()->VeilFxGraphEdits.group(VeilFxPhaseProjects.empty(Phase.FIST_DELAYED).graph(),1));
        for(Shape meshShape:List.of(Shape.CYLINDER,Shape.CONE,Shape.TORUS,Shape.ARC,Shape.CRESCENT)){
            for(int u=0;u<=16;u++)for(int v=0;v<=8;v++){
                var vertex=VeilFxMeshGeometry.sample(meshShape,u/16d,v/8d);
                check(vertex.point().lengthSquared()<=.76&&Math.abs(vertex.normal().lengthSquared()-1)<1e-6,"bounded finite mesh "+meshShape);
            }
        }
        for(var template:VeilFxPhaseProjects.Template.values()){
            var authoredTemplate=VeilFxPhaseProjects.add(VeilFxPhaseProjects.empty(Phase.FIST_STARTUP),template);
            check(authoredTemplate.graph().nodes().size()==VeilFxPhaseProjects.empty(Phase.FIST_STARTUP).graph().nodes().size()+1&&VeilFxJson.decode(VeilFxJson.encode(authoredTemplate.graph())).equals(authoredTemplate.graph()),"template graph "+template);
        }
        var viewportCenter=VeilFxViewportMath.project(new VeilFxTransforms.V(0,0,5),VeilFxTransforms.V.ZERO,VeilFxTransforms.V.X,VeilFxTransforms.V.Y,VeilFxTransforms.V.Z,90,800,600);
        check(viewportCenter!=null&&viewportCenter.x()==400&&viewportCenter.y()==300,"viewport projection center");
        for(var rect:List.of(new VeilFxViewportMath.FrameRect(160,90,240,200,800,600),new VeilFxViewportMath.FrameRect(20,40,700,120,800,600),new VeilFxViewportMath.FrameRect(0,0,800,600,800,600))){
            var panelCenter=rect.toPanel(viewportCenter);
            check(Math.abs(panelCenter.x()-rect.x()-rect.width()*.5)<1e-8&&Math.abs(panelCenter.y()-rect.y()-rect.height()*.5)<1e-8,"source center maps to panel center");
            var sourcePoint=new VeilFxViewportMath.Point(360,290);
            var panelPoint=rect.toPanel(sourcePoint);
            var roundtrip=rect.toSource(panelPoint.x(),panelPoint.y());
            check(roundtrip.distanceSquared(sourcePoint.x(),sourcePoint.y())<1e-12,"viewport projection inverse");
            check(rect.u0()>=-1e-8&&rect.u1()<=1+1e-8&&rect.v0()>=-1e-8&&rect.v1()<=1+1e-8,"bounded viewport UV crop");
            check(Math.abs((rect.u1()-rect.u0())*rect.sourceWidth()*rect.scale()-rect.width())<1e-8,"uniform horizontal scale");
            check(Math.abs((rect.v1()-rect.v0())*rect.sourceHeight()*rect.scale()-rect.height())<1e-8,"uniform vertical scale");
            var click=rect.toSource(panelCenter.x(),panelCenter.y());
            var mappedRay=VeilFxViewportMath.ray(VeilFxTransforms.V.X,VeilFxTransforms.V.Y,VeilFxTransforms.V.Z,90,800,600,click.x(),click.y());
            check(Math.abs(VeilFxViewportMath.hit(mappedRay,hitA,hitB,hitC)-4)<1e-8,"mapped viewport click hits original geometry");
        }
        invalid(()->new VeilFxViewportMath.FrameRect(0,0,0,200,800,600));
        var fullRect=new VeilFxViewportMath.FrameRect(0,0,800,600,800,600);
        var narrowRect=new VeilFxViewportMath.FrameRect(160,90,100,300,800,600);
        var shortRect=new VeilFxViewportMath.FrameRect(160,90,400,100,800,600);
        double fullDistance=VeilFxViewportMath.frameDistance(2,70,fullRect,.82);
        check(VeilFxViewportMath.frameDistance(2,70,narrowRect,.82)>fullDistance,"narrow crop increases required framing distance");
        check(VeilFxViewportMath.frameDistance(2,70,shortRect,.82)>fullDistance,"short crop increases required framing distance");
        for(var rect:List.of(fullRect,narrowRect,shortRect)){
            double distance=VeilFxViewportMath.frameDistance(2,70,rect,.82);
            double tangent=2/Math.sqrt(distance*distance-4);
            double projectedRadius=tangent*rect.sourceHeight()*.5/Math.tan(Math.toRadians(35))*rect.scale();
            check(Math.abs(projectedRadius-Math.min(rect.width(),rect.height())*.5*.82)<1e-8,"bounding sphere fits panel margin");
            double units=VeilFxViewportMath.panUnits(distance,70,rect);
            var projected=rect.toPanel(VeilFxViewportMath.project(new VeilFxTransforms.V(units*10,0,distance),VeilFxTransforms.V.ZERO,VeilFxTransforms.V.X,VeilFxTransforms.V.Y,VeilFxTransforms.V.Z,70,rect.sourceWidth(),rect.sourceHeight()));
            check(Math.abs(projected.x()-(rect.x()+rect.width()*.5)-10)<1e-8,"pan uses actual panel pixels");
        }
        invalid(()->VeilFxViewportMath.frameDistance(-1,70,fullRect,.82));
        invalid(()->VeilFxViewportMath.panUnits(0,70,fullRect));
        var avatarSphere=new VeilFxViewportMath.Sphere(VeilFxTransforms.V.ZERO,1);
        var effectSphere=new VeilFxViewportMath.Sphere(new VeilFxTransforms.V(10,0,0),3);
        var enclosingSphere=avatarSphere.union(effectSphere);
        check(Math.abs(enclosingSphere.radius()-7)<1e-8&&Math.abs(enclosingSphere.center().x()-6)<1e-8,"frame-all encloses avatar and distant effect");
        check(effectSphere.union(new VeilFxViewportMath.Sphere(effectSphere.center(),1)).equals(effectSphere),"contained sphere does not change framing");
        check(avatarSphere.union(effectSphere).equals(effectSphere.union(avatarSphere)),"frame-all independent of sphere order");
        check(VeilFxViewportMath.project(new VeilFxTransforms.V(0,0,-1),VeilFxTransforms.V.ZERO,VeilFxTransforms.V.X,VeilFxTransforms.V.Y,VeilFxTransforms.V.Z,90,800,600)==null,"behind camera rejected");
        check(VeilFxViewportMath.constrainedDelta(20,8,10,0)==2,"axis drag projected world units");
        var contactGraph=VeilFxPhaseProjects.empty(Phase.FIST_INITIAL).graph();
        check(contactGraph.nodes().getLast().renderer()==Renderer.NATIVE_INITIAL_STREAKS,"initial native contact layer");
        check(VeilFxNativeImpactLayers.unmodified(contactGraph,Phase.FIST_INITIAL),"initial original parity fast path");
        var pendingGraph=VeilFxPhaseProjects.empty(Phase.FIST_PENDING).graph();
        check(pendingGraph.nodes().getLast().renderer()==Renderer.NATIVE_PENDING_STREAKS,"pending native contact layer");
        var nativeGraph=VeilFxPhaseProjects.empty(Phase.FIST_DELAYED).graph();
        var nativeNodes=new java.util.ArrayList<>(nativeGraph.nodes());
        var nativeLayer=nativeNodes.get(2).withNativeLook(new NativeLook(0x99aabb,.7,1.2,.8,20,2));
        nativeNodes.set(2,nativeLayer);
        var lookGraph=new VeilFxGraph(nativeGraph.id(),1,nativeGraph.durationTicks(),nativeGraph.looping(),nativeNodes);
        check(!VeilFxNativeImpactLayers.unmodified(lookGraph),"native look invokes actual layer route");
        check(VeilFxNativeImpactLayers.isolate(VeilFxMoveProfiles.Impact.DEFAULT,nativeLayer).color()==0x99aabb,"per-layer palette");
        check(VeilFxGraphEdits.duplicate(lookGraph,2).nodes().getLast().nativeLook().equals(nativeLayer.nativeLook()),"duplicate preserves native look");
        check(VeilFxJson.decode(VeilFxJson.encode(lookGraph)).equals(lookGraph),"native look roundtrip");
        var promoteJoint=VeilFxPoseClip.Joint.RIGHT_ARM;var promoteAxis=VeilFxPoseClip.Axis.PITCH;
        var referenceClip=new VeilFxPoseClip(List.of(new VeilFxPoseClip.Key(promoteJoint,promoteAxis,0,10,true),new VeilFxPoseClip.Key(promoteJoint,promoteAxis,1,30,true),new VeilFxPoseClip.Key(VeilFxPoseClip.Joint.LEFT_ARM,promoteAxis,0,60,true)));
        var promoted=VeilFxPoseClip.EMPTY.promoteAxis(promoteJoint,promoteAxis,referenceClip);
        check(promoted.keys().size()==2&&promoted.absolute(promoteJoint,promoteAxis)&&promoted.sample(promoteJoint,promoteAxis,.5)==20,"automatic native track promotion only edits selected axis");
        check(promoted.promoteAxis(promoteJoint,promoteAxis,referenceClip).equals(promoted),"never overwrite authored axis");
        var trackGraph=VeilFxGraphEdits.putKey(graph(false,0),0,VeilFxGraphEdits.Channel.WIDTH,.5,3);
        var movedTrack=VeilFxGraphEdits.moveKey(trackGraph,0,VeilFxGraphEdits.Channel.WIDTH,.5,.75);
        check(movedTrack.nodes().getFirst().width().keys().getLast().equals(new Key(.75,3)),"move graph key preserves value");
        invalid(()->VeilFxGraphEdits.moveKey(trackGraph,0,VeilFxGraphEdits.Channel.WIDTH,.5,0));
        var st2Joint=VeilFxPoseClip.Joint.RIGHT_ARM;var st2Axis=VeilFxPoseClip.Axis.PITCH;
        var st2Clip=VeilFxPoseClip.EMPTY.put(new VeilFxPoseClip.Key(st2Joint,st2Axis,.5,20,true));
        check(st2Clip.moveFrame(st2Joint,.5,.75).keys().getFirst().equals(new VeilFxPoseClip.Key(st2Joint,st2Axis,.75,20,true)),"move joint frame preserves absolute value");
        var capacityNodes=new java.util.ArrayList<Node>();for(int i=0;i<MAX_NODES;i++)capacityNodes.add(node("old_"+i,null,0));
        var capacityGraph=new VeilFxGraph("maxmod:capacity",1,15,false,capacityNodes);
        var migratedCapacity=VeilFxNativeImpactLayers.migrate(capacityGraph);
        check(migratedCapacity.nodes().size()==MAX_NODES+4&&VeilFxJson.decode(VeilFxJson.encode(migratedCapacity)).equals(migratedCapacity),"reserve old graph migration capacity");
        var impactGraph=VeilFxPhaseProjects.empty(Phase.FIST_DELAYED).graph();
        check(VeilFxNativeImpactLayers.unmodified(impactGraph)&&impactGraph.nodes().size()==5,"native default impact layer graph");
        var removedImpact=VeilFxGraphEdits.removeNode(impactGraph,2);
        check(!VeilFxNativeImpactLayers.unmodified(removedImpact),"native layer deletion changes adapter");
        check(VeilFxNativeImpactLayers.add(removedImpact,Renderer.NATIVE_IMPACT_STREAKS).nodes().size()==5,"native layer re-add");
        check(VeilFxNativeImpactLayers.isolate(VeilFxMoveProfiles.Impact.DEFAULT,Renderer.NATIVE_IMPACT_STREAKS).core()==0,"native primitives isolated");
        check(VeilFxJson.decode(VeilFxJson.encode(impactGraph)).equals(impactGraph),"native graph roundtrip");
        var removedProject=new VeilFxPhaseProjects.Project(removedImpact,VeilFxPoseClip.EMPTY,true);
        check(VeilFxPhaseProjects.decode(Phase.FIST_DELAYED,VeilFxPhaseProjects.encode(Phase.FIST_DELAYED,removedProject)).equals(removedProject),"v2 preserves deleted native layers");
        var history=new VeilFxEditHistory<>("original");
        check(history.record("edited")&&!history.record("edited"),"history skips no-op");
        check(history.record("second")&&history.undo().equals("edited")&&history.redo().equals("second"),"undo redo");
        history.undo();history.record("branch");check(!history.canRedo(),"new edit clears redo");
        var st2Source=graph(false,0);
        var st2Animated=VeilFxGraphEdits.putKey(st2Source,0,VeilFxGraphEdits.Channel.WIDTH,.5,2);
        var st2Adjusted=VeilFxGraphEdits.putKey(st2Animated,0,VeilFxGraphEdits.Channel.WIDTH,.75,3);
        check(st2Adjusted.nodes().getFirst().width().keys().size()==3,"shape edit preserves other keys");
        var st2Smooth=VeilFxGraphEdits.interpolation(st2Adjusted,0,VeilFxGraphEdits.Channel.WIDTH,Interpolation.SMOOTH);
        check(st2Smooth.nodes().getFirst().width().keys().equals(st2Adjusted.nodes().getFirst().width().keys()),"interpolation preserves keys");
        var st2Renamed=VeilFxGraphEdits.rename(st2Source,0,"renamed");
        check(st2Renamed.nodes().getFirst().id().equals("renamed")&&st2Source.nodes().getFirst().id().equals("core"),"immutable rename");
        checkKaguneProgression();
        Curve curve = new Curve(List.of(new Key(0, 0), new Key(1, 2)));
        check(curve.sample(-1) == 0 && curve.sample(.25) == .5 && curve.sample(2) == 2, "linear and clamped");
        invalid(() -> new Curve(List.of(new Key(.5, 1), new Key(.5, 2))));
        invalid(() -> new Key(Double.NaN, 0));
        invalid(() -> new VeilFxGraph("maxmod:test", 2, 20, false, List.of(node("a", null, 1))));
        invalid(() -> new VeilFxGraph("maxmod:test", 1, 20, false, List.of(node("a", "b", 1), node("b", "a", 1))));
        invalid(() -> new VeilFxGraph("maxmod:test", 1, 20, false, List.of(node("a", "missing", 1))));
        invalid(() -> new VeilFxGraph("maxmod:test", 1, 20, false, List.of(node("a", null, 1), node("a", null, 1))));
        invalid(() -> new VeilFxGraph("maxmod:test", 1, 20, false, List.of(node("a", null, 4096), node("b", null, 1))));
        check(billboardWeight(0, .1, .9) == 1 && billboardWeight(1, .1, .9) == 0, "adaptive endpoints");
        check(Math.abs(billboardWeight(.5, .1, .9) - .5) < 1e-9, "adaptive midpoint");
        check(node("a", null, 0).frame(17) == 0, "sprite loop");
        check(graph(true, 0).normalizedAge(25) == .25, "graph loop");

        VeilFxRuntime runtime = new VeilFxRuntime();
        VeilFxGraph first = graph(false, 4096);
        runtime.publish(List.of(first));
        invalid(() -> runtime.publish(List.of(first, first)));
        check(runtime.graphs().get(first.id()) == first, "atomic failed publication");
        UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        check(!runtime.start(start(a, 10), 10), "no active world");
        runtime.resetWorld(WORLD);
        check(runtime.start(start(a, 10), 10), "start");
        check(!runtime.start(start(a, 10), 10), "duplicate");
        check(runtime.start(start(b, 10), 10), "second start");
        check(!runtime.start(start(c, 10), 10), "global particle budget");
        check(runtime.reservedParticles() == 8192, "reservation accounting");
        check(runtime.snapshot(15, .5).getFirst().ageTicks() == 5.5, "fractional age");
        check(!runtime.update(new VeilFxRuntime.Update(a, WORLD, new VeilFxRuntime.Position(4, 5, 6), 9)), "stale update");
        check(runtime.update(new VeilFxRuntime.Update(a, WORLD, new VeilFxRuntime.Position(4, 5, 6), 11)), "valid update");
        check(runtime.snapshot(15, .5).getFirst().position().x() == 4, "updated position");
        check(runtime.snapshot(12, 0).getFirst().position().x() == 2.5, "interpolated midpoint");
        runtime.publish(List.of(graph(true, 0)));
        check(runtime.snapshot(15, 0).getFirst().graph() == first, "active graph retained after reload");
        runtime.tick(30);
        check(runtime.activeCount() == 0 && runtime.reservedParticles() == 0, "expiration releases budget");
        check(!runtime.start(start(a, 30), 30), "expired instance replay rejected");
        check(runtime.start(start(c, 30), 30), "loop start");
        runtime.tick(100);
        check(runtime.activeCount() == 1, "loop persists");
        check(runtime.stop(new VeilFxRuntime.Stop(c, WORLD)) && runtime.activeCount() == 0, "stop");
        check(!runtime.start(start(c, 100), 100), "stopped instance replay rejected");
        check(runtime.start(start(UUID.randomUUID(), 100), 100), "fresh instance after stop");
        runtime.resetWorld(WORLD);
        check(runtime.activeCount() == 0 && runtime.snapshot(100, 0).isEmpty(), "level reset");
        String probe = """
                {"id":"maxmod:probe","schema_version":1,"duration_ticks":20,"looping":false,
                "nodes":[{"id":"root","renderer":"transform","attachment":"world",
                "orientation":"fixed","width":1,"height":1,"depth":1,"opacity":1,
                "emissive_multiplier":0,"frame_count":1,"frames_per_tick":0,"max_particles":0}]}
                """;
        VeilFxJson.reload(runtime, List.of(probe));
        check(runtime.graphs().containsKey("maxmod:probe"), "JSON decoded and published");
        invalid(() -> VeilFxJson.reload(runtime, List.of(probe, probe)));
        invalid(() -> VeilFxJson.decode(probe.replace("\"duration_ticks\":20", "\"duration_ticks\":20,\"duration_ticks\":21")));
        invalid(() -> VeilFxJson.decode(probe.replace("\"duration_ticks\":20", "\"duration_ticks\":20.5")));
        invalid(() -> VeilFxJson.decode(probe + "{}"));
        invalid(() -> VeilFxJson.decode("[".repeat(20) + "0" + "]".repeat(20)));
        check(runtime.graphs().containsKey("maxmod:probe"), "last valid resource retained");
        Node root = new Node("root",null,Renderer.TRANSFORM,Attachment.ENTITY,Orientation.FIXED,
                null,Curve.constant(2),Curve.constant(3),ONE,Curve.constant(.5),Curve.constant(2),1,0,0);
        Node child = new Node("child","root",Renderer.SPRITE,Attachment.MAIN_HAND,Orientation.ADAPTIVE,
                MAT,Curve.constant(4),Curve.constant(2),ONE,Curve.constant(.5),Curve.constant(3),8,.5,0);
        var evaluated = VeilFxEvaluator.evaluate(new VeilFxGraph("maxmod:hierarchy",1,20,false,List.of(child,root)),7.5);
        check(evaluated.getFirst().channels().width()==8 && evaluated.getFirst().channels().height()==6,
                "inherited independent dimensions");
        check(evaluated.getFirst().channels().opacity()==.25 && evaluated.getFirst().emissiveContribution()==6,
                "inherited opacity and emissivity");
        check(evaluated.getFirst().spriteFrame()==3 && evaluated.getFirst().drawable()
                && !evaluated.getLast().drawable(), "frame and transform-only node");
        var atlas=new Asset("maxmod:textures/veilfx/probe_ring.png",Shape.QUAD,4,1,32,32,0xffffff);
        var uv=atlas.uv(2);
        check(uv.u0()>.5&&uv.u1()<.75&&uv.v0()>0&&uv.v1()<1,"atlas half-texel inset");
        invalid(()->atlas.uv(4));
        invalid(()->new Asset("maxmod:textures/veilfx/too_large.png",Shape.QUAD,1,1,65,32,0xffffff));
        var rootSpatial=new Node("root",null,Renderer.TRANSFORM,Attachment.WORLD,Orientation.FIXED,
                null,Curve.constant(2),ONE,ONE,ONE,ONE,1,0,0,new Spatial(1,0,0,90,0,0),null);
        var childSpatial=new Node("child","root",Renderer.SPRITE,Attachment.WORLD,Orientation.ADAPTIVE,
                MAT,ONE,ONE,ONE,ONE,ONE,4,.2,0,new Spatial(1,0,0,0,0,0),atlas);
        var placed=VeilFxTransforms.place(VeilFxEvaluator.evaluate(
                new VeilFxGraph("maxmod:spatial",1,20,false,List.of(childSpatial,rootSpatial)),5),
                attachment->VeilFxTransforms.Pose.at(VeilFxTransforms.V.ZERO));
        var center=placed.getFirst().pose().origin();
        check(Math.abs(center.x()-1)<1e-8&&Math.abs(center.z()+2)<1e-8,"parent rotation and scaled offset");
        check(placed.getFirst().evaluated().spriteFrame()==1,"atlas animation");
        check(VeilFxTransforms.place(VeilFxEvaluator.evaluate(
                new VeilFxGraph("maxmod:spatial",1,20,false,List.of(childSpatial,rootSpatial)),5),
                attachment->null).isEmpty(),"missing attachment suppresses subtree");
        var layered=new Material("maxmod:layered",Blend.DARK_NON_ADDITIVE,2,1,4,true,false,.6,.4);
        check(layered.parallax()==.6 && layered.distortion()==.4,"material channels independent");
        check(MAT.parallax()==0 && MAT.distortion()==0,"legacy material defaults");
        invalid(()->new Material("maxmod:invalid",Blend.ALPHA,1,0,0,true,false,1.01,0));
        invalid(()->new Material("maxmod:invalid",Blend.ALPHA,1,0,0,true,false,0,Double.NaN));
        var smooth=new Curve(List.of(new Key(0,0),new Key(1,1)),Interpolation.SMOOTH);
        check(Math.abs(smooth.sample(.25)-.15625)<1e-9,"smooth curve");
        check(new Curve(List.of(new Key(0,1),new Key(1,0)),Interpolation.STEP).sample(.9)==1,"stepped curve");
        var particleNode=new Node("emitter",null,Renderer.EMITTER,Attachment.WORLD,Orientation.BILLBOARD,
                MAT,Curve.constant(.1),Curve.constant(.1),ONE,ONE,ONE,4,.2,16,Spatial.IDENTITY,atlas,
                new Emitter(3,4,10,1,.15,Motion.SPIRAL),new Window(.25,.9));
        var particles=new VeilFxGraph("maxmod:particles",1,40,false,List.of(particleNode));
        check(!VeilFxEvaluator.evaluate(particles,5).getFirst().drawable(),"timeline gate");
        var rootParticle=VeilFxTransforms.place(VeilFxEvaluator.evaluate(particles,15.5),
                a1->VeilFxTransforms.Pose.at(VeilFxTransforms.V.ZERO)).getFirst();
        var samples=VeilFxParticles.sample(rootParticle,particles,15.5,17,8);
        check(samples.size()==8 && samples.equals(VeilFxParticles.sample(rootParticle,particles,15.5,17,8)),"particle determinism and cap");
        check(!samples.equals(VeilFxParticles.sample(rootParticle,particles,15.5,18,8)),"seed variation");
        check(VeilFxParticles.sample(rootParticle,particles,39,17,8).isEmpty(),"timeline ending");
        invalid(()->new Emitter(65,0,10,1,1,Motion.DRIFT));
        check(VeilFxJson.decode(VeilFxJson.encode(particles)).equals(particles),"emitter graph canonical export roundtrip");
        check(VeilFxJson.decode(VeilFxJson.encode(first)).equals(first),"legacy graph canonical export roundtrip");
        var tubeAsset=new Asset("maxmod:textures/veilfx/probe_ring.png",Shape.TUBE,4,1,32,32,0xffffff);
        var ribbonAsset=new Asset("maxmod:textures/veilfx/probe_ring.png",Shape.RIBBON,4,1,32,32,0xffffff);
        var tubeNode=new Node("tube",null,Renderer.BEAM,Attachment.WORLD,Orientation.FIXED,MAT,ONE,ONE,Curve.constant(4),ONE,ONE,4,.2,0,Spatial.IDENTITY,tubeAsset);
        var ribbonNode=new Node("trail",null,Renderer.TRAIL,Attachment.WORLD,Orientation.BILLBOARD,MAT,ONE,ONE,ONE,ONE,ONE,4,.2,0,Spatial.IDENTITY,ribbonAsset);
        invalid(()->new Node("invalid",null,Renderer.TRAIL,Attachment.MAIN_HAND,Orientation.BILLBOARD,MAT,ONE,ONE,ONE,ONE,ONE,4,.2,0,Spatial.IDENTITY,ribbonAsset));
        var pathGraph=new VeilFxGraph("maxmod:test_path",1,100,true,List.of(tubeNode,ribbonNode));
        check(VeilFxJson.decode(VeilFxJson.encode(pathGraph)).equals(pathGraph),"path graph roundtrip");
        var origin=VeilFxTransforms.V.ZERO;
        var tube=VeilFxPathGeometry.tube(VeilFxTransforms.Pose.at(origin),1,2,4);
        check(tube.size()==96&&tube.getLast().d().position().z()==4,"tube topology and length");
        var pathRuntime=new VeilFxRuntime();pathRuntime.publish(List.of(pathGraph));pathRuntime.resetWorld(WORLD);
        UUID pathId=UUID.randomUUID();
        check(pathRuntime.start(new VeilFxRuntime.Start(pathId,pathGraph.id(),WORLD,null,null,new VeilFxRuntime.Position(0,0,0),1,0),0),"trail start");
        for(int i=1;i<=80;i++){
            pathRuntime.update(new VeilFxRuntime.Update(pathId,WORLD,new VeilFxRuntime.Position(i,0,0),i));
            pathRuntime.tick(i);
        }
        var trailFrame=pathRuntime.snapshot(80,.5).getFirst();
        check(trailFrame.history().size()==64,"trail history cap");
        var trail=VeilFxPathGeometry.history(trailFrame,origin);
        var ribbon=VeilFxPathGeometry.ribbon(trail,new VeilFxTransforms.V(40,0,0),1);
        check(!ribbon.isEmpty()&&ribbon.size()<=64,"ribbon bound and axial camera");
        check(ribbon.getFirst().a().alpha()==0&&ribbon.getLast().c().alpha()==1,"ribbon age fade");
        check(pathRuntime.update(new VeilFxRuntime.Update(pathId,WORLD,new VeilFxRuntime.Position(1000,0,0),81)),"teleport update");
        pathRuntime.tick(81);
        var afterJump=pathRuntime.snapshot(81,0).getFirst();
        check(afterJump.history().size()==1&&afterJump.position().x()==1000,"teleport does not bridge history");
        check(pathRuntime.stop(new VeilFxRuntime.Stop(pathId,WORLD))&&pathRuntime.snapshot(82,0).isEmpty(),"trail removal");
        var worldEmitter=new Node("world",null,Renderer.EMITTER,Attachment.WORLD,Orientation.BILLBOARD,
                MAT,ONE,ONE,ONE,ONE,ONE,4,.2,16,Spatial.IDENTITY,atlas,
                new Emitter(1,0,10,0,0,Motion.DRIFT,Simulation.WORLD),Window.ALWAYS);
        var worldGraph=new VeilFxGraph("maxmod:world_particles",1,100,true,List.of(worldEmitter));
        check(VeilFxJson.decode(VeilFxJson.encode(worldGraph)).equals(worldGraph),"world emitter roundtrip");
        invalid(()->new Emitter(1,0,64,1,1,Motion.DRIFT,Simulation.WORLD));
        var worldRuntime=new VeilFxRuntime();worldRuntime.publish(List.of(worldGraph));worldRuntime.resetWorld(WORLD);
        UUID worldId=UUID.randomUUID();
        worldRuntime.start(new VeilFxRuntime.Start(worldId,worldGraph.id(),WORLD,null,null,new VeilFxRuntime.Position(0,0,0),1,0),0);
        for(int i=1;i<=8;i++){
            worldRuntime.update(new VeilFxRuntime.Update(worldId,WORLD,new VeilFxRuntime.Position(i,0,0),i));worldRuntime.tick(i);
        }
        var wf=worldRuntime.snapshot(8,.5).getFirst();
        var wp=VeilFxTransforms.place(VeilFxEvaluator.evaluate(worldGraph,wf.ageTicks()),a1->VeilFxTransforms.Pose.at(new VeilFxTransforms.V(wf.position().x(),0,0))).getFirst();
        var births=VeilFxParticles.sample(wp,worldGraph,wf.ageTicks(),1,16,wf);
        check(births.size()>1&&births.getLast().pose().origin().x()==0,"world particles retain birth location");
        worldRuntime.update(new VeilFxRuntime.Update(worldId,WORLD,new VeilFxRuntime.Position(1000,0,0),9));worldRuntime.tick(9);
        var jumped=worldRuntime.snapshot(9,.5).getFirst();
        var jp=VeilFxTransforms.place(VeilFxEvaluator.evaluate(worldGraph,jumped.ageTicks()),a1->VeilFxTransforms.Pose.at(new VeilFxTransforms.V(1000,0,0))).getFirst();
        check(VeilFxParticles.sample(jp,worldGraph,jumped.ageTicks(),1,16,jumped).stream().allMatch(p->p.pose().origin().x()==1000),"world particles clear across teleport");
        var cinematic=List.of(new VeilFxCinematics.Cue(10,2,2,0xff0000,.5),
                new VeilFxCinematics.Cue(20,2,2,0x00ff00,.5));
        var mixed=VeilFxCinematics.mix(cinematic,new VeilFxCinematics.Controls(1,1,true));
        check(mixed.pitch()==3&&mixed.roll()==3&&(mixed.argb()&0xffffff)==0x00ff00,"cinematic priority and motion caps");
        var reduced=VeilFxCinematics.mix(cinematic,new VeilFxCinematics.Controls(.25,0,true));
        check(reduced.pitch()==1&&reduced.roll()==1&&reduced.argb()==0,"independent motion and flash controls");
        var noShake=VeilFxCinematics.mix(cinematic,new VeilFxCinematics.Controls(1,.5,false));
        check(noShake.pitch()==0&&noShake.roll()==0&&(noShake.argb()>>>24)==64,"shake off preserves scaled overlay");
        var authored=VeilFxGraphEdits.addTransform(pathGraph);
        check(authored.nodes().size()==3&&authored.nodes().getLast().renderer()==Renderer.TRANSFORM,"Studio adds transform");
        var duplicated=VeilFxGraphEdits.duplicate(authored,0);
        check(duplicated.nodes().size()==4&&!duplicated.nodes().getLast().id().equals(tubeNode.id()),"Studio duplicate unique layer");
        var keyed=VeilFxGraphEdits.putKey(duplicated,0,VeilFxGraphEdits.Channel.WIDTH,.5,2);
        check(keyed.nodes().getFirst().width().sample(.5)==2&&duplicated.nodes().getFirst().width().sample(.5)==1,"Studio immutable keyframe");
        check(VeilFxGraphEdits.removeKey(keyed,0,VeilFxGraphEdits.Channel.WIDTH,.5).nodes().getFirst().width().equals(tubeNode.width()),"Studio key removal");
        invalid(()->VeilFxGraphEdits.putKey(keyed,0,VeilFxGraphEdits.Channel.OPACITY,.5,2));
        invalid(()->VeilFxGraphEdits.removeKey(keyed,0,VeilFxGraphEdits.Channel.HEIGHT,0));
        check(VeilFxGraphEdits.removeNode(duplicated,3).equals(authored),"Studio leaf deletion");
        invalid(()->VeilFxGraphEdits.removeNode(new VeilFxGraph("maxmod:parents",1,20,false,List.of(childSpatial,rootSpatial)),1));
        check(VeilFxJson.decode(VeilFxJson.encode(keyed)).equals(keyed),"Studio edited graph export");
        var impact=VeilFxMoveProfiles.Impact.DEFAULT;
        check(impact.count()==13&&impact.expansion()==3&&impact.shockwave()==0,"second impact preserves defaults");
        var changedImpact=impact.channel(5,24).channel(7,.7).channel(0,0).palette(0x55aaff);
        check(changedImpact.count()==24&&changedImpact.shockwave()==.7&&changedImpact.core()==0&&impact.core()==1,"independent impact layers");
        check(impact.tint(0x123456,.66)==0x123456&&changedImpact.tint(0,1)==0x55aaff,"palette default and override");
        invalid(()->impact.channel(5,33));
        invalid(()->impact.channel(3,Double.NaN));
        var profile=new VeilFxMoveProfiles.Style(1,1,1,changedImpact);
        check(profile.withImpact(impact).equals(VeilFxMoveProfiles.Style.DEFAULT),"impact reset");
        var joint=VeilFxPoseClip.Joint.RIGHT_ARM;
        var axis=VeilFxPoseClip.Axis.PITCH;
        var poseTrack=VeilFxPoseClip.EMPTY.put(new VeilFxPoseClip.Key(joint,axis,0,0)).put(new VeilFxPoseClip.Key(joint,axis,1,90));
        check(poseTrack.sample(joint,axis,.5)==45,"pose key interpolation");
        check(poseTrack.sample(joint,axis,.25)==14.0625,"pose smooth interpolation");
        check(poseTrack.sample(VeilFxPoseClip.Joint.LEFT_ARM,axis,.5)==0,"independent joint tracks");
        var newPose=poseTrack.put(new VeilFxPoseClip.Key(joint,axis,.5,-20));
        check(newPose.sample(joint,axis,.5)==-20&&poseTrack.sample(joint,axis,.5)==45,"immutable player key editing");
        check(newPose.remove(joint,axis,.5).equals(poseTrack),"remove player key");
        invalid(()->new VeilFxPoseClip.Key(joint,axis,.5,181));
        invalid(()->new VeilFxPoseClip.Key(joint,VeilFxPoseClip.Axis.X,.5,9));
        invalid(()->new VeilFxPoseClip.Key(joint,axis,Double.NaN,0));
        var absoluteMotion=new VeilFxPoseClip(List.of(new VeilFxPoseClip.Key(joint,axis,0,-30,true),new VeilFxPoseClip.Key(joint,axis,1,60,true)));
        check(absoluteMotion.resolve(joint,axis,.5,70)==15,"captured tracks replace native joint axis");
        check(absoluteMotion.resolve(VeilFxPoseClip.Joint.LEFT_ARM,axis,.5,70)==70,"unkeyed axes preserve native pose");
        check(poseTrack.resolve(joint,axis,.5,10)==55,"legacy additive track preserved");
        invalid(()->absoluteMotion.put(new VeilFxPoseClip.Key(joint,axis,.5,0)));
        check(absoluteMotion.replaceJoint(joint,List.of()).equals(VeilFxPoseClip.EMPTY),"clear joint restores native track");
        var nativeKeys=new java.util.ArrayList<VeilFxPoseClip.Key>();
        for(var j:VeilFxPoseClip.Joint.vanilla())for(var captureAxis:VeilFxPoseClip.Axis.values())for(int i=0;i<=12;i++)
            nativeKeys.add(new VeilFxPoseClip.Key(j,captureAxis,Math.rint(i*1000d/12)/1000d,captureAxis.ordinal()<3?0:12,true));
        var capturedMotion=new VeilFxPoseClip(nativeKeys);
        check(capturedMotion.keys().size()==468,"full original pose capture fits key budget");
        check(capturedMotion.resolve(VeilFxPoseClip.Joint.RIGHT_LEG,VeilFxPoseClip.Axis.Y,.5,0)==12,"absolute translation retains rig origin");
        var startupProject=VeilFxPhaseProjects.empty(VeilFxMoveProfiles.Phase.FIST_STARTUP);
        var capturedProject=new VeilFxPhaseProjects.Project(startupProject.graph(),capturedMotion,true);
        check(VeilFxPhaseProjects.decode(VeilFxMoveProfiles.Phase.FIST_STARTUP,VeilFxPhaseProjects.encode(VeilFxMoveProfiles.Phase.FIST_STARTUP,capturedProject)).equals(capturedProject),"absolute native animation export roundtrip");
        System.out.println("VeilFX foundation checks passed");
    }

    private static void checkKaguneProfiles(){
        var defaults=dev.maxmod.client.KaguneProfiles.defaults(5);
        check(defaults.limbs().size()==6,"Complete Centipede profile count");
        var mat=defaults.material().withGlow(false,0).withGlow(true,1.75f);
        check(mat.glow(false)==0&&mat.glow(true)==1.75f&&mat.withTint(true,0x334455).glow(true)==1.75f,"independent Kagune emission and tint");
        invalid(()->mat.withGlow(false,Float.NaN));
        var limb=defaults.at(0).point(2,new dev.maxmod.client.KaguneProfiles.Point(.1f,0,-.2f,1.25f));
        invalid(()->limb.point(0,dev.maxmod.client.KaguneProfiles.Point.DEFAULT));
        var curve=limb.curve(false).put(.5f,.25f);
        check(curve.sample(.5f)==.25f&&curve.sample(0)==0&&curve.sample(1)==1,"Kagune growth curve endpoints");
        var clip=VeilFxPoseClip.EMPTY.put(new VeilFxPoseClip.Key(VeilFxPoseClip.Joint.BODY,VeilFxPoseClip.Axis.PITCH,.5,24));
        var edited=defaults.material(mat).limb(0,limb.curve(false,curve)).pose(dev.maxmod.client.KaguneProfiles.PosePhase.VAULT,clip);
        var gson=new com.google.gson.Gson();
        var doc=new com.google.gson.JsonObject();doc.addProperty("schema",5);doc.add("forms",gson.toJsonTree(java.util.Map.of("5",edited)));
        check(dev.maxmod.client.KaguneProfiles.decode(gson.toJson(doc)).get(5).equals(edited),"Kagune schema 5 roundtrip");
        var legacy=gson.toJsonTree(defaults).getAsJsonObject();legacy.getAsJsonObject("material").remove("fleshGlow");legacy.getAsJsonObject("material").remove("shellGlow");legacy.remove("poses");
        doc.addProperty("schema",3);doc.add("forms",gson.toJsonTree(java.util.Map.of("5",legacy)));
        check(dev.maxmod.client.KaguneProfiles.decode(gson.toJson(doc)).get(5).equals(defaults),"legacy Kagune material defaults to native glow");
        doc.add("forms",gson.toJsonTree(java.util.Map.of("3",legacy)));
        invalid(()->dev.maxmod.client.KaguneProfiles.decode(gson.toJson(doc)));
        var slot=dev.maxmod.client.KaguneProfiles.TextureSlot.FLEXIBLE;
        String a="maxmod:textures/veilfx/imported/"+"a".repeat(64)+".png",b="maxmod:textures/veilfx/imported/"+"b".repeat(64)+".png";
        var atlas=new dev.maxmod.client.KaguneProfiles.Atlas(List.of(a,b),3);
        var animated=edited.material(edited.material().atlas(slot,atlas));
        check(animated.material().textureAt(slot,0).equals(a)&&animated.material().textureAt(slot,3).equals(b)&&animated.material().textureAt(slot,6).equals(a),"Kagune atlas frame selection loops");
        check(animated.material().withGlow(false,.5f).atlases().get(slot).equals(atlas),"material edits preserve atlas");
        check(animated.material().texture(slot,a).atlases().isEmpty(),"static replacement clears atlas");
        invalid(()->new dev.maxmod.client.KaguneProfiles.Atlas(List.of(a),3));
        invalid(()->new dev.maxmod.client.KaguneProfiles.Atlas(List.of(a,"../bad.png"),3));
        doc.addProperty("schema",7);doc.add("forms",gson.toJsonTree(java.util.Map.of("5",animated)));
        check(dev.maxmod.client.KaguneProfiles.decode(gson.toJson(doc)).get(5).equals(animated),"Kagune schema 7 animated profile roundtrip");
    }

    private static void checkKaguneProgression() {
        for(var form:dev.maxmod.KaguneForm.values()){
            for(int stage:new int[]{1,2,3,4,8}){
                boolean spring=form.spaceSpring(stage,true);
                check(spring==(form!=dev.maxmod.KaguneForm.WATER&&form!=dev.maxmod.KaguneForm.DRAGON_BURROW&&!form.extendedMovement(stage)),
                        "Kagune ground Space action available or explicit traversal");
            }
        }
        check(dev.maxmod.KaguneForm.WATER.spaceSpring(1,false)&&!dev.maxmod.KaguneForm.WATER.spaceSpring(1,true),"Preserve water airborne boost");
        check(dev.maxmod.KaguneInstinct.exhaustion(0)>dev.maxmod.KaguneInstinct.exhaustion(25)
                &&dev.maxmod.KaguneInstinct.exhaustion(25)>dev.maxmod.KaguneInstinct.exhaustion(100),"Sanity hunger scaling");
        check(dev.maxmod.KaguneInstinct.interruptionTicks(26)==0
                &&dev.maxmod.KaguneInstinct.interruptionTicks(25)==8
                &&dev.maxmod.KaguneInstinct.interruptionTicks(0)==12,"Bounded instability interruption");
        check(dev.maxmod.KaguneInstinct.fraying(100)==0
                &&dev.maxmod.KaguneInstinct.fraying(50)>0
                &&dev.maxmod.KaguneInstinct.fraying(0)==1,"Continuous fraying");
        var codes=new java.util.HashSet<Float>();
        for(var v:dev.maxmod.KaguneTechnique.values()){
            check(dev.maxmod.KaguneTechnique.of(v.shape,v.stage)==v,"Kagune live stage lookup");
            for(var spell:new Spell[]{Spell.KAGUNE_VAULT,Spell.KAGUNE_IMPALE,Spell.KAGUNE_BARRAGE}){
                float scale=v.visualScale(spell);var decoded=dev.maxmod.KaguneTechnique.visual(scale);
                check(codes.add(scale)&&decoded!=null&&decoded.variant()==v&&decoded.slot()==dev.maxmod.KaguneTechnique.slot(spell),"Kagune variant wire identity");
                var phase=VeilFxMoveProfiles.kagunePhase(decoded);
                check(phase.spell==spell&&phase.duration==decoded.duration()&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.KAGUNE_GROUND,scale)==phase,"Kagune editor phase mapping");
                int key=dev.maxmod.client.KaguneProfiles.variantKey(decoded);
                check(dev.maxmod.client.KaguneProfiles.defaults(key).limbs().size()>=v.limbs,"Kagune variant anatomy profile");
            }
        }
        check(codes.size()==33,"All 33 Kagune variants");
        for(var v:new dev.maxmod.KaguneTechnique[]{dev.maxmod.KaguneTechnique.CLAW,dev.maxmod.KaguneTechnique.REFINED})
            for(var spell:new Spell[]{Spell.KAGUNE_VAULT,Spell.KAGUNE_IMPALE,Spell.KAGUNE_BARRAGE}){
                float scale=v.visualScale(spell,true);var decoded=dev.maxmod.KaguneTechnique.visual(scale);
                check(codes.add(scale)&&decoded!=null&&decoded.enhanced()&&decoded.variant()==v,"Enhanced variant identity");
                check(VeilFxMoveProfiles.kagunePhase(decoded).spell==spell,"Enhanced phase mapping");
            }
        check(codes.size()==39,"All 39 standard and enhanced variants");
        check(dev.maxmod.KaguneMastery.dominion(2)==1&&dev.maxmod.KaguneMastery.dominion(3)==2&&dev.maxmod.KaguneMastery.dominion(5)==3&&dev.maxmod.KaguneMastery.dominion(8)==4,"Dominion stages");
        check(dev.maxmod.KaguneMastery.NODE_MAX==15&&dev.maxmod.KaguneMastery.DOMINION_RANGE_SQ==14400&&dev.maxmod.KaguneMastery.DOMINION_NODE_RANGE_SQ==729&&dev.maxmod.KaguneMastery.DOMINION_LOCK_RANGE==84,"Expanded Dominion range and node cap");
        check(!dev.maxmod.KaguneMastery.collectiveReady(14)&&dev.maxmod.KaguneMastery.collectiveReady(15),"Collective requires full expanded network");
        check(dev.maxmod.KaguneMastery.recovery(15,2)<15&&dev.maxmod.KaguneMastery.reach(3)>1,"Refinement stage benefits");
        var feet=new net.minecraft.world.phys.Vec3(2,64,3);
        for(int limb=0;limb<6;limb++){
            var muzzle=dev.maxmod.KaguneAnchors.bladeMuzzle(limb);
            for(float yaw:new float[]{0,90,180,-90}){
                var world=dev.maxmod.KaguneAnchors.world(feet,yaw,muzzle);
                check(dev.maxmod.KaguneAnchors.local(feet,yaw,world).distanceToSqr(muzzle)<.000001,"Kagune muzzle anchor roundtrip");
            }
        }
        check(dev.maxmod.KaguneAnchors.bladeMuzzle(0).x*dev.maxmod.KaguneAnchors.bladeMuzzle(1).x<0,"Alternating blade sides");
        check(dev.maxmod.KaguneTechnique.visual(-99)==null&&dev.maxmod.KaguneTechnique.visual(-133)==null,"Reject out-of-range variant codes");
        int[] expected = {1, 4, 4, 4, 6};
        for (int rank = 1; rank <= 5; rank++) {
            check(KaguneForm.bloodTendrils(rank, 100) == 1
                    && KaguneForm.bloodTendrils(rank, 0) == expected[rank - 1], "Blood Tendrils mastery and exhaustion");
            check(KaguneForm.centipedeStage(rank, 100) == 1, "Every rank starts Centipede with one tail");
        }
        check(KaguneForm.bloodStage(5,76)==KaguneForm.BLOOD_SINGLE
                && KaguneForm.bloodStage(5,75)==KaguneForm.BLOOD_FOUR
                && KaguneForm.bloodStage(5,50)==KaguneForm.BLOOD_LARGE
                && KaguneForm.bloodStage(5,1)==KaguneForm.BLOOD_LARGE
                && KaguneForm.bloodStage(5,0)==KaguneForm.BLOOD_FRAYED, "Four Blood sanity stages");
        check(KaguneForm.bloodStage(2,0)==KaguneForm.BLOOD_FOUR
                && KaguneForm.bloodStage(3,0)==KaguneForm.BLOOD_LARGE, "Blood mastery gates");
        check(KaguneForm.bloodWidth(KaguneForm.BLOOD_SINGLE)<1
                && KaguneForm.bloodWidth(KaguneForm.BLOOD_LARGE)>1
                && KaguneForm.bloodWidth(KaguneForm.BLOOD_FRAYED)>.78
                && KaguneForm.bloodLength(KaguneForm.BLOOD_FRAYED)<.75, "Distinct Blood proportions");
        check(KaguneForm.BLOOD.extendedMovement(KaguneForm.BLOOD_LARGE)
                && KaguneForm.BLOOD.extendedMovement(KaguneForm.BLOOD_FRAYED)
                && !KaguneForm.BLOOD.extendedMovement(KaguneForm.BLOOD_FOUR)
                && KaguneForm.CENTIPEDE.extendedMovement(3)
                && !KaguneForm.CENTIPEDE.extendedMovement(2)
                && KaguneForm.REFINED_TENDRIL.extendedMovement(1), "Extended movement eligibility");
        for(int count:new int[]{2,6}) {
            int last=-1;
            for(int i=0;i<count*2;i++){
                last=KaguneForm.nextLimb(last,count);
                check(last==i%count,"Round-robin appendage selection");
            }
        }
        check(dev.maxmod.client.KaguneMotion.staggerAge(5,0,0,6,7) >
                dev.maxmod.client.KaguneMotion.staggerAge(5,1,0,6,7), "Independent appendage clocks");
        check(KaguneForm.centipedeStage(1, 0) == 1 && KaguneForm.centipedeStage(2, 0) == 1,
                "Centipede sanity cannot bypass mastery");
        check(KaguneForm.centipedeStage(3, 61) == 1 && KaguneForm.centipedeStage(3, 60) == 2
                && KaguneForm.centipedeStage(4, 0) == 2, "Second Centipede tail threshold");
        check(KaguneForm.centipedeStage(5, 26) == 2 && KaguneForm.centipedeStage(5, 25) == 3,
                "Only mastered Centipede can reach the combined stage");
        check(TechniqueProgression.forSpell(Spell.REFINED_KAGUNE).requirements()
                .equals(List.of(new TechniqueProgression.Requirement(Spell.CENTIPEDE, Spell.CENTIPEDE.perfectedGoal()))),
                "Refined Kagune unlock uses existing maximum Centipede progression");
        check(TechniqueProgression.forSpell(Spell.KAGUNE_DRAGON).requirements()
                .equals(List.of(new TechniqueProgression.Requirement(Spell.REFINED_KAGUNE, Spell.REFINED_KAGUNE.perfectedGoal()))),
                "Dragon wish prerequisite matches Refined Kagune mastery");
        for (boolean thrust : new boolean[]{false, true}) {
            for (int sample = 0; sample <= 100; sample++) {
                var pose = dev.maxmod.client.KaguneMotion.swordAngles(sample / 100f, thrust, 1);
                // With the blade along the arm, a strong downward axis would drive the tip into the ground.
                check(Math.cos(pose.pitch()) * Math.cos(pose.roll()) < .51, "Sword stays above a steep drop throughout the slash");
            }
            var rest = dev.maxmod.client.KaguneMotion.swordAngles(0, thrust, 0);
            check(Math.abs(rest.pitch())<.001 && Math.abs(rest.roll()-1.24)<.001, "Sword idle strictly lateral");
            var coil = dev.maxmod.client.KaguneMotion.swordAngles(.21f, thrust, 0);
            var release = dev.maxmod.client.KaguneMotion.swordAngles(.60f, thrust, 0);
            check(coil.pitch() > rest.pitch() && release.pitch() < rest.pitch()
                    && dev.maxmod.client.KaguneMotion.swordAngles(1, thrust, 0).equals(rest),
                    "Sword coils, releases forward and returns to its outward stance");
        }
    }

    private static void checkVastoPhases() {
        check(VeilFxMoveProfiles.phases(Spell.SUDO_VASTO_LORDE).subList(0, 2).equals(List.of(Phase.SUDO_CHARGE, Phase.SUDO_RISE)),
                "Sudō Studio presents charge before reveal");
        check(TechniqueProgression.forSpell(Spell.HOLLOWFICATION).requirements().equals(List.of(
                new TechniqueProgression.Requirement(Spell.BALA, 50), new TechniqueProgression.Requirement(Spell.PESQUISA, 0),
                new TechniqueProgression.Requirement(Spell.HIERRO, 15))),
                "Hollowfication has a Hollow-only fragment route");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PRESSURE, 11) == Phase.PESQUISA_INCOMPLETE_SCAN
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PRESSURE, 12) == Phase.PESQUISA_PRIMAL_SCAN
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PRESSURE, 11.5f) == null,
                "Private Hollow perception phases resolve independently");
        var hierroPhases = List.of(Phase.HIERRO_INCOMPLETE_FORM, Phase.HIERRO_PRIMAL_FORM,
                Phase.HIERRO_INCOMPLETE_HIT, Phase.HIERRO_PRIMAL_HIT);
        for (int i = 0; i < hierroPhases.size(); i++) {
            Phase phase = hierroPhases.get(i);
            check(dev.maxmod.HollowReiatsu.Beat.byId(17 + i).id == 17 + i
                    && VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PRESSURE, 17 + i) == phase
                    && VeilFxMoveProfiles.phases(Spell.HIERRO).contains(phase),
                    "Hierro server beat maps to independent Studio phase " + phase);
            var layers = VeilFxNativeImpactLayers.defaults(phase);
            check(layers.stream().anyMatch(n -> n.renderer() == VeilFxGraph.Renderer.NATIVE_VASTO_INK)
                    && layers.stream().anyMatch(n -> n.renderer() == VeilFxGraph.Renderer.NATIVE_VASTO_FLOW),
                    "Hierro native phase retains separate ink and flow " + phase);
        }
        check(Spell.NEGACION.retired()&&!Spell.NEGACION.hasTechniqueFragment(),"Supreme Negacion does not restore retired progression");
        check(Phase.ABSOLUTE_DEFLECT.spell==Spell.TRUE_VASTO_LORDE&&VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PRESSURE,36)==Phase.ABSOLUTE_DEFLECT,"Supreme Negacion retains stable form-owned visual mapping");
        check(VeilFxNativeImpactLayers.defaults(Phase.ABSOLUTE_DEFLECT).stream().anyMatch(n->n.renderer()==Renderer.NATIVE_VASTO_INK)&&VeilFxNativeImpactLayers.defaults(Phase.ABSOLUTE_DEFLECT).stream().anyMatch(n->n.renderer()==Renderer.NATIVE_VASTO_FLOW),"Supreme Negacion exposes membrane and edge layers");
        check(dev.maxmod.HollowInstinct.validTime(101,100,18)&&dev.maxmod.HollowInstinct.validTime(118,100,18)
                &&!dev.maxmod.HollowInstinct.validTime(100,100,18)&&!dev.maxmod.HollowInstinct.validTime(119,100,18),"Instinct transition bounds");
        check(dev.maxmod.HollowInstinct.chargeTicks(40,dev.maxmod.HollowInstinct.Link.DOBLE_GRAN)==30
                &&dev.maxmod.HollowInstinct.chargeTicks(40,dev.maxmod.HollowInstinct.Link.MELEE_CAST)==34
                &&dev.maxmod.HollowInstinct.chargeTicks(40,dev.maxmod.HollowInstinct.Link.NONE)==40,"Instinct changes windup only");
        for(int beat=41;beat<=48;beat++){
            var phase=VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PRESSURE,beat);
            check(dev.maxmod.HollowReiatsu.Beat.byId(beat)!=null&&phase!=null&&phase.spell==Spell.TRUE_VASTO_LORDE
                    &&VeilFxNativeImpactLayers.defaults(phase).size()==2,"Independent Instinct pressure phase "+beat);
        }
        for(int beat=49;beat<=53;beat++){
            var phase=VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PRESSURE,beat);
            check(dev.maxmod.HollowReiatsu.Beat.byId(beat)!=null&&phase!=null&&phase.spell==Spell.TRUE_VASTO_LORDE&&VeilFxNativeImpactLayers.defaults(phase).size()==2,"Absolute Reiatsu phase "+beat);
        }
        check(dev.maxmod.HollowAnatomy.supremeBody(37)==0&&dev.maxmod.HollowAnatomy.supremeBody(82)==1
                &&dev.maxmod.HollowAnatomy.supremeHead(57)==0&&dev.maxmod.HollowAnatomy.supremeHead(96)==1,"Controlled anatomy shares staged entry clock");
        check(VeilFxPhaseProjects.nativeCastPhase(Phase.TRUE_VASTO_CONVERGENCE)==MagicNetwork.CastPhase.CHARGE
                &&VeilFxPhaseProjects.nativeCastPhase(Phase.ABSOLUTE_RISE)==MagicNetwork.CastPhase.RELEASE,"Supreme cinematic exposes native pose tracks");
        check(dev.maxmod.HollowReiatsu.Beat.byId(56) == null
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PRESSURE, 56) == null,
                "Unknown Hollow beat remains rejected");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.BALA,.23f,MagicNetwork.VisualOrigin.BALA_INCOMPLETE)
                == Phase.BALA_INCOMPLETE_FLIGHT
                && VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.BALA,.23f,MagicNetwork.VisualOrigin.BALA_REBIRTH)
                == Phase.BALA_REBIRTH_FLIGHT
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.BALA,.23f)==Phase.BALA_FLIGHT,
                "Bala keeps normal, Incomplete and Rebirth flight projects distinct");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.CERO,.23f,MagicNetwork.VisualOrigin.BALA_REBIRTH)==null
                && VeilFxNativeImpactLayers.defaults(Phase.BALA_INCOMPLETE_FLIGHT).size()==3
                && VeilFxNativeImpactLayers.defaults(Phase.BALA_REBIRTH_FLIGHT).size()==3,
                "Transformed Bala rejects unrelated effects and exposes three original geometry layers");
        for(var origin:List.of(MagicNetwork.VisualOrigin.GRAN_INCOMPLETE,MagicNetwork.VisualOrigin.GRAN_REBIRTH)){
            var charge=VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.GRAN_CHARGE,.5f,origin);
            var release=VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.GRAN_CERO,5f,origin);
            check(charge==(origin==MagicNetwork.VisualOrigin.GRAN_INCOMPLETE?Phase.GRAN_INCOMPLETE_CHARGE:Phase.GRAN_PRIMAL_CHARGE)
                    &&release==(origin==MagicNetwork.VisualOrigin.GRAN_INCOMPLETE?Phase.GRAN_INCOMPLETE_RELEASE:Phase.GRAN_PRIMAL_RELEASE)
                    && VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.CERO,5f,origin)==null,
                    "Gran Rey form origin maps to charge and release only");
            check(VeilFxNativeImpactLayers.defaults(charge).size()==3
                    &&VeilFxNativeImpactLayers.defaults(release).size()==4
                    &&VeilFxPhaseProjects.nativeCastPhase(charge)==MagicNetwork.CastPhase.CHARGE
                    &&VeilFxPhaseProjects.nativeCastPhase(release)==MagicNetwork.CastPhase.RELEASE,
                    "Gran transformed charge, volume, spirals, pressure and depth are independently editable");
        }
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.GRAN_CHARGE,.5f)==Phase.GRAN_CHARGE
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.GRAN_CERO,5f)==Phase.GRAN_RELEASE,
                "Ordinary Gran Rey profile remains unchanged");
        var doblePhases=List.of(Phase.DOBLE_INCOMPLETE_RIGHT_CHARGE,Phase.DOBLE_INCOMPLETE_LEFT_CHARGE,Phase.DOBLE_PRIMAL_RIGHT_CHARGE,Phase.DOBLE_PRIMAL_LEFT_CHARGE,Phase.DOBLE_INCOMPLETE_RIGHT_SWEEP,Phase.DOBLE_INCOMPLETE_LEFT_SWEEP,Phase.DOBLE_PRIMAL_RIGHT_SWEEP,Phase.DOBLE_PRIMAL_LEFT_SWEEP);
        for(var phase:doblePhases){
            var origin=phase.name().contains("PRIMAL")?MagicNetwork.VisualOrigin.DOBLE_REBIRTH:MagicNetwork.VisualOrigin.DOBLE_INCOMPLETE;
            check(VeilFxMoveProfiles.taggedPhase(phase.effect,phase.sampleScale,origin)==phase,
                    "Transformed Doble routes distinct hand and form: "+phase);
            check(VeilFxNativeImpactLayers.defaults(phase).size()==(phase.effect==MagicNetwork.Effect.CERO_CHARGE?3:4),
                    "Transformed Doble exposes charge or sweep geometry and depth");
            var cast=phase.effect==MagicNetwork.Effect.CERO_CHARGE?MagicNetwork.CastPhase.CHARGE:MagicNetwork.CastPhase.CHANNEL;
            check(VeilFxPhaseProjects.nativeCastPhase(phase)==cast&&VeilFxPhaseProjects.motionForCast(Spell.CERO_DOBLE,cast,phase)==phase,
                    "Transformed Doble clip is driven by actual charge/channel phase "+phase);
            check(VeilFxPhaseProjects.motionForCast(Spell.CERO_DOBLE,cast,null)!=phase,"Do not infer a hand variant without a visual");
        }
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.CERO_DOBLE,0,MagicNetwork.VisualOrigin.DOBLE_REBIRTH)==null,
                "Transformed sweep does not alias ordinary burst");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.CERO,-6,MagicNetwork.VisualOrigin.POINT_BLANK_INCOMPLETE)==Phase.POINT_BLANK_INCOMPLETE_BEAM
                && VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.CERO,-6,MagicNetwork.VisualOrigin.POINT_BLANK_REBIRTH)==Phase.POINT_BLANK_PRIMAL_BEAM
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.CERO,-6)==Phase.CERO_POINT_BLANK,
                "Point Blank retains ordinary and separate transformed release profiles");
        for(var phase:List.of(Phase.POINT_BLANK_INCOMPLETE_BEAM,Phase.POINT_BLANK_PRIMAL_BEAM))
            check(VeilFxNativeImpactLayers.defaults(phase).size()==3&&phase.spell==Spell.POINT_BLANK_CERO
                    &&VeilFxNativeImpactLayers.vasto(phase),"Point Blank uses actual native core, shell and ring layers");
        check(VeilFxMoveProfiles.phases(Spell.POINT_BLANK_CERO).containsAll(List.of(Phase.CERO_POINT_BLANK,Phase.POINT_BLANK_INCOMPLETE_BEAM,Phase.POINT_BLANK_PRIMAL_BEAM)),
                "All Point Blank releases appear under their actual technique");
        check(VeilFxPhaseProjects.motionForCast(Spell.POINT_BLANK_CERO,MagicNetwork.CastPhase.RELEASE,null)==Phase.CERO_POINT_BLANK
                &&VeilFxPhaseProjects.motionForCast(Spell.POINT_BLANK_CERO,MagicNetwork.CastPhase.RELEASE,Phase.POINT_BLANK_PRIMAL_BEAM)==Phase.POINT_BLANK_PRIMAL_BEAM,
                "Point Blank selects the observed form clip and preserves ordinary fallback");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.CERO,-6,MagicNetwork.VisualOrigin.POINT_BLANK_SUPREME)==Phase.POINT_BLANK_SUPREME_BEAM
                &&VeilFxNativeImpactLayers.vasto(Phase.POINT_BLANK_SUPREME_BEAM)&&VeilFxNativeImpactLayers.defaults(Phase.POINT_BLANK_SUPREME_BEAM).size()==3,"Supreme Point Blank has independent native layers");
        check(VeilFxMoveProfiles.taggedPhase(MagicNetwork.Effect.HOLLOW_WARD,1,MagicNetwork.VisualOrigin.HIERRO_PLATE_SUPREME)==Phase.HIERRO_PLATE_SUPREME
                &&VeilFxNativeImpactLayers.defaults(Phase.HIERRO_PLATE_SUPREME).size()==2,"Absolute Hierro has independent plates and edges");
        for(var phase:List.of(Phase.HIERRO_PLATE_ORDINARY,Phase.HIERRO_PLATE_INCOMPLETE,Phase.HIERRO_PLATE_PRIMAL,
                Phase.GARGANTA_APERTURE_OPEN,Phase.GARGANTA_APERTURE_STABLE,Phase.GARGANTA_APERTURE_CLOSE)){
            var origin=VeilFxMoveProfiles.origin(phase);
            check(VeilFxMoveProfiles.taggedPhase(phase.effect,phase.sampleScale,origin)==phase
                    &&VeilFxNativeImpactLayers.defaults(phase).size()==2,
                    "Persistent Hollow utility native project "+phase);
        }
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_WARD,110)==null
                &&VeilFxMoveProfiles.phase(MagicNetwork.Effect.GATE_PORTAL,1)==null,
                "Synthetic client utility phases do not alias ordinary untagged events");
        var hollowContacts = List.of(Phase.BALA_INCOMPLETE_MUZZLE,
                Phase.BALA_PRIMAL_MUZZLE,
                Phase.BALA_INCOMPLETE_CONTACT,
                Phase.BALA_PRIMAL_CONTACT,
                Phase.CERO_INCOMPLETE_CONTACT,
                Phase.CERO_PRIMAL_CONTACT,
                Phase.GRAN_INCOMPLETE_CONTACT,
                Phase.GRAN_PRIMAL_CONTACT,
                Phase.POINT_BLANK_INCOMPLETE,
                Phase.POINT_BLANK_PRIMAL);
        for (int i=0;i<hollowContacts.size();i++) {
            Phase phase=hollowContacts.get(i);
            check(dev.maxmod.HollowReiatsu.Beat.byId(21+i).id==21+i
                    && VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_PRESSURE,21+i)==phase
                    && VeilFxMoveProfiles.phases(phase.spell).contains(phase)
                    && VeilFxNativeImpactLayers.defaults(phase).size()==2,
                    "Independent transformed Hollow technique contact/muzzle layers " + phase);
        }
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_MELEE, -7) == Phase.HOLLOW_INCOMPLETE_SWORD
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_MELEE, 11) == Phase.HOLLOW_PRIMAL_MELEE
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.HOLLOW_MELEE, 16) == null,
                "Hollow melee distinguishes form and weapon while keeping airborne combinations");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.CAJA_BIND, .68f) == Phase.CAJA_HOLLOW_BIND
                && VeilFxNativeImpactLayers.defaults(Phase.CAJA_HOLLOW_BIND).stream()
                        .anyMatch(layer -> layer.renderer() == VeilFxGraph.Renderer.NATIVE_VASTO_INK),
                "Caja live containment has editable geometry independent of expiry");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.REBIRTH_AURA, -1) == Phase.HOLLOW_MASK_AURA
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.REBIRTH_AURA, 1) == Phase.HOLLOW_PRIMAL_AURA,
                "Mask and Rebirth sustained pressure use separate projects");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.SONIDO, 1) == Phase.SONIDO_STEP
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.SONIDO, 2) == Phase.SONIDO_MASK
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.SONIDO, 3) == Phase.SONIDO_INCOMPLETE
                && VeilFxMoveProfiles.phase(MagicNetwork.Effect.SONIDO, 4) == Phase.SONIDO_REBIRTH
                && VeilFxNativeImpactLayers.defaults(Phase.SONIDO_REBIRTH).size() == 3,
                "Sonido uses form-specific departure, path and arrival layers");
        var eyes = new net.minecraft.world.phys.Vec3(2,8,5);
        var up = dev.maxmod.HollowAnatomy.rebirthFocus(eyes, -90, 0, 1);
        var north = dev.maxmod.HollowAnatomy.rebirthFocus(eyes, 0, 180, 1);
        check(up.y > 9 && north.z < 4 && Math.abs(north.y - 8.032) < .001,
                "Rebirth muzzle tracks head pitch and yaw including vertical aim");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.REBIRTH_RITUAL, 1)
                == Phase.VASTO_RITUAL, "True ritual keeps its own phase");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.REBIRTH_RITUAL, -1)
                == Phase.SUDO_CHARGE, "Sudō concentration has its own phase");
        check(VeilFxMoveProfiles.phase(MagicNetwork.Effect.REBIRTH_RISE, -1)
                == Phase.SUDO_RISE, "Sudō reveal has its own phase");
        check(VeilFxPhaseProjects.nativeCastPhase(Phase.SUDO_CHARGE) == MagicNetwork.CastPhase.CHARGE
                && VeilFxPhaseProjects.nativeCastPhase(Phase.SUDO_RISE) == MagicNetwork.CastPhase.RELEASE,
                "Sudō Studio follows the live charge and reveal clocks");
    }
}

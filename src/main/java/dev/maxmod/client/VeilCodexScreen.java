package dev.maxmod.client;

import dev.maxmod.Spell;
import dev.maxmod.DisciplineStages;
import dev.maxmod.TechniqueProgression;
import dev.maxmod.TrialSite;
import java.util.Arrays;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.MouseButtonEvent;

final class VeilCodexScreen extends MatrixScreen {
    private static final int WIDTH = 296;
    private static final int HEIGHT = 228;
    private static final int INK = 0xfff0ddba;
    private static final int MUTED = 0xffbfb3c7;
    static final List<Spell> CATALOG = Arrays.stream(Spell.values())
            .filter(spell -> !spell.retired() && spell != Spell.SENBONZAKURA_KAGEYOSHI && !spell.creativeOnly() && spell.category != Spell.Category.CLASS).toList();
    static List<Spell> catalog(){return CATALOG.stream().filter(MagicClient::visibleTechnique).toList();}
    private final List<String> DISCIPLINES = catalog().stream().map(TechniqueProgression::discipline).distinct().sorted().toList();

    private int left, top, disciplineIndex, techniqueIndex;
    private boolean showTrials;
    private boolean showPath = true;
    private boolean showHelp;
    private final FilterDropdown<String> disciplines = new FilterDropdown<>(name -> name);
    private final TechniquePath path = new TechniquePath();
    private Button previous, next, resetPath, pin, firePreview;
    private boolean draggingPath;
    private double pressedX, pressedY;
    private int detailScroll, detailLines;

    VeilCodexScreen(MatrixNavigation navigation) {
        super(navigation, MatrixNavigation.Section.CODEX, Component.literal("Veil Codex"));
        for (int i = 0; i < DISCIPLINES.size(); i++) {
            String candidate = DISCIPLINES.get(i);
            if (catalog().stream().anyMatch(spell -> candidate.equals(TechniqueProgression.discipline(spell))
                    && MagicClient.knows(spell))) {
                disciplineIndex = i;
                break;
            }
        }
    }

    @Override protected void init() {
        super.init();
        disciplines.close();
        draggingPath = false;
        left = contentLeft();
        top = (matrixHeight() - HEIGHT) / 2;
        button("Discipline ▾", 208, 29, 76, () -> disciplines.toggle(left + 38, top + 48, 246,
                DISCIPLINES, DISCIPLINES.get(disciplineIndex), false));
        button("?", 12, 29, 24, () -> showHelp = !showHelp);
        previous = button("‹", 12, 68, 24, () -> changeTechnique(-1));
        next = button("›", 260, 68, 24, () -> changeTechnique(1));
        firePreview = button("Preview", 146, 196, 40, () ->
                minecraft.setScreenAndShow(new FireFormPreviewScreen(this, techniques().get(techniqueIndex))));
        resetPath = button("Reset view", 73, 196, 70, path::reset);
        pin = button("Pin", 73, 196, 70, () -> {
            Spell spell = techniques().get(techniqueIndex);
            var theme = MatrixTheme.get();
            theme.pin(theme.pinned() == spell ? null : spell);
        });
        var trials=button("Trials", 12, 196, 56, () -> {
            showTrials = !showTrials;
            showPath = false;
        });
        trials.visible=!MagicClient.restricted();
        button("Path", 12, 7, 50, () -> {
            showPath = !showPath;
            showTrials = false;
            if (showPath) path.focus(techniques().get(techniqueIndex));
        });
        tick();
    }

    @Override public void tick() {
        resetPath.visible = showPath;
        previous.visible = next.visible = !showPath && !showTrials;
        Spell spell = techniques().get(techniqueIndex);
        pin.visible = previous.visible && !hidden(MagicClient.knows(spell), spell);
        firePreview.visible = previous.visible && MagicClient.knows(spell)
                && (spell == Spell.INFERNAL_MANIFESTATION || spell == Spell.BLACK_INFERNAL_MANIFESTATION);
        pin.setMessage(Component.literal(MatrixTheme.get().pinned() == spell ? "Unpin" : "Pin"));
    }

    void openTechnique(Spell spell) {
        selectDiscipline(TechniqueProgression.discipline(spell));
        techniqueIndex = techniques().indexOf(spell);
        showPath = false;
        detailScroll = 0;
        tick();
    }

    private Button button(String text, int x, int y, int width, Runnable action) {
        return addRenderableWidget(themed(Button.builder(Component.literal(text), ignored -> action.run())
                .bounds(left + x, top + y, width, 18)));
    }

    private void selectDiscipline(String discipline) {
        disciplineIndex = DISCIPLINES.indexOf(discipline);
        techniqueIndex = 0;
        showPath = true;
        showTrials = false;
        showHelp = false;
    }

    @Override public void matrixExtractRenderState(GuiGraphicsExtractor graphics, int x, int y, float tick) {
        super.matrixExtractRenderState(graphics, disciplines.isOpen() ? -1 : x, disciplines.isOpen() ? -1 : y, tick);
        if (showHelp) {
            graphics.nextStratum();
            graphics.fill(left + 38, top + 52, left + 258, top + 172, 0xff282031);
            var help = Component.literal("Drag to pan. Scroll to zoom. Click a node for details. Green links are met, gray links are unmet, and purple links are alternatives. ↗ marks a prerequisite from another discipline. Trials shows claimed rewards. Use JEI for recipes.");
            int row = top + 65;
            for (var line : font.split(help, 194)) {
                graphics.text(font, line, left + 51, row, INK, false);
                row += 12;
            }
        }
        disciplines.draw(graphics, font, x, y, DISCIPLINES.get(disciplineIndex));
    }

    private void changeTechnique(int step) {
        detailScroll = 0;
        int count = techniques().size();
        techniqueIndex = Math.floorMod(techniqueIndex + step, count);
    }

    private List<Spell> techniques() {
        String discipline = DISCIPLINES.get(disciplineIndex);
        return catalog().stream().filter(spell -> discipline.equals(TechniqueProgression.discipline(spell))).toList();
    }

    @Override public void matrixExtractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partial) {
        matrixBackground(graphics, left, top, WIDTH, HEIGHT);
        var entries = techniques();
        int knownCount = (int) entries.stream().filter(MagicClient::knows).count();
        graphics.centeredText(font, title, left + WIDTH / 2, top + 12, INK);
        graphics.centeredText(font, font.plainSubstrByWidth(DISCIPLINES.get(disciplineIndex), 158),
                left + 122, top + 34, INK);
        String status = knownCount == 0 ? "Undiscovered" : knownCount + "/" + entries.size() + " techniques learned";
        if (DISCIPLINES.get(disciplineIndex).equals("Fire") && MagicClient.fireStage > 0) {
            status = switch (MagicClient.fireStage) {
                case 1 -> "I · Ignition";
                case 2 -> "II · Combustion";
                case 3 -> "III · Inferno";
                default -> "IV · Black Flame";
            } + "    Heat " + MagicClient.heatLabel() + "/100";
        }
        if (DISCIPLINES.get(disciplineIndex).equals("Water") && MagicClient.waterStage > 0) {
            status = "Stage " + MagicClient.waterStage + " · " + switch (MagicClient.waterStage) {
                case 1 -> "Water Bullets";
                case 2 -> "Water Constructs";
                case 3 -> "Water Containment";
                default -> "Tidal Control";
            };
        }
        String nextMilestone = null;
        for (int i = 0; i < DisciplineStages.PATHS.size() && i < MagicClient.disciplineStages.length; i++) {
            var path = DisciplineStages.PATHS.get(i);
            if (!path.discipline().equals(DISCIPLINES.get(disciplineIndex))) continue;
            int stage = Math.clamp(MagicClient.disciplineStages[i], 0, path.milestones().size());
            status = switch (stage) {
                case 0 -> "Discovery";
                case 1 -> "I · Initiation";
                case 2 -> "II · Development";
                case 3 -> "III · Evolution";
                case 4 -> "IV · Ascendance";
                default -> "V · Pinnacle";
            } + "    " + status;
            if (stage < path.milestones().size()) {
                var next = path.milestones().get(stage);
                nextMilestone = !MagicClient.knows(next.spell()) && !next.spell().hasScroll()
                        ? "Next · Discover an unknown technique"
                        : "Next · " + MagicClient.spellName(next.spell()).getString()
                                + (next.rank() > 1 ? " at M" + next.rank() : "");
            }
            break;
        }
        graphics.centeredText(font, status, left + WIDTH / 2, top + 51, MUTED);
        if (!showTrials && nextMilestone != null) {
            graphics.centeredText(font, font.plainSubstrByWidth(nextMilestone, 255), left + WIDTH / 2, top + 62, MUTED);
        }
        if (showTrials) {
            graphics.centeredText(font, "Trial rewards claimed", left + WIDTH / 2, top + 73, INK);
            for (TrialSite site : TrialSite.values()) {
                int column = site.ordinal() % 2;
                boolean claimed = (MagicClient.completedTrials & (1 << site.ordinal())) != 0;
                String text = (claimed ? "✓ " : "• ") + site.title().getString();
                graphics.text(font, font.plainSubstrByWidth(text, 132), left + 13 + column * 136,
                        top + 87 + site.ordinal() / 2 * 10, claimed ? INK : MUTED, false);
            }
            return;
        }
        if (showPath) {
            path.draw(graphics, font, entries, left + 14, top + 74, mouseX, mouseY);
            return;
        }

        Spell spell = entries.get(techniqueIndex);
        boolean known = MagicClient.knows(spell);
        boolean secret = hidden(known, spell);
        Component name = secret ? Component.literal("Unknown technique") : MagicClient.spellName(spell);
        graphics.centeredText(font, font.plainSubstrByWidth(name.getString(), 210), left + WIDTH / 2, top + 73, INK);
        graphics.centeredText(font, (techniqueIndex + 1) + " / " + entries.size(), left + WIDTH / 2, top + 92, MUTED);

        var detail = Component.empty();
        var technique = TechniqueProgression.forSpell(spell);
        if (!secret && spell.blackFlameAlternate() && spell != Spell.GUIDING_LIGHT) {
            int rank = spell.disciplineMasteryRank(MagicClient.masteryUses(spell));
            detail.append("Tier " + spell.tier.name() + " · Heat " + MagicClient.fireCostLabel(rank, false)
                    + " / Black Flame " + MagicClient.fireCostLabel(rank, true) + "\n");
            detail.append("Low Heat weakens the cast. Flame type is selected in the Matrix.\n");
        }
        if (known && spell.passive() && spell != Spell.FLAME_RESISTANCE && spell != Spell.INFERNAL_HEART
                && spell != Spell.AERODYNAMIC && spell != Spell.FEATHER_BODY && spell != Spell.BLOOD_REGENERATION
                && spell != Spell.CURSED_ENERGY) {
            detail.append("Passive\n").append(MagicClient.spellDescription(spell));
        } else if (known) {
            int credits = MagicClient.masteryUses(spell);
            int rank = spell.disciplineMasteryRank(credits);
            int goal = rank == 4 ? spell.perfectedGoal() : spell.masteryMilestone(credits);
            String progress = spell == Spell.KAMUI ? "Pocket time " + credits + "/" + goal + "s"
                    : spell == Spell.FLAME_RESISTANCE || spell == Spell.FEATHER_BODY ? "Exposure " + credits / 20 + "/" + goal / 20 + "s"
                    : "Practice " + credits + "/" + goal;
            detail.append(Component.literal("M" + rank + "  " + (rank == 5 ? "Perfected" : progress))
                    .withStyle(ChatFormatting.GOLD));
            String objective = switch (spell) {
                case CURSED_ENERGY -> "Successful Black Flashes " + credits + "/" + dev.maxmod.CurseBalance.blackFlashCompletion()
                        + " · Chance 1 in " + dev.maxmod.CurseBalance.blackFlashOdds(rank);
                case CENTIPEDE, REFINED_KAGUNE, KAGUNE_DRAGON -> "Land transformed Kagune attacks on hostile mobs";
                case BLOOD_REGENERATION -> "Restore missing health through this passive";
                case INFINITE_VOID, SHRINE_DOMAIN -> "Capture a hostile mob when the domain seals";
                case SUDO_VASTO_LORDE -> "Land Hollow techniques on hostile mobs while transformed";
                default -> technique.objective().label;
            };
            detail.append("\n").append(objective).append(".\n").append(MagicClient.spellDescription(spell));
        } else if (secret) {
            detail.append("Discover this technique in Survival.");
        } else {
            detail.append("Locked\n");
            if (spell == Spell.INFERNAL_MANIFESTATION || spell == Spell.FLAME_RESISTANCE || spell == Spell.INFERNAL_HEART) {
                String key = switch (spell) {
                    case FLAME_RESISTANCE -> "resistance_mastery";
                    case INFERNAL_HEART -> "heart_mastery";
                    default -> "manifestation_mastery";
                };
                detail.append(Component.translatable("message.maxmod.fire." + key)).append("\n");
            }
            for (var requirement : technique.requirements()) {
                boolean met = MagicClient.knows(requirement.spell())
                        && MagicClient.masteryUses(requirement.spell()) >= requirement.credits();
                detail.append(Component.literal(met ? "✓ " : "• ").withStyle(met ? ChatFormatting.GREEN : ChatFormatting.GOLD));
                detail.append(MagicClient.spellName(requirement.spell()));
                if (requirement.credits() > 0) detail.append(" (" + MagicClient.masteryUses(requirement.spell())
                        + "/" + requirement.credits() + ")");
                detail.append("\n");
            }
            if (!technique.alternatives().isEmpty()) {
                var choices = Component.empty();
                for (var requirement : technique.alternatives()) {
                    if (!choices.getSiblings().isEmpty()) choices.append(Component.translatable("message.maxmod.discipline.or"));
                    boolean met = MagicClient.knows(requirement.spell())
                            && MagicClient.masteryUses(requirement.spell()) >= requirement.credits();
                    choices.append(MagicClient.spellName(requirement.spell()).copy().withStyle(met ? ChatFormatting.GREEN : ChatFormatting.GOLD));
                    if (requirement.credits() > 0) choices.append(" (" + MagicClient.masteryUses(requirement.spell())
                            + "/" + requirement.credits() + ")");
                }
                detail.append(Component.translatable("message.maxmod.discipline.one_of", choices)).append("\n");
            }
            if (spell == Spell.TIDAL_WAVE) detail.append(Component.translatable("message.maxmod.water.tidevault")).append("\n");
            if (spell == Spell.FLOOR_IS_LAVA) detail.append("Reach M3 in five Earth or Lava techniques.").append("\n");
            if (spell == Spell.LAVA_SUMMON) detail.append(Component.translatable("message.maxmod.earth.nether")).append("\n");
            String acquisition = switch (spell) {
                case WAYLIGHT, WATERLUNG, FEATHERFALL -> "Craft its fragment or earn the technique from an Overworld trial.";
                case LAVA_SUMMON -> "Complete a 3×3 transmutation circle with a lava source in its center. Cast with an empty bucket in the main hand and a magma block in the off hand.";
                case WATER_SUMMON -> "Complete a 3×3 transmutation circle with a water source. Cast with an empty bucket in the main hand and one ice or four snow blocks in the off hand.";
                case GUIDING_LIGHT -> "Complete a 3×3 transmutation circle with a torch. Consume a torch, soul torch or fire charge to manifest light.";
                case TILL_THE_WORLD -> "Complete a 3×3 transmutation circle with a dropped hoe. Alternate cast inscribes and tills a 50×50 field.";
                case PRIMORDIAL_TIDE -> "With five core Water techniques at M4, Steam Beam M3 and Steam Split M3, submerge near an active Conduit while carrying a Heart of the Sea.";
                case OCEANIC_COLLAPSE -> "Unlocks automatically when you discover Primordial Tide.";
                case GEOLOGICAL_AFFINITY -> "Reach M2 in three active Earth techniques.";
                case STONE_SKIN -> "Reach M2 in five active Earth techniques.";
                case MINERAL_AFFINITY -> "Reach Ore Extract M3 and Ore Smelt M2.";
                case SUMMON_SWORDS -> "Requires Mineral Affinity. Recast to launch, or sneak-recast to orbit.";
                case LIGHTNING_BOLT -> "Craft with two Thunder Gems. Mine Thunder Stone in Overworld mountains with an iron pickaxe or better.";
                case CHAIN_LIGHTNING -> "Craft the fragment and reach Lightning Bolt M2.";
                case LIGHTNING_FIST -> "Craft the fragment and reach Chain Lightning M2.";
                case CHIDORI -> "Craft the fragment with a Storm Shard. Reach M3 in Lightning Fist and Lightning Bolt.";
                case KIRIN -> "Complete the Thunder Summit trial. Use Chidori to expose the Storm Guardian.";
                case STATIC_CHARGE -> "Unlocks automatically at M2 in four active Lightning techniques.";
                case RAIGO -> "Unlocks automatically at Kirin M3.";
                case THUNDER_ASCENSION -> "Unlocks automatically at Kirin M3 and Lightning Fist M5.";
                case BLOOD_REGENERATION -> "Unlocks automatically when any five active Blood techniques reach M3.";
                case CURSED_ENERGY -> "Craft with a Blood Gem, a Spirit Gem, and a wither skeleton skull.";
                case REVERSAL_RED -> "Unlocks automatically at Blue M2 and Reverse Cursed Technique M3.";
                case CLEAVE -> "Unlocks after five minutes bound to Sukuna by default.";
                case DISMANTLE -> "Unlocks after two hours bound to Sukuna by default.";
                case FUGA -> "Unlocks after ten hours bound to Sukuna by default.";
                case INFINITE_VOID -> "Reach M5 in Cursed Energy, Divergent Fist, Reverse Cursed Technique, Infinity, Blue, Red, and Hollow Purple.";
                case SHRINE_DOMAIN -> "Reach M5 in Cleave, Dismantle, and Fuga while they are available through Sukuna's curse.";
                case FLASH_STEP -> "Awaken an Asauchi and complete the Substitute Soul Reaper training trial.";
                case GETSUGA_TENSHO -> "Defeat Zangetsu in the Inner World to unlock Shikai and Getsuga Tenshō.";
                case SPIRITUAL_POTENTIAL -> "Granted once by a Dragon Ball wish. No scroll or recipe.";
                case DIVINE_KNOWLEDGE -> "Retired creature examination technique. Legitimate recipients receive a refunded ordinary wish.";
                case HAKAI -> "Super Shenron: Divine Knowledge wish. No ordinary scroll.";
                case DIVINE_KI -> "Shenron: Divine Guidance, then Ki Blast M3. Automatically unlocked.";
                case SUPER_SAIYAN_ROSE -> "Divine Ki, God Split Cut, Black Kamehameha and Super Saiyan M3. Automatically unlocked.";
                case GOD_SPLIT_CUT, BLACK_KAMEHAMEHA, DIVINE_ENERGY_SCYTHE, DIVINE_RIFT -> "Craft the technique fragment after Divine Guidance and meet the listed mastery requirements.";
                case FULL_POWER_GETSUGA -> "Unlock Shikai and reach ordinary Getsuga Tenshō M4. Requires a released Zanpakutō or Dangai.";
                case BANKAI -> "After Shikai, reach Getsuga Tenshō M4 and Flash Step, Hainawa, and Danku M3. Challenge Zangetsu again.";
                case HOLLOWFICATION -> "Learn Pesquisa and train Bala and Hierro before using the Hollowfication scroll. The separate Inner Hollow trial remains available after Bankai M3, Cero M3 and Hierro M2.";
                case MUGETSU -> "Defeat the Combined Spirit after Bankai M5, Getsuga Tenshō M5, and Hollowfication M4. Activate with Tensa Zangetsu. Recast or let Dangai expire to release. The first release seals your powers. Complete Spiritual Restoration to use it once per life.";
                case BRINGER_LIGHT -> "After the first Mugetsu release, craft the Lost Badge and complete the Recovery Trial.";
                case CRESCENT_FANG, FULLBRING_MANTLE -> "Use the Lost Badge after Recovery and defeat the Blade Trial swordsman.";
                case CROSS_FANG -> "Defeat the Mantle Warden with Fullbring Mantle active. This also completes Spiritual Restoration.";
                case GUM_PISTOL,RUBBER_PHYSIOLOGY -> "Eat a rare Gum-Gum Fruit found in shipwreck treasure.";
                case GUM_GATLING -> "Unlocks automatically at Pistol M2.";
                case GUM_BAZOOKA -> "Unlocks automatically at Gatling M2.";
                case GUM_ROCKET -> "Unlocks automatically at Bazooka M3.";
                case RUBBER_REBOUND -> "Unlocks automatically at Rocket M2. Successful rebound movement trains this technique.";
                case GUM_GEARS -> "Unlocks Gear Second at Rubber Rebound M2. Gear Third requires form M2 in Gear Second; Gear Fourth requires form M3 in Gear Third. Tap to return to base; Shift + cast advances an unlocked gear.";
                case INTANGIBILITY -> "Defeat a naturally spawned Rogue Ninja, then use its Uchiha Eye.";
                case PHASE_DROP -> "Automatically unlocks at Intangibility M2.";
                case KAMUI -> "Automatically unlocks at Phase Drop M2. Spend qualifying time in your personal Kamui room.";
                case SUSANO_FORM -> "Win the personal encounter triggered by Kamui M2.";
                case HEILIG_BOGEN -> "Craft a Quincy Pendant and equip it in a Veil Matrix accessory slot to learn Heilig Bogen.";
                case BLUT_VENE -> "Learn Heilig Bogen and clear Reishi Temple Trial I at the Reishi Chapel.";
                case BLUT_ARTERIE -> "Clear Reishi Temple Trial I, reach Blut Vene M2, then return to the chapel for Trial II.";
                case RANSOTENGAI -> "Reach M2 in Heilig Bogen and Blut Vene. Practice by walking while the threads offset ordinary Slowness.";
                case VOLLSTANDIG -> "After Trial II, raise Heilig Bogen, Blut Vene, and Blut Arterie to M3. Defeat the Quincy Ascendant at the Reishi Chapel.";
                case ANTITHESIS -> "Automatically unlocks at Vollständig M3. Mark a rival, take qualifying damage, and recast within the reversal window.";
                case HAINAWA, DANKU -> "Complete Substitute Soul Reaper training, then learn the crafted fragment.";
                case STEAM_SPLIT -> "Unlocks automatically with Steam Engine and Steam Beam M2.";
                case PRESSURE_RELEASE -> "Unlocks automatically with Steam Engine and Steam Split M3.";
                case STEAM_VEIL -> "Unlock Steam Engine and reach Steam Beam M3 before learning its fragment.";
                case WATER_VAPOR -> "Unlocks automatically at M2 in any five core Water techniques.";
                case STEAM_ENGINE -> "Unlocks automatically at M3 in any five core Water techniques and Fireball M2.";
                case STEAM_BEAM -> "Unlock Steam Engine and craft the Technique Fragment.";
                case TEMPEST_SOVEREIGN -> "Complete the Tempest Temple trial during Wind progression.";
                case ATMOSPHERIC_COLLAPSE -> "Unlocks with Tempest Sovereign and five active Wind techniques at M5.";
                case JET_STREAM -> "Unlocks with Momentum, Aerodynamic M2, Feather Body M2, and five active Wind techniques at M3.";
                case WIND_MOMENTUM -> "Unlocks automatically at M2 in Air Gust, Updraft, and Air Fist.";
                case AERODYNAMIC -> "Unlocks automatically at M3 in any three active Wind techniques.";
                case FEATHER_BODY -> "Unlocks automatically at M2 in any five active Wind techniques.";
                case AIR_BARRIER -> "Earn I Feel the Wind, then craft the fragment.";
                case TORNADO -> "Learn the crafted fragment during an active thunderstorm.";
                case AIR_WALK, TRI_TORNADO, FLAME_RESISTANCE, INFERNAL_HEART, FIRE_PALM, FLAME_SHIELD, INFERNAL_MANIFESTATION -> "Unlocks automatically.";
                default -> spell.fragmentFromMastery() ? "Meet the listed mastery prerequisites." : spell.trialReward() ? "Find its trial or transmutation." : spell.hasScroll() ? "Find or craft its Technique Fragment." : "Follow its discipline-specific progression.";
            };
            detail.append(acquisition);
            if(spell.fragmentFromMastery())detail.append("\nUnlocks automatically when the mastery requirements are met. No fragment item required.");
        }
        if (!secret && spell.school() == Spell.School.SHARINGAN) {
            var sharinganStatus=MagicClient.sharinganStatus;
            if(spell==Spell.KAMUI)detail.append("\nMastery: qualifying seconds in your own Kamui room. Default M2/M3/M4/M5: 5/15/30/60 minutes.");
            if(spell==Spell.SUSANO_FORM||spell==Spell.KAMUI){
                detail.append("\nUnlocked Susanoo: "+sharinganStatus.unlocked()+"/5 · Active: "+sharinganStatus.active());
                if(sharinganStatus.pending()>0)detail.append("\nEncounter "+sharinganStatus.pending()+ (sharinganStatus.encounterActive()?" active":" pending: find open ground"));
            }
            if(spell==Spell.SUSANO_FORM){
                detail.append("\nI: Kamui M2 encounter — rib cage. II: Susanoo M2 encounter — arm. III: Susanoo M3 encounter — skeletal upper body. IV: M4 after III — armor, sword and shield. V: M5 after IV — full winged avatar and flight.");
                detail.append("\nShift Cast starts Stage I and advances one unlocked stage. Normal recast dismisses. Evolution never refreshes duration. Encounter defeat resets Kamui to M1, Susanoo to M1, or Susanoo to M2, respectively.");
            }
        }
        if (!secret && (spell.school() == Spell.School.BLOOD || spell.school() == Spell.School.KAGUNE)) {
            String bloodDetail = switch (spell) {
                case CRIMSON_EDGE -> "Recipe uses a Blood Gem and an iron sword.";
                case BLOOD_BEAM -> "Recipe uses a Steam Beam fragment and two Blood Gems. Requires Crimson Edge M2.";
                case BLOOD_TENDRILS -> "Recipe uses four Blood Gems. Requires Blood Beam M2. M1–M2 manifest one limb, M3 two, M4 three, and M5 four. At zero sanity, eight manifest.";
                case CRIMSON_BINDING -> "Recipe uses a lead and four Blood Gems. Requires Blood Tendrils M2.";
                case SLICING_EXORCISM -> "Recipe uses a Blood Beam fragment, a Blood Gem, and an amethyst shard. Requires Crimson Edge M3.";
                case CRIMSON_BLOOM -> "Recipe uses a Slicing Exorcism fragment, a Blood Gem, a Spirit Gem, and a ghast tear. Requires Crimson Binding and Blood Beam M3.";
                case CENTIPEDE -> "Earn it from the Centipede Nest trial at Blood Tendrils M4. Starts with one tail. At M3, a second appears at 60% sanity. At M5, four blood tendrils join both tails at 25%.";
                case REFINED_KAGUNE -> "Unlock at Centipede M5. Sneak-cast to switch stances. Claws hit hard nearby. Long tendrils strike quickly, and sneak + attack raises an aimed ground spike. Alternate Impale arms a tunneling trap.";
                case KAGUNE_DRAGON -> "At Refined Kagune M5, wish for Dragon from Super Shenron. The awakening rush tunnels forward. Sneak-cast after emergence to switch between Multi Sword Form and Sword Form.";
                case KAGUNE_BARRAGE -> "Unlock with Blood Tendrils. Rapid lashes in Blood Tendrils, a broad Centipede sweep, a heavy claw sweep, rising spikes in long-tendril stance, a guard sweep, or a blade jab in Dragon.";
                case KAGUNE_IMPALE -> "Technique variants depend on your active Kagune. Alternate Impale uses the long-tendril stance to arm a trap.";
                case KAGUNE_VAULT -> "Uses the active appendage and stance for movement. Centipede pounces.";
                case BLOOD_REGENERATION -> "Healing consumes hunger through exhaustion. At M5, Blood casts permanently stop using Vitality.";
                default -> null;
            };
            if (bloodDetail != null) detail.append("\n").append(bloodDetail);
            if (!spell.passive() && spell != Spell.KAGUNE_DRAGON && spell != Spell.KAGUNE_IMPALE && spell != Spell.KAGUNE_VAULT) {
                String vitality = MagicClient.bloodVitalityLabel();
                detail.append("\nBlood Vitality is spent once per successful cast.");
                if (vitality != null) detail.append(" ").append(vitality);
            }
        }
        if (known && (spell == Spell.INFINITE_VOID || spell == Spell.SHRINE_DOMAIN)) {
            int rank = spell.disciplineMasteryRank(MagicClient.masteryUses(spell));
            var stats = dev.maxmod.ClosedDomains.stats(spell, rank);
            detail.append("\nRadius " + stats.radius() + " blocks · Duration " + stats.durationSeconds()
                    + "s · Base cooldown " + stats.cooldownSeconds() + "s");
        }
        if (known && spell == Spell.INFINITE_VOID)
            detail.append("\nCaptured opponents lose movement and casting. Recast to release the domain early.");
        if (known && spell == Spell.SHRINE_DOMAIN)
            detail.append("\nCaptured opponents take repeated slash damage. Recast to release the domain early."
                    + " Shrine drawbacks and exposure only run while a Shrine technique is in your current preset. Cleansing removes ordinary access and preserves mastery.");
        if (known && (spell == Spell.FLASH_STEP || spell == Spell.HAINAWA || spell == Spell.DANKU))
            detail.append("\nReach M2 in Flash Step, Hainawa and Danku, then sneak-use your bound Zanpakutō to meditate.");
        if (known && spell == Spell.DIVERGENT_FIST)
            detail.append("\nDisgraced Mark: upgrades this toggle to Cursed Fist. The cursed-energy bonus is 35% stronger and resolves in the original melee strike. Mastery is shared; unequip the Mark to restore delayed Divergent Fist.");
        if (known && spell == Spell.GETSUGA_TENSHO)
            detail.append("\nRight-click your bound Zanpakutō to release Shikai. Bind Getsuga Tenshō in the Matrix and cast with Shikai active.");
        if (known && spell == Spell.FULL_POWER_GETSUGA)
            detail.append("\nCharge for 2 seconds before releasing a larger crescent. Base reach 36 blocks; base cooldown 22 seconds. Practice by hitting hostile mobs.");
        if (known && spell == Spell.BANKAI)
            detail.append("\nCast Bankai with Shikai released. Practice Flash Step, Getsuga Tenshō, Hainawa, or Danku while Bankai is active."
                    + " Hollow convergence requires Bankai M3, Cero M3, and Hierro M2.");
        if (known && spell.school() == Spell.School.HOLLOW) {
            String hollowDetail = switch (spell) {
                case SUDO_VASTO_LORDE -> "Discovered by entering the End void in Hollowfication with Cero M5, Gran Rey Cero M4 and Hierro M2.";
                case BALA -> "While transformed, releases three bolts in a spread.";
                case PESQUISA -> "Blue flames mark nearby hostiles. Both Vasto forms extend detection range.";
                case SONIDO -> "Both Vasto forms extend travel and grant one extra use.";
                case CERO -> "Both Vasto forms charge faster and widen the beam.";
                case CERO_DOBLE -> "While transformed, charge both hands and sweep two opposing beams through a full turn.";
                case HIERRO -> "Temporary plating fades when its protection is spent. Both Vasto forms increase mitigation.";
                case GRAN_REY_CERO -> "Both Vasto forms widen the cone. Gran Rey still requires a health payment.";
                case CAJA_NEGACION -> "Both Vasto forms prolong confinement.";
                case GARGANTA_ECHO -> "Use in Hueco Mundo to get a bearing to the outpost.";
                default -> null;
            };
            if (hollowDetail != null) detail.append("\n").append(hollowDetail);
        }
        if (known && spell.school() == Spell.School.FIRE) {
            String fireDetail = switch (spell) {
                case FIREBALL -> "Awakened size ×2. Black Flame leaves an impact field.";
                case FIRE_PALM -> "Awakened casts expand in every direction. Black Flame applies Black Flame Burning.";
                case FLAME_BLADE -> "Awakening enlarges the blade. Black Flame leaves a lingering crescent trail.";
                case SPEED_DEMON -> "Awakening boosts speed and coverage. Black Flame leaves temporary burning tracks.";
                case FIRE_CLONE -> "Awakening summons four skeletons. Defeated Black Flame clones leave a burning field.";
                case FLAME_SHIELD -> "Awakening gives four orbiting shields. A Black Flame interception scorches nearby hostiles.";
                case FLAME_MIRAGE -> "Awakening dodges above the attacker and drops a fireball. Black Flame leaves an afterimage.";
                case SUPER_NOVA -> "Awakening enlarges the sphere and adds a separate expanding ring. Black Flame has a violet corona.";
                case FLAME_RESISTANCE -> "Practice by staying near ordinary fire or lava, on magma, or while burning. M5 cancels ordinary fire damage.";
                case INFERNAL_HEART -> "Generates Heat even in cold areas. Practice through successful Fire casts whose cooldown is reduced by environmental heat.";
                case INFERNAL_MANIFESTATION, BLACK_INFERNAL_MANIFESTATION ->
                        "Both profiles share mastery and cooldown. Successfully use active Fire techniques while transformed to practice.";
                case BLACK_FLAME_ATTUNEMENT ->
                        "Earn the evolution at the Altar of the Fire Gods in the outer End. All eight active Fire abilities must be M3.";
                default -> null;
            };
            if (fireDetail != null) detail.append("\n").append(fireDetail);
        }
        if (known && (spell.element() == Spell.Element.LIGHTNING || spell == Spell.STATIC_CHARGE || spell == Spell.THUNDER_ASCENSION)) {
            String lightningDetail = switch (spell) {
                case STATIC_CHARGE -> "Successful casts build Static Charge. Filling the counter enhances an eligible cast and empties the counter. Lightning Cloak can bank a full charge.";
                case LIGHTNING_BOLT -> "Static Charge widens the projectile. Thunder Ascension fires a spread from one cast.";
                case CHAIN_LIGHTNING -> "Static Charge extends the jump distance. Thunder Ascension increases the target count and jump distance.";
                case LIGHTNING_FIST -> "Land unarmed hits to apply Shock, train mastery, and build Static Charge. A full charge calls down magical lightning.";
                case LIGHTNING_CLOAK -> "Run past hostile mobs to apply Shock. Thunder Ascension increases movement speed and Shock duration.";
                case CHIDORI -> "Static Charge increases size and damage. Thunder Ascension extends the lightning along the casting arm.";
                case KIRIN -> "Static Charge doubles the default impact radius. Thunder Ascension widens the formation further.";
                case RAIGO -> "Static Charge shortens startup. Thunder Ascension makes the storm sphere larger.";
                case THUNDER_ASCENSION -> "Successful Lightning casts build charge twice as fast by default. Unarmed Lightning Fist strikes keep their ordinary charge gain.";
                default -> null;
            };
            if (lightningDetail != null) detail.append("\n").append(lightningDetail);
        }
        var lines = font.split(detail, WIDTH - 32);
        detailLines = lines.size();
        detailScroll = Math.clamp(detailScroll, 0, Math.max(0, detailLines - 6));
        for (int index = 0; index < 6 && detailScroll + index < lines.size(); index++)
            graphics.text(font, lines.get(detailScroll + index), left + 16, top + 110 + 11 * index, INK, false);
        if (detailLines > 6) graphics.text(font, "↕", left + 278, top + 159, MUTED, false);
    }

    static boolean hidden(boolean known, Spell spell) {
        if(spell.fragmentFromMastery()||spell.gumGum()||dev.maxmod.OriginPath.isPassive(spell))return false;
        return spell == Spell.BLACK_INFERNAL_MANIFESTATION || !known && !spell.hasScroll() && spell != Spell.FLAME_RESISTANCE && spell != Spell.INFERNAL_HEART
                && spell != Spell.WIND_MOMENTUM && spell != Spell.AERODYNAMIC && spell != Spell.FEATHER_BODY && spell != Spell.JET_STREAM && spell != Spell.TEMPEST_SOVEREIGN && spell != Spell.ATMOSPHERIC_COLLAPSE && spell != Spell.WATER_VAPOR && spell != Spell.STEAM_ENGINE && spell != Spell.STEAM_SPLIT && spell != Spell.PRESSURE_RELEASE && spell != Spell.PRIMORDIAL_TIDE && spell != Spell.OCEANIC_COLLAPSE && spell != Spell.MINERAL_AFFINITY
                && spell != Spell.GEOLOGICAL_AFFINITY && spell != Spell.STONE_SKIN
                && spell != Spell.STATIC_CHARGE && spell != Spell.RAIGO && spell != Spell.THUNDER_ASCENSION
                && spell.school() != Spell.School.SHARINGAN && spell != Spell.BLOOD_REGENERATION && spell != Spell.CLEAVE && spell != Spell.DISMANTLE && spell != Spell.FUGA;
    }

    @Override
    public boolean matrixMouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (disciplines.click(event.x(), event.y(), this::selectDiscipline)) return true;
        if (showHelp && !(event.x() >= left + 12 && event.x() < left + 36
                && event.y() >= top + 29 && event.y() < top + 47)) return true;
        if (super.matrixMouseClicked(event, doubleClick)) return true;
        if (!showPath || event.button() != 0 || !path.contains(event.x(), event.y())) return false;
        draggingPath = true;
        pressedX = event.x();
        pressedY = event.y();
        return true;
    }

    @Override public boolean matrixMouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!draggingPath) return super.matrixMouseDragged(event, dx, dy);
        path.move(dx, dy);
        return true;
    }

    @Override public boolean matrixMouseReleased(MouseButtonEvent event) {
        if (!draggingPath || event.button() != 0) return super.matrixMouseReleased(event);
        draggingPath = false;
        if (Math.hypot(pressedX - event.x(), pressedY - event.y()) < 3) {
            Spell hovered = path.hit(event.x(), event.y());
            int selected = hovered == null ? -1 : techniques().indexOf(hovered);
            if (selected >= 0) {
                techniqueIndex = selected;
                showPath = false;
                detailScroll = 0;
            }
        }
        return true;
    }

    @Override public boolean matrixMouseScrolled(double x, double y, double horizontal, double vertical) {
        if (disciplines.scroll(vertical)) return true;
        if (showPath && !showHelp && path.contains(x, y) && vertical != 0) {
            path.zoom(x, y, vertical);
            return true;
        }
        if (!showPath && !showTrials && !showHelp && x >= left + 12 && x < left + WIDTH - 12
                && y >= top + 105 && y < top + 180 && vertical != 0 && detailLines > 6) {
            detailScroll = Math.clamp(detailScroll + (vertical > 0 ? -1 : 1), 0, detailLines - 6);
            return true;
        }
        return super.matrixMouseScrolled(x, y, horizontal, vertical);
    }

    @Override public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (disciplines.key(event, this::selectDiscipline)) return true;
        if (showHelp) {
            if (event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE) showHelp = false;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public boolean isPauseScreen() { return false; }
}

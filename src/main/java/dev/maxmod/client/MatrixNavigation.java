package dev.maxmod.client;

import java.util.EnumMap;
import net.minecraft.client.Minecraft;

final class MatrixNavigation {
    enum Section {
        OVERVIEW("Overview", "◉"),
        TECHNIQUES("Techniques", "✦"),
        FIGHTING_STYLE("Fighting Style", "✊"),
        LOADOUTS("Loadouts", "▤"),
        PASSIVES("Passives", "◆"),
        FORMS("Forms", "▲"),
        VOWS("Binding Vows", "◇"),
        TITLES("Titles", "♜"),
        ACCESSORIES("Accessories", "⊕"),
        RELICS("Relics", "✣"),
        CODEX("Veil Codex", "≡"),
        ARCHIVE("Veil Archive", "▣"),
        RITUALS("Transmutation", "✧"),
        QUESTS("Quests", "⚑"),
        HISTORY("History", "◷"),
        REWARDS("Rewards", "✦"),
        SETTINGS("Settings", "⚙"),
        ORIGINS("Origin", "✧");

        final String label;
        final String icon;

        Section(String label, String icon) {
            this.label = label;
            this.icon = icon;
        }
    }

    private final EnumMap<Section, MatrixScreen> screens = new EnumMap<>(Section.class);
    private Integer ritualSnapshot;

    static void open(Section section) { new MatrixNavigation().showEntry(section); }

    private void showEntry(Section requested){
        show(dev.maxmod.OriginPath.promptOnOpen(MagicClient.starterUnlocked(),MagicClient.restricted(),MagicClient.chosenOrigin)?Section.ORIGINS:requested);
    }

    static void openRituals(int discoveries) {
        var minecraft = Minecraft.getInstance();
        var navigation = minecraft.gui.screen() instanceof MatrixScreen current ? current.navigation : new MatrixNavigation();
        navigation.ritualSnapshot = discoveries;
        if(minecraft.gui.screen() instanceof MatrixScreen)navigation.show(Section.RITUALS);
        else navigation.showEntry(Section.RITUALS);
    }

    int rituals() { return ritualSnapshot == null ? MagicClient.ritualDiscoveries : ritualSnapshot | MagicClient.ritualDiscoveries; }

    void openTechnique(dev.maxmod.Spell spell) {
        if(!MagicClient.starterUnlocked()||!MagicClient.visibleTechnique(spell))return;
        show(Section.CODEX);
        ((VeilCodexScreen) screens.get(Section.CODEX)).openTechnique(spell);
    }

    static boolean allowed(Section section){return !MagicClient.restricted()||switch(section){case OVERVIEW,TECHNIQUES,LOADOUTS,CODEX,VOWS,SETTINGS->true;default->false;};}
    void show(Section section) {
        if(!MagicClient.starterUnlocked())return;
        if(!allowed(section))section=Section.TECHNIQUES;
        boolean legacyForms = section == Section.FORMS;
        if (legacyForms) section = Section.TECHNIQUES;
        if(dev.maxmod.CombatMode.STYLES_VAULTED&&section==Section.FIGHTING_STYLE)section=Section.TECHNIQUES;
        if(section==Section.VOWS&&MagicClient.vowKind()==null)section=Section.OVERVIEW;
        var minecraft = Minecraft.getInstance();
        var page = screens.computeIfAbsent(section, this::create);
        if (minecraft.gui.screen() != page) {
            minecraft.setScreenAndShow(page);
            if (section == Section.LOADOUTS) MatrixLoadoutsScreen.refreshSaved();
            if (page instanceof MatrixStorageScreen storage) storage.open();
        }
        if (legacyForms && page instanceof SpellbookScreen techniques) techniques.openForms();
    }

    private MatrixScreen create(Section section) {
        return switch (section) {
            case OVERVIEW -> new MatrixOverviewScreen(this);
            case TECHNIQUES, PASSIVES, FORMS -> new SpellbookScreen(this, section);
            case LOADOUTS -> new MatrixLoadoutsScreen(this);
            case FIGHTING_STYLE -> new FightingStyleScreen(this);
            case VOWS -> new BindingVowScreen(this);
            case CODEX -> new VeilCodexScreen(this);
            case RITUALS -> new RitualJournalScreen(this);
            case ACCESSORIES -> new MatrixStorageScreen(this, section, dev.maxmod.MatrixStorage.Vault.ACCESSORIES);
            case RELICS -> new MatrixStorageScreen(this, section, dev.maxmod.MatrixStorage.Vault.RELICS);
            case REWARDS -> new MatrixStorageScreen(this, section, dev.maxmod.MatrixStorage.Vault.REWARDS);
            case QUESTS -> new MatrixCollectionScreen(this, section);
            case ARCHIVE, TITLES, HISTORY -> new MatrixRecordsScreen(this, section);
            case SETTINGS -> new MatrixSettingsScreen(this);
            case ORIGINS -> new MatrixOriginScreen(this);
        };
    }
}

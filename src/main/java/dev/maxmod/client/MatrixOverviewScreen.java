package dev.maxmod.client;

import dev.maxmod.Accessories;
import dev.maxmod.Spell;
import dev.maxmod.TechniqueProgression;
import dev.maxmod.TrialSite;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attributes;

final class MatrixOverviewScreen extends MatrixScreen {
    private static final int HEIGHT = 211;
    private int left, top;
    @Override int matrixContentWidth(){return matrixFrameWidth();}
    @Override int matrixContentHeight(){return matrixFrameHeight();}
    private int previewRight(){return left+Math.max(120,matrixContentWidth()*41/100);}
    private int statsLeft(){return previewRight()+13;}
    private int extraHeight(){return matrixContentHeight()-HEIGHT;}
    private int statY(int y){return top+y+Math.round(extraHeight()*(y-25)/160f);}

    MatrixOverviewScreen(MatrixNavigation navigation) {
        super(navigation, MatrixNavigation.Section.OVERVIEW, Component.literal("Overview"));
    }

    @Override protected void init() {
        super.init();
        left = contentLeft();
        top = matrixFrameTop();
    }

    @Override public void matrixExtractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float tick) {
        matrixBackground(g, left, top, matrixContentWidth(), matrixContentHeight());
        g.text(font, title, left + 12, top + 11, TEXT, false);
        var player = minecraft.player;
        if (player == null) return;
        g.fill(left + 12, top + 28, previewRight(), top + 190 + extraHeight(), 0xff101924);
        int x = Math.clamp(mouseX, left + 12, previewRight());
        int y = Math.clamp(mouseY, top + 28, top + 190 + extraHeight());
        matrixEntityPreview(g, left + 12, top + 36, previewRight(), top + 177 + extraHeight(),
                Math.min(100,58+extraHeight()/3), 0.0625f, x, y, player);
        g.centeredText(font, font.plainSubstrByWidth(player.getName().getString(), 98), (left+12+previewRight())/2, top + 178 + extraHeight(), TEXT);
        for (var title : dev.maxmod.MatrixRecords.TITLES) {
            if (!title.id().equals(MagicClient.records.equipped())) continue;
            int titleY = top + (MagicClient.records.suffix() ? 192+extraHeight() : 29);
            g.centeredText(font, font.plainSubstrByWidth(title.name(), 103), (left+12+previewRight())/2, titleY, title.color());
        }

        int learned = 0, perfected = 0;
        for (Spell spell : VeilCodexScreen.catalog()) {
            if (!MagicClient.knows(spell)) continue;
            learned++;
            if (TechniqueProgression.forSpell(spell).objective() != TechniqueProgression.Objective.DISCOVER
                    && spell.disciplineMasteryRank(MagicClient.masteryUses(spell)) == 5) perfected++;
        }
        int total = VeilCodexScreen.catalog().size();
        stat(g, 39, "Techniques learned", learned + " / " + total);
        stat(g, 74, "Techniques perfected", perfected + " / " + total);
        if(MagicClient.restricted()){
            int stage=MagicClient.physicalStage(),x0=statsLeft();
            g.text(font,dev.maxmod.HeavenlyRestriction.stageName(stage)+"  ·  "+stage+"/5",x0,top+25,accent(),true);
            g.text(font,"Innate physical passives",x0,statY(101),TEXT,true);
            String[] bonuses={
                "Strength  +"+(stage*6)+"%",
                "Movement speed  +"+(stage*4)+"%",
                "Hostile damage  -"+(stage*4)+"%",
                "Knockback resist.  +"+(stage*5)+" pp",
                "Dodge recovery  -"+(stage*4)+"%",
                stage>=3?"Senses  "+dev.maxmod.HeavenlyRestriction.senseRange(stage)+" blocks":"Senses  ·  stage 3",
                stage>=4?"Regeneration  ·  active":"Regeneration  ·  stage 4",
                MagicClient.knows(Spell.HR_BURST_STEP)?"Perfect Dodge  ·  unlocked":"Perfect Dodge  ·  locked"
            };
            for(int i=0;i<bonuses.length;i++){
                boolean locked=i==5&&stage<3||i==6&&stage<4||i==7&&!MagicClient.knows(Spell.HR_BURST_STEP);
                g.text(font,bonuses[i],x0,top+113+i*10+Math.round(extraHeight()*(88+i*10)/171f),locked?MUTED:0xffd7dce1,false);
            }
            int absolute=MagicClient.absoluteTicks();
            String supreme=absolute>0?"SSS form · "+((absolute+19)/20)+"s":MagicClient.knows(Spell.HR_ABSOLUTE_PHYSIQUE)?"SSS form · unlocked":"SSS form · locked";
            g.text(font,supreme,x0,top+196+extraHeight(),absolute>0?0xffe0e5e8:MUTED,false);
            return;
        }
        var origin=dev.maxmod.OriginPath.byIndex(MagicClient.chosenOrigin);
        String originLabel=origin==null?"Origin: Unselected":"Origin: "+origin.label;
        g.text(font,originLabel,statsLeft(),top+25,origin==null?MUTED:0xff000000|origin.starter.color,false);
        int equipped = Accessories.wornKinds(player);
        stat(g, 102, "Archive discoveries", MagicClient.records.discoveries().size() + " / " + dev.maxmod.MatrixRecords.archive().size());
        stat(g, 130, "Titles earned", MagicClient.records.titles().size() + " / " + dev.maxmod.MatrixRecords.TITLES.size());
        stat(g, 158, "Trials / Accessories", Integer.bitCount(MagicClient.completedTrials) + " / " + TrialSite.values().length + "  ·  " + equipped);
        g.text(font, "Max health " + (int) player.getAttributeValue(Attributes.MAX_HEALTH)
                + "  ·  Armor " + player.getArmorValue(), statsLeft(), statY(185), MUTED, true);
    }

    private void stat(GuiGraphicsExtractor g, int y, String label, String value) {
        g.text(font, label, statsLeft(), statY(y), MUTED, true);
        g.text(font, value, statsLeft(), statY(y) + 12, accent(), true);
    }
}

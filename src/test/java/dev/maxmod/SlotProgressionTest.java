package dev.maxmod;

public final class SlotProgressionTest {
    public static void main(String[] args){
        check(SlotProgression.abilityMask(false,Spell.Tier.SSS.ordinal())==0,"origin is the first gate");
        check(SlotProgression.abilityMask(true,-1)==1,"origin grants one");
        check(SlotProgression.abilityMask(true,Spell.Tier.D.ordinal())==1,"D");
        check(SlotProgression.abilityMask(true,Spell.Tier.C.ordinal())==1,"C");
        check(SlotProgression.abilityMask(true,Spell.Tier.B.ordinal())==3,"B grants two");
        check(SlotProgression.abilityMask(true,Spell.Tier.A.ordinal())==7,"A grants three");
        check(SlotProgression.abilityMask(true,Spell.Tier.S.ordinal())==15,"S grants four");
        check(SlotProgression.abilityMask(true,Spell.Tier.SS.ordinal())==31,"SS grants five");
        check(SlotProgression.abilityMask(true,Spell.Tier.SSS.ordinal())==31,"SSS remains capped at five");
        check(SlotProgression.accessoryRequirement(0).contains("iron ingot"),"iron milestone");
        check(SlotProgression.accessoryRequirement(1).contains("Nether"),"Nether milestone");
        check(SlotProgression.accessoryRequirement(2).contains("End"),"End milestone");
        check(SlotProgression.accessoryRequirement(3).contains("Hueco Mundo"),"Hueco milestone");
        System.out.println("SlotProgressionTest passed");
    }
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
}

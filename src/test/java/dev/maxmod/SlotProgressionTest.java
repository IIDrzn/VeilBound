package dev.maxmod;

public final class SlotProgressionTest {
    public static void main(String[] args){
        int b=SlotProgression.tierBit(Spell.Tier.B.ordinal());
        int a=SlotProgression.tierBit(Spell.Tier.A.ordinal());
        int s=SlotProgression.tierBit(Spell.Tier.S.ordinal());
        int ss=SlotProgression.tierBit(Spell.Tier.SS.ordinal());
        int sss=SlotProgression.tierBit(Spell.Tier.SSS.ordinal());
        check(SlotProgression.abilityMask(false,15)==0,"origin is the first gate");
        check(SlotProgression.abilityMask(true,0)==1,"origin grants one");
        check(SlotProgression.tierBit(Spell.Tier.D.ordinal())==0,"D is not a milestone");
        check(SlotProgression.tierBit(Spell.Tier.C.ordinal())==0,"C is not a milestone");
        check(ss==sss,"SS and SSS share a milestone");
        for(int tier:new int[]{b,a,s,ss,sss})
            check(SlotProgression.abilityMask(true,tier)==3,"any first qualifying tier grants only slot two");
        check(SlotProgression.abilityMask(true,s|s)==3,"same tier cannot grant another slot");
        check(SlotProgression.abilityMask(true,s|b)==7,"S then B grants slot three");
        check(SlotProgression.abilityMask(true,s|b|ss)==15,"third distinct tier grants slot four");
        check(SlotProgression.abilityMask(true,s|b|ss|a)==31,"all four milestones grant slot five");
        for(int mask=0;mask<16;mask++)
            check(Integer.bitCount(SlotProgression.abilityMask(true,mask))==1+Integer.bitCount(mask),"sequential capacity for any order");
        check(SlotProgression.accessoryRequirement(0).contains("iron ingot"),"iron milestone");
        check(SlotProgression.accessoryRequirement(1).contains("Nether"),"Nether milestone");
        check(SlotProgression.accessoryRequirement(2).contains("End"),"End milestone");
        check(SlotProgression.accessoryRequirement(3).contains("Hueco Mundo"),"Hueco milestone");
        System.out.println("SlotProgressionTest passed");
    }
    private static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
}

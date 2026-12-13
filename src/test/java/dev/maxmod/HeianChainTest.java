package dev.maxmod;

import java.util.UUID;

public final class HeianChainTest {
    private static void eq(float expected,float actual){if(Math.abs(expected-actual)>.0001f)throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        UUID a=new UUID(0,1),b=new UUID(0,2);
        var chain=new HeianChain();
        eq(1,chain.dismantlePower(a,10));
        chain.cleave(a,10);
        eq(1.2f,chain.dismantlePower(a,11));eq(1,chain.dismantlePower(b,11));
        chain.dismantle(a,11);
        eq(1.2f,chain.cleavePower(a,12));eq(1,chain.dismantlePower(a,12));
        chain.shrine(a,12);chain.shrine(b,12);
        eq(1.15f,chain.dismantlePower(a,13));
        var reserved=chain.reserveFurnace(13);
        eq(1.35f,reserved.get(a));eq(1.15f,reserved.get(b));
        if(!chain.reserveFurnace(14).isEmpty())throw new AssertionError("double reservation");
        chain.cleave(a,20);chain.shrine(a,21);
        eq(1.30f,chain.dismantlePower(a,22));chain.dismantle(a,22);
        eq(1,chain.dismantlePower(a,23));
        eq(1.25f,chain.reserveFurnace(23).get(a));
        chain.cleave(a,30);eq(1,chain.dismantlePower(a,330));
        for(int i=0;i<256;i++)chain.cleave(new UUID(1,i),400);
        if(chain.size()!=HeianChain.LIMIT)throw new AssertionError("unbounded history");
        chain.prune(700);if(chain.size()!=0)throw new AssertionError("expired marks");
        System.out.println("Heian chain tests passed");
    }
}

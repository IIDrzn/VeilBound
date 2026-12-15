package dev.maxmod;

public final class DjinnRankTest {
    private static void check(boolean pass, String message) {
        if (!pass) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        int[] credits={-1,0,14,15,49,50,119,120,249,250,251};
        int[] ranks={1,1,1,2,2,3,3,4,4,5,5};
        for(int i=0;i<credits.length;i++) check(DjinnRank.rankFor(credits[i])==ranks[i],"threshold "+credits[i]);
        for(int rank=1;rank<=5;rank++) check(DjinnRank.rankFor(DjinnRank.creditsFor(rank))==rank,"round trip "+rank);
        for(int rank:new int[]{0,6}) {
            try { DjinnRank.creditsFor(rank); throw new AssertionError("accepted invalid rank"); }
            catch(IllegalArgumentException expected) {}
        }
        System.out.println("DjinnRankTest passed");
    }
}

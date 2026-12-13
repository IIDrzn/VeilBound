package dev.maxmod;
public final class KaguneMastery {
 public static final int REFINEMENT_MAX=4,NODE_MAX=15,NODE_TICKS=400,SEED_TICKS=80;
 public static final double DOMINION_RANGE=120, DOMINION_NODE_RANGE=27, DOMINION_LOCK_RANGE=84;
 public static final double DOMINION_RANGE_SQ=DOMINION_RANGE*DOMINION_RANGE, DOMINION_NODE_RANGE_SQ=DOMINION_NODE_RANGE*DOMINION_NODE_RANGE;
 public static final int SEED_TRACK_INTERVAL=3;
 public static boolean collectiveReady(int nodes){return nodes>=NODE_MAX;}
 private KaguneMastery(){}
 public static int dominion(int n){return n>=7?4:n>=5?3:n>=3?2:1;}
 public static double reach(int n){return n>=3?1.20:1;}
 public static int recovery(int ticks,int n){return n>=2?Math.max(3,(int)Math.ceil(ticks*.83)):ticks;}
 public static String enhanced(KaguneTechnique v,Spell spell){
 int s=KaguneTechnique.slot(spell);if(s<0)return v.name(spell);
 return v==KaguneTechnique.CLAW?new String[]{"Impact Propulsion","Absolute Grasp","Claw Cataclysm"}[s]:
 v==KaguneTechnique.REFINED?new String[]{"Absolute Traversal","Fourfold Convergence","Kagune Garden"}[s]:v.name(spell);}
}

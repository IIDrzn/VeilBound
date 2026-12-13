package dev.maxmod;
public final class KaguneMastery {
 public static final int REFINEMENT_MAX=4,NODE_MAX=8,NODE_TICKS=400,SEED_TICKS=80;
 private KaguneMastery(){}
 public static int dominion(int n){return n>=7?4:n>=5?3:n>=3?2:1;}
 public static double reach(int n){return n>=3?1.20:1;}
 public static int recovery(int ticks,int n){return n>=2?Math.max(3,(int)Math.ceil(ticks*.83)):ticks;}
 public static String enhanced(KaguneTechnique v,Spell spell){
 int s=KaguneTechnique.slot(spell);if(s<0)return v.name(spell);
 return v==KaguneTechnique.CLAW?new String[]{"Impact Propulsion","Absolute Grasp","Claw Cataclysm"}[s]:
 v==KaguneTechnique.REFINED?new String[]{"Absolute Traversal","Fourfold Convergence","Kagune Garden"}[s]:v.name(spell);}
}

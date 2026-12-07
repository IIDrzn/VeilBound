package dev.maxmod.client;
import dev.maxmod.Spell;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

/** Server-confirmed movement vector, sampled as a smooth local-space dodge pose. */
public final class DirectionalDodgePose {
    private DirectionalDodgePose(){}
    private static void part(ModelPart p,float x,float y,float z,float w){
        p.xRot=Mth.lerp(w,p.xRot,x);p.yRot=Mth.lerp(w,p.yRot,y);p.zRot=Mth.lerp(w,p.zRot,z);
    }
    public static void apply(Player p,MagicClient.DirectionalDodge d,ModelPart body,ModelPart head,
            ModelPart right,ModelPart left,ModelPart rightLeg,ModelPart leftLeg){
        float f=d.forward(),r=d.right(),t=d.progress(),w=d.weight();
        Spell spell=Spell.byIndex(d.spell());
        float lean=.55f,roll=.52f,turn=.36f,arm=.9f,knee=.70f;
        if(spell==Spell.FLASH_STEP){lean=.82f;roll=.70f;turn=.50f;arm=1.05f;knee=.38f;}
        else if(spell==Spell.SONIDO){lean=.34f;roll=.85f;turn=.22f;arm=.55f;knee=.95f;}
        else if(spell==Spell.BRINGER_LIGHT){lean=.40f;roll=.76f;turn=.60f;arm=-.50f;knee=1.12f;}
        else if(spell==Spell.HIRENKYAKU){lean=.16f;roll=.30f;turn=.20f;arm=-.20f;knee=.30f;}
        else if(spell==Spell.AEGIS_STEP){lean=.25f;roll=.32f;turn=.30f;arm=-1.15f;knee=.62f;}
        else if(spell==Spell.SUBSTITUTION){lean=.42f;roll=.80f;turn=.65f;arm=-.70f;knee=.92f;}
        else if(spell==Spell.WIND_STEP){lean=.19f;roll=.44f;turn=.20f;arm=-.25f;knee=.32f;}
        else if(spell==Spell.LIGHTNING_FLICKER){lean=.95f;roll=.72f;turn=.42f;arm=1.1f;knee=.65f;}
        else if(spell==Spell.KI_BURST_STEP){lean=1.02f;roll=.40f;turn=.28f;arm=.92f;knee=.22f;}
        else if(spell==Spell.KAGUNE_VAULT){lean=.30f;roll=.80f;turn=.42f;arm=-.52f;knee=1.28f;}
        else if(spell==Spell.CURSED_REINFORCEMENT_STEP){lean=.48f;roll=.42f;turn=.22f;arm=-1.1f;knee=.72f;}
        else if(spell==Spell.SHADOW_STEP){lean=.78f;roll=.65f;turn=.55f;arm=-.8f;knee=1.15f;}
        else if(spell==Spell.GRAVITY_SHIFT){lean=.12f;roll=.56f;turn=.38f;arm=-.32f;knee=.18f;}
        float stride=(float)Math.sin(Math.PI*t),back=Math.max(0,-f);
        part(body,lean*f-.15f*back,-turn*r,-roll*r,w);
        part(head,-.24f*f,turn*r*.35f,roll*r*.33f,w);
        if(spell==Spell.HIRENKYAKU){
            part(right,arm,-.25f,.72f+.18f*r,w);part(left,arm,.25f,-.72f+.18f*r,w);
        }else if(spell==Spell.AEGIS_STEP){
            ModelPart main=p.getMainArm()==HumanoidArm.RIGHT?right:left,off=main==right?left:right;
            float side=main==right?1:-1;
            part(main,-1.08f,-.36f*side,.18f*side,w);part(off,-1.42f,.28f*side,-.36f*side,w);
        }else{
            part(right,arm*f-.45f*back+.38f*r,-.28f*r,.22f+.48f*r,w);
            part(left,arm*f-.45f*back-.38f*r,-.28f*r,-.22f+.48f*r,w);
        }
        part(rightLeg,-knee*(.48f+.45f*f+.30f*r)*stride,.16f*r,.25f*r,w);
        part(leftLeg,-knee*(.48f-.45f*f-.30f*r)*stride,.16f*r,.25f*r,w);
    }
}

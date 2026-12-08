package dev.maxmod.mixin;

import dev.maxmod.client.MagicClient;
import net.minecraft.client.Minecraft;
import net.minecraft.tags.ItemTags;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;

/** Select the clip once, before Better Combat plays it and sends it to tracking clients. */
@Pseudo
@Mixin(targets="net.bettercombat.client.AttackInteractor",remap=false)
abstract class BetterCombatSwingMixin {
    @ModifyVariable(method="startUpswing",at=@At("STORE"),ordinal=0,require=0,remap=false,
        slice=@Slice(from=@At(value="INVOKE",target="Lnet/bettercombat/api/WeaponAttributes$Attack;animation()Ljava/lang/String;")))
    private String veilbound$conditionalAnimation(String original){
        var p=Minecraft.getInstance().player;
        if(p==null||original==null)return original;
        boolean fist=p.getMainHandItem().isEmpty(),sword=p.getMainHandItem().is(ItemTags.SWORDS);
        if(!fist&&!sword||!p.getOffhandItem().isEmpty())return original;
        if(!p.onGround()&&MagicClient.nativeAirHits()>=0){
            if(p.isShiftKeyDown()||MagicClient.nativeAirHits()>=2)return fist?"maxmod:aerial_fist_slam":"bettercombat:one_handed_slam";
            return original;
        }
        if(p.onGround()&&p.isShiftKeyDown())return fist?"bettercombat:one_handed_uppercut_right":"maxmod:rising_slash";
        if(p.onGround()&&MagicClient.nativeGroundHits()>=2)return fist?"maxmod:heavy_fist":"bettercombat:one_handed_slam";
        return original;
    }
}

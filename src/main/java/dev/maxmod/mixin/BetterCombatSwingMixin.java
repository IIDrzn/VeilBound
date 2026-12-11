package dev.maxmod.mixin;

import dev.maxmod.client.MagicClient;
import dev.maxmod.ZanpakutoCombatProfiles;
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
    // The form's own input packet and pose replace Better Combat's attack clip.
    @org.spongepowered.asm.mixin.injection.Inject(method="startUpswing",at=@At("HEAD"),cancellable=true,require=0,remap=false)
    private void veilbound$formOwnsSwing(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci){
        if(MagicClient.interceptFormUpswing())ci.cancel();
    }
    @ModifyVariable(method="startUpswing",at=@At("STORE"),ordinal=0,require=0,remap=false,
        slice=@Slice(from=@At(value="INVOKE",target="Lnet/bettercombat/api/WeaponAttributes$Attack;animation()Ljava/lang/String;")))
    private String veilbound$conditionalAnimation(String original){
        var p=Minecraft.getInstance().player;
        if(p==null||original==null)return original;
        var held=p.getMainHandItem();
        boolean fist=held.isEmpty(),sword=held.is(ItemTags.SWORDS)||ZanpakutoCombatProfiles.isRelic(held);
        boolean heavy=ZanpakutoCombatProfiles.shikai(held),katana=ZanpakutoCombatProfiles.bankai(held)&&!ZanpakutoCombatProfiles.vasto(held);
        if(!fist&&!sword||!p.getOffhandItem().isEmpty()&&!heavy&&!katana)return original;
        if(!p.onGround()&&MagicClient.nativeAirHits()>=0){
            if(p.isShiftKeyDown())return fist?"maxmod:aerial_fist_slam":heavy?"bettercombat:two_handed_slam_heavy":katana?"bettercombat:two_handed_slam":"bettercombat:one_handed_slam";
            if(MagicClient.nativeAirHits()>=2)return fist?"maxmod:heavy_fist":heavy||katana?"bettercombat:two_handed_slash_horizontal_right":"bettercombat:one_handed_slash_horizontal_right";
            return original;
        }
        if(p.onGround()&&p.isShiftKeyDown())return fist||ZanpakutoCombatProfiles.vasto(held)?"bettercombat:one_handed_uppercut_right":"maxmod:rising_slash";
        if(p.onGround()&&MagicClient.nativeGroundHits()>=2)return fist?"maxmod:heavy_fist":heavy?"bettercombat:two_handed_slam_heavy":katana?"bettercombat:two_handed_slash_vertical_right":"bettercombat:one_handed_slam";
        return original;
    }
}

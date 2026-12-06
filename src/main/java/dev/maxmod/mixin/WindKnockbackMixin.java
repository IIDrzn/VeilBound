package dev.maxmod.mixin;

import dev.maxmod.MaxMod;
import dev.maxmod.WindTechniques;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class WindKnockbackMixin {
    @ModifyVariable(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private double veilBound$windFist(double strength, double original, double x, double z,
                                     DamageSource source, float damage, boolean ignoreResistance) {
        if (source != null && source.getEntity() instanceof ServerPlayer caster && source.getDirectEntity() == caster
                && source.is(DamageTypes.PLAYER_ATTACK)
                && WindTechniques.empowersPunch(caster, (LivingEntity) (Object) this)) return WindTechniques.fistKnockback(caster) * strength;
        return strength;
    }
}

@Mixin(Entity.class)
abstract class WindSilenceMixin {
    @Inject(method = "isSilent", at = @At("HEAD"), cancellable = true)
    private void veilBound$windSilence(CallbackInfoReturnable<Boolean> callback) {
        if ((Object) this instanceof LivingEntity living && living.hasEffect(MaxMod.WIND_SILENCE))
            callback.setReturnValue(true);
    }
}

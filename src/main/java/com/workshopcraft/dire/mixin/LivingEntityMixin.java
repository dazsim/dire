package com.workshopcraft.dire.mixin;

import com.workshopcraft.dire.armor.DireArmor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Reinforced armour cuts meteor, goat ram and ravager damage after normal armour.
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("RETURN"), cancellable = true)
    private void dire$impactCut(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        float before = cir.getReturnValueF();
        float after = DireArmor.impactDamage((LivingEntity) (Object) this, source, before);
        if (after != before) cir.setReturnValue(after);
    }
}

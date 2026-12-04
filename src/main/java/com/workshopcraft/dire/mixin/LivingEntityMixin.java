package com.workshopcraft.dire.mixin;

import com.workshopcraft.dire.armor.DireArmor;
import com.workshopcraft.dire.corpse.Corpses;
import com.workshopcraft.dire.gas.GasEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//? if >=1.20.5 {
import net.minecraft.server.level.ServerLevel;
//?}

// Reinforced armour cuts meteor, goat ram and ravager damage after normal armour.
// Zombies, creepers, spiders and skeletons leave a corpse instead of dropping loot (or old style gas when they don't).
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("RETURN"), cancellable = true)
    private void dire$impactCut(DamageSource source, float damage, CallbackInfoReturnable<Float> cir) {
        float before = cir.getReturnValueF();
        float after = DireArmor.impactDamage((LivingEntity) (Object) this, source, before);
        if (after != before) cir.setReturnValue(after);
    }

    //? if >=1.20.5 {
    @Inject(method = "die", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;dropAllDeathLoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;)V"))
    //?} else {
    /*@Inject(method = "die", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;dropAllDeathLoot(Lnet/minecraft/world/damagesource/DamageSource;)V"))
    *///?}
    private void dire$corpse(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        Corpses.onDie(self, source);
        if (!Corpses.corpsed(self)) GasEvents.onDeath(self);
    }

    //? if >=1.21.2 {
    @Inject(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V", at = @At("HEAD"), cancellable = true)
    private void dire$corpseKeepsLoot(ServerLevel level, DamageSource source, boolean byPlayer, CallbackInfo ci) {
        if (Corpses.corpsed((LivingEntity) (Object) this)) ci.cancel();
    }
    //?} else {
    /*@Inject(method = "dropFromLootTable(Lnet/minecraft/world/damagesource/DamageSource;Z)V", at = @At("HEAD"), cancellable = true)
    private void dire$corpseKeepsLoot(DamageSource source, boolean byPlayer, CallbackInfo ci) {
        if (Corpses.corpsed((LivingEntity) (Object) this)) ci.cancel();
    }
    *///?}
}

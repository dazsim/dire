package com.workshopcraft.dire.mixin;

import com.workshopcraft.dire.armor.DireArmor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Meteoric Iron reinforcement raises durability without touching the stored max damage.
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "getMaxDamage", at = @At("RETURN"), cancellable = true)
    private void dire$reinforcedDurability(CallbackInfoReturnable<Integer> cir) {
        int max = cir.getReturnValueI();
        if (max > 0 && DireArmor.isReinforced((ItemStack) (Object) this)) cir.setReturnValue(DireArmor.reinforcedMaxDamage(max));
    }
}

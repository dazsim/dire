package com.workshopcraft.dire.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
//? if <1.20.5 {
/*import com.workshopcraft.dire.armor.DireArmor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}

// Before 1.20.5 reinforcement raises durability here; later versions store the boosted max_damage component instead.
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    //? if <1.20.5 {
    /*@Inject(method = "getMaxDamage", at = @At("RETURN"), cancellable = true)
    private void dire$reinforcedDurability(CallbackInfoReturnable<Integer> cir) {
        int max = cir.getReturnValueI();
        if (max > 0 && DireArmor.isReinforced((ItemStack) (Object) this)) cir.setReturnValue(DireArmor.reinforcedMaxDamage(max));
    }
    *///?}
}

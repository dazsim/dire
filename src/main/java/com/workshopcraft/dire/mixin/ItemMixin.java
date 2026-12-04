package com.workshopcraft.dire.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if <1.20.5 {
/*import com.workshopcraft.dire.armor.DireArmor;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
*///?}
import net.minecraft.world.item.Item;

// Before 1.20.5 the durability bar reads the item's own max damage, so reinforced stacks need their bar fixed here.
@Mixin(Item.class)
public abstract class ItemMixin {
    //? if <1.20.5 {
    /*@Inject(method = "getBarWidth", at = @At("RETURN"), cancellable = true)
    private void dire$reinforcedBarWidth(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!DireArmor.isReinforced(stack) || stack.getMaxDamage() <= 0) return;
        cir.setReturnValue(Math.round(13.0F - stack.getDamageValue() * 13.0F / stack.getMaxDamage()));
    }

    @Inject(method = "getBarColor", at = @At("RETURN"), cancellable = true)
    private void dire$reinforcedBarColor(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!DireArmor.isReinforced(stack) || stack.getMaxDamage() <= 0) return;
        float f = Math.max(0.0F, (stack.getMaxDamage() - stack.getDamageValue()) / (float) stack.getMaxDamage());
        cir.setReturnValue(Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F));
    }
    *///?}
}

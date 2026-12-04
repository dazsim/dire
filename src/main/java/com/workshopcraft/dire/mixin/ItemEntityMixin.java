package com.workshopcraft.dire.mixin;

import com.workshopcraft.dire.tonic.Tonic;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// salt and calcite thrown into a full water cauldron brew bicarb tonic
@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void dire$brewTonic(CallbackInfo ci) {
        Tonic.itemTick((ItemEntity) (Object) this);
    }
}

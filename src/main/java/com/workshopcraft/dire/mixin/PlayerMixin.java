package com.workshopcraft.dire.mixin;

import com.workshopcraft.dire.corpse.PlayerCorpses;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.20.5 {
import net.minecraft.server.level.ServerLevel;
//?}

// the inventory goes into a player corpse right where vanilla would scatter it
@Mixin(Player.class)
public abstract class PlayerMixin {
    //? if >=26.1 {
    @Inject(method = "dropEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;dropAll()V"))
    private void dire$corpse(ServerLevel level, CallbackInfo ci) {
        PlayerCorpses.capture((Player) (Object) this);
    }
    //?} else {
    /*@Inject(method = "dropEquipment", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;dropAll()V"))
    private void dire$corpse(CallbackInfo ci) {
        PlayerCorpses.capture((Player) (Object) this);
    }
    *///?}
}

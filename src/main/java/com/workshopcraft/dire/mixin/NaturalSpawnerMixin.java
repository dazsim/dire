package com.workshopcraft.dire.mixin;

import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.lamp.LampWard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.NaturalSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// no natural hostile spawns within reach of a uranium lamp
@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
    @Inject(method = "isValidPositionForMob", at = @At("HEAD"), cancellable = true)
    private static void dire$uraniumLamp(ServerLevel level, Mob mob, double distance, CallbackInfoReturnable<Boolean> cir) {
        if (DireConfig.uraniumLampBlocksSpawns && mob instanceof Enemy && !LampWard.ignores(mob)
                && LampWard.warded(level, mob.getX(), mob.getY(), mob.getZ())) cir.setReturnValue(false);
    }
}

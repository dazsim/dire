package com.workshopcraft.dire.client;

import com.workshopcraft.dire.DireConfig;
import com.workshopcraft.dire.meteor.MeteorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

// shakes the view when a meteor lands close by
public final class MeteorShake {
    private static final RandomSource RANDOM = RandomSource.create();
    private static int ticks;
    private static int total;
    private static float strength;
    private static float yaw;
    private static float pitch;

    private MeteorShake() {}

    public static void start(MeteorEntity meteor, float radius) {
        if (!DireConfig.meteorScreenShake || radius < 1.0F) return;
        Player p = Minecraft.getInstance().player;
        if (p == null) return;
        double reach = radius * 14.0;
        double d = p.distanceTo(meteor);
        if (d > reach) return;
        float s = (float) (radius * 0.8 * (1.0 - d / reach));
        if (s < 0.15F) return;
        strength = Math.max(strength * ticks / Math.max(1, total), s);
        total = ticks = 10 + (int) (radius * 3.0F);
    }

    public static void tick() {
        Player p = Minecraft.getInstance().player;
        if (p == null) {
            ticks = 0;
            yaw = pitch = 0.0F;
            return;
        }
        if (ticks <= 0 && yaw == 0.0F && pitch == 0.0F) return;
        p.setYRot(p.getYRot() - yaw);
        p.setXRot(Mth.clamp(p.getXRot() - pitch, -90.0F, 90.0F));
        yaw = pitch = 0.0F;
        if (ticks > 0) {
            float k = strength * ticks / (float) total;
            yaw = (RANDOM.nextFloat() - 0.5F) * 2.0F * k;
            pitch = (RANDOM.nextFloat() - 0.5F) * 2.0F * k;
            p.setYRot(p.getYRot() + yaw);
            p.setXRot(Mth.clamp(p.getXRot() + pitch, -90.0F, 90.0F));
            ticks--;
        }
    }
}

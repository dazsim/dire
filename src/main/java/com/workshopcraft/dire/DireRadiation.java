package com.workshopcraft.dire;

import com.workshopcraft.workshopcore.radiation.Radiation;
import com.workshopcraft.workshopcore.radiation.RadiationProfile;
import com.workshopcraft.workshopcore.radiation.RadiationProfiles;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

// Dire's radiation profile and the one place the rest of the mod applies or cures radiation
public final class DireRadiation {
    // Tuning, all per effect level (level I is amplifier 0). Core's default is -2, 0.5, 0.15, 160, 200, 600, 0.5, 1.
    static final float MAX_HEALTH_PER_LEVEL = -2.0F;
    static final float REGEN_MULTIPLIER_PER_LEVEL = 0.35F;
    static final float NAUSEA_CHANCE_PER_LEVEL = 0.30F;
    static final int NAUSEA_TICKS_PER_LEVEL = 200;
    static final int NAUSEA_INTERVAL_TICKS = 160;
    static final int DAMAGE_INTERVAL_TICKS = 400;
    static final float DAMAGE_PER_LEVEL = 1.0F;
    static final float MIN_HEALTH = 1.0F;

    public static final Identifier HARSH = Dire.id("harsh");

    private DireRadiation() {}

    public static void register() {
        RadiationProfiles.register(HARSH, RadiationProfile.builder()
                .maxHealthPerLevel(MAX_HEALTH_PER_LEVEL)
                .regenMultiplierPerLevel(REGEN_MULTIPLIER_PER_LEVEL)
                .nauseaChancePerLevel(NAUSEA_CHANCE_PER_LEVEL)
                .nauseaDurationPerLevel(NAUSEA_TICKS_PER_LEVEL)
                .nauseaInterval(NAUSEA_INTERVAL_TICKS)
                .damageInterval(DAMAGE_INTERVAL_TICKS)
                .damageAmountPerLevel(DAMAGE_PER_LEVEL)
                .minHealth(MIN_HEALTH)
                .build());
    }

    /** Gives the entity radiation with the Dire profile. Level 1 is amplifier 0. Server side only. */
    public static boolean expose(LivingEntity entity, int ticks, int level) {
        return Radiation.apply(entity, ticks, Math.max(0, level - 1), HARSH);
    }

    public static boolean isIrradiated(LivingEntity entity) {
        return Radiation.hasEffect(entity);
    }

    /** Current radiation level, 0 when the entity has none. */
    public static int level(LivingEntity entity) {
        MobEffectInstance e = instance(entity);
        return e == null ? 0 : e.getAmplifier() + 1;
    }

    /** Removes radiation. Milk does not, this is the path for the bicarb tonic. */
    public static boolean cure(LivingEntity entity) {
        //? if >=1.21 {
        return entity.removeEffect(Radiation.holder());
        //?} else {
        /*return entity.removeEffect(Radiation.EFFECT);
        *///?}
    }

    private static MobEffectInstance instance(LivingEntity entity) {
        //? if >=1.21 {
        return entity.getEffect(Radiation.holder());
        //?} else {
        /*return entity.getEffect(Radiation.EFFECT);
        *///?}
    }
}

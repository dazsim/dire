package com.workshopcraft.dire.meteor;

import com.workshopcraft.dire.DireConfig;

import java.util.Locale;

public enum MeteorSize {
    SMALL(0.5, 0.0, 1.6, 0, 0, 0.0F),
    MEDIUM(2.5, 4.5, 1.8, 10, 15, 3.0F),
    LARGE(4.5, 7.5, 2.0, 30, 50, 6.0F);

    public final double radius;
    public final double craterRadius;
    public final double speed;
    public final int trenchMin;
    public final int trenchMax;
    public final float blastPower;

    MeteorSize(double radius, double craterRadius, double speed, int trenchMin, int trenchMax, float blastPower) {
        this.radius = radius;
        this.craterRadius = craterRadius;
        this.speed = speed;
        this.trenchMin = trenchMin;
        this.trenchMax = trenchMax;
        this.blastPower = blastPower;
    }

    public float damage() {
        return (float) switch (this) {
            case SMALL -> DireConfig.meteorSmallDamage;
            case MEDIUM -> DireConfig.meteorMediumDamage;
            case LARGE -> DireConfig.meteorLargeDamage;
        };
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static MeteorSize byId(int i) {
        MeteorSize[] v = values();
        return v[Math.max(0, Math.min(v.length - 1, i))];
    }
}

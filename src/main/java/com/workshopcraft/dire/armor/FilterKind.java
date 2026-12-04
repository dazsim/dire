package com.workshopcraft.dire.armor;

import com.workshopcraft.dire.DireConfig;

public enum FilterKind {
    CHARCOAL("charcoal_filter"),
    COPPER("copper_mesh_filter"),
    URANIUM("uranium_filter");

    public final String id;

    FilterKind(String id) {
        this.id = id;
    }

    // Share of gas damage a fresh filter of this kind stops.
    public double cut() {
        return switch (this) {
            case CHARCOAL -> DireConfig.charcoalFilterCut;
            case COPPER -> DireConfig.copperFilterCut;
            case URANIUM -> DireConfig.uraniumFilterCut;
        };
    }

    // Seconds of gas a filter lasts.
    public int life() {
        return Math.max(1, switch (this) {
            case CHARCOAL -> DireConfig.charcoalFilterSeconds;
            case COPPER -> DireConfig.copperFilterSeconds;
            case URANIUM -> DireConfig.uraniumFilterSeconds;
        });
    }

    public static FilterKind byId(String id) {
        for (FilterKind k : values()) if (k.id.equals(id)) return k;
        return null;
    }
}

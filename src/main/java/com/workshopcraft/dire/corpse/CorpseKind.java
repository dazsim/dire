package com.workshopcraft.dire.corpse;

public enum CorpseKind {
    FALL_BACK,
    FALL_SIDE,
    SPIDER,
    BONES,
    PLAYER;

    public static CorpseKind byId(int id) {
        CorpseKind[] all = values();
        return id >= 0 && id < all.length ? all[id] : FALL_BACK;
    }

    public boolean falls() {
        return this == FALL_BACK || this == FALL_SIDE || this == PLAYER;
    }
}

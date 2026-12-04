package com.emredalaman.tankgame.entity;

public enum PowerUpType {
    SHIELD("SHIELD"),
    RAPID_FIRE("RAPID"),
    OVERDRIVE("SPEED"),
    EXTRA_LIFE("+1HP"),
    BOMB("BOMB");

    private final String badge;

    PowerUpType(String badge) {
        this.badge = badge;
    }

    public String badge() {
        return badge;
    }
}

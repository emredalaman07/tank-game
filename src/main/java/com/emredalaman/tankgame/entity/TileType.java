package com.emredalaman.tankgame.entity;

public enum TileType {
    BRICK(true, true, true, 2),
    STEEL(true, true, false, 1),
    WATER(true, false, false, 1),
    BUSH(false, false, false, 1);

    private final boolean blocksTank;
    private final boolean blocksBullet;
    private final boolean destructible;
    private final int hitPoints;

    TileType(boolean blocksTank, boolean blocksBullet, boolean destructible, int hitPoints) {
        this.blocksTank = blocksTank;
        this.blocksBullet = blocksBullet;
        this.destructible = destructible;
        this.hitPoints = hitPoints;
    }

    public boolean blocksTank() {
        return blocksTank;
    }

    public boolean blocksBullet() {
        return blocksBullet;
    }

    public boolean isDestructible() {
        return destructible;
    }

    public int hitPoints() {
        return hitPoints;
    }
}

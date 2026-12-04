package com.emredalaman.tankgame.entity;

import com.emredalaman.tankgame.core.GameConfig;

public class WallTile extends GameObject implements Damageable {

    private final TileType type;
    private int hp;
    private final int maxHp;

    public WallTile(double x, double y, TileType type) {
        super(x, y, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        this.type = type;
        this.maxHp = type.hitPoints();
        this.hp = this.maxHp;
    }

    public TileType getType() {
        return type;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public boolean isDamaged() {
        return type.isDestructible() && hp < maxHp;
    }

    @Override
    public boolean takeDamage(int amount) {
        if (!type.isDestructible() || !active) {
            return false;
        }
        hp -= Math.max(1, amount);
        if (hp <= 0) {
            hp = 0;
            active = false;
            return true;
        }
        return false;
    }

    @Override
    public boolean isDestroyed() {
        return !active;
    }
}

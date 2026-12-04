package com.emredalaman.tankgame.entity;

import com.emredalaman.tankgame.core.Direction;
import com.emredalaman.tankgame.core.GameConfig;

public class Bullet extends GameObject {

    public enum Owner {
        PLAYER,
        ENEMY
    }

    private final Direction direction;
    private final Owner owner;
    private final double speed;
    private final int damage;

    public Bullet(double x, double y, Direction direction, Owner owner, double speed, int damage) {
        super(x, y, GameConfig.BULLET_SIZE, GameConfig.BULLET_SIZE);
        this.direction = direction;
        this.owner = owner;
        this.speed = speed;
        this.damage = damage;
    }

    public void update(double dt) {
        if (!active) {
            return;
        }
        x += direction.dx() * speed * dt;
        y += direction.dy() * speed * dt;

        if (x < 0 || x + width > GameConfig.WINDOW_WIDTH
                || y < GameConfig.ARENA_TOP || y + height > GameConfig.ARENA_BOTTOM) {
            active = false;
        }
    }

    public Direction getDirection() {
        return direction;
    }

    public Owner getOwner() {
        return owner;
    }

    public double getSpeed() {
        return speed;
    }

    public int getDamage() {
        return damage;
    }
}

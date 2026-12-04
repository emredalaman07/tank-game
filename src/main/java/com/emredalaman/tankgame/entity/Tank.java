package com.emredalaman.tankgame.entity;

import com.emredalaman.tankgame.core.Bounds;
import com.emredalaman.tankgame.core.Direction;
import com.emredalaman.tankgame.core.GameConfig;

public abstract class Tank extends GameObject implements Damageable {

    protected int hp;
    protected final int maxHp;
    protected double baseSpeed;
    protected double fireCooldownSec;
    protected double bulletSpeed;
    protected int bulletDamage;
    protected Direction direction;

    protected double cooldownRemaining;
    protected double trackAnimTimer;
    protected int spriteFrame;
    protected double hitFlashTimer;

    protected Tank(
            double x,
            double y,
            int maxHp,
            double baseSpeed,
            double fireCooldownSec,
            double bulletSpeed,
            int bulletDamage,
            Direction direction
    ) {
        super(x, y, GameConfig.TANK_SIZE, GameConfig.TANK_SIZE);
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.baseSpeed = baseSpeed;
        this.fireCooldownSec = fireCooldownSec;
        this.bulletSpeed = bulletSpeed;
        this.bulletDamage = bulletDamage;
        this.direction = direction;
    }

    public Bounds getCollisionBox() {
        return getBounds().inset(2.0);
    }

    public Bounds getCollisionBoxAt(double nextX, double nextY) {
        return new Bounds(nextX, nextY, width, height).inset(2.0);
    }

    public void tickTimers(double dt) {
        if (cooldownRemaining > 0) {
            cooldownRemaining = Math.max(0, cooldownRemaining - dt);
        }
        if (hitFlashTimer > 0) {
            hitFlashTimer = Math.max(0, hitFlashTimer - dt);
        }
    }

    public void advanceTracks(double dt) {
        trackAnimTimer += dt;
        if (trackAnimTimer >= 0.09) {
            trackAnimTimer = 0;
            spriteFrame = 1 - spriteFrame;
        }
    }

    public boolean canFire() {
        return active && cooldownRemaining <= 0;
    }

    public Bullet fire(Bullet.Owner owner) {
        if (!canFire()) {
            return null;
        }
        cooldownRemaining = getEffectiveFireCooldown();
        double bx = getCenterX() - GameConfig.BULLET_SIZE / 2.0 + direction.dx() * 14.0;
        double by = getCenterY() - GameConfig.BULLET_SIZE / 2.0 + direction.dy() * 14.0;
        return new Bullet(bx, by, direction, owner, getEffectiveBulletSpeed(), bulletDamage);
    }

    public double getEffectiveSpeed() {
        return baseSpeed;
    }

    public double getEffectiveFireCooldown() {
        return fireCooldownSec;
    }

    public double getEffectiveBulletSpeed() {
        return bulletSpeed;
    }

    @Override
    public boolean takeDamage(int amount) {
        if (!active) {
            return false;
        }
        hp -= Math.max(1, amount);
        hitFlashTimer = 0.14;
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

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public int getSpriteFrame() {
        return spriteFrame;
    }

    public boolean isFlashing() {
        return hitFlashTimer > 0;
    }
}

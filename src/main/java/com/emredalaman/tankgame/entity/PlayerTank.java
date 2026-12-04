package com.emredalaman.tankgame.entity;

import com.emredalaman.tankgame.core.Direction;
import com.emredalaman.tankgame.core.GameConfig;

public class PlayerTank extends Tank {

    private int lives;
    private double invulnerableTimer;
    private double shieldTimer;
    private double rapidFireTimer;
    private double overdriveTimer;

    public PlayerTank(double x, double y) {
        super(
                x,
                y,
                1,
                GameConfig.PLAYER_BASE_SPEED,
                GameConfig.PLAYER_FIRE_COOLDOWN,
                GameConfig.PLAYER_BULLET_SPEED,
                1,
                Direction.UP
        );
        this.lives = GameConfig.PLAYER_INITIAL_LIVES;
        this.invulnerableTimer = 1.2;
    }

    @Override
    public void tickTimers(double dt) {
        super.tickTimers(dt);
        if (invulnerableTimer > 0) {
            invulnerableTimer = Math.max(0, invulnerableTimer - dt);
        }
        if (shieldTimer > 0) {
            shieldTimer = Math.max(0, shieldTimer - dt);
        }
        if (rapidFireTimer > 0) {
            rapidFireTimer = Math.max(0, rapidFireTimer - dt);
        }
        if (overdriveTimer > 0) {
            overdriveTimer = Math.max(0, overdriveTimer - dt);
        }
    }

    @Override
    public double getEffectiveSpeed() {
        return overdriveTimer > 0 ? baseSpeed * 1.38 : baseSpeed;
    }

    @Override
    public double getEffectiveFireCooldown() {
        return rapidFireTimer > 0 ? fireCooldownSec * 0.48 : fireCooldownSec;
    }

    @Override
    public double getEffectiveBulletSpeed() {
        return rapidFireTimer > 0 ? bulletSpeed * 1.25 : bulletSpeed;
    }

    @Override
    public boolean takeDamage(int amount) {
        if (!active || isProtected()) {
            return false;
        }
        lives--;
        if (lives <= 0) {
            lives = 0;
            active = false;
        }
        return true;
    }

    public void respawn(double spawnX, double spawnY) {
        this.x = spawnX;
        this.y = spawnY;
        this.direction = Direction.UP;
        this.hp = maxHp;
        this.active = lives > 0;
        this.invulnerableTimer = GameConfig.RESPAWN_INVULNERABLE_SEC;
    }

    public void applyPowerUp(PowerUpType type) {
        switch (type) {
            case SHIELD -> shieldTimer = 7.5;
            case RAPID_FIRE -> rapidFireTimer = 8.5;
            case OVERDRIVE -> overdriveTimer = 8.5;
            case EXTRA_LIFE -> lives = Math.min(GameConfig.PLAYER_MAX_LIVES, lives + 1);
            case BOMB -> {
                // Handled at world level since it damages active enemies.
            }
        }
    }

    public boolean isProtected() {
        return shieldTimer > 0 || invulnerableTimer > 0;
    }

    public boolean hasShield() {
        return shieldTimer > 0;
    }

    public boolean isRespawnBlinking() {
        return invulnerableTimer > 0 && shieldTimer <= 0;
    }

    public double getShieldTimer() {
        return shieldTimer;
    }

    public double getRapidFireTimer() {
        return rapidFireTimer;
    }

    public double getOverdriveTimer() {
        return overdriveTimer;
    }

    public int getLives() {
        return lives;
    }
}

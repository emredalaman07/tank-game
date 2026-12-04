package com.emredalaman.tankgame.entity;

public enum EnemyType {
    SCOUT(1, 132.0, 1.15, 295.0, 1, 100),
    SOLDIER(1, 92.0, 1.30, 275.0, 1, 150),
    SNIPER(2, 88.0, 1.05, 415.0, 1, 250),
    HEAVY(3, 66.0, 1.45, 265.0, 2, 400);

    private final int maxHp;
    private final double speed;
    private final double fireCooldown;
    private final double bulletSpeed;
    private final int bulletDamage;
    private final int scoreValue;

    EnemyType(
            int maxHp,
            double speed,
            double fireCooldown,
            double bulletSpeed,
            int bulletDamage,
            int scoreValue
    ) {
        this.maxHp = maxHp;
        this.speed = speed;
        this.fireCooldown = fireCooldown;
        this.bulletSpeed = bulletSpeed;
        this.bulletDamage = bulletDamage;
        this.scoreValue = scoreValue;
    }

    public int maxHp() {
        return maxHp;
    }

    public double speed() {
        return speed;
    }

    public double fireCooldown() {
        return fireCooldown;
    }

    public double bulletSpeed() {
        return bulletSpeed;
    }

    public int bulletDamage() {
        return bulletDamage;
    }

    public int scoreValue() {
        return scoreValue;
    }
}

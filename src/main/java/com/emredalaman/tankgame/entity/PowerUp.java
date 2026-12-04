package com.emredalaman.tankgame.entity;

public class PowerUp extends GameObject {

    private final PowerUpType type;
    private double remainingSec;
    private double ageSec;

    public PowerUp(double x, double y, PowerUpType type) {
        super(x, y, 22.0, 22.0);
        this.type = type;
        this.remainingSec = 11.0;
    }

    public void update(double dt) {
        if (!active) {
            return;
        }
        ageSec += dt;
        remainingSec -= dt;
        if (remainingSec <= 0) {
            active = false;
        }
    }

    public PowerUpType getType() {
        return type;
    }

    public double getRemainingSec() {
        return remainingSec;
    }

    public double getAgeSec() {
        return ageSec;
    }
}

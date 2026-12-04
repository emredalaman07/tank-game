package com.emredalaman.tankgame.entity;

public class Explosion extends GameObject {

    private final boolean large;
    private final double durationSec;
    private double elapsedSec;

    public Explosion(double centerX, double centerY, boolean large) {
        super(
                centerX - (large ? 34.0 : 11.0),
                centerY - (large ? 30.0 : 11.0),
                large ? 68.0 : 22.0,
                large ? 60.0 : 22.0
        );
        this.large = large;
        this.durationSec = large ? 0.48 : 0.26;
    }

    public void update(double dt) {
        if (!active) {
            return;
        }
        elapsedSec += dt;
        if (elapsedSec >= durationSec) {
            active = false;
        }
    }

    public boolean isLarge() {
        return large;
    }

    public double progress() {
        return Math.min(1.0, elapsedSec / durationSec);
    }
}

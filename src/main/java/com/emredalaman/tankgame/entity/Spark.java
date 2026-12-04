package com.emredalaman.tankgame.entity;

public class Spark {

    private double x;
    private double y;
    private double vx;
    private double vy;
    private double remainingSec;
    private final double totalSec;
    private final int argbColor;

    public Spark(double x, double y, double vx, double vy, double durationSec, int argbColor) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.remainingSec = durationSec;
        this.totalSec = durationSec;
        this.argbColor = argbColor;
    }

    public void update(double dt) {
        x += vx * dt;
        y += vy * dt;
        vx *= Math.pow(0.18, dt);
        vy *= Math.pow(0.18, dt);
        remainingSec -= dt;
    }

    public boolean isAlive() {
        return remainingSec > 0;
    }

    public double alpha() {
        return Math.max(0.0, Math.min(1.0, remainingSec / totalSec));
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getArgbColor() {
        return argbColor;
    }
}

package com.emredalaman.tankgame.core;

public record Bounds(double x, double y, double width, double height) {

    public boolean intersects(Bounds other) {
        return x < other.x + other.width
                && x + width > other.x
                && y < other.y + other.height
                && y + height > other.y;
    }

    public Bounds inset(double amount) {
        return new Bounds(
                x + amount,
                y + amount,
                Math.max(1, width - amount * 2),
                Math.max(1, height - amount * 2)
        );
    }
}

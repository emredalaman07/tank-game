package com.emredalaman.tankgame.core;

public enum Direction {
    RIGHT(1, 0, 0),
    DOWN(0, 1, 90),
    LEFT(-1, 0, 180),
    UP(0, -1, -90);

    private final int dx;
    private final int dy;
    private final double angleDegrees;

    Direction(int dx, int dy, double angleDegrees) {
        this.dx = dx;
        this.dy = dy;
        this.angleDegrees = angleDegrees;
    }

    public int dx() {
        return dx;
    }

    public int dy() {
        return dy;
    }

    public double angleDegrees() {
        return angleDegrees;
    }

    public Direction opposite() {
        return switch (this) {
            case RIGHT -> LEFT;
            case LEFT -> RIGHT;
            case DOWN -> UP;
            case UP -> DOWN;
        };
    }
}

package com.emredalaman.tankgame.ai;

import com.emredalaman.tankgame.core.Direction;
import com.emredalaman.tankgame.entity.EnemyTank;
import com.emredalaman.tankgame.entity.PlayerTank;

import java.util.Random;

public class PatrolAIStrategy implements AIStrategy {

    private final Random random;
    private double directionTimer;

    public PatrolAIStrategy(Random random) {
        this.random = random;
        this.directionTimer = 1.2 + random.nextDouble() * 1.2;
    }

    @Override
    public AIDecision decide(EnemyTank self, PlayerTank target, boolean blockedLastStep, double dt) {
        directionTimer -= dt;
        Direction dir = self.getDirection();

        if (blockedLastStep || directionTimer <= 0) {
            dir = pickDifferentDirection(dir);
            directionTimer = 1.1 + random.nextDouble() * 1.5;
        }

        boolean alignedWithPlayer = target != null && target.isActive() && isFacingTarget(self, target);
        boolean fire = self.canFire() && (alignedWithPlayer || random.nextDouble() < 0.35);
        return new AIDecision(dir, fire);
    }

    private Direction pickDifferentDirection(Direction current) {
        Direction[] values = Direction.values();
        Direction next = values[random.nextInt(values.length)];
        if (next == current) {
            next = values[(next.ordinal() + 1 + random.nextInt(3)) % values.length];
        }
        return next;
    }

    private boolean isFacingTarget(EnemyTank self, PlayerTank target) {
        double dx = target.getCenterX() - self.getCenterX();
        double dy = target.getCenterY() - self.getCenterY();
        return switch (self.getDirection()) {
            case RIGHT -> Math.abs(dy) < 22 && dx > 0;
            case LEFT -> Math.abs(dy) < 22 && dx < 0;
            case DOWN -> Math.abs(dx) < 22 && dy > 0;
            case UP -> Math.abs(dx) < 22 && dy < 0;
        };
    }
}

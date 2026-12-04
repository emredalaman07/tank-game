package com.emredalaman.tankgame.ai;

import com.emredalaman.tankgame.core.Direction;
import com.emredalaman.tankgame.entity.EnemyTank;
import com.emredalaman.tankgame.entity.PlayerTank;

import java.util.Random;

public class HunterAIStrategy implements AIStrategy {

    private final Random random;
    private double decisionTimer;

    public HunterAIStrategy(Random random) {
        this.random = random;
        this.decisionTimer = 0.6 + random.nextDouble() * 0.6;
    }

    @Override
    public AIDecision decide(EnemyTank self, PlayerTank target, boolean blockedLastStep, double dt) {
        decisionTimer -= dt;
        Direction dir = self.getDirection();

        if (target != null && target.isActive()) {
            double dx = target.getCenterX() - self.getCenterX();
            double dy = target.getCenterY() - self.getCenterY();

            if (Math.abs(dy) < 18 && !blockedLastStep) {
                Direction aimX = dx >= 0 ? Direction.RIGHT : Direction.LEFT;
                return new AIDecision(aimX, self.canFire());
            }
            if (Math.abs(dx) < 18 && !blockedLastStep) {
                Direction aimY = dy >= 0 ? Direction.DOWN : Direction.UP;
                return new AIDecision(aimY, self.canFire());
            }

            if (blockedLastStep || decisionTimer <= 0) {
                dir = choosePursuitDirection(dx, dy, dir, blockedLastStep);
                decisionTimer = 0.75 + random.nextDouble() * 0.85;
            }
        } else if (blockedLastStep || decisionTimer <= 0) {
            Direction[] dirs = Direction.values();
            dir = dirs[random.nextInt(dirs.length)];
            decisionTimer = 1.0;
        }

        boolean fire = self.canFire() && random.nextDouble() < 0.45;
        return new AIDecision(dir, fire);
    }

    private Direction choosePursuitDirection(double dx, double dy, Direction current, boolean wasBlocked) {
        if (wasBlocked) {
            if (current == Direction.LEFT || current == Direction.RIGHT) {
                return dy >= 0 ? Direction.DOWN : Direction.UP;
            }
            return dx >= 0 ? Direction.RIGHT : Direction.LEFT;
        }
        if (random.nextDouble() < 0.72) {
            if (Math.abs(dx) > Math.abs(dy)) {
                return dx >= 0 ? Direction.RIGHT : Direction.LEFT;
            }
            return dy >= 0 ? Direction.DOWN : Direction.UP;
        }
        Direction[] dirs = Direction.values();
        return dirs[random.nextInt(dirs.length)];
    }
}

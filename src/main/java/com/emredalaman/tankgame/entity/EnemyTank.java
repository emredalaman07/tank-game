package com.emredalaman.tankgame.entity;

import com.emredalaman.tankgame.ai.AIDecision;
import com.emredalaman.tankgame.ai.AIStrategy;
import com.emredalaman.tankgame.core.Direction;

public class EnemyTank extends Tank {

    private final EnemyType type;
    private final AIStrategy aiStrategy;
    private boolean blockedLastStep;

    public EnemyTank(double x, double y, EnemyType type, Direction initialDir, AIStrategy aiStrategy) {
        super(
                x,
                y,
                type.maxHp(),
                type.speed(),
                type.fireCooldown(),
                type.bulletSpeed(),
                type.bulletDamage(),
                initialDir
        );
        this.type = type;
        this.aiStrategy = aiStrategy;
        this.cooldownRemaining = 0.45 + Math.random() * 0.65;
    }

    public AIDecision think(PlayerTank player, double dt) {
        return aiStrategy.decide(this, player, blockedLastStep, dt);
    }

    public EnemyType getType() {
        return type;
    }

    public AIStrategy getAiStrategy() {
        return aiStrategy;
    }

    public int getScoreValue() {
        return type.scoreValue();
    }

    public void setBlockedLastStep(boolean blockedLastStep) {
        this.blockedLastStep = blockedLastStep;
    }
}

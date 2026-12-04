package com.emredalaman.tankgame.level;

import com.emredalaman.tankgame.ai.AIStrategy;
import com.emredalaman.tankgame.ai.HunterAIStrategy;
import com.emredalaman.tankgame.ai.PatrolAIStrategy;
import com.emredalaman.tankgame.core.Direction;
import com.emredalaman.tankgame.entity.EnemyTank;
import com.emredalaman.tankgame.entity.EnemyType;

import java.util.Random;

public final class EnemyFactory {

    private EnemyFactory() {
    }

    public static EnemyTank create(EnemyType type, double x, double y, Random random) {
        AIStrategy ai = switch (type) {
            case SCOUT, SOLDIER -> new PatrolAIStrategy(random);
            case SNIPER, HEAVY -> new HunterAIStrategy(random);
        };
        Direction initialDir = random.nextBoolean() ? Direction.DOWN : (random.nextBoolean() ? Direction.LEFT : Direction.RIGHT);
        return new EnemyTank(x, y, type, initialDir, ai);
    }
}

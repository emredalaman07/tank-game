package com.emredalaman.tankgame.ai;

import com.emredalaman.tankgame.entity.EnemyTank;
import com.emredalaman.tankgame.entity.PlayerTank;

public interface AIStrategy {

    AIDecision decide(EnemyTank self, PlayerTank target, boolean blockedLastStep, double dt);
}

package com.emredalaman.tankgame.ai;

import com.emredalaman.tankgame.core.Direction;

public record AIDecision(Direction moveDirection, boolean shouldFire) {
}

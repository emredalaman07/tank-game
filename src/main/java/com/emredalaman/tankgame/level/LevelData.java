package com.emredalaman.tankgame.level;

import com.emredalaman.tankgame.entity.EnemyType;
import com.emredalaman.tankgame.entity.WallTile;

import java.util.List;

public record LevelData(
        int waveNumber,
        String mapName,
        List<WallTile> tiles,
        List<double[]> enemySpawns,
        List<EnemyType> enemyWave
) {
}

package com.emredalaman.tankgame.level;

import com.emredalaman.tankgame.core.GameConfig;
import com.emredalaman.tankgame.entity.EnemyType;
import com.emredalaman.tankgame.entity.TileType;
import com.emredalaman.tankgame.entity.WallTile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class LevelFactory {

    private static final String[] MAP_CROSSROADS = {
            "........................",
            "..BB..BB...GG...BB..BB..",
            "..BB..BB..BBBB..BB..BB..",
            "......SS..BBBB..SS......",
            ".BBB................BBB.",
            ".BBB..BBBB.SS.BBBB..BBB.",
            "......BBBB.SS.BBBB......",
            "..GG.......WW.......GG..",
            "..GG..SS..WWWW..SS..GG..",
            "..........WWWW..........",
            ".BBB..BBBB....BBBB..BBB.",
            ".BBB..BBBB.BB.BBBB..BBB.",
            "......SS...BB...SS......",
            "..BB..BB........BB..BB..",
            "..BB.......GG.......BB..",
            "........................"
    };

    private static final String[] MAP_IRON_RIVER = {
            "........................",
            "..BB..GG........GG..BB..",
            "..BB..BBBB.SS.BBBB..BB..",
            "......BBBB....BBBB......",
            "..SS................SS..",
            "......BBB..GG..BBB......",
            ".WWWW.BBB.BBBB.BBB.WWWW.",
            "..........BBBB..........",
            "....WWWW........WWWW....",
            "..GG....BB.SS.BB....GG..",
            "..GG..BBBB.SS.BBBB..GG..",
            "......BBBB....BBBB......",
            "..BB................BB..",
            "..BB..SS..BBBB..SS..BB..",
            "..........GGGG..........",
            "........................"
    };

    private static final String[] MAP_URBAN_MAZE = {
            "........................",
            ".BBB..BB..GGGG..BB..BBB.",
            ".B....BB..BBBB..BB....B.",
            ".B..SS....BBBB....SS..B.",
            "......BBB......BBB......",
            "..BB..BBB..SS..BBB..BB..",
            "..BB.......SS.......BB..",
            "....GG..WW....WW..GG....",
            "....GG..WW.BB.WW..GG....",
            "..SS.......BB.......SS..",
            "..BB..BBBB....BBBB..BB..",
            "..BB..B..B.GG.B..B..BB..",
            "......B..B.GG.B..B......",
            ".BBB..SS........SS..BBB.",
            ".BBB................BBB.",
            "........................"
    };

    private static final String[][] MAPS = {
            MAP_CROSSROADS,
            MAP_IRON_RIVER,
            MAP_URBAN_MAZE
    };

    private static final String[] MAP_NAMES = {
            "Crossroads",
            "Iron River",
            "Urban Maze"
    };

    private LevelFactory() {
    }

    public static LevelData buildWave(int waveNumber, Random random) {
        int index = Math.floorMod(waveNumber - 1, MAPS.length);
        String[] layout = MAPS[index];
        String mapName = MAP_NAMES[index];

        List<WallTile> tiles = new ArrayList<>();
        addPerimeterWalls(tiles);
        parseInteriorGrid(layout, tiles);

        List<double[]> spawns = List.of(
                macroToPixel(1, 0),
                macroToPixel(6, 0),
                macroToPixel(11, 0),
                macroToPixel(17, 0),
                macroToPixel(22, 0)
        );

        List<EnemyType> waveQueue = buildEnemyQueue(waveNumber, random);
        return new LevelData(waveNumber, mapName, tiles, spawns, waveQueue);
    }

    private static void addPerimeterWalls(List<WallTile> tiles) {
        int tile = GameConfig.TILE_SIZE;
        for (int x = 0; x < GameConfig.WINDOW_WIDTH; x += tile) {
            tiles.add(new WallTile(x, GameConfig.ARENA_TOP, TileType.STEEL));
            tiles.add(new WallTile(x, GameConfig.ARENA_BOTTOM - tile, TileType.STEEL));
        }
        for (int y = GameConfig.ARENA_TOP + tile; y < GameConfig.ARENA_BOTTOM - tile; y += tile) {
            tiles.add(new WallTile(0, y, TileType.STEEL));
            tiles.add(new WallTile(GameConfig.WINDOW_WIDTH - tile, y, TileType.STEEL));
        }
    }

    private static void parseInteriorGrid(String[] rows, List<WallTile> tiles) {
        int tile = GameConfig.TILE_SIZE;
        for (int r = 0; r < Math.min(rows.length, GameConfig.MACRO_ROWS); r++) {
            String line = rows[r];
            for (int c = 0; c < Math.min(line.length(), GameConfig.MACRO_COLS); c++) {
                TileType type = charToTile(line.charAt(c));
                if (type == null) {
                    continue;
                }
                double baseX = GameConfig.PLAYFIELD_LEFT + c * GameConfig.TANK_SIZE;
                double baseY = GameConfig.PLAYFIELD_TOP + r * GameConfig.TANK_SIZE;
                tiles.add(new WallTile(baseX, baseY, type));
                tiles.add(new WallTile(baseX + tile, baseY, type));
                tiles.add(new WallTile(baseX, baseY + tile, type));
                tiles.add(new WallTile(baseX + tile, baseY + tile, type));
            }
        }
    }

    private static TileType charToTile(char ch) {
        return switch (ch) {
            case 'B' -> TileType.BRICK;
            case 'S' -> TileType.STEEL;
            case 'W' -> TileType.WATER;
            case 'G' -> TileType.BUSH;
            default -> null;
        };
    }

    private static double[] macroToPixel(int col, int row) {
        return new double[]{
                GameConfig.PLAYFIELD_LEFT + col * GameConfig.TANK_SIZE,
                GameConfig.PLAYFIELD_TOP + row * GameConfig.TANK_SIZE
        };
    }

    private static List<EnemyType> buildEnemyQueue(int wave, Random random) {
        int total = Math.min(24, 8 + wave * 2);
        List<EnemyType> list = new ArrayList<>(total);

        for (int i = 0; i < total; i++) {
            double roll = random.nextDouble();
            if (wave == 1) {
                list.add(roll < 0.45 ? EnemyType.SCOUT : (roll < 0.90 ? EnemyType.SOLDIER : EnemyType.SNIPER));
            } else if (wave == 2) {
                if (roll < 0.30) {
                    list.add(EnemyType.SCOUT);
                } else if (roll < 0.65) {
                    list.add(EnemyType.SOLDIER);
                } else if (roll < 0.88) {
                    list.add(EnemyType.SNIPER);
                } else {
                    list.add(EnemyType.HEAVY);
                }
            } else {
                if (roll < 0.22) {
                    list.add(EnemyType.SCOUT);
                } else if (roll < 0.48) {
                    list.add(EnemyType.SOLDIER);
                } else if (roll < 0.76) {
                    list.add(EnemyType.SNIPER);
                } else {
                    list.add(EnemyType.HEAVY);
                }
            }
        }
        Collections.shuffle(list, random);
        return list;
    }
}

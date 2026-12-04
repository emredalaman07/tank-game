package com.emredalaman.tankgame;

import com.emredalaman.tankgame.ai.AIDecision;
import com.emredalaman.tankgame.ai.HunterAIStrategy;
import com.emredalaman.tankgame.core.Bounds;
import com.emredalaman.tankgame.core.Direction;
import com.emredalaman.tankgame.core.GameWorld;
import com.emredalaman.tankgame.core.HighScoreStore;
import com.emredalaman.tankgame.entity.Bullet;
import com.emredalaman.tankgame.entity.EnemyTank;
import com.emredalaman.tankgame.entity.EnemyType;
import com.emredalaman.tankgame.entity.PlayerTank;
import com.emredalaman.tankgame.entity.PowerUp;
import com.emredalaman.tankgame.entity.PowerUpType;
import com.emredalaman.tankgame.entity.TileType;
import com.emredalaman.tankgame.entity.WallTile;
import com.emredalaman.tankgame.level.EnemyFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameWorldTest {

    @TempDir
    Path tempDir;

    private GameWorld createEmptyWorld() {
        HighScoreStore store = new HighScoreStore(tempDir.resolve("highscore.txt"));
        GameWorld world = new GameWorld(store, new Random(42));
        world.clearArena();
        world.getPlayer().setPosition(368, 400);
        // Clear initial spawn protection for deterministic combat checks
        world.getPlayer().tickTimers(5.0);
        return world;
    }

    @Test
    void brickWallBreaksAfterTwoHitsWhileSteelStaysIntact() {
        GameWorld world = createEmptyWorld();
        WallTile brick = new WallTile(376, 300, TileType.BRICK);
        WallTile steel = new WallTile(500, 300, TileType.STEEL);
        world.addTile(brick);
        world.addTile(steel);

        world.addBullet(new Bullet(378, 304, Direction.UP, Bullet.Owner.PLAYER, 300, 1));
        world.update(0.016, null, false);
        assertTrue(brick.isActive());
        assertTrue(brick.isDamaged());

        world.addBullet(new Bullet(378, 304, Direction.UP, Bullet.Owner.PLAYER, 300, 1));
        world.update(0.016, null, false);
        assertFalse(brick.isActive());

        world.addBullet(new Bullet(502, 304, Direction.UP, Bullet.Owner.PLAYER, 300, 1));
        world.update(0.016, null, false);
        assertTrue(steel.isActive());
    }

    @Test
    void waterBlocksTankMovementButAllowsBulletsThrough() {
        GameWorld world = createEmptyWorld();
        PlayerTank player = world.getPlayer();
        player.setPosition(200, 300);

        WallTile water = new WallTile(200, 284, TileType.WATER);
        world.addTile(water);

        double startY = player.getY();
        world.update(0.05, Direction.UP, false);
        assertEquals(startY, player.getY(), 0.001);

        Bullet shot = new Bullet(204, 290, Direction.UP, Bullet.Owner.PLAYER, 300, 1);
        world.addBullet(shot);
        world.update(0.05, null, false);
        assertTrue(shot.isActive());
        assertTrue(shot.getY() < 284);
    }

    @Test
    void opposingBulletsCancelEachOtherOnCollision() {
        GameWorld world = createEmptyWorld();
        Bullet playerBullet = new Bullet(300, 300, Direction.RIGHT, Bullet.Owner.PLAYER, 200, 1);
        Bullet enemyBullet = new Bullet(306, 300, Direction.LEFT, Bullet.Owner.ENEMY, 200, 1);
        world.addBullet(playerBullet);
        world.addBullet(enemyBullet);

        world.update(0.02, null, false);

        assertTrue(world.getBullets().isEmpty());
        assertFalse(world.getExplosions().isEmpty());
    }

    @Test
    void heavyEnemyRequiresThreeHitsAndAwardsScore() {
        GameWorld world = createEmptyWorld();
        EnemyTank heavy = EnemyFactory.create(EnemyType.HEAVY, 300, 200, new Random(1));
        world.addEnemy(heavy);

        world.addBullet(new Bullet(310, 210, Direction.UP, Bullet.Owner.PLAYER, 0, 1));
        world.update(0.01, null, false);
        assertEquals(2, heavy.getHp());

        world.addBullet(new Bullet(310, 210, Direction.UP, Bullet.Owner.PLAYER, 0, 1));
        world.update(0.01, null, false);
        assertEquals(1, heavy.getHp());

        world.addBullet(new Bullet(310, 210, Direction.UP, Bullet.Owner.PLAYER, 0, 1));
        world.update(0.01, null, false);
        assertTrue(heavy.isDestroyed());
        assertEquals(EnemyType.HEAVY.scoreValue(), world.getScore());
        assertTrue(world.isWaveCleared());
    }

    @Test
    void shieldPowerUpAbsorbsEnemyBulletAndBombClearsEnemies() {
        GameWorld world = createEmptyWorld();
        PlayerTank player = world.getPlayer();
        int initialLives = player.getLives();

        world.addPowerUp(new PowerUp(player.getX(), player.getY(), PowerUpType.SHIELD));
        world.update(0.016, null, false);
        assertTrue(player.hasShield());

        world.addBullet(new Bullet(player.getCenterX() - 4, player.getCenterY() - 4, Direction.DOWN, Bullet.Owner.ENEMY, 0, 1));
        world.update(0.016, null, false);
        assertEquals(initialLives, player.getLives());

        EnemyTank enemy1 = EnemyFactory.create(EnemyType.SCOUT, 120, 140, new Random(2));
        EnemyTank enemy2 = EnemyFactory.create(EnemyType.HEAVY, 520, 140, new Random(3));
        world.addEnemy(enemy1);
        world.addEnemy(enemy2);

        world.addPowerUp(new PowerUp(player.getX(), player.getY(), PowerUpType.BOMB));
        world.update(0.016, null, false);
        assertTrue(world.getEnemies().isEmpty());
    }

    @Test
    void losingAllLivesTriggersGameOverAndPersistsHighScore() {
        Path scoreFile = tempDir.resolve("saved-score.txt");
        HighScoreStore store = new HighScoreStore(scoreFile);
        GameWorld world = new GameWorld(store, new Random(7));
        world.clearArena();
        world.addBonusScore(750);

        PlayerTank player = world.getPlayer();
        player.setPosition(300, 450);

        for (int i = 0; i < 3; i++) {
            player.tickTimers(5.0);
            world.addBullet(new Bullet(player.getCenterX() - 4, player.getCenterY() - 4, Direction.DOWN, Bullet.Owner.ENEMY, 0, 1));
            world.update(0.016, null, false);
        }

        assertTrue(world.isGameOver());
        assertEquals(0, player.getLives());

        HighScoreStore reloaded = new HighScoreStore(scoreFile);
        assertEquals(750, reloaded.getHighScore());
    }

    @Test
    void hunterAiAimsDirectlyAtAlignedPlayer() {
        HunterAIStrategy hunter = new HunterAIStrategy(new Random(9));
        PlayerTank player = new PlayerTank(420, 200);
        EnemyTank sniper = new EnemyTank(180, 200, EnemyType.SNIPER, Direction.DOWN, hunter);
        sniper.tickTimers(2.0);

        AIDecision decision = sniper.think(player, 0.016);
        assertEquals(Direction.RIGHT, decision.moveDirection());
        assertTrue(decision.shouldFire());
    }

    @Test
    void waveProgressionRotatesMapsAndSpawnsEnemies() {
        HighScoreStore store = new HighScoreStore(tempDir.resolve("waves.txt"));
        GameWorld world = new GameWorld(store, new Random(11));

        assertEquals(1, world.getWaveNumber());
        assertEquals("Crossroads", world.getCurrentMapName());
        assertTrue(world.getRemainingEnemiesCount() >= 10);

        world.advanceToNextWave();
        assertEquals(2, world.getWaveNumber());
        assertEquals("Iron River", world.getCurrentMapName());

        world.advanceToNextWave();
        assertEquals(3, world.getWaveNumber());
        assertEquals("Urban Maze", world.getCurrentMapName());

        Bounds boxA = new Bounds(10, 10, 32, 32);
        Bounds boxB = new Bounds(30, 30, 32, 32);
        assertTrue(boxA.intersects(boxB));
    }

    @Test
    void cornerSlidingNudgesPlayerAroundClippedTileEdge() {
        GameWorld world = createEmptyWorld();
        PlayerTank player = world.getPlayer();
        // Collision box top is at y=202, overlapping brick bottom (y=208) by 6px
        player.setPosition(200, 200);
        world.addTile(new WallTile(232, 192, TileType.BRICK));

        double beforeY = player.getY();
        world.update(0.04, Direction.RIGHT, false);
        assertTrue(player.getY() > beforeY);
    }

    @Test
    void rapidFireOverdriveAndExtraLifePowerUpsModifyPlayerStats() {
        PlayerTank player = new PlayerTank(100, 100);
        double normalSpeed = player.getEffectiveSpeed();
        double normalCooldown = player.getEffectiveFireCooldown();
        int startLives = player.getLives();

        player.applyPowerUp(PowerUpType.OVERDRIVE);
        player.applyPowerUp(PowerUpType.RAPID_FIRE);
        player.applyPowerUp(PowerUpType.EXTRA_LIFE);

        assertTrue(player.getEffectiveSpeed() > normalSpeed);
        assertTrue(player.getEffectiveFireCooldown() < normalCooldown);
        assertEquals(startLives + 1, player.getLives());
    }
}

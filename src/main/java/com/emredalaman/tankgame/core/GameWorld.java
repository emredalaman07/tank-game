package com.emredalaman.tankgame.core;

import com.emredalaman.tankgame.ai.AIDecision;
import com.emredalaman.tankgame.entity.Bullet;
import com.emredalaman.tankgame.entity.EnemyTank;
import com.emredalaman.tankgame.entity.EnemyType;
import com.emredalaman.tankgame.entity.Explosion;
import com.emredalaman.tankgame.entity.PlayerTank;
import com.emredalaman.tankgame.entity.PowerUp;
import com.emredalaman.tankgame.entity.PowerUpType;
import com.emredalaman.tankgame.entity.Spark;
import com.emredalaman.tankgame.entity.Tank;
import com.emredalaman.tankgame.entity.WallTile;
import com.emredalaman.tankgame.level.EnemyFactory;
import com.emredalaman.tankgame.level.LevelData;
import com.emredalaman.tankgame.level.LevelFactory;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GameWorld {

    private final Random random;
    private final HighScoreStore highScoreStore;

    private PlayerTank player;
    private final List<WallTile> tiles = new ArrayList<>();
    private final List<EnemyTank> enemies = new ArrayList<>();
    private final Deque<EnemyType> spawnQueue = new ArrayDeque<>();
    private List<double[]> enemySpawns = List.of();
    private final List<Bullet> bullets = new ArrayList<>();
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();
    private final List<Spark> sparks = new ArrayList<>();
    private final List<GameEvent> events = new ArrayList<>();

    private int waveNumber = 1;
    private String currentMapName = "";
    private int score = 0;
    private int totalEnemiesInWave = 0;
    private double spawnCooldown = 0.4;
    private double screenShake = 0.0;
    private boolean waveCleared = false;
    private boolean gameOver = false;

    public GameWorld(HighScoreStore highScoreStore) {
        this(highScoreStore, new Random());
    }

    public GameWorld(HighScoreStore highScoreStore, Random random) {
        this.highScoreStore = highScoreStore;
        this.random = random;
        startNewRun();
    }

    public void startNewRun() {
        score = 0;
        waveNumber = 1;
        gameOver = false;
        player = new PlayerTank(GameConfig.PLAYER_START_X, GameConfig.PLAYER_START_Y);
        loadWave(1);
    }

    public void advanceToNextWave() {
        waveNumber++;
        loadWave(waveNumber);
    }

    public void loadWave(int targetWave) {
        this.waveNumber = targetWave;
        this.waveCleared = false;
        this.spawnCooldown = 0.35;

        tiles.clear();
        enemies.clear();
        spawnQueue.clear();
        bullets.clear();
        powerUps.clear();
        explosions.clear();
        sparks.clear();

        LevelData data = LevelFactory.buildWave(targetWave, random);
        currentMapName = data.mapName();
        tiles.addAll(data.tiles());
        enemySpawns = data.enemySpawns();
        spawnQueue.addAll(data.enemyWave());
        totalEnemiesInWave = data.enemyWave().size();

        player.respawn(GameConfig.PLAYER_START_X, GameConfig.PLAYER_START_Y);
        spawnInitialEnemies(Math.min(4, GameConfig.MAX_ACTIVE_ENEMIES));
    }

    public void update(double dt, Direction moveInput, boolean fireRequested) {
        if (gameOver || waveCleared) {
            updateVisuals(dt);
            return;
        }

        if (screenShake > 0) {
            screenShake = Math.max(0, screenShake - dt * 22.0);
        }

        updatePlayer(dt, moveInput, fireRequested);
        updateSpawning(dt);
        updateEnemies(dt);
        updateBullets(dt);
        updatePowerUps(dt);
        updateVisuals(dt);

        if (!gameOver && totalEnemiesInWave > 0 && enemies.isEmpty() && spawnQueue.isEmpty()) {
            waveCleared = true;
            events.add(GameEvent.WAVE_CLEARED);
        }
    }

    private void updatePlayer(double dt, Direction moveInput, boolean fireRequested) {
        player.tickTimers(dt);
        if (!player.isActive()) {
            return;
        }

        if (moveInput != null) {
            player.setDirection(moveInput);
            double step = player.getEffectiveSpeed() * dt;
            if (tryMoveTank(player, moveInput, step, true)) {
                player.advanceTracks(dt);
            }
        }

        if (fireRequested && player.canFire()) {
            Bullet shot = player.fire(Bullet.Owner.PLAYER);
            if (shot != null) {
                bullets.add(shot);
                events.add(GameEvent.PLAYER_SHOT);
            }
        }
    }

    private void updateSpawning(double dt) {
        if (spawnQueue.isEmpty() || enemies.size() >= GameConfig.MAX_ACTIVE_ENEMIES) {
            return;
        }
        spawnCooldown -= dt;
        if (spawnCooldown > 0) {
            return;
        }
        if (trySpawnOneEnemy()) {
            spawnCooldown = Math.max(0.9, 2.1 - waveNumber * 0.12);
        } else {
            spawnCooldown = 0.35;
        }
    }

    private void spawnInitialEnemies(int count) {
        for (int i = 0; i < count && !spawnQueue.isEmpty(); i++) {
            if (!trySpawnOneEnemy()) {
                break;
            }
        }
    }

    private boolean trySpawnOneEnemy() {
        if (spawnQueue.isEmpty() || enemySpawns.isEmpty()) {
            return false;
        }
        int startIdx = random.nextInt(enemySpawns.size());
        for (int offset = 0; offset < enemySpawns.size(); offset++) {
            double[] pos = enemySpawns.get((startIdx + offset) % enemySpawns.size());
            Bounds candidate = new Bounds(pos[0], pos[1], GameConfig.TANK_SIZE, GameConfig.TANK_SIZE).inset(1.0);
            if (!isTankAreaBlocked(candidate, null)) {
                EnemyType nextType = spawnQueue.pollFirst();
                enemies.add(EnemyFactory.create(nextType, pos[0], pos[1], random));
                emitSparks(pos[0] + 16, pos[1] + 16, 6, 0xFF90CAF9);
                return true;
            }
        }
        return false;
    }

    private void updateEnemies(double dt) {
        for (EnemyTank enemy : enemies) {
            enemy.tickTimers(dt);
            AIDecision decision = enemy.think(player, dt);
            if (decision.moveDirection() != null) {
                enemy.setDirection(decision.moveDirection());
                double step = enemy.getEffectiveSpeed() * dt;
                boolean moved = tryMoveTank(enemy, decision.moveDirection(), step, false);
                enemy.setBlockedLastStep(!moved);
                if (moved) {
                    enemy.advanceTracks(dt);
                }
            }

            if (player.isActive() && enemy.getCollisionBox().intersects(player.getCollisionBox())) {
                handlePlayerHit();
                if (gameOver) {
                    return;
                }
            }

            if (decision.shouldFire() && enemy.canFire()) {
                Bullet shot = enemy.fire(Bullet.Owner.ENEMY);
                if (shot != null) {
                    bullets.add(shot);
                    events.add(GameEvent.ENEMY_SHOT);
                }
            }
        }
    }

    private boolean tryMoveTank(Tank tank, Direction dir, double distance, boolean allowCornerSlide) {
        double nextX = tank.getX() + dir.dx() * distance;
        double nextY = tank.getY() + dir.dy() * distance;

        if (!isTankAreaBlocked(tank.getCollisionBoxAt(nextX, nextY), tank)) {
            tank.setPosition(nextX, nextY);
            return true;
        }

        if (!allowCornerSlide) {
            return false;
        }

        double maxSlideOffset = 12.0;
        double nudgeStep = Math.min(distance, 3.0);
        if (dir == Direction.LEFT || dir == Direction.RIGHT) {
            for (double off = 2.0; off <= maxSlideOffset; off += 2.0) {
                for (int sign : new int[]{-1, 1}) {
                    Bounds probe = tank.getCollisionBoxAt(nextX, tank.getY() + sign * off);
                    if (!isTankAreaBlocked(probe, tank)) {
                        double slidY = tank.getY() + sign * nudgeStep;
                        if (!isTankAreaBlocked(tank.getCollisionBoxAt(tank.getX(), slidY), tank)) {
                            tank.setPosition(tank.getX(), slidY);
                            return true;
                        }
                    }
                }
            }
        } else {
            for (double off = 2.0; off <= maxSlideOffset; off += 2.0) {
                for (int sign : new int[]{-1, 1}) {
                    Bounds probe = tank.getCollisionBoxAt(tank.getX() + sign * off, nextY);
                    if (!isTankAreaBlocked(probe, tank)) {
                        double slidX = tank.getX() + sign * nudgeStep;
                        if (!isTankAreaBlocked(tank.getCollisionBoxAt(slidX, tank.getY()), tank)) {
                            tank.setPosition(slidX, tank.getY());
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    private boolean isTankAreaBlocked(Bounds box, Tank mover) {
        if (box.x() < 0 || box.x() + box.width() > GameConfig.WINDOW_WIDTH
                || box.y() < GameConfig.ARENA_TOP || box.y() + box.height() > GameConfig.ARENA_BOTTOM) {
            return true;
        }

        for (WallTile tile : tiles) {
            if (tile.isActive() && tile.getType().blocksTank() && box.intersects(tile.getBounds())) {
                return true;
            }
        }

        for (EnemyTank enemy : enemies) {
            if (enemy != mover && enemy.isActive() && box.intersects(enemy.getCollisionBox())) {
                return true;
            }
        }

        if (mover != player && player != null && player.isActive() && !player.isProtected()) {
            // Allow contact check in updateEnemies, but avoid enemies driving straight across respawned player.
            if (box.intersects(player.getCollisionBox().inset(4.0))) {
                return true;
            }
        }
        return false;
    }

    private void updateBullets(double dt) {
        for (Bullet bullet : bullets) {
            bullet.update(dt);
        }

        // Opposing bullets cancel out in mid-air
        for (int i = 0; i < bullets.size(); i++) {
            Bullet a = bullets.get(i);
            if (!a.isActive()) {
                continue;
            }
            for (int j = i + 1; j < bullets.size(); j++) {
                Bullet b = bullets.get(j);
                if (!b.isActive() || a.getOwner() == b.getOwner()) {
                    continue;
                }
                if (a.intersects(b)) {
                    a.deactivate();
                    b.deactivate();
                    explosions.add(new Explosion(a.getCenterX(), a.getCenterY(), false));
                    emitSparks(a.getCenterX(), a.getCenterY(), 7, 0xFFFFD54F);
                    break;
                }
            }
        }

        for (Bullet bullet : bullets) {
            if (!bullet.isActive()) {
                continue;
            }
            checkBulletVsTiles(bullet);
            if (!bullet.isActive()) {
                continue;
            }
            if (bullet.getOwner() == Bullet.Owner.PLAYER) {
                checkPlayerBulletVsEnemies(bullet);
            } else {
                checkEnemyBulletVsPlayer(bullet);
            }
        }

        bullets.removeIf(b -> !b.isActive());
        tiles.removeIf(t -> !t.isActive());
        enemies.removeIf(e -> !e.isActive());
    }

    private void checkBulletVsTiles(Bullet bullet) {
        boolean hitAny = false;
        boolean brokeAny = false;
        for (WallTile tile : tiles) {
            if (!tile.isActive() || !tile.getType().blocksBullet()) {
                continue;
            }
            if (bullet.intersects(tile)) {
                hitAny = true;
                if (tile.takeDamage(bullet.getDamage())) {
                    brokeAny = true;
                    emitSparks(tile.getCenterX(), tile.getCenterY(), 6, 0xFFD97742);
                } else {
                    emitSparks(bullet.getCenterX(), bullet.getCenterY(), 4, 0xFFB0BEC5);
                }
            }
        }
        if (hitAny) {
            bullet.deactivate();
            explosions.add(new Explosion(bullet.getCenterX(), bullet.getCenterY(), false));
            events.add(brokeAny ? GameEvent.WALL_BROKEN : GameEvent.WALL_HIT);
        }
    }

    private void checkPlayerBulletVsEnemies(Bullet bullet) {
        for (EnemyTank enemy : enemies) {
            if (!enemy.isActive() || !bullet.intersects(enemy)) {
                continue;
            }
            bullet.deactivate();
            boolean destroyed = enemy.takeDamage(bullet.getDamage());
            if (destroyed) {
                onEnemyDestroyed(enemy);
            } else {
                explosions.add(new Explosion(bullet.getCenterX(), bullet.getCenterY(), false));
                emitSparks(bullet.getCenterX(), bullet.getCenterY(), 6, 0xFFFFAB40);
                events.add(GameEvent.ENEMY_DAMAGED);
            }
            return;
        }
    }

    private void onEnemyDestroyed(EnemyTank enemy) {
        explosions.add(new Explosion(enemy.getCenterX(), enemy.getCenterY(), true));
        emitSparks(enemy.getCenterX(), enemy.getCenterY(), 14, 0xFFFF7043);
        screenShake = Math.max(screenShake, 5.5);
        addScore(enemy.getScoreValue());
        events.add(GameEvent.ENEMY_DESTROYED);

        if (random.nextDouble() < GameConfig.POWERUP_DROP_CHANCE) {
            PowerUpType[] types = PowerUpType.values();
            PowerUpType dropped = types[random.nextInt(types.length)];
            powerUps.add(new PowerUp(enemy.getCenterX() - 11.0, enemy.getCenterY() - 11.0, dropped));
        }
    }

    private void checkEnemyBulletVsPlayer(Bullet bullet) {
        if (!player.isActive() || !bullet.intersects(player)) {
            return;
        }
        bullet.deactivate();
        if (player.isProtected()) {
            explosions.add(new Explosion(bullet.getCenterX(), bullet.getCenterY(), false));
            emitSparks(bullet.getCenterX(), bullet.getCenterY(), 6, 0xFF4FC3F7);
            return;
        }
        handlePlayerHit();
    }

    private void handlePlayerHit() {
        double cx = player.getCenterX();
        double cy = player.getCenterY();
        boolean damaged = player.takeDamage(1);
        if (!damaged) {
            return;
        }

        explosions.add(new Explosion(cx, cy, true));
        emitSparks(cx, cy, 16, 0xFFFFCA28);
        screenShake = 8.5;
        events.add(GameEvent.PLAYER_HIT);

        if (player.getLives() <= 0) {
            gameOver = true;
            highScoreStore.recordScore(score);
            events.add(GameEvent.GAME_OVER);
        } else {
            player.respawn(GameConfig.PLAYER_START_X, GameConfig.PLAYER_START_Y);
        }
    }

    private void updatePowerUps(double dt) {
        Iterator<PowerUp> it = powerUps.iterator();
        while (it.hasNext()) {
            PowerUp item = it.next();
            item.update(dt);
            if (!item.isActive()) {
                it.remove();
                continue;
            }
            if (player.isActive() && player.intersects(item)) {
                collectPowerUp(item);
                it.remove();
            }
        }
    }

    private void collectPowerUp(PowerUp item) {
        PowerUpType type = item.getType();
        player.applyPowerUp(type);
        addScore(50);
        emitSparks(item.getCenterX(), item.getCenterY(), 10, 0xFF69F0AE);

        if (type == PowerUpType.BOMB) {
            detonateArenaBomb();
        } else {
            events.add(GameEvent.POWERUP_COLLECTED);
        }
    }

    private void detonateArenaBomb() {
        screenShake = 10.0;
        events.add(GameEvent.BOMB_BLAST);
        for (EnemyTank enemy : enemies) {
            if (!enemy.isActive()) {
                continue;
            }
            if (enemy.takeDamage(3)) {
                explosions.add(new Explosion(enemy.getCenterX(), enemy.getCenterY(), true));
                emitSparks(enemy.getCenterX(), enemy.getCenterY(), 12, 0xFFFF5252);
                addScore(enemy.getScoreValue());
            }
        }
        enemies.removeIf(e -> !e.isActive());
    }

    private void updateVisuals(double dt) {
        for (Explosion exp : explosions) {
            exp.update(dt);
        }
        explosions.removeIf(e -> !e.isActive());

        for (Spark spark : sparks) {
            spark.update(dt);
        }
        sparks.removeIf(s -> !s.isAlive());
    }

    private void emitSparks(double cx, double cy, int count, int argb) {
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double speed = 45.0 + random.nextDouble() * 135.0;
            double duration = 0.18 + random.nextDouble() * 0.22;
            sparks.add(new Spark(cx, cy, Math.cos(angle) * speed, Math.sin(angle) * speed, duration, argb));
        }
    }

    public void addBonusScore(int points) {
        addScore(points);
    }

    private void addScore(int points) {
        score += points;
        highScoreStore.recordScore(score);
    }

    public List<GameEvent> drainEvents() {
        if (events.isEmpty()) {
            return List.of();
        }
        List<GameEvent> copy = new ArrayList<>(events);
        events.clear();
        return copy;
    }

    public void addTile(WallTile tile) {
        tiles.add(tile);
    }

    public void clearArena() {
        tiles.clear();
        enemies.clear();
        spawnQueue.clear();
        bullets.clear();
        powerUps.clear();
        explosions.clear();
        sparks.clear();
        events.clear();
        totalEnemiesInWave = 0;
        waveCleared = false;
        gameOver = false;
    }

    public void addEnemy(EnemyTank enemy) {
        enemies.add(enemy);
        totalEnemiesInWave++;
    }

    public void addPowerUp(PowerUp powerUp) {
        powerUps.add(powerUp);
    }

    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }

    public PlayerTank getPlayer() {
        return player;
    }

    public List<WallTile> getTiles() {
        return tiles;
    }

    public List<EnemyTank> getEnemies() {
        return enemies;
    }

    public int getRemainingEnemiesCount() {
        return enemies.size() + spawnQueue.size();
    }

    public List<Bullet> getBullets() {
        return bullets;
    }

    public List<PowerUp> getPowerUps() {
        return powerUps;
    }

    public List<Explosion> getExplosions() {
        return explosions;
    }

    public List<Spark> getSparks() {
        return sparks;
    }

    public int getWaveNumber() {
        return waveNumber;
    }

    public String getCurrentMapName() {
        return currentMapName;
    }

    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScoreStore.getHighScore();
    }

    public double getScreenShake() {
        return screenShake;
    }

    public boolean isWaveCleared() {
        return waveCleared;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}

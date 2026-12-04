package com.emredalaman.tankgame.view;

import com.emredalaman.tankgame.core.GameConfig;
import com.emredalaman.tankgame.core.GameWorld;
import com.emredalaman.tankgame.entity.Bullet;
import com.emredalaman.tankgame.entity.EnemyTank;
import com.emredalaman.tankgame.entity.Explosion;
import com.emredalaman.tankgame.entity.PlayerTank;
import com.emredalaman.tankgame.entity.PowerUp;
import com.emredalaman.tankgame.entity.PowerUpType;
import com.emredalaman.tankgame.entity.Spark;
import com.emredalaman.tankgame.entity.TileType;
import com.emredalaman.tankgame.entity.WallTile;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

public class GameRenderer {

    private final SpriteSet sprites;
    private final Font hudFont = Font.font("Consolas", FontWeight.BOLD, 15);
    private final Font smallFont = Font.font("Consolas", FontWeight.BOLD, 11);
    private final Font titleFont = Font.font("Consolas", FontWeight.BOLD, 34);
    private final Font subtitleFont = Font.font("Consolas", FontWeight.BOLD, 18);
    private final Font bodyFont = Font.font("Consolas", FontWeight.NORMAL, 14);

    public GameRenderer(SpriteSet sprites) {
        this.sprites = sprites;
    }

    public void renderWorld(GraphicsContext gc, GameWorld world, boolean soundMuted, double animClockSec) {
        gc.setFill(Color.web("#0E1218"));
        gc.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);

        gc.save();
        double shake = world.getScreenShake();
        if (shake > 0.2) {
            double ox = (Math.random() * 2.0 - 1.0) * shake;
            double oy = (Math.random() * 2.0 - 1.0) * shake;
            gc.translate(ox, oy);
        }

        drawArenaFloor(gc);
        drawGroundTiles(gc, world, animClockSec);
        drawPowerUps(gc, world);
        drawPlayer(gc, world.getPlayer(), animClockSec);
        drawEnemies(gc, world);
        drawBullets(gc, world);
        drawCanopyTiles(gc, world);
        drawExplosionsAndSparks(gc, world);

        gc.restore();

        drawHud(gc, world, soundMuted);
    }

    private void drawArenaFloor(GraphicsContext gc) {
        gc.setStroke(Color.web("#161D27"));
        gc.setLineWidth(1.0);
        for (int x = GameConfig.PLAYFIELD_LEFT; x < GameConfig.WINDOW_WIDTH - GameConfig.TILE_SIZE; x += 32) {
            gc.strokeLine(x, GameConfig.ARENA_TOP + GameConfig.TILE_SIZE, x, GameConfig.ARENA_BOTTOM - GameConfig.TILE_SIZE);
        }
        for (int y = GameConfig.PLAYFIELD_TOP; y < GameConfig.ARENA_BOTTOM - GameConfig.TILE_SIZE; y += 32) {
            gc.strokeLine(GameConfig.PLAYFIELD_LEFT, y, GameConfig.WINDOW_WIDTH - GameConfig.TILE_SIZE, y);
        }
    }

    private void drawGroundTiles(GraphicsContext gc, GameWorld world, double clock) {
        for (WallTile tile : world.getTiles()) {
            if (!tile.isActive()) {
                continue;
            }
            TileType type = tile.getType();
            double x = tile.getX();
            double y = tile.getY();

            if (type == TileType.BRICK) {
                gc.drawImage(sprites.getBrickImage(), x, y, GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
                if (tile.isDamaged()) {
                    gc.setFill(Color.rgb(12, 14, 18, 0.58));
                    gc.fillRect(x + 3, y + 2, 5, 5);
                    gc.fillRect(x + 9, y + 8, 5, 6);
                }
            } else if (type == TileType.STEEL) {
                gc.setFill(Color.web("#607D8B"));
                gc.fillRect(x, y, 16, 16);
                gc.setFill(Color.web("#B0BEC5"));
                gc.fillRect(x + 2, y + 2, 12, 12);
                gc.setFill(Color.web("#455A64"));
                gc.fillRect(x + 4, y + 4, 8, 8);
            } else if (type == TileType.WATER) {
                gc.setFill(Color.web("#0D47A1"));
                gc.fillRect(x, y, 16, 16);
                double waveShift = Math.sin(clock * 4.0 + (x + y) * 0.1) * 2.0;
                gc.setStroke(Color.web("#4FC3F7"));
                gc.setLineWidth(1.2);
                gc.strokeLine(x + 2, y + 5 + waveShift, x + 13, y + 5 + waveShift);
                gc.strokeLine(x + 3, y + 11 - waveShift, x + 14, y + 11 - waveShift);
            }
        }
    }

    private void drawCanopyTiles(GraphicsContext gc, GameWorld world) {
        for (WallTile tile : world.getTiles()) {
            if (!tile.isActive() || tile.getType() != TileType.BUSH) {
                continue;
            }
            double x = tile.getX();
            double y = tile.getY();
            gc.setFill(Color.rgb(46, 125, 50, 0.84));
            gc.fillRoundRect(x + 1, y + 1, 14, 14, 5, 5);
            gc.setFill(Color.rgb(102, 187, 106, 0.78));
            gc.fillOval(x + 3, y + 2, 5, 5);
            gc.fillOval(x + 8, y + 7, 5, 5);
        }
    }

    private void drawPowerUps(GraphicsContext gc, GameWorld world) {
        gc.setFont(smallFont);
        gc.setTextAlign(TextAlignment.CENTER);
        for (PowerUp item : world.getPowerUps()) {
            if (!item.isActive()) {
                continue;
            }
            if (item.getRemainingSec() < 2.5 && ((int) (item.getAgeSec() * 8) % 2 == 0)) {
                continue;
            }
            Color accent = powerUpColor(item.getType());
            double x = item.getX();
            double y = item.getY();

            gc.setFill(Color.rgb(18, 24, 34, 0.92));
            gc.fillRoundRect(x, y, item.getWidth(), item.getHeight(), 6, 6);
            gc.setStroke(accent);
            gc.setLineWidth(2.0);
            gc.strokeRoundRect(x, y, item.getWidth(), item.getHeight(), 6, 6);

            gc.setFill(accent);
            gc.fillText(item.getType().badge(), item.getCenterX(), item.getCenterY() + 4);
        }
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private Color powerUpColor(PowerUpType type) {
        return switch (type) {
            case SHIELD -> Color.web("#4FC3F7");
            case RAPID_FIRE -> Color.web("#FFD54F");
            case OVERDRIVE -> Color.web("#69F0AE");
            case EXTRA_LIFE -> Color.web("#FF80AB");
            case BOMB -> Color.web("#FF5252");
        };
    }

    private void drawPlayer(GraphicsContext gc, PlayerTank player, double clock) {
        if (player == null || !player.isActive()) {
            return;
        }
        if (player.isRespawnBlinking() && ((int) (clock * 12) % 2 == 0)) {
            return;
        }

        Image img = sprites.getPlayerFrame(player.getSpriteFrame());
        drawRotated(gc, img, player.getCenterX(), player.getCenterY(), player.getDirection().angleDegrees());

        if (player.hasShield()) {
            double pulse = 18.0 + Math.sin(clock * 8.0) * 1.8;
            gc.setStroke(Color.rgb(79, 195, 247, 0.85));
            gc.setLineWidth(2.2);
            gc.strokeOval(player.getCenterX() - pulse, player.getCenterY() - pulse, pulse * 2, pulse * 2);
        }
    }

    private void drawEnemies(GraphicsContext gc, GameWorld world) {
        for (EnemyTank enemy : world.getEnemies()) {
            if (!enemy.isActive()) {
                continue;
            }
            Image img = sprites.getEnemyFrame(enemy.getType(), enemy.getSpriteFrame(), enemy.isFlashing());
            drawRotated(gc, img, enemy.getCenterX(), enemy.getCenterY(), enemy.getDirection().angleDegrees());

            if (enemy.getMaxHp() > 1) {
                double barW = 26.0;
                double bx = enemy.getCenterX() - barW / 2.0;
                double by = enemy.getY() - 6.0;
                double ratio = (double) enemy.getHp() / enemy.getMaxHp();
                gc.setFill(Color.rgb(0, 0, 0, 0.75));
                gc.fillRect(bx, by, barW, 4);
                gc.setFill(ratio > 0.5 ? Color.web("#66BB6A") : Color.web("#EF5350"));
                gc.fillRect(bx, by, barW * ratio, 4);
            }
        }
    }

    private void drawBullets(GraphicsContext gc, GameWorld world) {
        Image img = sprites.getBulletImage();
        for (Bullet bullet : world.getBullets()) {
            if (!bullet.isActive()) {
                continue;
            }
            drawRotated(gc, img, bullet.getCenterX(), bullet.getCenterY(), bullet.getDirection().angleDegrees());
        }
    }

    private void drawExplosionsAndSparks(GraphicsContext gc, GameWorld world) {
        for (Explosion exp : world.getExplosions()) {
            if (!exp.isActive()) {
                continue;
            }
            gc.drawImage(sprites.getExplosionImage(exp.isLarge()), exp.getX(), exp.getY());
        }

        for (Spark spark : world.getSparks()) {
            int argb = spark.getArgbColor();
            int r = (argb >> 16) & 0xFF;
            int g = (argb >> 8) & 0xFF;
            int b = argb & 0xFF;
            gc.setFill(Color.rgb(r, g, b, spark.alpha()));
            gc.fillRect(spark.getX() - 1.5, spark.getY() - 1.5, 3.0, 3.0);
        }
    }

    private void drawRotated(GraphicsContext gc, Image image, double cx, double cy, double angleDegrees) {
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(angleDegrees);
        gc.drawImage(image, -image.getWidth() / 2.0, -image.getHeight() / 2.0);
        gc.restore();
    }

    private void drawHud(GraphicsContext gc, GameWorld world, boolean soundMuted) {
        gc.setFill(Color.web("#141B24"));
        gc.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.HUD_HEIGHT);
        gc.setStroke(Color.web("#2B394A"));
        gc.setLineWidth(2.0);
        gc.strokeLine(0, GameConfig.HUD_HEIGHT - 1, GameConfig.WINDOW_WIDTH, GameConfig.HUD_HEIGHT - 1);

        gc.setFont(hudFont);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFill(Color.web("#ECEFF1"));
        gc.fillText("SCORE: " + world.getScore(), 18, 25);
        gc.setFill(Color.web("#90A4AE"));
        gc.fillText("HIGH:  " + world.getHighScore(), 18, 48);

        gc.setFill(Color.web("#FFD54F"));
        gc.fillText("WAVE " + world.getWaveNumber() + " - " + world.getCurrentMapName().toUpperCase(), 215, 25);
        gc.setFill(Color.web("#B0BEC5"));
        gc.fillText("HOSTILES: " + world.getRemainingEnemiesCount(), 215, 48);

        PlayerTank player = world.getPlayer();
        int lives = player != null ? player.getLives() : 0;
        gc.setFill(Color.web("#FF8A80"));
        gc.fillText("LIVES: " + lives, 470, 25);

        gc.setFont(smallFont);
        gc.setFill(soundMuted ? Color.web("#EF5350") : Color.web("#81C784"));
        gc.fillText("[M] SFX: " + (soundMuted ? "OFF" : "ON"), 470, 47);

        if (player != null) {
            double badgeX = 605;
            if (player.getShieldTimer() > 0) {
                drawBuffPill(gc, badgeX, 12, "SHLD " + (int) Math.ceil(player.getShieldTimer()) + "s", Color.web("#4FC3F7"));
                badgeX += 64;
            }
            if (player.getRapidFireTimer() > 0) {
                drawBuffPill(gc, badgeX, 12, "RAPD " + (int) Math.ceil(player.getRapidFireTimer()) + "s", Color.web("#FFD54F"));
                badgeX += 64;
            }
            if (player.getOverdriveTimer() > 0) {
                drawBuffPill(gc, badgeX, 12, "SPD " + (int) Math.ceil(player.getOverdriveTimer()) + "s", Color.web("#69F0AE"));
            }
        }
    }

    private void drawBuffPill(GraphicsContext gc, double x, double y, String label, Color color) {
        gc.setFill(Color.rgb(15, 20, 28, 0.9));
        gc.fillRoundRect(x, y, 58, 22, 6, 6);
        gc.setStroke(color);
        gc.setLineWidth(1.4);
        gc.strokeRoundRect(x, y, 58, 22, 6, 6);
        gc.setFill(color);
        gc.setFont(smallFont);
        gc.fillText(label, x + 5, y + 15);
    }

    public void renderMenuOverlay(GraphicsContext gc, int highScore) {
        drawDimmer(gc, 0.74);
        drawCard(gc, 150, 120, 500, 380);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(titleFont);
        gc.setFill(Color.web("#FFD54F"));
        gc.fillText("TANK ARENA", 400, 178);

        gc.setFont(bodyFont);
        gc.setFill(Color.web("#B0BEC5"));
        gc.fillText("High Score: " + highScore, 400, 208);

        gc.setFill(Color.web("#ECEFF1"));
        gc.fillText("ENEMY CLASSES", 400, 248);
        gc.setFill(Color.web("#4DD0E1"));
        gc.fillText("Scout (Fast, 1 HP) ............ 100 pts", 400, 272);
        gc.setFill(Color.web("#E0E0E0"));
        gc.fillText("Soldier (Balanced, 1 HP) ...... 150 pts", 400, 294);
        gc.setFill(Color.web("#CE93D8"));
        gc.fillText("Sniper (High-Velocity, 2 HP) .. 250 pts", 400, 316);
        gc.setFill(Color.web("#FF8A65"));
        gc.fillText("Heavy (Armored Hunter, 3 HP) .. 400 pts", 400, 338);

        gc.setFill(Color.web("#90A4AE"));
        gc.fillText("Move: WASD / Arrows   Fire: SPACE / X", 400, 382);
        gc.fillText("Pause: P   Restart: R   Mute: M", 400, 404);

        gc.setFont(subtitleFont);
        gc.setFill(Color.web("#69F0AE"));
        gc.fillText("Press ENTER or SPACE to Start", 400, 458);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    public void renderPauseOverlay(GraphicsContext gc) {
        drawDimmer(gc, 0.60);
        drawCard(gc, 220, 225, 360, 165);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(titleFont);
        gc.setFill(Color.web("#FFD54F"));
        gc.fillText("PAUSED", 400, 278);

        gc.setFont(bodyFont);
        gc.setFill(Color.web("#ECEFF1"));
        gc.fillText("P - Resume    R - Restart Run", 400, 322);
        gc.fillText("M - Toggle Sound    ESC - Main Menu", 400, 348);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    public void renderWaveClearedOverlay(GraphicsContext gc, int clearedWave, int bonusPoints) {
        drawDimmer(gc, 0.55);
        drawCard(gc, 210, 220, 380, 165);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(titleFont);
        gc.setFill(Color.web("#69F0AE"));
        gc.fillText("WAVE " + clearedWave + " CLEARED", 400, 276);

        gc.setFont(subtitleFont);
        gc.setFill(Color.web("#FFD54F"));
        gc.fillText("Wave Bonus: +" + bonusPoints, 400, 316);

        gc.setFont(bodyFont);
        gc.setFill(Color.web("#CFD8DC"));
        gc.fillText("Deploying to next sector...", 400, 354);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    public void renderGameOverOverlay(GraphicsContext gc, int finalScore, int highScore, int waveReached) {
        drawDimmer(gc, 0.72);
        drawCard(gc, 200, 195, 400, 225);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setFont(titleFont);
        gc.setFill(Color.web("#FF5252"));
        gc.fillText("GAME OVER", 400, 250);

        gc.setFont(subtitleFont);
        gc.setFill(Color.web("#ECEFF1"));
        gc.fillText("Final Score: " + finalScore, 400, 292);

        gc.setFont(bodyFont);
        gc.setFill(Color.web("#FFD54F"));
        gc.fillText("Wave Reached: " + waveReached + "   |   High Score: " + highScore, 400, 324);

        gc.setFill(Color.web("#69F0AE"));
        gc.fillText("Press ENTER or R to Play Again", 400, 368);
        gc.setFill(Color.web("#90A4AE"));
        gc.fillText("Press ESC for Main Menu", 400, 394);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private void drawDimmer(GraphicsContext gc, double alpha) {
        gc.setFill(Color.rgb(8, 11, 16, alpha));
        gc.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
    }

    private void drawCard(GraphicsContext gc, double x, double y, double w, double h) {
        gc.setFill(Color.rgb(20, 27, 36, 0.95));
        gc.fillRoundRect(x, y, w, h, 14, 14);
        gc.setStroke(Color.web("#37474F"));
        gc.setLineWidth(2.0);
        gc.strokeRoundRect(x, y, w, h, 14, 14);
    }
}

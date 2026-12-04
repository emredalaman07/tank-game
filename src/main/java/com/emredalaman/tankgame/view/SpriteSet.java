package com.emredalaman.tankgame.view;

import com.emredalaman.tankgame.entity.EnemyType;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

public class SpriteSet {

    private final Image[] playerFrames = new Image[2];
    private final Map<EnemyType, Image[]> enemyFrames = new EnumMap<>(EnemyType.class);
    private final Image[] flashEnemyFrames = new Image[2];
    private final Image brickImage;
    private final Image bulletImage;
    private final Image explosionLarge;
    private final Image explosionSmall;

    public SpriteSet() {
        playerFrames[0] = loadImage("/assets/yellowTank1.png");
        playerFrames[1] = loadImage("/assets/yellowTank2.png");

        Image baseEnemy0 = loadImage("/assets/whiteTank1.png");
        Image baseEnemy1 = loadImage("/assets/whiteTank2.png");

        enemyFrames.put(EnemyType.SOLDIER, new Image[]{baseEnemy0, baseEnemy1});
        enemyFrames.put(EnemyType.SCOUT, new Image[]{
                tintImage(baseEnemy0, Color.web("#4DD0E1")),
                tintImage(baseEnemy1, Color.web("#4DD0E1"))
        });
        enemyFrames.put(EnemyType.SNIPER, new Image[]{
                tintImage(baseEnemy0, Color.web("#CE93D8")),
                tintImage(baseEnemy1, Color.web("#CE93D8"))
        });
        enemyFrames.put(EnemyType.HEAVY, new Image[]{
                tintImage(baseEnemy0, Color.web("#FF8A65")),
                tintImage(baseEnemy1, Color.web("#FF8A65"))
        });

        flashEnemyFrames[0] = brightenImage(baseEnemy0);
        flashEnemyFrames[1] = brightenImage(baseEnemy1);

        brickImage = loadImage("/assets/wall.png");
        bulletImage = loadImage("/assets/bullet.png");
        explosionLarge = loadImage("/assets/explosion.png");
        explosionSmall = loadImage("/assets/smallExplosion.png");
    }

    private Image loadImage(String resourcePath) {
        URL url = getClass().getResource(resourcePath);
        if (url == null) {
            throw new IllegalStateException("Missing sprite resource: " + resourcePath);
        }
        return new Image(url.toExternalForm());
    }

    private Image tintImage(Image src, Color tint) {
        int w = (int) src.getWidth();
        int h = (int) src.getHeight();
        WritableImage out = new WritableImage(w, h);
        PixelReader reader = src.getPixelReader();
        PixelWriter writer = out.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = reader.getColor(x, y);
                if (c.getOpacity() < 0.05) {
                    writer.setColor(x, y, Color.TRANSPARENT);
                } else {
                    Color mixed = Color.color(
                            clamp(c.getRed() * tint.getRed() * 1.12),
                            clamp(c.getGreen() * tint.getGreen() * 1.12),
                            clamp(c.getBlue() * tint.getBlue() * 1.12),
                            c.getOpacity()
                    );
                    writer.setColor(x, y, mixed);
                }
            }
        }
        return out;
    }

    private Image brightenImage(Image src) {
        int w = (int) src.getWidth();
        int h = (int) src.getHeight();
        WritableImage out = new WritableImage(w, h);
        PixelReader reader = src.getPixelReader();
        PixelWriter writer = out.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = reader.getColor(x, y);
                if (c.getOpacity() < 0.05) {
                    writer.setColor(x, y, Color.TRANSPARENT);
                } else {
                    writer.setColor(x, y, Color.color(1.0, 0.96, 0.88, c.getOpacity()));
                }
            }
        }
        return out;
    }

    private double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    public Image getPlayerFrame(int index) {
        return playerFrames[index & 1];
    }

    public Image getEnemyFrame(EnemyType type, int index, boolean flashing) {
        if (flashing) {
            return flashEnemyFrames[index & 1];
        }
        return enemyFrames.get(type)[index & 1];
    }

    public Image getBrickImage() {
        return brickImage;
    }

    public Image getBulletImage() {
        return bulletImage;
    }

    public Image getExplosionImage(boolean large) {
        return large ? explosionLarge : explosionSmall;
    }
}

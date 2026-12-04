package com.emredalaman.tankgame.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class HighScoreStore {

    private final Path filePath;
    private int highScore;

    public HighScoreStore() {
        this(Path.of(".tankgame-highscore"));
    }

    public HighScoreStore(Path filePath) {
        this.filePath = filePath;
        this.highScore = load();
    }

    public int getHighScore() {
        return highScore;
    }

    public boolean recordScore(int score) {
        if (score <= highScore) {
            return false;
        }
        highScore = score;
        save(highScore);
        return true;
    }

    private int load() {
        if (!Files.exists(filePath)) {
            return 0;
        }
        try {
            String raw = Files.readString(filePath).trim();
            return Math.max(0, Integer.parseInt(raw));
        } catch (IOException | NumberFormatException ignored) {
            return 0;
        }
    }

    private void save(int value) {
        try {
            Files.writeString(filePath, Integer.toString(value));
        } catch (IOException ignored) {
        }
    }
}

package com.emredalaman.tankgame.view;

import com.emredalaman.tankgame.core.GameEvent;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundEffects {

    private static final float SAMPLE_RATE = 22050f;
    private volatile boolean muted = false;

    private final ExecutorService audioPool = Executors.newFixedThreadPool(3, runnable -> {
        Thread t = new Thread(runnable, "tank-sfx");
        t.setDaemon(true);
        return t;
    });

    public void play(GameEvent event) {
        if (muted) {
            return;
        }
        switch (event) {
            case PLAYER_SHOT -> submitTone(540, 220, 65, false);
            case ENEMY_SHOT -> submitTone(360, 170, 55, false);
            case WALL_HIT -> submitTone(190, 120, 40, true);
            case WALL_BROKEN -> submitTone(240, 95, 85, true);
            case ENEMY_DAMAGED -> submitTone(420, 310, 70, false);
            case ENEMY_DESTROYED -> submitTone(180, 55, 190, true);
            case PLAYER_HIT -> submitTone(160, 45, 260, true);
            case POWERUP_COLLECTED -> submitTone(440, 880, 130, false);
            case BOMB_BLAST -> submitTone(130, 38, 320, true);
            case WAVE_CLEARED -> submitTone(380, 760, 240, false);
            case GAME_OVER -> submitTone(300, 90, 360, false);
        }
    }

    private void submitTone(double startHz, double endHz, int durationMs, boolean noisy) {
        audioPool.execute(() -> {
            int totalSamples = (int) ((durationMs / 1000.0) * SAMPLE_RATE);
            byte[] pcm = new byte[totalSamples];
            double phase = 0.0;

            for (int i = 0; i < totalSamples; i++) {
                double t = (double) i / totalSamples;
                double freq = startHz + (endHz - startHz) * t;
                phase += (2.0 * Math.PI * freq) / SAMPLE_RATE;
                double wave = Math.sin(phase) >= 0 ? 1.0 : -1.0;
                if (noisy) {
                    wave = wave * 0.55 + (Math.random() * 2.0 - 1.0) * 0.45;
                }
                double envelope = 1.0 - t;
                pcm[i] = (byte) (wave * envelope * 36.0);
            }

            AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format, 2048);
                line.start();
                line.write(pcm, 0, pcm.length);
                line.drain();
            } catch (Exception ignored) {
                // Audio device may be unavailable on headless machines.
            }
        });
    }

    public void toggleMute() {
        muted = !muted;
    }

    public boolean isMuted() {
        return muted;
    }

    public void shutdown() {
        audioPool.shutdownNow();
    }
}

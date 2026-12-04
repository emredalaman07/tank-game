package com.emredalaman.tankgame.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

public class StageClearState implements GameState {

    private final int clearedWave;
    private final int bonusPoints;
    private double timerSec = 2.2;

    public StageClearState(int clearedWave) {
        this.clearedWave = clearedWave;
        this.bonusPoints = clearedWave * 200;
    }

    @Override
    public void onEnter(StateContext context) {
        context.getWorld().addBonusScore(bonusPoints);
    }

    @Override
    public void update(StateContext context, double dt) {
        context.getWorld().update(dt, null, false);
        timerSec -= dt;
        if (timerSec <= 0) {
            advance(context);
        }
    }

    @Override
    public void render(StateContext context, GraphicsContext gc) {
        context.getRenderer().renderWorld(
                gc,
                context.getWorld(),
                context.getSoundEffects().isMuted(),
                context.getClockSec()
        );
        context.getRenderer().renderWaveClearedOverlay(gc, clearedWave, bonusPoints);
    }

    @Override
    public void onKeyPressed(StateContext context, KeyCode code) {
        if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
            advance(context);
        } else if (code == KeyCode.M) {
            context.getSoundEffects().toggleMute();
        }
    }

    private void advance(StateContext context) {
        context.getWorld().advanceToNextWave();
        context.changeState(new PlayingState());
    }
}

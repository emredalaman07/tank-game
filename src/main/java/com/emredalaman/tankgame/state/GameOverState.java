package com.emredalaman.tankgame.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

public class GameOverState implements GameState {

    @Override
    public void update(StateContext context, double dt) {
        context.getWorld().update(dt, null, false);
    }

    @Override
    public void render(StateContext context, GraphicsContext gc) {
        context.getRenderer().renderWorld(
                gc,
                context.getWorld(),
                context.getSoundEffects().isMuted(),
                context.getClockSec()
        );
        context.getRenderer().renderGameOverOverlay(
                gc,
                context.getWorld().getScore(),
                context.getWorld().getHighScore(),
                context.getWorld().getWaveNumber()
        );
    }

    @Override
    public void onKeyPressed(StateContext context, KeyCode code) {
        if (code == KeyCode.ENTER || code == KeyCode.R) {
            context.getWorld().startNewRun();
            context.changeState(new PlayingState());
        } else if (code == KeyCode.ESCAPE) {
            context.getWorld().startNewRun();
            context.changeState(new MenuState());
        } else if (code == KeyCode.M) {
            context.getSoundEffects().toggleMute();
        }
    }
}

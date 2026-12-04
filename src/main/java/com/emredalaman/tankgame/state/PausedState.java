package com.emredalaman.tankgame.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

public class PausedState implements GameState {

    @Override
    public void update(StateContext context, double dt) {
    }

    @Override
    public void render(StateContext context, GraphicsContext gc) {
        context.getRenderer().renderWorld(
                gc,
                context.getWorld(),
                context.getSoundEffects().isMuted(),
                context.getClockSec()
        );
        context.getRenderer().renderPauseOverlay(gc);
    }

    @Override
    public void onKeyPressed(StateContext context, KeyCode code) {
        if (code == KeyCode.P) {
            context.changeState(new PlayingState());
        } else if (code == KeyCode.R) {
            context.getWorld().startNewRun();
            context.changeState(new PlayingState());
        } else if (code == KeyCode.M) {
            context.getSoundEffects().toggleMute();
        } else if (code == KeyCode.ESCAPE) {
            context.getWorld().startNewRun();
            context.changeState(new MenuState());
        }
    }
}

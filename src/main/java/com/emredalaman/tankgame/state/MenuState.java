package com.emredalaman.tankgame.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

public class MenuState implements GameState {

    @Override
    public void update(StateContext context, double dt) {
        // Static preview arena behind menu card.
    }

    @Override
    public void render(StateContext context, GraphicsContext gc) {
        context.getRenderer().renderWorld(
                gc,
                context.getWorld(),
                context.getSoundEffects().isMuted(),
                context.getClockSec()
        );
        context.getRenderer().renderMenuOverlay(gc, context.getWorld().getHighScore());
    }

    @Override
    public void onKeyPressed(StateContext context, KeyCode code) {
        if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
            context.getWorld().startNewRun();
            context.changeState(new PlayingState());
        } else if (code == KeyCode.M) {
            context.getSoundEffects().toggleMute();
        } else if (code == KeyCode.ESCAPE) {
            context.requestExit();
        }
    }
}

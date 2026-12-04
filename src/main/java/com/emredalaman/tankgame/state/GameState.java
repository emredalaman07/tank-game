package com.emredalaman.tankgame.state;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

public interface GameState {

    default void onEnter(StateContext context) {
    }

    void update(StateContext context, double dt);

    void render(StateContext context, GraphicsContext gc);

    void onKeyPressed(StateContext context, KeyCode code);
}

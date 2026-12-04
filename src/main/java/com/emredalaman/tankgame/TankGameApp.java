package com.emredalaman.tankgame;

import com.emredalaman.tankgame.core.GameConfig;
import com.emredalaman.tankgame.core.GameWorld;
import com.emredalaman.tankgame.core.HighScoreStore;
import com.emredalaman.tankgame.state.MenuState;
import com.emredalaman.tankgame.state.StateContext;
import com.emredalaman.tankgame.view.GameRenderer;
import com.emredalaman.tankgame.view.SoundEffects;
import com.emredalaman.tankgame.view.SpriteSet;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class TankGameApp extends Application {

    private SoundEffects soundEffects;
    private AnimationTimer gameLoop;

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Pane root = new Pane(canvas);
        Scene scene = new Scene(root, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT, Color.BLACK);

        HighScoreStore highScoreStore = new HighScoreStore();
        GameWorld world = new GameWorld(highScoreStore);
        SpriteSet sprites = new SpriteSet();
        GameRenderer renderer = new GameRenderer(sprites);
        soundEffects = new SoundEffects();

        StateContext stateContext = new StateContext(world, renderer, soundEffects, Platform::exit);
        stateContext.changeState(new MenuState());

        scene.setOnKeyPressed(event -> {
            stateContext.getPressedKeys().add(event.getCode());
            if (stateContext.getCurrentState() != null) {
                stateContext.getCurrentState().onKeyPressed(stateContext, event.getCode());
            }
        });
        scene.setOnKeyReleased(event -> stateContext.getPressedKeys().remove(event.getCode()));

        gameLoop = new AnimationTimer() {
            private long previousNanos = 0L;

            @Override
            public void handle(long now) {
                if (previousNanos == 0L) {
                    previousNanos = now;
                    return;
                }
                double dt = (now - previousNanos) / 1_000_000_000.0;
                previousNanos = now;

                // Clamp frame delta to avoid huge jumps when window loses focus
                dt = Math.min(dt, 0.05);

                stateContext.tick(dt);
                if (stateContext.getCurrentState() != null) {
                    stateContext.getCurrentState().render(stateContext, gc);
                }
            }
        };
        gameLoop.start();

        stage.setTitle("Tank Arena");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
        if (soundEffects != null) {
            soundEffects.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

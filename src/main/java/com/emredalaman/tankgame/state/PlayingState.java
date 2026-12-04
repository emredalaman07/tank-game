package com.emredalaman.tankgame.state;

import com.emredalaman.tankgame.core.Direction;
import com.emredalaman.tankgame.core.GameEvent;
import com.emredalaman.tankgame.core.GameWorld;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

import java.util.Set;

public class PlayingState implements GameState {

    @Override
    public void update(StateContext context, double dt) {
        GameWorld world = context.getWorld();
        Set<KeyCode> keys = context.getPressedKeys();

        Direction move = resolveMoveDirection(keys);
        boolean fire = keys.contains(KeyCode.SPACE) || keys.contains(KeyCode.X);

        world.update(dt, move, fire);

        for (GameEvent event : world.drainEvents()) {
            context.getSoundEffects().play(event);
        }

        if (world.isGameOver()) {
            context.changeState(new GameOverState());
        } else if (world.isWaveCleared()) {
            context.changeState(new StageClearState(world.getWaveNumber()));
        }
    }

    private Direction resolveMoveDirection(Set<KeyCode> keys) {
        if (keys.contains(KeyCode.UP) || keys.contains(KeyCode.W)) {
            return Direction.UP;
        }
        if (keys.contains(KeyCode.DOWN) || keys.contains(KeyCode.S)) {
            return Direction.DOWN;
        }
        if (keys.contains(KeyCode.LEFT) || keys.contains(KeyCode.A)) {
            return Direction.LEFT;
        }
        if (keys.contains(KeyCode.RIGHT) || keys.contains(KeyCode.D)) {
            return Direction.RIGHT;
        }
        return null;
    }

    @Override
    public void render(StateContext context, GraphicsContext gc) {
        context.getRenderer().renderWorld(
                gc,
                context.getWorld(),
                context.getSoundEffects().isMuted(),
                context.getClockSec()
        );
    }

    @Override
    public void onKeyPressed(StateContext context, KeyCode code) {
        if (code == KeyCode.P || code == KeyCode.ESCAPE) {
            context.changeState(new PausedState());
        } else if (code == KeyCode.R) {
            context.getWorld().startNewRun();
            context.getPressedKeys().clear();
        } else if (code == KeyCode.M) {
            context.getSoundEffects().toggleMute();
        }
    }
}

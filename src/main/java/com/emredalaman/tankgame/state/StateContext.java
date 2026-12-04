package com.emredalaman.tankgame.state;

import com.emredalaman.tankgame.core.GameWorld;
import com.emredalaman.tankgame.view.GameRenderer;
import com.emredalaman.tankgame.view.SoundEffects;
import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.Set;

public class StateContext {

    private final GameWorld world;
    private final GameRenderer renderer;
    private final SoundEffects soundEffects;
    private final Runnable exitCallback;
    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private GameState currentState;
    private double clockSec = 0.0;

    public StateContext(
            GameWorld world,
            GameRenderer renderer,
            SoundEffects soundEffects,
            Runnable exitCallback
    ) {
        this.world = world;
        this.renderer = renderer;
        this.soundEffects = soundEffects;
        this.exitCallback = exitCallback;
    }

    public void changeState(GameState nextState) {
        pressedKeys.clear();
        this.currentState = nextState;
        this.currentState.onEnter(this);
    }

    public void tick(double dt) {
        clockSec += dt;
        if (currentState != null) {
            currentState.update(this, dt);
        }
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public GameWorld getWorld() {
        return world;
    }

    public GameRenderer getRenderer() {
        return renderer;
    }

    public SoundEffects getSoundEffects() {
        return soundEffects;
    }

    public Set<KeyCode> getPressedKeys() {
        return pressedKeys;
    }

    public double getClockSec() {
        return clockSec;
    }

    public void requestExit() {
        exitCallback.run();
    }
}

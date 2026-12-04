package com.emredalaman.tankgame.core;

public final class GameConfig {

    public static final int WINDOW_WIDTH = 800;
    public static final int WINDOW_HEIGHT = 608;
    public static final int HUD_HEIGHT = 64;

    public static final int ARENA_TOP = HUD_HEIGHT;
    public static final int ARENA_BOTTOM = WINDOW_HEIGHT;
    public static final int TILE_SIZE = 16;

    public static final int MACRO_COLS = 24;
    public static final int MACRO_ROWS = 16;
    public static final int PLAYFIELD_LEFT = TILE_SIZE;
    public static final int PLAYFIELD_TOP = ARENA_TOP + TILE_SIZE;

    public static final double TANK_SIZE = 32.0;
    public static final double BULLET_SIZE = 8.0;

    public static final double PLAYER_START_X = PLAYFIELD_LEFT + 11 * TANK_SIZE;
    public static final double PLAYER_START_Y = PLAYFIELD_TOP + 14 * TANK_SIZE;
    public static final int PLAYER_INITIAL_LIVES = 3;
    public static final int PLAYER_MAX_LIVES = 5;

    public static final double PLAYER_BASE_SPEED = 148.0;
    public static final double PLAYER_FIRE_COOLDOWN = 0.40;
    public static final double PLAYER_BULLET_SPEED = 365.0;
    public static final double RESPAWN_INVULNERABLE_SEC = 2.0;

    public static final int MAX_ACTIVE_ENEMIES = 6;
    public static final double POWERUP_DROP_CHANCE = 0.28;

    private GameConfig() {
    }
}

# Tank Arena (JavaFX)

2D top-down arcade tank game written in Java 21 with JavaFX (`Canvas` and `AnimationTimer`), structured around an object-oriented domain model separated from rendering and input handling.

## Gameplay

- Survive progressively harder waves across three rotating arena layouts (**Crossroads**, **Iron River**, **Urban Maze**).
- Four enemy tank classes with distinct stats and AI behaviors:
  - **Scout** (`1 HP`, fast patrol, `+100 pts`)
  - **Soldier** (`1 HP`, balanced patrol, `+150 pts`)
  - **Sniper** (`2 HP`, high-velocity shells, alignment hunter AI, `+250 pts`)
  - **Heavy** (`3 HP`, armored hunter AI, `2-damage` shells, `+400 pts`)
- Mixed arena terrain:
  - **Brick walls** crack and break after taking hits.
  - **Steel blocks** stop standard shells and tank movement.
  - **Water** blocks tanks while allowing shells to cross.
  - **Bushes** render above tanks and shells as visual cover.
- Defeated enemies can drop temporary power-ups (**Shield**, **Rapid Fire**, **Overdrive Speed**, **Extra Life**, **Bomb**).
- Opposing shells cancel out mid-air; clearing a wave awards bonus points (`wave * 200`) and persists your best score locally.

## Project Structure

```text
src/
├── main/
│   ├── java/com/emredalaman/tankgame/
│   │   ├── Main.java             # Launcher entry point (IDE Run compatible)
│   │   ├── TankGameApp.java      # JavaFX stage and game loop
│   │   ├── core/                 # GameWorld, Bounds, Direction, HighScoreStore
│   │   ├── entity/               # GameObject, Damageable, Tank, PlayerTank, EnemyTank, Bullet, WallTile, PowerUp
│   │   ├── ai/                   # AIStrategy, PatrolAIStrategy, HunterAIStrategy
│   │   ├── level/                # LevelFactory, EnemyFactory, LevelData
│   │   ├── state/                # GameState screens (Menu, Playing, Paused, StageClear, GameOver)
│   │   └── view/                 # GameRenderer, SpriteSet, SoundEffects
│   └── resources/assets/         # Tank, wall, bullet, and explosion sprites
└── test/
    └── java/com/emredalaman/tankgame/
        └── GameWorldTest.java    # JUnit 5 gameplay and AI unit tests
```

## Controls

| Key | Action |
|---|---|
| `WASD` or `Arrow Keys` | Move tank (`UP`, `DOWN`, `LEFT`, `RIGHT`) |
| `SPACE` or `X` | Fire |
| `ENTER` / `SPACE` | Start from menu / advance screen |
| `P` | Pause / Resume |
| `R` | Restart run |
| `M` | Mute / Unmute 8-bit sound effects |
| `ESC` | Pause or return to menu |

## Build and Run

Requires **JDK 21** and **Maven 3.9+**.

```bash
# Run unit tests
mvn test

# Launch the game
mvn javafx:run
```

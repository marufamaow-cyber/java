# River Snake

Collect golden fruit on a river at dusk. Each fruit adds one segment and ten points. The snake speeds up every four fruit until level 10. The round ends if the snake hits itself or the bank. Filling the board wins the game.

| Key | Action |
| --- | --- |
| Space or P | Start, pause or resume |
| Arrow keys or WASD | Turn |
| R | Restart |

The game pauses if the window loses focus. Your best score is kept in `.river-snake-best` in your home folder. If the file cannot be written, the current session still keeps the best score.

The test checks movement, score, keyboard actions, collisions, pause, reset, the full-board win condition and high-score persistence in a temporary directory. Run `java RiverSnakeTest preview.png` to render a sample frame locally.

## Run with Java 17+

On Windows, double-click `Run-Windows.bat` with a JDK on PATH. In IntelliJ IDEA, open this folder, select a JDK and run `RiverSnake.java`. Alternatively, open a terminal in the project folder and run these commands.

```sh
javac -encoding UTF-8 RiverSnake.java
java RiverSnake
```

## Reproduce the tests

```sh
javac -encoding UTF-8 RiverSnake.java RiverSnakeTest.java
java RiverSnakeTest
```

Uses only the Java standard library. No accounts, network services or API keys are needed.

# Snake Game — COMP2042 coursework

**Ng Hao Yin**

## 1. GitHub

The submission is on [coursework repository](https://github.com/haoyin9/COMP2042-NG-HAO-YIN).

## 2. Compilation Instructions

1. Install **JDK 25** and **Maven 3.9**, or use IntelliJ IDEA's bundled Maven. Set `JAVA_HOME` to the JDK installation directory. For a terminal build, run `mvn -version` and check that Maven reports Java 25.
2. Clone the repository and enter the directory containing `pom.xml`.

   ```shell
   git clone https://github.com/haoyin9/COMP2042-NG-HAO-YIN.git
   cd COMP2042-NG-HAO-YIN
   ```

3. Run `mvn package`. This compiles the application, runs the unit tests, and produces `target/snake-javafx.jar`. Allow network access on the first build so Maven can download dependencies and build plugins.
4. Run `mvn javafx:run` from the same directory to open the main menu. To run only the tests, use `mvn test`.

**In IntelliJ IDEA:** Open `pom.xml` as a project, select JDK 25 as the project SDK and Maven runner JDK, and reload the Maven project. In the Maven tool window, run **Lifecycle → package**, then **Plugins → javafx → javafx:run**.

The build targets Java release 21 and uses JavaFX 25.0.1 (including FXML and Media), JUnit Jupiter 5.11.4, and the entry point `com.comp2042.Main`. The packaged build was verified on Windows with JDK 25 and IntelliJ's bundled Maven. [Build configuration](pom.xml)

## 3. Implemented and Working Properly

| Feature | Player-visible behaviour                                                                                                                                                                                                                        |
|---|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Movement and round start | A prompt shows the two control schemes. WASD and the arrow keys can be mixed. Repeating the current direction leaves the next legal turn available, and immediate reversals are rejected.                                                       |
| Pause, restart, and replay | **P** opens Resume, Restart, and Main Menu. Pausing freezes movement, gold invincibility, and the bomb clock. **Tab** restarts during play and **Esc** returns to the menu. After a win or loss, the player can play again or exit to the menu. |
| Menu, skins, and display | Play, Skins, Settings, Guide, and Quit are available from the menu. The skin picker previews the head, body, and tail in Classic Green, Ocean Blue, or Ember Red. Settings applies fullscreen or bordered-window mode immediately.              |
| Presentation and audio | The grass board displays coin, rock, bomb, and snake sprites. Fullscreen gameplay adds a forest backdrop. Background music and pickup or round-end sounds use the volume selected in Settings.                                                  |
| Score and record | The live score appears at the top right during play and below the result at round end. The highest score is saved locally between launches and displayed on the main menu.                                                                      |

| Pickup | Score | Effect |
|---|---:|---|
| Red coin | +10 | Standard growth and score. |
| Blue coin | +20 | Allows wall wrapping until the next coin pickup. |
| Rainbow coin | +30 | Increases movement speed until the next coin pickup. |
| Silver coin | +40 | Attempts to add one rock. While eligible, silver is guaranteed after five consecutive non-silver pickups. At ten rocks, silver stops spawning. |
| Gold coin | +50 | Grants ten seconds of wall wrapping and immunity to rock and self-collisions. Another gold refreshes the timer. Gold occupies one of the 24 outcomes on an ordinary power-up roll. |
| Bomb | −50 | Every 30 seconds of active play, up to two bombs appear for ten seconds. Touching one removes it and deducts points. The score can fall below zero. |

Rocks and bombs exclude the four-cell zone around the head, including diagonals, and cannot spawn on the body or tail. Rocks also leave two clear cells between one another.


## 4. Implemented but Not Working Properly

**Audio resume has a limitation.** Pausing silences the music, but resuming starts the music loop again from the beginning. `GameAudio.pauseMusic()` calls `AudioClip.stop()`, and the resume path calls `play()` without retaining a playback position. However, the background music is just a few seconds loop so it is not a huge matter.

## 5. Features Not Implemented

- The invincible snake has no picture effect.
- The snake has no picture effect after you lose the game.
- Reason: I forgot and I don't have time already.

## 6. New Java Classes

| Type and location | Purpose |
|---|---|
| [GameAudio](src/main/java/com/comp2042/GameAudio.java) | Loads the bundled WAV files and centralises music, effects, volume, and end-of-round cleanup. |
| [SnakeSkin](src/main/java/com/comp2042/SnakeSkin.java) | Enum defining the three named skins and their colour adjustments. Sharing the same adjustment keeps the preview consistent with the playing snake. |
| [GameControllerTest](src/test/java/com/comp2042/GameControllerTest.java) | Tests keyboard mappings, turn restrictions, special-coin rolls, and the silver guarantee. |
| [GameTest](src/test/java/com/comp2042/GameTest.java) | Tests gold duration and refresh, the win target, and restoring round state on replay. |
| [ObstacleTest](src/test/java/com/comp2042/ObstacleTest.java) | Tests rock clearance, caps, board connectivity, bomb placement and removal, and wrapped destinations. |
| [SnakeTest](src/test/java/com/comp2042/SnakeTest.java) | Tests self-collision during gold invincibility and movement into a vacating tail cell. |

## 7. Modified Java Classes

| Class and location | Modification and rationale                                                                                                                                                                                                  |
|---|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| [Game](src/main/java/com/comp2042/Game.java) | Tracks points separately from the coin count used to win. An observable points value updates the record when it is beaten.                                                                                                  |
| [GameController](src/main/java/com/comp2042/GameController.java) | Coordinates keyboard input, round transitions, coin selection, and pickup effects. Separate clocks let rainbow speed change snake movement without shortening gold or bomb durations.                                       |
| [Snake](src/main/java/com/comp2042/Snake.java) | Applies the selected skin and checks the destination of each move. Self-collision accounts for a vacating tail and the gold immunity state.                                                                                 |
| [Obstacle](src/main/java/com/comp2042/Obstacle.java) | Obstacles will not appear close to snake head, checks connectivity, enforces spacing(at least 2 block away from each rock), and resolves wall wrapping before checking the destination for a rock.                          |
| [Coin](src/main/java/com/comp2042/Coin.java) | Awards the red coin's ten points and selects from available cells. If bombs occupy the last free cells, one yields its place to the next coin so play can continue.                                                         |
| [BlueCoin](src/main/java/com/comp2042/BlueCoin.java), [RainbowCoin](src/main/java/com/comp2042/RainbowCoin.java), [SilverCoin](src/main/java/com/comp2042/SilverCoin.java), [GoldCoin](src/main/java/com/comp2042/GoldCoin.java) | Supply different rewards of 20, 30, 40, and 50 points. The controller applies the corresponding gameplay effects when a coin is collected.                                                                                  |
| [GameView](src/main/java/com/comp2042/GameView.java) | Draws the board and sprites in both display modes and presents the start prompt, score, countdown, pause menu, and round-end actions. Rendering rocks before the snake keeps an invincible snake visible when they overlap. |
| [MainMenuController](src/main/java/com/comp2042/MainMenuController.java) | Connects the menu, settings, guide, skin preview, and persistent record to the active game.                                                                                                                                 |
| [ViewManager](src/main/java/com/comp2042/ViewManager.java) | Manages the menu and game windows, applies the selected display mode, and limits the fullscreen forest backdrop to gameplay.                                                                                                |

The menu layout and guide captions are in [MainMenu.fxml](src/main/resources/resources/views/MainMenu.fxml). The [shared stylesheet](src/main/resources/resources/views/styling.css), [fullscreen stylesheet](src/main/resources/resources/views/fullscreen.css), and [bundled assets](src/main/resources/resources/views/res/) contain the presentation changes.

## 8. Unexpected Problems

| Problem encountered | Resolution and evidence |
|---|---|
| A wrapped move could land on a rock at the opposite edge. | Resolve the destination inside the board first, then apply the collision rule. The regression test covers wrapping onto a rock and wrapping successfully onto a free cell. [ObstacleTest](src/test/java/com/comp2042/ObstacleTest.java) |
| Gold invincibility initially allowed crossing rocks but a body crossing still ended the round. | Pass the active gold state to the self-collision check. Tests cover crossing the same occupied cell with and without immunity, plus the case where another segment still occupies the tail cell. [SnakeTest](src/test/java/com/comp2042/SnakeTest.java) |
| Random rock placement could crowd the board or cut off the route to a coin. | Reject candidates that are too close to a rock or the head, then run a flood-fill connectivity check before keeping the candidate. Tests include a one-cell-wide board where an interior rock would cut the only route. [Obstacle](src/main/java/com/comp2042/Obstacle.java) · [ObstacleTest](src/test/java/com/comp2042/ObstacleTest.java) |
| In fullscreen, Quit and the highest record appeared at the monitor edges while the menu stayed centred. | Anchor both controls to the inner menu panel. Their positions now follow that panel when the outer window changes size. [MainMenu.fxml](src/main/resources/resources/views/MainMenu.fxml) |

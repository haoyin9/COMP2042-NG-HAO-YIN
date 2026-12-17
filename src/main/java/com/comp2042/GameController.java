package com.comp2042;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;

/**
 * Coordinates input, movement, timed effects, scoring and transitions within a round.
 */
public class GameController {
    static final int COIN_ROLL_COUNT = 24;
    private static final int SILVER_GUARANTEE_AFTER = 5;

    private int pickupsSinceSilver;
    private Snake snek;
    private Coin coin;
    private GameView gameView;
    private Game game;
    private Stage stage;
    private final GameAudio audio;
    private Obstacle obstacle;

    public static KeyCode key = KeyCode.LEFT;
    public static KeyCode lastKey = KeyCode.LEFT;
    private boolean paused;
    private boolean keyPressed = false;

    private int legacyScoreMultiplier = 2;

    /**
     * Prints a legacy bonus calculation without changing the score.
     */
    private void calculateBonusScore() {
        int bonus = game.getScorePoints() * legacyScoreMultiplier;
        System.out.println("Bonus score: " + bonus);
    }

    /**
     * Connects the round objects and configures independent movement, gold and bomb clocks.
     *
     * @param snek snake for this round
     * @param coin current coin
     * @param game round state and scoring rules
     * @param gameView renderer and controls for the round
     * @param obstacle board containing rocks and bombs
     * @param stage gameplay window
     * @param volume volume scale from zero to one
     */
    public GameController(Snake snek, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage,
                          double volume) {
        this.snek = snek;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        audio = new GameAudio(volume);

        this.obstacle = obstacle;
        key = KeyCode.LEFT;
        lastKey = KeyCode.LEFT;
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
        bombClock.setCycleCount(Animation.INDEFINITE);
        goldCountdown.setCycleCount(Game.GOLD_POWER_SECONDS);
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("Press Esc for the menu or minus for windowed mode");
        stage.fullScreenProperty().addListener((property, previous, fullscreen) ->
                gameView.resizeBoard(stage, fullscreen, this.obstacle, this.snek, this.coin));
        stage.setOnHidden(event -> {
            animation.stop();
            bombClock.stop();
            stopGoldPower();
            audio.stopAll();
        });
    }

    private final Timeline animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
    private final Timeline goldCountdown = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
        game.tickGoldPower();
        gameView.updateGoldCountdown(game.getGoldSecondsRemaining());
    }));

    // A 30-second cycle spawns at its end and expires the batch ten seconds into the next cycle.
    private final Timeline bombClock = new Timeline(
            new KeyFrame(Duration.seconds(10), event -> obstacle.clearBombs()),
            new KeyFrame(Duration.seconds(30), event ->
                    obstacle.spawnBombs(snek.getHead(), snek.getBody(), coin.getPos())));

    /**
     * Advances one movement step, resolves pickups and collisions, and updates the board and result.
     */
    private void tick() {
        if (snek.getDead() || game.gameWon()) {
            return;
        } else {
            boolean invincible = game.getGoldSecondsRemaining() > 0;
            if (key.equals(KeyCode.LEFT)) {
                snek.move('L', invincible);
            } else if (key.equals(KeyCode.RIGHT)) {
                snek.move('R', invincible);
            } else if (key.equals(KeyCode.UP)) {
                snek.move('U', invincible);
            } else if (key.equals(KeyCode.DOWN)) {
                snek.move('D', invincible);
            }

            if (!snek.getDead() && obstacle.removeBomb(snek.getHead())) {
                game.addPoints(-50);
            }
            if (!snek.getDead() && snek.ateCoin(coin)) {
                pickupsSinceSilver = coin instanceof SilverCoin ? 0 : pickupsSinceSilver + 1;
                powerCoin();
                game.incScore();
                if (game.gameWon()) {
                    animation.stop();
                    bombClock.stop();
                    stopGoldPower();
                    audio.finishRound(true);
                    gameView.drawGrid(coin, snek, obstacle, gameView.gc, false, 0);
                    gameView.showRoundOutcome(true, false);
                    gameView.updateScoreLabel();
                    return;
                }
                audio.playCoin();
                newCoin();
            }

            keyPressed = false;

            if (!snek.getDead() || snek.hitSelf()) {
                gameView.drawGrid(coin, snek, obstacle, gameView.gc, false, 0);
            }

            if (snek.getDead()) {
                animation.stop();
                bombClock.stop();
                stopGoldPower();
                audio.finishRound(false);
                gameView.showRoundOutcome(false, true);
            }
            gameView.updateScoreLabel();
        }
    }

    /**
     * Processes steering and round shortcuts, restricting gameplay input while paused.
     *
     * @param event key press received by the game scene
     */
    public void handle(KeyEvent event) {
        if (paused) {
            if (event.getCode() == KeyCode.ESCAPE) {
                Main.getViewManager().returnToMainMenu();
                event.consume();
            }
            return;
        }
        KeyCode direction = movementDirection(event.getCode());
        if (direction != null && !snek.getDead() && !game.gameWon()) {
            startClocks();
            if (!keyPressed && canChangeDirection(key, direction)) {
                lastKey = key;
                key = direction;
                keyPressed = true;
                gameView.turnDir(snek);
            }
        }

        if (event.getCode() == KeyCode.P && !snek.getDead() && !game.gameWon()) {
            paused = true;
            animation.pause();
            goldCountdown.pause();
            bombClock.pause();
            audio.pauseMusic();
            gameView.getStartPrompt().setVisible(false);
            gameView.showPauseMenu(true);
            event.consume();
        }

        if (event.getCode().equals(KeyCode.TAB)) {
            reset();
            event.consume();
        }

        if (event.getCode().equals(KeyCode.PLUS)) {
            stage.setFullScreen(true);
        }

        if (event.getCode().equals(KeyCode.MINUS)) {
            stage.setFullScreen(false);
        }

        if (event.getCode().equals(KeyCode.ESCAPE)) {
            Main.getViewManager().returnToMainMenu();
        }
    }

    /**
     * Maps WASD and arrow keys to a common direction.
     *
     * @param keyCode keyboard input to translate
     * @return the corresponding arrow key, or {@code null} for an unrelated key
     */
    static KeyCode movementDirection(KeyCode keyCode) {
        return switch (keyCode) {
            case W, UP -> KeyCode.UP;
            case A, LEFT -> KeyCode.LEFT;
            case S, DOWN -> KeyCode.DOWN;
            case D, RIGHT -> KeyCode.RIGHT;
            default -> null;
        };
    }

    /**
     * Checks a proposed turn against the current heading.
     *
     * @param current current heading
     * @param next proposed direction
     * @return true for a perpendicular turn from a valid heading
     */
    static boolean canChangeDirection(KeyCode current, KeyCode next) {
        if (current == next) {
            return false;
        }
        return switch (next) {
            case LEFT -> current != KeyCode.RIGHT;
            case RIGHT -> current != KeyCode.LEFT;
            case DOWN -> current != KeyCode.UP;
            case UP -> current != KeyCode.DOWN;
            default -> false;
        };
    }

    /**
     * Starts movement and bomb timing and resumes any active gold countdown.
     */
    private void startClocks() {
        if (animation.getStatus() != Animation.Status.RUNNING) {
            gameView.getStartPrompt().setVisible(false);
            audio.startMusic();
            animation.play();
            bombClock.play();
            if (game.getGoldSecondsRemaining() > 0) {
                goldCountdown.play();
            }
        }
    }

    /**
     * Closes the pause menu and resumes play if movement had already started.
     */
    void resume() {
        if (paused) {
            paused = false;
            gameView.showPauseMenu(false);
            gameView.getStartPrompt().setVisible(animation.getStatus() == Animation.Status.STOPPED);
            if (animation.getStatus() == Animation.Status.PAUSED) {
                startClocks();
            }
            stage.getScene().getRoot().requestFocus();
        }
    }

    /**
     * Clears hazards, clocks and scores, then prepares a new snake with the selected skin.
     */
    void reset() {
        paused = false;
        gameView.showPauseMenu(false);
        animation.stop();
        bombClock.stop();
        stopGoldPower();
        audio.stopAll();

        gameView.getStartPrompt().setVisible(true);
        pickupsSinceSilver = 0;
        obstacle.reset();
        snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle, snek.getSkin());
        coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        animation.setRate(game.getSpeed());
        key = KeyCode.LEFT;
        lastKey = KeyCode.LEFT;
        keyPressed = false;
        game.resetScore();

        gameView.clearTurns();
        gameView.showRoundOutcome(false, false);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snek, obstacle, gameView.gc, false, 0);
        stage.getScene().getRoot().requestFocus();
    }

    /**
     * Stops the gold clock, clears immunity and hides the countdown.
     */
    private void stopGoldPower() {
        goldCountdown.stop();
        game.clearGoldPower();
        gameView.updateGoldCountdown(0);
    }

    /**
     * Applies the collected coin's points and effects, replacing any blue or rainbow bonus.
     */
    private void powerCoin() {
        animation.setRate(game.getSpeed());
        snek.ignoreBorders(false);
        if (coin.getClass().equals(RainbowCoin.class)) {
            RainbowCoin tempCoin = (RainbowCoin) coin;
            animation.setRate(game.getSpeed() + tempCoin.getSpeedBonus());
        } else if (coin.getClass().equals(SilverCoin.class)){
            int previousCount = obstacle.getObstacles().size();
            obstacle.newObstacles(snek, coin, 1);
            game.decMaxScore(obstacle.getObstacles().size() - previousCount);
        } else if (coin.getClass().equals(BlueCoin.class)) {
            snek.ignoreBorders(true);
        } else if (coin.getClass().equals(GoldCoin.class)) {
            game.activateGoldPower();
            gameView.updateGoldCountdown(game.getGoldSecondsRemaining());
            goldCountdown.playFromStart();
        }
        game.addPoints(coin.getPoints());
    }

    /**
     * Selects and places the next coin using the current power-up and rock rules.
     */
    private void newCoin() {
        boolean powerUpsEnabled = game.isPowerUp();
        int roll = powerUpsEnabled ? new Random().nextInt(COIN_ROLL_COUNT) : 0;
        boolean silverAllowed = powerUpsEnabled && obstacle.hasRoomForRock();
        int width = game.getWidth();
        int height = game.getHeight();
        coin = switch (coinTypeFor(roll, silverAllowed, pickupsSinceSilver)) {
            case GOLD -> new GoldCoin(width, height, snek, obstacle);
            case RAINBOW -> new RainbowCoin(width, height, snek, obstacle);
            case BLUE -> new BlueCoin(width, height, snek, obstacle);
            case SILVER -> new SilverCoin(width, height, snek, obstacle);
            case RED -> new Coin(width, height, snek, obstacle);
        };
    }

    /**
     * Identifies the coin variant to create after a pickup.
     */
    enum CoinType { RED, GOLD, RAINBOW, BLUE, SILVER }

    /**
     * Maps a random roll to a coin, giving priority to the five-pickup silver guarantee.
     *
     * @param roll random outcome from 0 through 23
     * @param silverAllowed whether a silver coin is eligible
     * @param pickupsSinceSilver consecutive non-silver pickups this round
     * @return the selected coin variant
     */
    static CoinType coinTypeFor(int roll, boolean silverAllowed, int pickupsSinceSilver) {
        if (silverAllowed && pickupsSinceSilver >= SILVER_GUARANTEE_AFTER) {
            return CoinType.SILVER;
        }
        return switch (roll) {
            case 1 -> CoinType.GOLD;
            case 2, 14 -> CoinType.RAINBOW;
            case 3, 15 -> CoinType.BLUE;
            case 4, 16 -> silverAllowed ? CoinType.SILVER : CoinType.RED;
            default -> CoinType.RED;
        };
    }
}

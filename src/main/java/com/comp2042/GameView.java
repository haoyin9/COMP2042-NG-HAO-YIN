package com.comp2042;

import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.geometry.Rectangle2D;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.awt.*;
import java.util.Arrays;

public class GameView {

    static final double BOARD_PADDING = 20;

    public Canvas gridCanvas;
    public GraphicsContext gc;

    public Label gameOverLabel;
    public Label gameWonLabel;
    public Label scoreLabel;
    private VBox scorePanel;
    private Label goldCountdownLabel;
    private Button playAgainButton;
    private Button exitToMenuButton;
    private HBox roundActions;
    private VBox pauseMenu;
    private final Label startPrompt = new Label("Press WASD or the arrow keys to start");
    private Button resumeButton;

    private final Image bombImage = new Image("resources/views/res/bomb.png");
    private final Image obstacleImage = new Image(
            GameView.class.getResource("/resources/views/res/rock.png").toExternalForm());
    private final Image boardBackground = new Image(
            GameView.class.getResource("/resources/views/res/grass.jpg").toExternalForm());
    private Game game;
    private double initX;
    private double initY;
    private double fullScale = 1;
    private int[][] turnArray = new int[MainMenuController.getxValue()][MainMenuController.getyValue()];

    public GameView(Game game) {
        this.game = game;
    }

    public void makeScene(Scene scene, Snake snek, Coin coin, Runnable playAgain, Runnable exitToMenu, Runnable resume) {
        Scene gameScene = scene;
        gridCanvas = new Canvas(gameScene.getWidth(), gameScene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snek, gc);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        String css = "resources/views/styling.css";
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label("Score: " + game.getScorePoints());
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Arial", 20));
        gameOverLabel.managedProperty().bind(gameOverLabel.visibleProperty());
        gameWonLabel.managedProperty().bind(gameWonLabel.visibleProperty());
        scorePanel = new VBox(4, gameOverLabel, gameWonLabel, scoreLabel);
        scorePanel.setAlignment(Pos.TOP_RIGHT);
        scorePanel.setMouseTransparent(true);

        goldCountdownLabel = new Label();
        goldCountdownLabel.setId("goldCountdownLabel");
        goldCountdownLabel.getStylesheets().add(css);
        goldCountdownLabel.setVisible(false);
        goldCountdownLabel.managedProperty().bind(goldCountdownLabel.visibleProperty());
        scorePanel.getChildren().add(goldCountdownLabel);

        playAgainButton = new Button("Play Again");
        playAgainButton.setOnAction(event -> playAgain.run());
        exitToMenuButton = new Button("Exit to Menu");
        exitToMenuButton.setOnAction(event -> exitToMenu.run());

        roundActions = new HBox(playAgainButton, exitToMenuButton);
        roundActions.setAlignment(Pos.CENTER);
        roundActions.setVisible(false);
        roundActions.managedProperty().bind(roundActions.visibleProperty());
        Label pausedTitle = new Label("Paused");
        pausedTitle.setFont(Font.font("SF Pixelate", 24));
        resumeButton = new Button("Resume");
        resumeButton.setOnAction(event -> resume.run());
        Button restart = new Button("Restart");
        restart.setOnAction(event -> playAgain.run());
        Button menu = new Button("Main Menu");
        menu.setOnAction(event -> exitToMenu.run());
        for (Button button : new Button[] { resumeButton, restart, menu }) {
            button.setFont(Font.font("SF Pixelate", 18));
            button.setPrefWidth(150);
        }
        pauseMenu = new VBox(10, pausedTitle, resumeButton, restart, menu);
        pauseMenu.setAlignment(Pos.CENTER);
        pauseMenu.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        pauseMenu.setStyle("-fx-background-color: #e0edc8; -fx-padding: 20; -fx-border-color: #518069;");
        pauseMenu.setVisible(false);
        pauseMenu.managedProperty().bind(pauseMenu.visibleProperty());
        startPrompt.setFont(Font.font("SF Pixelate", 15));
        startPrompt.setStyle("-fx-text-fill: white; -fx-effect: dropshadow(gaussian, #26331e, 2, 0.8, 0, 1);");
        startPrompt.setWrapText(true);
        startPrompt.setMouseTransparent(true);
        startPrompt.managedProperty().bind(startPrompt.visibleProperty());
        resizeRoundActions(false);
    }

    Label getStartPrompt() {
        return startPrompt;
    }

    VBox getPauseMenu() {
        return pauseMenu;
    }

    void showPauseMenu(boolean visible) {
        pauseMenu.setVisible(visible);
        if (visible) {
            resumeButton.requestFocus();
        }
    }

    VBox getScorePanel() {
        return scorePanel;
    }

    HBox getRoundActions() {
        return roundActions;
    }

    void updateGoldCountdown(int seconds) {
        goldCountdownLabel.setText("Invincible " + seconds + "s");
        goldCountdownLabel.setVisible(seconds > 0);
    }

    void resizeBoard(Stage stage, boolean fullscreen, Obstacle obstacle, Snake snek, Coin coin) {
        fullScale = 1;
        if (fullscreen) {
            Screen screen = Screen.getScreensForRectangle(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight())
                    .stream().findFirst().orElse(Screen.getPrimary());
            Rectangle2D bounds = screen.getBounds();
            fullScale = Math.min((bounds.getWidth() - 2 * BOARD_PADDING) / initX,
                    (bounds.getHeight() - 2 * BOARD_PADDING) / initY);
        }

        gridCanvas.setWidth(initX * fullScale);
        gridCanvas.setHeight(initY * fullScale);
        gameOverLabel.setStyle(fullscreen ? "-fx-font-size: 50;" : "");
        gameWonLabel.setStyle(fullscreen ? "-fx-font-size: 50;" : "");
        scoreLabel.setStyle(fullscreen ? "-fx-font-size: 35;" : "");
        goldCountdownLabel.setStyle(fullscreen ? "-fx-font-size: 24;" : "");
        startPrompt.setFont(Font.font("SF Pixelate", fullscreen ? 24 : 15));
        resizeRoundActions(fullscreen);
        drawGrid(coin, snek, obstacle, gc, false, 0);
    }

    private void resizeRoundActions(boolean fullscreen) {
        roundActions.setSpacing(fullscreen ? 24 : 12);
        Font font = Font.font("SF Pixelate", fullscreen ? 24 : 15);
        for (Button button : new Button[] { playAgainButton, exitToMenuButton }) {
            button.setFont(font);
            button.setMinSize(fullscreen ? 210 : 130, fullscreen ? 60 : 38);
        }
    }

    public void drawGrid(Coin coin, Snake snek, Obstacle obstacle, GraphicsContext gc, boolean a, int b) {
        drawBoardBackground(gc);

        double cellSize = game.getMultiplier() * fullScale;
        for (Point point : obstacle.getBombs()) {
            gc.drawImage(bombImage, point.x * cellSize, point.y * cellSize, cellSize, cellSize);
        }
        for (Point point : obstacle.getObstacles()) {
            gc.drawImage(obstacleImage, point.x * cellSize, point.y * cellSize, cellSize, cellSize);
        }

        gc.drawImage(coin.getImage(), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);

        int bodyIndex = 0;
        for (Point point : snek.getBody()) {
            drawBody(snek, point, bodyIndex);
            bodyIndex++;
        }

        drawHead(snek);

    }

    private void drawGrid(Coin coin, Snake snek, GraphicsContext gc) {
        drawBoardBackground(gc);

        gc.drawImage(coin.getImage(), (coin.getPos().x * game.getMultiplier()) * fullScale, (coin.getPos().y * game.getMultiplier()) * fullScale, game.getMultiplier() * fullScale - 3 * fullScale, game.getMultiplier() * fullScale - 3 * fullScale);

        int bodyIndex = 0;
        for (Point point : snek.getBody()) {
            drawBody(snek, point, bodyIndex);
            bodyIndex++;
        }

        drawHead(snek);
    }

    private void drawBoardBackground(GraphicsContext gc) {
        gc.save();
        gc.setImageSmoothing(false);
        gc.drawImage(boardBackground, 0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());
        gc.restore();
    }

    private void drawHead(Snake snek) {
        snek.getImageViewHead().setRotate(snek.getSnakeDir());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        Image rotatedImage = snek.getImageViewHead().snapshot(params, null);
        double cellSize = game.getMultiplier() * fullScale;
        gc.drawImage(rotatedImage, snek.getHead().x * cellSize, snek.getHead().y * cellSize, cellSize, cellSize);
    }

    private void drawBody(Snake snek, Point point, int index) {
        Image rotatedImage;
        if (snek.getBody().size() <= 1) {
            snek.getImageViewTail().setRotate(snek.getSnakeDir());
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewTail().snapshot(params, null);
        } else if (index == 0) {
            int rotateTail;
            if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() - 1) {
                rotateTail = 0;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() && snek.getBody().get(1).getY() == snek.getBody().get(0).getY() + 1) {
                rotateTail = 180;
            } else if (snek.getBody().get(1).getX() == snek.getBody().get(0).getX() - 1 && snek.getBody().get(1).getY() == snek.getBody().get(0).getY()) {
                rotateTail = 270;
            } else {
                rotateTail = 90;
            }
            snek.getImageViewTail().setRotate(rotateTail);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewTail().snapshot(params, null);
        } else if (index > 0 && (turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()] != 0)) {
            snek.getImageViewTurn().setRotate(90 * turnArray[(int) snek.getBody().get(index).getX()][(int) snek.getBody().get(index).getY()]);
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewTurn().snapshot(params, null);
        } else {
            snek.getImageViewBody().setRotate(snek.getBodyDir(index));
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(Color.TRANSPARENT);
            rotatedImage = snek.getImageViewBody().snapshot(params, null);
        }

        if (turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] != 0) {
            turnArray[(int) snek.getBody().get(0).getX()][(int) snek.getBody().get(0).getY()] = 0;
        }

        double cellSize = game.getMultiplier() * fullScale;
        gc.drawImage(rotatedImage, point.x * cellSize, point.y * cellSize, cellSize, cellSize);
    }

    public void turnDir(Snake snek) {
        if ((GameController.lastKey == KeyCode.LEFT && GameController.key == KeyCode.UP) || (GameController.lastKey == KeyCode.DOWN && GameController.key == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 2;
        } else if ((GameController.lastKey == KeyCode.LEFT && GameController.key == KeyCode.DOWN) || (GameController.lastKey == KeyCode.UP && GameController.key == KeyCode.RIGHT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 3;
        } else if ((GameController.lastKey == KeyCode.RIGHT && GameController.key == KeyCode.UP) || (GameController.lastKey == KeyCode.DOWN && GameController.key == KeyCode.LEFT)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 1;
        } else if ((GameController.lastKey == KeyCode.UP && GameController.key == KeyCode.LEFT) || (GameController.lastKey == KeyCode.RIGHT && GameController.key == KeyCode.DOWN)) {
            turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 4;
        } else turnArray[(int) snek.getHead().getX()][(int) snek.getHead().getY()] = 0;
    }

    void showRoundOutcome(boolean won, boolean lost) {
        scorePanel.setAlignment(won || lost ? Pos.TOP_CENTER : Pos.TOP_RIGHT);
        gameWonLabel.setVisible(won);
        gameOverLabel.setVisible(lost);
        roundActions.setVisible(won || lost);
    }

    void clearTurns() {
        for (int[] column : turnArray) {
            Arrays.fill(column, 0);
        }
    }

    public void updateScoreLabel() {
        scoreLabel.setText("Score: " + game.getScorePoints());
    }

}

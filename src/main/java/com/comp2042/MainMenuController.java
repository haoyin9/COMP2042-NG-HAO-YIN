package com.comp2042;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.prefs.Preferences;

public class MainMenuController {

    private static final int X_VALUE = 20;
    private static final int Y_VALUE = 20;
    private static final boolean POWER_UP = true;
    private static final char DIFFICULTY = 'N';

    private final Preferences records = Preferences.userNodeForPackage(MainMenuController.class);
    private int highScore;
    @FXML private Label highScoreLabel;

    private Scene gameScene;

    private final ViewManager viewManager = Main.getViewManager();

    @FXML private VBox skinMenu;
    @FXML private ComboBox<SnakeSkin> skinPicker;
    @FXML private HBox skinPreview;
    @FXML private VBox mainMenu;
    @FXML private VBox guideMenu;
    @FXML private VBox settingsMenu;
    @FXML private Button playButton;
    @FXML private Button backButton;
    @FXML private Slider volumeSlider;
    @FXML private Label volumeValue;
    @FXML private RadioButton fullscreenOption;

    @FXML
    private void initialize() {
        highScore = records.getInt("highScore", 0);
        highScoreLabel.setText("Highest record : " + highScore);
        highScoreLabel.visibleProperty().bind(mainMenu.visibleProperty());
        skinPicker.getItems().setAll(SnakeSkin.values());
        skinPicker.setValue(SnakeSkin.CLASSIC);
        skinPicker.valueProperty().addListener((property, previous, selected) -> selected.applyTo(skinPreview));
        volumeValue.textProperty().bind(Bindings.format("%.0f%%", volumeSlider.valueProperty()));
        fullscreenOption.selectedProperty().addListener((property, previous, fullscreen) ->
                viewManager.setDisplayMode(fullscreen));
    }

    @FXML
    private void showSkins() {
        showPanel(skinMenu);
        skinPicker.requestFocus();
    }

    @FXML
    private void showGuide() {
        showPanel(guideMenu);
        backButton.requestFocus();
    }

    @FXML
    private void showSettings() {
        showPanel(settingsMenu);
        volumeSlider.requestFocus();
    }

    @FXML
    private void quitGame() {
        Platform.exit();
    }

    @FXML
    private void showMainMenu() {
        showPanel(mainMenu);
        playButton.requestFocus();
    }

    private void showPanel(VBox activePanel) {
        for (VBox panel : new VBox[] { mainMenu, guideMenu, settingsMenu, skinMenu }) {
            panel.setVisible(panel == activePanel);
            panel.setManaged(panel == activePanel);
        }
    }

    public void handleStart() {
        viewManager.initGameStage();

        Stage gameStage = viewManager.getGameStage();
        launchSnake(gameStage);
        gameStage.setScene(gameScene);
        viewManager.showGame();
    }

    private void launchSnake(Stage gameStage) {
        Game game = new Game(X_VALUE, Y_VALUE, POWER_UP, DIFFICULTY);
        game.scorePointsProperty().addListener((property, previous, current) -> {
            if (current.intValue() > highScore) {
                highScore = current.intValue();
                highScoreLabel.setText("Highest record : " + highScore);
                records.putInt("highScore", highScore);
            }
        });
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        Snake snek = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle, skinPicker.getValue());
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snek, obstacle);

        GameView gameView = new GameView(game);
        GameController controller = new GameController(snek, coin, game, gameView, obstacle, gameStage,
                volumeSlider.getValue() / 100);

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());

        gameScene.addEventFilter(KeyEvent.KEY_PRESSED, controller::handle);

        gameView.makeScene(gameScene, snek, coin, controller::reset, viewManager::returnToMainMenu);
        gamePane.getChildren().addAll(gameView.gridCanvas, gameView.getScorePanel(), gameView.getGoldCountdownLabel(), gameView.getRoundActions());
        gamePane.setPadding(new Insets(GameView.BOARD_PADDING));
        gamePane.setAlignment(gameView.getGoldCountdownLabel(), Pos.TOP_RIGHT);
    }

    public static int getxValue() {
        return X_VALUE;
    }

    public static int getyValue() {
        return Y_VALUE;
    }
}

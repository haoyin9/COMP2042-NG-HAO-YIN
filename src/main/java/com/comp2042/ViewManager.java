package com.comp2042;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

/**
 * Manages the menu window, game window and chosen display mode.
 */
public class ViewManager {

    private Stage primaryStage = new Stage();
    private Parent root;

    private Stage gameStage;
    private boolean fullscreen;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    /**
     * Creates a window manager with its menu stage ready for initialisation.
     */
    public ViewManager() {
    }

    /**
     * Loads the menu from FXML and displays it in the primary window.
     */
    public void initalizeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(Main.class.getResource("/resources/views/MainMenu.fxml"));
            root = loader.load();
        } catch (IOException exception) {
            exception.printStackTrace();
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        primaryStage.setFullScreenExitHint("Choose Bordered Window in Settings to exit full screen");
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * Provides the menu window.
     *
     * @return the primary stage
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Prepares a new gameplay window and its fullscreen background listener.
     */
    public void initGameStage() {
        gameStage = new Stage(StageStyle.DECORATED);
        configureFullscreenBackground(gameStage);
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

    /**
     * Applies the landscape stylesheet while the gameplay window is fullscreen.
     *
     * @param stage gameplay window
     */
    private void configureFullscreenBackground(Stage stage) {
        String stylesheet = ViewManager.class.getResource("/resources/views/fullscreen.css").toExternalForm();
        stage.fullScreenProperty().addListener((property, previous, active) -> {
            var stylesheets = stage.getScene().getStylesheets();
            if (active) {
                stylesheets.add(stylesheet);
            } else {
                stylesheets.remove(stylesheet);
            }
        });
    }

    /**
     * Provides the most recently created game window.
     *
     * @return the game stage, or {@code null} before creation
     */
    public Stage getGameStage() {
        return gameStage;
    }

    /**
     * Updates the menu immediately and remembers the display mode for gameplay.
     *
     * @param fullscreen whether to use fullscreen mode
     */
    void setDisplayMode(boolean fullscreen) {
        this.fullscreen = fullscreen;
        primaryStage.setFullScreen(fullscreen);
    }

    /**
     * Shows the gameplay window in the selected mode and hides the menu.
     */
    void showGame() {
        gameStage.show();
        primaryStage.hide();
        gameStage.setFullScreen(fullscreen);
    }

    /**
     * Closes gameplay and restores the menu in the selected display mode.
     */
    void returnToMainMenu() {
        primaryStage.show();
        gameStage.close();
        primaryStage.setFullScreen(fullscreen);
    }
}

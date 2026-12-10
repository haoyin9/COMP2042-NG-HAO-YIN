package com.comp2042;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class ViewManager {

    private Stage primaryStage = new Stage();
    private Parent root;

    private Stage gameStage;
    private boolean fullscreen;

    private Image snakeLogo = new Image("resources/views/res/SnakeLogoWhite.png");

    public ViewManager() {
    }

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

    public Stage getPrimaryStage() {
        return primaryStage;
    }

    public void initGameStage() {
        gameStage = new Stage(StageStyle.DECORATED);
        configureFullscreenBackground(gameStage);
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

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

    public Stage getGameStage() {
        return gameStage;
    }

    void setDisplayMode(boolean fullscreen) {
        this.fullscreen = fullscreen;
        primaryStage.setFullScreen(fullscreen);
    }

    void showGame() {
        gameStage.show();
        primaryStage.hide();
        gameStage.setFullScreen(fullscreen);
    }

    void returnToMainMenu() {
        primaryStage.show();
        gameStage.close();
        primaryStage.setFullScreen(fullscreen);
    }
}

package com.comp2042;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Launches Advanced Snake and shares the window manager between controllers.
 */
public class Main extends Application {

    private static ViewManager viewManager;

    /**
     * Creates the window manager and opens the main menu.
     *
     * @param primaryStage stage supplied by JavaFX, unused because the manager creates its own
     */
    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initalizeMainMenu();
    }

    /**
     * Starts the JavaFX application.
     *
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Provides access to the application windows.
     *
     * @return the shared manager, or {@code null} before startup
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}

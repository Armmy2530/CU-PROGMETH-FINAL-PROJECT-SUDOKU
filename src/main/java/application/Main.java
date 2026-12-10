/*
 * Main JavaFX application entry point for CP Sudoku Studio.
 */
package application;

import gui.theme.UiStyles;
import gui.view.AppShell;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Dimension2D;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX {@link Application} entry point for CP Sudoku Studio.
 *
 * <p>Mounts {@link AppShell}, which routes between the Figma-aligned Home screen
 * (with Light, Dark, CP Chula, and Custom theme selection) and the interactive Play screen.
 */
public class Main extends Application {

    private static final String APP_TITLE = "CP Sudoku";
    private static final double MIN_WIDTH = 720.0;
    private static final double MIN_HEIGHT = 512.0;

    private AppShell shell;

    /**
     * Creates a new {@code Main} JavaFX application instance.
     */
    public Main() {
        // Required public no-arg constructor for JavaFX launcher.
    }

    /**
     * Initializes and displays the primary application window fitted cleanly to the 1440x1024 content.
     *
     * @param primaryStage the primary JavaFX stage created by the runtime
     */
    @Override
    public void start(Stage primaryStage) {
        shell = new AppShell();
        Dimension2D fitted = UiStyles.computeFittedContentSize();
        Scene scene = new Scene(shell, fitted.getWidth(), fitted.getHeight());

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setMinWidth(MIN_WIDTH);
        primaryStage.setMinHeight(MIN_HEIGHT);
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(event -> {
            shell.shutdown();
            Platform.exit();
        });
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    /**
     * Releases background timer threads on JavaFX shutdown.
     */
    @Override
    public void stop() {
        if (shell != null) {
            shell.shutdown();
        }
    }

    /**
     * Launches the CP Sudoku desktop application.
     *
     * @param args command-line arguments passed to the JVM
     */
    public static void main(String[] args) {
        launch(args);
    }
}

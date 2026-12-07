/*
 * Main entry point shell mounting the non-interactive mock main screen.
 */
package application;

import gui.view.MainScreenView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import logic.theme.ThemeManager;

/**
 * JavaFX {@link Application} entry point for Sudoku Studio.
 *
 * <p>Currently mounts the non-interactive mock main screen wireframe ({@link MainScreenView})
 * styled by {@link ThemeManager} before interactive UI controls and gameplay wiring are added.
 */
public class Main extends Application {

    private static final String APP_TITLE = "Sudoku Studio";
    private static final double INITIAL_WIDTH = 960.0;
    private static final double INITIAL_HEIGHT = 640.0;
    private static final double MIN_WIDTH = 800.0;
    private static final double MIN_HEIGHT = 560.0;

    /**
     * Creates a new {@code Main} JavaFX application instance.
     */
    public Main() {
        // Required public no-arg constructor for JavaFX launcher.
    }

    /**
     * Initializes and displays the primary application window with the mock main screen.
     *
     * @param primaryStage the primary JavaFX stage created by the runtime
     */
    @Override
    public void start(Stage primaryStage) {
        ThemeManager themeManager = new ThemeManager();
        MainScreenView mainScreen = new MainScreenView(themeManager.getCurrentPalette());
        themeManager.addListener(mainScreen);

        Scene scene = new Scene(mainScreen, INITIAL_WIDTH, INITIAL_HEIGHT);

        primaryStage.setTitle(APP_TITLE);
        primaryStage.setMinWidth(MIN_WIDTH);
        primaryStage.setMinHeight(MIN_HEIGHT);
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(event -> Platform.exit());
        primaryStage.show();
    }

    /**
     * Launches the Sudoku Studio desktop application.
     *
     * @param args command-line arguments passed to the JVM
     */
    public static void main(String[] args) {
        launch(args);
    }
}

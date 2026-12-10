/*
 * Architectural boundary and application entry point verification tests.
 */
package architecture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import javafx.application.Application;
import javafx.scene.layout.StackPane;
import logic.game.GameStateListener;
import logic.theme.ThemeListener;
import org.junit.jupiter.api.Test;

/**
 * Verifies the application entry point, GUI shell contracts, and ADR-0002 architectural
 * boundary ensuring {@code logic.*} never imports {@code javafx.*}.
 */
class ProjectSetupSmokeTest {

    private static final String MAIN_CLASS_NAME = "application.Main";
    private static final String APP_SHELL_CLASS_NAME = "gui.view.AppShell";
    private static final String PLAY_VIEW_CLASS_NAME = "gui.view.SudokuPlayView";
    private static final Path LOGIC_SOURCE_ROOT = Path.of("src", "main", "java", "logic");

    @Test
    void testMainEntryPointIsLoadable() throws ClassNotFoundException {
        Class<?> mainClass = Class.forName(MAIN_CLASS_NAME);
        assertEquals(MAIN_CLASS_NAME, mainClass.getName());
        assertTrue(
            Application.class.isAssignableFrom(mainClass),
            "application.Main must extend javafx.application.Application"
        );
    }

    @Test
    void testLogicPackageHasNoJavaFxDependencies() throws IOException {
        assertTrue(
            Files.isDirectory(LOGIC_SOURCE_ROOT),
            "Expected logic source directory at " + LOGIC_SOURCE_ROOT
        );

        List<Path> javaFiles;
        try (Stream<Path> walk = Files.walk(LOGIC_SOURCE_ROOT)) {
            javaFiles = walk.filter(path -> path.toString().endsWith(".java")).toList();
        }

        assertFalse(javaFiles.isEmpty(), "Expected logic package source files to exist");

        for (Path javaFile : javaFiles) {
            String source = Files.readString(javaFile);
            assertFalse(
                source.contains("import javafx."),
                "Forbidden JavaFX import found in logic package file: " + javaFile
            );
        }
    }

    @Test
    void testAppShellAndPlayViewImplementLogicObserverContracts() throws ClassNotFoundException {
        Class<?> shellClass = Class.forName(APP_SHELL_CLASS_NAME);
        assertTrue(
            StackPane.class.isAssignableFrom(shellClass),
            "gui.view.AppShell must extend javafx.scene.layout.StackPane"
        );
        assertTrue(
            GameStateListener.class.isAssignableFrom(shellClass),
            "gui.view.AppShell must implement logic.game.GameStateListener"
        );

        Class<?> playViewClass = Class.forName(PLAY_VIEW_CLASS_NAME);
        assertTrue(
            ThemeListener.class.isAssignableFrom(playViewClass),
            "gui.view.SudokuPlayView must implement logic.theme.ThemeListener"
        );
    }
}

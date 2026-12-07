/*
 * Phase 0 smoke and architectural boundary verification tests.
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
import javafx.scene.layout.BorderPane;
import logic.theme.ThemeListener;
import org.junit.jupiter.api.Test;

/**
 * Verifies the baseline project setup and ADR-0002 architectural boundaries.
 */
class ProjectSetupSmokeTest {

    private static final String MAIN_CLASS_NAME = "application.Main";
    private static final String MOCK_MAIN_SCREEN_CLASS_NAME = "gui.view.MainScreenView";
    private static final Path LOGIC_SOURCE_ROOT = Path.of("src", "main", "java", "logic");
    private static final Path MOCK_MAIN_SCREEN_SOURCE = Path.of(
        "src", "main", "java", "gui", "view", "MainScreenView.java"
    );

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

        assertFalse(javaFiles.isEmpty(), "Expected logic package skeleton files to exist");

        for (Path javaFile : javaFiles) {
            String source = Files.readString(javaFile);
            assertFalse(
                source.contains("import javafx."),
                "Forbidden JavaFX import found in logic package file: " + javaFile
            );
        }
    }

    @Test
    void testMockMainScreenHasNoButtonsOrInteractiveControls()
        throws ClassNotFoundException, IOException {
        Class<?> viewClass = Class.forName(MOCK_MAIN_SCREEN_CLASS_NAME);
        assertTrue(
            BorderPane.class.isAssignableFrom(viewClass),
            "gui.view.MainScreenView must extend javafx.scene.layout.BorderPane"
        );
        assertTrue(
            ThemeListener.class.isAssignableFrom(viewClass),
            "gui.view.MainScreenView must implement logic.theme.ThemeListener"
        );

        String source = Files.readString(MOCK_MAIN_SCREEN_SOURCE);
        assertFalse(source.contains("javafx.scene.control.Button"));
        assertFalse(source.contains("javafx.scene.control.ToggleButton"));
        assertFalse(source.contains("javafx.scene.control.MenuBar"));
        assertFalse(source.contains("javafx.scene.control.TextField"));
        assertFalse(source.contains("javafx.scene.control.ComboBox"));
        assertFalse(source.contains("setOnAction"));
        assertFalse(source.contains("setOnMouseClicked"));
    }
}

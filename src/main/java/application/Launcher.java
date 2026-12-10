/*
 * Non-JavaFX bootstrap entry point for launching executable fat JARs via `java -jar`.
 */
package application;

import java.util.Arrays;

/**
 * Plain-Java launcher delegating to {@link Main}, {@link DemoShowcase}, or {@link SudokuCli}.
 *
 * <p>Because this class does not extend {@link javafx.application.Application}, JVM startup via
 * {@code java -jar sudoku-studio-<version>-<platform>.jar} loads bundled JavaFX classes and native
 * libraries directly from the fat JAR without requiring {@code --module-path}.
 */
public final class Launcher {

    private Launcher() {
    }

    /**
     * Launches CP Sudoku Studio from an executable JAR.
     *
     * <ul>
     *   <li>No flag: launches the standard desktop game ({@link Main}).</li>
     *   <li>{@code --demo}: launches the 2-window Presenter Cheat Showcase ({@link DemoShowcase}).</li>
     *   <li>{@code --cli [args...]}: launches the terminal Hint &amp; Logic CLI ({@link SudokuCli}).</li>
     *   <li>{@code --help} / {@code -h}: prints launcher usage and exits.</li>
     * </ul>
     *
     * @param args optional mode flags and forwarded application arguments
     */
    public static void main(String[] args) {
        if ((args != null) && (args.length > 0)) {
            String first = args[0];
            if ("--help".equals(first) || "-h".equals(first)) {
                printUsage();
                return;
            }
            if ("--cli".equals(first)) {
                SudokuCli.main(Arrays.copyOfRange(args, 1, args.length));
                return;
            }
            if ("--demo".equals(first)) {
                DemoShowcase.main(Arrays.copyOfRange(args, 1, args.length));
                return;
            }
        }
        Main.main(args == null ? new String[0] : args);
    }

    private static void printUsage() {
        System.out.println("CP Sudoku Studio");
        System.out.println("Usage:");
        System.out.println("  java -jar sudoku-studio.jar                  Launch CP Sudoku desktop app");
        System.out.println("  java -jar sudoku-studio.jar --demo           Launch 2-window Presenter Demo");
        System.out.println("  java -jar sudoku-studio.jar --cli [args...]  Launch terminal Hint & Logic CLI");
    }
}

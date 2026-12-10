/*
 * Standalone theme preview launcher for rapid Normal vs CP play-screen inspection.
 */
package application;

import gui.component.ToolbarPane;
import gui.theme.UiTheme;
import gui.view.SudokuPlayView;
import java.util.Set;
import java.util.function.LongConsumer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import logic.board.BoardPosition;
import logic.board.Difficulty;
import logic.board.StandardSudokuBoard;
import logic.game.GameSession;

/**
 * Runs both implemented play-screen theme layouts for quick visual review without
 * altering the main Home-to-Play flow in {@link Main}.
 */
public class UiPreview extends Application {

    private GameSession session;
    private LongConsumer tick;

    /**
     * Creates a new {@code UiPreview} JavaFX application instance.
     */
    public UiPreview() {
        // Required public no-arg constructor for JavaFX launcher.
    }

    /**
     * Starts the preview window with Normal and CP theme switch buttons.
     *
     * @param stage primary JavaFX stage
     */
    @Override
    public void start(Stage stage) {
        session = new GameSession();
        StandardSudokuBoard board = new StandardSudokuBoard();
        board.loadFromMatrix(new int[][] {
            {5, 3, 0, 0, 7, 0, 0, 0, 0},
            {6, 0, 0, 1, 9, 5, 0, 0, 0},
            {0, 9, 8, 0, 0, 0, 0, 6, 0},
            {8, 0, 0, 0, 6, 0, 0, 0, 3},
            {4, 0, 0, 8, 0, 3, 0, 0, 1},
            {7, 0, 0, 0, 2, 0, 0, 0, 6},
            {0, 6, 0, 0, 0, 0, 2, 8, 0},
            {0, 0, 0, 4, 1, 9, 0, 0, 5},
            {0, 0, 0, 0, 8, 0, 0, 7, 9}
        }, true);
        session.startGameFromPuzzle(board, Difficulty.EASY);

        SudokuPlayView view = new SudokuPlayView(session, UiTheme.NORMAL);
        Button normal = new Button("Normal");
        Button cp = new Button("CP");
        normal.setOnAction(event -> view.setUiTheme(UiTheme.NORMAL));
        cp.setOnAction(event -> view.setUiTheme(UiTheme.CP));

        view.getNumberPad().setOnNumberSelected(digit -> {
            BoardPosition position = view.getBoardPane().getSelectedPosition();
            if (position != null) {
                session.applyInput(position.getRow(), position.getCol(), digit);
                view.getHintBanner().clearHint();
                view.showHintBanner(false);
                view.getBoardPane().setHintPositions(Set.of());
                view.refresh(session);
            }
        });

        view.getToolbar().setOnModeChanged(session::setInputMode);

        Runnable pause = () -> {
            boolean playing = session.getTimer().isRunning();
            if (playing) {
                session.pause();
            } else {
                session.resume();
            }
            view.getStatusBar().setPaused(playing);
            view.getToolbar().setPaused(playing);
            view.getNumberPad().setInputEnabled(!playing);
        };
        view.getStatusBar().setOnPause(pause);

        view.getToolbar().setOnAction(action -> {
            switch (action) {
                case UNDO -> session.undo();
                case REDO -> session.redo();
                case PAUSE -> pause.run();
                case RESTART -> {
                    session.restartCurrentPuzzle();
                    view.getBoardPane().setBoard(session.getBoard());
                }
                case HINT -> {
                    session.requestHint().ifPresentOrElse(
                        view.getHintBanner()::showHint,
                        () -> view.getHintBanner().showMessage("No hint available."));
                    view.getBoardPane().setHintPositions(
                        view.getHintBanner().getHighlightedPositions());
                    view.showHintBanner(true);
                }
                case APPLY_HINT -> session.requestAndApplyHint();
            }
            view.refresh(session);
            view.getToolbar().setActionEnabled(
                ToolbarPane.Action.APPLY_HINT,
                view.getHintBanner().getCurrentHint() != null);
        });

        tick = seconds -> Platform.runLater(() -> view.getStatusBar().setElapsedSeconds(seconds));
        session.getTimer().addTickListener(tick);

        BorderPane root = new BorderPane(view);
        root.setTop(new HBox(8, normal, cp));
        stage.setScene(new Scene(root, 1080, 800));
        stage.setTitle("CP Sudoku \u2014 UI Preview");
        stage.show();
    }

    /**
     * Stops the preview session timer cleanly on exit.
     */
    @Override
    public void stop() {
        if (session != null) {
            session.getTimer().removeTickListener(tick);
            session.shutdown();
        }
    }

    /**
     * Launches the standalone UI preview window.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}

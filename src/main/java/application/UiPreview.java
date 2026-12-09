package application;

import gui.theme.UiTheme;
import gui.view.SudokuPlayView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import logic.board.StandardSudokuBoard;
import logic.board.Difficulty;
import logic.game.GameSession;
import java.util.function.LongConsumer;

/** Runs both implemented theme layouts without replacing the team's application.Main. */
public class UiPreview extends Application {
    private GameSession session;
    private LongConsumer tick;
    @Override
    public void start(Stage stage) {
        session = new GameSession();
        StandardSudokuBoard board = new StandardSudokuBoard();
        board.loadFromMatrix(new int[][] {
            {5,3,0,0,7,0,0,0,0},{6,0,0,1,9,5,0,0,0},{0,9,8,0,0,0,0,6,0},
            {8,0,0,0,6,0,0,0,3},{4,0,0,8,0,3,0,0,1},{7,0,0,0,2,0,0,0,6},
            {0,6,0,0,0,0,2,8,0},{0,0,0,4,1,9,0,0,5},{0,0,0,0,8,0,0,7,9}}, true);
        session.startGameFromPuzzle(board, Difficulty.EASY);
        SudokuPlayView view = new SudokuPlayView(session, UiTheme.NORMAL);
        Button normal = new Button("Normal"); Button cp = new Button("CP");
        normal.setOnAction(e -> view.setUiTheme(UiTheme.NORMAL));
        cp.setOnAction(e -> view.setUiTheme(UiTheme.CP));
        view.getNumberPad().setOnNumberSelected(digit -> {
            var position = view.getBoardPane().getSelectedPosition();
            if (position != null) {
                session.applyInput(position.getRow(), position.getCol(), digit);
                view.getHintBanner().clearHint(); view.showHintBanner(false);
                view.getBoardPane().setHintPositions(java.util.Set.of()); view.refresh(session);
            }
        });
        view.getToolbar().setOnModeChanged(session::setInputMode);
        Runnable pause = () -> {
            boolean playing = session.getTimer().isRunning();
            if (playing) { session.pause(); } else { session.resume(); }
            view.getStatusBar().setPaused(playing); view.getToolbar().setPaused(playing);
            view.getNumberPad().setInputEnabled(!playing);
        };
        view.getStatusBar().setOnPause(pause);
        view.getToolbar().setOnAction(action -> {
            switch (action) {
                case UNDO -> session.undo();
                case REDO -> session.redo();
                case PAUSE -> pause.run();
                case RESTART -> { session.restartCurrentPuzzle(); view.getBoardPane().setBoard(session.getBoard()); }
                case HINT -> {
                    session.requestHint().ifPresentOrElse(view.getHintBanner()::showHint,
                        () -> view.getHintBanner().showMessage("No hint available."));
                    view.getBoardPane().setHintPositions(view.getHintBanner().getHighlightedPositions());
                    view.showHintBanner(true);
                }
                case APPLY_HINT -> session.requestAndApplyHint();
            }
            view.refresh(session);
            view.getToolbar().setActionEnabled(gui.component.ToolbarPane.Action.APPLY_HINT,
                view.getHintBanner().getCurrentHint() != null);
        });
        tick = seconds -> Platform.runLater(() -> view.getStatusBar().setElapsedSeconds(seconds));
        session.getTimer().addTickListener(tick);
        BorderPane root = new BorderPane(view); root.setTop(new HBox(8, normal, cp));
        stage.setScene(new Scene(root, 1080, 800)); stage.setTitle("CP Sudoku — UI Preview"); stage.show();
    }
    @Override
    public void stop() {
        if (session != null) { session.getTimer().removeTickListener(tick); session.shutdown(); }
    }
    public static void main(String[] args) { launch(args); }
}

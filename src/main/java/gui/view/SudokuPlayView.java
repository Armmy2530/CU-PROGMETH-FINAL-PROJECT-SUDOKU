package gui.view;

import gui.component.BoardGridPane;
import gui.component.BoardPresentationPane;
import gui.component.HintBannerPane;
import gui.component.NumberPadPane;
import gui.component.StatusBarPane;
import gui.component.ToolbarPane;
import gui.theme.UiStyles;
import gui.theme.UiTheme;
import javafx.scene.Group;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import logic.game.GameSession;
import logic.theme.ThemeListener;
import logic.theme.ThemePalette;

/** Scales the Figma 1440x1024 composition while preserving its proportions. */
public class SudokuPlayView extends StackPane implements ThemeListener {
    private final Pane canvas = new Pane();
    private final Group scaled;
    private final ImageView background = UiStyles.image("background-cp", 1440, 1024);
    private final Region veil = new Region();
    private final BoardGridPane board;
    private final BoardPresentationPane presentation;
    private final NumberPadPane numberPad;
    private final ToolbarPane toolbar;
    private final StatusBarPane statusBar;
    private final HintBannerPane hintBanner;
    private final Label footer = new Label(
        "We love Prog Meth, Data Structure, Digital Logic, Digital Logic Lab, Discrete, Stat, Com Eng Ess!");
    private UiTheme theme = UiTheme.NORMAL;

    public SudokuPlayView(GameSession session, UiTheme initialTheme) {
        ThemePalette palette = UiStyles.palette(initialTheme);
        canvas.setMinSize(1440, 1024); canvas.setPrefSize(1440, 1024); canvas.setMaxSize(1440, 1024);
        board = new BoardGridPane(session.getBoard(), palette);
        presentation = new BoardPresentationPane(board);
        numberPad = new NumberPadPane(palette);
        toolbar = new ToolbarPane(palette); toolbar.setHeaderPauseUsed(true);
        toolbar.takeSupplementalControls(); // Only the four reference actions appear in this view.
        statusBar = new StatusBarPane(palette);
        hintBanner = new HintBannerPane(palette);
        // Center-crop the photo to cover the complete Figma canvas without distortion.
        double imageWidth = background.getImage().getWidth();
        double imageHeight = background.getImage().getHeight();
        double coverScale = Math.max(1440.0 / imageWidth, 1024.0 / imageHeight);
        double cropWidth = 1440.0 / coverScale;
        double cropHeight = 1024.0 / coverScale;
        background.setViewport(new Rectangle2D((imageWidth - cropWidth) / 2,
            (imageHeight - cropHeight) / 2, cropWidth, cropHeight));
        background.setPreserveRatio(false);
        veil.setStyle("-fx-background-color: linear-gradient(to right, "
            + "rgba(245,240,231,0.96) 0%, rgba(245,240,231,0.92) 48%, rgba(245,240,231,0.82) 100%);");
        veil.setPrefSize(1440, 1024); veil.setMouseTransparent(true);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setStyle("-fx-font-family: 'Manrope'; -fx-font-size: 24px; -fx-font-weight: 400; -fx-text-fill: #000000;");
        canvas.getChildren().addAll(background, veil, presentation, toolbar, numberPad,
            statusBar, footer, hintBanner);
        scaled = new Group(canvas); getChildren().add(scaled);
        widthProperty().addListener((o, a, b) -> fit());
        heightProperty().addListener((o, a, b) -> fit());
        setUiTheme(initialTheme); refresh(session); showHintBanner(false);
    }
    public BoardGridPane getBoardPane() { return board; }
    public NumberPadPane getNumberPad() { return numberPad; }
    public ToolbarPane getToolbar() { return toolbar; }
    public StatusBarPane getStatusBar() { return statusBar; }
    public HintBannerPane getHintBanner() { return hintBanner; }
    public void refresh(GameSession session) {
        board.refresh(); numberPad.updateRemainingCounts(session.getBoard().getRemainingDigitCounts());
        statusBar.render(session); toolbar.setInputMode(session.getInputMode());
        toolbar.setActionEnabled(ToolbarPane.Action.UNDO, session.canUndo());
        toolbar.setActionEnabled(ToolbarPane.Action.REDO, session.canRedo());
    }
    public void showHintBanner(boolean show) {
        hintBanner.setVisible(show); hintBanner.setManaged(show);
    }
    public void setUiTheme(UiTheme value) {
        theme = java.util.Objects.requireNonNull(value);
        boolean cp = theme == UiTheme.CP;
        onThemeChanged(UiStyles.palette(theme));
        presentation.setUiTheme(theme); numberPad.setUiTheme(theme); statusBar.setUiTheme(theme);
        background.setVisible(cp); veil.setVisible(cp); footer.setVisible(cp);
        place(statusBar, 0, 0, 1440, 114);
        place(presentation, cp ? 105 : 106, cp ? 124 : 220, cp ? 680 : 675, cp ? 776 : 675);
        place(toolbar, 954, 220, 365, 240);
        place(numberPad, cp ? 908.999 : 926, cp ? 454.873 : 505, cp ? 418.002 : 390, cp ? 446.253 : 390);
        place(footer, 114, 933, 1226, 67);
        place(hintBanner, 820, 118, 560, 100);
    }
    @Override
    public void onThemeChanged(ThemePalette palette) {
        board.onThemeChanged(palette); numberPad.onThemeChanged(palette);
        toolbar.onThemeChanged(palette); statusBar.onThemeChanged(palette);
        hintBanner.onThemeChanged(palette);
        canvas.setStyle("-fx-background-color: " + palette.getColor(logic.theme.ThemeColorRole.BACKGROUND) + ";");
    }
    private void place(Region node, double x, double y, double width, double height) {
        node.setManaged(false); node.resizeRelocate(x, y, width, height);
    }
    private void fit() {
        double factor = Math.min(getWidth() / 1440.0, getHeight() / 1024.0);
        if (factor > 0) { scaled.setScaleX(factor); scaled.setScaleY(factor); }
    }
}

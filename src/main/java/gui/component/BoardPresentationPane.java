/*
 * Presentation wrapper around BoardGridPane owning CP roof artwork and optional board images.
 */
package gui.component;

import gui.theme.UiStyles;
import gui.theme.UiTheme;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Owns CP roof artwork and optional custom 9x9 board backdrop while {@link BoardGridPane}
 * continues to own the 81 interactive cells.
 */
public class BoardPresentationPane extends VBox {

    private final BoardGridPane board;
    private final ImageView roof = UiStyles.image("roof", 680, 127.282);
    private final ImageView customBoardImage = new ImageView();
    private final StackPane boardFrame = new StackPane();

    /**
     * Wraps {@code board} with CP roof artwork and an optional custom board backdrop layer.
     *
     * @param board the 9x9 Sudoku board view
     */
    public BoardPresentationPane(BoardGridPane board) {
        this.board = board;
        setAlignment(Pos.TOP_CENTER);
        customBoardImage.setPreserveRatio(false);
        customBoardImage.setMouseTransparent(true);
        customBoardImage.setVisible(false);
        boardFrame.getChildren().addAll(customBoardImage, board);
        getChildren().addAll(roof, boardFrame);
        setUiTheme(UiTheme.NORMAL);
    }

    /**
     * Switches between Normal and CP board framing.
     *
     * @param theme target visual artwork family
     */
    public void setUiTheme(UiTheme theme) {
        boolean cp = theme == UiTheme.CP;
        roof.setVisible(cp);
        roof.setManaged(cp);
        double side = cp ? 648.615 : 675;
        board.setMinSize(side, side);
        board.setPrefSize(side, side);
        board.setMaxSize(side, side);
        customBoardImage.setFitWidth(side);
        customBoardImage.setFitHeight(side);
        setMinWidth(cp ? 680 : 675);
        setPrefWidth(cp ? 680 : 675);
    }

    /**
     * Applies or clears a custom 9x9 board background image beneath the Sudoku cells.
     *
     * @param image custom board image, or null to clear
     */
    public void setCustomBoardImage(Image image) {
        if (image == null) {
            customBoardImage.setImage(null);
            customBoardImage.setVisible(false);
            board.setOpacity(1.0);
        } else {
            customBoardImage.setImage(image);
            customBoardImage.setVisible(true);
            board.setOpacity(0.84);
        }
    }
}
